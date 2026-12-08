package com.thienanz.drinkordare.data

import com.thienanz.drinkordare.model.CardEffect
import com.thienanz.drinkordare.model.ChallengeCard
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel

object DefaultCardsRepository {

    val allCards: List<ChallengeCard> = buildList {
        // ================= TRUTH CARDS (50) =================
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

        // ================= DARE CARDS (50) =================
        val daresVi = listOf(
            "Bắt chước tiếng kêu của một con vật do người bên trái chỉ định trong 10 giây.",
            "Giữ biểu cảm nghiêm túc không cười trong khi cả nhóm cố chọc cười bạn trong 20 giây.",
            "Đứng dậy catwalk một vòng quanh bàn theo phong cách người mẫu quốc tế.",
            "Để người bên phải chọn một bài hát và bạn phải nhảy theo đoạn điệp khúc.",
            "Gọi điện hoặc gửi voice note hát chúc mừng sinh nhật cho một người bạn thân bất kỳ.",
            "Plank 25 giây trong khi trả lời 3 câu hỏi nhanh từ cả nhóm.",
            "Tạo 3 biểu cảm selfie hài hước liên tiếp để cả nhóm chấm điểm độ giải trí.",
            "Tạo dáng chụp ảnh hài hước nhất có thể và giữ nguyên trong 15 giây.",
            "Nói một câu tỏ tình thật sến súa với món đồ vật gần bạn nhất.",
            "Đọc một bài thơ ngắn do bạn tự sáng tác ngay tại chỗ về một người trong phòng.",
            "Thử tài uốn dẻo ngón tay hoặc làm động tác ảo giác tay trong 15 giây.",
            "Đóng vai một bình luận viên bóng đá cuồng nhiệt tường thuật việc uống nước.",
            "Nhắm mắt và đoán tên 2 đồ vật an toàn do nhóm đưa cho bạn.",
            "Làm mặt xấu vui nhộn cho đến khi có người trong nhóm cười.",
            "Vừa squat vừa đếm to từ 1 đến 10 bằng tiếng Anh.",
            "Nhảy điệu Gangnam Style hoặc Shuffle dance trong 20 giây.",
            "Đọc to một câu thoại phim nổi tiếng theo phong cách cực kỳ bi tráng.",
            "Thực hiện màn ảo thuật tay không đơn giản nhưng đầy thần thái.",
            "Đọc ngược một câu khẩu hiệu quen thuộc thật nhanh mà không vấp.",
            "Giữ một cuốn sách trên đầu và đi vòng quanh phòng không làm rơi.",
            "Bày tỏ sự ngưỡng mộ chân thành với chiếc ghế ngồi của bạn trong 20 giây.",
            "Tạo âm thanh trống lắc beatbox bằng tay và miệng trong 15 giây.",
            "Miêu tả bộ phim yêu thích của bạn mà không được dùng lời nói (chỉ dùng hành động).",
            "Cười lớn không ngừng nghỉ trong 10 giây rồi bỗng nhiên mặt lạnh tanh.",
            "Biểu diễn điệu bộ robot mượt mà trong 20 giây.",
            "Đứng bằng một chân và giữ thăng bằng trong 20 giây.",
            "Đổi chỗ ngồi với người ở xa bạn nhất trong phòng.",
            "Đọc một đoạn tin tức thời sự bằng giọng điệu cực kỳ dramatic.",
            "Nhảy nhót tự do theo điệu nhạc tưởng tượng trong 20 giây.",
            "Giả vờ làm phóng viên phỏng vấn người bên trái về sở thích ăn uống.",
            "Nói 'Tôi là thiên tài hài hước' 5 lần với 5 ngữ điệu khác nhau.",
            "Diễn tả một ngày đi làm/đi học của bạn chỉ bằng 3 tư thế đóng băng.",
            "Làm động tác siêu anh hùng xuất hiện cứu thế giới.",
            "Hát một bài hát thiếu nhi với giọng ca opera trầm hùng.",
            "Thực hiện tư thế yoga đơn giản mà bạn biết trong 15 giây.",
            "Nói 3 lời chúc siêu ngọt ngào cho người ngồi đối diện.",
            "Kể một câu chuyện cười ngắn nhưng không ai được phép cười.",
            "Giữ thăng bằng một cây bút trên mu bàn tay trong 15 giây.",
            "Điệu bộ như một vị vua hoặc nữ hoàng đang ban chiếu chỉ.",
            "Tạo dáng chụp ảnh kỷ yếu cùng người bên phải.",
            "Vừa vỗ tay vừa hát một đoạn bài hát hot hit hiện tại.",
            "Nhắm mắt vẽ một hình ngôi sao lên không trung thật hoàn hảo.",
            "Thể hiện khuôn mặt ngạc nhiên tột độ trong 15 giây.",
            "Làm tiếng động cơ xe đua công thức 1 cực kỳ sống động.",
            "Cúi đầu chào kiểu quý tộc hoàng gia với tất cả mọi người.",
            "Đọc một câu thần chú biến hình phép thuật thật uy quyền.",
            "Thực hiện 10 cái squat tốc độ cao ngay tại chỗ.",
            "Nhún nhảy theo điệu nhạc vui nhộn trong 20 giây.",
            "Nắm tay người bên phải và nói lời cảm ơn thật chân thành.",
            "Xoay 3 vòng nhẹ nhàng rồi đọc tên tất cả mọi người trong phòng."
        )

        val daresEn = listOf(
            "Imitate an animal sound chosen by the person on your left for 10 seconds.",
            "Keep a straight poker face while the group tries to crack you up for 20s.",
            "Do a fierce high-fashion runway catwalk around the table.",
            "Let the person on your right pick a song, and you must dance to the chorus.",
            "Send a cheerful voice note singing Happy Birthday to a close friend.",
            "Hold a 25-second plank while answering 3 rapid-fire questions from the group.",
            "Strike 3 hilarious selfie faces in a row and let the group rate your comedy!",
            "Strike the funniest possible photo pose and hold it for 15 seconds.",
            "Deliver a cheesy romantic confession to the nearest inanimate object.",
            "Recite an impromptu poem about someone in this room.",
            "Show off a cool finger trick or hand illusion for 15 seconds.",
            "Act as an overly dramatic football commentator while sipping water.",
            "Close your eyes and guess 2 safe everyday objects handed to you by the group.",
            "Make a funny silly face until someone in the group laughs.",
            "Do 10 squats while counting loudly from 1 to 10.",
            "Dance the Gangnam Style or Shuffle for 20 seconds.",
            "Deliver a famous movie quote in the most overly dramatic tone possible.",
            "Perform a simple yet majestic sleight-of-hand magic trick.",
            "Recite a famous slogan backwards super fast without stumbling.",
            "Balance a book on your head and walk around the room without dropping it.",
            "Express sincere admiration to your chair for 20 seconds.",
            "Beatbox a drum rhythm using your hands and mouth for 15 seconds.",
            "Charades! Act out your favorite movie without speaking.",
            "Laugh uncontrollably for 10 seconds, then instantly turn deadpan serious.",
            "Perform smooth robotic dancer moves for 20 seconds.",
            "Stand on one leg and hold your balance for 20 seconds.",
            "Swap seats with the person sitting furthest from you.",
            "Read a mundane news headline in an extremely dramatic voice.",
            "Freestyle dance to imaginary music for 20 seconds.",
            "Pretend to be a news reporter interviewing the person on your left.",
            "Say 'I am a comedy genius' 5 times with 5 completely different tones.",
            "Act out your entire weekday in just 3 frozen statue poses.",
            "Strike a superhero landing pose to save the world.",
            "Sing a nursery rhyme with a deep operatic voice.",
            "Hold a fun yoga balance pose for 15 seconds.",
            "Give 3 super sweet wishes to the person sitting opposite you.",
            "Tell a short joke where nobody is allowed to laugh.",
            "Balance a pen on the back of your hand for 15 seconds.",
            "Act like a king or queen issuing a royal decree.",
            "Strike a graduation photo pose with the person on your right.",
            "Clap your hands to the beat while singing a trending hit song.",
            "Draw a perfect star in the air with your eyes closed.",
            "Show an expression of absolute shock for 15 seconds.",
            "Make loud and realistic Formula 1 race car engine noises.",
            "Bow like a royal aristocrat to everyone in the room.",
            "Recite a magical wizard transformation spell with authority.",
            "Do 10 fast-paced squats right on the spot.",
            "Groove to a fun upbeat dance for 20 seconds.",
            "Hold the hand of the person on your right and give a heartfelt thank you.",
            "Do 3 gentle spins and quickly name everyone in the room."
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

        // ================= SPICY CARDS (24 — properly categorized & scaled) =================
        val spicyPairs = listOf(
            "Mẫu người lý tưởng của bạn có 3 đặc điểm thu hút nhất là gì?" to
                "What are the top 3 most attractive traits of your ideal partner?",
            "Trong phòng này, ai có nụ cười cuốn hút nhất theo cảm nhận của bạn?" to
                "Who in this room has the most charming smile according to you?",
            "Khen ngợi người ngồi đối diện 2 điểm khiến họ trở nên cực kỳ cuốn hút." to
                "Compliment the person opposite you on 2 things that make them magnetic.",
            "Bạn thích kiểu hẹn hò lãng mạn nào nhất: ăn tối ánh nến, ngắm sao hay đi dạo đêm?" to
                "What is your dream romantic date: candlelit dinner, stargazing, or a midnight walk?",
            "Lần gần nhất trái tim bạn đập loạn nhịp vì ai đó là khi nào?" to
                "When was the last time your heart skipped a beat because of someone?",
            "Bài hát nào khiến bạn thấy lãng mạn nhất mỗi khi nghe?" to
                "Which song gives you the strongest romantic vibes whenever it plays?",
            "Nhìn thẳng vào mắt người đối diện trong 15 giây không chớp mắt và không cười!" to
                "Hold intense eye contact with the person opposite you for 15 seconds without laughing!",
            "Đọc to câu thả thính sến súa nhất mà bạn nghĩ ra ngay lúc này." to
                "Deliver the cheesiest pickup line you can invent on the spot.",
            "Bạn là người chủ động tỏ tình hay chờ đối phương bật đèn xanh trước?" to
                "Are you the one who confesses first, or do you wait for a green light?",
            "Kể về một khoảnh khắc hẹn hò khiến bạn vừa ngại vừa nhớ mãi." to
                "Share a date moment that was both super awkward and unforgettable.",
            "Hành động nhỏ nào từ đối phương dễ làm bạn 'đổ gục' ngay lập tức?" to
                "What tiny gesture from someone makes you fall for them instantly?",
            "Thì thầm một lời khen cực ngọt vào tai người bên phải bạn." to
                "Whisper a super sweet compliment to the person on your right.",
            "Nếu phải chọn 1 người trong phòng đóng cặp phim tình cảm cùng bạn, bạn chọn ai?" to
                "If you had to star in a rom-com with someone here, who would be your co-star?",
            "Tạo dáng chụp ảnh bìa tạp chí tình tứ cùng người bên trái trong 10 giây." to
                "Strike a dramatic romance-movie poster pose with the person on your left for 10s.",
            "Tiết lộ điều táo bạo nhất bạn từng làm để gây ấn tượng với crush." to
                "Reveal the boldest thing you've ever done to impress a crush.",
            "Điểm 'red flag' nào trong tình yêu khiến bạn rút lui ngay lập tức?" to
                "What is an instant dating red flag that makes you walk away?",
            "Đặt cho người đối diện một biệt danh ngọt ngào và gọi họ bằng tên đó suốt 2 lượt tới." to
                "Give the person opposite you a cute nickname and use it for the next 2 turns.",
            "Nếu được hẹn hò bí mật ở một thành phố bất kỳ trên thế giới, bạn chọn đâu?" to
                "If you could whisk someone away for a secret date in any city, where would you go?",
            "Bạn thích được nắm tay bất ngờ hay được ôm từ phía sau hơn?" to
                "Do you prefer a surprise hand-hold or a warm hug from behind?",
            "Chấm điểm độ lãng mạn của bản thân trên thang 10 và giải thích vì sao." to
                "Rate your own romantic skills out of 10 and defend your score!",
            "Diễn lại cảnh tỏ tình như phim Hàn Quốc với người ngồi đối diện trong 15 giây." to
                "Act out a classic K-drama confession scene with the person opposite you for 15s.",
            "Điều gì ở một mối quan hệ mà bạn nghĩ ít người dám nói thẳng?" to
                "What is one relationship truth you think most people are too shy to admit?",
            "Kể tên 1 dấu hiệu chắc chắn cho thấy bạn đang thích ai đó thật lòng." to
                "Reveal one unmistakable sign that proves you genuinely like someone.",
            "Nói một câu 'anh/em thích điều này ở bạn...' thật chân thành với người cao điểm nhất." to
                "Tell the current scoreboard leader one thing you genuinely admire about them."
        )

        spicyPairs.forEachIndexed { i, (vi, en) ->
            val diff = when {
                i < 6 -> DifficultyLevel.WARM_UP
                i < 13 -> DifficultyLevel.NORMAL
                i < 19 -> DifficultyLevel.HARD
                else -> DifficultyLevel.FINAL_BOSS
            }
            add(
                ChallengeCard(
                    id = "s_gen_$i",
                    textVi = vi,
                    textEn = en,
                    deckType = DeckType.SPICY,
                    difficulty = diff,
                    points = 15 + (diff.levelOrder * 5)
                )
            )
        }

        // ================= CHAOS CARDS (24 — group & social chaos) =================
        val chaosPairs = listOf(
            "Tất cả mọi người cùng giơ tay lên trời! Ai giơ chậm nhất kể 1 chuyện vui ngay lập tức." to
                "Hands up everyone! The slowest person must share a quick funny story!",
            "Cả nhóm cùng chỉ tay vào người dễ ngủ quên nhất — người bị chỉ nhiều nhất chọn 1 câu hát để ngân nga!" to
                "On 3, everyone point at the biggest napper — most votes hums a tune!",
            "Tất cả mọi người đổi chỗ ngồi ngay lập tức! Ai ổn định chỗ chậm nhất đứng vỗ tay cổ vũ 1 lượt." to
                "Everyone swap seats right now! Last one seated cheers the group for 1 turn!",
            "Luật hỗn loạn: Trong 2 lượt tới, bạn chỉ được nói chuyện bằng cách hát!" to
                "Chaos rule: For the next 2 turns, you can only speak by singing!",
            "Cả nhóm chơi Oẳn Tù Tì vòng tròn: ai thua làm 8 cái squat hoặc nhảy 10 giây vui vẻ." to
                "Group Rock-Paper-Scissors circle: loser does 8 squats or a 10-second victory dance!",
            "Luật cấm từ: Không ai được dùng từ 'Tôi' hay 'Tao' cho đến hết lượt sau!" to
                "Word ban: Nobody may say 'I' or 'Me' until the next turn finishes!",
            "Tất cả cùng đặt điện thoại úp xuống bàn — ai chạm điện thoại trước hết vòng sẽ phải pha trò!" to
                "Phones face-down on the table! First to peek must tell a joke!",
            "Đếm nhịp cả nhóm từ 1 đến 15: mỗi người đọc 1 số, ai bị trùng nhịp sẽ làm 1 mặt xấu!" to
                "Group count from 1 to 15 without overlapping — anyone who clashes makes a silly face!",
            "Người bên trái và người bên phải bạn cùng thi nhìn không chớp mắt — bạn làm trọng tài!" to
                "The players on your left and right have a staring contest — you are the referee!",
            "Cả nhóm cùng hô khẩu hiệu tự chế và đập tay ăn mừng trong 10 giây!" to
                "Create a ridiculous team chant and high-five everyone in 10 seconds!",
            "Thử thách dây chuyền: Bạn làm 1 động tác, cả nhóm phải bắt chước y hệt theo vòng tròn!" to
                "Copycat chain: Perform 1 goofy move and everyone around the circle must mirror it!",
            "Trong 15 giây, cả nhóm cùng kể tên các món ăn vặt — ai bí từ đầu tiên làm động tác gà vỗ cánh!" to
                "15-second rapid snack naming around the room — first one stuck does the chicken dance!",
            "Đóng băng cả phòng! Mọi người giữ nguyên tư thế hiện tại trong 10 giây không nhúc nhích." to
                "Freeze frame! Everyone in the room must stay totally motionless for 10 seconds!",
            "Bạn trở thành DJ: ra hiệu cho cả nhóm cùng vỗ tay theo nhịp nhanh dần trong 15 giây." to
                "You're the DJ: lead the entire group in an accelerating clap beat for 15 seconds!",
            "Bình chọn nhóm: Ai là người có thể sống sót lâu nhất khi không có Wi-Fi? Giải thích trong 10s!" to
                "Group vote: Who would survive longest without Wi-Fi? Defend your pick in 10s!",
            "Bạn và người đối diện phải nói đồng thanh 3 từ cùng một chủ đề do nhóm chọn!" to
                "You and the person opposite must try to say the same word for a topic chosen by the group!",
            "Chế độ nói chậm: Trong 2 lượt tới, bạn phải nói chuyện với tốc độ slow-motion 0.5x!" to
                "Slow-mo mode: For the next 2 turns, you must talk and move at 0.5x speed!",
            "Cả nhóm cùng chụp một kiểu ảnh tạo dáng siêu anh hùng ngay tại chỗ!" to
                "Group Avengers pose! Everyone strikes their best superhero stance right now!",
            "Đố nhanh: Kể tên 5 con vật bắt đầu bằng chữ cái do người bên trái chọn trong 10 giây!" to
                "Lightning round: Name 5 animals starting with a letter picked by your left neighbor in 10s!",
            "Bạn và người bên phải ghép tay tạo hình trái tim và khen cả nhóm 1 câu thật bùng nổ!" to
                "Make a hand-heart with your right neighbor and hype up the whole group!",
            "Thử thách không cười toàn bàn: Bạn làm 3 trò hài trong 15 giây, ai cười trước vỗ tay khen bạn!" to
                "Whole-table try-not-to-laugh: You get 15 seconds of comedy; anyone who laughs applauds you!",
            "Lật ngược không khí: Tất cả nói lời khen người ngồi bên trái mình trong vòng 15 giây!" to
                "Good vibes storm: Everyone compliments the person on their left within 15 seconds!",
            "Thi đấu phản xạ: Khi bạn hô 'BOOM', ai chạm tay xuống bàn chậm nhất phải làm 5 cái nhảy cóc!" to
                "Reflex test: When you yell 'BOOM', the last hand on the table does 5 star jumps!",
            "Tất cả cùng đứng dậy xoay 1 vòng và nói to câu cửa miệng yêu thích của mình!" to
                "Everyone stand up, spin once, and shout their favorite catchphrase!"
        )

        chaosPairs.forEachIndexed { i, (vi, en) ->
            val diff = when {
                i < 6 -> DifficultyLevel.WARM_UP
                i < 13 -> DifficultyLevel.NORMAL
                i < 19 -> DifficultyLevel.HARD
                else -> DifficultyLevel.FINAL_BOSS
            }
            add(
                ChallengeCard(
                    id = "c_gen_$i",
                    textVi = vi,
                    textEn = en,
                    deckType = DeckType.CHAOS,
                    difficulty = diff,
                    points = 15 + (diff.levelOrder * 5)
                )
            )
        }

        // ================= MYSTERY CARDS (22 — real executable power effects + duels) =================
        data class MysterySpec(
            val vi: String,
            val en: String,
            val diff: DifficultyLevel,
            val points: Int,
            val effect: CardEffect = CardEffect.NONE
        )

        val mysterySpecs = listOf(
            MysterySpec(
                "🍀 Thẻ May Mắn: Miễn thử thách và nhận ngay +20 điểm thưởng!",
                "🍀 Lucky Card: Free pass! Instantly claim +20 bonus points!",
                DifficultyLevel.WARM_UP, 20, CardEffect.INSTANT_BONUS
            ),
            MysterySpec(
                "🛡️ Thẻ Hồi Sinh: Hoàn thành lời chúc vui cho cả nhóm để nhận ngay +1 Skip & +1 Replace!",
                "🛡️ Revive Token: Give the group a quick cheer to restore +1 Skip & +1 Replace!",
                DifficultyLevel.WARM_UP, 15, CardEffect.RESTORE_TOKENS
            ),
            MysterySpec(
                "⚡ Thẻ Nhân Đôi: Lượt hoàn thành tiếp theo của bạn sẽ được X2 điểm thưởng!",
                "⚡ Double XP Boost: Your next completed challenge awards 2X points!",
                DifficultyLevel.WARM_UP, 15, CardEffect.DOUBLE_NEXT_XP
            ),
            MysterySpec(
                "🔮 Thẻ Bí Ẩn: Nhắm mắt và đoán xem ai trong phòng vừa chạm nhẹ vai bạn.",
                "🔮 Blindfold Guess: Close your eyes and guess who gently taps your shoulder.",
                DifficultyLevel.WARM_UP, 20
            ),
            MysterySpec(
                "⚔️ Thẻ Thách Đấu: Oẳn Tù Tì 3 ván thắng 2 với 1 người chơi bất kỳ!",
                "⚔️ Duel Card: Challenge any player to Rock-Paper-Scissors (Best 2 of 3)!",
                DifficultyLevel.WARM_UP, 20
            ),
            MysterySpec(
                "👑 Thẻ Quyền Lực: Chỉ định 1 người khác trả lời 1 câu hỏi thật lòng thú vị do bạn đặt ra!",
                "👑 Power Token: Nominate any player to answer a fun Truth question of your choice!",
                DifficultyLevel.NORMAL, 20
            ),
            MysterySpec(
                "🔄 Thẻ Đảo Chiều Điểm Số: Hoàn thành thử thách vỗ tay 10 nhịp để ĐẢO NGƯỢC điểm của người cao nhất và thấp nhất!",
                "🔄 Score Swap Chaos: Clap a 10-beat rhythm to SWAP scores between first and last place!",
                DifficultyLevel.NORMAL, 20, CardEffect.SWAP_LEADER_TRAILER
            ),
            MysterySpec(
                "🛡️ Kho Báu Phòng Thủ: Bắt chước 1 biểu tượng emoji để hồi ngay +1 Skip & +1 Replace!",
                "🛡️ Token Vault: Act out any emoji to immediately gain +1 Skip & +1 Replace!",
                DifficultyLevel.NORMAL, 15, CardEffect.RESTORE_TOKENS
            ),
            MysterySpec(
                "⚡ Năng Lượng Siêu Tốc: Hát 1 câu bất kỳ để kích hoạt X2 điểm cho lượt chơi tiếp theo!",
                "⚡ Overcharge: Sing one line of any song to activate 2X points on your next turn!",
                DifficultyLevel.NORMAL, 15, CardEffect.DOUBLE_NEXT_XP
            ),
            MysterySpec(
                "🎭 Thẻ Biến Hóa: Diễn tả 1 người trong phòng bằng hành động (không nói) để cả nhóm đoán!",
                "🎭 Shapeshifter: Mimic someone in this room silently until the group guesses who!",
                DifficultyLevel.NORMAL, 25
            ),
            MysterySpec(
                "🎯 Thẻ Xạ Thủ: Đoán màu tất hoặc món đồ yêu thích của người đối diện trong 2 lượt đoán.",
                "🎯 Mind Reader: Guess the favorite color or snack of the person opposite you in 2 tries.",
                DifficultyLevel.NORMAL, 20
            ),
            MysterySpec(
                "🍀 Rương Báu Nhanh: Cả nhóm cùng đếm 3-2-1 và hô 'CHEERS!' — bạn nhận ngay +25 điểm!",
                "🍀 Instant Jackpot: Lead everyone in a 3-2-1 'CHEERS!' chant to claim +25 points!",
                DifficultyLevel.NORMAL, 25, CardEffect.INSTANT_BONUS
            ),
            MysterySpec(
                "⚔️ Đấu Trí 1v1: Chọn 1 đối thủ thi kể tên 6 thành phố nhanh hơn trong 15 giây!",
                "⚔️ Rapid Duel: Pick an opponent and race to name 6 cities in 15 seconds!",
                DifficultyLevel.HARD, 25
            ),
            MysterySpec(
                "⚡ Bùa Tăng Lực: Kể 1 sự thật bất ngờ về bản thân để nạp X2 điểm cho lượt kế tiếp!",
                "⚡ Power Surge: Share a surprising fun fact about yourself to charge 2X points next turn!",
                DifficultyLevel.HARD, 20, CardEffect.DOUBLE_NEXT_XP
            ),
            MysterySpec(
                "🛡️ Khiên May Mắn: Giữ mặt nghiêm túc trong 10 giây khi nhóm khen bạn — nhận +1 Skip & +1 Replace!",
                "🛡️ Lucky Shield: Keep a poker face for 10s while the group compliments you for +1 Skip & +1 Replace!",
                DifficultyLevel.HARD, 20, CardEffect.RESTORE_TOKENS
            ),
            MysterySpec(
                "🎤 Thẻ MC Huyền Thoại: Giới thiệu từng người trong phòng như siêu sao bước lên thảm đỏ!",
                "🎤 Red Carpet MC: Introduce everyone in the room like superstars on a red carpet!",
                DifficultyLevel.HARD, 30
            ),
            MysterySpec(
                "🧩 Mật Mã 3 Từ: Chỉ dùng đúng 3 từ để mô tả một bộ phim nổi tiếng cho cả nhóm đoán!",
                "🧩 3-Word Cipher: Describe a famous movie using ONLY 3 words for the group to guess!",
                DifficultyLevel.HARD, 25
            ),
            MysterySpec(
                "🔄 Lốc Xoáy Bảng Xếp Hạng: Làm 5 động tác nhảy vui để ĐẢO NGƯỢC điểm cao nhất và thấp nhất!",
                "🔄 Leaderboard Tornado: Bust 5 fun dance moves to SWAP the highest and lowest scores!",
                DifficultyLevel.HARD, 25, CardEffect.SWAP_LEADER_TRAILER
            ),
            MysterySpec(
                "🏆 Thử Thách Trùm Bí Ẩn: Vừa vỗ đầu vừa xoa bụng trong 15 giây và đọc tên 3 bài hát!",
                "🏆 Mystery Boss: Pat your head while rubbing your belly for 15s and name 3 songs!",
                DifficultyLevel.FINAL_BOSS, 35
            ),
            MysterySpec(
                "⚡ Ấn Ký Vô Cực: Tự sáng tác 2 câu rap ngắn về buổi tiệc hôm nay — nhận điểm lớn + X2 lượt sau!",
                "⚡ Infinity Seal: Drop a 2-line freestyle rap about tonight's party for big points + 2X next turn!",
                DifficultyLevel.FINAL_BOSS, 30, CardEffect.DOUBLE_NEXT_XP
            ),
            MysterySpec(
                "🛡️ Hồi Sinh Toàn Năng: Tạo dáng tượng đồng 15 giây để nhận +30 điểm, +1 Skip & +1 Replace!",
                "🛡️ Grand Revive: Hold a statue pose for 15s to earn +30 points, +1 Skip & +1 Replace!",
                DifficultyLevel.FINAL_BOSS, 30, CardEffect.RESTORE_TOKENS
            ),
            MysterySpec(
                "🍀 Jackpot Trùm Cuối: Khen mỗi người trong phòng 1 từ thật ngầu để mở khóa +35 điểm thưởng!",
                "🍀 Final Boss Jackpot: Give every player a cool 1-word hype title to claim +35 points!",
                DifficultyLevel.FINAL_BOSS, 35, CardEffect.INSTANT_BONUS
            )
        )

        mysterySpecs.forEachIndexed { i, spec ->
            add(
                ChallengeCard(
                    id = "m_gen_$i",
                    textVi = spec.vi,
                    textEn = spec.en,
                    deckType = DeckType.MYSTERY,
                    difficulty = spec.diff,
                    points = spec.points,
                    effect = spec.effect
                )
            )
        }
    }
}
