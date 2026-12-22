// الشاشة الرئيسية — المرحلة الثالثة (بحث محلي + تحدي القراءة + بطاقة الظل + المذكرات + 11 كتاباً)
package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.content.CategorizedQuote
import com.example.data.content.books as defaultBooks
import com.example.data.model.AppFont
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.data.model.FavoriteItem
import com.example.data.model.QuoteItem
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.utils.ShareImageHelper

// ثوابت خارج الـ Composable لتفادي تخصيص الكائنات داخل حلقات LazyVerticalGrid
private val HomeCardShape = RoundedCornerShape(24.dp)
private val DailyCardShape = RoundedCornerShape(20.dp)
private val HomeBadgeShape = RoundedCornerShape(14.dp)
private val HomeCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight, Color(0xFF0E0718))
)
private val DailyCardBrush = Brush.horizontalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight)
)

@Composable
fun HomeScreen(
    books: List<Book>,
    lastReadPages: Map<BookId, Int>,
    dailyQuote: QuoteItem,
    pagesReadToday: Int,
    dailyGoalPages: Int,
    minutesToday: Int,
    randomPopupQuote: CategorizedQuote?,
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    onNextDailyQuote: () -> Unit,
    onOpenRandomPopupQuote: () -> Unit,
    onDismissRandomPopupQuote: () -> Unit,
    onToggleFavorite: (FavoriteItem) -> Unit,
    onBookClick: (BookId) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDailyCard: () -> Unit,
    onOpenJournal: () -> Unit,
    onOpenJourneyMap: () -> Unit,
    onOpenDreamInterpreter: () -> Unit,
    onOpenAchievements: () -> Unit,
    onOpenSettings: () -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    val RandomButtonBrush = remember(GlowDeep, GlowBright) {
        Brush.horizontalGradient(colors = listOf(GlowDeep, GlowBright))
    }
    val stableBooks = remember(books) { if (books.isEmpty()) defaultBooks else books }
    val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }

    val completedBooksCount by remember(stableBooks, lastReadPages) {
        derivedStateOf {
            stableBooks.count { ((lastReadPages[it.id] ?: 0) + 1) >= it.pages.size }
        }
    }
    val goalProgress by remember(pagesReadToday, dailyGoalPages) {
        derivedStateOf {
            if (dailyGoalPages <= 0) 0f else (pagesReadToday.toFloat() / dailyGoalPages.toFloat()).coerceIn(0f, 1f)
        }
    }
    val goalCompleted by remember(pagesReadToday, dailyGoalPages) {
        derivedStateOf { pagesReadToday >= dailyGoalPages && dailyGoalPages > 0 }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        val isWideLayout = maxWidth > maxHeight || maxWidth >= 600.dp
        val columns = if (isWideLayout) 3 else 2

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 980.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // الشريط العلوي: العنوان + الإحصاء السريع + الأزرار
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 10.dp, top = 10.dp, bottom = 6.dp),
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
                        textAlign = TextAlign.Start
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
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenAchievements,
                        modifier = Modifier
                            .testTag("home_achievements_button")
                            .clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = stringResource(R.string.cd_open_achievements),
                            tint = GlowBright,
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

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                state = gridState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("books_lazy_grid")
            ) {
                item(
                    key = "home_phase3_header",
                    span = { GridItemSpan(maxLineSpan) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // شريط البحث الذكي المحلي
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("home_search_bar")
                                .clip(DailyCardShape)
                                .background(CardMidnightElevated)
                                .border(1.dp, SubtleBorder, DailyCardShape)
                                .clickable(onClick = onOpenSearch)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.cd_open_search),
                                tint = GlowSoft,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // بطاقة تحدي القراءة اليومي
                        DailyChallengeCard(
                            pagesReadToday = pagesReadToday,
                            dailyGoalPages = dailyGoalPages,
                            progress = goalProgress,
                            completed = goalCompleted
                        )

                        // اختصارات سريعة: بطاقة الظل، مذكرات الظل، مفسر الأحلام
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            QuickShortcutTile(
                                icon = Icons.Rounded.NightsStay,
                                label = stringResource(R.string.nav_daily_card),
                                tag = "home_quick_daily_card",
                                onClick = onOpenDailyCard,
                                modifier = Modifier.weight(1f)
                            )
                            QuickShortcutTile(
                                icon = Icons.Rounded.EditNote,
                                label = "المذكرات",
                                tag = "home_quick_journal",
                                onClick = onOpenJournal,
                                modifier = Modifier.weight(1f)
                            )
                            QuickShortcutTile(
                                icon = Icons.Rounded.Psychology,
                                label = "الأحلام",
                                tag = "home_quick_dreams",
                                onClick = onOpenDreamInterpreter,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // اقتباس اليوم المدمج
                        DailyQuoteCompactCard(
                            quote = dailyQuote,
                            onAnotherClick = onNextDailyQuote
                        )

                        // زر اقتباس عشوائي من كل الأقسام (1700 اقتباس) + عداد الكتب المكتملة
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("home_random_quote_popup_button")
                                    .shadow(
                                        elevation = 10.dp,
                                        shape = DailyCardShape,
                                        ambientColor = GlowBright.copy(alpha = 0.45f)
                                    )
                                    .clip(DailyCardShape)
                                    .background(RandomButtonBrush)
                                    .border(1.dp, GlowSoft.copy(alpha = 0.65f), DailyCardShape)
                                    .clickable(onClick = onOpenRandomPopupQuote)
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shuffle,
                                        contentDescription = null,
                                        tint = PrimaryText,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.btn_random_quote_popup),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PrimaryText
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(DailyCardShape)
                                    .background(CardMidnightElevated)
                                    .border(1.dp, SubtleBorder, DailyCardShape)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.stats_books_value,
                                        completedBooksCount,
                                        stableBooks.size
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GlowSoft
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.home_subtitle),
                            style = MaterialTheme.typography.labelMedium,
                            color = SecondaryText,
                            modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                        )
                    }
                }

                // بطاقات الكتب الأحد عشر (550 صفحة)
                items(
                    items = stableBooks,
                    key = { it.id.name }
                ) { book ->
                    val savedPageIndex = (lastReadPages[book.id] ?: 0).coerceIn(0, book.pages.lastIndex)
                    val currentPageNumber = savedPageIndex + 1
                    val progressFraction = currentPageNumber.toFloat() / book.pages.size.toFloat()

                    HomeBookGridCard(
                        book = book,
                        currentPageNumber = currentPageNumber,
                        progressFraction = progressFraction,
                        onClick = { onBookClick(book.id) }
                    )
                }
            }
        }
    }

    if (randomPopupQuote != null) {
        val favId = "${randomPopupQuote.type.storageValue}_${randomPopupQuote.quote.id}"
        val isFav = favId in favoriteIds
        RandomQuotePopupDialog(
            item = randomPopupQuote,
            isFavorite = isFav,
            selectedFont = selectedFont,
            onAnother = onOpenRandomPopupQuote,
            onToggleFavorite = {
                onToggleFavorite(
                    FavoriteItem(
                        id = favId,
                        type = randomPopupQuote.type,
                        title = randomPopupQuote.quote.source ?: randomPopupQuote.sectionLabel,
                        body = randomPopupQuote.quote.text,
                        secondary = randomPopupQuote.quote.author
                    )
                )
            },
            onDismiss = onDismissRandomPopupQuote
        )
    }
}

@Composable
private fun DailyChallengeCard(
    pagesReadToday: Int,
    dailyGoalPages: Int,
    progress: Float,
    completed: Boolean
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DailyCardShape)
            .background(DailyCardBrush)
            .border(
                width = 1.dp,
                color = if (completed) GlowBright else GlowDeep.copy(alpha = 0.5f),
                shape = DailyCardShape
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.Flag,
                    contentDescription = null,
                    tint = if (completed) GlowBright else GlowSoft,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = stringResource(R.string.challenge_progress_format, pagesReadToday, dailyGoalPages),
                    style = MaterialTheme.typography.labelLarge,
                    color = PrimaryText
                )
            }
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = GlowSoft
            )
        }
        GlowProgressBar(
            progress = progress,
            accentColor = if (completed) GlowBright else GlowSoft,
            height = 6.dp
        )
        if (completed) {
            Text(
                text = stringResource(R.string.challenge_completed_message),
                style = MaterialTheme.typography.labelSmall,
                color = ReflectionViolet
            )
        }
    }
}

@Composable
private fun QuickShortcutTile(
    icon: ImageVector,
    label: String,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = LocalThemeColors.current
    val GlowSoft = themeColors.glowSoft
    val SubtleBorder = themeColors.subtleBorder
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(tag)
            .clip(HomeBadgeShape)
            .background(CardMidnightElevated)
            .border(1.dp, SubtleBorder, HomeBadgeShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GlowSoft,
            modifier = Modifier.size(17.dp)
        )
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelMedium,
            color = PrimaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DailyQuoteCompactCard(
    quote: QuoteItem,
    onAnotherClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection
    val SubtleGlass = themeColors.subtleGlass
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DailyCardShape)
            .background(DailyCardBrush)
            .border(1.dp, GlowDeep.copy(alpha = 0.55f), DailyCardShape)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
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
            Text(
                text = "« ${quote.text} »",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 19.sp),
                color = PrimaryText.copy(alpha = 0.92f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(
            onClick = onAnotherClick,
            modifier = Modifier
                .testTag("daily_quote_another_button")
                .clip(CircleShape)
                .background(SubtleGlass)
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.daily_quote_another),
                tint = GlowSoft,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HomeBookGridCard(
    book: Book,
    currentPageNumber: Int,
    progressFraction: Float,
    onClick: () -> Unit
) {
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowSoft = themeColors.glowSoft
    val isCompleted = currentPageNumber >= book.pages.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 190.dp)
            .testTag("book_card_${book.id.name.lowercase()}")
            .clip(HomeCardShape)
            .background(HomeCardBrush)
            .border(
                width = 1.dp,
                color = if (isCompleted) GlowBright else GlowBright.copy(alpha = 0.40f),
                shape = HomeCardShape
            )
            .clickable(onClick = onClick)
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
                    .clip(HomeBadgeShape)
                    .background(GlowBright.copy(alpha = 0.20f))
                    .border(1.dp, GlowBright.copy(alpha = 0.48f), HomeBadgeShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = book.icon,
                    contentDescription = stringResource(R.string.cd_book_icon, book.title),
                    tint = GlowSoft,
                    modifier = Modifier.size(22.dp)
                )
            }

            if (isCompleted) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = stringResource(R.string.book_completed),
                    tint = GlowBright,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(
                    text = stringResource(R.string.book_progress_format, currentPageNumber, book.pages.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = SecondaryText
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleMedium,
                color = PrimaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = book.tagline,
                style = MaterialTheme.typography.labelSmall,
                color = GlowSoft.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = book.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                color = SecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GlowProgressBar(
                progress = progressFraction,
                accentColor = GlowBright,
                height = 4.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        if (isCompleted) R.string.book_completed
                        else if (currentPageNumber > 1) R.string.book_continue
                        else R.string.book_start
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlowSoft
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = GlowSoft,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun RandomQuotePopupDialog(
    item: CategorizedQuote,
    isFavorite: Boolean,
    selectedFont: AppFont,
    onAnother: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val themeColors = LocalThemeColors.current
    val GlowBright = themeColors.glowBright
    val GlowDeep = themeColors.glowDeep
    val GlowSoft = themeColors.glowSoft
    val ReflectionViolet = themeColors.reflection
    val SubtleBorder = themeColors.subtleBorder
    val SubtleGlass = themeColors.subtleGlass
    val RandomButtonBrush = remember(GlowDeep, GlowBright) {
        Brush.horizontalGradient(colors = listOf(GlowDeep, GlowBright))
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(HomeCardShape)
                .background(HomeCardBrush)
                .border(1.2.dp, GlowBright.copy(alpha = 0.65f), HomeCardShape)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(HomeBadgeShape)
                        .background(GlowDeep.copy(alpha = 0.34f))
                        .border(1.dp, GlowBright.copy(alpha = 0.45f), HomeBadgeShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.sectionLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.random_quote_close),
                        tint = SecondaryText
                    )
                }
            }

            Text(
                text = "« ${item.quote.text} »",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 19.sp,
                    lineHeight = 32.sp
                ),
                color = PrimaryText,
                textAlign = TextAlign.Center
            )

            Text(
                text = buildString {
                    append(item.quote.author)
                    if (!item.quote.source.isNullOrBlank()) {
                        append(" • ")
                        append(item.quote.source)
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = ReflectionViolet,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) GlowBright else SecondaryText
                    )
                }

                IconButton(
                    onClick = {
                        val ok = ShareImageHelper.shareStyledCard(
                            context = context,
                            title = item.quote.source ?: item.sectionLabel,
                            body = item.quote.text,
                            footer = item.quote.author,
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
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.cd_share_image),
                        tint = GlowSoft
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clip(DailyCardShape)
                        .background(RandomButtonBrush)
                        .border(1.dp, GlowSoft.copy(alpha = 0.65f), DailyCardShape)
                        .clickable(onClick = onAnother)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            tint = PrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.btn_new_quote),
                            style = MaterialTheme.typography.labelLarge,
                            color = PrimaryText
                        )
                    }
                }
            }
        }
    }
}
