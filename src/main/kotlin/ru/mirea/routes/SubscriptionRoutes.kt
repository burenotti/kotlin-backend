package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import ru.mirea.models.dto.ErrorResponse
import ru.mirea.models.dto.SubscriptionRequest
import ru.mirea.models.dto.SuccessResponse
import ru.mirea.repositories.UserRepository
import ru.mirea.services.SubscriptionService

fun Route.subscriptionRoutes(subscriptionService: SubscriptionService, userRepository: UserRepository) {
    route("/subscriptions") {
        authenticate("auth-jwt") {
            post {
                call.withAuthenticatedUser(userRepository) { user ->
                    val request = call.receive<SubscriptionRequest>()

                    val response = subscriptionService.subscribe(user.id, request.handle)
                    if (response != null) {
                        call.respond(HttpStatusCode.Created, response)
                    } else {
                        call.respond(
                            HttpStatusCode.BadRequest,
                            ErrorResponse("SUBSCRIPTION_FAILED", "Cannot subscribe to this user or already subscribed")
                        )
                    }
                }
            }

            delete {
                call.withAuthenticatedUser(userRepository) { user ->
                    val request = call.receive<SubscriptionRequest>()

                    val success = subscriptionService.unsubscribe(user.id, request.handle)
                    if (success) {
                        call.respond(HttpStatusCode.OK, SuccessResponse("Successfully unsubscribed"))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            ErrorResponse("UNSUBSCRIPTION_FAILED", "User not found or not subscribed")
                        )
                    }
                }
            }
        }
    }
}