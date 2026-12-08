package com.thienanz.drinkordare.model

import android.os.Parcel
import android.os.Parcelable
import com.thienanz.drinkordare.data.AppLanguage

enum class CardEffect {
    NONE,
    RESTORE_TOKENS,
    DOUBLE_NEXT_XP,
    INSTANT_BONUS,
    SWAP_LEADER_TRAILER
}

data class ChallengeCard(
    val id: String,
    val textVi: String,
    val textEn: String,
    val deckType: DeckType,
    val difficulty: DifficultyLevel,
    val points: Int = 10,
    val effect: CardEffect = CardEffect.NONE
) : Parcelable {

    constructor(parcel: Parcel) : this(
        id = parcel.readString() ?: "",
        textVi = parcel.readString() ?: "",
        textEn = parcel.readString() ?: "",
        deckType = parcel.readString()?.let { name -> DeckType.entries.find { it.name == name } } ?: DeckType.TRUTH,
        difficulty = parcel.readString()?.let { name -> DifficultyLevel.entries.find { it.name == name } } ?: DifficultyLevel.NORMAL,
        points = parcel.readInt(),
        effect = parcel.readString()?.let { name -> CardEffect.entries.find { it.name == name } } ?: CardEffect.NONE
    )

    fun getText(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) textEn else textVi
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(textVi)
        parcel.writeString(textEn)
        parcel.writeString(deckType.name)
        parcel.writeString(difficulty.name)
        parcel.writeInt(points)
        parcel.writeString(effect.name)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<ChallengeCard> {
        override fun createFromParcel(parcel: Parcel): ChallengeCard = ChallengeCard(parcel)
        override fun newArray(size: Int): Array<ChallengeCard?> = arrayOfNulls(size)
    }
}
