package com.example.myfirstapp.data.entity

import androidx.annotation.Keep
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Keep
@Entity(tableName = "members")
data class Member(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val phone: String = "",
    val roomNo: String = "",
    val joinDate: Long = 0L
) {
    // No-argument constructor required for Firestore
    constructor() : this(
        id = UUID.randomUUID().toString(),
        name = "",
        phone = "",
        roomNo = "",
        joinDate = 0L
    )
}
