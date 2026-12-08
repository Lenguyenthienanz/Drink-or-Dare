package com.thienanz.drinkordare.model

import android.os.Parcel
import android.os.Parcelable
import java.util.UUID

data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val score: Int = 0,
    val skipsRemaining: Int = 2,
    val replacesRemaining: Int = 2,
    val completedCount: Int = 0,
    val skipsUsed: Int = 0,
    val replacesUsed: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val hasDoubleXpNext: Boolean = false
) : Parcelable {

    constructor(parcel: Parcel) : this(
        id = parcel.readString() ?: UUID.randomUUID().toString(),
        name = parcel.readString() ?: "",
        score = parcel.readInt(),
        skipsRemaining = parcel.readInt(),
        replacesRemaining = parcel.readInt(),
        completedCount = parcel.readInt(),
        skipsUsed = parcel.readInt(),
        replacesUsed = parcel.readInt(),
        currentStreak = parcel.readInt(),
        bestStreak = parcel.readInt(),
        hasDoubleXpNext = parcel.readInt() != 0
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(name)
        parcel.writeInt(score)
        parcel.writeInt(skipsRemaining)
        parcel.writeInt(replacesRemaining)
        parcel.writeInt(completedCount)
        parcel.writeInt(skipsUsed)
        parcel.writeInt(replacesUsed)
        parcel.writeInt(currentStreak)
        parcel.writeInt(bestStreak)
        parcel.writeInt(if (hasDoubleXpNext) 1 else 0)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Player> {
        override fun createFromParcel(parcel: Parcel): Player = Player(parcel)
        override fun newArray(size: Int): Array<Player?> = arrayOfNulls(size)
    }
}
