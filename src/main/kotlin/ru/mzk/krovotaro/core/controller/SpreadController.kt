package ru.mzk.krovotaro.core.controller

import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import ru.mzk.krovotaro.core.dto.SpreadRequest
import ru.mzk.krovotaro.core.dto.SpreadResponse
import ru.mzk.krovotaro.core.service.SpreadService
import java.security.Principal

@RestController
@RequestMapping("/api/v1/spread")
class SpreadController(
    private val spreadService: SpreadService
) {

    @PostMapping
    fun createSpread(
        @Valid @RequestBody request: SpreadRequest,
        principal: Principal? // если есть аутентификация
    ): ResponseEntity<SpreadResponse> {
        val userId = principal?.name?.toLongOrNull() // заглушка
        val response = spreadService.requestSpread(request, userId)
        return ResponseEntity.accepted().body(response)
    }
}