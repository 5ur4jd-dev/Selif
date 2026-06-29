package com.suraj.selif.playback

/**
 * Selif — Player Connection
 * Wraps ExoPlayer with app-specific state management.
 * Provides Flow-based state observation for Compose UI.
 */

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaBrowser
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.suraj.selif.data.repository.Song
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Represents the current playback state
 */
data class PlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentSong: Song? = null,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val hasNext: Boolean = false,
    val hasPrevious: Boolean = false,
    val shuffleMode: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val error: String? = null
)

/**
 * Queue state
 */
data class QueueState(
    val songs: List<Song> = emptyList(),
    val currentIndex: Int = 0
)

@UnstableApi
@Singleton
class PlayerConnection @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private var mediaBrowser: MediaBrowser? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _queueState = MutableStateFlow(QueueState())
    val queueState: StateFlow<QueueState> = _queueState.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private var positionUpdateJob: kotlinx.coroutines.Job? = null

    init {
        initializeMediaBrowser()
    }

    private fun initializeMediaBrowser() {
        val sessionToken = SessionToken(
            context,
            ComponentName(context, MusicService::class.java)
        )

        MediaBrowser.Builder(context, sessionToken)
            .setListener(object : MediaBrowser.Listener {
                override fun onDisconnected(controller: androidx.media3.session.MediaController) {
                    Timber.w("MediaBrowser disconnected")
                    _isConnected.value = false
                }
            })
            .buildAsync()
            .apply {
                addListener({
                    try {
                        mediaBrowser = get()
                        _isConnected.value = true
                        Timber.d("MediaBrowser connected")
                        setupPlayerListener()
                        startPositionUpdates()
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to connect MediaBrowser")
                        _playbackState.update { it.copy(error = "Failed to connect to playback service") }
                    }
                }, MoreExecutors.directExecutor())
            }
    }

    private fun setupPlayerListener() {
        val browser = mediaBrowser ?: return

        browser.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.update { it.copy(isPlaying = isPlaying) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val isBuffering = playbackState == Player.STATE_BUFFERING
                _playbackState.update { it.copy(isBuffering = isBuffering) }
            }

            override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
                updateCurrentSongFromMetadata(mediaMetadata)
            }

            override fun onEvents(player: Player, events: Player.Events) {
                if (events.contains(Player.EVENT_POSITION_DISCONTINUITY) ||
                    events.contains(Player.EVENT_MEDIA_ITEM_TRANSITION)
                ) {
                    updatePosition(player)
                }
                _playbackState.update {
                    it.copy(
                        hasNext = player.hasNextMediaItem(),
                        hasPrevious = player.hasPreviousMediaItem(),
                        shuffleMode = player.shuffleModeEnabled,
                        repeatMode = player.repeatMode
                    )
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Timber.e(error, "Playback error: ${error.errorCodeName}")
                _playbackState.update { it.copy(error = error.localizedMessage) }
            }
        })
    }

    private fun updateCurrentSongFromMetadata(metadata: MediaMetadata) {
        val videoId = metadata.extras?.getString("videoId") ?: ""
        val song = Song(
            id = videoId,
            title = metadata.title?.toString() ?: "Unknown",
            artist = metadata.artist?.toString() ?: "Unknown Artist",
            artistId = null,
            album = metadata.albumTitle?.toString(),
            albumId = null,
            durationMs = 0L,
            thumbnailUrl = metadata.artworkUri?.toString() ?: "",
            videoId = videoId
        )
        _playbackState.update { it.copy(currentSong = song) }
    }

    private fun startPositionUpdates() {
        positionUpdateJob?.cancel()
        positionUpdateJob = scope.launch {
            while (true) {
                val browser = mediaBrowser
                if (browser != null) {
                    _playbackState.update {
                        it.copy(
                            currentPosition = browser.currentPosition,
                            duration = browser.duration.coerceAtLeast(0L)
                        )
                    }
                }
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    private fun updatePosition(player: Player) {
        _playbackState.update {
            it.copy(
                currentPosition = player.currentPosition,
                duration = player.duration.coerceAtLeast(0L)
            )
        }
    }

    // ============================================================
    // Playback Controls
    // ============================================================

    /**
     * Play a single song
     */
    fun playSong(song: Song, audioUrl: String) {
        val browser = mediaBrowser ?: return

        val mediaItem = buildMediaItem(song, audioUrl)
        browser.setMediaItem(mediaItem)
        browser.prepare()
        browser.play()

        _playbackState.update { it.copy(currentSong = song, error = null) }
    }

    /**
     * Play a song from the queue
     */
    fun playFromQueue(songs: List<Song>, startIndex: Int, audioUrlResolver: suspend (String) -> String?) {
        scope.launch {
            _queueState.update { QueueState(songs = songs, currentIndex = startIndex) }

            val startSong = songs.getOrNull(startIndex) ?: return@launch
            val url = audioUrlResolver(startSong.videoId) ?: run {
                _playbackState.update { it.copy(error = "Could not resolve audio URL") }
                return@launch
            }

            val mediaItems = songs.map { song ->
                buildMediaItem(song, "") // URL will be resolved when needed
            }

            val browser = mediaBrowser ?: return@launch
            browser.setMediaItems(mediaItems, startIndex, 0L)

            // Override the current item with resolved URL
            val startItem = buildMediaItem(startSong, url)
            browser.replaceMediaItem(startIndex, startItem)
            browser.prepare()
            browser.play()

            _playbackState.update { it.copy(currentSong = startSong, error = null) }
        }
    }

    /**
     * Add a song to the queue
     */
    fun addToQueue(song: Song, audioUrl: String) {
        val browser = mediaBrowser ?: return
        val mediaItem = buildMediaItem(song, audioUrl)
        browser.addMediaItem(mediaItem)

        _queueState.update { state ->
            state.copy(songs = state.songs + song)
        }
    }

    /**
     * Play/Pause toggle
     */
    fun playPause() {
        val browser = mediaBrowser ?: return
        if (browser.isPlaying) {
            browser.pause()
        } else {
            browser.play()
        }
    }

    /**
     * Skip to next
     */
    fun skipToNext() {
        mediaBrowser?.seekToNextMediaItem()
    }

    /**
     * Skip to previous
     */
    fun skipToPrevious() {
        mediaBrowser?.seekToPreviousMediaItem()
    }

    /**
     * Seek to position
     */
    fun seekTo(positionMs: Long) {
        mediaBrowser?.seekTo(positionMs)
    }

    /**
     * Toggle shuffle
     */
    fun toggleShuffle() {
        val browser = mediaBrowser ?: return
        browser.shuffleModeEnabled = !browser.shuffleModeEnabled
    }

    /**
     * Cycle repeat mode: OFF -> ALL -> ONE -> OFF
     */
    fun cycleRepeatMode() {
        val browser = mediaBrowser ?: return
        browser.repeatMode = when (browser.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    fun setVolume(volume: Float) {
        mediaBrowser?.volume = volume.coerceIn(0f, 1f)
    }

    /**
     * Stop playback
     */
    fun stop() {
        mediaBrowser?.stop()
        _playbackState.update { PlaybackState() }
    }

    /**
     * Release resources
     */
    fun release() {
        positionUpdateJob?.cancel()
        scope.cancel()
        mediaBrowser?.release()
        mediaBrowser = null
    }

    private fun buildMediaItem(song: Song, audioUrl: String): MediaItem {
        return MediaItem.Builder()
            .setMediaId(song.videoId)
            .setUri(audioUrl)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artist)
                    .setAlbumTitle(song.album)
                    .setArtworkUri(Uri.parse(song.thumbnailUrl))
                    .setMediaType(MediaMetadata.MEDIA_TYPE_MUSIC)
                    .setExtras(Bundle().apply { putString("videoId", song.videoId) })
                    .build()
            )
            .build()
    }
}
