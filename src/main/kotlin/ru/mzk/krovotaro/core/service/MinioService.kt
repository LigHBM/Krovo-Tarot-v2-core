package ru.mzk.krovotaro.core.service

import io.minio.*
import io.minio.errors.MinioException
import io.minio.http.Method
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.io.InputStream
import java.util.concurrent.TimeUnit

@Service
class MinioService(
    private val minioClient: MinioClient,
    private val bucket: String
) {
    private val log = LoggerFactory.getLogger(MinioService::class.java)

    @Value("\${minio.public-url:}")
    private lateinit var publicUrl: String  // если MinIO проксируется через обратный прокси с публичным доступом

    init {
        // При старте проверяем существование bucket, создаём если нет
        try {
            val found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build())
                log.info("Bucket '{}' created", bucket)
            } else {
                log.info("Bucket '{}' already exists", bucket)
            }
        } catch (e: Exception) {
            log.error("Error checking/creating bucket", e)
        }
    }

    /**
     * Загружает изображение карты в MinIO.
     * @param cardId идентификатор карты (1-78)
     * @param inputStream поток изображения
     * @param contentType MIME-тип (например, "image/png")
     */
    fun uploadCardImage(cardId: Int, inputStream: InputStream, contentType: String) {
        val objectName = objectNameForCard(cardId)
        try {
            val args = PutObjectArgs.builder()
                .bucket(bucket)
                .`object`(objectName)
                .stream(inputStream, -1, 10485760) // 10 MB limit
                .contentType(contentType)
                .build()
            minioClient.putObject(args)
            log.info("Uploaded image for card {}", cardId)
        } catch (e: MinioException) {
            log.error("MinIO error uploading card {}: {}", cardId, e.message)
            throw e
        }
    }

    /**
     * Возвращает URL для доступа к изображению карты.
     * Если настроен public-url, возвращает публичный URL (например, через обратный прокси).
     * Иначе генерирует presigned URL со сроком действия 7 дней.
     */
    fun getCardImageUrl(cardId: Int): String {
        val objectName = objectNameForCard(cardId)
        return if (publicUrl.isNotBlank()) {
            // Публичный URL (предполагается, что бакет открыт на чтение или проксируется)
            "$publicUrl/$bucket/$objectName"
        } else {
            // Генерируем presigned URL (время жизни 7 дней)
            try {
                minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                        .method(Method.GET)
                        .bucket(bucket)
                        .`object`(objectName)
                        .expiry(7, TimeUnit.DAYS)
                        .build()
                )
            } catch (e: Exception) {
                log.error("Failed to generate presigned URL for card {}", cardId, e)
                throw e
            }
        }
    }

    /**
     * Проверяет, существует ли изображение для карты.
     */
    fun imageExists(cardId: Int): Boolean {
        val objectName = objectNameForCard(cardId)
        return try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(bucket)
                    .`object`(objectName)
                    .build()
            )
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun objectNameForCard(cardId: Int): String = "cards/${cardId}.png"
}