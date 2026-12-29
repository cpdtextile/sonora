package com.sonora.player

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.sonora.player.data.datastore.ThemeMode
import com.sonora.player.ui.navigation.SonoraAppRoot
import com.sonora.player.ui.theme.SonoraTheme
import com.sonora.player.viewmodel.SonoraViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SonoraViewModel by viewModels {
        SonoraViewModel.Factory(application as SonoraApplication)
    }

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val audioGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            grants[Manifest.permission.READ_MEDIA_AUDIO] == true
        } else {
            grants[Manifest.permission.READ_EXTERNAL_STORAGE] == true
        }
        if (audioGranted) {
            viewModel.scanLibrary(force = false)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        checkAndRequestAudioPermission()

        setContent {
            val prefs by viewModel.preferencesState.collectAsState()
            val darkTheme = when (prefs.themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            SonoraTheme(
                darkTheme = darkTheme,
                accentHex = prefs.accentHex
            ) {
                SonoraAppRoot(
                    viewModel = viewModel,
                    onRequestPermission = ::checkAndRequestAudioPermission
                )
            }
        }
    }

    private fun checkAndRequestAudioPermission() {
        val needed = mutableListOf<String>()
        val audioPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        if (ContextCompat.checkSelfPermission(this, audioPerm) != PackageManager.PERMISSION_GRANTED) {
            needed.add(audioPerm)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (needed.isEmpty()) {
            viewModel.scanLibrary(force = false)
        } else {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
