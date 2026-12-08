package com.thienanz.drinkordare.model

import android.os.Parcel
import android.os.Parcelable
import com.thienanz.drinkordare.data.AppLanguage

enum class SecretChallengeType(
    val titleVi: String,
    val titleEn: String,
    val badgeSymbol: String
) {
    PERSONAL("Thử thách Cá nhân", "Personal Challenge", "👤"),
    COUPLE("Thử thách Cặp đôi", "Couple Challenge", "👩‍❤️‍👨"),
    GROUP("Thử thách Nhóm", "Group Challenge", "👥"),
    LUCKY("Thẻ May Mắn", "Lucky Card", "🍀"),
    DOUBLE_TROUBLE("Thử thách Nhân đôi", "Double Trouble", "⚡"),
    REVERSE("Thẻ Đảo Ngược", "Reverse Card", "🔄"),
    MYSTERY_PUNISHMENT("Hình phạt Bí ẩn", "Mystery Punishment", "💀");

    fun getTitle(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) titleEn else titleVi
    }
}

data class SecretChallenge(
    val id: String,
    val type: SecretChallengeType,
    val textVi: String,
    val textEn: String,
    val points: Int = 20,
    val effect: CardEffect = CardEffect.NONE
) : Parcelable {

    constructor(parcel: Parcel) : this(
        id = parcel.readString() ?: "",
        type = parcel.readString()?.let { name -> SecretChallengeType.entries.find { it.name == name } }
            ?: SecretChallengeType.PERSONAL,
        textVi = parcel.readString() ?: "",
        textEn = parcel.readString() ?: "",
        points = parcel.readInt(),
        effect = parcel.readString()?.let { name -> CardEffect.entries.find { it.name == name } }
            ?: CardEffect.NONE
    )

    fun getText(language: AppLanguage): String {
        return if (language == AppLanguage.ENGLISH) textEn else textVi
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(type.name)
        parcel.writeString(textVi)
        parcel.writeString(textEn)
        parcel.writeInt(points)
        parcel.writeString(effect.name)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<SecretChallenge> {
        override fun createFromParcel(parcel: Parcel): SecretChallenge = SecretChallenge(parcel)
        override fun newArray(size: Int): Array<SecretChallenge?> = arrayOfNulls(size)
    }
}
