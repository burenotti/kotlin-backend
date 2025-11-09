package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class TweetResponse(
    val id: Int,
    val userId: Int,
    val userHandle: String,
    val text: String,
    val createdAt: String
)

@Serializable
data class TweetListResponse(
    val tweets: List<TweetResponse>,
    val total: Int
)