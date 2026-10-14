package com.example.filmonerisistemi.tmdb

import com.example.filmonerisistemi.dto.GenreDto
import com.example.filmonerisistemi.dto.MovieDetailDto
import com.example.filmonerisistemi.dto.TmdbMovieFullResponse
import com.example.filmonerisistemi.dto.TmdbSearchResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestTemplate
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlin.collections.mapNotNull


@Service
class TmdbService(
    @Value("\${tmdb.api.url}") val apiUrl: String,
    @Value("\${tmdb.api.key}") val tmdbApiKey: String,
    private val restTemplate: RestTemplate = RestTemplate()
) {
    fun searchMovieByName(movieName: String): TmdbSearchResponse? {

        val encodedMovieName = URLEncoder.encode(movieName, StandardCharsets.UTF_8.toString())
        val fullUrl = "${apiUrl}/search/movie?query=${encodedMovieName}&api_key=${tmdbApiKey}&language=tr-TR"
        val response = restTemplate.getForObject(fullUrl, TmdbSearchResponse::class.java)
        val filteredResults = response?.results?.filter { !it.overview.isNullOrEmpty() }
            ?.sortedByDescending { it.voteAverage ?: 0.0 }
        return response?.copy(results = filteredResults ?: emptyList())
    }


    fun getMovieById(movieId : Long): MovieDetailDto? {
        val fullUrl = "$apiUrl/movie/$movieId?api_key=$tmdbApiKey&language=tr-TR&append_to_response=credits"
        val response = restTemplate.getForObject(fullUrl, TmdbMovieFullResponse::class.java) ?: return null
        val directorName = response.credits?.crew?.firstOrNull() {it.job == "Director"}?.name

        val actorNames = response.credits?.cast?.take(5)?.mapNotNull { it.name }

        val genreNames = response.genres?.mapNotNull { it.name }

        return MovieDetailDto(
            id = response.id,
            title = response.title,
            overview = response.overview,
            runtime = response.runtime,
            director = directorName,
            genres = genreNames,
            actors = actorNames,
            releaseDate = response.releaseDate,
            posterPath = response.posterPath,
            voteAverage = response.voteAverage,


        )

    }
}

