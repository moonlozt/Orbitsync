package com.orbitsync.music.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.HomeFeed
import com.orbitsync.music.domain.PlayEvent
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.Executors

@Serializable
data class CachedAppData(
    val homeMood: String = "All",
    val homeFeed: HomeFeed = HomeFeed(),
    val homeFeedFetchedAtMs: Long = 0L,
    val playlists: List<UserPlaylist> = emptyList(),
    val savedTracks: List<Track> = emptyList(),
    val listeningHistory: List<Track> = emptyList(),
    val playEvents: List<PlayEvent> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val followedArtists: List<ArtistSummary> = emptyList(),
)

/**
 * Lightweight JSON disk cache with non-blocking background persistence so Home feed,
 * playlists, saved tracks, listening history, statistics, and recent searches stay
 * instant on the UI thread and remain visible when offline.
 */
class AppCacheRepository private constructor(private val appContext: Context) {
    private val cacheFile = File(appContext.filesDir, "orbitsync_cache.json")
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val diskExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "orbitsync-cache-io").apply { isDaemon = true }
    }

    @Volatile
    private var memoryCache: CachedAppData = loadFromDisk()

    private val _cacheFlow = MutableStateFlow(memoryCache)
    val cacheFlow: StateFlow<CachedAppData> = _cacheFlow.asStateFlow()

    private var unsavedListeningSec = 0L

    fun get(): CachedAppData = memoryCache

    fun update(transform: (CachedAppData) -> CachedAppData) {
        val snapshot = synchronized(this) {
            val updated = transform(memoryCache)
            memoryCache = updated
            _cacheFlow.value = updated
            updated
        }
        persistAsync(snapshot)
    }

    /**
     * Increments actual elapsed playback seconds on the active PlayEvent.
     * Flushes to disk asynchronously every 5 seconds or immediately when [forceFlush] is true.
     */
    fun addActualListeningSeconds(trackId: String, deltaSec: Long, forceFlush: Boolean = false) {
        if (deltaSec <= 0L && !forceFlush) return
        val toPersist: CachedAppData? = synchronized(this) {
            val events = memoryCache.playEvents
            if (events.isEmpty()) return
            val idx = events.indexOfLast { it.trackId == trackId }
            if (idx < 0) return
            val mutable = events.toMutableList()
            val cur = mutable[idx]
            mutable[idx] = cur.copy(listenedSec = cur.listenedSec + deltaSec.coerceAtLeast(0L))
            val updated = memoryCache.copy(playEvents = mutable)
            memoryCache = updated
            _cacheFlow.value = updated
            unsavedListeningSec += deltaSec.coerceAtLeast(0L)
            if (forceFlush || unsavedListeningSec >= 5L) {
                unsavedListeningSec = 0L
                updated
            } else {
                null
            }
        }
        if (toPersist != null) persistAsync(toPersist)
    }

    private fun persistAsync(snapshot: CachedAppData) {
        diskExecutor.execute {
            runCatching {
                cacheFile.writeText(json.encodeToString(snapshot))
            }
        }
    }

    fun isOnline(): Boolean = runCatching {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return@runCatching true
        val network = cm.activeNetwork ?: return@runCatching false
        val caps = cm.getNetworkCapabilities(network) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)

    fun cacheSizeBytes(): Long = if (cacheFile.exists()) cacheFile.length() else 0L

    /**
     * Copies a user-selected gallery image into internal storage so custom playlist covers
     * persist cleanly across app restarts without losing temporary URI permissions.
     */
    fun savePlaylistCover(playlistId: String, sourceUri: Uri): String? = runCatching {
        val dir = File(appContext.filesDir, "playlist_covers").apply { mkdirs() }
        // Remove previous cover files for this playlist
        dir.listFiles()?.filter { it.name.startsWith("${playlistId}_") }?.forEach { it.delete() }
        val dest = File(dir, "${playlistId}_${System.currentTimeMillis()}.jpg")
        appContext.contentResolver.openInputStream(sourceUri)?.use { input ->
            dest.outputStream().use { output -> input.copyTo(output) }
        } ?: return@runCatching null
        Uri.fromFile(dest).toString()
    }.getOrNull()

    fun exportBackupJson(): String = synchronized(this) {
        json.encodeToString(memoryCache)
    }

    fun importBackupJson(rawJson: String): Result<CachedAppData> = runCatching {
        val parsed = json.decodeFromString<CachedAppData>(rawJson)
        synchronized(this) {
            memoryCache = parsed
            _cacheFlow.value = parsed
        }
        persistAsync(parsed)
        parsed
    }

    fun mergeBackupJson(rawJson: String): Result<CachedAppData> = runCatching {
        val incoming = json.decodeFromString<CachedAppData>(rawJson)
        val merged = synchronized(this) {
            val cur = memoryCache
            val mergedPlaylists = (cur.playlists + incoming.playlists).distinctBy { it.id }
            val mergedSaved = (cur.savedTracks + incoming.savedTracks).distinctBy { it.id }
            val mergedHistory = (cur.listeningHistory + incoming.listeningHistory).distinctBy { it.id }.take(100)
            val mergedSearches = (cur.recentSearches + incoming.recentSearches).distinctBy { it.lowercase() }.take(12)
            val mergedEvents = (cur.playEvents + incoming.playEvents)
                .distinctBy { "${it.trackId}_${it.epochMs}" }
                .sortedBy { it.epochMs }
                .takeLast(5000)
            cur.copy(
                playlists = mergedPlaylists,
                savedTracks = mergedSaved,
                listeningHistory = mergedHistory,
                recentSearches = mergedSearches,
                playEvents = mergedEvents,
            ).also {
                memoryCache = it
                _cacheFlow.value = it
            }
        }
        persistAsync(merged)
        merged
    }

    private fun loadFromDisk(): CachedAppData = runCatching {
        if (!cacheFile.exists()) return@runCatching CachedAppData()
        json.decodeFromString<CachedAppData>(cacheFile.readText())
    }.getOrDefault(CachedAppData())

    companion object {
        @Volatile
        private var instance: AppCacheRepository? = null

        fun getInstance(context: Context): AppCacheRepository {
            return instance ?: synchronized(this) {
                instance ?: AppCacheRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
