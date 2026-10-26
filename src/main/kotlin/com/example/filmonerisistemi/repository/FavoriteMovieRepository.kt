package com.example.filmonerisistemi.repository

import com.example.filmonerisistemi.entity.FavoriteMovie
import com.example.filmonerisistemi.user.User
import org.springframework.data.jpa.repository.JpaRepository

interface FavoriteMovieRepository : JpaRepository<FavoriteMovie, Long> {

    fun findByUserOrderByCreatedAtDesc(user: User): List<FavoriteMovie>
    fun findByUserAndMovieId(user: User, movieId: Long): FavoriteMovie?
    fun existsByUserAndMovieId(user: User, movieId: Long): Boolean
    fun deleteByUserAndMovieId(user: User, movieId: Long)
}