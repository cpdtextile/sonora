package com.sonora.player.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.sonora.player.data.model.RepeatMode
import com.sonora.player.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val playbackSpeed: Float = 1.0f
)

class SonoraPlayerController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onTrackStarted: (Long) -> Unit
) {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var progressJob: Job? = null
    val audioEffectManager = AudioEffectManager()

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    fun connect() {
        val token = SessionToken(context, ComponentName(context, SonoraPlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, token).buildAsync().also { future ->
            future.addListener(
                {
                    controller = runCatching { future.get() }.getOrNull()
                    controller?.addListener(playerListener)
                    syncState()
                    startProgressTicker()
                },
                ContextCompat.getMainExecutor(context)
            )
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncState()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            syncState()
            mediaItem?.mediaId?.toLongOrNull()?.let(onTrackStarted)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncState()
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            syncState()
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            syncState()
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            while (true) {
                controller?.let { p ->
                    if (p.isPlaying) {
                        _state.value = _state.value.copy(
                            positionMs = p.currentPosition.coerceAtLeast(0L),
                            durationMs = p.duration.coerceAtLeast(0L)
                        )
                    }
                }
                delay(500L)
            }
        }
    }

    private fun syncState() {
        val p = controller ?: return
        val mediaItem = p.currentMediaItem
        val currentId = mediaItem?.mediaId?.toLongOrNull()

        val track = if (currentId != null) {
            _state.value.queue.firstOrNull { it.id == currentId }
                ?: mediaItem.mediaMetadata.let { meta ->
                    Track(
                        id = currentId,
                        title = meta.title?.toString() ?: "Unknown Title",
                        artist = meta.artist?.toString() ?: "Unknown Artist",
                        album = meta.albumTitle?.toString() ?: "Unknown Album",
                        albumArtist = meta.albumArtist?.toString(),
                        genre = null,
                        durationMs = p.duration.coerceAtLeast(0L),
                        trackNumber = null,
                        year = null,
                        sizeBytes = 0L,
                        mimeType = null,
                        bitrate = null,
                        sampleRate = null,
                        uriString = mediaItem.localConfiguration?.uri?.toString() ?: "",
                        albumArtUri = meta.artworkUri?.toString(),
                        folderPath = "Local Storage",
                        dateAddedSec = 0L
                    )
                }
        } else {
            null
        }

        val repeat = when (p.repeatMode) {
            Player.REPEAT_MODE_ONE -> RepeatMode.ONE
            Player.REPEAT_MODE_ALL -> RepeatMode.ALL
            else -> RepeatMode.OFF
        }
        _state.value = _state.value.copy(
            currentTrack = track,
            isPlaying = p.isPlaying,
            positionMs = p.currentPosition.coerceAtLeast(0L),
            durationMs = p.duration.coerceAtLeast(track?.durationMs ?: 0L),
            shuffleEnabled = p.shuffleModeEnabled,
            repeatMode = repeat
        )
    }

    fun playQueue(tracks: List<Track>, startIndex: Int = 0) {
        val p = controller ?: return
        if (tracks.isEmpty()) return
        val safeIndex = startIndex.coerceIn(tracks.indices)
        val items = tracks.map { it.toMediaItem() }
        _state.value = _state.value.copy(
            queue = tracks,
            currentTrack = tracks[safeIndex],
            durationMs = tracks[safeIndex].durationMs
        )
        p.setMediaItems(items, safeIndex, 0L)
        p.prepare()
        p.play()
        onTrackStarted(tracks[safeIndex].id)
    }

    fun togglePlayPause() {
        val p = controller ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    fun pause() {
        controller?.pause()
    }

    fun skipNext() {
        controller?.seekToNextMediaItem()
    }

    fun skipPrevious() {
        controller?.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _state.value = _state.value.copy(positionMs = positionMs)
    }

    fun toggleShuffle() {
        val p = controller ?: return
        p.shuffleModeEnabled = !p.shuffleModeEnabled
    }

    fun cycleRepeatMode() {
        val p = controller ?: return
        p.repeatMode = when (p.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }

    fun setPlaybackSpeed(speed: Float) {
        controller?.setPlaybackSpeed(speed)
        _state.value = _state.value.copy(playbackSpeed = speed)
    }

    fun addToQueue(track: Track) {
        val p = controller ?: return
        val updated = _state.value.queue + track
        _state.value = _state.value.copy(queue = updated)
        p.addMediaItem(track.toMediaItem())
    }

    fun removeFromQueue(index: Int) {
        val p = controller ?: return
        val list = _state.value.queue.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _state.value = _state.value.copy(queue = list)
            p.removeMediaItem(index)
        }
    }

    fun release() {
        progressJob?.cancel()
        audioEffectManager.release()
        controller?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controller = null
    }

    private fun Track.toMediaItem(): MediaItem {
        val meta = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(albumArtUri?.let(Uri::parse))
            .build()
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(uriString)
            .setMediaMetadata(meta)
            .build()
    }
}
