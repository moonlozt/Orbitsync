package com.orbitsync.music.playback

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import com.metrolist.innertubex.sabr.ExperimentalSabrApi
import com.metrolist.innertubex.sabr.SabrAudioStream
import com.metrolist.innertubex.sabr.SabrBootstrap
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.IOException

/**
 * Media3 DataSource bridging InnerTubeX's [SabrAudioStream] into ExoPlayer.
 * Streams SABR/UMP audio chunks incrementally through a bounded channel.
 */
@UnstableApi
@OptIn(ExperimentalSabrApi::class)
class SabrDataSource(
    private val httpClient: HttpClient,
    private val bootstrap: SabrBootstrap,
    private val playbackPositionMs: () -> Long,
) : BaseDataSource(/* isNetwork = */ true) {

    class Factory(
        private val httpClient: HttpClient,
        private val bootstrap: SabrBootstrap,
        private val playbackPositionMs: () -> Long,
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource =
            SabrDataSource(httpClient, bootstrap, playbackPositionMs)
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var collectorJob: Job? = null
    private var chunkChannel: Channel<ByteArray>? = null
    private var currentChunk: ByteArray? = null
    private var currentOffset: Int = 0
    private var currentUri: Uri? = null
    private var streamError: Throwable? = null
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        currentUri = dataSpec.uri
        streamError = null
        currentChunk = null
        currentOffset = 0

        val channel = Channel<ByteArray>(capacity = 16)
        chunkChannel = channel

        val sabrStream = SabrAudioStream(
            httpClient = httpClient,
            bootstrap = bootstrap,
            playbackPositionMs = playbackPositionMs,
        )

        collectorJob = scope.launch {
            try {
                sabrStream.bytes().collect { bytes ->
                    if (bytes.isNotEmpty()) {
                        channel.send(bytes)
                    }
                }
                channel.close()
            } catch (t: Throwable) {
                streamError = t
                channel.close(t)
            }
        }

        opened = true
        transferStarted(dataSpec)
        return bootstrap.contentLengthBytes ?: C.LENGTH_UNSET.toLong()
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        val channel = chunkChannel ?: return C.RESULT_END_OF_INPUT

        while (currentChunk == null || currentOffset >= (currentChunk?.size ?: 0)) {
            val next = runBlocking { channel.receiveCatching() }
            if (next.isClosed) {
                val err = next.exceptionOrNull() ?: streamError
                if (err != null) {
                    throw IOException("InnerTubeX SABR stream failed", err)
                }
                return C.RESULT_END_OF_INPUT
            }
            currentChunk = next.getOrNull()
            currentOffset = 0
        }

        val chunk = currentChunk ?: return C.RESULT_END_OF_INPUT
        val bytesToCopy = minOf(length, chunk.size - currentOffset)
        System.arraycopy(chunk, currentOffset, buffer, offset, bytesToCopy)
        currentOffset += bytesToCopy
        bytesTransferred(bytesToCopy)
        return bytesToCopy
    }

    override fun getUri(): Uri? = currentUri

    override fun close() {
        collectorJob?.cancel()
        collectorJob = null
        chunkChannel?.close()
        chunkChannel = null
        currentChunk = null
        currentOffset = 0
        currentUri = null
        if (opened) {
            opened = false
            transferEnded()
        }
    }
}
