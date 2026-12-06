package com.pivo.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Pivo Brand Colors
val VoidBlack       = Color(0xFF07060C)
val CosmicSurface   = Color(0xFF110F1D)
val CosmicCard      = Color(0xFF1A162C)
val PivoViolet      = Color(0xFF8B3DFF)
val PivoMagenta     = Color(0xFFE02478)
val ElectricBlue    = Color(0xFF29D3FF)
val GoldCoin        = Color(0xFFFFD166)
val TextPrimary     = Color(0xFFF2F0FF)
val TextSecondary   = Color(0xFF8F8AA6)
val DividerSoft     = Color(0xFF1E1B2E)

// Gradients
val PivoGradient = Brush.linearGradient(listOf(PivoViolet, PivoMagenta))
val StoryGradient = Brush.linearGradient(listOf(PivoViolet, PivoMagenta, ElectricBlue))

private val PivoColorScheme = darkColorScheme(
    primary = PivoViolet,
    secondary = PivoMagenta,
    tertiary = ElectricBlue,
    background = VoidBlack,
    surface = CosmicSurface,
    surfaceVariant = CosmicCard,
    onPrimary = TextPrimary,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = DividerSoft
)

@Composable
fun PivoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PivoColorScheme,
        content = content
    )
}
