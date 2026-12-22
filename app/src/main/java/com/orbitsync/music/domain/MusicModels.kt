package com.orbitsync.music.domain

import kotlinx.serialization.Serializable

enum class StreamQuality {
    LOW,
    MEDIUM,
    HIGH,
}

enum class SearchFilter(val label: String) {
    ALL("All"),
    SONGS("Song"),
    VIDEO("Video"),
    ALBUMS("Album"),
    ARTIST("Artist"),
    COMMUNITY_PLAYLIST("Community Playlist"),
    PODCASTS("Podcast"),
    EPISODES("Episode"),
}

@Serializable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val duration: String = "",
    val artworkSeed: Long = 0L,
    val streamUri: String = "",
    val artworkUrl: String? = null,
    val artistUrl: String? = null,
    val isExplicit: Boolean = false,
    val isVideo: Boolean = false,
    val subtitleMeta: String = "",
)

@Serializable
data class AlbumSummary(
    val id: String,
    val title: String,
    val artist: String,
    val url: String,
    val artworkUrl: String? = null,
    val artworkSeed: Long = id.hashCode().toLong().and(0x7FFFFFFF),
    val trackCount: Int = 0,
    val subtitle: String = "",
    val isExplicit: Boolean = false,
    val isPlaylist: Boolean = false,
)

@Serializable
data class ArtistSummary(
    val id: String,
    val name: String,
    val url: String? = null,
    val avatarUrl: String? = null,
    val subscriberText: String = "",
    val artworkSeed: Long = name.hashCode().toLong().and(0x7FFFFFFF),
)

data class ArtistProfile(
    val name: String,
    val url: String? = null,
    val avatarUrl: String? = null,
    val subscriberText: String = "",
    val songs: List<Track> = emptyList(),
    val albums: List<AlbumSummary> = emptyList(),
    val videos: List<Track> = emptyList(),
    val relatedArtists: List<ArtistSummary> = emptyList(),
)

data class AlbumDetail(
    val album: AlbumSummary,
    val tracks: List<Track> = emptyList(),
)

@Serializable
data class UserPlaylist(
    val id: String,
    val name: String,
    val tracks: List<Track> = emptyList(),
    val coverUri: String? = null,
    val createdAtMs: Long = 0L,
)

@Serializable
data class PlayEvent(
    val trackId: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val artworkUrl: String? = null,
    val artistUrl: String? = null,
    val durationSec: Long = 0L,
    val listenedSec: Long = 0L,
    val epochMs: Long = 0L,
)

@Serializable
data class HomeShelf(
    val title: String,
    val strapline: String = "",
    val playlists: List<AlbumSummary> = emptyList(),
    val tracks: List<Track> = emptyList(),
)

@Serializable
data class HomeFeed(
    val shelves: List<HomeShelf> = emptyList(),
    val quickGrid: List<Track> = emptyList(),
    val featured: List<Track> = emptyList(),
    val seasonalTitle: String = "",
    val seasonalPlaylists: List<AlbumSummary> = emptyList(),
    val chartPlaylists: List<AlbumSummary> = emptyList(),
    val albums: List<AlbumSummary> = emptyList(),
    val communityPlaylists: List<AlbumSummary> = emptyList(),
    val musicVideos: List<Track> = emptyList(),
    val quickPicks: List<Track> = emptyList(),
)

data class SearchBundle(
    val topResultTrack: Track? = null,
    val topResultArtist: ArtistSummary? = null,
    val topResultAlbum: AlbumSummary? = null,
    val tracks: List<Track> = emptyList(),
    val videos: List<Track> = emptyList(),
    val albums: List<AlbumSummary> = emptyList(),
    val artists: List<ArtistSummary> = emptyList(),
    val playlists: List<AlbumSummary> = emptyList(),
    val podcasts: List<AlbumSummary> = emptyList(),
    val episodes: List<Track> = emptyList(),
)
