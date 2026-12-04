package com.example.drinkordare.data

import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel

object DefaultCardsRepository {

    val allCards: List<ChallengeCard> = buildList {
        // ================= TRUTH CARDS (50+) =================
        val truthsVi = listOf(
            "Ai là người đầu tiên bạn nhắn tin mỗi sáng?",
            "Món ăn nào ai cũng thích nhưng bạn lại ghét cay ghét đắng?",
            "Kể tên một thói quen kỳ lạ của bạn khi ở một mình.",
            "Trong nhóm này, ai là người bạn nghĩ dễ bị lừa nhất?",
            "Tin nhắn gần nhất bạn gửi mà sau đó hối hận là gì?",
            "Bí mật lớn nhất bạn từng giấu bố mẹ là gì?",
            "Nếu phải chọn một người trong phòng để cùng mắc kẹt trên đảo hoang, bạn chọn ai và tại sao?",
            "Bạn từng crush thầm ai trong trường hoặc chỗ làm chưa?",
            "Điều kỳ cục nhất bạn từng làm khi ở nhà một mình là gì?",
            "Ai là người bạn muốn xin lỗi nhất trong cuộc đời?",
            "Khoảnh khắc xấu hổ nhất của bạn trước mặt người mình thích là gì?",
            "Bạn có từng nói dối bạn thân để trốn đi chơi chưa?",
            "Món quà tệ nhất bạn từng nhận được trong đời là gì?",
            "Nếu được đổi thân với một người trong phòng trong 24 giờ, bạn chọn ai?",
            "Điều ngốc nghếch nhất bạn từng tiêu tiền vào là gì?",
            "Bạn sợ điều gì nhất trên đời này?",
            "Ai là người bạn hay stalk trang cá nhân nhất trên mạng xã hội?",
            "Kỷ niệm đáng nhớ nhất trong buổi hẹn hò đầu tiên của bạn là gì?",
            "Bạn đã bao giờ khóc vì xem phim hoạt hình chưa?",
            "Điều điên rồ nhất bạn từng làm vì tình yêu là gì?",
            "Bạn có tin vào tình yêu sét đánh không?",
            "Lần gần đây nhất bạn khóc là vì chuyện gì?",
            "Biệt danh hồi nhỏ buồn cười nhất của bạn là gì?",
            "Bạn thích phần nào nhất trên cơ thể của mình?",
            "Nếu trúng số độc đắc, việc đầu tiên bạn làm là gì?",
            "Bạn có thói quen xấu nào mà mãi không sửa được?",
            "Ai là thần tượng lớn nhất thuở nhỏ của bạn?",
            "Điều gì ở bản thân khiến bạn tự hào nhất?",
            "Bạn đã bao giờ ăn trộm đồ của ai chưa, dù chỉ là cái kẹo?",
            "Giấc mơ kỳ lạ nhất mà bạn từng nhớ là gì?",
            "Bạn thích thời điểm nào nhất trong ngày và tại sao?",
            "Nơi lãng mạn nhất bạn từng đặt chân đến là ở đâu?",
            "Bạn nghĩ ai trong phòng này có khiếu hài hước nhất?",
            "Bạn từng viết thư tình cho ai chưa?",
            "Điều gì làm bạn cảm thấy thư giãn nhất sau một ngày mệt mỏi?",
            "Bạn có hay ghen tị với người khác trên mạng xã hội không?",
            "Mùi hương nào gợi cho bạn nhiều kỷ niệm nhất?",
            "Bạn thích mùa nào trong năm nhất?",
            "Điều dũng cảm nhất bạn từng làm trong đời là gì?",
            "Bạn có tin vào các hiện tượng siêu nhiên hay ma quỷ không?",
            "Kỷ niệm vui nhất với gia đình bạn là gì?",
            "Bạn thường làm gì khi không thể ngủ được vào ban đêm?",
            "Nếu có một điều ước thành sự thật ngay bây giờ, bạn ước gì?",
            "Bạn thích được người khác khen về điều gì nhất?",
            "Trò chơi điện tử hay board game yêu thích nhất của bạn là gì?",
            "Bạn đã bao giờ ngủ gật trong một cuộc họp hoặc lớp học quan trọng chưa?",
            "Điều gì ở người khác dễ làm bạn phật ý nhất?",
            "Bạn thích đi du lịch biển hay lên núi hơn?",
            "Bộ phim nào khiến bạn xem đi xem lại không chán?",
            "Nếu được quay ngược thời gian về quá khứ, bạn muốn thay đổi điều gì?"
        )

        val truthsEn = listOf(
            "Who is the first person you text every morning?",
            "What popular food does everyone love but you secretly hate?",
            "Name one weird habit you have when you're completely alone.",
            "In this group, who do you think is the easiest to trick?",
            "What was the last text message you sent that you instantly regretted?",
            "What is the biggest secret you have ever hidden from your parents?",
            "If stranded on a deserted island with one person here, who would you pick and why?",
            "Have you ever had a secret crush on someone at school or work?",
            "What is the weirdest thing you've ever done while home alone?",
            "Who is the person you want to apologize to the most in life?",
            "What was your most embarrassing moment in front of your crush?",
            "Have you ever lied to your best friend to avoid hanging out?",
            "What is the worst gift you have ever received?",
            "If you could switch bodies with someone in this room for 24 hours, who would it be?",
            "What is the stupidest thing you've ever spent money on?",
            "What are you most afraid of in this world?",
            "Who do you stalk the most on social media?",
            "What is your most memorable first date memory?",
            "Have you ever cried while watching a cartoon?",
            "What is the craziest thing you've ever done for love?",
            "Do you believe in love at first sight?",
            "What was the last thing that made you cry?",
            "What was your funniest childhood nickname?",
            "What is your favorite feature on your body?",
            "If you won the lottery, what is the very first thing you would do?",
            "What bad habit can you just not break?",
            "Who was your biggest childhood idol?",
            "What are you most proud of about yourself?",
            "Have you ever stolen anything, even just a piece of candy?",
            "What is the weirdest dream you can remember?",
            "What is your favorite time of day and why?",
            "What is the most romantic place you've ever visited?",
            "Who in this room do you think has the best sense of humor?",
            "Have you ever written a love letter to someone?",
            "What helps you relax the most after a long day?",
            "Do you ever get jealous of others on social media?",
            "What scent brings back the most memories for you?",
            "What is your favorite season of the year?",
            "What is the bravest thing you've ever done?",
            "Do you believe in ghosts or paranormal phenomena?",
            "What is your happiest family memory?",
            "What do you usually do when you can't sleep at night?",
            "If you had one wish right now, what would it be?",
            "What do you like being complimented on the most?",
            "What is your all-time favorite video game or board game?",
            "Have you ever fallen asleep during an important meeting or class?",
            "What personality trait in others annoys you the most?",
            "Would you rather vacation at the beach or in the mountains?",
            "What movie can you watch over and over without getting bored?",
            "If you could time travel, what past event would you change?"
        )

        for (i in truthsVi.indices) {
            val diff = when {
                i < 15 -> DifficultyLevel.WARM_UP
                i < 30 -> DifficultyLevel.NORMAL
                i < 42 -> DifficultyLevel.HARD
                else -> DifficultyLevel.FINAL_BOSS
            }
            add(
                ChallengeCard(
                    id = "t_gen_$i",
                    textVi = truthsVi[i],
                    textEn = truthsEn[i],
                    deckType = DeckType.TRUTH,
                    difficulty = diff,
                    points = 10 + (diff.levelOrder * 5)
                )
            )
        }

        // ================= DARE CARDS (50+) =================
        val daresVi = listOf(
            "Bắt chước tiếng kêu của một con vật do người bên trái chỉ định trong 10 giây.",
            "Giữ biểu cảm nghiêm túc không cười trong khi cả nhóm cố chọc cười bạn trong 20 giây.",
            "Đứng dậy catwalk một vòng quanh bàn theo phong cách người mẫu quốc tế.",
            "Để người bên phải chọn một bài hát và bạn phải nhảy theo đoạn điệp khúc.",
            "Gọi điện cho một người bạn bất kỳ và hát chúc mừng sinh nhật dù hôm nay không phải sinh nhật họ.",
            "Plank 30 giây trong khi trả lời 3 câu hỏi nhanh từ cả nhóm.",
            "Cho phép nhóm chọn một tấm ảnh bất kỳ trong thư viện ảnh gần đây để đăng story 15 phút.",
            "Tạo dáng chụp ảnh hài hước nhất có thể và giữ nguyên trong 15 giây.",
            "Nói một câu tỏ tình thật sến súa với món đồ vật gần bạn nhất.",
            "Đọc một bài thơ ngắn do bạn tự sáng tác ngay tại chỗ về một người trong phòng.",
            "Thử tài uốn dẻo ngón tay hoặc lưỡi theo cách kỳ lạ nhất.",
            "Đóng vai một bình luận viên bóng đá cuồng nhiệt tường thuật việc uống nước.",
            "Nhắm mắt và đoán tên 2 đồ vật do nhóm đưa cho bạn.",
            "Làm mặt xấu vui nhộn cho đến khi có người trong nhóm cười.",
            "Vừa hít đất vừa đếm to từ 1 đến 10 bằng tiếng Anh.",
            "Nhảy điệu Gangnam Style hoặc Shuffle dance trong 20 giây.",
            "Gửi một sticker ngộ nghĩnh cho người nhắn tin gần nhất trên Zalo/Messenger.",
            "Thực hiện màn ảo thuật tay không đơn giản nhưng đầy thần thái.",
            "Đọc ngược một câu khẩu hiệu quen thuộc thật nhanh mà không vấp.",
            "Giữ một cuốn sách trên đầu và đi vòng quanh phòng không làm rơi.",
            "Bày tỏ sự ngưỡng mộ chân thành với chiếc ghế ngồi của bạn trong 20 giây.",
            "Tạo âm thanh trống lắc bằng tay và miệng trong 15 giây.",
            "Miêu tả bộ phim yêu thích của bạn mà không được dùng lời nói (chỉ dùng hành động).",
            "Cười lớn không ngừng nghỉ trong 15 giây rồi bỗng nhiên mặt lạnh tanh.",
            "Biểu diễn điệu bộ robot mượt mà trong 20 giây.",
            "Đứng bằng một chân và nhắm mắt trong 30 giây.",
            "Đổi chỗ ngồi với người ở xa bạn nhất trong phòng.",
            "Đọc một đoạn tin tức thời sự bằng giọng điệu cực kỳ dramatic.",
            "Nhảy nhót tự do theo điệu nhạc tưởng tượng trong 20 giây.",
            "Giả vờ làm phóng viên phỏng vấn người bên trái về sở thích ăn uống.",
            "Nói 'Tôi là thiên tài hài hước' 5 lần với ngữ điệu khác nhau.",
            "Gõ phím vô định trên bàn phím ảo và đọc thành tiếng câu chuyện vô tri.",
            "Làm động tác siêu anh hùng xuất hiện cứu thế giới.",
            "Hát một bài hát thiếu nhi với giọng ca opera trầm hùng.",
            "Thực hiện tư thế yoga khó nhất mà bạn biết trong 15 giây.",
            "Gửi icon trái tim cho người đồng nghiệp/bạn bè ngẫu nhiên trong danh bạ.",
            "Kể một câu chuyện cười ngắn nhưng không ai được phép cười.",
            "Giữ thăng bằng một cây bút trên cằm trong 15 giây.",
            "Điệu bộ như một vị vua hoặc nữ hoàng đang ban chiếu chỉ.",
            "Tạo dáng chụp ảnh kỷ yếu cùng người bên phải.",
            "Vừa vỗ tay vừa hát một bài hát hot hit hiện tại.",
            "Nhắm mắt vẽ một hình ngôi sao lên không trung thật hoàn hảo.",
            "Thể hiện khuôn mặt ngạc nhiên tột độ trong 15 giây.",
            "Làm tiếng động cơ xe máy phân khối lớn cực kỳ sống động.",
            "Cúi đầu chào kiểu quý tộc hoàng gia với tất cả mọi người.",
            "Đọc một câu thần chú biến hình phép thuật thật uy quyền.",
            "Thực hiện 10 cái squat tốc độ cao ngay tại chỗ.",
            "Nhún nhảy theo điệu nhạc tiktok vui nhộn trong 20 giây.",
            "Nắm tay người bên phải và nói lời cảm ơn vì đã sinh ra trên đời.",
            "Quay vòng tròn 5 vòng rồi cố gắng đi thẳng tới trước."
        )

        val daresEn = listOf(
            "Imitate an animal sound chosen by the person on your left for 10 seconds.",
            "Keep a straight poker face while the group tries to crack you up for 20s.",
            "Do a fierce high-fashion runway catwalk around the table.",
            "Let the person on your right pick a song, and you must dance to the chorus.",
            "Call a random friend and sing Happy Birthday even if it's not their birthday.",
            "Hold a 30-second plank while answering 3 rapid-fire questions from the group.",
            "Let the group pick a photo from your gallery to post to your story for 15 mins.",
            "Strike the funniest possible photo pose and hold it for 15 seconds.",
            "Deliver a cheesy romantic confession to the nearest inanimate object.",
            "Recite an impromptu poem about someone in this room.",
            "Show off a weird finger or tongue flexibility trick.",
            "Act as an overly dramatic football commentator while drinking water.",
            "Close your eyes and guess 2 objects handed to you by the group.",
            "Make a funny silly face until someone in the group laughs.",
            "Do pushups while counting loudly from 1 to 10.",
            "Dance the Gangnam Style or Shuffle for 20 seconds.",
            "Send a cute sticker to the most recent chat in your messenger.",
            "Perform a simple yet majestic sleight-of-hand magic trick.",
            "Recite a famous slogan backwards super fast without stumbling.",
            "Balance a book on your head and walk around the room without dropping it.",
            "Express sincere admiration to your chair for 20 seconds.",
            "Beatbox a drum rhythm using your hands and mouth for 15 seconds.",
            "Charades! Act out your favorite movie without speaking.",
            "Laugh uncontrollably for 15 seconds, then instantly turn deadpan serious.",
            "Perform smooth robotic dancer moves for 20 seconds.",
            "Stand on one leg with your eyes closed for 30 seconds.",
            "Swap seats with the person sitting furthest from you.",
            "Read a mundane news headline in an extremely dramatic voice.",
            "Freestyle dance to imaginary music for 20 seconds.",
            "Pretend to be a news reporter interviewing the person on your left.",
            "Say 'I am a comedy genius' 5 times with completely different tones.",
            "Type random keys and read out loud the funny nonsense story.",
            "Strike a superhero landing pose to save the world.",
            "Sing a nursery rhyme with a deep operatic voice.",
            "Hold the most difficult yoga pose you know for 15 seconds.",
            "Send a heart emoji to a random contact in your phonebook.",
            "Tell a short joke where nobody is allowed to laugh.",
            "Balance a pen on your chin for 15 seconds.",
            "Act like a king or queen issuing a royal decree.",
            "Strike a graduation photo pose with the person on your right.",
            "Clap your hands to the beat while singing a trending hit song.",
            "Draw a perfect star in the air with your eyes closed.",
            "Show an expression of absolute shock for 15 seconds.",
            "Make loud and realistic sports motorcycle engine noises.",
            "Bow like a royal aristocrat to everyone in the room.",
            "Recite a magical wizard transformation spell with authority.",
            "Do 10 fast-paced squats right on the spot.",
            "Groove to a fun upbeat dance for 20 seconds.",
            "Hold the hand of the person on your right and thank them for existing.",
            "Spin around in a circle 5 times and try to walk straight."
        )

        for (i in daresVi.indices) {
            val diff = when {
                i < 15 -> DifficultyLevel.WARM_UP
                i < 30 -> DifficultyLevel.NORMAL
                i < 42 -> DifficultyLevel.HARD
                else -> DifficultyLevel.FINAL_BOSS
            }
            add(
                ChallengeCard(
                    id = "d_gen_$i",
                    textVi = daresVi[i],
                    textEn = daresEn[i],
                    deckType = DeckType.DARE,
                    difficulty = diff,
                    points = 10 + (diff.levelOrder * 5)
                )
            )
        }

        // ================= SPICY, CHAOS, MYSTERY CARDS (50+) =================
        val extraVi = listOf(
            "Mẫu người lý tưởng của bạn có 3 đặc điểm gì?",
            "Bạn từng crush thầm ai trong trường hoặc chỗ làm chưa?",
            "Kể về buổi hẹn hò đầu tiên hoặc kỷ niệm ngại ngùng nhất.",
            "Trong nhóm này, ai có nụ cười cuốn hút nhất theo bạn?",
            "Nhìn thẳng vào mắt người đối diện trong 15 giây không chớp mắt.",
            "Tiết lộ điều táo bạo nhất bạn từng làm vì thích ai đó.",
            "Đọc to tin nhắn thả thính hoặc lời tỏ tình sến súa nhất.",
            "Tất cả mọi người đổi chỗ ngồi ngay lập tức, ai chậm nhất nhận phạt!",
            "Từ giờ đến hết 2 lượt tới, bạn chỉ được nói chuyện bằng cách hát.",
            "Cả nhóm chơi oẳn tù tì vòng tròn: ai thua uống nước hoặc 10 squat.",
            "Luật mới: Không ai được dùng từ 'Tôi' hay 'Tao' cho đến hết lượt sau.",
            "Tịch thu điện thoại tất cả đặt úp xuống bàn trong 10 phút!",
            "Bạn và người bên trái buộc nhẹ cổ tay và cùng hành động trong 2 lượt.",
            "Đảo ngược toàn bộ điểm số của người cao nhất và thấp nhất!",
            "Thẻ May Mắn: Cộng ngay 15 điểm miễn phí!",
            "Thẻ Quyền Lực: Chỉ định người khác trả lời thay câu hỏi tiếp theo.",
            "Thẻ Nhân Đôi: Lượt tới nhận gấp đôi điểm thưởng.",
            "Thẻ Bí Ẩn: Nhắm mắt đoán ai chạm vai bạn.",
            "Thẻ Hồi Sinh: Phục hồi +1 Skip và +1 Replace.",
            "Thẻ Thách Đấu: Oẳn tù tì 3 ván thắng 2 với 1 người chơi."
        )

        val extraEn = listOf(
            "What are the top 3 traits of your ideal crush or partner?",
            "Have you ever had a secret crush on someone at school or work?",
            "Tell the story of your most awkward date or embarrassing memory.",
            "Who in this room has the most attractive smile according to you?",
            "Maintain intense eye contact with the person opposite you for 15s.",
            "Reveal the boldest thing you have ever done to impress someone.",
            "Read out loud the cheesiest pickup line or flirty message you sent.",
            "Everyone swap seats immediately! Last one seated takes a penalty!",
            "For the next 2 turns, you are only allowed to speak by singing.",
            "Group Rock-Paper-Scissors circle: loser does 10 squats or takes a sip!",
            "Global rule: Nobody can say 'I' or 'Me' until the next turn ends!",
            "Confiscate everyone's phone face down on the table for 10 minutes!",
            "Tie your wrist loosely to the person on your left for 2 turns!",
            "Swap total scores between the highest and lowest scoring players!",
            "Lucky Card: Instantly earn +15 free bonus points!",
            "Power Token: Nominate another player to answer the next question.",
            "Double XP: Your next completed challenge awards double points.",
            "Blindfold Guess: Close your eyes and guess who taps your shoulder.",
            "Revive Token: Instantly restore +1 Skip and +1 Replace token.",
            "Duel Card: Challenge any player to Rock-Paper-Scissors (Best 2/3)."
        )

        for (i in extraVi.indices) {
            val type = when (i % 4) {
                0 -> DeckType.SPICY
                1 -> DeckType.CHAOS
                else -> DeckType.MYSTERY
            }
            add(
                ChallengeCard(
                    id = "extra_$i",
                    textVi = extraVi[i],
                    textEn = extraEn[i],
                    deckType = type,
                    difficulty = DifficultyLevel.NORMAL,
                    points = 20
                )
            )
        }
    }

    fun getCardsByFilter(
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            card.deckType in selectedDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }
}
