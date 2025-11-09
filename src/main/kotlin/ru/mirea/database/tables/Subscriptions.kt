package ru.mirea.database.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Subscriptions : Table("subscriptions") {
    val subscriberId = integer("subscriber_id").references(Users.id)
    val subscribedToId = integer("subscribed_to_id").references(Users.id)
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }

    override val primaryKey = PrimaryKey(subscriberId, subscribedToId)

    init {
        // Индекс для быстрого получения подписок пользователя
        index(false, subscriberId)
        // Индекс для быстрого получения подписчиков
        index(false, subscribedToId)
    }
}