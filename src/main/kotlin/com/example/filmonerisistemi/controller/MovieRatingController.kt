package com.example.filmonerisistemi.controller

import com.example.filmonerisistemi.dto.MovieRatingSummaryDto
import com.example.filmonerisistemi.dto.RateMovieRequest
import com.example.filmonerisistemi.dto.ReviewResponseDto
import com.example.filmonerisistemi.service.MovieRatingService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/movies/{movieId}/ratings")
class MovieRatingController(
    private val movieRatingService: MovieRatingService
) {

    private fun getAuthenticatedUsername(): String {
        return SecurityContextHolder.getContext().authentication?.name
            ?: throw IllegalStateException("Oturum açmış kullanıcı bulunamadı!")
    }

    /**
     * Kullanıcının filme 1-10 arası puan ve yorum vermesini/güncellemesini sağlar. (Korumalı Endpoint)
     */
    @PostMapping
    fun rateMovie(
        @PathVariable movieId: Long,
        @RequestBody request: RateMovieRequest
    ): ResponseEntity<ReviewResponseDto> {
        val username = getAuthenticatedUsername()
        val review = movieRatingService.rateMovie(username, movieId, request)
        return ResponseEntity.ok(review)
    }

    /**
     * Filme yapılan tüm yorumları ve puanları getirir. (Herkese Açık Endpoint)
     */
    @GetMapping
    fun getReviews(@PathVariable movieId: Long): ResponseEntity<List<ReviewResponseDto>> {
        val reviews = movieRatingService.getMovieReviews(movieId)
        return ResponseEntity.ok(reviews)
    }

    /**
     * Filmin uygulamamızdaki ortalama puanını ve oy sayısını getirir. (Herkese Açık Endpoint)
     */
    @GetMapping("/summary")
    fun getSummary(@PathVariable movieId: Long): ResponseEntity<MovieRatingSummaryDto> {
        val username = SecurityContextHolder.getContext().authentication?.name
        val summary = movieRatingService.getMovieRatingSummary(movieId, username)
        return ResponseEntity.ok(summary)
    }
}