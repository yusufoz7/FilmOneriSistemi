package com.example.filmonerisistemi.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class TmdbSearchResponse(
    val page: Int,
    val results: List<MovieDto>
)
data class MovieDto(
    val id : Long? = null,
    val title: String? = "",
    val overview: String? = "",
    @JsonProperty("release_date")
    val releaseDate: String? = "",
    @JsonProperty("poster_path")
    val posterPath: String? = "",
    @JsonProperty("vote_average")
    val voteAverage: Double? = 0.0,

)
