package com.example.drinkordare.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.data.LanguageManager
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel
import com.example.drinkordare.ui.components.NeonButton
import com.example.drinkordare.ui.theme.BackgroundBlack
import com.example.drinkordare.ui.theme.CardDark
import com.example.drinkordare.ui.theme.NeonAmber
import com.example.drinkordare.ui.theme.NeonCyan
import com.example.drinkordare.ui.theme.NeonPink
import com.example.drinkordare.ui.theme.NeonPurple
import com.example.drinkordare.ui.theme.TextPrimary
import com.example.drinkordare.ui.theme.TextSecondary

@Composable
fun DeckSelectionScreen(
    initialDecks: Set<DeckType>,
    initialDifficulty: DifficultyLevel,
    initialTimeAttack: Boolean,
    initialTotalRounds: Int = 15,
    onBack: () -> Unit,
    onBackToHome: () -> Unit,
    onStartMatch: (Set<DeckType>, DifficultyLevel, Boolean, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDecks by remember { mutableStateOf(initialDecks) }
    var selectedDifficulty by remember { mutableStateOf(initialDifficulty) }
    var timeAttackEnabled by remember { mutableStateOf(initialTimeAttack) }
    var selectedTotalRounds by remember { mutableIntStateOf(initialTotalRounds) }
    val currentLang = LanguageManager.currentLanguage

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlack)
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
                Text(
                    text = stringResource(id = R.string.back_to_players),
                    color = NeonCyan,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onBack() }
                        .padding(vertical = 6.dp)
                )
                Text(
                    text = stringResource(id = R.string.back_to_home),
                    color = TextSecondary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onBackToHome() }
                        .padding(vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(id = R.string.deck_select_modes),
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            DeckType.entries.forEach { deck ->
                val isSelected = deck in selectedDecks
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) deck.accentColor else NeonPurple.copy(alpha = 0.25f),
                    animationSpec = tween(180),
                    label = "deck_border_color"
                )
                val borderWidth by animateDpAsState(
                    targetValue = if (isSelected) 2.dp else 1.dp,
                    animationSpec = tween(180),
                    label = "deck_border_width"
                )
                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.015f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "deck_scale"
                )
                val statusColor by animateColorAsState(
                    targetValue = if (isSelected) NeonCyan else TextSecondary,
                    animationSpec = tween(180),
                    label = "deck_status_color"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .background(CardDark, RoundedCornerShape(14.dp))
                        .border(
                            width = borderWidth,
                            color = borderColor,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            selectedDecks = if (isSelected && selectedDecks.size > 1) {
                                selectedDecks - deck
                            } else {
                                selectedDecks + deck
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = deck.getDisplayName(currentLang).uppercase(),
                            color = deck.accentColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = deck.getSubtitle(currentLang),
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        text = if (isSelected) stringResource(id = R.string.deck_selected) else stringResource(id = R.string.deck_select),
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.match_length_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            val roundOptions = listOf(10, 15, 20, 30, -1)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                roundOptions.forEach { rounds ->
                    val isSelected = rounds == selectedTotalRounds
                    val label = if (rounds > 0)
                        stringResource(id = R.string.rounds_count_label, rounds)
                    else
                        stringResource(id = R.string.unlimited_rounds)

                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) NeonCyan.copy(alpha = 0.22f) else CardDark,
                        animationSpec = tween(180),
                        label = "round_chip_bg"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (isSelected) NeonCyan else NeonPurple.copy(alpha = 0.3f),
                        animationSpec = tween(180),
                        label = "round_chip_border"
                    )
                    val chipScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "round_chip_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                            .background(
                                color = chipBg,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = chipBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedTotalRounds = rounds }
                            .padding(vertical = 12.dp, horizontal = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) TextPrimary else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(id = R.string.difficulty_title),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DifficultyLevel.entries.forEach { level ->
                    val isSelected = level == selectedDifficulty
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) NeonPink.copy(alpha = 0.22f) else CardDark,
                        animationSpec = tween(180),
                        label = "diff_chip_bg"
                    )
                    val chipBorder by animateColorAsState(
                        targetValue = if (isSelected) NeonPink else NeonPurple.copy(alpha = 0.3f),
                        animationSpec = tween(180),
                        label = "diff_chip_border"
                    )
                    val chipScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "diff_chip_scale"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer {
                                scaleX = chipScale
                                scaleY = chipScale
                            }
                            .background(
                                color = chipBg,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = chipBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedDifficulty = level }
                            .padding(vertical = 12.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = level.getDisplayName(currentLang),
                            color = if (isSelected) TextPrimary else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            val timeAttackBorder by animateColorAsState(
                targetValue = if (timeAttackEnabled) NeonAmber else NeonPurple.copy(alpha = 0.3f),
                animationSpec = tween(180),
                label = "time_attack_border"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardDark, RoundedCornerShape(14.dp))
                    .border(
                        width = if (timeAttackEnabled) 2.dp else 1.dp,
                        color = timeAttackBorder,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.time_attack_title),
                        color = NeonAmber,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(id = R.string.time_attack_desc),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = timeAttackEnabled,
                    onCheckedChange = { timeAttackEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = TextPrimary,
                        checkedTrackColor = NeonPink
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        NeonButton(
            text = stringResource(id = R.string.start_game),
            onClick = { onStartMatch(selectedDecks, selectedDifficulty, timeAttackEnabled, selectedTotalRounds) }
        )
    }
}
