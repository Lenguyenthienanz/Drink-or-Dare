package com.thienanz.drinkordare.engine

import androidx.compose.ui.graphics.Color
import com.thienanz.drinkordare.data.AppLanguage
import com.thienanz.drinkordare.model.ChallengeCard
import com.thienanz.drinkordare.model.DeckType
import com.thienanz.drinkordare.model.DifficultyLevel
import com.thienanz.drinkordare.ui.theme.BrandPurple
import com.thienanz.drinkordare.ui.theme.DeckAmber
import com.thienanz.drinkordare.ui.theme.DeckBlue
import com.thienanz.drinkordare.ui.theme.DeckCoral
import com.thienanz.drinkordare.ui.theme.DeckViolet

object GameModes {
    val PARTY_CLASSIC = PartyClassicGameMode()
    val CHAOS_WHEEL = ChaosWheelGameMode()
    val CHAOS_TIME_ATTACK = ChaosTimeAttackGameMode()
    val SPICY_COUPLES = SpicyCouplesGameMode()
    val MYSTERY_ROULETTE = MysteryRouletteGameMode()

    val ALL_MODES: List<GameMode> = listOf(
        PARTY_CLASSIC,
        CHAOS_WHEEL,
        CHAOS_TIME_ATTACK,
        SPICY_COUPLES,
        MYSTERY_ROULETTE
    )

    fun getById(id: String): GameMode {
        return ALL_MODES.find { it.id == id } ?: PARTY_CLASSIC
    }
}

class PartyClassicGameMode : GameMode {
    override val id: String = "party_classic"
    override val badgeSymbol: String = "🍻"
    override val themeColor: Color = BrandPurple
    override val minPlayers: Int = 2
    override val maxPlayers: Int = 12
    override val defaultTimeLimitSeconds: Int? = null
    override val defaultDecks: Set<DeckType> = setOf(DeckType.TRUTH, DeckType.DARE)

    override fun getTitle(language: AppLanguage): String = "Party Classic"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Pass Phone • Safe & Fun" else "Chuyền máy • An toàn"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Classic pass-the-phone Truth or Dare with free Skip & Replace tokens for everyone."
        else
            "Chế độ chuyền máy truyền thống kết hợp Thật hay Thách cùng lượt Skip & Replace miễn phí."

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            card.deckType in selectedDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }
}

class ChaosWheelGameMode : GameMode {
    override val id: String = "chaos_wheel"
    override val badgeSymbol: String = "🎡"
    override val themeColor: Color = DeckAmber
    override val minPlayers: Int = 2
    override val maxPlayers: Int = 12
    override val defaultTimeLimitSeconds: Int? = null
    override val defaultDecks: Set<DeckType> = setOf(DeckType.CHAOS, DeckType.DARE, DeckType.TRUTH, DeckType.SPICY)

    override fun getTitle(language: AppLanguage): String = "Chaos Wheel"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Custom Dare • Spin Fate" else "Nhập thử thách • Quay tên"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Agree on a custom challenge together, then spin the wheel to see who takes it!"
        else
            "Cả nhóm thống nhất nhập 1 thử thách vui, sau đó quay vòng quay để xem ai sẽ nhận!"

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            card.deckType in selectedDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }
}

class ChaosTimeAttackGameMode : GameMode {
    override val id: String = "chaos_time_attack"
    override val badgeSymbol: String = "🎲"
    override val themeColor: Color = DeckBlue
    override val minPlayers: Int = 3
    override val maxPlayers: Int = 12
    override val defaultTimeLimitSeconds: Int = 15
    override val defaultDecks: Set<DeckType> = setOf(DeckType.CHAOS, DeckType.DARE)

    override fun getTitle(language: AppLanguage): String = "Chaos Time Attack"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "15s Timer • Speed Bonus" else "15s Đếm ngược • Kịch tính"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Fast-paced 15s turn timer with chaotic group dares and +5 speed bonus points!"
        else
            "Tốc độ cao 15 giây mỗi lượt, thử thách nhóm sôi động và thưởng thêm +5 điểm tốc độ!"

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        val activeDecks = selectedDecks.ifEmpty { defaultDecks }
        return allCards.filter { card ->
            card.deckType in activeDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }

    override fun calculatePoints(card: ChallengeCard, isTimeAttack: Boolean): Int {
        return card.points + (if (isTimeAttack) 5 else 0)
    }
}

class SpicyCouplesGameMode : GameMode {
    override val id: String = "spicy_couples"
    override val badgeSymbol: String = "🌶️"
    override val themeColor: Color = DeckCoral
    override val minPlayers: Int = 2
    override val maxPlayers: Int = 8
    override val defaultTimeLimitSeconds: Int? = null
    override val defaultDecks: Set<DeckType> = setOf(DeckType.SPICY, DeckType.TRUTH)

    override fun getTitle(language: AppLanguage): String = "Spicy Couples"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Playful Truths • Bold Dares" else "Táo bạo • Thật lòng"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Playful romantic truths and bold dares designed for couples or close friends."
        else
            "Những câu hỏi thật lòng và thử thách táo bạo dành cho cặp đôi hoặc nhóm bạn thân."

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        val activeDecks = selectedDecks.ifEmpty { defaultDecks }
        return allCards.filter { card ->
            card.deckType in activeDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
    }
}

class MysteryRouletteGameMode : GameMode {
    override val id: String = "mystery_roulette"
    override val badgeSymbol: String = "🔮"
    override val themeColor: Color = DeckViolet
    override val minPlayers: Int = 2
    override val maxPlayers: Int = 10
    override val defaultTimeLimitSeconds: Int? = null
    override val defaultDecks: Set<DeckType> = setOf(DeckType.MYSTERY, DeckType.CHAOS, DeckType.DARE)

    override fun getTitle(language: AppLanguage): String = "Mystery Roulette"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Power Cards • 2X & Swaps" else "Thẻ quyền năng • X2 & Đảo điểm"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Unpredictable draws packed with real 2X XP boosts, token revives, and score swaps!"
        else
            "Rút thẻ quyền năng thực thụ với hiệu ứng X2 điểm, hồi phục Skip/Replace và đảo bảng xếp hạng!"

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        val activeDecks = selectedDecks.ifEmpty { defaultDecks }
        val filtered = allCards.filter { card ->
            card.deckType in activeDecks && card.difficulty.levelOrder <= maxDifficulty.levelOrder
        }
        // Boost Mystery card representation when MYSTERY is selected so power effects shine
        val mysteryCards = filtered.filter { it.deckType == DeckType.MYSTERY }
        return if (mysteryCards.isNotEmpty() && activeDecks.size > 1) {
            val others = filtered.filterNot { it.deckType == DeckType.MYSTERY }
            mysteryCards + others.take(mysteryCards.size * 2)
        } else {
            filtered
        }
    }

    override fun calculatePoints(card: ChallengeCard, isTimeAttack: Boolean): Int {
        val mysteryBonus = if (card.deckType == DeckType.MYSTERY) 5 else 0
        return card.points + mysteryBonus
    }
}
