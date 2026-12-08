package com.thienanz.drinkordare.ui.theme

import androidx.compose.ui.graphics.Color

// Nền sáng ấm thân thiện như giấy bài cao cấp
val BackgroundCream = Color(0xFFF7F7F5)
val SurfaceWhite = Color(0xFFFFFFFF)
val InkBlack = Color(0xFF18181B)       // Màu viền đậm & chữ chính
val TextMuted = Color(0xFF71717A)      // Màu chữ phụ

// Bảng màu rực rỡ cho từng bộ bài & nút bấm (lấy cảm hứng từ mẫu)
val BrandPurple = Color(0xFF5B46F6)    // Banner chính & nút chủ đạo
val DeckGreen = Color(0xFF16A34A)      // Truth - Xanh lá tươi
val DeckAmber = Color(0xFFF59E0B)      // Dare - Vàng cam năng động
val DeckCoral = Color(0xFFEF4444)      // Spicy - Đỏ san hô táo bạo
val DeckBlue = Color(0xFF3B82F6)       // Chaos - Xanh dương sôi động
val DeckViolet = Color(0xFF8B5CF6)     // Mystery - Tím bí ẩn

// Giữ lại các tên biến cũ để tương thích với GameEnums.kt nếu chưa đổi hết
val BackgroundBlack = BackgroundCream
val CardDark = SurfaceWhite
val NeonPurple = BrandPurple
val NeonPink = DeckCoral
val NeonCyan = DeckGreen
val NeonAmber = DeckAmber
val TextPrimary = InkBlack
val TextSecondary = TextMuted
