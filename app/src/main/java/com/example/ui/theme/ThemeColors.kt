// نظام لوحة الألوان (Theme Customization) عبر CompositionLocal — همس الظلال
package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class GlowPalette(
    val storageValue: String,
    val displayName: String,
    val glowDeep: Color,
    val glowBright: Color,
    val glowSoft: Color,
    val reflection: Color,
    val subtleBorder: Color,
    val deepBackdrop: Color
) {
    VIOLET(
        storageValue = "violet",
        displayName = "بنفسجي",
        glowDeep = Color(0xFF7B3FA0),
        glowBright = Color(0xFFA855F7),
        glowSoft = Color(0xFFC084FC),
        reflection = Color(0xFFD8B4FE),
        subtleBorder = Color(0xFF3A2352),
        deepBackdrop = Color(0xFF2D1B3D)
    ),
    BLUE(
        storageValue = "blue",
        displayName = "أزرق",
        glowDeep = Color(0xFF1E5AA8),
        glowBright = Color(0xFF38BDF8),
        glowSoft = Color(0xFF7DD3FC),
        reflection = Color(0xFFBAE6FD),
        subtleBorder = Color(0xFF1E3A5F),
        deepBackdrop = Color(0xFF122645)
    ),
    PINK(
        storageValue = "pink",
        displayName = "وردي",
        glowDeep = Color(0xFF9D174D),
        glowBright = Color(0xFFEC4899),
        glowSoft = Color(0xFFF472B6),
        reflection = Color(0xFFFBCFE8),
        subtleBorder = Color(0xFF561F3A),
        deepBackdrop = Color(0xFF3A1228)
    ),
    GREEN(
        storageValue = "green",
        displayName = "أخضر",
        glowDeep = Color(0xFF166534),
        glowBright = Color(0xFF22C55E),
        glowSoft = Color(0xFF4ADE80),
        reflection = Color(0xFFBBF7D0),
        subtleBorder = Color(0xFF1B4332),
        deepBackdrop = Color(0xFF102A1D)
    ),
    GOLD(
        storageValue = "gold",
        displayName = "ذهبي",
        glowDeep = Color(0xFF92400E),
        glowBright = Color(0xFFF59E0B),
        glowSoft = Color(0xFFFCD34D),
        reflection = Color(0xFFFEF08A),
        subtleBorder = Color(0xFF523215),
        deepBackdrop = Color(0xFF331D0B)
    ),
    CYAN(
        storageValue = "cyan",
        displayName = "سماوي داكن",
        glowDeep = Color(0xFF164E63),
        glowBright = Color(0xFF06B6D4),
        glowSoft = Color(0xFF67E8F9),
        reflection = Color(0xFFCFFAFE),
        subtleBorder = Color(0xFF164152),
        deepBackdrop = Color(0xFF0E2A36)
    );

    companion object {
        fun fromStorage(value: String?): GlowPalette =
            entries.firstOrNull { it.storageValue == value } ?: VIOLET
    }
}

@Immutable
data class ThemeColors(
    val palette: GlowPalette = GlowPalette.VIOLET,
    val background: Color = VoidNight,
    val card: Color = CardMidnight,
    val cardElevated: Color = CardMidnightElevated,
    val primaryText: Color = PrimaryText,
    val secondaryText: Color = SecondaryText,
    val glowDeep: Color = palette.glowDeep,
    val glowBright: Color = palette.glowBright,
    val glowSoft: Color = palette.glowSoft,
    val reflection: Color = palette.reflection,
    val subtleBorder: Color = palette.subtleBorder,
    val subtleGlass: Color = palette.glowDeep.copy(alpha = 0.20f),
    val pressedGlass: Color = palette.glowBright.copy(alpha = 0.34f),
    val deepBackdrop: Color = palette.deepBackdrop,
    val trackDark: Color = TrackDark
) {
    companion object {
        fun fromPalette(palette: GlowPalette): ThemeColors = ThemeColors(palette = palette)
    }
}

val LocalThemeColors = staticCompositionLocalOf {
    ThemeColors.fromPalette(GlowPalette.VIOLET)
}

object WhisperTheme {
    val colors: ThemeColors
        @Composable
        @ReadOnlyComposable
        get() = LocalThemeColors.current
}
