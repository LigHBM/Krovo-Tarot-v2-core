package ru.mzk.krovotaro.core.health

import io.minio.MinioClient
import io.minio.errors.MinioException
import org.springframework.boot.actuate.health.Health
import org.springframework.boot.actuate.health.HealthIndicator
import org.springframework.stereotype.Component

@Component
class MinioHealthIndicator(
    private val minioClient: MinioClient,
    private val bucket: String
) : HealthIndicator {

    override fun health(): Health {
        return try {
            // Проверяем доступность, делая простой запрос (list buckets или head bucket)
            val buckets = minioClient.listBuckets()
            Health.up()
                .withDetail("buckets", buckets.size)
                .withDetail("bucket", bucket)
                .build()
        } catch (e: MinioException) {
            Health.down(e).withDetail("error", e.message).build()
        }
    }
}