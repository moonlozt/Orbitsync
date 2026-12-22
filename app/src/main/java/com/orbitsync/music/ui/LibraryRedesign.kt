package com.orbitsync.music.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.orbitsync.music.data.AppCacheRepository
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import java.util.Calendar

private enum class LibraryCollectionView { NONE, FAVORITE, FOLLOWED, MOST_PLAYED, DOWNLOADED, STATISTICS }

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RedesignedLibraryScreen(
    modifier: Modifier,
    topContentPadding: Dp,
    bottomContentPadding: Dp,
    savedTracks: List<Track>,
    downloadedTracks: List<Track>,
    followedArtists: List<ArtistSummary>,
    playlists: List<UserPlaylist>,
    listeningHistory: List<Track>,
    cacheRepo: AppCacheRepository,
    onCreatePlaylist: (String, Uri?) -> Unit,
    onOpenPlaylist: (UserPlaylist) -> Unit,
    onDeletePlaylist: (UserPlaylist) -> Unit = {},
    onTrackSelected: (Track, List<Track>) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onPlayAll: (List<Track>) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onDownloadAll: (List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onOpenStatsCategory: (StatsDetailCategory) -> Unit,
) {
    val activeCollection = LibraryCollectionView.entries.firstOrNull {
        it.name == OrbitsyncSessionState.libraryCollection
    } ?: LibraryCollectionView.NONE
    val setActiveCollection: (LibraryCollectionView) -> Unit = { next ->
        OrbitsyncSessionState.libraryCollection = next.name
    }
    var showCreateDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var playlistToDelete by remember { mutableStateOf<UserPlaylist?>(null) }

    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) pickedCoverUri = uri
    }

    // Today's listening stats for the Statistics mini container
    val todayStats = remember(cacheRepo, listeningHistory) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfTodayMs = cal.timeInMillis
        val todayEvents = cacheRepo.get().playEvents.filter { it.epochMs >= startOfTodayMs }
        val todayCount = todayEvents.size
        val todaySec = todayEvents.sumOf { it.listenedSec }
        val hours = todaySec / 3600L
        val mins = (todaySec % 3600L) / 60L
        val timeLabel = when {
            hours > 0L -> "${hours}h ${mins}m"
            mins > 0L -> "${mins}m"
            else -> "0m"
        }
        todayCount to timeLabel
    }
    val todayListens = todayStats.first
    val todayListeningLabel = todayStats.second

    // Compute Most Played tracks from PlayEvents + listening history
    val mostPlayedTracks = remember(listeningHistory, savedTracks, downloadedTracks, cacheRepo) {
        val events = cacheRepo.get().playEvents
        if (events.isEmpty()) {
            listeningHistory
        } else {
            val counts = events.groupingBy { it.trackId }.eachCount()
            val trackLookup = (listeningHistory + savedTracks + downloadedTracks).associateBy { it.id }
            counts.entries
                .sortedByDescending { it.value }
                .mapNotNull { (id, _) ->
                    trackLookup[id] ?: events.lastOrNull { it.trackId == id }?.let { ev ->
                        Track(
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
                .take(50)
        }
    }

    val pendingDelete = playlistToDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { playlistToDelete = null },
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            title = { Text("Delete playlist?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
            text = { Text("Delete \"${pendingDelete.name}\"? Your downloaded files will not be deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePlaylist(pendingDelete)
                        playlistToDelete = null
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { playlistToDelete = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
        )
    }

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
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePlaylist(newPlaylistName, null)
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

    AnimatedContent(
        targetState = activeCollection,
        transitionSpec = {
            (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.97f)) togetherWith fadeOut(tween(130))
        },
        label = "library_collection_transition",
        modifier = modifier.fillMaxSize(),
    ) { currentCollection ->
    // Playlist-style edge-to-edge view for Favorite (4-artwork collage hero + Shuffle / Play / Download)
    if (currentCollection == LibraryCollectionView.FAVORITE) {
        val surfaceColor = MaterialTheme.colorScheme.surface
        val collageTracks = remember(savedTracks) {
            savedTracks.distinctBy { it.artworkUrl ?: it.id }.take(4)
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(surfaceColor),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomContentPadding),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(304.dp),
                    ) {
                        when {
                            collageTracks.size >= 4 -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Artwork(collageTracks[0].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[0].artworkUrl)
                                        Artwork(collageTracks[1].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[1].artworkUrl)
                                    }
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Artwork(collageTracks[2].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[2].artworkUrl)
                                        Artwork(collageTracks[3].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[3].artworkUrl)
                                    }
                                }
                            }
                            collageTracks.size >= 2 -> {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Artwork(collageTracks[0].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[0].artworkUrl)
                                    Artwork(collageTracks[1].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[1].artworkUrl)
                                }
                            }
                            collageTracks.size == 1 -> {
                                Artwork(
                                    seed = collageTracks[0].artworkSeed,
                                    modifier = Modifier.fillMaxSize(),
                                    rounded = 0.dp,
                                    artworkUrl = collageTracks[0].artworkUrl,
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

                        // Smooth fade into Orbitsync dark surface
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Black.copy(alpha = 0.35f),
                                            0.42f to Color.Black.copy(alpha = 0.14f),
                                            0.76f to surfaceColor.copy(alpha = 0.85f),
                                            1.0f to surfaceColor,
                                        ),
                                    ),
                                ),
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Favorite",
                                fontSize = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${savedTracks.size} songs",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Shuffle · Play · Download
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { if (savedTracks.isNotEmpty()) onShuffle(savedTracks) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Shuffle, "Shuffle favorites", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            onClick = { if (savedTracks.isNotEmpty()) onPlayAll(savedTracks) },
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
                            onClick = { if (savedTracks.isNotEmpty()) onDownloadAll(savedTracks) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Download, "Download favorites", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                if (savedTracks.isEmpty()) {
                    item {
                        EmptyState("Tap the heart icon on any song to save it to your Favorites.", Icons.Rounded.FavoriteBorder)
                    }
                } else {
                    itemsIndexed(savedTracks, key = { idx, t -> "fav_${idx}_${t.id}" }) { index, track ->
                        ConnectedTrackTile(
                            track = track,
                            shape = listTileShape(index, savedTracks.size),
                            onClick = { onTrackSelected(track, savedTracks) },
                            onMoreClick = { onTrackMenu(track) },
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (index < savedTracks.lastIndex) 3.dp else 0.dp,
                            ),
                        )
                    }
                }
            }

            // Floating translucent Back button over hero
            Surface(
                onClick = { setActiveCollection(LibraryCollectionView.NONE) },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, top = 12.dp)
                    .size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                }
            }
        }
        return@AnimatedContent
    }

    // Playlist-style edge-to-edge view for Downloaded (collage hero + Play & Shuffle only)
    if (currentCollection == LibraryCollectionView.DOWNLOADED) {
        val surfaceColor = MaterialTheme.colorScheme.surface
        val collageTracks = remember(downloadedTracks) {
            downloadedTracks.distinctBy { it.artworkUrl ?: it.id }.take(4)
        }
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(surfaceColor),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = bottomContentPadding),
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(304.dp),
                    ) {
                        when {
                            collageTracks.size >= 4 -> {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Artwork(collageTracks[0].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[0].artworkUrl)
                                        Artwork(collageTracks[1].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[1].artworkUrl)
                                    }
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Artwork(collageTracks[2].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[2].artworkUrl)
                                        Artwork(collageTracks[3].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[3].artworkUrl)
                                    }
                                }
                            }
                            collageTracks.size >= 2 -> {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Artwork(collageTracks[0].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[0].artworkUrl)
                                    Artwork(collageTracks[1].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = collageTracks[1].artworkUrl)
                                }
                            }
                            collageTracks.size == 1 -> {
                                Artwork(
                                    seed = collageTracks[0].artworkSeed,
                                    modifier = Modifier.fillMaxSize(),
                                    rounded = 0.dp,
                                    artworkUrl = collageTracks[0].artworkUrl,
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

                        // Smooth fade into Orbitsync dark surface
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Black.copy(alpha = 0.35f),
                                            0.42f to Color.Black.copy(alpha = 0.14f),
                                            0.76f to surfaceColor.copy(alpha = 0.85f),
                                            1.0f to surfaceColor,
                                        ),
                                    ),
                                ),
                        )

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "Downloaded",
                                fontSize = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${downloadedTracks.size} offline songs",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // Play & Shuffle ONLY (no download button)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { if (downloadedTracks.isNotEmpty()) onShuffle(downloadedTracks) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Shuffle, "Shuffle downloaded", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            onClick = { if (downloadedTracks.isNotEmpty()) onPlayAll(downloadedTracks) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.height(50.dp).width(152.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Play", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                    Spacer(Modifier.height(18.dp))
                }

                if (downloadedTracks.isEmpty()) {
                    item {
                        EmptyState("Tap the three dots on any song and choose Download to save it offline.", Icons.Rounded.LibraryMusic)
                    }
                } else {
                    itemsIndexed(downloadedTracks, key = { idx, t -> "dl_${idx}_${t.id}" }) { index, track ->
                        ConnectedTrackTile(
                            track = track,
                            shape = listTileShape(index, downloadedTracks.size),
                            onClick = { onTrackSelected(track, downloadedTracks) },
                            onMoreClick = { onTrackMenu(track) },
                            modifier = Modifier.padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (index < downloadedTracks.lastIndex) 3.dp else 0.dp,
                            ),
                        )
                    }
                }
            }

            // Floating translucent Back button over hero
            Surface(
                onClick = { setActiveCollection(LibraryCollectionView.NONE) },
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(start = 16.dp, top = 12.dp)
                    .size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                }
            }
        }
        return@AnimatedContent
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topContentPadding + 8.dp, bottom = bottomContentPadding),
    ) {
        // Inline Sub-View when user taps Favorite / Followed / Most Played / Statistics
        if (currentCollection != LibraryCollectionView.NONE) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { setActiveCollection(LibraryCollectionView.NONE) },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (activeCollection) {
                            LibraryCollectionView.FAVORITE -> "Favorite"
                            LibraryCollectionView.FOLLOWED -> "Followed"
                            LibraryCollectionView.MOST_PLAYED -> "Most Played"
                            LibraryCollectionView.DOWNLOADED -> "Downloaded"
                            LibraryCollectionView.STATISTICS -> "Statistics"
                            LibraryCollectionView.NONE -> ""
                        },
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(10.dp))
            }

            if (activeCollection == LibraryCollectionView.STATISTICS) {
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

            if (activeCollection == LibraryCollectionView.FOLLOWED) {
                if (followedArtists.isEmpty()) {
                    item {
                        EmptyState("Tap Follow on any artist profile to see them here.", Icons.Rounded.Person)
                    }
                } else {
                    itemsIndexed(followedArtists, key = { _, it -> "fol_${it.id}" }) { index, artist ->
                        Surface(
                            onClick = { onArtistClick(artist.name, artist.url) },
                            shape = listTileShape(index, followedArtists.size),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, bottom = if (index < followedArtists.lastIndex) 3.dp else 0.dp),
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
                                        artist.subscriberText.ifBlank { "Following" },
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
                }
                return@LazyColumn
            }

            val collectionTracks = when (activeCollection) {
                LibraryCollectionView.FAVORITE -> savedTracks
                LibraryCollectionView.MOST_PLAYED -> mostPlayedTracks
                LibraryCollectionView.DOWNLOADED -> downloadedTracks
                else -> emptyList()
            }

            if (collectionTracks.isNotEmpty()) {
                if (activeCollection != LibraryCollectionView.MOST_PLAYED) {
                    item {
                        LibraryActionPillRow(
                            tracks = collectionTracks,
                            onPlayAll = onPlayAll,
                            onShuffle = onShuffle,
                            onDownloadAll = onDownloadAll,
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }
                itemsIndexed(collectionTracks, key = { idx, t -> "col_${idx}_${t.id}" }) { index, track ->
                    ConnectedTrackTile(
                        track = track,
                        shape = listTileShape(index, collectionTracks.size),
                        onClick = { onTrackSelected(track, collectionTracks) },
                        onMoreClick = { onTrackMenu(track) },
                        modifier = Modifier.padding(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = if (index < collectionTracks.lastIndex) 3.dp else 0.dp,
                        ),
                    )
                }
            } else {
                item {
                    EmptyState("No songs in this collection yet.", Icons.Rounded.FavoriteBorder)
                }
            }
            return@LazyColumn
        }

        // All Library features on ONE page: Bento cards + Statistics mini container + Playlists grid
        item {
            // 1. Full-width Favorite Card with Fanned 3-Artwork Stack
            Surface(
                onClick = { setActiveCollection(LibraryCollectionView.FAVORITE) },
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(126.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "Favorite",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${savedTracks.size} songs",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FannedArtworkStack(
                        artworks = savedTracks.take(3).map { it.artworkSeed to it.artworkUrl },
                        modifier = Modifier.width(146.dp).height(86.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            // 2. 3-Column Bento Row: Followed | Most Played | Downloaded
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LibraryMiniBentoCard(
                    title = "Followed",
                    subtitle = "${followedArtists.size} artists",
                    onClick = { setActiveCollection(LibraryCollectionView.FOLLOWED) },
                    modifier = Modifier.weight(1f),
                ) {
                    OverlappingCirclesPreview(
                        artworks = followedArtists.take(2).map { it.artworkSeed to it.avatarUrl },
                    )
                }

                LibraryMiniBentoCard(
                    title = "Most Played",
                    subtitle = "${mostPlayedTracks.size} songs",
                    onClick = { setActiveCollection(LibraryCollectionView.MOST_PLAYED) },
                    modifier = Modifier.weight(1f),
                ) {
                    OverlappingSquaresPreview(
                        artworks = mostPlayedTracks.take(2).map { it.artworkSeed to it.artworkUrl },
                        dashedCount = 2,
                    )
                }

                LibraryMiniBentoCard(
                    title = "Downloaded",
                    subtitle = "${downloadedTracks.size} songs",
                    onClick = { setActiveCollection(LibraryCollectionView.DOWNLOADED) },
                    modifier = Modifier.weight(1f),
                ) {
                    OverlappingSquaresPreview(
                        artworks = downloadedTracks.take(3).map { it.artworkSeed to it.artworkUrl },
                        dashedCount = 3,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            // 3. Mini Container for Statistics
            Surface(
                onClick = { setActiveCollection(LibraryCollectionView.STATISTICS) },
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.BarChart,
                                contentDescription = "Statistics",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Statistics",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Today · $todayListens listens · $todayListeningLabel",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = "Open statistics",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }

        // Playlists Grid (Shown on BOTH "Your library" and "Playlists" tabs — matching Image 2!)
        item {
            SectionHeader(
                title = "Your Playlists",
                action = "${playlists.size}",
            )
            Spacer(Modifier.height(12.dp))
        }

        // Build 2-column grid with "+ Create" as first tile
        val gridEntries: List<UserPlaylist?> = listOf(null) + playlists
        val rows = gridEntries.chunked(2)
        itemsIndexed(rows, key = { idx, _ -> "pl_grid_row_$idx" }) { _, rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                for (entry in rowItems) {
                    if (entry == null) {
                        // "+ Create" square card
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showCreateDialog = true },
                        ) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    MaterialTheme.colorScheme.surfaceContainer,
                                                ),
                                            ),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = "Create playlist",
                                        tint = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(44.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Create",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "New playlist",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    } else {
                        // User Playlist square card (tap to open, hold to delete)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .combinedClickable(
                                    onClick = { onOpenPlaylist(entry) },
                                    onLongClick = { playlistToDelete = entry },
                                ),
                        ) {
                            PlaylistSquareArtwork(
                                playlist = entry,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = entry.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "You · ${entry.tracks.size} songs",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                if (rowItems.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
    }
}

@Composable
private fun PlaylistSquareArtwork(
    playlist: UserPlaylist,
    modifier: Modifier = Modifier,
) {
    val coverUri = playlist.coverUri
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                !coverUri.isNullOrBlank() -> {
                    AsyncImage(
                        model = coverUri,
                        contentDescription = playlist.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                playlist.tracks.distinctBy { it.artworkUrl ?: it.id }.size >= 4 -> {
                    val c = playlist.tracks.distinctBy { it.artworkUrl ?: it.id }.take(4)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(1.5.dp),
                    ) {
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                            Artwork(c[0].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = c[0].artworkUrl)
                            Artwork(c[1].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = c[1].artworkUrl)
                        }
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                            Artwork(c[2].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = c[2].artworkUrl)
                            Artwork(c[3].artworkSeed, Modifier.weight(1f).fillMaxSize(), rounded = 0.dp, artworkUrl = c[3].artworkUrl)
                        }
                    }
                }
                playlist.tracks.isNotEmpty() -> {
                    Artwork(
                        seed = playlist.tracks.first().artworkSeed,
                        modifier = Modifier.fillMaxSize(),
                        rounded = 18.dp,
                        artworkUrl = playlist.tracks.first().artworkUrl,
                    )
                }
                else -> {
                    // Clean monochrome tonal gradient card with bottom-left title
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceContainerHighest,
                                        MaterialTheme.colorScheme.surfaceContainerLow,
                                    ),
                                ),
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        Text(
                            text = playlist.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LibraryMiniBentoCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        modifier = modifier.height(142.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                contentAlignment = Alignment.Center,
            ) {
                preview()
            }
            Column {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun FannedArtworkStack(
    artworks: List<Pair<Long, String?>>,
    modifier: Modifier = Modifier,
) {
    val dashColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    Box(modifier = modifier, contentAlignment = Alignment.CenterEnd) {
        if (artworks.isEmpty()) {
            // 3 dashed rounded-rect outlines when empty
            Canvas(modifier = Modifier.size(width = 124.dp, height = 68.dp)) {
                val stroke = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                )
                val boxSize = Size(54.dp.toPx(), 54.dp.toPx())
                val radius = CornerRadius(12.dp.toPx())
                drawRoundRect(dashColor, Offset(4f, 10f), boxSize, radius, style = stroke)
                drawRoundRect(dashColor, Offset(32.dp.toPx(), 6f), boxSize, radius, style = stroke)
                drawRoundRect(dashColor, Offset(62.dp.toPx(), 10f), boxSize, radius, style = stroke)
            }
        } else {
            val left = artworks.getOrNull(0)
            val mid = artworks.getOrNull(1)
            val right = artworks.getOrNull(2) ?: artworks.first()
            if (left != null && artworks.size >= 2) {
                Artwork(
                    seed = left.first,
                    artworkUrl = left.second,
                    rounded = 12.dp,
                    modifier = Modifier
                        .offset(x = (-54).dp)
                        .size(68.dp)
                        .graphicsLayer { rotationZ = -9f },
                )
            }
            if (mid != null && artworks.size >= 3) {
                Artwork(
                    seed = mid.first,
                    artworkUrl = mid.second,
                    rounded = 12.dp,
                    modifier = Modifier
                        .offset(x = (-26).dp)
                        .size(70.dp),
                )
            }
            Artwork(
                seed = right.first,
                artworkUrl = right.second,
                rounded = 12.dp,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer { rotationZ = if (artworks.size >= 2) 8f else 0f },
            )
        }
    }
}

@Composable
private fun OverlappingCirclesPreview(
    artworks: List<Pair<Long, String?>>,
) {
    val dashColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    if (artworks.isEmpty()) {
        Canvas(modifier = Modifier.size(width = 72.dp, height = 48.dp)) {
            val stroke = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            )
            val r = 21.dp.toPx()
            drawCircle(dashColor, radius = r, center = Offset(r + 2f, size.height / 2f), style = stroke)
            drawCircle(dashColor, radius = r, center = Offset(size.width - r - 2f, size.height / 2f), style = stroke)
        }
    } else {
        Box(modifier = Modifier.width(68.dp).height(46.dp), contentAlignment = Alignment.Center) {
            if (artworks.size >= 2) {
                Artwork(
                    seed = artworks[1].first,
                    artworkUrl = artworks[1].second,
                    rounded = 22.dp,
                    isArtist = true,
                    modifier = Modifier.offset(x = 12.dp).size(42.dp),
                )
            }
            Artwork(
                seed = artworks[0].first,
                artworkUrl = artworks[0].second,
                rounded = 22.dp,
                isArtist = true,
                modifier = Modifier.offset(x = if (artworks.size >= 2) (-12).dp else 0.dp).size(42.dp),
            )
        }
    }
}

@Composable
private fun OverlappingSquaresPreview(
    artworks: List<Pair<Long, String?>>,
    dashedCount: Int = 2,
) {
    val dashColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    if (artworks.isEmpty()) {
        Canvas(modifier = Modifier.size(width = 76.dp, height = 48.dp)) {
            val stroke = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
            )
            val box = Size(38.dp.toPx(), 38.dp.toPx())
            val cr = CornerRadius(10.dp.toPx())
            val y = (size.height - box.height) / 2f
            drawRoundRect(dashColor, Offset(4f, y), box, cr, style = stroke)
            if (dashedCount >= 3) {
                drawRoundRect(dashColor, Offset((size.width - box.width) / 2f, y), box, cr, style = stroke)
            }
            drawRoundRect(dashColor, Offset(size.width - box.width - 4f, y), box, cr, style = stroke)
        }
    } else {
        Box(modifier = Modifier.width(74.dp).height(48.dp), contentAlignment = Alignment.Center) {
            if (artworks.size >= 2) {
                Artwork(
                    seed = artworks[1].first,
                    artworkUrl = artworks[1].second,
                    rounded = 10.dp,
                    modifier = Modifier
                        .offset(x = (-12).dp)
                        .size(40.dp)
                        .graphicsLayer { rotationZ = -6f },
                )
            }
            Artwork(
                seed = artworks[0].first,
                artworkUrl = artworks[0].second,
                rounded = 10.dp,
                modifier = Modifier
                    .offset(x = if (artworks.size >= 2) 12.dp else 0.dp)
                    .size(42.dp)
                    .graphicsLayer { rotationZ = if (artworks.size >= 2) 6f else 0f },
            )
        }
    }
}

@Composable
private fun LibraryActionPillRow(
    tracks: List<Track>,
    onPlayAll: (List<Track>) -> Unit,
    onShuffle: (List<Track>) -> Unit,
    onDownloadAll: (List<Track>) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Surface(
            onClick = { if (tracks.isNotEmpty()) onPlayAll(tracks) },
            shape = tileShape(tl = true, tr = false, br = false, bl = true, outer = 999.dp, inner = 6.dp),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).height(46.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Rounded.PlayArrow, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(6.dp))
                Text("Play all", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimary, maxLines = 1, softWrap = false)
            }
        }
        Surface(
            onClick = { if (tracks.isNotEmpty()) onShuffle(tracks) },
            shape = RoundedCornerShape(6.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.weight(1f).height(46.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                Icon(Icons.Rounded.Shuffle, null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Shuffle", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSecondaryContainer, maxLines = 1, softWrap = false)
            }
        }
        Surface(
            onClick = { if (tracks.isNotEmpty()) onDownloadAll(tracks) },
            shape = tileShape(tl = false, tr = true, br = true, bl = false, outer = 999.dp, inner = 6.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.width(52.dp).height(46.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Download, "Download all", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
            }
        }
    }
}
