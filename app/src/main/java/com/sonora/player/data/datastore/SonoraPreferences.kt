package com.sonora.player.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sonora_settings")

enum class ThemeMode { DARK, LIGHT, SYSTEM }
enum class VisualizerStyle(val label: String) {
    BARS("Spectrum"),
    WAVEFORM("Waveform"),
    CIRCULAR("Circular"),
    MINIMAL("Minimal")
}

data class SonoraPrefsState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentHex: String = "#D9822B",
    val playbackSpeed: Float = 1.0f,
    val gaplessEnabled: Boolean = true,
    val visualizerEnabled: Boolean = false,
    val visualizerStyle: VisualizerStyle = VisualizerStyle.BARS,
    val lastTrackId: Long = -1L,
    val lastPositionMs: Long = 0L,
    val eqEnabled: Boolean = false,
    val eqPreset: String = "Normal",
    val bassBoostStrength: Int = 0
)

class SonoraPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_HEX = stringPreferencesKey("accent_hex")
        val PLAYBACK_SPEED = floatPreferencesKey("playback_speed")
        val GAPLESS = booleanPreferencesKey("gapless_enabled")
        val VISUALIZER_ENABLED = booleanPreferencesKey("visualizer_enabled")
        val VISUALIZER_STYLE = stringPreferencesKey("visualizer_style")
        val LAST_TRACK_ID = longPreferencesKey("last_track_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val BASS_BOOST = intPreferencesKey("bass_boost_strength")
    }

    val state: Flow<SonoraPrefsState> = context.dataStore.data.map { p ->
        SonoraPrefsState(
            themeMode = runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: "DARK") }.getOrDefault(ThemeMode.DARK),
            accentHex = p[Keys.ACCENT_HEX] ?: "#D9822B",
            playbackSpeed = p[Keys.PLAYBACK_SPEED] ?: 1.0f,
            gaplessEnabled = p[Keys.GAPLESS] ?: true,
            visualizerEnabled = p[Keys.VISUALIZER_ENABLED] ?: false,
            visualizerStyle = runCatching {
                VisualizerStyle.valueOf(p[Keys.VISUALIZER_STYLE] ?: "BARS")
            }.getOrDefault(VisualizerStyle.BARS),
            lastTrackId = p[Keys.LAST_TRACK_ID] ?: -1L,
            lastPositionMs = p[Keys.LAST_POSITION_MS] ?: 0L,
            eqEnabled = p[Keys.EQ_ENABLED] ?: false,
            eqPreset = p[Keys.EQ_PRESET] ?: "Normal",
            bassBoostStrength = p[Keys.BASS_BOOST] ?: 0
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentHex(hex: String) {
        context.dataStore.edit { it[Keys.ACCENT_HEX] = hex }
    }

    suspend fun setPlaybackSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.PLAYBACK_SPEED] = speed }
    }

    suspend fun setVisualizerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VISUALIZER_ENABLED] = enabled }
    }

    suspend fun setVisualizerStyle(style: VisualizerStyle) {
        context.dataStore.edit { it[Keys.VISUALIZER_STYLE] = style.name }
    }

    suspend fun saveLastPlayback(trackId: Long, positionMs: Long) {
        context.dataStore.edit {
            it[Keys.LAST_TRACK_ID] = trackId
            it[Keys.LAST_POSITION_MS] = positionMs
        }
    }

    suspend fun setEqState(enabled: Boolean, preset: String, bassBoost: Int) {
        context.dataStore.edit {
            it[Keys.EQ_ENABLED] = enabled
            it[Keys.EQ_PRESET] = preset
            it[Keys.BASS_BOOST] = bassBoost
        }
    }
}
