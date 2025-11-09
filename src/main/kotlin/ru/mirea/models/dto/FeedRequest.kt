package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class FeedRequest(
    val offset: Int = 0,
    val limit: Int = 20
)