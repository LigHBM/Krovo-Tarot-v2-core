package ru.mzk.krovotaro.core.listener

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import ru.mzk.krovotaro.message.AiErrorMessage
import ru.mzk.krovotaro.repository.postgres.SpreadHistoryRepository
import ru.mzk.krovotaro.service.WebSocketService
import java.time.Instant

@Component
class AiErrorListener(
    private val objectMapper: ObjectMapper,
    private val historyRepository: SpreadHistoryRepository,
    private val webSocketService: WebSocketService
) {

    @RabbitListener(queues = ["\${rabbitmq.queues.error}"])
    fun handleError(message: String) {
        val errorMsg = objectMapper.readValue(message, AiErrorMessage::class.java)

        // Обновляем статус истории
        val history = historyRepository.findByUuid(errorMsg.uuid)
        if (history != null) {
            history.status = "FAILED"
            history.completedAt = Instant.now()
            historyRepository.save(history)
        }

        // Отправляем ошибку пользователю
        webSocketService.sendErrorToUser(errorMsg.uuid, "Предсказание временно недоступно")
    }
}