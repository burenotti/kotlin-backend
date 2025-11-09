package ru.mirea.services

import ru.mirea.models.Tweet
import ru.mirea.models.dto.TweetListResponse
import ru.mirea.models.dto.TweetResponse
import ru.mirea.repositories.TweetRepository
import ru.mirea.repositories.UserRepository

class TweetService(
    private val tweetRepository: TweetRepository,
    private val userRepository: UserRepository
) {
    suspend fun createTweet(userId: Int, text: String): TweetResponse? {
        // Валидация длины твита
        if (text.length > 255) {
            return null
        }

        val tweet = tweetRepository.create(userId, text) ?: return null
        return tweet.toTweetResponse()
    }

    suspend fun deleteTweet(tweetId: Int, userId: Int): Boolean {
        return tweetRepository.delete(tweetId, userId)
    }

    suspend fun getUserTweets(handle: String): TweetListResponse {
        val tweets = tweetRepository.findByUserHandle(handle)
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