package com.example.filmonerisistemi.service

import com.example.filmonerisistemi.dto.MovieRatingSummaryDto
import com.example.filmonerisistemi.dto.RateMovieRequest
import com.example.filmonerisistemi.dto.ReviewResponseDto
import com.example.filmonerisistemi.entity.MovieRating
import com.example.filmonerisistemi.event.InteractionType
import com.example.filmonerisistemi.event.UserInteractionEvent
import com.example.filmonerisistemi.kafka.UserInteractionProducer
import com.example.filmonerisistemi.repository.MovieRatingRepository
import com.example.filmonerisistemi.repository.UserRepository
import com.example.filmonerisistemi.tmdb.TmdbService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class MovieRatingService(
    private val movieRatingRepository: MovieRatingRepository,
    private val userRepository: UserRepository,
    private val userInteractionProducer: UserInteractionProducer,
    private val tmdbService: TmdbService
) {

    @Transactional
    fun rateMovie(username: String, movieId: Long, request: RateMovieRequest): ReviewResponseDto {
        // Hem puan hem yorum ikisi birden boşsa hata ver
        if (request.rating == null && request.comment.isNullOrBlank()) {
            throw IllegalArgumentException("Puan veya yorumdan en az biri girilmelidir!")
        }

        // Eğer puan girildiyse 1-10 arasında olduğunu kontrol et
        if (request.rating != null && request.rating !in 1..10) {
            throw IllegalArgumentException("Puan 1 ile 10 arasında olmalıdır!")
        }

        val user = userRepository.findByUsername(username)
            ?: throw IllegalArgumentException("Kullanıcı bulunamadı!")

        val existingRating = movieRatingRepository.findByUserAndMovieId(user, movieId)

        val savedRating = if (existingRating != null) {
            // Zaten kayıt varsa: Puan geldiyse puanı, yorum geldiyse yorumu güncelle (eski değeri koru)
            val updated = existingRating.copy(
                rating = request.rating ?: existingRating.rating,
                comment = request.comment ?: existingRating.comment,
                updatedAt = LocalDateTime.now()
            )
            movieRatingRepository.save(updated)
        } else {
            // Yeni kayıt oluşturuluyorsa (puan verilmediyse varsayılan null kalır)
            val newRating = MovieRating(
                user = user,
                movieId = movieId,
                rating = request.rating ?: 0, // Veya entity tarafında rating alanını Nullable yapabiliriz
                comment = request.comment
            )
            movieRatingRepository.save(newRating)
        }

        val movieDetail = tmdbService.getMovieById(movieId)

        userInteractionProducer.sendInteractionEvent(
            UserInteractionEvent(
                userId = user.id ?: throw IllegalStateException("Kullanıcı ID'si bulunamadı!"),
                username = user.username,
                movieId = movieId,
                movieTitle = movieDetail?.title ?: "Bilinmeyen Film",
                genres = movieDetail?.genres ?: emptyList(),
                interactionType = InteractionType.RATE,
                ratingValue = request.rating
            )
        )


        return ReviewResponseDto(
            id = savedRating.id,
            username = user.username,
            rating = savedRating.rating,
            comment = savedRating.comment,
            createdAt = savedRating.createdAt
        )
    }

    fun getMovieReviews(movieId: Long): List<ReviewResponseDto> {
        return movieRatingRepository.findByMovieIdOrderByCreatedAtDesc(movieId).map { rating ->
            ReviewResponseDto(
                id = rating.id,
                username = rating.user.username,
                rating = rating.rating,
                comment = rating.comment,
                createdAt = rating.createdAt
            )
        }
    }

    fun getMovieRatingSummary(movieId: Long, username: String?): MovieRatingSummaryDto {
        val avgRating = movieRatingRepository.getAverageRatingForMovie(movieId) ?: 0.0
        val totalReviews = movieRatingRepository.countByMovieId(movieId)

        // isNullOrBlank() kullanarak null veya boş string durumlarını tek seferde güvenle kontrol ediyoruz
        val userRatingDto = if (!username.isNullOrBlank()) {
            userRepository.findByUsername(username)?.let { user ->
                movieRatingRepository.findByUserAndMovieId(user, movieId)?.let { rating ->
                    ReviewResponseDto(
                        id = rating.id,
                        username = user.username,
                        rating = rating.rating,
                        comment = rating.comment,
                        createdAt = rating.createdAt
                    )
                }
            }
        } else null

        // Double formatını güvenli biçimde 1 basamaklı ondalığa yuvarlama
        val formattedAvg = String.format(java.util.Locale.US, "%.1f", avgRating).toDouble()

        return MovieRatingSummaryDto(
            averageRating = formattedAvg,
            totalReviews = totalReviews,
            userRating = userRatingDto
        )
    }
}