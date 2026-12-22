package com.orbitsync.music.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

@Serializable
private data class DownloadedTrackMeta(
    val id: String,
    val title: String,
    val artist: String,
    val duration: String = "",
    val artworkUrl: String? = null,
)

data class DownloadState(
    val downloadedIds: Set<String> = emptySet(),
    val downloadedTracks: List<Track> = emptyList(),
    val downloadingIds: Set<String> = emptySet(),
    val totalBytes: Long = 0L,
    val lastMessage: String? = null,
)

class TrackDownloadManager private constructor(appContext: Context) {
    private val downloadsDir = File(appContext.filesDir, "downloads").apply {
        runCatching { mkdirs() }
    }
    private val metaFile = File(downloadsDir, "downloads_meta.json")
    private val json = Json { ignoreUnknownKeys = true }

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e(TAG, "Unhandled download coroutine error", throwable)
    }
    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    private val okHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .dns(Ipv4FirstDns)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val streamResolver: InnerTubeStreamResolver
        get() = InnerTubeStreamResolver.shared

    private val mutableState = MutableStateFlow(scanDiskSafe())
    val state: StateFlow<DownloadState> = mutableState.asStateFlow()

    fun localFileFor(trackId: String): File? = runCatching {
        val file = File(downloadsDir, "${safeName(trackId)}.audio")
        file.takeIf { it.exists() && it.length() > MIN_VALID_BYTES }
    }.getOrNull()

    fun localLyricsFor(trackId: String): TrackLyrics? = runCatching {
        val file = File(downloadsDir, "${safeName(trackId)}.lyrics.json")
        if (!file.exists() || file.length() <= 2L) return@runCatching null
        json.decodeFromString<TrackLyrics>(file.readText()).takeIf { !it.isEmpty }
    }.getOrNull()

    fun enqueueToggleDownload(
        track: Track,
        quality: StreamQuality,
        onResult: (String) -> Unit = {},
    ) {
        downloadScope.launch {
            val message = toggleDownloadInternal(track, quality)
            withContext(Dispatchers.Main) {
                runCatching { onResult(message) }
            }
        }
    }

    /**
     * Downloads a batch of tracks (from a Playlist, Favorite, or Album) reliably without
     * toggling/deleting existing downloads or corrupting metadata with concurrent writes.
     */
    fun enqueueDownloadBatch(
        tracks: List<Track>,
        quality: StreamQuality,
        onComplete: (downloadedCount: Int, skippedCount: Int) -> Unit = { _, _ -> },
    ) {
        if (tracks.isEmpty()) return
        downloadScope.launch {
            var downloaded = 0
            var skipped = 0
            for (track in tracks.distinctBy(Track::id)) {
                if (localFileFor(track.id) != null) {
                    skipped++
                    continue
                }
                if (track.id in mutableState.value.downloadingIds) {
                    skipped++
                    continue
                }
                val ok = downloadSingleTrack(track, quality)
                if (ok) downloaded++
            }
            withContext(Dispatchers.Main) {
                runCatching { onComplete(downloaded, skipped) }
            }
        }
    }

    private suspend fun downloadSingleTrack(track: Track, quality: StreamQuality): Boolean {
        val safeId = safeName(track.id)
        val target = File(downloadsDir, "$safeId.audio")
        if (target.exists() && target.length() > MIN_VALID_BYTES) return true
        val tmpFile = File(downloadsDir, "$safeId.tmp")
        mutableState.update { it.copy(downloadingIds = it.downloadingIds + track.id, lastMessage = null) }
        return try {
            downloadsDir.mkdirs()
            var stream = resolveDownloadableStream(track, quality, bypassCache = false)
            var ok = if (stream != null && isProgressiveHttpUrl(stream.uri)) {
                downloadChunkedToFile(stream.uri, stream.headers, tmpFile)
            } else false

            // Retry once with a fresh uncached stream URL if the first URL expired / 403'd
            if (!ok) {
                stream = resolveDownloadableStream(track, quality, bypassCache = true)
                if (stream != null && isProgressiveHttpUrl(stream.uri)) {
                    ok = downloadChunkedToFile(stream.uri, stream.headers, tmpFile)
                }
            }

            if (ok && tmpFile.exists() && tmpFile.length() > MIN_VALID_BYTES) {
                if (target.exists()) target.delete()
                val moved = tmpFile.renameTo(target)
                if (!moved) {
                    tmpFile.copyTo(target, overwrite = true)
                    tmpFile.delete()
                }
                runCatching { saveOfflineArtwork(safeId, track.artworkUrl) }
                runCatching { saveOfflineLyrics(safeId, track) }
                val localArtFile = File(downloadsDir, "$safeId.jpg")
                val localArtUri = if (localArtFile.exists() && localArtFile.length() > 256L) {
                    Uri.fromFile(localArtFile).toString()
                } else {
                    track.artworkUrl
                }
                saveMeta(track.copy(artworkUrl = localArtUri))
                Log.i(TAG, "Batch downloaded ${track.id} (${target.length()} bytes)")
                true
            } else {
                runCatching { tmpFile.delete() }
                false
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Batch download failed for ${track.id}", t)
            runCatching { tmpFile.delete() }
            false
        } finally {
            val disk = scanDiskSafe()
            mutableState.update { current ->
                disk.copy(downloadingIds = current.downloadingIds - track.id)
            }
        }
    }

    private suspend fun toggleDownloadInternal(track: Track, quality: StreamQuality): String {
        val safeId = safeName(track.id)
        val target = File(downloadsDir, "$safeId.audio")
        try {
            downloadsDir.mkdirs()
            if (target.exists()) {
                target.delete()
                File(downloadsDir, "$safeId.jpg").delete()
                File(downloadsDir, "$safeId.lyrics.json").delete()
                removeMeta(track.id)
                refreshSafe(lastMessage = "Removed download")
                return "Removed \"${track.title}\" from downloads"
            }

            if (track.id in mutableState.value.downloadingIds) {
                return "Already downloading \"${track.title}\""
            }

            mutableState.update { it.copy(downloadingIds = it.downloadingIds + track.id, lastMessage = null) }

            val tmpFile = File(downloadsDir, "$safeId.tmp")
            return try {
                val stream = resolveDownloadableStream(track, quality)
                if (stream == null || !isProgressiveHttpUrl(stream.uri)) {
                    Log.w(TAG, "No progressive downloadable stream for ${track.id}")
                    "Download unavailable for \"${track.title}\""
                } else {
                    // Download artwork AND offline lyrics in parallel while audio chunks download
                    val artDeferred = downloadScope.launch {
                        saveOfflineArtwork(safeId, track.artworkUrl)
                    }
                    val lyricsDeferred = downloadScope.launch {
                        saveOfflineLyrics(safeId, track)
                    }
                    val ok = downloadChunkedToFile(stream.uri, stream.headers, tmpFile) ||
                        downloadToFile(stream.uri, stream.headers, tmpFile, useRangeHeader = true) ||
                        downloadToFile(stream.uri, stream.headers, tmpFile, useRangeHeader = false)

                    if (ok && tmpFile.exists() && tmpFile.length() > MIN_VALID_BYTES) {
                        if (target.exists()) target.delete()
                        val moved = tmpFile.renameTo(target)
                        if (!moved) {
                            tmpFile.copyTo(target, overwrite = true)
                            tmpFile.delete()
                        }
                        artDeferred.join()
                        lyricsDeferred.join()
                        val localArtFile = File(downloadsDir, "$safeId.jpg")
                        val localArtUri = if (localArtFile.exists() && localArtFile.length() > 256L) {
                            Uri.fromFile(localArtFile).toString()
                        } else {
                            track.artworkUrl
                        }
                        saveMeta(track.copy(artworkUrl = localArtUri))
                        Log.i(TAG, "Downloaded ${track.id} (${target.length()} bytes)")
                        "Downloaded \"${track.title}\""
                    } else {
                        artDeferred.cancel()
                        lyricsDeferred.cancel()
                        runCatching { tmpFile.delete() }
                        "Couldn't download \"${track.title}\""
                    }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Download failed for ${track.id}", t)
                runCatching { tmpFile.delete() }
                "Download failed: ${t.message ?: t.javaClass.simpleName}"
            } finally {
                val disk = scanDiskSafe()
                mutableState.update { current ->
                    disk.copy(downloadingIds = current.downloadingIds - track.id)
                }
            }
        } catch (t: Throwable) {
            Log.e(TAG, "Outer download error for ${track.id}", t)
            mutableState.update { current ->
                current.copy(downloadingIds = current.downloadingIds - track.id)
            }
            return "Download error"
        }
    }

    private suspend fun resolveDownloadableStream(
        track: Track,
        quality: StreamQuality,
        bypassCache: Boolean = false,
    ): ResolvedAudioStream? {
        if (!bypassCache && isProgressiveHttpUrl(track.streamUri)) {
            return ResolvedAudioStream(track.id, track.streamUri, mapOf("User-Agent" to DEFAULT_UA))
        }
        val cached = runCatching { streamResolver.resolve(track.id, quality, bypassCache = bypassCache) }.getOrNull()
        if (cached != null && isProgressiveHttpUrl(cached.uri)) {
            return cached
        }
        val direct = runCatching { NewPipeClient.resolveAudioStream(track.id, quality) }.getOrNull()
        if (direct != null && isProgressiveHttpUrl(direct.uri)) {
            return direct
        }
        return null
    }

    /**
     * Downloads progressive audio in 1 MB HTTP Range chunks to bypass googlevideo.com's
     * single-request bandwidth throttle (typically 5x-10x faster than unchunked download).
     */
    private fun downloadChunkedToFile(
        url: String,
        headers: Map<String, String>,
        dest: File,
    ): Boolean = runCatching {
        dest.delete()
        val chunkSize = 1024L * 1024L // 1 MB chunks
        var offset = 0L
        var totalLength = -1L

        FileOutputStream(dest).use { output ->
            val buffer = ByteArray(64 * 1024)
            var reachedEof = false
            while (!reachedEof && (totalLength < 0L || offset < totalLength)) {
                val end = if (totalLength > 0L) minOf(offset + chunkSize - 1L, totalLength - 1L) else (offset + chunkSize - 1L)
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("User-Agent", headers["User-Agent"] ?: DEFAULT_UA)
                    .header("Accept", "*/*")
                    .header("Accept-Encoding", "identity")
                    .header("Range", "bytes=$offset-$end")
                headers.forEach { (k, v) ->
                    if (!k.equals("User-Agent", ignoreCase = true) && !k.equals("Range", ignoreCase = true) && k.isNotBlank() && v.isNotBlank()) {
                        runCatching { reqBuilder.header(k, v) }
                    }
                }
                okHttp.newCall(reqBuilder.build()).execute().use { resp ->
                    if (resp.code == 416) {
                        reachedEof = true
                        return@use
                    }
                    if (!resp.isSuccessful) {
                        return@runCatching false
                    }
                    val contentType = resp.header("Content-Type").orEmpty()
                    if (contentType.contains("text/html", ignoreCase = true)) {
                        return@runCatching false
                    }
                    // Parse Content-Range: bytes 0-1048575/4123456
                    if (totalLength < 0L) {
                        val cr = resp.header("Content-Range")
                        totalLength = cr?.substringAfter('/')?.trim()?.toLongOrNull() ?: -1L
                    }
                    val body = resp.body ?: return@runCatching false
                    var chunkRead = 0L
                    body.byteStream().use { input ->
                        var read: Int
                        while (input.read(buffer).also { read = it } != -1) {
                            output.write(buffer, 0, read)
                            chunkRead += read
                        }
                    }
                    if (chunkRead <= 0L) {
                        reachedEof = true
                        return@use
                    }
                    offset += chunkRead
                    if (resp.code == 200) {
                        totalLength = offset
                    }
                }
                if (totalLength < 0L && offset % chunkSize != 0L) break
            }
            output.flush()
        }
        dest.length() > MIN_VALID_BYTES
    }.onFailure { err ->
        Log.w(TAG, "Chunked download failed: ${err.message}")
        runCatching { dest.delete() }
    }.getOrDefault(false)

    private fun isProgressiveHttpUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return (url.startsWith("http://") || url.startsWith("https://")) &&
            !url.contains(".m3u8", ignoreCase = true)
    }

    private fun downloadToFile(
        url: String,
        headers: Map<String, String>,
        dest: File,
        useRangeHeader: Boolean,
    ): Boolean = runCatching {
        dest.delete()
        val reqBuilder = Request.Builder()
            .url(url)
            .header("User-Agent", headers["User-Agent"] ?: DEFAULT_UA)
            .header("Accept", "*/*")
        headers.forEach { (k, v) ->
            if (!k.equals("User-Agent", ignoreCase = true) && k.isNotBlank() && v.isNotBlank()) {
                runCatching { reqBuilder.header(k, v) }
            }
        }
        if (useRangeHeader) {
            reqBuilder.header("Range", "bytes=0-")
        }

        okHttp.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) {
                Log.w(TAG, "HTTP ${resp.code} downloading audio (range=$useRangeHeader)")
                return@runCatching false
            }
            val contentType = resp.header("Content-Type").orEmpty()
            if (contentType.contains("text/html", ignoreCase = true)) {
                Log.w(TAG, "Rejected HTML response while downloading audio")
                return@runCatching false
            }
            val body = resp.body ?: return@runCatching false
            body.byteStream().use { input ->
                FileOutputStream(dest).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                    }
                    output.flush()
                }
            }
            dest.length() > MIN_VALID_BYTES
        }
    }.onFailure { err ->
        Log.w(TAG, "downloadToFile failed (range=$useRangeHeader): ${err.message}")
        runCatching { dest.delete() }
    }.getOrDefault(false)

    suspend fun clearAllDownloads() = withContext(Dispatchers.IO) {
        runCatching {
            downloadsDir.listFiles()?.forEach { runCatching { it.delete() } }
        }
        refreshSafe(lastMessage = "Cleared downloads")
    }

    private fun readMetaMap(): MutableMap<String, DownloadedTrackMeta> = synchronized(this) {
        runCatching {
            if (!metaFile.exists()) return@runCatching mutableMapOf()
            val list = json.decodeFromString<List<DownloadedTrackMeta>>(metaFile.readText())
            list.associateBy { it.id }.toMutableMap()
        }.getOrDefault(mutableMapOf())
    }

    private fun writeMetaMap(map: Map<String, DownloadedTrackMeta>) = synchronized(this) {
        runCatching {
            downloadsDir.mkdirs()
            metaFile.writeText(json.encodeToString(map.values.toList()))
        }
    }

    private fun saveMeta(track: Track) {
        val map = readMetaMap()
        map[track.id] = DownloadedTrackMeta(
            id = track.id,
            title = track.title,
            artist = track.artist,
            duration = track.duration,
            artworkUrl = track.artworkUrl,
        )
        writeMetaMap(map)
    }

    private fun removeMeta(trackId: String) {
        val map = readMetaMap()
        if (map.remove(trackId) != null) {
            writeMetaMap(map)
        }
    }

    private fun refreshSafe(lastMessage: String? = null) {
        val disk = scanDiskSafe()
        mutableState.update { current ->
            disk.copy(downloadingIds = current.downloadingIds, lastMessage = lastMessage)
        }
    }

    private fun saveOfflineLyrics(safeId: String, track: Track) {
        runCatching {
            val fetched = LrcLibClient.fetchLyrics(track.title, track.artist) ?: return
            if (!fetched.isEmpty) {
                File(downloadsDir, "$safeId.lyrics.json").writeText(json.encodeToString(fetched))
            }
        }
    }

    private fun saveOfflineArtwork(safeId: String, artworkUrl: String?): String? {
        if (artworkUrl.isNullOrBlank()) return null
        val artFile = File(downloadsDir, "$safeId.jpg")
        return runCatching {
            val req = Request.Builder()
                .url(artworkUrl)
                .header("User-Agent", DEFAULT_UA)
                .build()
            okHttp.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val bytes = resp.body?.bytes() ?: return@use null
                if (bytes.size > 512) {
                    artFile.writeBytes(bytes)
                    Uri.fromFile(artFile).toString()
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun scanDiskSafe(): DownloadState = runCatching {
        val files = downloadsDir.listFiles { f -> f.isFile && f.name.endsWith(".audio") && f.length() > MIN_VALID_BYTES }
            .orEmpty()
        val ids = files.map { it.name.removeSuffix(".audio") }.toSet()
        val metaMap = readMetaMap()
        val tracks = ids.map { id ->
            val m = metaMap[id]
            val localArt = File(downloadsDir, "$id.jpg").takeIf { it.exists() && it.length() > 512 }
            Track(
                id = id,
                title = m?.title?.ifBlank { "Offline Track" } ?: "Offline Track",
                artist = m?.artist?.ifBlank { "Downloaded" } ?: "Downloaded",
                album = "",
                duration = m?.duration.orEmpty(),
                artworkSeed = id.hashCode().toLong().and(0x7FFFFFFF),
                streamUri = "",
                artworkUrl = localArt?.let { Uri.fromFile(it).toString() } ?: m?.artworkUrl,
            )
        }
        DownloadState(
            downloadedIds = ids,
            downloadedTracks = tracks,
            totalBytes = files.sumOf(File::length),
        )
    }.getOrDefault(DownloadState())

    private fun safeName(id: String): String = id.replace(Regex("[^A-Za-z0-9_-]"), "_")

    companion object {
        private const val TAG = "TrackDownloadManager"
        private const val MIN_VALID_BYTES = 8L * 1024L
        private const val DEFAULT_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"

        @Volatile
        private var instance: TrackDownloadManager? = null

        fun getInstance(context: Context): TrackDownloadManager {
            return instance ?: synchronized(this) {
                instance ?: TrackDownloadManager(context.applicationContext).also { instance = it }
            }
        }
    }
}
