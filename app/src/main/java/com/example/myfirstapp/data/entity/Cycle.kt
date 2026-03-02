package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "cycles")
data class Cycle(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val cycleNumber: Int = 1,
    val startDate: Long = 0L,
    val endDate: Long? = null,
    val isClosed: Boolean = false
) {
    constructor() : this(
        id = UUID.randomUUID().toString(),
        cycleNumber = 1,
        startDate = 0L,
        endDate = null,
        isClosed = false
    )
}
