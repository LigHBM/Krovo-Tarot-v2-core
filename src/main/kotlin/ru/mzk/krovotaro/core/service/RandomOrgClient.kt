package ru.mzk.krovotaro.core.service

import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.io.IOException

@Component
class RandomOrgClient (
    @Value("\${random.org.api-key}") private val apiKey: String,
    @Value("\${random.org.url}") private val url: String
) {
    private val client = OkHttpClient()
    private val jsonMediaType = "application/json".toMediaTypeOrNull()!!

    /**
     * Запрашивает список случайных целых чисел от Random.org
     */
    fun generateIntegers(n: Int, min: Int, max: Int): List<Int>? {
        if (apiKey.isBlank()) return null

        val requestBody = """
            {
                "jsonrpc": "2.0",
                "method": "generateIntegers",
                "params": {
                    "apiKey": "$apiKey",
                    "n": $n,
                    "min": $min,
                    "max": $max,
                    "replacement": false,
                    "base": 10
                },
                "id": 1
            }
        """.trimIndent()

        val request = Request.Builder()
            .url(url)
            .post(requestBody.toRequestBody(jsonMediaType))
            .build()

        return try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                // Парсинг ответа (упрощённо)
                val json = response.body?.string()
                // TODO: распарсить JSON и извлечь random.data
                // Для примера возвращаем заглушку
                (1..n).map { (min..max).random() } // временно
            } else {
                null
            }
        } catch (e: IOException) {
            null
        }
    }
}