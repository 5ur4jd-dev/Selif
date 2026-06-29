package com.suraj.selif.ui.screens.home

/**
 * Selif — Home ViewModel
 * Manages home screen state and interactions.
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suraj.selif.data.repository.MusicRepository
import com.suraj.selif.data.repository.Song
import com.suraj.selif.playback.PlayerConnection
import com.suraj.selif.util.getOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _recentlyPlayed = MutableStateFlow<List<Song>>(emptyList())
    val recentlyPlayed: StateFlow<List<Song>> = _recentlyPlayed.asStateFlow()

    init {
        observeRecentlyPlayed()
    }

    private fun observeRecentlyPlayed() {
        viewModelScope.launch {
            musicRepository.getRecentlyPlayed(limit = 20).collectLatest { songs ->
                _recentlyPlayed.value = songs
            }
        }
    }

    /**
     * Play a song directly from the home screen
     */
    fun playSong(song: Song) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val streamResult = musicRepository.getAudioStreamUrl(song.videoId)
                val audioUrl = streamResult.getOrNull()
                    ?: run {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Could not get audio stream"
                        )
                        return@launch
                    }

                playerConnection.playSong(song, audioUrl)
                musicRepository.recordPlay(song.videoId)
                _uiState.value = _uiState.value.copy(isLoading = false)

            } catch (e: Exception) {
                Timber.e(e, "Failed to play song: ${song.title}")
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.localizedMessage ?: "Playback failed"
                )
            }
        }
    }
}
