# Tarot Core Service

Сервис для гадания на картах Таро. Является центральным компонентом системы: принимает запросы от клиентов (Telegram-бот, веб-интерфейс), генерирует случайные расклады, взаимодействует с AI-сервисом через RabbitMQ и хранит данные в MongoDB, PostgreSQL, Redis и MinIO.

## Технологии

- Kotlin + Spring Boot 3.4
- JDK 21
- MongoDB (справочник карт)
- PostgreSQL (история раскладов, пользователи)
- Redis (состояния сессий, маппинг UUID)
- RabbitMQ (асинхронное взаимодействие с AI)
- MinIO (хранение изображений карт)
- gRPC (для Telegram-бота)
- WebSocket (для веб-клиента)
- Gradle (сборка)

## Локальный запуск

### Предварительные требования

- Docker и Docker Compose
- (Опционально) Java 21 и Gradle, если хотите запускать без Docker

### Запуск всех зависимостей и сервиса

```bash
# Клонируйте репозиторий (или скопируйте файлы)
cd core

# Соберите образ и запустите все контейнеры
docker-compose up --build
```

Сервис будет доступен:
- REST API: http://localhost:8080
- WebSocket: ws://localhost:8080/ws
- gRPC: localhost:9090
- MinIO Console: http://localhost:9001 (login: minioadmin / minioadmin)
- RabbitMQ Management: http://localhost:15672 (guest/guest)

### Переменные окружения

Основные настройки задаются через переменные окружения в `docker-compose.yml`. При необходимости можно создать файл `.env` и переопределить их.

| Переменная              | Описание                               | Значение по умолчанию         |
|-------------------------|----------------------------------------|-------------------------------|
| MONGODB_URI             | URI подключения к MongoDB              | mongodb://localhost:27017/tarot |
| POSTGRES_URL            | JDBC URL для PostgreSQL                | jdbc:postgresql://localhost:5432/tarot |
| POSTGRES_USER           | Пользователь PostgreSQL                | postgres                      |
| POSTGRES_PASSWORD       | Пароль PostgreSQL                      | postgres                      |
| REDIS_HOST              | Хост Redis                             | localhost                     |
| REDIS_PORT              | Порт Redis                             | 6379                          |
| RABBITMQ_HOST           | Хост RabbitMQ                          | localhost                     |
| RABBITMQ_PORT           | Порт RabbitMQ                          | 5672                          |
| RABBITMQ_USER           | Пользователь RabbitMQ                  | guest                         |
| RABBITMQ_PASSWORD       | Пароль RabbitMQ                        | guest                         |
| MINIO_URL               | URL MinIO API                          | http://localhost:9000         |
| MINIO_ACCESS_KEY        | Access Key MinIO                       | minioadmin                    |
| MINIO_SECRET_KEY        | Secret Key MinIO                       | minioadmin                    |
| MINIO_BUCKET            | Название bucket-а                      | tarot-images                  |
| MINIO_PUBLIC_URL        | Публичный URL для доступа к изображениям | (пусто)                     |
| RANDOM_ORG_API_KEY      | API ключ Random.org (опционально)      | (пусто)                       |
| GRPC_PORT               | Порт gRPC сервера                      | 9090                          |

## Проверка работы

### 1. Проверка здоровья

```bash
curl http://localhost:8080/actuator/health
```

Должен вернуть `{"status":"UP"}`.

### 2. Создание расклада (REST)

```bash
curl -X POST http://localhost:8080/api/v1/spread \
  -H "Content-Type: application/json" \
  -d '{"spreadType": "THREE_CARDS", "question": "Что ждёт меня завтра?"}'
```

Ответ:
```json
{
  "uuid": "550e8400-e29b-41d4-a716-446655440000",
  "status": "PENDING"
}
```

### 3. Получение результата через WebSocket

Подключитесь к `ws://localhost:8080/ws` используя WebSocket-клиент (например, [wscat](https://github.com/websockets/wscat)).

```bash
wscat -c ws://localhost:8080/ws
```

После подключения отправьте сообщение для подписки на UUID:

```json
{"destination": "/app/subscribe", "content": "550e8400-e29b-41d4-a716-446655440000"}
```

Когда AI обработает запрос, вы получите результат в топик `/queue/550e8400-e29b-41d4-a716-446655440000`.

### 4. Получение списка карт (со ссылками на изображения)

```bash
curl http://localhost:8080/api/v1/cards
```

### 5. Прокси-доступ к изображению карты

```bash
curl http://localhost:8080/api/v1/images/cards/1 --output 1.png
```

## Структура проекта

```
src/main/kotlin/com/tarot/core/
├── CoreApplication.kt
├── config/               # Конфигурации (Mongo, Redis, RabbitMQ, MinIO, gRPC)
├── controller/           # REST и WebSocket контроллеры
├── grpc/                 # gRPC сервис (для Telegram-бота)
├── service/              # Бизнес-логика
├── repository/           # Репозитории MongoDB и PostgreSQL
├── dto/                  # Data Transfer Objects
├── message/              # Модели для RabbitMQ
├── listener/             # Слушатели очередей
├── initializer/          # Инициализация данных
├── health/               # Индикаторы здоровья
└── util/                 # Утилиты (логирование)
```

## Тестирование

```bash
# Запуск тестов (локально, без Docker)
./gradlew test
```

## Дополнительно

- Для работы с Random.org необходимо получить API ключ на https://api.random.org/ и указать его в `RANDOM_ORG_API_KEY`.
- Стандартные изображения карт должны лежать в `src/main/resources/static/images/default/1.png ... 78.png` (если используется инициализатор). В противном случае можно загрузить их через MinIO вручную.
- При первом запуске MongoDB и PostgreSQL будут пустыми, но инициализатор заполнит справочник карт (78 записей) и создаст bucket в MinIO.

## Устранение неполадок

- Если контейнеры не стартуют, проверьте, не заняты ли порты (27017, 5432, 6379, 5672, 9000, 9001, 8080, 9090).
- Для просмотра логов: `docker-compose logs -f core-service`
- Для доступа к MinIO из браузера: http://localhost:9001 (логин/пароль: minioadmin/minioadmin). В bucket `tarot-images` должны появиться файлы `cards/1.png` и т.д.
```