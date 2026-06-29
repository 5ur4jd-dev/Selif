package com.suraj.selif.ui.screens.player

/**
 * Selif — Now Playing ViewModel
 * Bridges playback state with the Now Playing UI.
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suraj.selif.data.repository.MusicRepository
import com.suraj.selif.playback.PlayerConnection
import com.suraj.selif.playback.PlaybackState
import com.suraj.selif.playback.QueueState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class NowPlayingViewModel @Inject constructor(
    private val playerConnection: PlayerConnection,
    private val musicRepository: MusicRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playerConnection.playbackState
    val queueState: StateFlow<QueueState> = playerConnection.queueState

    fun playPause() {
        playerConnection.playPause()
    }

    fun skipToNext() {
        playerConnection.skipToNext()
    }

    fun skipToPrevious() {
        playerConnection.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        playerConnection.seekTo(positionMs)
    }

    fun toggleShuffle() {
        playerConnection.toggleShuffle()
    }

    fun cycleRepeatMode() {
        playerConnection.cycleRepeatMode()
    }

    fun toggleLike() {
        val currentSong = playbackState.value.currentSong ?: return
        viewModelScope.launch {
            try {
                musicRepository.toggleLike(currentSong.videoId)
            } catch (e: Exception) {
                Timber.e(e, "Failed to toggle like")
            }
        }
    }

    fun playQueueItem(index: Int) {
        // TODO: Implement queue item playback
        Timber.d("Play queue item at index: $index")
    }

    fun showSleepTimerDialog() {
        // TODO: Show sleep timer dialog
        Timber.d("Show sleep timer dialog")
    }

    override fun onCleared() {
        super.onCleared()
        // Don't release player connection here — it's a singleton
    }
}
