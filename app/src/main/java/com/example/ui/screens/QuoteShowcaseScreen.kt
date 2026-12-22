// شاشة عرض العبارات والاقتباسات (بطاقة مميزة + تصفح سريع عبر LazyColumn + مشاركة كصورة) — همس الظلال
package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.QuoteItem
import com.example.ui.components.BreathingGlowText
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.utils.ShareImageHelper

// ثوابت خارج الحلقات لمنع إعادة الإنشاء عند كل Recomposition
private val QuoteCardShape = RoundedCornerShape(24.dp)
private val QuotePillShape = RoundedCornerShape(14.dp)
private val QuoteCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight, Color(0xFF0E0718))
)

@Composable
fun QuoteShowcaseScreen(
    title: String,
    subtitle: String,
    quotes: List<QuoteItem>,
    favoriteType: FavoriteType,
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    fontScale: Float,
    currentIndex: Int,
    randomButtonLabel: String,
    onRandomClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onToggleFavorite: (FavoriteItem) -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    screenTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    val SubtleGlass = themeColors.subtleGlass
    val QuoteShuffleBrush = remember(GlowBright, GlowDeep) {
        Brush.radialGradient(colors = listOf(GlowBright, GlowDeep))
    }

    val context = LocalContext.current
    val stableQuotes = remember(quotes) { quotes }
    val safeIndex = currentIndex.coerceIn(0, stableQuotes.lastIndex)
    val activeQuote = stableQuotes[safeIndex]

    // التبديل السلس بين وضع البطاقة المميزة ووضع تصفح القائمة عبر LazyColumn
    var showListMode by rememberSaveable(screenTagPrefix) { mutableStateOf(false) }
    val listState = rememberSaveable(screenTagPrefix, saver = LazyListState.Saver) { LazyListState() }

    val shareQuote: (QuoteItem) -> Unit = remember(context, title, selectedFont) {
        { quote ->
            val ok = ShareImageHelper.shareStyledCard(
                context = context,
                title = quote.source ?: title,
                body = quote.text,
                footer = quote.author,
                appFont = selectedFont
            )
            if (!ok) {
                Toast.makeText(
                    context,
                    context.getString(R.string.share_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 680.dp)
            .padding(top = topPadding, bottom = bottomPadding, start = 18.dp, end = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الشريط العلوي
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BreathingGlowText(
                    text = title,
                    style = MaterialTheme.typography.headlineLarge,
                    glowColor = GlowBright,
                    textColor = PrimaryText,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = { showListMode = !showListMode },
                    modifier = Modifier
                        .testTag("${screenTagPrefix}_mode_toggle")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = if (showListMode) Icons.Rounded.Style else Icons.AutoMirrored.Rounded.ViewList,
                        contentDescription = stringResource(
                            if (showListMode) R.string.quotes_view_card else R.string.quotes_view_list
                        ),
                        tint = GlowSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(QuotePillShape)
                        .background(CardMidnightElevated)
                        .border(1.dp, SubtleBorder, QuotePillShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("${screenTagPrefix}_counter")
                ) {
                    Text(
                        text = stringResource(R.string.quote_counter_format, safeIndex + 1, stableQuotes.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = GlowSoft
                    )
                }
            }
        }

        if (showListMode) {
            // وضع القائمة السريعة عبر LazyColumn مع keys فريدة وحفظ موضع التمرير
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("${screenTagPrefix}_lazy_list")
            ) {
                itemsIndexed(
                    items = stableQuotes,
                    key = { _, item -> item.id }
                ) { idx, quote ->
                    val qFavId = "${favoriteType.storageValue}_${quote.id}"
                    val qIsFav = qFavId in favoriteIds

                    QuoteListRowCard(
                        index = idx + 1,
                        quote = quote,
                        isFavorite = qIsFav,
                        fontScale = fontScale,
                        onSelect = {
                            onSelectIndex(idx)
                            showListMode = false
                        },
                        onToggleFavorite = {
                            onToggleFavorite(
                                FavoriteItem(
                                    id = qFavId,
                                    type = favoriteType,
                                    title = quote.source ?: title,
                                    body = quote.text,
                                    secondary = quote.author
                                )
                            )
                        },
                        onShareClick = { shareQuote(quote) }
                    )
                }
            }
        } else {
            // وضع البطاقة الكبيرة مع زر المشاركة كصورة + النجمة + زر عشوائي متوهج
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeQuote,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                    label = "quote_card_fade"
                ) { quote ->
                    val qFavId = "${favoriteType.storageValue}_${quote.id}"
                    val qIsFav = qFavId in favoriteIds
                    FeaturedQuoteCard(
                        quote = quote,
                        isFavorite = qIsFav,
                        fontScale = fontScale,
                        onToggleFavorite = {
                            onToggleFavorite(
                                FavoriteItem(
                                    id = qFavId,
                                    type = favoriteType,
                                    title = quote.source ?: title,
                                    body = quote.text,
                                    secondary = quote.author
                                )
                            )
                        },
                        onShareClick = { shareQuote(quote) },
                        favoriteTag = "${screenTagPrefix}_favorite_button",
                        shareTag = "${screenTagPrefix}_share_button"
                    )
                }
            }

            // أزرار التنقل + الزر العشوائي الدائري المتوهج
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)
            ) {
                IconButton(
                    onClick = onPreviousClick,
                    modifier = Modifier
                        .testTag("${screenTagPrefix}_prev_button")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, GlowDeep.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_prev_quote),
                        tint = PrimaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("${screenTagPrefix}_random_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .shadow(
                                elevation = 14.dp,
                                shape = CircleShape,
                                ambientColor = GlowBright.copy(alpha = 0.55f)
                            )
                            .clip(CircleShape)
                            .background(QuoteShuffleBrush)
                            .border(1.5.dp, GlowSoft.copy(alpha = 0.85f), CircleShape)
                            .clickable(onClick = onRandomClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_random_quote),
                            tint = PrimaryText,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = randomButtonLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }

                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier
                        .testTag("${screenTagPrefix}_next_button")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, GlowDeep.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.cd_next_quote),
                        tint = PrimaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedQuoteCard(
    quote: QuoteItem,
    isFavorite: Boolean,
    fontScale: Float,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit,
    favoriteTag: String,
    shareTag: String
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 240.dp)
            .shadow(16.dp, QuoteCardShape, ambientColor = GlowBright.copy(alpha = 0.25f))
            .clip(QuoteCardShape)
            .background(QuoteCardBrush)
            .border(1.dp, GlowBright.copy(alpha = 0.50f), QuoteCardShape)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onShareClick,
                modifier = Modifier.testTag(shareTag)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_image),
                    tint = GlowSoft,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (!quote.source.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(QuotePillShape)
                        .background(GlowDeep.copy(alpha = 0.26f))
                        .border(1.dp, GlowBright.copy(alpha = 0.36f), QuotePillShape)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = quote.source,
                        style = MaterialTheme.typography.labelMedium,
                        color = GlowSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(1.dp))
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag(favoriteTag)
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                    tint = if (isFavorite) GlowBright else SecondaryText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "« ${quote.text} »",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontSize = (21f * fontScale).sp,
                lineHeight = (36f * fontScale).sp
            ),
            color = PrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GlowSoft,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = quote.author,
                style = MaterialTheme.typography.titleMedium,
                color = ReflectionViolet,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuoteListRowCard(
    index: Int,
    quote: QuoteItem,
    isFavorite: Boolean,
    fontScale: Float,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection
    val SubtleBorder = themeColors.subtleBorder

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(QuoteCardShape)
            .background(QuoteCardBrush)
            .border(1.dp, SubtleBorder, QuoteCardShape)
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "#$index",
                    style = MaterialTheme.typography.labelSmall,
                    color = GlowSoft
                )
                if (!quote.source.isNullOrBlank()) {
                    Text(
                        text = quote.source,
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_image),
                        tint = GlowSoft,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) GlowBright else SecondaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Text(
            text = "« ${quote.text} »",
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = (15f * fontScale).sp,
                lineHeight = (25f * fontScale).sp
            ),
            color = PrimaryText
        )

        Text(
            text = quote.author,
            style = MaterialTheme.typography.labelMedium,
            color = ReflectionViolet
        )
    }
}
