package ru.mzk.krovotaro.core.repository.mongodb

import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import ru.mzk.krovotaro.core.repository.mongodb.entity.Card

@Repository
interface CardRepository : MongoRepository<Card, String> {
    fun findByCardId(cardId: Int): Card?
    fun findAllByOrderByCardIdAsc(): List<Card>
}