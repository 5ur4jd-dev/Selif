package com.suraj.selif.playback

/**
 * Selif — Sleep Timer
 * Automatically pauses playback after a specified duration.
 */

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SleepTimer @Inject constructor() {

    private val scope = CoroutineScope(Dispatchers.Main)
    private var timerJob: Job? = null

    private val _remainingMinutes = MutableStateFlow(0)
    val remainingMinutes: StateFlow<Int> = _remainingMinutes.asStateFlow()

    private val _isActive = MutableStateFlow(false)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    var onTimerComplete: (() -> Unit)? = null

    /**
     * Start the sleep timer with specified minutes
     */
    fun start(minutes: Int) {
        cancel() // Cancel any existing timer

        if (minutes <= 0) return

        _remainingMinutes.value = minutes
        _isActive.value = true

        Timber.d("Sleep timer started: $minutes minutes")

        timerJob = scope.launch {
            var remaining = minutes
            while (remaining > 0) {
                delay(60_000L) // Wait 1 minute
                remaining--
                _remainingMinutes.value = remaining
                Timber.d("Sleep timer: $remaining minutes remaining")
            }
            // Timer complete
            _isActive.value = false
            _remainingMinutes.value = 0
            Timber.d("Sleep timer completed")
            onTimerComplete?.invoke()
        }
    }

    /**
     * Cancel the active sleep timer
     */
    fun cancel() {
        timerJob?.cancel()
        timerJob = null
        _isActive.value = false
        _remainingMinutes.value = 0
        Timber.d("Sleep timer cancelled")
    }

    /**
     * Add more time to an active timer
     */
    fun extend(minutes: Int) {
        val currentRemaining = _remainingMinutes.value
        if (currentRemaining > 0) {
            start(currentRemaining + minutes)
        }
    }
}
