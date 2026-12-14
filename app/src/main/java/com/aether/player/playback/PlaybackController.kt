package com.aether.player.playback

import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.aether.player.data.PrefsManager
import com.aether.player.data.repository.MusicRepository
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackState(
    val currentMediaItem: MediaItem? = null,
    val isPlaying: Boolean = false,
    val currentPosition: Long = 0L,
    val duration: Long = 0L,
    val bufferedPosition: Long = 0L,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val shuffleModeEnabled: Boolean = false,
    val queue: List<MediaItem> = emptyList(),
    val currentIndex: Int = -1
)

class PlaybackController(
    private val context: Context,
    private val repository: MusicRepository? = null
) {
    private var mediaControllerFuture: ListenableFuture<MediaController>
    private var mediaController: MediaController? = null
    private val prefsManager = PrefsManager(context)
    private val scope = CoroutineScope(Dispatchers.IO)

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val handler = Handler(Looper.getMainLooper())
    private var loggedCurrentTrackUri: String? = null
    private var trackPlayStartTime: Long = 0L

    private val updateProgressAction = object : Runnable {
        override fun run() {
            val controller = mediaController
            if (controller?.isPlaying == true) {
                updateState()
                checkAndLogPlayStats(controller)
            }
            handler.postDelayed(this, 1000)
        }
    }

    init {
        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        mediaControllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        mediaControllerFuture.addListener(
            {
                try {
                    mediaController = mediaControllerFuture.get()
                    setupListeners()
                    handler.post(updateProgressAction)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    private fun setupListeners() {
        mediaController?.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                loggedCurrentTrackUri = null
                trackPlayStartTime = System.currentTimeMillis()
                updateState()
                mediaItem?.localConfiguration?.uri?.let {
                    prefsManager.saveLastPlayed(it.toString())
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updateState()
                if (isPlaying) {
                    trackPlayStartTime = System.currentTimeMillis()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                updateState()
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                updateState()
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                updateState()
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                updateState()
            }
        })
    }

    private fun checkAndLogPlayStats(controller: MediaController) {
        val currentUri = controller.currentMediaItem?.localConfiguration?.uri?.toString() ?: return
        if (currentUri != loggedCurrentTrackUri && controller.currentPosition >= 10000L) {
            loggedCurrentTrackUri = currentUri
            repository?.let { repo ->
                scope.launch { repo.logPlay(currentUri) }
            }
        }
    }

    fun updateState() {
        val controller = mediaController ?: return

        if (controller.isPlaying) {
            prefsManager.savePlaybackPosition(controller.currentPosition)
        }

        val queueList = mutableListOf<MediaItem>()
        for (i in 0 until controller.mediaItemCount) {
            queueList.add(controller.getMediaItemAt(i))
        }

        _playbackState.value = PlaybackState(
            currentMediaItem = controller.currentMediaItem,
            isPlaying = controller.isPlaying,
            currentPosition = controller.currentPosition,
            duration = if (controller.duration > 0) controller.duration else 0L,
            bufferedPosition = controller.bufferedPosition,
            repeatMode = controller.repeatMode,
            shuffleModeEnabled = controller.shuffleModeEnabled,
            queue = queueList,
            currentIndex = controller.currentMediaItemIndex
        )
    }

    fun playMediaQueue(items: List<MediaItem>, startIndex: Int, startPositionMs: Long = 0L, autoPlay: Boolean = true) {
        handler.post {
            val controller = mediaController ?: return@post
            controller.setMediaItems(items, startIndex, startPositionMs)
            controller.prepare()
            if (autoPlay) {
                controller.play()
            }
        }
    }

    fun play() {
        handler.post { mediaController?.play() }
    }

    fun pause() {
        handler.post { mediaController?.pause() }
    }

    fun seekTo(positionMs: Long) {
        handler.post { mediaController?.seekTo(positionMs) }
    }

    fun skipToNext() {
        handler.post { mediaController?.seekToNext() }
    }

    fun skipToPrevious() {
        handler.post {
            val controller = mediaController ?: return@post
            if (controller.currentPosition > 3000L) {
                controller.seekTo(0)
            } else {
                controller.seekToPrevious()
            }
        }
    }

    fun setRepeatMode(repeatMode: Int) {
        handler.post { mediaController?.repeatMode = repeatMode }
    }

    fun setShuffleModeEnabled(shuffleModeEnabled: Boolean) {
        handler.post { mediaController?.shuffleModeEnabled = shuffleModeEnabled }
    }

    fun playQueueIndex(index: Int) {
        handler.post {
            val controller = mediaController ?: return@post
            if (index in 0 until controller.mediaItemCount) {
                controller.seekTo(index, 0L)
                controller.play()
            }
        }
    }

    fun addNext(item: MediaItem) {
        handler.post {
            val controller = mediaController ?: return@post
            val nextIndex = (controller.currentMediaItemIndex + 1).coerceAtMost(controller.mediaItemCount)
            controller.addMediaItem(nextIndex, item)
            updateState()
        }
    }

    fun addToQueue(item: MediaItem) {
        handler.post {
            val controller = mediaController ?: return@post
            controller.addMediaItem(item)
            updateState()
        }
    }

    fun removeQueueItem(index: Int) {
        handler.post {
            val controller = mediaController ?: return@post
            if (index in 0 until controller.mediaItemCount) {
                controller.removeMediaItem(index)
                updateState()
            }
        }
    }

    fun clearQueue() {
        handler.post {
            val controller = mediaController ?: return@post
            controller.clearMediaItems()
            updateState()
        }
    }

    fun release() {
        handler.removeCallbacks(updateProgressAction)
        MediaController.releaseFuture(mediaControllerFuture)
        mediaController = null
    }
}
