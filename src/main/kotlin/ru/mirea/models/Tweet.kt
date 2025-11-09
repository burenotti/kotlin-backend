package ru.mirea.models

import java.time.Instant

data class Tweet(
    val id: Int,
    val userId: Int,
    val text: String,
    val createdAt: Instant
)