package com.example.filmonerisistemi.entity

import com.example.filmonerisistemi.user.User
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "favorite_movies",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["user_id", "movie_id"]) // Bir kullanıcı aynı filmi birden fazla ekleyemesin
    ]
)
data class FavoriteMovie(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(name = "movie_id", nullable = false)
    val movieId: Long,

    @Column(nullable = false)
    val title: String,

    @Column(name = "poster_path")
    val posterPath: String? = null,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
)