package com.orbitsync.music.data

import android.util.Log
import com.orbitsync.music.domain.AlbumDetail
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.ArtistProfile
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.HomeFeed
import com.orbitsync.music.domain.SearchBundle
import com.orbitsync.music.domain.SearchFilter
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.channel.ChannelInfoItem
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request as NpRequest
import org.schabi.newpipe.extractor.downloader.Response as NpResponse
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import org.schabi.newpipe.extractor.localization.ContentCountry
import org.schabi.newpipe.extractor.localization.Localization
import org.schabi.newpipe.extractor.playlist.PlaylistInfoItem
import org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory
import org.schabi.newpipe.extractor.stream.AudioStream
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Anonymous YouTube Music search, home discovery, and audio stream extraction
 * powered by TeamNewPipe/NewPipeExtractor (v0.27.1).
 */
object NewPipeClient {
    private const val TAG = "NewPipeClient"
    private const val DEFAULT_UA =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"

    private val okHttp = OkHttpClient.Builder()
        .dns(Ipv4FirstDns)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .callTimeout(35, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .followRedirects(true)
        .build()

    @Volatile
    private var initialized = false

    @Volatile
    private var regionCode: String = "US"

    @Volatile
    private var languageCode: String = Locale.getDefault().language.ifBlank { "en" }

    private val relatedCache = ConcurrentHashMap<String, List<Track>>()
    private val artistProfileCache = ConcurrentHashMap<String, ArtistProfile>()
    private val albumDetailCache = ConcurrentHashMap<String, AlbumDetail>()
    private val homePool = Executors.newFixedThreadPool(4)

    fun peekCachedArtistProfile(artistName: String): ArtistProfile? =
        artistProfileCache[artistName.trim().lowercase(Locale.US)]

    fun peekCachedAlbumDetail(albumId: String): AlbumDetail? =
        albumDetailCache[albumId]

    fun setRegion(countryIso: String) {
        val normalized = countryIso.trim().uppercase(Locale.US)
        val resolved = if (normalized == "AUTO" || normalized.length != 2) {
            Locale.getDefault().country.trim().uppercase(Locale.US).takeIf { it.length == 2 } ?: "US"
        } else {
            normalized
        }
        regionCode = resolved
        if (initialized) {
            runCatching {
                NewPipe.setupLocalization(
                    Localization(languageCode, regionCode),
                    ContentCountry(regionCode),
                )
            }
        }
    }

    fun setLanguage(langIso: String) {
        val normalized = langIso.trim().lowercase(Locale.US)
        val resolved = if (normalized == "auto" || normalized.isBlank()) {
            Locale.getDefault().language.ifBlank { "en" }
        } else {
            normalized
        }
        languageCode = resolved
        if (initialized) {
            runCatching {
                NewPipe.setupLocalization(
                    Localization(languageCode, regionCode),
                    ContentCountry(regionCode),
                )
            }
        }
    }

    fun currentRegionCode(): String = regionCode

    fun currentLanguageCode(): String = languageCode

    fun currentRegionName(): String =
        Locale.Builder().setRegion(regionCode).build().getDisplayCountry(Locale.ENGLISH).ifBlank { regionCode }

    fun ensureInitialized() {
        if (initialized) return
        synchronized(this) {
            if (!initialized) {
                NewPipe.init(
                    OkHttpNewPipeDownloader(okHttp),
                    Localization(languageCode, regionCode),
                    ContentCountry(regionCode),
                )
                initialized = true
            }
        }
    }

    fun getSearchSuggestions(query: String): List<String> {
        if (query.isBlank()) return emptyList()
        ensureInitialized()
        val ytmSuggestions = runCatching { YouTubeMusicApiClient.getSearchSuggestions(query) }.getOrDefault(emptyList())
        if (ytmSuggestions.isNotEmpty()) return ytmSuggestions

        return runCatching {
            ServiceList.YouTube.suggestionExtractor
                .suggestionList(query)
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .distinct()
                .take(8)
        }.onFailure { err ->
            Log.w(TAG, "NewPipe suggestions failed: ${err.message}")
        }.getOrDefault(emptyList())
    }

    fun searchBundle(query: String, filter: SearchFilter = SearchFilter.ALL): SearchBundle {
        if (query.isBlank()) return SearchBundle()
        ensureInitialized()
        val ytm = runCatching { YouTubeMusicApiClient.search(query, filter) }.getOrNull()
        if (ytm != null && (
                ytm.topResultTrack != null ||
                    ytm.topResultArtist != null ||
                    ytm.topResultAlbum != null ||
                    ytm.tracks.isNotEmpty() ||
                    ytm.videos.isNotEmpty() ||
                    ytm.albums.isNotEmpty() ||
                    ytm.artists.isNotEmpty() ||
                    ytm.playlists.isNotEmpty() ||
                    ytm.podcasts.isNotEmpty() ||
                    ytm.episodes.isNotEmpty()
                )
        ) {
            return ytm
        }
        val tracks = searchMusic(query)
        val artists = runCatching { searchArtists(query).take(6) }.getOrDefault(emptyList())
        val albums = runCatching { searchAlbums(query).take(6) }.getOrDefault(emptyList())
        return SearchBundle(tracks = tracks, artists = artists, albums = albums)
    }

    fun findAlbumForTrack(track: Track): AlbumSummary? {
        ensureInitialized()
        val query = listOf(track.album, track.title, track.artist)
            .filter { it.isNotBlank() && it != "Unknown Artist" }
            .joinToString(" ")
        return runCatching { searchAlbums(query).firstOrNull() }.getOrNull()
    }

    fun searchMusic(query: String): List<Track> {
        if (query.isBlank()) return emptyList()
        ensureInitialized()
        val songs = runCatching {
            val extractor = ServiceList.YouTube.getSearchExtractor(
                query,
                listOf(YoutubeSearchQueryHandlerFactory.MUSIC_SONGS),
                "",
            )
            extractor.fetchPage()
            extractor.initialPage.items
                .filterIsInstance<StreamInfoItem>()
                .mapNotNull { item -> toTrack(item, fromMusicSongs = true) }
        }.onFailure { err ->
            Log.w(TAG, "NewPipe music_songs search failed: ${err.message}")
        }.getOrDefault(emptyList())

        val rankedSongs = rankOfficialMusic(songs, query)
        if (rankedSongs.isNotEmpty()) return rankedSongs

        val fallback = ServiceList.YouTube.getSearchExtractor(query)
        fallback.fetchPage()
        val raw = fallback.initialPage.items
            .filterIsInstance<StreamInfoItem>()
            .mapNotNull { item -> toTrack(item, fromMusicSongs = false) }
        return rankOfficialMusic(raw, query)
    }

    private fun rankOfficialMusic(tracks: List<Track>, query: String): List<Track> {
        val qLower = query.lowercase(Locale.US)
        return tracks.distinctBy(Track::id).sortedByDescending { track ->
            var score = 0
            val titleL = track.title.lowercase(Locale.US)
            val artistL = track.artist.lowercase(Locale.US)
            if (artistL.contains(qLower) || titleL.contains(qLower)) score += 30
            if (titleL.startsWith(qLower) || artistL.startsWith(qLower)) score += 20
            // Demote unofficial covers, lyrics videos, slowed/reverb, nightcore, karaoke
            val unofficialTerms = listOf("lyrics", "lyric video", "cover", "karaoke", "slowed", "reverb", "sped up", "nightcore", "8d audio", "reaction", "remix")
            if (unofficialTerms.any { titleL.contains(it) && !qLower.contains(it) }) {
                score -= 50
            }
            if (track.artworkUrl?.contains("lh3.googleusercontent.com") == true) {
                // Square YouTube Music official album artwork
                score += 40
            }
            score
        }
    }

    fun loadHomeFeed(mood: String = "All"): HomeFeed {
        ensureInitialized()
        val countryName = currentRegionName()

        // Occasion / Season detection based on current month
        val month = Calendar.getInstance().get(Calendar.MONTH)
        val (seasonTitle, seasonPlaylistQuery, seasonSongQuery) = when (month) {
            Calendar.DECEMBER -> Triple("Christmas & Holiday", "christmas hits playlist", "christmas pop hits songs")
            Calendar.JANUARY -> Triple("New Year Fresh Hits", "new year hits playlist", "new music hits songs")
            Calendar.FEBRUARY -> Triple("Love & Romance", "valentine love songs playlist", "romantic love songs")
            Calendar.MARCH, Calendar.APRIL, Calendar.MAY -> Triple("Spring Vibes", "spring chill pop playlist", "feel good spring songs")
            Calendar.JUNE, Calendar.JULY, Calendar.AUGUST -> Triple("Summer Hits", "summer party hits playlist", "summer pop hits songs")
            Calendar.SEPTEMBER, Calendar.OCTOBER -> Triple("Autumn & Cozy", "cozy autumn acoustic playlist", "chill indie autumn songs")
            else -> Triple("Holiday Warm-Up", "cozy winter acoustic playlist", "chill acoustic hits songs")
        }

        // Run all Home shelves concurrently for fast startup
        val fSongs = homePool.submit<List<Track>> {
            val baseHits = runCatching {
                YouTubeMusicApiClient.search("top hits $countryName", SearchFilter.SONGS).tracks
                    .filter { !it.isVideo }
                    .ifEmpty { searchMusic("top hits songs $countryName") }
            }.getOrDefault(emptyList())
            val seasonalHits = runCatching {
                YouTubeMusicApiClient.search(seasonSongQuery, SearchFilter.SONGS).tracks
                    .filter { !it.isVideo }
                    .take(4)
            }.getOrDefault(emptyList())
            // Blend a few seasonal tracks into the feed (not all, just a fresh seasonal touch)
            (seasonalHits + baseHits).distinctBy(Track::id)
        }
        val fSeasonal = homePool.submit<List<AlbumSummary>> {
            runCatching {
                YouTubeMusicApiClient.search(seasonPlaylistQuery, SearchFilter.COMMUNITY_PLAYLIST).playlists
                    .ifEmpty { YouTubeMusicApiClient.search(seasonPlaylistQuery, SearchFilter.ALBUMS).albums }
                    .take(8)
            }.getOrDefault(emptyList())
        }
        val fCharts = homePool.submit<List<AlbumSummary>> {
            val regional = runCatching {
                YouTubeMusicApiClient.search("Trending 20 $countryName YouTube Charts", SearchFilter.COMMUNITY_PLAYLIST).playlists
            }.getOrDefault(emptyList())
            val globalTrending = runCatching {
                YouTubeMusicApiClient.search("Trending 20 YouTube Charts", SearchFilter.COMMUNITY_PLAYLIST).playlists
            }.getOrDefault(emptyList())
            val globalTop = runCatching {
                YouTubeMusicApiClient.search("Top 100 Songs Global YouTube Charts", SearchFilter.COMMUNITY_PLAYLIST).playlists
            }.getOrDefault(emptyList())
            (regional.take(2) + globalTrending.take(6) + globalTop.take(4))
                .distinctBy { it.id.ifBlank { it.title.lowercase() } }
                .take(10)
        }
        val fTakeItEasy = homePool.submit<List<AlbumSummary>> {
            runCatching {
                YouTubeMusicApiClient.search("chill acoustic mellow playlist", SearchFilter.COMMUNITY_PLAYLIST).playlists
                    .ifEmpty { YouTubeMusicApiClient.search("top albums $countryName", SearchFilter.ALBUMS).albums }
                    .take(8)
            }.getOrDefault(emptyList())
        }
        val fCommunity = homePool.submit<List<AlbumSummary>> {
            runCatching {
                YouTubeMusicApiClient.search("trending $countryName playlist", SearchFilter.COMMUNITY_PLAYLIST).playlists
                    .take(8)
            }.getOrDefault(emptyList())
        }
        val fVideos = homePool.submit<List<Track>> {
            runCatching {
                YouTubeMusicApiClient.search("official music video $countryName", SearchFilter.VIDEO).videos
                    .take(8)
            }.getOrDefault(emptyList())
        }

        val tracks = runCatching { fSongs.get(10, TimeUnit.SECONDS) }.getOrDefault(emptyList()).distinctBy(Track::id)
        val seasonal = runCatching { fSeasonal.get(8, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val charts = runCatching { fCharts.get(10, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val takeItEasy = runCatching { fTakeItEasy.get(8, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val community = runCatching { fCommunity.get(8, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val videos = runCatching { fVideos.get(8, TimeUnit.SECONDS) }.getOrDefault(emptyList())

        if (tracks.isEmpty() && charts.isEmpty() && seasonal.isEmpty() && takeItEasy.isEmpty() && community.isEmpty() && videos.isEmpty()) {
            return HomeFeed()
        }
        val featured = tracks.take(6)
        val quickPicks = tracks.take(12)
        return HomeFeed(
            quickGrid = emptyList(),
            featured = featured,
            seasonalTitle = seasonTitle,
            seasonalPlaylists = seasonal,
            chartPlaylists = charts,
            albums = takeItEasy,
            communityPlaylists = community,
            musicVideos = videos,
            quickPicks = quickPicks,
        )
    }

    fun searchAlbums(query: String): List<AlbumSummary> {
        if (query.isBlank()) return emptyList()
        ensureInitialized()
        val albums = runCatching {
            val extractor = ServiceList.YouTube.getSearchExtractor(
                query,
                listOf(YoutubeSearchQueryHandlerFactory.MUSIC_ALBUMS),
                "",
            )
            extractor.fetchPage()
            extractor.initialPage.items
                .filterIsInstance<PlaylistInfoItem>()
                .mapNotNull(::toAlbumSummary)
        }.onFailure { err ->
            Log.w(TAG, "NewPipe music_albums search failed: ${err.message}")
        }.getOrDefault(emptyList())

        if (albums.isNotEmpty()) return albums

        return runCatching {
            val fallback = ServiceList.YouTube.getSearchExtractor(
                "$query album",
                listOf(YoutubeSearchQueryHandlerFactory.MUSIC_PLAYLISTS),
                "",
            )
            fallback.fetchPage()
            fallback.initialPage.items
                .filterIsInstance<PlaylistInfoItem>()
                .mapNotNull(::toAlbumSummary)
        }.getOrDefault(emptyList())
    }

    fun searchArtists(query: String): List<ArtistSummary> {
        if (query.isBlank()) return emptyList()
        ensureInitialized()
        val channels = runCatching {
            val extractor = ServiceList.YouTube.getSearchExtractor(
                query,
                listOf(YoutubeSearchQueryHandlerFactory.CHANNELS),
                "",
            )
            extractor.fetchPage()
            extractor.initialPage.items
                .filterIsInstance<ChannelInfoItem>()
                .mapNotNull(::toArtistSummary)
        }.onFailure { err ->
            Log.w(TAG, "NewPipe channels search failed: ${err.message}")
        }.getOrDefault(emptyList())

        if (channels.isNotEmpty()) return channels

        return searchMusic(query)
            .distinctBy { it.artist.lowercase() }
            .map { t ->
                ArtistSummary(
                    id = t.artist.lowercase(),
                    name = t.artist,
                    url = t.artistUrl,
                    avatarUrl = t.artworkUrl,
                )
            }
    }

    fun loadArtistProfile(artistName: String, artistUrl: String? = null): ArtistProfile {
        ensureInitialized()
        val cleanName = artistName.trim()
        val normalized = cleanName.lowercase(Locale.US)
        artistProfileCache[normalized]?.let { return it }

        // Fetch full discography across parallel YouTube Music queries (no 20-song cap)
        val fMainSongs = homePool.submit<List<Track>> {
            val primary = runCatching {
                YouTubeMusicApiClient.search(cleanName, SearchFilter.SONGS).tracks
            }.getOrDefault(emptyList())
            val secondary = runCatching { searchMusic(cleanName) }.getOrDefault(emptyList())
            primary + secondary
        }
        val fCatalogSongs = homePool.submit<List<Track>> {
            val hits = runCatching {
                YouTubeMusicApiClient.search("$cleanName hits", SearchFilter.SONGS).tracks
            }.getOrDefault(emptyList())
            val allSongs = runCatching {
                YouTubeMusicApiClient.search("$cleanName songs", SearchFilter.SONGS).tracks
            }.getOrDefault(emptyList())
            val official = runCatching {
                YouTubeMusicApiClient.search("$cleanName official audio", SearchFilter.SONGS).tracks
            }.getOrDefault(emptyList())
            hits + allSongs + official
        }
        val fAlbums = homePool.submit<List<AlbumSummary>> {
            val ytmAlbums = runCatching {
                YouTubeMusicApiClient.search(cleanName, SearchFilter.ALBUMS).albums
            }.getOrDefault(emptyList())
            val npAlbums = runCatching { searchAlbums(cleanName) }.getOrDefault(emptyList())
            val singles = runCatching {
                YouTubeMusicApiClient.search("$cleanName single", SearchFilter.ALBUMS).albums
            }.getOrDefault(emptyList())
            ytmAlbums + npAlbums + singles
        }
        val fArtists = homePool.submit<List<ArtistSummary>> {
            val ytmArtists = runCatching {
                YouTubeMusicApiClient.search(cleanName, SearchFilter.ARTIST).artists
            }.getOrDefault(emptyList())
            if (ytmArtists.isNotEmpty()) ytmArtists else runCatching { searchArtists(cleanName) }.getOrDefault(emptyList())
        }
        val fVideos = homePool.submit<List<Track>> {
            runCatching {
                YouTubeMusicApiClient.search(cleanName, SearchFilter.VIDEO).videos
            }.getOrDefault(emptyList())
        }

        val rawSongs = (
            runCatching { fMainSongs.get(10, TimeUnit.SECONDS) }.getOrDefault(emptyList()) +
                runCatching { fCatalogSongs.get(10, TimeUnit.SECONDS) }.getOrDefault(emptyList())
            ).distinctBy(Track::id)

        val matchingSongs = rawSongs.filter {
            val a = it.artist.lowercase()
            a.contains(normalized) || normalized.contains(a)
        }
        val songs = (matchingSongs + rawSongs).distinctBy(Track::id)

        val rawAlbums = runCatching { fAlbums.get(10, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val matchingAlbums = rawAlbums.filter {
            it.artist.lowercase().contains(normalized) ||
                it.title.lowercase().contains(normalized) ||
                it.artist.isBlank()
        }
        val albums = (matchingAlbums + rawAlbums)
            .distinctBy { it.id.ifBlank { it.title.lowercase() } }

        val allArtists = runCatching { fArtists.get(6, TimeUnit.SECONDS) }.getOrDefault(emptyList())
        val artistMatch = allArtists.firstOrNull { it.name.equals(cleanName, ignoreCase = true) }
            ?: allArtists.firstOrNull()
        val relatedArtists = allArtists
            .filterNot { it.name.equals(cleanName, ignoreCase = true) || it.id == artistMatch?.id }
            .distinctBy { it.name.lowercase() }
            .take(12)
        val videos = runCatching { fVideos.get(6, TimeUnit.SECONDS) }.getOrDefault(emptyList())
            .distinctBy(Track::id)
            .take(12)

        val avatar = artistMatch?.avatarUrl
            ?: albums.firstOrNull()?.artworkUrl
            ?: songs.firstOrNull()?.artworkUrl

        val profile = ArtistProfile(
            name = cleanName,
            url = artistUrl ?: artistMatch?.url,
            avatarUrl = avatar,
            subscriberText = artistMatch?.subscriberText.orEmpty(),
            songs = songs,
            albums = albums,
            videos = videos,
            relatedArtists = relatedArtists,
        )
        if (songs.isNotEmpty() || albums.isNotEmpty()) {
            artistProfileCache[normalized] = profile
        }
        return profile
    }

    fun loadAlbumTracks(album: AlbumSummary): AlbumDetail {
        ensureInitialized()
        albumDetailCache[album.id]?.let { return it }
        val playlistTracks = runCatching {
            val extractor = ServiceList.YouTube.getPlaylistExtractor(album.url)
            extractor.fetchPage()
            val collected = mutableListOf<Track>()
            var page = extractor.initialPage
            var pagesLoaded = 0
            while (pagesLoaded < 5) {
                collected += page.items
                    .filterIsInstance<StreamInfoItem>()
                    .mapNotNull(::toTrack)
                pagesLoaded++
                val nextPage = page.nextPage ?: break
                page = runCatching { extractor.getPage(nextPage) }.getOrNull() ?: break
            }
            collected.distinctBy(Track::id)
        }.onFailure { err ->
            Log.w(TAG, "NewPipe playlist extraction failed for ${album.url}: ${err.message}")
        }.getOrDefault(emptyList())

        val tracks = if (playlistTracks.isNotEmpty()) {
            playlistTracks
        } else {
            runCatching { searchMusic("${album.title} ${album.artist}".trim()) }.getOrDefault(emptyList())
        }
        val detail = AlbumDetail(album = album, tracks = tracks)
        if (tracks.isNotEmpty()) {
            albumDetailCache[album.id] = detail
        }
        return detail
    }

    fun loadRelatedTracks(track: Track): List<Track> {
        ensureInitialized()
        relatedCache[track.id]?.takeIf { it.isNotEmpty() }?.let { return it }

        // 1. Primary: Pure YouTube Music Up Next radio algorithm (`RDAMVM<videoId>`, audio-only ATV tracks)
        val ytmUpNext = runCatching {
            YouTubeMusicApiClient.getWatchPlaylist(track.id, limit = 25)
                .filter { it.id != track.id && !it.isVideo }
        }.onFailure { err ->
            Log.w(TAG, "YTM watch playlist failed for ${track.id}: ${err.message}")
        }.getOrDefault(emptyList())

        if (ytmUpNext.isNotEmpty()) {
            relatedCache[track.id] = ytmUpNext
            return ytmUpNext
        }

        // 2. Fallback: YouTube Music songs search by artist (never raw YouTube video relatedItems!)
        val fallbackQuery = if (track.artist.isNotBlank() && track.artist != "Unknown Artist") {
            "${track.artist} songs"
        } else {
            track.title
        }
        val fallback = runCatching {
            searchMusic(fallbackQuery)
                .filter { it.id != track.id }
                .distinctBy(Track::id)
                .take(20)
        }.getOrDefault(emptyList())

        if (fallback.isNotEmpty()) {
            relatedCache[track.id] = fallback
        }
        return fallback
    }

    fun resolveAudioStream(
        videoId: String,
        quality: StreamQuality = StreamQuality.HIGH,
    ): ResolvedAudioStream? {
        ensureInitialized()
        val url = "https://music.youtube.com/watch?v=$videoId"
        val extractor = ServiceList.YouTube.getStreamExtractor(url)
        extractor.fetchPage()

        val candidates: List<AudioStream> = extractor.audioStreams
            .filter { stream ->
                stream.content.isNotBlank() &&
                    stream.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP
            }

        if (candidates.isNotEmpty()) {
            val sorted = candidates.sortedBy { it.averageBitrate.coerceAtLeast(0) }
            val chosen = when (quality) {
                StreamQuality.LOW -> sorted.first()
                StreamQuality.MEDIUM -> sorted[sorted.size / 2]
                StreamQuality.HIGH -> sorted.last()
            }
            Log.i(
                TAG,
                "Resolved $videoId via NewPipeExtractor (${chosen.format?.mimeType}, ${chosen.averageBitrate} kbps)",
            )
            return ResolvedAudioStream(
                videoId = videoId,
                uri = chosen.content,
                headers = mapOf("User-Agent" to DEFAULT_UA),
                mimeType = chosen.format?.mimeType,
                bitrate = chosen.averageBitrate.takeIf { it > 0 }?.times(1000),
            )
        }

        val hls = extractor.hlsUrl
        if (!hls.isNullOrBlank()) {
            Log.i(TAG, "Resolved $videoId via NewPipeExtractor HLS")
            return ResolvedAudioStream(
                videoId = videoId,
                uri = hls,
                headers = mapOf("User-Agent" to DEFAULT_UA),
                mimeType = "application/x-mpegURL",
            )
        }

        return null
    }

    private fun toTrack(item: StreamInfoItem, fromMusicSongs: Boolean = false): Track? {
        val videoId = extractVideoId(item.url) ?: return null
        val title = item.name.orEmpty().trim()
        if (title.isBlank()) return null
        val artist = cleanArtistName(item.uploaderName.orEmpty())
        val durationText = item.duration.takeIf { it > 0L }?.let(::formatDurationSeconds).orEmpty()
        val thumb = item.thumbnails
            .maxByOrNull { it.width }
            ?.url
            ?.replace(Regex("=w\\d+-h\\d+"), "=w544-h544")
        val lowerTitle = title.lowercase(Locale.US)
        val lowerDesc = item.shortDescription.orEmpty().lowercase(Locale.US)
        val explicit = lowerTitle.contains("explicit") ||
            lowerTitle.contains("[e]") ||
            lowerDesc.contains("explicit") ||
            (fromMusicSongs && EXPLICIT_HINTS.any { lowerTitle.contains(it) })

        return Track(
            id = videoId,
            title = title,
            artist = artist,
            album = "",
            duration = durationText,
            artworkSeed = videoId.hashCode().toLong().and(0x7FFFFFFF),
            streamUri = "",
            artworkUrl = thumb,
            artistUrl = item.uploaderUrl?.takeIf { it.isNotBlank() },
            isExplicit = explicit,
        )
    }

    private val EXPLICIT_HINTS = listOf("f*ck", "fuck", "shit", "bitch", "ass ", "damn", "nigg")

    private fun toAlbumSummary(item: PlaylistInfoItem): AlbumSummary? {
        val title = item.name.orEmpty().trim()
        val url = item.url.orEmpty().trim()
        if (title.isBlank() || url.isBlank()) return null
        val artist = cleanArtistName(item.uploaderName.orEmpty(), fallback = "")
        val thumb = item.thumbnails
            .maxByOrNull { it.width }
            ?.url
            ?.replace(Regex("=w\\d+-h\\d+"), "=w544-h544")
        return AlbumSummary(
            id = url,
            title = title,
            artist = artist,
            url = url,
            artworkUrl = thumb,
            trackCount = item.streamCount.toInt().coerceAtLeast(0),
        )
    }

    private fun toArtistSummary(item: ChannelInfoItem): ArtistSummary? {
        val name = cleanArtistName(item.name.orEmpty(), fallback = "")
        if (name.isBlank()) return null
        val thumb = item.thumbnails
            .maxByOrNull { it.width }
            ?.url
            ?.replace(Regex("=w\\d+-h\\d+"), "=w544-h544")
        val subs = item.subscriberCount.takeIf { it > 0L }?.let(::formatSubscriberCount).orEmpty()
        return ArtistSummary(
            id = item.url.orEmpty().ifBlank { name.lowercase() },
            name = name,
            url = item.url?.takeIf { it.isNotBlank() },
            avatarUrl = thumb,
            subscriberText = subs,
        )
    }

    private fun cleanArtistName(raw: String, fallback: String = "Unknown Artist"): String {
        val cleaned = raw
            .replace(" - Topic", "", ignoreCase = true)
            .replace("VEVO", "", ignoreCase = false)
            .trim()
        return cleaned.ifBlank { fallback }
    }

    private fun formatSubscriberCount(count: Long): String = when {
        count >= 1_000_000L -> String.format("%.1fM subscribers", count / 1_000_000.0)
        count >= 1_000L -> String.format("%.1fK subscribers", count / 1_000.0)
        else -> "$count subscribers"
    }

    private fun extractVideoId(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val vParam = Regex("[?&]v=([A-Za-z0-9_-]{11})").find(url)?.groupValues?.getOrNull(1)
        if (vParam != null) return vParam
        val shortPath = Regex("youtu\\.be/([A-Za-z0-9_-]{11})").find(url)?.groupValues?.getOrNull(1)
        if (shortPath != null) return shortPath
        return Regex("/([A-Za-z0-9_-]{11})(?:[/?#]|$)").find(url)?.groupValues?.getOrNull(1)
    }

    private fun formatDurationSeconds(seconds: Long): String {
        val mins = seconds / 60L
        val secs = seconds % 60L
        return "%d:%02d".format(mins, secs)
    }

    private class OkHttpNewPipeDownloader(
        private val client: OkHttpClient,
    ) : Downloader() {
        override fun execute(request: NpRequest): NpResponse {
            val method = request.httpMethod()
            val data = request.dataToSend()
            val body = if (data != null) {
                data.toRequestBody(null)
            } else if (method.equals("POST", ignoreCase = true)) {
                ByteArray(0).toRequestBody(null)
            } else {
                null
            }

            val builder = okhttp3.Request.Builder()
                .url(request.url())
                .method(method, body)
                .header("User-Agent", DEFAULT_UA)

            request.headers().forEach { (key, values) ->
                builder.removeHeader(key)
                values.forEach { value -> builder.addHeader(key, value) }
            }

            client.newCall(builder.build()).execute().use { resp ->
                if (resp.code == 429) {
                    throw ReCaptchaException("reCaptcha Challenge requested", request.url())
                }
                val responseBody = resp.body?.string().orEmpty()
                return NpResponse(
                    resp.code,
                    resp.message,
                    resp.headers.toMultimap(),
                    responseBody,
                    resp.request.url.toString(),
                )
            }
        }
    }
}
