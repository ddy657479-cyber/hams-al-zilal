package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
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
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.ReflectionViolet
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SubtleBorder
import com.example.ui.theme.SubtleGlass
import com.example.utils.ShareImageHelper
import kotlinx.coroutines.launch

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
    onToggleFavorite: (FavoriteItem) -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    screenTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val safeIndex = currentIndex.coerceIn(0, quotes.lastIndex)
    val activeQuote = quotes[safeIndex]
    val favId = "${favoriteType.storageValue}_${activeQuote.id}"
    val isFavorite = favId in favoriteIds

    val spinAnim = remember { Animatable(0f) }
    val pulseAnim = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = topPadding, bottom = bottomPadding)
    ) {
        val isWide = maxWidth > maxHeight || maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header row with glowing title + counter pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (isWide) 6.dp else 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    BreathingGlowText(
                        text = title,
                        style = if (isWide) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.displayMedium,
                        glowColor = GlowBright,
                        textColor = PrimaryText,
                        textAlign = TextAlign.Start,
                        maxBlurPx = 32f
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardMidnightElevated.copy(alpha = 0.88f))
                        .border(1.dp, SubtleBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("${screenTagPrefix}_counter")
                ) {
                    Text(
                        text = stringResource(R.string.quote_counter_format, safeIndex + 1, quotes.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = GlowSoft
                    )
                }
            }

            // Centered Glowing Quote Card with Star Favorite + Share actions
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = if (isWide) 6.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = activeQuote,
                    transitionSpec = {
                        (fadeIn(tween(300)) + scaleIn(animationSpec = tween(300), initialScale = 0.94f)) togetherWith
                            (fadeOut(tween(180)) + scaleOut(animationSpec = tween(180), targetScale = 0.97f))
                    },
                    label = "quote_card_transition"
                ) { quote ->
                    val qFavId = "${favoriteType.storageValue}_${quote.id}"
                    val qIsFav = qFavId in favoriteIds
                    CenteredQuoteCard(
                        quote = quote,
                        isFavorite = qIsFav,
                        fontScale = fontScale,
                        isWide = isWide,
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
                        onShareClick = {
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
                        },
                        favoriteTag = "${screenTagPrefix}_favorite_button",
                        shareTag = "${screenTagPrefix}_share_button"
                    )
                }
            }

            // Circular Glowing Random Button flanked by Previous / Next buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (isWide) 4.dp else 10.dp),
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

                // Large Circular Glowing Random Button with pulse + spin animation
                CircularShuffleButton(
                    label = randomButtonLabel,
                    rotationDegrees = spinAnim.value,
                    pulseScale = pulseAnim.value,
                    size = if (isWide) 78.dp else 94.dp,
                    onClick = {
                        coroutineScope.launch {
                            launch {
                                spinAnim.animateTo(
                                    targetValue = spinAnim.value + 360f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                            launch {
                                pulseAnim.animateTo(0.88f, tween(90))
                                pulseAnim.animateTo(1.06f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                pulseAnim.animateTo(1.0f, tween(140))
                            }
                        }
                        onRandomClick()
                    },
                    modifier = Modifier.testTag("${screenTagPrefix}_random_button")
                )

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
private fun CenteredQuoteCard(
    quote: QuoteItem,
    isFavorite: Boolean,
    fontScale: Float,
    isWide: Boolean,
    onToggleFavorite: () -> Unit,
    onShareClick: () -> Unit,
    favoriteTag: String,
    shareTag: String
) {
    val cardShape = RoundedCornerShape(24.dp)
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 20.dp,
                shape = cardShape,
                ambientColor = GlowBright.copy(alpha = 0.28f),
                spotColor = GlowDeep.copy(alpha = 0.45f)
            )
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CardMidnightElevated.copy(alpha = 0.94f),
                        CardMidnight.copy(alpha = 0.98f),
                        Color(0xFF0E0718)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlowBright.copy(alpha = 0.62f),
                        SubtleBorder.copy(alpha = 0.5f),
                        GlowDeep.copy(alpha = 0.45f)
                    )
                ),
                shape = cardShape
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlowBright.copy(alpha = 0.16f), Color.Transparent),
                        radius = 520f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = if (isWide) 14.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top actions bar inside card: Share + Source pill + Favorite Star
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
                        modifier = Modifier.size(21.dp)
                    )
                }

                if (!quote.source.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlowDeep.copy(alpha = 0.24f))
                            .border(1.dp, GlowBright.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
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

            Spacer(modifier = Modifier.height(if (isWide) 10.dp else 20.dp))

            Text(
                text = "« ${quote.text} »",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = (if (isWide) 19f else 22f).times(fontScale).sp,
                    lineHeight = (if (isWide) 32f else 38f).times(fontScale).sp
                ),
                color = PrimaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(if (isWide) 14.dp else 24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 1.dp)
                        .background(
                            Brush.horizontalGradient(listOf(Color.Transparent, GlowBright.copy(alpha = 0.65f)))
                        )
                )
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = GlowSoft,
                    modifier = Modifier.size(14.dp)
                )
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 1.dp)
                        .background(
                            Brush.horizontalGradient(listOf(GlowBright.copy(alpha = 0.65f), Color.Transparent))
                        )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = quote.author,
                style = MaterialTheme.typography.titleMedium,
                color = ReflectionViolet,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CircularShuffleButton(
    label: String,
    rotationDegrees: Float,
    pulseScale: Float,
    size: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "circle_press"
    )
    val elevation by animateDpAsState(
        targetValue = if (isPressed) 26.dp else 16.dp,
        animationSpec = tween(160),
        label = "circle_elev"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .scale(pulseScale * pressScale)
                .shadow(
                    elevation = elevation,
                    shape = CircleShape,
                    ambientColor = GlowBright.copy(alpha = 0.6f),
                    spotColor = GlowBright.copy(alpha = 0.7f)
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GlowBright, GlowDeep)
                    )
                )
                .border(
                    width = 1.5.dp,
                    color = GlowSoft.copy(alpha = 0.85f),
                    shape = CircleShape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = PrimaryText.copy(alpha = 0.4f)),
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Shuffle,
                contentDescription = stringResource(R.string.cd_random_quote),
                tint = PrimaryText,
                modifier = Modifier
                    .size(size * 0.40f)
                    .rotate(rotationDegrees)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = GlowSoft
        )
    }
}
