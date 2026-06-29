package com.suraj.selif.data.datastore

/**
 * Selif — User Preferences (DataStore)
 * Manages app settings persistently
 */

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.suraj.selif.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = Constants.DATASTORE_NAME)

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val dataStore = context.dataStore

    // Theme
    val themeMode: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_THEME_MODE] ?: "SYSTEM"
    }

    val dynamicColor: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_DYNAMIC_COLOR] ?: true
    }

    // Audio Quality
    val audioQuality: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_AUDIO_QUALITY] ?: Constants.DEFAULT_AUDIO_QUALITY
    }

    // Spotify Integration
    val spotifyAccessToken: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_SPOTIFY_ACCESS_TOKEN]
    }

    val spotifyRefreshToken: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_SPOTIFY_REFRESH_TOKEN]
    }

    val spotifyTokenExpiry: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_SPOTIFY_TOKEN_EXPIRY] ?: 0L
    }

    val spotifyConnected: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_SPOTIFY_CONNECTED] ?: false
    }

    // Playback
    val sleepTimerMinutes: Flow<Int> = dataStore.data.map { prefs ->
        prefs[KEY_SLEEP_TIMER_MINUTES] ?: 0
    }

    // Onboarding
    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    // Write operations
    suspend fun setThemeMode(mode: String) {
        dataStore.edit { prefs ->
            prefs[KEY_THEME_MODE] = mode
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_DYNAMIC_COLOR] = enabled
        }
    }

    suspend fun setAudioQuality(quality: String) {
        dataStore.edit { prefs ->
            prefs[KEY_AUDIO_QUALITY] = quality
        }
    }

    suspend fun setSpotifyTokens(accessToken: String, refreshToken: String?, expiresIn: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_SPOTIFY_ACCESS_TOKEN] = accessToken
            refreshToken?.let { prefs[KEY_SPOTIFY_REFRESH_TOKEN] = it }
            prefs[KEY_SPOTIFY_TOKEN_EXPIRY] = System.currentTimeMillis() + (expiresIn * 1000)
            prefs[KEY_SPOTIFY_CONNECTED] = true
        }
    }

    suspend fun clearSpotifyTokens() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_SPOTIFY_ACCESS_TOKEN)
            prefs.remove(KEY_SPOTIFY_REFRESH_TOKEN)
            prefs.remove(KEY_SPOTIFY_TOKEN_EXPIRY)
            prefs[KEY_SPOTIFY_CONNECTED] = false
        }
    }

    suspend fun setOnboardingCompleted() {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun setSleepTimerMinutes(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_SLEEP_TIMER_MINUTES] = minutes
        }
    }

    companion object {
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        private val KEY_AUDIO_QUALITY = stringPreferencesKey("audio_quality")
        private val KEY_SPOTIFY_ACCESS_TOKEN = stringPreferencesKey("spotify_access_token")
        private val KEY_SPOTIFY_REFRESH_TOKEN = stringPreferencesKey("spotify_refresh_token")
        private val KEY_SPOTIFY_TOKEN_EXPIRY = longPreferencesKey("spotify_token_expiry")
        private val KEY_SPOTIFY_CONNECTED = booleanPreferencesKey("spotify_connected")
        private val KEY_SLEEP_TIMER_MINUTES = intPreferencesKey("sleep_timer_minutes")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}
