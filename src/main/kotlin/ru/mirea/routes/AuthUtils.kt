package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import ru.mirea.models.User
import ru.mirea.models.dto.ErrorResponse
import ru.mirea.repositories.UserRepository

suspend fun ApplicationCall.withAuthenticatedUser(
    userRepository: UserRepository,
    block: suspend (User) -> Unit
) {
    val principal = principal<JWTPrincipal>()
    val userId = principal?.payload?.getClaim("userId")?.asInt()

    if (userId == null) {
        respond(HttpStatusCode.Unauthorized, ErrorResponse("UNAUTHORIZED", "Invalid token"))
        return
    }

    val user = userRepository.findById(userId)
    if (user == null) {
        respond(HttpStatusCode.NotFound, ErrorResponse("USER_NOT_FOUND", "User not found"))
        return
    }

    block(user)
}