package com.sonora.player.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sonora.player.data.model.LibraryTab
import com.sonora.player.ui.components.EmptyLibraryState
import com.sonora.player.ui.components.TrackRow
import com.sonora.player.viewmodel.SonoraViewModel

@Composable
fun LibraryScreen(
    viewModel: SonoraViewModel,
    onRequestPermission: () -> Unit
) {
    val tracks by viewModel.tracks.collectAsState()
    val playback by viewModel.playbackState.collectAsState()
    var selectedTab by remember { mutableStateOf(LibraryTab.SONGS) }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Library",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
        )

        ScrollableTabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 16.dp
        ) {
            LibraryTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    text = { Text(tab.label, style = MaterialTheme.typography.titleSmall) }
                )
            }
        }

        if (tracks.isEmpty()) {
            EmptyLibraryState(onScanClick = onRequestPermission)
        } else {
            val grouped = when (selectedTab) {
                LibraryTab.SONGS -> listOf("All Songs" to tracks)
                LibraryTab.ALBUMS -> tracks.groupBy { it.album }.toSortedMap().map { it.key to it.value }
                LibraryTab.ARTISTS -> tracks.groupBy { it.artist }.toSortedMap().map { it.key to it.value }
                LibraryTab.GENRES -> tracks.groupBy { it.genre ?: "Unspecified" }.toSortedMap().map { it.key to it.value }
                LibraryTab.FOLDERS -> tracks.groupBy { it.folderPath }.toSortedMap().map { it.key to it.value }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                grouped.forEach { (header, groupTracks) ->
                    if (selectedTab != LibraryTab.SONGS) {
                        item(key = "hdr_$header") {
                            Text(
                                text = "$header (${groupTracks.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                    itemsIndexed(groupTracks, key = { idx, t -> "${header}_${t.id}_$idx" }) { idx, track ->
                        TrackRow(
                            track = track,
                            isCurrent = playback.currentTrack?.id == track.id,
                            onClick = { viewModel.playerController.playQueue(groupTracks, idx) },
                            onFavoriteClick = { viewModel.toggleFavorite(track.id) }
                        )
                    }
                }
            }
        }
    }
}
