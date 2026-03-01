# Этап сборки
FROM gradle:8.10.2-jdk21 AS build
WORKDIR /app

# Копируем файлы Gradle и исходники
COPY build.gradle.kts settings.gradle.kt? .
COPY gradle.properties ?.
COPY src ./src

# Сборка приложения (исключая тесты для ускорения)
RUN gradle build -x test --no-daemon

# Этап выполнения
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Копируем jar из этапа сборки
COPY --from=build /app/build/libs/*.jar app.jar

# Порт приложения (REST, WebSocket, gRPC)
EXPOSE 8080 9090

# Запуск
ENTRYPOINT ["java", "-jar", "app.jar"]