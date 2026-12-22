package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.viewmodel.MainTab

private data class NavTabItem(
    val tab: MainTab,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavTabItem(MainTab.BOOKS, R.string.nav_books, Icons.Rounded.MenuBook, "nav_tab_books"),
    NavTabItem(MainTab.QUOTES, R.string.nav_quotes, Icons.Rounded.FormatQuote, "nav_tab_quotes"),
    NavTabItem(MainTab.REAL_FIGURES, R.string.nav_figures, Icons.Rounded.RecordVoiceOver, "nav_tab_figures"),
    NavTabItem(MainTab.ANIME, R.string.nav_anime, Icons.Rounded.AutoAwesome, "nav_tab_anime"),
    NavTabItem(MainTab.POETRY, R.string.nav_poetry, Icons.Rounded.HistoryEdu, "nav_tab_poetry"),
    NavTabItem(MainTab.FAVORITES, R.string.nav_favorites, Icons.Rounded.Star, "nav_tab_favorites")
)

@Composable
fun WhisperBottomBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val barShape = RoundedCornerShape(26.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = barShape,
                    ambientColor = themeColors.glowDeep.copy(alpha = 0.45f),
                    spotColor = themeColors.glowBright.copy(alpha = 0.35f)
                )
                .clip(barShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xEB150C22),
                            CardMidnight.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            themeColors.subtleBorder.copy(alpha = 0.7f),
                            themeColors.glowDeep.copy(alpha = 0.85f),
                            themeColors.subtleBorder.copy(alpha = 0.7f)
                        )
                    ),
                    shape = barShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = item.tab == selectedTab
                val interactionSource = remember { MutableInteractionSource() }

                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) PrimaryText else SecondaryText.copy(alpha = 0.78f),
                    animationSpec = tween(220),
                    label = "tab_icon_tint"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) themeColors.glowSoft else SecondaryText.copy(alpha = 0.76f),
                    animationSpec = tween(220),
                    label = "tab_label_color"
                )
                val pillWidth by animateDpAsState(
                    targetValue = if (isSelected) 48.dp else 0.dp,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                    label = "tab_pill_width"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(item.testTag)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = ripple(color = themeColors.glowBright.copy(alpha = 0.35f)),
                            onClick = { onTabSelected(item.tab) }
                        )
                        .padding(vertical = 6.dp, horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .width(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (pillWidth > 1.dp) {
                            Box(
                                modifier = Modifier
                                    .width(pillWidth)
                                    .height(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                themeColors.glowDeep.copy(alpha = 0.58f),
                                                themeColors.glowBright.copy(alpha = 0.50f)
                                            )
                                        )
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = themeColors.glowBright.copy(alpha = 0.48f),
                                        shape = CircleShape
                                    )
                            )
                        }
                        Icon(
                            imageVector = item.icon,
                            contentDescription = stringResource(item.labelRes),
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(item.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
