package com.example.filmonerisistemi.repository

import com.example.filmonerisistemi.entity.FavoriteMovie
import com.example.filmonerisistemi.user.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.domain.Pageable
interface FavoriteMovieRepository : JpaRepository<FavoriteMovie, Long> {

    fun findByUserOrderByCreatedAtDesc(user: User): List<FavoriteMovie>
    fun findByUserAndMovieId(user: User, movieId: Long): FavoriteMovie?
    fun existsByUserAndMovieId(user: User, movieId: Long): Boolean
    fun deleteByUserAndMovieId(user: User, movieId: Long)
    // En çok favorilenen ilk N filmin ID'sini ve favori sayısını getirir
    @Query("SELECT f.movieId FROM FavoriteMovie f GROUP BY f.movieId ORDER BY COUNT(f.movieId) DESC")
    fun findTopFavoritedMovieIds(pageable: Pageable): List<Long>
}