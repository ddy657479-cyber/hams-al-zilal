// شاشة الشعر (350 قصيدة مدمجة بدون إنترنت + بطاقة متوهجة + تصفية حسب التصنيف + مشاركة كصورة) — همس الظلال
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import com.example.data.model.PoemCategory
import com.example.data.model.PoemItem
import com.example.ui.components.BreathingGlowText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.TajawalFontFamily
import com.example.utils.ShareImageHelper

private val PoemCardShape = RoundedCornerShape(24.dp)
private val PoemPillShape = RoundedCornerShape(14.dp)
private val PoemCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight, Color(0xFF0E0718))
)

@Composable
fun PoetryScreen(
    poems: List<PoemItem>,
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    fontScale: Float,
    currentIndex: Int,
    onRandomClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onToggleFavorite: (FavoriteItem) -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    val SubtleGlass = themeColors.subtleGlass
    val PoemShuffleBrush = remember(GlowBright, GlowDeep) {
        Brush.radialGradient(colors = listOf(GlowBright, GlowDeep))
    }

    val context = LocalContext.current
    val stablePoems = remember(poems) { poems }
    val safeIndex = currentIndex.coerceIn(0, (stablePoems.size - 1).coerceAtLeast(0))
    val activePoem = stablePoems.getOrNull(safeIndex)
    val poemFontFamily = remember(selectedFont) {
        if (selectedFont == AppFont.TAJAWAL) TajawalFontFamily else AmiriFontFamily
    }

    var showListMode by rememberSaveable { mutableStateOf(false) }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    val filteredPoems by remember(stablePoems, selectedCategoryName) {
        derivedStateOf {
            if (selectedCategoryName == null) {
                stablePoems
            } else {
                stablePoems.filter { it.category.storageValue == selectedCategoryName }
            }
        }
    }

    val sharePoem: (PoemItem) -> Unit = remember(context, selectedFont) {
        { poem ->
            val ok = ShareImageHelper.shareStyledCard(
                context = context,
                title = "الشعر • ${poem.category.displayName}",
                body = poem.text,
                footer = poem.poet,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                BreathingGlowText(
                    text = stringResource(R.string.poetry_title),
                    style = MaterialTheme.typography.headlineLarge,
                    glowColor = GlowBright,
                    textColor = PrimaryText,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = stringResource(R.string.poetry_subtitle),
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
                        .testTag("poetry_mode_toggle")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = if (showListMode) Icons.Rounded.Style else Icons.AutoMirrored.Rounded.ViewList,
                        contentDescription = stringResource(
                            if (showListMode) R.string.poetry_view_card else R.string.poetry_view_list
                        ),
                        tint = GlowSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(PoemPillShape)
                        .background(CardMidnightElevated)
                        .border(1.dp, SubtleBorder, PoemPillShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("poetry_counter")
                ) {
                    Text(
                        text = stringResource(R.string.quote_counter_format, safeIndex + 1, stablePoems.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = GlowSoft
                    )
                }
            }
        }

        if (showListMode) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poetry_category_filters")
            ) {
                item(key = "all_categories") {
                    PoemCategoryChip(
                        label = stringResource(R.string.poetry_all_categories),
                        selected = selectedCategoryName == null,
                        onClick = { selectedCategoryName = null }
                    )
                }
                items(items = PoemCategory.entries, key = { it.storageValue }) { category ->
                    PoemCategoryChip(
                        label = category.displayName,
                        selected = selectedCategoryName == category.storageValue,
                        onClick = { selectedCategoryName = category.storageValue }
                    )
                }
            }

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("poetry_lazy_list")
            ) {
                itemsIndexed(
                    items = filteredPoems,
                    key = { _, item -> item.id }
                ) { idx, poem ->
                    val favId = "${FavoriteType.POETRY.storageValue}_${poem.id}"
                    val isFav = favId in favoriteIds

                    PoemListRowCard(
                        index = idx + 1,
                        poem = poem,
                        isFavorite = isFav,
                        fontScale = fontScale,
                        poemFontFamily = poemFontFamily,
                        onSelect = {
                            val globalIndex = stablePoems.indexOfFirst { it.id == poem.id }
                            if (globalIndex >= 0) {
                                onSelectIndex(globalIndex)
                                showListMode = false
                            }
                        },
                        onToggleFavorite = {
                            onToggleFavorite(
                                FavoriteItem(
                                    id = favId,
                                    type = FavoriteType.POETRY,
                                    title = "الشعر • ${poem.category.displayName}",
                                    body = poem.text,
                                    secondary = poem.poet
                                )
                            )
                        },
                        onShareClick = { sharePoem(poem) }
                    )
                }
            }
        } else if (activePoem != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activePoem,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(140)) },
                    label = "poem_card_fade"
                ) { poem ->
                    val favId = "${FavoriteType.POETRY.storageValue}_${poem.id}"
                    val isFav = favId in favoriteIds

                    FeaturedPoemCard(
                        poem = poem,
                        isFavorite = isFav,
                        fontScale = fontScale,
                        poemFontFamily = poemFontFamily,
                        onToggleFavorite = {
                            onToggleFavorite(
                                FavoriteItem(
                                    id = favId,
                                    type = FavoriteType.POETRY,
                                    title = "الشعر • ${poem.category.displayName}",
                                    body = poem.text,
                                    secondary = poem.poet
                                )
                            )
                        },
                        onShareClick = { sharePoem(poem) }
                    )
                }
            }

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
                        .testTag("poetry_prev_button")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, GlowDeep.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_prev_poem),
                        tint = PrimaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("poetry_random_button")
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
                            .background(PoemShuffleBrush)
                            .border(1.5.dp, GlowSoft.copy(alpha = 0.85f), CircleShape)
                            .clickable(onClick = onRandomClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_random_poem),
                            tint = PrimaryText,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.poetry_new_button),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }

                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier
                        .testTag("poetry_next_button")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, GlowDeep.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = stringResource(R.string.cd_next_poem),
                        tint = PrimaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PoemCategoryChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val SubtleBorder = themeColors.subtleBorder
    val SubtleGlass = themeColors.subtleGlass

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(PoemPillShape)
            .background(if (selected) GlowDeep.copy(alpha = 0.55f) else SubtleGlass)
            .border(
                width = 1.dp,
                color = if (selected) GlowBright.copy(alpha = 0.85f) else SubtleBorder,
                shape = PoemPillShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) PrimaryText else SecondaryText
        )
    }
}

@Composable
private fun FeaturedPoemCard(
    poem: PoemItem,
    isFavorite: Boolean,
    fontScale: Float,
    poemFontFamily: androidx.compose.ui.text.font.FontFamily,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 280.dp)
            .shadow(16.dp, PoemCardShape, ambientColor = GlowBright.copy(alpha = 0.28f))
            .clip(PoemCardShape)
            .background(PoemCardBrush)
            .border(1.dp, GlowBright.copy(alpha = 0.52f), PoemCardShape)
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
                modifier = Modifier.testTag("poetry_share_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = stringResource(R.string.cd_share_image),
                    tint = GlowSoft,
                    modifier = Modifier.size(22.dp)
                )
            }

            Box(
                modifier = Modifier
                    .clip(PoemPillShape)
                    .background(GlowDeep.copy(alpha = 0.30f))
                    .border(1.dp, GlowBright.copy(alpha = 0.42f), PoemPillShape)
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = poem.category.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = GlowSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("poetry_favorite_button")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                    tint = if (isFavorite) GlowBright else SecondaryText,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = poem.text,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = poemFontFamily,
                    fontSize = (21f * fontScale).sp,
                    lineHeight = (38f * fontScale).sp
                ),
                color = PrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GlowSoft,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = poem.poet,
                style = MaterialTheme.typography.titleMedium,
                color = ReflectionViolet,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PoemListRowCard(
    index: Int,
    poem: PoemItem,
    isFavorite: Boolean,
    fontScale: Float,
    poemFontFamily: androidx.compose.ui.text.font.FontFamily,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection
    val SubtleBorder = themeColors.subtleBorder

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PoemCardShape)
            .background(PoemCardBrush)
            .border(1.dp, SubtleBorder, PoemCardShape)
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
                Box(
                    modifier = Modifier
                        .clip(PoemPillShape)
                        .background(GlowDeep.copy(alpha = 0.24f))
                        .border(1.dp, GlowBright.copy(alpha = 0.3f), PoemPillShape)
                        .padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = poem.category.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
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
            text = poem.text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = poemFontFamily,
                fontSize = (16f * fontScale).sp,
                lineHeight = (28f * fontScale).sp
            ),
            color = PrimaryText,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = poem.poet,
            style = MaterialTheme.typography.labelMedium,
            color = ReflectionViolet,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
