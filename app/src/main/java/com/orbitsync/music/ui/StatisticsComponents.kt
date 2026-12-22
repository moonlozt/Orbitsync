package com.orbitsync.music.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orbitsync.music.data.AppCacheRepository
import com.orbitsync.music.domain.PlayEvent
import com.orbitsync.music.domain.Track
import com.orbitsync.music.domain.UserPlaylist
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

internal enum class StatsDetailCategory(val title: String) {
    SONGS("Top songs"),
    ALBUMS("Top albums"),
    ARTISTS("Top artists"),
}

private data class SongStat(
    val track: Track,
    val playCount: Int,
    val totalSeconds: Long,
)

private data class AlbumStat(
    val name: String,
    val artist: String,
    val artworkUrl: String?,
    val seed: Long,
    val playCount: Int,
    val totalSeconds: Long,
)

private data class ArtistStat(
    val name: String,
    val artistUrl: String?,
    val avatarUrl: String?,
    val seed: Long,
    val playCount: Int,
    val totalSeconds: Long,
)

@Composable
internal fun StatisticsOverviewSection(
    cacheRepo: AppCacheRepository,
    listeningHistory: List<Track>,
    savedTracks: List<Track>,
    downloadedTracks: List<Track>,
    playlists: List<UserPlaylist>,
    onTrackClick: (Track, List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onArtistClick: (String, String?) -> Unit,
    onOpenCategory: (StatsDetailCategory) -> Unit,
) {
    // Scoped collection: only Statistics recomposes on 1-second playback ticks, never the whole app!
    val cachedData by cacheRepo.cacheFlow.collectAsState()
    val effectiveEvents = cachedData.playEvents

    val historyMap = remember(listeningHistory, savedTracks, downloadedTracks) {
        (listeningHistory + savedTracks + downloadedTracks).associateBy(Track::id)
    }

    // Aggregate Songs (highest -> lowest by plays, then listening time)
    val songStats = remember(effectiveEvents, historyMap) {
        effectiveEvents
            .groupBy { it.trackId }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                val track = historyMap[latest.trackId] ?: Track(
                    id = latest.trackId,
                    title = latest.title,
                    artist = latest.artist,
                    album = latest.album,
                    duration = formatSecShort(latest.durationSec),
                    artworkSeed = latest.trackId.hashCode().toLong().and(0x7FFFFFFF),
                    artworkUrl = latest.artworkUrl,
                    artistUrl = latest.artistUrl,
                )
                SongStat(
                    track = track,
                    playCount = group.size,
                    totalSeconds = group.sumOf { it.listenedSec.coerceAtLeast(0L) },
                )
            }
            .sortedWith(compareByDescending<SongStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    // Aggregate Albums (sorted by actual listening time, then plays)
    val albumStats = remember(effectiveEvents) {
        effectiveEvents
            .groupBy { ev ->
                val albumTitle = ev.album.ifBlank { ev.title }
                "${albumTitle.lowercase(Locale.US)}|${ev.artist.lowercase(Locale.US)}"
            }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                val albumTitle = latest.album.ifBlank { latest.title }
                AlbumStat(
                    name = albumTitle,
                    artist = latest.artist.ifBlank { "Unknown Artist" },
                    artworkUrl = latest.artworkUrl,
                    seed = albumTitle.hashCode().toLong().and(0x7FFFFFFF),
                    playCount = group.size,
                    totalSeconds = group.sumOf { it.listenedSec.coerceAtLeast(0L) },
                )
            }
            .sortedWith(compareByDescending<AlbumStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    // Aggregate Artists (sorted by actual listening time, then plays)
    val artistStats = remember(effectiveEvents) {
        effectiveEvents
            .filter { it.artist.isNotBlank() && !it.artist.equals("Unknown Artist", ignoreCase = true) }
            .groupBy { it.artist.lowercase(Locale.US) }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                ArtistStat(
                    name = latest.artist,
                    artistUrl = group.firstNotNullOfOrNull { it.artistUrl },
                    avatarUrl = latest.artworkUrl,
                    seed = latest.artist.hashCode().toLong().and(0x7FFFFFFF),
                    playCount = group.size,
                    totalSeconds = group.sumOf { it.listenedSec.coerceAtLeast(0L) },
                )
            }
            .sortedWith(compareByDescending<ArtistStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    val totalSeconds = effectiveEvents.sumOf { it.listenedSec.coerceAtLeast(0L) }
    val allPlayedTracks = remember(songStats) { songStats.map { it.track } }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // 1. Overview Summary Grid
        Column {
            SectionHeader(title = "Overview")
            Spacer(Modifier.height(10.dp))
            val statPairs = listOf(
                ("Total listens" to "${effectiveEvents.size}") to ("Listening time" to formatListeningDuration(totalSeconds)),
                ("Saved songs" to "${savedTracks.size}") to ("Downloads" to "${downloadedTracks.size}"),
            )
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                statPairs.forEachIndexed { rIdx, (left, right) ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        listOf(left, right).forEachIndexed { cIdx, (label, value) ->
                            Surface(
                                shape = tileShape(
                                    tl = rIdx == 0 && cIdx == 0,
                                    tr = rIdx == 0 && cIdx == 1,
                                    br = rIdx == 1 && cIdx == 1,
                                    bl = rIdx == 1 && cIdx == 0,
                                    outer = 20.dp,
                                    inner = 4.dp,
                                ),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    Spacer(Modifier.height(4.dp))
                                    Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Yearly Listening Activity Heatmap
        Column {
            SectionHeader(title = "Activity")
            Spacer(Modifier.height(10.dp))
            ListeningActivityHeatmapCard(
                events = effectiveEvents,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // 3. Songs Container (top 7, View opens full-screen Songs statistics)
        val visibleSongs = songStats.take(7)
        val songsTotalSec = songStats.sumOf { it.totalSeconds }
        StatsCategoryContainer(
            title = "Songs",
            subtitle = "${songStats.size} played · ${formatListeningDuration(songsTotalSec)}",
            icon = Icons.Rounded.MusicNote,
            isEmpty = songStats.isEmpty(),
            emptyText = "Play songs to see your play count and listening time.",
            actionLabel = if (songStats.isNotEmpty()) "View" else null,
            onActionClick = { onOpenCategory(StatsDetailCategory.SONGS) },
        ) {
            visibleSongs.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTrackClick(stat.track, allPlayedTracks) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp),
                    )
                    Artwork(
                        seed = stat.track.artworkSeed,
                        modifier = Modifier.size(44.dp),
                        rounded = 10.dp,
                        artworkUrl = stat.track.artworkUrl,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = stat.track.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${stat.track.artist} · ${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = { onTrackMenu(stat.track) }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.MoreVert, "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
                if (index < visibleSongs.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }
        }

        // 4. Albums Container (top 7, View opens full-screen Albums statistics)
        val visibleAlbums = albumStats.take(7)
        val albumsTotalSec = albumStats.sumOf { it.totalSeconds }
        StatsCategoryContainer(
            title = "Albums",
            subtitle = "${albumStats.size} listened · ${formatListeningDuration(albumsTotalSec)}",
            icon = Icons.Rounded.Album,
            isEmpty = albumStats.isEmpty(),
            emptyText = "Your top albums will appear here as you listen.",
            actionLabel = if (albumStats.isNotEmpty()) "View" else null,
            onActionClick = { onOpenCategory(StatsDetailCategory.ALBUMS) },
        ) {
            visibleAlbums.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp),
                    )
                    Artwork(
                        seed = stat.seed,
                        modifier = Modifier.size(44.dp),
                        rounded = 10.dp,
                        artworkUrl = stat.artworkUrl,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = stat.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${stat.artist} · ${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (index < visibleAlbums.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }
        }

        // 5. Artists Container (top 7, View opens full-screen Artists statistics)
        val visibleArtists = artistStats.take(7)
        val artistsTotalSec = artistStats.sumOf { it.totalSeconds }
        StatsCategoryContainer(
            title = "Artists",
            subtitle = "${artistStats.size} listened · ${formatListeningDuration(artistsTotalSec)}",
            icon = Icons.Rounded.Person,
            isEmpty = artistStats.isEmpty(),
            emptyText = "Your top artists will appear here as you listen.",
            actionLabel = if (artistStats.isNotEmpty()) "View" else null,
            onActionClick = { onOpenCategory(StatsDetailCategory.ARTISTS) },
        ) {
            visibleArtists.forEachIndexed { index, stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onArtistClick(stat.name, stat.artistUrl) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(24.dp),
                    )
                    Artwork(
                        seed = stat.seed,
                        modifier = Modifier.size(44.dp),
                        rounded = 22.dp,
                        artworkUrl = stat.avatarUrl,
                        isArtist = true,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                    ) {
                        Text(
                            text = stat.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                if (index < visibleArtists.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(horizontal = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun StatisticsDetailScreen(
    category: StatsDetailCategory,
    cacheRepo: AppCacheRepository,
    listeningHistory: List<Track>,
    savedTracks: List<Track>,
    downloadedTracks: List<Track>,
    onBack: () -> Unit,
    onTrackClick: (Track, List<Track>) -> Unit,
    onTrackMenu: (Track) -> Unit,
    onArtistClick: (String, String?) -> Unit,
) {
    val cachedData by cacheRepo.cacheFlow.collectAsState()
    val effectiveEvents = cachedData.playEvents
    val historyMap = remember(listeningHistory, savedTracks, downloadedTracks) {
        (listeningHistory + savedTracks + downloadedTracks).associateBy(Track::id)
    }

    val songStats = remember(effectiveEvents, historyMap, category) {
        if (category != StatsDetailCategory.SONGS) return@remember emptyList()
        effectiveEvents
            .groupBy { it.trackId }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                val track = historyMap[latest.trackId] ?: Track(
                    id = latest.trackId,
                    title = latest.title,
                    artist = latest.artist,
                    album = latest.album,
                    duration = formatSecShort(latest.durationSec),
                    artworkSeed = latest.trackId.hashCode().toLong().and(0x7FFFFFFF),
                    artworkUrl = latest.artworkUrl,
                    artistUrl = latest.artistUrl,
                )
                SongStat(track, group.size, group.sumOf { it.listenedSec.coerceAtLeast(0L) })
            }
            .sortedWith(compareByDescending<SongStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    val albumStats = remember(effectiveEvents, category) {
        if (category != StatsDetailCategory.ALBUMS) return@remember emptyList()
        effectiveEvents
            .groupBy { ev ->
                val albumTitle = ev.album.ifBlank { ev.title }
                "${albumTitle.lowercase(Locale.US)}|${ev.artist.lowercase(Locale.US)}"
            }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                val albumTitle = latest.album.ifBlank { latest.title }
                AlbumStat(
                    name = albumTitle,
                    artist = latest.artist.ifBlank { "Unknown Artist" },
                    artworkUrl = latest.artworkUrl,
                    seed = albumTitle.hashCode().toLong().and(0x7FFFFFFF),
                    playCount = group.size,
                    totalSeconds = group.sumOf { it.listenedSec.coerceAtLeast(0L) },
                )
            }
            .sortedWith(compareByDescending<AlbumStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    val artistStats = remember(effectiveEvents, category) {
        if (category != StatsDetailCategory.ARTISTS) return@remember emptyList()
        effectiveEvents
            .filter { it.artist.isNotBlank() && !it.artist.equals("Unknown Artist", ignoreCase = true) }
            .groupBy { it.artist.lowercase(Locale.US) }
            .values
            .map { group ->
                val latest = group.maxByOrNull { it.epochMs } ?: group.first()
                ArtistStat(
                    name = latest.artist,
                    artistUrl = group.firstNotNullOfOrNull { it.artistUrl },
                    avatarUrl = latest.artworkUrl,
                    seed = latest.artist.hashCode().toLong().and(0x7FFFFFFF),
                    playCount = group.size,
                    totalSeconds = group.sumOf { it.listenedSec.coerceAtLeast(0L) },
                )
            }
            .sortedWith(compareByDescending<ArtistStat> { it.totalSeconds }.thenByDescending { it.playCount })
    }

    val allPlayedTracks = remember(songStats) { songStats.map { it.track } }
    val summaryText = when (category) {
        StatsDetailCategory.SONGS -> "${songStats.size} songs · ${formatListeningDuration(songStats.sumOf { it.totalSeconds })}"
        StatsDetailCategory.ALBUMS -> "${albumStats.size} albums · ${formatListeningDuration(albumStats.sumOf { it.totalSeconds })}"
        StatsDetailCategory.ARTISTS -> "${artistStats.size} artists · ${formatListeningDuration(artistStats.sumOf { it.totalSeconds })}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding(),
    ) {
        ExpressiveTopAppBar(title = category.title, onBack = onBack)
        Text(
            text = summaryText,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            when (category) {
                StatsDetailCategory.SONGS -> {
                    if (songStats.isEmpty()) {
                        item { EmptyState("No songs played yet.", Icons.Rounded.MusicNote) }
                    } else {
                        itemsIndexed(songStats, key = { idx, s -> "ds_${idx}_${s.track.id}" }) { index, stat ->
                            Surface(
                                onClick = { onTrackClick(stat.track, allPlayedTracks) },
                                shape = listTileShape(index, songStats.size),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(28.dp),
                                    )
                                    Artwork(
                                        seed = stat.track.artworkSeed,
                                        modifier = Modifier.size(46.dp),
                                        rounded = 10.dp,
                                        artworkUrl = stat.track.artworkUrl,
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(
                                            text = stat.track.title,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${stat.track.artist} · ${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = { onTrackMenu(stat.track) }, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.MoreVert, "Options", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                StatsDetailCategory.ALBUMS -> {
                    if (albumStats.isEmpty()) {
                        item { EmptyState("No albums listened yet.", Icons.Rounded.Album) }
                    } else {
                        itemsIndexed(albumStats, key = { idx, a -> "da_${idx}_${a.name}" }) { index, stat ->
                            Surface(
                                shape = listTileShape(index, albumStats.size),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(28.dp),
                                    )
                                    Artwork(
                                        seed = stat.seed,
                                        modifier = Modifier.size(46.dp),
                                        rounded = 10.dp,
                                        artworkUrl = stat.artworkUrl,
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(
                                            text = stat.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${stat.artist} · ${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                StatsDetailCategory.ARTISTS -> {
                    if (artistStats.isEmpty()) {
                        item { EmptyState("No artists listened yet.", Icons.Rounded.Person) }
                    } else {
                        itemsIndexed(artistStats, key = { idx, ar -> "dar_${idx}_${ar.name}" }) { index, stat ->
                            Surface(
                                onClick = { onArtistClick(stat.name, stat.artistUrl) },
                                shape = listTileShape(index, artistStats.size),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.width(28.dp),
                                    )
                                    Artwork(
                                        seed = stat.seed,
                                        modifier = Modifier.size(46.dp),
                                        rounded = 23.dp,
                                        artworkUrl = stat.avatarUrl,
                                        isArtist = true,
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                                        Text(
                                            text = stat.name,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${stat.playCount} ${if (stat.playCount == 1) "play" else "plays"} · ${formatListeningDuration(stat.totalSeconds)}",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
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
private fun StatsCategoryContainer(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isEmpty: Boolean,
    emptyText: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (actionLabel != null && onActionClick != null) {
                    Text(
                        text = actionLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onActionClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            if (isEmpty) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(emptyText, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                content()
            }
        }
    }
}

/**
 * Full-year daily listening activity heatmap:
 * - Top summary card showing full selected date, listening time, and listen count
 * - Year switcher + horizontally scrollable Mon-Sun x Jan-Dec calendar grid
 * - Selected day morphs to a circle with crisp outline border
 * - Bottom Less -> More 5-step intensity legend
 */
@Composable
private fun ListeningActivityHeatmapCard(
    events: List<PlayEvent>,
    modifier: Modifier = Modifier,
) {
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    var selectedYear by remember { mutableIntStateOf(today.year) }
    var selectedDate by remember { mutableStateOf(today) }

    val countsByDate = remember(events) {
        events.groupingBy { ev ->
            Instant.ofEpochMilli(ev.epochMs).atZone(zone).toLocalDate()
        }.eachCount()
    }
    val secondsByDate = remember(events) {
        events.groupBy { ev ->
            Instant.ofEpochMilli(ev.epochMs).atZone(zone).toLocalDate()
        }.mapValues { (_, list) -> list.sumOf { it.listenedSec.coerceAtLeast(0L) } }
    }

    // Build all week columns for selectedYear (Monday -> Sunday)
    val weeks = remember(selectedYear) {
        val jan1 = LocalDate.of(selectedYear, 1, 1)
        val dec31 = LocalDate.of(selectedYear, 12, 31)
        var start = jan1
        while (start.dayOfWeek != DayOfWeek.MONDAY) {
            start = start.minusDays(1)
        }
        val cols = mutableListOf<List<LocalDate?>>()
        var cursor = start
        while (!cursor.isAfter(dec31)) {
            val week = (0..6).map { offset ->
                val d = cursor.plusDays(offset.toLong())
                if (d.year == selectedYear) d else null
            }
            cols.add(week)
            cursor = cursor.plusWeeks(1)
        }
        cols
    }

    // Dynamic 5-tier scale based on max daily listens in this year
    val maxDayCount = remember(countsByDate, selectedYear) {
        countsByDate.entries
            .filter { it.key.year == selectedYear }
            .maxOfOrNull { it.value }
            ?.coerceAtLeast(4) ?: 4
    }
    val step = ((maxDayCount + 3) / 4).coerceAtLeast(1)
    val tier1Max = step
    val tier2Max = step * 2
    val tier3Max = step * 3
    val tier4Max = (step * 4).coerceAtLeast(maxDayCount)

    fun intensityLevel(count: Int): Int = when {
        count <= 0 -> 0
        count <= tier1Max -> 1
        count <= tier2Max -> 2
        count <= tier3Max -> 3
        else -> 4
    }

    val baseEmpty = MaterialTheme.colorScheme.surfaceContainerHighest
    val accent = MaterialTheme.colorScheme.primary
    fun cellColor(level: Int): Color = when (level) {
        0 -> baseEmpty
        1 -> accent.copy(alpha = 0.28f)
        2 -> accent.copy(alpha = 0.50f)
        3 -> accent.copy(alpha = 0.75f)
        else -> accent
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(selectedYear, weeks.size) {
        val targetWeekIdx = if (selectedYear == today.year) {
            weeks.indexOfFirst { week -> week.any { it == today } }.coerceAtLeast(0)
        } else {
            weeks.lastIndex.coerceAtLeast(0)
        }
        // Scroll so the current week is comfortably visible
        val approxPx = (targetWeekIdx * 82).coerceAtLeast(0)
        scrollState.scrollTo(approxPx)
    }

    val selectedCount = countsByDate[selectedDate] ?: 0
    val selectedDaySeconds = secondsByDate[selectedDate] ?: 0L
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", Locale.ENGLISH) }
    val dayLabels = remember { listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun") }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top selected-day banner (clean rounded card, balanced alignment)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDate.format(dateFormatter),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (selectedDaySeconds > 0L) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${formatListeningDuration(selectedDaySeconds)} played",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "$selectedCount",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (selectedCount == 1) "Listen" else "Listens",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 2.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Year switcher row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = {
                        selectedYear -= 1
                        selectedDate = LocalDate.of(selectedYear, 12, 31)
                    },
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(Icons.Rounded.ChevronLeft, "Previous year", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = "$selectedYear",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = {
                        if (selectedYear < today.year) {
                            selectedYear += 1
                            selectedDate = if (selectedYear == today.year) today else LocalDate.of(selectedYear, 1, 1)
                        }
                    },
                    enabled = selectedYear < today.year,
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        Icons.Rounded.ChevronRight,
                        "Next year",
                        tint = if (selectedYear < today.year) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Calendar Heatmap Grid: Fixed Mon-Sun labels on left + scrollable Jan-Dec week columns
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 24.dp, end = 10.dp),
                ) {
                    dayLabels.forEach { day ->
                        Box(modifier = Modifier.height(26.dp), contentAlignment = Alignment.CenterStart) {
                            Text(
                                text = day,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(scrollState),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    weeks.forEachIndexed { wIdx, week ->
                        val firstValid = week.firstOrNull { it != null }
                        val prevFirst = weeks.getOrNull(wIdx - 1)?.firstOrNull { it != null }
                        val monthLabel = if (firstValid != null && (wIdx == 0 || prevFirst == null || firstValid.month != prevFirst.month)) {
                            firstValid.month.getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                        } else {
                            ""
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(modifier = Modifier.height(18.dp), contentAlignment = Alignment.Center) {
                                if (monthLabel.isNotBlank()) {
                                    Text(
                                        text = monthLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                            week.forEach { day ->
                                if (day == null) {
                                    Spacer(Modifier.size(26.dp))
                                } else {
                                    val count = countsByDate[day] ?: 0
                                    val level = intensityLevel(count)
                                    val isSelected = day == selectedDate
                                    val shape = if (isSelected) CircleShape else RoundedCornerShape(7.dp)
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(shape)
                                            .background(cellColor(level))
                                            .then(
                                                if (isSelected) {
                                                    Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .clickable { selectedDate = day },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Bottom Legend (Less -> More with 5 swatches & numeric ranges)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Less", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("More", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(8.dp))
            val legendItems = listOf(
                0 to "0",
                1 to "1-$tier1Max",
                2 to "${tier1Max + 1}-$tier2Max",
                3 to "${tier2Max + 1}-$tier3Max",
                4 to "${tier3Max + 1}-$tier4Max",
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                legendItems.forEach { (lvl, label) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(cellColor(lvl)),
                        )
                        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

private fun parseStatDurationSec(duration: String): Long {
    val parts = duration.trim().split(":").mapNotNull { it.toLongOrNull() }
    return when (parts.size) {
        2 -> parts[0] * 60L + parts[1]
        3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
        else -> 180L
    }
}

private fun formatSecShort(sec: Long): String {
    val m = (sec / 60L).coerceAtLeast(0L)
    val s = (sec % 60L).coerceAtLeast(0L)
    return "%d:%02d".format(m, s)
}

private fun formatListeningDuration(totalSeconds: Long): String {
    val sec = totalSeconds.coerceAtLeast(0L)
    val hours = sec / 3600L
    val mins = (sec % 3600L) / 60L
    val remSec = sec % 60L
    return when {
        hours > 0L -> if (mins > 0L) "${hours}h ${mins}m" else "${hours}h"
        mins > 0L -> if (remSec > 0L) "${mins}m ${remSec}s" else "${mins}m"
        else -> "${remSec}s"
    }
}
