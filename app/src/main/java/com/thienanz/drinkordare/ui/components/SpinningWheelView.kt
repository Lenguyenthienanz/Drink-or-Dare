package com.thienanz.drinkordare.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.DeckViolet
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.random.Random

private val sliceColors = listOf(
    BrandPurple,
    DeckGreen,
    DeckAmber,
    DeckCoral,
    DeckBlue,
    DeckViolet
)

internal fun normalizeWheelAngle(degrees: Float): Float {
    return ((degrees % 360f) + 360f) % 360f
}

internal fun computeTargetWheelRotation(
    currentRotation: Float,
    targetSliceIndex: Int,
    sliceCount: Int,
    extraFullTurns: Int = 5,
    sliceOffsetFraction: Float = 0f
): Float {
    if (sliceCount <= 0) return currentRotation
    val sliceAngle = 360f / sliceCount
    val clampedOffset = sliceOffsetFraction.coerceIn(-0.32f, 0.32f) * sliceAngle
    val targetPointOnWheel = targetSliceIndex * sliceAngle + (sliceAngle / 2f) + clampedOffset
    // Top needle points down at 270 degrees in Compose Canvas coordinates
    val desiredFinalAngle = 270f - targetPointOnWheel
    val currentNorm = normalizeWheelAngle(currentRotation)
    val desiredNorm = normalizeWheelAngle(desiredFinalAngle)
    val delta = normalizeWheelAngle(desiredNorm - currentNorm)
    return currentRotation + (360f * extraFullTurns) + delta
}

internal fun sliceIndexAtNeedle(rotation: Float, sliceCount: Int): Int {
    if (sliceCount <= 0) return 0
    val sliceAngle = 360f / sliceCount
    val wheelAngleAtNeedle = normalizeWheelAngle(270f - rotation)
    return floor(wheelAngleAtNeedle / sliceAngle).toInt().coerceIn(0, sliceCount - 1)
}

@Composable
fun SpinningWheelView(
    players: List<Player>,
    targetPlayerIndex: Int?,
    isSpinning: Boolean,
    highlightedPlayerIndex: Int? = null,
    centerLabel: String = "SPIN",
    onWheelClick: (() -> Unit)? = null,
    onSpinFinished: (Player) -> Unit,
    modifier: Modifier = Modifier
) {
    if (players.size < 2) {
        Box(
            modifier = modifier
                .aspectRatio(1f)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            TactileCard(
                containerColor = SurfaceWhite,
                cornerRadius = 20.dp,
                shadowOffset = 4.dp
            ) {
                Text(
                    text = stringResource(id = R.string.setup_min_players, 2),
                    color = TextMuted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                )
            }
        }
        return
    }

    val rotationAnim = remember { Animatable(0f) }
    val needleFlickAnim = remember { Animatable(0f) }
    val wheelPopAnim = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var lastTickSlice by remember { mutableIntStateOf(-1) }
    var needleFlickJob by remember { mutableStateOf<Job?>(null) }

    val textPaint = remember {
        Paint().apply {
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            color = SurfaceWhite.toArgb()
            setShadowLayer(4f, 0f, 2f, InkBlack.toArgb())
        }
    }
    val hubPaint = remember {
        Paint().apply {
            color = InkBlack.toArgb()
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
    }
    val pointerPath = remember { Path() }

    // Chỉ chạy infinite animation đúng lúc cần để tránh redraw thừa 60fps
    val shouldPulseHub = !isSpinning && highlightedPlayerIndex == null
    val idleHubPulse = if (shouldPulseHub) {
        val infiniteTransition = rememberInfiniteTransition(label = "wheel_idle_pulse")
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wheel_hub_pulse"
        ).value
    } else {
        1f
    }

    val shouldGlowWinner = highlightedPlayerIndex != null && !isSpinning
    val winGlowAlpha = if (shouldGlowWinner) {
        val winTransition = rememberInfiniteTransition(label = "wheel_win_pulse")
        winTransition.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.38f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wheel_win_glow"
        ).value
    } else {
        0f
    }

    LaunchedEffect(highlightedPlayerIndex, isSpinning) {
        if (highlightedPlayerIndex != null && !isSpinning) {
            wheelPopAnim.snapTo(0.96f)
            wheelPopAnim.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    LaunchedEffect(isSpinning, targetPlayerIndex) {
        if (isSpinning && targetPlayerIndex != null && targetPlayerIndex in players.indices) {
            GameAudioManager.playWheelSpinStart()
            val startRotation = rotationAnim.value
            val randomOffset = Random.nextFloat() * 0.60f - 0.30f
            val totalRotation = computeTargetWheelRotation(
                currentRotation = startRotation,
                targetSliceIndex = targetPlayerIndex,
                sliceCount = players.size,
                extraFullTurns = 4,
                sliceOffsetFraction = randomOffset
            )
            val totalDelta = (totalRotation - startRotation).coerceAtLeast(1f)
            lastTickSlice = sliceIndexAtNeedle(startRotation, players.size)

            rotationAnim.animateTo(
                targetValue = totalRotation,
                animationSpec = tween(
                    durationMillis = 5400,
                    easing = CubicBezierEasing(0.20f, 0.70f, 0.14f, 1.0f)
                )
            ) {
                val currentSlice = sliceIndexAtNeedle(value, players.size)
                if (currentSlice != lastTickSlice) {
                    lastTickSlice = currentSlice
                    val progress = ((value - startRotation) / totalDelta).coerceIn(0f, 1f)
                    val isNearStop = progress > 0.75f
                    
                    // The throttling is now handled safely inside GameAudioManager.playWheelTick()
                    GameAudioManager.playWheelTick()
                    GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.TextHandleMove)
                    
                    needleFlickJob?.cancel()
                    needleFlickJob = coroutineScope.launch {
                        needleFlickAnim.snapTo(if (isNearStop) -14f else -18f)
                        needleFlickAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = if (isNearStop) {
                                    Spring.DampingRatioLowBouncy
                                } else {
                                    Spring.DampingRatioMediumBouncy
                                },
                                stiffness = if (isNearStop) {
                                    Spring.StiffnessMediumLow
                                } else {
                                    Spring.StiffnessHigh
                                }
                            )
                        )
                    }
                }
            }

            needleFlickJob?.cancel()
            needleFlickAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            GameAudioManager.playDramaticReveal()
            GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.LongPress)
            onSpinFinished(players[targetPlayerIndex])
        }
    }

    val clickModifier = if (!isSpinning && onWheelClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            onClick = onWheelClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(12.dp)
            .graphicsLayer {
                val s = wheelPopAnim.value
                scaleX = s
                scaleY = s
            }
            .then(clickModifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
            val outerRadius = (minOf(canvasWidth, canvasHeight) / 2f) - 24.dp.toPx()
            if (outerRadius <= 0f) return@Canvas
            val rimRadius = outerRadius + 6.dp.toPx()
            val sliceAngle = 360f / players.size
            val currentRotation = rotationAnim.value

            // Tactile hard drop shadow
            drawCircle(
                color = InkBlack,
                radius = rimRadius,
                center = Offset(center.x, center.y + 6.dp.toPx())
            )

            // Outer dark rim frame
            drawCircle(
                color = InkBlack,
                radius = rimRadius,
                center = center
            )

            val sizeFactor = when {
                players.size > 8 -> 0.095f
                players.size > 5 -> 0.11f
                else -> 0.13f
            }
            textPaint.textSize = (outerRadius * sizeFactor).coerceIn(20f, 40f)
            val baselineOffset = -(textPaint.descent() + textPaint.ascent()) / 2f
            val maxChars = if (players.size > 7) 8 else 11

            // Draw pie slices
            players.forEachIndexed { index, player ->
                val startAngle = currentRotation + (index * sliceAngle)
                val baseColor = when {
                    players.size > 1 && index == players.lastIndex && index % sliceColors.size == 0 ->
                        sliceColors[1]
                    else -> sliceColors[index % sliceColors.size]
                }
                val isHighlighted = highlightedPlayerIndex == index && !isSpinning
                val sliceColor = if (highlightedPlayerIndex != null && !isSpinning && !isHighlighted) {
                    baseColor.copy(alpha = 0.52f)
                } else {
                    baseColor
                }

                drawArc(
                    color = sliceColor,
                    startAngle = startAngle,
                    sweepAngle = sliceAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f)
                )

                if (isHighlighted && winGlowAlpha > 0f) {
                    drawArc(
                        color = SurfaceWhite.copy(alpha = winGlowAlpha),
                        startAngle = startAngle,
                        sweepAngle = sliceAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                        size = Size(outerRadius * 2f, outerRadius * 2f)
                    )
                }

                drawArc(
                    color = if (isHighlighted) SurfaceWhite else InkBlack,
                    startAngle = startAngle,
                    sweepAngle = sliceAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f),
                    style = Stroke(width = if (isHighlighted) 3.5.dp.toPx() else 2.2.dp.toPx())
                )

                val midAngleDeg = startAngle + sliceAngle / 2f
                val midAngleRad = midAngleDeg * (PI / 180f)
                val textRadius = outerRadius * 0.58f
                val textX = center.x + (textRadius * cos(midAngleRad)).toFloat()
                val textY = center.y + (textRadius * sin(midAngleRad)).toFloat()

                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(textX, textY)
                    rotate(midAngleDeg)
                    val displayName = if (player.name.length > maxChars) {
                        player.name.take(maxChars - 2) + ".."
                    } else {
                        player.name
                    }
                    drawText(displayName, 0f, baselineOffset, textPaint)
                    restore()
                }
            }

            // Outer Wheel Border
            drawCircle(
                color = InkBlack,
                radius = outerRadius,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // Rim Pegs
            players.indices.forEach { index ->
                val pegAngleRad = (currentRotation + index * sliceAngle) * (PI / 180f)
                val pegX = center.x + (outerRadius * cos(pegAngleRad)).toFloat()
                val pegY = center.y + (outerRadius * sin(pegAngleRad)).toFloat()
                drawCircle(
                    color = SurfaceWhite,
                    radius = 4.dp.toPx(),
                    center = Offset(pegX, pegY)
                )
                drawCircle(
                    color = InkBlack,
                    radius = 4.dp.toPx(),
                    center = Offset(pegX, pegY),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Center Wheel Hub
            val hubRadius = outerRadius * 0.22f * idleHubPulse
            drawCircle(
                color = InkBlack,
                radius = hubRadius,
                center = Offset(center.x, center.y + 2.dp.toPx())
            )
            drawCircle(
                color = SurfaceWhite,
                radius = hubRadius,
                center = center
            )
            drawCircle(
                color = DeckAmber,
                radius = hubRadius * 0.78f,
                center = center
            )
            drawCircle(
                color = InkBlack,
                radius = hubRadius,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )

            // Center hub label (reusing cached Paint)
            drawContext.canvas.nativeCanvas.apply {
                hubPaint.textSize = (hubRadius * 0.56f).coerceIn(18f, 34f)
                val hubBaselineOffset = -(hubPaint.descent() + hubPaint.ascent()) / 2f
                drawText(centerLabel, center.x, center.y + hubBaselineOffset, hubPaint)
            }

            // Top Pointer Needle (reusing cached Path)
            val needleBounceDeg = needleFlickAnim.value
            val pointerWidth = 30.dp.toPx()
            val pointerHeight = 34.dp.toPx()
            val pointerTopY = center.y - outerRadius - 14.dp.toPx()
            val pivot = Offset(center.x, pointerTopY + 4.dp.toPx())

            pointerPath.reset()
            pointerPath.moveTo(center.x, pointerTopY + pointerHeight)
            pointerPath.lineTo(center.x - pointerWidth / 2f, pointerTopY)
            pointerPath.lineTo(center.x + pointerWidth / 2f, pointerTopY)
            pointerPath.close()

            rotate(degrees = needleBounceDeg, pivot = pivot) {
                drawPath(path = pointerPath, color = DeckCoral)
                drawPath(path = pointerPath, color = InkBlack, style = Stroke(width = 2.5.dp.toPx()))
                drawCircle(
                    color = SurfaceWhite,
                    radius = 5.dp.toPx(),
                    center = pivot
                )
                drawCircle(
                    color = InkBlack,
                    radius = 5.dp.toPx(),
                    center = pivot,
                    style = Stroke(width = 1.8.dp.toPx())
                )
            }
        }
    }
}
