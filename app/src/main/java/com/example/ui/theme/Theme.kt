package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Pimovil Semantic Design Tokens for Apple + Nothing OS Hybrid
@Immutable
data class PimovilThemeColors(
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val borderSubtle: Color,
    val glassPillBackground: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val interactive: Color,
    val statusGreen: Color,
    val statusRed: Color,
    val statusAmber: Color,
    val isDark: Boolean
)

val DarkPimovilColors = PimovilThemeColors(
    background = OledBlack,
    surface = MatteSurface,
    surfaceElevated = MatteSurfaceElevated,
    border = MatteBorder,
    borderSubtle = MatteBorderSubtle,
    glassPillBackground = GlassPillBackground,
    textPrimary = OledTextPrimary,
    textSecondary = OledTextSecondary,
    textMuted = OledTextMuted,
    interactive = OledInteractive,
    statusGreen = StatusGreen,
    statusRed = StatusRed,
    statusAmber = StatusAmber,
    isDark = true
)

val LightPimovilColors = PimovilThemeColors(
    background = AppleBackground,
    surface = AppleWhite,
    surfaceElevated = AppleSurfaceElevated,
    border = AppleBorder,
    borderSubtle = AppleBorderSubtle,
    glassPillBackground = AppleGlassPillBackground,
    textPrimary = AppleTextPrimary,
    textSecondary = AppleTextSecondary,
    textMuted = AppleTextMuted,
    interactive = AppleInteractive,
    statusGreen = Color(0xFF34C759),
    statusRed = Color(0xFFFF3B30),
    statusAmber = Color(0xFFFF9500),
    isDark = false
)

val LocalPimovilColors = staticCompositionLocalOf { DarkPimovilColors }

val MaterialTheme.pimovilColors: PimovilThemeColors
    @Composable
    get() = LocalPimovilColors.current

// Material 3 mappings
private val DarkM3ColorScheme = darkColorScheme(
    primary = OledTextPrimary,
    onPrimary = OledBlack,
    primaryContainer = MatteSurfaceElevated,
    onPrimaryContainer = OledTextPrimary,
    secondary = StatusGreen,
    onSecondary = OledBlack,
    tertiary = StatusAmber,
    background = OledBlack,
    onBackground = OledTextPrimary,
    surface = MatteSurface,
    onSurface = OledTextPrimary,
    surfaceVariant = MatteSurfaceElevated,
    onSurfaceVariant = OledTextSecondary,
    outline = MatteBorder,
    outlineVariant = MatteBorderSubtle
)

private val LightM3ColorScheme = lightColorScheme(
    primary = AppleTextPrimary,
    onPrimary = AppleWhite,
    primaryContainer = AppleInteractive,
    onPrimaryContainer = AppleTextPrimary,
    secondary = Color(0xFF34C759),
    onSecondary = AppleWhite,
    tertiary = Color(0xFFFF9500),
    background = AppleBackground,
    onBackground = AppleTextPrimary,
    surface = AppleWhite,
    onSurface = AppleTextPrimary,
    surfaceVariant = AppleSurfaceElevated,
    onSurfaceVariant = AppleTextSecondary,
    outline = AppleBorder,
    outlineVariant = AppleBorderSubtle
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val customColors = if (darkTheme) DarkPimovilColors else LightPimovilColors
    val m3Colors = if (darkTheme) DarkM3ColorScheme else LightM3ColorScheme

    CompositionLocalProvider(LocalPimovilColors provides customColors) {
        MaterialTheme(
            colorScheme = m3Colors,
            typography = Typography,
            content = content
        )
    }
}
