package com.example.drinkordare.ui.screens

import android.app.Activity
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalContext
import com.example.drinkordare.ads.AdMobManager
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.engine.GameEngine
import com.example.drinkordare.engine.GameModes
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.components.ConfettiBurstOverlay
import com.example.drinkordare.ui.components.PlayingCardView
import com.example.drinkordare.ui.components.SpinningWheelView
import com.example.drinkordare.ui.components.TactileButton
import com.example.drinkordare.ui.components.TactileCard
import com.example.drinkordare.ui.theme.BackgroundCream
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite
import com.example.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class ChaosWheelPhase {
    INPUT,
    SPIN,
    LANDED,
    CARD
}

@Composable
fun GameScreen(
    engine: GameEngine,
    onBackToHome: () -> Unit,
    onFinishGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity

    AnimatedContent(
        targetState = engine.secretRoundManager.isSecretRoundActive,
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
        modifier = modifier.safeDrawingPadding(),
        label = "secret_round_transition"
    ) { isSecretActive ->
        if (isSecretActive) {
            SecretRoundScreen(
                manager = engine.secretRoundManager,
                playerName = engine.currentPlayer?.name ?: "",
                onComplete = { points ->
                    engine.completeSecretChallenge(points)
                    if (engine.shouldShowInterstitial() && activity != null) {
                        AdMobManager.showInterstitial(activity) {}
                    }
                },
                onSkip = {
                    engine.skipSecretChallenge()
                }
            )
        } else {
            MainGameContent(
                engine = engine,
                onBackToHome = onBackToHome,
                onFinishGame = onFinishGame
            )
        }
    }
}

@Composable
private fun MainGameContent(
    engine: GameEngine,
    onBackToHome: () -> Unit,
    onFinishGame: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val currentPlayer = engine.currentPlayer
    val currentCard = engine.currentCard
    val currentLang = LanguageManager.currentLanguage
    val isChaosWheelMode = engine.currentGameMode.id == GameModes.CHAOS_WHEEL.id
    val keyboardController = LocalSoftwareKeyboardController.current

    var isCardRevealed by remember(engine.roundCount, currentCard?.id) {
        mutableStateOf(false)
    }
    var actionLocked by remember { mutableStateOf(false) }

    var challengeInput by remember { mutableStateOf("") }
    var selectedPoints by remember { mutableIntStateOf(20) }
    var isSpinning by remember { mutableStateOf(false) }
    var targetPlayerIndex by remember { mutableStateOf<Int?>(null) }
    var landedPlayer by remember { mutableStateOf<Player?>(null) }
    var wheelPhase by remember {
        mutableStateOf(if (isChaosWheelMode) ChaosWheelPhase.INPUT else ChaosWheelPhase.CARD)
    }

    fun lockChallengeAndProceedToSpin() {
        if (challengeInput.isBlank()) return
        keyboardController?.hide()
        engine.setCustomChallenge(challengeInput, selectedPoints)
        targetPlayerIndex = null
        landedPlayer = null
        wheelPhase = ChaosWheelPhase.SPIN
    }

    LaunchedEffect(actionLocked) {
        if (actionLocked) {
            delay(500)
            actionLocked = false
        }
    }

    fun triggerWheelSpin() {
        if (!isSpinning && engine.players.isNotEmpty()) {
            engine.clearStatusMessage()
            landedPlayer = null
            targetPlayerIndex = engine.players.indices.random(Random.Default)
            isSpinning = true
        }
    }

    fun resetToNextChaosRound() {
        challengeInput = ""
        targetPlayerIndex = null
        landedPlayer = null
        wheelPhase = ChaosWheelPhase.INPUT
    }

    LaunchedEffect(wheelPhase, landedPlayer) {
        if (isChaosWheelMode && wheelPhase == ChaosWheelPhase.LANDED && landedPlayer != null) {
            delay(1500L)
            wheelPhase = ChaosWheelPhase.CARD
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
            secondsLeft -= 1
        }
        engine.onTimeExpired()
        if (isChaosWheelMode) {
            resetToNextChaosRound()
        }
    }

    val targetProgress = if (
        engine.isTimeAttackEnabled &&
        isCardRevealed &&
        wheelPhase == ChaosWheelPhase.CARD
    ) {
        (secondsLeft.toFloat() / engine.timeAttackSeconds.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 950, easing = LinearEasing),
        label = "time_attack_progress"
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
                    TactileCard(
                        modifier = Modifier.size(42.dp),
                        containerColor = SurfaceWhite,
                        cornerRadius = 21.dp,
                        shadowOffset = 2.dp,
                        onClick = onBackToHome
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("✕", color = InkBlack, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        }
                    }

                    AnimatedContent(
                        targetState = Pair(
                            isChaosWheelMode && (wheelPhase == ChaosWheelPhase.INPUT || wheelPhase == ChaosWheelPhase.SPIN),
                            currentPlayer?.id
                        ),
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { -it / 4 }) togetherWith
                                (fadeOut(tween(180)))
                        },
                        label = "top_player_header"
                    ) { (showWheelReady, _) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            } else {
                                Text(
                                    text = currentPlayer?.name?.uppercase() ?: "",
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = stringResource(id = R.string.summary_pts, animatedScore),
                                    color = DeckGreen,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    TactileCard(
                        containerColor = DeckAmber,
                        cornerRadius = 14.dp,
                        shadowOffset = 2.dp,
                        onClick = onFinishGame
                    ) {
                        Text(
                            text = "🏆 BXH",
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
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (engine.isTimeAttackEnabled && wheelPhase == ChaosWheelPhase.CARD) {
                        Text(
                            text = "0:${secondsLeft.toString().padStart(2, '0')}",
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
                                        onValueChange = { challengeInput = it },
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

                                    // Suggestion chip + Points chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TactileCard(
                                            containerColor = DeckBlue,
                                            cornerRadius = 12.dp,
                                            shadowOffset = 2.dp,
                                            onClick = {
                                                challengeInput = engine.drawSuggestionText(currentLang)
                                            }
                                        ) {
                                            Text(
                                                text = stringResource(id = R.string.chaos_wheel_random_idea),
                                                color = SurfaceWhite,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Black,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(10, 20, 30).forEach { pts ->
                                                val isSelected = selectedPoints == pts
                                                TactileCard(
                                                    containerColor = if (isSelected) BrandPurple else BackgroundCream,
                                                    cornerRadius = 12.dp,
                                                    shadowOffset = if (isSelected) 2.dp else 0.dp,
                                                    onClick = { selectedPoints = pts }
                                                ) {
                                                    Text(
                                                        text = "+$pts",
                                                        color = if (isSelected) SurfaceWhite else InkBlack,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Black,
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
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
                            // Locked-in challenge banner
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
                                                .clickable { wheelPhase = ChaosWheelPhase.INPUT }
                                                .padding(start = 10.dp, top = 4.dp, bottom = 4.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            AnimatedContent(
                                targetState = if (wheelPhase == ChaosWheelPhase.LANDED && landedPlayer != null) {
                                    landedPlayer!!.name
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
                                    landedPlayer = selectedPlayer
                                    engine.selectPlayer(selectedPlayer)
                                    wheelPhase = ChaosWheelPhase.LANDED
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
                            onFlipFinished = { isCardRevealed = true },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(vertical = 16.dp)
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
                            enabled = !isSpinning,
                            containerColor = DeckAmber,
                            textColor = InkBlack
                        )
                    }
                    isChaosWheelMode && actionPhase == ChaosWheelPhase.LANDED -> {
                        TactileButton(
                            text = stringResource(id = R.string.chaos_wheel_draw_card),
                            onClick = { wheelPhase = ChaosWheelPhase.CARD },
                            containerColor = BrandPurple
                        )
                    }
                    else -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            val cardPoints = currentCard?.let {
                                engine.currentGameMode.calculatePoints(it, engine.isTimeAttackEnabled)
                            } ?: 0
                            ActionChoiceBar(
                                badge = "✓",
                                label = stringResource(id = R.string.action_done, cardPoints),
                                barColor = DeckGreen,
                                enabled = !actionLocked,
                                onClick = {
                                    if (actionLocked) return@ActionChoiceBar
                                    actionLocked = true
                                    engine.completeCurrentChallenge()
                                    if (engine.shouldShowInterstitial() && activity != null) {
                                        AdMobManager.showInterstitial(activity) {}
                                    }
                                    if (isChaosWheelMode) {
                                        resetToNextChaosRound()
                                    }
                                }
                            )
                            if (!isChaosWheelMode) {
                                ActionChoiceBar(
                                    badge = "↻",
                                    label = "${stringResource(id = R.string.action_replace)} (${currentPlayer?.replacesRemaining ?: 0})",
                                    barColor = DeckAmber,
                                    enabled = (!actionLocked) && (currentPlayer?.replacesRemaining ?: 0) > 0,
                                    onClick = { 
                                        if (actionLocked) return@ActionChoiceBar
                                        actionLocked = true
                                        engine.replaceCurrentCard() 
                                    }
                                )
                            }
                            ActionChoiceBar(
                                badge = "⏭",
                                label = "${stringResource(id = R.string.action_skip)} (${currentPlayer?.skipsRemaining ?: 0})",
                                barColor = DeckCoral,
                                enabled = (!actionLocked) && (currentPlayer?.skipsRemaining ?: 0) > 0,
                                onClick = {
                                    if (actionLocked) return@ActionChoiceBar
                                    actionLocked = true
                                    val skipped = engine.skipCurrentChallenge()
                                    if (skipped && isChaosWheelMode) {
                                        resetToNextChaosRound()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Pháo giấy chúc mừng khi vòng quay dừng trúng người chơi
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
                letterSpacing = 0.5.sp
            )
        }
    }
}
