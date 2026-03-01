package ru.mzk.krovotaro.core.initializer

import ru.mzk.krovotaro.core.repository.mongodb.CardRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.core.io.ClassPathResource
import org.springframework.stereotype.Component
import ru.mzk.krovotaro.core.repository.mongodb.entity.Card
import ru.mzk.krovotaro.core.service.MinioService

@Component
class CardCatalogInitializer(
    private val cardRepository: CardRepository,
    private val minioService: MinioService
) : CommandLineRunner {

    private val log = LoggerFactory.getLogger(CardCatalogInitializer::class.java)

    override fun run(vararg args: String?) {
        if (cardRepository.count() == 0L) {
            log.info("Initializing card catalog in MongoDB...")
            initializeCards()
        } else {
            log.info("Card catalog already exists, skipping initialization.")
        }

        // Проверяем наличие изображений в MinIO и загружаем стандартные, если отсутствуют
        checkAndUploadDefaultImages()
    }

    private fun initializeCards() {
        val cards = listOf(
            Card(
                cardId = 1,
                name = "The Fool",
                description = "Начало, невинность, спонтанность",
                imagePath = "cards/1.png",
                meanings = mapOf("general" to "Начало нового пути")
            ),
            Card(
                cardId = 2,
                name = "The Magician",
                description = "Сила воли, мастерство, концентрация",
                imagePath = "cards/2.png",
                meanings = mapOf("general" to "Проявление потенциала")
            ),
            // ... остальные 76 карт (можно загрузить из JSON-файла или генерировать)
        )
        cardRepository.saveAll(cards)
        log.info("Inserted ${cards.size} cards into MongoDB")
    }

    private fun checkAndUploadDefaultImages() {
        val totalCards = 78
        for (cardId in 1..totalCards) {
            if (!minioService.imageExists(cardId)) {
                uploadDefaultImage(cardId)
            }
        }
    }

    private fun uploadDefaultImage(cardId: Int) {
        val resourcePath = "static/images/default/${cardId}.png" // предполагаем, что стандартные изображения лежат в resources/static/images/default/
        try {
            val resource = ClassPathResource(resourcePath)
            if (resource.exists()) {
                resource.inputStream.use { inputStream ->
                    minioService.uploadCardImage(cardId, inputStream, "image/png")
                }
                log.info("Uploaded default image for card {}", cardId)
            } else {
                log.warn("Default image not found for card {} at {}", cardId, resourcePath)
            }
        } catch (e: Exception) {
            log.error("Failed to upload default image for card {}", cardId, e)
        }
    }
}