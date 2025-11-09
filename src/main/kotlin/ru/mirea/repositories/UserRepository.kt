package ru.mirea.repositories

import org.jetbrains.exposed.sql.*
import ru.mirea.database.DatabaseFactory.dbQuery
import ru.mirea.database.tables.Users
import ru.mirea.models.User

class UserRepository {

    suspend fun create(handle: String, email: String, passwordHash: String): User? = dbQuery {
        val insertStatement = Users.insert {
            it[Users.handle] = handle
            it[Users.email] = email
            it[Users.passwordHash] = passwordHash
        }
        insertStatement.resultedValues?.singleOrNull()?.let(::resultRowToUser)
    }

    suspend fun findById(id: Int): User? = dbQuery {
        Users.selectAll()
            .where { Users.id eq id }
            .map(::resultRowToUser)
            .singleOrNull()
    }

    suspend fun findByHandle(handle: String): User? = dbQuery {
        Users.selectAll()
            .where { Users.handle eq handle }
            .map(::resultRowToUser)
            .singleOrNull()
    }

    suspend fun findByEmail(email: String): User? = dbQuery {
        Users.selectAll()
            .where { Users.email eq email }
            .map(::resultRowToUser)
            .singleOrNull()
    }

    suspend fun searchByHandle(query: String, limit: Int = 10): List<User> = dbQuery {
        Users.selectAll()
            .where { Users.handle like "%$query%" }
            .limit(limit)
            .map(::resultRowToUser)
    }

    private fun resultRowToUser(row: ResultRow) = User(
        id = row[Users.id],
        handle = row[Users.handle],
        email = row[Users.email],
        passwordHash = row[Users.passwordHash],
        createdAt = row[Users.createdAt]
    )
}