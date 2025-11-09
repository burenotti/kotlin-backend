package ru.mirea.services

import ru.mirea.models.dto.SubscriptionResponse
import ru.mirea.repositories.SubscriptionRepository
import ru.mirea.repositories.UserRepository

class SubscriptionService(
    private val subscriptionRepository: SubscriptionRepository,
    private val userRepository: UserRepository
) {
    suspend fun subscribe(subscriberId: Int, targetHandle: String): SubscriptionResponse? {
        // Находим пользователя по handle
        val targetUser = userRepository.findByHandle(targetHandle) ?: return null

        // Нельзя подписаться на самого себя
        if (subscriberId == targetUser.id) {
            return null
        }

        // Подписываемся
        val success = subscriptionRepository.subscribe(subscriberId, targetUser.id)
        if (!success) {
            return null
        }

        // Получаем информацию о подписке
        val subscriptionInfo = subscriptionRepository.getSubscriptionInfo(subscriberId, targetUser.id)
            ?: return null

        return SubscriptionResponse(
            subscriberId = subscriptionInfo.subscriberId,
            subscribedToId = subscriptionInfo.subscribedToId,
            subscribedToHandle = subscriptionInfo.subscribedToHandle,
            createdAt = subscriptionInfo.createdAt.toString()
        )
    }

    suspend fun unsubscribe(subscriberId: Int, targetHandle: String): Boolean {
        // Находим пользователя по handle
        val targetUser = userRepository.findByHandle(targetHandle) ?: return false

        // Отписываемся
        return subscriptionRepository.unsubscribe(subscriberId, targetUser.id)
    }
}