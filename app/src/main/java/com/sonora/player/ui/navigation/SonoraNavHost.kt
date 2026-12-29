package com.sonora.player.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sonora.player.ui.components.MiniPlayer
import com.sonora.player.ui.screens.HomeScreen
import com.sonora.player.ui.screens.LibraryScreen
import com.sonora.player.ui.screens.NowPlayingScreen
import com.sonora.player.ui.screens.PlaylistsScreen
import com.sonora.player.ui.screens.SearchScreen
import com.sonora.player.ui.screens.SettingsScreen
import com.sonora.player.viewmodel.SonoraViewModel

@Composable
fun SonoraAppRoot(
    viewModel: SonoraViewModel,
    onRequestPermission: () -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: SonoraDestination.HOME.route
    val playbackState by viewModel.playbackState.collectAsState()
    var showNowPlaying by remember { mutableStateOf(false) }

    if (showNowPlaying && playbackState.currentTrack != null) {
        NowPlayingScreen(
            viewModel = viewModel,
            onBack = { showNowPlaying = false }
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column {
                if (playbackState.currentTrack != null) {
                    MiniPlayer(
                        state = playbackState,
                        onExpand = { showNowPlaying = true },
                        onPlayPause = { viewModel.playerController.togglePlayPause() },
                        onNext = { viewModel.playerController.skipNext() }
                    )
                }
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    SonoraDestination.entries.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(dest.route) {
                                        popUpTo(SonoraDestination.HOME.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                            label = { Text(dest.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SonoraDestination.HOME.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(SonoraDestination.HOME.route) {
                HomeScreen(viewModel = viewModel, onRequestPermission = onRequestPermission)
            }
            composable(SonoraDestination.LIBRARY.route) {
                LibraryScreen(viewModel = viewModel, onRequestPermission = onRequestPermission)
            }
            composable(SonoraDestination.SEARCH.route) {
                SearchScreen(viewModel = viewModel)
            }
            composable(SonoraDestination.PLAYLISTS.route) {
                PlaylistsScreen(viewModel = viewModel)
            }
            composable(SonoraDestination.SETTINGS.route) {
                SettingsScreen(viewModel = viewModel)
            }
        }
    }
}
