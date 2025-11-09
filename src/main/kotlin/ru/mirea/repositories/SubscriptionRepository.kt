package ru.mirea.repositories

import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import ru.mirea.database.DatabaseFactory.dbQuery
import ru.mirea.database.tables.Subscriptions
import ru.mirea.database.tables.Users
import java.time.Instant

class SubscriptionRepository {

    suspend fun subscribe(subscriberId: Int, subscribedToId: Int): Boolean = dbQuery {
        try {
            Subscriptions.insert {
                it[Subscriptions.subscriberId] = subscriberId
                it[Subscriptions.subscribedToId] = subscribedToId
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun unsubscribe(subscriberId: Int, subscribedToId: Int): Boolean = dbQuery {
        Subscriptions.deleteWhere {
            (Subscriptions.subscriberId eq subscriberId) and
            (Subscriptions.subscribedToId eq subscribedToId)
        } > 0
    }

    suspend fun isSubscribed(subscriberId: Int, subscribedToId: Int): Boolean = dbQuery {
        Subscriptions.selectAll()
            .where {
                (Subscriptions.subscriberId eq subscriberId) and
                (Subscriptions.subscribedToId eq subscribedToId)
            }
            .count() > 0
    }

    suspend fun getSubscribedUserIds(subscriberId: Int): List<Int> = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.subscriberId eq subscriberId }
            .map { it[Subscriptions.subscribedToId] }
    }

    suspend fun getSubscribersCount(userId: Int): Long = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.subscribedToId eq userId }
            .count()
    }

    suspend fun getSubscriptionsCount(userId: Int): Long = dbQuery {
        Subscriptions.selectAll()
            .where { Subscriptions.subscriberId eq userId }
            .count()
    }

    suspend fun getSubscriptionInfo(subscriberId: Int, subscribedToId: Int): SubscriptionInfo? = dbQuery {
        Subscriptions.innerJoin(Users, { Subscriptions.subscribedToId }, { Users.id })
            .select(
                Subscriptions.subscriberId,
                Subscriptions.subscribedToId,
                Subscriptions.createdAt,
                Users.handle
            )
            .where {
                (Subscriptions.subscriberId eq subscriberId) and
                (Subscriptions.subscribedToId eq subscribedToId)
            }
            .map {
                SubscriptionInfo(
                    subscriberId = it[Subscriptions.subscriberId],
                    subscribedToId = it[Subscriptions.subscribedToId],
                    subscribedToHandle = it[Users.handle],
                    createdAt = it[Subscriptions.createdAt]
                )
            }
            .singleOrNull()
    }
}

data class SubscriptionInfo(
    val subscriberId: Int,
    val subscribedToId: Int,
    val subscribedToHandle: String,
    val createdAt: Instant
)