package ru.mzk.krovotaro.core.service

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.amqp.rabbit.core.RabbitTemplate
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import ru.mzk.krovotaro.message.AiRequestMessage

@Service
class MessagePublisherService(
    private val rabbitTemplate: RabbitTemplate,
    private val objectMapper: ObjectMapper,
    @Qualifier("inputQueue") private val inputQueue: String
) {

    fun sendAiRequest(message: AiRequestMessage) {
        val json = objectMapper.writeValueAsString(message)
        rabbitTemplate.convertAndSend(inputQueue, json)
    }
}