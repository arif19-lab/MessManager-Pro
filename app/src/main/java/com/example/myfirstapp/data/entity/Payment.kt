package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "payments")
data class Payment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val memberId: String = "",
    val amount: Double = 0.0,
    val month: String = "",
    val date: Long = 0L,
    val settled: Boolean = false,
    val cycleId: String? = null
) {
    constructor() : this(
        id = UUID.randomUUID().toString(),
        memberId = "",
        amount = 0.0,
        month = "",
        date = 0L,
        settled = false,
        cycleId = null
    )
}
