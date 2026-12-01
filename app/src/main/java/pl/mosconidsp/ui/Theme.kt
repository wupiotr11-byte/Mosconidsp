package pl.mosconidsp.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF5252),
    onPrimary = Color(0xFF1A0000),
    secondary = Color(0xFFFFB74D),
    tertiary = Color(0xFF4DD0E1),
    background = Color(0xFF101114),
    onBackground = Color(0xFFE6E6E6),
    surface = Color(0xFF181A1F),
    onSurface = Color(0xFFE6E6E6),
    surfaceVariant = Color(0xFF2A2D35),
    onSurfaceVariant = Color(0xFFC4C6CC),
    outlineVariant = Color(0xFF3A3D46),
)

@Composable
fun MosconiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
