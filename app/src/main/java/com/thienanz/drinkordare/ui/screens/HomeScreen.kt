package com.thienanz.drinkordare.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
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
import com.thienanz.drinkordare.engine.GameMode
import com.thienanz.drinkordare.engine.GameModes
import com.thienanz.drinkordare.ui.components.AdBannerView
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    onStartClick: () -> Unit,
    onSelectMode: (GameMode) -> Unit = { onStartClick() },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val currentLang = LanguageManager.currentLanguage
    val isMuted = GameAudioManager.isMuted
    val isVibrationEnabled = GameAudioManager.isVibrationEnabled

    val infiniteTransition = rememberInfiniteTransition(label = "home_play_pulse")
    val playPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "home_play_scale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Header + Audio / Vibration / Language Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.app_name),
                        color = InkBlack,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(id = R.string.home_subtitle),
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sound toggle
                    TactileCard(
                        containerColor = if (isMuted) BackgroundCream else SurfaceWhite,
                        cornerRadius = 12.dp,
                        shadowOffset = 2.dp,
                        onClick = { GameAudioManager.toggleMute() }
                    ) {
                        Text(
                            text = if (isMuted) "🔇" else "🔊",
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }

                    // Vibration toggle
                    TactileCard(
                        containerColor = if (isVibrationEnabled) SurfaceWhite else BackgroundCream,
                        cornerRadius = 12.dp,
                        shadowOffset = 2.dp,
                        onClick = {
                            GameAudioManager.toggleVibration()
                            GameAudioManager.playButtonClick()
                            GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.TextHandleMove)
                        }
                    ) {
                        Text(
                            text = if (isVibrationEnabled) "📳" else "📴",
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                        )
                    }

                    // Language switcher
                    TactileCard(
                        containerColor = SurfaceWhite,
                        cornerRadius = 12.dp,
                        shadowOffset = 2.dp,
                        onClick = {
                            GameAudioManager.playButtonClick()
                            LanguageManager.toggleLanguage(context)
                        }
                    ) {
                        AnimatedContent(
                            targetState = currentLang,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 0.85f)) togetherWith
                                    fadeOut(tween(140))
                            },
                            label = "lang_switch"
                        ) { lang ->
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = lang.flagEmoji, fontSize = 15.sp)
                                Text(
                                    text = lang.code.uppercase(),
                                    color = InkBlack,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            // 2. Banner chính màu tím nổi bật (Party Classic)
            StaggeredSection(index = 0) {
                TactileCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = BrandPurple,
                    cornerRadius = 22.dp,
                    shadowOffset = 5.dp,
                    onClick = {
                        GameAudioManager.playButtonClick()
                        onSelectMode(GameModes.PARTY_CLASSIC)
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .background(SurfaceWhite.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.home_banner_badge),
                                    color = SurfaceWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = GameModes.PARTY_CLASSIC.getTitle(currentLang),
                                color = SurfaceWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = 28.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = GameModes.PARTY_CLASSIC.getSubtitle(currentLang),
                                color = SurfaceWhite.copy(alpha = 0.88f),
                                fontSize = 12.sp
                            )
                        }

                        TactileCard(
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .graphicsLayer {
                                    scaleX = playPulse
                                    scaleY = playPulse
                                },
                            containerColor = SurfaceWhite,
                            cornerRadius = 14.dp,
                            shadowOffset = 3.dp,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onSelectMode(GameModes.PARTY_CLASSIC)
                            }
                        ) {
                            Text(
                                text = stringResource(id = R.string.home_play_button),
                                color = InkBlack,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            // 3. Thẻ Luật Chơi An Toàn
            StaggeredSection(index = 1) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(id = R.string.home_safety_title),
                        color = InkBlack,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TactileCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = SurfaceWhite,
                        cornerRadius = 16.dp,
                        shadowOffset = 3.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(DeckBlue, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "🛡️", fontSize = 22.sp)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(id = R.string.home_safety_rule_1),
                                    color = InkBlack,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = stringResource(id = R.string.home_safety_rule_2),
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            // 4. Lưới 2x2 các Chế Độ Chơi Đặc Trưng
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(id = R.string.home_featured_decks),
                    color = InkBlack,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(bottom = 2.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StaggeredSection(index = 2, modifier = Modifier.weight(1f)) {
                        GameModeTile(
                            mode = GameModes.CHAOS_WHEEL,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onSelectMode(GameModes.CHAOS_WHEEL)
                            }
                        )
                    }
                    StaggeredSection(index = 3, modifier = Modifier.weight(1f)) {
                        GameModeTile(
                            mode = GameModes.CHAOS_TIME_ATTACK,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onSelectMode(GameModes.CHAOS_TIME_ATTACK)
                            }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StaggeredSection(index = 4, modifier = Modifier.weight(1f)) {
                        GameModeTile(
                            mode = GameModes.SPICY_COUPLES,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onSelectMode(GameModes.SPICY_COUPLES)
                            }
                        )
                    }
                    StaggeredSection(index = 5, modifier = Modifier.weight(1f)) {
                        GameModeTile(
                            mode = GameModes.MYSTERY_ROULETTE,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onSelectMode(GameModes.MYSTERY_ROULETTE)
                            }
                        )
                    }
                }
            }

            TactileButton(
                text = stringResource(id = R.string.home_start_new_game),
                onClick = onStartClick,
                containerColor = BrandPurple
            )
        }

        // Pinned adaptive banner at bottom of Home only (never interrupts gameplay)
        AdBannerView(modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun StaggeredSection(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        delay(index * 45L)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val p = progress.value
    Box(
        modifier = modifier.graphicsLayer {
            alpha = p.coerceIn(0f, 1f)
            translationY = (1f - p) * 24f
            val s = 0.94f + 0.06f * p
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}

@Composable
private fun GameModeTile(
    mode: GameMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LanguageManager.currentLanguage

    TactileCard(
        modifier = modifier.aspectRatio(1.12f),
        containerColor = mode.themeColor,
        cornerRadius = 20.dp,
        shadowOffset = 4.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(SurfaceWhite.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = mode.badgeSymbol, fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = mode.getTitle(lang),
                color = SurfaceWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = mode.getSubtitle(lang),
                color = SurfaceWhite.copy(alpha = 0.92f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}
