package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.model.CuidoAppearanceMode
import com.example.model.CuidoFontScale

private val CuidoLightColorScheme = lightColorScheme(
    primary = CuidoCoral,
    onPrimary = CuidoWhite,
    primaryContainer = CuidoCoralSoft,
    onPrimaryContainer = CuidoCoralDark,
    secondary = CuidoTrustGreen,
    onSecondary = CuidoWhite,
    secondaryContainer = CuidoTrustGreenSoft,
    onSecondaryContainer = CuidoTrustGreen,
    tertiary = CuidoAmber,
    onTertiary = CuidoInk,
    tertiaryContainer = CuidoAmberSoft,
    onTertiaryContainer = CuidoInk,
    background = CuidoCream,
    onBackground = CuidoInk,
    surface = CuidoWhite,
    onSurface = CuidoInk,
    surfaceTint = Color.Transparent,
    surfaceVariant = CuidoSurfaceSubtle,
    onSurfaceVariant = CuidoInkMuted,
    outline = CuidoBorder,
    outlineVariant = CuidoBorder,
    error = CuidoDanger,
    onError = CuidoWhite,
    errorContainer = CuidoDangerSoft,
    onErrorContainer = CuidoDanger
)

private val CuidoDarkColorScheme = darkColorScheme(
    primary = CuidoCoral,
    onPrimary = CuidoWhite,
    primaryContainer = Color(0xFF4B2118),
    onPrimaryContainer = Color(0xFFFFD6CD),
    secondary = CuidoTrustGreen,
    onSecondary = CuidoWhite,
    secondaryContainer = Color(0xFF0E3930),
    onSecondaryContainer = Color(0xFFB3ECE0),
    tertiary = CuidoAmber,
    onTertiary = CuidoInk,
    tertiaryContainer = Color(0xFF45320C),
    onTertiaryContainer = Color(0xFFFFE4A8),
    background = Color(0xFF121413),
    onBackground = Color(0xFFF4EFEA),
    surface = Color(0xFF1B1F1D),
    onSurface = Color(0xFFF4EFEA),
    surfaceTint = Color.Transparent,
    surfaceVariant = Color(0xFF252B28),
    onSurfaceVariant = Color(0xFFB8B0A7),
    outline = Color(0xFF333B37),
    outlineVariant = Color(0xFF333B37),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF2D0A0A),
    errorContainer = Color(0xFF4A1818),
    onErrorContainer = Color(0xFFFFDADA)
)

val CuidoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun CuidoTheme(
    appearanceMode: CuidoAppearanceMode = CuidoAppearanceMode.LIGHT,
    fontScaleMode: CuidoFontScale = CuidoFontScale.NORMAL,
    content: @Composable () -> Unit
) {
    val useDark = when (appearanceMode) {
        CuidoAppearanceMode.LIGHT -> false
        CuidoAppearanceMode.DARK -> true
        CuidoAppearanceMode.SYSTEM -> isSystemInDarkTheme()
    }
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * fontScaleMode.multiplier
    )
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = if (useDark) CuidoDarkColorScheme else CuidoLightColorScheme,
            typography = CuidoTypography,
            shapes = CuidoShapes,
            content = content
        )
    }
}
