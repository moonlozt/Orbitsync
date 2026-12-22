package com.orbitsync.music.data

import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Serializable
data class SyncedLyricLine(
    val timeMs: Long,
    val text: String,
)

@Serializable
data class TrackLyrics(
    val syncedLines: List<SyncedLyricLine> = emptyList(),
    val plainLyrics: String? = null,
    val instrumental: Boolean = false,
) {
    val isEmpty: Boolean get() = !instrumental && syncedLines.isEmpty() && plainLyrics.isNullOrBlank()
}

/**
 * Fast, cached, no-auth LrcLib client (https://lrclib.net/docs) providing time-synced LRC
 * and plain lyrics for tracks with parallel lookup and in-memory caching.
 */
object LrcLibClient {
    private val json = Json { ignoreUnknownKeys = true }
    private val okHttp = OkHttpClient.Builder()
        .dns(Ipv4FirstDns)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .callTimeout(8, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val pool = Executors.newFixedThreadPool(3)
    private val cache = ConcurrentHashMap<String, TrackLyrics>()

    fun fetchLyrics(title: String, artist: String): TrackLyrics? {
        val cleanTitle = cleanTitle(title)
        val rawCleanArtist = cleanArtist(artist)
        val primaryArtist = rawCleanArtist
            .split(",", "&", " x ", " X ", " feat.", " ft.", ignoreCase = true)
            .firstOrNull()
            ?.trim()
            .orEmpty()
        if (cleanTitle.isBlank()) return null

        val cacheKey = "${cleanTitle.lowercase(Locale.US)}|${primaryArtist.lowercase(Locale.US)}"
        cache[cacheKey]?.let { cached ->
            return if (cached.isEmpty) null else cached
        }

        val resolved: TrackLyrics? = if (primaryArtist.isNotBlank()) {
            // Fire /api/get and /api/search?q=title+artist IN PARALLEL (1 round-trip instead of 4!)
            val fExact = pool.submit<TrackLyrics?> {
                runCatching {
                    val url = "https://lrclib.net/api/get".toHttpUrl().newBuilder()
                        .addQueryParameter("track_name", cleanTitle)
                        .addQueryParameter("artist_name", primaryArtist)
                        .build()
                    requestJson(url.toString())?.let { parseLyricsObject(it) }
                }.getOrNull()
            }
            val fSearch = pool.submit<TrackLyrics?> {
                searchLrcLib(
                    "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                        .addQueryParameter("q", "$cleanTitle $primaryArtist")
                        .build()
                        .toString(),
                    preferredArtist = primaryArtist,
                )
            }

            val exact = runCatching { fExact.get(6, TimeUnit.SECONDS) }.getOrNull()
            if (exact != null && !exact.isEmpty) {
                fSearch.cancel(true)
                exact
            } else {
                val combined = runCatching { fSearch.get(6, TimeUnit.SECONDS) }.getOrNull()
                if (combined != null && !combined.isEmpty) {
                    combined
                } else {
                    // Fast title-only fallback only if both missed
                    searchLrcLib(
                        "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                            .addQueryParameter("q", cleanTitle)
                            .build()
                            .toString(),
                        preferredArtist = primaryArtist,
                    )
                }
            }
        } else {
            searchLrcLib(
                "https://lrclib.net/api/search".toHttpUrl().newBuilder()
                    .addQueryParameter("q", cleanTitle)
                    .build()
                    .toString(),
                preferredArtist = "",
            )
        }

        if (cache.size > 150) cache.clear()
        cache[cacheKey] = resolved ?: TrackLyrics()
        return resolved
    }

    private fun searchLrcLib(url: String, preferredArtist: String): TrackLyrics? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENT)
                .build()
            okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                val arr = json.parseToJsonElement(body) as? JsonArray ?: return@use null
                val objects = arr.mapNotNull { it as? JsonObject }
                val sorted = if (preferredArtist.isNotBlank()) {
                    objects.sortedByDescending { obj ->
                        val a = obj["artistName"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        if (a.contains(preferredArtist, ignoreCase = true) || preferredArtist.contains(a, ignoreCase = true)) 1 else 0
                    }
                } else {
                    objects
                }
                val parsed = sorted.map(::parseLyricsObject)
                parsed.firstOrNull { it.syncedLines.isNotEmpty() }
                    ?: parsed.firstOrNull { !it.isEmpty }
            }
        }.onFailure {
            Log.w(TAG, "LrcLib /api/search failed: ${it.message}")
        }.getOrNull()
    }

    private fun requestJson(url: String): JsonObject? {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()
        okHttp.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string().orEmpty()
            return json.parseToJsonElement(body) as? JsonObject
        }
    }

    private fun parseLyricsObject(obj: JsonObject): TrackLyrics {
        val instrumental = obj["instrumental"]?.jsonPrimitive?.booleanOrNull ?: false
        val syncedRaw = obj["syncedLyrics"]?.jsonPrimitive?.contentOrNull
        val plainRaw = obj["plainLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank)
        val lines = parseLrc(syncedRaw)
        return TrackLyrics(
            syncedLines = lines,
            plainLyrics = plainRaw,
            instrumental = instrumental,
        )
    }

    private fun parseLrc(raw: String?): List<SyncedLyricLine> {
        if (raw.isNullOrBlank()) return emptyList()
        val result = mutableListOf<SyncedLyricLine>()
        raw.lineSequence().forEach { line ->
            val matches = LRC_TIME_REGEX.findAll(line).toList()
            if (matches.isEmpty()) return@forEach
            val text = line.replace(LRC_TIME_REGEX, "").trim()
            if (text.isBlank()) return@forEach
            matches.forEach { m ->
                val min = m.groupValues[1].toLongOrNull() ?: 0L
                val sec = m.groupValues[2].toLongOrNull() ?: 0L
                val frac = m.groupValues[3]
                val ms = when (frac.length) {
                    2 -> (frac.toLongOrNull() ?: 0L) * 10L
                    3 -> frac.toLongOrNull() ?: 0L
                    else -> 0L
                }
                result.add(SyncedLyricLine(min * 60_000L + sec * 1_000L + ms, text))
            }
        }
        return result.sortedBy(SyncedLyricLine::timeMs)
    }

    private fun cleanTitle(input: String): String =
        input
            .replace(Regex("\\s*[\\(\\[](?:Official|Lyrics?|Audio|Video|Music Video|HD|HQ|Topic|Remaster(?:ed)?|Radio Edit|feat\\.?|ft\\.?|with)[^\\)\\]]*[\\)\\]]", RegexOption.IGNORE_CASE), "")
            .replace(Regex("\\s+-\\s+(?:Remaster(?:ed)?|Radio Edit|Single Version|Official.*|Audio).*$", RegexOption.IGNORE_CASE), "")
            .replace(" - Topic", "", ignoreCase = true)
            .trim()

    private fun cleanArtist(input: String): String {
        val cleaned = input
            .replace(" - Topic", "", ignoreCase = true)
            .replace("VEVO", "", ignoreCase = false)
            .trim()
        return if (cleaned.equals("Unknown Artist", ignoreCase = true)) "" else cleaned
    }

    private const val TAG = "LrcLibClient"
    private const val USER_AGENT = "Orbitsync/1.0 (https://github.com/moonlozst)"
    private val LRC_TIME_REGEX = Regex("\\[(\\d{1,2}):(\\d{2})(?:\\.(\\d{2,3}))?]")
}
