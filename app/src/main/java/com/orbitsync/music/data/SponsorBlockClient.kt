package com.orbitsync.music.data

import android.util.Log
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class SponsorSegment(
    val startMs: Long,
    val endMs: Long,
    val category: String,
)

/**
 * Privacy-preserving SponsorBlock client (https://sponsor.ajay.app) modeled after
 * ajayyy/SponsorBlock & SmartTube's SponsorBlockController.
 *
 * Uses SHA-256 4-character videoId hash prefixes so full video IDs are never sent.
 * Automatically skips sponsor, selfpromo, interaction, music_offtopic, intro, and outro segments.
 */
object SponsorBlockClient {
    private const val TAG = "SponsorBlockClient"
    private const val CACHE_TTL_MS = 60L * 60L * 1000L
    private const val EMPTY_TTL_MS = 5L * 60L * 1000L

    private val categories = listOf(
        "sponsor",
        "selfpromo",
        "interaction",
        "music_offtopic",
        "intro",
        "outro",
        "preview",
        "filler",
    )

    private val json = Json { ignoreUnknownKeys = true }

    private val httpClient = OkHttpClient.Builder()
        .dns(Ipv4FirstDns)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .callTimeout(8, TimeUnit.SECONDS)
        .build()

    private data class CachedEntry(
        val segments: List<SponsorSegment>,
        val fetchedAtMs: Long,
    )

    private val cache = ConcurrentHashMap<String, CachedEntry>()

    @Volatile
    var enabled: Boolean = true

    fun fetchSegments(videoId: String): List<SponsorSegment> {
        if (!enabled || videoId.length != 11) return emptyList()
        val now = System.currentTimeMillis()
        cache[videoId]?.let { entry ->
            val ttl = if (entry.segments.isEmpty()) EMPTY_TTL_MS else CACHE_TTL_MS
            if (now - entry.fetchedAtMs < ttl) return entry.segments
        }

        val segments = runCatching {
            val hashPrefix = sha256Hex(videoId).take(4)
            val urlBuilder = "https://sponsor.ajay.app/api/skipSegments/$hashPrefix"
                .toHttpUrl()
                .newBuilder()
            categories.forEach { cat -> urlBuilder.addQueryParameter("category", cat) }
            urlBuilder.addQueryParameter("actionType", "skip")

            val request = Request.Builder()
                .url(urlBuilder.build())
                .header("User-Agent", "Orbitsync/1.0 (Android)")
                .get()
                .build()

            httpClient.newCall(request).execute().use { resp ->
                if (resp.code == 404 || !resp.isSuccessful) {
                    return@use emptyList()
                }
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use emptyList()
                parseSegments(body, videoId)
            }
        }.onFailure { err ->
            Log.d(TAG, "SponsorBlock lookup failed for $videoId: ${err.message}")
        }.getOrDefault(emptyList())

        if (cache.size > 128) cache.clear()
        cache[videoId] = CachedEntry(segments, now)
        if (segments.isNotEmpty()) {
            Log.i(TAG, "Loaded ${segments.size} SponsorBlock segment(s) for $videoId")
        }
        return segments
    }

    fun findSkipTarget(
        segments: List<SponsorSegment>,
        positionMs: Long,
        durationMs: Long,
    ): SponsorSegment? {
        return segments.firstOrNull { seg ->
            positionMs >= seg.startMs &&
                positionMs < seg.endMs - 300L &&
                (durationMs <= 0L || seg.endMs <= durationMs + 500L)
        }
    }

    private fun parseSegments(body: String, videoId: String): List<SponsorSegment> {
        val array = json.parseToJsonElement(body) as? JsonArray ?: return emptyList()
        val videoObj = array.filterIsInstance<JsonObject>().firstOrNull { obj ->
            (obj["videoID"] as? JsonPrimitive)?.contentOrNull == videoId
        } ?: return emptyList()

        val rawSegments = videoObj["segments"] as? JsonArray ?: return emptyList()
        val parsed = rawSegments.mapNotNull { el ->
            val obj = el as? JsonObject ?: return@mapNotNull null
            val category = (obj["category"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
            val actionType = (obj["actionType"] as? JsonPrimitive)?.contentOrNull
            if (actionType != null && actionType != "skip") return@mapNotNull null
            val range = obj["segment"] as? JsonArray ?: return@mapNotNull null
            if (range.size < 2) return@mapNotNull null
            val startSec = (range[0] as? JsonPrimitive)?.doubleOrNull ?: return@mapNotNull null
            val endSec = (range[1] as? JsonPrimitive)?.doubleOrNull ?: return@mapNotNull null
            if (!startSec.isFinite() || !endSec.isFinite() || startSec < 0.0 || endSec <= startSec) {
                return@mapNotNull null
            }
            SponsorSegment(
                startMs = (startSec * 1000.0).toLong(),
                endMs = (endSec * 1000.0).toLong(),
                category = category,
            )
        }.sortedBy { it.startMs }

        // Merge overlapping segments
        val merged = mutableListOf<SponsorSegment>()
        for (seg in parsed) {
            val prev = merged.lastOrNull()
            if (prev != null && seg.startMs <= prev.endMs) {
                merged[merged.lastIndex] = prev.copy(endMs = maxOf(prev.endMs, seg.endMs))
            } else {
                merged += seg
            }
        }
        return merged
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
