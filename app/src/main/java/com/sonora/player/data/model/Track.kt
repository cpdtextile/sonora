package com.sonora.player.data.model

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String?,
    val genre: String?,
    val durationMs: Long,
    val trackNumber: Int?,
    val year: Int?,
    val sizeBytes: Long,
    val mimeType: String?,
    val bitrate: Int?,
    val sampleRate: Int?,
    val uriString: String,
    val albumArtUri: String?,
    val folderPath: String,
    val dateAddedSec: Long,
    val playCount: Int = 0,
    val lastPlayedMs: Long = 0L,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false
)

enum class RepeatMode { OFF, ONE, ALL }

enum class LibraryTab(val label: String) {
    SONGS("Songs"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    GENRES("Genres"),
    FOLDERS("Folders")
}

enum class SortOrder(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    RECENTLY_ADDED("Recently Added"),
    DURATION("Duration")
}
