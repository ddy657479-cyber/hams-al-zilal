package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.data.model.QuoteItem
import com.example.ui.components.BreathingGlowText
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
import com.example.ui.theme.SubtleGlass
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun HomeScreen(
    books: List<Book>,
    lastReadPages: Map<BookId, Int>,
    dailyQuote: QuoteItem,
    pagesReadToday: Int,
    minutesToday: Int,
    onNextDailyQuote: () -> Unit,
    onBookClick: (BookId) -> Unit,
    onOpenJourneyMap: () -> Unit,
    onOpenDreamInterpreter: () -> Unit,
    onOpenSettings: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    var headerVisible by remember { mutableStateOf(false) }
    var showGridMode by rememberSaveable { mutableStateOf(false) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { books.size })
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) { headerVisible = true }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        val isWideLayout = maxWidth > maxHeight || maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Header: Title + Stats + Journey Map + Grid Toggle + Settings Gear
            AnimatedVisibility(
                visible = headerVisible,
                enter = fadeIn(tween(520))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = 18.dp,
                            end = 12.dp,
                            top = if (isWideLayout) 6.dp else 10.dp,
                            bottom = 6.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        BreathingGlowText(
                            text = stringResource(R.string.app_name),
                            style = if (isWideLayout) {
                                MaterialTheme.typography.headlineMedium
                            } else {
                                MaterialTheme.typography.headlineLarge
                            },
                            glowColor = GlowBright,
                            textColor = PrimaryText,
                            textAlign = TextAlign.Start,
                            maxBlurPx = 32f
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.stats_today_format, pagesReadToday),
                                style = MaterialTheme.typography.labelSmall,
                                color = GlowSoft,
                                maxLines = 1
                            )
                            if (minutesToday > 0) {
                                Text(
                                    text = "• ${stringResource(R.string.stats_minutes_format, minutesToday)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenDreamInterpreter,
                            modifier = Modifier
                                .testTag("home_dream_button")
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = stringResource(R.string.cd_open_dream),
                                tint = GlowSoft,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = onOpenJourneyMap,
                            modifier = Modifier
                                .testTag("home_journey_button")
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = stringResource(R.string.cd_open_journey),
                                tint = GlowSoft,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = { showGridMode = !showGridMode },
                            modifier = Modifier
                                .testTag("home_layout_toggle")
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = if (showGridMode) {
                                    Icons.Rounded.ViewCarousel
                                } else {
                                    Icons.Rounded.GridView
                                },
                                contentDescription = stringResource(
                                    if (showGridMode) R.string.home_view_carousel else R.string.home_view_grid
                                ),
                                tint = PrimaryText.copy(alpha = 0.88f),
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .testTag("home_settings_button")
                                .clip(CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(R.string.cd_open_settings),
                                tint = PrimaryText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Daily Quote compact glowing card
            DailyQuoteCard(
                quote = dailyQuote,
                onAnotherClick = onNextDailyQuote,
                isCompact = isWideLayout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp)
            )

            // Main books showcase: Horizontal Carousel OR Compact Grid
            AnimatedContent(
                targetState = showGridMode,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f)) togetherWith fadeOut(tween(180))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                label = "books_layout_mode"
            ) { gridMode ->
                if (gridMode) {
                    CompactBooksGrid(
                        books = books,
                        lastReadPages = lastReadPages,
                        onBookClick = onBookClick,
                        isWideLayout = isWideLayout,
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val horizontalPeek = if (isWideLayout) 150.dp else 38.dp

                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = horizontalPeek),
                            pageSpacing = 14.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("books_horizontal_carousel")
                        ) { index ->
                            val book = books[index]
                            val savedPageIndex = (lastReadPages[book.id] ?: 0).coerceIn(0, book.pages.lastIndex)
                            val currentPageNumber = savedPageIndex + 1
                            val progressFraction = currentPageNumber.toFloat() / book.pages.size.toFloat()

                            val pageOffset = (
                                (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
                                ).absoluteValue.coerceIn(0f, 1f)
                            val scale = lerp(start = 0.91f, stop = 1.0f, fraction = 1f - pageOffset)
                            val alpha = lerp(start = 0.62f, stop = 1.0f, fraction = 1f - pageOffset)

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = if (isWideLayout) 6.dp else 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CarouselBookCard(
                                    book = book,
                                    currentPageNumber = currentPageNumber,
                                    progressFraction = progressFraction,
                                    isWideLayout = isWideLayout,
                                    onClick = { onBookClick(book.id) },
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = if (isWideLayout) 220.dp else 330.dp)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            this.alpha = alpha
                                        }
                                )
                            }
                        }

                        // Glowing indicator dots
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            books.forEachIndexed { idx, book ->
                                val isActive = idx == pagerState.currentPage
                                val dotWidth by animateDpAsState(
                                    targetValue = if (isActive) 26.dp else 8.dp,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                                    label = "carousel_dot_width"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(7.dp)
                                        .width(dotWidth)
                                        .clip(CircleShape)
                                        .background(if (isActive) book.accentColor else SubtleBorder)
                                        .clickable {
                                            coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                                        }
                                )
                            }
                        }

                        // Quick-tap book title chips
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = if (isWideLayout) 2.dp else 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        ) {
                            books.forEachIndexed { idx, book ->
                                val isActive = idx == pagerState.currentPage
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isActive) GlowDeep.copy(alpha = 0.44f) else CardMidnight.copy(alpha = 0.8f)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isActive) book.accentColor.copy(alpha = 0.72f) else SubtleBorder.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable {
                                            if (isActive) {
                                                onBookClick(book.id)
                                            } else {
                                                coroutineScope.launch { pagerState.animateScrollToPage(idx) }
                                            }
                                        }
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) PrimaryText else SecondaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyQuoteCard(
    quote: QuoteItem,
    onAnotherClick: () -> Unit,
    isCompact: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = modifier
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = GlowDeep.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        CardMidnightElevated.copy(alpha = 0.92f),
                        CardMidnight.copy(alpha = 0.94f)
                    )
                )
            )
            .border(1.dp, GlowDeep.copy(alpha = 0.52f), shape)
            .padding(
                start = 16.dp,
                end = 8.dp,
                top = if (isCompact) 8.dp else 10.dp,
                bottom = if (isCompact) 8.dp else 10.dp
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = null,
            tint = GlowBright,
            modifier = Modifier.size(18.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = stringResource(R.string.daily_quote_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlowSoft
                )
                Text(
                    text = "• ${quote.author}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ReflectionViolet.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            AnimatedContent(
                targetState = quote.text,
                transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(150)) },
                label = "daily_quote_text"
            ) { text ->
                Text(
                    text = "« $text »",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
                    color = PrimaryText.copy(alpha = 0.92f),
                    maxLines = if (isCompact) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("daily_quote_another_button")
                .clip(RoundedCornerShape(14.dp))
                .background(SubtleGlass)
                .border(1.dp, GlowBright.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                .clickable(onClick = onAnotherClick)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = stringResource(R.string.daily_quote_another),
                    tint = GlowSoft,
                    modifier = Modifier.size(16.dp)
                )
                if (!isCompact) {
                    Text(
                        text = stringResource(R.string.daily_quote_another),
                        style = MaterialTheme.typography.labelSmall,
                        color = PrimaryText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CompactBooksGrid(
    books: List<Book>,
    lastReadPages: Map<BookId, Int>,
    onBookClick: (BookId) -> Unit,
    isWideLayout: Boolean,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope
) {
    val scrollState = rememberScrollState()
    val columns = if (isWideLayout) 3 else 2
    val rows = remember(books, columns) { books.chunked(columns) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEach { rowBooks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowBooks.forEach { book ->
                    val savedPageIndex = (lastReadPages[book.id] ?: 0).coerceIn(0, book.pages.lastIndex)
                    val currentPageNumber = savedPageIndex + 1
                    val progressFraction = currentPageNumber.toFloat() / book.pages.size.toFloat()

                    CompactBookTile(
                        book = book,
                        currentPageNumber = currentPageNumber,
                        progressFraction = progressFraction,
                        onClick = { onBookClick(book.id) },
                        sharedTransitionScope = sharedTransitionScope,
                        animatedVisibilityScope = animatedVisibilityScope,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CarouselBookCard(
    book: Book,
    currentPageNumber: Int,
    progressFraction: Float,
    isWideLayout: Boolean,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "carousel_card_scale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) book.accentColor else book.accentColor.copy(alpha = 0.45f),
        animationSpec = tween(180),
        label = "carousel_card_border"
    )
    val isCompleted = currentPageNumber >= book.pages.size
    val shape = RoundedCornerShape(24.dp)

    with(sharedTransitionScope) {
        Box(
            modifier = modifier
                .scale(pressScale)
                .testTag("book_card_${book.id.name.lowercase()}")
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "book_surface_${book.id.name}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = { _, _ ->
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    },
                    clipInOverlayDuringTransition = OverlayClip(shape)
                )
                .shadow(
                    elevation = if (isPressed) 22.dp else 16.dp,
                    shape = shape,
                    ambientColor = book.accentColor.copy(alpha = 0.30f),
                    spotColor = GlowDeep.copy(alpha = 0.45f)
                )
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            CardMidnightElevated.copy(alpha = 0.96f),
                            CardMidnight.copy(alpha = 0.98f),
                            Color(0xFF0E0718)
                        )
                    )
                )
                .border(width = 1.2.dp, color = borderColor, shape = shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = book.accentColor.copy(alpha = 0.32f)),
                    onClick = onClick
                )
                .padding(horizontal = 22.dp, vertical = if (isWideLayout) 16.dp else 22.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(140.dp)
                    .align(Alignment.TopStart)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(book.accentColor.copy(alpha = 0.22f), Color.Transparent)
                        )
                    )
            )

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isWideLayout) 48.dp else 58.dp)
                            .sharedElement(
                                sharedContentState = rememberSharedContentState(key = "book_icon_${book.id.name}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        book.accentColor.copy(alpha = 0.38f),
                                        GlowDeep.copy(alpha = 0.20f)
                                    )
                                )
                            )
                            .border(1.dp, book.accentColor.copy(alpha = 0.58f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = book.icon,
                            contentDescription = stringResource(R.string.cd_book_icon, book.title),
                            tint = GlowSoft,
                            modifier = Modifier.size(if (isWideLayout) 25.dp else 30.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = book.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = PrimaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.sharedElement(
                                sharedContentState = rememberSharedContentState(key = "book_title_${book.id.name}"),
                                animatedVisibilityScope = animatedVisibilityScope
                            )
                        )
                        Text(
                            text = book.tagline,
                            style = MaterialTheme.typography.labelLarge,
                            color = GlowSoft.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = stringResource(R.string.book_completed),
                            tint = GlowBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = book.description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = PrimaryText.copy(alpha = 0.84f),
                        fontSize = if (isWideLayout) 13.sp else 15.sp
                    ),
                    maxLines = if (isWideLayout) 2 else 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlowProgressBar(
                            progress = progressFraction,
                            accentColor = book.accentColor,
                            height = 5.dp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = if (isCompleted) {
                                stringResource(R.string.book_completed)
                            } else {
                                stringResource(R.string.book_progress_format, currentPageNumber, book.pages.size)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCompleted) GlowSoft else SecondaryText
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        GlowDeep.copy(alpha = 0.72f),
                                        book.accentColor.copy(alpha = 0.62f)
                                    )
                                )
                            )
                            .border(1.dp, GlowBright.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    if (currentPageNumber > 1) R.string.book_continue else R.string.book_start
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryText
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = PrimaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun CompactBookTile(
    book: Book,
    currentPageNumber: Int,
    progressFraction: Float,
    onClick: () -> Unit,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val isCompleted = currentPageNumber >= book.pages.size

    with(sharedTransitionScope) {
        Column(
            modifier = modifier
                .heightIn(min = 148.dp)
                .testTag("book_card_${book.id.name.lowercase()}")
                .sharedBounds(
                    sharedContentState = rememberSharedContentState(key = "book_surface_${book.id.name}"),
                    animatedVisibilityScope = animatedVisibilityScope,
                    clipInOverlayDuringTransition = OverlayClip(shape)
                )
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = book.accentColor.copy(alpha = 0.2f),
                    spotColor = GlowDeep.copy(alpha = 0.35f)
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            CardMidnightElevated.copy(alpha = 0.94f),
                            CardMidnight.copy(alpha = 0.96f)
                        )
                    )
                )
                .border(1.dp, SubtleBorder.copy(alpha = 0.8f), shape)
                .clickable(
                    indication = ripple(color = book.accentColor.copy(alpha = 0.3f)),
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = onClick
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
                        .size(42.dp)
                        .sharedElement(
                            sharedContentState = rememberSharedContentState(key = "book_icon_${book.id.name}"),
                            animatedVisibilityScope = animatedVisibilityScope
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(book.accentColor.copy(alpha = 0.22f))
                        .border(1.dp, book.accentColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = book.icon,
                        contentDescription = stringResource(R.string.cd_book_icon, book.title),
                        tint = GlowSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = if (isCompleted) {
                        stringResource(R.string.book_completed)
                    } else {
                        stringResource(R.string.book_progress_format, currentPageNumber, book.pages.size)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCompleted) GlowSoft else SecondaryText
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.sharedElement(
                        sharedContentState = rememberSharedContentState(key = "book_title_${book.id.name}"),
                        animatedVisibilityScope = animatedVisibilityScope
                    )
                )
                Text(
                    text = book.tagline,
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            GlowProgressBar(
                progress = progressFraction,
                accentColor = book.accentColor,
                height = 4.dp
            )
        }
    }
}
