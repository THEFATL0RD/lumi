package com.thefatl0rd.lumi.feature.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.model.AnimationPreference
import kotlin.math.cos
import kotlin.math.sin

/**
 * Celebratory falling light bulb that serves as the immediate, accessible OFF control.
 * - Drops in with spring damping ONLY when [isLit] is true.
 * - Plays a brief non-flashing pop-and-sparkle burst on [offPopEventId].
 * - In [AnimationPreference.MINIMAL], uses calm fades/static placement.
 */
@Composable
fun FallingBulbControl(
    isLit: Boolean,
    isUnavailable: Boolean,
    celebrationEventId: Long,
    offPopEventId: Long,
    animationMode: AnimationPreference,
    contentDescriptionOff: String,
    onTapTurnOff: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumiColors.current

    val dropY = remember { Animatable(0f) }
    val bulbAlpha = remember { Animatable(if (isLit) 1f else 0f) }
    val popProgress = remember { Animatable(0f) }

    // Initial or resumed ON state without replaying drop if celebrationEventId == 0
    LaunchedEffect(isLit, celebrationEventId, animationMode) {
        if (isLit) {
            bulbAlpha.snapTo(1f)
            if (celebrationEventId > 0L && animationMode != AnimationPreference.MINIMAL) {
                dropY.snapTo(-90f)
                dropY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            } else {
                dropY.snapTo(0f)
            }
        } else {
            dropY.snapTo(0f)
            if (offPopEventId == 0L) {
                bulbAlpha.snapTo(0f)
            }
        }
    }

    // Pop-off burst ONLY after confirmed OFF
    LaunchedEffect(offPopEventId, animationMode) {
        if (offPopEventId > 0L) {
            if (animationMode == AnimationPreference.MINIMAL) {
                popProgress.snapTo(0f)
                bulbAlpha.animateTo(0f, animationSpec = tween(180))
            } else {
                popProgress.snapTo(0f)
                bulbAlpha.snapTo(1f)
                popProgress.animateTo(1f, animationSpec = tween(durationMillis = 320))
                bulbAlpha.snapTo(0f)
                popProgress.snapTo(0f)
            }
        }
    }

    val isPopping = popProgress.value > 0f && popProgress.value < 1f
    val showControl = isLit || isPopping || isUnavailable

    if (!showControl) return

    Box(
        modifier = modifier
            .size(80.dp)
            .clip(CircleShape)
            .then(
                if (isLit) {
                    Modifier
                        .clickable(
                            role = Role.Button,
                            onClickLabel = contentDescriptionOff,
                            onClick = onTapTurnOff
                        )
                        .semantics {
                            contentDescription = contentDescriptionOff
                        }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            if (isUnavailable && !isLit) {
                // Dimmed unavailable indicator (never looks lit/active)
                drawCircle(
                    color = colors.statusWarningContainer,
                    radius = 22.dp.toPx(),
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = colors.statusWarningContent.copy(alpha = 0.65f),
                    radius = 12.dp.toPx(),
                    center = Offset(cx, cy)
                )
                return@Canvas
            }

            if (isPopping) {
                val p = popProgress.value
                val burstAlpha = (1f - p).coerceIn(0f, 1f)
                val radius = (18f + 26f * p).dp.toPx()
                for (i in 0 until 8) {
                    val angle = (i * 45.0) * (Math.PI / 180.0)
                    val px = cx + (cos(angle) * radius).toFloat()
                    val py = cy + (sin(angle) * radius).toFloat()
                    drawCircle(
                        color = (if (i % 2 == 0) colors.bulbGold else colors.accentSeafoam)
                            .copy(alpha = burstAlpha * 0.85f),
                        radius = (3.5f * (1f - p * 0.6f)).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
                scale(scale = 1f - p * 0.5f, pivot = Offset(cx, cy)) {
                    drawBulbGraphic(
                        cx = cx,
                        cy = cy,
                        bulbColor = colors.bulbGold.copy(alpha = burstAlpha),
                        capColor = colors.accentSeafoam.copy(alpha = burstAlpha),
                        glowColor = Color.Transparent
                    )
                }
                return@Canvas
            }

            if (isLit) {
                translate(top = dropY.value) {
                    drawBulbGraphic(
                        cx = cx,
                        cy = cy,
                        bulbColor = colors.bulbGold.copy(alpha = bulbAlpha.value),
                        capColor = colors.accentSeafoam.copy(alpha = bulbAlpha.value),
                        glowColor = colors.bulbGold.copy(alpha = 0.34f * bulbAlpha.value)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBulbGraphic(
    cx: Float,
    cy: Float,
    bulbColor: Color,
    capColor: Color,
    glowColor: Color
) {
    if (glowColor != Color.Transparent) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor, Color.Transparent),
                center = Offset(cx, cy - 2.dp.toPx()),
                radius = 38.dp.toPx()
            ),
            radius = 38.dp.toPx(),
            center = Offset(cx, cy - 2.dp.toPx())
        )
    }

    // Cord line above bulb
    drawLine(
        color = capColor.copy(alpha = 0.7f),
        start = Offset(cx, 0f),
        end = Offset(cx, cy - 22.dp.toPx()),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round
    )

    // Bulb cap
    drawRoundRect(
        color = capColor,
        topLeft = Offset(cx - 7.dp.toPx(), cy - 22.dp.toPx()),
        size = Size(14.dp.toPx(), 7.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx())
    )

    // Bulb glass
    drawCircle(
        color = bulbColor,
        radius = 17.dp.toPx(),
        center = Offset(cx, cy - 1.dp.toPx())
    )

    // Inner filament highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.55f),
        radius = 5.5.dp.toPx(),
        center = Offset(cx - 4.dp.toPx(), cy - 5.dp.toPx())
    )
}
