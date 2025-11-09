package ru.mirea.routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import ru.mirea.models.dto.ErrorResponse
import ru.mirea.models.dto.LoginRequest
import ru.mirea.models.dto.RegisterRequest
import ru.mirea.services.AuthService

fun Route.authRoutes(authService: AuthService) {
    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()

            val response = authService.register(request.handle, request.email, request.password)
            if (response != null) {
                call.respond(HttpStatusCode.Created, response)
            } else {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("REGISTRATION_FAILED", "User with this handle or email already exists")
                )
            }
        }

        post("/login") {
            val request = call.receive<LoginRequest>()

            val response = authService.login(request.handle, request.password)
            if (response != null) {
                call.respond(HttpStatusCode.OK, response)
            } else {
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse("LOGIN_FAILED", "Invalid credentials")
                )
            }
        }

        authenticate("auth-jwt") {
            get("/me") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal!!.payload.getClaim("userId").asInt()

                val response = authService.getUserInfo(userId)
                if (response != null) {
                    call.respond(HttpStatusCode.OK, response)
                } else {
                    call.respond(
                        HttpStatusCode.NotFound,
                        ErrorResponse("USER_NOT_FOUND", "User not found")
                    )
                }
            }
        }
    }
}