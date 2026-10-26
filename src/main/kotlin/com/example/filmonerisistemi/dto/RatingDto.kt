package com.example.filmonerisistemi.dto

import java.time.LocalDateTime

data class RateMovieRequest(
    val rating: Int? = null, // 1 ile 10 arasında olmalı
    val comment: String? = null
)

data class ReviewResponseDto(
    val id: Long?,
    val username: String,
    val rating: Int,
    val comment: String?,
    val createdAt: LocalDateTime
)

data class MovieRatingSummaryDto(
    val averageRating: Double,
    val totalReviews: Long,
    val userRating: ReviewResponseDto? = null
)