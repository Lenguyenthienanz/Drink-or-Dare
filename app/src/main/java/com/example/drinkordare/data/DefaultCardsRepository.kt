package com.example.drinkordare.data

import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel

object DefaultCardsRepository {

    val allCards: List<ChallengeCard> = listOf(
        // ================= 1. TRUTH =================
        ChallengeCard(
            id = "t_1",
            textVi = "Ai là người đầu tiên bạn nhắn tin mỗi sáng?",
            textEn = "Who is the first person you text every morning?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "t_2",
            textVi = "Món ăn nào ai cũng thích nhưng bạn lại ghét cay ghét đắng?",
            textEn = "What popular food does everyone love but you secretly hate?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "t_3",
            textVi = "Kể tên một thói quen kỳ lạ của bạn khi ở một mình.",
            textEn = "Name one weird habit you have when you're completely alone.",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "t_4",
            textVi = "Trong nhóm này, ai là người bạn nghĩ dễ bị lừa nhất?",
            textEn = "In this group, who do you think is the easiest to gull/trick?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "t_5",
            textVi = "Tin nhắn gần nhất bạn gửi mà sau đó hối hận là gì?",
            textEn = "What was the last text message you sent that you instantly regretted?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "t_6",
            textVi = "Bí mật lớn nhất bạn từng giấu bố mẹ là gì?",
            textEn = "What is the biggest secret you have ever hidden from your parents?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "t_7",
            textVi = "Nếu phải chọn một người trong phòng để cùng mắc kẹt trên đảo hoang, bạn chọn ai và tại sao?",
            textEn = "If stranded on a deserted island with one person here, who would you pick and why?",
            deckType = DeckType.TRUTH,
            difficulty = DifficultyLevel.FINAL_BOSS,
            points = 30
        ),

        // ================= 2. DARE =================
        ChallengeCard(
            id = "d_1",
            textVi = "Bắt chước tiếng kêu của một con vật do người bên trái chỉ định trong 10 giây.",
            textEn = "Imitate an animal sound chosen by the person on your left for 10 seconds.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "d_2",
            textVi = "Giữ biểu cảm nghiêm túc không cười trong khi cả nhóm cố chọc cười bạn trong 20 giây.",
            textEn = "Keep a straight poker face without laughing while the group tries to crack you up for 20s.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "d_3",
            textVi = "Đứng dậy catwalk một vòng quanh bàn theo phong cách người mẫu quốc tế.",
            textEn = "Do a fierce high-fashion runway catwalk around the table.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "d_4",
            textVi = "Để người bên phải chọn một bài hát và bạn phải nhảy theo đoạn điệp khúc.",
            textEn = "Let the person on your right pick a song, and you must dance to the chorus.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "d_5",
            textVi = "Gọi điện cho một người bạn bất kỳ và hát chúc mừng sinh nhật dù hôm nay không phải sinh nhật họ.",
            textEn = "Call a random friend and sing Happy Birthday even if it's not their birthday.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "d_6",
            textVi = "Plank 30 giây trong khi trả lời 3 câu hỏi nhanh từ cả nhóm.",
            textEn = "Hold a 30-second plank while answering 3 rapid-fire questions from the group.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "d_7",
            textVi = "Cho phép nhóm chọn một tấm ảnh bất kỳ trong thư viện ảnh gần đây của bạn để đăng story trong 15 phút.",
            textEn = "Let the group pick a recent photo from your gallery to post to your story for 15 minutes.",
            deckType = DeckType.DARE,
            difficulty = DifficultyLevel.FINAL_BOSS,
            points = 30
        ),

        // ================= 3. SPICY =================
        ChallengeCard(
            id = "s_1",
            textVi = "Mẫu người lý tưởng của bạn có 3 đặc điểm gì?",
            textEn = "What are the top 3 traits of your ideal crush or partner?",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "s_2",
            textVi = "Bạn từng crush thầm ai trong trường hoặc chỗ làm chưa?",
            textEn = "Have you ever had a secret crush on someone at school or work?",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "s_3",
            textVi = "Kể về buổi hẹn hò đầu tiên hoặc kỷ niệm ngại ngùng nhất với người khác giới.",
            textEn = "Tell the story of your most awkward date or embarrassing moment with a crush.",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "s_4",
            textVi = "Trong nhóm này, ai có nụ cười cuốn hút nhất theo đánh giá của bạn?",
            textEn = "Who in this room has the most attractive smile according to you?",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "s_5",
            textVi = "Nhìn thẳng vào mắt người đối diện trong 15 giây không chớp mắt.",
            textEn = "Maintain intense eye contact with the person opposite you for 15 seconds without blinking.",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "s_6",
            textVi = "Tiết lộ điều táo bạo nhất bạn từng làm vì thích một ai đó.",
            textEn = "Reveal the boldest thing you have ever done to impress someone you liked.",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "s_7",
            textVi = "Đọc to tin nhắn thả thính hoặc lời tỏ tình sến súa nhất bạn từng gửi.",
            textEn = "Read out loud the cheesiest pickup line or flirty message you have ever sent.",
            deckType = DeckType.SPICY,
            difficulty = DifficultyLevel.FINAL_BOSS,
            points = 30
        ),

        // ================= 4. CHAOS =================
        ChallengeCard(
            id = "c_1",
            textVi = "Tất cả mọi người phải đổi chỗ ngồi cho nhau ngay lập tức, ai chậm nhất nhận thử thách phụ!",
            textEn = "Everyone must swap seats immediately! The last one seated takes a penalty mini-dare!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "c_2",
            textVi = "Từ giờ đến hết 2 lượt tới, bạn chỉ được nói chuyện bằng cách hát.",
            textEn = "For the next 2 turns, you are only allowed to speak by singing operatically.",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "c_3",
            textVi = "Cả nhóm chơi oẳn tù tì vòng tròn: ai thua phải uống một ngụm nước hoặc thực hiện 10 cái squat.",
            textEn = "Group Rock-Paper-Scissors circle: loser must perform 10 squats or take a sip!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "c_4",
            textVi = "Luật mới: Không ai được dùng từ 'Tôi' hoặc 'Tao' cho đến hết lượt tiếp theo.",
            textEn = "Global rule: Nobody can say the word 'I' or 'Me' until the next turn ends!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "c_5",
            textVi = "Tịch thu điện thoại của tất cả mọi người đặt úp xuống giữa bàn trong 10 phút!",
            textEn = "Confiscate everyone's phone face down in the middle of the table for 10 minutes!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "c_6",
            textVi = "Bạn và người bên trái phải buộc nhẹ cổ tay bằng dây/khăn và cùng hành động trong 2 lượt.",
            textEn = "Tie your wrist loosely to the person on your left; act in unison for 2 turns!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.HARD,
            points = 20
        ),
        ChallengeCard(
            id = "c_7",
            textVi = "Đảo ngược toàn bộ điểm số của người cao điểm nhất và người thấp điểm nhất hiện tại!",
            textEn = "Swap total scores between the highest and lowest scoring players right now!",
            deckType = DeckType.CHAOS,
            difficulty = DifficultyLevel.FINAL_BOSS,
            points = 30
        ),

        // ================= 5. MYSTERY =================
        ChallengeCard(
            id = "m_1",
            textVi = "Thẻ May Mắn: Bạn được cộng ngay 15 điểm mà không cần làm gì cả!",
            textEn = "Lucky Card: You instantly earn +15 free bonus points!",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.WARM_UP,
            points = 15
        ),
        ChallengeCard(
            id = "m_2",
            textVi = "Thẻ Quyền Lực: Bạn có quyền chỉ định bất kỳ ai trả lời thay câu hỏi tiếp theo.",
            textEn = "Power Token: Nominate any player to perform the next challenge in your place.",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.WARM_UP,
            points = 10
        ),
        ChallengeCard(
            id = "m_3",
            textVi = "Thẻ Nhân Đôi: Lượt thử thách kế tiếp của bạn sẽ được nhân đôi điểm thưởng.",
            textEn = "Double XP: Your next completed challenge awards double points!",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.NORMAL,
            points = 20
        ),
        ChallengeCard(
            id = "m_4",
            textVi = "Thẻ Bí Ẩn: Nhắm mắt lại và đoán xem ai đang chạm vào vai bạn (được đoán tối đa 2 lần).",
            textEn = "Blindfold Guess: Close your eyes and guess who taps your shoulder (2 attempts).",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.NORMAL,
            points = 15
        ),
        ChallengeCard(
            id = "m_5",
            textVi = "Thẻ Hồi Sinh: Bạn được hồi phục +1 lượt Skip và +1 lượt Replace.",
            textEn = "Revive Token: Instantly restore +1 Skip and +1 Replace token!",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.HARD,
            points = 15
        ),
        ChallengeCard(
            id = "m_6",
            textVi = "Thẻ Thách Đấu: Chọn 1 người chơi bất kỳ để thi đấu kéo búa bao 3 ván thắng 2.",
            textEn = "Duel Card: Challenge any player to Rock-Paper-Scissors (Best 2 out of 3).",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.HARD,
            points = 25
        ),
        ChallengeCard(
            id = "m_7",
            textVi = "Trùm Cuối Bí Ẩn: Cả nhóm cùng đặt ra một thử thách hợp lý cho bạn trong 30 giây!",
            textEn = "Mystery Boss: The entire group creates a custom dare for you within 30 seconds!",
            deckType = DeckType.MYSTERY,
            difficulty = DifficultyLevel.FINAL_BOSS,
            points = 35
        )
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
