package com.example.filmonerisistemi.event

import java.time.LocalDateTime

enum class InteractionType {
    FAVORITE,
    UNFAVORITE,
    RATE
}

data class UserInteractionEvent(
    val userId: Long,
    val username: String,
    val movieId: Long,
    val movieTitle: String,
    val genres: List<String> = emptyList(),
    val interactionType: InteractionType,
    val ratingValue: Int? = null,
    val timestamp: String = LocalDateTime.now().toString()
)