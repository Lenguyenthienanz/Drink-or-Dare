package com.thienanz.drinkordare.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thienanz.drinkordare.audio.GameAudioManager
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.InkBlack
import com.thienanz.drinkordare.ui.theme.SurfaceWhite

/**
 * Khối thẻ nổi khối (Tactile Card) với viền đen đậm, phản hồi lực chạm lò xo và bóng đổ cứng đặc trưng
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
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val density = LocalDensity.current

    val isInteractivePressed = isPressed && onClick != null

    val scale by animateFloatAsState(
        targetValue = if (isInteractivePressed) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tactile_scale"
    )

    val maxPressTravelPx = with(density) { (shadowOffset - 1.dp).coerceAtLeast(0.dp).toPx() }
    val pressTranslationY by animateFloatAsState(
        targetValue = if (isInteractivePressed) maxPressTravelPx else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tactile_press_y"
    )

    val animatedContainerColor by animateColorAsState(
        targetValue = containerColor,
        animationSpec = tween(durationMillis = 180),
        label = "tactile_container_color"
    )

    val animatedBorderColor by animateColorAsState(
        targetValue = borderColor,
        animationSpec = tween(durationMillis = 180),
        label = "tactile_border_color"
    )

    Box(
        modifier = modifier
            .padding(bottom = shadowOffset)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        // Lớp bóng đổ cứng phía dưới giữ cố định để mặt thẻ lún xuống khi bấm
        if (shadowOffset > 0.dp) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 0.dp, y = shadowOffset)
                    .background(shadowColor, shape)
            )
        }
        // Mặt thẻ chính phía trên
        Box(
            modifier = Modifier
                .graphicsLayer {
                    translationY = pressTranslationY
                }
                .clip(shape)
                .background(animatedContainerColor, shape)
                .border(2.dp, animatedBorderColor, shape)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick
                        )
                    } else Modifier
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
    fontSize: TextUnit = 16.sp,
    playSound: Boolean = true
) {
    val animatedAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.45f,
        animationSpec = tween(durationMillis = 180),
        label = "tactile_button_alpha"
    )

    TactileCard(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = animatedAlpha },
        containerColor = containerColor,
        cornerRadius = 16.dp,
        shadowOffset = if (enabled) 4.dp else 0.dp,
        onClick = if (enabled) {
            {
                if (playSound) GameAudioManager.playButtonClick()
                onClick()
            }
        } else null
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
