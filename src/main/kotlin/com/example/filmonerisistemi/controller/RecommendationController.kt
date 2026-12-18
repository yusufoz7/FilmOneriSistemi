package com.example.filmonerisistemi.controller

import com.example.filmonerisistemi.dto.RecommendedMovieDto
import com.example.filmonerisistemi.service.RecommendationService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/recommendations")
class RecommendationController(
    private val recommendationService: RecommendationService
) {

    @GetMapping
    fun getRecommendations(
        authentication: Authentication,
        @RequestParam(required = false) page: Int?,
        @RequestParam(required = false) excludeIds: List<Long>?
    ): ResponseEntity<List<RecommendedMovieDto>> {
        val safePage = page?.coerceIn(1, 50)
        val recommendations = recommendationService.getPersonalizedRecommendations(
            username = authentication.name,
            page = safePage,
            excludeMovieIds = excludeIds?.toSet() ?: emptySet()
        )
        return ResponseEntity.ok(recommendations)
    }
}