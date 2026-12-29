package com.sonora.player

import com.sonora.player.lyrics.LrcParser
import org.junit.Assert.assertEquals
import org.junit.Test

class LrcParserTest {
    @Test
    fun parseSynchronizedLyrics_ordersAndComputesTimestamps() {
        val raw = """
            [00:12.50]First line
            [01:02.100]Third line
            [00:25.00]Second line
        """.trimIndent()

        val parsed = LrcParser.parse(raw)
        assertEquals(3, parsed.size)
        assertEquals(12_500L, parsed[0].timestampMs)
        assertEquals("First line", parsed[0].text)
        assertEquals(25_000L, parsed[1].timestampMs)
        assertEquals(62_100L, parsed[2].timestampMs)
    }

    @Test
    fun activeLineIndex_returnsLatestMatchingLine() {
        val lines = LrcParser.parse("[00:10.00]A\n[00:20.00]B\n[00:30.00]C")
        assertEquals(-1, LrcParser.activeLineIndex(lines, 5_000L))
        assertEquals(0, LrcParser.activeLineIndex(lines, 10_000L))
        assertEquals(1, LrcParser.activeLineIndex(lines, 24_999L))
        assertEquals(2, LrcParser.activeLineIndex(lines, 40_000L))
    }
}
