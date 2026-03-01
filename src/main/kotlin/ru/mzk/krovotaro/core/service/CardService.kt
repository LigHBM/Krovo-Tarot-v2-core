package ru.mzk.krovotaro.core.service

import ru.mzk.krovotaro.core.repository.mongodb.CardRepository
import org.springframework.stereotype.Service

@Service
class CardService(
    private val cardRepository: CardRepository,
    private val minioService: MinioService
) {
    fun getAllCards(): List<CardDto> {
        return cardRepository.findAllByOrderByCardIdAsc().map { card ->
            CardDto(
                cardId = card.cardId,
                name = card.name,
                description = card.description,
                imageUrl = minioService.getCardImageUrl(card.cardId)
            )
        }
    }

    fun getCard(cardId: Int): CardDto? {
        return cardRepository.findByCardId(cardId)?.let { card ->
            CardDto(
                cardId = card.cardId,
                name = card.name,
                description = card.description,
                imageUrl = minioService.getCardImageUrl(card.cardId)
            )
        }
    }

    data class CardDto(
        val cardId: Int,
        val name: String,
        val description: String,
        val imageUrl: String
    )
}