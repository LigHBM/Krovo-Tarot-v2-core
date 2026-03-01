package ru.mzk.krovotaro.core.controller

import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessageHeaderAccessor
import org.springframework.stereotype.Controller

@Controller
class WebSocketController {

    @MessageMapping("/subscribe")
    fun subscribe(@Payload uuid: String, headerAccessor: SimpMessageHeaderAccessor) {
        // Сохраняем UUID в сессии WebSocket для последующей отправки
        headerAccessor.sessionAttributes?.put("uuid", uuid)
    }
}