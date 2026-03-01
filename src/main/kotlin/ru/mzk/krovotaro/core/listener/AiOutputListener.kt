package ru.mzk.krovotaro.core.listener

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.rabbit.annotation.RabbitListener
import org.springframework.stereotype.Component
import ru.mzk.krovotaro.message.AiResponseMessage
import ru.mzk.krovotaro.repository.postgres.SpreadHistoryRepository
import ru.mzk.krovotaro.service.WebSocketService
import java.time.Instant

@Component
class AiOutputListener(
    private val objectMapper: ObjectMapper,
    private val historyRepository: SpreadHistoryRepository,
    private val webSocketService: WebSocketService
) {

    @RabbitListener(queues = ["\${rabbitmq.queues.output}"])
    fun handleOutput(message: String) {
        val response = objectMapper.readValue(message, AiResponseMessage::class.java)

        // Обновляем историю
        val history = historyRepository.findByUuid(response.uuid)
        if (history != null) {
            history.fullPrediction = response.result
            response.summary.also { history.summary = it }
            history.status = "COMPLETED"
            history.completedAt = Instant.now()
            historyRepository.save(history)
        }

        // Отправляем результат через WebSocket
        webSocketService.sendToUser(response.uuid, response)
    }
}