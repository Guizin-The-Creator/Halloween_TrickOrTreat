package com.example.halloween.models

data class House(
    val id: Long = 0,
    val name: String,
    val address: String,
    val scareLevel: Int,
    val visitedAt: Long,
    val candies: List<Candy> = emptyList()
)

data class Candy(
    val id: Long = 0,
    val houseId: Long,
    val type: String,
    val qty: Int
)