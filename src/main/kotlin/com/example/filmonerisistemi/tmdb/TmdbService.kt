package com.example.filmonerisistemi.tmdb

import com.example.filmonerisistemi.dto.MovieDetailDto
import com.example.filmonerisistemi.dto.TmdbMovieFullResponse
import com.example.filmonerisistemi.dto.TmdbSearchResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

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

    fun getRawMovieDetail(movieId: Long): TmdbMovieFullResponse? {
        val fullUrl = "$apiUrl/movie/$movieId?api_key=$tmdbApiKey&language=tr-TR&append_to_response=credits"
        return try {
            restTemplate.getForObject(fullUrl, TmdbMovieFullResponse::class.java)
        } catch (ex: Exception) {
            null
        }
    }

    fun getMovieById(movieId: Long): MovieDetailDto? {
        val response = getRawMovieDetail(movieId) ?: return null
        val directorName = response.credits?.crew?.firstOrNull { it.job == "Director" }?.name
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
            voteAverage = response.voteAverage
        )
    }

    fun getPopularMovies(page: Int = 1): TmdbSearchResponse? {
        val fullUrl = "$apiUrl/trending/movie/day?api_key=$tmdbApiKey&language=tr-TR&page=$page"
        return try {
            restTemplate.getForObject(fullUrl, TmdbSearchResponse::class.java)
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * Kullanıcının sevdiği tür ID'lerine göre TMDB'den yüksek puanlı aday filmler keşfeder.
     * with_genres içinde "|" (OR) kullanarak ilgili türlerin herhangi birinden kaliteli adaylar toplar.
     */
    fun discoverMoviesByGenres(genreIds: List<Long>, page: Int = 1): TmdbSearchResponse? {
        if (genreIds.isEmpty()) return getPopularMovies(page)

        val genresParam = genreIds.joinToString("|")
        val fullUrl = "$apiUrl/discover/movie?api_key=$tmdbApiKey&language=tr-TR" +
                "&with_genres=$genresParam" +
                "&sort_by=vote_average.desc" +
                "&vote_count.gte=300" +
                "&page=$page"

        return try {
            restTemplate.getForObject(fullUrl, TmdbSearchResponse::class.java)
        } catch (ex: Exception) {
            null
        }
    }
}