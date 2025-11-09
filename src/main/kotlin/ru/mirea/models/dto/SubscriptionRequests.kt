package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubscriptionRequest(
    val handle: String
)