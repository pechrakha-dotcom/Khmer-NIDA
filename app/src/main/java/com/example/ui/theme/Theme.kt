package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.ime.KeyboardThemeMode

private val LightColors = lightColorScheme(
    primary = AngkorNavy,
    onPrimary = Color.White,
    primaryContainer = AngkorNavyContainer,
    onPrimaryContainer = AngkorOnNavyContainer,
    secondary = TempleGold,
    onSecondary = Color(0xFF1F1400),
    secondaryContainer = TempleGoldContainer,
    onSecondaryContainer = TempleOnGoldContainer,
    tertiary = JadeEmerald,
    onTertiary = Color.White,
    tertiaryContainer = JadeContainerLight,
    onTertiaryContainer = Color(0xFF063222),
    background = SandstoneBackground,
    onBackground = SandstoneOnSurface,
    surface = SandstoneSurface,
    onSurface = SandstoneOnSurface,
    surfaceVariant = SandstoneSurfaceVariant,
    onSurfaceVariant = SandstoneOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F4EE),
    surfaceContainer = Color(0xFFF2EEE6),
    surfaceContainerHigh = Color(0xFFEBE5DA),
    outline = SandstoneOutline,
    outlineVariant = Color(0xFFE4DDD0),
    error = CoralAlert,
    onError = Color.White,
    errorContainer = CoralContainerLight,
    onErrorContainer = Color(0xFF47120B)
)

private val DarkColors = darkColorScheme(
    primary = TempleGoldBright,
    onPrimary = Color(0xFF1E1400),
    primaryContainer = Color(0xFF3E2D0D),
    onPrimaryContainer = TempleGoldContainer,
    secondary = Color(0xFF8DB4F7),
    onSecondary = Color(0xFF071E3E),
    secondaryContainer = AngkorNavy,
    onSecondaryContainer = AngkorNavyContainer,
    tertiary = JadeEmeraldLight,
    onTertiary = Color(0xFF00281B),
    tertiaryContainer = JadeContainerDark,
    onTertiaryContainer = JadeContainerLight,
    background = ObsidianBackground,
    onBackground = ObsidianOnSurface,
    surface = ObsidianSurface,
    onSurface = ObsidianOnSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = ObsidianOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF080D16),
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceHigh,
    surfaceContainerHigh = Color(0xFF21314C),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF24344E),
    error = CoralAlertLight,
    onError = Color(0xFF46110A),
    errorContainer = CoralContainerDark,
    onErrorContainer = CoralContainerLight
)

@Composable
fun KhmerNidaTheme(
    themeMode: KeyboardThemeMode = KeyboardThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        KeyboardThemeMode.DARK -> true
        KeyboardThemeMode.LIGHT -> false
        KeyboardThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
