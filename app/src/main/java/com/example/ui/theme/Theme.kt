package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppFont

private fun buildWhisperDarkColorScheme(colors: ThemeColors) = darkColorScheme(
    primary = colors.glowBright,
    onPrimary = colors.background,
    primaryContainer = colors.glowDeep,
    onPrimaryContainer = colors.primaryText,
    secondary = colors.glowSoft,
    onSecondary = colors.background,
    secondaryContainer = colors.deepBackdrop,
    onSecondaryContainer = colors.primaryText,
    tertiary = colors.reflection,
    onTertiary = colors.background,
    background = colors.background,
    onBackground = colors.primaryText,
    surface = colors.card,
    onSurface = colors.primaryText,
    surfaceVariant = colors.cardElevated,
    onSurfaceVariant = colors.secondaryText,
    outline = colors.subtleBorder,
    outlineVariant = colors.trackDark
)

val WhisperShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WhisperOfShadowsTheme(
    appFont: AppFont = AppFont.CAIRO,
    glowPalette: GlowPalette = GlowPalette.VIOLET,
    content: @Composable () -> Unit
) {
    val themeColors = remember(glowPalette) {
        ThemeColors.fromPalette(glowPalette)
    }
    val colorScheme = remember(themeColors) {
        buildWhisperDarkColorScheme(themeColors)
    }
    val typography = remember(appFont) {
        buildAppTypography(appFont.toFontFamily())
    }
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalThemeColors provides themeColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = WhisperShapes,
            content = content
        )
    }
}
