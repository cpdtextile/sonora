package com.sonora.player.data.repository

import com.sonora.player.data.local.PlaylistEntity
import com.sonora.player.data.local.PlaylistTrackCrossRef
import com.sonora.player.data.local.SearchHistoryEntity
import com.sonora.player.data.local.SonoraDatabase
import com.sonora.player.data.local.TrackLyricsEntity
import com.sonora.player.data.local.TrackStatsEntity
import com.sonora.player.data.mediastore.LocalMusicScanner
import com.sonora.player.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine

class MusicRepository(
    private val database: SonoraDatabase,
    private val scanner: LocalMusicScanner
) {
    private val rawTracks = MutableStateFlow<List<Track>>(emptyList())
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    val tracks: Flow<List<Track>> = combine(
        rawTracks,
        database.trackStatsDao().observeAll()
    ) { list, stats ->
        val statsMap = stats.associateBy { it.trackId }
        list.map { track ->
            val st = statsMap[track.id]
            if (st != null) {
                track.copy(
                    playCount = st.playCount,
                    lastPlayedMs = st.lastPlayedMs,
                    isFavorite = st.isFavorite,
                    isHidden = st.isHidden
                )
            } else track
        }.filterNot { it.isHidden }
    }

    val playlists: Flow<List<PlaylistEntity>> = database.playlistDao().observeAllPlaylists()
    val searchHistory: Flow<List<SearchHistoryEntity>> = database.searchHistoryDao().observeHistory()

    suspend fun scanLibrary(force: Boolean = false) {
        if (!force && rawTracks.value.isNotEmpty()) return
        _isScanning.value = true
        try {
            rawTracks.value = scanner.scanMediaStore()
        } finally {
            _isScanning.value = false
        }
    }

    suspend fun toggleFavorite(trackId: Long) {
        val current = database.trackStatsDao().getById(trackId) ?: TrackStatsEntity(trackId)
        database.trackStatsDao().upsert(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun recordPlay(trackId: Long) {
        val current = database.trackStatsDao().getById(trackId) ?: TrackStatsEntity(trackId)
        database.trackStatsDao().upsert(
            current.copy(
                playCount = current.playCount + 1,
                lastPlayedMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun hideTrack(trackId: Long) {
        val current = database.trackStatsDao().getById(trackId) ?: TrackStatsEntity(trackId)
        database.trackStatsDao().upsert(current.copy(isHidden = true))
    }

    suspend fun createPlaylist(name: String): Long {
        return database.playlistDao().insertPlaylist(PlaylistEntity(name = name.trim()))
    }

    suspend fun renamePlaylist(playlist: PlaylistEntity, newName: String) {
        database.playlistDao().updatePlaylist(playlist.copy(name = newName.trim()))
    }

    suspend fun deletePlaylist(playlistId: Long) {
        database.playlistDao().clearPlaylistTracks(playlistId)
        database.playlistDao().deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long, position: Int = 0) {
        database.playlistDao().addTrackToPlaylist(
            PlaylistTrackCrossRef(playlistId = playlistId, trackId = trackId, position = position)
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        database.playlistDao().removeTrackFromPlaylist(playlistId, trackId)
    }

    fun observePlaylistTracks(playlistId: Long): Flow<List<PlaylistTrackCrossRef>> =
        database.playlistDao().observePlaylistTracks(playlistId)

    suspend fun saveSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            database.searchHistoryDao().insert(SearchHistoryEntity(query = trimmed))
        }
    }

    suspend fun clearSearchHistory() {
        database.searchHistoryDao().clearAll()
    }

    suspend fun getLyrics(trackId: Long): String? =
        database.lyricsDao().getLyrics(trackId)?.content

    suspend fun saveLyrics(trackId: Long, content: String, sourceUri: String? = null) {
        database.lyricsDao().upsert(
            TrackLyricsEntity(trackId = trackId, content = content, sourceUri = sourceUri)
        )
    }
}
