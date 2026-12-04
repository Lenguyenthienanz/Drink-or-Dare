package com.example.drinkordare.data

import com.example.drinkordare.model.SecretChallenge
import com.example.drinkordare.model.SecretChallengeType

object SecretCardsRepository {

    val allSecretChallenges: List<SecretChallenge> = listOf(
        // 1. Personal Challenge
        SecretChallenge(
            id = "sc_p1",
            type = SecretChallengeType.PERSONAL,
            textVi = "Nói ra một thói quen xấu nhất của bạn mà chưa ai ở đây biết.",
            textEn = "Reveal your worst secret habit that nobody in this room knows about.",
            points = 20
        ),
        SecretChallenge(
            id = "sc_p2",
            type = SecretChallengeType.PERSONAL,
            textVi = "Cho mọi người xem lịch sử tìm kiếm gần nhất trên điện thoại của bạn.",
            textEn = "Show the group your most recent browser search history.",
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
            textEn = "You and the person opposite you must hold intense eye contact for 20 seconds without blinking.",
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
            textVi = "Cùng người bên trái thực hiện tư thế chụp ảnh tình tứ trong 10 giây.",
            textEn = "Strike a romantic couple pose with the person on your left for 10 seconds.",
            points = 25
        ),

        // 3. Group Challenge
        SecretChallenge(
            id = "sc_g1",
            type = SecretChallengeType.GROUP,
            textVi = "Tất cả mọi người cùng hô to tên ứng dụng 'Drink or Dare' 3 lần!",
            textEn = "Everyone in the room must chant 'Drink or Dare' out loud 3 times!",
            points = 15
        ),
        SecretChallenge(
            id = "sc_g2",
            type = SecretChallengeType.GROUP,
            textVi = "Cả nhóm cùng dơ tay chụp một tấm ảnh selfie hài hước ngay lập tức.",
            textEn = "Group selfie time! Everyone must strike a goofy face for a quick group photo.",
            points = 20
        ),
        SecretChallenge(
            id = "sc_g3",
            type = SecretChallengeType.GROUP,
            textVi = "Cả nhóm chơi trò vỗ tay theo nhịp: Ai trật nhịp đầu tiên nhận điểm phạt!",
            textEn = "Group rhythm clap game! First one to miss the beat takes a penalty!",
            points = 20
        ),

        // 4. Lucky Card
        SecretChallenge(
            id = "sc_l1",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Thần Tài: Bạn được miễn thử thách và nhận ngay +30 điểm!",
            textEn = "Jackpot Card: Free pass! You instantly gain +30 bonus points!",
            points = 30
        ),
        SecretChallenge(
            id = "sc_l2",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Bảo Hộ: Được khôi phục ngay +1 lượt Skip và +1 lượt Replace!",
            textEn = "Shield Token: Instantly restore +1 Skip and +1 Replace token!",
            points = 25
        ),
        SecretChallenge(
            id = "sc_l3",
            type = SecretChallengeType.LUCKY,
            textVi = "Thẻ Nhân Đôi: Lượt chơi tiếp theo của bạn sẽ được nhân đôi điểm thưởng!",
            textEn = "Double XP Boost: Your next completed challenge awards 2X points!",
            points = 25
        ),

        // 5. Double Trouble
        SecretChallenge(
            id = "sc_dt1",
            type = SecretChallengeType.DOUBLE_TROUBLE,
            textVi = "Bạn và người cao điểm nhất cùng phải thực hiện 15 cái chống đẩy/squat!",
            textEn = "You and the leader must perform 15 pushups/squats together!",
            points = 30
        ),
        SecretChallenge(
            id = "sc_dt2",
            type = SecretChallengeType.DOUBLE_TROUBLE,
            textVi = "Chỉ định 1 người chơi cùng bạn thì thầm một bí mật cho nhau.",
            textEn = "Pick a partner to whisper a secret to each other right now.",
            points = 25
        ),

        // 6. Reverse Card
        SecretChallenge(
            id = "sc_r1",
            type = SecretChallengeType.REVERSE,
            textVi = "Thẻ Đảo Ngược: Chuyển thử thách tiếp theo cho người bên trái bạn!",
            textEn = "Uno Reverse: Pass your upcoming challenge to the person on your left!",
            points = 20
        ),
        SecretChallenge(
            id = "sc_r2",
            type = SecretChallengeType.REVERSE,
            textVi = "Thẻ Chuyển Giao: Chọn 1 người chơi bất kỳ làm thay thử thách này!",
            textEn = "Delegation Token: Nominate any player to execute this challenge for you!",
            points = 20
        ),

        // 7. Mystery Punishment
        SecretChallenge(
            id = "sc_mp1",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Đóng vai một người mẫu điên rồ catwalk quanh bàn trong 15 giây.",
            textEn = "Act like a wild runway model doing a hilarious catwalk for 15 seconds.",
            points = 25
        ),
        SecretChallenge(
            id = "sc_mp2",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Để nhóm dùng bút kẻ mắt/son vẽ một hình vui nhộn lên má bạn.",
            textEn = "Let the group draw a funny doodle on your cheek with eyeliner/lipstick.",
            points = 35
        ),
        SecretChallenge(
            id = "sc_mp3",
            type = SecretChallengeType.MYSTERY_PUNISHMENT,
            textVi = "Tự nhận một biệt danh hài hước và bắt cả nhóm gọi bạn bằng tên đó hết ván đấu!",
            textEn = "Adopt a funny nickname and demand everyone call you by it for the rest of the game!",
            points = 30
        )
    )

    fun getRandomBatch(count: Int = 6): List<SecretChallenge> {
        return allSecretChallenges.shuffled().take(count)
    }
}
