package com.orbitsync.music.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.Coil
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.orbitsync.music.R
import com.orbitsync.music.data.AppCacheRepository
import com.orbitsync.music.data.AppPreferencesRepository
import com.orbitsync.music.data.AppSettings
import com.orbitsync.music.data.DownloadState
import com.orbitsync.music.data.InnerTubeSearchRepository
import com.orbitsync.music.data.ListenTogetherClient
import com.orbitsync.music.data.ListenTogetherRemoteEvent
import com.orbitsync.music.data.InnerTubeStreamResolver
import com.orbitsync.music.data.LibraryRepository
import com.orbitsync.music.data.LrcLibClient
import com.orbitsync.music.data.NewPipeClient
import com.orbitsync.music.data.SearchSuggestionsBundle
import com.orbitsync.music.data.SponsorBlockClient
import com.orbitsync.music.data.SuggestedEntity
import com.orbitsync.music.data.TrackDownloadManager
import com.orbitsync.music.data.YouTubeMusicApiClient
import com.orbitsync.music.data.TrackLyrics
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.HomeFeed
import com.orbitsync.music.domain.PlayEvent
import com.orbitsync.music.domain.SearchBundle
import com.orbitsync.music.domain.SearchFilter
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import com.orbitsync.music.data.GitHubReleaseInfo
import com.orbitsync.music.data.GitHubUpdateChecker
import com.orbitsync.music.data.UpdateCheckResult
import com.orbitsync.music.playback.PlaybackConnection
import com.orbitsync.music.playback.PlaybackSnapshot
import com.orbitsync.music.ui.theme.ArtworkCornerStyle
import com.orbitsync.music.ui.theme.PlayerBackdropStyle
import com.orbitsync.music.ui.theme.PlayerButtonStyle
import com.orbitsync.music.ui.theme.PlayerControlsLayout
import com.orbitsync.music.ui.theme.SeekBarStyle
import com.orbitsync.music.ui.theme.StartDestination
import com.orbitsync.music.ui.theme.ThemeMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class Destination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
}

internal enum class RepeatMode {
    OFF,
    ALL,
    ONE,
}

internal object OrbitsyncSessionState {
    var initialized = false
    var homeMood: String = "All"
    var homeFeed: HomeFeed = HomeFeed()
    val knownTracks = mutableStateListOf<Track>()
    val userPlaylists = mutableStateListOf<UserPlaylist>()
    val listeningHistory = mutableStateListOf<Track>()
    val recentSearches = mutableStateListOf<String>()
    var nowPlaying by mutableStateOf<Track?>(null)
    var queue by mutableStateOf<List<Track>>(emptyList())
    var originalQueue by mutableStateOf<List<Track>>(emptyList())
    var shuffleEnabled by mutableStateOf(false)
    var repeatMode by mutableStateOf(RepeatMode.OFF)
    var canLoadMoreQueue by mutableStateOf(false)

    // Hoisted Search state so results NEVER disappear when opening Now Playing, Artists, Albums, or switching tabs
    var searchQuery by mutableStateOf("")
    var searchSubmitted by mutableStateOf(false)
    var searchFilter by mutableStateOf(SearchFilter.ALL)
    var searchSuggestions by mutableStateOf(SearchSuggestionsBundle())
    var searchLiveBundle by mutableStateOf(SearchBundle())
    var searchResultBundle by mutableStateOf(SearchBundle())
    var lastFetchedSearchKey by mutableStateOf("")
    var lastLiveSearchKey by mutableStateOf("")
    val searchBundleCache = java.util.concurrent.ConcurrentHashMap<String, SearchBundle>()
    val searchSuggestionsCache = java.util.concurrent.ConcurrentHashMap<String, SearchSuggestionsBundle>()

    // Hoisted Library & Settings navigation state so Back ALWAYS returns to the exact tab/sub-page
    var libraryTab by mutableStateOf("Your library")
    var libraryCollection by mutableStateOf("NONE")
    var settingsActivePage by mutableStateOf<SettingsPage?>(null)
    var startTabApplied by mutableStateOf(false)
    var updateCheckedThisSession by mutableStateOf(false)
}

internal fun tileShape(
    tl: Boolean,
    tr: Boolean,
    br: Boolean,
    bl: Boolean,
    outer: Dp = 16.dp,
    inner: Dp = 4.dp,
): Shape = RoundedCornerShape(
    topStart = if (tl) outer else inner,
    topEnd = if (tr) outer else inner,
    bottomEnd = if (br) outer else inner,
    bottomStart = if (bl) outer else inner,
)

internal fun listTileShape(index: Int, count: Int, outer: Dp = 16.dp, inner: Dp = 4.dp): Shape {
    val first = index == 0
    val last = index == count - 1
    return tileShape(first, first, last, last, outer, inner)
}

@Composable
fun OrbitsyncApp(
    settings: AppSettings,
    prefs: AppPreferencesRepository,
    settingsLoaded: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val remoteSearch = remember { InnerTubeSearchRepository() }
    val library = remember(context) { LibraryRepository(context.applicationContext) }
    val downloadManager = remember(context) { TrackDownloadManager.getInstance(context.applicationContext) }
    val cacheRepo = remember(context) { AppCacheRepository.getInstance(context.applicationContext) }

    // Hydrate process session state once from disk cache (offline-ready!)
    remember(cacheRepo) {
        if (!OrbitsyncSessionState.initialized) {
            val cached = cacheRepo.get()
            OrbitsyncSessionState.homeMood = cached.homeMood
            OrbitsyncSessionState.homeFeed = cached.homeFeed
            OrbitsyncSessionState.userPlaylists.clear()
            OrbitsyncSessionState.userPlaylists.addAll(cached.playlists)
            OrbitsyncSessionState.listeningHistory.clear()
            OrbitsyncSessionState.listeningHistory.addAll(cached.listeningHistory)
            OrbitsyncSessionState.recentSearches.clear()
            OrbitsyncSessionState.recentSearches.addAll(cached.recentSearches)
            val allCached = (cached.homeFeed.quickGrid + cached.homeFeed.featured + cached.homeFeed.quickPicks + cached.savedTracks + cached.listeningHistory)
                .distinctBy(Track::id)
            OrbitsyncSessionState.knownTracks.clear()
            OrbitsyncSessionState.knownTracks.addAll(allCached)
            OrbitsyncSessionState.initialized = true
        }
        true
    }

    val savedTrackIds by library.savedTrackIds.collectAsState(initial = emptySet())
    val downloadState by downloadManager.state.collectAsState()

    var destination by remember {
        mutableStateOf(
            when (settings.startTab) {
                StartDestination.HOME -> Destination.HOME
                StartDestination.SEARCH -> Destination.SEARCH
                StartDestination.LIBRARY -> Destination.LIBRARY
            },
        )
    }
    LaunchedEffect(settingsLoaded, settings.startTab) {
        if (settingsLoaded && !OrbitsyncSessionState.startTabApplied) {
            destination = when (settings.startTab) {
                StartDestination.HOME -> Destination.HOME
                StartDestination.SEARCH -> Destination.SEARCH
                StartDestination.LIBRARY -> Destination.LIBRARY
            }
            OrbitsyncSessionState.startTabApplied = true
        }
    }
    var showSettings by remember { mutableStateOf(false) }
    var showYouTubeLogin by remember { mutableStateOf(false) }
    var showProfileHub by remember { mutableStateOf(false) }
    var showDriveMode by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var showUpdatesDialog by remember { mutableStateOf(false) }
    var showUpdatesScreen by remember { mutableStateOf(false) }
    var pendingUpdateRelease by remember { mutableStateOf<GitHubReleaseInfo?>(null) }

    LaunchedEffect(Unit) {
        if (!OrbitsyncSessionState.updateCheckedThisSession) {
            OrbitsyncSessionState.updateCheckedThisSession = true
            when (val res = GitHubUpdateChecker.checkLatestRelease(context)) {
                is UpdateCheckResult.UpdateAvailable -> pendingUpdateRelease = res.release
                else -> Unit
            }
        }
    }
    var showListenTogether by remember { mutableStateOf(false) }
    val listenTogetherState by ListenTogetherClient.state.collectAsState()
    val isGuestLocked = listenTogetherState.inRoom && !listenTogetherState.isHost
    fun checkGuestLocked(): Boolean {
        val lt = ListenTogetherClient.state.value
        if (lt.inRoom && !lt.isHost) {
            Toast.makeText(
                context.applicationContext,
                "Host controls playback · Leave room to regain control",
                Toast.LENGTH_SHORT,
            ).show()
            return true
        }
        return false
    }
    LaunchedEffect(settings.listenTogetherAutoApprove) {
        ListenTogetherClient.setAutoApprove(settings.listenTogetherAutoApprove)
    }
    LaunchedEffect(settings.ytAuthCookie) {
        YouTubeMusicApiClient.authCookie = settings.ytAuthCookie
        if (settings.ytAuthCookie.isNotBlank() && cacheRepo.isOnline()) {
            val ytLib = withContext(Dispatchers.IO) {
                runCatching { YouTubeMusicApiClient.fetchAccountLibrary() }.getOrNull()
            }
            if (ytLib != null) {
                // 1. Merge YouTube Music Liked Songs into Favorites
                if (ytLib.likedTracks.isNotEmpty()) {
                    ytLib.likedTracks.forEach { t ->
                        if (OrbitsyncSessionState.knownTracks.none { it.id == t.id }) OrbitsyncSessionState.knownTracks.add(t)
                        if (t.id !in savedTrackIds) {
                            scope.launch { library.setSaved(t.id, true) }
                        }
                    }
                    cacheRepo.update { cur ->
                        val mergedSaved = (ytLib.likedTracks + cur.savedTracks).distinctBy(Track::id)
                        cur.copy(savedTracks = mergedSaved)
                    }
                }
                // 2. Sync YouTube Music Created Playlists into Library -> Your Playlists
                if (ytLib.playlists.isNotEmpty()) {
                    ytLib.playlists.forEach { pl ->
                        pl.tracks.forEach { t ->
                            if (OrbitsyncSessionState.knownTracks.none { it.id == t.id }) OrbitsyncSessionState.knownTracks.add(t)
                        }
                    }
                    val localOnly = OrbitsyncSessionState.userPlaylists.filterNot { it.id.startsWith("ytm_pl_") }
                    OrbitsyncSessionState.userPlaylists.clear()
                    OrbitsyncSessionState.userPlaylists.addAll(localOnly + ytLib.playlists)
                    val snapshot = OrbitsyncSessionState.userPlaylists.toList()
                    cacheRepo.update { it.copy(playlists = snapshot) }
                }
                // 3. Merge YouTube Music Followed Artists into Library -> Followed
                if (ytLib.followedArtists.isNotEmpty()) {
                    cacheRepo.update { cur ->
                        val mergedArtists = (ytLib.followedArtists + cur.followedArtists)
                            .distinctBy { it.name.lowercase() }
                        cur.copy(followedArtists = mergedArtists)
                    }
                }
            }
        }
    }
    var activeStatsCategory by remember { mutableStateOf<StatsDetailCategory?>(null) }
    var showNowPlaying by remember { mutableStateOf(false) }
    var showInlineLyrics by remember { mutableStateOf(false) }
    var showFullScreenLyrics by remember { mutableStateOf(false) }
    var returnToNowPlayingAfterSubscreen by remember { mutableStateOf(false) }
    var activeArtist by remember { mutableStateOf<Pair<String, String?>?>(null) }
    var activeAlbum by remember { mutableStateOf<AlbumSummary?>(null) }
    var activePlaylistId by remember { mutableStateOf<String?>(null) }

    // 3-Dot Track Menu Sheet + Playlist Picker + Track Details dialogs
    var menuTrack by remember { mutableStateOf<Track?>(null) }
    var playlistPickerTrack by remember { mutableStateOf<Track?>(null) }
    var detailsTrack by remember { mutableStateOf<Track?>(null) }

    var homeMood by remember { mutableStateOf(OrbitsyncSessionState.homeMood) }
    var homeFeed by remember { mutableStateOf(OrbitsyncSessionState.homeFeed) }
    var homeLoading by remember { mutableStateOf(OrbitsyncSessionState.homeFeed.shelves.isEmpty() && OrbitsyncSessionState.homeFeed.quickGrid.isEmpty()) }
    var homeRefreshing by remember { mutableStateOf(false) }
    var homeRefreshVersion by remember { mutableStateOf(0) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var homeReloadKey by remember { mutableStateOf(0) }

    val knownTracks = OrbitsyncSessionState.knownTracks
    val userPlaylists = OrbitsyncSessionState.userPlaylists
    val listeningHistory = OrbitsyncSessionState.listeningHistory
    val recentSearches = OrbitsyncSessionState.recentSearches
    val cacheState by cacheRepo.cacheFlow.collectAsState()
    val followedArtists = cacheState.followedArtists
    val toggleFollowArtist: (ArtistSummary) -> Unit = { artist ->
        val exists = followedArtists.any { it.name.equals(artist.name, ignoreCase = true) }
        cacheRepo.update { cur ->
            val updated = if (exists) {
                cur.followedArtists.filterNot { it.name.equals(artist.name, ignoreCase = true) }
            } else {
                (listOf(artist) + cur.followedArtists).distinctBy { it.name.lowercase() }
            }
            cur.copy(followedArtists = updated)
        }
        Toast.makeText(
            context.applicationContext,
            if (exists) "Unfollowed ${artist.name}" else "Following ${artist.name}",
            Toast.LENGTH_SHORT,
        ).show()
    }
    var nowPlaying by remember { mutableStateOf(OrbitsyncSessionState.nowPlaying) }
    var queue by remember { mutableStateOf(OrbitsyncSessionState.queue) }
    var shuffleEnabled by remember { mutableStateOf(OrbitsyncSessionState.shuffleEnabled) }
    var repeatMode by remember { mutableStateOf(OrbitsyncSessionState.repeatMode) }

    LaunchedEffect(nowPlaying) { OrbitsyncSessionState.nowPlaying = nowPlaying }
    LaunchedEffect(queue) { OrbitsyncSessionState.queue = queue }
    LaunchedEffect(shuffleEnabled) { OrbitsyncSessionState.shuffleEnabled = shuffleEnabled }
    LaunchedEffect(repeatMode) { OrbitsyncSessionState.repeatMode = repeatMode }

    LaunchedEffect(settings.contentCountry, settings.contentLanguage) {
        NewPipeClient.setRegion(settings.contentCountry)
        NewPipeClient.setLanguage(settings.contentLanguage)
    }

    LaunchedEffect(
        isGuestLocked,
        settings.skipSilence,
        settings.skipOnError,
        settings.playbackSpeed,
        settings.varispeed,
        settings.audioNormalization,
        settings.normalizationGainDb,
        settings.stopOnTaskClear,
    ) {
        PlaybackConnection.syncAudioSettings(
            context = context,
            skipSilence = if (isGuestLocked) false else settings.skipSilence,
            skipOnError = if (isGuestLocked) false else settings.skipOnError,
            speed = if (isGuestLocked) 1.0f else settings.playbackSpeed,
            varispeed = if (isGuestLocked) false else settings.varispeed,
            normalization = settings.audioNormalization,
            gainDb = settings.normalizationGainDb,
            stopOnTaskClear = settings.stopOnTaskClear,
        )
    }

    val shouldKeepScreenOn = showDriveMode || when (settings.keepScreenOnMode) {
        "PLAYER" -> showNowPlaying
        "LYRICS" -> showNowPlaying && showFullScreenLyrics
        else -> false
    }
    DisposableEffect(shouldKeepScreenOn) {
        val window = (context as? Activity)?.window
        if (shouldKeepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    DisposableEffect(settings.blockScreenshots) {
        val window = (context as? Activity)?.window
        if (settings.blockScreenshots) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (!settings.blockScreenshots) {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    // Load live region- & usage-aware YouTube Music Home shelves (`FEmusic_home`) with 1-hour cache TTL
    LaunchedEffect(homeMood, homeReloadKey) {
        val oneHourMs = 60L * 60L * 1000L
        val cached = cacheRepo.get()
        val hasCached = homeFeed.shelves.isNotEmpty() || homeFeed.quickPicks.isNotEmpty() || homeFeed.albums.isNotEmpty()
        val ageMs = System.currentTimeMillis() - cached.homeFeedFetchedAtMs
        val isWithinOneHour = hasCached && cached.homeFeedFetchedAtMs > 0L && ageMs in 0L until oneHourMs

        if (!cacheRepo.isOnline()) {
            homeLoading = false
            homeRefreshing = false
            homeError = if (!hasCached) {
                "Offline — connect once to cache your regional feed"
            } else {
                null
            }
            return@LaunchedEffect
        }

        val hasRealShelves = cached.homeFeed.shelves.isNotEmpty()
        if (isWithinOneHour && hasRealShelves && homeMood == cached.homeMood && homeReloadKey == 0) {
            homeLoading = false
            homeRefreshing = false
            homeError = null
            val remainingMs = (oneHourMs - ageMs).coerceAtLeast(1_000L)
            delay(remainingMs)
            if (cacheRepo.isOnline()) {
                homeReloadKey++
            }
            return@LaunchedEffect
        }

        homeLoading = !hasCached
        homeRefreshing = hasCached && homeReloadKey > 0
        homeError = null
        try {
            val topLocalArtists = (cached.playEvents.groupingBy { it.artist }.eachCount()
                .entries.sortedByDescending { it.value }.map { it.key } +
                listeningHistory.map { it.artist })
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("YouTube Music", true) && !it.equals("Unknown artist", true) }
                .distinctBy { it.lowercase() }
                .take(4)

            val baseFeed = withContext(Dispatchers.IO) { remoteSearch.loadHomeFeed(homeMood) }
            val allLiveShelves = withContext(Dispatchers.IO) {
                runCatching { YouTubeMusicApiClient.fetchHomeShelves(topLocalArtists) }.getOrDefault(emptyList())
            }.filter { it.playlists.isNotEmpty() }

            // Prioritize "This year in music" + 2 dynamic region/usage shelves
            val yearShelf = allLiveShelves.firstOrNull {
                it.title.contains("this year", ignoreCase = true) || it.strapline.contains("hits of", ignoreCase = true)
            }
            val otherShelves = allLiveShelves.filter { it != yearShelf }.take(if (yearShelf != null) 2 else 3)
            val liveShelves = listOfNotNull(yearShelf) + otherShelves

            val feed = baseFeed.copy(shelves = liveShelves)

            val shelfTracks = feed.shelves.flatMap { it.tracks }
            val combined = (shelfTracks + feed.quickGrid + feed.featured + feed.quickPicks).distinctBy(Track::id)
            if (feed.shelves.isNotEmpty() || combined.isNotEmpty() || feed.albums.isNotEmpty()) {
                val nowMs = System.currentTimeMillis()
                homeFeed = feed
                homeRefreshVersion++
                OrbitsyncSessionState.homeMood = homeMood
                OrbitsyncSessionState.homeFeed = feed
                combined.forEach { t -> if (knownTracks.none { it.id == t.id }) knownTracks.add(t) }
                cacheRepo.update { it.copy(homeMood = homeMood, homeFeed = feed, homeFeedFetchedAtMs = nowMs) }
            } else if (!hasCached) {
                homeError = "No tracks returned"
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            if (!hasCached) {
                homeError = e.message ?: "Unable to load music"
            }
        } finally {
            homeLoading = false
            homeRefreshing = false
        }
    }

    val rememberTrack: (Track) -> Unit = { track ->
        if (knownTracks.none { it.id == track.id }) knownTracks.add(track)
    }

    LaunchedEffect(settings.sponsorBlockEnabled, isGuestLocked) {
        SponsorBlockClient.enabled = if (isGuestLocked) false else settings.sponsorBlockEnabled
    }

    val recordHistory: (Track) -> Unit = { track ->
        if (!settings.pauseHistory) {
            listeningHistory.removeAll { it.id == track.id }
            listeningHistory.add(0, track)
            if (listeningHistory.size > 50) {
                listeningHistory.removeAt(listeningHistory.lastIndex)
            }
            val newEvent = PlayEvent(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                album = track.album,
                artworkUrl = track.artworkUrl,
                artistUrl = track.artistUrl,
                durationSec = 0L,
                listenedSec = 0L,
                epochMs = System.currentTimeMillis(),
            )
            val historySnapshot = listeningHistory.toList()
            cacheRepo.update { current ->
                val updatedEvents = (current.playEvents + newEvent).takeLast(5000)
                current.copy(listeningHistory = historySnapshot, playEvents = updatedEvents)
            }
        }
    }

    val recordSearchQuery: (String) -> Unit = { q ->
        if (!settings.pauseSearchHistory) {
            val trimmed = q.trim()
            if (trimmed.isNotBlank()) {
                recentSearches.removeAll { it.equals(trimmed, ignoreCase = true) }
                recentSearches.add(0, trimmed)
                if (recentSearches.size > 12) recentSearches.removeAt(recentSearches.lastIndex)
                val snapshot = recentSearches.toList()
                cacheRepo.update { it.copy(recentSearches = snapshot) }
            }
        }
    }

    val persistPlaylists: () -> Unit = {
        val snapshot = userPlaylists.toList()
        cacheRepo.update { it.copy(playlists = snapshot) }
    }

    var upNextLoading by remember { mutableStateOf(false) }
    var loadingMoreQueue by remember { mutableStateOf(false) }

    val loadMoreQueueTracks: (Boolean) -> Unit = { playFirstAdded ->
        if (OrbitsyncSessionState.canLoadMoreQueue && cacheRepo.isOnline() && !loadingMoreQueue) {
            val seedTrack = queue.lastOrNull() ?: nowPlaying
            if (seedTrack != null) {
                scope.launch {
                    loadingMoreQueue = true
                    try {
                        val existingIds = queue.mapTo(HashSet()) { it.id }
                        val newTracks = withContext(Dispatchers.IO) {
                            val primary = remoteSearch.loadRelatedTracks(seedTrack)
                                .filter { it.id !in existingIds }
                            val combined = if (primary.size >= 10) {
                                primary
                            } else {
                                val extraQuery = if (seedTrack.artist.isNotBlank() && seedTrack.artist != "Unknown Artist") {
                                    "${seedTrack.artist} songs"
                                } else {
                                    "${seedTrack.title} mix"
                                }
                                val extra = runCatching { remoteSearch.search(extraQuery) }
                                    .getOrDefault(emptyList())
                                    .filter { it.id !in existingIds }
                                (primary + extra).distinctBy(Track::id)
                            }
                            combined.take(10)
                        }
                        if (newTracks.isNotEmpty()) {
                            newTracks.forEach(rememberTrack)
                            queue = queue + newTracks
                            OrbitsyncSessionState.originalQueue = OrbitsyncSessionState.originalQueue + newTracks
                            if (playFirstAdded) {
                                val firstNew = newTracks.first()
                                val offlineFile = downloadManager.localFileFor(firstNew.id)
                                rememberTrack(firstNew)
                                recordHistory(firstNew)
                                nowPlaying = firstNew
                                val playable = if (offlineFile != null) {
                                    firstNew.copy(streamUri = Uri.fromFile(offlineFile).toString())
                                } else {
                                    firstNew
                                }
                                PlaybackConnection.play(
                                    context = context,
                                    track = playable,
                                    quality = settings.streamQuality,
                                    isFavorite = firstNew.id in savedTrackIds,
                                    isRepeatOne = repeatMode == RepeatMode.ONE,
                                )
                            }
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Throwable) {
                    } finally {
                        loadingMoreQueue = false
                    }
                }
            }
        }
    }

    val downloadTracksBatch: (List<Track>) -> Unit = { tracksToDownload ->
        if (!cacheRepo.isOnline()) {
            Toast.makeText(context.applicationContext, "Offline — connect to download songs", Toast.LENGTH_SHORT).show()
        } else {
            val pending = tracksToDownload.distinctBy(Track::id).filter {
                downloadManager.localFileFor(it.id) == null && it.id !in downloadState.downloadingIds
            }
            if (pending.isEmpty()) {
                Toast.makeText(context.applicationContext, "All songs are already downloaded", Toast.LENGTH_SHORT).show()
            } else {
                pending.forEach(rememberTrack)
                Toast.makeText(context.applicationContext, "Downloading ${pending.size} songs...", Toast.LENGTH_SHORT).show()
                downloadManager.enqueueDownloadBatch(pending, settings.streamQuality) { downloaded, _ ->
                    val msg = if (downloaded > 0) {
                        "Downloaded $downloaded ${if (downloaded == 1) "song" else "songs"}"
                    } else {
                        "Could not download songs"
                    }
                    Toast.makeText(context.applicationContext, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val loadRelatedForUpNext: (Track) -> Unit = { seedTrack ->
        if (cacheRepo.isOnline()) {
            scope.launch {
                upNextLoading = true
                try {
                    val related = withContext(Dispatchers.IO) {
                        remoteSearch.loadRelatedTracks(seedTrack)
                    }
                    if (nowPlaying?.id == seedTrack.id && related.isNotEmpty()) {
                        related.forEach(rememberTrack)
                        val fullQueue = listOf(seedTrack) + related.filter { it.id != seedTrack.id }
                        OrbitsyncSessionState.originalQueue = fullQueue
                        queue = if (shuffleEnabled) {
                            listOf(seedTrack) + related.filter { it.id != seedTrack.id }.shuffled()
                        } else {
                            fullQueue
                        }
                    }
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Throwable) {
                } finally {
                    if (nowPlaying?.id == seedTrack.id) upNextLoading = false
                }
            }
        }
    }

    val playTrack: (Track, List<Track>?) -> Unit = { track, newQueue ->
        if (!checkGuestLocked()) {
        val offlineFile = downloadManager.localFileFor(track.id)
        if (offlineFile == null && !cacheRepo.isOnline()) {
            Toast.makeText(context.applicationContext, "Offline — only downloaded songs can play", Toast.LENGTH_SHORT).show()
        } else {
            rememberTrack(track)
            recordHistory(track)
            if (!newQueue.isNullOrEmpty()) {
                OrbitsyncSessionState.canLoadMoreQueue = false
                newQueue.forEach(rememberTrack)
                OrbitsyncSessionState.originalQueue = newQueue
                queue = if (shuffleEnabled) {
                    listOf(track) + newQueue.filter { it.id != track.id }.shuffled()
                } else {
                    newQueue
                }
            } else if (queue.none { it.id == track.id }) {
                queue = listOf(track)
                OrbitsyncSessionState.originalQueue = listOf(track)
            }
            nowPlaying = track
            val playable = if (offlineFile != null) {
                track.copy(streamUri = Uri.fromFile(offlineFile).toString())
            } else {
                track
            }
            PlaybackConnection.play(
                context = context,
                track = playable,
                quality = settings.streamQuality,
                isFavorite = track.id in savedTrackIds,
                isRepeatOne = repeatMode == RepeatMode.ONE,
            )
            val lt = ListenTogetherClient.state.value
            if (lt.inRoom && lt.isHost) {
                ListenTogetherClient.broadcastTrackChange(track, 0L, queue)
            }
        }
        }
    }

    val togglePlayPause: (Track?) -> Unit = { fallbackTrack ->
        if (!checkGuestLocked()) {
            val snap = PlaybackConnection.snapshot.value
            if (snap.trackId == null && fallbackTrack != null) {
                playTrack(fallbackTrack, null)
            } else {
                val willPlay = !snap.isPlaying
                PlaybackConnection.toggle(context)
                val lt = ListenTogetherClient.state.value
                if (lt.inRoom && lt.isHost) {
                    if (willPlay) ListenTogetherClient.broadcastPlay(snap.positionMs)
                    else ListenTogetherClient.broadcastPause(snap.positionMs)
                }
            }
        }
    }

    // Listen Together: sync current track when newly hosting a room
    LaunchedEffect(listenTogetherState.roomCode, listenTogetherState.isHost) {
        if (listenTogetherState.inRoom && listenTogetherState.isHost) {
            val active = nowPlaying
            val snap = PlaybackConnection.snapshot.value
            if (active != null) {
                ListenTogetherClient.broadcastTrackChange(active, snap.positionMs, queue)
                if (snap.isPlaying) {
                    ListenTogetherClient.broadcastPlay(snap.positionMs)
                } else {
                    ListenTogetherClient.broadcastPause(snap.positionMs)
                }
            }
        }
    }

    // Listen Together: apply incoming host sync events for guests
    LaunchedEffect(Unit) {
        ListenTogetherClient.remoteEvents.collect { event ->
            val snap = PlaybackConnection.snapshot.value
            when (event) {
                is ListenTogetherRemoteEvent.SyncTrack -> {
                    val offlineFile = downloadManager.localFileFor(event.track.id)
                    if (event.queue.isNotEmpty()) {
                        queue = event.queue
                        OrbitsyncSessionState.originalQueue = event.queue
                    } else if (queue.none { it.id == event.track.id }) {
                        queue = listOf(event.track)
                        OrbitsyncSessionState.originalQueue = listOf(event.track)
                    }
                    nowPlaying = event.track
                    val playable = if (offlineFile != null) {
                        event.track.copy(streamUri = Uri.fromFile(offlineFile).toString())
                    } else {
                        event.track
                    }
                    PlaybackConnection.play(
                        context = context,
                        track = playable,
                        quality = settings.streamQuality,
                        isFavorite = event.track.id in savedTrackIds,
                        isRepeatOne = repeatMode == RepeatMode.ONE,
                    )
                    if (event.positionMs > 1_500L) {
                        delay(450L)
                        PlaybackConnection.seekTo(context, event.positionMs, fromRemoteSync = true)
                    }
                    if (!event.isPlaying) {
                        delay(200L)
                        if (PlaybackConnection.snapshot.value.isPlaying) {
                            PlaybackConnection.toggle(context, fromRemoteSync = true)
                        }
                    }
                }
                is ListenTogetherRemoteEvent.Play -> {
                    if (kotlin.math.abs(snap.positionMs - event.positionMs) > 1_500L) {
                        PlaybackConnection.seekTo(context, event.positionMs, fromRemoteSync = true)
                    }
                    if (!snap.isPlaying) PlaybackConnection.toggle(context, fromRemoteSync = true)
                }
                is ListenTogetherRemoteEvent.Pause -> {
                    if (snap.isPlaying) PlaybackConnection.toggle(context, fromRemoteSync = true)
                    if (kotlin.math.abs(snap.positionMs - event.positionMs) > 1_500L) {
                        PlaybackConnection.seekTo(context, event.positionMs, fromRemoteSync = true)
                    }
                }
                is ListenTogetherRemoteEvent.Seek -> {
                    PlaybackConnection.seekTo(context, event.positionMs, fromRemoteSync = true)
                }
            }
        }
    }

    val playTrackWithRelated: (Track) -> Unit = { track ->
        if (!checkGuestLocked()) {
        val offlineFile = downloadManager.localFileFor(track.id)
        if (offlineFile == null && !cacheRepo.isOnline()) {
            Toast.makeText(context.applicationContext, "Offline — only downloaded songs can play", Toast.LENGTH_SHORT).show()
        } else {
            playTrack(track, listOf(track))
            OrbitsyncSessionState.canLoadMoreQueue = true
            loadRelatedForUpNext(track)
        }
        }
    }

    val playNextInQueue: (Track) -> Unit = { track ->
        if (!checkGuestLocked()) {
        rememberTrack(track)
        val current = nowPlaying
        val base = queue.filterNot { it.id == track.id }.toMutableList()
        val insertAt = if (current == null) 0 else (base.indexOfFirst { it.id == current.id } + 1).coerceAtLeast(0)
        base.add(insertAt.coerceAtMost(base.size), track)
        queue = base
        Toast.makeText(context.applicationContext, "Playing \"${track.title}\" next", Toast.LENGTH_SHORT).show()
        }
    }

    val addToQueue: (Track) -> Unit = { track ->
        if (!checkGuestLocked()) {
        rememberTrack(track)
        queue = queue.filterNot { it.id == track.id } + track
        Toast.makeText(context.applicationContext, "Added \"${track.title}\" to queue", Toast.LENGTH_SHORT).show()
        }
    }

    // Pre-fetch LrcLib lyrics as soon as a song starts so opening Now Playing / Lyrics is instant (0ms cache hit!)
    LaunchedEffect(nowPlaying?.id) {
        val current = nowPlaying ?: return@LaunchedEffect
        if (!cacheRepo.isOnline()) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            runCatching { LrcLibClient.fetchLyrics(current.title, current.artist) }
        }
    }

    // Pre-resolve the next 2 tracks in queue (+ artwork) in the background so auto-next and Skip Next start instantaneously!
    LaunchedEffect(nowPlaying?.id, queue, settings.streamQuality) {
        val current = nowPlaying ?: return@LaunchedEffect
        if (queue.size <= 1 || !cacheRepo.isOnline()) return@LaunchedEffect
        val idx = queue.indexOfFirst { it.id == current.id }
        if (idx < 0) return@LaunchedEffect
        val upcoming = listOfNotNull(
            queue.getOrNull((idx + 1).mod(queue.size))?.takeIf { it.id != current.id },
            if (queue.size > 2) queue.getOrNull((idx + 2).mod(queue.size))?.takeIf { it.id != current.id } else null,
        ).distinctBy(Track::id)

        withContext(Dispatchers.IO) {
            upcoming.forEach { nextTrack ->
                if (downloadManager.localFileFor(nextTrack.id) == null) {
                    InnerTubeStreamResolver.shared.prefetch(nextTrack.id, settings.streamQuality)
                }
                nextTrack.artworkUrl?.takeIf { it.isNotBlank() }?.let { art ->
                    runCatching {
                        Coil.imageLoader(context).enqueue(
                            ImageRequest.Builder(context)
                                .data(art)
                                .size(384)
                                .build(),
                        )
                    }
                }
            }
        }
    }

    // Auto-reload 10 more related songs ONLY when the last song in a radio queue is playing
    LaunchedEffect(nowPlaying?.id, queue.size, OrbitsyncSessionState.canLoadMoreQueue) {
        val current = nowPlaying ?: return@LaunchedEffect
        if (
            OrbitsyncSessionState.canLoadMoreQueue &&
            queue.size > 1 &&
            queue.lastOrNull()?.id == current.id &&
            !upNextLoading &&
            !loadingMoreQueue
        ) {
            loadMoreQueueTracks(false)
        }
    }

    val playNext: () -> Unit = {
        if (!checkGuestLocked()) {
        val list = queue.ifEmpty { knownTracks.toList() }
        val current = nowPlaying
        if (list.isNotEmpty()) {
            if (repeatMode == RepeatMode.ONE && current != null) {
                PlaybackConnection.seekTo(context, 0L)
                playTrack(current, null)
            } else {
                val idx = if (current == null) -1 else list.indexOfFirst { it.id == current.id }
                val nextIdx = idx + 1
                if (nextIdx < list.size) {
                    playTrack(list[nextIdx], null)
                } else if (repeatMode == RepeatMode.ALL) {
                    playTrack(list.first(), null)
                } else if (OrbitsyncSessionState.canLoadMoreQueue && cacheRepo.isOnline()) {
                    // Last song finished in radio queue: load 10 more and continue automatically
                    loadMoreQueueTracks(true)
                } else {
                    // Repeat OFF at end of fixed queue: stay paused cleanly instead of looping unexpectedly
                    Toast.makeText(context.applicationContext, "End of queue", Toast.LENGTH_SHORT).show()
                }
            }
        }
        }
    }

    val playPrevious: () -> Unit = {
        if (!checkGuestLocked()) {
        val list = queue.ifEmpty { knownTracks.toList() }
        val current = nowPlaying
        if (list.isNotEmpty()) {
            val pos = PlaybackConnection.snapshot.value.positionMs
            if (pos > 4_000L) {
                PlaybackConnection.seekTo(context, 0L)
                val lt = ListenTogetherClient.state.value
                if (lt.inRoom && lt.isHost) ListenTogetherClient.broadcastSeek(0L)
            } else {
                val idx = if (current == null) 0 else list.indexOfFirst { it.id == current.id }
                val prev = list[if (idx <= 0) list.size - 1 else idx - 1]
                playTrack(prev, null)
            }
        }
        }
    }

    val toggleShuffle: () -> Unit = {
        if (!checkGuestLocked()) {
        val nextShuffle = !shuffleEnabled
        shuffleEnabled = nextShuffle
        val current = nowPlaying
        if (nextShuffle) {
            val base = queue.ifEmpty { knownTracks.toList() }
            OrbitsyncSessionState.originalQueue = base
            queue = if (current != null && base.size > 1) {
                listOf(current) + base.filter { it.id != current.id }.shuffled()
            } else {
                base.shuffled()
            }
            Toast.makeText(context.applicationContext, "Shuffle on", Toast.LENGTH_SHORT).show()
        } else {
            val restored = OrbitsyncSessionState.originalQueue
            if (restored.isNotEmpty()) {
                queue = restored
            }
            Toast.makeText(context.applicationContext, "Shuffle off", Toast.LENGTH_SHORT).show()
        }
        }
    }

    val toggleSaved: (Track) -> Unit = { track ->
        rememberTrack(track)
        val newSaved = track.id !in savedTrackIds
        scope.launch { library.setSaved(track.id, newSaved) }
        cacheRepo.update { current ->
            val updated = if (newSaved) {
                (listOf(track) + current.savedTracks).distinctBy(Track::id)
            } else {
                current.savedTracks.filterNot { it.id == track.id }
            }
            current.copy(savedTracks = updated)
        }
        if (track.id == nowPlaying?.id) {
            PlaybackConnection.syncNotificationMeta(context, newSaved, repeatMode == RepeatMode.ONE)
        }
    }

    val cycleRepeat: () -> Unit = {
        if (!checkGuestLocked()) {
        val nextMode = when (repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        repeatMode = nextMode
        val label = when (nextMode) {
            RepeatMode.OFF -> "Repeat off"
            RepeatMode.ALL -> "Repeat all"
            RepeatMode.ONE -> "Repeat one"
        }
        Toast.makeText(context.applicationContext, label, Toast.LENGTH_SHORT).show()
        PlaybackConnection.syncNotificationMeta(
            context = context,
            isFavorite = nowPlaying?.id in savedTrackIds,
            isRepeatOne = nextMode == RepeatMode.ONE,
        )
        }
    }

    val latestPlayNext by rememberUpdatedState(playNext)
    val latestPlayPrevious by rememberUpdatedState(playPrevious)
    val latestToggleCurrentFavorite by rememberUpdatedState({ nowPlaying?.let(toggleSaved) })
    val latestCycleRepeat by rememberUpdatedState(cycleRepeat)
    DisposableEffect(Unit) {
        PlaybackConnection.onSkipNextRequested = { latestPlayNext() }
        PlaybackConnection.onSkipPreviousRequested = { latestPlayPrevious() }
        PlaybackConnection.onToggleFavoriteRequested = { latestToggleCurrentFavorite() }
        PlaybackConnection.onCycleRepeatRequested = { latestCycleRepeat() }
        onDispose {
            PlaybackConnection.onSkipNextRequested = null
            PlaybackConnection.onSkipPreviousRequested = null
            PlaybackConnection.onToggleFavoriteRequested = null
            PlaybackConnection.onCycleRepeatRequested = null
        }
    }

    val toggleDownload: (Track) -> Unit = { track ->
        rememberTrack(track)
        downloadManager.enqueueToggleDownload(track, settings.streamQuality) { message ->
            Toast.makeText(context.applicationContext, message, Toast.LENGTH_SHORT).show()
        }
    }

    val openArtist: (String, String?) -> Unit = { name, url ->
        if (name.isNotBlank() && name != "Unknown Artist") {
            if (!cacheRepo.isOnline()) {
                Toast.makeText(context.applicationContext, "Offline — artist profiles require internet", Toast.LENGTH_SHORT).show()
            } else {
                if (showNowPlaying) returnToNowPlayingAfterSubscreen = true
                showFullScreenLyrics = false
                showNowPlaying = false
                activeAlbum = null
                activeArtist = name to url
            }
        }
    }

    val openAlbumForTrack: (Track) -> Unit = { track ->
        if (!cacheRepo.isOnline()) {
            Toast.makeText(context.applicationContext, "Offline — albums require internet", Toast.LENGTH_SHORT).show()
        } else {
            val fromNowPlaying = showNowPlaying
            scope.launch {
                val found = withContext(Dispatchers.IO) { remoteSearch.findAlbumForTrack(track) }
                if (found != null) {
                    if (fromNowPlaying) returnToNowPlayingAfterSubscreen = true
                    showFullScreenLyrics = false
                    showNowPlaying = false
                    activeAlbum = found
                } else {
                    Toast.makeText(context.applicationContext, "Album not found", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val closeAlbumScreen: () -> Unit = {
        activeAlbum = null
        if (activeArtist == null && returnToNowPlayingAfterSubscreen) {
            returnToNowPlayingAfterSubscreen = false
            showNowPlaying = true
        }
    }

    val closeArtistScreen: () -> Unit = {
        activeArtist = null
        if (returnToNowPlayingAfterSubscreen) {
            returnToNowPlayingAfterSubscreen = false
            showNowPlaying = true
        }
    }

    // Global 3-Dot Track Options Modal Bottom Sheet
    val currentMenuTrack = menuTrack
    if (currentMenuTrack != null) {
        val openPlaylistForMenu = activePlaylistId?.let { id -> userPlaylists.firstOrNull { it.id == id } }
        val removeFromOpenPlaylist: (() -> Unit)? = if (openPlaylistForMenu != null && openPlaylistForMenu.tracks.any { it.id == currentMenuTrack.id }) {
            {
                val idx = userPlaylists.indexOfFirst { it.id == openPlaylistForMenu.id }
                if (idx >= 0) {
                    val cur = userPlaylists[idx]
                    userPlaylists[idx] = cur.copy(tracks = cur.tracks.filterNot { it.id == currentMenuTrack.id })
                    persistPlaylists()
                    Toast.makeText(context.applicationContext, "Removed from \"${cur.name}\"", Toast.LENGTH_SHORT).show()
                }
            }
        } else null
        TrackOptionsBottomSheet(
            track = currentMenuTrack,
            isSaved = currentMenuTrack.id in savedTrackIds,
            isDownloaded = currentMenuTrack.id in downloadState.downloadedIds,
            isDownloading = currentMenuTrack.id in downloadState.downloadingIds,
            onDismiss = { menuTrack = null },
            onToggleSave = { toggleSaved(currentMenuTrack) },
            onStartRadio = {
                playTrackWithRelated(currentMenuTrack)
                Toast.makeText(context.applicationContext, "Started radio for \"${currentMenuTrack.title}\"", Toast.LENGTH_SHORT).show()
            },
            onAddToPlaylist = { playlistPickerTrack = currentMenuTrack },
            onPlayNext = { playNextInQueue(currentMenuTrack) },
            onAddToQueue = { addToQueue(currentMenuTrack) },
            onToggleDownload = { toggleDownload(currentMenuTrack) },
            onViewArtist = { openArtist(currentMenuTrack.artist, currentMenuTrack.artistUrl) },
            onViewAlbum = { openAlbumForTrack(currentMenuTrack) },
            onShowDetails = { detailsTrack = currentMenuTrack },
            onRemoveFromPlaylist = removeFromOpenPlaylist,
        )
    }

    // Playlist Picker Dialog
    val pickerTrack = playlistPickerTrack
    if (pickerTrack != null) {
        PlaylistPickerDialog(
            track = pickerTrack,
            playlists = userPlaylists.toList(),
            onDismiss = { playlistPickerTrack = null },
            onSelectPlaylist = { pl ->
                val idx = userPlaylists.indexOfFirst { it.id == pl.id }
                if (idx >= 0) {
                    val existing = userPlaylists[idx]
                    val updated = (existing.tracks + pickerTrack).distinctBy(Track::id)
                    userPlaylists[idx] = existing.copy(tracks = updated)
                    persistPlaylists()
                    Toast.makeText(context.applicationContext, "Added to \"${pl.name}\"", Toast.LENGTH_SHORT).show()
                }
            },
            onCreateAndAdd = { name ->
                userPlaylists.add(
                    UserPlaylist(
                        id = "pl_${System.currentTimeMillis()}",
                        name = name,
                        tracks = listOf(pickerTrack),
                    ),
                )
                persistPlaylists()
                Toast.makeText(context.applicationContext, "Created \"$name\"", Toast.LENGTH_SHORT).show()
            },
        )
    }

    // Track Details Dialog
    val currentDetailsTrack = detailsTrack
    if (currentDetailsTrack != null) {
        TrackDetailsDialog(
            track = currentDetailsTrack,
            isDownloaded = currentDetailsTrack.id in downloadState.downloadedIds,
            onDismiss = { detailsTrack = null },
        )
    }

    if (showProfileHub) {
        OrbitsyncProfileHubSheet(
            settings = settings,
            listenTogetherRoomCode = listenTogetherState.roomCode,
            historyCount = listeningHistory.size,
            onDismiss = { showProfileHub = false },
            onSignInClick = { showYouTubeLogin = true },
            onSignOutConfirmed = {
                YouTubeMusicApiClient.authCookie = ""
                scope.launch { prefs.clearYouTubeAccount() }
                val localOnly = userPlaylists.filterNot { it.id.startsWith("ytm_pl_") }
                userPlaylists.clear()
                userPlaylists.addAll(localOnly)
                cacheRepo.update { it.copy(playlists = localOnly) }
                homeReloadKey++
            },
            onOpenListenTogether = { showListenTogether = true },
            onOpenHistory = { showHistory = true },
            onOpenUpdates = { showUpdatesScreen = true },
            onOpenSettings = { showSettings = true },
        )
    }

    pendingUpdateRelease?.let { release ->
        UpdateAvailableDialog(
            release = release,
            onDismiss = { pendingUpdateRelease = null },
            onDownload = {
                pendingUpdateRelease = null
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(release.downloadUrl)),
                    )
                }
            },
        )
    }

    if (showListenTogether) {
        ListenTogetherSheet(
            state = listenTogetherState,
            settings = settings,
            onSaveUsername = { name -> scope.launch { prefs.setListenTogetherUsername(name) } },
            onSaveServerUrl = { url -> scope.launch { prefs.setListenTogetherServerUrl(url) } },
            onSaveAutoApprove = { enabled -> scope.launch { prefs.setListenTogetherAutoApprove(enabled) } },
            onDismiss = { showListenTogether = false },
        )
    }

    // Single always-mounted System Back / Predictive Back handler (MUST stay above ALL screen returns!)
    BackHandler(enabled = true) {
        when {
            showProfileHub -> showProfileHub = false
            showListenTogether -> showListenTogether = false
            menuTrack != null -> menuTrack = null
            playlistPickerTrack != null -> playlistPickerTrack = null
            detailsTrack != null -> detailsTrack = null
            showDriveMode -> showDriveMode = false
            showFullScreenLyrics -> showFullScreenLyrics = false
            showNowPlaying && showInlineLyrics -> showInlineLyrics = false
            showNowPlaying -> showNowPlaying = false
            showUpdatesDialog -> showUpdatesDialog = false
            showUpdatesScreen -> showUpdatesScreen = false
            activeAlbum != null -> closeAlbumScreen()
            activeArtist != null -> closeArtistScreen()
            activeStatsCategory != null -> activeStatsCategory = null
            activePlaylistId != null -> activePlaylistId = null
            showHistory -> showHistory = false
            showYouTubeLogin -> showYouTubeLogin = false
            showSettings && OrbitsyncSessionState.settingsActivePage != null -> {
                OrbitsyncSessionState.settingsActivePage = null
            }
            showSettings -> showSettings = false
            destination == Destination.LIBRARY && OrbitsyncSessionState.libraryCollection != "NONE" -> {
                OrbitsyncSessionState.libraryCollection = "NONE"
            }
            destination != Destination.HOME -> destination = Destination.HOME
            else -> runCatching { (context as? Activity)?.moveTaskToBack(true) }
        }
    }

    // 0. Orbitsync Drive Mode Cockpit (distraction-free car interface)
    if (showDriveMode) {
        val pinnedPlaylists = settings.autoPinnedPlaylistIds.mapNotNull { id ->
            userPlaylists.firstOrNull { it.id == id }
        }
        val quickAddTarget = userPlaylists.firstOrNull { it.id == settings.autoQuickAddPlaylistId }
        OrbitsyncDriveModeOverlay(
            track = nowPlaying,
            isSaved = nowPlaying?.id in savedTrackIds,
            pinnedPlaylists = pinnedPlaylists,
            quickAddPlaylistName = quickAddTarget?.name,
            onExit = { showDriveMode = false },
            onPlayPause = {
                if (!checkGuestLocked()) {
                    val active = nowPlaying
                    if (active != null) {
                        togglePlayPause(active)
                    } else {
                        val fallbackList = pinnedPlaylists.firstOrNull()?.tracks
                            ?: listeningHistory.toList()
                        if (fallbackList.isNotEmpty()) {
                            val list = if (settings.autoPlaylistShuffleStart) fallbackList.shuffled() else fallbackList
                            playTrack(list.first(), list)
                        }
                    }
                }
            },
            onPrevious = playPrevious,
            onNext = playNext,
            onToggleSave = { nowPlaying?.let(toggleSaved) },
            onQuickAdd = {
                val active = nowPlaying
                val target = quickAddTarget
                if (active == null) {
                    Toast.makeText(context.applicationContext, "No track currently playing", Toast.LENGTH_SHORT).show()
                } else if (target == null) {
                    Toast.makeText(context.applicationContext, "Select a Quick-add playlist in Android Auto settings", Toast.LENGTH_SHORT).show()
                } else {
                    val idx = userPlaylists.indexOfFirst { it.id == target.id }
                    if (idx >= 0) {
                        val cur = userPlaylists[idx]
                        if (cur.tracks.none { it.id == active.id }) {
                            userPlaylists[idx] = cur.copy(tracks = cur.tracks + active)
                            persistPlaylists()
                            Toast.makeText(context.applicationContext, "Added to \"${cur.name}\"", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context.applicationContext, "Already in \"${cur.name}\"", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            },
            onPlayPinnedPlaylist = { pl ->
                val rawTracks = pl.tracks
                val tracksToPlay = if (settings.autoOfflinePriority) {
                    val offline = rawTracks.filter { it.id in downloadState.downloadedIds }
                    if (offline.isNotEmpty()) offline else rawTracks
                } else {
                    rawTracks
                }
                if (tracksToPlay.isNotEmpty()) {
                    val ordered = if (settings.autoPlaylistShuffleStart) tracksToPlay.shuffled() else tracksToPlay
                    playTrack(ordered.first(), ordered)
                } else {
                    Toast.makeText(context.applicationContext, "\"${pl.name}\" has no songs yet", Toast.LENGTH_SHORT).show()
                }
            },
        )
        return
    }

    // 1. Now Playing Screen (topmost full-screen overlay — Back always returns to exact previous screen!)
    val currentNowPlaying = nowPlaying
    if (showNowPlaying && currentNowPlaying != null) {
        NowPlayingScreen(
            track = currentNowPlaying,
            queue = queue.ifEmpty { listOf(currentNowPlaying) },
            upNextLoading = upNextLoading || loadingMoreQueue,
            settings = settings,
            playerBackdrop = settings.playerBackdrop,
            artworkCorner = settings.artworkCorner,
            seekStepSec = settings.seekStepSec,
            showInlineLyrics = showInlineLyrics,
            onShowInlineLyricsChange = { showInlineLyrics = it },
            showFullScreenLyrics = showFullScreenLyrics,
            onShowFullScreenLyricsChange = { showFullScreenLyrics = it },
            shuffleEnabled = shuffleEnabled,
            repeatMode = repeatMode,
            isSaved = currentNowPlaying.id in savedTrackIds,
            isDownloaded = currentNowPlaying.id in downloadState.downloadedIds,
            isDownloading = currentNowPlaying.id in downloadState.downloadingIds,
            isGuestLocked = isGuestLocked,
            onOpenListenTogether = { showListenTogether = true },
            onDismiss = {
                showFullScreenLyrics = false
                showInlineLyrics = false
                showNowPlaying = false
            },
            onShare = {
                val shareText = "${currentNowPlaying.title} — ${currentNowPlaying.artist}\nhttps://music.youtube.com/watch?v=${currentNowPlaying.id}"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, currentNowPlaying.title)
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                context.startActivity(Intent.createChooser(sendIntent, "Share track"))
            },
            onPlayPause = { togglePlayPause(currentNowPlaying) },
            onNext = playNext,
            onPrevious = playPrevious,
            onToggleShuffle = toggleShuffle,
            onCycleRepeat = cycleRepeat,
            onSeek = { pos ->
                if (!checkGuestLocked()) {
                    PlaybackConnection.seekTo(context, pos)
                    val lt = ListenTogetherClient.state.value
                    if (lt.inRoom && lt.isHost) {
                        ListenTogetherClient.broadcastSeek(pos)
                    }
                }
            },
            onToggleSave = { toggleSaved(currentNowPlaying) },
            onToggleDownload = { toggleDownload(currentNowPlaying) },
            onArtistClick = { name, url ->
                openArtist(name, url)
            },
            onQueueTrackClick = { t -> playTrack(t, null) },
            onTrackMenu = { menuTrack = it },
        )
        return
    }

    // 2. Direct YouTube Music Sign-In WebView
    if (showYouTubeLogin) {
        YouTubeMusicLoginScreen(
            onClose = { showYouTubeLogin = false },
            onAuthCaptured = { cookie ->
                showYouTubeLogin = false
                YouTubeMusicApiClient.authCookie = cookie
                scope.launch {
                    val profile = withContext(Dispatchers.IO) {
                        YouTubeMusicApiClient.fetchAccountProfile(cookie)
                    }
                    val name = profile?.name?.ifBlank { "YouTube Music" } ?: "YouTube Music"
                    val handle = profile?.handle.orEmpty()
                    val avatar = profile?.avatarUrl.orEmpty()
                    prefs.setYouTubeAccount(cookie, name, handle, avatar)
                    homeReloadKey++
                    Toast.makeText(context.applicationContext, "Signed in as $name", Toast.LENGTH_SHORT).show()
                }
            },
        )
        return
    }

    if (showUpdatesDialog) {
        ChangelogScreen(onBack = { showUpdatesDialog = false })
        return
    }
    if (showUpdatesScreen) {
        UpdatesScreen(
            onBack = { showUpdatesScreen = false },
            onOpenChangelog = { showUpdatesDialog = true },
            onUpdateFound = { release -> pendingUpdateRelease = release },
        )
        return
    }

    // 3. Album Detail Screen (keeps activeArtist underneath if opened from an Artist!)
    val currentAlbum = activeAlbum
    if (currentAlbum != null) {
        val activeTrackForAlbum = nowPlaying
        AlbumDetailScreen(
            album = currentAlbum,
            loadAlbum = remoteSearch::loadAlbumTracks,
            onBack = closeAlbumScreen,
            onArtistClick = openArtist,
            onTrackSelected = { track, tracks ->
                playTrack(track, tracks)
                showNowPlaying = true
            },
            onTrackMenu = { menuTrack = it },
            onDownloadAll = downloadTracksBatch,
            miniPlayer = if (activeTrackForAlbum != null) {
                {
                    ExpressiveMiniPlayer(
                        track = activeTrackForAlbum,
                        swipeSensitivity = settings.miniPlayerSwipeSensitivity,
                        artworkCorner = settings.artworkCorner,
                        onClick = { showNowPlaying = true },
                        onPlayPause = { togglePlayPause(activeTrackForAlbum) },
                        onPrevious = playPrevious,
                        onNext = playNext,
                    )
                }
            } else null,
        )
        return
    }

    // 4. Artist Profile Screen (keeps activeStatsCategory / Search underneath!)
    val currentArtist = activeArtist
    if (currentArtist != null) {
        val isArtistFollowed = followedArtists.any { it.name.equals(currentArtist.first, ignoreCase = true) }
        ArtistProfileScreen(
            artistName = currentArtist.first,
            artistUrl = currentArtist.second,
            loadProfile = remoteSearch::loadArtistProfile,
            onBack = closeArtistScreen,
            onTrackSelected = { track, songs -> playTrack(track, songs) },
            onAlbumSelected = { album -> activeAlbum = album },
            onTrackMenu = { menuTrack = it },
            isFollowed = isArtistFollowed,
            onToggleFollow = toggleFollowArtist,
            onOpenRelatedArtist = { rel -> activeArtist = rel.name to rel.url },
        )
        return
    }

    // 5. Full-Screen Statistics Category View (Back returns directly to Library -> Statistics!)
    val openStatsCategory = activeStatsCategory
    if (openStatsCategory != null) {
        val currentSaved = (cacheRepo.get().savedTracks + knownTracks + downloadState.downloadedTracks)
            .distinctBy(Track::id)
            .filter { it.id in savedTrackIds }
        StatisticsDetailScreen(
            category = openStatsCategory,
            cacheRepo = cacheRepo,
            listeningHistory = listeningHistory.toList(),
            savedTracks = currentSaved,
            downloadedTracks = downloadState.downloadedTracks,
            onBack = { activeStatsCategory = null },
            onTrackClick = { track, list -> playTrack(track, list) },
            onTrackMenu = { menuTrack = it },
            onArtistClick = { name, url -> openArtist(name, url) },
        )
        return
    }

    // 6. Playlist Detail Screen (Back returns directly to Library -> Playlists!)
    val openPlaylist = activePlaylistId?.let { id -> userPlaylists.firstOrNull { it.id == id } }
    if (openPlaylist != null) {
        val playlistFavoriteTracks = (cacheRepo.get().savedTracks + knownTracks + downloadState.downloadedTracks)
            .distinctBy(Track::id)
            .filter { it.id in savedTrackIds }
        val activeTrackForPlaylist = nowPlaying
        PlaylistDetailScreen(
            playlist = openPlaylist,
            onBack = { activePlaylistId = null },
            onRename = { newName ->
                val idx = userPlaylists.indexOfFirst { it.id == openPlaylist.id }
                if (idx >= 0) {
                    userPlaylists[idx] = userPlaylists[idx].copy(name = newName)
                    persistPlaylists()
                }
            },
            onDelete = {
                userPlaylists.removeAll { it.id == openPlaylist.id }
                persistPlaylists()
                activePlaylistId = null
            },
            onRemoveTrack = { track ->
                val idx = userPlaylists.indexOfFirst { it.id == openPlaylist.id }
                if (idx >= 0) {
                    val cur = userPlaylists[idx]
                    userPlaylists[idx] = cur.copy(tracks = cur.tracks.filterNot { it.id == track.id })
                    persistPlaylists()
                }
            },
            onPlayAll = { list -> if (list.isNotEmpty()) playTrack(list.first(), list) },
            onShuffle = { list ->
                val s = list.shuffled()
                if (s.isNotEmpty()) playTrack(s.first(), s)
            },
            onTrackClick = { track, list -> playTrack(track, list) },
            onArtistClick = openArtist,
            onDownloadAll = downloadTracksBatch,
            onReorderTrack = { fromIdx, toIdx ->
                val idx = userPlaylists.indexOfFirst { it.id == openPlaylist.id }
                if (idx >= 0) {
                    val cur = userPlaylists[idx]
                    val mutable = cur.tracks.toMutableList()
                    if (fromIdx in mutable.indices && toIdx in mutable.indices) {
                        val moved = mutable.removeAt(fromIdx)
                        mutable.add(toIdx, moved)
                        userPlaylists[idx] = cur.copy(tracks = mutable)
                        persistPlaylists()
                    }
                }
            },
            onTrackMenu = { menuTrack = it },
            onPickCoverImage = { uri ->
                val savedUri = cacheRepo.savePlaylistCover(openPlaylist.id, uri)
                if (savedUri != null) {
                    val idx = userPlaylists.indexOfFirst { it.id == openPlaylist.id }
                    if (idx >= 0) {
                        userPlaylists[idx] = userPlaylists[idx].copy(coverUri = savedUri)
                        persistPlaylists()
                        Toast.makeText(context.applicationContext, "Playlist cover updated", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context.applicationContext, "Could not import image", Toast.LENGTH_SHORT).show()
                }
            },
            favoriteTracks = playlistFavoriteTracks,
            downloadedTracks = downloadState.downloadedTracks,
            onAddTrack = { track ->
                val idx = userPlaylists.indexOfFirst { it.id == openPlaylist.id }
                if (idx >= 0) {
                    val cur = userPlaylists[idx]
                    if (cur.tracks.none { it.id == track.id }) {
                        userPlaylists[idx] = cur.copy(tracks = cur.tracks + track)
                        persistPlaylists()
                        Toast.makeText(context.applicationContext, "Added \"${track.title}\"", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            miniPlayer = if (activeTrackForPlaylist != null) {
                {
                    ExpressiveMiniPlayer(
                        track = activeTrackForPlaylist,
                        swipeSensitivity = settings.miniPlayerSwipeSensitivity,
                        artworkCorner = settings.artworkCorner,
                        onClick = { showNowPlaying = true },
                        onPlayPause = { togglePlayPause(activeTrackForPlaylist) },
                        onPrevious = playPrevious,
                        onNext = playNext,
                    )
                }
            } else null,
        )
        return
    }

    // 7. Listening History Screen
    if (showHistory) {
        HistoryScreen(
            history = listeningHistory.toList(),
            onBack = { showHistory = false },
            onClearHistory = {
                listeningHistory.clear()
                cacheRepo.update { it.copy(listeningHistory = emptyList()) }
            },
            onTrackClick = { track -> playTrackWithRelated(track) },
            onTrackMenu = { menuTrack = it },
            onArtistClick = openArtist,
        )
        return
    }

    // 8. Settings Screen (Searchable 5-Category Hub — Back pops sub-page first, then closes Settings)
    if (showSettings) {
        OrbitsyncSettingsScreen(
            settings = settings,
            downloadState = downloadState,
            cacheRepo = cacheRepo,
            userPlaylists = userPlaylists.toList(),
            activePage = OrbitsyncSessionState.settingsActivePage,
            onActivePageChange = { OrbitsyncSessionState.settingsActivePage = it },
            onBack = {
                if (OrbitsyncSessionState.settingsActivePage != null) {
                    OrbitsyncSessionState.settingsActivePage = null
                } else {
                    showSettings = false
                }
            },
            onThemeChange = { mode -> scope.launch { prefs.setThemeMode(mode) } },
            onDynamicColorChange = { enabled -> scope.launch { prefs.setDynamicColor(enabled) } },
            onAccentPresetChange = { preset -> scope.launch { prefs.setAccentPreset(preset) } },
            onPlayerBackdropChange = { style -> scope.launch { prefs.setPlayerBackdrop(style) } },
            onArtworkCornerChange = { style -> scope.launch { prefs.setArtworkCorner(style) } },
            onPlayerButtonStyleChange = { style -> scope.launch { prefs.setPlayerButtonStyle(style) } },
            onShowShuffleRepeatChange = { show -> scope.launch { prefs.setShowShuffleRepeatInTransport(show) } },
            onSeekBarStyleChange = { style -> scope.launch { prefs.setSeekBarStyle(style) } },
            onPlayerControlsLayoutChange = { layout -> scope.launch { prefs.setPlayerControlsLayout(layout) } },
            onAppFontStyleChange = { font -> scope.launch { prefs.setAppFontStyle(font) } },
            onImportCustomFont = { path, name -> scope.launch { prefs.setCustomFont(path, name) } },
            onSwipeSensitivityChange = { percent -> scope.launch { prefs.setMiniPlayerSwipeSensitivity(percent) } },
            onDisplayDensityChange = { preset -> scope.launch { prefs.setDisplayDensity(preset) } },
            onStartTabChange = { dest -> scope.launch { prefs.setStartTab(dest) } },
            onQualityChange = { quality ->
                scope.launch { prefs.setStreamQuality(quality) }
                PlaybackConnection.setQuality(context, quality)
            },
            onGaplessChange = { enabled -> if (!checkGuestLocked()) scope.launch { prefs.setGaplessPlayback(enabled) } },
            onSkipSilenceChange = { enabled -> if (!checkGuestLocked()) scope.launch { prefs.setSkipSilence(enabled) } },
            onSkipOnErrorChange = { enabled -> if (!checkGuestLocked()) scope.launch { prefs.setSkipOnError(enabled) } },
            onPlaybackSpeedChange = { speed -> if (!checkGuestLocked()) scope.launch { prefs.setPlaybackSpeed(speed) } },
            onVarispeedChange = { enabled -> if (!checkGuestLocked()) scope.launch { prefs.setVarispeed(enabled) } },
            onAudioNormalizationChange = { enabled -> scope.launch { prefs.setAudioNormalization(enabled) } },
            onNormalizationGainChange = { db -> scope.launch { prefs.setNormalizationGainDb(db) } },
            onSeekStepChange = { sec -> if (!checkGuestLocked()) scope.launch { prefs.setSeekStepSec(sec) } },
            onStopOnTaskClearChange = { enabled -> scope.launch { prefs.setStopOnTaskClear(enabled) } },
            onKeepScreenOnChange = { mode -> scope.launch { prefs.setKeepScreenOnMode(mode) } },
            onSponsorBlockChange = { enabled ->
                if (!checkGuestLocked()) {
                    SponsorBlockClient.enabled = enabled
                    scope.launch { prefs.setSponsorBlockEnabled(enabled) }
                }
            },
            onSyncedLyricsChange = { enabled -> scope.launch { prefs.setSyncedLyrics(enabled) } },
            onLyricsAutoScrollChange = { enabled -> scope.launch { prefs.setLyricsAutoScroll(enabled) } },
            onLyricsTapToSeekChange = { enabled -> scope.launch { prefs.setLyricsTapToSeek(enabled) } },
            onLyricsShowActiveInPlayerChange = { enabled -> scope.launch { prefs.setLyricsShowActiveInPlayer(enabled) } },
            onLyricsTapArtworkChange = { enabled -> scope.launch { prefs.setLyricsTapArtworkToShow(enabled) } },
            onLyricsHideControlsFullscreenChange = { enabled -> scope.launch { prefs.setLyricsHideControlsFullscreen(enabled) } },
            onLyricsOffsetChange = { ms -> scope.launch { prefs.setLyricsOffsetMs(ms) } },
            onLyricsTextSizeChange = { sp -> scope.launch { prefs.setLyricsTextSizeSp(sp) } },
            onLyricsLineSpacingChange = { mult -> scope.launch { prefs.setLyricsLineSpacing(mult) } },
            onLyricsBlurChange = { enabled -> scope.launch { prefs.setLyricsBlurEnabled(enabled) } },
            onLyricsGlowChange = { enabled -> scope.launch { prefs.setLyricsGlowEnabled(enabled) } },
            onLyricsAlignmentChange = { align -> scope.launch { prefs.setLyricsAlignment(align) } },
            onLyricsWordAnimationChange = { style -> scope.launch { prefs.setLyricsWordAnimation(style) } },
            onPauseHistoryChange = { enabled -> scope.launch { prefs.setPauseHistory(enabled) } },
            onPauseSearchHistoryChange = { enabled -> scope.launch { prefs.setPauseSearchHistory(enabled) } },
            onHideRecentSearchesChange = { enabled -> scope.launch { prefs.setHideRecentSearches(enabled) } },
            onBlockScreenshotsChange = { enabled -> scope.launch { prefs.setBlockScreenshots(enabled) } },
            onHistoryMinDurationChange = { sec -> scope.launch { prefs.setHistoryMinDurationSec(sec) } },
            onContentCountryChange = { country ->
                NewPipeClient.setRegion(country)
                scope.launch { prefs.setContentCountry(country) }
                cacheRepo.update { it.copy(homeFeedFetchedAtMs = 0L) }
                homeReloadKey++
            },
            onContentLanguageChange = { lang ->
                NewPipeClient.setLanguage(lang)
                scope.launch { prefs.setContentLanguage(lang) }
                cacheRepo.update { it.copy(homeFeedFetchedAtMs = 0L) }
                homeReloadKey++
            },
            onHideExplicitChange = { enabled -> scope.launch { prefs.setHideExplicit(enabled) } },
            onHideVideoSongsChange = { enabled -> scope.launch { prefs.setHideVideoSongs(enabled) } },
            onHideNonMusicChange = { enabled -> scope.launch { prefs.setHideNonMusicVideos(enabled) } },
            onHidePodcastsChange = { enabled -> scope.launch { prefs.setHidePodcasts(enabled) } },
            onHideShortSongsChange = { enabled -> scope.launch { prefs.setHideShortSongs(enabled) } },
            onMinSongDurationChange = { sec -> scope.launch { prefs.setMinSongDurationSec(sec) } },
            onShowHomeRecentChange = { enabled -> scope.launch { prefs.setShowHomeRecent(enabled) } },
            onShowHomeMusicVideosChange = { enabled -> scope.launch { prefs.setShowHomeMusicVideos(enabled) } },
            onRefreshFeed = {
                cacheRepo.update { it.copy(homeFeedFetchedAtMs = 0L) }
                homeReloadKey++
            },
            onWifiOnlyChange = { enabled -> scope.launch { prefs.setWifiOnlyDownloads(enabled) } },
            onMaxAudioCacheChange = { mb -> scope.launch { prefs.setMaxAudioCacheMb(mb) } },
            onMaxImageCacheChange = { mb -> scope.launch { prefs.setMaxImageCacheMb(mb) } },
            onClearDownloads = { scope.launch { downloadManager.clearAllDownloads() } },
            onClearHistory = {
                listeningHistory.clear()
                cacheRepo.update { it.copy(listeningHistory = emptyList()) }
            },
            onClearRecentSearches = {
                recentSearches.clear()
                cacheRepo.update { it.copy(recentSearches = emptyList()) }
            },
            onResetStatistics = {
                cacheRepo.update { it.copy(playEvents = emptyList()) }
            },
            onClearCache = {
                cacheRepo.update { it.copy(homeFeed = HomeFeed(), homeFeedFetchedAtMs = 0L) }
                homeFeed = HomeFeed()
                OrbitsyncSessionState.homeFeed = HomeFeed()
                homeReloadKey++
            },
            onBackupImported = {
                val restored = cacheRepo.get()
                userPlaylists.clear()
                userPlaylists.addAll(restored.playlists)
                listeningHistory.clear()
                listeningHistory.addAll(restored.listeningHistory)
                recentSearches.clear()
                recentSearches.addAll(restored.recentSearches)
                restored.savedTracks.forEach { t ->
                    rememberTrack(t)
                    scope.launch { library.setSaved(t.id, true) }
                }
            },
            onPlaylistImported = { imported ->
                imported.tracks.forEach { rememberTrack(it) }
                userPlaylists.add(0, imported)
                persistPlaylists()
            },
            onAutoQuickAddPlaylistChange = { id -> scope.launch { prefs.setAutoQuickAddPlaylistId(id) } },
            onAutoPinnedPlaylistsChange = { ids -> scope.launch { prefs.setAutoPinnedPlaylistIds(ids) } },
            onAutoShuffleStartChange = { shuffle -> scope.launch { prefs.setAutoPlaylistShuffleStart(shuffle) } },
            onAutoOfflinePriorityChange = { enabled -> scope.launch { prefs.setAutoOfflinePriority(enabled) } },
            onLaunchDriveMode = { showDriveMode = true },
        )
        return
    }

    // 7. Full-Bleed Floating Layout (content scrolls smoothly behind glassy header & floating bottom pills)
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomOverlayPadding = navBottom + (if (nowPlaying != null) 164.dp else 92.dp)
    val homeTopPadding = statusTop + 68.dp
    val plainTopPadding = statusTop + 10.dp

    val filteredHomeFeed = remember(
        homeFeed,
        settings.hideExplicit,
        settings.hideVideoSongs,
        settings.hideNonMusicVideos,
        settings.hideShortSongs,
        settings.minSongDurationSec,
        settings.showHomeMusicVideos,
    ) {
        homeFeed.copy(
            shelves = homeFeed.shelves.map { shelf ->
                shelf.copy(tracks = shelf.tracks.filter { trackPassesContentFilter(it, settings) })
            }.filter { it.playlists.isNotEmpty() || it.tracks.isNotEmpty() },
            quickGrid = homeFeed.quickGrid.filter { trackPassesContentFilter(it, settings) },
            featured = homeFeed.featured.filter { trackPassesContentFilter(it, settings) },
            musicVideos = if (!settings.showHomeMusicVideos || settings.hideVideoSongs) {
                emptyList()
            } else {
                homeFeed.musicVideos.filter { trackPassesContentFilter(it, settings, allowVideoTitle = true) }
            },
            quickPicks = homeFeed.quickPicks.filter { trackPassesContentFilter(it, settings) },
        )
    }

    val recentLast24h = remember(listeningHistory.size, nowPlaying?.id, settings.showHomeRecent) {
        if (!settings.showHomeRecent) return@remember emptyList()
        val cutoff = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
        val knownMap = (listeningHistory + knownTracks).associateBy(Track::id)
        cacheRepo.get().playEvents
            .asReversed()
            .filter { it.epochMs >= cutoff }
            .distinctBy { it.trackId }
            .take(12)
            .map { ev ->
                knownMap[ev.trackId] ?: Track(
                    id = ev.trackId,
                    title = ev.title,
                    artist = ev.artist,
                    album = ev.album,
                    artworkSeed = ev.trackId.hashCode().toLong().and(0x7FFFFFFF),
                    artworkUrl = ev.artworkUrl,
                    artistUrl = ev.artistUrl,
                )
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        AnimatedContent(
            targetState = destination,
            transitionSpec = {
                fadeIn(animationSpec = tween(190)) togetherWith fadeOut(animationSpec = tween(130))
            },
            label = "main_tab_transition",
            modifier = Modifier.fillMaxSize(),
        ) { targetDestination ->
            when (targetDestination) {
            Destination.HOME -> HomeScreen(
                modifier = Modifier.fillMaxSize(),
                topContentPadding = homeTopPadding,
                bottomContentPadding = bottomOverlayPadding,
                selectedMood = homeMood,
                onSelectMood = { homeMood = it },
                feed = filteredHomeFeed,
                recentLast24h = recentLast24h,
                isLoading = homeLoading,
                isRefreshing = homeRefreshing,
                refreshVersion = homeRefreshVersion,
                errorMessage = homeError,
                onRetry = { homeReloadKey++ },
                onRefresh = {
                    if (!homeRefreshing && !homeLoading) {
                        homeReloadKey++
                    }
                },
                onTrackSelected = { track -> playTrackWithRelated(track) },
                onAlbumSelected = { album ->
                    if (!cacheRepo.isOnline()) {
                        Toast.makeText(context.applicationContext, "Offline — albums require internet", Toast.LENGTH_SHORT).show()
                    } else {
                        activeAlbum = album
                    }
                },
                onArtistClick = openArtist,
                onTrackMenu = { menuTrack = it },
                onExploreQuery = { queryText, filter ->
                    OrbitsyncSessionState.searchQuery = queryText
                    OrbitsyncSessionState.searchFilter = filter
                    OrbitsyncSessionState.searchSubmitted = true
                    OrbitsyncSessionState.lastFetchedSearchKey = ""
                    destination = Destination.SEARCH
                },
            )

            Destination.SEARCH -> SearchScreen(
                modifier = Modifier.fillMaxSize(),
                topContentPadding = plainTopPadding,
                bottomContentPadding = bottomOverlayPadding,
                recentSearches = if (settings.hideRecentSearches) emptyList() else recentSearches.toList(),
                savedTrackIds = savedTrackIds,
                onSaveRecentSearch = recordSearchQuery,
                onRemoveRecentSearch = { q ->
                    recentSearches.removeAll { it.equals(q, ignoreCase = true) }
                    cacheRepo.update { it.copy(recentSearches = recentSearches.toList()) }
                },
                onClearRecentSearches = {
                    recentSearches.clear()
                    cacheRepo.update { it.copy(recentSearches = emptyList()) }
                },
                onGetSuggestions = remoteSearch::getRichSuggestions,
                onSearchBundle = { q, filter ->
                    val raw = remoteSearch.searchBundle(q, filter)
                    raw.copy(
                        topResultTrack = raw.topResultTrack?.takeIf { trackPassesContentFilter(it, settings) },
                        tracks = raw.tracks.filter { trackPassesContentFilter(it, settings) },
                        videos = if (settings.hideVideoSongs) {
                            emptyList()
                        } else {
                            raw.videos.filter { trackPassesContentFilter(it, settings, allowVideoTitle = true) }
                        },
                        podcasts = if (settings.hidePodcasts) emptyList() else raw.podcasts,
                        episodes = if (settings.hidePodcasts) {
                            emptyList()
                        } else {
                            raw.episodes.filter { trackPassesContentFilter(it, settings, allowVideoTitle = true) }
                        },
                    )
                },
                onTrackSelected = { track -> playTrackWithRelated(track) },
                onToggleSave = toggleSaved,
                onAlbumSelected = { album ->
                    if (!cacheRepo.isOnline()) {
                        Toast.makeText(context.applicationContext, "Offline — albums & playlists require internet", Toast.LENGTH_SHORT).show()
                    } else {
                        activeAlbum = album
                    }
                },
                onArtistSelected = { artist -> openArtist(artist.name, artist.url) },
                onArtistClick = openArtist,
                onTrackMenu = { menuTrack = it },
            )

            Destination.LIBRARY -> RedesignedLibraryScreen(
                modifier = Modifier.fillMaxSize(),
                topContentPadding = plainTopPadding,
                bottomContentPadding = bottomOverlayPadding,
                savedTracks = (cacheRepo.get().savedTracks + knownTracks + downloadState.downloadedTracks)
                    .distinctBy(Track::id)
                    .filter { it.id in savedTrackIds },
                downloadedTracks = downloadState.downloadedTracks,
                followedArtists = followedArtists,
                playlists = userPlaylists.toList(),
                listeningHistory = listeningHistory.toList(),
                cacheRepo = cacheRepo,
                onCreatePlaylist = { name, coverUri ->
                    val trimmed = name.trim()
                    if (trimmed.isNotBlank()) {
                        val nowMs = System.currentTimeMillis()
                        val newId = "pl_$nowMs"
                        val savedCover = coverUri?.let { cacheRepo.savePlaylistCover(newId, it) }
                        userPlaylists.add(
                            UserPlaylist(
                                id = newId,
                                name = trimmed,
                                tracks = emptyList(),
                                coverUri = savedCover,
                                createdAtMs = nowMs,
                            ),
                        )
                        persistPlaylists()
                    }
                },
                onOpenPlaylist = { pl -> activePlaylistId = pl.id },
                onDeletePlaylist = { pl ->
                    userPlaylists.removeAll { it.id == pl.id }
                    persistPlaylists()
                    Toast.makeText(context.applicationContext, "Deleted \"${pl.name}\"", Toast.LENGTH_SHORT).show()
                },
                onTrackSelected = { track, list -> playTrack(track, list) },
                onArtistClick = openArtist,
                onPlayAll = { list -> if (list.isNotEmpty()) playTrack(list.first(), list) },
                onShuffle = { list ->
                    val shuffled = list.shuffled()
                    if (shuffled.isNotEmpty()) playTrack(shuffled.first(), shuffled)
                },
                onDownloadAll = downloadTracksBatch,
                onTrackMenu = { menuTrack = it },
                onOpenStatsCategory = { activeStatsCategory = it },
            )
            }
        }

        // Glassy translucent floating header on Home ONLY — single clean Profile Hub button on the right
        if (destination == Destination.HOME) {
            ExpressiveTopAppBar(
                title = "Orbitsync",
                showBrandMark = false,
                glassy = true,
                listenTogetherActive = listenTogetherState.inRoom,
                onOpenProfile = { showProfileHub = true },
                profileAvatarUrl = if (settings.isYouTubeSignedIn) settings.ytAccountAvatarUrl else null,
                isSignedIn = settings.isYouTubeSignedIn,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }

        // Floating Mini Player + Nav Dock with ZERO opaque black box behind it
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val activeTrack = nowPlaying
            AnimatedVisibility(
                visible = activeTrack != null,
                enter = slideInVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) { it / 2 } + fadeIn(tween(200)),
                exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(150)),
            ) {
                if (activeTrack != null) {
                    ExpressiveMiniPlayer(
                        track = activeTrack,
                        swipeSensitivity = settings.miniPlayerSwipeSensitivity,
                        artworkCorner = settings.artworkCorner,
                        onClick = { showNowPlaying = true },
                        onPlayPause = { togglePlayPause(activeTrack) },
                        onPrevious = playPrevious,
                        onNext = playNext,
                    )
                }
            }
            ExpressiveFloatingNavDock(
                selected = destination,
                onSelect = { destination = it },
            )
        }
    }
}

@Composable
internal fun ExpressiveTopAppBar(
    title: String,
    showBrandMark: Boolean = false,
    glassy: Boolean = false,
    onBack: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    onOpenHistory: (() -> Unit)? = null,
    onOpenUpdates: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null,
    onOpenListenTogether: (() -> Unit)? = null,
    listenTogetherActive: Boolean = false,
    onOpenProfile: (() -> Unit)? = null,
    profileAvatarUrl: String? = null,
    isSignedIn: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val bgModifier = if (glassy) {
        Modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to surfaceColor.copy(alpha = 0.78f),
                    0.72f to surfaceColor.copy(alpha = 0.52f),
                    1.0f to Color.Transparent,
                ),
            ),
        )
    } else {
        Modifier
    }
    val btnColor = if (glassy) MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f) else MaterialTheme.colorScheme.surfaceContainer
    val btnBorder = if (glassy) BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)) else null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(bgModifier)
            .statusBarsPadding()
            .height(60.dp)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.width(8.dp))
        } else if (onOpenMenu != null) {
            IconButton(onClick = onOpenMenu, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Rounded.Menu, "Menu", tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.width(6.dp))
        }
        if (showBrandMark) {
            Icon(
                painter = painterResource(id = R.drawable.ic_notif_orbitsync),
                contentDescription = "Orbitsync",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(30.dp),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = title,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = if (title == "Orbitsync") FontFamily.Default else null,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onOpenListenTogether != null) {
                Surface(
                    onClick = onOpenListenTogether,
                    shape = CircleShape,
                    color = if (listenTogetherActive) MaterialTheme.colorScheme.primary else btnColor,
                    border = if (listenTogetherActive) null else btnBorder,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Groups,
                            "Listen Together",
                            tint = if (listenTogetherActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            if (onOpenHistory != null) {
                Surface(
                    onClick = onOpenHistory,
                    shape = CircleShape,
                    color = btnColor,
                    border = btnBorder,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.History, "Listening history", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (onOpenUpdates != null) {
                Surface(
                    onClick = onOpenUpdates,
                    shape = CircleShape,
                    color = btnColor,
                    border = btnBorder,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.NotificationsNone, "Updates", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (onOpenSettings != null) {
                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = btnColor,
                    border = btnBorder,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Settings, "Settings", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            if (onOpenProfile != null) {
                Box(modifier = Modifier.size(42.dp)) {
                    Surface(
                        onClick = onOpenProfile,
                        shape = CircleShape,
                        color = if (isSignedIn) MaterialTheme.colorScheme.primaryContainer else btnColor,
                        border = if (isSignedIn || listenTogetherActive) {
                            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                        } else {
                            btnBorder
                        },
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (!profileAvatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = profileAvatarUrl,
                                    contentDescription = "Profile & menu",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Person,
                                    "Profile & menu",
                                    tint = if (isSignedIn) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                    }
                    if (listenTogetherActive) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressiveFloatingNavDock(
    selected: Destination,
    onSelect: (Destination) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .weight(1f)
                .height(64.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf(Destination.HOME, Destination.LIBRARY).forEach { item ->
                    val isSelected = item == selected
                    Surface(
                        onClick = { onSelect(item) },
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f) else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                item.label,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        val searchSelected = selected == Destination.SEARCH
        Surface(
            onClick = { onSelect(Destination.SEARCH) },
            shape = CircleShape,
            color = if (searchSelected) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.92f) else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = if (searchSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
private fun ExpressiveMiniPlayer(
    track: Track,
    swipeSensitivity: Int,
    artworkCorner: ArtworkCornerStyle,
    onClick: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    val playback by PlaybackConnection.snapshot.collectAsState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeThresholdDp = (112f - (swipeSensitivity.coerceIn(30, 100) - 30) * (76f / 70f)).coerceIn(36f, 112f).dp
    val swipeThresholdPx = with(density) { swipeThresholdDp.toPx() }
    val dragOffset = remember { Animatable(0f) }

    val progress = if (playback.durationMs > 0L) {
        (playback.positionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(33.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(66.dp)
            .graphicsLayer { translationX = dragOffset.value }
            .pointerInput(swipeSensitivity) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch { dragOffset.snapTo((dragOffset.value + dragAmount).coerceIn(-160f, 160f)) }
                    },
                    onDragEnd = {
                        val current = dragOffset.value
                        if (current < -swipeThresholdPx) onNext() else if (current > swipeThresholdPx) onPrevious()
                        scope.launch {
                            dragOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
                        }
                    },
                    onDragCancel = { scope.launch { dragOffset.animateTo(0f) } },
                )
            },
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Artwork(track.artworkSeed, Modifier.size(44.dp), rounded = artworkCorner.miniRadius, artworkUrl = track.artworkUrl)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                ) {
                    Text(
                        track.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (playback.error != null) "Playback error" else track.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onPrevious, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.SkipPrevious, "Previous", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                }
                Surface(
                    onClick = onPlayPause,
                    enabled = !playback.isResolving,
                    shape = if (playback.isPlaying) RoundedCornerShape(14.dp) else CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (playback.isResolving) {
                            ExpressiveLoadingIndicator(
                                size = 22.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                showContainer = false,
                            )
                        } else {
                            Icon(
                                if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playback.isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
                IconButton(onClick = onNext, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.SkipNext, "Next", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(22.dp))
                }
            }
            if (progress > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 2.dp)
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(2.5.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    modifier: Modifier,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    selectedMood: String,
    onSelectMood: (String) -> Unit,
    feed: HomeFeed,
    recentLast24h: List<Track>,
    isLoading: Boolean,
    isRefreshing: Boolean,
    refreshVersion: Int,
    errorMessage: String?,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onTrackSelected: (Track) -> Unit,
    onAlbumSelected: (AlbumSummary) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onExploreQuery: (String, SearchFilter) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val swipeUpRefreshThresholdPx = with(density) { 88.dp.toPx() }
    var bottomPullUpPx by remember { mutableFloatStateOf(0f) }
    val animatedBottomPull by animateFloatAsState(
        targetValue = bottomPullUpPx.coerceIn(0f, swipeUpRefreshThresholdPx * 1.4f),
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "home_bottom_pull_up",
    )
    val currentOnRefresh by rememberUpdatedState(onRefresh)
    val bottomSwipeUpConnection = remember(listState, swipeUpRefreshThresholdPx) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0f && !listState.canScrollForward) {
                    bottomPullUpPx = (bottomPullUpPx + (-available.y)).coerceAtMost(swipeUpRefreshThresholdPx * 1.5f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0f && bottomPullUpPx > 0f) {
                    bottomPullUpPx = (bottomPullUpPx - available.y).coerceAtLeast(0f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (bottomPullUpPx > 0f) {
                    val trigger = bottomPullUpPx >= swipeUpRefreshThresholdPx
                    bottomPullUpPx = 0f
                    if (trigger) {
                        currentOnRefresh()
                        scope.launch { runCatching { listState.animateScrollToItem(0) } }
                    }
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    val hasAnyContent = feed.shelves.isNotEmpty() || feed.chartPlaylists.isNotEmpty() ||
        feed.seasonalPlaylists.isNotEmpty() || feed.quickPicks.isNotEmpty() || feed.albums.isNotEmpty()

    val pullRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullRefreshState,
        indicator = {
            val pullFraction = pullRefreshState.distanceFraction.coerceIn(0f, 1.35f)
            if (isRefreshing || pullFraction > 0.04f) {
                val indicatorScale = if (isRefreshing) 1f else pullFraction.coerceIn(0.3f, 1f)
                val indicatorAlpha = if (isRefreshing) 1f else (pullFraction * 1.4f).coerceIn(0f, 1f)
                val offsetY = if (isRefreshing) 10.dp else (pullFraction * 24f).dp
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = topContentPadding + offsetY)
                        .graphicsLayer {
                            scaleX = indicatorScale
                            scaleY = indicatorScale
                            alpha = indicatorAlpha
                        },
                ) {
                    ExpressiveLoadingIndicator(
                        size = 48.dp,
                        color = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        showContainer = true,
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize(),
    ) {
        AnimatedContent(
            targetState = refreshVersion,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 24 }) togetherWith
                    fadeOut(tween(150))
            },
            label = "home_feed_refresh_anim",
            modifier = Modifier.fillMaxSize(),
        ) { _ ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(bottomSwipeUpConnection)
                    .graphicsLayer { translationY = -animatedBottomPull * 0.25f },
                contentPadding = PaddingValues(top = topContentPadding, bottom = bottomContentPadding),
            ) {
                if (isLoading && !hasAnyContent) {
                    item(contentType = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 84.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ExpressiveLoadingIndicator(size = 54.dp)
                        }
                    }
                    return@LazyColumn
                }

                if (errorMessage != null && !hasAnyContent) {
                    item(contentType = "error") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 32.dp, vertical = 56.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(errorMessage, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(14.dp))
                            Surface(onClick = onRetry, shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                Text(
                                    "Retry",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                )
                            }
                        }
                    }
                    return@LazyColumn
                }

                // Dynamic Usage & Region-Aware YouTube Music Shelves (This year in music, Christmas Hits, Featured playlists for you, etc.)
                if (feed.shelves.isNotEmpty()) {
                    feed.shelves.forEachIndexed { shelfIdx, shelf ->
                        item(key = "shelf_${shelfIdx}_${shelf.title}", contentType = "home_shelf") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                            ) {
                                // Eyebrow Strapline + Bold Title (matching reference editorial hierarchy)
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp),
                                ) {
                                    if (shelf.strapline.isNotBlank()) {
                                        Text(
                                            text = shelf.strapline.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 1.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(Modifier.height(2.dp))
                                    }
                                    Text(
                                        text = shelf.title,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Spacer(Modifier.height(12.dp))

                                if (shelf.playlists.isNotEmpty()) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        contentPadding = PaddingValues(horizontal = 20.dp),
                                    ) {
                                        items(shelf.playlists, key = { "sh_${shelfIdx}_${it.id}" }) { pl ->
                                            val cardInt = remember { MutableInteractionSource() }
                                            val cardPressed by cardInt.collectIsPressedAsState()
                                            val cardScale by animateFloatAsState(
                                                targetValue = if (cardPressed) 0.95f else 1f,
                                                animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                                                label = "home_card_press",
                                            )
                                            Column(
                                                modifier = Modifier
                                                    .width(156.dp)
                                                    .graphicsLayer { scaleX = cardScale; scaleY = cardScale }
                                                    .clickable(interactionSource = cardInt, indication = null) { onAlbumSelected(pl) },
                                            ) {
                                                Artwork(
                                                    seed = pl.artworkSeed,
                                                    modifier = Modifier.size(156.dp),
                                                    rounded = 14.dp,
                                                    artworkUrl = pl.artworkUrl,
                                                    decodeSizePx = 420,
                                                )
                                                Spacer(Modifier.height(8.dp))
                                                Text(
                                                    text = pl.title,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    fontSize = 14.sp,
                                                    lineHeight = 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                val sub = pl.subtitle.ifBlank { pl.artist }
                                                if (sub.isNotBlank()) {
                                                    Spacer(Modifier.height(2.dp))
                                                    Text(
                                                        text = sub,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        fontSize = 12.sp,
                                                        lineHeight = 16.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else if (shelf.tracks.isNotEmpty()) {
                                    val shelfSongs = shelf.tracks.take(5)
                                    Column(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        shelfSongs.forEachIndexed { idx, track ->
                                            ConnectedTrackTile(
                                                track = track,
                                                shape = listTileShape(idx, shelfSongs.size),
                                                onClick = { onTrackSelected(track) },
                                                onMoreClick = { onTrackMenu(track) },
                                                onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(26.dp))
                            }
                        }
                    }

                    // Keep our familiar Orbitsync shelves right below the few live YouTube Music shelves
                    // (no "Swipe up or tap to refresh" pill or refresh logo!)
                }

                // Only show fallback seasonal/charts if live YouTube Music shelves didn't already provide them
                if (feed.shelves.isEmpty() && feed.seasonalPlaylists.isNotEmpty()) {
                    item(contentType = "shelf_seasonal") {
                        SectionHeader(title = feed.seasonalTitle.ifBlank { "For the Season" })
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            items(feed.seasonalPlaylists, key = { "season_${it.id}" }) { pl ->
                                Column(
                                    modifier = Modifier
                                        .width(152.dp)
                                        .clickable { onAlbumSelected(pl) },
                                ) {
                                    Artwork(pl.artworkSeed, Modifier.size(152.dp), rounded = 16.dp, artworkUrl = pl.artworkUrl)
                                    Spacer(Modifier.height(8.dp))
                                    Text(pl.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    val sub = pl.subtitle.ifBlank { pl.artist }
                                    if (sub.isNotBlank()) {
                                        Text(sub, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (feed.shelves.isEmpty() && feed.chartPlaylists.isNotEmpty()) {
                    item(contentType = "shelf_charts") {
                        SectionHeader(title = "Charts")
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            items(feed.chartPlaylists, key = { "chart_${it.id}" }) { chart ->
                                Column(
                                    modifier = Modifier
                                        .width(152.dp)
                                        .clickable { onAlbumSelected(chart) },
                                ) {
                                    Artwork(chart.artworkSeed, Modifier.size(152.dp), rounded = 16.dp, artworkUrl = chart.artworkUrl)
                                    Spacer(Modifier.height(8.dp))
                                    Text(chart.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    val sub = chart.subtitle.ifBlank { chart.artist.ifBlank { "YouTube Charts" } }
                                    Text(sub, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (feed.musicVideos.isNotEmpty()) {
                    item(contentType = "shelf_videos") {
                        val regionName = remember { NewPipeClient.currentRegionName() }
                        SectionHeader(
                            title = "Music video",
                            action = "More",
                            onAction = { onExploreQuery("official music video $regionName", SearchFilter.VIDEO) },
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            items(feed.musicVideos, key = { "mv_${it.id}" }) { video ->
                                SearchVideoCard(
                                    video = video,
                                    onClick = { onTrackSelected(video) },
                                    onMoreClick = { onTrackMenu(video) },
                                    fullWidth = false,
                                )
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (recentLast24h.isNotEmpty()) {
                    item(contentType = "recent_24h") {
                        SectionHeader(title = "Recent · Last 24 hours", action = "Play all", onAction = { onTrackSelected(recentLast24h.first()) })
                        Spacer(Modifier.height(10.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                        ) {
                            items(recentLast24h, key = { "rec24_${it.id}" }) { track ->
                                Column(
                                    modifier = Modifier
                                        .width(136.dp)
                                        .clickable { onTrackSelected(track) },
                                ) {
                                    Artwork(track.artworkSeed, Modifier.size(136.dp), rounded = 14.dp, artworkUrl = track.artworkUrl)
                                    Spacer(Modifier.height(7.dp))
                                    Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        track.artist,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.clickable { onArtistClick(track.artist, track.artistUrl) },
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                if (feed.quickPicks.isNotEmpty()) {
                    item(contentType = "qp_header") {
                        SectionHeader(title = "Quick picks", action = "Play all", onAction = { feed.quickPicks.firstOrNull()?.let(onTrackSelected) })
                        Spacer(Modifier.height(8.dp))
                    }
                    itemsIndexed(
                        items = feed.quickPicks,
                        key = { _, it -> it.id },
                        contentType = { _, _ -> "track_tile" },
                    ) { index, track ->
                        ConnectedTrackTile(
                            track = track,
                            shape = listTileShape(index, feed.quickPicks.size),
                            onClick = { onTrackSelected(track) },
                            onMoreClick = { onTrackMenu(track) },
                            onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (index < feed.quickPicks.lastIndex) 3.dp else 0.dp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(
    modifier: Modifier,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    recentSearches: List<String>,
    savedTrackIds: Set<String>,
    onSaveRecentSearch: (String) -> Unit,
    onRemoveRecentSearch: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onGetSuggestions: suspend (String) -> SearchSuggestionsBundle,
    onSearchBundle: suspend (String, SearchFilter) -> SearchBundle,
    onTrackSelected: (Track) -> Unit,
    onToggleSave: (Track) -> Unit,
    onAlbumSelected: (AlbumSummary) -> Unit,
    onArtistSelected: (ArtistSummary) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onTrackMenu: (Track) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var queryValue by remember {
        mutableStateOf(
            TextFieldValue(
                text = OrbitsyncSessionState.searchQuery,
                selection = TextRange(OrbitsyncSessionState.searchQuery.length),
            ),
        )
    }
    val query = queryValue.text
    var submitted by remember { mutableStateOf(OrbitsyncSessionState.searchSubmitted) }
    var selectedFilter by remember { mutableStateOf(OrbitsyncSessionState.searchFilter) }
    var suggestionsBundle by remember { mutableStateOf(OrbitsyncSessionState.searchSuggestions) }
    var liveBundle by remember { mutableStateOf(OrbitsyncSessionState.searchLiveBundle) }
    var resultBundle by remember { mutableStateOf(OrbitsyncSessionState.searchResultBundle) }
    var isSearching by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Keep OrbitsyncSessionState synchronized so results NEVER disappear when opening Now Playing, Artists, Albums, or switching tabs
    fun syncSession() {
        OrbitsyncSessionState.searchQuery = queryValue.text
        OrbitsyncSessionState.searchSubmitted = submitted
        OrbitsyncSessionState.searchFilter = selectedFilter
        OrbitsyncSessionState.searchSuggestions = suggestionsBundle
        OrbitsyncSessionState.searchLiveBundle = liveBundle
        OrbitsyncSessionState.searchResultBundle = resultBundle
    }

    // Sync local Search UI if root BackHandler cleared submitted search
    LaunchedEffect(OrbitsyncSessionState.searchSubmitted, OrbitsyncSessionState.searchQuery) {
        if (queryValue.text != OrbitsyncSessionState.searchQuery) {
            val next = OrbitsyncSessionState.searchQuery
            queryValue = TextFieldValue(text = next, selection = TextRange(next.length))
        }
        if (submitted != OrbitsyncSessionState.searchSubmitted) submitted = OrbitsyncSessionState.searchSubmitted
        if (selectedFilter != OrbitsyncSessionState.searchFilter) selectedFilter = OrbitsyncSessionState.searchFilter
    }

    // Live YouTube Music text suggestions + rich quick matches (artists, songs, albums) while typing
    LaunchedEffect(query, submitted, selectedFilter) {
        syncSession()
        if (query.isBlank()) {
            suggestionsBundle = SearchSuggestionsBundle()
            liveBundle = SearchBundle()
            resultBundle = SearchBundle()
            OrbitsyncSessionState.lastFetchedSearchKey = ""
            errorMessage = null
            isSearching = false
            syncSession()
            return@LaunchedEffect
        }
        if (!submitted) {
            val liveKey = query.trim().lowercase()
            val cachedSug = OrbitsyncSessionState.searchSuggestionsCache[liveKey]
            if (cachedSug != null) {
                suggestionsBundle = cachedSug
                OrbitsyncSessionState.lastLiveSearchKey = liveKey
                syncSession()
                return@LaunchedEffect
            }
            delay(110)
            val fetchedSug = runCatching { withContext(Dispatchers.IO) { onGetSuggestions(query) } }
                .getOrDefault(SearchSuggestionsBundle())
            suggestionsBundle = fetchedSug
            OrbitsyncSessionState.searchSuggestionsCache[liveKey] = fetchedSug
            OrbitsyncSessionState.lastLiveSearchKey = liveKey
            syncSession()
        } else {
            val fetchKey = "${query.trim().lowercase()}|${selectedFilter.name}"
            val cachedBundle = OrbitsyncSessionState.searchBundleCache[fetchKey]
            if (cachedBundle != null) {
                resultBundle = cachedBundle
                OrbitsyncSessionState.lastFetchedSearchKey = fetchKey
                isSearching = false
                errorMessage = null
                syncSession()
                return@LaunchedEffect
            }
            isSearching = true
            errorMessage = null
            try {
                val fetched = withContext(Dispatchers.IO) { onSearchBundle(query.trim(), selectedFilter) }
                resultBundle = fetched
                OrbitsyncSessionState.searchBundleCache[fetchKey] = fetched
                OrbitsyncSessionState.lastFetchedSearchKey = fetchKey
                syncSession()
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                errorMessage = e.message ?: e.javaClass.simpleName
            } finally {
                isSearching = false
            }
        }
    }

    val fillQueryWithoutSubmit: (String) -> Unit = { text ->
        queryValue = TextFieldValue(text = text, selection = TextRange(text.length))
        submitted = false
        OrbitsyncSessionState.searchQuery = text
        OrbitsyncSessionState.searchSubmitted = false
    }

    val submitQuery: (String, Boolean) -> Unit = { q, saveToRecent ->
        val clean = q.trim()
        if (clean.isNotBlank()) {
            queryValue = TextFieldValue(text = clean, selection = TextRange(clean.length))
            submitted = true
            OrbitsyncSessionState.searchQuery = clean
            OrbitsyncSessionState.searchSubmitted = true
            if (saveToRecent) {
                onSaveRecentSearch(clean)
            }
            keyboard?.hide()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topContentPadding, bottom = bottomContentPadding),
    ) {
        item {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(48.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = "Search music…",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = queryValue,
                            onValueChange = { nextVal ->
                                val textChanged = nextVal.text != queryValue.text
                                queryValue = nextVal
                                if (textChanged) {
                                    submitted = false
                                    OrbitsyncSessionState.searchQuery = nextVal.text
                                    OrbitsyncSessionState.searchSubmitted = false
                                }
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { submitQuery(queryValue.text, true) }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                queryValue = TextFieldValue("")
                                submitted = false
                                selectedFilter = SearchFilter.ALL
                                OrbitsyncSessionState.lastFetchedSearchKey = ""
                                OrbitsyncSessionState.lastLiveSearchKey = ""
                                syncSession()
                            },
                            modifier = Modifier.size(36.dp),
                        ) {
                            Icon(Icons.Rounded.Close, "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            // Material 3 pill selection bar: All, Song, Video, Album, Artist, Community Playlist, Podcast, Episode
            if (submitted) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    items(SearchFilter.entries) { chip ->
                        SearchSelectionPill(
                            label = chip.label,
                            selected = selectedFilter == chip,
                            onClick = {
                                selectedFilter = chip
                                OrbitsyncSessionState.searchFilter = chip
                            },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }

        // 1. Empty state: Recent searches at top
        if (query.isBlank()) {
            if (recentSearches.isNotEmpty()) {
                item {
                    SectionHeader(title = "Recent searches", action = "Clear", onAction = onClearRecentSearches)
                    Spacer(Modifier.height(8.dp))
                }
                itemsIndexed(recentSearches, key = { idx, q -> "rec_${idx}_$q" }) { index, recent ->
                    Surface(
                        onClick = { submitQuery(recent, false) },
                        shape = listTileShape(index, recentSearches.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = if (index < recentSearches.lastIndex) 3.dp else 18.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.History, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                recent,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { fillQueryWithoutSubmit(recent) },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(Icons.Rounded.NorthWest, "Put in search bar", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                            }
                            IconButton(onClick = { onRemoveRecentSearch(recent) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Rounded.Close, "Remove", tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            if (recentSearches.isEmpty()) {
                item {
                    EmptyState("Search for songs, artists, albums, or playlists", Icons.Rounded.Search)
                }
            }
            return@LazyColumn
        }

        // 2. Typing state: Text Suggestions (with working NorthWest insert button) + Rich Quick Matches (Artists, Songs, Albums)
        if (!submitted) {
            val textSugs = suggestionsBundle.queries.take(6)
            if (textSugs.isNotEmpty()) {
                val typedPrefix = query.trim().lowercase()
                itemsIndexed(textSugs, key = { idx, s -> "sug_${idx}_$s" }) { index, sug ->
                    val onSurfaceCol = MaterialTheme.colorScheme.onSurface
                    val variantCol = MaterialTheme.colorScheme.onSurfaceVariant
                    val highlightedText = remember(sug, typedPrefix, onSurfaceCol, variantCol) {
                        buildAnnotatedString {
                            val matchIdx = if (typedPrefix.isNotEmpty()) sug.lowercase().indexOf(typedPrefix) else -1
                            if (matchIdx >= 0) {
                                if (matchIdx > 0) {
                                    withStyle(SpanStyle(color = variantCol, fontWeight = FontWeight.Normal)) {
                                        append(sug.substring(0, matchIdx))
                                    }
                                }
                                withStyle(SpanStyle(color = onSurfaceCol, fontWeight = FontWeight.Bold)) {
                                    append(sug.substring(matchIdx, matchIdx + typedPrefix.length))
                                }
                                val after = matchIdx + typedPrefix.length
                                if (after < sug.length) {
                                    withStyle(SpanStyle(color = variantCol, fontWeight = FontWeight.Medium)) {
                                        append(sug.substring(after))
                                    }
                                }
                            } else {
                                withStyle(SpanStyle(color = onSurfaceCol, fontWeight = FontWeight.Medium)) {
                                    append(sug)
                                }
                            }
                        }
                    }
                    Surface(
                        onClick = { submitQuery(sug, true) },
                        shape = listTileShape(index, textSugs.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = if (index < textSugs.lastIndex) 3.dp else 16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = highlightedText,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                onClick = { fillQueryWithoutSubmit(sug) },
                                modifier = Modifier.size(36.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.NorthWest,
                                    contentDescription = "Insert into search bar",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Orbitsync Quick Matches (direct YouTube Music Artists, Songs & Collections while typing!)
            val quickEntities = suggestionsBundle.entities
            if (quickEntities.isNotEmpty()) {
                item {
                    SectionHeader(title = "Quick matches")
                    Spacer(Modifier.height(8.dp))
                }
                itemsIndexed(quickEntities, key = { idx, entity -> "qe_${idx}_${entity.hashCode()}" }) { index, entity ->
                    val tileMod = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (index < quickEntities.lastIndex) 3.dp else 12.dp,
                    )
                    when (entity) {
                        is SuggestedEntity.Artist -> {
                            ArtistRowTile(
                                artist = entity.artist,
                                shape = listTileShape(index, quickEntities.size),
                                onClick = { onArtistSelected(entity.artist) },
                                modifier = tileMod,
                            )
                        }
                        is SuggestedEntity.Song -> {
                            ConnectedTrackTile(
                                track = entity.track,
                                shape = listTileShape(index, quickEntities.size),
                                onClick = { onTrackSelected(entity.track) },
                                onMoreClick = { onTrackMenu(entity.track) },
                                modifier = tileMod,
                            )
                        }
                        is SuggestedEntity.Collection -> {
                            AlbumRowTile(
                                album = entity.album,
                                shape = listTileShape(index, quickEntities.size),
                                badge = if (entity.album.isPlaylist) "Playlist" else "Album",
                                onClick = { onAlbumSelected(entity.album) },
                                modifier = tileMod,
                            )
                        }
                    }
                }
            }
            return@LazyColumn
        }

        // 3. Submitted search results
        if (isSearching) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp), contentAlignment = Alignment.Center) {
                    ExpressiveLoadingIndicator(size = 50.dp)
                }
            }
        } else if (errorMessage != null) {
            item { EmptyState("Search error: $errorMessage", Icons.Rounded.Search) }
        } else {
            when (selectedFilter) {
                SearchFilter.SONGS -> {
                    val songs = resultBundle.tracks
                    if (songs.isEmpty()) {
                        item { EmptyState("No songs match \"$query\"", Icons.Rounded.Search) }
                    } else {
                        itemsIndexed(songs, key = { idx, it -> "s_${idx}_${it.id}" }) { index, track ->
                            ConnectedTrackTile(
                                track = track,
                                shape = listTileShape(index, songs.size),
                                onClick = { onTrackSelected(track) },
                                onMoreClick = { onTrackMenu(track) },
                                onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < songs.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.VIDEO -> {
                    val videos = resultBundle.videos
                    if (videos.isEmpty()) {
                        item { EmptyState("No videos match \"$query\"", Icons.Rounded.Search) }
                    } else {
                        itemsIndexed(videos, key = { idx, it -> "v_${idx}_${it.id}" }) { _, video ->
                            SearchVideoCard(
                                video = video,
                                onClick = { onTrackSelected(video) },
                                onMoreClick = { onTrackMenu(video) },
                                fullWidth = true,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                            )
                        }
                    }
                }

                SearchFilter.ALBUMS -> {
                    val albums = resultBundle.albums
                    if (albums.isEmpty()) {
                        item { EmptyState("No albums match \"$query\"", Icons.Rounded.Album) }
                    } else {
                        itemsIndexed(albums, key = { idx, it -> "al_${idx}_${it.id}" }) { index, album ->
                            AlbumRowTile(
                                album = album,
                                shape = listTileShape(index, albums.size),
                                onClick = { onAlbumSelected(album) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < albums.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.ARTIST -> {
                    val artists = resultBundle.artists
                    if (artists.isEmpty()) {
                        item { EmptyState("No artists match \"$query\"", Icons.Rounded.Person) }
                    } else {
                        itemsIndexed(artists, key = { idx, it -> "ar_${idx}_${it.id}" }) { index, artist ->
                            ArtistRowTile(
                                artist = artist,
                                shape = listTileShape(index, artists.size),
                                onClick = { onArtistSelected(artist) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < artists.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.COMMUNITY_PLAYLIST -> {
                    val playlists = resultBundle.playlists
                    if (playlists.isEmpty()) {
                        item { EmptyState("No community playlists match \"$query\"", Icons.AutoMirrored.Rounded.QueueMusic) }
                    } else {
                        itemsIndexed(playlists, key = { idx, it -> "pl_${idx}_${it.id}" }) { index, pl ->
                            AlbumRowTile(
                                album = pl,
                                shape = listTileShape(index, playlists.size),
                                badge = "Playlist",
                                onClick = { onAlbumSelected(pl) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < playlists.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.PODCASTS -> {
                    val podcasts = resultBundle.podcasts
                    if (podcasts.isEmpty()) {
                        item { EmptyState("No podcasts match \"$query\"", Icons.Rounded.Search) }
                    } else {
                        itemsIndexed(podcasts, key = { idx, it -> "pod_${idx}_${it.id}" }) { index, pod ->
                            AlbumRowTile(
                                album = pod,
                                shape = listTileShape(index, podcasts.size),
                                badge = "Podcast",
                                onClick = { onAlbumSelected(pod) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < podcasts.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.EPISODES -> {
                    val episodes = resultBundle.episodes
                    if (episodes.isEmpty()) {
                        item { EmptyState("No episodes match \"$query\"", Icons.Rounded.Search) }
                    } else {
                        itemsIndexed(episodes, key = { idx, it -> "ep_${idx}_${it.id}" }) { index, ep ->
                            ConnectedTrackTile(
                                track = ep,
                                shape = listTileShape(index, episodes.size),
                                onClick = { onTrackSelected(ep) },
                                onMoreClick = { onTrackMenu(ep) },
                                onArtistClick = { onArtistClick(ep.artist, ep.artistUrl) },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = if (index < episodes.lastIndex) 3.dp else 0.dp),
                            )
                        }
                    }
                }

                SearchFilter.ALL -> {
                    val hasExplicitTop = resultBundle.topResultTrack != null || resultBundle.topResultArtist != null || resultBundle.topResultAlbum != null
                    val featuredTrack = resultBundle.topResultTrack ?: if (!hasExplicitTop) resultBundle.tracks.firstOrNull() else null
                    val featuredArtist = if (featuredTrack == null) resultBundle.topResultArtist else null
                    val featuredAlbum = if (featuredTrack == null && featuredArtist == null) resultBundle.topResultAlbum else null
                    val hasAny = featuredTrack != null || featuredArtist != null || featuredAlbum != null ||
                        resultBundle.tracks.isNotEmpty() || resultBundle.videos.isNotEmpty() ||
                        resultBundle.albums.isNotEmpty() || resultBundle.artists.isNotEmpty() ||
                        resultBundle.playlists.isNotEmpty() || resultBundle.podcasts.isNotEmpty() ||
                        resultBundle.episodes.isNotEmpty()

                    if (!hasAny) {
                        item { EmptyState("No results match \"$query\"", Icons.Rounded.Search) }
                    } else {
                        // 1. Top result featured card
                        if (featuredTrack != null) {
                            item {
                                SectionHeader(title = "Top result")
                                Spacer(Modifier.height(10.dp))
                                SearchTopResultTrackCard(
                                    track = featuredTrack,
                                    isSaved = featuredTrack.id in savedTrackIds,
                                    onPlay = { onTrackSelected(featuredTrack) },
                                    onSave = { onToggleSave(featuredTrack) },
                                    onMore = { onTrackMenu(featuredTrack) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                                Spacer(Modifier.height(22.dp))
                            }
                        } else if (featuredArtist != null) {
                            item {
                                SectionHeader(title = "Top result")
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    onClick = { onArtistSelected(featuredArtist) },
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        Artwork(
                                            seed = featuredArtist.artworkSeed,
                                            modifier = Modifier.size(64.dp),
                                            rounded = 32.dp,
                                            artworkUrl = featuredArtist.avatarUrl,
                                            decodeSizePx = 220,
                                        )
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                featuredArtist.name,
                                                fontSize = 19.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                featuredArtist.subscriberText.ifBlank { "Artist" },
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                        ) {
                                            Text(
                                                "Artist",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(22.dp))
                            }
                        } else if (featuredAlbum != null) {
                            item {
                                SectionHeader(title = "Top result")
                                Spacer(Modifier.height(10.dp))
                                AlbumRowTile(
                                    album = featuredAlbum,
                                    shape = RoundedCornerShape(20.dp),
                                    badge = if (featuredAlbum.isPlaylist) "Playlist" else "Album",
                                    onClick = { onAlbumSelected(featuredAlbum) },
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                                Spacer(Modifier.height(22.dp))
                            }
                        }

                        // 2. Song (strictly separated from Video)
                        val songs = resultBundle.tracks.take(5)
                        if (songs.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Song",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.SONGS
                                        OrbitsyncSessionState.searchFilter = SearchFilter.SONGS
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(songs, key = { idx, it -> "all_s_${idx}_${it.id}" }) { index, track ->
                                ConnectedTrackTile(
                                    track = track,
                                    shape = listTileShape(index, songs.size),
                                    onClick = { onTrackSelected(track) },
                                    onMoreClick = { onTrackMenu(track) },
                                    onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < songs.lastIndex) 3.dp else 22.dp,
                                    ),
                                )
                            }
                        }

                        // 3. Video (horizontal 16:9 static picture cards — plays audio only, never video!)
                        val videos = resultBundle.videos.take(8)
                        if (videos.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Video",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.VIDEO
                                        OrbitsyncSessionState.searchFilter = SearchFilter.VIDEO
                                    },
                                )
                                Spacer(Modifier.height(10.dp))
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                ) {
                                    items(videos, key = { "all_v_${it.id}" }) { video ->
                                        SearchVideoCard(
                                            video = video,
                                            onClick = { onTrackSelected(video) },
                                            onMoreClick = { onTrackMenu(video) },
                                            fullWidth = false,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(22.dp))
                            }
                        }

                        // 4. Albums
                        val albums = resultBundle.albums.take(4)
                        if (albums.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Albums",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.ALBUMS
                                        OrbitsyncSessionState.searchFilter = SearchFilter.ALBUMS
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(albums, key = { idx, it -> "all_al_${idx}_${it.id}" }) { index, album ->
                                AlbumRowTile(
                                    album = album,
                                    shape = listTileShape(index, albums.size),
                                    onClick = { onAlbumSelected(album) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < albums.lastIndex) 3.dp else 22.dp,
                                    ),
                                )
                            }
                        }

                        // 5. Artist
                        val artists = resultBundle.artists.take(4)
                        if (artists.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Artist",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.ARTIST
                                        OrbitsyncSessionState.searchFilter = SearchFilter.ARTIST
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(artists, key = { idx, it -> "all_ar_${idx}_${it.id}" }) { index, artist ->
                                ArtistRowTile(
                                    artist = artist,
                                    shape = listTileShape(index, artists.size),
                                    onClick = { onArtistSelected(artist) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < artists.lastIndex) 3.dp else 22.dp,
                                    ),
                                )
                            }
                        }

                        // 6. Community Playlist
                        val playlists = resultBundle.playlists.take(4)
                        if (playlists.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Community Playlist",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.COMMUNITY_PLAYLIST
                                        OrbitsyncSessionState.searchFilter = SearchFilter.COMMUNITY_PLAYLIST
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(playlists, key = { idx, it -> "all_pl_${idx}_${it.id}" }) { index, pl ->
                                AlbumRowTile(
                                    album = pl,
                                    shape = listTileShape(index, playlists.size),
                                    badge = "Playlist",
                                    onClick = { onAlbumSelected(pl) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < playlists.lastIndex) 3.dp else 22.dp,
                                    ),
                                )
                            }
                        }

                        // 7. Podcast
                        val podcasts = resultBundle.podcasts.take(4)
                        if (podcasts.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Podcast",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.PODCASTS
                                        OrbitsyncSessionState.searchFilter = SearchFilter.PODCASTS
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(podcasts, key = { idx, it -> "all_pod_${idx}_${it.id}" }) { index, pod ->
                                AlbumRowTile(
                                    album = pod,
                                    shape = listTileShape(index, podcasts.size),
                                    badge = "Podcast",
                                    onClick = { onAlbumSelected(pod) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < podcasts.lastIndex) 3.dp else 22.dp,
                                    ),
                                )
                            }
                        }

                        // 8. Episode
                        val episodes = resultBundle.episodes.take(4)
                        if (episodes.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Episode",
                                    action = "More",
                                    onAction = {
                                        selectedFilter = SearchFilter.EPISODES
                                        OrbitsyncSessionState.searchFilter = SearchFilter.EPISODES
                                    },
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            itemsIndexed(episodes, key = { idx, it -> "all_ep_${idx}_${it.id}" }) { index, ep ->
                                ConnectedTrackTile(
                                    track = ep,
                                    shape = listTileShape(index, episodes.size),
                                    onClick = { onTrackSelected(ep) },
                                    onMoreClick = { onTrackMenu(ep) },
                                    onArtistClick = { onArtistClick(ep.artist, ep.artistUrl) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < episodes.lastIndex) 3.dp else 0.dp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSelectionPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
        )
    }
}

@Composable
private fun SearchTopResultTrackCard(
    track: Track,
    isSaved: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onPlay,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Artwork(
                    seed = track.artworkSeed,
                    modifier = Modifier.size(72.dp),
                    rounded = 14.dp,
                    artworkUrl = track.artworkUrl,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        if (track.isExplicit) ExplicitBadge()
                        val meta = track.subtitleMeta.ifBlank {
                            listOfNotNull(
                                if (track.isVideo) "Video" else "Song",
                                track.artist.takeIf { it.isNotBlank() },
                                track.duration.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                        }
                        Text(
                            text = meta,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = onMore, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.MoreVert, "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onPlay,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Play", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Surface(
                    onClick = onSave,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSaved) "Saved" else "Save",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Static 16:9 picture card for YouTube Videos in Search.
 * Strictly renders a still thumbnail image (never plays video); tapping plays audio only.
 */
@Composable
private fun SearchVideoCard(
    video: Track,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    fullWidth: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier.width(248.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (fullWidth) 186.dp else 140.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            Artwork(
                seed = video.artworkSeed,
                modifier = Modifier.fillMaxSize(),
                rounded = 16.dp,
                artworkUrl = video.artworkUrl,
            )
            if (video.duration.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                ) {
                    Text(
                        text = video.duration,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val sub = listOfNotNull(
                    video.artist.takeIf { it.isNotBlank() },
                    video.subtitleMeta.takeIf { it.isNotBlank() },
                ).joinToString(" · ")
                Text(
                    text = sub,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onMoreClick, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Rounded.MoreVert, "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun ArtistRowTile(
    artist: ArtistSummary,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(artist.artworkSeed, Modifier.size(48.dp), rounded = 24.dp, artworkUrl = artist.avatarUrl, isArtist = true)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(artist.name, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    badge ?: artist.subscriberText.ifBlank { "Artist" },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun AlbumRowTile(
    album: AlbumSummary,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(album.artworkSeed, Modifier.size(48.dp), rounded = 10.dp, artworkUrl = album.artworkUrl)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(album.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (album.isExplicit) ExplicitBadge()
                    val sub = album.subtitle.ifBlank {
                        listOfNotNull(badge, album.artist.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { "Album" }
                    }
                    Text(
                        sub,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LibraryScreen(
    modifier: Modifier,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    savedTracks: List<Track>,
    downloadedTracks: List<Track>,
    playlists: List<UserPlaylist>,
    listeningHistory: List<Track>,
    cacheRepo: AppCacheRepository,
    onCreatePlaylist: (String) -> Unit,
    onOpenPlaylist: (UserPlaylist) -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onDownloadAll: (List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onOpenStatsCategory: (StatsDetailCategory) -> Unit,
) {
    val tab = OrbitsyncSessionState.libraryTab
    var showCreateDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("New playlist", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePlaylist(newPlaylistName)
                        newPlaylistName = ""
                        showCreateDialog = false
                    },
                ) {
                    Text("Create", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }

    val activeTracks = if (tab == "Downloaded") downloadedTracks else savedTracks

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topContentPadding, bottom = bottomContentPadding),
    ) {
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
            ) {
                items(listOf("Saved", "Downloaded", "Playlists", "Statistics")) { chip ->
                    SearchSelectionPill(
                        label = chip,
                        selected = tab == chip,
                        onClick = { OrbitsyncSessionState.libraryTab = chip },
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
        }

        if (tab == "Statistics") {
            item {
                StatisticsOverviewSection(
                    cacheRepo = cacheRepo,
                    listeningHistory = listeningHistory,
                    savedTracks = savedTracks,
                    downloadedTracks = downloadedTracks,
                    playlists = playlists,
                    onTrackClick = onTrackSelected,
                    onTrackMenu = onTrackMenu,
                    onArtistClick = onArtistClick,
                    onOpenCategory = onOpenStatsCategory,
                )
            }
            return@LazyColumn
        }

        if (tab == "Playlists") {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Surface(onClick = { showCreateDialog = true }, shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New playlist", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                SectionHeader(title = "Your playlists")
                Spacer(Modifier.height(8.dp))
            }

            if (playlists.isEmpty()) {
                item {
                    EmptyState("Create a playlist or tap the three dots on any song to add it here.", Icons.Rounded.LibraryMusic)
                }
            } else {
                itemsIndexed(playlists, key = { _, it -> it.id }) { index, pl ->
                    Surface(
                        onClick = { onOpenPlaylist(pl) },
                        shape = listTileShape(index, playlists.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = if (index < playlists.lastIndex) 3.dp else 0.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Artwork(
                                seed = pl.id.hashCode().toLong().and(0x7FFFFFFF),
                                modifier = Modifier.size(48.dp),
                                rounded = 10.dp,
                                artworkUrl = pl.tracks.firstOrNull()?.artworkUrl,
                            )
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                Text(pl.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${pl.tracks.size} songs", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.Edit, "Edit playlist", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            return@LazyColumn
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Surface(
                    onClick = { onPlayAll(activeTracks) },
                    shape = tileShape(tl = true, tr = false, br = false, bl = true, outer = 999.dp, inner = 6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(19.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Play all", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Surface(
                    onClick = { onShuffle(activeTracks) },
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f).height(48.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(Icons.Rounded.Shuffle, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(7.dp))
                        Text("Shuffle", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
                Surface(
                    onClick = { onDownloadAll(activeTracks) },
                    shape = tileShape(tl = false, tr = true, br = true, bl = false, outer = 999.dp, inner = 6.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.width(54.dp).height(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Download, "Download all", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            SectionHeader(
                title = if (tab == "Downloaded") "Downloaded tracks" else "Saved tracks",
                action = "${activeTracks.size} tracks",
            )
            Spacer(Modifier.height(8.dp))
        }

        if (activeTracks.isEmpty()) {
            item {
                EmptyState(
                    message = if (tab == "Downloaded") {
                        "Tap the three dots on any song and choose Download to save it offline."
                    } else {
                        "Tap the heart icon on any track to save it to your library."
                    },
                    icon = Icons.Rounded.LibraryMusic,
                )
            }
        } else {
            itemsIndexed(activeTracks, key = { _, it -> it.id }) { index, track ->
                ConnectedTrackTile(
                    track = track,
                    shape = listTileShape(index, activeTracks.size),
                    onClick = { onTrackSelected(track, activeTracks) },
                    onMoreClick = { onTrackMenu(track) },
                    onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                    modifier = Modifier.padding(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = if (index < activeTracks.lastIndex) 3.dp else 0.dp,
                    ),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NowPlayingScreen(
    track: Track,
    queue: List<Track>,
    upNextLoading: Boolean,
    settings: AppSettings,
    playerBackdrop: PlayerBackdropStyle,
    artworkCorner: ArtworkCornerStyle,
    seekStepSec: Int,
    showInlineLyrics: Boolean,
    onShowInlineLyricsChange: (Boolean) -> Unit,
    showFullScreenLyrics: Boolean,
    onShowFullScreenLyricsChange: (Boolean) -> Unit,
    shuffleEnabled: Boolean,
    repeatMode: RepeatMode,
    isSaved: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    isGuestLocked: Boolean = false,
    onOpenListenTogether: () -> Unit = {},
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleSave: () -> Unit,
    onToggleDownload: () -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onQueueTrackClick: (Track) -> Unit,
    onTrackMenu: (Track) -> Unit,
) {
    val playback by PlaybackConnection.snapshot.collectAsState()
    var activeTab by remember { mutableStateOf("Up next") }
    var showQueueDrawer by remember { mutableStateOf(false) }
    var lyrics by remember(track.id) { mutableStateOf<TrackLyrics?>(null) }
    var lyricsLoading by remember(track.id) { mutableStateOf(false) }
    var lyricsLoaded by remember(track.id) { mutableStateOf(false) }
    val hideLyricsButtons = settings.lyricsTapArtworkToShow

    LaunchedEffect(hideLyricsButtons) {
        if (hideLyricsButtons && activeTab == "Lyrics") activeTab = "Up next"
        if (!hideLyricsButtons && showInlineLyrics) onShowInlineLyricsChange(false)
    }

    val nowPlayingContext = LocalContext.current
    LaunchedEffect(track.id, activeTab, showQueueDrawer, showInlineLyrics, showFullScreenLyrics, settings.lyricsShowActiveInPlayer) {
        if ((activeTab == "Lyrics" || showInlineLyrics || showFullScreenLyrics || settings.lyricsShowActiveInPlayer || showQueueDrawer) && !lyricsLoaded) {
            lyricsLoading = true
            lyrics = withContext(Dispatchers.IO) {
                TrackDownloadManager.getInstance(nowPlayingContext.applicationContext).localLyricsFor(track.id)
                    ?: LrcLibClient.fetchLyrics(track.title, track.artist)
            }
            lyricsLoaded = true
            lyricsLoading = false
        }
    }

    if (showQueueDrawer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showQueueDrawer = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
            ) {
                if (!hideLyricsButtons) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        listOf(
                            "Up next" to Icons.AutoMirrored.Rounded.QueueMusic,
                            "Lyrics" to Icons.AutoMirrored.Rounded.Subject,
                        ).forEachIndexed { idx, (label, icon) ->
                            val selected = activeTab == label
                            val isLeft = idx == 0
                            Surface(
                                onClick = { activeTab = label },
                                shape = tileShape(
                                    tl = isLeft,
                                    bl = isLeft,
                                    tr = !isLeft,
                                    br = !isLeft,
                                    outer = 999.dp,
                                    inner = 8.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(44.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                    Icon(
                                        icon,
                                        null,
                                        tint = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        if (label == "Up next") "Up next (${queue.size})" else label,
                                        fontSize = 13.sp,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Up next", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("${queue.size} songs in queue", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }

                AnimatedContent(
                    targetState = if (hideLyricsButtons) "Up next" else activeTab,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "sheet_tab_crossfade",
                ) { currentSheetTab ->
                    if (currentSheetTab == "Up next") {
                        if (upNextLoading && queue.size <= 1) {
                            Box(modifier = Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                                ExpressiveLoadingIndicator(size = 36.dp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().height(420.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                itemsIndexed(queue, key = { idx, item -> "qd_${idx}_${item.id}" }) { index, qTrack ->
                                    val isCurrent = qTrack.id == track.id
                                    ConnectedTrackTile(
                                        track = qTrack,
                                        shape = if (isCurrent) CircleShape else listTileShape(index, queue.size),
                                        isHighlighted = isCurrent,
                                        onClick = {
                                            onQueueTrackClick(qTrack)
                                            showQueueDrawer = false
                                        },
                                        onMoreClick = { onTrackMenu(qTrack) },
                                    )
                                }
                                if (upNextLoading) {
                                    item {
                                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                            ExpressiveLoadingIndicator(size = 28.dp)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                        ) {
                            SpotifyStyleLyricsPreviewCard(
                                lyrics = lyrics,
                                settings = settings,
                                isLoading = lyricsLoading,
                                isPlaying = playback.isPlaying,
                                positionMs = playback.positionMs,
                                durationMs = playback.durationMs,
                                fallbackDuration = track.duration,
                                onSeekToLine = onSeek,
                                onShowFullScreen = {
                                    showQueueDrawer = false
                                    onShowFullScreenLyricsChange(true)
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }

    val durationMs = playback.durationMs.coerceAtLeast(1L)
    val progress = (playback.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    if (showFullScreenLyrics) {
        FullScreenLyricsOverlay(
            track = track,
            playback = playback,
            lyrics = lyrics,
            settings = settings,
            isLoading = lyricsLoading,
            onClose = { onShowFullScreenLyricsChange(false) },
            onArtistClick = {
                onShowFullScreenLyricsChange(false)
                onArtistClick(track.artist, track.artistUrl)
            },
            onPlayPause = onPlayPause,
            onNext = onNext,
            onPrevious = onPrevious,
            onSeek = onSeek,
        )
        return
    }

    val density = LocalDensity.current
    val dismissThresholdPx = with(density) { 96.dp.toPx() }
    val openSheetThresholdPx = with(density) { 64.dp.toPx() }
    val dragScope = rememberCoroutineScope()
    val dragOffsetY = remember { Animatable(0f) }
    val enterProgress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    val backdropModifier = when (playerBackdrop) {
        PlayerBackdropStyle.MINIMAL -> Modifier.background(MaterialTheme.colorScheme.surface)
        PlayerBackdropStyle.AMBIENT -> Modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    0.42f to MaterialTheme.colorScheme.surfaceContainerLow,
                    1.0f to MaterialTheme.colorScheme.surface,
                ),
            ),
        )
        PlayerBackdropStyle.CINEMA -> Modifier.background(
            Brush.verticalGradient(
                colorStops = arrayOf(
                    0.0f to Color(0xFF040404),
                    0.55f to MaterialTheme.colorScheme.surface,
                    1.0f to Color(0xFF050505),
                ),
            ),
        )
    }

    val currentDragY = dragOffsetY.value
    val downProgress = (currentDragY / (dismissThresholdPx * 3.0f)).coerceIn(0f, 1f)
    val upCueLift = (currentDragY.coerceAtMost(0f) * 0.32f)

    // Seamless full-bleed backdrop (stays edge-to-edge so dragging never reveals a rectangular gray block)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(backdropModifier)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        dragScope.launch {
                            val next = (dragOffsetY.value + dragAmount)
                                .coerceIn(-openSheetThresholdPx * 2.2f, dismissThresholdPx * 3.0f)
                            dragOffsetY.snapTo(next)
                        }
                    },
                    onDragCancel = {
                        dragScope.launch {
                            dragOffsetY.animateTo(
                                0f,
                                spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium),
                            )
                        }
                    },
                    onDragEnd = {
                        val endVal = dragOffsetY.value
                        dragScope.launch {
                            when {
                                endVal > dismissThresholdPx -> {
                                    dragOffsetY.animateTo(
                                        dismissThresholdPx * 3.2f,
                                        tween(durationMillis = 150),
                                    )
                                    onDismiss()
                                }
                                endVal < -openSheetThresholdPx -> {
                                    showQueueDrawer = true
                                    dragOffsetY.animateTo(
                                        0f,
                                        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium),
                                    )
                                }
                                else -> {
                                    dragOffsetY.animateTo(
                                        0f,
                                        spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium),
                                    )
                                }
                            }
                        }
                    },
                )
            }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val enterOffset = (1f - enterProgress.value) * 140f
                    val dragTranslation = if (currentDragY > 0f) currentDragY * 0.72f else currentDragY * 0.14f
                    translationY = enterOffset + dragTranslation
                    alpha = (enterProgress.value * (1f - downProgress * 0.85f)).coerceIn(0f, 1f)
                }
                .padding(horizontal = if (LocalDensity.current.density > 0f) 22.dp else 22.dp, vertical = 8.dp),
            contentAlignment = Alignment.TopCenter,
        ) {
            val isWideTablet = maxWidth >= 600.dp && maxWidth > maxHeight * 0.88f
            val isCompactHeight = maxHeight < 660.dp
            val artworkMaxDp = if (isWideTablet) (maxHeight * 0.72f).coerceIn(220.dp, 420.dp) else (maxWidth - 4.dp).coerceAtMost(420.dp)

            val currentPosMs by rememberUpdatedState(playback.positionMs)
            val currentDurMs by rememberUpdatedState(durationMs)
            val currentShowInlineLyrics by rememberUpdatedState(showInlineLyrics)

            var seekToastLabel by remember { mutableStateOf<String?>(null) }
            LaunchedEffect(seekToastLabel) {
                if (seekToastLabel != null) {
                    delay(650)
                    seekToastLabel = null
                }
            }
            val artworkScale by animateFloatAsState(
                targetValue = if (playback.isPlaying) 1.0f else 0.92f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
                label = "artwork_breathing_scale",
            )

            // Reusable Hero Region (Artwork OR Inline Live Synced Lyrics)
            val heroContent: @Composable (Modifier) -> Unit = { heroMod ->
                AnimatedContent(
                    targetState = showInlineLyrics,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.96f)) togetherWith
                            (fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.96f))
                    },
                    label = "artwork_to_inline_lyrics",
                    modifier = heroMod,
                ) { showingLyrics ->
                    if (!showingLyrics) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .sizeIn(maxWidth = artworkMaxDp, maxHeight = artworkMaxDp)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .graphicsLayer {
                                        scaleX = artworkScale
                                        scaleY = artworkScale
                                    }
                                    .pointerInput(seekStepSec, settings.lyricsTapArtworkToShow, isGuestLocked) {
                                        detectTapGestures(
                                            onTap = if (settings.lyricsTapArtworkToShow) {
                                                { onShowInlineLyricsChange(true) }
                                            } else {
                                                null
                                            },
                                            onDoubleTap = if (!isGuestLocked) {
                                                { offset ->
                                                    val deltaMs = seekStepSec * 1_000L
                                                    val isLeft = offset.x < size.width / 2f
                                                    val targetMs = if (isLeft) {
                                                        (currentPosMs - deltaMs).coerceAtLeast(0L)
                                                    } else {
                                                        (currentPosMs + deltaMs).coerceAtMost(currentDurMs)
                                                    }
                                                    onSeek(targetMs)
                                                    seekToastLabel = if (isLeft) "-${seekStepSec}s" else "+${seekStepSec}s"
                                                }
                                            } else {
                                                null
                                            },
                                        )
                                    },
                            ) {
                                AnimatedContent(
                                    targetState = track,
                                    contentKey = { it.id },
                                    transitionSpec = {
                                        (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.95f)) togetherWith
                                            fadeOut(tween(150))
                                    },
                                    label = "now_playing_artwork_crossfade",
                                    modifier = Modifier.fillMaxSize(),
                                ) { currentTrack ->
                                    Artwork(
                                        seed = currentTrack.artworkSeed,
                                        modifier = Modifier.fillMaxSize(),
                                        rounded = artworkCorner.heroRadius,
                                        artworkUrl = currentTrack.artworkUrl,
                                        decodeSizePx = 720,
                                    )
                                }
                                val label = seekToastLabel
                                if (label != null) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.72f),
                                        modifier = Modifier.align(Alignment.Center),
                                    ) {
                                        Text(
                                            label,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Orbitsync Inline Live Lyrics View (keeps player controls right below!)
                        val inlineSynced = if (settings.syncedLyrics) lyrics?.syncedLines.orEmpty() else emptyList()
                        val inlineEffectivePos = (playback.positionMs + settings.lyricsOffsetMs).coerceAtLeast(0L)
                        val inlineActiveIdx = remember(inlineSynced, inlineEffectivePos) {
                            if (inlineSynced.isEmpty()) -1
                            else inlineSynced.indexOfLast { it.timeMs <= inlineEffectivePos }
                        }
                        val inlineListState = rememberLazyListState()
                        val inlineAlign = when (settings.lyricsAlignment) {
                            "CENTER" -> TextAlign.Center
                            "END" -> TextAlign.End
                            else -> TextAlign.Start
                        }
                        LaunchedEffect(inlineActiveIdx, settings.lyricsAutoScroll) {
                            if (settings.lyricsAutoScroll && inlineActiveIdx >= 0 && inlineSynced.isNotEmpty()) {
                                runCatching {
                                    inlineListState.animateScrollToItem((inlineActiveIdx - 1).coerceAtLeast(0))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onShowInlineLyricsChange(false) },
                                ),
                        ) {
                            when {
                                lyricsLoading -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        ExpressiveLoadingIndicator(size = 40.dp)
                                    }
                                }
                                lyrics == null || lyrics?.isEmpty == true -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            "No lyrics found for this song",
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                lyrics?.instrumental == true -> {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text(
                                            "Instrumental track",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                inlineSynced.isNotEmpty() -> {
                                    val inlineActiveSize = settings.lyricsTextSizeSp.coerceIn(22, 32)
                                    val inlineInactiveSize = (inlineActiveSize * 0.80f).toInt().coerceAtLeast(16)
                                    LazyColumn(
                                        state = inlineListState,
                                        contentPadding = PaddingValues(vertical = 22.dp),
                                        verticalArrangement = Arrangement.spacedBy(18.dp),
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        itemsIndexed(inlineSynced) { idx, line ->
                                            val isCurrent = idx == inlineActiveIdx
                                            val dist = if (inlineActiveIdx >= 0) kotlin.math.abs(idx - inlineActiveIdx) else 0
                                            val blurDp = if (settings.lyricsBlurEnabled && inlineActiveIdx >= 0 && !isCurrent) {
                                                when (dist) {
                                                    1 -> 1.dp
                                                    2 -> 2.dp
                                                    else -> 2.8.dp
                                                }
                                            } else {
                                                0.dp
                                            }
                                            if (isCurrent) {
                                                val nextTime = inlineSynced.getOrNull(idx + 1)?.timeMs ?: (line.timeMs + 3_500L)
                                                ActiveWordAnimatedLyricLine(
                                                    text = line.text,
                                                    lineStartMs = line.timeMs,
                                                    lineEndMs = nextTime,
                                                    anchorPosMs = inlineEffectivePos,
                                                    isPlaying = playback.isPlaying,
                                                    playbackSpeed = settings.playbackSpeed,
                                                    style = settings.lyricsWordAnimation,
                                                    fontSizeSp = inlineActiveSize,
                                                    lineHeightSp = (inlineActiveSize * settings.lyricsLineSpacing).toInt(),
                                                    maxLines = Int.MAX_VALUE,
                                                    textAlign = inlineAlign,
                                                    dimAlpha = 0.34f,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            if (settings.lyricsTapToSeek) onSeek(line.timeMs)
                                                        },
                                                )
                                            } else {
                                                Text(
                                                    text = line.text,
                                                    fontSize = inlineInactiveSize.sp,
                                                    lineHeight = (inlineInactiveSize * settings.lyricsLineSpacing).sp,
                                                    fontWeight = FontWeight.Medium,
                                                    textAlign = inlineAlign,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
                                                        .clickable {
                                                            if (settings.lyricsTapToSeek) onSeek(line.timeMs) else onShowInlineLyricsChange(false)
                                                        },
                                                )
                                            }
                                        }
                                    }
                                }
                                else -> {
                                    val plainLines = lyrics?.plainLyrics.orEmpty().lines().filter { it.isNotBlank() }
                                    LazyColumn(
                                        contentPadding = PaddingValues(vertical = 20.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.fillMaxSize(),
                                    ) {
                                        items(plainLines) { pLine ->
                                            Text(
                                                text = pLine,
                                                fontSize = 19.sp,
                                                lineHeight = 27.sp,
                                                fontWeight = FontWeight.Medium,
                                                textAlign = inlineAlign,
                                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                                modifier = Modifier.fillMaxWidth(),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Reusable Controls Column (Track info + Scrubber + Full-Width Maximized Transport + Swipe-Up Cue)
            val controlsContent: @Composable (Modifier) -> Unit = { ctrlMod ->
                Column(
                    modifier = ctrlMod,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        if (showInlineLyrics) {
                            Artwork(
                                seed = track.artworkSeed,
                                modifier = Modifier
                                    .size(46.dp)
                                    .clickable { onShowInlineLyricsChange(false) },
                                rounded = artworkCorner.miniRadius,
                                artworkUrl = track.artworkUrl,
                                decodeSizePx = 180,
                            )
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    track.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = if (showInlineLyrics || isCompactHeight) 20.sp else 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                if (track.isExplicit) ExplicitBadge()
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                track.artist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = if (showInlineLyrics || isCompactHeight) 14.sp else 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable { onArtistClick(track.artist, track.artistUrl) },
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                onClick = onToggleDownload,
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (isDownloading) {
                                        ExpressiveLoadingIndicator(size = 18.dp, showContainer = false)
                                    } else {
                                        Icon(
                                            if (isDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                            contentDescription = "Download",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                            val heartScale by animateFloatAsState(
                                targetValue = if (isSaved) 1.08f else 1.0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "fav_heart_pop",
                            )
                            Surface(
                                onClick = onToggleSave,
                                shape = CircleShape,
                                color = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .size(38.dp)
                                    .graphicsLayer {
                                        scaleX = heartScale
                                        scaleY = heartScale
                                    },
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (isSaved) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Surface(
                                onClick = { onTrackMenu(track) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.MoreVert,
                                        contentDescription = "More options",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (!showInlineLyrics && settings.lyricsShowActiveInPlayer && settings.syncedLyrics) {
                        val syncedList = lyrics?.syncedLines.orEmpty()
                        val shiftedPos = (playback.positionMs + settings.lyricsOffsetMs).coerceAtLeast(0L)
                        val activeLineText = remember(syncedList, shiftedPos) {
                            syncedList.lastOrNull { it.timeMs <= shiftedPos }?.text
                        }
                        if (!activeLineText.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = activeLineText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = when (settings.lyricsAlignment) {
                                    "CENTER" -> TextAlign.Center
                                    "END" -> TextAlign.End
                                    else -> TextAlign.Start
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.84f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (settings.lyricsTapArtworkToShow) onShowInlineLyricsChange(true)
                                        else onShowFullScreenLyricsChange(true)
                                    }
                                    .padding(vertical = 2.dp),
                            )
                        }
                    }

                    Spacer(Modifier.height(if (isCompactHeight) 10.dp else 16.dp))

                    if (isGuestLocked) {
                        Surface(
                            onClick = onOpenListenTogether,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                            modifier = Modifier.padding(bottom = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    "Host controls playback · Leave room",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (isGuestLocked) 0.42f else 1f }) {
                        ExpressiveSlider(
                            value = progress,
                            onSeekCommit = { fraction -> if (!isGuestLocked && playback.durationMs > 0L) onSeek((fraction * playback.durationMs).toLong()) },
                            style = settings.seekBarStyle,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatTime(playback.positionMs), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (playback.error != null) {
                            Text("Playback error", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        }
                        Text(
                            if (playback.durationMs > 0L) formatTime(playback.durationMs) else track.duration.ifBlank { "0:00" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(Modifier.height(if (isCompactHeight) 10.dp else 16.dp))

                    // Full-Width Maximized Transport Buttons (dimmed & locked when guest in Listen Together)
                    Box(modifier = Modifier.fillMaxWidth().graphicsLayer { alpha = if (isGuestLocked) 0.35f else 1f }) {
                        PlayerTransportButtonsRow(
                            style = settings.playerButtonStyle,
                            isPlaying = playback.isPlaying,
                            isResolving = playback.isResolving,
                            compact = isCompactHeight,
                            onPrevious = onPrevious,
                            onPlayPause = onPlayPause,
                            onNext = onNext,
                        )
                    }

                    Spacer(Modifier.height(if (isCompactHeight) 8.dp else 14.dp))

                    // Bottom Swipe-Up Cue for Up Next & Lyrics
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                            .graphicsLayer { translationY = upCueLift },
                        contentAlignment = Alignment.Center,
                    ) {
                        when (settings.playerControlsLayout) {
                            PlayerControlsLayout.CONNECTED_BAR -> {
                                Surface(
                                    onClick = { showQueueDrawer = true },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                                    modifier = Modifier.height(40.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = "Swipe up for queue",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            if (hideLyricsButtons) "Up next" else "Up next  ·  Lyrics",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }

                            PlayerControlsLayout.SPOTIFY_SHEET -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        onClick = {
                                            activeTab = "Up next"
                                            showQueueDrawer = true
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                        modifier = Modifier.weight(1f).height(44.dp),
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                            Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(7.dp))
                                            Text("Up next", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    if (!hideLyricsButtons) {
                                        Surface(
                                            onClick = {
                                                activeTab = "Lyrics"
                                                showQueueDrawer = true
                                            },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                                            modifier = Modifier.weight(1f).height(44.dp),
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                                Icon(Icons.AutoMirrored.Rounded.Subject, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(7.dp))
                                                Text("Lyrics", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }
                            }

                            PlayerControlsLayout.FLOATING_PILLS -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { showQueueDrawer = true }
                                        .padding(horizontal = 24.dp, vertical = 6.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)),
                                    )
                                    Text(
                                        if (hideLyricsButtons) "Swipe up for queue" else "Swipe up for queue & lyrics",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (!isWideTablet) Modifier.widthIn(max = 520.dp) else Modifier),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Bar: Top-Left Circular Back Button + Top-Right Frosted Glass Pill (Shuffle · Share · Repeat)
                val pullInteraction = remember { MutableInteractionSource() }
                val pullPressed by pullInteraction.collectIsPressedAsState()
                val pullScale by animateFloatAsState(
                    targetValue = if (pullPressed) 0.88f else 1f,
                    animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                    label = "pull_down_scale",
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            if (currentShowInlineLyrics) {
                                onShowInlineLyricsChange(false)
                            } else {
                                dragScope.launch {
                                    dragOffsetY.animateTo(dismissThresholdPx * 3.2f, tween(150))
                                    onDismiss()
                                }
                            }
                        },
                        interactionSource = pullInteraction,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f),
                        border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .size(44.dp)
                            .graphicsLayer {
                                scaleX = pullScale
                                scaleY = pullScale
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showInlineLyrics) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = if (showInlineLyrics) "Back to player" else "Close player",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(23.dp),
                            )
                        }
                    }

                    // Top-Right: Frosted Glass Pill (Shuffle · Repeat · Share) OR Fullscreen Lyrics button when artwork tapped
                    AnimatedContent(
                        targetState = showInlineLyrics,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.88f)) togetherWith
                                (fadeOut(tween(130)) + scaleOut(tween(130), targetScale = 0.88f))
                        },
                        label = "top_right_pill_morph",
                    ) { inLyrics ->
                        if (inLyrics) {
                            Surface(
                                onClick = { onShowFullScreenLyricsChange(true) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.size(44.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.OpenInFull,
                                        contentDescription = "Fullscreen lyrics",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.68f),
                                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier.height(44.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    val shufInt = remember { MutableInteractionSource() }
                                    val shufPressed by shufInt.collectIsPressedAsState()
                                    val shufScale by animateFloatAsState(if (shufPressed) 0.84f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "shuf_pill_scale")
                                    IconButton(
                                        onClick = onToggleShuffle,
                                        interactionSource = shufInt,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .graphicsLayer { scaleX = shufScale; scaleY = shufScale },
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                Icons.Rounded.Shuffle,
                                                contentDescription = "Shuffle",
                                                tint = if (shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            if (shuffleEnabled) {
                                                Spacer(Modifier.height(2.dp))
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                            }
                                        }
                                    }

                                    val repInt = remember { MutableInteractionSource() }
                                    val repPressed by repInt.collectIsPressedAsState()
                                    val repScale by animateFloatAsState(if (repPressed) 0.84f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "rep_pill_scale")
                                    IconButton(
                                        onClick = onCycleRepeat,
                                        interactionSource = repInt,
                                        modifier = Modifier
                                            .size(42.dp)
                                            .graphicsLayer { scaleX = repScale; scaleY = repScale },
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                if (repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                                contentDescription = "Repeat",
                                                tint = if (repeatMode != RepeatMode.OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            if (repeatMode != RepeatMode.OFF) {
                                                Spacer(Modifier.height(2.dp))
                                                Box(Modifier.size(4.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                if (isWideTablet) {
                    // Responsive Side-by-Side Tablet / Landscape Layout
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        heroContent(Modifier.weight(1f).fillMaxHeight())
                        controlsContent(Modifier.weight(1f).widthIn(max = 460.dp))
                    }
                } else {
                    // Responsive Portrait Phone / Tablet Layout
                    heroContent(Modifier.fillMaxWidth().weight(1f))
                    Spacer(Modifier.height(if (isCompactHeight) 10.dp else 14.dp))
                    controlsContent(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun SpotifyStyleLyricsPreviewCard(
    lyrics: TrackLyrics?,
    settings: AppSettings,
    isLoading: Boolean,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    fallbackDuration: String,
    onSeekToLine: (Long) -> Unit,
    onShowFullScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val synced = if (settings.syncedLyrics) lyrics?.syncedLines.orEmpty() else emptyList()
    val effectivePosMs = (positionMs + settings.lyricsOffsetMs).coerceAtLeast(0L)
    val activeIndex = remember(synced, effectivePosMs) {
        if (synced.isEmpty()) -1 else synced.indexOfLast { it.timeMs <= effectivePosMs }
    }
    val textAlign = when (settings.lyricsAlignment) {
        "CENTER" -> TextAlign.Center
        "END" -> TextAlign.End
        else -> TextAlign.Start
    }
    val cardSurface = MaterialTheme.colorScheme.surfaceContainerHigh

    Surface(
        onClick = onShowFullScreen,
        shape = RoundedCornerShape(24.dp),
        color = cardSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        modifier = modifier.height(276.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Clean Card Header: "Lyrics" on left, "Preview" on right
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Lyrics",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (settings.lyricsOffsetMs == 0) "Preview" else "${if (settings.lyricsOffsetMs > 0) "+" else ""}${settings.lyricsOffsetMs}ms",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Consistent Fixed-Height 5-Line Stage (5th line aligns cleanly beside Show pill)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    when {
                        isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                ExpressiveLoadingIndicator(size = 40.dp)
                            }
                        }
                        lyrics == null || lyrics.isEmpty -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "No lyrics found for this song",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        lyrics.instrumental -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(
                                    "Instrumental track",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        synced.isNotEmpty() -> {
                            val maxStart = (synced.size - 5).coerceAtLeast(0)
                            val startIdx = (activeIndex - 1).coerceIn(0, maxStart)
                            val endIdx = (startIdx + 5).coerceAtMost(synced.size)
                            val previewSlice = synced.subList(startIdx, endIdx)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                previewSlice.forEachIndexed { offset, line ->
                                    val lineIdx = startIdx + offset
                                    val isCurrent = lineIdx == activeIndex
                                    val isLastVisibleLine = offset == previewSlice.lastIndex && previewSlice.size >= 4
                                    val dist = kotlin.math.abs(lineIdx - activeIndex)
                                    val blurDp = if (settings.lyricsBlurEnabled && activeIndex >= 0 && !isCurrent) {
                                        if (dist == 1) 1.dp else 1.8.dp
                                    } else {
                                        0.dp
                                    }
                                    val endReserve = if (isLastVisibleLine) 108.dp else 0.dp
                                    if (isCurrent) {
                                        val nextTimeMs = synced.getOrNull(lineIdx + 1)?.timeMs ?: (line.timeMs + 3_500L)
                                        ActiveWordAnimatedLyricLine(
                                            text = line.text,
                                            lineStartMs = line.timeMs,
                                            lineEndMs = nextTimeMs,
                                            anchorPosMs = effectivePosMs,
                                            isPlaying = isPlaying,
                                            playbackSpeed = settings.playbackSpeed,
                                            style = settings.lyricsWordAnimation,
                                            fontSizeSp = 23,
                                            lineHeightSp = 29,
                                            maxLines = 2,
                                            textAlign = textAlign,
                                            dimAlpha = 0.42f,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(end = endReserve)
                                                .then(if (settings.lyricsTapToSeek) Modifier.clickable { onSeekToLine(line.timeMs) } else Modifier),
                                        )
                                    } else {
                                        Text(
                                            text = line.text,
                                            fontSize = 17.sp,
                                            lineHeight = 22.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = textAlign,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(end = endReserve)
                                                .then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
                                                .then(if (settings.lyricsTapToSeek) Modifier.clickable { onSeekToLine(line.timeMs) } else Modifier),
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            val plainLines = lyrics.plainLyrics.orEmpty().lines().filter { it.isNotBlank() }.take(5)
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                plainLines.forEachIndexed { idx, line ->
                                    val endReserve = if (idx == plainLines.lastIndex && plainLines.size >= 4) 108.dp else 0.dp
                                    Text(
                                        text = line,
                                        fontSize = 18.sp,
                                        lineHeight = 24.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = textAlign,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                        modifier = Modifier.fillMaxWidth().padding(end = endReserve),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Show pill aligned cleanly with the 5th line at bottom-right
            Surface(
                onClick = onShowFullScreen,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.BottomEnd),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                ) {
                    Icon(
                        Icons.Rounded.OpenInFull,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "Show",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun FullScreenLyricsOverlay(
    track: Track,
    playback: PlaybackSnapshot,
    lyrics: TrackLyrics?,
    settings: AppSettings,
    isLoading: Boolean,
    onClose: () -> Unit,
    onArtistClick: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
) {
    val listState = rememberLazyListState()
    val synced = if (settings.syncedLyrics) lyrics?.syncedLines.orEmpty() else emptyList()
    val effectivePosMs = (playback.positionMs + settings.lyricsOffsetMs).coerceAtLeast(0L)
    val activeIndex = remember(synced, effectivePosMs) {
        if (synced.isEmpty()) -1 else synced.indexOfLast { it.timeMs <= effectivePosMs }
    }
    LaunchedEffect(activeIndex, settings.lyricsAutoScroll) {
        if (settings.lyricsAutoScroll && activeIndex >= 0) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }

    val textAlign = when (settings.lyricsAlignment) {
        "CENTER" -> TextAlign.Center
        "END" -> TextAlign.End
        else -> TextAlign.Start
    }
    val activeSizeSp = settings.lyricsTextSizeSp.coerceIn(18, 36)
    val inactiveSizeSp = (activeSizeSp * 0.74f).toInt().coerceAtLeast(15)
    val lineGapDp = (14f * settings.lyricsLineSpacing).dp

    val durationMs = playback.durationMs.coerceAtLeast(1L)
    val progress = (playback.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.KeyboardArrowDown, "Close lyrics", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(26.dp))
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    track.artist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable(onClick = onArtistClick),
                )
            }
            Spacer(Modifier.size(48.dp))
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ExpressiveLoadingIndicator(size = 50.dp)
                    }
                }
                lyrics == null || lyrics.isEmpty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No lyrics found for this song", fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                lyrics.instrumental -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Instrumental track", fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                synced.isNotEmpty() -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(lineGapDp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        itemsIndexed(synced) { index, line ->
                            val isCurrent = index == activeIndex
                            val dist = if (activeIndex >= 0) kotlin.math.abs(index - activeIndex) else 0
                            val blurDp = if (settings.lyricsBlurEnabled && activeIndex >= 0 && !isCurrent) {
                                when (dist) {
                                    1 -> 1.2.dp
                                    2 -> 2.2.dp
                                    else -> 3.dp
                                }
                            } else {
                                0.dp
                            }
                            if (isCurrent) {
                                val nextTimeMs = synced.getOrNull(index + 1)?.timeMs ?: (line.timeMs + 3_500L)
                                ActiveWordAnimatedLyricLine(
                                    text = line.text,
                                    lineStartMs = line.timeMs,
                                    lineEndMs = nextTimeMs,
                                    anchorPosMs = effectivePosMs,
                                    isPlaying = playback.isPlaying,
                                    playbackSpeed = settings.playbackSpeed,
                                    style = settings.lyricsWordAnimation,
                                    fontSizeSp = activeSizeSp,
                                    lineHeightSp = (activeSizeSp * settings.lyricsLineSpacing).toInt(),
                                    maxLines = Int.MAX_VALUE,
                                    textAlign = textAlign,
                                    dimAlpha = 0.34f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (settings.lyricsTapToSeek) Modifier.clickable { onSeek(line.timeMs) } else Modifier),
                                )
                            } else {
                                Text(
                                    text = line.text,
                                    fontSize = inactiveSizeSp.sp,
                                    lineHeight = (inactiveSizeSp * settings.lyricsLineSpacing).sp,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = textAlign,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (blurDp > 0.dp) Modifier.blur(blurDp) else Modifier)
                                        .then(if (settings.lyricsTapToSeek) Modifier.clickable { onSeek(line.timeMs) } else Modifier),
                                )
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(contentPadding = PaddingValues(horizontal = 28.dp, vertical = 28.dp), modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                lyrics.plainLyrics.orEmpty(),
                                fontSize = inactiveSizeSp.sp,
                                lineHeight = (inactiveSizeSp * settings.lyricsLineSpacing).sp,
                                textAlign = textAlign,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }

        if (!settings.lyricsHideControlsFullscreen) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
                    ExpressiveSlider(
                        value = progress,
                        onSeekCommit = { frac -> if (playback.durationMs > 0L) onSeek((frac * playback.durationMs).toLong()) },
                        style = settings.seekBarStyle,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            formatTime(playback.positionMs),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            if (playback.durationMs > 0L) formatTime(playback.durationMs) else track.duration.ifBlank { "0:00" },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    PlayerTransportButtonsRow(
                        style = settings.playerButtonStyle,
                        isPlaying = playback.isPlaying,
                        isResolving = playback.isResolving,
                        compact = true,
                        onPrevious = onPrevious,
                        onPlayPause = onPlayPause,
                        onNext = onNext,
                    )
                }
            }
        }
    }
}

@Composable
internal fun ExpressiveSlider(
    value: Float,
    onSeekCommit: (Float) -> Unit,
    modifier: Modifier = Modifier,
    style: SeekBarStyle = SeekBarStyle.EXPRESSIVE,
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(value) }
    val displayValue = (if (isDragging) dragFraction else value).coerceIn(0f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .height(36.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset -> onSeekCommit((offset.x / size.width.toFloat()).coerceIn(0f, 1f)) }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        isDragging = true
                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        onSeekCommit(dragFraction)
                        isDragging = false
                    },
                    onDragCancel = { isDragging = false },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val totalW = maxWidth
        when (style) {
            SeekBarStyle.EXPRESSIVE -> {
                val handleW = 5.dp
                val gap = 6.dp
                val handleX = (totalW - handleW) * displayValue
                val activeW = (handleX - gap).coerceAtLeast(0.dp)
                val inactiveStart = handleX + handleW + gap
                val inactiveW = (totalW - inactiveStart).coerceAtLeast(0.dp)

                if (activeW > 0.dp) {
                    Box(
                        modifier = Modifier
                            .width(activeW)
                            .height(16.dp)
                            .clip(tileShape(tl = true, tr = false, br = false, bl = true, outer = 999.dp, inner = 4.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
                Box(
                    modifier = Modifier
                        .offset(x = handleX)
                        .width(handleW)
                        .height(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                if (inactiveW > 0.dp) {
                    Box(
                        modifier = Modifier
                            .offset(x = inactiveStart)
                            .width(inactiveW)
                            .height(16.dp)
                            .clip(tileShape(tl = false, tr = true, br = true, bl = false, outer = 999.dp, inner = 4.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    )
                }
            }

            SeekBarStyle.SLIM -> {
                val thumbSize by animateDpAsState(if (isDragging) 18.dp else 13.dp, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "slim_thumb")
                val trackH = 4.dp
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackH)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                )
                Box(
                    modifier = Modifier
                        .width(totalW * displayValue)
                        .height(trackH)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
                Box(
                    modifier = Modifier
                        .offset(x = ((totalW - thumbSize) * displayValue).coerceAtLeast(0.dp))
                        .size(thumbSize)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }

            SeekBarStyle.PILL -> {
                val trackH by animateDpAsState(if (isDragging) 14.dp else 9.dp, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "pill_track_h")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(trackH)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(displayValue.coerceAtLeast(0.02f))
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }

            SeekBarStyle.WAVE -> {
                val heights = remember {
                    listOf(
                        0.32f, 0.55f, 0.78f, 0.45f, 0.90f, 0.65f, 0.40f, 0.85f,
                        0.98f, 0.52f, 0.72f, 0.36f, 0.80f, 0.94f, 0.60f, 0.44f,
                        0.88f, 0.70f, 0.50f, 0.92f, 0.64f, 0.38f, 0.76f, 0.58f,
                        0.82f, 0.46f, 0.62f, 0.34f,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth().height(28.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    heights.forEachIndexed { idx, frac ->
                        val barPos = (idx + 0.5f) / heights.size.toFloat()
                        val isActive = barPos <= displayValue
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(frac)
                                .clip(CircleShape)
                                .background(
                                    if (isActive) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(title, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        if (action != null) {
            Text(
                action,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = if (onAction != null) Modifier.clickable(onClick = onAction) else Modifier,
            )
        }
    }
}

// 64dp Grouped Track Tile — clean 3-dots menu instead of inline download/heart
@Composable
internal fun ConnectedTrackTile(
    track: Track,
    shape: Shape,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    onArtistClick: (() -> Unit)? = null,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth().height(64.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(start = if (isHighlighted) 14.dp else 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(
                seed = track.artworkSeed,
                modifier = Modifier.size(48.dp),
                rounded = if (isHighlighted) 24.dp else 10.dp,
                artworkUrl = track.artworkUrl,
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(
                    track.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isHighlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    if (track.isExplicit) ExplicitBadge()
                    val subLine = listOfNotNull(
                        track.artist.takeIf { it.isNotBlank() },
                        track.subtitleMeta.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    Text(
                        subLine,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp,
                        color = if (isHighlighted) MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (isHighlighted) {
                Text(
                    "Playing",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(end = 4.dp),
                )
            } else if (track.duration.isNotBlank()) {
                Text(
                    track.duration,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 2.dp),
                )
            }
            IconButton(onClick = onMoreClick, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Track options",
                    tint = if (isHighlighted) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
internal fun EmptyState(message: String, icon: ImageVector) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 56.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun Artwork(
    seed: Long,
    modifier: Modifier,
    rounded: Dp = 12.dp,
    artworkUrl: String? = null,
    isArtist: Boolean = false,
    decodeSizePx: Int = 256,
) {
    val context = LocalContext.current
    val baseColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val glyphColor = MaterialTheme.colorScheme.outline

    val request = remember(artworkUrl, decodeSizePx) {
        if (artworkUrl.isNullOrBlank()) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(artworkUrl)
                .size(decodeSizePx)
                .crossfade(140)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(rounded))
            .background(baseColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isArtist) Icons.Rounded.Person else Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = glyphColor,
            modifier = Modifier.fillMaxSize(0.36f),
        )
        if (request != null) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}


private fun parseDurationToSeconds(duration: String): Int {
    val parts = duration.trim().split(":").mapNotNull { it.toIntOrNull() }
    return when (parts.size) {
        2 -> parts[0] * 60 + parts[1]
        3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
        else -> 0
    }
}

private fun trackPassesContentFilter(
    track: Track,
    settings: AppSettings,
    allowVideoTitle: Boolean = false,
): Boolean {
    if (settings.hideExplicit && track.isExplicit) return false

    if (settings.hideShortSongs) {
        val sec = parseDurationToSeconds(track.duration)
        if (sec in 1 until settings.minSongDurationSec) return false
    }

    val titleLower = track.title.lowercase()
    if (settings.hideVideoSongs && !allowVideoTitle) {
        if (track.isVideo || titleLower.contains("official video") || titleLower.contains("music video")) {
            return false
        }
    }

    if (settings.hideNonMusicVideos) {
        val nonMusicKeywords = listOf(
            "vlog",
            "trailer",
            "reaction",
            "behind the scenes",
            "interview",
            "unboxing",
            "documentary",
            "podcast",
        )
        if (nonMusicKeywords.any { titleLower.contains(it) }) return false
    }

    return true
}


@Composable
private fun OrbitsyncDriveModeOverlay(
    track: Track?,
    isSaved: Boolean,
    pinnedPlaylists: List<UserPlaylist>,
    quickAddPlaylistName: String?,
    onExit: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleSave: () -> Unit,
    onQuickAdd: () -> Unit,
    onPlayPinnedPlaylist: (UserPlaylist) -> Unit,
) {
    val playback by PlaybackConnection.snapshot.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top Drive Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                )
                Text(
                    "Orbitsync Drive Mode",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Surface(
                onClick = onExit,
                shape = CircleShape,
                color = Color(0xFF222222),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Close, "Exit Drive Mode", tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("Exit", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        // Center Now Playing Hero
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (track != null) {
                Artwork(
                    seed = track.artworkSeed,
                    modifier = Modifier.size(190.dp),
                    rounded = 28.dp,
                    artworkUrl = track.artworkUrl,
                    decodeSizePx = 512,
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        track.title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        track.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        fontSize = 17.sp,
                        color = Color(0xFFB5B5B5),
                    )
                }
            } else {
                Text(
                    "Ready to drive",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Text(
                    "Tap Play or pick a pinned playlist below",
                    fontSize = 15.sp,
                    color = Color(0xFFA0A0A0),
                )
            }

            // Oversized Distraction-Free Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onPrevious,
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF1F1F1F),
                    modifier = Modifier.weight(1f).height(84.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipPrevious, "Previous", tint = Color.White, modifier = Modifier.size(38.dp))
                    }
                }
                Surface(
                    onClick = onPlayPause,
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1.35f).height(92.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playback.isPlaying) "Pause" else "Play",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                }
                Surface(
                    onClick = onNext,
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFF1F1F1F),
                    modifier = Modifier.weight(1f).height(84.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, "Next", tint = Color.White, modifier = Modifier.size(38.dp))
                    }
                }
            }

            // Quick-Add + Favorite Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    onClick = onQuickAdd,
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1A1A1A),
                    border = BorderStroke(1.dp, Color(0xFF333333)),
                    modifier = Modifier.weight(1f).height(56.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.PlaylistAdd, null, tint = Color.White, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            quickAddPlaylistName ?: "Quick-Add",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
                Surface(
                    onClick = onToggleSave,
                    shape = RoundedCornerShape(20.dp),
                    color = if (isSaved) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color(0xFF1A1A1A),
                    border = BorderStroke(1.dp, if (isSaved) MaterialTheme.colorScheme.primary else Color(0xFF333333)),
                    modifier = Modifier.width(72.dp).height(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isSaved) MaterialTheme.colorScheme.primary else Color.White,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }

        // Bottom Pinned Driving Playlists Strip
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                if (pinnedPlaylists.isEmpty()) "No pinned driving playlists yet" else "Pinned driving playlists",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF9A9A9A),
            )
            if (pinnedPlaylists.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(pinnedPlaylists, key = { it.id }) { pl ->
                        Surface(
                            onClick = { onPlayPinnedPlaylist(pl) },
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0xFF1B1B1B),
                            border = BorderStroke(1.dp, Color(0xFF2E2E2E)),
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(
                                    pl.name,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    "${pl.tracks.size} songs",
                                    fontSize = 11.sp,
                                    color = Color(0xFF9A9A9A),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
internal fun PlayerTransportButtonsRow(
    style: PlayerButtonStyle,
    isPlaying: Boolean,
    isResolving: Boolean,
    compact: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
) {
    val rowHeight = if (compact) 68.dp else 80.dp
    val sideWidth = if (compact) 66.dp else 78.dp
    val iconSize = if (compact) 32.dp else 38.dp
    val centerIconSize = if (compact) 38.dp else 44.dp

    // Material 3 Expressive spring corner morphing for Play/Pause state
    val expressivePlayRadius by animateDpAsState(
        targetValue = if (isPlaying) (if (compact) 20.dp else 24.dp) else (rowHeight / 2),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "m3_expressive_play_radius",
    )
    val circlePlaySize = if (compact) 72.dp else 84.dp
    val circleSideSize = if (compact) 54.dp else 64.dp
    val morphCircleRadius by animateDpAsState(
        targetValue = if (isPlaying) (if (compact) 22.dp else 26.dp) else (circlePlaySize / 2),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "m3_circle_play_radius",
    )

    when (style) {
        PlayerButtonStyle.EXPRESSIVE -> {
            // Bold, maximized borderless transport controls with tactile spring press-bounce
            val prevInteraction = remember { MutableInteractionSource() }
            val playInteraction = remember { MutableInteractionSource() }
            val nextInteraction = remember { MutableInteractionSource() }
            val prevPressed by prevInteraction.collectIsPressedAsState()
            val playPressed by playInteraction.collectIsPressedAsState()
            val nextPressed by nextInteraction.collectIsPressedAsState()
            val prevScale by animateFloatAsState(if (prevPressed) 0.84f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "prev_scale")
            val playScale by animateFloatAsState(if (playPressed) 0.84f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "play_scale")
            val nextScale by animateFloatAsState(if (nextPressed) 0.84f else 1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "next_scale")

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    interactionSource = prevInteraction,
                    modifier = Modifier
                        .size(if (compact) 58.dp else 68.dp)
                        .graphicsLayer { scaleX = prevScale; scaleY = prevScale },
                ) {
                    Icon(
                        Icons.Rounded.FastRewind,
                        contentDescription = "Previous",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(if (compact) 44.dp else 50.dp),
                    )
                }

                IconButton(
                    onClick = onPlayPause,
                    interactionSource = playInteraction,
                    modifier = Modifier
                        .size(if (compact) 74.dp else 84.dp)
                        .graphicsLayer { scaleX = playScale; scaleY = playScale },
                ) {
                    if (isResolving) {
                        ExpressiveLoadingIndicator(
                            size = if (compact) 36.dp else 42.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                            showContainer = false,
                        )
                    } else {
                        AnimatedContent(
                            targetState = isPlaying,
                            transitionSpec = {
                                (scaleIn(tween(150), initialScale = 0.72f) + fadeIn(tween(150))) togetherWith
                                    (scaleOut(tween(120), targetScale = 0.72f) + fadeOut(tween(120)))
                            },
                            label = "studio_play_pause_morph",
                        ) { playing ->
                            Icon(
                                if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(if (compact) 58.dp else 66.dp),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNext,
                    interactionSource = nextInteraction,
                    modifier = Modifier
                        .size(if (compact) 58.dp else 68.dp)
                        .graphicsLayer { scaleX = nextScale; scaleY = nextScale },
                ) {
                    Icon(
                        Icons.Rounded.FastForward,
                        contentDescription = "Next",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(if (compact) 44.dp else 50.dp),
                    )
                }
            }
        }

        PlayerButtonStyle.CLASSIC -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 16.dp else 22.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalIconButton(
                    onClick = onPrevious,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.size(circleSideSize),
                ) {
                    Icon(Icons.Rounded.SkipPrevious, "Previous", modifier = Modifier.size(iconSize))
                }

                FilledIconButton(
                    onClick = onPlayPause,
                    shape = RoundedCornerShape(morphCircleRadius),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.size(circlePlaySize),
                ) {
                    if (isResolving) {
                        ExpressiveLoadingIndicator(size = if (compact) 24.dp else 28.dp, color = MaterialTheme.colorScheme.onPrimary, showContainer = false)
                    } else {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(centerIconSize),
                        )
                    }
                }

                FilledTonalIconButton(
                    onClick = onNext,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    modifier = Modifier.size(circleSideSize),
                ) {
                    Icon(Icons.Rounded.SkipNext, "Next", modifier = Modifier.size(iconSize))
                }
            }
        }

        PlayerButtonStyle.MINIMAL -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 16.dp else 24.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(circleSideSize)) {
                    Icon(Icons.Rounded.SkipPrevious, "Previous", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(if (compact) 30.dp else 34.dp))
                }

                FilledIconButton(
                    onClick = onPlayPause,
                    shape = RoundedCornerShape(morphCircleRadius),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.size(circlePlaySize),
                ) {
                    if (isResolving) {
                        ExpressiveLoadingIndicator(size = if (compact) 24.dp else 28.dp, color = MaterialTheme.colorScheme.onPrimary, showContainer = false)
                    } else {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(centerIconSize),
                        )
                    }
                }

                IconButton(onClick = onNext, modifier = Modifier.size(circleSideSize)) {
                    Icon(Icons.Rounded.SkipNext, "Next", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(if (compact) 30.dp else 34.dp))
                }
            }
        }

        PlayerButtonStyle.SQUIRCLE -> {
            val sideRadius = if (compact) 16.dp else 20.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedIconButton(
                    onClick = onPrevious,
                    shape = RoundedCornerShape(sideRadius),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.weight(1f).height(rowHeight),
                ) {
                    Icon(Icons.Rounded.SkipPrevious, "Previous", modifier = Modifier.size(iconSize))
                }

                FilledIconButton(
                    onClick = onPlayPause,
                    shape = RoundedCornerShape(expressivePlayRadius),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.weight(1.25f).height(rowHeight),
                ) {
                    if (isResolving) {
                        ExpressiveLoadingIndicator(size = if (compact) 24.dp else 28.dp, color = MaterialTheme.colorScheme.onPrimary, showContainer = false)
                    } else {
                        Icon(
                            if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(centerIconSize),
                        )
                    }
                }

                OutlinedIconButton(
                    onClick = onNext,
                    shape = RoundedCornerShape(sideRadius),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    modifier = Modifier.weight(1f).height(rowHeight),
                ) {
                    Icon(Icons.Rounded.SkipNext, "Next", modifier = Modifier.size(iconSize))
                }
            }
        }
    }
}


@Composable
private fun ActiveWordAnimatedLyricLine(
    text: String,
    lineStartMs: Long,
    lineEndMs: Long,
    anchorPosMs: Long,
    isPlaying: Boolean,
    playbackSpeed: Float,
    style: String,
    fontSizeSp: Int,
    lineHeightSp: Int,
    maxLines: Int,
    textAlign: TextAlign,
    dimAlpha: Float,
    modifier: Modifier = Modifier,
) {
    val spanMs = (lineEndMs - lineStartMs).coerceIn(800L, 10_000L).toFloat()
    var livePosMs by remember(lineStartMs) { mutableStateOf(anchorPosMs) }

    LaunchedEffect(anchorPosMs, isPlaying, style, lineStartMs) {
        livePosMs = anchorPosMs
        if (isPlaying && style != "OFF") {
            val anchorWallMs = android.os.SystemClock.elapsedRealtime()
            while (true) {
                delay(50L)
                val delta = ((android.os.SystemClock.elapsedRealtime() - anchorWallMs) * playbackSpeed).toLong()
                val next = anchorPosMs + delta
                livePosMs = next
                if (next >= lineEndMs) break
            }
        }
    }

    val progress = ((livePosMs - lineStartMs).toFloat() / spanMs).coerceIn(0f, 1f)
    val animatedText = buildWordAnimatedLyric(
        text = text,
        progress = progress,
        style = style,
        activeColor = MaterialTheme.colorScheme.onSurface,
        accentColor = MaterialTheme.colorScheme.primary,
        dimColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = dimAlpha),
    )

    Text(
        text = animatedText,
        fontSize = fontSizeSp.sp,
        lineHeight = lineHeightSp.sp,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = modifier,
    )
}
