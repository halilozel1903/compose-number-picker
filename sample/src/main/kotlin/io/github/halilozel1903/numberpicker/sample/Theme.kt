package io.github.halilozel1903.numberpicker.sample

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF5B4BC4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE5DEFF),
    onPrimaryContainer = Color(0xFF1A0B66),
    secondaryContainer = Color(0xFFE6E0F5),
    onSecondaryContainer = Color(0xFF1E1A2E),
    background = Color(0xFFF7F5FC),
    onBackground = Color(0xFF1C1B22),
    surface = Color(0xFFF7F5FC),
    onSurface = Color(0xFF1C1B22),
    onSurfaceVariant = Color(0xFF6A6678),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF0EDF8),
    surfaceContainerHighest = Color(0xFFE8E4F4),
    outlineVariant = Color(0xFFDCD8E6),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC8BFFF),
    onPrimary = Color(0xFF2B1A8F),
    primaryContainer = Color(0xFF4232A8),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondaryContainer = Color(0xFF332E45),
    onSecondaryContainer = Color(0xFFE6E0F5),
    background = Color(0xFF131218),
    onBackground = Color(0xFFE6E1EC),
    surface = Color(0xFF131218),
    onSurface = Color(0xFFE6E1EC),
    onSurfaceVariant = Color(0xFFB2ADC0),
    surfaceContainerLow = Color(0xFF1C1A23),
    surfaceContainer = Color(0xFF211F29),
    surfaceContainerHighest = Color(0xFF34313F),
    outlineVariant = Color(0xFF3D3A48),
)

@Composable
fun SampleTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
