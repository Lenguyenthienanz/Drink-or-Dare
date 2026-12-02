package com.example.drinkordare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.ui.theme.CardDark
import com.example.drinkordare.ui.theme.NeonPink
import com.example.drinkordare.ui.theme.NeonPurple
import com.example.drinkordare.ui.theme.TextPrimary

@Composable
fun NeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isPrimaryGradient: Boolean = true,
    accentColor: Color = NeonPink,
    height: Dp = 54.dp,
    fontSize: TextUnit = 16.sp
) {
    val shape = RoundedCornerShape(16.dp)
    val gradientBrush = Brush.horizontalGradient(
        colors = listOf(NeonPurple, NeonPink)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .alpha(if (enabled) 1f else 0.45f)
            .shadow(
                elevation = if (enabled) 16.dp else 0.dp,
                shape = shape,
                ambientColor = if (isPrimaryGradient) NeonPurple else accentColor,
                spotColor = if (isPrimaryGradient) NeonPink else accentColor
            )
            .clip(shape)
            .background(
                brush = if (isPrimaryGradient) {
                    gradientBrush
                } else {
                    Brush.linearGradient(listOf(CardDark, CardDark))
                }
            )
            .then(
                if (!isPrimaryGradient) {
                    Modifier.border(1.5.dp, accentColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isPrimaryGradient) TextPrimary else accentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            maxLines = 1
        )
    }
}