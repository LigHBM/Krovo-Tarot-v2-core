package ru.mzk.krovotaro.core.controller

import io.minio.GetObjectArgs
import io.minio.MinioClient
import org.springframework.core.io.InputStreamResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.mzk.krovotaro.core.service.MinioService

@RestController
@RequestMapping("/api/v1/images")
class ImageController(
    private val minioService: MinioService,
    private val minioClient: MinioClient,
    private val bucket: String
) {

    @GetMapping("/cards/{cardId}", produces = [MediaType.IMAGE_PNG_VALUE])
    suspend fun getCardImage(@PathVariable cardId: Int): ResponseEntity<InputStreamResource> {
        val objectName = "cards/${cardId}.png"
        try {
            val obj = minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucket)
                    .`object`(objectName)
                    .build()
            )
            val resource = InputStreamResource(obj)
            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"$cardId.png\"")
                .contentType(MediaType.IMAGE_PNG)
                .body(resource)
        } catch (e: Exception) {
            return ResponseEntity.notFound().build()
        }
    }

    @GetMapping("/cards/{cardId}/url")
    fun getCardImageUrl(@PathVariable cardId: Int): Map<String, String> {
        val url = minioService.getCardImageUrl(cardId)
        return mapOf("url" to url)
    }
}