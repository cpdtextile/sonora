package com.sonora.player.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun SonoraTheme(
    darkTheme: Boolean = true,
    accentHex: String = "#D9822B",
    content: @Composable () -> Unit
) {
    val accent = runCatching { Color(AndroidColor.parseColor(accentHex)) }.getOrDefault(AmberAccent)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = CharcoalBackground,
            background = CharcoalBackground,
            onBackground = WarmWhitePrimary,
            surface = CharcoalSurface,
            onSurface = WarmWhitePrimary,
            surfaceVariant = CharcoalSurfaceHigh,
            onSurfaceVariant = MutedSlateSecondary,
            outline = CharcoalHairline,
            outlineVariant = CharcoalHairline
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = PaperSurface,
            background = PaperBackground,
            onBackground = InkPrimary,
            surface = PaperSurface,
            onSurface = InkPrimary,
            surfaceVariant = PaperSurfaceHigh,
            onSurfaceVariant = InkSecondary,
            outline = PaperHairline,
            outlineVariant = PaperHairline
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SonoraTypography,
        content = content
    )
}
