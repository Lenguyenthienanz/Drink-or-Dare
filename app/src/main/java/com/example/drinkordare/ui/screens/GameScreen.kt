package com.example.drinkordare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.engine.GameEngine
import com.example.drinkordare.ui.components.PlayingCardView
import com.example.drinkordare.ui.components.TactileCard
import com.example.drinkordare.ui.theme.BackgroundCream
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite
import com.example.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun GameScreen(
    engine: GameEngine,
    onBackToHome: () -> Unit,
    onFinishGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentPlayer = engine.currentPlayer
    val currentCard = engine.currentCard

    var isCardRevealed by remember(engine.roundCount, currentCard?.id) {
        mutableStateOf(false)
    }

    var secondsLeft by remember(
        engine.isTimeAttackEnabled,
        engine.roundCount,
        currentCard?.id,
        isCardRevealed
    ) {
        mutableIntStateOf(engine.timeAttackSeconds)
    }

    LaunchedEffect(
        engine.isTimeAttackEnabled,
        engine.roundCount,
        currentCard?.id,
        isCardRevealed
    ) {
        if (!engine.isTimeAttackEnabled || !isCardRevealed) return@LaunchedEffect
        secondsLeft = engine.timeAttackSeconds
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
        }
        engine.onTimeExpired()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Thanh trên cùng giống màn hình Quiz bên phải trong ảnh mẫu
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

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ĐIỂM CỦA ${currentPlayer?.name?.uppercase() ?: ""}",
                        color = TextMuted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "${currentPlayer?.score ?: 0}",
                        color = DeckGreen,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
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

            // Thanh tiến trình lượt chơi & thời gian
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LƯỢT #${engine.roundCount} • TỚI LƯỢT: ${currentPlayer?.name ?: ""}",
                    color = InkBlack,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (engine.isTimeAttackEnabled) {
                    Text(
                        text = "0:${secondsLeft.toString().padStart(2, '0')}",
                        color = DeckCoral,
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
                val progress = if (engine.isTimeAttackEnabled && isCardRevealed) {
                    (secondsLeft.toFloat() / engine.timeAttackSeconds.toFloat()).coerceIn(0f, 1f)
                } else {
                    1f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(BrandPurple)
                )
            }

            engine.statusMessage?.let { msg ->
                Text(
                    text = msg,
                    color = BrandPurple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // 2. Lá bài chính ở giữa
        PlayingCardView(
            card = currentCard,
            timeLeftSeconds = if (engine.isTimeAttackEnabled && isCardRevealed) secondsLeft else null,
            onFlipFinished = { isCardRevealed = true },
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 16.dp)
        )

        // 3. Các nút hành động kiểu thẻ màu rực rỡ giống đáp án A, B, C trong ảnh mẫu
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ActionChoiceBar(
                badge = "✓",
                label = "HOÀN THÀNH (+${currentCard?.points ?: 0} ĐIỂM)",
                barColor = DeckGreen,
                enabled = true,
                onClick = { engine.completeCurrentChallenge() }
            )
            ActionChoiceBar(
                badge = "↻",
                label = "ĐỔI THẺ KHÁC (CÒN ${currentPlayer?.replacesRemaining ?: 0})",
                barColor = DeckAmber,
                enabled = (currentPlayer?.replacesRemaining ?: 0) > 0,
                onClick = { engine.replaceCurrentCard() }
            )
            ActionChoiceBar(
                badge = "⏭",
                label = "BỎ QUA AN TOÀN (CÒN ${currentPlayer?.skipsRemaining ?: 0})",
                barColor = DeckCoral,
                enabled = (currentPlayer?.skipsRemaining ?: 0) > 0,
                onClick = { engine.skipCurrentChallenge() }
            )
        }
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
    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f),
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