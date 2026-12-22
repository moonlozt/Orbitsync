package com.orbitsync.music.playback

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class PlaybackSnapshot(
    val trackId: String? = null,
    val title: String = "",
    val artist: String = "",
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val isResolving: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bitrateKbps: Int? = null,
    val transport: String? = null,
    val error: String? = null,
)

object PlaybackConnection {
    private val mutableSnapshot = MutableStateFlow(PlaybackSnapshot())
    val snapshot = mutableSnapshot.asStateFlow()

    @Volatile
    var onSkipNextRequested: (() -> Unit)? = null

    @Volatile
    var onSkipPreviousRequested: (() -> Unit)? = null

    @Volatile
    var onToggleFavoriteRequested: (() -> Unit)? = null

    @Volatile
    var onCycleRepeatRequested: (() -> Unit)? = null

    @Volatile
    var skipSilenceEnabled: Boolean = false

    @Volatile
    var skipOnErrorEnabled: Boolean = true

    @Volatile
    var playbackSpeed: Float = 1.0f

    @Volatile
    var varispeedEnabled: Boolean = false

    @Volatile
    var audioNormalizationEnabled: Boolean = false

    @Volatile
    var normalizationGainDb: Int = 6

    @Volatile
    var stopOnTaskClearEnabled: Boolean = true

    fun play(
        context: Context,
        track: Track,
        quality: StreamQuality = StreamQuality.HIGH,
        isFavorite: Boolean = false,
        isRepeatOne: Boolean = false,
    ) {
        publish(
            PlaybackSnapshot(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                artworkUrl = track.artworkUrl,
                isResolving = true,
            ),
        )
        send(context, OrbitsyncPlaybackService.ACTION_PLAY_TRACK) {
            putExtra(OrbitsyncPlaybackService.EXTRA_ID, track.id)
            putExtra(OrbitsyncPlaybackService.EXTRA_TITLE, track.title)
            putExtra(OrbitsyncPlaybackService.EXTRA_ARTIST, track.artist)
            putExtra(OrbitsyncPlaybackService.EXTRA_URI, track.streamUri)
            putExtra(OrbitsyncPlaybackService.EXTRA_ARTWORK_URL, track.artworkUrl.orEmpty())
            putExtra(OrbitsyncPlaybackService.EXTRA_QUALITY, quality.name)
            putExtra(OrbitsyncPlaybackService.EXTRA_IS_FAVORITE, isFavorite)
            putExtra(OrbitsyncPlaybackService.EXTRA_IS_REPEAT_ONE, isRepeatOne)
        }
    }

    fun toggle(context: Context, fromRemoteSync: Boolean = false) =
        send(context, OrbitsyncPlaybackService.ACTION_TOGGLE) {
            if (fromRemoteSync) putExtra(OrbitsyncPlaybackService.EXTRA_FROM_REMOTE_SYNC, true)
        }

    fun seekTo(context: Context, positionMs: Long, fromRemoteSync: Boolean = false) {
        send(context, OrbitsyncPlaybackService.ACTION_SEEK) {
            putExtra(OrbitsyncPlaybackService.EXTRA_POSITION_MS, positionMs.coerceAtLeast(0L))
            if (fromRemoteSync) putExtra(OrbitsyncPlaybackService.EXTRA_FROM_REMOTE_SYNC, true)
        }
    }

    fun setQuality(context: Context, quality: StreamQuality) {
        send(context, OrbitsyncPlaybackService.ACTION_SET_QUALITY) {
            putExtra(OrbitsyncPlaybackService.EXTRA_QUALITY, quality.name)
        }
    }

    fun syncAudioSettings(
        context: Context,
        skipSilence: Boolean,
        skipOnError: Boolean,
        speed: Float,
        varispeed: Boolean,
        normalization: Boolean,
        gainDb: Int,
        stopOnTaskClear: Boolean,
    ) {
        skipSilenceEnabled = skipSilence
        skipOnErrorEnabled = skipOnError
        playbackSpeed = speed.coerceIn(0.5f, 2.0f)
        varispeedEnabled = varispeed
        audioNormalizationEnabled = normalization
        normalizationGainDb = gainDb.coerceIn(3, 9)
        stopOnTaskClearEnabled = stopOnTaskClear
        if (mutableSnapshot.value.trackId != null) {
            send(context, OrbitsyncPlaybackService.ACTION_SYNC_AUDIO_SETTINGS)
        }
    }

    fun syncNotificationMeta(context: Context, isFavorite: Boolean, isRepeatOne: Boolean) {
        if (mutableSnapshot.value.trackId == null) return
        send(context, OrbitsyncPlaybackService.ACTION_SYNC_META) {
            putExtra(OrbitsyncPlaybackService.EXTRA_IS_FAVORITE, isFavorite)
            putExtra(OrbitsyncPlaybackService.EXTRA_IS_REPEAT_ONE, isRepeatOne)
        }
    }

    private fun send(context: Context, action: String, extras: Intent.() -> Unit = {}) {
        val intent = Intent(context.applicationContext, OrbitsyncPlaybackService::class.java)
            .setAction(action)
            .apply(extras)
        try {
            context.applicationContext.startService(intent)
        } catch (_: IllegalStateException) {
            try {
                ContextCompat.startForegroundService(context.applicationContext, intent)
            } catch (_: Exception) {
                // Guard against OEM background restrictions
            }
        } catch (_: Exception) {
            // Guard against OEM background restrictions
        }
    }

    internal fun publish(snapshot: PlaybackSnapshot) {
        mutableSnapshot.value = snapshot
    }
}
