package com.orbitsync.music.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Orbitsync Material 3 Expressive Loading Indicator:
 * Rotating, smoothly morphing soft-lobed shape in the active theme palette.
 */
@Composable
internal fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    showContainer: Boolean = true,
) {
    val transition = rememberInfiniteTransition(label = "m3e_loader")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = AnimRepeatMode.Restart,
        ),
        label = "m3e_rot",
    )
    val morph by transition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = AnimRepeatMode.Reverse,
        ),
        label = "m3e_morph",
    )

    Box(
        modifier = modifier
            .size(size)
            .then(
                if (showContainer) {
                    Modifier.background(containerColor, CircleShape)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(if (showContainer) size * 0.62f else size)) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseRadius = (minOf(cx, cy)) * 0.86f
            val lobes = 4
            val steps = 64
            val path = Path()
            for (i in 0..steps) {
                val theta = (2.0 * PI * i / steps).toFloat()
                val r = baseRadius * (1f + morph * cos(lobes * theta))
                val x = cx + r * cos(theta)
                val y = cy + r * sin(theta)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            rotate(degrees = rotation) {
                drawPath(path = path, color = color)
            }
        }
    }
}

@Composable
internal fun ExplicitBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(16.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "E",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            lineHeight = 10.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrackOptionsBottomSheet(
    track: Track,
    isSaved: Boolean,
    isDownloaded: Boolean,
    isDownloading: Boolean,
    onDismiss: () -> Unit,
    onToggleSave: () -> Unit,
    onStartRadio: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleDownload: () -> Unit,
    onViewArtist: () -> Unit,
    onViewAlbum: () -> Unit,
    onShowDetails: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 20.dp),
        ) {
            // Track Header + Save Heart Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Artwork(
                    seed = track.artworkSeed,
                    modifier = Modifier.size(52.dp),
                    rounded = 12.dp,
                    artworkUrl = track.artworkUrl,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = track.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (track.isExplicit) ExplicitBadge()
                    }
                    Text(
                        text = track.artist,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    onClick = onToggleSave,
                    shape = CircleShape,
                    color = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from library" else "Save to library",
                            tint = if (isSaved) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Connected Material 3 action rows
            val options = buildList {
                add(Triple(Icons.Rounded.Radio, "Start radio", onStartRadio))
                add(Triple(Icons.AutoMirrored.Rounded.PlaylistAdd, "Add to playlist", onAddToPlaylist))
                if (onRemoveFromPlaylist != null) {
                    add(Triple(Icons.Rounded.RemoveCircleOutline, "Remove from playlist", onRemoveFromPlaylist))
                }
                add(Triple(Icons.AutoMirrored.Rounded.PlaylistPlay, "Play next", onPlayNext))
                add(Triple(Icons.AutoMirrored.Rounded.QueueMusic, "Add to queue", onAddToQueue))
                add(
                    Triple(
                        if (isDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                        when {
                            isDownloading -> "Downloading…"
                            isDownloaded -> "Remove download"
                            else -> "Download"
                        },
                        onToggleDownload,
                    ),
                )
                add(Triple(Icons.Rounded.Person, "View artist", onViewArtist))
                add(Triple(Icons.Rounded.Album, "View album", onViewAlbum))
                add(Triple(Icons.Rounded.Info, "Details", onShowDetails))
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                options.forEachIndexed { index, (iconVec, label, action) ->
                    Surface(
                        onClick = {
                            onDismiss()
                            action()
                        },
                        shape = listTileShape(index, options.size),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = iconVec,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = label,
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
}

@Composable
internal fun PlaylistPickerDialog(
    track: Track,
    playlists: List<UserPlaylist>,
    onDismiss: () -> Unit,
    onSelectPlaylist: (UserPlaylist) -> Unit,
    onCreateAndAdd: (String) -> Unit,
) {
    var creatingNew by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = {
            Text(
                if (creatingNew) "New playlist" else "Add to playlist",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            if (creatingNew) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { creatingNew = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Create new playlist", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                    if (playlists.isEmpty()) {
                        Text(
                            "No playlists yet. Create one to save \"${track.title}\".",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    } else {
                        playlists.forEach { pl ->
                            Surface(
                                onClick = {
                                    onSelectPlaylist(pl)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.LibraryMusic, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${pl.tracks.size} songs", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (creatingNew) {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) {
                            onCreateAndAdd(newName.trim())
                            onDismiss()
                        }
                    },
                ) {
                    Text("Create & Add", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = { if (creatingNew) creatingNew = false else onDismiss() }) {
                Text(if (creatingNew) "Back" else "Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}

@Composable
internal fun TrackDetailsDialog(
    track: Track,
    isDownloaded: Boolean,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Track details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DetailRow("Title", track.title)
                DetailRow("Artist", track.artist)
                if (track.album.isNotBlank()) DetailRow("Album", track.album)
                if (track.duration.isNotBlank()) DetailRow("Duration", track.duration)
                DetailRow("Track ID", track.id)
                DetailRow("Explicit", if (track.isExplicit) "Yes" else "No")
                DetailRow("Offline", if (isDownloaded) "Downloaded on device" else "Streaming")
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
internal fun HistoryScreen(
    history: List<Track>,
    onBack: () -> Unit,
    onClearHistory: () -> Unit,
    onTrackClick: (Track) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onArtistClick: (String, String?) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            ExpressiveTopAppBar(
                title = "Listening history",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        ) {
            if (history.isEmpty()) {
                item {
                    EmptyState("Songs you play will appear in your listening history.", Icons.Rounded.History)
                }
            } else {
                item {
                    SectionHeader(
                        title = "Recently played",
                        action = "Clear",
                        onAction = onClearHistory,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                itemsIndexed(history, key = { idx, t -> "hist_${idx}_${t.id}" }) { index, track ->
                    ConnectedTrackTile(
                        track = track,
                        shape = listTileShape(index, history.size),
                        onClick = { onTrackClick(track) },
                        onMoreClick = { onTrackMenu(track) },
                        onArtistClick = { onArtistClick(track.artist, track.artistUrl) },
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (index < history.lastIndex) 3.dp else 0.dp,
                        ),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun PlaylistDetailScreen(
    playlist: UserPlaylist,
    onBack: () -> Unit,
    onRename: (String) -> Unit,
    onDelete: () -> Unit,
    onRemoveTrack: (Track) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onDownloadAll: (List<Track>) -> Unit = {},
    onReorderTrack: (Int, Int) -> Unit = { _, _ -> },
    onTrackMenu: ((Track) -> Unit)? = null,
    onPickCoverImage: (Uri) -> Unit = {},
    favoriteTracks: List<Track> = emptyList(),
    downloadedTracks: List<Track> = emptyList(),
    onAddTrack: (Track) -> Unit = {},
    miniPlayer: (@Composable () -> Unit)? = null,
) {
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember(playlist.name) { mutableStateOf(playlist.name) }
    var trackToRemove by remember { mutableStateOf<Track?>(null) }
    var showAddSongsSheet by remember { mutableStateOf(false) }
    var addSongsSource by remember { mutableStateOf("Favorite") }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var sortMode by remember(playlist.id) { mutableStateOf("Older First") }
    var reorderMode by remember(playlist.id) { mutableStateOf(false) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) onPickCoverImage(uri)
    }

    val createdLabel = remember(playlist.createdAtMs) {
        if (playlist.createdAtMs > 0L) {
            runCatching {
                "Created at " + SimpleDateFormat("HH:mm - dd MMMM yyyy", Locale.getDefault()).format(Date(playlist.createdAtMs))
            }.getOrDefault("Created recently")
        } else {
            "Created recently"
        }
    }
    val displayedTracks = remember(playlist.tracks, sortMode) {
        when (sortMode) {
            "Title A–Z" -> playlist.tracks.sortedBy { it.title.lowercase() }
            "Artist A–Z" -> playlist.tracks.sortedBy { it.artist.lowercase() }
            "Newest First" -> playlist.tracks.reversed()
            else -> playlist.tracks
        }
    }
    val canReorder = reorderMode && sortMode == "Older First"
    val existingTrackIds = remember(playlist.tracks) { playlist.tracks.mapTo(HashSet()) { it.id } }

    if (showAddSongsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val sourceTracks = if (addSongsSource == "Favorite") favoriteTracks else downloadedTracks
        ModalBottomSheet(
            onDismissRequest = { showAddSongsSheet = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
            ) {
                Text(
                    text = "Add songs to ${playlist.name}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Favorite" to favoriteTracks.size, "Downloaded" to downloadedTracks.size).forEach { (label, count) ->
                        val selected = addSongsSource == label
                        Surface(
                            onClick = { addSongsSource = label },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Text(
                                text = "$label ($count)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                if (sourceTracks.isEmpty()) {
                    EmptyState(
                        message = if (addSongsSource == "Favorite") "No favorite songs yet." else "No downloaded songs yet.",
                        icon = Icons.Rounded.LibraryMusic,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        itemsIndexed(sourceTracks, key = { idx, t -> "add_${addSongsSource}_${idx}_${t.id}" }) { index, track ->
                            val alreadyAdded = track.id in existingTrackIds
                            Surface(
                                onClick = { if (!alreadyAdded) onAddTrack(track) },
                                shape = listTileShape(index, sourceTracks.size),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().height(60.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Artwork(track.artworkSeed, Modifier.size(42.dp), rounded = 9.dp, artworkUrl = track.artworkUrl)
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (alreadyAdded) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (alreadyAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                                contentDescription = if (alreadyAdded) "Added" else "Add to playlist",
                                                tint = if (alreadyAdded) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(17.dp),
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
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Edit playlist", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (renameText.isNotBlank()) onRename(renameText.trim())
                        showRenameDialog = false
                    },
                ) {
                    Text("Save", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }

    val pendingRemove = trackToRemove
    if (pendingRemove != null) {
        AlertDialog(
            onDismissRequest = { trackToRemove = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Remove song?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove \"${pendingRemove.title}\" from \"${playlist.name}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveTrack(pendingRemove)
                        trackToRemove = null
                    },
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { trackToRemove = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }

    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (miniPlayer != null) 112.dp else 36.dp),
        ) {
            // Full-Bleed Edge-to-Edge Playlist Hero (matching Image 3 in Orbitsync M3E style)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(316.dp),
                ) {
                    val customCover = playlist.coverUri
                    val fallbackArt = playlist.tracks.firstOrNull()?.artworkUrl
                    when {
                        !customCover.isNullOrBlank() -> {
                            AsyncImage(
                                model = customCover,
                                contentDescription = playlist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        !fallbackArt.isNullOrBlank() -> {
                            AsyncImage(
                                model = fallbackArt,
                                contentDescription = playlist.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.surfaceContainerHighest,
                                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                                surfaceColor,
                                            ),
                                        ),
                                    ),
                            )
                        }
                    }

                    // Atmospheric gradient fade into dark Orbitsync surface
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Black.copy(alpha = 0.35f),
                                        0.42f to Color.Black.copy(alpha = 0.12f),
                                        0.76f to surfaceColor.copy(alpha = 0.85f),
                                        1.0f to surfaceColor,
                                    ),
                                ),
                            ),
                    )

                    // Centered Playlist Title + Meta over bottom of hero
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = playlist.name,
                            fontSize = 27.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = createdLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Centered Iconic Action Bar: Shuffle · Wide Play Pill · Download (matching Image 3!)
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { if (displayedTracks.isNotEmpty()) onShuffle(displayedTracks) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Shuffle, "Shuffle playlist", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                        }
                    }
                    Surface(
                        onClick = { if (displayedTracks.isNotEmpty()) onPlayAll(displayedTracks) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.height(50.dp).width(142.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, maxLines = 1, softWrap = false)
                        }
                    }
                    Surface(
                        onClick = { if (playlist.tracks.isNotEmpty()) onDownloadAll(playlist.tracks) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Download, "Download playlist", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            if (playlist.tracks.isNotEmpty()) {
                // Compact "Sort by: ..." dropdown pill (no horizontal selection bar, no track count)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box {
                            Surface(
                                onClick = { sortMenuExpanded = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.Sort,
                                        contentDescription = "Sort",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = "Sort by: $sortMode",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false },
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            ) {
                                listOf("Older First", "Newest First", "Title A–Z", "Artist A–Z").forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option,
                                                fontWeight = if (sortMode == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (sortMode == option) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        onClick = {
                                            sortMode = option
                                            reorderMode = false
                                            sortMenuExpanded = false
                                        },
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (canReorder) "Finish reordering" else "Reorder songs",
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    onClick = {
                                        sortMode = "Older First"
                                        reorderMode = !reorderMode
                                        sortMenuExpanded = false
                                    },
                                )
                            }
                        }

                        if (canReorder) {
                            Surface(
                                onClick = { reorderMode = false },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                            ) {
                                Text(
                                    text = "Done",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            if (playlist.tracks.isEmpty()) {
                item {
                    EmptyState("Tap + at the top right to add songs from Favorites or Downloads.", Icons.Rounded.LibraryMusic)
                }
            } else {
                itemsIndexed(displayedTracks, key = { idx, t -> "pl_${idx}_${t.id}" }) { index, track ->
                    val tileShapeVal = listTileShape(index, displayedTracks.size)
                    Surface(
                        shape = tileShapeVal,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (index < displayedTracks.lastIndex) 3.dp else 0.dp,
                            )
                            .clip(tileShapeVal)
                            .combinedClickable(
                                onClick = { onTrackClick(track, displayedTracks) },
                                onLongClick = { trackToRemove = track },
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 12.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Artwork(track.artworkSeed, Modifier.size(46.dp), rounded = 10.dp, artworkUrl = track.artworkUrl)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp),
                            ) {
                                Text(track.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    track.artist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (canReorder) {
                                IconButton(
                                    onClick = { if (index > 0) onReorderTrack(index, index - 1) },
                                    enabled = index > 0,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.KeyboardArrowUp,
                                        "Move up",
                                        tint = if (index > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                IconButton(
                                    onClick = { if (index < displayedTracks.lastIndex) onReorderTrack(index, index + 1) },
                                    enabled = index < displayedTracks.lastIndex,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.KeyboardArrowDown,
                                        "Move down",
                                        tint = if (index < displayedTracks.lastIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            } else {
                                if (track.duration.isNotBlank()) {
                                    Text(
                                        track.duration,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(end = 2.dp),
                                    )
                                }
                                if (onTrackMenu != null) {
                                    IconButton(onClick = { onTrackMenu(track) }, modifier = Modifier.size(38.dp)) {
                                        Icon(Icons.Rounded.MoreVert, "Track options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating top bar over edge-to-edge hero (matching Image 3!)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onBack,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                }
            }
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                ) {
                    IconButton(onClick = { showAddSongsSheet = true }, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "Add songs from favorites or downloads",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                    IconButton(onClick = { coverPicker.launch("image/*") }, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Change playlist cover",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = { showRenameDialog = true }, modifier = Modifier.size(38.dp)) {
                        Icon(
                            Icons.Rounded.Edit,
                            contentDescription = "Rename playlist",
                            tint = Color.White,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        // Floating Mini Music Player inside playlist when a song is active
        if (miniPlayer != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                miniPlayer()
            }
        }
    }
}
