package com.thefatl0rd.lumi.feature.home.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.thefatl0rd.lumi.core.designsystem.LocalLumiColors
import com.thefatl0rd.lumi.core.model.AnimationPreference
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.sin

enum class NimaExpression {
    WELCOMING,
    ANTICIPATING,
    CELEBRATING,
    GOODNIGHT,
    UNAVAILABLE,
    PERMISSION_DENIED
}

/**
 * Original anime companion "Nima":
 * - Short seafoam-to-mint bob with one asymmetrical left side pony tuft (never symmetrical twin-tails)
 * - Crescent-and-star hair clip
 * - Large lilac eyes with soft gold highlights
 * - Oversized graphite hoodie with coral-pink lining and stitched comet patch
 * - Shorts with leggings, chunky pastel sneakers, and floating star companion sprite
 */
@Composable
fun NimaCharacter(
    expression: NimaExpression,
    animationMode: AnimationPreference,
    isForegrounded: Boolean,
    celebrationEventId: Long,
    modifier: Modifier = Modifier
) {
    val colors = LocalLumiColors.current
    val enableIdleMotion = isForegrounded && animationMode != AnimationPreference.MINIMAL

    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(enableIdleMotion) {
        if (!enableIdleMotion) {
            isBlinking = false
            return@LaunchedEffect
        }
        var step = 0
        while (isActive) {
            // Varied non-metronomic blink intervals
            val waitMs = when (step % 3) {
                0 -> 3100L
                1 -> 4400L
                else -> 2600L
            }
            delay(waitMs)
            isBlinking = true
            delay(130L)
            isBlinking = false
            step++
        }
    }

    var inSignatureDance by remember { mutableStateOf(false) }
    LaunchedEffect(celebrationEventId, animationMode) {
        if (celebrationEventId > 0L && animationMode != AnimationPreference.MINIMAL) {
            inSignatureDance = true
            delay(if (animationMode == AnimationPreference.FULL) 1800L else 950L)
            inSignatureDance = false
        } else {
            inSignatureDance = false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "nima_idle")
    val breathPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "breath_phase"
    )
    val dancePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dance_phase"
    )

    val leanOffset by animateFloatAsState(
        targetValue = if (expression == NimaExpression.ANTICIPATING) 6f else 0f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "lean_offset"
    )

    val danceBounceScale by animateFloatAsState(
        targetValue = if (inSignatureDance) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 280f),
        label = "dance_scale"
    )

    val breathY = if (enableIdleMotion) sin(breathPhase) * 2.5f else 0f
    val swayDeg = when {
        !enableIdleMotion -> 0f
        inSignatureDance && animationMode == AnimationPreference.FULL -> sin(dancePhase) * 5.5f
        expression == NimaExpression.CELEBRATING && animationMode == AnimationPreference.FULL -> sin(breathPhase) * 2.2f
        expression == NimaExpression.CELEBRATING && animationMode == AnimationPreference.GENTLE -> sin(breathPhase) * 1.2f
        else -> sin(breathPhase) * 0.8f
    }
    val bounceY = when {
        !enableIdleMotion -> 0f
        inSignatureDance -> -kotlin.math.abs(sin(dancePhase)) * (if (animationMode == AnimationPreference.FULL) 12f else 5f)
        else -> 0f
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.48f
            val baseScale = (minOf(w, h) / 300f) * danceBounceScale

            // Soft stage glow behind Nima
            val auraColor = when (expression) {
                NimaExpression.CELEBRATING -> colors.bulbGold.copy(alpha = 0.22f)
                NimaExpression.UNAVAILABLE, NimaExpression.PERMISSION_DENIED -> colors.accentCoral.copy(alpha = 0.14f)
                else -> colors.accentLavender.copy(alpha = 0.16f)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(auraColor, Color.Transparent),
                    center = Offset(cx, h * 0.52f),
                    radius = 155f * baseScale
                ),
                radius = 155f * baseScale,
                center = Offset(cx, h * 0.52f)
            )

            // Floating star companion sprite
            val spriteFloatY = if (enableIdleMotion) sin(breathPhase + 1.2f) * 6f * baseScale else 0f
            drawCompanionStarSprite(
                center = Offset(cx - 102f * baseScale, h * 0.30f + spriteFloatY),
                scale = baseScale,
                starColor = colors.bulbGold,
                glowColor = colors.accentLavender
            )

            translate(left = leanOffset * baseScale, top = (breathY + bounceY) * baseScale) {
                rotate(degrees = swayDeg, pivot = Offset(cx, h * 0.72f)) {
                    drawNimaBody(
                        cx = cx,
                        h = h,
                        s = baseScale,
                        expression = expression,
                        isBlinking = isBlinking,
                        swayDeg = swayDeg,
                        hairMint = Color(0xFF9BE7D0),
                        hairShadow = Color(0xFF6BC7AE),
                        hoodieGraphite = Color(0xFF2D3042),
                        hoodieOutline = Color(0xFF1D1F2C),
                        coralLining = Color(0xFFF5A7B5),
                        eyeLilac = Color(0xFF9B82E8),
                        goldHighlight = Color(0xFFF5D58A),
                        skinBase = Color(0xFFFDE9DE),
                        skinShadow = Color(0xFFF5CFC0),
                        handGlow = if (expression == NimaExpression.WELCOMING || expression == NimaExpression.ANTICIPATING) {
                            colors.accentSeafoam
                        } else {
                            Color.Transparent
                        }
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawCompanionStarSprite(
    center: Offset,
    scale: Float,
    starColor: Color,
    glowColor: Color
) {
    drawCircle(
        color = glowColor.copy(alpha = 0.25f),
        radius = 16f * scale,
        center = center
    )
    val rOuter = 11f * scale
    val rInner = 4.2f * scale
    val path = Path().apply {
        moveTo(center.x, center.y - rOuter)
        lineTo(center.x + rInner, center.y - rInner)
        lineTo(center.x + rOuter, center.y)
        lineTo(center.x + rInner, center.y + rInner)
        lineTo(center.x, center.y + rOuter)
        lineTo(center.x - rInner, center.y + rInner)
        lineTo(center.x - rOuter, center.y)
        lineTo(center.x - rInner, center.y - rInner)
        close()
    }
    drawPath(path, color = starColor)
}

private fun DrawScope.drawNimaBody(
    cx: Float,
    h: Float,
    s: Float,
    expression: NimaExpression,
    isBlinking: Boolean,
    swayDeg: Float,
    hairMint: Color,
    hairShadow: Color,
    hoodieGraphite: Color,
    hoodieOutline: Color,
    coralLining: Color,
    eyeLilac: Color,
    goldHighlight: Color,
    skinBase: Color,
    skinShadow: Color,
    handGlow: Color
) {
    val headCenterY = h * 0.34f
    val torsoTopY = h * 0.49f

    // 1. Back hair & asymmetrical left side pony tuft (never twin-tails)
    val tuftSway = swayDeg * 0.7f
    rotate(degrees = tuftSway, pivot = Offset(cx - 46f * s, headCenterY - 16f * s)) {
        val sideTuft = Path().apply {
            moveTo(cx - 44f * s, headCenterY - 18f * s)
            cubicTo(
                cx - 86f * s, headCenterY - 24f * s,
                cx - 94f * s, headCenterY + 26f * s,
                cx - 72f * s, headCenterY + 56f * s
            )
            cubicTo(
                cx - 58f * s, headCenterY + 34f * s,
                cx - 56f * s, headCenterY + 6f * s,
                cx - 42f * s, headCenterY - 2f * s
            )
            close()
        }
        drawPath(sideTuft, color = hairShadow)
    }

    // Bob back layer
    drawOval(
        color = hairShadow,
        topLeft = Offset(cx - 58f * s, headCenterY - 54f * s),
        size = Size(116f * s, 102f * s)
    )

    // 2. Legs + leggings + chunky pastel sneakers
    val legLeftX = cx - 20f * s
    val legRightX = cx + 6f * s
    val legTopY = torsoTopY + 78f * s

    // Leggings
    drawRoundRect(
        color = Color(0xFF232534),
        topLeft = Offset(legLeftX, legTopY),
        size = Size(14f * s, 38f * s),
        cornerRadius = CornerRadius(7f * s)
    )
    drawRoundRect(
        color = Color(0xFF232534),
        topLeft = Offset(legRightX, legTopY),
        size = Size(14f * s, 38f * s),
        cornerRadius = CornerRadius(7f * s)
    )

    // Chunky pastel sneakers
    drawRoundRect(
        color = Color(0xFFF5F1EA),
        topLeft = Offset(legLeftX - 5f * s, legTopY + 32f * s),
        size = Size(24f * s, 14f * s),
        cornerRadius = CornerRadius(7f * s)
    )
    drawRoundRect(
        color = hairMint,
        topLeft = Offset(legLeftX - 3f * s, legTopY + 32f * s),
        size = Size(20f * s, 7f * s),
        cornerRadius = CornerRadius(4f * s)
    )
    drawRoundRect(
        color = Color(0xFFF5F1EA),
        topLeft = Offset(legRightX - 3f * s, legTopY + 32f * s),
        size = Size(24f * s, 14f * s),
        cornerRadius = CornerRadius(7f * s)
    )
    drawRoundRect(
        color = hairMint,
        topLeft = Offset(legRightX - 1f * s, legTopY + 32f * s),
        size = Size(20f * s, 7f * s),
        cornerRadius = CornerRadius(4f * s)
    )

    // Shorts
    drawRoundRect(
        color = Color(0xFF1F2130),
        topLeft = Offset(cx - 30f * s, torsoTopY + 64f * s),
        size = Size(60f * s, 22f * s),
        cornerRadius = CornerRadius(8f * s)
    )

    // 3. Oversized Graphite Hoodie with Coral Lining & Comet Patch
    val hoodiePath = Path().apply {
        moveTo(cx - 34f * s, torsoTopY)
        lineTo(cx + 34f * s, torsoTopY)
        cubicTo(
            cx + 48f * s, torsoTopY + 18f * s,
            cx + 48f * s, torsoTopY + 56f * s,
            cx + 38f * s, torsoTopY + 72f * s
        )
        lineTo(cx - 38f * s, torsoTopY + 72f * s)
        cubicTo(
            cx - 48f * s, torsoTopY + 56f * s,
            cx - 48f * s, torsoTopY + 18f * s,
            cx - 34f * s, torsoTopY
        )
        close()
    }
    drawPath(hoodiePath, color = hoodieGraphite)
    drawPath(hoodiePath, color = hoodieOutline, style = Stroke(width = 2.2f * s))

    // Coral-pink hoodie collar lining
    drawArc(
        color = coralLining,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - 24f * s, torsoTopY - 8f * s),
        size = Size(48f * s, 22f * s),
        style = Stroke(width = 7f * s, cap = StrokeCap.Round)
    )

    // Stitched comet patch on chest
    val patchCenter = Offset(cx - 14f * s, torsoTopY + 32f * s)
    drawCircle(color = goldHighlight, radius = 5.5f * s, center = patchCenter)
    drawLine(
        color = coralLining,
        start = Offset(patchCenter.x + 5f * s, patchCenter.y + 1f * s),
        end = Offset(patchCenter.x + 14f * s, patchCenter.y + 5f * s),
        strokeWidth = 2.5f * s,
        cap = StrokeCap.Round
    )

    // Left arm
    val leftArmAngle = if (expression == NimaExpression.CELEBRATING) 28f else 8f
    rotate(degrees = leftArmAngle, pivot = Offset(cx - 34f * s, torsoTopY + 12f * s)) {
        drawRoundRect(
            color = hoodieGraphite,
            topLeft = Offset(cx - 52f * s, torsoTopY + 8f * s),
            size = Size(20f * s, 44f * s),
            cornerRadius = CornerRadius(10f * s)
        )
        drawCircle(
            color = skinBase,
            radius = 8f * s,
            center = Offset(cx - 42f * s, torsoTopY + 54f * s)
        )
    }

    // 4. Right arm + Offered Hand (the primary interactive gesture!)
    val handAnchor = Offset(cx + 82f * s, torsoTopY + 26f * s)
    when (expression) {
        NimaExpression.WELCOMING, NimaExpression.ANTICIPATING -> {
            // Extended sleeve
            drawLine(
                color = hoodieGraphite,
                start = Offset(cx + 34f * s, torsoTopY + 16f * s),
                end = Offset(handAnchor.x - 10f * s, handAnchor.y),
                strokeWidth = 19f * s,
                cap = StrokeCap.Round
            )
            // Coral cuff accent
            drawCircle(
                color = coralLining,
                radius = 9.5f * s,
                center = Offset(handAnchor.x - 10f * s, handAnchor.y)
            )
            // Interactive aura around offered hand
            if (handGlow != Color.Transparent) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(handGlow.copy(alpha = 0.42f), Color.Transparent),
                        center = handAnchor,
                        radius = 34f * s
                    ),
                    radius = 34f * s,
                    center = handAnchor
                )
            }
            // Anatomically plausible chibi hand (palm + 5 soft fingers)
            drawCircle(color = skinBase, radius = 10f * s, center = handAnchor)
            val fingerOffsets = listOf(
                Offset(-3f, -11f), // thumb
                Offset(5f, -10f),  // index
                Offset(10f, -5f),  // middle
                Offset(10f, 1f),   // ring
                Offset(7f, 6f)     // pinky
            )
            fingerOffsets.forEach { off ->
                drawLine(
                    color = skinBase,
                    start = handAnchor,
                    end = Offset(handAnchor.x + off.x * s, handAnchor.y + off.y * s),
                    strokeWidth = 4.2f * s,
                    cap = StrokeCap.Round
                )
            }
        }
        NimaExpression.CELEBRATING -> {
            // Star-point celebratory arm up!
            drawLine(
                color = hoodieGraphite,
                start = Offset(cx + 34f * s, torsoTopY + 14f * s),
                end = Offset(cx + 62f * s, torsoTopY - 22f * s),
                strokeWidth = 19f * s,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = skinBase,
                radius = 9f * s,
                center = Offset(cx + 66f * s, torsoTopY - 26f * s)
            )
        }
        else -> {
            // Calm tucked arm
            drawRoundRect(
                color = hoodieGraphite,
                topLeft = Offset(cx + 32f * s, torsoTopY + 8f * s),
                size = Size(20f * s, 44f * s),
                cornerRadius = CornerRadius(10f * s)
            )
            drawCircle(
                color = skinBase,
                radius = 8f * s,
                center = Offset(cx + 42f * s, torsoTopY + 54f * s)
            )
        }
    }

    // 5. Head & Expressive Face
    drawOval(
        color = skinBase,
        topLeft = Offset(cx - 44f * s, headCenterY - 40f * s),
        size = Size(88f * s, 80f * s)
    )

    // Soft blush marks
    drawOval(
        color = coralLining.copy(alpha = 0.45f),
        topLeft = Offset(cx - 32f * s, headCenterY + 6f * s),
        size = Size(14f * s, 7f * s)
    )
    drawOval(
        color = coralLining.copy(alpha = 0.45f),
        topLeft = Offset(cx + 18f * s, headCenterY + 6f * s),
        size = Size(14f * s, 7f * s)
    )

    // Eyes
    val leftEyeCenter = Offset(cx - 18f * s, headCenterY - 2f * s)
    val rightEyeCenter = Offset(cx + 18f * s, headCenterY - 2f * s)
    if (isBlinking || expression == NimaExpression.GOODNIGHT) {
        // Happy/peaceful closed arcs
        listOf(leftEyeCenter, rightEyeCenter).forEach { eye ->
            drawArc(
                color = hoodieOutline,
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(eye.x - 9f * s, eye.y - 4f * s),
                size = Size(18f * s, 10f * s),
                style = Stroke(width = 3f * s, cap = StrokeCap.Round)
            )
        }
    } else {
        listOf(leftEyeCenter, rightEyeCenter).forEach { eye ->
            // Iris
            drawOval(
                color = eyeLilac,
                topLeft = Offset(eye.x - 8.5f * s, eye.y - 10f * s),
                size = Size(17f * s, 20f * s)
            )
            // Pupil
            drawOval(
                color = Color(0xFF2B2246),
                topLeft = Offset(eye.x - 4.5f * s, eye.y - 4.5f * s),
                size = Size(9f * s, 11f * s)
            )
            // Top white sparkle + soft gold lower highlight
            drawCircle(
                color = Color.White,
                radius = 3.2f * s,
                center = Offset(eye.x - 3f * s, eye.y - 5f * s)
            )
            drawCircle(
                color = goldHighlight,
                radius = 2.2f * s,
                center = Offset(eye.x + 3f * s, eye.y + 4.5f * s)
            )
        }
    }

    // Mouth based on expression
    val mouthCenter = Offset(cx, headCenterY + 17f * s)
    when (expression) {
        NimaExpression.CELEBRATING -> {
            val smile = Path().apply {
                moveTo(mouthCenter.x - 8f * s, mouthCenter.y - 2f * s)
                quadraticTo(mouthCenter.x, mouthCenter.y + 11f * s, mouthCenter.x + 8f * s, mouthCenter.y - 2f * s)
                close()
            }
            drawPath(smile, color = coralLining)
            drawPath(smile, color = hoodieOutline, style = Stroke(width = 2f * s, join = StrokeJoin.Round))
        }
        NimaExpression.UNAVAILABLE -> {
            // Surprised-but-calm tiny 'o'
            drawCircle(
                color = hoodieOutline,
                radius = 3.5f * s,
                center = mouthCenter,
                style = Stroke(width = 2.2f * s)
            )
        }
        NimaExpression.PERMISSION_DENIED -> {
            // Gentle neutral kind smile
            drawArc(
                color = hoodieOutline,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(mouthCenter.x - 6f * s, mouthCenter.y - 3f * s),
                size = Size(12f * s, 6f * s),
                style = Stroke(width = 2.4f * s, cap = StrokeCap.Round)
            )
        }
        else -> {
            // Warm welcoming smile
            drawArc(
                color = hoodieOutline,
                startAngle = 15f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(mouthCenter.x - 8f * s, mouthCenter.y - 5f * s),
                size = Size(16f * s, 9f * s),
                style = Stroke(width = 2.5f * s, cap = StrokeCap.Round)
            )
        }
    }

    // 6. Front Fluffy Seafoam-Mint Bob Bangs + Crescent-and-Star Hair Clip
    val bangs = Path().apply {
        moveTo(cx - 48f * s, headCenterY - 8f * s)
        cubicTo(
            cx - 46f * s, headCenterY - 56f * s,
            cx + 46f * s, headCenterY - 56f * s,
            cx + 48f * s, headCenterY - 8f * s
        )
        lineTo(cx + 34f * s, headCenterY - 12f * s)
        lineTo(cx + 22f * s, headCenterY - 26f * s)
        lineTo(cx + 8f * s, headCenterY - 10f * s)
        lineTo(cx - 6f * s, headCenterY - 26f * s)
        lineTo(cx - 22f * s, headCenterY - 11f * s)
        lineTo(cx - 35f * s, headCenterY - 22f * s)
        close()
    }
    drawPath(bangs, color = hairMint)

    // Crescent-and-star hair clip on right temple
    drawCircle(
        color = goldHighlight,
        radius = 5.5f * s,
        center = Offset(cx + 28f * s, headCenterY - 24f * s)
    )
    drawCircle(
        color = hairMint,
        radius = 4f * s,
        center = Offset(cx + 30.5f * s, headCenterY - 25f * s)
    )
}
