package com.ceilingcraft.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.ceilingcraft.app.data.preferences.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary = CoveAmber,
    onPrimary = WarmSurface,
    primaryContainer = CoveAmberContainerLight,
    onPrimaryContainer = CoveAmberDark,
    secondary = InkOnLight,
    onSecondary = WarmWhite,
    secondaryContainer = WarmSurfaceVariant,
    onSecondaryContainer = InkOnLight,
    tertiary = CoveAmberDark,
    onTertiary = WarmSurface,
    background = WarmWhite,
    onBackground = InkOnLight,
    surface = WarmSurface,
    onSurface = InkOnLight,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMutedOnLight,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = ErrorRedLight,
    onError = WarmSurface
)

private val DarkColorScheme = darkColorScheme(
    primary = CoveAmberLight,
    onPrimary = Charcoal,
    primaryContainer = CoveAmberContainerDark,
    onPrimaryContainer = CoveAmberLight,
    secondary = InkOnDark,
    onSecondary = Charcoal,
    secondaryContainer = CharcoalSurfaceElevated,
    onSecondaryContainer = InkOnDark,
    tertiary = CoveAmber,
    onTertiary = Charcoal,
    background = Charcoal,
    onBackground = InkOnDark,
    surface = CharcoalSurface,
    onSurface = InkOnDark,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = InkMutedOnDark,
    outline = CharcoalOutline,
    outlineVariant = CharcoalOutlineVariant,
    error = ErrorRedDark,
    onError = Charcoal
)

@Composable
fun CeilingCraftTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (useDarkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalSpacing provides Spacing()
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CeilingCraftTypography,
            shapes = CeilingCraftShapes,
            content = content
        )
    }
}
