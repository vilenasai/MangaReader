
package com.example.mangareader.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MangaDarkColorScheme = darkColorScheme(
    primary = PurpleAccent,
    onPrimary = TextPrimary,

    secondary = PurpleLight,
    onSecondary = BackgroundDark,

    background = BackgroundDark,
    onBackground = TextPrimary,

    surface = CardDark,
    onSurface = TextPrimary,

    surfaceVariant = CardDark,
    onSurfaceVariant = TextSecondary,

    error = ErrorRed,
    onError = TextPrimary
)

@Composable
fun MangaReaderTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MangaDarkColorScheme,
        typography = Typography,
        content = content
    )
}
