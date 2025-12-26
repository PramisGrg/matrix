package com.example.myapplication.data

data class RoomSummary(
    val roomId: String,
    val name: String,
    val lastMessage: String? = null
)