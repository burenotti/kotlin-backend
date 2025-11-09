package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val handle: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val handle: String,
    val password: String
)