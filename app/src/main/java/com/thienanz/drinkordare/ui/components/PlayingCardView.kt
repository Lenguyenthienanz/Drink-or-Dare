package com.thienanz.drinkordare.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.model.CardEffect
import com.thienanz.drinkordare.model.ChallengeCard
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun PlayingCardView(
    card: ChallengeCard?,
    timeLeftSeconds: Int?,
    revealImmediately: Boolean = false,
    isDoubleXpActive: Boolean = false,
    onFlipFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = card,
        contentKey = { it?.id },
        transitionSpec = {
            (slideInHorizontally(
                animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                initialOffsetX = { fullWidth -> fullWidth / 3 }
            ) + fadeIn(animationSpec = tween(260)) + scaleIn(
                initialScale = 0.92f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
            )) togetherWith (slideOutHorizontally(
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                targetOffsetX = { fullWidth -> -fullWidth / 3 }
            ) + fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.92f)) using
                SizeTransform(clip = false)
        },
        modifier = modifier,
        label = "playing_card_deal"
    ) { activeCard ->
        SinglePlayingCard(
            card = activeCard,
            timeLeftSeconds = timeLeftSeconds,
            revealImmediately = revealImmediately,
            isDoubleXpActive = isDoubleXpActive,
            onFlipFinished = onFlipFinished,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun SinglePlayingCard(
    card: ChallengeCard?,
    timeLeftSeconds: Int?,
    revealImmediately: Boolean,
    isDoubleXpActive: Boolean,
    onFlipFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLang = LanguageManager.currentLanguage
    val haptic = LocalHapticFeedback.current
    var isRevealed by remember(card?.id, revealImmediately) {
        mutableStateOf(revealImmediately || card == null)
    }
    val flipAnim = remember(card?.id, revealImmediately) {
        Animatable(if (revealImmediately || card == null) 180f else 0f)
    }

    LaunchedEffect(card?.id, revealImmediately) {
        if (card == null) {
            onFlipFinished()
            return@LaunchedEffect
        }
        if (revealImmediately) {
            isRevealed = true
            flipAnim.snapTo(180f)
            onFlipFinished()
        } else {
            delay(650L)
            isRevealed = true
        }
    }

    LaunchedEffect(card?.id, isRevealed) {
        if (card != null && isRevealed && !revealImmediately && flipAnim.value < 180f) {
            GameAudioManager.playCardFlip()
            flipAnim.animateTo(
                targetValue = 180f,
                animationSpec = tween(
                    durationMillis = 420,
                    easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
                )
            )
            onFlipFinished()
        }
    }

    val flipAngle = flipAnim.value
    val isShowingBack = flipAngle < 90f
    val renderedRotationY = if (isShowingBack) flipAngle else flipAngle - 180f
    val flipLiftScale = 1f + 0.055f * sin((flipAngle / 180f) * PI.toFloat())

    val isUrgent = timeLeftSeconds != null && timeLeftSeconds <= 5
    val timerScale by animateFloatAsState(
        targetValue = if (isUrgent && timeLeftSeconds!! % 2 == 1) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "timer_urgency_scale"
    )
    val timerColor by animateColorAsState(
        targetValue = if (isUrgent) DeckCoral else BrandPurple,
        animationSpec = tween(durationMillis = 250),
        label = "timer_urgency_color"
    )

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = renderedRotationY
                scaleX = flipLiftScale
                scaleY = flipLiftScale
                cameraDistance = 14f * density
            },
        containerColor = if (isShowingBack) BrandPurple else SurfaceWhite,
        cornerRadius = 24.dp,
        shadowOffset = 6.dp,
        onClick = if (isShowingBack && card != null && !isRevealed) {
            {
                GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.TextHandleMove)
                isRevealed = true
            }
        } else null
    ) {
        if (isShowingBack) {
            // Chỉ chạy infinite pulse khi mặt sau đang hiển thị
            val infiniteTransition = rememberInfiniteTransition(label = "card_back_pulse")
            val backIconScale by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 1.09f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "back_icon_pulse"
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🎴",
                    fontSize = 46.sp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = backIconScale
                        scaleY = backIconScale
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "DRINK OR DARE",
                    color = SurfaceWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.tap_to_reveal),
                    color = SurfaceWhite.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            color = card?.deckType?.accentColor ?: BrandPurple,
                            shape = RoundedCornerShape(50)
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    val deckName = card?.deckType?.getDisplayName(currentLang)?.uppercase() ?: ""
                    val diffName = card?.difficulty?.getDisplayName(currentLang) ?: ""
                    Text(
                        text = "${card?.deckType?.badgeSymbol ?: ""} $deckName • $diffName",
                        color = SurfaceWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (isDoubleXpActive || (card != null && card.effect != CardEffect.NONE)) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .background(DeckAmber.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isDoubleXpActive) {
                                stringResource(id = R.string.badge_double_xp_active)
                            } else {
                                stringResource(id = R.string.badge_power_card)
                            },
                            color = InkBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                if (timeLeftSeconds != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "⏱ ${timeLeftSeconds}s",
                        color = timerColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.graphicsLayer {
                            scaleX = timerScale
                            scaleY = timerScale
                        }
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = card?.getText(currentLang) ?: "",
                    color = InkBlack,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(id = R.string.points_format, card?.points ?: 0),
                    color = card?.deckType?.accentColor ?: BrandPurple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp
                )
            }
        }
    }
}
