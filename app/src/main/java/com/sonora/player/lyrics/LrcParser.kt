package com.sonora.player.lyrics

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

object LrcParser {
    private val TIMESTAMP_REGEX = Regex("\\[(\\d{2}):(\\d{2})(?:[.:](\\d{2,3}))?\\](.*)")

    fun parse(raw: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        raw.lineSequence().forEach { line ->
            val match = TIMESTAMP_REGEX.matchEntire(line.trim())
            if (match != null) {
                val min = match.groupValues[1].toLongOrNull() ?: 0L
                val sec = match.groupValues[2].toLongOrNull() ?: 0L
                val fracRaw = match.groupValues[3]
                val fracMs = when (fracRaw.length) {
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val text = match.groupValues[4].trim()
                lines.add(LyricLine(min * 60_000L + sec * 1_000L + fracMs, text))
            } else if (line.isNotBlank() && !line.trim().startsWith("[")) {
                lines.add(LyricLine(-1L, line.trim()))
            }
        }
        return lines.sortedWith(compareBy { if (it.timestampMs < 0) Long.MAX_VALUE else it.timestampMs })
    }

    fun activeLineIndex(lines: List<LyricLine>, positionMs: Long): Int {
        val synced = lines.filter { it.timestampMs >= 0 }
        if (synced.isEmpty()) return -1
        return synced.indexOfLast { it.timestampMs <= positionMs }
    }
}
