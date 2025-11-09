package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateTweetRequest(
    val text: String
)