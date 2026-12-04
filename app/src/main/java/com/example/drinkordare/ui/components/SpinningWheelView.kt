package com.example.drinkordare.ui.components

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.DeckViolet
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite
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
    val rotationAnim = remember { Animatable(0f) }
    val needleFlickAnim = remember { Animatable(0f) }
    val wheelPopAnim = remember { Animatable(1f) }
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var lastTickSlice by remember { mutableIntStateOf(-1) }

    val infiniteTransition = rememberInfiniteTransition(label = "wheel_idle_pulse")
    val idleHubPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wheel_hub_pulse"
    )
    val winGlowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wheel_win_glow"
    )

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
            val randomOffset = Random.nextFloat() * 0.56f - 0.28f
            val totalRotation = computeTargetWheelRotation(
                currentRotation = rotationAnim.value,
                targetSliceIndex = targetPlayerIndex,
                sliceCount = players.size,
                extraFullTurns = 5,
                sliceOffsetFraction = randomOffset
            )
            lastTickSlice = sliceIndexAtNeedle(rotationAnim.value, players.size)

            rotationAnim.animateTo(
                targetValue = totalRotation,
                animationSpec = tween(
                    durationMillis = 3600,
                    easing = CubicBezierEasing(0.14f, 0.88f, 0.22f, 1f)
                )
            ) {
                val currentSlice = sliceIndexAtNeedle(value, players.size)
                if (currentSlice != lastTickSlice) {
                    lastTickSlice = currentSlice
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    coroutineScope.launch {
                        needleFlickAnim.snapTo(-18f)
                        needleFlickAnim.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessHigh
                            )
                        )
                    }
                }
            }

            needleFlickAnim.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
            if (players.isEmpty()) return@Canvas

            val canvasWidth = size.width
            val canvasHeight = size.height
            val center = Offset(canvasWidth / 2f, canvasHeight / 2f)
            val outerRadius = (minOf(canvasWidth, canvasHeight) / 2f) - 24.dp.toPx()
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

                // Slice Fill
                drawArc(
                    color = sliceColor,
                    startAngle = startAngle,
                    sweepAngle = sliceAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f)
                )

                // Winning slice inner animated glow overlay
                if (isHighlighted) {
                    drawArc(
                        color = SurfaceWhite.copy(alpha = winGlowAlpha),
                        startAngle = startAngle,
                        sweepAngle = sliceAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                        size = Size(outerRadius * 2f, outerRadius * 2f)
                    )
                }

                // Slice Border
                drawArc(
                    color = if (isHighlighted) SurfaceWhite else InkBlack,
                    startAngle = startAngle,
                    sweepAngle = sliceAngle,
                    useCenter = true,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f),
                    style = Stroke(width = if (isHighlighted) 3.5.dp.toPx() else 2.2.dp.toPx())
                )

                // Radial player name inside slice
                val midAngleDeg = startAngle + sliceAngle / 2f
                val midAngleRad = midAngleDeg * (PI / 180f)
                val textRadius = outerRadius * 0.58f
                val textX = center.x + (textRadius * cos(midAngleRad)).toFloat()
                val textY = center.y + (textRadius * sin(midAngleRad)).toFloat()

                drawContext.canvas.nativeCanvas.apply {
                    save()
                    translate(textX, textY)
                    rotate(midAngleDeg)

                    val sizeFactor = when {
                        players.size > 8 -> 0.095f
                        players.size > 5 -> 0.11f
                        else -> 0.13f
                    }
                    val textPaint = Paint().apply {
                        this.color = SurfaceWhite.toArgb()
                        this.textSize = (outerRadius * sizeFactor).coerceIn(20f, 40f)
                        this.typeface = Typeface.DEFAULT_BOLD
                        this.textAlign = Paint.Align.CENTER
                        this.isAntiAlias = true
                        setShadowLayer(4f, 0f, 2f, InkBlack.toArgb())
                    }

                    val maxChars = if (players.size > 7) 8 else 11
                    val displayName = if (player.name.length > maxChars) {
                        player.name.take(maxChars - 2) + ".."
                    } else {
                        player.name
                    }
                    val baselineOffset = -(textPaint.descent() + textPaint.ascent()) / 2f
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

            // Rim Pegs at each slice boundary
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

            // Center Wheel Hub (với nhịp thở nhẹ khi chờ quay)
            val hubScale = if (!isSpinning && highlightedPlayerIndex == null) idleHubPulse else 1f
            val hubRadius = outerRadius * 0.22f * hubScale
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

            // Center hub label
            drawContext.canvas.nativeCanvas.apply {
                val hubPaint = Paint().apply {
                    this.color = InkBlack.toArgb()
                    this.textSize = (hubRadius * 0.56f).coerceIn(18f, 34f)
                    this.typeface = Typeface.DEFAULT_BOLD
                    this.textAlign = Paint.Align.CENTER
                    this.isAntiAlias = true
                }
                val baselineOffset = -(hubPaint.descent() + hubPaint.ascent()) / 2f
                drawText(centerLabel, center.x, center.y + baselineOffset, hubPaint)
            }

            // Top Pointer Needle với độ nảy lò xo thật khi chạm chốt
            val needleBounceDeg = needleFlickAnim.value

            val pointerWidth = 30.dp.toPx()
            val pointerHeight = 34.dp.toPx()
            val pointerTopY = center.y - outerRadius - 14.dp.toPx()
            val pivot = Offset(center.x, pointerTopY + 4.dp.toPx())

            rotate(degrees = needleBounceDeg, pivot = pivot) {
                val pointerPath = Path().apply {
                    moveTo(center.x, pointerTopY + pointerHeight)
                    lineTo(center.x - pointerWidth / 2f, pointerTopY)
                    lineTo(center.x + pointerWidth / 2f, pointerTopY)
                    close()
                }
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
