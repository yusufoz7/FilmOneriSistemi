package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.*
import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.http.client.SimpleClientHttpRequestFactory
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClient
import java.time.Duration

@Service
class GeminiService(
    @Value("\${gemini.api.key}") private val apiKey: String,
    @Value("\${gemini.api.url}") private val apiUrl: String,
    private val objectMapper: ObjectMapper
) {
    private val requestFactory = SimpleClientHttpRequestFactory().apply {
        setConnectTimeout(Duration.ofSeconds(10))
        setReadTimeout(Duration.ofSeconds(15))
    }

    private val restClient = RestClient.builder()
        .requestFactory(requestFactory)
        .build()

    fun generateMovieRecommendations(prompt: String): List<AiRecommendationItem> {
        val systemPromptText = """
            Sen yalnızca film önerisi yapan ve önerdiğin filmlerin gerekçelerini açıklayan uzman bir Film Öneri Asistanısın.
            Sana verilen kullanıcının favori filmleri ve verdiği puanları analiz ederek, aday film listesinden en uygun 3 filmi seç.
            Kullanıcı yorumlarını kesinlikle dikkate alma; yalnızca favoriler ve puanlar üzerinden çıkarım yap.
            Yanıtını yalnızca aşağıdaki JSON dizisi formatında ver, başka hiçbir metin ekleme:
            [
              {
                "movieId": 12345,
                "title": "Film Adı",
                "reason": "Bu filmi size öneriyoruz çünkü..."
              }
            ]
        """.trimIndent()

        val requestBody = GeminiRequest(
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(systemPromptText))),
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(prompt)))),
            generationConfig = GeminiGenerationConfig(responseMimeType = "application/json")
        )

        return try {
            val response = restClient.post()
                .uri("$apiUrl?key=$apiKey")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(GeminiResponse::class.java)

            val rawJson = response?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: return emptyList()

            objectMapper.readValue(rawJson, object : TypeReference<List<AiRecommendationItem>>() {})
        } catch (ex: Exception) {
            println("[GeminiService Uyarı] API yanıt vermedi: ${ex.message}")
            emptyList()
        }
    }
}