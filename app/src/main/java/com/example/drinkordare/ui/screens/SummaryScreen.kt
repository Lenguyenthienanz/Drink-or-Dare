package com.example.drinkordare.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.R
import com.example.drinkordare.model.Player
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
fun SummaryScreen(
    players: List<Player>,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rankedPlayers = players.sortedByDescending { it.score }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundBlack)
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
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CardDark, RoundedCornerShape(14.dp))
                            .border(1.5.dp, rankColor, RoundedCornerShape(14.dp))
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "#${index + 1}  ${player.name}",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(id = R.string.summary_pts, player.score),
                            color = rankColor,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
}
