package com.thienanz.drinkordare.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.DeckViolet
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val vx: Float,
    val vy: Float,
    val sizeDp: Float,
    val aspectRatio: Float,
    val initialRotation: Float,
    val spinSpeed: Float,
    val color: Color,
    val isCircle: Boolean
)

private val confettiPalette = listOf(
    BrandPurple,
    DeckGreen,
    DeckAmber,
    DeckCoral,
    DeckBlue,
    DeckViolet
)

/**
 * Hiệu ứng pháo giấy (Confetti) mượt mà, nhẹ máy khi thắng vòng quay hoặc kết thúc ván
 */
@Composable
fun ConfettiBurstOverlay(
    triggerKey: Any?,
    originYFraction: Float = 0.28f,
    particleCount: Int = 46,
    modifier: Modifier = Modifier
) {
    if (triggerKey == null || triggerKey == false) return

    val progress = remember { Animatable(0f) }
    val particles = remember(triggerKey, particleCount) {
        val rng = Random(triggerKey.hashCode())
        List(particleCount) { index ->
            val angle = rng.nextFloat() * (2f * Math.PI.toFloat())
            val speed = 0.25f + rng.nextFloat() * 0.75f
            ConfettiParticle(
                vx = cos(angle) * speed * 0.85f,
                vy = sin(angle) * speed * 0.75f - 0.55f,
                sizeDp = 6f + rng.nextFloat() * 6f,
                aspectRatio = 0.55f + rng.nextFloat() * 0.65f,
                initialRotation = rng.nextFloat() * 360f,
                spinSpeed = (rng.nextFloat() - 0.5f) * 720f,
                color = confettiPalette[index % confettiPalette.size],
                isCircle = index % 4 == 0
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearEasing)
        )
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val originX = size.width * 0.5f
        val originY = size.height * originYFraction
        val spread = size.minDimension * 0.55f
        val gravity = size.height * 0.85f
        val fadeAlpha = when {
            t < 0.7f -> 1f
            else -> ((1f - t) / 0.3f).coerceIn(0f, 1f)
        }

        particles.forEach { p ->
            val x = originX + p.vx * spread * t
            val y = originY + p.vy * spread * t + 0.5f * gravity * t * t
            val particleSize = p.sizeDp.dp.toPx()
            val rot = p.initialRotation + p.spinSpeed * t
            val color = p.color.copy(alpha = fadeAlpha)

            if (p.isCircle) {
                drawCircle(
                    color = color,
                    radius = particleSize * 0.45f,
                    center = Offset(x, y)
                )
            } else {
                rotate(degrees = rot, pivot = Offset(x, y)) {
                    drawRect(
                        color = color,
                        topLeft = Offset(x - particleSize * 0.5f, y - particleSize * p.aspectRatio * 0.5f),
                        size = Size(particleSize, particleSize * p.aspectRatio)
                    )
                }
            }
        }
    }
}
