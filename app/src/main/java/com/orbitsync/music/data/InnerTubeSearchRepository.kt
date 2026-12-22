package com.orbitsync.music.data

import com.orbitsync.music.domain.AlbumDetail
import com.orbitsync.music.domain.AlbumSummary
import com.orbitsync.music.domain.ArtistProfile
import com.orbitsync.music.domain.ArtistSummary
import com.orbitsync.music.domain.HomeFeed
import com.orbitsync.music.domain.SearchBundle
import com.orbitsync.music.domain.SearchFilter
import com.orbitsync.music.domain.Track

/**
 * Anonymous YouTube Music search, suggestions, artist/album discovery, and regional home feed
 * backed by NewPipeExtractor (v0.27.1).
 */
class InnerTubeSearchRepository {
    suspend fun getSuggestions(query: String): List<String> = NewPipeClient.getSearchSuggestions(query)

    suspend fun getRichSuggestions(query: String): SearchSuggestionsBundle {
        val rich = YouTubeMusicApiClient.getRichSearchSuggestions(query)
        if (rich.queries.isNotEmpty() || rich.entities.isNotEmpty()) return rich
        return SearchSuggestionsBundle(queries = NewPipeClient.getSearchSuggestions(query))
    }

    suspend fun searchBundle(query: String, filter: SearchFilter = SearchFilter.ALL): SearchBundle =
        NewPipeClient.searchBundle(query, filter)

    suspend fun search(query: String): List<Track> = NewPipeClient.searchMusic(query)

    suspend fun searchAlbums(query: String): List<AlbumSummary> = NewPipeClient.searchAlbums(query)

    suspend fun searchArtists(query: String): List<ArtistSummary> = NewPipeClient.searchArtists(query)

    suspend fun loadArtistProfile(artistName: String, artistUrl: String? = null): ArtistProfile =
        NewPipeClient.loadArtistProfile(artistName, artistUrl)

    suspend fun loadAlbumTracks(album: AlbumSummary): AlbumDetail =
        NewPipeClient.loadAlbumTracks(album)

    suspend fun findAlbumForTrack(track: Track): AlbumSummary? =
        NewPipeClient.findAlbumForTrack(track)

    suspend fun loadHomeFeed(mood: String = "All"): HomeFeed = NewPipeClient.loadHomeFeed(mood)

    suspend fun loadRelatedTracks(track: Track): List<Track> = NewPipeClient.loadRelatedTracks(track)

    fun close() = Unit
}
