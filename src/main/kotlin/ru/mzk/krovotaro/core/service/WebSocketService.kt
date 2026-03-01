package ru.mzk.krovotaro.core.service

import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Service
import ru.mzk.krovotaro.message.AiResponseMessage

@Service
class WebSocketService(
    private val messagingTemplate: SimpMessagingTemplate,
    @Qualifier("stringRedisTemplate") private val redisTemplate: StringRedisTemplate
) {

    fun sendToUser(uuid: String, response: AiResponseMessage) {
        // В реальности нужно хранить соответствие uuid -> сессия в Redis
        // Здесь упрощённо отправляем в общий топик, но лучше использовать /queue/uuid
        messagingTemplate.convertAndSend("/queue/$uuid", response)
    }

    fun sendErrorToUser(uuid: String, errorMessage: String) {
        messagingTemplate.convertAndSend("/queue/$uuid", mapOf("error" to errorMessage))
    }
}