package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    val token: String
)

@Serializable
data class UserInfoResponse(
    val id: Int,
    val handle: String,
    val email: String,
    val createdAt: String
)