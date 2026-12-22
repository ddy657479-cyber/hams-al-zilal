package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TrackDark

@Composable
fun BreathingGlowText(
    text: String,
    style: TextStyle,
    modifier: Modifier = Modifier,
    glowColor: Color = LocalThemeColors.current.glowBright,
    textColor: Color = PrimaryText,
    textAlign: TextAlign = TextAlign.Start,
    maxBlurPx: Float = 28f
) {
    // توهج ثابت ناعم على طبقة نصية واحدة لتفادي إعادة بناء الـ TextLayout في كل إطار
    val glowStyle = remember(style, textColor, glowColor, maxBlurPx) {
        style.copy(
            color = textColor,
            shadow = Shadow(
                color = glowColor.copy(alpha = 0.62f),
                offset = Offset.Zero,
                blurRadius = maxBlurPx.coerceAtMost(28f)
            )
        )
    }

    Text(
        text = text,
        textAlign = textAlign,
        style = glowStyle,
        modifier = modifier
    )
}

@Composable
fun GlowProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
    accentColor: Color = LocalThemeColors.current.glowBright,
    trackColor: Color = TrackDark
) {
    val themeColors = LocalThemeColors.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "reading_progress"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawBehind {
                if (animatedProgress > 0.01f) {
                    val glowWidth = size.width * animatedProgress
                    drawRoundRect(
                        color = accentColor.copy(alpha = 0.30f),
                        topLeft = Offset(0f, -2.dp.toPx()),
                        size = size.copy(
                            width = glowWidth,
                            height = size.height + 4.dp.toPx()
                        ),
                        cornerRadius = CornerRadius(size.height, size.height)
                    )
                }
            }
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(themeColors.glowDeep, accentColor, themeColors.glowSoft)
                        )
                    )
            )
        }
    }
}

@Composable
fun GlowNavButton(
    label: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconAtStart: Boolean = true
) {
    val themeColors = LocalThemeColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val bgColor by animateColorAsState(
        targetValue = when {
            !enabled -> Color(0x14FFFFFF)
            isPressed -> themeColors.pressedGlass
            else -> themeColors.subtleGlass
        },
        animationSpec = tween(durationMillis = 160),
        label = "nav_btn_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> themeColors.subtleBorder.copy(alpha = 0.35f)
            isPressed -> themeColors.glowBright
            else -> themeColors.glowDeep.copy(alpha = 0.72f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "nav_btn_border"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            !enabled -> SecondaryText.copy(alpha = 0.4f)
            isPressed -> PrimaryText
            else -> PrimaryText.copy(alpha = 0.92f)
        },
        animationSpec = tween(durationMillis = 160),
        label = "nav_btn_content"
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed && enabled) 16.dp else 4.dp,
        animationSpec = tween(durationMillis = 160),
        label = "nav_btn_elevation"
    )

    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = themeColors.glowBright.copy(alpha = if (isPressed) 0.7f else 0.25f),
                spotColor = themeColors.glowBright.copy(alpha = if (isPressed) 0.8f else 0.28f)
            )
            .clip(shape)
            .background(bgColor)
            .border(width = if (isPressed) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = themeColors.glowBright.copy(alpha = 0.45f)),
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (iconAtStart) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
            )
            if (!iconAtStart) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
