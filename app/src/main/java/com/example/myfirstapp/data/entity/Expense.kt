package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val memberId: String? = null,
    val amount: Double = 0.0,
    val note: String = "",
    val date: Long = 0L,
    val settled: Boolean = false,
    val cycleId: String? = null
) {
    constructor() : this(
        id = UUID.randomUUID().toString(),
        memberId = null,
        amount = 0.0,
        note = "",
        date = 0L,
        settled = false,
        cycleId = null
    )
}
