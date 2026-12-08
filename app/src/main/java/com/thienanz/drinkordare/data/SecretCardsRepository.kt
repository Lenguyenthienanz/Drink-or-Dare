package com.thienanz.drinkordare.data

import com.thienanz.drinkordare.model.CardEffect
import com.thienanz.drinkordare.model.SecretChallenge
import com.thienanz.drinkordare.model.SecretChallengeType
import kotlin.random.Random

object SecretCardsRepository {

    val allSecretChallenges: List<SecretChallenge> = listOf(
        // 1. Personal Challenge
        SecretChallenge(
            id = "sc_p1",
            type = SecretChallengeType.PERSONAL,
            textVi = "Nói ra một thói quen hài hước của bạn mà ít ai ở đây biết.",
            textEn = "Reveal a funny little habit of yours that almost nobody here knows.",
            points = 20
        ),
        SecretChallenge(
            id = "sc_p2",
            type = SecretChallengeType.PERSONAL,
            textVi = "Kể lại một kỷ niệm ngốc nghếch hồi nhỏ khiến bạn vẫn bật cười mỗi khi nhớ lại.",
            textEn = "Share a goofy childhood memory that still makes you laugh today.",
            points = 25
        ),
        SecretChallenge(
            id = "sc_p3",
            type = SecretChallengeType.PERSONAL,
            textVi = "Hát một đoạn điệp khúc bằng giọng sóc chuột điệu nghệ.",
            textEn = "Sing a song chorus in a high-pitched squeaky chipmunk voice.",
            points = 20
        ),

        // 2. Couple Challenge
        SecretChallenge(
            id = "sc_c1",
            type = SecretChallengeType.COUPLE,
            textVi = "Bạn và người đối diện cùng nhìn vào mắt nhau 20 giây không chớp mắt.",
            textEn = "You and the person opposite you must hold eye contact for 20 seconds without blinking.",
            points = 25
        ),
        SecretChallenge(
            id = "sc_c2",
            type = SecretChallengeType.COUPLE,
            textVi = "Khen ngợi người bên phải 3 câu chân thành nhất trong 15 giây.",
            textEn = "Give the person on your right 3 genuine compliments within 15 seconds.",
            points = 20
        ),
        SecretChallenge(
            id = "sc_c3",
            type = SecretChallengeType.COUPLE,
            textVi = "Cùng người bên trái thực hiện tư thế chụp ảnh bìa phim trong 10 giây.",
            textEn = "Strike a movie-poster duo pose with the person on your left for 10 seconds.",
            points = 25
        ),

        // 3. Group Challenge
        SecretChallenge(
            id = "sc_g1",
            type = SecretChallengeType.GROUP,
            textVi = "Tất cả mọi người cùng hô to tên nhóm hoặc 'Drink or Dare' 3 lần thật sung!",
            textEn = "Everyone in the room chants 'Drink or Dare' out loud 3 times with full energy!",
            points = 15
        ),
        SecretChallenge(
            id = "sc_g2",
            type = SecretChallengeType.GROUP,
            textVi = "Cả nhóm cùng giơ tay tạo biểu cảm hài hước nhất trong 5 giây!",
            textEn = "Group selfie moment! Everyone strikes their funniest face for 5 seconds!",
            points = 20
        ),
        SecretChallenge(
            id = "sc_g3",
            type = SecretChallengeType.GROUP,
            textVi = "Cả nhóm chơi trò vỗ tay theo nhịp: ai trật nhịp đầu tiên kể 1 câu chuyện cười ngắn!",
            textEn = "Group rhythm clap game! First one to miss the beat tells a quick one-liner joke!",
            points = 20
        ),

        // 4. Lucky Card (Executable real rewards!)
        SecretChallenge(
            id = "sc_l1",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Thần Tài: Bạn được miễn thử thách và nhận ngay +30 điểm!",
            textEn = "Jackpot Card: Free pass! You instantly gain +30 bonus points!",
            points = 30,
            effect = CardEffect.INSTANT_BONUS
        ),
        SecretChallenge(
            id = "sc_l2",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Bảo Hộ: Nhận ngay +25 điểm và khôi phục +1 Skip & +1 Replace!",
            textEn = "Shield Token: Earn +25 points and instantly restore +1 Skip & +1 Replace!",
            points = 25,
            effect = CardEffect.RESTORE_TOKENS
        ),
        SecretChallenge(
            id = "sc_l3",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Nhân Đôi: Nhận +25 điểm và X2 điểm cho thử thách tiếp theo của bạn!",
            textEn = "Double XP Boost: Gain +25 points and 2X points on your next completed challenge!",
            points = 25,
            effect = CardEffect.DOUBLE_NEXT_XP
        ),

        // 5. Double Trouble
        SecretChallenge(
            id = "sc_dt1",
            type = SecretChallengeType.DOUBLE_TROUBLE,
            textVi = "Bạn và người cao điểm nhất cùng thực hiện 10 cái squat đồng đều!",
            textEn = "You and the scoreboard leader perform 10 synchronized squats together!",
            points = 30
        ),
        SecretChallenge(
            id = "sc_dt2",
            type = SecretChallengeType.DOUBLE_TROUBLE,
            textVi = "Chỉ định 1 người chơi cùng bạn thi đoán 3 từ liên tưởng nhanh trong 15 giây!",
            textEn = "Pick a partner for a 15-second rapid word-association streak!",
            points = 25
        ),

        // 6. Reverse Card
        SecretChallenge(
            id = "sc_r1",
            type = SecretChallengeType.REVERSE,
            textVi = "Thẻ Đảo Ngược: Đặt một câu hỏi vui để người bên trái trả lời thay cho bạn!",
            textEn = "Uno Reverse: Ask the person on your left a fun question to answer for you!",
            points = 20
        ),
        SecretChallenge(
            id = "sc_r2",
            type = SecretChallengeType.REVERSE,
            textVi = "Thẻ Chuyển Giao: Chọn 1 người chơi bất kỳ diễn tả 1 con vật thay bạn!",
            textEn = "Delegation Token: Nominate any player to imitate an animal for you!",
            points = 20
        ),

        // 7. Mystery Punishment
        SecretChallenge(
            id = "sc_mp1",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Đóng vai một ngôi sao nhạc rock biểu diễn guitar không khí trong 15 giây!",
            textEn = "Perform an epic 15-second air-guitar rockstar solo!",
            points = 25
        ),
        SecretChallenge(
            id = "sc_mp2",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Đọc một lời cảm ơn như vừa nhận giải Oscar với đầy đủ cảm xúc trong 15 giây!",
            textEn = "Deliver an overly emotional 15-second Oscar acceptance speech!",
            points = 30
        ),
        SecretChallenge(
            id = "sc_mp3",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Tự nhận một biệt danh hài hước và để cả nhóm gọi bạn bằng tên đó hết ván đấu!",
            textEn = "Adopt a funny nickname and let everyone call you by it for the rest of the match!",
            points = 30
        )
    )

    fun getRandomBatch(
        count: Int = 6,
        excludeIds: Set<String> = emptySet()
    ): List<SecretChallenge> {
        val fresh = allSecretChallenges.filterNot { it.id in excludeIds }.shuffled(Random.Default)
        if (fresh.size >= count) {
            return fresh.take(count)
        }
        val fallback = allSecretChallenges.filter { it.id in excludeIds }.shuffled(Random.Default)
        return (fresh + fallback).take(count)
    }
}
