// شاشة المفضلة المحسّنة (LazyColumn + حفظ حالة التمرير + ثوابت خارج الحلقات) — همس الظلال
package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppFont
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteType
import com.example.ui.components.BreathingGlowText
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ReflectionViolet
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.utils.ShareImageHelper

private val FavCardShape = RoundedCornerShape(24.dp)
private val FavBadgeShape = RoundedCornerShape(10.dp)
private val FavCardBrush = Brush.linearGradient(
    colors = listOf(CardMidnightElevated, CardMidnight)
)

@Composable
fun FavoritesScreen(
    favorites: List<FavoriteItem>,
    selectedFont: AppFont,
    fontScale: Float,
    onRemove: (String) -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(top = topPadding, bottom = bottomPadding, start = 18.dp, end = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BreathingGlowText(
                    text = stringResource(R.string.favorites_title),
                    style = MaterialTheme.typography.headlineLarge,
                    glowColor = GlowBright,
                    textColor = PrimaryText,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = stringResource(R.string.favorites_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardMidnightElevated)
                    .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${favorites.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = GlowSoft
                )
            }
        }

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(GlowDeep.copy(alpha = 0.22f))
                            .border(1.dp, GlowBright.copy(alpha = 0.42f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.StarOutline,
                            contentDescription = null,
                            tint = GlowSoft,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.favorites_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.favorites_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("favorites_list"),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = favorites, key = { it.id }) { item ->
                    FavoriteCard(
                        item = item,
                        fontScale = fontScale,
                        onShare = {
                            val ok = ShareImageHelper.shareStyledCard(
                                context = context,
                                title = item.title,
                                body = item.body,
                                footer = item.secondary ?: context.getString(R.string.app_name),
                                appFont = selectedFont
                            )
                            if (!ok) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.share_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        onRemove = { onRemove(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    item: FavoriteItem,
    fontScale: Float,
    onShare: () -> Unit,
    onRemove: () -> Unit
) {
    val typeLabelRes = when (item.type) {
        FavoriteType.BOOK_PAGE -> R.string.favorites_type_page
        FavoriteType.QUOTE -> R.string.favorites_type_quote
        FavoriteType.REAL_FIGURE -> R.string.favorites_type_figure
        FavoriteType.ANIME -> R.string.favorites_type_anime
        FavoriteType.DREAM -> R.string.favorites_type_dream
        FavoriteType.POETRY -> R.string.favorites_type_poetry
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(FavCardShape)
            .background(FavCardBrush)
            .border(1.dp, SubtleBorder, FavCardShape)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(FavBadgeShape)
                    .background(GlowDeep.copy(alpha = 0.28f))
                    .border(1.dp, GlowBright.copy(alpha = 0.35f), FavBadgeShape)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = stringResource(typeLabelRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlowSoft
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_image),
                        tint = GlowSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_favorite_remove),
                        tint = SecondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.labelLarge,
            color = GlowSoft,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "« ${item.body} »",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = (15.5f * fontScale).sp,
                lineHeight = (27f * fontScale).sp
            ),
            color = PrimaryText
        )
        if (!item.secondary.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = item.secondary,
                style = MaterialTheme.typography.labelMedium,
                color = ReflectionViolet
            )
        }
    }
}
