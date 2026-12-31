package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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
    error = Color(0xFFFF8A9A),
    onError = Color.Black,
    errorContainer = Color(0xFF4A1523),
    onErrorContainer = Color(0xFFFFD9DE),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondaryContainer = Color(0xFF453410),
    onSecondaryContainer = Color(0xFFFDE9B8),
    outline = DarkBorder
)

// Pristine, Modern White Theme
private val WhiteColorScheme = lightColorScheme(
    primary = HornEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6F4EA),
    onPrimaryContainer = HornEmeraldDark,
    secondary = Color(0xFFB45309), // Dark enough to read as text on white.
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = HornGoldDark,
    tertiary = HornTeal,
    background = WhiteBackground,
    surface = WhiteSurface,
    surfaceVariant = WhiteSurfaceSubtle,
    onBackground = TextDark,
    onSurface = TextDark,
    onSurfaceVariant = Color(0xFF526071),
    error = Color(0xFFC01840),
    errorContainer = WrongBg,
    onErrorContainer = Color(0xFF7D0F2B),
    outline = WhiteBorder
)

/** One thread colour per unit, all dark enough for white text. */
val UnitColors = listOf(
    Color(0xFF00795A), Color(0xFF3B4CA8), Color(0xFFB4235A), Color(0xFFA85508), Color(0xFF0B7285)
)

@Composable
fun HornLearnTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else WhiteColorScheme,
        typography = Typography,
        content = content
    )
}
