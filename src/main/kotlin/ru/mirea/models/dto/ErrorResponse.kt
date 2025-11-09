package ru.mirea.models.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val error: String,
    val message: String? = null
)

@Serializable
data class SuccessResponse(
    val message: String
)