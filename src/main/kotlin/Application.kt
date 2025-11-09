package ru.mirea

import io.ktor.server.application.*
import ru.mirea.database.DatabaseFactory

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    // Инициализация БД
    DatabaseFactory.init(environment.config)

    // Настройка плагинов
    configureHTTP()
    configureSecurity()
    configureRouting()
}
