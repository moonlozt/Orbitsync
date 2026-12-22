package com.orbitsync.music.data

import android.util.Log
import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.InnerTubeLogger
import com.metrolist.innertubex.cipher.PlayerConfigRepository
import com.metrolist.innertubex.cipher.RemotePlayerConfigStore
import com.metrolist.innertubex.cipher.YouTubeCipherService
import com.metrolist.innertubex.extraction.AudioQuality
import com.metrolist.innertubex.extraction.ContentHints
import com.metrolist.innertubex.extraction.InnerTubeExtractor
import com.metrolist.innertubex.extraction.YtConfigParserImpl
import com.metrolist.innertubex.sabr.SabrBootstrap
import com.orbitsync.music.domain.StreamQuality
import io.ktor.client.HttpClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap

data class ResolvedAudioStream(
    val videoId: String,
    val uri: String,
    val headers: Map<String, String>,
    val mimeType: String? = null,
    val bitrate: Int? = null,
    val contentLengthBytes: Long? = null,
    val sabrBootstrap: SabrBootstrap? = null,
)

/**
 * Process-wide warm InnerTubeX audio stream resolver with:
 * 1. In-memory cache (20 min for direct URLs, 10 min for SABR bootstraps)
 * 2. In-flight request deduplication (if prefetch is already running, resolve() awaits it)
 * 3. Primary: InnerTubeX (v0.13.2) cipher + SABR extractor
 * 4. Fallback: TeamNewPipe/NewPipeExtractor (v0.27.1)
 */
class InnerTubeStreamResolver {
    val httpClient: HttpClient by lazy { createInnerTubeHttpClient() }
    private val logger = InnerTubeLogger { event ->
        Log.d(TAG, "[${event.level}] ${event.tag}: ${event.message}")
    }
    private val innerTube by lazy { InnerTube(httpClient = httpClient, logger = logger) }
    private val configStore by lazy {
        RemotePlayerConfigStore(
            httpClient = innerTube.httpClient,
            repository = PlayerConfigRepository.disabled(),
        )
    }
    private val cipher by lazy { YouTubeCipherService(innerTube.httpClient, configStore, logger = logger) }
    private val extractor by lazy {
        InnerTubeExtractor(
            configParser = YtConfigParserImpl(
                innerTube.httpClient,
                innerTube,
                configStore,
                cipherService = cipher,
                logger = logger,
            ),
            cipherService = cipher,
            innerTube = innerTube,
            logger = logger,
        )
    }

    suspend fun resolve(
        videoId: String,
        quality: StreamQuality = StreamQuality.HIGH,
        bypassCache: Boolean = false,
    ): ResolvedAudioStream? {
        val cacheKey = "$videoId:${quality.name}"
        if (!bypassCache) {
            getCachedIfFresh(cacheKey)?.let { return it }
        }

        // Deduplicate concurrent calls (e.g., user taps Next while background prefetch is in progress)
        if (!bypassCache) {
            inFlight[cacheKey]?.let { existing ->
                return runCatching { existing.await() }.getOrNull()
            }
        }

        val deferred = CompletableDeferred<ResolvedAudioStream?>()
        if (!bypassCache) {
            val prev = inFlight.putIfAbsent(cacheKey, deferred)
            if (prev != null) {
                return runCatching { prev.await() }.getOrNull()
            }
        }

        try {
            // 1. Primary: InnerTubeX v0.13.2 (full-length SABR + cipher — no 1-minute PoToken cutoff!)
            val innerTubeStream = extractViaInnerTube(videoId, quality)
            if (innerTubeStream != null) {
                streamCache[cacheKey] = CachedStream(innerTubeStream, System.currentTimeMillis())
                deferred.complete(innerTubeStream)
                return innerTubeStream
            }

            // 2. Secondary: NewPipeExtractor anonymous YouTube Music stream extraction
            val newPipeStream = runCatching {
                NewPipeClient.resolveAudioStream(videoId, quality)
            }.onFailure { err ->
                Log.w(TAG, "NewPipeExtractor fallback failed for $videoId: ${err.message}")
            }.getOrNull()
            if (newPipeStream != null) {
                streamCache[cacheKey] = CachedStream(newPipeStream, System.currentTimeMillis())
                deferred.complete(newPipeStream)
                return newPipeStream
            }

            // 3. Last-resort fallback: Direct InnerTube player API
            val directStream = runCatching {
                YouTubeMusicApiClient.resolveAudioStreamDirect(videoId, quality)
            }.onFailure { err ->
                Log.w(TAG, "Direct InnerTube fallback failed for $videoId: ${err.message}")
            }.getOrNull()
            if (directStream != null) {
                streamCache[cacheKey] = CachedStream(directStream, System.currentTimeMillis())
                deferred.complete(directStream)
                return directStream
            }

            deferred.complete(null)
            return null
        } catch (t: Throwable) {
            deferred.complete(null)
            throw t
        } finally {
            inFlight.remove(cacheKey, deferred)
        }
    }

    /**
     * Pre-resolves and caches the next track in the background using the exact same
     * warm InnerTubeX extractor so auto-next and manual Skip Next start instantaneously.
     */
    suspend fun prefetch(videoId: String, quality: StreamQuality = StreamQuality.HIGH) {
        val cacheKey = "$videoId:${quality.name}"
        if (getCachedIfFresh(cacheKey) != null) return
        runCatching { resolve(videoId, quality, bypassCache = false) }
    }

    /**
     * Evicts any failed cached URL and attempts fallback resolution via NewPipeExtractor or fresh InnerTubeX.
     */
    suspend fun resolveFallback(
        videoId: String,
        quality: StreamQuality = StreamQuality.HIGH,
        attempt: Int = 1,
    ): ResolvedAudioStream? {
        val cacheKey = "$videoId:${quality.name}"
        streamCache.remove(cacheKey)

        val fallback = when (attempt) {
            1 -> runCatching { NewPipeClient.resolveAudioStream(videoId, quality) }.getOrNull()
                ?: extractViaInnerTube(videoId, quality)
            else -> extractViaInnerTube(videoId, quality)
                ?: runCatching { NewPipeClient.resolveAudioStream(videoId, quality) }.getOrNull()
        }
        if (fallback != null) {
            streamCache[cacheKey] = CachedStream(fallback, System.currentTimeMillis())
        }
        return fallback
    }

    private fun getCachedIfFresh(cacheKey: String): ResolvedAudioStream? {
        val cached = streamCache[cacheKey] ?: return null
        val ttl = if (cached.stream.sabrBootstrap != null) SABR_CACHE_TTL_MS else DIRECT_CACHE_TTL_MS
        return if (System.currentTimeMillis() - cached.cachedAtMs < ttl) {
            cached.stream
        } else {
            streamCache.remove(cacheKey)
            null
        }
    }

    private suspend fun extractViaInnerTube(
        videoId: String,
        quality: StreamQuality,
    ): ResolvedAudioStream? {
        val targetQuality = when (quality) {
            StreamQuality.LOW -> AudioQuality.LOW
            StreamQuality.MEDIUM -> AudioQuality.AUTO
            StreamQuality.HIGH -> AudioQuality.HIGH
        }
        val stream = withTimeoutOrNull(12_000L) {
            runCatching {
                extractor.extract(
                    videoId = videoId,
                    hints = ContentHints(wantVideo = false),
                    audioQuality = targetQuality,
                )
            }.onFailure { err ->
                Log.e(TAG, "InnerTubeX extract failed for $videoId", err)
            }.getOrNull()
        } ?: return null

        return ResolvedAudioStream(
            videoId = stream.videoId,
            uri = stream.audioUrl,
            headers = stream.headers,
            mimeType = stream.mimeType,
            bitrate = stream.bitrate,
            contentLengthBytes = stream.contentLengthBytes,
            sabrBootstrap = stream.sabrBootstrap,
        )
    }

    fun close() {
        // Singleton stays warm across service lifecycle for instant playback
    }

    private data class CachedStream(
        val stream: ResolvedAudioStream,
        val cachedAtMs: Long,
    )

    companion object {
        private const val TAG = "InnerTubeStreamResolver"
        private const val DIRECT_CACHE_TTL_MS = 20L * 60L * 1000L
        private const val SABR_CACHE_TTL_MS = 10L * 60L * 1000L
        private val streamCache = ConcurrentHashMap<String, CachedStream>()
        private val inFlight = ConcurrentHashMap<String, CompletableDeferred<ResolvedAudioStream?>>()

        val shared: InnerTubeStreamResolver by lazy { InnerTubeStreamResolver() }
    }
}
