// شاشة الترحيب الفخمة عند أول فتح للتطبيق فقط — همس الظلال
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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

private val WelcomeCardShape = RoundedCornerShape(28.dp)
private val WelcomeButtonShape = RoundedCornerShape(22.dp)
private val WelcomeCardBrush = Brush.verticalGradient(
    colors = listOf(
        CardMidnightElevated.copy(alpha = 0.88f),
        CardMidnight.copy(alpha = 0.92f),
        Color(0xEE0E0718)
    )
)
private val WelcomeButtonBrush = Brush.horizontalGradient(
    colors = listOf(GlowDeep, GlowBright)
)
private val WelcomeBadgeBrush = Brush.radialGradient(
    colors = listOf(GlowBright.copy(alpha = 0.40f), GlowDeep.copy(alpha = 0.16f))
)

@Composable
fun WelcomeScreen(
    onStartJourney: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = modifier.fillMaxSize()) {
        CosmicBackdrop(showHeroMist = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.Center)
                .padding(
                    start = 24.dp,
                    end = 24.dp,
                    top = statusTop + 28.dp,
                    bottom = navBottom + 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // هالة القمر والنجوم العلوية
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .shadow(
                        elevation = 24.dp,
                        shape = CircleShape,
                        ambientColor = GlowBright.copy(alpha = 0.6f),
                        spotColor = GlowBright.copy(alpha = 0.55f)
                    )
                    .clip(CircleShape)
                    .background(WelcomeBadgeBrush)
                    .border(1.5.dp, GlowSoft.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NightsStay,
                    contentDescription = stringResource(R.string.app_name),
                    tint = PrimaryText,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            BreathingGlowText(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 36.sp,
                    lineHeight = 46.sp
                ),
                glowColor = GlowBright,
                textColor = PrimaryText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // بطاقة الترحيب الزجاجية
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 16.dp,
                        shape = WelcomeCardShape,
                        ambientColor = GlowDeep.copy(alpha = 0.45f)
                    )
                    .clip(WelcomeCardShape)
                    .background(WelcomeCardBrush)
                    .border(1.dp, GlowDeep.copy(alpha = 0.65f), WelcomeCardShape)
                    .padding(horizontal = 24.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.welcome_subtitle),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        lineHeight = 30.sp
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
                                listOf(Color.Transparent, GlowSoft.copy(alpha = 0.6f), Color.Transparent)
                            )
                        )
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlowDeep.copy(alpha = 0.28f))
                        .border(1.dp, SubtleBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GlowSoft,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.welcome_creator),
                        style = MaterialTheme.typography.labelLarge,
                        color = ReflectionViolet,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // زر كبير متوهج: ابدأ الرحلة
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 58.dp)
                    .testTag("welcome_start_button")
                    .shadow(
                        elevation = 18.dp,
                        shape = WelcomeButtonShape,
                        ambientColor = GlowBright.copy(alpha = 0.55f),
                        spotColor = GlowBright.copy(alpha = 0.55f)
                    )
                    .clip(WelcomeButtonShape)
                    .background(WelcomeButtonBrush)
                    .border(1.2.dp, GlowSoft.copy(alpha = 0.78f), WelcomeButtonShape)
                    .clickable(onClick = onStartJourney)
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.welcome_start_button),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "11 كتاباً • 1695 اقتباساً • 330 بطاقة ظل • 400 رمز حلم",
                style = MaterialTheme.typography.labelSmall,
                color = SecondaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}
