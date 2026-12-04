package com.example.drinkordare.engine

import androidx.compose.ui.graphics.Color
import com.example.drinkordare.data.AppLanguage
import com.example.drinkordare.model.ChallengeCard
import com.example.drinkordare.model.DeckType
import com.example.drinkordare.model.DifficultyLevel
import com.example.drinkordare.ui.theme.BrandPurple
import com.example.drinkordare.ui.theme.DeckAmber
import com.example.drinkordare.ui.theme.DeckBlue
import com.example.drinkordare.ui.theme.DeckCoral
import com.example.drinkordare.ui.theme.DeckGreen
import com.example.drinkordare.ui.theme.DeckViolet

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

    override fun getTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Party Classic" else "Party Classic"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Pass Phone • Safe & Fun" else "Chuyền máy • An toàn"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Classic pass-the-phone Truth or Dare with free Skip & Replace power-ups for everyone."
        else
            "Chế độ chuyền máy truyền thống kết hợp Thật hay Thách với các quyền năng Skip & Replace."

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

    override fun getTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Chaos Wheel" else "Chaos Wheel"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Custom Dare • Spin Fate" else "Nhập thử thách • Quay tên"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Agree on a custom challenge or penalty as a group, then spin the wheel to see who takes it!"
        else
            "Cả nhóm thống nhất nhập 1 thử thách hoặc hình phạt, sau đó quay vòng quay để xem ai sẽ nhận!"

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

    override fun getTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Chaos Time Attack" else "Chaos Time Attack"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "15s Timer • Sudden Death" else "15s Đếm ngược • Kịch tính"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Fast-paced 15s turn timer with chaotic group mini-dares and bonus speed points!"
        else
            "Tốc độ cao với 15s mỗi lượt, nhóm thử thách bất ngờ và thưởng thêm điểm tốc độ!"

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            (card.deckType == DeckType.CHAOS || card.deckType in selectedDecks) &&
                    card.difficulty.levelOrder <= maxDifficulty.levelOrder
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

    override fun getTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Spicy Couples" else "Spicy Couples"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Intimate Truths • Bold Dares" else "Táo bạo • Thật lòng"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Intimate truths and bold dares designed for couples or close pairs."
        else
            "Những câu hỏi thật lòng và thử thách táo bạo dành cho cặp đôi hoặc bạn thân."

    override fun filterCards(
        allCards: List<ChallengeCard>,
        selectedDecks: Set<DeckType>,
        maxDifficulty: DifficultyLevel
    ): List<ChallengeCard> {
        return allCards.filter { card ->
            (card.deckType == DeckType.SPICY || card.deckType in selectedDecks) &&
                    card.difficulty.levelOrder <= maxDifficulty.levelOrder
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
    override val defaultDecks: Set<DeckType> = setOf(DeckType.MYSTERY, DeckType.TRUTH, DeckType.DARE)

    override fun getTitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Mystery Roulette" else "Mystery Roulette"

    override fun getSubtitle(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH) "Random Bonuses • Power Tokens" else "Vòng quay bí ẩn • Thưởng ngẫu nhiên"

    override fun getDescription(language: AppLanguage): String =
        if (language == AppLanguage.ENGLISH)
            "Unpredictable card draws with instant XP boosts, power tokens, and duel challenges!"
        else
            "Rút thẻ bí ẩn với các hiệu ứng cộng điểm, thẻ quyền lực và thách đấu ngẫu nhiên!"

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
