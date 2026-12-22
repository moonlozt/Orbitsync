package com.orbitsync.music.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.orbitsync.music.data.NewPipeClient
import com.orbitsync.music.domain.AlbumDetail
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.ArtistProfile
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private enum class ArtistSectionFilter { ALL, SONGS, ALBUMS }

internal fun formatTotalTrackDuration(tracks: List<Track>): String {
    var totalSec = 0L
    for (track in tracks) {
        val parts = track.duration.trim().split(":").mapNotNull { it.toLongOrNull() }
        totalSec += when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> 0L
        }
    }
    if (totalSec <= 0L) return ""
    val hours = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    return when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        mins > 0 -> "$mins min"
        else -> "${totalSec}s"
    }
}

@Composable
internal fun ArtistProfileScreen(
    artistName: String,
    artistUrl: String?,
    loadProfile: suspend (String, String?) -> ArtistProfile,
    onBack: () -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onAlbumSelected: (AlbumSummary) -> Unit,
    onTrackMenu: (Track) -> Unit,
    isFollowed: Boolean = false,
    onToggleFollow: (ArtistSummary) -> Unit = {},
    onOpenRelatedArtist: (ArtistSummary) -> Unit = {},
) {
    val cachedProfile = remember(artistName) { NewPipeClient.peekCachedArtistProfile(artistName) }
    var profile by remember(artistName, artistUrl) { mutableStateOf(cachedProfile) }
    var isLoading by remember(artistName, artistUrl) { mutableStateOf(cachedProfile == null) }
    var errorMessage by remember(artistName, artistUrl) { mutableStateOf<String?>(null) }
    var reloadKey by remember(artistName) { mutableStateOf(0) }
    var showAllSongs by remember(artistName) { mutableStateOf(false) }
    var showAllAlbums by remember(artistName) { mutableStateOf(false) }
    var showSearchBar by remember(artistName) { mutableStateOf(false) }
    var songQuery by remember(artistName) { mutableStateOf("") }

    LaunchedEffect(artistName, artistUrl, reloadKey) {
        if (reloadKey == 0 && profile != null) {
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        errorMessage = null
        try {
            profile = withContext(Dispatchers.IO) { loadProfile(artistName, artistUrl) }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Unable to load artist profile"
        } finally {
            isLoading = false
        }
    }

    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor),
    ) {
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    ExpressiveLoadingIndicator(size = 52.dp)
                }
                // Floating back button even while loading
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 12.dp)
                        .size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(21.dp))
                    }
                }
            }

            errorMessage != null && profile == null -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    EmptyState(errorMessage ?: "Unable to load artist", Icons.Rounded.Person)
                    Surface(
                        onClick = { reloadKey++ },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Text(
                            "Retry",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                        )
                    }
                }
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(start = 16.dp, top = 12.dp)
                        .size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(21.dp))
                    }
                }
            }

            else -> {
                val data = profile ?: ArtistProfile(name = artistName)
                val filteredSongs = remember(data.songs, songQuery) {
                    val q = songQuery.trim().lowercase()
                    if (q.isEmpty()) data.songs
                    else data.songs.filter {
                        it.title.lowercase().contains(q) || it.artist.lowercase().contains(q)
                    }
                }
                val visibleSongs = if (showAllSongs || songQuery.isNotBlank()) filteredSongs else filteredSongs.take(6)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 36.dp),
                ) {
                    // Full-bleed edge-to-edge Artist Hero Banner (matching Image 4 in Orbitsync M3E style)
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(330.dp),
                        ) {
                            if (!data.avatarUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = data.avatarUrl,
                                    contentDescription = data.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    MaterialTheme.colorScheme.surfaceContainerHighest,
                                                    surfaceColor,
                                                ),
                                            ),
                                        ),
                                )
                            }
                            // Smooth atmospheric fade into Orbitsync surface
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colorStops = arrayOf(
                                                0.0f to Color.Black.copy(alpha = 0.35f),
                                                0.45f to Color.Transparent,
                                                0.78f to surfaceColor.copy(alpha = 0.82f),
                                                1.0f to surfaceColor,
                                            ),
                                        ),
                                    ),
                            )

                            // Bottom-centered Artist Name + Stats
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = data.name,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(4.dp))
                                val statsLine = buildString {
                                    if (data.subscriberText.isNotBlank()) {
                                        append(data.subscriberText)
                                        append(" · ")
                                    }
                                    append("${data.songs.size} songs")
                                    if (data.albums.isNotEmpty()) {
                                        append(" · ${data.albums.size} releases")
                                    }
                                }
                                Text(
                                    text = statsLine,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        // Centered 3-Button Iconic Row: Radio · Shuffle · Follow
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Radio / Play all
                            Surface(
                                onClick = { if (data.songs.isNotEmpty()) onTrackSelected(data.songs.first(), data.songs) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Radio, "Start artist radio", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(21.dp))
                                }
                            }

                            // Center primary Shuffle button
                            Surface(
                                onClick = {
                                    if (data.songs.isNotEmpty()) {
                                        val shuffled = data.songs.shuffled()
                                        onTrackSelected(shuffled.first(), shuffled)
                                    }
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(60.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Shuffle, "Shuffle artist", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(26.dp))
                                }
                            }

                            // Follow / Following Artist button
                            Surface(
                                onClick = {
                                    onToggleFollow(
                                        ArtistSummary(
                                            id = data.url ?: data.name.lowercase(),
                                            name = data.name,
                                            url = data.url,
                                            avatarUrl = data.avatarUrl,
                                            subscriberText = data.subscriberText,
                                        ),
                                    )
                                },
                                shape = CircleShape,
                                color = if (isFollowed) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = if (isFollowed) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.size(48.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (isFollowed) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                                        contentDescription = if (isFollowed) "Following" else "Follow artist",
                                        tint = if (isFollowed) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.size(21.dp),
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                    }

                    // Expandable Search inside artist catalog
                    if (showSearchBar) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(44.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                        if (songQuery.isEmpty()) {
                                            Text("Search ${data.name}'s songs...", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        BasicTextField(
                                            value = songQuery,
                                            onValueChange = { songQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                    if (songQuery.isNotEmpty()) {
                                        IconButton(onClick = { songQuery = "" }, modifier = Modifier.size(28.dp)) {
                                            Icon(Icons.Rounded.Close, "Clear", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                        }
                    }

                    // 1. Popular / All Songs Section
                    if (data.songs.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (showAllSongs || songQuery.isNotBlank()) "All Songs (${filteredSongs.size})" else "Popular",
                                action = if (data.songs.size > 6 && songQuery.isBlank()) {
                                    if (showAllSongs) "Show less" else "More (${data.songs.size})"
                                } else null,
                                onAction = if (data.songs.size > 6 && songQuery.isBlank()) {
                                    { showAllSongs = !showAllSongs }
                                } else null,
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (visibleSongs.isEmpty()) {
                            item {
                                EmptyState("No songs matching \"$songQuery\"", Icons.Rounded.Search)
                            }
                        } else {
                            itemsIndexed(visibleSongs, key = { idx, it -> "artist_${idx}_${it.id}" }) { index, track ->
                                ConnectedTrackTile(
                                    track = track,
                                    shape = listTileShape(index, visibleSongs.size),
                                    onClick = { onTrackSelected(track, filteredSongs) },
                                    onMoreClick = { onTrackMenu(track) },
                                    modifier = Modifier.padding(
                                        start = 16.dp,
                                        end = 16.dp,
                                        bottom = if (index < visibleSongs.lastIndex) 3.dp else 0.dp,
                                    ),
                                )
                            }
                        }
                        item { Spacer(Modifier.height(22.dp)) }
                    }

                    // 2. Albums & Singles Section
                    if (data.albums.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "Albums & Singles",
                                action = if (data.albums.size > 4) {
                                    if (showAllAlbums) "Carousel" else "More (${data.albums.size})"
                                } else "${data.albums.size}",
                                onAction = if (data.albums.size > 4) {
                                    { showAllAlbums = !showAllAlbums }
                                } else null,
                            )
                            Spacer(Modifier.height(10.dp))
                        }
                        if (!showAllAlbums) {
                            item {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                ) {
                                    items(data.albums, key = { it.id }) { album ->
                                        Column(
                                            modifier = Modifier
                                                .width(152.dp)
                                                .clickable { onAlbumSelected(album) },
                                        ) {
                                            Artwork(
                                                seed = album.artworkSeed,
                                                modifier = Modifier.size(152.dp),
                                                rounded = 16.dp,
                                                artworkUrl = album.artworkUrl,
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(
                                                text = album.title,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = album.subtitle.ifBlank { album.artist.ifBlank { data.name } },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(22.dp))
                            }
                        } else {
                            val chunked = data.albums.chunked(2)
                            itemsIndexed(chunked, key = { idx, _ -> "alb_grid_$idx" }) { _, rowAlbums ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp)
                                        .padding(bottom = 12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    for (album in rowAlbums) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { onAlbumSelected(album) },
                                        ) {
                                            Artwork(
                                                seed = album.artworkSeed,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f),
                                                rounded = 16.dp,
                                                artworkUrl = album.artworkUrl,
                                            )
                                            Spacer(Modifier.height(7.dp))
                                            Text(
                                                text = album.title,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            Text(
                                                text = album.subtitle.ifBlank { album.artist.ifBlank { data.name } },
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    if (rowAlbums.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                            item { Spacer(Modifier.height(12.dp)) }
                        }
                    }

                    // 3. Videos Section (wide 16:9 cards, matching Image 4)
                    if (data.videos.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Videos", action = "${data.videos.size}")
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                            ) {
                                items(data.videos, key = { "vid_${it.id}" }) { vid ->
                                    Column(
                                        modifier = Modifier
                                            .width(216.dp)
                                            .clickable { onTrackSelected(vid, data.videos) },
                                    ) {
                                        Artwork(
                                            seed = vid.artworkSeed,
                                            modifier = Modifier
                                                .width(216.dp)
                                                .height(122.dp),
                                            rounded = 14.dp,
                                            artworkUrl = vid.artworkUrl,
                                        )
                                        Spacer(Modifier.height(7.dp))
                                        Text(
                                            text = vid.title,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = vid.subtitleMeta.ifBlank { vid.artist },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(22.dp))
                        }
                    }

                    // 4. Related Artists Section (circular avatars, matching Image 4)
                    if (data.relatedArtists.isNotEmpty()) {
                        item {
                            SectionHeader(title = "Related Artists")
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                            ) {
                                items(data.relatedArtists, key = { "rel_${it.id}" }) { rel ->
                                    Column(
                                        modifier = Modifier
                                            .width(104.dp)
                                            .clickable { onOpenRelatedArtist(rel) },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Artwork(
                                            seed = rel.artworkSeed,
                                            modifier = Modifier.size(96.dp),
                                            rounded = 48.dp,
                                            artworkUrl = rel.avatarUrl,
                                            isArtist = true,
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = rel.name,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                        )
                                        if (rel.subscriberText.isNotBlank()) {
                                            Text(
                                                text = rel.subscriberText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (data.songs.isEmpty() && data.albums.isEmpty()) {
                        item {
                            EmptyState("No songs or albums found for $artistName", Icons.Rounded.Person)
                        }
                    }
                }

                // Floating top-bar controls over full-bleed banner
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
                        onClick = { showSearchBar = !showSearchBar },
                        shape = CircleShape,
                        color = if (showSearchBar) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                                contentDescription = "Search artist songs",
                                tint = if (showSearchBar) MaterialTheme.colorScheme.onPrimary else Color.White,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AlbumDetailScreen(
    album: AlbumSummary,
    loadAlbum: suspend (AlbumSummary) -> AlbumDetail,
    onBack: () -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onTrackSelected: (Track, List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onDownloadAll: (List<Track>) -> Unit = {},
    miniPlayer: (@Composable () -> Unit)? = null,
) {
    val cachedDetail = remember(album.id) { NewPipeClient.peekCachedAlbumDetail(album.id) }
    var detail by remember(album.id) { mutableStateOf(cachedDetail) }
    var isLoading by remember(album.id) { mutableStateOf(cachedDetail == null) }

    LaunchedEffect(album.id) {
        if (detail != null) {
            isLoading = false
            return@LaunchedEffect
        }
        isLoading = true
        detail = runCatching {
            withContext(Dispatchers.IO) { loadAlbum(album) }
        }.getOrElse { AlbumDetail(album = album) }
        isLoading = false
    }

    val surfaceColor = MaterialTheme.colorScheme.surface
    val tracks = detail?.tracks.orEmpty()
    val totalDuration = remember(tracks) { formatTotalTrackDuration(tracks) }
    val collageTracks = remember(tracks) { tracks.distinctBy { it.artworkUrl ?: it.id }.take(4) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceColor),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (miniPlayer != null) 112.dp else 36.dp),
        ) {
            // Full-bleed edge-to-edge Album Hero (matching Playlist & Downloaded style)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(316.dp),
                ) {
                    val coverUrl = album.artworkUrl?.takeIf { it.isNotBlank() }
                    when {
                        coverUrl != null -> {
                            AsyncImage(
                                model = coverUrl,
                                contentDescription = album.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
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
                        collageTracks.isNotEmpty() -> {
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
                            text = album.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        if (album.artist.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Surface(
                                onClick = { onArtistClick(album.artist, null) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = album.artist,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (tracks.isNotEmpty()) {
                            Spacer(Modifier.height(5.dp))
                            val meta = listOfNotNull(
                                "${tracks.size} tracks",
                                totalDuration.takeIf { it.isNotBlank() },
                            ).joinToString(" · ")
                            Text(
                                text = meta,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Centered Action Bar: Shuffle · Wide Play Pill · Download
                if (tracks.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = {
                                val shuffled = tracks.shuffled()
                                onTrackSelected(shuffled.first(), shuffled)
                            },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Shuffle, "Shuffle album", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            onClick = { onTrackSelected(tracks.first(), tracks) },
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
                            onClick = { onDownloadAll(tracks) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Download, "Download album", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        ExpressiveLoadingIndicator(size = 48.dp)
                    }
                }
            } else if (tracks.isEmpty()) {
                item {
                    EmptyState("No tracks available for this album", Icons.Rounded.Album)
                }
            } else {
                item {
                    SectionHeader(title = "Tracklist", action = "${tracks.size} songs")
                    Spacer(Modifier.height(8.dp))
                }
                itemsIndexed(tracks, key = { idx, it -> "alb_${idx}_${it.id}" }) { index, track ->
                    Surface(
                        onClick = { onTrackSelected(track, tracks) },
                        shape = listTileShape(index, tracks.size),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(
                                start = 16.dp,
                                end = 16.dp,
                                bottom = if (index < tracks.lastIndex) 3.dp else 0.dp,
                            ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 14.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = (index + 1).toString().padStart(2, '0'),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(26.dp),
                            )
                            Artwork(
                                seed = track.artworkSeed,
                                modifier = Modifier.size(44.dp),
                                rounded = 10.dp,
                                artworkUrl = track.artworkUrl,
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = track.title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = track.artist,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (track.duration.isNotBlank()) {
                                Text(
                                    text = track.duration,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 2.dp),
                                )
                            }
                            IconButton(onClick = { onTrackMenu(track) }, modifier = Modifier.size(38.dp)) {
                                Icon(
                                    Icons.Rounded.MoreVert,
                                    contentDescription = "Track options",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating translucent Back button over hero
        Surface(
            onClick = onBack,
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

        // Floating Mini Music Player inside album when a track is active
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
