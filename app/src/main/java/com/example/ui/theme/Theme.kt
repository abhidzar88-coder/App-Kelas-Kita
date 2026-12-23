package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val KelasKitaColorScheme = darkColorScheme(
    primary = Cyan500,
    onPrimary = Slate950,
    primaryContainer = Cyan950,
    onPrimaryContainer = Cyan400,
    secondary = Indigo500,
    onSecondary = Slate100,
    secondaryContainer = Indigo950,
    onSecondaryContainer = Indigo400,
    tertiary = Emerald500,
    onTertiary = Slate950,
    background = Slate950,
    onBackground = Slate100,
    surface = Slate900,
    onSurface = Slate100,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    outline = Slate700,
    outlineVariant = Slate800,
    error = Rose500,
    onError = Slate100
)

private val KelasKitaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KelasKitaTheme(
    content: @Composable () -> Unit
) {
    // Always enforce the intentional futuristic dark slate-950 aesthetic
    MaterialTheme(
        colorScheme = KelasKitaColorScheme,
        typography = AppTypography,
        shapes = KelasKitaShapes,
        content = content
    )
}
