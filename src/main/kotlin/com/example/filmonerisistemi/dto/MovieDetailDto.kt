package com.example.filmonerisistemi.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class MovieDetailDto(
    val id: Long? = 0,
    val title: String? = "",
    val overview: String? = "",
    val runtime: Int? = 0,
    val director: String? = "",
    val genres: List<String>?,
    val actors: List<String>? = listOf(),

    @JsonProperty("release_date")
    val releaseDate: String? = "",

    @JsonProperty("poster_path")
    val posterPath: String? = "",

    @JsonProperty("vote_average")
    val voteAverage: Double? = 0.0,

)

data class GenreDto(
    val id: Long? = 0,
    val name: String? = "",
)

data class TmdbMovieFullResponse(
    val id: Long? = 0,
    val title: String? = "",
    val overview: String? = "",
    val runtime: Int? = 0,
    val director: String? = "",
    val genres: List<GenreDto>? = emptyList(),

    @JsonProperty("release_date")
    val releaseDate: String? = "",

    @JsonProperty("poster_path")
    val posterPath: String? = "",

    @JsonProperty("vote_average")
    val voteAverage: Double? = 0.0,

    val credits: CreditsDto?
)

data class CreditsDto(
    val cast : List<CastDto>? = emptyList(),
    val crew : List<CrewDto>? = emptyList(),
)

data class CastDto(
    val name : String? = "",
    val character : String? = "",
)
data class CrewDto(
    val name : String? = "",
    val job : String? = "",
)
