package ru.mzk.krovotaro.core.repository.mongodb.entity

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("cards")
data class Card(
    @Id
    val id: String? = null,          // фактически числовой ID, но можно хранить как строку
    val cardId: Int,                  // стабильный числовой ID карты (1-78)
    val name: String,
    val description: String,
    val imagePath: String,            // путь в MinIO (или полный URL)
    val meanings: Map<String, String> // трактовки в зависимости от контекста
)
