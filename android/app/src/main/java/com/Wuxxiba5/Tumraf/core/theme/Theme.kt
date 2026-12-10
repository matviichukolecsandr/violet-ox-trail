package com.Wuxxiba5.Tumraf.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TrailColorScheme = darkColorScheme(
    primary = VioletPrimary,
    onPrimary = InkDeep,
    primaryContainer = SurfaceThree,
    onPrimaryContainer = TextPrimary,
    secondary = VioletLight,
    onSecondary = InkDeep,
    secondaryContainer = SurfaceTwo,
    onSecondaryContainer = TextSecondary,
    tertiary = FortuneGold,
    onTertiary = InkDeep,
    background = InkDeep,
    onBackground = TextPrimary,
    surface = SurfaceOne,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceTwo,
    onSurfaceVariant = TextSecondary,
    error = DangerHeld,
    onError = InkDeep,
    outline = Hairline,
    outlineVariant = Hairline
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrailColorScheme,
        typography = AppTypography,
        content = content
    )
}
