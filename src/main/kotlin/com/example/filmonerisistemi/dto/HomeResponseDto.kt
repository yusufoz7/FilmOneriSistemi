package com.example.filmonerisistemi.dto

data class HomeResponseDto(
    val trendingMovies: List<MovieDto>,
    val mostFavorited: List<MovieDto>,
    val topRatedByUsers: List<MovieDto>
)