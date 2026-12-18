package com.example.filmonerisistemi.dto

// Kullanıcıya döneceğimiz nihai öneri modeli
data class RecommendedMovieDto(
    val movieId: Long,
    val title: String,
    val posterPath: String?,
    val reason: String // Explainable AI: Neden önerildiğinin açıklaması
)

// Gemini REST API Request Modelleri
data class GeminiRequest(
    val systemInstruction: GeminiContent? = null,
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiGenerationConfig(
    val responseMimeType: String = "application/json",
    val temperature: Double = 0.7
)

// Gemini REST API Response Modelleri
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

data class GeminiCandidate(
    val content: GeminiContent?
)

// Gemini'nin JSON içinde döneceği ham öneri yapısı
data class AiRecommendationItem(
    val movieId: Long,
    val title: String,
    val reason: String
)