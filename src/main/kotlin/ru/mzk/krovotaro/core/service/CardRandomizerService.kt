package ru.mzk.krovotaro.core.service

import ru.mzk.krovotaro.core.repository.mongodb.CardRepository
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import ru.mzk.krovotaro.dto.CardDto
import java.security.SecureRandom

@Service
class CardRandomizerService(
    private val cardRepository: CardRepository,
    private val randomOrgClient: RandomOrgClient
) {
    private val secureRandom = SecureRandom()

    @Value("\${random.fallback}")
    private lateinit var fallbackMode: String

    /**
     * Генерирует список случайных карт для заданного типа расклада.
     * @param spreadType тип расклада (определяет количество карт)
     * @return список CardDto
     */
    fun pickCards(spreadType: String): List<CardDto> {
        val numberOfCards = when (spreadType) {
            "CELTIC_CROSS" -> 10
            "THREE_CARDS" -> 3
            "ONE_CARD" -> 1
            else -> 3 // по умолчанию
        }

        val allCards = cardRepository.findAllByOrderByCardIdAsc()
        if (allCards.size != 78) {
            throw IllegalStateException("Card catalog incomplete")
        }

        // Перемешивание Фишера-Йетса с использованием источника случайности
        val shuffled = allCards.toMutableList()
        val randomIndices = generateRandomIndices(numberOfCards, shuffled.size)

        val selectedCards = randomIndices.map { index ->
            val card = shuffled[index]
            val reversed = secureRandom.nextBoolean() // простой способ для переворота
            CardDto(
                cardId = card.cardId,
                name = card.name,
                reversed = reversed
            )
        }
        return selectedCards
    }

    private fun generateRandomIndices(k: Int, n: Int): List<Int> {
        // Пытаемся использовать Random.org для получения истинной случайности
        val randomNumbers = randomOrgClient.generateIntegers(k, 0, n - 1)
        if (randomNumbers != null && randomNumbers.size == k) {
            return randomNumbers
        }

        // Fallback: SecureRandom
        val indices = (0 until n).toMutableList()
        for (i in 0 until k) {
            val j = i + secureRandom.nextInt(n - i)
            val temp = indices[i]
            indices[i] = indices[j]
            indices[j] = temp
        }
        return indices.take(k)
    }
}