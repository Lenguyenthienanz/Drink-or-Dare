package com.example.drinkordare.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.ui.components.TactileButton
import com.example.drinkordare.ui.components.TactileCard
import com.example.drinkordare.ui.theme.BackgroundCream
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.InkBlack
import com.example.drinkordare.ui.theme.SurfaceWhite
import com.example.drinkordare.ui.theme.TextMuted

@Composable
fun HomeScreen(
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundCream)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Header thân thiện kiểu ứng dụng game hiện đại
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Drink or Dare",
                    color = InkBlack,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "SẴN SÀNG KHUẤY ĐỘNG TIỆC TÙNG?",
                    color = TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }

            TactileCard(
                modifier = Modifier.size(48.dp),
                containerColor = DeckAmber,
                cornerRadius = 14.dp,
                shadowOffset = 3.dp
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "🍻", fontSize = 22.sp)
                }
            }
        }

        // 2. Banner chính màu tím nổi bật với nút PLAY trắng (giống thẻ Daily Challenge trong mẫu)
        TactileCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = BrandPurple,
            cornerRadius = 22.dp,
            shadowOffset = 5.dp,
            onClick = onStartClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .background(SurfaceWhite.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "2 – 12 NGƯỜI CHƠI",
                            color = SurfaceWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Party\nChallenge",
                        color = SurfaceWhite,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 28.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Chuyền máy • An toàn • Có Skip",
                        color = SurfaceWhite.copy(alpha = 0.85f),
                        fontSize = 12.sp
                    )
                }

                TactileCard(
                    modifier = Modifier.padding(start = 12.dp),
                    containerColor = SurfaceWhite,
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    onClick = onStartClick
                ) {
                    Text(
                        text = "PLAY",
                        color = InkBlack,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // 3. Thẻ Luật Chơi Nhanh (giống khối Jump Back In)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Luật Chơi An Toàn",
                color = InkBlack,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )
            TactileCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceWhite,
                cornerRadius = 16.dp,
                shadowOffset = 3.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .background(DeckBlue, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🛡️", fontSize = 22.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Không ép uống rượu bia",
                            color = InkBlack,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Mỗi người có sẵn lượt Skip & Replace miễn phí",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 4. Lưới 2x2 giới thiệu 4 Bộ Bài Rực Rỡ (giống Categories trong mẫu)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Các Bộ Bài Nổi Bật",
                color = InkBlack,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryPreviewTile(
                    deck = DeckType.TRUTH,
                    bgColor = DeckGreen,
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f)
                )
                CategoryPreviewTile(
                    deck = DeckType.DARE,
                    bgColor = DeckAmber,
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryPreviewTile(
                    deck = DeckType.SPICY,
                    bgColor = DeckCoral,
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f)
                )
                CategoryPreviewTile(
                    deck = DeckType.CHAOS,
                    bgColor = DeckBlue,
                    onClick = onStartClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        TactileButton(
            text = "BẮT ĐẦU VÁN MỚI",
            onClick = onStartClick,
            containerColor = BrandPurple
        )
    }
}

@Composable
private fun CategoryPreviewTile(
    deck: DeckType,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TactileCard(
        modifier = modifier,
        containerColor = bgColor,
        cornerRadius = 18.dp,
        shadowOffset = 4.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = deck.badgeSymbol, fontSize = 28.sp)
            Text(
                text = deck.displayName,
                color = SurfaceWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = deck.subtitle,
                color = SurfaceWhite.copy(alpha = 0.9f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}