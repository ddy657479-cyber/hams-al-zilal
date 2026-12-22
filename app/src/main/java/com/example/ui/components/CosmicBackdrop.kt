package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.GlowBright
import com.example.ui.theme.GlowDeep
import com.example.ui.theme.GlowSoft
import com.example.ui.theme.VoidNight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class FloatingParticle(
    val baseX: Float,
    val baseY: Float,
    val radiusFraction: Float,
    val speedFactor: Float,
    val driftAmplitude: Float,
    val phase: Float,
    val baseAlpha: Float,
    val color: Color
)

@Composable
fun CosmicBackdrop(
    modifier: Modifier = Modifier,
    showHeroMist: Boolean = false
) {
    val particles = remember {
        val rng = Random(42)
        val colors = listOf(GlowBright, GlowSoft, GlowDeep)
        List(28) { idx ->
            FloatingParticle(
                baseX = rng.nextFloat(),
                baseY = rng.nextFloat(),
                radiusFraction = 1.6f + rng.nextFloat() * 3.2f,
                speedFactor = 0.6f + rng.nextFloat() * 1.1f,
                driftAmplitude = 0.015f + rng.nextFloat() * 0.032f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                baseAlpha = 0.14f + rng.nextFloat() * 0.34f,
                color = colors[idx % colors.size]
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "particles_transition")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_drift"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radial_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidNight)
    ) {
        // Radial plum-to-night gradient backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val topCenter = Offset(size.width * 0.5f, size.height * 0.14f)
            val maxDim = maxOf(size.width, size.height)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        DeepPlum.copy(alpha = 0.92f * glowPulse),
                        Color(0xFF1A0E2B).copy(alpha = 0.85f),
                        VoidNight
                    ),
                    center = topCenter,
                    radius = maxDim * 0.85f
                )
            )
            // Secondary subtle bottom ambient orb
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GlowDeep.copy(alpha = 0.16f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.88f),
                    radius = maxDim * 0.55f
                )
            )
        }

        // Optional ethereal mist artwork blended smoothly behind Home header
        if (showHeroMist) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .align(Alignment.TopCenter)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_mist_1797928848815),
                    contentDescription = stringResource(R.string.cd_hero_mist),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f * glowPulse)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    VoidNight.copy(alpha = 0.35f),
                                    Color.Transparent,
                                    VoidNight
                                )
                            )
                        )
                )
            }
        }

        // Drifting violet particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val twoPi = (2.0 * PI).toFloat()
            particles.forEach { p ->
                val angle = progress * twoPi + p.phase
                val xNorm = (p.baseX + sin(angle) * p.driftAmplitude).coerceIn(-0.05f, 1.05f)
                val yTravel = (p.baseY - progress * p.speedFactor) % 1f
                val yNorm = if (yTravel < 0f) yTravel + 1f else yTravel
                val alphaWave = 0.55f + 0.45f * cos(angle * 1.5f)
                val alpha = (p.baseAlpha * alphaWave).coerceIn(0.05f, 0.65f)
                val center = Offset(xNorm * size.width, yNorm * size.height)
                val radiusPx = p.radiusFraction.dp.toPx()

                // Soft outer halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            p.color.copy(alpha = alpha * 0.6f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = radiusPx * 3.4f
                    ),
                    radius = radiusPx * 3.4f,
                    center = center
                )
                // Bright core speck
                drawCircle(
                    color = p.color.copy(alpha = alpha),
                    radius = radiusPx * 0.8f,
                    center = center
                )
            }
        }
    }
}
