package ru.mirea.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import ru.mirea.database.DatabaseFactory.dbQuery
import ru.mirea.database.tables.Subscriptions
import ru.mirea.database.tables.Tweets
import ru.mirea.database.tables.Users
import ru.mirea.models.Tweet

class TweetRepository {

    suspend fun create(userId: Int, text: String): Tweet? = dbQuery {
        val insertStatement = Tweets.insert {
            it[Tweets.userId] = userId
            it[Tweets.text] = text
        }
        insertStatement.resultedValues?.singleOrNull()?.let(::resultRowToTweet)
    }

    suspend fun findById(id: Int): Tweet? = dbQuery {
        Tweets.selectAll()
            .where { Tweets.id eq id }
            .map(::resultRowToTweet)
            .singleOrNull()
    }

    suspend fun findByUserId(userId: Int): List<Tweet> = dbQuery {
        Tweets.selectAll()
            .where { Tweets.userId eq userId }
            .orderBy(Tweets.createdAt, SortOrder.DESC)
            .map(::resultRowToTweet)
    }

    suspend fun findByUserHandle(handle: String): List<Tweet> = dbQuery {
        (Tweets innerJoin Users)
            .selectAll()
            .where { Users.handle eq handle }
            .orderBy(Tweets.createdAt, SortOrder.DESC)
            .map(::resultRowToTweet)
    }

    suspend fun getFeed(userId: Int, offset: Int, limit: Int): List<Tweet> = dbQuery {
        Tweets.innerJoin(
            Subscriptions,
            onColumn = { Tweets.userId },
            otherColumn = { Subscriptions.subscribedToId }
        )
            .select(Tweets.columns)
            .where { Subscriptions.subscriberId eq userId }
            .orderBy(Tweets.createdAt, SortOrder.DESC)
            .limit(limit, offset.toLong())
            .map(::resultRowToTweet)
    }

    suspend fun delete(id: Int, userId: Int): Boolean = dbQuery {
        Tweets.deleteWhere {
            (Tweets.id eq id) and (Tweets.userId eq userId)
        } > 0
    }

    private fun resultRowToTweet(row: ResultRow) = Tweet(
        id = row[Tweets.id],
        userId = row[Tweets.userId],
        text = row[Tweets.text],
        createdAt = row[Tweets.createdAt]
    )
}