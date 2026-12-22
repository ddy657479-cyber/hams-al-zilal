// شاشة مفسر الأحلام (تعمل بدون إنترنت بالكامل) — همس الظلال
package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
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
import com.example.data.content.DreamSymbol
import com.example.data.content.DreamSymbolsDictionary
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

@Composable
fun DreamInterpreterScreen(
    favoriteIds: Set<String>,
    selectedFont: AppFont,
    fontScale: Float,
    onToggleFavorite: (FavoriteItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var dreamInput by rememberSaveable { mutableStateOf("") }
    var hasAnalyzed by rememberSaveable { mutableStateOf(false) }
    var matchedSymbols by remember { mutableStateOf<List<DreamSymbol>>(emptyList()) }

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = false)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(top = statusTop + 6.dp, bottom = navBottom + 12.dp)
        ) {
            // Top Bar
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
                        textAlign = TextAlign.Start,
                        maxBlurPx = 28f
                    )
                    Text(
                        text = stringResource(R.string.dream_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("dream_content_list"),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Input Card
                item(key = "dream_input_card") {
                    val cardShape = RoundedCornerShape(24.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 16.dp,
                                shape = cardShape,
                                ambientColor = GlowDeep.copy(alpha = 0.35f),
                                spotColor = GlowBright.copy(alpha = 0.25f)
                            )
                            .clip(cardShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        CardMidnightElevated.copy(alpha = 0.94f),
                                        CardMidnight.copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .border(1.dp, GlowDeep.copy(alpha = 0.65f), cardShape)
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
                            shape = RoundedCornerShape(20.dp),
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
                            GlowInterpretButton(
                                label = stringResource(R.string.dream_interpret_button),
                                enabled = dreamInput.isNotBlank(),
                                onClick = {
                                    keyboardController?.hide()
                                    matchedSymbols = DreamSymbolsDictionary.analyzeDream(dreamInput)
                                    hasAnalyzed = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dream_interpret_button")
                            )

                            if (dreamInput.isNotBlank() || hasAnalyzed) {
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 52.dp)
                                        .testTag("dream_new_button")
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(SubtleGlass)
                                        .border(1.dp, GlowDeep.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                                        .clickable {
                                            dreamInput = ""
                                            matchedSymbols = emptyList()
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

                // Results Header / Empty Message
                if (hasAnalyzed && matchedSymbols.isEmpty()) {
                    item(key = "dream_empty_result") {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(340)) + slideInVertically(tween(340)) { it / 6 },
                            exit = fadeOut(tween(180))
                        ) {
                            val shape = RoundedCornerShape(24.dp)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(shape)
                                    .background(CardMidnightElevated.copy(alpha = 0.88f))
                                    .border(1.dp, SubtleBorder, shape)
                                    .padding(horizontal = 20.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightsStay,
                                    contentDescription = null,
                                    tint = GlowSoft.copy(alpha = 0.75f),
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = stringResource(R.string.dream_no_symbols_found),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PrimaryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else if (hasAnalyzed && matchedSymbols.isNotEmpty()) {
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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlowDeep.copy(alpha = 0.28f))
                                    .border(1.dp, GlowBright.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.dream_results_count, matchedSymbols.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PrimaryText
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = matchedSymbols,
                        key = { _, symbol -> symbol.id }
                    ) { index, symbol ->
                        val favId = "dream_${symbol.id}"
                        val isFav = favId in favoriteIds

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn(tween(300, delayMillis = (index * 60).coerceAtMost(300))) +
                                slideInVertically(
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessLow
                                    ),
                                    initialOffsetY = { it / 4 }
                                )
                        ) {
                            DreamSymbolCard(
                                symbol = symbol,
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
}

@Composable
private fun DreamSymbolCard(
    symbol: DreamSymbol,
    isFavorite: Boolean,
    fontScale: Float,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = GlowBright.copy(alpha = 0.25f),
                spotColor = GlowDeep.copy(alpha = 0.42f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CardMidnightElevated.copy(alpha = 0.94f),
                        CardMidnight.copy(alpha = 0.98f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlowBright.copy(alpha = 0.56f),
                        SubtleBorder.copy(alpha = 0.55f),
                        GlowDeep.copy(alpha = 0.42f)
                    )
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlowBright.copy(alpha = 0.14f), Color.Transparent),
                        radius = 440f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Card Header: Symbol badge + Share & Favorite Star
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
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlowDeep.copy(alpha = 0.34f))
                            .border(1.dp, GlowBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.dream_symbol_badge),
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

            // Literary interpretation
            Text(
                text = symbol.interpretation,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = (15.5f * fontScale).sp,
                    lineHeight = (28f * fontScale).sp
                ),
                color = PrimaryText.copy(alpha = 0.94f)
            )

            // Reflection sentence in violet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlowDeep.copy(alpha = 0.18f))
                    .border(1.dp, GlowBright.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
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

            // Deep self-reflection question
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
}

@Composable
private fun GlowInterpretButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "interpret_scale"
    )
    val elevation by animateDpAsState(
        targetValue = if (enabled && isPressed) 22.dp else if (enabled) 12.dp else 0.dp,
        animationSpec = tween(160),
        label = "interpret_elev"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabled -> SubtleBorder.copy(alpha = 0.45f)
            isPressed -> GlowSoft
            else -> GlowBright.copy(alpha = 0.72f)
        },
        animationSpec = tween(160),
        label = "interpret_border"
    )
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .heightIn(min = 52.dp)
            .scale(scale)
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = GlowBright.copy(alpha = if (enabled) 0.45f else 0f),
                spotColor = GlowBright.copy(alpha = if (enabled) 0.55f else 0f)
            )
            .clip(shape)
            .background(
                if (enabled) {
                    Brush.horizontalGradient(listOf(GlowDeep, GlowBright.copy(alpha = 0.88f)))
                } else {
                    Brush.horizontalGradient(listOf(CardMidnight, CardMidnight))
                }
            )
            .border(width = 1.2.dp, color = borderColor, shape = shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = PrimaryText.copy(alpha = 0.35f)),
                onClick = onClick
            )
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
                tint = if (enabled) PrimaryText else SecondaryText.copy(alpha = 0.5f),
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) PrimaryText else SecondaryText.copy(alpha = 0.5f)
            )
        }
    }
}
