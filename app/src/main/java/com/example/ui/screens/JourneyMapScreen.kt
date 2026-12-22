// شاشة رحلة الظلال (خريطة التقدم) عبر LazyVerticalGrid محسّنة — همس الظلال
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Book
import com.example.data.model.BookId
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.components.GlowProgressBar
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder

private val JourneyCardShape = RoundedCornerShape(24.dp)
private val JourneyDoneBrush = Brush.verticalGradient(listOf(Color(0xFF2B1445), CardMidnightElevated))
private val JourneyNormalBrush = Brush.verticalGradient(listOf(CardMidnightElevated, CardMidnight))

@Composable
fun JourneyMapScreen(
    books: List<Book>,
    lastReadPages: Map<BookId, Int>,
    onBookClick: (BookId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val stableBooks = remember(books) { books }
    val gridState = rememberSaveable(saver = LazyGridState.Saver) { LazyGridState() }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val completedCount by remember(stableBooks, lastReadPages) {
        derivedStateOf {
            stableBooks.count { ((lastReadPages[it.id] ?: 0) + 1) >= it.pages.size }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = statusTop + 6.dp, bottom = navBottom + 12.dp)
        ) {
            val columns = if (maxWidth > maxHeight || maxWidth >= 600.dp) 3 else 2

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
                        modifier = Modifier.testTag("journey_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = PrimaryText
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        BreathingGlowText(
                            text = stringResource(R.string.journey_title),
                            style = MaterialTheme.typography.headlineMedium,
                            glowColor = GlowBright,
                            textColor = PrimaryText,
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = stringResource(R.string.journey_subtitle),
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
                            .border(1.dp, GlowDeep.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.journey_progress_summary, completedCount, stableBooks.size),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlowSoft
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("journey_grid")
                ) {
                    itemsIndexed(
                        items = stableBooks,
                        key = { _, book -> book.id.name }
                    ) { index, book ->
                        val pageNum = (lastReadPages[book.id] ?: 0) + 1
                        val isDone = pageNum >= book.pages.size
                        val progress = pageNum.toFloat() / book.pages.size.toFloat()

                        JourneyIslandCard(
                            orderNumber = index + 1,
                            book = book,
                            pageNum = pageNum,
                            isDone = isDone,
                            progress = progress,
                            onClick = { onBookClick(book.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JourneyIslandCard(
    orderNumber: Int,
    book: Book,
    pageNum: Int,
    isDone: Boolean,
    progress: Float,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 166.dp)
            .clip(JourneyCardShape)
            .background(if (isDone) JourneyDoneBrush else JourneyNormalBrush)
            .border(
                width = if (isDone) 1.4.dp else 1.dp,
                color = if (isDone) GlowBright else SubtleBorder,
                shape = JourneyCardShape
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (isDone) GlowBright.copy(alpha = 0.28f) else CardMidnight)
                    .border(
                        width = 1.dp,
                        color = if (isDone) GlowSoft else book.accentColor.copy(alpha = 0.55f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isDone) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = stringResource(R.string.book_completed),
                        tint = GlowSoft,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "$orderNumber",
                        style = MaterialTheme.typography.labelLarge,
                        color = GlowSoft
                    )
                }
            }

            Text(
                text = if (isDone) {
                    stringResource(R.string.book_completed)
                } else {
                    stringResource(R.string.book_progress_format, pageNum, book.pages.size)
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (isDone) GlowSoft else SecondaryText
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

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
                style = MaterialTheme.typography.bodySmall,
                color = SecondaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        GlowProgressBar(
            progress = progress,
            accentColor = if (isDone) GlowBright else book.accentColor,
            height = 4.dp
        )
    }
}
