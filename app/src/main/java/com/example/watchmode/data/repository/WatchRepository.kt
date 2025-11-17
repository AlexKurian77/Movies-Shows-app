package com.example.watchmode.data.repository

import com.example.watchmode.BuildConfig
import com.example.watchmode.data.api.WatchmodeApi
import com.example.watchmode.data.model.TitleUI
import io.reactivex.rxjava3.core.Single
import io.reactivex.rxjava3.schedulers.Schedulers

class WatchRepository(
    private val api: WatchmodeApi
) {
    private val apiKey = BuildConfig.WATCHMODE_API_KEY

    fun getMoviesAndShows(): Single<Pair<List<TitleUI>, List<TitleUI>>> {

        return api.getTitles(apiKey)
            .flatMap { response ->
                val movies = response.titles.filter { it.tmdb_type == "movie" }
                val shows = response.titles.filter { it.tmdb_type?.startsWith("tv") == true }

                val movieDetailsSingles = movies.map { item ->
                    api.getTitleDetails(item.id, apiKey)
                        .map { detail ->
                            TitleUI(
                                id = detail.id,
                                title = detail.title,
                                year = detail.year,
                                poster = detail.poster,
                                user_rating = detail.user_rating,
                                release_date = detail.release_date,
                                plot_overview = detail.plot_overview,
                                runtime_minutes = detail.runtime_minutes,
                                trailer = detail.trailer
                            )
                        }
                }

                val showDetailsSingles = shows.map { item ->
                    api.getTitleDetails(item.id, apiKey)
                        .map { detail ->
                            TitleUI(
                                id = detail.id,
                                title = detail.title,
                                year = detail.year,
                                poster = detail.poster,
                                user_rating = detail.user_rating,
                                release_date = detail.release_date,
                                plot_overview = detail.plot_overview,
                                runtime_minutes = detail.runtime_minutes,
                                trailer = detail.trailer
                            )
                        }
                }

                Single.zip(
                    Single.zip(movieDetailsSingles) { it.map { it as TitleUI } },
                    Single.zip(showDetailsSingles) { it.map { it as TitleUI } }
                ) { movieList, showList ->
                    Pair(movieList, showList)
                }
            }
    }

    fun getTitleDetails(id: Int): Single<TitleUI> {
        return api.getTitleDetails(id, apiKey)
            .subscribeOn(Schedulers.io())
    }
}

