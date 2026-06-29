package com.suraj.selif.ui.screens.library

/**
 * Selif — Library ViewModel
 * Manages library screen data and interactions.
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suraj.selif.data.repository.MusicRepository
import com.suraj.selif.data.repository.Song
import com.suraj.selif.playback.PlayerConnection
import com.suraj.selif.util.getOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection
) : ViewModel() {

    val likedSongs: StateFlow<List<Song>> = musicRepository.getLikedSongs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recentlyPlayed: StateFlow<List<Song>> = musicRepository.getRecentlyPlayed(20)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun playSong(song: Song) {
        viewModelScope.launch {
            try {
                val streamResult = musicRepository.getAudioStreamUrl(song.videoId)
                val audioUrl = streamResult.getOrNull()
                    ?: run {
                        Timber.e("Could not get audio stream for: ${song.title}")
                        return@launch
                    }

                playerConnection.playSong(song, audioUrl)
                musicRepository.recordPlay(song.videoId)

            } catch (e: Exception) {
                Timber.e(e, "Failed to play song: ${song.title}")
            }
        }
    }
}
