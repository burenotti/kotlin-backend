package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionResponse(
    val subscriberId: Int,
    val subscribedToId: Int,
    val subscribedToHandle: String,
    val createdAt: String
)