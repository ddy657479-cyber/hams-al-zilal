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

private val WhisperDarkColorScheme = darkColorScheme(
    primary = GlowBright,
    onPrimary = VoidNight,
    primaryContainer = GlowDeep,
    onPrimaryContainer = PrimaryText,
    secondary = GlowSoft,
    onSecondary = VoidNight,
    secondaryContainer = DeepPlum,
    onSecondaryContainer = PrimaryText,
    tertiary = ReflectionViolet,
    onTertiary = VoidNight,
    background = VoidNight,
    onBackground = PrimaryText,
    surface = CardMidnight,
    onSurface = PrimaryText,
    surfaceVariant = CardMidnightElevated,
    onSurfaceVariant = SecondaryText,
    outline = SubtleBorder,
    outlineVariant = TrackDark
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
    content: @Composable () -> Unit
) {
    val typography = remember(appFont) {
        buildAppTypography(appFont.toFontFamily())
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = WhisperDarkColorScheme,
            typography = typography,
            shapes = WhisperShapes,
            content = content
        )
    }
}
