package com.orbitsync.music.playback

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.MediaStyleNotificationHelper
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import coil.Coil
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.orbitsync.music.MainActivity
import com.orbitsync.music.R
import com.orbitsync.music.data.AppCacheRepository
import com.orbitsync.music.data.InnerTubeStreamResolver
import com.orbitsync.music.data.ListenTogetherClient
import com.orbitsync.music.data.ResolvedAudioStream
import com.orbitsync.music.data.SponsorBlockClient
import com.orbitsync.music.data.SponsorSegment
import com.orbitsync.music.data.TrackDownloadManager
import com.orbitsync.music.domain.StreamQuality
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

@OptIn(UnstableApi::class)
class OrbitsyncPlaybackService : MediaSessionService() {
    private lateinit var player: ExoPlayer
    private lateinit var mediaSession: MediaSession
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val streamResolver: InnerTubeStreamResolver = InnerTubeStreamResolver.shared

    private var resolutionJob: Job? = null
    private var artworkJob: Job? = null
    private var sponsorBlockJob: Job? = null
    private var progressJob: Job? = null
    private var currentSponsorSegments: List<SponsorSegment> = emptyList()
    private var lastSkippedSegmentEndMs: Long = -1L
    private var currentQuality: StreamQuality = StreamQuality.HIGH
    private var currentBitrateKbps: Int? = null
    private var currentTransport: String? = null
    private var currentTrackId: String? = null
    private var currentTitle: String = ""
    private var currentArtist: String = ""
    private var currentArtworkUrl: String? = null
    private var currentArtworkBitmap: Bitmap? = null
    private var currentArtworkBytes: ByteArray? = null
    private var currentIsFavorite: Boolean = false
    private var currentIsRepeatOne: Boolean = false
    private var isForegroundStarted: Boolean = false
    private var currentRetryAttempt: Int = 0
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var attachedAudioSessionId: Int = C.AUDIO_SESSION_ID_UNSET

    @Volatile
    private var lastKnownPositionMs: Long = 0L
    private var lastListeningTickMs: Long = 0L
    private var pendingListeningMs: Long = 0L

    override fun onCreate() {
        System.setProperty("java.net.preferIPv4Stack", "true")
        super.onCreate()
        ensureNotificationChannel()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        // Fast 250ms playback start + full-song buffering (5 min forward & 5 min back-buffer)
        // so songs start immediately and scrubbing forward or backward never stalls.
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                15_000,
                180_000,
                500,
                1_000,
            )
            .setBackBuffer(180_000, true)
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build().also { exoPlayer ->
            exoPlayer.setAudioAttributes(audioAttributes, true)
            exoPlayer.setHandleAudioBecomingNoisy(true)
            exoPlayer.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    publishState()
                    postMediaNotification(forceForeground = isPlaying)
                    if (isPlaying) {
                        lastListeningTickMs = SystemClock.elapsedRealtime()
                        startProgressTicker()
                    } else {
                        flushPendingListeningTime(forceDiskFlush = true)
                        stopProgressTicker()
                    }
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    publishState()
                    if (playbackState == Player.STATE_READY || playbackState == Player.STATE_BUFFERING) {
                        postMediaNotification(forceForeground = player.isPlaying)
                    } else if (playbackState == Player.STATE_ENDED) {
                        mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
                    }
                }

                override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                    publishState()
                    postMediaNotification(forceForeground = player.isPlaying)
                }

                override fun onAudioSessionIdChanged(audioSessionId: Int) {
                    applyAudioSettings(audioSessionId)
                }

                override fun onPlayerError(error: PlaybackException) {
                    stopProgressTicker()
                    val failedId = player.currentMediaItem?.mediaId ?: currentTrackId
                    val failedTitle = player.currentMediaItem?.mediaMetadata?.title?.toString() ?: currentTitle
                    val failedArtist = player.currentMediaItem?.mediaMetadata?.artist?.toString() ?: currentArtist
                    val failedArt = currentArtworkUrl

                    if (failedId != null && currentRetryAttempt < 2 && currentTransport != "Offline") {
                        currentRetryAttempt++
                        val attemptNum = currentRetryAttempt
                        val resumeMs = lastKnownPositionMs.coerceAtLeast(player.currentPosition.coerceAtLeast(0L))
                        Log.w("OrbitsyncPlayback", "Playback error (${error.errorCodeName}) for $failedId at ${resumeMs}ms — retry #$attemptNum")
                        resolutionJob?.cancel()
                        resolutionJob = serviceScope.launch {
                            val fallback = withContext(Dispatchers.IO) {
                                runCatching { streamResolver.resolveFallback(failedId, currentQuality, attemptNum) }.getOrNull()
                            }
                            if (fallback != null && currentTrackId == failedId) {
                                playInnerTubeStream(
                                    id = failedId,
                                    title = failedTitle,
                                    artist = failedArtist,
                                    artworkUrl = failedArt,
                                    stream = fallback,
                                    bypassDiskCache = true,
                                    startPositionMs = resumeMs,
                                )
                            } else if (currentTrackId == failedId) {
                                if (PlaybackConnection.skipOnErrorEnabled) {
                                    mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
                                } else {
                                    PlaybackConnection.publish(
                                        PlaybackSnapshot(
                                            trackId = failedId,
                                            title = failedTitle,
                                            artist = failedArtist,
                                            artworkUrl = failedArt,
                                            error = error.errorCodeName,
                                        ),
                                    )
                                }
                            }
                        }
                        return
                    }

                    if (PlaybackConnection.skipOnErrorEnabled) {
                        mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
                        return
                    }

                    PlaybackConnection.publish(
                        PlaybackSnapshot(
                            trackId = failedId,
                            title = failedTitle,
                            artist = failedArtist,
                            artworkUrl = failedArt,
                            error = error.errorCodeName,
                        ),
                    )
                }
            })
        }
        applyAudioSettings()

        fun isGuestLocked(): Boolean {
            val lt = ListenTogetherClient.state.value
            return lt.inRoom && !lt.isHost
        }

        val sessionPlayer = object : ForwardingPlayer(player) {
            override fun getAvailableCommands(): Player.Commands {
                return super.getAvailableCommands()
                    .buildUpon()
                    .add(COMMAND_SEEK_TO_NEXT)
                    .add(COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                    .add(COMMAND_SEEK_TO_PREVIOUS)
                    .add(COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .build()
            }

            override fun isCommandAvailable(command: Int): Boolean {
                return when (command) {
                    COMMAND_SEEK_TO_NEXT,
                    COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
                    COMMAND_SEEK_TO_PREVIOUS,
                    COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
                    -> true
                    else -> super.isCommandAvailable(command)
                }
            }

            override fun play() {
                if (isGuestLocked()) return
                super.play()
            }

            override fun pause() {
                if (isGuestLocked()) return
                super.pause()
            }

            override fun setPlayWhenReady(playWhenReady: Boolean) {
                if (isGuestLocked()) return
                super.setPlayWhenReady(playWhenReady)
            }

            override fun stop() {
                if (isGuestLocked()) return
                super.stop()
            }

            override fun seekTo(positionMs: Long) {
                if (isGuestLocked()) return
                super.seekTo(positionMs)
            }

            override fun seekTo(mediaItemIndex: Int, positionMs: Long) {
                if (isGuestLocked()) return
                super.seekTo(mediaItemIndex, positionMs)
            }

            override fun seekForward() {
                if (isGuestLocked()) return
                super.seekForward()
            }

            override fun seekBack() {
                if (isGuestLocked()) return
                super.seekBack()
            }

            override fun seekToNext() {
                if (isGuestLocked()) return
                mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
            }

            override fun seekToNextMediaItem() {
                if (isGuestLocked()) return
                mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
            }

            override fun seekToPrevious() {
                if (isGuestLocked()) return
                mainHandler.post { PlaybackConnection.onSkipPreviousRequested?.invoke() }
            }

            override fun seekToPreviousMediaItem() {
                if (isGuestLocked()) return
                mainHandler.post { PlaybackConnection.onSkipPreviousRequested?.invoke() }
            }
        }

        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val callback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
            ): MediaSession.ConnectionResult {
                val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS
                    .buildUpon()
                    .add(SessionCommand(CMD_TOGGLE_FAVORITE, Bundle.EMPTY))
                    .add(SessionCommand(CMD_CYCLE_REPEAT, Bundle.EMPTY))
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(sessionCommands)
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle,
            ): ListenableFuture<SessionResult> {
                when (customCommand.customAction) {
                    CMD_TOGGLE_FAVORITE -> {
                        currentIsFavorite = !currentIsFavorite
                        updateCustomLayout()
                        postMediaNotification(forceForeground = player.isPlaying)
                        mainHandler.post { PlaybackConnection.onToggleFavoriteRequested?.invoke() }
                    }
                    CMD_CYCLE_REPEAT -> {
                        currentIsRepeatOne = !currentIsRepeatOne
                        updateCustomLayout()
                        postMediaNotification(forceForeground = player.isPlaying)
                        mainHandler.post { PlaybackConnection.onCycleRepeatRequested?.invoke() }
                    }
                }
                return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
            }
        }

        mediaSession = MediaSession.Builder(this, sessionPlayer)
            .setSessionActivity(openAppIntent)
            .setCallback(callback)
            .build()
        addSession(mediaSession)
        updateCustomLayout()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession = mediaSession

    // Override so MediaSessionService doesn't replace our custom 5-button MediaStyle notification
    override fun onUpdateNotification(session: MediaSession, startInForegroundRequired: Boolean) {
        if (currentTitle.isNotBlank()) {
            postMediaNotification(forceForeground = startInForegroundRequired || player.isPlaying)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val ltState = ListenTogetherClient.state.value
        val guestLocked = ltState.inRoom && !ltState.isHost
        val fromRemoteSync = intent?.getBooleanExtra(EXTRA_FROM_REMOTE_SYNC, false) == true

        when (intent?.action) {
            ACTION_PLAY_TRACK -> playTrack(intent)
            ACTION_TOGGLE -> {
                if (guestLocked && !fromRemoteSync) {
                    postMediaNotification(forceForeground = player.isPlaying)
                } else {
                    if (player.isPlaying) player.pause() else player.play()
                    postMediaNotification(forceForeground = player.isPlaying)
                }
            }
            ACTION_PREVIOUS -> if (!guestLocked) mainHandler.post { PlaybackConnection.onSkipPreviousRequested?.invoke() }
            ACTION_NEXT -> if (!guestLocked) mainHandler.post { PlaybackConnection.onSkipNextRequested?.invoke() }
            ACTION_TOGGLE_FAVORITE -> {
                currentIsFavorite = !currentIsFavorite
                updateCustomLayout()
                postMediaNotification(forceForeground = player.isPlaying)
                mainHandler.post { PlaybackConnection.onToggleFavoriteRequested?.invoke() }
            }
            ACTION_CYCLE_REPEAT -> {
                if (!guestLocked) {
                    currentIsRepeatOne = !currentIsRepeatOne
                    updateCustomLayout()
                    postMediaNotification(forceForeground = player.isPlaying)
                    mainHandler.post { PlaybackConnection.onCycleRepeatRequested?.invoke() }
                }
            }
            ACTION_SYNC_META -> {
                currentIsFavorite = intent.getBooleanExtra(EXTRA_IS_FAVORITE, currentIsFavorite)
                currentIsRepeatOne = intent.getBooleanExtra(EXTRA_IS_REPEAT_ONE, currentIsRepeatOne)
                updateCustomLayout()
                if (currentTitle.isNotBlank()) postMediaNotification(forceForeground = player.isPlaying)
            }
            ACTION_SEEK -> {
                if (!guestLocked || fromRemoteSync) {
                    val positionMs = intent.getLongExtra(EXTRA_POSITION_MS, 0L)
                    player.seekTo(positionMs)
                    lastKnownPositionMs = positionMs
                    publishState()
                }
            }
            ACTION_SET_QUALITY -> {
                val name = intent.getStringExtra(EXTRA_QUALITY)
                currentQuality = StreamQuality.entries.firstOrNull { it.name == name } ?: StreamQuality.HIGH
            }
            ACTION_SYNC_AUDIO_SETTINGS -> {
                applyAudioSettings()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    private fun applyAudioSettings(sessionIdOverride: Int = C.AUDIO_SESSION_ID_UNSET) {
        if (!::player.isInitialized) return
        runCatching {
            player.skipSilenceEnabled = PlaybackConnection.skipSilenceEnabled
            val speed = PlaybackConnection.playbackSpeed.coerceIn(0.5f, 2.0f)
            val pitch = if (PlaybackConnection.varispeedEnabled) speed else 1.0f
            player.playbackParameters = PlaybackParameters(speed, pitch)
        }
        val sessionId = if (sessionIdOverride != C.AUDIO_SESSION_ID_UNSET) sessionIdOverride else player.audioSessionId
        if (sessionId != C.AUDIO_SESSION_ID_UNSET && sessionId != 0) {
            runCatching {
                if (loudnessEnhancer == null || attachedAudioSessionId != sessionId) {
                    loudnessEnhancer?.release()
                    loudnessEnhancer = LoudnessEnhancer(sessionId)
                    attachedAudioSessionId = sessionId
                }
                loudnessEnhancer?.setTargetGain(PlaybackConnection.normalizationGainDb.coerceIn(3, 9) * 100)
                loudnessEnhancer?.enabled = PlaybackConnection.audioNormalizationEnabled
            }
        }
    }

    private fun updateCustomLayout() {
        if (!::mediaSession.isInitialized) return
        val favButton = CommandButton.Builder()
            .setDisplayName(if (currentIsFavorite) "Remove favorite" else "Favorite")
            .setIconResId(if (currentIsFavorite) R.drawable.ic_notif_heart_filled else R.drawable.ic_notif_heart_outline)
            .setSessionCommand(SessionCommand(CMD_TOGGLE_FAVORITE, Bundle.EMPTY))
            .build()
        val repeatButton = CommandButton.Builder()
            .setDisplayName("Repeat")
            .setIconResId(if (currentIsRepeatOne) R.drawable.ic_notif_repeat_one else R.drawable.ic_notif_repeat)
            .setSessionCommand(SessionCommand(CMD_CYCLE_REPEAT, Bundle.EMPTY))
            .build()
        mediaSession.setCustomLayout(listOf(favButton, repeatButton))
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java) ?: return
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Now Playing",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Music playback controls"
                    setShowBadge(false)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    private fun serviceActionIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, OrbitsyncPlaybackService::class.java).setAction(action)
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun buildMediaNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            100,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val isPlayingNow = ::player.isInitialized && player.isPlaying

        // Exact 5-button layout matching Android 14+ SystemUI Media Controls:
        // [0: Heart] [1: Prev] [2: Play/Pause] [3: Next] [4: Repeat]
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notif_orbitsync)
            .setContentTitle(currentTitle.ifBlank { "Orbitsync" })
            .setContentText(currentArtist)
            .setContentIntent(openAppIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(isPlayingNow)
            .addAction(
                if (currentIsFavorite) R.drawable.ic_notif_heart_filled else R.drawable.ic_notif_heart_outline,
                "Favorite",
                serviceActionIntent(ACTION_TOGGLE_FAVORITE, 1),
            )
            .addAction(
                R.drawable.ic_notif_prev,
                "Previous",
                serviceActionIntent(ACTION_PREVIOUS, 2),
            )
            .addAction(
                if (isPlayingNow) R.drawable.ic_notif_pause else R.drawable.ic_notif_play,
                if (isPlayingNow) "Pause" else "Play",
                serviceActionIntent(ACTION_TOGGLE, 3),
            )
            .addAction(
                R.drawable.ic_notif_next,
                "Next",
                serviceActionIntent(ACTION_NEXT, 4),
            )
            .addAction(
                if (currentIsRepeatOne) R.drawable.ic_notif_repeat_one else R.drawable.ic_notif_repeat,
                "Repeat",
                serviceActionIntent(ACTION_CYCLE_REPEAT, 5),
            )
            .setStyle(
                MediaStyleNotificationHelper.MediaStyle(mediaSession)
                    .setShowActionsInCompactView(1, 2, 3),
            )

        currentArtworkBitmap?.let { builder.setLargeIcon(it) }
        return builder.build()
    }

    private fun postMediaNotification(forceForeground: Boolean) {
        if (!::mediaSession.isInitialized || currentTitle.isBlank()) return
        val notification = buildMediaNotification()
        try {
            if (forceForeground || !isForegroundStarted) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
                isForegroundStarted = true
            } else {
                NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
            }
        } catch (e: SecurityException) {
            Log.w("OrbitsyncPlayback", "Notification permission missing: ${e.message}")
        } catch (e: Exception) {
            Log.w("OrbitsyncPlayback", "Unable to post media notification: ${e.message}")
        }
    }

    private fun loadArtworkAsync(artworkUrl: String?) {
        artworkJob?.cancel()
        currentArtworkBitmap = null
        currentArtworkBytes = null
        if (artworkUrl.isNullOrBlank()) return

        artworkJob = serviceScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                runCatching {
                    val req = ImageRequest.Builder(this@OrbitsyncPlaybackService)
                        .data(artworkUrl)
                        .size(384)
                        .allowHardware(false)
                        .build()
                    val result = Coil.imageLoader(this@OrbitsyncPlaybackService).execute(req)
                    val bmp = ((result as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                    if (bmp != null) {
                        val out = ByteArrayOutputStream()
                        bmp.compress(Bitmap.CompressFormat.JPEG, 85, out)
                        bmp to out.toByteArray()
                    } else {
                        null
                    }
                }.getOrNull()
            }
            if (loaded != null && currentArtworkUrl == artworkUrl) {
                currentArtworkBitmap = loaded.first
                currentArtworkBytes = loaded.second
                // Refresh notification large icon cleanly WITHOUT calling player.replaceMediaItem
                // (calling replaceMediaItem on a live stream causes playback stutter/re-prepare!)
                postMediaNotification(forceForeground = player.isPlaying)
            }
        }
    }

    private fun playTrack(intent: Intent) {
        flushPendingListeningTime(forceDiskFlush = true)
        pendingListeningMs = 0L
        resolutionJob?.cancel()
        val id = intent.getStringExtra(EXTRA_ID) ?: return
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        val artist = intent.getStringExtra(EXTRA_ARTIST) ?: return
        val uri = intent.getStringExtra(EXTRA_URI).orEmpty()
        val artworkUrl = intent.getStringExtra(EXTRA_ARTWORK_URL)?.takeIf { it.isNotBlank() }
        val qualityName = intent.getStringExtra(EXTRA_QUALITY)
        val quality = StreamQuality.entries.firstOrNull { it.name == qualityName } ?: currentQuality

        currentTrackId = id
        currentTitle = title
        currentArtist = artist
        currentQuality = quality
        currentArtworkUrl = artworkUrl
        currentIsFavorite = intent.getBooleanExtra(EXTRA_IS_FAVORITE, currentIsFavorite)
        currentIsRepeatOne = intent.getBooleanExtra(EXTRA_IS_REPEAT_ONE, currentIsRepeatOne)
        lastKnownPositionMs = 0L
        currentRetryAttempt = 0

        updateCustomLayout()
        // Immediately post notification in the shade & load album artwork + SponsorBlock segments in parallel!
        postMediaNotification(forceForeground = true)
        loadArtworkAsync(artworkUrl)
        loadSponsorSegmentsAsync(id)

        // Always prefer local downloaded file if available (instant offline playback!)
        val offlineFile = TrackDownloadManager.getInstance(this).localFileFor(id)
        if (offlineFile != null) {
            playDirectUri(id, title, artist, artworkUrl, Uri.fromFile(offlineFile).toString(), emptyMap())
            return
        }

        if (uri.isBlank()) {
            // Smoothly pause previous track and publish resolving state immediately
            if (player.isPlaying) player.pause()
            PlaybackConnection.publish(
                PlaybackSnapshot(
                    trackId = id,
                    title = title,
                    artist = artist,
                    artworkUrl = artworkUrl,
                    isResolving = true,
                ),
            )
            resolutionJob = serviceScope.launch {
                try {
                    val stream = withContext(Dispatchers.IO) { streamResolver.resolve(id, quality) }
                    if (stream == null) {
                        PlaybackConnection.publish(
                            PlaybackSnapshot(id, title, artist, artworkUrl = artworkUrl, error = "unavailable"),
                        )
                    } else {
                        playInnerTubeStream(id, title, artist, artworkUrl, stream, bypassDiskCache = false)
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (error: Exception) {
                    Log.e("OrbitsyncPlayback", "Failed to resolve stream for $id", error)
                    PlaybackConnection.publish(
                        PlaybackSnapshot(id, title, artist, artworkUrl = artworkUrl, error = error.message ?: "unavailable"),
                    )
                }
            }
            return
        }

        playDirectUri(id, title, artist, artworkUrl, uri, emptyMap())
    }

    private fun playInnerTubeStream(
        id: String,
        title: String,
        artist: String,
        artworkUrl: String?,
        stream: ResolvedAudioStream,
        bypassDiskCache: Boolean = false,
        startPositionMs: Long = 0L,
    ) {
        currentBitrateKbps = stream.bitrate?.let { it / 1000 }
        val sabr = stream.sabrBootstrap
        if (sabr != null) {
            currentTransport = "SABR"
            val item = buildMediaItem(id, title, artist, artworkUrl, "sabr://orbitsync/$id")
            val sabrFactory = SabrDataSource.Factory(
                httpClient = streamResolver.httpClient,
                bootstrap = sabr,
                playbackPositionMs = { lastKnownPositionMs },
            )
            // Never wrap synthetic sabr:// DataSource in CacheDataSource (avoids byte-range stalls)
            val source = ProgressiveMediaSource.Factory(sabrFactory).createMediaSource(item)
            player.setMediaSource(source, startPositionMs.coerceAtLeast(0L))
            player.prepare()
            player.play()
            return
        }

        currentTransport = if (stream.uri.contains(".m3u8", ignoreCase = true)) "HLS" else "Direct"
        playDirectUri(
            id = id,
            title = title,
            artist = artist,
            artworkUrl = artworkUrl,
            uri = stream.uri,
            headers = stream.headers,
            contentLengthBytes = stream.contentLengthBytes,
            bypassDiskCache = bypassDiskCache,
            startPositionMs = startPositionMs,
        )
    }

    private fun playDirectUri(
        id: String,
        title: String,
        artist: String,
        artworkUrl: String?,
        uri: String,
        headers: Map<String, String>,
        contentLengthBytes: Long? = null,
        bypassDiskCache: Boolean = false,
        startPositionMs: Long = 0L,
    ) {
        val isHls = uri.contains(".m3u8", ignoreCase = true)
        val item = buildMediaItem(id, title, artist, artworkUrl, uri, cacheKeySuffix = currentQuality.name)
        val isLocal = uri.startsWith("file:") || uri.startsWith("content:") || uri.startsWith("/")
        val mediaSource = if (isLocal) {
            currentTransport = "Offline"
            val factory = if (uri.startsWith("file:") || uri.startsWith("/")) {
                FileDataSource.Factory()
            } else {
                DefaultDataSource.Factory(this)
            }
            ProgressiveMediaSource.Factory(factory).createMediaSource(item)
        } else if (!isHls && uri.contains("googlevideo.com", ignoreCase = true)) {
            // Stream bounded 1 MB Range chunks directly into ExoPlayer's RAM buffer (avoids
            // SimpleCache span-mismatch mid-song resets and YouTube CDN HTTP 403 on open GETs).
            val chunkedFactory = ChunkedRangeDataSource.Factory(
                headers = headers,
                knownContentLength = contentLengthBytes,
            )
            ProgressiveMediaSource.Factory(chunkedFactory).createMediaSource(item)
        } else {
            val userAgent = headers.entries.firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }?.value
            val filteredHeaders = headers.filterKeys { !it.equals("User-Agent", ignoreCase = true) }
            val httpFactory = DefaultHttpDataSource.Factory()
                .setConnectTimeoutMs(10_000)
                .setReadTimeoutMs(15_000)
                .setAllowCrossProtocolRedirects(true)
                .setDefaultRequestProperties(filteredHeaders)
                .apply { if (!userAgent.isNullOrBlank()) setUserAgent(userAgent) }
            if (bypassDiskCache || isHls) {
                DefaultMediaSourceFactory(httpFactory).createMediaSource(item)
            } else {
                val cachedFactory = CacheDataSource.Factory()
                    .setCache(getOrCreateAudioCache())
                    .setUpstreamDataSourceFactory(httpFactory)
                    .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
                DefaultMediaSourceFactory(cachedFactory).createMediaSource(item)
            }
        }
        player.setMediaSource(mediaSource, startPositionMs.coerceAtLeast(0L))
        player.prepare()
        player.play()
    }

    private fun getOrCreateAudioCache(): SimpleCache {
        return sharedAudioCache ?: synchronized(OrbitsyncPlaybackService::class.java) {
            sharedAudioCache ?: SimpleCache(
                File(cacheDir, "audio_stream_cache"),
                LeastRecentlyUsedCacheEvictor(150L * 1024L * 1024L),
                StandaloneDatabaseProvider(applicationContext),
            ).also { sharedAudioCache = it }
        }
    }

    private fun buildMediaItem(
        id: String,
        title: String,
        artist: String,
        artworkUrl: String?,
        uri: String,
        cacheKeySuffix: String = "",
    ): MediaItem {
        val metaBuilder = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setDisplayTitle(title)
            .setSubtitle(artist)
        currentArtworkBytes?.let {
            metaBuilder.setArtworkData(it, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
        }
        if (!artworkUrl.isNullOrBlank()) {
            runCatching { Uri.parse(artworkUrl) }.getOrNull()?.let { metaBuilder.setArtworkUri(it) }
        }
        return MediaItem.Builder()
            .setMediaId(id)
            .setCustomCacheKey("track_${id}_$cacheKeySuffix")
            .setUri(uri)
            .setMediaMetadata(metaBuilder.build())
            .build()
    }

    private fun loadSponsorSegmentsAsync(videoId: String) {
        sponsorBlockJob?.cancel()
        currentSponsorSegments = emptyList()
        lastSkippedSegmentEndMs = -1L
        sponsorBlockJob = serviceScope.launch {
            val segments = withContext(Dispatchers.IO) {
                runCatching { SponsorBlockClient.fetchSegments(videoId) }.getOrDefault(emptyList())
            }
            if (currentTrackId == videoId) {
                currentSponsorSegments = segments
            }
        }
    }

    private fun flushPendingListeningTime(forceDiskFlush: Boolean) {
        val activeId = currentTrackId ?: return
        val wholeSec = pendingListeningMs / 1_000L
        if (wholeSec > 0L) {
            pendingListeningMs %= 1_000L
            AppCacheRepository.getInstance(this).addActualListeningSeconds(
                trackId = activeId,
                deltaSec = wholeSec,
                forceFlush = forceDiskFlush,
            )
        } else if (forceDiskFlush) {
            AppCacheRepository.getInstance(this).addActualListeningSeconds(
                trackId = activeId,
                deltaSec = 0L,
                forceFlush = true,
            )
        }
    }

    private fun startProgressTicker() {
        if (progressJob?.isActive == true) return
        lastListeningTickMs = SystemClock.elapsedRealtime()
        progressJob = serviceScope.launch {
            while (isActive && player.isPlaying) {
                val nowElapsed = SystemClock.elapsedRealtime()
                val deltaMs = (nowElapsed - lastListeningTickMs).coerceIn(0L, 2_000L)
                lastListeningTickMs = nowElapsed
                pendingListeningMs += deltaMs
                if (pendingListeningMs >= 1_000L) {
                    flushPendingListeningTime(forceDiskFlush = false)
                }

                val pos = player.currentPosition.coerceAtLeast(0L)
                val dur = player.duration.coerceAtLeast(0L)
                lastKnownPositionMs = pos

                // SponsorBlock auto-skip for sponsor / selfpromo / interaction / music_offtopic segments
                val segments = currentSponsorSegments
                if (segments.isNotEmpty()) {
                    val target = SponsorBlockClient.findSkipTarget(segments, pos, dur)
                    if (target == null) {
                        lastSkippedSegmentEndMs = -1L
                    } else if (target.endMs != lastSkippedSegmentEndMs) {
                        lastSkippedSegmentEndMs = target.endMs
                        val seekTarget = if (dur > 0L) target.endMs.coerceAtMost((dur - 250L).coerceAtLeast(0L)) else target.endMs
                        Log.i("OrbitsyncPlayback", "SponsorBlock skipped [${target.category}] ${pos}ms -> ${seekTarget}ms")
                        player.seekTo(seekTarget)
                        lastKnownPositionMs = seekTarget
                    }
                }

                publishState()
                delay(400L)
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun publishState() {
        val item = player.currentMediaItem
        val pos = player.currentPosition.coerceAtLeast(0L)
        lastKnownPositionMs = pos
        val dur = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
        PlaybackConnection.publish(
            PlaybackSnapshot(
                trackId = item?.mediaId ?: currentTrackId,
                title = item?.mediaMetadata?.title?.toString() ?: currentTitle,
                artist = item?.mediaMetadata?.artist?.toString() ?: currentArtist,
                artworkUrl = currentArtworkUrl,
                isPlaying = player.isPlaying,
                positionMs = pos,
                durationMs = dur,
                bitrateKbps = currentBitrateKbps,
                transport = currentTransport,
            ),
        )
    }

    // Only shut down playback when the user removes Orbitsync from their recent apps tab.
    // Switching tabs/apps leaves playback alive in the background.
    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!PlaybackConnection.stopOnTaskClearEnabled) {
            return
        }
        stopProgressTicker()
        resolutionJob?.cancel()
        artworkJob?.cancel()
        if (::player.isInitialized) {
            player.stop()
            player.clearMediaItems()
        }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        isForegroundStarted = false
        PlaybackConnection.publish(PlaybackSnapshot())
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        stopProgressTicker()
        resolutionJob?.cancel()
        artworkJob?.cancel()
        serviceScope.cancel()
        PlaybackConnection.publish(PlaybackSnapshot())
        if (::mediaSession.isInitialized) mediaSession.release()
        runCatching { loudnessEnhancer?.release() }
        loudnessEnhancer = null
        if (::player.isInitialized) player.release()
        streamResolver.close()
        super.onDestroy()
    }

    companion object {
        @Volatile
        private var sharedAudioCache: SimpleCache? = null

        const val CHANNEL_ID = "orbitsync_playback"
        const val NOTIFICATION_ID = 1001
        const val CMD_TOGGLE_FAVORITE = "com.orbitsync.music.cmd.TOGGLE_FAVORITE"
        const val CMD_CYCLE_REPEAT = "com.orbitsync.music.cmd.CYCLE_REPEAT"

        const val ACTION_PLAY_TRACK = "com.orbitsync.music.action.PLAY_TRACK"
        const val ACTION_TOGGLE = "com.orbitsync.music.action.TOGGLE"
        const val ACTION_PREVIOUS = "com.orbitsync.music.action.PREVIOUS"
        const val ACTION_NEXT = "com.orbitsync.music.action.NEXT"
        const val ACTION_TOGGLE_FAVORITE = "com.orbitsync.music.action.TOGGLE_FAVORITE"
        const val ACTION_CYCLE_REPEAT = "com.orbitsync.music.action.CYCLE_REPEAT"
        const val ACTION_SYNC_META = "com.orbitsync.music.action.SYNC_META"
        const val ACTION_SEEK = "com.orbitsync.music.action.SEEK"
        const val ACTION_SET_QUALITY = "com.orbitsync.music.action.SET_QUALITY"
        const val ACTION_SYNC_AUDIO_SETTINGS = "com.orbitsync.music.action.SYNC_AUDIO_SETTINGS"

        const val EXTRA_ID = "track_id"
        const val EXTRA_TITLE = "track_title"
        const val EXTRA_ARTIST = "track_artist"
        const val EXTRA_URI = "track_uri"
        const val EXTRA_ARTWORK_URL = "artwork_url"
        const val EXTRA_QUALITY = "stream_quality"
        const val EXTRA_POSITION_MS = "position_ms"
        const val EXTRA_FROM_REMOTE_SYNC = "from_remote_sync"
        const val EXTRA_IS_FAVORITE = "is_favorite"
        const val EXTRA_IS_REPEAT_ONE = "is_repeat_one"
    }
}
