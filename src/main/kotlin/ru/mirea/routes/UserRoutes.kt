package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.coroutines.delay
import ru.mirea.models.dto.ErrorResponse
import ru.mirea.repositories.UserRepository
import ru.mirea.services.UserService

fun Route.userRoutes(userService: UserService, userRepository: UserRepository) {
    route("/users") {
        get("/search") {
            val query = call.request.queryParameters["q"]

            if (query.isNullOrBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_QUERY", "Query parameter 'q' is required")
                )
                return@get
            }

            val response = userService.searchUsers(query)

            delay(1000)

            call.respond(HttpStatusCode.OK, response)
        }

        authenticate("auth-jwt") {
            get("/{handle}") {
                call.withAuthenticatedUser(userRepository) { user ->
                    val handle = call.parameters["handle"]

                    if (handle.isNullOrBlank()) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse("INVALID_HANDLE", "Handle parameter is required")
                        )
                        return@withAuthenticatedUser
                    }

                    val response = userService.getUserProfile(handle, user.id)

                    if (response == null) {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse("USER_NOT_FOUND", "User with handle '$handle' not found")
                        )
                        return@withAuthenticatedUser
                    }

                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }
}