package com.example.filmonerisistemi.repository

import com.example.filmonerisistemi.entity.MovieRating
import com.example.filmonerisistemi.user.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository

@Repository
interface MovieRatingRepository : JpaRepository<MovieRating, Long> {
    fun findByUserAndMovieId(user: User, movieId: Long): MovieRating?
    fun findByMovieIdOrderByCreatedAtDesc(movieId: Long): List<MovieRating>

    // Filmin uygulamamızdaki ortalama puanını hesaplar
    @Query("SELECT AVG(r.rating) FROM MovieRating r WHERE r.movieId = :movieId")
    fun getAverageRatingForMovie(@Param("movieId") movieId: Long): Double?

    // Filme yapılan toplam oy sayısını döner
    fun countByMovieId(movieId: Long): Long
}