package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.data.model.AppFont
import com.example.data.model.Book
import com.example.data.model.BookPage
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteType
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowNavButton
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ReflectionViolet
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.VoidNight
import com.example.utils.ShareImageHelper
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalSharedTransitionApi::class, ExperimentalFoundationApi::class)
@Composable
fun ReaderScreen(
    book: Book,
    initialPageIndex: Int,
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    fontScale: Float,
    onAdjustFontScale: (Float) -> Unit,
    onToggleFavorite: (FavoriteItem) -> Unit,
    onPageChanged: (Int) -> Unit,
    onBack: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    var isZenMode by remember { mutableStateOf(false) }

    BackHandler {
        if (isZenMode) isZenMode = false else onBack()
    }

    val context = LocalContext.current
    val safeInitial = initialPageIndex.coerceIn(0, book.pages.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { book.pages.size })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(pagerState, book.id) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page -> onPageChanged(page) }
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val currentPageIndex = pagerState.currentPage
    val currentPage = book.pages[currentPageIndex]
    val currentPageNumber = currentPageIndex + 1
    val progress = currentPageNumber.toFloat() / book.pages.size.toFloat()
    val isFirstPage = currentPageIndex == 0
    val isLastPage = currentPageIndex == book.pages.lastIndex
    val favId = "book_${book.id.name}_${currentPage.number}"
    val isCurrentFav = favId in favoriteIds
    val surfaceShape = RoundedCornerShape(24.dp)

    val zenOverlayBg by animateColorAsState(
        targetValue = if (isZenMode) Color(0xFF040208) else Color.Transparent,
        animationSpec = tween(420),
        label = "zen_bg"
    )

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)
        // Smooth ultra-dark veil in Zen Mode
        Box(modifier = Modifier.fillMaxSize().background(zenOverlayBg))

        with(sharedTransitionScope) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter)
                    .padding(
                        top = statusBarTop + if (isZenMode) 20.dp else 6.dp,
                        bottom = navBarBottom + if (isZenMode) 20.dp else 14.dp
                    )
            ) {
                // Top Bar (hidden in Zen Mode)
                AnimatedVisibility(
                    visible = !isZenMode,
                    enter = fadeIn(tween(260)),
                    exit = fadeOut(tween(200))
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("reader_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back_button),
                                    tint = PrimaryText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(key = "book_icon_${book.id.name}"),
                                        animatedVisibilityScope = animatedVisibilityScope
                                    )
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(book.accentColor.copy(alpha = 0.24f))
                                    .border(1.dp, book.accentColor.copy(alpha = 0.48f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = book.icon,
                                    contentDescription = stringResource(R.string.cd_book_icon, book.title),
                                    tint = GlowSoft,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .sharedElement(
                                        sharedContentState = rememberSharedContentState(key = "book_title_${book.id.name}"),
                                        animatedVisibilityScope = animatedVisibilityScope
                                    )
                            )

                            // Font size - / + quick controls
                            IconButton(
                                onClick = { onAdjustFontScale(-0.08f) },
                                modifier = Modifier.testTag("reader_font_minus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = stringResource(R.string.cd_font_decrease),
                                    tint = SecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { onAdjustFontScale(0.08f) },
                                modifier = Modifier.testTag("reader_font_plus")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_font_increase),
                                    tint = SecondaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            // Share current page as styled image
                            IconButton(
                                onClick = {
                                    val ok = ShareImageHelper.shareStyledCard(
                                        context = context,
                                        title = "${book.title} • ${currentPage.title}",
                                        body = currentPage.body,
                                        footer = currentPage.reflection,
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
                                modifier = Modifier.testTag("reader_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = stringResource(R.string.cd_share_image),
                                    tint = GlowSoft,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Favorite Star Toggle
                            IconButton(
                                onClick = {
                                    onToggleFavorite(
                                        FavoriteItem(
                                            id = favId,
                                            type = FavoriteType.BOOK_PAGE,
                                            title = "${book.title} — ${currentPage.title}",
                                            body = currentPage.body,
                                            secondary = currentPage.reflection
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("reader_favorite_button")
                            ) {
                                Icon(
                                    imageVector = if (isCurrentFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                    contentDescription = stringResource(R.string.cd_favorite_toggle),
                                    tint = if (isCurrentFav) GlowBright else SecondaryText,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        // Thin glowing progress bar + page counter row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GlowProgressBar(
                                progress = progress,
                                accentColor = book.accentColor,
                                height = 3.dp,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = stringResource(
                                    R.string.reader_page_counter,
                                    currentPageNumber,
                                    book.pages.size
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = GlowSoft,
                                modifier = Modifier.testTag("reader_page_counter")
                            )
                        }
                    }
                }

                // HorizontalPager with fade + scale and Long-Press Zen Mode
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("reader_pager")
                        .sharedBounds(
                            sharedContentState = rememberSharedContentState(key = "book_surface_${book.id.name}"),
                            animatedVisibilityScope = animatedVisibilityScope,
                            boundsTransform = { _, _ ->
                                spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            },
                            clipInOverlayDuringTransition = OverlayClip(surfaceShape)
                        )
                ) { pageIndex ->
                    val pageOffset = (
                        (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 1f)

                    val scale = lerp(start = 0.90f, stop = 1.0f, fraction = 1f - pageOffset)
                    val alpha = lerp(start = 0.35f, stop = 1.0f, fraction = 1f - pageOffset)

                    ReaderPageCard(
                        page = book.pages[pageIndex],
                        accentColor = book.accentColor,
                        fontScale = fontScale,
                        isZenMode = isZenMode,
                        isFinalPage = pageIndex == book.pages.lastIndex,
                        onTap = { if (isZenMode) isZenMode = false },
                        onLongPress = { isZenMode = !isZenMode },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            }
                    )
                }

                // Zen exit whisper hint
                AnimatedVisibility(
                    visible = isZenMode,
                    enter = fadeIn(tween(300)),
                    exit = fadeOut(tween(200))
                ) {
                    Text(
                        text = stringResource(R.string.zen_exit_hint),
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }

                // Bottom Previous / Next buttons (hidden in Zen Mode)
                AnimatedVisibility(
                    visible = !isZenMode,
                    enter = fadeIn(tween(260)),
                    exit = fadeOut(tween(200))
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.zen_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = SecondaryText.copy(alpha = 0.55f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowNavButton(
                                label = stringResource(R.string.reader_previous),
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                enabled = !isFirstPage,
                                iconAtStart = true,
                                onClick = {
                                    val target = (pagerState.currentPage - 1).coerceAtLeast(0)
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(target, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("reader_prev_button")
                            )

                            if (isLastPage) {
                                GlowNavButton(
                                    label = stringResource(R.string.reader_home_return),
                                    icon = Icons.Rounded.Home,
                                    enabled = true,
                                    iconAtStart = false,
                                    onClick = onBack,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_home_button")
                                )
                            } else {
                                GlowNavButton(
                                    label = stringResource(R.string.reader_next),
                                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                    enabled = true,
                                    iconAtStart = false,
                                    onClick = {
                                        val target = (pagerState.currentPage + 1).coerceAtMost(book.pages.lastIndex)
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(target, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("reader_next_button")
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReaderPageCard(
    page: BookPage,
    accentColor: Color,
    fontScale: Float,
    isZenMode: Boolean,
    isFinalPage: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)
    val scrollState = rememberScrollState()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .then(
                if (isZenMode) {
                    Modifier.background(Color.Transparent)
                } else {
                    Modifier
                        .shadow(
                            elevation = 16.dp,
                            shape = cardShape,
                            ambientColor = accentColor.copy(alpha = 0.28f),
                            spotColor = GlowDeep.copy(alpha = 0.42f)
                        )
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    CardMidnightElevated.copy(alpha = 0.92f),
                                    CardMidnight.copy(alpha = 0.96f),
                                    VoidNight
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    accentColor.copy(alpha = 0.46f),
                                    SubtleBorder.copy(alpha = 0.45f),
                                    GlowDeep.copy(alpha = 0.35f)
                                )
                            ),
                            shape = cardShape
                        )
                }
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onTap,
                onLongClick = onLongPress
            )
    ) {
        if (!isZenMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(accentColor.copy(alpha = 0.14f), Color.Transparent),
                            radius = 480f
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!isZenMode) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.14f))
                            .border(1.dp, accentColor.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.reader_page_label, page.number),
                            style = MaterialTheme.typography.labelMedium,
                            color = GlowSoft
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                }

                BreathingGlowText(
                    text = page.title,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = (24f * fontScale).sp,
                        lineHeight = (36f * fontScale).sp
                    ),
                    glowColor = accentColor,
                    textColor = PrimaryText,
                    textAlign = TextAlign.Center,
                    maxBlurPx = 30f
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color.Transparent, accentColor.copy(alpha = 0.6f)))
                            )
                    )
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GlowSoft.copy(alpha = 0.8f),
                        modifier = Modifier.size(14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.6f), Color.Transparent))
                            )
                    )
                }
            }

            Text(
                text = page.body,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (18f * fontScale).sp,
                    lineHeight = (36f * fontScale).sp
                ),
                color = PrimaryText.copy(alpha = 0.94f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isZenMode) Color.Transparent else GlowDeep.copy(alpha = 0.16f))
                        .border(
                            width = 1.dp,
                            color = if (isZenMode) GlowDeep.copy(alpha = 0.35f) else GlowBright.copy(alpha = 0.30f),
                            shape = RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "« ${page.reflection} »",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = (15.5f * fontScale).sp,
                            lineHeight = (27f * fontScale).sp,
                            fontStyle = FontStyle.Normal
                        ),
                        color = ReflectionViolet,
                        textAlign = TextAlign.Center
                    )
                }

                AnimatedVisibility(visible = isFinalPage && !isZenMode, enter = fadeIn(), exit = fadeOut()) {
                    Text(
                        text = stringResource(R.string.reader_finished_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = GlowBright,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            }
        }
    }
}
