package com.example.drinkordare.data


import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel

object DefaultCardsRepository {

    val allCards: List<ChallengeCard> = listOf(
        // ================= 1. TRUTH =================
        ChallengeCard("t_1", "Ai là người đầu tiên bạn nhắn tin mỗi sáng?", DeckType.TRUTH, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("t_2", "Món ăn nào ai cũng thích nhưng bạn lại ghét cay ghét đắng?", DeckType.TRUTH, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("t_3", "Kể tên một thói quen kỳ lạ của bạn khi ở một mình.", DeckType.TRUTH, DifficultyLevel.NORMAL, 15),
        ChallengeCard("t_4", "Trong nhóm này, ai là người bạn nghĩ dễ bị lừa nhất?", DeckType.TRUTH, DifficultyLevel.NORMAL, 15),
        ChallengeCard("t_5", "Tin nhắn gần nhất bạn gửi mà sau đó hối hận là gì?", DeckType.TRUTH, DifficultyLevel.HARD, 20),
        ChallengeCard("t_6", "Bí mật lớn nhất bạn từng giấu bố mẹ là gì?", DeckType.TRUTH, DifficultyLevel.HARD, 20),
        ChallengeCard("t_7", "Nếu phải chọn một người trong phòng để cùng mắc kẹt trên đảo hoang, bạn chọn ai và tại sao?", DeckType.TRUTH, DifficultyLevel.FINAL_BOSS, 30),

        // ================= 2. DARE =================
        ChallengeCard("d_1", "Bắt chước tiếng kêu của một con vật do người bên trái chỉ định trong 10 giây.", DeckType.DARE, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("d_2", "Giữ biểu cảm nghiêm túc không cười trong khi cả nhóm cố chọc cười bạn trong 20 giây.", DeckType.DARE, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("d_3", "Đứng dậy catwalk một vòng quanh bàn theo phong cách người mẫu quốc tế.", DeckType.DARE, DifficultyLevel.NORMAL, 15),
        ChallengeCard("d_4", "Để người bên phải chọn một bài hát và bạn phải nhảy theo đoạn điệp khúc.", DeckType.DARE, DifficultyLevel.NORMAL, 15),
        ChallengeCard("d_5", "Gọi điện cho một người bạn bất kỳ và hát chúc mừng sinh nhật dù hôm nay không phải sinh nhật họ.", DeckType.DARE, DifficultyLevel.HARD, 20),
        ChallengeCard("d_6", "Plank 30 giây trong khi trả lời 3 câu hỏi nhanh từ cả nhóm.", DeckType.DARE, DifficultyLevel.HARD, 20),
        ChallengeCard("d_7", "Cho phép nhóm chọn một tấm ảnh bất kỳ trong thư viện ảnh gần đây của bạn để đăng story trong 15 phút.", DeckType.DARE, DifficultyLevel.FINAL_BOSS, 30),

        // ================= 3. SPICY =================
        ChallengeCard("s_1", "Mẫu người lý tưởng của bạn có 3 đặc điểm gì?", DeckType.SPICY, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("s_2", "Bạn từng crush thầm ai trong trường hoặc chỗ làm chưa?", DeckType.SPICY, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("s_3", "Kể về buổi hẹn hò đầu tiên hoặc kỷ niệm ngại ngùng nhất với người khác giới.", DeckType.SPICY, DifficultyLevel.NORMAL, 15),
        ChallengeCard("s_4", "Trong nhóm này, ai có nụ cười cuốn hút nhất theo đánh giá của bạn?", DeckType.SPICY, DifficultyLevel.NORMAL, 15),
        ChallengeCard("s_5", "Nhìn thẳng vào mắt người đối diện trong 15 giây không chớp mắt.", DeckType.SPICY, DifficultyLevel.HARD, 20),
        ChallengeCard("s_6", "Tiết lộ điều táo bạo nhất bạn từng làm vì thích một ai đó.", DeckType.SPICY, DifficultyLevel.HARD, 20),
        ChallengeCard("s_7", "Đọc to tin nhắn thả thính hoặc lời tỏ tình sến súa nhất bạn từng gửi.", DeckType.SPICY, DifficultyLevel.FINAL_BOSS, 30),

        // ================= 4. CHAOS =================
        ChallengeCard("c_1", "Tất cả mọi người phải đổi chỗ ngồi cho nhau ngay lập tức, ai chậm nhất nhận thử thách phụ!", DeckType.CHAOS, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("c_2", "Từ giờ đến hết 2 lượt tới, bạn chỉ được nói chuyện bằng cách hát.", DeckType.CHAOS, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("c_3", "Cả nhóm chơi oẳn tù tì vòng tròn: ai thua phải uống một ngụm nước hoặc thực hiện 10 cái squat.", DeckType.CHAOS, DifficultyLevel.NORMAL, 15),
        ChallengeCard("c_4", "Luật mới: Không ai được dùng từ 'Tôi' hoặc 'Tao' cho đến hết lượt tiếp theo.", DeckType.CHAOS, DifficultyLevel.NORMAL, 15),
        ChallengeCard("c_5", "Tịch thu điện thoại của tất cả mọi người đặt úp xuống giữa bàn trong 10 phút!", DeckType.CHAOS, DifficultyLevel.HARD, 20),
        ChallengeCard("c_6", "Bạn và người bên trái phải buộc nhẹ cổ tay bằng dây/khăn và cùng hành động trong 2 lượt.", DeckType.CHAOS, DifficultyLevel.HARD, 20),
        ChallengeCard("c_7", "Đảo ngược toàn bộ điểm số của người cao điểm nhất và người thấp điểm nhất hiện tại!", DeckType.CHAOS, DifficultyLevel.FINAL_BOSS, 30),

        // ================= 5. MYSTERY =================
        ChallengeCard("m_1", "Thẻ May Mắn: Bạn được cộng ngay 15 điểm mà không cần làm gì cả!", DeckType.MYSTERY, DifficultyLevel.WARM_UP, 15),
        ChallengeCard("m_2", "Thẻ Quyền Lực: Bạn có quyền chỉ định bất kỳ ai trả lời thay câu hỏi tiếp theo.", DeckType.MYSTERY, DifficultyLevel.WARM_UP, 10),
        ChallengeCard("m_3", "Thẻ Nhân Đôi: Lượt thử thách kế tiếp của bạn sẽ được nhân đôi điểm thưởng.", DeckType.MYSTERY, DifficultyLevel.NORMAL, 20),
        ChallengeCard("m_4", "Thẻ Bí Ẩn: Nhắm mắt lại và đoán xem ai đang chạm vào vai bạn (được đoán tối đa 2 lần).", DeckType.MYSTERY, DifficultyLevel.NORMAL, 15),
        ChallengeCard("m_5", "Thẻ Hồi Sinh: Bạn được hồi phục +1 lượt Skip và +1 lượt Replace.", DeckType.MYSTERY, DifficultyLevel.HARD, 15),
        ChallengeCard("m_6", "Thẻ Thách Đấu: Chọn 1 người chơi bất kỳ để thi đấu kéo búa bao 3 ván thắng 2.", DeckType.MYSTERY, DifficultyLevel.HARD, 25),
        ChallengeCard("m_7", "Trùm Cuối Bí Ẩn: Cả nhóm cùng đặt ra một thử thách hợp lý cho bạn trong 30 giây!", DeckType.MYSTERY, DifficultyLevel.FINAL_BOSS, 35)
    )

    fun getCardsByFilter(
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            card.deckType in selectedDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }
}