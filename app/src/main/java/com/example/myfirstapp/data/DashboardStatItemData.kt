package com.example.myfirstapp.data

data class DashboardStatItemData(
    val title: String,
    val value: String,
    val secondaryValue: String? = null // Optional secondary value for right side
)
