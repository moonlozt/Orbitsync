package com.orbitsync.music.data

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.libraryDataStore by preferencesDataStore(name = "orbitsync_library")

class LibraryRepository(private val context: Context) {
    val savedTrackIds: Flow<Set<String>> = context.libraryDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences[SavedTracks] ?: emptySet() }

    suspend fun setSaved(trackId: String, saved: Boolean) {
        context.libraryDataStore.edit { preferences ->
            val current = preferences[SavedTracks].orEmpty()
            preferences[SavedTracks] = if (saved) current + trackId else current - trackId
        }
    }

    private companion object {
        val SavedTracks: Preferences.Key<Set<String>> = stringSetPreferencesKey("saved_track_ids")
    }
}
