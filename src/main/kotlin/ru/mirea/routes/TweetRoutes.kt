package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import ru.mirea.models.dto.CreateTweetRequest
import ru.mirea.models.dto.ErrorResponse
import ru.mirea.models.dto.SuccessResponse
import ru.mirea.repositories.UserRepository
import ru.mirea.services.TweetService

fun Route.tweetRoutes(tweetService: TweetService, userRepository: UserRepository) {
    route("/tweets") {
        authenticate("auth-jwt") {
            post {
                call.withAuthenticatedUser(userRepository) { user ->
                    val request = call.receive<CreateTweetRequest>()

                    val response = tweetService.createTweet(user.id, request.text)
                    if (response != null) {
                        call.respond(HttpStatusCode.Created, response)
                    } else {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse("TWEET_CREATION_FAILED", "Tweet text must be 255 characters or less")
                        )
                    }
                }
            }

            delete("/{id}") {
                call.withAuthenticatedUser(userRepository) { user ->
                    val tweetId = call.parameters["id"]?.toIntOrNull()

                    if (tweetId == null) {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse("INVALID_ID", "Invalid tweet ID")
                        )
                        return@withAuthenticatedUser
                    }

                    val success = tweetService.deleteTweet(tweetId, user.id)
                    if (success) {
                        call.respond(HttpStatusCode.OK, SuccessResponse("Tweet deleted successfully"))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse("TWEET_NOT_FOUND", "Tweet not found or you don't have permission to delete it")
                        )
                    }
                }
            }
        }

        get("/user/{handle}") {
            val handle = call.parameters["handle"]

            if (handle == null) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("INVALID_HANDLE", "Handle is required")
                )
                return@get
            }

            val response = tweetService.getUserTweets(handle)
            call.respond(HttpStatusCode.OK, response)
        }
    }
}