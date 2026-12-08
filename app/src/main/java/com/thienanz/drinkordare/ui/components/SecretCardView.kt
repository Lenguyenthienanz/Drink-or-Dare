package com.thienanz.drinkordare.ui.components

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
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.model.SecretChallenge
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckViolet
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SecretCardView(
    card: SecretChallenge,
    isSelected: Boolean,
    isLockedOther: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLang = LanguageManager.currentLanguage
    val haptic = LocalHapticFeedback.current

    val flipAngle by animateFloatAsState(
        targetValue = if (isSelected) 180f else 0f,
        animationSpec = tween(
            durationMillis = 420,
            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
        ),
        label = "secret_card_flip"
    )

    val cardAlpha by animateFloatAsState(
        targetValue = if (isLockedOther && !isSelected) 0.28f else 1f,
        animationSpec = tween(durationMillis = 280),
        label = "secret_card_alpha"
    )

    val stateScale by animateFloatAsState(
        targetValue = when {
            isSelected -> 1.05f
            isLockedOther -> 0.93f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "secret_card_state_scale"
    )

    LaunchedEffect(isSelected) {
        if (isSelected) {
            GameAudioManager.playCardFlip()
            delay(360L)
            GameAudioManager.playDramaticReveal()
        }
    }

    val isShowingFront = flipAngle >= 90f
    val renderedRotationY = if (isShowingFront) flipAngle - 180f else flipAngle
    val flipLiftScale = 1f + 0.06f * sin((flipAngle / 180f) * PI.toFloat())
    val combinedScale = stateScale * flipLiftScale

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.alpha = cardAlpha
                this.rotationY = renderedRotationY
                this.scaleX = combinedScale
                this.scaleY = combinedScale
                cameraDistance = 16f * density
            },
        containerColor = if (isShowingFront) SurfaceWhite else DeckViolet,
        cornerRadius = 16.dp,
        shadowOffset = if (isSelected) 6.dp else 4.dp,
        onClick = if (!isLockedOther && !isSelected) {
            {
                GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.TextHandleMove)
                GameAudioManager.playCardSelect()
                onClick()
            }
        } else null
    ) {
        if (!isShowingFront) {
            val orbScale = if (!isLockedOther) {
                val infiniteTransition = rememberInfiniteTransition(label = "secret_orb_float")
                infiniteTransition.animateFloat(
                    initialValue = 0.96f,
                    targetValue = 1.08f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "secret_orb_scale"
                ).value
            } else {
                1f
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "🔮",
                    fontSize = 32.sp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = orbScale
                        scaleY = orbScale
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.secret_card_back_label),
                    color = SurfaceWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .background(DeckViolet, RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${card.type.badgeSymbol} ${card.type.getTitle(currentLang)}",
                        color = SurfaceWhite,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = card.getText(currentLang),
                    color = InkBlack,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    maxLines = 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Text(
                    text = "+${card.points} PTS",
                    color = BrandPurple,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}
