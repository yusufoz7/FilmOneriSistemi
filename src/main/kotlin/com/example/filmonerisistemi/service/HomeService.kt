package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.HomeResponseDto
import com.example.filmonerisistemi.dto.MovieDto
import com.example.filmonerisistemi.repository.FavoriteMovieRepository
import com.example.filmonerisistemi.repository.MovieRatingRepository
import com.example.filmonerisistemi.tmdb.TmdbService
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class HomeService(
    private val favoriteMovieRepository: FavoriteMovieRepository,
    private val movieRatingRepository: MovieRatingRepository,
    private val tmdbService: TmdbService
) {

    fun getHomeFeed(): HomeResponseDto {
        // 1. TMDB'den Günün En Popüler / Trend Filmlerini Dinamik Olarak Çek
        val popularResponse = tmdbService.getPopularMovies()
        val trending = popularResponse?.results?.map { tmdbResult ->
            MovieDto(
                id = tmdbResult.id,
                title = tmdbResult.title,
                overview = tmdbResult.overview,
                releaseDate = tmdbResult.releaseDate,
                posterPath = tmdbResult.posterPath,
                voteAverage = tmdbResult.voteAverage
            )
        } ?: emptyList()

        // 2. Veritabanından En Çok Favorilenen 10 Film ID'sini Al
        val topFavIds = favoriteMovieRepository.findTopFavoritedMovieIds(PageRequest.of(0, 10))
        val mostFavoritedMovies = topFavIds.mapNotNull { id ->
            tmdbService.getMovieById(id)?.let { detail ->
                MovieDto(
                    id = detail.id,
                    title = detail.title,
                    overview = detail.overview,
                    releaseDate = detail.releaseDate,
                    posterPath = detail.posterPath,
                    voteAverage = detail.voteAverage
                )
            }
        }.ifEmpty { trending.take(5) } // Veritabanı boşsa anlık trend verilerle tamamlar

        // 3. Veritabanından En Yüksek Puanlı 10 Film ID'sini Al
        val topRatedIds = movieRatingRepository.findTopRatedMovieIds(PageRequest.of(0, 10))
        val topRatedMovies = topRatedIds.mapNotNull { id ->
            tmdbService.getMovieById(id)?.let { detail ->
                MovieDto(
                    id = detail.id,
                    title = detail.title,
                    overview = detail.overview,
                    releaseDate = detail.releaseDate,
                    posterPath = detail.posterPath,
                    voteAverage = detail.voteAverage
                )
            }
        }.ifEmpty { trending.take(5) } // Veritabanı boşsa anlık trend verilerle tamamlar

        return HomeResponseDto(
            trendingMovies = trending,
            mostFavorited = mostFavoritedMovies,
            topRatedByUsers = topRatedMovies
        )
    }
}