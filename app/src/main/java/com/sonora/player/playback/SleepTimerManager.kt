package com.sonora.player.playback

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SleepTimerManager(
    private val scope: CoroutineScope,
    private val onTimerFinished: () -> Unit
) {
    private var timerJob: Job? = null
    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    val isActive: Boolean
        get() = _remainingSeconds.value > 0L

    fun start(minutes: Int) {
        cancel()
        if (minutes <= 0) return
        val totalSeconds = minutes * 60L
        _remainingSeconds.value = totalSeconds
        timerJob = scope.launch {
            while (_remainingSeconds.value > 0L) {
                delay(1000L)
                _remainingSeconds.value = (_remainingSeconds.value - 1L).coerceAtLeast(0L)
            }
            onTimerFinished()
        }
    }

    fun cancel() {
        timerJob?.cancel()
        timerJob = null
        _remainingSeconds.value = 0L
    }
}
