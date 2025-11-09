package ru.mirea.services

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.config.*
import org.mindrot.jbcrypt.BCrypt
import ru.mirea.models.User
import ru.mirea.models.dto.LoginResponse
import ru.mirea.models.dto.UserInfoResponse
import ru.mirea.repositories.UserRepository
import java.util.*

class AuthService(
    private val config: ApplicationConfig,
    private val userRepository: UserRepository
) {
    private val secret = config.property("jwt.secret").getString()
    private val issuer = config.property("jwt.issuer").getString()
    private val audience = config.property("jwt.audience").getString()
    private val expiresIn = config.property("jwt.expiresIn").getString().toLong()

    suspend fun register(handle: String, email: String, password: String): UserInfoResponse? {
        // Проверяем что пользователь с таким handle или email не существует
        if (userRepository.findByHandle(handle) != null) {
            return null // Handle уже занят
        }
        if (userRepository.findByEmail(email) != null) {
            return null // Email уже занят
        }

        // Хешируем пароль
        val passwordHash = BCrypt.hashpw(password, BCrypt.gensalt())

        // Создаем пользователя
        val user = userRepository.create(handle, email, passwordHash) ?: return null

        return user.toUserInfoResponse()
    }

    suspend fun login(handle: String, password: String): LoginResponse? {
        val user = userRepository.findByHandle(handle) ?: return null

        // Проверяем пароль
        if (!BCrypt.checkpw(password, user.passwordHash)) {
            return null
        }

        // Генерируем JWT токен
        val token = generateToken(user)
        return LoginResponse(token)
    }

    suspend fun getUserInfo(userId: Int): UserInfoResponse? {
        val user = userRepository.findById(userId) ?: return null
        return user.toUserInfoResponse()
    }

    private fun generateToken(user: User): String {
        return JWT.create()
            .withAudience(audience)
            .withIssuer(issuer)
            .withClaim("userId", user.id)
            .withClaim("handle", user.handle)
            .withExpiresAt(Date(System.currentTimeMillis() + expiresIn))
            .sign(Algorithm.HMAC256(secret))
    }

    private fun User.toUserInfoResponse() = UserInfoResponse(
        id = id,
        handle = handle,
        email = email,
        createdAt = createdAt.toString()
    )
}