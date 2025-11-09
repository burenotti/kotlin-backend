package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import ru.mirea.repositories.UserRepository
import ru.mirea.services.FeedService

fun Route.feedRoutes(feedService: FeedService, userRepository: UserRepository) {
    route("/feed") {
        authenticate("auth-jwt") {
            get {
                call.withAuthenticatedUser(userRepository) { user ->
                    val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
                    val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 20

                    val response = feedService.getFeed(user.id, offset, limit)
                    call.respond(HttpStatusCode.OK, response)
                }
            }
        }
    }
}