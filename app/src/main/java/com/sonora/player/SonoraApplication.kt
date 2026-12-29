package com.sonora.player

import android.app.Application
import com.sonora.player.data.datastore.SonoraPreferences
import com.sonora.player.data.local.SonoraDatabase
import com.sonora.player.data.mediastore.LocalMusicScanner
import com.sonora.player.data.repository.MusicRepository

class SonoraApplication : Application() {
    val database: SonoraDatabase by lazy { SonoraDatabase.getInstance(this) }
    val preferences: SonoraPreferences by lazy { SonoraPreferences(this) }
    val scanner: LocalMusicScanner by lazy { LocalMusicScanner(this) }
    val repository: MusicRepository by lazy {
        MusicRepository(database = database, scanner = scanner)
    }
}
