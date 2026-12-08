package com.thienanz.drinkordare.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.engine.SecretRoundManager
import com.thienanz.drinkordare.ui.components.SecretCardView
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.DeckViolet
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun SecretRoundScreen(
    manager: SecretRoundManager,
    playerName: String,
    onComplete: (pointsAdded: Int) -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentLang = LanguageManager.currentLanguage
    val cards = manager.currentSecretCards
    val selectedIndex = manager.selectedCardIndex
    val selectedChallenge = manager.selectedSecretChallenge

    var showExpandedOverlay by remember(cards) { mutableStateOf(false) }
    var actionLocked by remember(cards) { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        GameAudioManager.playSuspenseStart()
    }

    LaunchedEffect(selectedIndex) {
        if (selectedIndex != null) {
            delay(760L)
            showExpandedOverlay = true
        } else {
            showExpandedOverlay = false
        }
    }

    LaunchedEffect(actionLocked) {
        if (actionLocked) {
            delay(600L)
            actionLocked = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = DeckViolet,
                cornerRadius = 18.dp,
                shadowOffset = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(id = R.string.secret_round_title),
                        color = SurfaceWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(id = R.string.turn_title, playerName),
                        color = SurfaceWhite.copy(alpha = 0.9f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = selectedChallenge == null) {
                Text(
                    text = stringResource(id = R.string.secret_round_prompt),
                    color = InkBlack,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }
        }

        // 2. Center View: 6-card 3D flip grid -> expanded card
        AnimatedContent(
            targetState = showExpandedOverlay && selectedChallenge != null,
            transitionSpec = {
                if (targetState) {
                    (fadeIn(tween(300)) + scaleIn(
                        initialScale = 0.86f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )) togetherWith (fadeOut(tween(220)) + scaleOut(targetScale = 0.94f))
                } else {
                    fadeIn(tween(250)) togetherWith fadeOut(tween(200))
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = "secret_round_stage"
        ) { expanded ->
            if (!expanded || selectedChallenge == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val pairCount = (cards.size + 1) / 2
                    for (rowIndex in 0 until pairCount) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            val idx1 = rowIndex * 2
                            val idx2 = idx1 + 1

                            if (idx1 in cards.indices) {
                                StaggeredSecretCardSlot(
                                    index = idx1,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SecretCardView(
                                        card = cards[idx1],
                                        isSelected = selectedIndex == idx1,
                                        isLockedOther = selectedIndex != null && selectedIndex != idx1,
                                        onClick = { manager.selectCard(idx1) },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            if (idx2 in cards.indices) {
                                StaggeredSecretCardSlot(
                                    index = idx2,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    SecretCardView(
                                        card = cards[idx2],
                                        isSelected = selectedIndex == idx2,
                                        isLockedOther = selectedIndex != null && selectedIndex != idx2,
                                        onClick = { manager.selectCard(idx2) },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            } else {
                TactileCard(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 16.dp),
                    containerColor = SurfaceWhite,
                    cornerRadius = 22.dp,
                    shadowOffset = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .background(DeckViolet, RoundedCornerShape(50))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${selectedChallenge.type.badgeSymbol} ${selectedChallenge.type.getTitle(currentLang)}",
                                color = SurfaceWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Text(
                            text = selectedChallenge.getText(currentLang),
                            color = InkBlack,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )

                        Text(
                            text = stringResource(id = R.string.points_format, selectedChallenge.points),
                            color = BrandPurple,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }

        // 3. Action Buttons (debounced)
        AnimatedContent(
            targetState = showExpandedOverlay && selectedChallenge != null,
            transitionSpec = {
                (fadeIn(tween(260)) + slideInVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                    initialOffsetY = { it / 2 }
                )) togetherWith fadeOut(tween(150))
            },
            modifier = Modifier.fillMaxWidth(),
            label = "secret_round_actions"
        ) { showActions ->
            if (showActions && selectedChallenge != null) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TactileButton(
                        text = stringResource(id = R.string.action_done, selectedChallenge.points),
                        enabled = !actionLocked,
                        playSound = false,
                        onClick = {
                            if (actionLocked) return@TactileButton
                            actionLocked = true
                            GameAudioManager.playActionDone()
                            onComplete(selectedChallenge.points)
                        },
                        containerColor = DeckGreen
                    )
                    TactileButton(
                        text = stringResource(id = R.string.action_skip_free),
                        enabled = !actionLocked,
                        playSound = false,
                        onClick = {
                            if (actionLocked) return@TactileButton
                            actionLocked = true
                            GameAudioManager.playActionSkip()
                            onSkip()
                        },
                        containerColor = DeckCoral
                    )
                }
            } else {
                Text(
                    text = "🔮 • • •",
                    color = TextMuted,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun StaggeredSecretCardSlot(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val enterProgress = remember(index) { Animatable(0f) }

    LaunchedEffect(index) {
        delay(index * 45L)
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val p = enterProgress.value
    Box(
        modifier = modifier.graphicsLayer {
            alpha = p.coerceIn(0f, 1f)
            val s = 0.82f + 0.18f * p
            scaleX = s
            scaleY = s
            translationY = (1f - p) * 28f
        }
    ) {
        content()
    }
}
