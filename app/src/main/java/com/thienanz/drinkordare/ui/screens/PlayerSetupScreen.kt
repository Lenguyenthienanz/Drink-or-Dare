package com.thienanz.drinkordare.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.engine.GameMode
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.launch

private const val MAX_NAME_LENGTH = 20

@Composable
fun PlayerSetupScreen(
    initialPlayers: List<Player>,
    selectedMode: GameMode,
    onBackToHome: () -> Unit,
    onContinue: (List<Player>) -> Unit,
    continueLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val minPlayers = selectedMode.minPlayers
    val maxPlayers = selectedMode.maxPlayers
    val currentLang = LanguageManager.currentLanguage
    val haptic = LocalHapticFeedback.current

    var players by remember(selectedMode.id) {
        mutableStateOf(initialPlayers.take(maxPlayers))
    }
    var nameInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    val errEmpty = stringResource(id = R.string.setup_err_empty)
    val errMax = stringResource(id = R.string.setup_err_max_dynamic, maxPlayers)
    val errDuplicate = stringResource(id = R.string.setup_err_duplicate)

    fun triggerErrorShake(message: String) {
        errorText = message
        GameAudioManager.playErrorBuzz()
        GameAudioManager.triggerHaptic(haptic, HapticFeedbackType.LongPress)
        coroutineScope.launch {
            shakeOffset.snapTo(0f)
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 45))
            }
        }
    }

    fun addPlayer() {
        val trimmed = nameInput.trim().take(MAX_NAME_LENGTH)
        when {
            trimmed.isEmpty() -> triggerErrorShake(errEmpty)
            players.size >= maxPlayers -> triggerErrorShake(errMax)
            players.any { it.name.equals(trimmed, ignoreCase = true) } -> triggerErrorShake(errDuplicate)
            else -> {
                GameAudioManager.playCardSelect()
                players = players + Player(name = trimmed)
                nameInput = ""
                errorText = null
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TactileCard(
                    containerColor = SurfaceWhite,
                    cornerRadius = 12.dp,
                    shadowOffset = 2.dp,
                    onClick = {
                        GameAudioManager.playButtonClick()
                        onBackToHome()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.back_to_home),
                        color = InkBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (players.isNotEmpty()) {
                        Text(
                            text = stringResource(id = R.string.setup_clear_all),
                            color = DeckCoral,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    GameAudioManager.playButtonClick()
                                    players = emptyList()
                                }
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = stringResource(id = R.string.setup_player_count_dynamic, players.size, maxPlayers),
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mode onboarding banner (concise 1-glance overview)
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = selectedMode.themeColor,
                cornerRadius = 16.dp,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = selectedMode.badgeSymbol, fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedMode.getTitle(currentLang),
                            color = SurfaceWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = selectedMode.getDescription(currentLang),
                            color = SurfaceWhite.copy(alpha = 0.92f),
                            fontSize = 11.5.sp,
                            lineHeight = 15.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.setup_title),
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Name input + Add button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = shakeOffset.value },
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = {
                        nameInput = it.take(MAX_NAME_LENGTH)
                        errorText = null
                    },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.setup_name_placeholder),
                            color = TextMuted
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addPlayer() }),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandPurple,
                        unfocusedBorderColor = InkBlack,
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedTextColor = InkBlack,
                        unfocusedTextColor = InkBlack,
                        cursorColor = BrandPurple
                    )
                )
                TactileButton(
                    text = stringResource(id = R.string.setup_add_button),
                    onClick = { addPlayer() },
                    containerColor = DeckGreen,
                    modifier = Modifier.weight(0.45f),
                    height = 54.dp,
                    fontSize = 13.sp,
                    playSound = false
                )
            }

            AnimatedVisibility(
                visible = errorText != null,
                enter = fadeIn(tween(180)) + expandVertically(),
                exit = fadeOut(tween(150)) + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = errorText ?: "",
                        color = DeckCoral,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (players.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    TactileCard(
                        containerColor = SurfaceWhite,
                        cornerRadius = 16.dp,
                        shadowOffset = 3.dp
                    ) {
                        Text(
                            text = stringResource(id = R.string.setup_empty_hint, minPlayers),
                            color = TextMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(players, key = { _, p -> p.id }) { index, player ->
                        TactileCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem(
                                    fadeInSpec = tween(220),
                                    fadeOutSpec = tween(180),
                                    placementSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                ),
                            containerColor = SurfaceWhite,
                            cornerRadius = 14.dp,
                            shadowOffset = 3.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${index + 1}. ${player.name}",
                                    color = InkBlack,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = stringResource(id = R.string.setup_delete),
                                    color = DeckCoral,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .clickable {
                                            GameAudioManager.playButtonClick()
                                            players = players.filterNot { it.id == player.id }
                                        }
                                        .padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        TactileButton(
            text = if (players.size >= minPlayers)
                continueLabel ?: stringResource(id = R.string.setup_continue, players.size)
            else
                stringResource(id = R.string.setup_min_players, minPlayers),
            onClick = { onContinue(players) },
            enabled = players.size >= minPlayers,
            containerColor = BrandPurple
        )
    }
}
