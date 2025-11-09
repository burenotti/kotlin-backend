package ru.mirea.database.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.timestamp
import java.time.Instant

object Tweets : Table("tweets") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(Users.id)
    val text = varchar("text", 255)
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }

    override val primaryKey = PrimaryKey(id)
}