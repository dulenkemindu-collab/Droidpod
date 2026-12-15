package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DroidPodDarkColorScheme = darkColorScheme(
    primary = CyanElectric,
    onPrimary = Color(0xFF002026),
    primaryContainer = Color(0xFF003844),
    onPrimaryContainer = CyanSoft,
    secondary = EmeraldMint,
    onSecondary = Color(0xFF002116),
    secondaryContainer = Color(0xFF0C3B2E),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = VioletAccent,
    onTertiary = Color(0xFF14123D),
    background = ObsidianBg,
    onBackground = SlateTextPrimary,
    surface = SlateSurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = SlateSurfaceHigh,
    onSurfaceVariant = SlateTextSecondary,
    outline = SlateOutline,
    error = CoralAlert,
    onError = Color(0xFF33060E)
)

private val DroidPodLightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0C4A6E),
    secondary = Color(0xFF059669),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFF4F46E5),
    onTertiary = Color.White,
    background = CloudBg,
    onBackground = CloudTextPrimary,
    surface = CloudSurface,
    onSurface = CloudTextPrimary,
    surfaceVariant = CloudSurfaceHigh,
    onSurfaceVariant = CloudTextSecondary,
    outline = CloudOutline,
    error = Color(0xFFE11D48),
    onError = Color.White
)

val DroidPodShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DroidPodTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DroidPodDarkColorScheme else DroidPodLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = DroidPodTypography,
        shapes = DroidPodShapes,
        content = content
    )
}
