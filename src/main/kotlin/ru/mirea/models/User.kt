package ru.mirea.models

import java.time.Instant

data class User(
    val id: Int,
    val handle: String,
    val email: String,
    val passwordHash: String,
    val createdAt: Instant
)