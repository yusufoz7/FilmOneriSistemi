package com.example.filmonerisistemi.tmdb

import com.example.filmonerisistemi.dto.MovieDetailDto
import com.example.filmonerisistemi.dto.TmdbSearchResponse
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/movies")
class TmdbController(
    private val tmdbService: TmdbService
) {

    @GetMapping("/search")
    fun searchMovie(@RequestParam name: String): ResponseEntity<TmdbSearchResponse> {
        val result = tmdbService.searchMovieByName(name)
        return ResponseEntity.ok(result)
    }
    @GetMapping("/{id}")
    fun getMovieByID(@PathVariable id: Long): ResponseEntity<MovieDetailDto>{
        val movieDetail = tmdbService.getMovieById(id)
        return ResponseEntity.ok(movieDetail)
    }
}

