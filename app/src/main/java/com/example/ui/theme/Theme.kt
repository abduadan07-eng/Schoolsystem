package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IftinLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = BlueSurface,
    onPrimaryContainer = NavyDark,
    secondary = BlueSecondary,
    onSecondary = Color.White,
    secondaryContainer = BlueSurface,
    onSecondaryContainer = NavyPrimary,
    tertiary = GreenAccent,
    onTertiary = Color.White,
    tertiaryContainer = GreenBackground,
    onTertiaryContainer = Color(0xFF064E3B),
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BorderSoft,
    error = RedDanger,
    onError = Color.White,
    errorContainer = RedBackground,
    onErrorContainer = Color(0xFF7F1D1D)
)

val IftinShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IftinSchoolTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IftinLightColorScheme,
        typography = Typography,
        shapes = IftinShapes,
        content = content
    )
}
