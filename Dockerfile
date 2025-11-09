FROM gradle:8.11-jdk21 AS build
WORKDIR /app

# Копируем gradle файлы для кеширования зависимостей
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
COPY gradle ./gradle

# Скачиваем зависимости
RUN gradle dependencies --no-daemon

# Копируем исходники
COPY src ./src

# Собираем приложение
RUN gradle buildFatJar --no-daemon

# Финальный образ
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Копируем собранный jar
COPY --from=build /app/build/libs/*-all.jar app.jar

# Порт приложения
EXPOSE 8080

# Запуск
ENTRYPOINT ["java", "-jar", "app.jar"]