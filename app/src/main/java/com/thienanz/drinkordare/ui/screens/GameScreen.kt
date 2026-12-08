package com.thienanz.drinkordare.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.ads.AdMobManager
import com.thienanz.drinkordare.analytics.AnalyticsTracker
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.engine.GameEngine
import com.thienanz.drinkordare.engine.GameModes
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.components.ConfettiBurstOverlay
import com.thienanz.drinkordare.ui.components.PlayingCardView
import com.thienanz.drinkordare.ui.components.SpinningWheelView
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val MAX_CHALLENGE_INPUT_LENGTH = 180

private enum class ChaosWheelPhase {
    INPUT,
    SPIN,
    LANDED,
    CARD
}

@Composable
fun GameScreen(
    engine: GameEngine,
    isPausedByOverlay: Boolean = false,
    onBackToHome: () -> Unit,
    onFinishGame: () -> Unit,
    onGrantInGameRewardTokens: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isSecretRoundActive = engine.secretRoundManager.isSecretRoundActive

    LaunchedEffect(isSecretRoundActive) {
        if (isSecretRoundActive) {
            AnalyticsTracker.trackSecretRoundTriggered(engine.roundCount)
        }
    }

    AnimatedContent(
        targetState = isSecretRoundActive,
        transitionSpec = {
            if (targetState) {
                (fadeIn(tween(320)) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )) togetherWith (fadeOut(tween(220)) + scaleOut(targetScale = 0.96f))
            } else {
                fadeIn(tween(280)) togetherWith fadeOut(tween(220))
            }
        },
        modifier = modifier,
        label = "secret_round_transition"
    ) { isSecretActive ->
        if (isSecretActive) {
            SecretRoundScreen(
                manager = engine.secretRoundManager,
                playerName = engine.currentPlayer?.name ?: "",
                onComplete = { points ->
                    val completedRound = engine.roundCount
                    engine.completeSecretChallenge(points)
                    AnalyticsTracker.trackChallengeCompleted(
                        modeId = engine.currentGameMode.id,
                        deckType = "SECRET",
                        roundNumber = completedRound,
                        earnedPoints = points
                    )
                    AdMobManager.maybeShowInterstitial(
                        context = context,
                        completedRounds = engine.completedRoundsCount,
                        canShowInGameState = engine.canShowInterstitialNow()
                    )
                },
                onSkip = {
                    engine.skipSecretChallenge()
                }
            )
        } else {
            MainGameContent(
                engine = engine,
                isPausedByOverlay = isPausedByOverlay,
                onBackToHome = onBackToHome,
                onFinishGame = onFinishGame,
                onGrantInGameRewardTokens = onGrantInGameRewardTokens
            )
        }
    }
}

@Composable
private fun MainGameContent(
    engine: GameEngine,
    isPausedByOverlay: Boolean,
    onBackToHome: () -> Unit,
    onFinishGame: () -> Unit,
    onGrantInGameRewardTokens: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentPlayer = engine.currentPlayer
    val currentCard = engine.currentCard
    val currentLang = LanguageManager.currentLanguage
    val isChaosWheelMode = engine.currentGameMode.id == GameModes.CHAOS_WHEEL.id
    val keyboardController = LocalSoftwareKeyboardController.current
    val isMuted = GameAudioManager.isMuted

    var isAppResumed by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isAppResumed = true
                Lifecycle.Event.ON_PAUSE -> isAppResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var isCardRevealed by remember(engine.roundCount, currentCard?.id) {
        mutableStateOf(isChaosWheelMode)
    }
    var actionLocked by remember { mutableStateOf(false) }

    var challengeInput by rememberSaveable { mutableStateOf("") }
    var selectedPoints by rememberSaveable { mutableIntStateOf(20) }
    var isSpinning by remember { mutableStateOf(false) }
    var targetPlayerIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var landedPlayerId by rememberSaveable { mutableStateOf<String?>(null) }
    var wheelPhaseName by rememberSaveable {
        mutableStateOf(if (isChaosWheelMode) ChaosWheelPhase.INPUT.name else ChaosWheelPhase.CARD.name)
    }
    val wheelPhase = remember(wheelPhaseName) {
        try {
            ChaosWheelPhase.valueOf(wheelPhaseName)
        } catch (_: Exception) {
            if (isChaosWheelMode) ChaosWheelPhase.INPUT else ChaosWheelPhase.CARD
        }
    }
    val landedPlayer: Player? = remember(landedPlayerId, engine.players) {
        landedPlayerId?.let { id -> engine.players.find { it.id == id } }
    }

    fun setWheelPhase(phase: ChaosWheelPhase) {
        wheelPhaseName = phase.name
    }

    fun lockChallengeAndProceedToSpin() {
        if (challengeInput.isBlank()) return
        keyboardController?.hide()
        engine.setCustomChallenge(challengeInput, selectedPoints)
        targetPlayerIndex = null
        landedPlayerId = null
        setWheelPhase(ChaosWheelPhase.SPIN)
    }

    LaunchedEffect(actionLocked) {
        if (actionLocked) {
            delay(500L)
            actionLocked = false
        }
    }

    fun triggerWheelSpin() {
        if (!isSpinning && engine.players.size >= 2) {
            engine.clearStatusMessage()
            landedPlayerId = null
            targetPlayerIndex = engine.players.indices.random(Random.Default)
            isSpinning = true
            AnalyticsTracker.trackDeathWheelUsed(engine.players.size, engine.roundCount)
        }
    }

    fun resetToNextChaosRound() {
        challengeInput = ""
        targetPlayerIndex = null
        landedPlayerId = null
        setWheelPhase(ChaosWheelPhase.INPUT)
    }

    LaunchedEffect(wheelPhase, landedPlayer) {
        if (isChaosWheelMode && wheelPhase == ChaosWheelPhase.LANDED && landedPlayer != null) {
            delay(1500L)
            setWheelPhase(ChaosWheelPhase.CARD)
        }
    }

    LaunchedEffect(engine.isGameOver) {
        if (engine.isGameOver) {
            onFinishGame()
        }
    }

    var secondsLeft by remember(
        engine.isTimeAttackEnabled,
        engine.roundCount,
        currentCard?.id,
        isCardRevealed,
        wheelPhase
    ) {
        mutableIntStateOf(engine.timeAttackSeconds)
    }

    val isTimerPaused = isPausedByOverlay || AdMobManager.isFullScreenAdShowing || !isAppResumed

    LaunchedEffect(
        engine.isTimeAttackEnabled,
        engine.roundCount,
        currentCard?.id,
        isCardRevealed,
        wheelPhase
    ) {
        if (!engine.isTimeAttackEnabled || !isCardRevealed || wheelPhase != ChaosWheelPhase.CARD) {
            return@LaunchedEffect
        }
        secondsLeft = engine.timeAttackSeconds
        while (secondsLeft > 0) {
            delay(1000L)
            if (isPausedByOverlay || AdMobManager.isFullScreenAdShowing || !isAppResumed) {
                continue
            }
            secondsLeft -= 1
            if (secondsLeft > 0) {
                GameAudioManager.playCountdownTick(urgent = secondsLeft <= 5)
            }
        }
        GameAudioManager.playTimeExpired()
        engine.onTimeExpired()
        if (isChaosWheelMode) {
            resetToNextChaosRound()
        }
    }

    val targetProgress = when {
        engine.isTimeAttackEnabled && isCardRevealed && wheelPhase == ChaosWheelPhase.CARD -> {
            (secondsLeft.toFloat() / engine.timeAttackSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        }
        engine.totalRounds > 0 -> {
            (engine.roundCount.toFloat() / engine.totalRounds.toFloat()).coerceIn(0.05f, 1f)
        }
        else -> 1f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(
            durationMillis = if (engine.isTimeAttackEnabled) 950 else 400,
            easing = if (engine.isTimeAttackEnabled) LinearEasing else FastOutSlowInEasing
        ),
        label = "game_progress_bar"
    )

    val progressBarColor by animateColorAsState(
        targetValue = if (
            engine.isTimeAttackEnabled &&
            isCardRevealed &&
            wheelPhase == ChaosWheelPhase.CARD &&
            secondsLeft <= 5
        ) {
            DeckCoral
        } else {
            BrandPurple
        },
        animationSpec = tween(durationMillis = 260),
        label = "time_attack_bar_color"
    )

    val animatedScore by animateIntAsState(
        targetValue = currentPlayer?.score ?: 0,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "player_score_anim"
    )

    val rewardUnlockedMsg = stringResource(id = R.string.reward_ad_unlocked_toast)
    val rewardFailedMsg = stringResource(id = R.string.reward_ad_failed_toast)
    val outOfTokens = !isChaosWheelMode &&
        currentPlayer != null &&
        currentPlayer.skipsRemaining <= 0 &&
        currentPlayer.replacesRemaining <= 0
    val showInGameRewardOption = outOfTokens && AdMobManager.isRewardedReady

    LaunchedEffect(showInGameRewardOption) {
        if (showInGameRewardOption) {
            AnalyticsTracker.trackRewardedAdAvailable("in_game_out_of_tokens")
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundCream)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Bar
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TactileCard(
                            modifier = Modifier.size(40.dp),
                            containerColor = SurfaceWhite,
                            cornerRadius = 20.dp,
                            shadowOffset = 2.dp,
                            onClick = {
                                GameAudioManager.playButtonClick()
                                onBackToHome()
                            }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("✕", color = InkBlack, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                        }

                        TactileCard(
                            modifier = Modifier.size(40.dp),
                            containerColor = if (isMuted) BackgroundCream else SurfaceWhite,
                            cornerRadius = 20.dp,
                            shadowOffset = 2.dp,
                            onClick = { GameAudioManager.toggleMute() }
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(if (isMuted) "🔇" else "🔊", fontSize = 15.sp)
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = Pair(
                            isChaosWheelMode && (wheelPhase == ChaosWheelPhase.INPUT || wheelPhase == ChaosWheelPhase.SPIN),
                            currentPlayer?.id
                        ),
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { -it / 4 }) togetherWith
                                fadeOut(tween(180))
                        },
                        modifier = Modifier.weight(1f),
                        label = "top_player_header"
                    ) { (showWheelReady, _) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        ) {
                            if (showWheelReady) {
                                Text(
                                    text = stringResource(id = R.string.chaos_wheel_ready_label),
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = stringResource(id = R.string.chaos_wheel_players_count, engine.players.size),
                                    color = BrandPurple,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = currentPlayer?.name?.uppercase() ?: "",
                                        color = TextMuted,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val streak = currentPlayer?.currentStreak ?: 0
                                    if (streak >= 2) {
                                        Text(
                                            text = stringResource(id = R.string.streak_badge, streak),
                                            color = DeckCoral,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                }
                                Text(
                                    text = stringResource(id = R.string.summary_pts, animatedScore),
                                    color = DeckGreen,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    TactileCard(
                        containerColor = DeckAmber,
                        cornerRadius = 14.dp,
                        shadowOffset = 2.dp,
                        onClick = {
                            GameAudioManager.playButtonClick()
                            onFinishGame()
                        }
                    ) {
                        Text(
                            text = stringResource(id = R.string.leaderboard_short),
                            color = InkBlack,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                // Progress & Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val modeTitle = engine.currentGameMode.getTitle(currentLang)
                    val roundLimitStr = if (engine.totalRounds > 0)
                        engine.totalRounds.toString()
                    else
                        stringResource(id = R.string.unlimited_rounds)
                    val roundProgressStr = stringResource(
                        id = R.string.round_progress_format,
                        engine.roundCount,
                        roundLimitStr
                    )

                    Text(
                        text = "$modeTitle • $roundProgressStr",
                        color = InkBlack,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (engine.isTimeAttackEnabled && wheelPhase == ChaosWheelPhase.CARD) {
                        Text(
                            text = (if (isTimerPaused) "⏸ " else "") + "0:${secondsLeft.toString().padStart(2, '0')}",
                            color = if (secondsLeft <= 5) DeckCoral else BrandPurple,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(SurfaceWhite)
                        .border(1.5.dp, InkBlack, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .background(progressBarColor)
                    )
                }

                AnimatedVisibility(
                    visible = engine.statusMessage != null,
                    enter = fadeIn(tween(220)) + expandVertically(),
                    exit = fadeOut(tween(180)) + shrinkVertically()
                ) {
                    Text(
                        text = engine.statusMessage ?: "",
                        color = BrandPurple,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 2. Center Content: Group Challenge Input / Spinning Wheel / Playing Card
            val activeCenterStage = if (isChaosWheelMode) {
                if (wheelPhase == ChaosWheelPhase.SPIN || wheelPhase == ChaosWheelPhase.LANDED) {
                    ChaosWheelPhase.SPIN
                } else {
                    wheelPhase
                }
            } else {
                ChaosWheelPhase.CARD
            }

            AnimatedContent(
                targetState = activeCenterStage,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(
                        initialScale = 0.94f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                    )) togetherWith (fadeOut(tween(200)) + scaleOut(targetScale = 0.96f))
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                label = "game_center_stage"
            ) { stage ->
                when (stage) {
                    ChaosWheelPhase.INPUT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center
                        ) {
                            TactileCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = SurfaceWhite,
                                cornerRadius = 24.dp,
                                shadowOffset = 5.dp
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(DeckAmber, RoundedCornerShape(50))
                                            .border(1.5.dp, InkBlack, RoundedCornerShape(50))
                                            .padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.chaos_wheel_input_badge),
                                            color = InkBlack,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                    }

                                    Text(
                                        text = stringResource(id = R.string.chaos_wheel_input_subtitle),
                                        color = TextMuted,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 18.sp
                                    )

                                    OutlinedTextField(
                                        value = challengeInput,
                                        onValueChange = { challengeInput = it.take(MAX_CHALLENGE_INPUT_LENGTH) },
                                        placeholder = {
                                            Text(
                                                text = stringResource(id = R.string.chaos_wheel_input_placeholder),
                                                color = TextMuted,
                                                fontSize = 14.sp
                                            )
                                        },
                                        trailingIcon = if (challengeInput.isNotEmpty()) {
                                            {
                                                Text(
                                                    text = "✕",
                                                    color = TextMuted,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier
                                                        .clickable { challengeInput = "" }
                                                        .padding(8.dp)
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        minLines = 3,
                                        maxLines = 5,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(
                                            onDone = { lockChallengeAndProceedToSpin() }
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = BrandPurple,
                                            unfocusedBorderColor = InkBlack,
                                            focusedTextColor = InkBlack,
                                            unfocusedTextColor = InkBlack,
                                            cursorColor = BrandPurple
                                        )
                                    )

                                    // Suggestion + Reuse + Points chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            TactileCard(
                                                containerColor = DeckBlue,
                                                cornerRadius = 12.dp,
                                                shadowOffset = 2.dp,
                                                onClick = {
                                                    GameAudioManager.playCardSelect()
                                                    challengeInput = engine.drawSuggestionText(currentLang)
                                                }
                                            ) {
                                                Text(
                                                    text = stringResource(id = R.string.chaos_wheel_random_idea),
                                                    color = SurfaceWhite,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Black,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }

                                            if (engine.lastCustomChallengeText.isNotEmpty() && challengeInput.isEmpty()) {
                                                TactileCard(
                                                    containerColor = DeckGreen,
                                                    cornerRadius = 12.dp,
                                                    shadowOffset = 2.dp,
                                                    onClick = {
                                                        GameAudioManager.playCardSelect()
                                                        challengeInput = engine.lastCustomChallengeText
                                                        selectedPoints = engine.lastCustomChallengePoints
                                                    }
                                                ) {
                                                    Text(
                                                        text = stringResource(id = R.string.chaos_wheel_reuse_challenge),
                                                        color = SurfaceWhite,
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Black,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            listOf(10, 20, 30).forEach { pts ->
                                                val isSelected = selectedPoints == pts
                                                TactileCard(
                                                    containerColor = if (isSelected) BrandPurple else BackgroundCream,
                                                    cornerRadius = 12.dp,
                                                    shadowOffset = if (isSelected) 2.dp else 0.dp,
                                                    onClick = {
                                                        GameAudioManager.playButtonClick()
                                                        selectedPoints = pts
                                                    }
                                                ) {
                                                    Text(
                                                        text = "+$pts",
                                                        color = if (isSelected) SurfaceWhite else InkBlack,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Black,
                                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ChaosWheelPhase.SPIN, ChaosWheelPhase.LANDED -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            TactileCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = SurfaceWhite,
                                cornerRadius = 16.dp,
                                shadowOffset = 3.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${stringResource(id = R.string.chaos_wheel_active_penalty)} (+${currentCard?.points ?: selectedPoints})",
                                            color = BrandPurple,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black
                                        )
                                        Text(
                                            text = currentCard?.getText(currentLang) ?: challengeInput,
                                            color = InkBlack,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (wheelPhase == ChaosWheelPhase.SPIN && !isSpinning) {
                                        Text(
                                            text = stringResource(id = R.string.chaos_wheel_edit),
                                            color = BrandPurple,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            modifier = Modifier
                                                .clickable {
                                                    GameAudioManager.playButtonClick()
                                                    setWheelPhase(ChaosWheelPhase.INPUT)
                                                }
                                                .padding(start = 10.dp, top = 4.dp, bottom = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            AnimatedContent(
                                targetState = if (wheelPhase == ChaosWheelPhase.LANDED && landedPlayer != null) {
                                    landedPlayer.name
                                } else null,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + scaleIn(
                                        initialScale = 0.82f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                                    )) togetherWith fadeOut(tween(150))
                                },
                                label = "wheel_announcement"
                            ) { winnerName ->
                                if (winnerName != null) {
                                    TactileCard(
                                        containerColor = DeckGreen,
                                        cornerRadius = 16.dp,
                                        shadowOffset = 3.dp
                                    ) {
                                        Text(
                                            text = "🎯 ${stringResource(id = R.string.selected_player_announcement, winnerName)}",
                                            color = SurfaceWhite,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isSpinning) {
                                            stringResource(id = R.string.spinning_wheel_spinning)
                                        } else {
                                            stringResource(id = R.string.spinning_wheel_prompt)
                                        },
                                        color = InkBlack,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            SpinningWheelView(
                                players = engine.players,
                                targetPlayerIndex = targetPlayerIndex,
                                isSpinning = isSpinning,
                                highlightedPlayerIndex = if (wheelPhase == ChaosWheelPhase.LANDED) targetPlayerIndex else null,
                                centerLabel = stringResource(id = R.string.chaos_wheel_hub_spin),
                                onWheelClick = if (wheelPhase == ChaosWheelPhase.SPIN && !isSpinning) {
                                    { triggerWheelSpin() }
                                } else {
                                    null
                                },
                                onSpinFinished = { selectedPlayer ->
                                    isSpinning = false
                                    landedPlayerId = selectedPlayer.id
                                    engine.selectPlayer(selectedPlayer)
                                    setWheelPhase(ChaosWheelPhase.LANDED)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    ChaosWheelPhase.CARD -> {
                        PlayingCardView(
                            card = currentCard,
                            timeLeftSeconds = if (
                                engine.isTimeAttackEnabled &&
                                isCardRevealed &&
                                wheelPhase == ChaosWheelPhase.CARD
                            ) secondsLeft else null,
                            revealImmediately = isChaosWheelMode,
                            isDoubleXpActive = currentPlayer?.hasDoubleXpNext == true,
                            onFlipFinished = { isCardRevealed = true },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 14.dp)
                        )
                    }
                }
            }

            // 3. Bottom Action Area
            AnimatedContent(
                targetState = if (isChaosWheelMode) wheelPhase else ChaosWheelPhase.CARD,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy),
                        initialOffsetY = { it / 3 }
                    )) togetherWith fadeOut(tween(150))
                },
                modifier = Modifier.fillMaxWidth(),
                label = "bottom_actions_stage"
            ) { actionPhase ->
                when {
                    isChaosWheelMode && actionPhase == ChaosWheelPhase.INPUT -> {
                        TactileButton(
                            text = stringResource(id = R.string.chaos_wheel_confirm_spin),
                            onClick = { lockChallengeAndProceedToSpin() },
                            enabled = challengeInput.isNotBlank(),
                            containerColor = BrandPurple
                        )
                    }
                    isChaosWheelMode && actionPhase == ChaosWheelPhase.SPIN -> {
                        TactileButton(
                            text = if (isSpinning) {
                                stringResource(id = R.string.spinning_wheel_spinning)
                            } else {
                                stringResource(id = R.string.spin_now)
                            },
                            onClick = { triggerWheelSpin() },
                            enabled = !isSpinning && engine.players.size >= 2,
                            containerColor = DeckAmber,
                            textColor = InkBlack,
                            playSound = false
                        )
                    }
                    isChaosWheelMode && actionPhase == ChaosWheelPhase.LANDED -> {
                        TactileButton(
                            text = stringResource(id = R.string.chaos_wheel_draw_card),
                            onClick = { setWheelPhase(ChaosWheelPhase.CARD) },
                            containerColor = BrandPurple
                        )
                    }
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val previewPoints = engine.previewEarnedPoints(currentCard, currentPlayer)
                            val canInteractWithCard = isCardRevealed && !actionLocked && currentCard != null

                            ActionChoiceBar(
                                badge = "✓",
                                label = stringResource(id = R.string.action_done, previewPoints),
                                barColor = DeckGreen,
                                enabled = canInteractWithCard,
                                onClick = {
                                    if (!canInteractWithCard) return@ActionChoiceBar
                                    actionLocked = true
                                    GameAudioManager.playActionDone()
                                    val completedDeck = currentCard?.deckType?.name ?: "UNKNOWN"
                                    val completedRound = engine.roundCount
                                    engine.completeCurrentChallenge()
                                    AnalyticsTracker.trackChallengeCompleted(
                                        modeId = engine.currentGameMode.id,
                                        deckType = completedDeck,
                                        roundNumber = completedRound,
                                        earnedPoints = previewPoints
                                    )
                                    if (isChaosWheelMode) {
                                        resetToNextChaosRound()
                                    }
                                    // Safe Interstitial: never during Secret Round, Death Wheel spin, or Game Over
                                    AdMobManager.maybeShowInterstitial(
                                        context = context,
                                        completedRounds = engine.completedRoundsCount,
                                        canShowInGameState = engine.canShowInterstitialNow() && !isSpinning
                                    )
                                }
                            )
                            if (!isChaosWheelMode) {
                                ActionChoiceBar(
                                    badge = "↻",
                                    label = "${stringResource(id = R.string.action_replace)} (${currentPlayer?.replacesRemaining ?: 0})",
                                    barColor = DeckAmber,
                                    enabled = canInteractWithCard && (currentPlayer?.replacesRemaining ?: 0) > 0,
                                    onClick = {
                                        if (!canInteractWithCard) return@ActionChoiceBar
                                        actionLocked = true
                                        GameAudioManager.playCardSelect()
                                        engine.replaceCurrentCard()
                                    }
                                )
                            }
                            ActionChoiceBar(
                                badge = "⏭",
                                label = "${stringResource(id = R.string.action_skip)} (${currentPlayer?.skipsRemaining ?: 0})",
                                barColor = DeckCoral,
                                enabled = canInteractWithCard && (currentPlayer?.skipsRemaining ?: 0) > 0,
                                onClick = {
                                    if (!canInteractWithCard) return@ActionChoiceBar
                                    actionLocked = true
                                    GameAudioManager.playActionSkip()
                                    val skipped = engine.skipCurrentChallenge()
                                    if (skipped && isChaosWheelMode) {
                                        resetToNextChaosRound()
                                    }
                                }
                            )

                            // Voluntary Rewarded Ad option ONLY when out of both Skip & Replace tokens
                            AnimatedVisibility(visible = showInGameRewardOption) {
                                TactileButton(
                                    text = stringResource(id = R.string.reward_ingame_button),
                                    containerColor = BrandPurple,
                                    height = 46.dp,
                                    fontSize = 12.sp,
                                    onClick = {
                                        AdMobManager.showRewarded(
                                            context = context,
                                            placement = "in_game_out_of_tokens",
                                            onRewardEarned = {
                                                onGrantInGameRewardTokens()
                                                GameAudioManager.playCelebrationFanfare()
                                                Toast.makeText(context, rewardUnlockedMsg, Toast.LENGTH_SHORT).show()
                                            },
                                            onFailed = {
                                                Toast.makeText(context, rewardFailedMsg, Toast.LENGTH_SHORT).show()
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Confetti burst when Chaos Wheel lands on a player
        ConfettiBurstOverlay(
            triggerKey = if (isChaosWheelMode && wheelPhase == ChaosWheelPhase.LANDED) {
                "${engine.roundCount}_${landedPlayer?.id}"
            } else {
                null
            },
            originYFraction = 0.42f
        )
    }
}

@Composable
private fun ActionChoiceBar(
    badge: String,
    label: String,
    barColor: Color,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = tween(durationMillis = 180),
        label = "action_bar_alpha"
    )

    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = animatedAlpha },
        containerColor = barColor,
        cornerRadius = 16.dp,
        shadowOffset = if (enabled) 4.dp else 0.dp,
        onClick = if (enabled) onClick else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(SurfaceWhite.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = SurfaceWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                text = label,
                color = SurfaceWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
