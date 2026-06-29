package com.suraj.selif.playback

/**
 * Selif — Music Playback Service (Media3)
 * Foreground service for background audio playback.
 * Provides MediaSession for lock-screen controls and notification.
 */

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.suraj.selif.R
import com.suraj.selif.util.Constants
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class MusicService : MediaSessionService() {

    @Inject
    lateinit var exoPlayer: ExoPlayer

    private var mediaSession: MediaSession? = null

    // Custom session commands
    companion object {
        const val COMMAND_TOGGLE_LIKE = "toggle_like"
        const val COMMAND_SLEEP_TIMER = "sleep_timer"
        const val COMMAND_ADD_TO_QUEUE = "add_to_queue"
        const val EXTRA_VIDEO_ID = "video_id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_ARTIST = "artist"
        const val EXTRA_THUMBNAIL = "thumbnail"
    }

    override fun onCreate() {
        super.onCreate()
        Timber.d("MusicService created")
        createNotificationChannel()
        initializeMediaSession()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            Constants.PLAYBACK_CHANNEL_ID,
            getString(R.string.playback_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.playback_channel_description)
            setShowBadge(false)
        }

        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    private fun initializeMediaSession() {
        // Build the media session with custom layout for notification
        val customLayout = ImmutableList.of(
            CommandButton.Builder()
                .setDisplayName(getString(R.string.action_like))
                .setSessionCommand(SessionCommand(COMMAND_TOGGLE_LIKE, Bundle()))
                .setIconResId(R.drawable.ic_favorite_border)
                .build(),
            CommandButton.Builder()
                .setDisplayName(getString(R.string.action_sleep_timer))
                .setSessionCommand(SessionCommand(COMMAND_SLEEP_TIMER, Bundle()))
                .setIconResId(R.drawable.ic_timer)
                .build()
        )

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setId(Constants.MEDIA_SESSION_TAG)
            .setCallback(MediaSessionCallback())
            .setCustomLayout(customLayout)
            .build()

        // Listen to player state changes
        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                Timber.d("Playback state changed: isPlaying=$isPlaying")
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                Timber.d("Media item transitioned: ${mediaItem?.mediaId}")
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                Timber.e(error, "Player error occurred")
            }
        })
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        // Stop service when app is swiped away and nothing is playing
        if (!exoPlayer.isPlaying) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        Timber.d("MusicService destroyed")
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    /**
     * MediaSession callback for handling custom commands
     */
    private inner class MediaSessionCallback : MediaSession.Callback {

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            // Declare custom commands available to controllers
            val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                .add(SessionCommand(COMMAND_TOGGLE_LIKE, Bundle()))
                .add(SessionCommand(COMMAND_SLEEP_TIMER, Bundle()))
                .add(SessionCommand(COMMAND_ADD_TO_QUEUE, Bundle()))
                .build()

            return MediaSession.ConnectionResult.accept(
                sessionCommands,
                MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS
            )
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                COMMAND_TOGGLE_LIKE -> {
                    val videoId = args.getString(EXTRA_VIDEO_ID)
                    Timber.d("Toggle like for: $videoId")
                    // TODO: Trigger like toggle via repository
                }
                COMMAND_SLEEP_TIMER -> {
                    Timber.d("Sleep timer command")
                    // TODO: Set sleep timer
                }
                COMMAND_ADD_TO_QUEUE -> {
                    val videoId = args.getString(EXTRA_VIDEO_ID)
                    val title = args.getString(EXTRA_TITLE)
                    val artist = args.getString(EXTRA_ARTIST)
                    val thumbnail = args.getString(EXTRA_THUMBNAIL)
                    Timber.d("Add to queue: $title by $artist")
                    // TODO: Add to queue via QueueManager
                }
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }
}
