package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SciencePrimaryEmerald,
    secondary = ScienceSecondaryTeal,
    tertiary = ScienceAlertOrangeKey,
    background = ScienceSlateBg,
    surface = ScienceSlateSurface,
    surfaceVariant = ScienceSlateSurfaceVariant,
    onPrimary = ScienceTextLight,
    onSecondary = ScienceTextLight,
    onTertiary = ScienceTextLight,
    onBackground = ScienceTextLight,
    onSurface = ScienceTextLight,
    onSurfaceVariant = ScienceTextMuted
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = ScienceAlertOrangeKey,
    background = LightBg,
    surface = LightSurface,
    surfaceVariant = LightBg,
    onPrimary = LightSurface,
    onSecondary = LightSurface,
    onTertiary = LightSurface,
    onBackground = LightText,
    onSurface = LightText,
    onSurfaceVariant = LightTextMuted
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
