package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = HornEmeraldLight,
    onPrimary = Color.Black,
    primaryContainer = HornEmeraldDark,
    secondary = HornGoldLight,
    onSecondary = Color.Black,
    tertiary = HornTeal,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceSubtle,
    onBackground = DarkText,
    onSurface = DarkText,
    onSurfaceVariant = DarkTextMuted,
    outline = DarkBorder
)

// Pristine, Modern White Theme
private val WhiteColorScheme = lightColorScheme(
    primary = HornEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6F4EA),
    onPrimaryContainer = HornEmeraldDark,
    secondary = HornGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = HornGoldDark,
    tertiary = HornTeal,
    background = WhiteBackground,
    surface = WhiteSurface,
    surfaceVariant = WhiteSurfaceSubtle,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = TextMuted,
    outline = WhiteBorder
)

@Composable
fun HornLearnTheme(
    darkTheme: Boolean = false, // Default to stunning crisp White Theme
    dynamicColor: Boolean = false, // Preserve bespoke Horn of Africa design
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> WhiteColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
