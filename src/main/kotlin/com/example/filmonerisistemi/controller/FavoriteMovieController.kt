package com.example.filmonerisistemi.controller

import com.example.filmonerisistemi.dto.MovieDto
import com.example.filmonerisistemi.service.FavoriteMovieService
import org.springframework.http.ResponseEntity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/favorites")
class FavoriteMovieController(
    private val favoriteMovieService: FavoriteMovieService
) {

    // Oturum açmış kullanıcının adını güvenli bir şekilde alan yardımcı fonksiyon
    private fun getAuthenticatedUsername(): String {
        return SecurityContextHolder.getContext().authentication?.name
            ?: throw IllegalStateException("Oturum açmış kullanıcı bulunamadı!")
    }

    @PostMapping("/{movieId}")
    fun toggleFavorite(@PathVariable movieId: Long): ResponseEntity<Map<String, String>> {
        val username = getAuthenticatedUsername()
        val message = favoriteMovieService.toggleFavorite(username, movieId)
        return ResponseEntity.ok(mapOf("message" to message))
    }

    @GetMapping
    fun getMyFavorites(): ResponseEntity<List<MovieDto>> {
        val username = getAuthenticatedUsername()
        val favorites = favoriteMovieService.getUserFavorites(username)
        return ResponseEntity.ok(favorites)
    }

    @GetMapping("/check/{movieId}")
    fun isFavorite(@PathVariable movieId: Long): ResponseEntity<Map<String, Boolean>> {
        val username = getAuthenticatedUsername()
        val status = favoriteMovieService.isFavorite(username, movieId)
        return ResponseEntity.ok(mapOf("isFavorite" to status))
    }
}