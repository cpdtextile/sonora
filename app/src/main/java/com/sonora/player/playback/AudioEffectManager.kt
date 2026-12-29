package com.sonora.player.playback

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer

data class EqBand(
    val index: Short,
    val centerFreqHz: Int,
    val levelMb: Short,
    val minMb: Short,
    val maxMb: Short
)

class AudioEffectManager {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null

    val isSupported: Boolean
        get() = equalizer != null

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        release()
        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = false }
        }
        runCatching {
            bassBoost = BassBoost(0, audioSessionId).apply { enabled = false }
        }
    }

    fun getBands(): List<EqBand> {
        val eq = equalizer ?: return emptyList()
        val range = eq.bandLevelRange
        val minMb = range.getOrElse(0) { -1500 }
        val maxMb = range.getOrElse(1) { 1500 }
        return (0 until eq.numberOfBands).map { i ->
            val idx = i.toShort()
            EqBand(
                index = idx,
                centerFreqHz = eq.getCenterFreq(idx) / 1000,
                levelMb = eq.getBandLevel(idx),
                minMb = minMb,
                maxMb = maxMb
            )
        }
    }

    fun setEnabled(enabled: Boolean) {
        runCatching { equalizer?.enabled = enabled }
        runCatching { bassBoost?.enabled = enabled }
    }

    fun setBandLevel(band: Short, levelMb: Short) {
        runCatching { equalizer?.setBandLevel(band, levelMb) }
    }

    fun setBassBoost(strength: Short) {
        runCatching { bassBoost?.setStrength(strength.coerceIn(0, 1000)) }
    }

    fun applyPreset(name: String) {
        val eq = equalizer ?: return
        val presetCount = eq.numberOfPresets.toInt()
        for (i in 0 until presetCount) {
            if (eq.getPresetName(i.toShort()).equals(name, ignoreCase = true)) {
                runCatching { eq.usePreset(i.toShort()) }
                return
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        equalizer = null
        bassBoost = null
    }
}
