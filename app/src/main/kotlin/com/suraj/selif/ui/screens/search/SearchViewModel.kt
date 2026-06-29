package com.suraj.selif.ui.screens.search

/**
 * Selif — Search ViewModel
 * Handles search queries, debouncing, and playback initiation.
 */

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.suraj.selif.data.repository.MusicRepository
import com.suraj.selif.data.repository.Song
import com.suraj.selif.playback.PlayerConnection
import com.suraj.selif.util.NetworkResult
import com.suraj.selif.util.getOrNull
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

data class SearchUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasSearched: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val musicRepository: MusicRepository,
    private val playerConnection: PlayerConnection
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Song>>(emptyList())
    val searchResults: StateFlow<List<Song>> = _searchResults.asStateFlow()

    private val _searchHistory = MutableStateFlow<List<String>>(emptyList())
    val searchHistory: StateFlow<List<String>> = _searchHistory.asStateFlow()

    init {
        // Debounced auto-search
        viewModelScope.launch {
            _searchQuery
                .debounce(400) // Wait 400ms after user stops typing
                .collectLatest { query ->
                    if (query.length >= 2) {
                        performSearch()
                    } else if (query.isEmpty()) {
                        _searchResults.value = emptyList()
                        _uiState.update { it.copy(hasSearched = false, error = null) }
                    }
                }
        }

        loadSearchHistory()
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * Perform search using the current query
     */
    fun performSearch() {
        val query = _searchQuery.value.trim()
        if (query.length < 2) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, hasSearched = true) }

            try {
                when (val result = musicRepository.search(query)) {
                    is NetworkResult.Success -> {
                        _searchResults.value = result.data
                        addToHistory(query)
                        _uiState.update { it.copy(isLoading = false) }
                    }
                    is NetworkResult.Error -> {
                        _searchResults.value = emptyList()
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message
                            )
                        }
                    }
                    is NetworkResult.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            } catch (e: Exception) {
                Timber.e(e, "Search error for query: $query")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Search failed"
                    )
                }
            }
        }
    }

    /**
     * Play a song from search results
     */
    fun playSong(song: Song) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val streamResult = musicRepository.getAudioStreamUrl(song.videoId)
                val audioUrl = streamResult.getOrNull()
                    ?: run {
                        _uiState.update {
                            it.copy(isLoading = false, error = "Could not get audio stream")
                        }
                        return@launch
                    }

                playerConnection.playSong(song, audioUrl)
                musicRepository.recordPlay(song.videoId)
                _uiState.update { it.copy(isLoading = false) }

            } catch (e: Exception) {
                Timber.e(e, "Failed to play song: ${song.title}")
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Playback failed"
                    )
                }
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _uiState.update { SearchUiState() }
    }

    fun removeFromHistory(query: String) {
        _searchHistory.update { history ->
            history.filter { it != query }
        }
        // TODO: Persist history changes to DataStore
    }

    private fun addToHistory(query: String) {
        _searchHistory.update { history ->
            (listOf(query) + history.filter { it != query }).take(20)
        }
        // TODO: Persist history to DataStore
    }

    private fun loadSearchHistory() {
        // TODO: Load from DataStore
        _searchHistory.value = emptyList()
    }
}
