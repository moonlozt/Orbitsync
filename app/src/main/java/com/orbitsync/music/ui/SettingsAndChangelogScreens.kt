package com.orbitsync.music.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatLineSpacing
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.RoundedCorner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StayCurrentPortrait
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.ViewCompact
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.Coil
import com.orbitsync.music.R
import com.orbitsync.music.data.GitHubReleaseInfo
import com.orbitsync.music.data.GitHubUpdateChecker
import com.orbitsync.music.data.UpdateCheckResult
import com.orbitsync.music.data.AppCacheRepository
import com.orbitsync.music.data.AppSettings
import com.orbitsync.music.data.DownloadState
import com.orbitsync.music.data.NewPipeClient
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.StreamQuality
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

internal enum class SettingsPage(
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector,
    val keywords: List<String>,
) {
    APPEARANCE(
        title = "Appearance",
        subtitle = "Theme, Material You, palette, player style, density",
        category = "Interface",
        icon = Icons.Rounded.Palette,
        keywords = listOf("theme", "dark", "light", "system", "appearance", "interface", "monochrome", "colors", "material you", "palette", "pallete", "accent", "density", "swipe", "player", "start page"),
    ),
    CONTENT(
        title = "Content",
        subtitle = "Country, language, smart filters, Home shelves",
        category = "Interface",
        icon = Icons.Rounded.Public,
        keywords = listOf("content", "region", "country", "language", "explicit", "filter", "video", "podcast", "short", "duration", "home", "discovery", "interface"),
    ),
    PLAYER_AUDIO(
        title = "Player and audio",
        subtitle = "Quality, speed, skip silence, loudness boost, seek",
        category = "Playback",
        icon = Icons.Rounded.GraphicEq,
        keywords = listOf("player", "audio", "quality", "bitrate", "gapless", "sponsorblock", "skip", "silence", "speed", "varispeed", "normalization", "loudness", "seek", "screen", "playback", "stream"),
    ),
    LYRICS(
        title = "Lyrics",
        subtitle = "Sync offset, live preview, text size, blur, alignment",
        category = "Playback",
        icon = Icons.Rounded.Lyrics,
        keywords = listOf("lyrics", "lrclib", "synced", "lrc", "offset", "delay", "blur", "alignment", "size", "spacing", "scroll", "seek", "playback"),
    ),
    PRIVACY(
        title = "Privacy",
        subtitle = "Incognito mode, screenshot lock, search & history controls",
        category = "Privacy & security",
        icon = Icons.Rounded.Lock,
        keywords = listOf("privacy", "security", "history", "clear", "recent", "search", "statistics", "reset", "pause", "incognito", "screenshot", "secure", "telemetry"),
    ),
    STORAGE(
        title = "Storage",
        subtitle = "Offline downloads, Wi-Fi only, cache management",
        category = "Storage & data",
        icon = Icons.Rounded.Storage,
        keywords = listOf("storage", "data", "downloads", "offline", "wifi", "cache", "clear", "disk"),
    ),
    BACKUP_IMPORT(
        title = "Backup & import",
        subtitle = "Snapshots, merge restore, YouTube & M3U/CSV playlist import",
        category = "Storage & data",
        icon = Icons.Rounded.Backup,
        keywords = listOf("backup", "import", "export", "restore", "merge", "json", "m3u", "csv", "youtube", "playlists", "storage", "data"),
    ),
    ANDROID_AUTO(
        title = "Android Auto",
        subtitle = "Drive Mode cockpit, quick-add, pinned playlists (up to 6)",
        category = "Developer & about",
        icon = Icons.Rounded.DirectionsCar,
        keywords = listOf("android auto", "car", "drive", "cockpit", "quick add", "pinned", "playlists", "bluetooth", "mediasession"),
    ),
    ABOUT(
        title = "Orbitsync",
        subtitle = "App info, creator, and license",
        category = "Developer & about",
        icon = Icons.Rounded.Info,
        keywords = listOf("about", "orbitsync", "version", "credits", "developer", "open source", "moonlozt"),
    ),
}

private val LocalSettingsScrollTarget = compositionLocalOf<String?> { null }
private val LocalSettingsScrollTargetConsumed = compositionLocalOf<() -> Unit> { {} }

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Modifier.settingsScrollAnchor(
    anchorLabel: String,
    shape: Shape = RoundedCornerShape(18.dp),
): Modifier {
    val activeTarget = LocalSettingsScrollTarget.current
    val onConsumed = LocalSettingsScrollTargetConsumed.current
    val requester = remember { BringIntoViewRequester() }
    val matched = remember(activeTarget, anchorLabel) {
        val target = activeTarget?.trim()?.lowercase().orEmpty()
        val label = anchorLabel.trim().lowercase()
        target.isNotEmpty() && (label == target || label.contains(target) || target.contains(label))
    }
    LaunchedEffect(matched) {
        if (matched) {
            delay(140)
            requester.bringIntoView()
            delay(1500)
            onConsumed()
        }
    }
    return this
        .bringIntoViewRequester(requester)
        .then(
            if (matched) {
                Modifier.border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                    shape = shape,
                )
            } else {
                Modifier
            },
        )
}

private data class ChangelogRelease(
    val version: String,
    val releaseDate: String,
    val size: String,
    val welcome: String? = null,
    val newFeatures: List<String> = emptyList(),
    val optimize: List<String> = emptyList(),
    val fixes: List<String> = emptyList(),
)

private val orbitsyncChangelog = listOf(
    ChangelogRelease(
        version = "v1.0.0",
        releaseDate = "December 22, 2026",
        size = "28.3 MB",
        welcome = "Welcome to Orbitsync! Thank you for joining our first release. Built for clean listening, offline freedom, and real time shared rooms with zero ads or trackers.",
        newFeatures = listOf(
            "Unified single-page Library with Favorites, Downloads, Followed, Most Played, Daily Stats, and custom-cover Playlists.",
            "Full-bleed Now Playing player with swipe gestures, tap-cover inline lyrics, and customizable music length bar styles.",
            "Listen Together live rooms with host-controlled playback and automatic reconnect.",
            "Instant Search with live prefix suggestions, quick-insert arrows, and instant Quick matches.",
            "Optional YouTube Music account sync for personalized Home shelves, playlists, likes, and followed artists.",
            "Deep Settings search and built-in GitHub Releases update notifications.",
        ),
        optimize = listOf(
            "Zero-lag word-by-word synced lyrics engine with tap-to-seek and fullscreen focus mode.",
            "Smooth gesture animations and responsive two-pane layouts for tablets and landscape mode.",
            "Fast in-memory caching for Home, Search, Artist Profiles, and Albums.",
        ),
        fixes = listOf(
            "Stabilized full-length audio streaming and background lockscreen playback.",
            "Preserved active search queries while recording recent searches only on submit.",
            "Fixed Back navigation across Player, Artist, Album, Lyrics, and Statistics screens.",
        ),
    ),
)

@Composable
internal fun UpdateAvailableDialog(
    release: GitHubReleaseInfo,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
) {
    val scrollState = rememberScrollState()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "New update available",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(scrollState),
            ) {
                Text(
                    text = "Version ${release.tagName} available",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (release.formattedDate.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Release: ${release.formattedDate}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (release.body.isNotBlank()) {
                    Spacer(Modifier.height(14.dp))
                    release.body.lines().forEach { rawLine ->
                        val line = rawLine.trim()
                        when {
                            line.isEmpty() -> Spacer(Modifier.height(6.dp))
                            line.startsWith("#") -> {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = line.trimStart('#', ' '),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            line.startsWith("- ") || line.startsWith("* ") -> {
                                val cleanBullet = line.drop(2).replace("**", "")
                                Row(
                                    modifier = Modifier.padding(bottom = 5.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = "• ",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = cleanBullet,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            else -> {
                                Text(
                                    text = line.replace("**", ""),
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontWeight = FontWeight.SemiBold)
            }
        },
        confirmButton = {
            TextButton(onClick = onDownload) {
                Text("Download", fontWeight = FontWeight.Bold)
            }
        },
    )
}

@Composable
internal fun UpdatesScreen(
    onBack: () -> Unit,
    onOpenChangelog: () -> Unit,
    onUpdateFound: (GitHubReleaseInfo) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val installedVersion = remember { GitHubUpdateChecker.installedVersionName(context) }
    var checking by remember { mutableStateOf(false) }
    var statusBadge by remember { mutableStateOf<String?>(null) }
    var latestRelease by remember { mutableStateOf<GitHubReleaseInfo?>(null) }

    fun openRepository(url: String = GitHubUpdateChecker.REPO_URL) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    fun runCheck(fromTap: Boolean) {
        if (checking) return
        // If an update is already available and user taps Check for updates, go directly to Orbitsync repository
        val existingUpdate = latestRelease
        if (fromTap && existingUpdate != null) {
            openRepository(existingUpdate.htmlUrl.ifBlank { GitHubUpdateChecker.REPO_URL })
            return
        }
        checking = true
        scope.launch {
            when (val result = GitHubUpdateChecker.checkLatestRelease(context)) {
                is UpdateCheckResult.UpdateAvailable -> {
                    latestRelease = result.release
                    statusBadge = "Update ${result.release.tagName}"
                    if (fromTap) {
                        openRepository(result.release.htmlUrl.ifBlank { GitHubUpdateChecker.REPO_URL })
                    } else {
                        onUpdateFound(result.release)
                    }
                }
                is UpdateCheckResult.UpToDate -> {
                    latestRelease = null
                    statusBadge = "Up to date"
                    if (fromTap) {
                        Toast.makeText(context.applicationContext, "You are on the latest version", Toast.LENGTH_SHORT).show()
                    }
                }
                is UpdateCheckResult.NoReleasesYet -> {
                    latestRelease = null
                    statusBadge = "Up to date"
                    if (fromTap) {
                        Toast.makeText(context.applicationContext, "You are on the latest version", Toast.LENGTH_SHORT).show()
                    }
                }
                is UpdateCheckResult.Error -> {
                    statusBadge = null
                    if (fromTap) {
                        Toast.makeText(context.applicationContext, "Could not reach GitHub", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            checking = false
        }
    }

    LaunchedEffect(Unit) {
        runCheck(fromTap = false)
    }

    val versionSubtitle = when {
        checking -> "Orbitsync v$installedVersion · Checking…"
        latestRelease != null -> "Orbitsync v$installedVersion · Tap to open GitHub"
        else -> "Orbitsync v$installedVersion"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        ExpressiveTopAppBar(title = "Updates", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            item {
                SettingsItemTile(
                    shape = listTileShape(0, 2),
                    icon = Icons.Rounded.SystemUpdate,
                    title = "Check for updates",
                    subtitle = versionSubtitle,
                    onClick = { runCheck(fromTap = true) },
                    trailing = {
                        if (checking) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        } else if (statusBadge != null) {
                            Text(
                                text = statusBadge!!,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                )
            }
            item {
                SettingsItemTile(
                    shape = listTileShape(1, 2),
                    icon = Icons.Rounded.NewReleases,
                    title = "View changelog",
                    subtitle = "See release notes by version",
                    onClick = onOpenChangelog,
                    trailing = {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                )
            }
        }
    }
}

@Composable
internal fun ChangelogScreen(
    onBack: () -> Unit,
) {
    var expandedVersion by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        ExpressiveTopAppBar(title = "Changelog", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(orbitsyncChangelog) { _, release ->
                val isExpanded = expandedVersion == release.version
                val chevronRotation by animateFloatAsState(
                    targetValue = if (isExpanded) 180f else 0f,
                    animationSpec = tween(220),
                    label = "changelog_chevron",
                )

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            expandedVersion = if (isExpanded) null else release.version
                        },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)) {
                        // Minimal Collapsed Header (no icon, no Summary pill)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = release.version,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "${release.releaseDate} · ${release.size}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = if (isExpanded) "Collapse" else "Expand",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .rotate(chevronRotation),
                            )
                        }

                        // Expandable Details
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                            exit = shrinkVertically(tween(200)) + fadeOut(tween(140)),
                        ) {
                            Column(modifier = Modifier.padding(top = 14.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                Spacer(Modifier.height(14.dp))

                                // Welcome message (shown on v1.0.0 or any milestone release)
                                if (!release.welcome.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text(
                                            text = release.welcome,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.padding(14.dp),
                                        )
                                    }
                                    Spacer(Modifier.height(14.dp))
                                }

                                // Release Date & Size metadata row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                            Text(
                                                "Release date",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                release.releaseDate,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.weight(0.65f),
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                            Text(
                                                "Size",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                release.size,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }

                                if (release.newFeatures.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    ChangelogSectionBlock(title = "New", items = release.newFeatures)
                                }
                                if (release.optimize.isNotEmpty()) {
                                    Spacer(Modifier.height(14.dp))
                                    ChangelogSectionBlock(title = "Optimize", items = release.optimize)
                                }
                                if (release.fixes.isNotEmpty()) {
                                    Spacer(Modifier.height(14.dp))
                                    ChangelogSectionBlock(title = "Fixes", items = release.fixes)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangelogSectionBlock(
    title: String,
    items: List<String>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        items.forEach { bullet ->
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(5.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                )
                Text(
                    text = bullet,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OrbitsyncSettingsScreen(
    settings: AppSettings,
    downloadState: DownloadState,
    cacheRepo: AppCacheRepository,
    userPlaylists: List<UserPlaylist>,
    activePage: SettingsPage?,
    onActivePageChange: (SettingsPage?) -> Unit,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentPresetChange: (AccentPreset) -> Unit,
    onPlayerBackdropChange: (PlayerBackdropStyle) -> Unit,
    onArtworkCornerChange: (ArtworkCornerStyle) -> Unit,
    onPlayerButtonStyleChange: (PlayerButtonStyle) -> Unit,
    onShowShuffleRepeatChange: (Boolean) -> Unit,
    onSeekBarStyleChange: (SeekBarStyle) -> Unit,
    onPlayerControlsLayoutChange: (PlayerControlsLayout) -> Unit,
    onAppFontStyleChange: (AppFontStyle) -> Unit,
    onImportCustomFont: (String, String) -> Unit = { _, _ -> },
    onSwipeSensitivityChange: (Int) -> Unit,
    onDisplayDensityChange: (DisplayDensityPreset) -> Unit,
    onStartTabChange: (StartDestination) -> Unit,
    onQualityChange: (StreamQuality) -> Unit,
    onGaplessChange: (Boolean) -> Unit,
    onSkipSilenceChange: (Boolean) -> Unit,
    onSkipOnErrorChange: (Boolean) -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit,
    onVarispeedChange: (Boolean) -> Unit,
    onAudioNormalizationChange: (Boolean) -> Unit,
    onNormalizationGainChange: (Int) -> Unit,
    onSeekStepChange: (Int) -> Unit,
    onStopOnTaskClearChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (String) -> Unit,
    onSponsorBlockChange: (Boolean) -> Unit,
    onSyncedLyricsChange: (Boolean) -> Unit,
    onLyricsAutoScrollChange: (Boolean) -> Unit,
    onLyricsTapToSeekChange: (Boolean) -> Unit,
    onLyricsShowActiveInPlayerChange: (Boolean) -> Unit,
    onLyricsTapArtworkChange: (Boolean) -> Unit,
    onLyricsHideControlsFullscreenChange: (Boolean) -> Unit,
    onLyricsOffsetChange: (Int) -> Unit,
    onLyricsTextSizeChange: (Int) -> Unit,
    onLyricsLineSpacingChange: (Float) -> Unit,
    onLyricsBlurChange: (Boolean) -> Unit,
    onLyricsGlowChange: (Boolean) -> Unit,
    onLyricsAlignmentChange: (String) -> Unit,
    onLyricsWordAnimationChange: (String) -> Unit,
    onPauseHistoryChange: (Boolean) -> Unit,
    onPauseSearchHistoryChange: (Boolean) -> Unit,
    onHideRecentSearchesChange: (Boolean) -> Unit,
    onBlockScreenshotsChange: (Boolean) -> Unit,
    onHistoryMinDurationChange: (Int) -> Unit,
    onContentCountryChange: (String) -> Unit,
    onContentLanguageChange: (String) -> Unit,
    onHideExplicitChange: (Boolean) -> Unit,
    onHideVideoSongsChange: (Boolean) -> Unit,
    onHideNonMusicChange: (Boolean) -> Unit,
    onHidePodcastsChange: (Boolean) -> Unit,
    onHideShortSongsChange: (Boolean) -> Unit,
    onMinSongDurationChange: (Int) -> Unit,
    onShowHomeRecentChange: (Boolean) -> Unit,
    onShowHomeMusicVideosChange: (Boolean) -> Unit,
    onRefreshFeed: () -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onMaxAudioCacheChange: (Int) -> Unit,
    onMaxImageCacheChange: (Int) -> Unit,
    onClearDownloads: () -> Unit,
    onClearHistory: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onResetStatistics: () -> Unit,
    onClearCache: () -> Unit,
    onBackupImported: () -> Unit,
    onPlaylistImported: (UserPlaylist) -> Unit,
    onAutoQuickAddPlaylistChange: (String) -> Unit,
    onAutoPinnedPlaylistsChange: (List<String>) -> Unit,
    onAutoShuffleStartChange: (Boolean) -> Unit,
    onAutoOfflinePriorityChange: (Boolean) -> Unit,
    onLaunchDriveMode: () -> Unit,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var searchQuery by remember { mutableStateOf("") }
    var pendingScrollTarget by remember { mutableStateOf<String?>(null) }
    var showClearDownloadsDialog by remember { mutableStateOf(false) }
    var showResetStatsDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(cacheRepo.exportBackupJson().toByteArray(Charsets.UTF_8))
                }
            }.isSuccess
            Toast.makeText(
                context.applicationContext,
                if (ok) "Backup exported successfully" else "Failed to export backup",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val res = runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                cacheRepo.importBackupJson(text).getOrThrow()
            }
            if (res.isSuccess) {
                onBackupImported()
                Toast.makeText(context.applicationContext, "Backup restored successfully", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context.applicationContext, "Invalid backup file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val mergeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val res = runCatching {
                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                cacheRepo.mergeBackupJson(text).getOrThrow()
            }
            if (res.isSuccess) {
                onBackupImported()
                Toast.makeText(context.applicationContext, "Backup merged into your library", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context.applicationContext, "Invalid backup file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (showClearDownloadsDialog) {
        AlertDialog(
            onDismissRequest = { showClearDownloadsDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Clear all downloads?", fontWeight = FontWeight.Bold) },
            text = { Text("Removes ${downloadState.downloadedIds.size} offline songs (${downloadState.totalBytes / 1_048_576L} MB).") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDownloadsDialog = false
                        onClearDownloads()
                    },
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDownloadsDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showResetStatsDialog) {
        AlertDialog(
            onDismissRequest = { showResetStatsDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Reset listening statistics?", fontWeight = FontWeight.Bold) },
            text = { Text("This clears all recorded play counts, listening durations, and activity graph data.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetStatsDialog = false
                        onResetStatistics()
                        Toast.makeText(context.applicationContext, "Statistics reset", Toast.LENGTH_SHORT).show()
                    },
                ) {
                    Text("Reset", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetStatsDialog = false }) { Text("Cancel") }
            },
        )
    }

    val currentSubPage = activePage
    if (currentSubPage != null) {
        val subPageScroll = rememberScrollState()
        CompositionLocalProvider(
            LocalSettingsScrollTarget provides pendingScrollTarget,
            LocalSettingsScrollTargetConsumed provides { pendingScrollTarget = null },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding(),
            ) {
                ExpressiveTopAppBar(
                    title = currentSubPage.title,
                    onBack = {
                        pendingScrollTarget = null
                        onActivePageChange(null)
                    },
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(subPageScroll)
                        .padding(top = 6.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (currentSubPage) {
                        SettingsPage.APPEARANCE -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncAppearanceStudio(
                                    settings = settings,
                                    onThemeChange = onThemeChange,
                                    onDynamicColorChange = onDynamicColorChange,
                                    onAccentPresetChange = onAccentPresetChange,
                                    onPlayerBackdropChange = onPlayerBackdropChange,
                                    onArtworkCornerChange = onArtworkCornerChange,
                                    onPlayerButtonStyleChange = onPlayerButtonStyleChange,
                                    onShowShuffleRepeatChange = onShowShuffleRepeatChange,
                                    onSeekBarStyleChange = onSeekBarStyleChange,
                                    onPlayerControlsLayoutChange = onPlayerControlsLayoutChange,
                                    onAppFontStyleChange = onAppFontStyleChange,
                                    onImportCustomFont = onImportCustomFont,
                                    onSwipeSensitivityChange = onSwipeSensitivityChange,
                                    onDisplayDensityChange = onDisplayDensityChange,
                                    onStartTabChange = onStartTabChange,
                                )
                            }
                        }

                        SettingsPage.CONTENT -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncContentStudio(
                                    settings = settings,
                                    onContentCountryChange = onContentCountryChange,
                                    onContentLanguageChange = onContentLanguageChange,
                                    onHideExplicitChange = onHideExplicitChange,
                                    onHideVideoSongsChange = onHideVideoSongsChange,
                                    onHideNonMusicChange = onHideNonMusicChange,
                                    onHidePodcastsChange = onHidePodcastsChange,
                                    onHideShortSongsChange = onHideShortSongsChange,
                                    onMinSongDurationChange = onMinSongDurationChange,
                                    onShowHomeRecentChange = onShowHomeRecentChange,
                                    onShowHomeMusicVideosChange = onShowHomeMusicVideosChange,
                                    onRefreshFeed = onRefreshFeed,
                                )
                            }
                        }

                        SettingsPage.PLAYER_AUDIO -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncAudioStudio(
                                    settings = settings,
                                    onQualityChange = onQualityChange,
                                    onGaplessChange = onGaplessChange,
                                    onSkipSilenceChange = onSkipSilenceChange,
                                    onSkipOnErrorChange = onSkipOnErrorChange,
                                    onPlaybackSpeedChange = onPlaybackSpeedChange,
                                    onVarispeedChange = onVarispeedChange,
                                    onAudioNormalizationChange = onAudioNormalizationChange,
                                    onNormalizationGainChange = onNormalizationGainChange,
                                    onSeekStepChange = onSeekStepChange,
                                    onStopOnTaskClearChange = onStopOnTaskClearChange,
                                    onKeepScreenOnChange = onKeepScreenOnChange,
                                    onSponsorBlockChange = onSponsorBlockChange,
                                )
                            }
                        }

                        SettingsPage.LYRICS -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncLyricsStudio(
                                    settings = settings,
                                    onSyncedLyricsChange = onSyncedLyricsChange,
                                    onLyricsAutoScrollChange = onLyricsAutoScrollChange,
                                    onLyricsTapToSeekChange = onLyricsTapToSeekChange,
                                    onLyricsShowActiveInPlayerChange = onLyricsShowActiveInPlayerChange,
                                    onLyricsTapArtworkChange = onLyricsTapArtworkChange,
                                    onLyricsHideControlsFullscreenChange = onLyricsHideControlsFullscreenChange,
                                    onLyricsOffsetChange = onLyricsOffsetChange,
                                    onLyricsTextSizeChange = onLyricsTextSizeChange,
                                    onLyricsLineSpacingChange = onLyricsLineSpacingChange,
                                    onLyricsBlurChange = onLyricsBlurChange,
                                    onLyricsGlowChange = onLyricsGlowChange,
                                    onLyricsAlignmentChange = onLyricsAlignmentChange,
                                    onLyricsWordAnimationChange = onLyricsWordAnimationChange,
                                )
                            }
                        }

                        SettingsPage.PRIVACY -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncPrivacyVault(
                                    settings = settings,
                                    cacheRepo = cacheRepo,
                                    onPauseHistoryChange = onPauseHistoryChange,
                                    onPauseSearchHistoryChange = onPauseSearchHistoryChange,
                                    onHideRecentSearchesChange = onHideRecentSearchesChange,
                                    onBlockScreenshotsChange = onBlockScreenshotsChange,
                                    onHistoryMinDurationChange = onHistoryMinDurationChange,
                                    onClearHistory = onClearHistory,
                                    onClearRecentSearches = onClearRecentSearches,
                                    onRequestResetStats = { showResetStatsDialog = true },
                                )
                            }
                        }

                        SettingsPage.STORAGE -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncStorageDashboard(
                                    settings = settings,
                                    downloadState = downloadState,
                                    cacheRepo = cacheRepo,
                                    onWifiOnlyChange = onWifiOnlyChange,
                                    onMaxAudioCacheChange = onMaxAudioCacheChange,
                                    onMaxImageCacheChange = onMaxImageCacheChange,
                                    onRequestClearDownloads = { showClearDownloadsDialog = true },
                                    onClearMetadataCache = {
                                        onClearCache()
                                        Toast.makeText(context.applicationContext, "Metadata cache cleared", Toast.LENGTH_SHORT).show()
                                    },
                                )
                            }
                        }

                        SettingsPage.BACKUP_IMPORT -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncBackupHub(
                                    cacheRepo = cacheRepo,
                                    onExportBackup = {
                                        val stamp = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(java.util.Date())
                                        exportLauncher.launch("orbitsync_backup_$stamp.json")
                                    },
                                    onRestoreBackup = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onMergeBackup = { mergeLauncher.launch(arrayOf("application/json", "*/*")) },
                                    onPlaylistImported = onPlaylistImported,
                                )
                            }
                        }

                        SettingsPage.ANDROID_AUTO -> {
                            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                OrbitsyncAndroidAutoStudio(
                                    settings = settings,
                                    userPlaylists = userPlaylists,
                                    onAutoQuickAddPlaylistChange = onAutoQuickAddPlaylistChange,
                                    onAutoPinnedPlaylistsChange = onAutoPinnedPlaylistsChange,
                                    onAutoShuffleStartChange = onAutoShuffleStartChange,
                                    onAutoOfflinePriorityChange = onAutoOfflinePriorityChange,
                                    onLaunchDriveMode = onLaunchDriveMode,
                                )
                            }
                        }

                        SettingsPage.ABOUT -> {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                val primaryAbi = remember {
                                    Build.SUPPORTED_ABIS.firstOrNull()?.uppercase() ?: "ARM64-V8A"
                                }

                                // 1. Clean Identity Card
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(modifier = Modifier.padding(20.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color.Black,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                                                modifier = Modifier.size(60.dp),
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.orbitsync_logo),
                                                    contentDescription = "Orbitsync",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .clip(CircleShape),
                                                )
                                            }
                                            Spacer(Modifier.width(14.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "Orbitsync",
                                                    fontSize = 22.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    "Listen to the sound of the wave.",
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(14.dp))

                                        Text(
                                            "A minimal, open source Android music player. No ads, no trackers, just music.",
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )

                                        Spacer(Modifier.height(14.dp))

                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            listOf("v1.0.0", primaryAbi, "Android 8+").forEachIndexed { idx, tag ->
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (idx == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                                ) {
                                                    Text(
                                                        text = tag,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        color = if (idx == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                // 2. Creator Card
                                SettingsSectionLabel("Creator")
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/moonlozt")),
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(42.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    "M",
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "moonlozt",
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                "Creator of Orbitsync",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(14.dp))

                                // 3. Minimal Project Info
                                SettingsSectionLabel("Project")
                                Spacer(Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                "License",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Text(
                                                "GPLv3",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        HorizontalDivider(
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    runCatching {
                                                        context.startActivity(
                                                            Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/moonlozt/Orbitsync")),
                                                        )
                                                    }
                                                }
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                "Source code",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                            Text(
                                                "GitHub",
                                                fontSize = 13.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Icon(
                                                Icons.Rounded.ChevronRight,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return
    }

    // Main Settings Hub with Deep Search (navigates and scrolls directly to matching inner setting!)
    data class SettingsSearchItem(
        val title: String,
        val subtitle: String,
        val page: SettingsPage,
        val icon: ImageVector,
        val anchor: String = title,
        val keywords: List<String> = emptyList(),
    )

    val deepSearchItems = remember {
        listOf(
            // Appearance
            SettingsSearchItem("Theme mode", "System, Light, or Dark mode", SettingsPage.APPEARANCE, Icons.Rounded.Contrast, "Atmosphere & color", listOf("dark", "light", "system", "theme", "night")),
            SettingsSearchItem("Material You", "Adapt app accents from your wallpaper colors", SettingsPage.APPEARANCE, Icons.Rounded.Palette, "Material You", listOf("material you", "dynamic color", "wallpaper", "monet", "color")),
            SettingsSearchItem("Palette", "Choose monochrome or tonal accent palette", SettingsPage.APPEARANCE, Icons.Rounded.Palette, "Palette", listOf("palette", "pallete", "accent", "signature", "color", "preset", "monochrome")),
            SettingsSearchItem("Player backdrop", "Gradient, solid, or blurred player canvas", SettingsPage.APPEARANCE, Icons.Rounded.BlurOn, "Player & gestures", listOf("backdrop", "background", "blur", "gradient", "player")),
            SettingsSearchItem("Artwork corners", "Rounded, square, or sharp album cover shape", SettingsPage.APPEARANCE, Icons.Rounded.RoundedCorner, "Player & gestures", listOf("artwork", "cover", "corner", "radius", "shape")),
            SettingsSearchItem("Music length bar", "Expressive, Slim, Thick, or Wave seek bar", SettingsPage.APPEARANCE, Icons.Rounded.GraphicEq, "Music length bar", listOf("seek", "seekbar", "progress", "wave", "slim", "thick", "expressive", "length")),
            SettingsSearchItem("App font & import", "Choose font style or import custom .ttf / .otf", SettingsPage.APPEARANCE, Icons.Rounded.FormatSize, "App font", listOf("font", "typography", "ttf", "otf", "import", "custom font")),
            SettingsSearchItem("Shuffle & repeat controls", "Show or hide shuffle and repeat in player", SettingsPage.APPEARANCE, Icons.Rounded.Shuffle, "Player & gestures", listOf("shuffle", "repeat", "transport", "buttons")),
            SettingsSearchItem("Mini-player swipe sensitivity", "Adjust swipe threshold to change tracks", SettingsPage.APPEARANCE, Icons.Rounded.Swipe, "Player & gestures", listOf("swipe", "mini player", "gesture", "sensitivity")),
            SettingsSearchItem("Display density", "Compact, balanced, or comfortable spacing", SettingsPage.APPEARANCE, Icons.Rounded.ViewCompact, "Display density", listOf("density", "compact", "spacing", "layout", "size")),
            SettingsSearchItem("Start page", "Choose Home, Search, or Library on launch", SettingsPage.APPEARANCE, Icons.Rounded.Home, "Start page", listOf("start", "launch", "home", "library", "tab", "default")),
            // Content
            SettingsSearchItem("Content country", "Country charts and regional Home shelves", SettingsPage.CONTENT, Icons.Rounded.Public, "Content country", listOf("country", "region", "charts", "location")),
            SettingsSearchItem("Content language", "Preferred language for music discovery", SettingsPage.CONTENT, Icons.Rounded.Language, "Content language", listOf("language", "locale", "discovery")),
            SettingsSearchItem("Hide explicit content", "Filter songs marked as explicit", SettingsPage.CONTENT, Icons.Rounded.Explicit, "Hide explicit content", listOf("explicit", "clean", "filter", "parental")),
            SettingsSearchItem("Hide video songs", "Exclude music video duplicates in Search", SettingsPage.CONTENT, Icons.Rounded.VideocamOff, "Hide video songs", listOf("video", "duplicate", "filter")),
            SettingsSearchItem("Hide non-music clips", "Filter out vlogs, trailers, and interviews", SettingsPage.CONTENT, Icons.Rounded.MovieFilter, "Hide non-music clips", listOf("non music", "vlog", "trailer", "clip")),
            SettingsSearchItem("Hide podcasts & episodes", "Keep search focused on songs and albums", SettingsPage.CONTENT, Icons.Rounded.Podcasts, "Hide podcasts", listOf("podcast", "episode", "filter")),
            SettingsSearchItem("Hide short tracks & previews", "Skip Shorts audio and short clips", SettingsPage.CONTENT, Icons.Rounded.Timer, "Hide short tracks", listOf("short", "shorts", "duration", "preview")),
            SettingsSearchItem("Recent plays (24h)", "Show songs played in the last 24 hours on Home", SettingsPage.CONTENT, Icons.Rounded.History, "Recent plays", listOf("recent", "24h", "home", "shelf")),
            SettingsSearchItem("Music videos shelf", "Display widescreen Music video shelf on Home", SettingsPage.CONTENT, Icons.Rounded.PlayArrow, "Music videos shelf", listOf("music video", "home", "shelf")),
            // Player and audio
            SettingsSearchItem("Streaming quality", "Low, Normal, or High audio bitrate", SettingsPage.PLAYER_AUDIO, Icons.Rounded.HighQuality, "Stream & playback", listOf("quality", "bitrate", "kbps", "audio", "stream")),
            SettingsSearchItem("Playback speed", "Adjust playback tempo from 0.75x to 2.0x", SettingsPage.PLAYER_AUDIO, Icons.Rounded.Speed, "Playback speed", listOf("speed", "tempo", "rate", "fast", "slow")),
            SettingsSearchItem("Varispeed", "Shift pitch together with playback speed", SettingsPage.PLAYER_AUDIO, Icons.Rounded.Tune, "Varispeed", listOf("varispeed", "pitch", "nightcore", "slowed")),
            SettingsSearchItem("Skip silence", "Automatically skip silent pauses in tracks", SettingsPage.PLAYER_AUDIO, Icons.Rounded.GraphicEq, "Skip silence", listOf("silence", "skip", "quiet")),
            SettingsSearchItem("SponsorBlock", "Skip intros, outros, and non-music segments", SettingsPage.PLAYER_AUDIO, Icons.Rounded.FastForward, "SponsorBlock", listOf("sponsorblock", "sponsor", "intro", "outro", "segments")),
            SettingsSearchItem("Skip to next on error", "Jump to next song if a stream fails", SettingsPage.PLAYER_AUDIO, Icons.Rounded.SkipNext, "Skip to next on error", listOf("error", "playback", "skip")),
            SettingsSearchItem("Gapless playback", "Remove silence gaps between album tracks", SettingsPage.PLAYER_AUDIO, Icons.Rounded.Equalizer, "Gapless playback", listOf("gapless", "seamless", "transition")),
            SettingsSearchItem("Audio normalization", "Balance volume loudness across tracks", SettingsPage.PLAYER_AUDIO, Icons.AutoMirrored.Rounded.VolumeUp, "Audio normalization", listOf("normalization", "loudness", "volume", "gain", "equalizer")),
            SettingsSearchItem("Seek step duration", "Configure double-tap forward and rewind seconds", SettingsPage.PLAYER_AUDIO, Icons.Rounded.Replay10, "Seek step duration", listOf("seek", "rewind", "forward", "seconds", "step")),
            SettingsSearchItem("Stop music on task clear", "Stop playback when swiping app away", SettingsPage.PLAYER_AUDIO, Icons.Rounded.PowerSettingsNew, "Stop music on task clear", listOf("task", "clear", "swipe", "close", "stop")),
            // Lyrics
            SettingsSearchItem("Time-synced lyrics", "Highlight active lyric lines with timestamps", SettingsPage.LYRICS, Icons.Rounded.Lyrics, "Time-synced lyrics", listOf("word", "karaoke", "synced", "timing", "lrclib")),
            SettingsSearchItem("Auto-scroll lyrics", "Keep active lyric line centered during playback", SettingsPage.LYRICS, Icons.Rounded.Subtitles, "Auto-scroll lyrics", listOf("scroll", "auto scroll", "follow", "lyrics")),
            SettingsSearchItem("Tap lyrics to seek", "Jump directly to any lyric line when tapped", SettingsPage.LYRICS, Icons.Rounded.TouchApp, "Tap lyrics to seek", listOf("tap", "seek", "jump", "lyrics")),
            SettingsSearchItem("Tap artwork for lyrics", "Tap album art to toggle inline synced lyrics", SettingsPage.LYRICS, Icons.Rounded.TouchApp, "Tap artwork for lyrics", listOf("tap", "artwork", "cover", "inline", "lyrics")),
            SettingsSearchItem("Active lyric line in player", "Show live single-line lyric banner in player", SettingsPage.LYRICS, Icons.Rounded.Subtitles, "Active lyric line in player", listOf("banner", "active", "mini", "lyrics")),
            SettingsSearchItem("Hide media controls in fullscreen", "Immersive lyrics view without bottom controls", SettingsPage.LYRICS, Icons.Rounded.Fullscreen, "Hide media controls in fullscreen", listOf("fullscreen", "immersive", "hide", "controls")),
            SettingsSearchItem("Progressive lyrics blur", "Softly blur distant lines around active lyric", SettingsPage.LYRICS, Icons.Rounded.BlurOn, "Progressive lyrics blur", listOf("blur", "progressive", "lyrics")),
            SettingsSearchItem("Lyrics alignment & size", "Adjust text alignment, font size, and spacing", SettingsPage.LYRICS, Icons.Rounded.FormatAlignCenter, "Typography & stage", listOf("align", "center", "left", "font size", "spacing", "lyrics")),
            // Privacy
            SettingsSearchItem("Pause listening history", "Stop recording played songs locally", SettingsPage.PRIVACY, Icons.Rounded.PauseCircleOutline, "Pause listening history", listOf("pause", "history", "listening", "incognito")),
            SettingsSearchItem("Pause search history", "Stop saving recent search queries", SettingsPage.PRIVACY, Icons.Rounded.SearchOff, "Pause search history", listOf("pause", "search", "recent", "incognito")),
            SettingsSearchItem("Hide recent searches", "Hide saved search suggestions on Search tab", SettingsPage.PRIVACY, Icons.Rounded.VisibilityOff, "Hide recent searches", listOf("hide", "recent", "search", "suggestions")),
            SettingsSearchItem("Block screenshots & Recents preview", "Prevent screenshots and hide Recents preview", SettingsPage.PRIVACY, Icons.Rounded.NoPhotography, "Block screenshots", listOf("screenshot", "secure", "recents", "recording")),
            SettingsSearchItem("Clear listening history", "Delete all recorded playback history", SettingsPage.PRIVACY, Icons.Rounded.DeleteOutline, "Clear listening history", listOf("clear", "delete", "listening", "history")),
            SettingsSearchItem("Clear search history", "Delete all saved recent searches", SettingsPage.PRIVACY, Icons.Rounded.DeleteOutline, "Clear search history", listOf("clear", "delete", "search", "history")),
            SettingsSearchItem("Reset listening statistics", "Clear play counts, durations, and graph data", SettingsPage.PRIVACY, Icons.Rounded.RestartAlt, "Reset listening statistics", listOf("reset", "stats", "statistics", "clear")),
            // Storage
            SettingsSearchItem("Wi-Fi only downloads", "Download offline tracks only on Wi-Fi", SettingsPage.STORAGE, Icons.Rounded.Wifi, "Wi-Fi only downloads", listOf("wifi", "cellular", "mobile data", "download")),
            SettingsSearchItem("Audio stream cache limit", "Set max audio cache size or clear cache", SettingsPage.STORAGE, Icons.Rounded.Storage, "Audio stream cache limit", listOf("audio cache", "stream cache", "clear cache", "mb")),
            SettingsSearchItem("Artwork cache limit", "Set max image cache size or clear artwork", SettingsPage.STORAGE, Icons.Rounded.Image, "Artwork cache limit", listOf("image cache", "artwork cache", "coil", "thumbnails")),
            SettingsSearchItem("Downloads & offline storage", "View or clear all downloaded tracks", SettingsPage.STORAGE, Icons.Rounded.DownloadDone, "Downloads", listOf("downloads", "offline", "delete", "storage")),
            // Backup & import
            SettingsSearchItem("Export full backup", "Save playlists, favorites, and settings to JSON", SettingsPage.BACKUP_IMPORT, Icons.Rounded.Backup, "Export full backup", listOf("export", "backup", "json", "save")),
            SettingsSearchItem("Restore backup (replace)", "Restore library from an Orbitsync JSON file", SettingsPage.BACKUP_IMPORT, Icons.Rounded.Restore, "Restore backup (replace)", listOf("restore", "import", "json", "load")),
            SettingsSearchItem("Merge backup into library", "Import backup while keeping existing library", SettingsPage.BACKUP_IMPORT, Icons.AutoMirrored.Rounded.MergeType, "Merge backup into library", listOf("merge", "backup", "combine")),
            SettingsSearchItem("YouTube / YouTube Music link", "Import any public playlist link or ID", SettingsPage.BACKUP_IMPORT, Icons.Rounded.Link, "YouTube / YouTube Music link", listOf("youtube", "playlist", "link", "import")),
            SettingsSearchItem("Import from file (M3U, CSV)", "Bring playlists from Spotify or other players", SettingsPage.BACKUP_IMPORT, Icons.Rounded.UploadFile, "Import from file", listOf("m3u", "csv", "playlist", "import")),
            SettingsSearchItem("Paste tracklist", "Build a playlist from pasted song titles", SettingsPage.BACKUP_IMPORT, Icons.AutoMirrored.Rounded.PlaylistAdd, "Paste tracklist", listOf("paste", "tracklist", "text")),
            // Android Auto
            SettingsSearchItem("Quick-add playlist", "Target playlist for one-tap Drive Mode button", SettingsPage.ANDROID_AUTO, Icons.Rounded.DirectionsCar, "Quick-add playlist", listOf("drive", "car", "auto", "cockpit", "quick add")),
            SettingsSearchItem("Pinned driving playlists", "Pin up to 6 playlists for Android Auto", SettingsPage.ANDROID_AUTO, Icons.Rounded.PushPin, "Pinned driving playlists", listOf("pinned", "car", "playlists", "auto")),
            SettingsSearchItem("Offline-first in Drive Mode", "Prioritize downloaded tracks while driving", SettingsPage.ANDROID_AUTO, Icons.Rounded.DownloadDone, "Offline-first in Drive Mode", listOf("offline", "drive", "car")),
            // Orbitsync (About)
            SettingsSearchItem("Creator & GitHub", "moonlozt · github.com/moonlozt", SettingsPage.ABOUT, Icons.Rounded.Info, "Creator", listOf("creator", "author", "moonlozt", "github", "developer")),
            SettingsSearchItem("License & source code", "GPLv3 open source repository", SettingsPage.ABOUT, Icons.Rounded.Description, "Project", listOf("license", "gpl", "open source", "source", "version")),
        )
    }

    val q = searchQuery.trim().lowercase()
    val queryTokens = remember(q) { q.split(" ").filter { it.isNotBlank() } }
    fun matchesTokens(vararg fields: String): Boolean {
        if (queryTokens.isEmpty()) return true
        val combined = fields.joinToString(" ").lowercase()
        return queryTokens.all { token -> combined.contains(token) }
    }

    val matchingSubSettings = remember(q) {
        if (q.isBlank()) {
            emptyList()
        } else {
            deepSearchItems.filter { item ->
                matchesTokens(
                    item.title,
                    item.subtitle,
                    item.page.title,
                    item.page.category,
                    item.keywords.joinToString(" "),
                )
            }
        }
    }
    val filteredPages = remember(q) {
        if (q.isBlank()) {
            SettingsPage.entries
        } else {
            SettingsPage.entries.filter { p ->
                matchesTokens(p.title, p.subtitle, p.category, p.keywords.joinToString(" "))
            }
        }
    }
    val orderedCategories = listOf(
        "Interface",
        "Playback",
        "Privacy & security",
        "Storage & data",
        "Developer & about",
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "settings_header") {
            Column(modifier = Modifier.fillMaxWidth()) {
                ExpressiveTopAppBar(title = "Settings", onBack = onBack)
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Rounded.Close, "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    },
                    placeholder = { Text("Search settings…", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp) },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.Transparent,
                    ),
                )
            }
        }
        if (filteredPages.isEmpty() && matchingSubSettings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("No settings match \"$searchQuery\"", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else if (q.isNotBlank()) {
            val groupedMatches = matchingSubSettings.groupBy { it.page }
            val matchedPagesFromItems = groupedMatches.keys
            groupedMatches.forEach { (page, entries) ->
                item(key = "deep_group_${page.name}") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SettingsSectionLabel(page.title)
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            entries.forEachIndexed { idx, entry ->
                                SettingsItemTile(
                                    shape = listTileShape(idx, entries.size),
                                    icon = entry.icon,
                                    title = entry.title,
                                    subtitle = entry.subtitle,
                                    onClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        pendingScrollTarget = entry.anchor
                                        onActivePageChange(entry.page)
                                    },
                                    trailing = {
                                        Icon(
                                            Icons.Rounded.ChevronRight,
                                            null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }
            val remainingPages = filteredPages.filterNot { it in matchedPagesFromItems }
            if (remainingPages.isNotEmpty()) {
                item(key = "page_matches") {
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SettingsSectionLabel("Sections")
                        Spacer(Modifier.height(6.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            remainingPages.forEachIndexed { idx, page ->
                                SettingsItemTile(
                                    shape = listTileShape(idx, remainingPages.size),
                                    icon = page.icon,
                                    title = page.title,
                                    subtitle = page.subtitle,
                                    onClick = {
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        pendingScrollTarget = null
                                        onActivePageChange(page)
                                    },
                                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                )
                            }
                        }
                    }
                }
            }
        } else {
            orderedCategories.forEach { cat ->
                val pagesInCat = filteredPages.filter { it.category == cat }
                if (pagesInCat.isNotEmpty()) {
                    item(key = "cat_$cat") {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            SettingsSectionLabel(cat)
                            Spacer(Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                pagesInCat.forEachIndexed { idx, page ->
                                    SettingsItemTile(
                                        shape = listTileShape(idx, pagesInCat.size),
                                        icon = page.icon,
                                        title = page.title,
                                        subtitle = page.subtitle,
                                        onClick = { onActivePageChange(page) },
                                        trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(coil.annotation.ExperimentalCoilApi::class)
@Composable
private fun OrbitsyncStorageDashboard(
    settings: AppSettings,
    downloadState: DownloadState,
    cacheRepo: AppCacheRepository,
    onWifiOnlyChange: (Boolean) -> Unit,
    onMaxAudioCacheChange: (Int) -> Unit,
    onMaxImageCacheChange: (Int) -> Unit,
    onRequestClearDownloads: () -> Unit,
    onClearMetadataCache: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scanKey by remember { mutableIntStateOf(0) }
    var audioCacheBytes by remember { mutableLongStateOf(0L) }
    var imageCacheBytes by remember { mutableLongStateOf(0L) }
    var deviceFreeBytes by remember { mutableLongStateOf(0L) }

    val downloadsBytes = downloadState.totalBytes.coerceAtLeast(0L)
    val metadataBytes = cacheRepo.cacheSizeBytes().coerceAtLeast(0L)

    LaunchedEffect(scanKey, downloadState.totalBytes) {
        withContext(Dispatchers.IO) {
            audioCacheBytes = dirSizeBytes(File(context.cacheDir, "audio_stream_cache"))
            imageCacheBytes = dirSizeBytes(File(context.cacheDir, "image_cache"))
            deviceFreeBytes = runCatching {
                val stat = StatFs(context.filesDir.absolutePath)
                stat.availableBytes
            }.getOrDefault(0L)
        }
    }

    val totalUsedBytes = downloadsBytes + audioCacheBytes + imageCacheBytes + metadataBytes
    val budgetBytes = (settings.maxAudioCacheMb.toLong() + settings.maxImageCacheMb.toLong()) * 1024L * 1024L
    val usedPercent = if (budgetBytes > 0L) ((totalUsedBytes * 100L) / budgetBytes).toInt().coerceIn(0, 100) else 0

    val seg1Color = MaterialTheme.colorScheme.primary
    val seg2Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.68f)
    val seg3Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.42f)
    val seg4Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest

    val clearAudioCache: () -> Unit = {
        scope.launch(Dispatchers.IO) {
            runCatching { File(context.cacheDir, "audio_stream_cache").listFiles()?.forEach { it.deleteRecursively() } }
            withContext(Dispatchers.Main) {
                scanKey++
                Toast.makeText(context.applicationContext, "Audio stream cache cleared", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val clearImageCache: () -> Unit = {
        scope.launch(Dispatchers.IO) {
            runCatching {
                Coil.imageLoader(context).memoryCache?.clear()
                Coil.imageLoader(context).diskCache?.clear()
                File(context.cacheDir, "image_cache").listFiles()?.forEach { it.deleteRecursively() }
            }
            withContext(Dispatchers.Main) {
                scanKey++
                Toast.makeText(context.applicationContext, "Artwork cache cleared", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Unique Orbitsync Orbital Ring Storage Hero Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Multi-segment Orbital Ring Gauge
                    Box(
                        modifier = Modifier.size(94.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 10.dp.toPx()
                            val inset = strokeW / 2f
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            val topLeft = Offset(inset, inset)
                            drawArc(
                                color = trackBg,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            val denom = maxOf(totalUsedBytes, budgetBytes).coerceAtLeast(1L).toFloat()
                            val segments = listOf(
                                downloadsBytes to seg1Color,
                                audioCacheBytes to seg2Color,
                                imageCacheBytes to seg3Color,
                                metadataBytes to seg4Color,
                            )
                            var startAngle = -90f
                            segments.forEach { (bytes, color) ->
                                if (bytes > 0L) {
                                    val sweep = ((bytes / denom) * 360f).coerceAtLeast(4f)
                                    drawArc(
                                        color = color,
                                        startAngle = startAngle,
                                        sweepAngle = sweep.coerceAtMost(360f - (startAngle + 90f)),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeW, cap = StrokeCap.Butt),
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$usedPercent%",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "used",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.width(18.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatStorageBytes(totalUsedBytes),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Orbitsync footprint · ${formatStorageBytes(budgetBytes)} cache budget",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (deviceFreeBytes > 0L) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${formatStorageBytes(deviceFreeBytes)} free on device",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // One-tap safe cache optimizer
                val tempCacheBytes = audioCacheBytes + imageCacheBytes
                Surface(
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            runCatching {
                                File(context.cacheDir, "audio_stream_cache").listFiles()?.forEach { it.deleteRecursively() }
                                Coil.imageLoader(context).memoryCache?.clear()
                                Coil.imageLoader(context).diskCache?.clear()
                                File(context.cacheDir, "image_cache").listFiles()?.forEach { it.deleteRecursively() }
                            }
                            withContext(Dispatchers.Main) {
                                scanKey++
                                Toast.makeText(
                                    context.applicationContext,
                                    "Freed ${formatStorageBytes(tempCacheBytes)} of temporary cache",
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (tempCacheBytes > 0L) "Optimize · Free ${formatStorageBytes(tempCacheBytes)}" else "Caches optimized",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }

            // 2. 2x2 Connected Bento Storage Breakdown
        var pendingStorageConfirm by remember { mutableStateOf<String?>(null) }
        if (pendingStorageConfirm != null) {
            val actionType = pendingStorageConfirm!!
            val (dialogTitle, dialogBody) = when (actionType) {
                "AUDIO" -> "Clear audio cache?" to "This will remove cached audio streams. Your downloaded songs and playlists will not be affected."
                "IMAGE" -> "Clear artwork cache?" to "Cached album and artist artwork will be removed and reloaded automatically as needed."
                else -> "Clear app metadata?" to "Cached Home feed and offline catalog index will be cleared and refreshed on next load."
            }
            AlertDialog(
                onDismissRequest = { pendingStorageConfirm = null },
                title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
                text = { Text(dialogBody, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            when (actionType) {
                                "AUDIO" -> clearAudioCache()
                                "IMAGE" -> clearImageCache()
                                else -> {
                                    onClearMetadataCache()
                                    scanKey++
                                }
                            }
                            pendingStorageConfirm = null
                        },
                    ) { Text("Clear", fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { pendingStorageConfirm = null }) { Text("Cancel") }
                },
            )
        }

        Column {
            SettingsSectionLabel("Breakdown")
            Spacer(Modifier.height(8.dp))
            val maxCat = maxOf(downloadsBytes, audioCacheBytes, imageCacheBytes, metadataBytes, 1L)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    StorageBentoTile(
                        title = "Downloads",
                        sizeText = formatStorageBytes(downloadsBytes),
                        metaText = "${downloadState.downloadedIds.size} offline songs",
                        fraction = (downloadsBytes.toFloat() / maxCat.toFloat()).coerceIn(0f, 1f),
                        icon = Icons.Rounded.DownloadDone,
                        shape = tileShape(tl = true, tr = false, br = false, bl = false, outer = 20.dp, inner = 4.dp),
                        canClear = downloadState.downloadedIds.isNotEmpty(),
                        onClear = onRequestClearDownloads,
                        modifier = Modifier.weight(1f),
                    )
                    StorageBentoTile(
                        title = "Audio cache",
                        sizeText = formatStorageBytes(audioCacheBytes),
                        metaText = "Max ${settings.maxAudioCacheMb} MB",
                        fraction = (audioCacheBytes.toFloat() / (settings.maxAudioCacheMb * 1024f * 1024f)).coerceIn(0f, 1f),
                        icon = Icons.Rounded.MusicNote,
                        shape = tileShape(tl = false, tr = true, br = false, bl = false, outer = 20.dp, inner = 4.dp),
                        canClear = audioCacheBytes > 0L,
                        onClear = { pendingStorageConfirm = "AUDIO" },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    StorageBentoTile(
                        title = "Artwork cache",
                        sizeText = formatStorageBytes(imageCacheBytes),
                        metaText = "Max ${settings.maxImageCacheMb} MB",
                        fraction = (imageCacheBytes.toFloat() / (settings.maxImageCacheMb * 1024f * 1024f)).coerceIn(0f, 1f),
                        icon = Icons.Rounded.Image,
                        shape = tileShape(tl = false, tr = false, br = false, bl = true, outer = 20.dp, inner = 4.dp),
                        canClear = imageCacheBytes > 0L,
                        onClear = { pendingStorageConfirm = "IMAGE" },
                        modifier = Modifier.weight(1f),
                    )
                    StorageBentoTile(
                        title = "App metadata",
                        sizeText = formatStorageBytes(metadataBytes),
                        metaText = "Home & offline index",
                        fraction = (metadataBytes.toFloat() / maxCat.toFloat()).coerceIn(0f, 1f),
                        icon = Icons.Rounded.Storage,
                        shape = tileShape(tl = false, tr = false, br = true, bl = false, outer = 20.dp, inner = 4.dp),
                        canClear = metadataBytes > 0L,
                        onClear = { pendingStorageConfirm = "METADATA" },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 3. Cache Quotas (Stepped Pill Selectors — Orbitsync style)
        Column {
            SettingsSectionLabel("Cache limits")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                StorageQuotaSelectorCard(
                    title = "Audio stream cache limit",
                    subtitle = "${formatStorageBytes(audioCacheBytes)} used",
                    options = listOf(128 to "128 MB", 256 to "256 MB", 512 to "512 MB", 1024 to "1 GB"),
                    selectedValue = settings.maxAudioCacheMb,
                    onSelect = onMaxAudioCacheChange,
                    shape = listTileShape(0, 2),
                )
                StorageQuotaSelectorCard(
                    title = "Artwork cache limit",
                    subtitle = "${formatStorageBytes(imageCacheBytes)} used",
                    options = listOf(64 to "64 MB", 128 to "128 MB", 256 to "256 MB", 512 to "512 MB"),
                    selectedValue = settings.maxImageCacheMb,
                    onSelect = onMaxImageCacheChange,
                    shape = listTileShape(1, 2),
                )
            }
        }

        // 4. Downloads & Locations
        Column {
            SettingsSectionLabel("Downloads & locations")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 2),
                    icon = Icons.Rounded.Wifi,
                    title = "Wi-Fi only downloads",
                    subtitle = "Save offline audio only when connected to Wi-Fi",
                    trailing = { SettingsToggleSwitch(settings.wifiOnlyDownloads, onWifiOnlyChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 2),
                    icon = Icons.Rounded.Storage,
                    title = "App storage directory",
                    subtitle = File(context.filesDir, "downloads").absolutePath,
                    trailing = {},
                )
            }
        }
    }
}

@Composable
private fun StorageBentoTile(
    title: String,
    sizeText: String,
    metaText: String,
    fraction: Float,
    icon: ImageVector,
    shape: Shape,
    canClear: Boolean,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                if (canClear) {
                    IconButton(onClick = onClear, modifier = Modifier.size(26.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear $title",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(sizeText, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1)
            Text(metaText, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.06f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageQuotaSelectorCard(
    title: String,
    subtitle: String,
    options: List<Pair<Int, String>>,
    selectedValue: Int,
    onSelect: (Int) -> Unit,
    shape: Shape,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { (mb, label) ->
                    val active = selectedValue == mb
                    Surface(
                        onClick = { onSelect(mb) },
                        shape = CircleShape,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f).height(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun dirSizeBytes(dir: File): Long {
    if (!dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    var total = 0L
    dir.listFiles()?.forEach { child ->
        total += if (child.isDirectory) dirSizeBytes(child) else child.length()
    }
    return total
}

private fun formatStorageBytes(bytes: Long): String {
    val b = bytes.coerceAtLeast(0L)
    return when {
        b >= 1_073_741_824L -> String.format("%.2f GB", b / 1_073_741_824.0)
        b >= 1_048_576L -> String.format("%.1f MB", b / 1_048_576.0)
        b >= 1024L -> "${b / 1024L} KB"
        else -> "$b B"
    }
}

@Composable
private fun SettingsSectionLabel(label: String) {
    Text(
        text = label,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .settingsScrollAnchor(anchorLabel = label, shape = RoundedCornerShape(8.dp))
            .padding(horizontal = 4.dp),
    )
}

@Composable
private fun SettingsItemTile(
    shape: Shape,
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit,
) {
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .settingsScrollAnchor(anchorLabel = title, shape = shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, fontSize = 12.sp, lineHeight = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(10.dp))
            trailing()
        }
    }
}

@Composable
private fun SettingsToggleSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val trackColor = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
    val thumbColor = if (checked) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
    Box(
        modifier = Modifier
            .size(width = 50.dp, height = 28.dp)
            .background(trackColor, CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(if (checked) 22.dp else 18.dp)
                .background(thumbColor, CircleShape),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OrbitsyncAppearanceStudio(
    settings: AppSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentPresetChange: (AccentPreset) -> Unit,
    onPlayerBackdropChange: (PlayerBackdropStyle) -> Unit,
    onArtworkCornerChange: (ArtworkCornerStyle) -> Unit,
    onPlayerButtonStyleChange: (PlayerButtonStyle) -> Unit,
    onShowShuffleRepeatChange: (Boolean) -> Unit,
    onSeekBarStyleChange: (SeekBarStyle) -> Unit,
    onPlayerControlsLayoutChange: (PlayerControlsLayout) -> Unit,
    onAppFontStyleChange: (AppFontStyle) -> Unit,
    onImportCustomFont: (String, String) -> Unit = { _, _ -> },
    onSwipeSensitivityChange: (Int) -> Unit,
    onDisplayDensityChange: (DisplayDensityPreset) -> Unit,
    onStartTabChange: (StartDestination) -> Unit,
) {
    val context = LocalContext.current
    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                val fontsDir = File(context.filesDir, "fonts").apply { mkdirs() }
                fontsDir.listFiles()?.forEach { it.delete() }
                val dest = File(fontsDir, "custom_font_${System.currentTimeMillis()}.ttf")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                android.graphics.Typeface.createFromFile(dest)
                val rawName = uri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?.substringAfterLast(':')
                    ?.substringBeforeLast('.')
                    ?.takeIf { it.isNotBlank() }
                    ?: "Custom font"
                onImportCustomFont(dest.absolutePath, rawName)
                Toast.makeText(context, "Applied font: $rawName", Toast.LENGTH_SHORT).show()
            }.onFailure {
                Toast.makeText(context, "Please select a valid .ttf or .otf font file", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    var showPaletteDrawer by remember { mutableStateOf(false) }

    if (showPaletteDrawer) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPaletteDrawer = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Palette",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        if (settings.dynamicColor) "Selecting a palette will turn off Material You" else "Choose an accent palette for buttons and highlights",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AccentPreset.entries.forEachIndexed { idx, preset ->
                        val selected = !settings.dynamicColor && settings.accentPreset == preset
                        val swatch = if (isDark) preset.swatchDark else preset.swatchLight
                        Surface(
                            onClick = {
                                if (settings.dynamicColor) onDynamicColorChange(false)
                                onAccentPresetChange(preset)
                                showPaletteDrawer = false
                            },
                            shape = listTileShape(idx, AccentPreset.entries.size, outer = 18.dp, inner = 4.dp),
                            color = if (selected) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape),
                                )
                                Text(
                                    preset.label,
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Atmosphere & Color
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Atmosphere & color")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                ThemeMode.entries.forEachIndexed { idx, mode ->
                    val selected = settings.themeMode == mode
                    Surface(
                        onClick = { onThemeChange(mode) },
                        shape = tileShape(
                            tl = idx == 0,
                            bl = idx == 0,
                            tr = idx == ThemeMode.entries.lastIndex,
                            br = idx == ThemeMode.entries.lastIndex,
                            outer = 18.dp,
                            inner = 4.dp,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                mode.name.lowercase().replaceFirstChar { it.uppercase() },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 2),
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Material You",
                    subtitle = "Adapt app accents from your Android wallpaper colors",
                    trailing = { SettingsToggleSwitch(settings.dynamicColor, onDynamicColorChange) },
                )
                val activeSwatch = if (isDark) settings.accentPreset.swatchDark else settings.accentPreset.swatchLight
                SettingsItemTile(
                    shape = listTileShape(1, 2),
                    icon = Icons.Rounded.Palette,
                    title = "Palette",
                    subtitle = if (settings.dynamicColor) "Material You active · tap to choose palette" else settings.accentPreset.label,
                    onClick = { showPaletteDrawer = true },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(activeSwatch)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), CircleShape),
                            )
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )
            }
        }

        // 3. Player & Gestures
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Player & gestures")

            // Now Playing Backdrop
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Palette, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Now Playing backdrop", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(settings.playerBackdrop.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        PlayerBackdropStyle.entries.forEachIndexed { idx, style ->
                            val selected = settings.playerBackdrop == style
                            Surface(
                                onClick = { onPlayerBackdropChange(style) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == PlayerBackdropStyle.entries.lastIndex,
                                    br = idx == PlayerBackdropStyle.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        style.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Music Length / Progress Bar Style
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("Music length bar", RoundedCornerShape(24.dp)),
            ) {
                var previewProgress by remember { mutableStateOf(0.45f) }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.GraphicEq, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Text("Music length bar", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(settings.seekBarStyle.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ExpressiveSlider(
                                value = previewProgress,
                                onSeekCommit = { previewProgress = it },
                                style = settings.seekBarStyle,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("1:38", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("3:42", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        SeekBarStyle.entries.forEachIndexed { idx, seekStyle ->
                            val selected = settings.seekBarStyle == seekStyle
                            Surface(
                                onClick = { onSeekBarStyleChange(seekStyle) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == SeekBarStyle.entries.lastIndex,
                                    br = idx == SeekBarStyle.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        seekStyle.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Player Actions & Queue Layout (Up Next & Lyrics swipe-up cue)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Rounded.QueueMusic, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Text("Up next & lyrics cue", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(settings.playerControlsLayout.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    // Live Miniature Bottom Cue Preview (matches NowPlayingScreen 1:1)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (settings.playerControlsLayout) {
                                PlayerControlsLayout.CONNECTED_BAR -> {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.height(34.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(Icons.Rounded.KeyboardArrowUp, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                            Text(
                                                if (settings.lyricsTapArtworkToShow) "Up next" else "Up next · Lyrics",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    }
                                }
                                PlayerControlsLayout.SPOTIFY_SHEET -> {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.weight(1f).height(34.dp)) {
                                            Box(contentAlignment = Alignment.Center) { Text("Up next", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer) }
                                        }
                                        if (!settings.lyricsTapArtworkToShow) {
                                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.weight(1f).height(34.dp)) {
                                                Box(contentAlignment = Alignment.Center) { Text("Lyrics", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                            }
                                        }
                                    }
                                }
                                PlayerControlsLayout.FLOATING_PILLS -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .width(36.dp)
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)),
                                        )
                                        Text(
                                            if (settings.lyricsTapArtworkToShow) "Swipe up for queue" else "Swipe up for queue & lyrics",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        PlayerControlsLayout.entries.forEachIndexed { idx, layout ->
                            val selected = settings.playerControlsLayout == layout
                            Surface(
                                onClick = { onPlayerControlsLayoutChange(layout) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == PlayerControlsLayout.entries.lastIndex,
                                    br = idx == PlayerControlsLayout.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        layout.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Artwork Corner Style
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.RoundedCorner, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Artwork corner geometry", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Shapes cover art in Now Playing and the mini player", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        ArtworkCornerStyle.entries.forEachIndexed { idx, style ->
                            val selected = settings.artworkCorner == style
                            Surface(
                                onClick = { onArtworkCornerChange(style) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == ArtworkCornerStyle.entries.lastIndex,
                                    br = idx == ArtworkCornerStyle.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        style.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Mini-player Swipe Sensitivity Slider
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Swipe, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Mini-player swipe sensitivity", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${settings.miniPlayerSwipeSensitivity}% · adjust how easily a swipe skips tracks", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        IconButton(
                            onClick = { onSwipeSensitivityChange(70) },
                            modifier = Modifier.size(32.dp),
                        ) {
                            Icon(
                                Icons.Rounded.RestartAlt,
                                contentDescription = "Reset swipe sensitivity",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Slider(
                        value = settings.miniPlayerSwipeSensitivity.toFloat(),
                        onValueChange = { onSwipeSensitivityChange(it.toInt()) },
                        valueRange = 30f..100f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                }
            }
        }

        // 4. Display & Navigation
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Display & navigation")

            // App Font Style + Custom Font Import (.ttf / .otf)
            val builtInFonts = listOf(
                AppFontStyle.SYSTEM,
                AppFontStyle.CLEAN,
                AppFontStyle.SERIF,
                AppFontStyle.MONO,
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("App font", RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.FormatSize, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("App font", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                if (settings.appFontStyle == AppFontStyle.CUSTOM && settings.customFontName.isNotBlank()) {
                                    "Active custom font: ${settings.customFontName}"
                                } else {
                                    "Typography style applied across screens, player, and lyrics"
                                },
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        builtInFonts.forEachIndexed { idx, font ->
                            val selected = settings.appFontStyle == font
                            Surface(
                                onClick = { onAppFontStyleChange(font) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == builtInFonts.lastIndex,
                                    br = idx == builtInFonts.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(42.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        font.label,
                                        fontFamily = font.fontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                        }
                    }
                    val customSelected = settings.appFontStyle == AppFontStyle.CUSTOM && settings.customFontPath.isNotBlank()
                    Surface(
                        onClick = { fontPicker.launch(arrayOf("*/*")) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (customSelected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 14.dp),
                        ) {
                            Icon(
                                Icons.Rounded.UploadFile,
                                contentDescription = "Import font",
                                tint = if (customSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (customSelected && settings.customFontName.isNotBlank()) {
                                    "Imported: ${settings.customFontName} (Change)"
                                } else {
                                    "Import custom font (.ttf / .otf)"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (customSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Display Density
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("Display density", RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.ViewCompact, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Display density", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Scale interface controls, spacing, and typography", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        DisplayDensityPreset.entries.forEachIndexed { idx, preset ->
                            val selected = settings.displayDensity == preset
                            Surface(
                                onClick = { onDisplayDensityChange(preset) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == DisplayDensityPreset.entries.lastIndex,
                                    br = idx == DisplayDensityPreset.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(44.dp),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    Text(
                                        preset.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        preset.percentLabel,
                                        fontSize = 10.sp,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Start Page
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("Start page", RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Home, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Start page", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Tab opened automatically when launching Orbitsync", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        StartDestination.entries.forEachIndexed { idx, dest ->
                            val selected = settings.startTab == dest
                            Surface(
                                onClick = { onStartTabChange(dest) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == StartDestination.entries.lastIndex,
                                    br = idx == StartDestination.entries.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        dest.label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


private val contentCountryOptions = listOf(
    "AUTO" to "System default (Auto)",
    "PH" to "Philippines (PH)",
    "US" to "United States (US)",
    "JP" to "Japan (JP)",
    "KR" to "South Korea (KR)",
    "GB" to "United Kingdom (GB)",
    "CA" to "Canada (CA)",
    "AU" to "Australia (AU)",
    "DE" to "Germany (DE)",
    "FR" to "France (FR)",
    "BR" to "Brazil (BR)",
    "MX" to "Mexico (MX)",
    "ID" to "Indonesia (ID)",
    "IN" to "India (IN)",
)

private val contentLanguageOptions = listOf(
    "AUTO" to "System default (Auto)",
    "en" to "English",
    "fil" to "Filipino",
    "ja" to "Japanese",
    "ko" to "Korean",
    "es" to "Spanish",
    "pt" to "Portuguese",
    "fr" to "French",
    "de" to "German",
    "id" to "Indonesian",
    "hi" to "Hindi",
)

@Composable
private fun OrbitsyncContentStudio(
    settings: AppSettings,
    onContentCountryChange: (String) -> Unit,
    onContentLanguageChange: (String) -> Unit,
    onHideExplicitChange: (Boolean) -> Unit,
    onHideVideoSongsChange: (Boolean) -> Unit,
    onHideNonMusicChange: (Boolean) -> Unit,
    onHidePodcastsChange: (Boolean) -> Unit,
    onHideShortSongsChange: (Boolean) -> Unit,
    onMinSongDurationChange: (Int) -> Unit,
    onShowHomeRecentChange: (Boolean) -> Unit,
    onShowHomeMusicVideosChange: (Boolean) -> Unit,
    onRefreshFeed: () -> Unit,
) {
    val context = LocalContext.current
    var showCountryPicker by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val countryLabel = contentCountryOptions.firstOrNull { it.first == settings.contentCountry }?.second
        ?: "${NewPipeClient.currentRegionName()} (${NewPipeClient.currentRegionCode()})"
    val languageLabel = contentLanguageOptions.firstOrNull { it.first == settings.contentLanguage }?.second
        ?: settings.contentLanguage.uppercase()

    val activeFilterCount = listOf(
        settings.hideExplicit,
        settings.hideVideoSongs,
        settings.hideNonMusicVideos,
        settings.hidePodcasts,
        settings.hideShortSongs,
    ).count { it }

    if (showCountryPicker) {
        ContentOptionPickerDialog(
            title = "Content country",
            options = contentCountryOptions,
            selectedKey = settings.contentCountry,
            onDismiss = { showCountryPicker = false },
            onSelect = { key ->
                showCountryPicker = false
                onContentCountryChange(key)
            },
        )
    }

    if (showLanguagePicker) {
        ContentOptionPickerDialog(
            title = "Content language",
            options = contentLanguageOptions,
            selectedKey = settings.contentLanguage,
            onDismiss = { showLanguagePicker = false },
            onSelect = { key ->
                showLanguagePicker = false
                onContentLanguageChange(key)
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Language & Region
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Language & region")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 2),
                    icon = Icons.Rounded.Public,
                    title = "Content country",
                    subtitle = "Region used for charts, Home shelves, and trending playlists",
                    onClick = { showCountryPicker = true },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                if (settings.contentCountry == "AUTO") "Auto (${NewPipeClient.currentRegionCode()})" else settings.contentCountry,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 2),
                    icon = Icons.Rounded.Translate,
                    title = "Content language",
                    subtitle = "Preferred language for search suggestions and recommendations",
                    onClick = { showLanguagePicker = true },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                if (settings.contentLanguage == "AUTO") "Auto" else languageLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    },
                )
            }
        }

        // 3. Smart Filtering
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Smart filtering")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 5),
                    icon = Icons.Rounded.Explicit,
                    title = "Hide explicit content",
                    subtitle = "Filter explicit-labeled tracks across Home and Search",
                    trailing = { SettingsToggleSwitch(settings.hideExplicit, onHideExplicitChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 5),
                    icon = Icons.Rounded.VideocamOff,
                    title = "Hide video songs",
                    subtitle = "Exclude music video duplicates in Search and feeds",
                    trailing = { SettingsToggleSwitch(settings.hideVideoSongs, onHideVideoSongsChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 5),
                    icon = Icons.Rounded.MovieFilter,
                    title = "Hide non-music clips",
                    subtitle = "Filter out vlogs, trailers, reactions, and interviews",
                    trailing = { SettingsToggleSwitch(settings.hideNonMusicVideos, onHideNonMusicChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(3, 5),
                    icon = Icons.Rounded.Podcasts,
                    title = "Hide podcasts & episodes",
                    subtitle = "Keep search focused on songs, albums, and artists",
                    trailing = { SettingsToggleSwitch(settings.hidePodcasts, onHidePodcastsChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(4, 5),
                    icon = Icons.Rounded.Timer,
                    title = "Hide short tracks & previews",
                    subtitle = "Skip Shorts audio and clips under ${settings.minSongDurationSec}s",
                    trailing = { SettingsToggleSwitch(settings.hideShortSongs, onHideShortSongsChange) },
                )
            }

            // Stepped minimum track duration selector
            if (settings.hideShortSongs) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Minimum track duration · ${settings.minSongDurationSec} seconds",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val durations = listOf(15, 30, 45, 60)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            durations.forEachIndexed { idx, sec ->
                                val selected = settings.minSongDurationSec == sec
                                Surface(
                                    onClick = { onMinSongDurationChange(sec) },
                                    shape = tileShape(
                                        tl = idx == 0,
                                        bl = idx == 0,
                                        tr = idx == durations.lastIndex,
                                        br = idx == durations.lastIndex,
                                        outer = 14.dp,
                                        inner = 4.dp,
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.weight(1f).height(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "${sec}s",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Home Feed Shelves
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Home feed shelves")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 2),
                    icon = Icons.Rounded.History,
                    title = "Recent plays (24h)",
                    subtitle = "Show songs you played in the last 24 hours on Home",
                    trailing = { SettingsToggleSwitch(settings.showHomeRecent, onShowHomeRecentChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 2),
                    icon = Icons.Rounded.Visibility,
                    title = "Music videos shelf",
                    subtitle = "Display the widescreen Music video shelf on Home",
                    trailing = { SettingsToggleSwitch(settings.showHomeMusicVideos, onShowHomeMusicVideosChange) },
                )
            }
        }
    }
}

@Composable
private fun ContentOptionPickerDialog(
    title: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                options.forEach { (key, label) ->
                    val selected = key == selectedKey
                    Surface(
                        onClick = { onSelect(key) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                label,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                            )
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}


@Composable
private fun OrbitsyncAudioStudio(
    settings: AppSettings,
    onQualityChange: (StreamQuality) -> Unit,
    onGaplessChange: (Boolean) -> Unit,
    onSkipSilenceChange: (Boolean) -> Unit,
    onSkipOnErrorChange: (Boolean) -> Unit,
    onPlaybackSpeedChange: (Float) -> Unit,
    onVarispeedChange: (Boolean) -> Unit,
    onAudioNormalizationChange: (Boolean) -> Unit,
    onNormalizationGainChange: (Int) -> Unit,
    onSeekStepChange: (Int) -> Unit,
    onStopOnTaskClearChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (String) -> Unit,
    onSponsorBlockChange: (Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Stream & Playback
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Stream & playback")

            // Direct Audio Quality Selector
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.HighQuality, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Audio quality", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Higher quality delivers richer audio at higher data usage", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val qualities = listOf(
                        StreamQuality.LOW to "Low",
                        StreamQuality.MEDIUM to "Medium",
                        StreamQuality.HIGH to "High",
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        qualities.forEachIndexed { idx, (q, label) ->
                            val selected = settings.streamQuality == q
                            Surface(
                                onClick = { onQualityChange(q) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == qualities.lastIndex,
                                    br = idx == qualities.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Playback Speed + Varispeed
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("Playback speed", RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Speed, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Playback speed", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("Adjust tempo in real time during playback", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (settings.playbackSpeed != 1.0f) {
                            IconButton(onClick = { onPlaybackSpeedChange(1.0f) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.RestartAlt, "Reset speed", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    val speeds = listOf(0.75f to "0.75x", 1.0f to "1.0x", 1.25f to "1.25x", 1.5f to "1.5x", 2.0f to "2.0x")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        speeds.forEachIndexed { idx, (spd, label) ->
                            val selected = kotlin.math.abs(settings.playbackSpeed - spd) < 0.01f
                            Surface(
                                onClick = { onPlaybackSpeedChange(spd) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == speeds.lastIndex,
                                    br = idx == speeds.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 5),
                    icon = Icons.Rounded.Tune,
                    title = "Varispeed",
                    subtitle = "Link pitch to playback speed for analog tape-style speedup or slowdown",
                    trailing = { SettingsToggleSwitch(settings.varispeed, onVarispeedChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 5),
                    icon = Icons.Rounded.GraphicEq,
                    title = "Skip silence",
                    subtitle = "Automatically fast-forward through silent sections in tracks",
                    trailing = { SettingsToggleSwitch(settings.skipSilence, onSkipSilenceChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 5),
                    icon = Icons.Rounded.FastForward,
                    title = "SponsorBlock",
                    subtitle = "Skip sponsors, intros, outros, and non-music segments",
                    trailing = { SettingsToggleSwitch(settings.sponsorBlockEnabled, onSponsorBlockChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(3, 5),
                    icon = Icons.Rounded.SkipNext,
                    title = "Skip to next on error",
                    subtitle = "Automatically advance your queue if a track fails to stream",
                    trailing = { SettingsToggleSwitch(settings.skipOnError, onSkipOnErrorChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(4, 5),
                    icon = Icons.Rounded.Equalizer,
                    title = "Gapless playback",
                    subtitle = "Seamless transitions between queued songs",
                    trailing = { SettingsToggleSwitch(settings.gaplessPlayback, onGaplessChange) },
                )
            }
        }

        // 3. Sound & Seek Controls
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Sound & controls")

            SettingsItemTile(
                shape = RoundedCornerShape(20.dp),
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "Audio normalization",
                subtitle = "Boost and balance quiet tracks using hardware loudness processing",
                trailing = { SettingsToggleSwitch(settings.audioNormalization, onAudioNormalizationChange) },
            )

            if (settings.audioNormalization) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Loudness boost · +${settings.normalizationGainDb} dB",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        val gains = listOf(3 to "Subtle (+3 dB)", 6 to "Balanced (+6 dB)", 9 to "Loud (+9 dB)")
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            gains.forEachIndexed { idx, (db, label) ->
                                val selected = settings.normalizationGainDb == db
                                Surface(
                                    onClick = { onNormalizationGainChange(db) },
                                    shape = tileShape(
                                        tl = idx == 0,
                                        bl = idx == 0,
                                        tr = idx == gains.lastIndex,
                                        br = idx == gains.lastIndex,
                                        outer = 14.dp,
                                        inner = 4.dp,
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.weight(1f).height(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            label,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Seek step duration
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .settingsScrollAnchor("Seek step duration", RoundedCornerShape(20.dp)),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Replay10, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Seek step duration · ${settings.seekStepSec}s", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Double-tap left or right on Now Playing artwork to seek", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val steps = listOf(5, 10, 15, 30)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        steps.forEachIndexed { idx, sec ->
                            val selected = settings.seekStepSec == sec
                            Surface(
                                onClick = { onSeekStepChange(sec) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == steps.lastIndex,
                                    br = idx == steps.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "${sec}s",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Session & Screen
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Session & screen")

            SettingsItemTile(
                shape = RoundedCornerShape(20.dp),
                icon = Icons.Rounded.PowerSettingsNew,
                title = "Stop music on task clear",
                subtitle = "Stop playback when Orbitsync is swiped away from Recent Apps",
                trailing = { SettingsToggleSwitch(settings.stopOnTaskClear, onStopOnTaskClearChange) },
            )

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.StayCurrentPortrait, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Keep screen awake", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Prevent the display from dimming while viewing player or lyrics", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val modes = listOf("NONE" to "Off", "PLAYER" to "Now Playing", "LYRICS" to "Lyrics only")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        modes.forEachIndexed { idx, (key, label) ->
                            val selected = settings.keepScreenOnMode == key
                            Surface(
                                onClick = { onKeepScreenOnChange(key) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == modes.lastIndex,
                                    br = idx == modes.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


internal fun buildWordAnimatedLyric(
    text: String,
    progress: Float,
    style: String,
    activeColor: Color,
    accentColor: Color,
    dimColor: Color,
): AnnotatedString {
    val clamped = progress.coerceIn(0f, 1f)
    if (style == "OFF" || text.isBlank()) {
        return buildAnnotatedString {
            withStyle(SpanStyle(color = activeColor, fontWeight = FontWeight.Bold)) {
                append(text)
            }
        }
    }

    val words = text.split(" ").filter { it.isNotEmpty() }
    if (words.isEmpty()) {
        return buildAnnotatedString { append(text) }
    }

    val totalWeight = words.sumOf { (it.length + 1).coerceAtLeast(2) }.toFloat()
    var cursor = 0f

    return buildAnnotatedString {
        words.forEachIndexed { idx, word ->
            val weight = (word.length + 1).coerceAtLeast(2).toFloat()
            val startFrac = cursor / totalWeight
            val endFrac = (cursor + weight) / totalWeight
            cursor += weight

            val wordFill = if (endFrac > startFrac) {
                ((clamped - startFrac) / (endFrac - startFrac)).coerceIn(0f, 1f)
            } else {
                1f
            }

            val targetBright = if (style == "KARAOKE") accentColor else activeColor
            val blendedColor = lerp(dimColor, targetBright, wordFill)

            withStyle(
                SpanStyle(
                    color = blendedColor,
                    fontWeight = if (wordFill > 0.4f) FontWeight.Bold else FontWeight.SemiBold,
                ),
            ) {
                append(word)
            }
            if (idx < words.lastIndex) {
                append(" ")
            }
        }
    }
}

@Composable
private fun OrbitsyncLyricsStudio(
    settings: AppSettings,
    onSyncedLyricsChange: (Boolean) -> Unit,
    onLyricsAutoScrollChange: (Boolean) -> Unit,
    onLyricsTapToSeekChange: (Boolean) -> Unit,
    onLyricsShowActiveInPlayerChange: (Boolean) -> Unit,
    onLyricsTapArtworkChange: (Boolean) -> Unit,
    onLyricsHideControlsFullscreenChange: (Boolean) -> Unit,
    onLyricsOffsetChange: (Int) -> Unit,
    onLyricsTextSizeChange: (Int) -> Unit,
    onLyricsLineSpacingChange: (Float) -> Unit,
    onLyricsBlurChange: (Boolean) -> Unit,
    onLyricsGlowChange: (Boolean) -> Unit,
    onLyricsAlignmentChange: (String) -> Unit,
    onLyricsWordAnimationChange: (String) -> Unit,
) {
    val previewAlign = when (settings.lyricsAlignment) {
        "CENTER" -> TextAlign.Center
        "END" -> TextAlign.End
        else -> TextAlign.Start
    }
    val previewSize = settings.lyricsTextSizeSp.coerceIn(18, 32)
    val previewLineHeight = (previewSize * settings.lyricsLineSpacing).sp
    val offsetLabel = when {
        settings.lyricsOffsetMs == 0 -> "In sync"
        settings.lyricsOffsetMs > 0 -> "+${settings.lyricsOffsetMs} ms earlier"
        else -> "${settings.lyricsOffsetMs} ms later"
    }

    // Continuous looping Live Lyrics Preview line index (only changes every 2.8s — zero parent lag!)
    val sampleLines = remember {
        listOf(
            "Drifting through the quiet night",
            "Every sound aligns in orbit",
            "Clear and weightless in the dark",
            "Echoes glowing through the stars",
        )
    }
    var previewLineIdx by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(2_800L)
            previewLineIdx = (previewLineIdx + 1) % sampleLines.size
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Clean Animated Live Lyrics Preview Card with Lyrics header label
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Lyrics",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                AnimatedContent(
                    targetState = previewLineIdx,
                    transitionSpec = {
                        (slideInVertically(animationSpec = tween(380)) { it / 3 } + fadeIn(tween(320))) togetherWith
                            (slideOutVertically(animationSpec = tween(320)) { -it / 3 } + fadeOut(tween(240)))
                    },
                    label = "live_lyrics_loop",
                ) { idx ->
                    val pLine = sampleLines[(idx - 1 + sampleLines.size) % sampleLines.size]
                    val cLine = sampleLines[idx]
                    val nLine = sampleLines[(idx + 1) % sampleLines.size]

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            pLine,
                            fontSize = (previewSize * 0.72f).sp,
                            lineHeight = (previewSize * 0.72f * settings.lyricsLineSpacing).sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = previewAlign,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (settings.lyricsBlurEnabled) Modifier.blur(2.dp) else Modifier),
                        )
                        LoopingActivePreviewLine(
                            text = cLine,
                            isActive = idx == previewLineIdx,
                            style = settings.lyricsWordAnimation,
                            fontSizeSp = previewSize,
                            lineHeightMultiplier = settings.lyricsLineSpacing,
                            textAlign = previewAlign,
                        )
                        Text(
                            nLine,
                            fontSize = (previewSize * 0.72f).sp,
                            lineHeight = (previewSize * 0.72f * settings.lyricsLineSpacing).sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = previewAlign,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (settings.lyricsBlurEnabled) Modifier.blur(2.dp) else Modifier),
                        )
                    }
                }
            }
        }

        // 2. Sync & Behavior
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Sync & behavior")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 6),
                    icon = Icons.Rounded.Sync,
                    title = "Time-synced lyrics",
                    subtitle = "Highlight active lyric lines with live playback timestamps",
                    trailing = { SettingsToggleSwitch(settings.syncedLyrics, onSyncedLyricsChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 6),
                    icon = Icons.Rounded.Lyrics,
                    title = "Auto-scroll lyrics",
                    subtitle = "Automatically center the active line as the song plays",
                    trailing = { SettingsToggleSwitch(settings.lyricsAutoScroll, onLyricsAutoScrollChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 6),
                    icon = Icons.Rounded.TouchApp,
                    title = "Tap lyrics to seek",
                    subtitle = "Jump directly to any synced lyric line when tapped",
                    trailing = { SettingsToggleSwitch(settings.lyricsTapToSeek, onLyricsTapToSeekChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(3, 6),
                    icon = Icons.Rounded.Image,
                    title = "Tap artwork for lyrics",
                    subtitle = "Tap album art in the player to open lyrics and hide the Lyrics button",
                    trailing = { SettingsToggleSwitch(settings.lyricsTapArtworkToShow, onLyricsTapArtworkChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(4, 6),
                    icon = Icons.Rounded.Subtitles,
                    title = "Active lyric line in player",
                    subtitle = "Show a live single-line lyric banner on the Now Playing screen",
                    trailing = { SettingsToggleSwitch(settings.lyricsShowActiveInPlayer, onLyricsShowActiveInPlayerChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(5, 6),
                    icon = Icons.Rounded.Fullscreen,
                    title = "Hide media controls in fullscreen",
                    subtitle = "Immersive lyrics view without the bottom playback bar",
                    trailing = { SettingsToggleSwitch(settings.lyricsHideControlsFullscreen, onLyricsHideControlsFullscreenChange) },
                )
            }

            // Global Lyrics Offset Controller
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Global lyrics offset", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Fine-tune timing across all songs (-1.5s to +1.5s)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (settings.lyricsOffsetMs != 0) {
                            IconButton(onClick = { onLyricsOffsetChange(0) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.RestartAlt, "Reset offset", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onLyricsOffsetChange((settings.lyricsOffsetMs - 50).coerceAtLeast(-1500)) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Remove, "Delay 50ms", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                "${if (settings.lyricsOffsetMs > 0) "+" else ""}${settings.lyricsOffsetMs} ms",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                offsetLabel,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            onClick = { onLyricsOffsetChange((settings.lyricsOffsetMs + 50).coerceAtMost(1500)) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(42.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Add, "Advance 50ms", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Slider(
                        value = settings.lyricsOffsetMs.toFloat(),
                        onValueChange = { onLyricsOffsetChange((it / 50f).toInt() * 50) },
                        valueRange = -1500f..1500f,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                }
            }
        }

        // 3. Typography & Stage
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Typography & stage")

            // Word-by-word animation style selector
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Word-by-word animation", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Smooth progressive word illumination while singing along", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val animStyles = listOf(
                        "APPLE_MUSIC" to "Fluid",
                        "KARAOKE" to "Karaoke",
                        "OFF" to "Line only",
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        animStyles.forEachIndexed { idx, (key, label) ->
                            val selected = settings.lyricsWordAnimation == key
                            Surface(
                                onClick = { onLyricsWordAnimationChange(key) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == animStyles.lastIndex,
                                    br = idx == animStyles.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Text Size Slider
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.FormatSize, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Lyrics text size", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${settings.lyricsTextSizeSp} sp active line size", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (settings.lyricsTextSizeSp != 26) {
                            IconButton(onClick = { onLyricsTextSizeChange(26) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.RestartAlt, "Reset size", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Slider(
                        value = settings.lyricsTextSizeSp.toFloat(),
                        onValueChange = { onLyricsTextSizeChange(it.toInt()) },
                        valueRange = 18f..36f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                }
            }

            // Line Spacing Slider
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.FormatLineSpacing, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Line spacing", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text("${String.format(java.util.Locale.US, "%.1fx", settings.lyricsLineSpacing)} vertical breathing room", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (kotlin.math.abs(settings.lyricsLineSpacing - 1.3f) > 0.05f) {
                            IconButton(onClick = { onLyricsLineSpacingChange(1.3f) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.RestartAlt, "Reset spacing", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Slider(
                        value = settings.lyricsLineSpacing,
                        onValueChange = { onLyricsLineSpacingChange((it * 10f).toInt() / 10f) },
                        valueRange = 1.1f..1.8f,
                        steps = 6,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        ),
                    )
                }
            }

            // Alignment Selector
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.FormatAlignCenter, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Lyrics alignment", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Choose how lyrics align in preview and fullscreen", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val alignments = listOf("START" to "Left", "CENTER" to "Center", "END" to "Right")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        alignments.forEachIndexed { idx, (key, label) ->
                            val selected = settings.lyricsAlignment == key
                            Surface(
                                onClick = { onLyricsAlignmentChange(key) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == alignments.lastIndex,
                                    br = idx == alignments.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 1),
                    icon = Icons.Rounded.BlurOn,
                    title = "Progressive lyrics blur",
                    subtitle = "Softly blur distant lines while keeping the active line crisp",
                    trailing = { SettingsToggleSwitch(settings.lyricsBlurEnabled, onLyricsBlurChange) },
                )
            }
        }
    }
}


@Composable
private fun OrbitsyncPrivacyVault(
    settings: AppSettings,
    cacheRepo: AppCacheRepository,
    onPauseHistoryChange: (Boolean) -> Unit,
    onPauseSearchHistoryChange: (Boolean) -> Unit,
    onHideRecentSearchesChange: (Boolean) -> Unit,
    onBlockScreenshotsChange: (Boolean) -> Unit,
    onHistoryMinDurationChange: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onRequestResetStats: () -> Unit,
) {
    val context = LocalContext.current
    var statsRefreshKey by remember { mutableIntStateOf(0) }
    val snapshot = remember(statsRefreshKey) { cacheRepo.get() }
    val isIncognito = settings.pauseHistory && settings.pauseSearchHistory

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Material 3 Expressive Connected Privacy Module
        val toggleIncognito: () -> Unit = {
            val next = !isIncognito
            onPauseHistoryChange(next)
            onPauseSearchHistoryChange(next)
            Toast.makeText(
                context.applicationContext,
                if (next) "Incognito session enabled" else "Incognito session disabled",
                Toast.LENGTH_SHORT,
            ).show()
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
                onClick = toggleIncognito,
                shape = tileShape(tl = true, tr = true, bl = false, br = false, outer = 24.dp, inner = 6.dp),
                color = if (isIncognito) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (isIncognito) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (isIncognito) Icons.Rounded.VisibilityOff else Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = if (isIncognito) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isIncognito) "Incognito active" else "Incognito session",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isIncognito) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isIncognito) "History & searches paused" else "Pause history & search recording",
                            fontSize = 12.sp,
                            color = if (isIncognito) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    SettingsToggleSwitch(checked = isIncognito, onCheckedChange = { toggleIncognito() })
                }
            }
            val privacyStats = listOf(
                "${snapshot.listeningHistory.size}" to "History",
                "${snapshot.recentSearches.size}" to "Searches",
                "${snapshot.playEvents.size}" to "Plays",
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                privacyStats.forEachIndexed { idx, (value, label) ->
                    Surface(
                        shape = tileShape(
                            tl = false,
                            tr = false,
                            bl = idx == 0,
                            br = idx == privacyStats.lastIndex,
                            outer = 24.dp,
                            inner = 6.dp,
                        ),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = value,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // 2. History & Search Privacy
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("History & search")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 3),
                    icon = Icons.Rounded.PauseCircleOutline,
                    title = "Pause listening history",
                    subtitle = "Stop recording new plays in history and statistics",
                    trailing = { SettingsToggleSwitch(settings.pauseHistory, onPauseHistoryChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 3),
                    icon = Icons.Rounded.SearchOff,
                    title = "Pause search history",
                    subtitle = "Do not save new search queries to recent searches",
                    trailing = { SettingsToggleSwitch(settings.pauseSearchHistory, onPauseSearchHistoryChange) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 3),
                    icon = Icons.Rounded.VisibilityOff,
                    title = "Hide recent searches",
                    subtitle = "Hide saved search suggestions on the Search tab without deleting them",
                    trailing = { SettingsToggleSwitch(settings.hideRecentSearches, onHideRecentSearchesChange) },
                )
            }

            // Minimum history duration selector
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Timer, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text(
                                "Minimum play duration · ${if (settings.historyMinDurationSec == 0) "Instant" else "${settings.historyMinDurationSec}s"}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                "Listening threshold before a track is counted in statistics",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    val steps = listOf(0 to "Instant", 15 to "15s", 30 to "30s", 60 to "60s")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        steps.forEachIndexed { idx, (sec, label) ->
                            val selected = settings.historyMinDurationSec == sec
                            Surface(
                                onClick = { onHistoryMinDurationChange(sec) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == steps.lastIndex,
                                    br = idx == steps.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Device & Screen Security
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Device security")
            SettingsItemTile(
                shape = RoundedCornerShape(20.dp),
                icon = Icons.Rounded.NoPhotography,
                title = "Block screenshots & Recents preview",
                subtitle = "Prevents screenshots, screen recording, and hides Orbitsync in Recent Apps",
                trailing = { SettingsToggleSwitch(settings.blockScreenshots, onBlockScreenshotsChange) },
            )
        }

        // 4. Local Data & Diagnostics
        var pendingPrivacyConfirm by remember { mutableStateOf<String?>(null) }
        if (pendingPrivacyConfirm != null) {
            val isHistory = pendingPrivacyConfirm == "HISTORY"
            AlertDialog(
                onDismissRequest = { pendingPrivacyConfirm = null },
                title = {
                    Text(
                        if (isHistory) "Clear listening history?" else "Clear search history?",
                        fontWeight = FontWeight.Bold,
                    )
                },
                text = {
                    Text(
                        if (isHistory) {
                            "Are you sure you want to permanently delete your recent playback history from this device?"
                        } else {
                            "Are you sure you want to permanently delete all saved recent search queries from this device?"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (isHistory) {
                                onClearHistory()
                                statsRefreshKey++
                                Toast.makeText(context.applicationContext, "Listening history cleared", Toast.LENGTH_SHORT).show()
                            } else {
                                onClearRecentSearches()
                                statsRefreshKey++
                                Toast.makeText(context.applicationContext, "Search history cleared", Toast.LENGTH_SHORT).show()
                            }
                            pendingPrivacyConfirm = null
                        },
                    ) { Text("Delete", fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { pendingPrivacyConfirm = null }) { Text("Cancel") }
                },
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Local data")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 3),
                    icon = Icons.Rounded.History,
                    title = "Clear listening history",
                    subtitle = "Remove your recent playback history list",
                    onClick = { pendingPrivacyConfirm = "HISTORY" },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 3),
                    icon = Icons.Rounded.Search,
                    title = "Clear search history",
                    subtitle = "Remove all saved recent search queries from this device",
                    onClick = { pendingPrivacyConfirm = "SEARCH" },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 3),
                    icon = Icons.Rounded.DeleteOutline,
                    title = "Reset listening statistics",
                    subtitle = "Clear play counts, listening duration, and activity graph",
                    onClick = onRequestResetStats,
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
            }
        }
    }
}


@Composable
private fun OrbitsyncBackupHub(
    cacheRepo: AppCacheRepository,
    onExportBackup: () -> Unit,
    onRestoreBackup: () -> Unit,
    onMergeBackup: () -> Unit,
    onPlaylistImported: (UserPlaylist) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snapshot = remember { cacheRepo.get() }
    val snapshotSizeLabel = remember(snapshot) { formatStorageBytes(cacheRepo.cacheSizeBytes()) }

    var showYtLinkDialog by remember { mutableStateOf(false) }
    var showPasteTextDialog by remember { mutableStateOf(false) }
    var ytLinkInput by remember { mutableStateOf("") }
    var pasteNameInput by remember { mutableStateOf("Imported Playlist") }
    var pasteTracksInput by remember { mutableStateOf("") }
    var importProgressText by remember { mutableStateOf<String?>(null) }

    fun importTrackQueries(playlistName: String, queries: List<String>) {
        val cleanQueries = queries.map { it.trim() }.filter { it.length >= 2 }.distinct().take(60)
        if (cleanQueries.isEmpty()) {
            Toast.makeText(context.applicationContext, "No tracks found to import", Toast.LENGTH_SHORT).show()
            return
        }
        scope.launch {
            importProgressText = "Resolving 0 / ${cleanQueries.size} tracks…"
            val resolved = mutableListOf<Track>()
            withContext(Dispatchers.IO) {
                cleanQueries.forEachIndexed { idx, q ->
                    withContext(Dispatchers.Main) {
                        importProgressText = "Resolving ${idx + 1} / ${cleanQueries.size}: $q"
                    }
                    val match = runCatching { NewPipeClient.searchMusic(q).firstOrNull() }.getOrNull()
                    if (match != null && resolved.none { it.id == match.id }) {
                        resolved.add(match)
                    }
                }
            }
            importProgressText = null
            if (resolved.isNotEmpty()) {
                val finalName = playlistName.trim().ifBlank { "Imported Playlist" }
                onPlaylistImported(
                    UserPlaylist(
                        id = "pl_imp_${System.currentTimeMillis()}",
                        name = finalName,
                        tracks = resolved,
                    ),
                )
                Toast.makeText(
                    context.applicationContext,
                    "Imported \"$finalName\" (${resolved.size} tracks)",
                    Toast.LENGTH_LONG,
                ).show()
            } else {
                Toast.makeText(context.applicationContext, "Could not match any tracks", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val playlistFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val rawText = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            val parsedQueries = parsePlaylistFileToQueries(rawText)
            val fallbackName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.ifBlank { "Imported Playlist" }
                ?: "Imported Playlist"
            importTrackQueries(fallbackName, parsedQueries)
        }
    }

    if (importProgressText != null) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Importing playlist", fontWeight = FontWeight.Bold) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp)
                    Text(importProgressText.orEmpty(), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            confirmButton = {},
        )
    }

    if (showYtLinkDialog) {
        AlertDialog(
            onDismissRequest = { showYtLinkDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Import YouTube Music playlist", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Paste a public YouTube or YouTube Music playlist URL (or playlist ID starting with PL / OLAK).",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = ytLinkInput,
                        onValueChange = { ytLinkInput = it },
                        placeholder = { Text("https://music.youtube.com/playlist?list=…", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val raw = ytLinkInput.trim()
                        showYtLinkDialog = false
                        if (raw.isNotBlank()) {
                            scope.launch {
                                importProgressText = "Fetching playlist tracks…"
                                val normalizedUrl = normalizeYouTubePlaylistUrl(raw)
                                val detail = withContext(Dispatchers.IO) {
                                    runCatching {
                                        NewPipeClient.loadAlbumTracks(
                                            AlbumSummary(
                                                id = normalizedUrl.substringAfter("list=", raw).substringBefore("&"),
                                                title = "YouTube Playlist",
                                                artist = "YouTube Music",
                                                url = normalizedUrl,
                                            ),
                                        )
                                    }.getOrNull()
                                }
                                importProgressText = null
                                val tracks = detail?.tracks.orEmpty()
                                if (tracks.isNotEmpty()) {
                                    val name = detail?.album?.title?.takeIf { it.isNotBlank() && it != "YouTube Playlist" }
                                        ?: "YouTube Playlist"
                                    onPlaylistImported(
                                        UserPlaylist(
                                            id = "pl_yt_${System.currentTimeMillis()}",
                                            name = name,
                                            tracks = tracks,
                                        ),
                                    )
                                    ytLinkInput = ""
                                    Toast.makeText(
                                        context.applicationContext,
                                        "Imported \"$name\" (${tracks.size} tracks)",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        context.applicationContext,
                                        "Could not load playlist. Make sure it is public.",
                                        Toast.LENGTH_LONG,
                                    ).show()
                                }
                            }
                        }
                    },
                ) {
                    Text("Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showYtLinkDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showPasteTextDialog) {
        AlertDialog(
            onDismissRequest = { showPasteTextDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Import from tracklist", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pasteNameInput,
                        onValueChange = { pasteNameInput = it },
                        label = { Text("Playlist name") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = pasteTracksInput,
                        onValueChange = { pasteTracksInput = it },
                        label = { Text("Songs (one per line)") },
                        placeholder = { Text("Blinding Lights - The Weeknd\nStarboy - The Weeknd", fontSize = 12.sp) },
                        minLines = 4,
                        maxLines = 6,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val name = pasteNameInput.trim().ifBlank { "Imported Playlist" }
                        val lines = parsePlaylistFileToQueries(pasteTracksInput)
                        showPasteTextDialog = false
                        pasteTracksInput = ""
                        importTrackQueries(name, lines)
                    },
                ) {
                    Text("Import", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPasteTextDialog = false }) { Text("Cancel") }
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Material 3 Expressive Connected Backup Module
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val backupMetrics = listOf(
                "${snapshot.savedTracks.size}" to "Saved",
                "${snapshot.playlists.size}" to "Playlists",
                snapshotSizeLabel to "Backup",
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                backupMetrics.forEachIndexed { idx, (value, label) ->
                    Surface(
                        shape = tileShape(
                            tl = idx == 0,
                            tr = idx == backupMetrics.lastIndex,
                            bl = false,
                            br = false,
                            outer = 24.dp,
                            inner = 6.dp,
                        ),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = value,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Surface(
                    onClick = onExportBackup,
                    shape = tileShape(tl = false, tr = false, bl = true, br = false, outer = 24.dp, inner = 6.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f).height(50.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Backup, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Back up", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Surface(
                    onClick = onRestoreBackup,
                    shape = tileShape(tl = false, tr = false, bl = false, br = true, outer = 24.dp, inner = 6.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f).height(50.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Restore, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
        }

        // 2. Backup & Restore Options
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Backup & restore")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 3),
                    icon = Icons.Rounded.Backup,
                    title = "Export full backup",
                    subtitle = "Save playlists, saved songs, history, and stats as JSON",
                    onClick = onExportBackup,
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 3),
                    icon = Icons.Rounded.Restore,
                    title = "Restore backup (replace)",
                    subtitle = "Restore your library from an Orbitsync backup file",
                    onClick = onRestoreBackup,
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 3),
                    icon = Icons.AutoMirrored.Rounded.MergeType,
                    title = "Merge backup into library",
                    subtitle = "Import playlists, likes, and stats while keeping your current library",
                    onClick = onMergeBackup,
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
            }
        }

        // 3. Playlist Imports
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Playlist imports")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 3),
                    icon = Icons.Rounded.Link,
                    title = "YouTube / YouTube Music link",
                    subtitle = "Paste any public playlist link or ID to import all tracks",
                    onClick = { showYtLinkDialog = true },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 3),
                    icon = Icons.Rounded.Description,
                    title = "Import from file (M3U, M3U8, CSV, TXT)",
                    subtitle = "Bring playlists exported from Spotify, Apple Music, or other players",
                    onClick = { playlistFileLauncher.launch(arrayOf("text/*", "audio/x-mpegurl", "application/vnd.apple.mpegurl", "*/*")) },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 3),
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    title = "Paste tracklist",
                    subtitle = "Type or paste song titles (one per line) to build a playlist automatically",
                    onClick = { showPasteTextDialog = true },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
            }
        }
    }
}

private fun normalizeYouTubePlaylistUrl(input: String): String {
    val trimmed = input.trim()
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        return trimmed
    }
    return "https://music.youtube.com/playlist?list=$trimmed"
}

private fun parsePlaylistFileToQueries(raw: String): List<String> {
    val lines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
    if (lines.isEmpty()) return emptyList()

    // M3U / M3U8 format: extract display names after "#EXTINF:duration,"
    if (lines.any { it.startsWith("#EXTINF:", ignoreCase = true) }) {
        return lines
            .filter { it.startsWith("#EXTINF:", ignoreCase = true) }
            .mapNotNull { line -> line.substringAfter(",", "").trim().takeIf { it.isNotBlank() } }
    }

    // CSV format (e.g. Exportify / TuneMyMusic): header row with Track Name / Artist Name
    val headerLower = lines.first().lowercase()
    if (headerLower.contains(",") && (headerLower.contains("track") || headerLower.contains("title") || headerLower.contains("artist"))) {
        val cols = lines.first().split(",").map { it.trim().trim('"').lowercase() }
        val titleIdx = cols.indexOfFirst { it.contains("track") || it.contains("title") || it == "name" }.coerceAtLeast(0)
        val artistIdx = cols.indexOfFirst { it.contains("artist") }
        return lines.drop(1).mapNotNull { row ->
            val fields = row.split(",").map { it.trim().trim('"') }
            val t = fields.getOrNull(titleIdx).orEmpty()
            val a = if (artistIdx >= 0) fields.getOrNull(artistIdx).orEmpty() else ""
            when {
                t.isNotBlank() && a.isNotBlank() -> "$t $a"
                t.isNotBlank() -> t
                else -> null
            }
        }
    }

    // Plain text / TXT format (one "Song - Artist" per line)
    return lines.filterNot { it.startsWith("#") || it.startsWith("http://") || it.startsWith("https://") }
}


@Composable
private fun OrbitsyncAndroidAutoStudio(
    settings: AppSettings,
    userPlaylists: List<UserPlaylist>,
    onAutoQuickAddPlaylistChange: (String) -> Unit,
    onAutoPinnedPlaylistsChange: (List<String>) -> Unit,
    onAutoShuffleStartChange: (Boolean) -> Unit,
    onAutoOfflinePriorityChange: (Boolean) -> Unit,
    onLaunchDriveMode: () -> Unit,
) {
    var showQuickAddDialog by remember { mutableStateOf(false) }
    var showPinnedDialog by remember { mutableStateOf(false) }

    val quickAddName = userPlaylists.firstOrNull { it.id == settings.autoQuickAddPlaylistId }?.name
        ?: "Not set"
    val validPinnedIds = settings.autoPinnedPlaylistIds.filter { id -> userPlaylists.any { it.id == id } }

    if (showQuickAddDialog) {
        AlertDialog(
            onDismissRequest = { showQuickAddDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Quick-add playlist", fontWeight = FontWeight.Bold) },
            text = {
                if (userPlaylists.isEmpty()) {
                    Text(
                        "Create a playlist in Library → Playlists first to use Quick-add while driving.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        userPlaylists.forEach { pl ->
                            val selected = pl.id == settings.autoQuickAddPlaylistId
                            Surface(
                                onClick = {
                                    onAutoQuickAddPlaylistChange(pl.id)
                                    showQuickAddDialog = false
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            pl.name,
                                            fontSize = 14.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            "${pl.tracks.size} songs",
                                            fontSize = 11.sp,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuickAddDialog = false }) { Text("Close") }
            },
        )
    }

    if (showPinnedDialog) {
        AlertDialog(
            onDismissRequest = { showPinnedDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Pinned driving playlists (${validPinnedIds.size}/6)", fontWeight = FontWeight.Bold) },
            text = {
                if (userPlaylists.isEmpty()) {
                    Text(
                        "Create playlists in Library → Playlists to pin up to 6 for one-tap car playback.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        userPlaylists.forEach { pl ->
                            val orderIndex = validPinnedIds.indexOf(pl.id)
                            val isPinned = orderIndex >= 0
                            Surface(
                                onClick = {
                                    val updated = if (isPinned) {
                                        validPinnedIds.filterNot { it == pl.id }
                                    } else if (validPinnedIds.size < 6) {
                                        validPinnedIds + pl.id
                                    } else {
                                        validPinnedIds
                                    }
                                    onAutoPinnedPlaylistsChange(updated)
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isPinned) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            pl.name,
                                            fontSize = 14.sp,
                                            fontWeight = if (isPinned) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isPinned) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            "${pl.tracks.size} songs",
                                            fontSize = 11.sp,
                                            color = if (isPinned) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (isPinned) {
                                        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                            Text(
                                                "#${orderIndex + 1}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPinnedDialog = false }) { Text("Done", fontWeight = FontWeight.Bold) }
            },
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // 1. Material 3 Expressive Interactive Drive Mode Tile
        Surface(
            onClick = onLaunchDriveMode,
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.DirectionsCar,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Launch Drive Mode",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Car-ready player · ${validPinnedIds.size}/6 pinned",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Launch Drive Mode",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // 2. Driving Playlists & Quick-Add
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SettingsSectionLabel("Car & drive controls")
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                SettingsItemTile(
                    shape = listTileShape(0, 3),
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    title = "Quick-add playlist",
                    subtitle = "Target playlist for the one-tap Quick-Add button while driving",
                    onClick = { showQuickAddDialog = true },
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                quickAddName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                    },
                )
                SettingsItemTile(
                    shape = listTileShape(1, 3),
                    icon = Icons.Rounded.PushPin,
                    title = "Pinned driving playlists",
                    subtitle = "Choose up to 6 playlists for one-tap car playback. Pinned: ${validPinnedIds.size} of 6",
                    onClick = { showPinnedDialog = true },
                    trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                )
                SettingsItemTile(
                    shape = listTileShape(2, 3),
                    icon = Icons.Rounded.DownloadDone,
                    title = "Offline-first in Drive Mode",
                    subtitle = "Prioritize downloaded tracks when driving through low-signal areas",
                    trailing = { SettingsToggleSwitch(settings.autoOfflinePriority, onAutoOfflinePriorityChange) },
                )
            }

            // Playlist Playback Mode Selector
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Rounded.Shuffle, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Pinned playlist playback", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Choose how pinned driving playlists start when tapped", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    val modes = listOf(false to "Play in order", true to "Shuffle immediately")
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        modes.forEachIndexed { idx, (isShuffle, label) ->
                            val selected = settings.autoPlaylistShuffleStart == isShuffle
                            Surface(
                                onClick = { onAutoShuffleStartChange(isShuffle) },
                                shape = tileShape(
                                    tl = idx == 0,
                                    bl = idx == 0,
                                    tr = idx == modes.lastIndex,
                                    br = idx == modes.lastIndex,
                                    outer = 14.dp,
                                    inner = 4.dp,
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.weight(1f).height(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun LoopingActivePreviewLine(
    text: String,
    isActive: Boolean,
    style: String,
    fontSizeSp: Int,
    lineHeightMultiplier: Float,
    textAlign: TextAlign,
) {
    var progress by remember(text, isActive) { mutableFloatStateOf(if (isActive) 0f else 1f) }
    LaunchedEffect(text, isActive, style) {
        if (!isActive || style == "OFF") {
            progress = 1f
            return@LaunchedEffect
        }
        val durationMs = 2_600L
        val startWall = android.os.SystemClock.elapsedRealtime()
        while (true) {
            val elapsed = android.os.SystemClock.elapsedRealtime() - startWall
            val p = (elapsed.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            progress = p
            if (p >= 1f) break
            delay(50L)
        }
    }
    val annotated = buildWordAnimatedLyric(
        text = text,
        progress = progress,
        style = style,
        activeColor = MaterialTheme.colorScheme.onSurface,
        accentColor = MaterialTheme.colorScheme.primary,
        dimColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.34f),
    )
    Text(
        text = annotated,
        fontSize = fontSizeSp.sp,
        lineHeight = (fontSizeSp * lineHeightMultiplier).sp,
        textAlign = textAlign,
        modifier = Modifier.fillMaxWidth(),
    )
}
