package com.example.filmonerisistemi.dto

import java.time.LocalDateTime

data class UserProfileDto(
    val username: String,
    val email: String,
    val totalFavorites: Long,
    val totalRatings: Long,
    val averageRatingGiven: Double,
    val recentFavorites: List<MovieDto>,
    val recentReviews: List<ReviewResponseDto>
)