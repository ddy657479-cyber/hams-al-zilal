// خلفية بنفسجية خفيفة ومحسّنة للأداء (8 جزيئات فقط عبر drawBehind بدون إعادة تخصيص) — همس الظلال
package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalThemeColors
import com.example.ui.theme.VoidNight
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Immutable
private data class FloatingParticle(
    val baseX: Float,
    val baseY: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val driftAmplitude: Float,
    val phase: Float,
    val alpha: Float,
    val colorSlot: Int
)

private val TwoPi = (2.0 * PI).toFloat()
private val HeroMistGradient = Brush.verticalGradient(
    colors = listOf(
        VoidNight.copy(alpha = 0.35f),
        Color.Transparent,
        VoidNight
    )
)

@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    showHeroMist: Boolean = false
) {
    val themeColors = LocalThemeColors.current
    val particlePalette = remember(themeColors.glowBright, themeColors.glowSoft, themeColors.glowDeep) {
        arrayOf(themeColors.glowBright, themeColors.glowSoft, themeColors.glowDeep)
    }

    // 8 جزيئات ثابتة محفوظة عبر remember لتقليل الحمل إلى أدنى حد
    val particlesState = remember {
        val rng = Random(42)
        mutableStateOf(
            Array(8) { idx ->
                FloatingParticle(
                    baseX = rng.nextFloat(),
                    baseY = rng.nextFloat(),
                    radiusDp = 2.0f + rng.nextFloat() * 2.4f,
                    speedFactor = 0.35f + rng.nextFloat() * 0.45f,
                    driftAmplitude = 0.015f + rng.nextFloat() * 0.025f,
                    phase = rng.nextFloat() * TwoPi,
                    alpha = 0.20f + rng.nextFloat() * 0.22f,
                    colorSlot = idx % 3
                )
            }
        )
    }

    // حركة بطيئة جداً وموحدة لمرة واحدة
    val infiniteTransition = rememberInfiniteTransition(label = "backdrop_slow")
    val driftProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "slow_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.background)
            .drawBehind {
                val maxDim = maxOf(size.width, size.height)
                // تدرج شعاعي ثابت بدون تخصيص جديد للحركة مع الحفاظ على الخلفية الداكنة
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            themeColors.deepBackdrop.copy(alpha = 0.85f),
                            themeColors.card.copy(alpha = 0.88f),
                            themeColors.background
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.14f),
                        radius = maxDim * 0.86f
                    )
                )

                // رسم 8 جزيئات فقط باستخدام دوائر بسيطة دون RadialGradient داخل الحلقة
                val particles = particlesState.value
                val pProgress = driftProgress
                for (i in particles.indices) {
                    val p = particles[i]
                    val pColor = particlePalette[p.colorSlot]
                    val angle = pProgress * TwoPi + p.phase
                    val x = ((p.baseX + sin(angle) * p.driftAmplitude).coerceIn(0f, 1f)) * size.width
                    val rawY = (p.baseY - pProgress * p.speedFactor) % 1f
                    val y = (if (rawY < 0f) rawY + 1f else rawY) * size.height
                    val radiusPx = p.radiusDp.dp.toPx()
                    val center = Offset(x, y)

                    // هالة خارجية بسيطة خفيفة الأداء
                    drawCircle(
                        color = pColor.copy(alpha = p.alpha * 0.28f),
                        radius = radiusPx * 2.6f,
                        center = center
                    )
                    // نواة الجزيء
                    drawCircle(
                        color = pColor.copy(alpha = p.alpha),
                        radius = radiusPx,
                        center = center
                    )
                }
            }
    ) {
        if (showHeroMist) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .align(Alignment.TopCenter)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_mist_1797928848815),
                    contentDescription = stringResource(R.string.cd_hero_mist),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.26f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(HeroMistGradient)
                )
            }
        }
    }
}
