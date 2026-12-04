package com.example.drinkordare.ui.screens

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.components.NeonButton
import com.example.drinkordare.ui.theme.BackgroundBlack
import com.example.drinkordare.ui.theme.CardDark
import com.example.drinkordare.ui.theme.NeonCyan
import com.example.drinkordare.ui.theme.NeonPink
import com.example.drinkordare.ui.theme.NeonPurple
import com.example.drinkordare.ui.theme.TextPrimary
import com.example.drinkordare.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun PlayerSetupScreen(
    initialPlayers: List<Player>,
    onBackToHome: () -> Unit,
    onContinue: (List<Player>) -> Unit,
    minPlayers: Int = 2,
    continueLabel: String? = null,
    modifier: Modifier = Modifier
) {
    var players by remember { mutableStateOf(initialPlayers) }
    var nameInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }
    val coroutineScope = rememberCoroutineScope()

    val errEmpty = stringResource(id = R.string.setup_err_empty)
    val errMax = stringResource(id = R.string.setup_err_max)
    val errDuplicate = stringResource(id = R.string.setup_err_duplicate)

    fun triggerErrorShake(message: String) {
        errorText = message
        coroutineScope.launch {
            shakeOffset.snapTo(0f)
            listOf(-18f, 18f, -12f, 12f, -6f, 0f).forEach { target ->
                shakeOffset.animateTo(target, tween(durationMillis = 45))
            }
        }
    }

    fun addPlayer() {
        val trimmed = nameInput.trim()
        when {
            trimmed.isEmpty() -> triggerErrorShake(errEmpty)
            players.size >= 12 -> triggerErrorShake(errMax)
            players.any { it.name.equals(trimmed, ignoreCase = true) } -> triggerErrorShake(errDuplicate)
            else -> {
                players = players + Player(name = trimmed)
                nameInput = ""
                errorText = null
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            // Thanh điều hướng trên cùng: Nút quay lại Home
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(id = R.string.back_to_home),
                    color = NeonCyan,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onBackToHome() }
                        .padding(vertical = 6.dp, horizontal = 4.dp)
                )
                Text(
                    text = stringResource(id = R.string.setup_player_count, players.size),
                    color = TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(id = R.string.setup_title),
                color = TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Ô nhập tên + nút Thêm (rung nhẹ khi nhập lỗi)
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
                        nameInput = it
                        errorText = null
                    },
                    placeholder = {
                        Text(
                            text = stringResource(id = R.string.setup_name_placeholder),
                            color = TextSecondary
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { addPlayer() }),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonPink,
                        unfocusedBorderColor = NeonPurple,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = NeonPink
                    )
                )
                NeonButton(
                    text = stringResource(id = R.string.setup_add_button),
                    onClick = { addPlayer() },
                    isPrimaryGradient = false,
                    accentColor = NeonCyan,
                    modifier = Modifier.weight(0.45f),
                    height = 56.dp,
                    fontSize = 14.sp
                )
            }

            AnimatedVisibility(
                visible = errorText != null,
                enter = fadeIn(tween(180)) + expandVertically(),
                exit = fadeOut(tween(150)) + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = errorText ?: "", color = NeonPink, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Danh sách người chơi đã thêm với animation thêm/xóa mượt mà
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(players, key = { _, p -> p.id }) { index, player ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateItem(
                                fadeInSpec = tween(220),
                                fadeOutSpec = tween(180),
                                placementSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                            .background(CardDark, RoundedCornerShape(14.dp))
                            .border(1.dp, NeonPurple.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${index + 1}. ${player.name}",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(id = R.string.setup_delete),
                            color = NeonPink,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                players = players.filterNot { it.id == player.id }
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        NeonButton(
            text = if (players.size >= minPlayers)
                continueLabel ?: stringResource(id = R.string.setup_continue, players.size)
            else
                stringResource(id = R.string.setup_min_players, minPlayers),
            onClick = { onContinue(players) },
            enabled = players.size >= minPlayers
        )
    }
}
