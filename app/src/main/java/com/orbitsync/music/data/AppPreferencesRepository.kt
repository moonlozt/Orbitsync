package com.orbitsync.music.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.ui.theme.AccentPreset
import com.orbitsync.music.ui.theme.AppFontStyle
import com.orbitsync.music.ui.theme.ArtworkCornerStyle
import com.orbitsync.music.ui.theme.DisplayDensityPreset
import com.orbitsync.music.ui.theme.PlayerBackdropStyle
import com.orbitsync.music.ui.theme.PlayerButtonStyle
import com.orbitsync.music.ui.theme.PlayerControlsLayout
import com.orbitsync.music.ui.theme.SeekBarStyle
import com.orbitsync.music.ui.theme.StartDestination
import com.orbitsync.music.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "orbitsync_settings")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val pureOledBlack: Boolean = true,
    val dynamicColor: Boolean = false,
    val accentPreset: AccentPreset = AccentPreset.MONOCHROME,
    val playerBackdrop: PlayerBackdropStyle = PlayerBackdropStyle.AMBIENT,
    val artworkCorner: ArtworkCornerStyle = ArtworkCornerStyle.ROUNDED,
    val playerButtonStyle: PlayerButtonStyle = PlayerButtonStyle.EXPRESSIVE,
    val showShuffleRepeatInTransport: Boolean = true,
    val seekBarStyle: SeekBarStyle = SeekBarStyle.EXPRESSIVE,
    val playerControlsLayout: PlayerControlsLayout = PlayerControlsLayout.CONNECTED_BAR,
    val appFontStyle: AppFontStyle = AppFontStyle.SYSTEM,
    val customFontPath: String = "",
    val customFontName: String = "",
    val miniPlayerSwipeSensitivity: Int = 70,
    val displayDensity: DisplayDensityPreset = DisplayDensityPreset.NATIVE,
    val startTab: StartDestination = StartDestination.HOME,
    val streamQuality: StreamQuality = StreamQuality.HIGH,
    val gaplessPlayback: Boolean = true,
    val skipSilence: Boolean = false,
    val skipOnError: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val varispeed: Boolean = false,
    val audioNormalization: Boolean = false,
    val normalizationGainDb: Int = 6,
    val seekStepSec: Int = 10,
    val stopOnTaskClear: Boolean = true,
    val keepScreenOnMode: String = "NONE",
    val wifiOnlyDownloads: Boolean = true,
    val sponsorBlockEnabled: Boolean = true,
    val syncedLyrics: Boolean = true,
    val lyricsAutoScroll: Boolean = true,
    val lyricsTapToSeek: Boolean = true,
    val lyricsShowActiveInPlayer: Boolean = false,
    val lyricsTapArtworkToShow: Boolean = false,
    val lyricsHideControlsFullscreen: Boolean = false,
    val lyricsOffsetMs: Int = 0,
    val lyricsTextSizeSp: Int = 26,
    val lyricsLineSpacing: Float = 1.3f,
    val lyricsBlurEnabled: Boolean = true,
    val lyricsGlowEnabled: Boolean = true,
    val lyricsAlignment: String = "START",
    val lyricsWordAnimation: String = "APPLE_MUSIC",
    val pauseHistory: Boolean = false,
    val pauseSearchHistory: Boolean = false,
    val hideRecentSearches: Boolean = false,
    val blockScreenshots: Boolean = false,
    val historyMinDurationSec: Int = 15,
    val contentCountry: String = "AUTO",
    val contentLanguage: String = "AUTO",
    val hideExplicit: Boolean = false,
    val hideVideoSongs: Boolean = false,
    val hideNonMusicVideos: Boolean = false,
    val hidePodcasts: Boolean = false,
    val hideShortSongs: Boolean = false,
    val minSongDurationSec: Int = 30,
    val showHomeRecent: Boolean = true,
    val showHomeMusicVideos: Boolean = true,
    val maxAudioCacheMb: Int = 256,
    val maxImageCacheMb: Int = 128,
    val autoQuickAddPlaylistId: String = "",
    val autoPinnedPlaylistIds: List<String> = emptyList(),
    val autoPlaylistShuffleStart: Boolean = false,
    val autoOfflinePriority: Boolean = false,
    val listenTogetherServerUrl: String = DEFAULT_METROSERVER_URL,
    val listenTogetherUsername: String = "",
    val listenTogetherAutoApprove: Boolean = false,
    val ytAuthCookie: String = "",
    val ytAccountName: String = "",
    val ytAccountHandle: String = "",
    val ytAccountAvatarUrl: String = "",
) {
    val isYouTubeSignedIn: Boolean get() = ytAuthCookie.isNotBlank()
}

class AppPreferencesRepository(private val context: Context) {
    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            themeMode = prefs[KEY_THEME]?.let { name -> ThemeMode.entries.firstOrNull { it.name == name } }
                ?: ThemeMode.DARK,
            pureOledBlack = prefs[KEY_PURE_OLED] ?: true,
            dynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
            accentPreset = prefs[KEY_ACCENT_PRESET]?.let { name -> AccentPreset.entries.firstOrNull { it.name == name } }
                ?: AccentPreset.MONOCHROME,
            playerBackdrop = prefs[KEY_PLAYER_BACKDROP]?.let { name -> PlayerBackdropStyle.entries.firstOrNull { it.name == name } }
                ?: PlayerBackdropStyle.AMBIENT,
            artworkCorner = prefs[KEY_ARTWORK_CORNER]?.let { name -> ArtworkCornerStyle.entries.firstOrNull { it.name == name } }
                ?: ArtworkCornerStyle.ROUNDED,
            playerButtonStyle = prefs[KEY_PLAYER_BUTTON_STYLE]?.let { name -> PlayerButtonStyle.entries.firstOrNull { it.name == name } }
                ?: PlayerButtonStyle.EXPRESSIVE,
            showShuffleRepeatInTransport = prefs[KEY_SHOW_SHUFFLE_REPEAT] ?: true,
            seekBarStyle = prefs[KEY_SEEK_BAR_STYLE]?.let { name -> SeekBarStyle.entries.firstOrNull { it.name == name } }
                ?: SeekBarStyle.EXPRESSIVE,
            playerControlsLayout = prefs[KEY_PLAYER_CONTROLS_LAYOUT]?.let { name -> PlayerControlsLayout.entries.firstOrNull { it.name == name } }
                ?: PlayerControlsLayout.CONNECTED_BAR,
            appFontStyle = prefs[KEY_APP_FONT_STYLE]?.let { name -> AppFontStyle.entries.firstOrNull { it.name == name } }
                ?: AppFontStyle.SYSTEM,
            customFontPath = prefs[KEY_CUSTOM_FONT_PATH] ?: "",
            customFontName = prefs[KEY_CUSTOM_FONT_NAME] ?: "",
            miniPlayerSwipeSensitivity = (prefs[KEY_SWIPE_SENSITIVITY] ?: 70).coerceIn(30, 100),
            displayDensity = prefs[KEY_DISPLAY_DENSITY]?.let { name -> DisplayDensityPreset.entries.firstOrNull { it.name == name } }
                ?: DisplayDensityPreset.NATIVE,
            startTab = prefs[KEY_START_TAB]?.let { name -> StartDestination.entries.firstOrNull { it.name == name } }
                ?: StartDestination.HOME,
            streamQuality = prefs[KEY_QUALITY]?.let { name -> StreamQuality.entries.firstOrNull { it.name == name } }
                ?: StreamQuality.HIGH,
            gaplessPlayback = prefs[KEY_GAPLESS] ?: true,
            skipSilence = prefs[KEY_SKIP_SILENCE] ?: false,
            skipOnError = prefs[KEY_SKIP_ON_ERROR] ?: true,
            playbackSpeed = (prefs[KEY_PLAYBACK_SPEED] ?: 1.0f).coerceIn(0.5f, 2.0f),
            varispeed = prefs[KEY_VARISPEED] ?: false,
            audioNormalization = prefs[KEY_AUDIO_NORM] ?: false,
            normalizationGainDb = (prefs[KEY_NORM_GAIN_DB] ?: 6).coerceIn(3, 9),
            seekStepSec = (prefs[KEY_SEEK_STEP_SEC] ?: 10).coerceIn(5, 30),
            stopOnTaskClear = prefs[KEY_STOP_ON_TASK_CLEAR] ?: true,
            keepScreenOnMode = prefs[KEY_KEEP_SCREEN_ON] ?: "NONE",
            wifiOnlyDownloads = prefs[KEY_WIFI_ONLY] ?: true,
            sponsorBlockEnabled = prefs[KEY_SPONSOR_BLOCK] ?: true,
            syncedLyrics = prefs[KEY_SYNCED_LYRICS] ?: true,
            lyricsAutoScroll = prefs[KEY_LYRICS_AUTO_SCROLL] ?: true,
            lyricsTapToSeek = prefs[KEY_LYRICS_TAP_SEEK] ?: true,
            lyricsShowActiveInPlayer = prefs[KEY_LYRICS_ACTIVE_LINE] ?: false,
            lyricsTapArtworkToShow = prefs[KEY_LYRICS_TAP_ARTWORK] ?: false,
            lyricsHideControlsFullscreen = prefs[KEY_LYRICS_HIDE_CONTROLS] ?: false,
            lyricsOffsetMs = (prefs[KEY_LYRICS_OFFSET_MS] ?: 0).coerceIn(-1500, 1500),
            lyricsTextSizeSp = (prefs[KEY_LYRICS_TEXT_SIZE] ?: 26).coerceIn(18, 36),
            lyricsLineSpacing = (prefs[KEY_LYRICS_LINE_SPACING] ?: 1.3f).coerceIn(1.1f, 1.8f),
            lyricsBlurEnabled = prefs[KEY_LYRICS_BLUR] ?: true,
            lyricsGlowEnabled = prefs[KEY_LYRICS_GLOW] ?: true,
            lyricsAlignment = prefs[KEY_LYRICS_ALIGNMENT] ?: "START",
            lyricsWordAnimation = prefs[KEY_LYRICS_WORD_ANIM] ?: "APPLE_MUSIC",
            pauseHistory = prefs[KEY_PAUSE_HISTORY] ?: false,
            pauseSearchHistory = prefs[KEY_PAUSE_SEARCH_HISTORY] ?: false,
            hideRecentSearches = prefs[KEY_HIDE_RECENT_SEARCHES] ?: false,
            blockScreenshots = prefs[KEY_BLOCK_SCREENSHOTS] ?: false,
            historyMinDurationSec = (prefs[KEY_HISTORY_MIN_DURATION] ?: 15).coerceIn(0, 60),
            contentCountry = prefs[KEY_CONTENT_COUNTRY] ?: "AUTO",
            contentLanguage = prefs[KEY_CONTENT_LANGUAGE] ?: "AUTO",
            hideExplicit = prefs[KEY_HIDE_EXPLICIT] ?: false,
            hideVideoSongs = prefs[KEY_HIDE_VIDEO_SONGS] ?: false,
            hideNonMusicVideos = prefs[KEY_HIDE_NON_MUSIC] ?: false,
            hidePodcasts = prefs[KEY_HIDE_PODCASTS] ?: false,
            hideShortSongs = prefs[KEY_HIDE_SHORT_SONGS] ?: false,
            minSongDurationSec = (prefs[KEY_MIN_DURATION_SEC] ?: 30).coerceIn(15, 60),
            showHomeRecent = prefs[KEY_SHOW_HOME_RECENT] ?: true,
            showHomeMusicVideos = prefs[KEY_SHOW_HOME_MV] ?: true,
            maxAudioCacheMb = prefs[KEY_MAX_AUDIO_CACHE_MB] ?: 256,
            maxImageCacheMb = prefs[KEY_MAX_IMAGE_CACHE_MB] ?: 128,
            autoQuickAddPlaylistId = prefs[KEY_AUTO_QUICK_ADD_PL] ?: "",
            autoPinnedPlaylistIds = prefs[KEY_AUTO_PINNED_PLS]
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.take(6)
                ?: emptyList(),
            autoPlaylistShuffleStart = prefs[KEY_AUTO_SHUFFLE_START] ?: false,
            autoOfflinePriority = prefs[KEY_AUTO_OFFLINE_PRIORITY] ?: false,
            listenTogetherServerUrl = prefs[KEY_LT_SERVER_URL] ?: DEFAULT_METROSERVER_URL,
            listenTogetherUsername = prefs[KEY_LT_USERNAME] ?: "",
            listenTogetherAutoApprove = prefs[KEY_LT_AUTO_APPROVE] ?: false,
            ytAuthCookie = prefs[KEY_YT_COOKIE] ?: "",
            ytAccountName = prefs[KEY_YT_NAME] ?: "",
            ytAccountHandle = prefs[KEY_YT_HANDLE] ?: "",
            ytAccountAvatarUrl = prefs[KEY_YT_AVATAR] ?: "",
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.settingsDataStore.edit { it[KEY_THEME] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.settingsDataStore.edit { it[KEY_ACCENT_PRESET] = preset.name }
    }

    suspend fun setPlayerBackdrop(style: PlayerBackdropStyle) {
        context.settingsDataStore.edit { it[KEY_PLAYER_BACKDROP] = style.name }
    }

    suspend fun setArtworkCorner(style: ArtworkCornerStyle) {
        context.settingsDataStore.edit { it[KEY_ARTWORK_CORNER] = style.name }
    }

    suspend fun setPlayerButtonStyle(style: PlayerButtonStyle) {
        context.settingsDataStore.edit { it[KEY_PLAYER_BUTTON_STYLE] = style.name }
    }

    suspend fun setPlayerControlsLayout(layout: PlayerControlsLayout) {
        context.settingsDataStore.edit { it[KEY_PLAYER_CONTROLS_LAYOUT] = layout.name }
    }

    suspend fun setAppFontStyle(style: AppFontStyle) {
        context.settingsDataStore.edit { it[KEY_APP_FONT_STYLE] = style.name }
    }

    suspend fun setMiniPlayerSwipeSensitivity(percent: Int) {
        context.settingsDataStore.edit { it[KEY_SWIPE_SENSITIVITY] = percent.coerceIn(30, 100) }
    }

    suspend fun setDisplayDensity(preset: DisplayDensityPreset) {
        context.settingsDataStore.edit { it[KEY_DISPLAY_DENSITY] = preset.name }
    }

    suspend fun setStartTab(dest: StartDestination) {
        context.settingsDataStore.edit { it[KEY_START_TAB] = dest.name }
    }

    suspend fun setStreamQuality(quality: StreamQuality) {
        context.settingsDataStore.edit { it[KEY_QUALITY] = quality.name }
    }

    suspend fun setGaplessPlayback(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_GAPLESS] = enabled }
    }

    suspend fun setSkipSilence(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SKIP_SILENCE] = enabled }
    }

    suspend fun setSkipOnError(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SKIP_ON_ERROR] = enabled }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.settingsDataStore.edit { it[KEY_PLAYBACK_SPEED] = speed.coerceIn(0.5f, 2.0f) }
    }

    suspend fun setVarispeed(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_VARISPEED] = enabled }
    }

    suspend fun setAudioNormalization(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_AUDIO_NORM] = enabled }
    }

    suspend fun setNormalizationGainDb(gainDb: Int) {
        context.settingsDataStore.edit { it[KEY_NORM_GAIN_DB] = gainDb.coerceIn(3, 9) }
    }

    suspend fun setSeekStepSec(sec: Int) {
        context.settingsDataStore.edit { it[KEY_SEEK_STEP_SEC] = sec.coerceIn(5, 30) }
    }

    suspend fun setStopOnTaskClear(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_STOP_ON_TASK_CLEAR] = enabled }
    }

    suspend fun setKeepScreenOnMode(mode: String) {
        context.settingsDataStore.edit { it[KEY_KEEP_SCREEN_ON] = mode }
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_WIFI_ONLY] = enabled }
    }

    suspend fun setSponsorBlockEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SPONSOR_BLOCK] = enabled }
    }

    suspend fun setSyncedLyrics(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SYNCED_LYRICS] = enabled }
    }

    suspend fun setLyricsAutoScroll(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_AUTO_SCROLL] = enabled }
    }

    suspend fun setLyricsTapToSeek(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_TAP_SEEK] = enabled }
    }

    suspend fun setLyricsShowActiveInPlayer(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_ACTIVE_LINE] = enabled }
    }

    suspend fun setLyricsHideControlsFullscreen(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_HIDE_CONTROLS] = enabled }
    }

    suspend fun setLyricsOffsetMs(offsetMs: Int) {
        context.settingsDataStore.edit { it[KEY_LYRICS_OFFSET_MS] = offsetMs.coerceIn(-1500, 1500) }
    }

    suspend fun setLyricsTextSizeSp(sizeSp: Int) {
        context.settingsDataStore.edit { it[KEY_LYRICS_TEXT_SIZE] = sizeSp.coerceIn(18, 36) }
    }

    suspend fun setLyricsLineSpacing(multiplier: Float) {
        context.settingsDataStore.edit { it[KEY_LYRICS_LINE_SPACING] = multiplier.coerceIn(1.1f, 1.8f) }
    }

    suspend fun setLyricsBlurEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_BLUR] = enabled }
    }

    suspend fun setLyricsGlowEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_GLOW] = enabled }
    }

    suspend fun setLyricsAlignment(alignment: String) {
        context.settingsDataStore.edit { it[KEY_LYRICS_ALIGNMENT] = alignment }
    }

    suspend fun setLyricsWordAnimation(style: String) {
        context.settingsDataStore.edit { it[KEY_LYRICS_WORD_ANIM] = style }
    }

    suspend fun setPauseHistory(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_PAUSE_HISTORY] = enabled }
    }

    suspend fun setPauseSearchHistory(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_PAUSE_SEARCH_HISTORY] = enabled }
    }

    suspend fun setHideRecentSearches(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_RECENT_SEARCHES] = enabled }
    }

    suspend fun setBlockScreenshots(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_BLOCK_SCREENSHOTS] = enabled }
    }

    suspend fun setHistoryMinDurationSec(sec: Int) {
        context.settingsDataStore.edit { it[KEY_HISTORY_MIN_DURATION] = sec.coerceIn(0, 60) }
    }

    suspend fun setContentCountry(country: String) {
        context.settingsDataStore.edit { it[KEY_CONTENT_COUNTRY] = country }
    }

    suspend fun setContentLanguage(language: String) {
        context.settingsDataStore.edit { it[KEY_CONTENT_LANGUAGE] = language }
    }

    suspend fun setHideExplicit(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_EXPLICIT] = enabled }
    }

    suspend fun setHideVideoSongs(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_VIDEO_SONGS] = enabled }
    }

    suspend fun setHideNonMusicVideos(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_NON_MUSIC] = enabled }
    }

    suspend fun setHidePodcasts(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_PODCASTS] = enabled }
    }

    suspend fun setHideShortSongs(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_HIDE_SHORT_SONGS] = enabled }
    }

    suspend fun setMinSongDurationSec(sec: Int) {
        context.settingsDataStore.edit { it[KEY_MIN_DURATION_SEC] = sec.coerceIn(15, 60) }
    }

    suspend fun setShowHomeRecent(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SHOW_HOME_RECENT] = enabled }
    }

    suspend fun setShowHomeMusicVideos(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_SHOW_HOME_MV] = enabled }
    }

    suspend fun setMaxAudioCacheMb(mb: Int) {
        context.settingsDataStore.edit { it[KEY_MAX_AUDIO_CACHE_MB] = mb }
    }

    suspend fun setMaxImageCacheMb(mb: Int) {
        context.settingsDataStore.edit { it[KEY_MAX_IMAGE_CACHE_MB] = mb }
    }

    suspend fun setAutoQuickAddPlaylistId(playlistId: String) {
        context.settingsDataStore.edit { it[KEY_AUTO_QUICK_ADD_PL] = playlistId }
    }

    suspend fun setAutoPinnedPlaylistIds(ids: List<String>) {
        context.settingsDataStore.edit { it[KEY_AUTO_PINNED_PLS] = ids.distinct().take(6).joinToString(",") }
    }

    suspend fun setAutoPlaylistShuffleStart(shuffle: Boolean) {
        context.settingsDataStore.edit { it[KEY_AUTO_SHUFFLE_START] = shuffle }
    }

    suspend fun setAutoOfflinePriority(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_AUTO_OFFLINE_PRIORITY] = enabled }
    }

    suspend fun setCustomFont(path: String, displayName: String) {
        context.settingsDataStore.edit {
            it[KEY_CUSTOM_FONT_PATH] = path
            it[KEY_CUSTOM_FONT_NAME] = displayName
            it[KEY_APP_FONT_STYLE] = AppFontStyle.CUSTOM.name
        }
    }

    suspend fun setShowShuffleRepeatInTransport(show: Boolean) {
        context.settingsDataStore.edit { it[KEY_SHOW_SHUFFLE_REPEAT] = show }
    }

    suspend fun setSeekBarStyle(style: SeekBarStyle) {
        context.settingsDataStore.edit { it[KEY_SEEK_BAR_STYLE] = style.name }
    }

    suspend fun setLyricsTapArtworkToShow(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LYRICS_TAP_ARTWORK] = enabled }
    }

    suspend fun setListenTogetherServerUrl(url: String) {
        context.settingsDataStore.edit { it[KEY_LT_SERVER_URL] = url.trim().ifBlank { DEFAULT_METROSERVER_URL } }
    }

    suspend fun setListenTogetherUsername(username: String) {
        context.settingsDataStore.edit { it[KEY_LT_USERNAME] = username.trim().take(40) }
    }

    suspend fun setListenTogetherAutoApprove(enabled: Boolean) {
        context.settingsDataStore.edit { it[KEY_LT_AUTO_APPROVE] = enabled }
    }

    suspend fun setYouTubeAccount(cookie: String, name: String, handle: String, avatarUrl: String) {
        context.settingsDataStore.edit {
            it[KEY_YT_COOKIE] = cookie
            it[KEY_YT_NAME] = name
            it[KEY_YT_HANDLE] = handle
            it[KEY_YT_AVATAR] = avatarUrl
        }
    }

    suspend fun clearYouTubeAccount() {
        context.settingsDataStore.edit {
            it.remove(KEY_YT_COOKIE)
            it.remove(KEY_YT_NAME)
            it.remove(KEY_YT_HANDLE)
            it.remove(KEY_YT_AVATAR)
        }
    }

    private companion object {
        val KEY_YT_COOKIE = stringPreferencesKey("yt_auth_cookie")
        val KEY_YT_NAME = stringPreferencesKey("yt_account_name")
        val KEY_YT_HANDLE = stringPreferencesKey("yt_account_handle")
        val KEY_YT_AVATAR = stringPreferencesKey("yt_account_avatar_url")
        val KEY_LT_SERVER_URL = stringPreferencesKey("listen_together_server_url")
        val KEY_LT_USERNAME = stringPreferencesKey("listen_together_username")
        val KEY_LT_AUTO_APPROVE = booleanPreferencesKey("listen_together_auto_approve")
        val KEY_SHOW_SHUFFLE_REPEAT = booleanPreferencesKey("show_shuffle_repeat_transport")
        val KEY_SEEK_BAR_STYLE = stringPreferencesKey("seek_bar_style")
        val KEY_LYRICS_TAP_ARTWORK = booleanPreferencesKey("lyrics_tap_artwork_to_show")
        val KEY_CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val KEY_CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_PURE_OLED = booleanPreferencesKey("pure_oled_black")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val KEY_PLAYER_BACKDROP = stringPreferencesKey("player_backdrop")
        val KEY_ARTWORK_CORNER = stringPreferencesKey("artwork_corner")
        val KEY_PLAYER_BUTTON_STYLE = stringPreferencesKey("player_button_style")
        val KEY_PLAYER_CONTROLS_LAYOUT = stringPreferencesKey("player_controls_layout")
        val KEY_APP_FONT_STYLE = stringPreferencesKey("app_font_style")
        val KEY_SWIPE_SENSITIVITY = intPreferencesKey("mini_player_swipe_sensitivity")
        val KEY_DISPLAY_DENSITY = stringPreferencesKey("display_density")
        val KEY_START_TAB = stringPreferencesKey("start_tab")
        val KEY_QUALITY = stringPreferencesKey("stream_quality")
        val KEY_GAPLESS = booleanPreferencesKey("gapless_playback")
        val KEY_SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        val KEY_SKIP_ON_ERROR = booleanPreferencesKey("skip_on_error")
        val KEY_PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val KEY_VARISPEED = booleanPreferencesKey("varispeed")
        val KEY_AUDIO_NORM = booleanPreferencesKey("audio_normalization")
        val KEY_NORM_GAIN_DB = intPreferencesKey("normalization_gain_db")
        val KEY_SEEK_STEP_SEC = intPreferencesKey("seek_step_sec")
        val KEY_STOP_ON_TASK_CLEAR = booleanPreferencesKey("stop_on_task_clear")
        val KEY_KEEP_SCREEN_ON = stringPreferencesKey("keep_screen_on_mode")
        val KEY_WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val KEY_SPONSOR_BLOCK = booleanPreferencesKey("sponsor_block_enabled")
        val KEY_SYNCED_LYRICS = booleanPreferencesKey("synced_lyrics")
        val KEY_LYRICS_AUTO_SCROLL = booleanPreferencesKey("lyrics_auto_scroll")
        val KEY_LYRICS_TAP_SEEK = booleanPreferencesKey("lyrics_tap_to_seek")
        val KEY_LYRICS_ACTIVE_LINE = booleanPreferencesKey("lyrics_active_line_player")
        val KEY_LYRICS_HIDE_CONTROLS = booleanPreferencesKey("lyrics_hide_controls_fullscreen")
        val KEY_LYRICS_OFFSET_MS = intPreferencesKey("lyrics_offset_ms")
        val KEY_LYRICS_TEXT_SIZE = intPreferencesKey("lyrics_text_size_sp")
        val KEY_LYRICS_LINE_SPACING = floatPreferencesKey("lyrics_line_spacing")
        val KEY_LYRICS_BLUR = booleanPreferencesKey("lyrics_blur_enabled")
        val KEY_LYRICS_GLOW = booleanPreferencesKey("lyrics_glow_enabled")
        val KEY_LYRICS_ALIGNMENT = stringPreferencesKey("lyrics_alignment")
        val KEY_LYRICS_WORD_ANIM = stringPreferencesKey("lyrics_word_animation")
        val KEY_PAUSE_HISTORY = booleanPreferencesKey("pause_history")
        val KEY_PAUSE_SEARCH_HISTORY = booleanPreferencesKey("pause_search_history")
        val KEY_HIDE_RECENT_SEARCHES = booleanPreferencesKey("hide_recent_searches")
        val KEY_BLOCK_SCREENSHOTS = booleanPreferencesKey("block_screenshots")
        val KEY_HISTORY_MIN_DURATION = intPreferencesKey("history_min_duration_sec")
        val KEY_CONTENT_COUNTRY = stringPreferencesKey("content_country")
        val KEY_CONTENT_LANGUAGE = stringPreferencesKey("content_language")
        val KEY_HIDE_EXPLICIT = booleanPreferencesKey("hide_explicit")
        val KEY_HIDE_VIDEO_SONGS = booleanPreferencesKey("hide_video_songs")
        val KEY_HIDE_NON_MUSIC = booleanPreferencesKey("hide_non_music_videos")
        val KEY_HIDE_PODCASTS = booleanPreferencesKey("hide_podcasts")
        val KEY_HIDE_SHORT_SONGS = booleanPreferencesKey("hide_short_songs")
        val KEY_MIN_DURATION_SEC = intPreferencesKey("min_song_duration_sec")
        val KEY_SHOW_HOME_RECENT = booleanPreferencesKey("show_home_recent")
        val KEY_SHOW_HOME_MV = booleanPreferencesKey("show_home_music_videos")
        val KEY_MAX_AUDIO_CACHE_MB = intPreferencesKey("max_audio_cache_mb")
        val KEY_MAX_IMAGE_CACHE_MB = intPreferencesKey("max_image_cache_mb")
        val KEY_AUTO_QUICK_ADD_PL = stringPreferencesKey("auto_quick_add_playlist_id")
        val KEY_AUTO_PINNED_PLS = stringPreferencesKey("auto_pinned_playlist_ids")
        val KEY_AUTO_SHUFFLE_START = booleanPreferencesKey("auto_playlist_shuffle_start")
        val KEY_AUTO_OFFLINE_PRIORITY = booleanPreferencesKey("auto_offline_priority")
    }
}
