package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.MovieDetailDto
import com.example.filmonerisistemi.dto.MovieDto
import com.example.filmonerisistemi.entity.FavoriteMovie
import com.example.filmonerisistemi.repository.FavoriteMovieRepository
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.tmdb.TmdbService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class FavoriteMovieService(
    private val favoriteMovieRepository: FavoriteMovieRepository,
    private val userRepository: UserRepository,
    private val movieService: TmdbService // TMDB'den film başlığı/posterini çekebilmek için
) {

    @Transactional
    fun toggleFavorite(username: String, movieId: Long): String {
        val user = userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        val existingFavorite = favoriteMovieRepository.findByUserAndMovieId(user, movieId)

        return if (existingFavorite != null) {
            favoriteMovieRepository.delete(existingFavorite)
            "Film favorilerden çıkarıldı."
        } else {
            // TMDB'den film detayını alıp başlığını ve posterini kaydediyoruz
            val movieDetails = movieService.getMovieById(movieId)
                ?: throw IllegalArgumentException("TMDB üzerinde film bulunamadı!")

            val favorite = FavoriteMovie(
                user = user,
                movieId = movieId,
                title = movieDetails.title ?: "Bilinmeyen Film",
                posterPath = movieDetails.posterPath
            )
            favoriteMovieRepository.save(favorite)
            "Film favorilere eklendi."
        }
    }

    fun getUserFavorites(username: String): List<MovieDto> {
        val user = userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        return favoriteMovieRepository.findByUserOrderByCreatedAtDesc(user).map { fav ->
            MovieDto(
                id = fav.movieId,
                title = fav.title,
                overview = null,
                releaseDate = null,
                posterPath = fav.posterPath,
                voteAverage = null
            )
        }
    }

    fun isFavorite(username: String, movieId: Long): Boolean {
        val user = userRepository.findByUsername(username) ?: return false
        return favoriteMovieRepository.existsByUserAndMovieId(user, movieId)
    }
}