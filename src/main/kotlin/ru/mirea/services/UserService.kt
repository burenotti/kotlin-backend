package ru.mirea.services

import ru.mirea.models.dto.UserListResponse
import ru.mirea.models.dto.UserProfileResponse
import ru.mirea.models.dto.UserSearchResponse
import ru.mirea.repositories.SubscriptionRepository
import ru.mirea.repositories.UserRepository
import java.time.format.DateTimeFormatter

class UserService(
    private val userRepository: UserRepository,
    private val subscriptionRepository: SubscriptionRepository
) {
    suspend fun searchUsers(query: String, limit: Int = 10): UserListResponse {
        val users = userRepository.searchByHandle(query, limit)
        return UserListResponse(
            users = users.map { user ->
                UserSearchResponse(
                    id = user.id,
                    handle = user.handle
                )
            }
        )
    }

    suspend fun getUserProfile(handle: String, currentUserId: Int): UserProfileResponse? {
        val user = userRepository.findByHandle(handle) ?: return null

        val isSubscribed = subscriptionRepository.isSubscribed(currentUserId, user.id)

        return UserProfileResponse(
            handle = user.handle,
            createdAt = user.createdAt.toString(),
            isSubscribed = isSubscribed
        )
    }
}