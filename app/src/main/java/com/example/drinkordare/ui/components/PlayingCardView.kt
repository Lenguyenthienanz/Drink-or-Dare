package com.example.drinkordare.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay

@Composable
fun PlayingCardView(
    card: ChallengeCard?,
    timeLeftSeconds: Int?,
    revealImmediately: Boolean = false,
    onFlipFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showCardBack by remember { mutableStateOf(!revealImmediately && card != null) }
    val currentLang = LanguageManager.currentLanguage

    LaunchedEffect(card?.id, card, revealImmediately) {
        if (card != null) {
            if (revealImmediately) {
                showCardBack = false
                onFlipFinished()
            } else {
                showCardBack = true
                delay(1500L)
                showCardBack = false
                delay(250L)
                onFlipFinished()
            }
        } else {
            showCardBack = false
        }
    }

    val rotationY by animateFloatAsState(
        targetValue = if (showCardBack) 180f else 0f,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "tactile_card_flip"
    )

    val isShowingBack = rotationY >= 90f
    val renderedRotationY = if (isShowingBack) 180f - rotationY else rotationY

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                this.rotationY = renderedRotationY
                cameraDistance = 12f * density
            },
        containerColor = if (isShowingBack) BrandPurple else SurfaceWhite,
        cornerRadius = 24.dp,
        shadowOffset = 6.dp
    ) {
        if (isShowingBack) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "🎴", fontSize = 44.sp)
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
                    color = SurfaceWhite.copy(alpha = 0.85f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Nhãn bộ bài bo tròn màu sắc tươi sáng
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

                if (timeLeftSeconds != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "⏱ ${timeLeftSeconds}s",
                        color = if (timeLeftSeconds <= 5) DeckCoral else BrandPurple,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = card?.getText(currentLang) ?: "",
                    color = InkBlack,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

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
