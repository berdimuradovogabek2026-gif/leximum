package uz.leximum.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Navy = Color(0xFF0B2A5B)

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6FA),
    onPrimaryContainer = Navy,
    secondary = Color(0xFF5B6675),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9EDF4),
    onSecondaryContainer = Color(0xFF1B2433),
    background = Color(0xFFF7F8FB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE9EDF4),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFB8C0CC),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF1F4F9),
    surfaceContainerHigh = Color(0xFFE9EDF4),
    surfaceContainerHighest = Color(0xFFE2E7F0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FB0FF),
    onPrimary = Color(0xFF0A1B3D),
    primaryContainer = Color(0xFF1E3A6E),
    onPrimaryContainer = Color(0xFFDCE6FA),
    secondary = Color(0xFF9AA5B5),
    onSecondary = Color(0xFF111827),
    secondaryContainer = Color(0xFF1C2740),
    onSecondaryContainer = Color(0xFFE6EAF2),
    background = Color(0xFF0B1220),
    onBackground = Color(0xFFE6EAF2),
    surface = Color(0xFF121A2B),
    onSurface = Color(0xFFE6EAF2),
    surfaceVariant = Color(0xFF1C2740),
    onSurfaceVariant = Color(0xFFA9B4C6),
    outline = Color(0xFF3A4660),
    surfaceContainerLow = Color(0xFF121A2B),
    surfaceContainer = Color(0xFF162036),
    surfaceContainerHigh = Color(0xFF1C2740),
    surfaceContainerHighest = Color(0xFF22304D)
)

@Composable
fun LeximumTheme(darkTheme: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
