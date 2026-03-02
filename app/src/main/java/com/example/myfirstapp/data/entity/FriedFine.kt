package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "fried_fine")
data class FriedFine(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String = "", // Add userId for proper data isolation
    val memberId: String = "",
    val amount: Double = 0.0,
    val reason: String = "",
    val date: Long = 0L,
    val settled: Boolean = false
) {
    // No-argument constructor required for Firestore
    constructor() : this(
        id = UUID.randomUUID().toString(),
        userId = "",
        memberId = "",
        amount = 0.0,
        reason = "",
        date = 0L,
        settled = false
    )
}