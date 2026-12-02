package com.example.drinkordare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite

/**
 * Khối thẻ nổi khối (Tactile Card) với viền đen đậm và bóng đổ cứng đặc trưng
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceWhite,
    borderColor: Color = InkBlack,
    shadowColor: Color = InkBlack,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier.padding(bottom = shadowOffset)
    ) {
        // Lớp bóng đổ cứng phía dưới
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 0.dp, y = shadowOffset)
                .background(shadowColor, shape)
        )
        // Mặt thẻ chính phía trên
        Box(
            modifier = Modifier
                .clip(shape)
                .background(containerColor, shape)
                .border(2.dp, borderColor, shape)
                .then(
                    if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
                ),
            content = content
        )
    }
}

/**
 * Nút bấm nổi khối thân thiện, dễ chạm
 */
@Composable
fun TactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = BrandPurple,
    textColor: Color = SurfaceWhite,
    enabled: Boolean = true,
    height: Dp = 54.dp,
    fontSize: TextUnit = 16.sp
) {
    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.45f),
        containerColor = containerColor,
        cornerRadius = 16.dp,
        shadowOffset = if (enabled) 4.dp else 0.dp,
        onClick = if (enabled) onClick else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = textColor,
                fontSize = fontSize,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                maxLines = 1
            )
        }
    }
}