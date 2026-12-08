package com.thienanz.drinkordare.ui.screens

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.R
import com.thienanz.drinkordare.ads.AdMobManager
import com.thienanz.drinkordare.analytics.AnalyticsTracker
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.model.Player
import com.thienanz.drinkordare.ui.components.ConfettiBurstOverlay
import com.thienanz.drinkordare.ui.components.TactileButton
import com.thienanz.drinkordare.ui.components.TactileCard
import com.thienanz.drinkordare.ui.theme.BackgroundCream
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckGreen
import com.thienanz.drinkordare.ui.theme.DeckViolet
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite
import com.thienanz.drinkordare.ui.theme.TextMuted
import kotlinx.coroutines.delay

@Composable
fun SummaryScreen(
    players: List<Player>,
    hasBonusUnlocked: Boolean,
    onGrantBonusTokens: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedPlayers = remember(players) { players.sortedByDescending { it.score } }
    var animateScores by remember { mutableStateOf(false) }
    var rewardClaimedLocally by rememberSaveable { mutableStateOf(hasBonusUnlocked) }
    val context = LocalContext.current
    val isRewardedReady = AdMobManager.isRewardedReady

    val rewardUnlockedToast = stringResource(id = R.string.reward_ad_unlocked_toast)
    val rewardFailedToast = stringResource(id = R.string.reward_ad_failed_toast)

    LaunchedEffect(Unit) {
        animateScores = true
        GameAudioManager.playCelebrationFanfare()
        AdMobManager.loadRewarded(context)
    }

    LaunchedEffect(isRewardedReady) {
        if (isRewardedReady && !rewardClaimedLocally) {
            AnalyticsTracker.trackRewardedAdAvailable("summary_bonus")
        }
    }

    val daredevil = remember(players) {
        players.filter { it.completedCount > 0 }.maxByOrNull { it.completedCount }
    }
    val dodger = remember(players) {
        players.filter { it.skipsUsed + it.replacesUsed > 0 }
            .maxByOrNull { it.skipsUsed + it.replacesUsed }
    }
    val streakKing = remember(players) {
        players.filter { it.bestStreak >= 2 }.maxByOrNull { it.bestStreak }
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
            .background(BackgroundCream)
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
                    color = BrandPurple,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.summary_leaderboard),
                    color = InkBlack,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(modifier = Modifier.height(14.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(rankedPlayers, key = { _, p -> p.id }) { index, player ->
                        val rankColor = when (index) {
                            0 -> DeckAmber
                            1 -> DeckGreen
                            2 -> DeckBlue
                            else -> SurfaceWhite
                        }
                        val isLightSurface = index > 2
                        LeaderboardRankRow(
                            index = index,
                            player = player,
                            cardColor = rankColor,
                            isLightSurface = isLightSurface,
                            animateScore = animateScores,
                            extraScale = if (index == 0) championScale else 1f
                        )
                    }

                    if (daredevil != null || dodger != null || streakKing != null) {
                        item(key = "party_awards_section") {
                            Column(
                                modifier = Modifier.padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(id = R.string.summary_awards_title),
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (daredevil != null) {
                                        PartyAwardChip(
                                            title = stringResource(id = R.string.award_daredevil),
                                            playerName = daredevil.name,
                                            stat = stringResource(id = R.string.award_completed_stat, daredevil.completedCount),
                                            accent = DeckCoral,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (streakKing != null) {
                                        PartyAwardChip(
                                            title = stringResource(id = R.string.award_streak),
                                            playerName = streakKing.name,
                                            stat = stringResource(id = R.string.award_streak_stat, streakKing.bestStreak),
                                            accent = BrandPurple,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (dodger != null) {
                                        PartyAwardChip(
                                            title = stringResource(id = R.string.award_dodger),
                                            playerName = dodger.name,
                                            stat = stringResource(id = R.string.award_dodged_stat, dodger.skipsUsed + dodger.replacesUsed),
                                            accent = DeckViolet,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TactileButton(
                    text = if (rewardClaimedLocally) {
                        stringResource(id = R.string.reward_summary_claimed)
                    } else {
                        stringResource(id = R.string.reward_summary_button)
                    },
                    enabled = !rewardClaimedLocally,
                    containerColor = if (rewardClaimedLocally) DeckGreen else DeckAmber,
                    textColor = if (rewardClaimedLocally) SurfaceWhite else InkBlack,
                    fontSize = 12.sp,
                    height = 50.dp,
                    onClick = {
                        AdMobManager.showRewarded(
                            context = context,
                            placement = "summary_bonus",
                            onRewardEarned = {
                                rewardClaimedLocally = true
                                onGrantBonusTokens()
                                GameAudioManager.playCelebrationFanfare()
                                Toast.makeText(context, rewardUnlockedToast, Toast.LENGTH_SHORT).show()
                            },
                            onFailed = {
                                Toast.makeText(context, rewardFailedToast, Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                )
                TactileButton(
                    text = stringResource(id = R.string.summary_play_again),
                    onClick = onPlayAgain,
                    containerColor = BrandPurple
                )
                TactileButton(
                    text = stringResource(id = R.string.summary_home),
                    onClick = onBackToHome,
                    containerColor = SurfaceWhite,
                    textColor = InkBlack
                )
            }
        }

        ConfettiBurstOverlay(
            triggerKey = rankedPlayers.firstOrNull()?.id ?: "summary",
            originYFraction = 0.22f,
            particleCount = 56
        )
    }
}

@Composable
private fun PartyAwardChip(
    title: String,
    playerName: String,
    stat: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    TactileCard(
        modifier = modifier,
        containerColor = SurfaceWhite,
        cornerRadius = 14.dp,
        shadowOffset = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = playerName,
                color = InkBlack,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stat,
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun LeaderboardRankRow(
    index: Int,
    player: Player,
    cardColor: Color,
    isLightSurface: Boolean,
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
    val textColor = when {
        index == 0 -> InkBlack
        isLightSurface -> InkBlack
        else -> SurfaceWhite
    }

    TactileCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = p.coerceIn(0f, 1f)
                translationX = (1f - p) * 36f
                val s = (0.92f + 0.08f * p) * extraScale
                scaleX = s
                scaleY = s
            },
        containerColor = cardColor,
        cornerRadius = 15.dp,
        shadowOffset = if (index == 0) 4.dp else 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$rankBadge  ${player.name}",
                color = textColor,
                fontSize = 16.sp,
                fontWeight = if (index == 0) FontWeight.Black else FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(id = R.string.summary_pts, displayedScore),
                color = textColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}
