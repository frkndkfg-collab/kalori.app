package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AppThemeMode

@Immutable
data class FKaloriPalette(
    val mode: AppThemeMode,
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val border: Color,
    val ink: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val accentStrong: Color,
    val accentContainer: Color,
    val glassCardBg: Color,
    val glassCardBorder: Color,
    val warningBg: Color,
    val warningBorder: Color,
    val warningText: Color,
    val isDark: Boolean
)

val LightFKaloriPalette = FKaloriPalette(
    mode = AppThemeMode.WHITE,
    background = FBackground,
    surface = FSurfaceWhite,
    surfaceCard = FSurfaceCard,
    border = FCardBorder,
    ink = FInkDark,
    textSecondary = FGrayText,
    textMuted = FGrayMuted,
    accent = ForestEmerald,
    accentStrong = ForestEmeraldDark,
    accentContainer = SageSurface,
    glassCardBg = Color(0xF0FFFFFF),
    glassCardBorder = Color(0xFFD5E0D7),
    warningBg = FWarningBg,
    warningBorder = FWarningBorder,
    warningText = FWarningText,
    isDark = false
)

val DarkFKaloriPalette = FKaloriPalette(
    mode = AppThemeMode.BLACK,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceCard = DarkSurfaceCard,
    border = DarkBorder,
    ink = DarkInk,
    textSecondary = DarkMuted,
    textMuted = Color(0xFF7D8F84),
    accent = DarkEmerald,
    accentStrong = Color(0xFF69BE98),
    accentContainer = Color(0xFF1D3329),
    glassCardBg = Color(0xEB171D1A),
    glassCardBorder = Color(0xFF334239),
    warningBg = Color(0xFF202623),
    warningBorder = Color(0xFF6D7F75),
    warningText = DarkInk,
    isDark = true
)

val LocalFKaloriPalette = staticCompositionLocalOf { LightFKaloriPalette }

private val FKaloriLightColorScheme = lightColorScheme(
    primary = ForestEmerald,
    onPrimary = FSurfaceWhite,
    primaryContainer = MintSurface,
    onPrimaryContainer = ForestEmeraldDark,
    secondary = EmeraldMint,
    onSecondary = FSurfaceWhite,
    secondaryContainer = SageSurface,
    onSecondaryContainer = ForestEmeraldDark,
    tertiary = ChampagneGold,
    onTertiary = FSurfaceWhite,
    tertiaryContainer = ChampagneLight,
    onTertiaryContainer = ForestEmeraldDark,
    background = FBackground,
    onBackground = FInkDark,
    surface = FSurfaceWhite,
    onSurface = FInkDark,
    surfaceVariant = FSurfaceCard,
    onSurfaceVariant = FGrayText,
    outline = FCardBorder,
    outlineVariant = FGrayDivider,
    error = FWarningBorder,
    onError = FSurfaceWhite,
    errorContainer = FWarningBg,
    onErrorContainer = FWarningText
)

private val FKaloriDarkColorScheme = darkColorScheme(
    primary = DarkEmerald,
    onPrimary = Color(0xFF0A1410),
    primaryContainer = Color(0xFF1D3329),
    onPrimaryContainer = DarkInk,
    secondary = Color(0xFF64B18D),
    onSecondary = Color(0xFF0A1410),
    secondaryContainer = DarkSurfaceCard,
    onSecondaryContainer = DarkInk,
    tertiary = ChampagneGold,
    onTertiary = Color(0xFF14110B),
    tertiaryContainer = Color(0xFF332B1D),
    onTertiaryContainer = Color(0xFFF3E6C8),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceCard,
    onSurfaceVariant = DarkMuted,
    outline = DarkBorder,
    outlineVariant = Color(0xFF28332D),
    error = Color(0xFF83968C),
    onError = Color(0xFF0F1412),
    errorContainer = Color(0xFF232B27),
    onErrorContainer = DarkInk
)

val FKaloriShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun FKaloriTheme(
    themeMode: AppThemeMode = AppThemeMode.WHITE,
    content: @Composable () -> Unit
) {
    val palette = when (themeMode) {
        AppThemeMode.WHITE -> LightFKaloriPalette
        AppThemeMode.BLACK -> DarkFKaloriPalette
    }
    val colorScheme = when (themeMode) {
        AppThemeMode.WHITE -> FKaloriLightColorScheme
        AppThemeMode.BLACK -> FKaloriDarkColorScheme
    }
    CompositionLocalProvider(LocalFKaloriPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FKaloriTypography,
            shapes = FKaloriShapes,
            content = content
        )
    }
}
