package com.example.watchmode.data.model

data class TitlesResponse(
    val titles: List<TitleItem>
)

data class TitleItem(
    val id: Int,
    val title: String?,
    val year: Int?,
    val imdb_id: String?,
    val tmdb_id: Int?,
    val tmdb_type: String?,
    val type: String?,
    val poster: String?,
    val user_rating: Double?
)
