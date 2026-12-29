package com.sonora.player.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.sonora.player.data.model.Track

@Composable
fun TrackInfoDialog(
    track: Track,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("File Information") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoRow("Title", track.title)
                InfoRow("Artist", track.artist)
                InfoRow("Album", track.album)
                track.genre?.let { InfoRow("Genre", it) }
                InfoRow("Duration", formatDuration(track.durationMs))
                track.trackNumber?.let { InfoRow("Track #", it.toString()) }
                track.year?.let { InfoRow("Year", it.toString()) }
                track.mimeType?.let { InfoRow("Format", it) }
                if (track.sizeBytes > 0L) {
                    val mb = track.sizeBytes / (1024.0 * 1024.0)
                    InfoRow("Size", "%.2f MB".format(mb))
                }
                InfoRow("Folder", track.folderPath)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        }
    )
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
