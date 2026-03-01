package ru.mzk.krovotaro.core.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.mzk.krovotaro.dto.CardDto
import ru.mzk.krovotaro.dto.SpreadRequest
import ru.mzk.krovotaro.dto.SpreadResponse
import ru.mzk.krovotaro.message.AiRequestMessage
import ru.mzk.krovotaro.repository.postgres.SpreadHistoryRepository
import ru.mzk.krovotaro.repository.postgres.entity.SpreadHistory
import ru.mzk.krovotaro.repository.postgres.entity.User
import java.util.*

@Service
class SpreadService(
    private val cardRandomizer: CardRandomizerService,
    private val historyRepository: SpreadHistoryRepository,
    private val messagePublisher: MessagePublisherService
) {

    @Transactional
    fun requestSpread(request: SpreadRequest, userId: Long?): SpreadResponse {
        val uuid = UUID.randomUUID().toString()
        val cards = cardRandomizer.pickCards(request.spreadType)

        // Сохраняем историю в статусе PENDING
        val history = SpreadHistory(
            user = userId?.let { User(id = it) },
            spreadType = request.spreadType,
            question = request.question,
            cards = serializeCards(cards),
            status = "PENDING",
            uuid = uuid
        )
        historyRepository.save(history)

        // Отправляем задание в AI
        val aiRequest = AiRequestMessage(
            uuid = uuid,
            spreadType = request.spreadType,
            question = request.question,
            cards = cards
        )
        messagePublisher.sendAiRequest(aiRequest)

        return SpreadResponse(uuid, "PENDING")
    }

    private fun serializeCards(cards: List<CardDto>): String {
        // Используем Jackson или простую конкатенацию
        return cards.joinToString(",") { "${it.cardId}:${it.reversed}" }
    }
}