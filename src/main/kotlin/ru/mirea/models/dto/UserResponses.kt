package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserSearchResponse(
    val id: Int,
    val handle: String
)

@Serializable
data class UserListResponse(
    val users: List<UserSearchResponse>
)

@Serializable
data class UserProfileResponse(
    val handle: String,
    val createdAt: String,
    val isSubscribed: Boolean
)