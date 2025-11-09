package ru.mirea.services

import ru.mirea.models.Tweet
import ru.mirea.models.dto.TweetListResponse
import ru.mirea.models.dto.TweetResponse
import ru.mirea.repositories.TweetRepository
import ru.mirea.repositories.UserRepository

class FeedService(
    private val tweetRepository: TweetRepository,
    private val userRepository: UserRepository
) {
    suspend fun getFeed(userId: Int, offset: Int, limit: Int): TweetListResponse {
        val tweets = tweetRepository.getFeed(userId, offset, limit)
        return TweetListResponse(
            tweets = tweets.map { it.toTweetResponse() },
            total = tweets.size
        )
    }

    private suspend fun Tweet.toTweetResponse(): TweetResponse {
        val user = userRepository.findById(userId)
        return TweetResponse(
            id = id,
            userId = userId,
            userHandle = user?.handle ?: "unknown",
            text = text,
            createdAt = createdAt.toString()
        )
    }
}