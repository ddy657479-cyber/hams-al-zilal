package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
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

@Composable
fun JourneyMapScreen(
    books: List<Book>,
    lastReadPages: Map<BookId, Int>,
    onBookClick: (BookId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val completedCount = books.count { ((lastReadPages[it.id] ?: 0) + 1) >= it.pages.size }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp, bottom = navBottom + 12.dp)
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
                        textAlign = TextAlign.Start,
                        maxBlurPx = 26f
                    )
                    Text(
                        text = stringResource(R.string.journey_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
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
                        text = stringResource(R.string.journey_progress_summary, completedCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                itemsIndexed(books, key = { _, b -> b.id.name }) { index, book ->
                    val pageNum = (lastReadPages[book.id] ?: 0) + 1
                    val isDone = pageNum >= book.pages.size
                    val progress = pageNum.toFloat() / book.pages.size.toFloat()
                    val shape = RoundedCornerShape(24.dp)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Mystical island node & glowing vertical constellation path
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(116.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width * 0.5f
                                val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                if (index > 0) {
                                    drawLine(
                                        color = if (isDone) GlowBright else GlowDeep.copy(alpha = 0.6f),
                                        start = Offset(cx, 0f),
                                        end = Offset(cx, size.height * 0.5f),
                                        strokeWidth = 4f,
                                        pathEffect = dash
                                    )
                                }
                                if (index < books.lastIndex) {
                                    drawLine(
                                        color = GlowDeep.copy(alpha = 0.55f),
                                        start = Offset(cx, size.height * 0.5f),
                                        end = Offset(cx, size.height),
                                        strokeWidth = 4f,
                                        pathEffect = dash
                                    )
                                }
                                if (isDone) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(GlowBright.copy(alpha = 0.55f), Color.Transparent),
                                            center = Offset(cx, size.height * 0.5f),
                                            radius = 30.dp.toPx()
                                        ),
                                        radius = 30.dp.toPx(),
                                        center = Offset(cx, size.height * 0.5f)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDone) {
                                            Brush.radialGradient(listOf(GlowBright, GlowDeep))
                                        } else {
                                            Brush.radialGradient(listOf(CardMidnightElevated, CardMidnight))
                                        }
                                    )
                                    .border(
                                        width = if (isDone) 2.dp else 1.2.dp,
                                        color = if (isDone) GlowSoft else book.accentColor.copy(alpha = 0.55f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isDone) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = stringResource(R.string.book_completed),
                                        tint = PrimaryText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                } else {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = GlowSoft
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Island portal card
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp)
                                .shadow(
                                    elevation = if (isDone) 18.dp else 10.dp,
                                    shape = shape,
                                    ambientColor = if (isDone) GlowBright.copy(alpha = 0.45f) else GlowDeep.copy(alpha = 0.25f)
                                )
                                .clip(shape)
                                .background(
                                    if (isDone) {
                                        Brush.linearGradient(listOf(Color(0xFF2B1445), CardMidnightElevated))
                                    } else {
                                        Brush.linearGradient(listOf(CardMidnightElevated, CardMidnight))
                                    }
                                )
                                .border(
                                    width = if (isDone) 1.5.dp else 1.dp,
                                    color = if (isDone) GlowBright else SubtleBorder,
                                    shape = shape
                                )
                                .clickable { onBookClick(book.id) }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = book.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = PrimaryText
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isDone) GlowBright.copy(alpha = 0.28f) else CardMidnight
                                            )
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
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
                                }
                                Text(
                                    text = book.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                GlowProgressBar(
                                    progress = progress,
                                    accentColor = if (isDone) GlowBright else book.accentColor,
                                    height = 4.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
