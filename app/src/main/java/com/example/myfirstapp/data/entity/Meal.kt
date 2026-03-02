package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(
    tableName = "meals",
    indices = [Index(value = ["memberId", "date"], unique = true)]
)
data class Meal(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val memberId: String = "",
    val date: Long = 0L,
    val breakfast: Double = 0.0,
    val lunch: Double = 0.0,
    val dinner: Double = 0.0,
    val settled: Boolean = false,
    val guestNote: String? = null,
    val guestMeals: Double = 0.0,
    val cycleId: String? = null
) {
    constructor() : this(
        id = UUID.randomUUID().toString(),
        memberId = "",
        date = 0L,
        breakfast = 0.0,
        lunch = 0.0,
        dinner = 0.0,
        settled = false,
        guestNote = null,
        guestMeals = 0.0,
        cycleId = null
    )
}
