// شاشة البحث الذكي المحلي (debounce 300ms + LazyColumn + بحث عبر كل الأقسام) — همس الظلال
package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.animeQuotes
import com.example.data.content.books
import com.example.data.content.dreamSymbols
import com.example.data.content.phrases
import com.example.data.content.realQuotes
import com.example.data.model.BookId
import com.example.ui.components.BreathingGlowText
import com.example.ui.components.CosmicBackdrop
import com.example.ui.theme.CardMidnight
import com.example.ui.theme.CardMidnightElevated
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ReflectionViolet
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.ui.viewmodel.MainTab
import kotlinx.coroutines.delay

private enum class SearchCategory(val labelRes: Int?) {
    ALL(null),
    BOOK(R.string.search_cat_book),
    PHRASE(R.string.search_cat_phrase),
    FIGURE(R.string.search_cat_figure),
    ANIME(R.string.search_cat_anime),
    DREAM(R.string.search_cat_dream)
}

private data class LocalSearchResult(
    val key: String,
    val category: SearchCategory,
    val title: String,
    val snippet: String,
    val subtitle: String?,
    val bookId: BookId? = null,
    val pageIndex: Int? = null,
    val quoteTab: MainTab? = null,
    val quoteIndex: Int? = null
)

private val SearchCardShape = RoundedCornerShape(20.dp)
private val SearchChipShape = RoundedCornerShape(14.dp)

@Composable
fun SearchScreen(
    initialQuery: String,
    onOpenBookPage: (BookId, Int) -> Unit,
    onOpenQuoteItem: (MainTab, Int) -> Unit,
    onOpenDreamInterpreter: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var query by rememberSaveable { mutableStateOf(initialQuery) }
    var debouncedQuery by rememberSaveable { mutableStateOf(initialQuery) }
    var selectedCategory by remember { mutableStateOf(SearchCategory.ALL) }

    // debounce 300ms لتحقيق بحث سلس بدون تقطيع أثناء الكتابة
    LaunchedEffect(query) {
        delay(300L)
        debouncedQuery = query.trim()
    }

    val results = remember(debouncedQuery, selectedCategory) {
        if (debouncedQuery.length < 2) {
            emptyList()
        } else {
            val q = debouncedQuery.lowercase()
            buildList {
                if (selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.BOOK) {
                    books.forEach { book ->
                        if (book.title.lowercase().contains(q) || book.description.lowercase().contains(q)) {
                            add(
                                LocalSearchResult(
                                    key = "book_title_${book.id.name}",
                                    category = SearchCategory.BOOK,
                                    title = book.title,
                                    snippet = book.description,
                                    subtitle = book.tagline,
                                    bookId = book.id,
                                    pageIndex = 0
                                )
                            )
                        }
                        var addedFromBook = 0
                        for (i in book.pages.indices) {
                            if (addedFromBook >= 6) break
                            val p = book.pages[i]
                            if (p.title.lowercase().contains(q) ||
                                p.body.lowercase().contains(q) ||
                                p.reflection.lowercase().contains(q)
                            ) {
                                add(
                                    LocalSearchResult(
                                        key = "book_${book.id.name}_$i",
                                        category = SearchCategory.BOOK,
                                        title = "${book.title} • ${p.title}",
                                        snippet = p.reflection,
                                        subtitle = "صفحة ${p.number}",
                                        bookId = book.id,
                                        pageIndex = i
                                    )
                                )
                                addedFromBook++
                            }
                        }
                    }
                }

                if (selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.PHRASE) {
                    var count = 0
                    for (i in phrases.indices) {
                        if (count >= 40) break
                        val item = phrases[i]
                        if (item.text.lowercase().contains(q)) {
                            add(
                                LocalSearchResult(
                                    key = "phrase_${item.id}",
                                    category = SearchCategory.PHRASE,
                                    title = "عبارة #${item.id}",
                                    snippet = item.text,
                                    subtitle = item.author,
                                    quoteTab = MainTab.QUOTES,
                                    quoteIndex = i
                                )
                            )
                            count++
                        }
                    }
                }

                if (selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.FIGURE) {
                    var count = 0
                    for (i in realQuotes.indices) {
                        if (count >= 40) break
                        val item = realQuotes[i]
                        if (item.text.lowercase().contains(q) || item.author.lowercase().contains(q)) {
                            add(
                                LocalSearchResult(
                                    key = "figure_${item.id}",
                                    category = SearchCategory.FIGURE,
                                    title = item.author,
                                    snippet = item.text,
                                    subtitle = item.source,
                                    quoteTab = MainTab.REAL_FIGURES,
                                    quoteIndex = i
                                )
                            )
                            count++
                        }
                    }
                }

                if (selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.ANIME) {
                    var count = 0
                    for (i in animeQuotes.indices) {
                        if (count >= 40) break
                        val item = animeQuotes[i]
                        if (item.text.lowercase().contains(q) ||
                            item.author.lowercase().contains(q) ||
                            (item.source?.lowercase()?.contains(q) == true)
                        ) {
                            add(
                                LocalSearchResult(
                                    key = "anime_${item.id}",
                                    category = SearchCategory.ANIME,
                                    title = item.author,
                                    snippet = item.text,
                                    subtitle = item.source,
                                    quoteTab = MainTab.ANIME,
                                    quoteIndex = i
                                )
                            )
                            count++
                        }
                    }
                }

                if (selectedCategory == SearchCategory.ALL || selectedCategory == SearchCategory.DREAM) {
                    var count = 0
                    for (i in dreamSymbols.indices) {
                        if (count >= 30) break
                        val sym = dreamSymbols[i]
                        if (sym.title.lowercase().contains(q) ||
                            sym.interpretation.lowercase().contains(q) ||
                            sym.keywords.any { it.lowercase().contains(q) }
                        ) {
                            add(
                                LocalSearchResult(
                                    key = "dream_${sym.id}",
                                    category = SearchCategory.DREAM,
                                    title = sym.title,
                                    snippet = sym.interpretation,
                                    subtitle = sym.reflection
                                )
                            )
                            count++
                        }
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp, bottom = navBottom + 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("search_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = PrimaryText
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    BreathingGlowText(
                        text = stringResource(R.string.search_title),
                        style = MaterialTheme.typography.headlineMedium,
                        glowColor = GlowBright,
                        textColor = PrimaryText,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = stringResource(R.string.search_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        color = SecondaryText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GlowSoft
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.cd_clear_search),
                                tint = SecondaryText
                            )
                        }
                    }
                },
                shape = SearchCardShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText,
                    focusedContainerColor = CardMidnightElevated,
                    unfocusedContainerColor = CardMidnight,
                    focusedBorderColor = GlowBright,
                    unfocusedBorderColor = SubtleBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .testTag("search_input_field")
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = SearchCategory.entries,
                    key = { it.name }
                ) { cat ->
                    val selected = cat == selectedCategory
                    val label = if (cat.labelRes == null) "الكل" else stringResource(cat.labelRes)
                    Box(
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(SearchChipShape)
                            .background(if (selected) GlowDeep.copy(alpha = 0.65f) else CardMidnight)
                            .border(
                                width = 1.dp,
                                color = if (selected) GlowBright else SubtleBorder,
                                shape = SearchChipShape
                            )
                            .clickable { selectedCategory = cat }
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
            }

            if (debouncedQuery.length < 2) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.search_empty_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            } else if (results.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.search_no_results),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.search_results_count, results.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = GlowSoft,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("search_results_list"),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        items = results,
                        key = { it.key }
                    ) { result ->
                        val badgeLabel = result.category.labelRes?.let { stringResource(it) } ?: ""
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(SearchCardShape)
                                .background(CardMidnightElevated)
                                .border(1.dp, SubtleBorder, SearchCardShape)
                                .clickable {
                                    when {
                                        result.bookId != null && result.pageIndex != null ->
                                            onOpenBookPage(result.bookId, result.pageIndex)
                                        result.quoteTab != null && result.quoteIndex != null ->
                                            onOpenQuoteItem(result.quoteTab, result.quoteIndex)
                                        result.category == SearchCategory.DREAM ->
                                            onOpenDreamInterpreter()
                                    }
                                }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = result.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PrimaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(SearchChipShape)
                                        .background(GlowDeep.copy(alpha = 0.34f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = badgeLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GlowSoft
                                    )
                                }
                            }
                            Text(
                                text = result.snippet,
                                style = MaterialTheme.typography.bodySmall,
                                color = ReflectionViolet.copy(alpha = 0.9f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!result.subtitle.isNullOrBlank()) {
                                Text(
                                    text = result.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SecondaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
