package com.example.filmonerisistemi.entity

import com.example.filmonerisistemi.user.User
import jakarta.persistence.*
import java.time.LocalDateTime

@Entity
@Table(
    name = "movie_ratings",
    uniqueConstraints = [
        UniqueConstraint(columnNames = ["user_id", "movie_id"]) // Bir kullanıcı bir filme tek puan/yorum bırakabilsin
    ]
)
data class MovieRating(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @Column(name = "movie_id", nullable = false)
    val movieId: Long,

    @Column(nullable = false)
    val rating: Int, // 1 - 10 arası puan

    @Column(length = 1000)
    val comment: String? = null,

    @Column(name = "created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Column(name = "updated_at")
    var updatedAt: LocalDateTime = LocalDateTime.now()
)