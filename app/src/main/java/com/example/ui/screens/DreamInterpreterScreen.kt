// شاشة مفسر الأحلام (100 رمز مدمج بدون إنترنت + LazyColumn محسّن + حفظ الإحصائيات) — همس الظلال
package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.DreamSearchMatch
import com.example.data.content.DreamSymbol
import com.example.data.content.DreamSymbolsDictionary
import com.example.data.content.dreamSymbols as allDreamSymbols
import com.example.data.model.AppFont
import com.example.data.model.FavoriteItem
import com.example.data.model.FavoriteType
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
import com.example.ui.theme.SubtleGlass
import com.example.utils.ShareImageHelper

private val DreamCardShape = RoundedCornerShape(24.dp)
private val DreamFieldShape = RoundedCornerShape(20.dp)
private val DreamBadgeShape = RoundedCornerShape(12.dp)
private val DreamReflectionShape = RoundedCornerShape(16.dp)
private val DreamCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight)
)
private val DreamActionBrush = Brush.horizontalGradient(
    colors = listOf(GlowDeep, GlowBright)
)

@Composable
fun DreamInterpreterScreen(
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    fontScale: Float,
    onToggleFavorite: (FavoriteItem) -> Unit,
    onDreamInterpreted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // تثبيت قاموس الـ 900 رمز عبر remember
    val symbolPool = remember { allDreamSymbols }
    val listState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }

    var dreamInput by rememberSaveable { mutableStateOf("") }
    var hasAnalyzed by rememberSaveable { mutableStateOf(false) }
    var matchedResults by remember { mutableStateOf<List<DreamSearchMatch>>(emptyList()) }
    var suggestedSymbols by remember { mutableStateOf<List<DreamSymbol>>(emptyList()) }
    val matchedCount by remember { derivedStateOf { matchedResults.size } }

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
                    modifier = Modifier.testTag("dream_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_button),
                        tint = PrimaryText
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = null,
                    tint = GlowSoft,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    BreathingGlowText(
                        text = stringResource(R.string.dream_title),
                        style = MaterialTheme.typography.headlineMedium,
                        glowColor = GlowBright,
                        textColor = PrimaryText,
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = "${stringResource(R.string.dream_subtitle)} • ${symbolPool.size} رمز",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("dream_content_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "dream_input_card") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(DreamCardShape)
                            .background(DreamCardBrush)
                            .border(1.dp, GlowDeep.copy(alpha = 0.65f), DreamCardShape)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        OutlinedTextField(
                            value = dreamInput,
                            onValueChange = { dreamInput = it },
                            label = {
                                Text(
                                    text = stringResource(R.string.dream_input_label),
                                    color = GlowSoft
                                )
                            },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.dream_input_placeholder),
                                    color = SecondaryText.copy(alpha = 0.72f)
                                )
                            },
                            minLines = 4,
                            maxLines = 8,
                            shape = DreamFieldShape,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GlowBright,
                                unfocusedBorderColor = SubtleBorder,
                                focusedTextColor = PrimaryText,
                                unfocusedTextColor = PrimaryText,
                                cursorColor = GlowBright,
                                focusedContainerColor = Color(0x660A0612),
                                unfocusedContainerColor = Color(0x440A0612)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 132.dp)
                                .testTag("dream_input_field")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val canInterpret = dreamInput.isNotBlank()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 52.dp)
                                    .testTag("dream_interpret_button")
                                    .clip(DreamFieldShape)
                                    .background(if (canInterpret) DreamActionBrush else DreamCardBrush)
                                    .border(
                                        width = 1.dp,
                                        color = if (canInterpret) GlowSoft.copy(alpha = 0.72f) else SubtleBorder,
                                        shape = DreamFieldShape
                                    )
                                    .clickable(enabled = canInterpret) {
                                        keyboardController?.hide()
                                        val analysis = DreamSymbolsDictionary.analyzeDreamDetailed(dreamInput, symbolPool)
                                        matchedResults = analysis.matches
                                        suggestedSymbols = analysis.suggestions
                                        hasAnalyzed = true
                                        onDreamInterpreted()
                                    }
                                    .padding(horizontal = 20.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = if (canInterpret) PrimaryText else SecondaryText.copy(alpha = 0.5f),
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.dream_interpret_button),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (canInterpret) PrimaryText else SecondaryText.copy(alpha = 0.5f)
                                    )
                                }
                            }

                            if (dreamInput.isNotBlank() || hasAnalyzed) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("dream_new_button")
                                        .clip(DreamFieldShape)
                                        .background(SubtleGlass)
                                        .border(1.dp, GlowDeep.copy(alpha = 0.7f), DreamFieldShape)
                                        .clickable {
                                            dreamInput = ""
                                            matchedResults = emptyList()
                                            suggestedSymbols = emptyList()
                                            hasAnalyzed = false
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = stringResource(R.string.dream_new_button),
                                            tint = GlowSoft,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.dream_new_button),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PrimaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (hasAnalyzed && matchedCount == 0) {
                    item(key = "dream_empty_result") {
                        @OptIn(ExperimentalLayoutApi::class)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(DreamCardShape)
                                .background(DreamCardBrush)
                                .border(1.dp, SubtleBorder, DreamCardShape)
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = null,
                                tint = GlowSoft.copy(alpha = 0.78f),
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = stringResource(R.string.dream_no_symbols_found),
                                style = MaterialTheme.typography.titleMedium,
                                color = PrimaryText,
                                textAlign = TextAlign.Center
                            )
                            if (suggestedSymbols.isNotEmpty()) {
                                Text(
                                    text = stringResource(R.string.dream_no_match_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                    textAlign = TextAlign.Center
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                        .testTag("dream_suggestions_row")
                                ) {
                                    suggestedSymbols.forEach { suggestion ->
                                        Box(
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .clip(DreamBadgeShape)
                                                .background(GlowDeep.copy(alpha = 0.30f))
                                                .border(1.dp, GlowBright.copy(alpha = 0.45f), DreamBadgeShape)
                                                .clickable {
                                                    dreamInput = suggestion.title
                                                    matchedResults = listOf(DreamSearchMatch(suggestion, 12, 1))
                                                    suggestedSymbols = emptyList()
                                                    hasAnalyzed = true
                                                    onDreamInterpreted()
                                                }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = suggestion.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GlowSoft
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (hasAnalyzed && matchedCount > 0) {
                    item(key = "dream_results_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.dream_results_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = GlowSoft
                            )
                            Box(
                                modifier = Modifier
                                    .clip(DreamBadgeShape)
                                    .background(GlowDeep.copy(alpha = 0.28f))
                                    .border(1.dp, GlowBright.copy(alpha = 0.35f), DreamBadgeShape)
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.dream_results_count, matchedCount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryText
                                )
                            }
                        }
                    }

                    items(
                        items = matchedResults,
                        key = { it.symbol.id }
                    ) { match ->
                        val symbol = match.symbol
                        val favId = "dream_${symbol.id}"
                        val isFav = favId in favoriteIds

                        DreamSymbolCard(
                            symbol = symbol,
                            hitCount = match.hitCount,
                            isFavorite = isFav,
                            fontScale = fontScale,
                            onToggleFavorite = {
                                onToggleFavorite(
                                    FavoriteItem(
                                        id = favId,
                                        type = FavoriteType.DREAM,
                                        title = "رمز الحلم: ${symbol.title}",
                                        body = symbol.interpretation,
                                        secondary = "« ${symbol.reflection} »"
                                    )
                                )
                            },
                            onShare = {
                                val ok = ShareImageHelper.shareStyledCard(
                                    context = context,
                                    title = "مفسر الأحلام • ${symbol.title}",
                                    body = symbol.interpretation,
                                    footer = symbol.reflection,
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
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DreamSymbolCard(
    symbol: DreamSymbol,
    hitCount: Int,
    isFavorite: Boolean,
    fontScale: Float,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(DreamCardShape)
            .background(DreamCardBrush)
            .border(1.dp, GlowBright.copy(alpha = 0.42f), DreamCardShape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(DreamBadgeShape)
                        .background(GlowDeep.copy(alpha = 0.34f))
                        .border(1.dp, GlowBright.copy(alpha = 0.45f), DreamBadgeShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (hitCount > 1) {
                            stringResource(R.string.dream_match_hits_format, hitCount)
                        } else {
                            stringResource(R.string.dream_symbol_badge)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = GlowSoft
                    )
                }
                Text(
                    text = symbol.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PrimaryText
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
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        contentDescription = stringResource(R.string.cd_favorite_toggle),
                        tint = if (isFavorite) GlowBright else SecondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Text(
            text = symbol.interpretation,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = (15.5f * fontScale).sp,
                lineHeight = (28f * fontScale).sp
            ),
            color = PrimaryText.copy(alpha = 0.94f)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(DreamReflectionShape)
                .background(GlowDeep.copy(alpha = 0.18f))
                .border(1.dp, GlowBright.copy(alpha = 0.30f), DreamReflectionShape)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "« ${symbol.reflection} »",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = (14.5f * fontScale).sp,
                    lineHeight = (24f * fontScale).sp
                ),
                color = ReflectionViolet,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = GlowSoft,
                modifier = Modifier
                    .padding(top = 3.dp)
                    .size(16.dp)
            )
            Text(
                text = stringResource(R.string.dream_question_format, symbol.question),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = (13.5f * fontScale).sp,
                    lineHeight = (22f * fontScale).sp
                ),
                color = SecondaryText
            )
        }
    }
}
