package com.example.drinkordare.ui.screens

import android.app.Activity
import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.ads.AdMobManager
import com.example.drinkordare.audio.GameAudioManager
import com.example.drinkordare.model.Player
import com.example.drinkordare.ui.components.ConfettiBurstOverlay
import com.example.drinkordare.ui.components.NeonButton
import com.example.drinkordare.ui.theme.BackgroundBlack
import com.example.drinkordare.ui.theme.CardDark
import com.example.drinkordare.ui.theme.NeonAmber
import com.example.drinkordare.ui.theme.NeonCyan
import com.example.drinkordare.ui.theme.NeonPink
import com.example.drinkordare.ui.theme.NeonPurple
import com.example.drinkordare.ui.theme.TextPrimary
import com.example.drinkordare.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SummaryScreen(
    players: List<Player>,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedPlayers = remember(players) { players.sortedByDescending { it.score } }
    var animateScores by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(Unit) {
        animateScores = true
        GameAudioManager.playCelebrationFanfare()
        AdMobManager.loadRewarded(context)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "champion_pulse")
    val championScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "champion_row_scale"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.summary_winner_title),
                    color = NeonCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(id = R.string.summary_leaderboard),
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(rankedPlayers, key = { _, p -> p.id }) { index, player ->
                        val rankColor = when (index) {
                            0 -> NeonAmber
                            1 -> NeonCyan
                            2 -> NeonPink
                            else -> NeonPurple
                        }
                        LeaderboardRankRow(
                            index = index,
                            player = player,
                            rankColor = rankColor,
                            animateScore = animateScores,
                            extraScale = if (index == 0) championScale else 1f
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NeonButton(
                    text = "🎁 WATCH AD FOR +2 BONUS TOKENS",
                    onClick = {
                        if (activity != null) {
                            AdMobManager.showRewarded(
                                context = activity,
                                onRewardEarned = {
                                    Toast.makeText(context, "Bonus +2 Tokens Unlocked!", Toast.LENGTH_SHORT).show()
                                },
                                onFailed = {
                                    Toast.makeText(context, "Failed to load ad. Check connection.", Toast.LENGTH_SHORT).show()
                                }
                            )
                        }
                    },
                    isPrimaryGradient = false,
                    accentColor = NeonAmber
                )
                NeonButton(
                    text = stringResource(id = R.string.summary_play_again),
                    onClick = onPlayAgain,
                    isPrimaryGradient = true
                )
                NeonButton(
                    text = stringResource(id = R.string.summary_home),
                    onClick = onBackToHome,
                    isPrimaryGradient = false,
                    accentColor = TextSecondary
                )
            }
        }

        // Pháo giấy chúc mừng nhà vô địch khi vào màn tổng kết
        ConfettiBurstOverlay(
            triggerKey = rankedPlayers.firstOrNull()?.id ?: "summary",
            originYFraction = 0.22f,
            particleCount = 56
        )
    }
}

@Composable
private fun LeaderboardRankRow(
    index: Int,
    player: Player,
    rankColor: Color,
    animateScore: Boolean,
    extraScale: Float
) {
    val enterProgress = remember(player.id) { Animatable(0f) }

    LaunchedEffect(player.id) {
        delay(index * 75L)
        enterProgress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }

    val displayedScore by animateIntAsState(
        targetValue = if (animateScore) player.score else 0,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "summary_score_${player.id}"
    )

    val p = enterProgress.value
    val rankBadge = when (index) {
        0 -> "👑 #1"
        1 -> "🥈 #2"
        2 -> "🥉 #3"
        else -> "#${index + 1}"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = p.coerceIn(0f, 1f)
                translationX = (1f - p) * 36f
                val s = (0.92f + 0.08f * p) * extraScale
                scaleX = s
                scaleY = s
            }
            .background(CardDark, RoundedCornerShape(14.dp))
            .border(if (index == 0) 2.dp else 1.5.dp, rankColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$rankBadge  ${player.name}",
            color = TextPrimary,
            fontSize = 16.sp,
            fontWeight = if (index == 0) FontWeight.Black else FontWeight.Bold
        )
        Text(
            text = stringResource(id = R.string.summary_pts, displayedScore),
            color = rankColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Black
        )
    }
}
