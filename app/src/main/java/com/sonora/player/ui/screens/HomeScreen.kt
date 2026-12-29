package com.sonora.player.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sonora.player.ui.components.EmptyLibraryState
import com.sonora.player.ui.components.TrackRow
import com.sonora.player.viewmodel.SonoraViewModel

@Composable
fun HomeScreen(
    viewModel: SonoraViewModel,
    onRequestPermission: () -> Unit
) {
    val tracks by viewModel.tracks.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val playback by viewModel.playbackState.collectAsState()

    val recentlyPlayed = tracks.filter { it.lastPlayedMs > 0L }.sortedByDescending { it.lastPlayedMs }.take(6)
    val recentlyAdded = tracks.sortedByDescending { it.dateAddedSec }.take(6)
    val favorites = tracks.filter { it.isFavorite }.take(6)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SONORA",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${tracks.size} local tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(onClick = { viewModel.scanLibrary(force = true) }) {
                    Text("Rescan")
                }
            }
            if (isScanning) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        if (tracks.isEmpty()) {
            item {
                EmptyLibraryState(onScanClick = onRequestPermission)
            }
        } else {
            if (recentlyPlayed.isNotEmpty()) {
                item { SectionHeader("Recently Played") }
                itemsIndexed(recentlyPlayed) { idx, track ->
                    TrackRow(
                        track = track,
                        isCurrent = playback.currentTrack?.id == track.id,
                        onClick = { viewModel.playerController.playQueue(recentlyPlayed, idx) },
                        onFavoriteClick = { viewModel.toggleFavorite(track.id) }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            if (favorites.isNotEmpty()) {
                item { SectionHeader("Favorite Tracks") }
                itemsIndexed(favorites) { idx, track ->
                    TrackRow(
                        track = track,
                        isCurrent = playback.currentTrack?.id == track.id,
                        onClick = { viewModel.playerController.playQueue(favorites, idx) },
                        onFavoriteClick = { viewModel.toggleFavorite(track.id) }
                    )
                }
                item { Spacer(Modifier.height(12.dp)) }
            }

            item { SectionHeader("Recently Added") }
            itemsIndexed(recentlyAdded) { idx, track ->
                TrackRow(
                    track = track,
                    isCurrent = playback.currentTrack?.id == track.id,
                    onClick = { viewModel.playerController.playQueue(recentlyAdded, idx) },
                    onFavoriteClick = { viewModel.toggleFavorite(track.id) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
    )
}
