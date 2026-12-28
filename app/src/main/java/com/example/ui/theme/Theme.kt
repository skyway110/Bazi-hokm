package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val HokmColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = LapisDeep,
    primaryContainer = GoldMuted,
    onPrimaryContainer = IvoryPaper,
    secondary = TurquoiseAccent,
    onSecondary = LapisDeep,
    secondaryContainer = LapisElevated,
    onSecondaryContainer = TurquoiseSoft,
    tertiary = RubyCrimson,
    onTertiary = IvoryPaper,
    background = LapisDeep,
    onBackground = IvoryPaper,
    surface = LapisSurface,
    onSurface = IvoryPaper,
    surfaceVariant = LapisElevated,
    onSurfaceVariant = ParchmentMuted,
    outline = GoldPrimary.copy(alpha = 0.35f),
    error = RubyCrimson,
    onError = IvoryPaper
)

private val HokmShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun HokmHonehTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = HokmColorScheme,
            typography = HokmTypography,
            shapes = HokmShapes,
            content = content
        )
    }
}
