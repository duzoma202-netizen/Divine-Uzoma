package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.violetSettingsStore: DataStore<Preferences> by preferencesDataStore(
    name = "violet_playback_settings"
)

data class PlaybackSettings(
    val repeatEnabled: Boolean = false,
    val autoplayNext: Boolean = true,
    val shuffleEnabled: Boolean = false,
    val volume: Float = 0.8f
)

class PlaybackSettingsDataStore(private val context: Context) {

    private object Keys {
        val REPEAT_ENABLED = booleanPreferencesKey("repeat_enabled")
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val VOLUME = floatPreferencesKey("volume")
    }

    val settingsFlow: Flow<PlaybackSettings> = context.violetSettingsStore.data.map { prefs ->
        PlaybackSettings(
            repeatEnabled = prefs[Keys.REPEAT_ENABLED] ?: false,
            autoplayNext = prefs[Keys.AUTOPLAY_NEXT] ?: true,
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            volume = (prefs[Keys.VOLUME] ?: 0.8f).coerceIn(0f, 1f)
        )
    }

    suspend fun setRepeatEnabled(enabled: Boolean) {
        context.violetSettingsStore.edit { it[Keys.REPEAT_ENABLED] = enabled }
    }

    suspend fun setAutoplayNext(enabled: Boolean) {
        context.violetSettingsStore.edit { it[Keys.AUTOPLAY_NEXT] = enabled }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.violetSettingsStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setVolume(volume: Float) {
        context.violetSettingsStore.edit { it[Keys.VOLUME] = volume.coerceIn(0f, 1f) }
    }
}
