package com.orbitsync.music.playback

import android.net.Uri
import android.util.Log
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import com.orbitsync.music.data.Ipv4FirstDns
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.io.InputStream
import java.util.concurrent.TimeUnit

/**
 * Media3 DataSource that fetches HTTP(S) audio streams in bounded 512 KB byte-range chunks
 * (`Range: bytes=start-end`).
 *
 * YouTube's googlevideo CDN rejects open-ended requests (`GET` with no Range or `Range: bytes=0-`)
 * with HTTP 403 Forbidden, while bounded range requests return HTTP 206 Partial Content
 * immediately and allow instant seeking and throttling-free playback.
 */
@UnstableApi
class ChunkedRangeDataSource(
    private val headers: Map<String, String>,
    private val knownContentLength: Long? = null,
    private val chunkSizeBytes: Long = DEFAULT_CHUNK_SIZE,
) : BaseDataSource(/* isNetwork = */ true) {

    class Factory(
        private val headers: Map<String, String>,
        private val knownContentLength: Long? = null,
        private val chunkSizeBytes: Long = DEFAULT_CHUNK_SIZE,
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource =
            ChunkedRangeDataSource(headers, knownContentLength, chunkSizeBytes)
    }

    private var currentUri: Uri? = null
    private var currentPosition: Long = 0L
    private var totalLength: Long = C.LENGTH_UNSET.toLong()
    private var requestedEndPosition: Long = C.LENGTH_UNSET.toLong()
    private var currentResponse: Response? = null
    private var currentStream: InputStream? = null
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        transferInitializing(dataSpec)
        currentUri = dataSpec.uri
        currentPosition = dataSpec.position.coerceAtLeast(0L)
        totalLength = knownContentLength?.takeIf { it > 0L } ?: C.LENGTH_UNSET.toLong()
        requestedEndPosition = if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
            currentPosition + dataSpec.length - 1L
        } else {
            C.LENGTH_UNSET.toLong()
        }

        // Open first bounded chunk immediately so ExoPlayer gets total length & verifies 206/200
        openNextChunk()
        opened = true
        transferStarted(dataSpec)

        if (dataSpec.length != C.LENGTH_UNSET.toLong()) {
            return dataSpec.length
        }
        return if (totalLength != C.LENGTH_UNSET.toLong()) {
            (totalLength - currentPosition).coerceAtLeast(0L)
        } else {
            C.LENGTH_UNSET.toLong()
        }
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (totalLength != C.LENGTH_UNSET.toLong() && currentPosition >= totalLength) {
            return C.RESULT_END_OF_INPUT
        }
        if (requestedEndPosition != C.LENGTH_UNSET.toLong() && currentPosition > requestedEndPosition) {
            return C.RESULT_END_OF_INPUT
        }

        while (true) {
            val stream = currentStream
            if (stream != null) {
                val bytesRead = stream.read(buffer, offset, length)
                if (bytesRead > 0) {
                    currentPosition += bytesRead
                    bytesTransferred(bytesRead)
                    return bytesRead
                }
                // Current chunk finished — close and advance to next bounded chunk
                closeCurrentChunk()
                if (totalLength != C.LENGTH_UNSET.toLong() && currentPosition >= totalLength) {
                    return C.RESULT_END_OF_INPUT
                }
                if (requestedEndPosition != C.LENGTH_UNSET.toLong() && currentPosition > requestedEndPosition) {
                    return C.RESULT_END_OF_INPUT
                }
            }

            if (!openNextChunk()) {
                return C.RESULT_END_OF_INPUT
            }
        }
    }

    private fun openNextChunk(): Boolean {
        closeCurrentChunk()
        val uriStr = currentUri?.toString() ?: return false
        if (totalLength != C.LENGTH_UNSET.toLong() && currentPosition >= totalLength) {
            return false
        }
        if (requestedEndPosition != C.LENGTH_UNSET.toLong() && currentPosition > requestedEndPosition) {
            return false
        }

        var endByte = currentPosition + chunkSizeBytes - 1L
        if (totalLength != C.LENGTH_UNSET.toLong()) {
            endByte = minOf(endByte, totalLength - 1L)
        }
        if (requestedEndPosition != C.LENGTH_UNSET.toLong()) {
            endByte = minOf(endByte, requestedEndPosition)
        }
        if (endByte < currentPosition) return false

        val reqBuilder = Request.Builder()
            .url(uriStr)
            .header("Range", "bytes=$currentPosition-$endByte")
            .header("Accept-Encoding", "identity")
        headers.forEach { (k, v) ->
            if (v.isNotBlank() && !k.equals("Range", ignoreCase = true)) {
                reqBuilder.header(k, v)
            }
        }

        var lastError: IOException? = null
        for (attempt in 0..2) {
            try {
                val response = sharedClient.newCall(reqBuilder.build()).execute()
                if (response.code == 416) {
                    response.close()
                    return false
                }
                if (!response.isSuccessful) {
                    val code = response.code
                    response.close()
                    throw IOException("ChunkedRangeDataSource HTTP $code for range $currentPosition-$endByte")
                }

                // Parse total content length from Content-Range: bytes start-end/total
                val contentRange = response.header("Content-Range")
                if (contentRange != null) {
                    val slashIdx = contentRange.lastIndexOf('/')
                    if (slashIdx > 0 && slashIdx < contentRange.length - 1) {
                        val parsedTotal = contentRange.substring(slashIdx + 1).trim().toLongOrNull()
                        if (parsedTotal != null && parsedTotal > 0L) {
                            totalLength = parsedTotal
                        }
                    }
                } else if (response.code == 200) {
                    val len = response.body?.contentLength() ?: -1L
                    if (len > 0L && currentPosition == 0L) {
                        totalLength = len
                    }
                }

                val bodyStream = response.body?.byteStream()
                if (bodyStream == null) {
                    response.close()
                    throw IOException("Empty response body")
                }
                currentResponse = response
                currentStream = bodyStream
                return true
            } catch (io: IOException) {
                lastError = io
                if (attempt < 2) {
                    Log.w(TAG, "Chunk retry #${attempt + 1} at byte $currentPosition: ${io.message}")
                    runCatching { Thread.sleep(if (attempt == 0) 200L else 500L) }
                }
            } catch (t: Throwable) {
                throw IOException("ChunkedRangeDataSource error: ${t.message}", t)
            }
        }
        throw lastError ?: IOException("ChunkedRangeDataSource failed at byte $currentPosition")
    }

    private fun closeCurrentChunk() {
        runCatching { currentStream?.close() }
        runCatching { currentResponse?.close() }
        currentStream = null
        currentResponse = null
    }

    override fun getUri(): Uri? = currentUri

    override fun close() {
        closeCurrentChunk()
        currentUri = null
        if (opened) {
            opened = false
            transferEnded()
        }
    }

    companion object {
        private const val TAG = "ChunkedRangeDS"
        private const val DEFAULT_CHUNK_SIZE = 1024L * 1024L // 1 MB per bounded 206 request

        val sharedClient: OkHttpClient by lazy {
            OkHttpClient.Builder()
                .dns(Ipv4FirstDns)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .followRedirects(true)
                .build()
        }
    }
}
