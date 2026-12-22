package com.orbitsync.music.data

import android.util.Log
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.HomeShelf
import com.orbitsync.music.domain.SearchBundle
import com.orbitsync.music.domain.SearchFilter
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Direct YouTube Music InnerTube (WEB_REMIX) client:
 * 1. Pure YouTube Music Up Next radio queue (`RDAMVM<videoId>` via `/youtubei/v1/next`, `isAudioOnly = true`)
 *    so Up Next always stays inside music tracks.
 * 2. Categorized YouTube Music Search (`/youtubei/v1/search`) supporting
 *    All, Songs, Video, Album, Artist, Community Playlist, Podcasts, and Episodes,
 *    extracting explicit badges and Top Result.
 */
data class YouTubeAccountProfile(
    val name: String,
    val handle: String,
    val avatarUrl: String,
)

data class YouTubePersonalizedHome(
    val songs: List<Track> = emptyList(),
    val playlists: List<AlbumSummary> = emptyList(),
)

data class YouTubeAccountLibrary(
    val likedTracks: List<Track> = emptyList(),
    val playlists: List<UserPlaylist> = emptyList(),
    val followedArtists: List<ArtistSummary> = emptyList(),
)

sealed class SuggestedEntity {
    data class Song(val track: Track) : SuggestedEntity()
    data class Artist(val artist: ArtistSummary) : SuggestedEntity()
    data class Collection(val album: AlbumSummary) : SuggestedEntity()
}

data class SearchSuggestionsBundle(
    val queries: List<String> = emptyList(),
    val entities: List<SuggestedEntity> = emptyList(),
)

object YouTubeMusicApiClient {
    private const val TAG = "YouTubeMusicApi"
    private const val YTM_ORIGIN = "https://music.youtube.com"
    private const val YTM_API = "https://music.youtube.com/youtubei/v1"
    private const val USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:128.0) Gecko/20100101 Firefox/128.0"

    @Volatile
    var authCookie: String = ""

    private fun extractSapisid(cookie: String): String? {
        if (cookie.isBlank()) return null
        val pairs = cookie.split(";").map { it.trim() }
        for (key in listOf("SAPISID=", "__Secure-3PAPISID=", "__Secure-1PAPISID=")) {
            val found = pairs.firstOrNull { it.startsWith(key) }?.removePrefix(key)?.trim()
            if (!found.isNullOrBlank()) return found
        }
        return null
    }

    private fun buildSapisidHash(cookie: String): String? {
        val sapisid = extractSapisid(cookie) ?: return null
        val ts = System.currentTimeMillis() / 1000L
        val input = "$ts $sapisid $YTM_ORIGIN"
        val digest = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        return "SAPISIDHASH ${ts}_$hex"
    }

    private val json = Json { ignoreUnknownKeys = true }
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private val httpClient = OkHttpClient.Builder()
        .dns(Ipv4FirstDns)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private fun currentClientVersion(): String {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        return "1.${sdf.format(Date())}.01.00"
    }

    private fun post(endpoint: String, extraFields: Map<String, JsonElement>, cookieOverride: String? = null): JsonObject? {
        val region = NewPipeClient.currentRegionCode()
        val lang = NewPipeClient.currentLanguageCode()
        val payload = buildJsonObject {
            putJsonObject("context") {
                putJsonObject("client") {
                    put("clientName", "WEB_REMIX")
                    put("clientVersion", currentClientVersion())
                    put("hl", lang)
                    put("gl", region)
                }
                putJsonObject("user") {}
            }
            extraFields.forEach { (k, v) -> put(k, v) }
        }.toString()

        val activeCookie = (cookieOverride ?: authCookie).trim()
        val reqBuilder = Request.Builder()
            .url("$YTM_API/$endpoint?prettyPrint=false")
            .post(payload.toRequestBody(jsonMediaType))
            .header("User-Agent", USER_AGENT)
            .header("Origin", YTM_ORIGIN)
            .header("Referer", "$YTM_ORIGIN/")
            .header("Content-Type", "application/json")
            .header("X-YouTube-Client-Name", "67")
            .header("X-YouTube-Client-Version", currentClientVersion())

        if (activeCookie.isNotBlank()) {
            reqBuilder.header("Cookie", activeCookie)
            reqBuilder.header("X-Origin", YTM_ORIGIN)
            reqBuilder.header("X-Goog-AuthUser", "0")
            buildSapisidHash(activeCookie)?.let { hash ->
                reqBuilder.header("Authorization", hash)
            }
        }
        val req = reqBuilder.build()

        return runCatching {
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.w(TAG, "YTM $endpoint HTTP ${resp.code}")
                    return@use null
                }
                val text = resp.body?.string().orEmpty()
                if (text.isBlank()) null else json.parseToJsonElement(text).jsonObject
            }
        }.onFailure { err ->
            Log.w(TAG, "YTM $endpoint error: ${err.message}")
        }.getOrNull()
    }

    /**
     * Fetches the signed-in user's YouTube Music profile (name, handle/email, avatar)
     * from `/youtubei/v1/account/account_menu`.
     */
    fun fetchAccountProfile(cookie: String): YouTubeAccountProfile? {
        val root = post("account/account_menu", emptyMap(), cookieOverride = cookie) ?: return null
        val header = findFirstObjectByKey(root, "activeAccountHeaderRenderer") ?: return null
        val name = extractRunsText(header["accountName"])
            .ifBlank { "YouTube Music User" }
        val handle = extractRunsText(header["channelHandle"])
            .ifBlank { extractRunsText(header["email"]) }
        val avatar = header["accountPhoto"]?.jsonObject
            ?.get("thumbnails")?.jsonArray
            ?.lastOrNull()?.jsonObject
            ?.get("url")?.let { (it as? JsonPrimitive)?.contentOrNull }
            .orEmpty()
        return YouTubeAccountProfile(name = name, handle = handle, avatarUrl = avatar)
    }

    private fun findFirstObjectByKey(element: JsonElement?, targetKey: String): JsonObject? {
        when (element) {
            is JsonObject -> {
                element[targetKey]?.let { if (it is JsonObject) return it }
                for (value in element.values) {
                    val found = findFirstObjectByKey(value, targetKey)
                    if (found != null) return found
                }
            }
            is JsonArray -> {
                for (item in element) {
                    val found = findFirstObjectByKey(item, targetKey)
                    if (found != null) return found
                }
            }
            else -> Unit
        }
        return null
    }

    private fun extractRunsText(element: JsonElement?): String {
        val obj = element as? JsonObject ?: return ""
        obj["simpleText"]?.let { (it as? JsonPrimitive)?.contentOrNull }?.let { if (it.isNotBlank()) return it }
        val runs = obj["runs"] as? JsonArray ?: return ""
        return runs.mapNotNull { (it as? JsonObject)?.get("text")?.let { p -> (p as? JsonPrimitive)?.contentOrNull } }
            .joinToString("")
            .trim()
    }

    /**
     * Fetches YouTube Music's official Up Next / Radio playlist (`RDAMVM<videoId>`)
     * using `isAudioOnly = true` and `MUSIC_VIDEO_TYPE_ATV` so the queue contains
     * pure YouTube Music audio tracks related to the selected song.
     */
    fun getWatchPlaylist(videoId: String, limit: Int = 25): List<Track> {
        if (videoId.isBlank()) return emptyList()
        val watchConfig = buildJsonObject {
            putJsonObject("watchEndpointMusicConfig") {
                put("hasPersistentPlaylistPanel", true)
                put("musicVideoType", "MUSIC_VIDEO_TYPE_ATV")
            }
        }
        val root = post(
            endpoint = "next",
            extraFields = mapOf(
                "enablePersistentPlaylistPanel" to JsonPrimitive(true),
                "isAudioOnly" to JsonPrimitive(true),
                "tunerSettingValue" to JsonPrimitive("AUTOMIX_SETTING_NORMAL"),
                "videoId" to JsonPrimitive(videoId),
                "playlistId" to JsonPrimitive("RDAMVM$videoId"),
                "watchEndpointMusicSupportedConfigs" to watchConfig,
            ),
        ) ?: return emptyList()

        val tabs = root
            .obj("contents")
            ?.obj("singleColumnMusicWatchNextResultsRenderer")
            ?.obj("tabbedRenderer")
            ?.obj("watchNextTabbedResultsRenderer")
            ?.arr("tabs")
            ?: return emptyList()

        val firstTabContent = tabs.firstOrNull()
            ?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?: return emptyList()

        val contents = firstTabContent
            .obj("musicQueueRenderer")
            ?.obj("content")
            ?.obj("playlistPanelRenderer")
            ?.arr("contents")
            ?: return emptyList()

        val tracks = mutableListOf<Track>()
        for (el in contents) {
            val itemObj = el.asObj() ?: continue
            // Unwrap wrapper renderer — primaryRenderer is the ATV audio track in YouTube Music!
            val panelRenderer = itemObj.obj("playlistPanelVideoWrapperRenderer")
                ?.obj("primaryRenderer")
                ?.obj("playlistPanelVideoRenderer")
                ?: itemObj.obj("playlistPanelVideoRenderer")
                ?: continue

            if (panelRenderer.containsKey("unplayableText")) continue

            val id = panelRenderer.str("videoId").orEmpty()
            if (id.isBlank() || id == videoId) continue

            val title = panelRenderer.runsText("title")
            if (title.isBlank()) continue

            val duration = panelRenderer.runsText("lengthText")
            val bylineRuns = panelRenderer.obj("longBylineText")?.arr("runs")
                ?: panelRenderer.obj("shortBylineText")?.arr("runs")
                ?: JsonArray(emptyList())
            val parsedByline = parseSubtitleMeta(bylineRuns, skipFirst = false)
            val fallbackShort = panelRenderer.runsText("shortBylineText").replace(" - Topic", "", ignoreCase = true).trim()
            val artist = parsedByline.artist.ifBlank { fallbackShort }.ifBlank { "Unknown Artist" }
            val artistUrl = parsedByline.artistUrl
            val album = parsedByline.album

            val thumb = bestThumbnail(panelRenderer.obj("thumbnail")?.arr("thumbnails"), square = true)
            val isExplicit = hasExplicitBadge(panelRenderer.arr("badges"))
            val videoType = panelRenderer.obj("navigationEndpoint")
                ?.obj("watchEndpoint")
                ?.obj("watchEndpointMusicSupportedConfigs")
                ?.obj("watchEndpointMusicConfig")
                ?.str("musicVideoType")
                .orEmpty()

            tracks.add(
                Track(
                    id = id,
                    title = title,
                    artist = artist.replace(" - Topic", "", ignoreCase = true).trim(),
                    album = album,
                    duration = duration,
                    artworkSeed = id.hashCode().toLong().and(0x7FFFFFFF),
                    streamUri = "",
                    artworkUrl = thumb,
                    artistUrl = artistUrl,
                    isExplicit = isExplicit,
                    isVideo = videoType == "MUSIC_VIDEO_TYPE_OMV" || videoType == "MUSIC_VIDEO_TYPE_UGC",
                ),
            )
            if (tracks.size >= limit) break
        }
        Log.i(TAG, "YTM Up Next for $videoId returned ${tracks.size} YouTube Music tracks")
        return tracks.distinctBy(Track::id)
    }

    /**
     * Fetches YouTube Music search suggestions directly from `/youtubei/v1/music/get_search_suggestions`,
     * returning BOTH text query completions AND direct rich entity matches (Artists, Songs, Albums, Playlists)
     * in a single fast call.
     */
    fun getRichSearchSuggestions(query: String): SearchSuggestionsBundle {
        if (query.isBlank()) return SearchSuggestionsBundle()
        val root = post(
            endpoint = "music/get_search_suggestions",
            extraFields = mapOf("input" to JsonPrimitive(query)),
        ) ?: return SearchSuggestionsBundle()

        val sections = root.arr("contents") ?: return SearchSuggestionsBundle()
        val textQueries = mutableListOf<String>()
        val entities = mutableListOf<SuggestedEntity>()

        for (sec in sections) {
            val items = sec.asObj()?.obj("searchSuggestionsSectionRenderer")?.arr("contents") ?: continue
            for (item in items) {
                val obj = item.asObj() ?: continue
                val textRenderer = obj.obj("searchSuggestionRenderer") ?: obj.obj("historySuggestionRenderer")
                if (textRenderer != null) {
                    val q = textRenderer.obj("navigationEndpoint")?.obj("searchEndpoint")?.str("query")
                        ?: textRenderer.runsText("suggestion")
                    if (q.isNotBlank()) textQueries.add(q.trim())
                    continue
                }
                obj.obj("musicResponsiveListItemRenderer")?.let { entityObj ->
                    parseSuggestedEntity(entityObj)?.let { entities += it }
                }
            }
        }
        return SearchSuggestionsBundle(
            queries = textQueries.distinct().take(6),
            entities = entities.take(6),
        )
    }

    private fun parseSuggestedEntity(item: JsonObject): SuggestedEntity? {
        val cols = item.arr("flexColumns").orEmpty()
        val title = cols.getOrNull(0)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.runsText("text").orEmpty().trim()
        if (title.isBlank()) return null

        val subObj = cols.getOrNull(1)?.asObj()?.obj("musicResponsiveListItemFlexColumnRenderer")
        val subRuns = subObj?.obj("text")?.arr("runs") ?: JsonArray(emptyList())
        val fullSub = runsToString(subRuns).trim()
        val thumb = item.obj("thumbnail")
            ?.obj("musicThumbnailRenderer")
            ?.obj("thumbnail")
            ?.arr("thumbnails")
            ?.lastOrNull()?.asObj()?.str("url")
        val nav = item.obj("navigationEndpoint")
        val browseId = nav?.obj("browseEndpoint")?.str("browseId").orEmpty()
        val videoId = item.obj("playlistItemData")?.str("videoId")
            ?: nav?.obj("watchEndpoint")?.str("videoId")
            ?: item.obj("overlay")?.obj("musicItemThumbnailOverlayRenderer")
                ?.obj("content")?.obj("musicPlayButtonRenderer")
                ?.obj("playNavigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
            ?: ""

        // 1. Direct Artist match (e.g. "Bruno Mars · 574M monthly audience")
        if (browseId.startsWith("UC")) {
            val subText = fullSub
                .removePrefix("Artist • ")
                .removePrefix("Artist · ")
                .trim()
            return SuggestedEntity.Artist(
                ArtistSummary(
                    id = browseId,
                    name = title,
                    url = browseId,
                    avatarUrl = thumb,
                    subscriberText = subText,
                ),
            )
        }

        // 2. Direct Song / Video match (e.g. "Risk It All · Song · Bruno Mars · 503M plays · The Romantic")
        if (videoId.isNotBlank()) {
            val parts = fullSub.split("•", "·").map { it.trim() }.filter { it.isNotBlank() }
            val isVideo = parts.firstOrNull()?.equals("Video", ignoreCase = true) == true
            val artistRun = subRuns.firstOrNull { r ->
                r.asObj()?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId").orEmpty().startsWith("UC")
            }?.asObj()
            val artistName = artistRun?.str("text")
                ?: parts.firstOrNull { p ->
                    !p.equals("Song", true) && !p.equals("Video", true) && !p.contains("plays", true) && !p.contains("views", true)
                }
                ?: "YouTube Music"
            val artistUrl = artistRun?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
            val isExplicit = hasExplicitBadge(item.arr("badges"))
            return SuggestedEntity.Song(
                Track(
                    id = videoId,
                    title = title,
                    artist = artistName,
                    artworkSeed = kotlin.math.abs(videoId.hashCode().toLong()),
                    artworkUrl = thumb,
                    artistUrl = artistUrl,
                    isExplicit = isExplicit,
                    isVideo = isVideo,
                    subtitleMeta = fullSub.replace(" • ", " · "),
                ),
            )
        }

        // 3. Direct Album / Playlist match
        if (browseId.startsWith("MPRE") || browseId.startsWith("VL") || browseId.startsWith("PL") || browseId.startsWith("OLAK")) {
            val isPl = browseId.startsWith("VL") || browseId.startsWith("PL")
            val cleanSub = fullSub.replace(" • ", " · ")
            return SuggestedEntity.Collection(
                AlbumSummary(
                    id = browseId,
                    title = title,
                    artist = cleanSub.ifBlank { "YouTube Music" },
                    url = if (isPl) "https://music.youtube.com/playlist?list=${browseId.removePrefix("VL")}" else "https://music.youtube.com/browse/$browseId",
                    artworkUrl = thumb,
                    subtitle = cleanSub,
                    isPlaylist = isPl,
                ),
            )
        }
        return null
    }

    fun getSearchSuggestions(query: String): List<String> = getRichSearchSuggestions(query).queries

    private val searchPool = Executors.newFixedThreadPool(4)

    /**
     * Categorized YouTube Music search supporting all 8 tabs:
     * All, Song, Video, Albums, Artist, Community Playlist, Podcast, Episode.
     *
     * When [filter] is [SearchFilter.ALL], runs parallel backfill queries for any
     * missing categories (e.g. Video, Community Playlist, Podcast, Episode) so the
     * All view always displays the complete overall content.
     */
    fun search(query: String, filter: SearchFilter = SearchFilter.ALL): SearchBundle {
        if (query.isBlank()) return SearchBundle()
        val base = searchSingle(query, filter)
        if (filter != SearchFilter.ALL) return base

        // Fast path: return single InnerTube ALL response immediately (~350ms) instead of
        // blocking 6s on 6 extra category calls. Only backfill Songs if empty.
        if (base.tracks.isNotEmpty()) return base

        val fallbackSongs = runCatching { searchSingle(query, SearchFilter.SONGS).tracks }
            .getOrDefault(emptyList())
        return base.copy(tracks = fallbackSongs)
    }

    private fun searchSingle(query: String, filter: SearchFilter): SearchBundle {
        if (query.isBlank()) return SearchBundle()
        val params = filterToParams(filter)
        val extra = mutableMapOf<String, JsonElement>("query" to JsonPrimitive(query))
        if (params != null) {
            extra["params"] = JsonPrimitive(params)
        }
        val root = post("search", extra) ?: return SearchBundle()

        val sectionList = root.obj("contents")
            ?.obj("tabbedSearchResultsRenderer")
            ?.arr("tabs")
            ?.firstOrNull()
            ?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?.obj("sectionListRenderer")
            ?.arr("contents")
            ?: root.obj("contents")?.obj("sectionListRenderer")?.arr("contents")
            ?: return SearchBundle()

        var topTrack: Track? = null
        var topArtist: ArtistSummary? = null
        var topAlbum: AlbumSummary? = null
        val songs = mutableListOf<Track>()
        val videos = mutableListOf<Track>()
        val albums = mutableListOf<AlbumSummary>()
        val artists = mutableListOf<ArtistSummary>()
        val playlists = mutableListOf<AlbumSummary>()
        val podcasts = mutableListOf<AlbumSummary>()
        val episodes = mutableListOf<Track>()

        for (secEl in sectionList) {
            val secObj = secEl.asObj() ?: continue

            // 1. Top Result Card (`musicCardShelfRenderer`)
            secObj.obj("musicCardShelfRenderer")?.let { card ->
                val title = card.runsText("title")
                val subtitleRuns = card.obj("subtitle")?.arr("runs") ?: JsonArray(emptyList())
                val subtitleText = runsToString(subtitleRuns)
                val typeHint = subtitleRuns.firstOrNull()?.asObj()?.str("text").orEmpty().lowercase(Locale.US)
                val thumb = bestThumbnail(
                    card.obj("thumbnail")?.obj("musicThumbnailRenderer")?.obj("thumbnail")?.arr("thumbnails"),
                    square = typeHint != "video",
                )
                val onTap = card.obj("onTap")
                val videoId = onTap?.obj("watchEndpoint")?.str("videoId")
                    ?: card.obj("title")?.arr("runs")?.firstOrNull()?.asObj()?.obj("navigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
                val browseId = onTap?.obj("browseEndpoint")?.str("browseId")
                    ?: card.obj("title")?.arr("runs")?.firstOrNull()?.asObj()?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
                val isExplicit = hasExplicitBadge(card.arr("subtitleBadges"))

                when {
                    !videoId.isNullOrBlank() && title.isNotBlank() -> {
                        val parsed = parseSubtitleMeta(subtitleRuns)
                        topTrack = Track(
                            id = videoId,
                            title = title,
                            artist = parsed.artist.ifBlank { "Unknown Artist" },
                            duration = parsed.duration,
                            artworkSeed = videoId.hashCode().toLong().and(0x7FFFFFFF),
                            artworkUrl = thumb,
                            artistUrl = parsed.artistUrl,
                            isExplicit = isExplicit,
                            isVideo = typeHint == "video",
                            subtitleMeta = subtitleText,
                        )
                    }
                    typeHint.contains("artist") && title.isNotBlank() -> {
                        topArtist = ArtistSummary(
                            id = browseId ?: title.lowercase(Locale.US),
                            name = title,
                            url = browseId?.let { "https://music.youtube.com/channel/$it" },
                            avatarUrl = thumb,
                            subscriberText = subtitleText,
                        )
                    }
                    !browseId.isNullOrBlank() && title.isNotBlank() -> {
                        val playlistId = card.arr("buttons")?.firstOrNull()?.asObj()
                            ?.obj("buttonRenderer")?.obj("command")?.obj("watchPlaylistEndpoint")?.str("playlistId")
                            ?: browseId.removePrefix("VL")
                        val parsed = parseSubtitleMeta(subtitleRuns)
                        topAlbum = AlbumSummary(
                            id = browseId,
                            title = title,
                            artist = parsed.artist,
                            url = "https://music.youtube.com/playlist?list=$playlistId",
                            artworkUrl = thumb,
                            subtitle = subtitleText,
                            isExplicit = isExplicit,
                            isPlaylist = typeHint.contains("playlist"),
                        )
                    }
                }

                // Parse nested items inside Top Result card — inherit card's artist when YTM omits it on nested song rows
                val cardFallbackArtist = topArtist?.name ?: topAlbum?.artist ?: topTrack?.artist?.takeIf { it != "Unknown Artist" }.orEmpty()
                val cardFallbackArtistUrl = topArtist?.url ?: topTrack?.artistUrl
                card.arr("contents")?.forEach { inner ->
                    inner.asObj()?.obj("musicResponsiveListItemRenderer")?.let { item ->
                        classifyAndAddItem(
                            item = item,
                            categoryHint = "",
                            filter = filter,
                            fallbackArtist = cardFallbackArtist,
                            fallbackArtistUrl = cardFallbackArtistUrl,
                            songs = songs,
                            videos = videos,
                            albums = albums,
                            artists = artists,
                            playlists = playlists,
                            podcasts = podcasts,
                            episodes = episodes,
                        )
                    }
                }
            }

            // 2. Categorized Shelves (`musicShelfRenderer`)
            secObj.obj("musicShelfRenderer")?.let { shelf ->
                val categoryTitle = shelf.runsText("title").lowercase(Locale.US)
                val items = shelf.arr("contents") ?: JsonArray(emptyList())
                val shelfFallbackArtist = topArtist?.name.orEmpty()
                val shelfFallbackArtistUrl = topArtist?.url
                for (itemEl in items) {
                    val mrlir = itemEl.asObj()?.obj("musicResponsiveListItemRenderer") ?: continue
                    classifyAndAddItem(
                        item = mrlir,
                        categoryHint = categoryTitle,
                        filter = filter,
                        fallbackArtist = shelfFallbackArtist,
                        fallbackArtistUrl = shelfFallbackArtistUrl,
                        songs = songs,
                        videos = videos,
                        albums = albums,
                        artists = artists,
                        playlists = playlists,
                        podcasts = podcasts,
                        episodes = episodes,
                    )
                }
            }
        }

        return SearchBundle(
            topResultTrack = topTrack,
            topResultArtist = topArtist,
            topResultAlbum = topAlbum,
            tracks = songs.distinctBy(Track::id),
            videos = videos.distinctBy(Track::id),
            albums = albums.distinctBy(AlbumSummary::id),
            artists = artists.distinctBy(ArtistSummary::id),
            playlists = playlists.distinctBy(AlbumSummary::id),
            podcasts = podcasts.distinctBy(AlbumSummary::id),
            episodes = episodes.distinctBy(Track::id),
        )
    }

    private fun classifyAndAddItem(
        item: JsonObject,
        categoryHint: String,
        filter: SearchFilter,
        fallbackArtist: String = "",
        fallbackArtistUrl: String? = null,
        songs: MutableList<Track>,
        videos: MutableList<Track>,
        albums: MutableList<AlbumSummary>,
        artists: MutableList<ArtistSummary>,
        playlists: MutableList<AlbumSummary>,
        podcasts: MutableList<AlbumSummary>,
        episodes: MutableList<Track>,
    ) {
        val flexColumns = item.arr("flexColumns") ?: return
        val titleRuns = flexColumns.getOrNull(0)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")?.arr("runs") ?: return
        val title = runsToString(titleRuns).trim()
        if (title.isBlank()) return

        val subRunsList = mutableListOf<JsonElement>()
        for (colIdx in 1 until flexColumns.size) {
            val colRuns = flexColumns[colIdx].asObj()
                ?.obj("musicResponsiveListItemFlexColumnRenderer")
                ?.obj("text")?.arr("runs")
            if (colRuns != null) subRunsList.addAll(colRuns)
        }
        item.arr("fixedColumns")?.forEach { fc ->
            val fcRuns = fc.asObj()
                ?.obj("musicResponsiveListItemFixedColumnRenderer")
                ?.obj("text")?.arr("runs")
            if (fcRuns != null) subRunsList.addAll(fcRuns)
        }
        val subRuns = JsonArray(subRunsList)
        val subText = runsToString(subRuns).trim()

        val playEndpoint = item.obj("overlay")
            ?.obj("musicItemThumbnailOverlayRenderer")
            ?.obj("content")
            ?.obj("musicPlayButtonRenderer")
            ?.obj("playNavigationEndpoint")

        val videoId = playEndpoint?.obj("watchEndpoint")?.str("videoId")
            ?: titleRuns.firstOrNull()?.asObj()?.obj("navigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
            ?: item.obj("playlistItemData")?.str("videoId")

        val videoType = playEndpoint?.obj("watchEndpoint")
            ?.obj("watchEndpointMusicSupportedConfigs")
            ?.obj("watchEndpointMusicConfig")
            ?.str("musicVideoType")
            .orEmpty()

        val navBrowseId = item.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
            ?: titleRuns.firstOrNull()?.asObj()?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
        val playPlaylistId = playEndpoint?.obj("watchPlaylistEndpoint")?.str("playlistId")
            ?: playEndpoint?.obj("watchEndpoint")?.str("playlistId")

        val isExplicit = hasExplicitBadge(item.arr("badges"))
        val rawThumbs = item.obj("thumbnail")?.obj("musicThumbnailRenderer")?.obj("thumbnail")?.arr("thumbnails")

        // Determine target bucket based on explicit filter, shelf category, videoType, or browseId prefix
        val bucket = when {
            filter == SearchFilter.SONGS -> "song"
            filter == SearchFilter.VIDEO -> "video"
            filter == SearchFilter.ALBUMS -> "album"
            filter == SearchFilter.ARTIST -> "artist"
            filter == SearchFilter.COMMUNITY_PLAYLIST -> "playlist"
            filter == SearchFilter.PODCASTS -> "podcast"
            filter == SearchFilter.EPISODES -> "episode"
            categoryHint.contains("song") -> "song"
            categoryHint.contains("video") -> "video"
            categoryHint.contains("album") -> "album"
            categoryHint.contains("artist") -> "artist"
            categoryHint.contains("playlist") -> "playlist"
            categoryHint.contains("podcast") -> "podcast"
            categoryHint.contains("episode") -> "episode"
            videoType == "MUSIC_VIDEO_TYPE_ATV" -> "song"
            videoType == "MUSIC_VIDEO_TYPE_PODCAST_EPISODE" -> "episode"
            videoType == "MUSIC_VIDEO_TYPE_OMV" || videoType == "MUSIC_VIDEO_TYPE_UGC" -> "video"
            navBrowseId != null && (navBrowseId.startsWith("UC") || navBrowseId.startsWith("MPLA")) -> "artist"
            navBrowseId != null && navBrowseId.startsWith("MPRE") -> "album"
            navBrowseId != null && navBrowseId.startsWith("MPSP") -> "podcast"
            navBrowseId != null && navBrowseId.startsWith("VL") -> "playlist"
            !videoId.isNullOrBlank() -> "song"
            else -> return
        }

        when (bucket) {
            "song" -> {
                val id = videoId ?: return
                val parsed = parseSubtitleMeta(subRuns)
                songs.add(
                    Track(
                        id = id,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist }.ifBlank { "Unknown Artist" },
                        album = parsed.album,
                        duration = parsed.duration,
                        artworkSeed = id.hashCode().toLong().and(0x7FFFFFFF),
                        artworkUrl = bestThumbnail(rawThumbs, square = true),
                        artistUrl = parsed.artistUrl ?: fallbackArtistUrl,
                        isExplicit = isExplicit,
                        isVideo = false,
                        subtitleMeta = parsed.viewsOrMeta,
                    ),
                )
            }
            "video" -> {
                val id = videoId ?: return
                val parsed = parseSubtitleMeta(subRuns)
                videos.add(
                    Track(
                        id = id,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist }.ifBlank { "Unknown Artist" },
                        duration = parsed.duration,
                        artworkSeed = id.hashCode().toLong().and(0x7FFFFFFF),
                        artworkUrl = bestThumbnail(rawThumbs, square = false) ?: "https://i.ytimg.com/vi/$id/hqdefault.jpg",
                        artistUrl = parsed.artistUrl ?: fallbackArtistUrl,
                        isExplicit = isExplicit,
                        isVideo = true,
                        subtitleMeta = parsed.viewsOrMeta,
                    ),
                )
            }
            "episode" -> {
                val id = videoId ?: return
                val parsed = parseSubtitleMeta(subRuns)
                episodes.add(
                    Track(
                        id = id,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist }.ifBlank { subText.ifBlank { "Podcast" } },
                        duration = parsed.duration,
                        artworkSeed = id.hashCode().toLong().and(0x7FFFFFFF),
                        artworkUrl = bestThumbnail(rawThumbs, square = true),
                        artistUrl = parsed.artistUrl ?: fallbackArtistUrl,
                        isExplicit = isExplicit,
                        isVideo = false,
                        subtitleMeta = parsed.viewsOrMeta,
                    ),
                )
            }
            "album" -> {
                val plId = playPlaylistId ?: navBrowseId?.removePrefix("VL") ?: return
                val url = if (plId.startsWith("PL") || plId.startsWith("OL")) {
                    "https://music.youtube.com/playlist?list=$plId"
                } else {
                    "https://music.youtube.com/browse/$plId"
                }
                val parsed = parseSubtitleMeta(subRuns)
                albums.add(
                    AlbumSummary(
                        id = navBrowseId ?: plId,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist },
                        url = url,
                        artworkUrl = bestThumbnail(rawThumbs, square = true),
                        subtitle = subText,
                        isExplicit = isExplicit,
                        isPlaylist = false,
                    ),
                )
            }
            "playlist" -> {
                val plId = playPlaylistId ?: navBrowseId?.removePrefix("VL") ?: return
                val parsed = parseSubtitleMeta(subRuns)
                playlists.add(
                    AlbumSummary(
                        id = navBrowseId ?: plId,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist }.ifBlank { subText },
                        url = "https://music.youtube.com/playlist?list=$plId",
                        artworkUrl = bestThumbnail(rawThumbs, square = true),
                        subtitle = subText,
                        isPlaylist = true,
                    ),
                )
            }
            "podcast" -> {
                val plId = playPlaylistId ?: navBrowseId?.removePrefix("MPSP") ?: return
                val parsed = parseSubtitleMeta(subRuns)
                podcasts.add(
                    AlbumSummary(
                        id = navBrowseId ?: plId,
                        title = title,
                        artist = parsed.artist.ifBlank { fallbackArtist }.ifBlank { subText },
                        url = "https://music.youtube.com/playlist?list=$plId",
                        artworkUrl = bestThumbnail(rawThumbs, square = true),
                        subtitle = subText,
                        isPlaylist = true,
                    ),
                )
            }
            "artist" -> {
                artists.add(
                    ArtistSummary(
                        id = navBrowseId ?: title.lowercase(Locale.US),
                        name = title,
                        url = navBrowseId?.let { "https://music.youtube.com/channel/$it" },
                        avatarUrl = bestThumbnail(rawThumbs, square = true),
                        subscriberText = subText.ifBlank { "Artist" },
                    ),
                )
            }
        }
    }

    private fun filterToParams(filter: SearchFilter): String? = when (filter) {
        SearchFilter.ALL -> null
        SearchFilter.SONGS -> "EgWKAQIIAWoMEA4QChADEAQQCRAF"
        SearchFilter.VIDEO -> "EgWKAQIQAWoMEA4QChADEAQQCRAF"
        SearchFilter.ALBUMS -> "EgWKAQIYAWoMEA4QChADEAQQCRAF"
        SearchFilter.ARTIST -> "EgWKAQIgAWoMEA4QChADEAQQCRAF"
        SearchFilter.COMMUNITY_PLAYLIST -> "EgeKAQQoAEABagwQDhAKEAMQBBAJEAU%3D"
        SearchFilter.PODCASTS -> "EgWKAQJQAWoMEA4QChADEAQQCRAF"
        SearchFilter.EPISODES -> "EgWKAQJIAWoMEA4QChADEAQQCRAF"
    }

    private data class ParsedSubtitle(
        val artist: String = "",
        val artistUrl: String? = null,
        val album: String = "",
        val duration: String = "",
        val viewsOrMeta: String = "",
    )

    private val typeLabels = setOf(
        "song", "video", "album", "single", "ep", "playlist", "podcast", "episode", "artist", "profile",
    )
    private val playsOrViewsRegex = Regex("^\\d[\\d.,]*[KMBkmb]?\\s+(plays?|views?|songs?|episodes?|subscribers?).*$", RegexOption.IGNORE_CASE)

    private fun parseSubtitleMeta(runs: JsonArray, skipFirst: Boolean = false): ParsedSubtitle {
        val parts = runs.mapNotNull { it.asObj() }.filter { obj ->
            val t = obj.str("text").orEmpty().trim()
            t.isNotBlank() && t != "•" && t != "·" && t != "&" && t != "," && t != "-"
        }
        val firstLower = parts.firstOrNull()?.str("text").orEmpty().trim().lowercase(Locale.US)
        val shouldSkip = (skipFirst || firstLower in typeLabels) && parts.size > 1
        val slice = if (shouldSkip) parts.drop(1) else parts

        val artists = mutableListOf<String>()
        var artistUrl: String? = null
        var album = ""
        var duration = ""
        val metaPieces = mutableListOf<String>()
        val fallbackTexts = mutableListOf<String>()

        for (obj in slice) {
            val text = obj.str("text").orEmpty().trim()
            val lower = text.lowercase(Locale.US)
            if (lower in typeLabels) continue

            val browseId = obj.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
            val pageType = obj.obj("navigationEndpoint")?.obj("browseEndpoint")
                ?.obj("browseEndpointContextSupportedConfigs")
                ?.obj("browseEndpointContextMusicConfig")
                ?.str("pageType")

            when {
                text.matches(Regex("^\\d+:\\d{2}(:\\d{2})?$")) -> duration = text
                playsOrViewsRegex.matches(text) -> metaPieces.add(text)
                text.matches(Regex("^\\d{4}$")) -> metaPieces.add(text)
                pageType == "MUSIC_PAGE_TYPE_ARTIST" || (browseId != null && (browseId.startsWith("UC") || browseId.startsWith("MPLA"))) -> {
                    val cleaned = text.replace(" - Topic", "", ignoreCase = true).trim()
                    if (cleaned.isNotBlank() && cleaned !in artists) artists.add(cleaned)
                    if (artistUrl == null && browseId != null) {
                        artistUrl = "https://music.youtube.com/channel/$browseId"
                    }
                }
                pageType == "MUSIC_PAGE_TYPE_ALBUM" || (browseId != null && browseId.startsWith("MPRE")) -> {
                    if (album.isBlank()) album = text
                }
                else -> {
                    val cleaned = text.replace(" - Topic", "", ignoreCase = true).trim()
                    if (cleaned.isNotBlank()) fallbackTexts.add(cleaned)
                }
            }
        }

        val finalArtist = when {
            artists.isNotEmpty() -> artists.joinToString(", ")
            fallbackTexts.isNotEmpty() -> fallbackTexts.first()
            album.isNotBlank() -> album
            else -> ""
        }

        return ParsedSubtitle(
            artist = finalArtist,
            artistUrl = artistUrl,
            album = album,
            duration = duration,
            viewsOrMeta = metaPieces.distinct().joinToString(" · "),
        )
    }

    private fun bestThumbnail(arr: JsonArray?, square: Boolean): String? {
        if (arr == null || arr.isEmpty()) return null
        val bestUrl = arr.mapNotNull { it.asObj() }
            .maxByOrNull { (it["width"] as? JsonPrimitive)?.intOrNull ?: 0 }
            ?.str("url")
            ?.takeIf { it.isNotBlank() }
            ?: return null
        return if (square) {
            bestUrl.replace(Regex("=w\\d+-h\\d+"), "=w544-h544")
        } else {
            bestUrl
        }
    }

    private fun hasExplicitBadge(badges: JsonArray?): Boolean {
        if (badges == null) return false
        return badges.any { el ->
            val iconType = el.asObj()
                ?.obj("musicInlineBadgeRenderer")
                ?.obj("icon")
                ?.str("iconType")
            iconType.equals("MUSIC_EXPLICIT_BADGE", ignoreCase = true)
        }
    }

    /**
     * Direct InnerTube `/youtubei/v1/player` audio stream resolver using non-ciphered mobile/VR clients
     * (`ANDROID_VR` -> `IOS` -> `ANDROID_MUSIC`). Fast, reliable fallback when SABR or NewPipe fails.
     */
    fun resolveAudioStreamDirect(
        videoId: String,
        quality: StreamQuality = StreamQuality.HIGH,
    ): ResolvedAudioStream? {
        data class ClientSpec(
            val name: String,
            val version: String,
            val userAgent: String,
            val clientNameId: String,
            val osName: String,
            val osVersion: String,
            val deviceMake: String = "",
            val deviceModel: String = "",
        )

        val clients = listOf(
            ClientSpec(
                name = "IOS",
                version = "20.10.4",
                userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
                clientNameId = "5",
                osName = "iOS",
                osVersion = "18.3.2.22D82",
                deviceMake = "Apple",
                deviceModel = "iPhone16,2",
            ),
            ClientSpec(
                name = "ANDROID_VR",
                version = "1.60.19",
                userAgent = "com.google.android.apps.youtube.vr.oculus/1.60.19 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
                clientNameId = "28",
                osName = "Android",
                osVersion = "12L",
                deviceMake = "Oculus",
                deviceModel = "Quest 3",
            ),
            ClientSpec(
                name = "ANDROID_MUSIC",
                version = "8.10.52",
                userAgent = "com.google.android.apps.youtube.music/8.10.52 (Linux; U; Android 14; Pixel 8 Build/AP2A.240905.003) gzip",
                clientNameId = "21",
                osName = "Android",
                osVersion = "14",
                deviceMake = "Google",
                deviceModel = "Pixel 8",
            ),
        )

        for (spec in clients) {
            val result = runCatching {
                val payload = buildJsonObject {
                    put("videoId", JsonPrimitive(videoId))
                    put("contentCheckOk", JsonPrimitive(true))
                    put("racyCheckOk", JsonPrimitive(true))
                    putJsonObject("context") {
                        putJsonObject("client") {
                            put("clientName", JsonPrimitive(spec.name))
                            put("clientVersion", JsonPrimitive(spec.version))
                            put("osName", JsonPrimitive(spec.osName))
                            put("osVersion", JsonPrimitive(spec.osVersion))
                            if (spec.deviceMake.isNotBlank()) put("deviceMake", JsonPrimitive(spec.deviceMake))
                            if (spec.deviceModel.isNotBlank()) put("deviceModel", JsonPrimitive(spec.deviceModel))
                            put("hl", JsonPrimitive("en"))
                            put("gl", JsonPrimitive("US"))
                        }
                    }
                }
                val req = Request.Builder()
                    .url("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .header("User-Agent", spec.userAgent)
                    .header("X-YouTube-Client-Name", spec.clientNameId)
                    .header("X-YouTube-Client-Version", spec.version)
                    .header("Origin", "https://www.youtube.com")
                    .header("Content-Type", "application/json")
                    .build()

                val body = httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@runCatching null
                    resp.body?.string()
                } ?: return@runCatching null

                val root = json.parseToJsonElement(body).asObj() ?: return@runCatching null
                val status = root.obj("playabilityStatus")?.str("status").orEmpty()
                if (status != "OK") {
                    Log.w(TAG, "Direct player (${spec.name}) status=$status for $videoId")
                    return@runCatching null
                }

                val streamingData = root.obj("streamingData") ?: return@runCatching null
                val adaptive = streamingData.arr("adaptiveFormats").orEmpty()
                data class AudioCandidate(val url: String, val mime: String, val bitrate: Int, val contentLength: Long?)

                val candidates = adaptive.mapNotNull { el ->
                    val obj = el.asObj() ?: return@mapNotNull null
                    val mime = obj.str("mimeType").orEmpty()
                    if (!mime.startsWith("audio/", ignoreCase = true)) return@mapNotNull null
                    val url = obj.str("url")?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    val bitrate = (obj["bitrate"] as? JsonPrimitive)?.intOrNull
                        ?: (obj["averageBitrate"] as? JsonPrimitive)?.intOrNull
                        ?: 0
                    val contentLen = obj.str("contentLength")?.toLongOrNull()
                    AudioCandidate(url = url, mime = mime.substringBefore(';'), bitrate = bitrate, contentLength = contentLen)
                }

                if (candidates.isNotEmpty()) {
                    // Prefer mp4a/aac or opus cleanly sorted by bitrate
                    val sorted = candidates.sortedBy { it.bitrate }
                    val chosen = when (quality) {
                        StreamQuality.LOW -> sorted.first()
                        StreamQuality.MEDIUM -> sorted[sorted.size / 2]
                        StreamQuality.HIGH -> sorted.last()
                    }
                    Log.i(TAG, "Resolved $videoId via direct ${spec.name} (${chosen.mime}, ${chosen.bitrate / 1000} kbps)")
                    return@runCatching ResolvedAudioStream(
                        videoId = videoId,
                        uri = chosen.url,
                        headers = mapOf("User-Agent" to spec.userAgent),
                        mimeType = chosen.mime,
                        bitrate = chosen.bitrate.takeIf { it > 0 },
                        contentLengthBytes = chosen.contentLength,
                    )
                }

                val hls = streamingData.str("hlsManifestUrl")?.takeIf { it.isNotBlank() }
                if (hls != null) {
                    Log.i(TAG, "Resolved $videoId via direct ${spec.name} HLS")
                    return@runCatching ResolvedAudioStream(
                        videoId = videoId,
                        uri = hls,
                        headers = mapOf("User-Agent" to spec.userAgent),
                        mimeType = "application/x-mpegURL",
                    )
                }
                null
            }.onFailure { err ->
                Log.w(TAG, "Direct player (${spec.name}) failed for $videoId: ${err.message}")
            }.getOrNull()

            if (result != null) return result
        }
        return null
    }

    /**
     * Fetches the live YouTube Music Home shelves (`FEmusic_home` + continuation) tailored
     * to the user's region (`gl`/`hl`) and YouTube Music account (or local top artists when signed out).
     * Returns shelves with exact YouTube Music straplines (e.g. "THE HITS OF 2026"), titles
     * ("This year in music", "Christmas Hits", "Featured playlists for you"), playlists, and songs.
     */
    fun fetchHomeShelves(topLocalArtists: List<String> = emptyList()): List<HomeShelf> {
        val shelves = mutableListOf<HomeShelf>()
        val root = post("browse", mapOf("browseId" to JsonPrimitive("FEmusic_home"))) ?: return emptyList()

        val sectionListObj = root.obj("contents")
            ?.obj("singleColumnBrowseResultsRenderer")
            ?.arr("tabs")
            ?.firstOrNull()?.asObj()
            ?.obj("tabRenderer")
            ?.obj("content")
            ?.obj("sectionListRenderer")

        val firstSections = sectionListObj?.arr("contents") ?: JsonArray(emptyList())
        parseHomeSections(firstSections, shelves)

        // Follow up to 2 continuation pages so Home includes seasonal hits, featured playlists, charts & picks
        var continuation = extractContinuationToken(sectionListObj)
        var pageCount = 0
        while (!continuation.isNullOrBlank() && shelves.size < 9 && pageCount < 2) {
            pageCount++
            val contRoot = post("browse", mapOf("continuation" to JsonPrimitive(continuation))) ?: break
            val contSection = contRoot.obj("continuationContents")?.obj("sectionListContinuation")
            val contItems = contSection?.arr("contents") ?: JsonArray(emptyList())
            parseHomeSections(contItems, shelves)
            continuation = extractContinuationToken(contSection)
        }

        // If user has local usage history and isn't signed in to YTM, add a personalized taste shelf
        if (authCookie.isBlank() && topLocalArtists.isNotEmpty()) {
            val favoriteArtist = topLocalArtists.first()
            val tasteBundle = runCatching { search(favoriteArtist, SearchFilter.ALL) }.getOrNull()
            if (tasteBundle != null && (tasteBundle.playlists.isNotEmpty() || tasteBundle.albums.isNotEmpty() || tasteBundle.tracks.isNotEmpty())) {
                val combinedPl = (tasteBundle.albums + tasteBundle.playlists).distinctBy(AlbumSummary::id).take(10)
                val combinedTracks = tasteBundle.tracks.distinctBy(Track::id).take(8)
                val tasteShelf = HomeShelf(
                    title = "Because you listen to $favoriteArtist",
                    strapline = "FOR YOUR TASTE",
                    playlists = combinedPl,
                    tracks = if (combinedPl.size < 3) combinedTracks else emptyList(),
                )
                shelves.add(0, tasteShelf)
            }
        }

        val year = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR)
        val hasYearShelf = shelves.any {
            it.title.contains("this year", ignoreCase = true) ||
                it.title.contains("hits of $year", ignoreCase = true) ||
                it.strapline.contains("hits of $year", ignoreCase = true)
        }
        if (!hasYearShelf) {
            val yearHits = buildList {
                runCatching { search("Hits of $year", SearchFilter.COMMUNITY_PLAYLIST).playlists }.getOrNull()?.let { addAll(it) }
                runCatching { search("K-Pop Pop R&B Hits $year", SearchFilter.COMMUNITY_PLAYLIST).playlists }.getOrNull()?.let { addAll(it) }
            }
                .distinctBy(AlbumSummary::id)
                .filter { it.title.contains(year.toString()) || it.title.contains("Hits", ignoreCase = true) }
                .take(10)
            if (yearHits.isNotEmpty()) {
                shelves.add(
                    0,
                    HomeShelf(
                        title = "This year in music",
                        strapline = "THE HITS OF $year",
                        playlists = yearHits,
                    ),
                )
            }
        }

        return shelves
            .filter { it.playlists.isNotEmpty() || it.tracks.isNotEmpty() }
            .distinctBy { it.title.lowercase(Locale.US) }
            .take(10)
    }

    private fun extractContinuationToken(sectionObj: JsonObject?): String? {
        val conts = sectionObj?.arr("continuations") ?: return null
        for (el in conts) {
            val token = el.asObj()?.obj("nextContinuationData")?.str("continuation")
            if (!token.isNullOrBlank()) return token
        }
        return null
    }

    private fun parseHomeSections(sections: JsonArray, out: MutableList<HomeShelf>) {
        for (secEl in sections) {
            val secObj = secEl.asObj() ?: continue
            val carousel = secObj.obj("musicCarouselShelfRenderer")
            if (carousel != null) {
                val header = carousel.obj("header")?.obj("musicCarouselShelfBasicHeaderRenderer")
                val rawTitle = header?.runsText("title").orEmpty().trim()
                val rawStrapline = header?.runsText("strapline").orEmpty().trim()
                if (rawTitle.isBlank()) continue
                // Skip mood/genre chips shelf (user asked to keep moods & genres removed)
                if (rawTitle.contains("mood", ignoreCase = true) || rawTitle.contains("genre", ignoreCase = true)) continue

                val shelfSongs = mutableListOf<Track>()
                val shelfPlaylists = mutableListOf<AlbumSummary>()
                val contents = carousel.arr("contents") ?: JsonArray(emptyList())
                for (itemEl in contents) {
                    val itemObj = itemEl.asObj() ?: continue
                    itemObj.obj("musicTwoRowItemRenderer")?.let { twoRow ->
                        parseTwoRowItemAsPlaylistOrTrack(twoRow, shelfSongs, shelfPlaylists)
                    }
                    itemObj.obj("musicResponsiveListItemRenderer")?.let { listItem ->
                        parseLibraryTrack(listItem)?.let { shelfSongs += it }
                    }
                }
                if (shelfPlaylists.isNotEmpty() || shelfSongs.isNotEmpty()) {
                    out += HomeShelf(
                        title = rawTitle,
                        strapline = rawStrapline,
                        playlists = shelfPlaylists.distinctBy(AlbumSummary::id).take(12),
                        tracks = shelfSongs.distinctBy(Track::id).take(12),
                    )
                }
            }
        }
    }

    /**
     * Fetches personalized songs & playlists from the signed-in user's YouTube Music Home (`FEmusic_home`).
     */
    fun fetchPersonalizedHome(): YouTubePersonalizedHome {
        if (authCookie.isBlank()) return YouTubePersonalizedHome()
        val root = post("browse", mapOf("browseId" to JsonPrimitive("FEmusic_home")))
            ?: return YouTubePersonalizedHome()
        val songs = mutableListOf<Track>()
        val playlists = mutableListOf<AlbumSummary>()
        collectHomeRenderers(root, songs, playlists)
        return YouTubePersonalizedHome(
            songs = songs.distinctBy(Track::id).take(16),
            playlists = playlists.distinctBy(AlbumSummary::id).take(12),
        )
    }

    /**
     * Fetches the signed-in user's YouTube Music Library:
     * 1. Liked songs (`FEmusic_liked_videos` / `VLLM`)
     * 2. Created / saved playlists (`FEmusic_liked_playlists` + each playlist's tracks)
     * 3. Followed / subscribed artists (`FEmusic_library_corpus_artists` + `FEmusic_library_corpus_track_artists`)
     */
    fun fetchAccountLibrary(): YouTubeAccountLibrary {
        if (authCookie.isBlank()) return YouTubeAccountLibrary()
        val liked = fetchLikedTracks()
        val playlists = fetchUserPlaylists()
        val artists = fetchFollowedArtists()
        return YouTubeAccountLibrary(
            likedTracks = liked,
            playlists = playlists,
            followedArtists = artists,
        )
    }

    private fun fetchLikedTracks(): List<Track> {
        val root = post("browse", mapOf("browseId" to JsonPrimitive("FEmusic_liked_videos")))
            ?: post("browse", mapOf("browseId" to JsonPrimitive("VLLM")))
            ?: return emptyList()
        val tracks = mutableListOf<Track>()
        collectResponsiveTracks(root, tracks)
        return tracks.distinctBy(Track::id).take(100)
    }

    private fun fetchUserPlaylists(): List<UserPlaylist> {
        val root = post("browse", mapOf("browseId" to JsonPrimitive("FEmusic_liked_playlists")))
            ?: return emptyList()
        val stubs = mutableListOf<AlbumSummary>()
        collectTwoRowPlaylists(root, stubs)
        val filtered = stubs
            .distinctBy(AlbumSummary::id)
            .filter { stub ->
                val raw = stub.id.removePrefix("VL")
                raw != "LM" && raw != "SE" && !stub.title.equals("Liked Music", ignoreCase = true) && !stub.title.equals("Episodes for Later", ignoreCase = true)
            }
            .take(15)

        val nowMs = System.currentTimeMillis()
        return filtered.mapIndexed { idx, stub ->
            val browseId = if (stub.id.startsWith("VL") || stub.id.startsWith("PL") || stub.id.startsWith("RD")) {
                if (stub.id.startsWith("PL")) "VL${stub.id}" else stub.id
            } else {
                stub.id
            }
            val plTracks = mutableListOf<Track>()
            val plRoot = post("browse", mapOf("browseId" to JsonPrimitive(browseId)))
            if (plRoot != null) {
                collectResponsiveTracks(plRoot, plTracks)
            }
            UserPlaylist(
                id = "ytm_pl_${stub.id.removePrefix("VL")}",
                name = stub.title,
                tracks = plTracks.distinctBy(Track::id).take(100),
                coverUri = stub.artworkUrl ?: plTracks.firstOrNull()?.artworkUrl,
                createdAtMs = nowMs - idx * 1000L,
            )
        }
    }

    private fun fetchFollowedArtists(): List<ArtistSummary> {
        val out = mutableListOf<ArtistSummary>()
        for (browseId in listOf("FEmusic_library_corpus_artists", "FEmusic_library_corpus_track_artists")) {
            val root = post("browse", mapOf("browseId" to JsonPrimitive(browseId))) ?: continue
            collectLibraryArtists(root, out)
        }
        return out.distinctBy { it.name.lowercase() }.take(80)
    }

    private fun collectHomeRenderers(
        el: JsonElement?,
        songs: MutableList<Track>,
        playlists: MutableList<AlbumSummary>,
    ) {
        when (el) {
            is JsonObject -> {
                el.obj("musicResponsiveListItemRenderer")?.let { item ->
                    parseLibraryTrack(item)?.let { songs += it }
                }
                el.obj("musicTwoRowItemRenderer")?.let { item ->
                    parseTwoRowItemAsPlaylistOrTrack(item, songs, playlists)
                }
                for (v in el.values) collectHomeRenderers(v, songs, playlists)
            }
            is JsonArray -> el.forEach { collectHomeRenderers(it, songs, playlists) }
            else -> Unit
        }
    }

    private fun collectResponsiveTracks(el: JsonElement?, out: MutableList<Track>) {
        when (el) {
            is JsonObject -> {
                el.obj("musicResponsiveListItemRenderer")?.let { item ->
                    parseLibraryTrack(item)?.let { out += it }
                }
                for (v in el.values) collectResponsiveTracks(v, out)
            }
            is JsonArray -> el.forEach { collectResponsiveTracks(it, out) }
            else -> Unit
        }
    }

    private fun collectTwoRowPlaylists(el: JsonElement?, out: MutableList<AlbumSummary>) {
        when (el) {
            is JsonObject -> {
                el.obj("musicTwoRowItemRenderer")?.let { item ->
                    val navBrowse = item.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId").orEmpty()
                    if (navBrowse.startsWith("VL") || navBrowse.startsWith("PL") || navBrowse.startsWith("MPRE")) {
                        val title = item.runsText("title")
                        val subtitle = item.runsText("subtitle")
                        val thumb = item.obj("thumbnailRenderer")
                            ?.obj("musicThumbnailRenderer")
                            ?.obj("thumbnail")
                            ?.arr("thumbnails")
                            ?.lastOrNull()?.asObj()?.str("url")
                        if (title.isNotBlank()) {
                            out += AlbumSummary(
                                id = navBrowse,
                                title = title,
                                artist = subtitle.ifBlank { "YouTube Music" },
                                url = "https://music.youtube.com/playlist?list=${navBrowse.removePrefix("VL")}",
                                artworkUrl = thumb,
                                subtitle = subtitle,
                                isPlaylist = true,
                            )
                        }
                    }
                }
                for (v in el.values) collectTwoRowPlaylists(v, out)
            }
            is JsonArray -> el.forEach { collectTwoRowPlaylists(it, out) }
            else -> Unit
        }
    }

    private fun collectLibraryArtists(el: JsonElement?, out: MutableList<ArtistSummary>) {
        when (el) {
            is JsonObject -> {
                el.obj("musicResponsiveListItemRenderer")?.let { item ->
                    val browseId = item.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId").orEmpty()
                    if (browseId.startsWith("UC") || browseId.startsWith("MPLA")) {
                        val cols = item.arr("flexColumns").orEmpty()
                        val name = cols.getOrNull(0)?.asObj()
                            ?.obj("musicResponsiveListItemFlexColumnRenderer")
                            ?.runsText("text").orEmpty()
                        val sub = cols.getOrNull(1)?.asObj()
                            ?.obj("musicResponsiveListItemFlexColumnRenderer")
                            ?.runsText("text").orEmpty()
                        val avatar = item.obj("thumbnail")
                            ?.obj("musicThumbnailRenderer")
                            ?.obj("thumbnail")
                            ?.arr("thumbnails")
                            ?.lastOrNull()?.asObj()?.str("url")
                        if (name.isNotBlank()) {
                            out += ArtistSummary(
                                id = browseId.removePrefix("MPLA"),
                                name = name,
                                url = browseId.removePrefix("MPLA"),
                                avatarUrl = avatar,
                                subscriberText = sub,
                            )
                        }
                    }
                }
                for (v in el.values) collectLibraryArtists(v, out)
            }
            is JsonArray -> el.forEach { collectLibraryArtists(it, out) }
            else -> Unit
        }
    }

    private fun parseTwoRowItemAsPlaylistOrTrack(
        item: JsonObject,
        songs: MutableList<Track>,
        playlists: MutableList<AlbumSummary>,
    ) {
        val title = item.runsText("title")
        if (title.isBlank()) return
        val subtitle = item.runsText("subtitle")
        val thumb = item.obj("thumbnailRenderer")
            ?.obj("musicThumbnailRenderer")
            ?.obj("thumbnail")
            ?.arr("thumbnails")
            ?.lastOrNull()?.asObj()?.str("url")
        val watchId = item.obj("navigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
        val browseId = item.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")
        when {
            !watchId.isNullOrBlank() -> {
                songs += Track(
                    id = watchId,
                    title = title,
                    artist = subtitle.split("•").firstOrNull()?.trim().orEmpty().ifBlank { "YouTube Music" },
                    artworkSeed = kotlin.math.abs(watchId.hashCode().toLong()),
                    artworkUrl = thumb,
                )
            }
            !browseId.isNullOrBlank() && (browseId.startsWith("VL") || browseId.startsWith("PL") || browseId.startsWith("MPRE")) -> {
                val isPl = browseId.startsWith("VL") || browseId.startsWith("PL")
                playlists += AlbumSummary(
                    id = browseId,
                    title = title,
                    artist = subtitle.ifBlank { "YouTube Music" },
                    url = if (isPl) "https://music.youtube.com/playlist?list=${browseId.removePrefix("VL")}" else "https://music.youtube.com/browse/$browseId",
                    artworkUrl = thumb,
                    subtitle = subtitle,
                    isPlaylist = isPl,
                )
            }
        }
    }

    private fun parseLibraryTrack(item: JsonObject): Track? {
        val videoId = item.obj("playlistItemData")?.str("videoId")
            ?: item.obj("overlay")?.obj("musicItemThumbnailOverlayRenderer")
                ?.obj("content")?.obj("musicPlayButtonRenderer")
                ?.obj("playNavigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
            ?: item.arr("flexColumns")?.firstOrNull()?.asObj()
                ?.obj("musicResponsiveListItemFlexColumnRenderer")
                ?.obj("text")?.arr("runs")?.firstOrNull()?.asObj()
                ?.obj("navigationEndpoint")?.obj("watchEndpoint")?.str("videoId")
            ?: return null
        if (videoId.isBlank()) return null

        val cols = item.arr("flexColumns").orEmpty()
        val title = cols.getOrNull(0)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.runsText("text").orEmpty()
        if (title.isBlank()) return null

        val secondRuns = cols.getOrNull(1)?.asObj()
            ?.obj("musicResponsiveListItemFlexColumnRenderer")
            ?.obj("text")?.arr("runs").orEmpty()
        val artistRun = secondRuns.firstOrNull { r ->
            val bid = r.asObj()?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId").orEmpty()
            bid.startsWith("UC")
        }?.asObj()
        val artist = artistRun?.str("text")
            ?: secondRuns.firstOrNull()?.asObj()?.str("text")
            ?: "YouTube Music"
        val artistUrl = artistRun?.obj("navigationEndpoint")?.obj("browseEndpoint")?.str("browseId")

        val fixedText = item.arr("fixedColumns")?.firstOrNull()?.asObj()
            ?.obj("musicResponsiveListItemFixedColumnRenderer")
            ?.runsText("text").orEmpty()
        val duration = if (fixedText.contains(":")) fixedText else ""

        val thumb = item.obj("thumbnail")
            ?.obj("musicThumbnailRenderer")
            ?.obj("thumbnail")
            ?.arr("thumbnails")
            ?.lastOrNull()?.asObj()?.str("url")

        return Track(
            id = videoId,
            title = title,
            artist = artist.trim(),
            duration = duration,
            artworkSeed = kotlin.math.abs(videoId.hashCode().toLong()),
            artworkUrl = thumb,
            artistUrl = artistUrl,
        )
    }

    private fun runsToString(runs: JsonArray): String =
        runs.mapNotNull { it.asObj()?.str("text") }.joinToString("")

    private fun JsonElement.asObj(): JsonObject? = this as? JsonObject
    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject
    private fun JsonObject.arr(key: String): JsonArray? = this[key] as? JsonArray
    private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.runsText(key: String): String =
        this.obj(key)?.arr("runs")?.let(::runsToString).orEmpty().trim()
}
