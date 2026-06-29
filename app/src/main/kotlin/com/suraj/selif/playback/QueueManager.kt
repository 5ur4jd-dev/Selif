package com.suraj.selif.playback

/**
 * Selif — Queue Manager
 * Manages the playback queue, including shuffling and repeat logic.
 * Works alongside ExoPlayer's built-in queue.
 */

import com.suraj.selif.data.repository.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class QueueManager @Inject constructor() {

    private val _currentQueue = MutableStateFlow<List<Song>>(emptyList())
    val currentQueue: StateFlow<List<Song>> = _currentQueue.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private var originalQueue: List<Song> = emptyList()
    private var isShuffled: Boolean = false

    /**
     * Set a new queue and start playing from a specific index
     */
    fun setQueue(songs: List<Song>, startIndex: Int = 0) {
        originalQueue = songs.toList()
        _currentQueue.value = songs
        _currentIndex.value = startIndex.coerceIn(0, songs.size - 1)
        Timber.d("Queue set with ${songs.size} songs, starting at index $startIndex")
    }

    /**
     * Add a song to the end of the queue
     */
    fun addToQueue(song: Song) {
        _currentQueue.update { it + song }
        if (!isShuffled) {
            originalQueue = originalQueue + song
        }
        Timber.d("Added song to queue: ${song.title}")
    }

    /**
     * Add multiple songs to the end of the queue
     */
    fun addToQueue(songs: List<Song>) {
        _currentQueue.update { it + songs }
        if (!isShuffled) {
            originalQueue = originalQueue + songs
        }
        Timber.d("Added ${songs.size} songs to queue")
    }

    /**
     * Remove a song from the queue by index
     */
    fun removeFromQueue(index: Int) {
        val currentList = _currentQueue.value.toMutableList()
        if (index in currentList.indices) {
            currentList.removeAt(index)
            _currentQueue.value = currentList

            // Adjust current index if needed
            if (index < _currentIndex.value) {
                _currentIndex.update { it - 1 }
            } else if (index == _currentIndex.value && currentList.isNotEmpty()) {
                // Removed current song, stay at same index (next song becomes current)
                _currentIndex.update { it.coerceAtMost(currentList.size - 1) }
            }

            if (!isShuffled) {
                originalQueue = currentList.toList()
            }
            Timber.d("Removed song at index $index from queue")
        }
    }

    /**
     * Move a song within the queue
     */
    fun moveSong(fromIndex: Int, toIndex: Int) {
        val currentList = _currentQueue.value.toMutableList()
        if (fromIndex in currentList.indices && toIndex in currentList.indices) {
            val song = currentList.removeAt(fromIndex)
            currentList.add(toIndex, song)
            _currentQueue.value = currentList

            // Update current index tracking
            val currentIndex = _currentIndex.value
            _currentIndex.value = when {
                fromIndex == currentIndex -> toIndex
                fromIndex < currentIndex && toIndex >= currentIndex -> currentIndex - 1
                fromIndex > currentIndex && toIndex <= currentIndex -> currentIndex + 1
                else -> currentIndex
            }

            if (!isShuffled) {
                originalQueue = currentList.toList()
            }
        }
    }

    /**
     * Get the next song in the queue
     */
    fun getNextSong(): Song? {
        val nextIndex = _currentIndex.value + 1
        return _currentQueue.value.getOrNull(nextIndex)
    }

    /**
     * Get the previous song in the queue
     */
    fun getPreviousSong(): Song? {
        val prevIndex = _currentIndex.value - 1
        return _currentQueue.value.getOrNull(prevIndex)
    }

    /**
     * Advance to the next song (called after current song finishes)
     */
    fun advance(): Song? {
        val nextIndex = _currentIndex.value + 1
        return if (nextIndex < _currentQueue.value.size) {
            _currentIndex.value = nextIndex
            _currentQueue.value.getOrNull(nextIndex)
        } else {
            null // End of queue
        }
    }

    /**
     * Go back to the previous song
     */
    fun goBack(): Song? {
        val prevIndex = _currentIndex.value - 1
        return if (prevIndex >= 0) {
            _currentIndex.value = prevIndex
            _currentQueue.value.getOrNull(prevIndex)
        } else {
            null // Beginning of queue
        }
    }

    /**
     * Jump to a specific index in the queue
     */
    fun jumpTo(index: Int) {
        if (index in _currentQueue.value.indices) {
            _currentIndex.value = index
            Timber.d("Jumped to index $index")
        }
    }

    /**
     * Toggle shuffle mode
     */
    fun toggleShuffle(): Boolean {
        isShuffled = !isShuffled
        if (isShuffled) {
            // Save original before shuffling
            if (!isShuffled) {
                originalQueue = _currentQueue.value.toList()
            }
            // Shuffle everything except the current song
            val currentSong = _currentQueue.value.getOrNull(_currentIndex.value)
            val remaining = _currentQueue.value.filterIndexed { i, _ -> i != _currentIndex.value }
            val shuffled = remaining.shuffled(Random(System.currentTimeMillis()))
            _currentQueue.value = listOfNotNull(currentSong) + shuffled
            _currentIndex.value = 0
        } else {
            // Restore original order, find current song position
            val currentSong = _currentQueue.value.getOrNull(_currentIndex.value)
            _currentQueue.value = originalQueue
            _currentIndex.value = originalQueue.indexOfFirst { it.id == currentSong?.id }
                .coerceAtLeast(0)
        }
        Timber.d("Shuffle mode: $isShuffled")
        return isShuffled
    }

    /**
     * Get the current song
     */
    fun getCurrentSong(): Song? {
        return _currentQueue.value.getOrNull(_currentIndex.value)
    }

    /**
     * Clear the entire queue
     */
    fun clearQueue() {
        _currentQueue.value = emptyList()
        _currentIndex.value = 0
        originalQueue = emptyList()
        isShuffled = false
        Timber.d("Queue cleared")
    }

    /**
     * Get queue size
     */
    fun getQueueSize(): Int = _currentQueue.value.size

    /**
     * Check if queue is empty
     */
    fun isEmpty(): Boolean = _currentQueue.value.isEmpty()
}
