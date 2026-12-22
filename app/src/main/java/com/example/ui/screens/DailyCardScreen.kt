// شاشة بطاقة الظل اليومية (330 بطاقة تتجدد يومياً حسب التاريخ + بطاقة عشوائية) — همس الظلال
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppFont
import com.example.data.model.ShadowCard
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

private val ShadowCardShape = RoundedCornerShape(28.dp)
private val ShadowPillShape = RoundedCornerShape(16.dp)
private val ShadowButtonShape = RoundedCornerShape(20.dp)
private val ShadowCardBrush = Brush.verticalGradient(
    colors = listOf(CardMidnightElevated, CardMidnight, Color(0xFF0E0718))
)
private val ShadowButtonBrush = Brush.horizontalGradient(
    colors = listOf(GlowDeep, GlowBright)
)

@Composable
fun DailyCardScreen(
    card: ShadowCard,
    totalCards: Int,
    isTodayCard: Boolean,
    selectedFont: AppFont,
    fontScale: Float,
    onAnotherCard: () -> Unit,
    onBackToToday: () -> Unit,
    topPadding: Dp,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = topPadding + 14.dp,
                bottom = bottomPadding + 10.dp
            )
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BreathingGlowText(
            text = stringResource(R.string.daily_card_title),
            style = MaterialTheme.typography.headlineLarge,
            glowColor = GlowBright,
            textColor = PrimaryText,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.daily_card_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = SecondaryText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(22.dp))

        AnimatedContent(
            targetState = card,
            transitionSpec = {
                fadeIn(tween(220)) togetherWith fadeOut(tween(150))
            },
            label = "daily_shadow_card",
            modifier = Modifier.fillMaxWidth()
        ) { current ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 18.dp,
                        shape = ShadowCardShape,
                        ambientColor = GlowBright.copy(alpha = 0.35f)
                    )
                    .clip(ShadowCardShape)
                    .background(ShadowCardBrush)
                    .border(1.2.dp, GlowBright.copy(alpha = 0.52f), ShadowCardShape)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(ShadowPillShape)
                            .background(GlowDeep.copy(alpha = 0.36f))
                            .border(1.dp, GlowBright.copy(alpha = 0.45f), ShadowPillShape)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isTodayCard) R.string.daily_card_today_badge
                                else R.string.daily_card_random_badge
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlowSoft
                        )
                    }

                    Text(
                        text = stringResource(R.string.daily_card_counter, current.id, totalCards),
                        style = MaterialTheme.typography.labelSmall,
                        color = SecondaryText
                    )
                }

                // الرمز البصري المتوهج
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(GlowBright.copy(alpha = 0.34f), GlowDeep.copy(alpha = 0.14f))
                            )
                        )
                        .border(1.2.dp, GlowSoft.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = current.symbol,
                        fontSize = 38.sp,
                        color = PrimaryText
                    )
                }

                // جملة التأمل
                Text(
                    text = "« ${current.reflection} »",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = (20f * fontScale).sp,
                        lineHeight = (33f * fontScale).sp
                    ),
                    color = PrimaryText,
                    textAlign = TextAlign.Center
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, GlowSoft.copy(alpha = 0.55f), Color.Transparent)
                            )
                        )
                )

                // سؤال عميق
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ShadowButtonShape)
                        .background(GlowDeep.copy(alpha = 0.22f))
                        .border(1.dp, SubtleBorder, ShadowButtonShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GlowSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.daily_card_question_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = GlowSoft
                        )
                    }
                    Text(
                        text = current.question,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = (15f * fontScale).sp,
                            lineHeight = (24f * fontScale).sp
                        ),
                        color = ReflectionViolet,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // أزرار التحكم: بطاقة أخرى + مشاركة كصورة + العودة لبطاقة اليوم
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val ok = ShareImageHelper.shareStyledCard(
                        context = context,
                        title = context.getString(R.string.daily_card_title),
                        body = "${card.symbol}\n\n${card.reflection}\n\n${card.question}",
                        footer = context.getString(R.string.app_name),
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
                    .testTag("daily_card_share_button")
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

            if (!isTodayCard) {
                IconButton(
                    onClick = onBackToToday,
                    modifier = Modifier
                        .testTag("daily_card_today_button")
                        .clip(CircleShape)
                        .background(SubtleGlass)
                        .border(1.dp, SubtleBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Today,
                        contentDescription = stringResource(R.string.daily_card_today_badge),
                        tint = PrimaryText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("daily_card_another_button")
                    .shadow(
                        elevation = 12.dp,
                        shape = ShadowButtonShape,
                        ambientColor = GlowBright.copy(alpha = 0.45f)
                    )
                    .clip(ShadowButtonShape)
                    .background(ShadowButtonBrush)
                    .border(1.dp, GlowSoft.copy(alpha = 0.65f), ShadowButtonShape)
                    .clickable(onClick = onAnotherCard)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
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
                        text = stringResource(R.string.daily_card_another),
                        style = MaterialTheme.typography.labelLarge,
                        color = PrimaryText
                    )
                }
            }
        }
    }
}
