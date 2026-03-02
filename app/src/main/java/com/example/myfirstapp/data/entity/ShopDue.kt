package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "shop_due")
data class ShopDue(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val amount: Double = 0.0,
    val date: Long = 0L,
    val note: String = "",
    val settled: Boolean = false
) {
    // No-argument constructor required for Firestore
    constructor() : this(
        id = UUID.randomUUID().toString(),
        amount = 0.0,
        date = 0L,
        note = "",
        settled = false
    )
}
