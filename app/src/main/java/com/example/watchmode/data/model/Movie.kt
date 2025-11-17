package com.example.watchmode.data.model

data class Movie(
    val id: Int,
    val title: String?,
    val year: Int?,
    val imdb_id: String?,
    val tmdb_id: Int?,
    val tmdb_type: String?,
    val type: String?
)