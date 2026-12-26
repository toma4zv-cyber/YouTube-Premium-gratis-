package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "video_extra_prefs")

data class UserSettings(
    val darkThemeEnabled: Boolean = true,
    val autoplayEnabled: Boolean = true,
    val hdThumbnailsEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme_enabled")
        val AUTOPLAY = booleanPreferencesKey("autoplay_enabled")
        val HD_THUMBNAILS = booleanPreferencesKey("hd_thumbnails_enabled")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            darkThemeEnabled = prefs[Keys.DARK_THEME] ?: true,
            autoplayEnabled = prefs[Keys.AUTOPLAY] ?: true,
            hdThumbnailsEnabled = prefs[Keys.HD_THUMBNAILS] ?: true
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setAutoplay(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTOPLAY] = enabled }
    }

    suspend fun setHdThumbnails(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HD_THUMBNAILS] = enabled }
    }
}
