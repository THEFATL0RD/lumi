package com.thefatl0rd.lumi.feature.home.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.core.model.AnimationPreference
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SeededParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val colorSlot: Int
)

/**
 * Bounded, deterministic, non-interactive particle layer.
 * - Fixed budget of at most 14 particles (no per-frame allocations).
 * - Never intercepts pointer events.
 * - Pauses when backgrounded or in [AnimationPreference.MINIMAL].
 */
@Composable
fun AmbientParticles(
    isTorchOn: Boolean,
    animationMode: AnimationPreference,
    isForegrounded: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isForegrounded || animationMode == AnimationPreference.MINIMAL) return

    val colors = LocalLumiColors.current
    val activeCount = when {
        animationMode == AnimationPreference.GENTLE && !isTorchOn -> 4
        animationMode == AnimationPreference.GENTLE && isTorchOn -> 8
        animationMode == AnimationPreference.FULL && !isTorchOn -> 6
        else -> 14
    }

    val particles = remember {
        List(14) { idx ->
            SeededParticle(
                xFraction = ((idx * 37 + 13) % 88 + 6) / 100f,
                yFraction = ((idx * 53 + 17) % 76 + 10) / 100f,
                radiusDp = if (idx % 3 == 0) 3.2f else 2.1f,
                phaseOffset = (idx * 0.65f),
                colorSlot = idx % 4
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ambient_particles")
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        for (i in 0 until activeCount) {
            val p = particles[i]
            val driftX = cos(tick + p.phaseOffset) * (if (isTorchOn) 14f else 6f)
            val driftY = sin(tick + p.phaseOffset) * (if (isTorchOn) 16f else 8f)
            val alpha = (0.35f + 0.35f * sin(tick * 2f + p.phaseOffset)).coerceIn(0.15f, 0.75f)
            val baseColor: Color = when (p.colorSlot) {
                0 -> colors.accentSeafoam
                1 -> colors.accentLavender
                2 -> colors.accentCoral
                else -> colors.bulbGold
            }
            drawCircle(
                color = baseColor.copy(alpha = alpha),
                radius = p.radiusDp.dp.toPx(),
                center = Offset(
                    x = size.width * p.xFraction + driftX,
                    y = size.height * p.yFraction + driftY
                )
            )
        }
    }
}
