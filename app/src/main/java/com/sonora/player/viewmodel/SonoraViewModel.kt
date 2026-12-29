package com.sonora.player.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sonora.player.SonoraApplication
import com.sonora.player.data.datastore.SonoraPrefsState
import com.sonora.player.data.datastore.ThemeMode
import com.sonora.player.data.datastore.VisualizerStyle
import com.sonora.player.data.local.PlaylistEntity
import com.sonora.player.data.local.SearchHistoryEntity
import com.sonora.player.data.model.SortOrder
import com.sonora.player.data.model.Track
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.playback.SleepTimerManager
import com.sonora.player.playback.SonoraPlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SonoraViewModel(
    private val app: SonoraApplication
) : ViewModel() {

    private val repository = app.repository
    private val prefs = app.preferences

    val playerController = SonoraPlayerController(
        context = app,
        scope = viewModelScope,
        onTrackStarted = { trackId ->
            viewModelScope.launch { repository.recordPlay(trackId) }
        }
    )

    val sleepTimer = SleepTimerManager(
        scope = viewModelScope,
        onTimerFinished = { playerController.pause() }
    )

    val tracks: StateFlow<List<Track>> = repository.tracks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val isScanning: StateFlow<Boolean> = repository.isScanning

    val playlists: StateFlow<List<PlaylistEntity>> = repository.playlists.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val searchHistory: StateFlow<List<SearchHistoryEntity>> = repository.searchHistory.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val preferencesState: StateFlow<SonoraPrefsState> = prefs.state.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        SonoraPrefsState()
    )

    val playbackState: StateFlow<PlaybackUiState> = playerController.state

    private val _sortOrder = MutableStateFlow(SortOrder.TITLE)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    init {
        playerController.connect()
    }

    fun scanLibrary(force: Boolean = true) {
        viewModelScope.launch { repository.scanLibrary(force = force) }
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun toggleFavorite(trackId: Long) {
        viewModelScope.launch { repository.toggleFavorite(trackId) }
    }

    fun hideTrack(trackId: Long) {
        viewModelScope.launch { repository.hideTrack(trackId) }
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { repository.createPlaylist(name) }
    }

    fun renamePlaylist(playlist: PlaylistEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { repository.renamePlaylist(playlist, newName) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { repository.deletePlaylist(playlistId) }
    }

    fun saveSearchQuery(query: String) {
        viewModelScope.launch { repository.saveSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { repository.clearSearchHistory() }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun setAccentHex(hex: String) {
        viewModelScope.launch { prefs.setAccentHex(hex) }
    }

    fun setPlaybackSpeed(speed: Float) {
        playerController.setPlaybackSpeed(speed)
        viewModelScope.launch { prefs.setPlaybackSpeed(speed) }
    }

    fun setVisualizerEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setVisualizerEnabled(enabled) }
    }

    fun setVisualizerStyle(style: VisualizerStyle) {
        viewModelScope.launch { prefs.setVisualizerStyle(style) }
    }

    suspend fun loadLyrics(trackId: Long): String? = repository.getLyrics(trackId)

    fun saveLyrics(trackId: Long, content: String) {
        viewModelScope.launch { repository.saveLyrics(trackId, content) }
    }

    override fun onCleared() {
        sleepTimer.cancel()
        playerController.release()
        super.onCleared()
    }

    class Factory(private val app: SonoraApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SonoraViewModel(app) as T
        }
    }
}
