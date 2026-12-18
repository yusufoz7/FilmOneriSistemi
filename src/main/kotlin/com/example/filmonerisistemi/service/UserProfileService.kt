package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.MovieDto
import com.example.filmonerisistemi.dto.ReviewResponseDto
import com.example.filmonerisistemi.dto.UserProfileDto
import com.example.filmonerisistemi.repository.FavoriteMovieRepository
import com.example.filmonerisistemi.repository.MovieRatingRepository
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.tmdb.TmdbService
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service

@Service
class UserProfileService(
    private val userRepository: UserRepository,
    private val favoriteMovieRepository: FavoriteMovieRepository,
    private val movieRatingRepository: MovieRatingRepository,
    private val tmdbService: TmdbService
) {

    fun getUserProfile(username: String): UserProfileDto {
        val user = userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        // 1. İstatistik Verileri
        val favorites = favoriteMovieRepository.findByUserOrderByCreatedAtDesc(user)
        val ratings = movieRatingRepository.findByMovieIdOrderByCreatedAtDesc(0) // Kullanıcı bazlı sorgu için repository geliştirmesi

        // İlgili kullanıcının tüm puanlama kayıtlarını almak için repository fonksiyonu çağırıyoruz
        val userRatings = movieRatingRepository.findAll().filter { it.user.id == user.id }

        val totalFavorites = favorites.size.toLong()
        val totalRatings = userRatings.size.toLong()

        val avgRatingGiven = if (userRatings.isNotEmpty()) {
            val sum = userRatings.sumOf { it.rating }
            String.format(java.util.Locale.US, "%.1f", sum.toDouble() / userRatings.size).toDouble()
        } else 0.0

        // 2. Son Eklenen 5 Favori Film
        val recentFavorites = favorites.take(5).mapNotNull { fav ->
            tmdbService.getMovieById(fav.movieId)?.let { detail ->
                MovieDto(
                    id = detail.id,
                    title = detail.title,
                    overview = detail.overview,
                    releaseDate = detail.releaseDate,
                    posterPath = detail.posterPath,
                    voteAverage = detail.voteAverage
                )
            }
        }

        // 3. Son Yapılan 5 Yorum/Puan
        val recentReviews = userRatings.sortedByDescending { it.createdAt }.take(5).map { rating ->
            ReviewResponseDto(
                id = rating.id,
                username = user.username,
                rating = rating.rating,
                comment = rating.comment,
                createdAt = rating.createdAt
            )
        }

        return UserProfileDto(
            username = user.username,
            email = user.email,
            totalFavorites = totalFavorites,
            totalRatings = totalRatings,
            averageRatingGiven = avgRatingGiven,
            recentFavorites = recentFavorites,
            recentReviews = recentReviews
        )
    }
}