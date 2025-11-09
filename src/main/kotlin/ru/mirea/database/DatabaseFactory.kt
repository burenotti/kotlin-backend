package ru.mirea.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import io.ktor.server.config.*
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.transactions.transaction
import ru.mirea.database.tables.Subscriptions
import ru.mirea.database.tables.Tweets
import ru.mirea.database.tables.Users

object DatabaseFactory {
    fun init(config: ApplicationConfig) {
        val driverClassName = config.property("storage.driverClassName").getString()
        // Читаем из переменных окружения, если есть, иначе из конфига
        val jdbcURL = System.getenv("STORAGE_JDBC_URL")
            ?: config.property("storage.jdbcURL").getString()
        val user = System.getenv("STORAGE_USER")
            ?: config.property("storage.user").getString()
        val password = System.getenv("STORAGE_PASSWORD")
            ?: config.property("storage.password").getString()
        val maxPoolSize = config.property("storage.maxPoolSize").getString().toInt()

        val database = Database.connect(createHikariDataSource(
            url = jdbcURL,
            driver = driverClassName,
            user = user,
            password = password,
            maxPoolSize = maxPoolSize
        ))

        transaction(database) {
            SchemaUtils.create(Users, Tweets, Subscriptions)
        }
    }

    private fun createHikariDataSource(
        url: String,
        driver: String,
        user: String,
        password: String,
        maxPoolSize: Int
    ): HikariDataSource {
        val config = HikariConfig().apply {
            driverClassName = driver
            jdbcUrl = url
            username = user
            this.password = password
            maximumPoolSize = maxPoolSize
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        return HikariDataSource(config)
    }

    suspend fun <T> dbQuery(block: suspend () -> T): T =
        newSuspendedTransaction(Dispatchers.IO) { block() }
}