package com.thienanz.drinkordare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.data.LanguageManager
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted

@Composable
fun DeckSelectionScreen(
    initialDecks: Set<DeckType>,
    initialDifficulty: DifficultyLevel,
    initialTimeAttack: Boolean,
    timeAttackSeconds: Int = 20,
    initialTotalRounds: Int = 15,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
    onStartMatch: (Set<DeckType>, DifficultyLevel, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDecks by remember(initialDecks) { mutableStateOf(initialDecks) }
    var selectedDifficulty by remember(initialDifficulty) { mutableStateOf(initialDifficulty) }
    var timeAttackEnabled by remember(initialTimeAttack) { mutableStateOf(initialTimeAttack) }
    var selectedTotalRounds by remember(initialTotalRounds) { mutableIntStateOf(initialTotalRounds) }
    val currentLang = LanguageManager.currentLanguage

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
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
                        onBack()
                    }
                ) {
                    Text(
                        text = stringResource(id = R.string.back_to_players),
                        color = InkBlack,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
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
                        color = TextMuted,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(id = R.string.deck_select_modes),
                color = InkBlack,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DeckType.entries.forEach { deck ->
                    val isSelected = deck in selectedDecks
                    TactileCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = if (isSelected) deck.accentColor else SurfaceWhite,
                        cornerRadius = 15.dp,
                        shadowOffset = if (isSelected) 4.dp else 2.dp,
                        onClick = {
                            GameAudioManager.playCardSelect()
                            selectedDecks = if (isSelected && selectedDecks.size > 1) {
                                selectedDecks - deck
                            } else {
                                selectedDecks + deck
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${deck.badgeSymbol} ${deck.getDisplayName(currentLang).uppercase()}",
                                    color = if (isSelected) SurfaceWhite else deck.accentColor,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = deck.getSubtitle(currentLang),
                                    color = if (isSelected) SurfaceWhite.copy(alpha = 0.9f) else TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = if (isSelected) stringResource(id = R.string.deck_selected)
                                else stringResource(id = R.string.deck_select),
                                color = if (isSelected) SurfaceWhite else TextMuted,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.match_length_title),
                color = InkBlack,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            val roundOptions = listOf(10, 15, 20, 30, -1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                roundOptions.forEach { rounds ->
                    val isSelected = rounds == selectedTotalRounds
                    val label = if (rounds > 0) {
                        stringResource(id = R.string.rounds_count_label, rounds)
                    } else {
                        stringResource(id = R.string.unlimited_rounds)
                    }
                    TactileCard(
                        modifier = Modifier.weight(1f),
                        containerColor = if (isSelected) DeckGreen else SurfaceWhite,
                        cornerRadius = 12.dp,
                        shadowOffset = if (isSelected) 3.dp else 1.dp,
                        onClick = {
                            GameAudioManager.playButtonClick()
                            selectedTotalRounds = rounds
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp, horizontal = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) SurfaceWhite else InkBlack,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.difficulty_title),
                color = InkBlack,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Responsive 2x2 grid for Difficulty chips so small screens never clip Vietnamese labels
            val levels = DifficultyLevel.entries
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                levels.chunked(2).forEach { rowLevels ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowLevels.forEach { level ->
                            val isSelected = level == selectedDifficulty
                            TactileCard(
                                modifier = Modifier.weight(1f),
                                containerColor = if (isSelected) BrandPurple else SurfaceWhite,
                                cornerRadius = 12.dp,
                                shadowOffset = if (isSelected) 3.dp else 1.dp,
                                onClick = {
                                    GameAudioManager.playButtonClick()
                                    selectedDifficulty = level
                                }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 11.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = level.getDisplayName(currentLang),
                                        color = if (isSelected) SurfaceWhite else InkBlack,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = if (timeAttackEnabled) DeckAmber.copy(alpha = 0.25f) else SurfaceWhite,
                cornerRadius = 14.dp,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(id = R.string.time_attack_title_dynamic, timeAttackSeconds),
                            color = InkBlack,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = stringResource(id = R.string.time_attack_desc),
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = timeAttackEnabled,
                        onCheckedChange = {
                            GameAudioManager.playButtonClick()
                            timeAttackEnabled = it
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = SurfaceWhite,
                            checkedTrackColor = BrandPurple
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(10.dp))
        TactileButton(
            text = stringResource(id = R.string.start_game),
            onClick = { onStartMatch(selectedDecks, selectedDifficulty, timeAttackEnabled, selectedTotalRounds) },
            containerColor = BrandPurple
        )
    }
}
