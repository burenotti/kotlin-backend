package ru.mirea

import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import ru.mirea.repositories.SubscriptionRepository
import ru.mirea.repositories.TweetRepository
import ru.mirea.repositories.UserRepository
import ru.mirea.routes.*
import ru.mirea.services.*

fun Application.configureRouting() {
    // Инициализация репозиториев
    val userRepository = UserRepository()
    val tweetRepository = TweetRepository()
    val subscriptionRepository = SubscriptionRepository()

    // Инициализация сервисов
    val authService = AuthService(environment.config, userRepository)
    val userService = UserService(userRepository, subscriptionRepository)
    val tweetService = TweetService(tweetRepository, userRepository)
    val subscriptionService = SubscriptionService(subscriptionRepository, userRepository)
    val feedService = FeedService(tweetRepository, userRepository)

    routing {
        get("/") {
            call.respondText("Twitter Clone API")
        }

        // Регистрация роутов
        authRoutes(authService)
        userRoutes(userService, userRepository)
        tweetRoutes(tweetService, userRepository)
        subscriptionRoutes(subscriptionService, userRepository)
        feedRoutes(feedService, userRepository)
    }
}
