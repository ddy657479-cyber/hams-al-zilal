// شاشة الإنجازات (10 إنجازات محلية + LazyVerticalGrid + احتفالية بتوهج ديناميكي) — همس الظلال
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.model.AchievementId
import com.example.data.model.AchievementStatus
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.LocalThemeColors

private val AchievementCardShape = RoundedCornerShape(22.dp)
private val AchievementBadgeShape = RoundedCornerShape(14.dp)
private val LockedCardColor = Color(0xFF120E19)
private val LockedBorderColor = Color(0xFF2D2835)
private val LockedTextColor = Color(0xFF7B7487)

@Composable
fun AchievementsScreen(
    achievements: List<AchievementStatus>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalThemeColors.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val unlockedCount = remember(achievements) { achievements.count { it.isUnlocked } }
    val totalCount = achievements.size
    val overallProgress = remember(unlockedCount, totalCount) {
        if (totalCount == 0) 0f else (unlockedCount.toFloat() / totalCount.toFloat()).coerceIn(0f, 1f)
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusTop + 6.dp, bottom = navBottom + 14.dp)
        ) {
            val columns = if (maxWidth >= 620.dp) 3 else 2

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp)
                    .align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("achievements_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = colors.primaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        BreathingGlowText(
                            text = stringResource(R.string.achievements_title),
                            style = MaterialTheme.typography.headlineMedium,
                            glowColor = colors.glowBright,
                            textColor = colors.primaryText
                        )
                        Text(
                            text = stringResource(R.string.achievements_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.secondaryText
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("achievements_lazy_grid")
                ) {
                    item(
                        key = "achievements_summary",
                        span = { GridItemSpan(maxLineSpan) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AchievementCardShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(colors.cardElevated, colors.card)
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = colors.glowBright.copy(alpha = 0.52f),
                                    shape = AchievementCardShape
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(colors.glowDeep.copy(alpha = 0.38f))
                                            .border(1.dp, colors.glowSoft.copy(alpha = 0.6f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = colors.glowSoft,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = stringResource(
                                                R.string.achievements_summary_format,
                                                unlockedCount,
                                                totalCount
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.primaryText
                                        )
                                        Text(
                                            text = "${(overallProgress * 100).toInt()}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.glowSoft
                                        )
                                    }
                                }
                            }
                            GlowProgressBar(
                                progress = overallProgress,
                                accentColor = colors.glowBright,
                                height = 6.dp
                            )
                        }
                    }

                    items(
                        items = achievements,
                        key = { it.id.storageValue }
                    ) { status ->
                        AchievementCard(status = status)
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementCard(status: AchievementStatus) {
    val colors = LocalThemeColors.current
    val isUnlocked = status.isUnlocked

    val backgroundBrush = remember(isUnlocked, colors.cardElevated, colors.card, colors.glowDeep) {
        if (isUnlocked) {
            Brush.verticalGradient(
                colors = listOf(
                    colors.glowDeep.copy(alpha = 0.28f),
                    colors.cardElevated,
                    colors.card
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(LockedCardColor, Color(0xFF0E0A14))
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 166.dp)
            .testTag("achievement_card_${status.id.storageValue}")
            .then(
                if (isUnlocked) {
                    Modifier.shadow(
                        elevation = 10.dp,
                        shape = AchievementCardShape,
                        ambientColor = colors.glowBright.copy(alpha = 0.30f),
                        spotColor = colors.glowBright.copy(alpha = 0.35f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(AchievementCardShape)
            .background(backgroundBrush)
            .border(
                width = if (isUnlocked) 1.2.dp else 1.dp,
                color = if (isUnlocked) colors.glowBright.copy(alpha = 0.72f) else LockedBorderColor,
                shape = AchievementCardShape
            )
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(AchievementBadgeShape)
                    .background(
                        if (isUnlocked) colors.glowDeep.copy(alpha = 0.40f)
                        else Color(0xFF1B1722)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isUnlocked) colors.glowSoft.copy(alpha = 0.65f)
                        else LockedBorderColor,
                        shape = AchievementBadgeShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = status.id.emoji,
                    fontSize = 20.sp,
                    modifier = Modifier.alpha(if (isUnlocked) 1f else 0.40f)
                )
            }

            if (isUnlocked) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.achievements_unlocked),
                    tint = colors.glowBright,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.achievements_locked),
                    tint = LockedTextColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = status.id.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isUnlocked) colors.primaryText else LockedTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = status.id.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, lineHeight = 16.sp),
                color = if (isUnlocked) colors.secondaryText else LockedTextColor.copy(alpha = 0.78f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            GlowProgressBar(
                progress = status.progressFraction,
                accentColor = if (isUnlocked) colors.glowBright else LockedTextColor.copy(alpha = 0.45f),
                trackColor = if (isUnlocked) colors.trackDark else Color(0xFF1D1924),
                height = 4.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (isUnlocked) R.string.achievements_unlocked else R.string.achievements_locked
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) colors.glowSoft else LockedTextColor
                )
                Text(
                    text = "${status.current.coerceAtMost(status.id.target)}/${status.id.target}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) colors.glowSoft else LockedTextColor.copy(alpha = 0.75f)
                )
            }
        }
    }
}

@Composable
fun AchievementUnlockedDialog(
    achievement: AchievementId,
    onDismiss: () -> Unit
) {
    val colors = LocalThemeColors.current
    val pulseTransition = rememberInfiniteTransition(label = "achievement_pulse")
    val badgeScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_scale"
    )
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = AchievementCardShape,
                    ambientColor = colors.glowBright.copy(alpha = glowAlpha * 0.7f),
                    spotColor = colors.glowBright.copy(alpha = glowAlpha * 0.8f)
                )
                .clip(AchievementCardShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(colors.cardElevated, colors.card)
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = colors.glowBright.copy(alpha = glowAlpha),
                    shape = AchievementCardShape
                )
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .scale(badgeScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colors.glowBright.copy(alpha = 0.45f),
                                colors.glowDeep.copy(alpha = 0.25f)
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = colors.glowSoft.copy(alpha = glowAlpha),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(text = achievement.emoji, fontSize = 34.sp)
            }

            Text(
                text = stringResource(R.string.achievements_celebration_title),
                style = MaterialTheme.typography.labelLarge,
                color = colors.glowSoft,
                textAlign = TextAlign.Center
            )

            BreathingGlowText(
                text = achievement.title,
                style = MaterialTheme.typography.headlineSmall,
                glowColor = colors.glowBright,
                textColor = colors.primaryText,
                textAlign = TextAlign.Center
            )

            Text(
                text = achievement.description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.secondaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.glowBright,
                    contentColor = colors.background
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("achievement_popup_dismiss")
            ) {
                Text(
                    text = stringResource(R.string.achievements_celebration_dismiss),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
