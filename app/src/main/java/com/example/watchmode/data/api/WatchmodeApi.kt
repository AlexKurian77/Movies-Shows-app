package com.example.watchmode.data.api

import com.example.watchmode.data.model.TitleDetailsResponse
import com.example.watchmode.data.model.TitleUI
import com.example.watchmode.data.model.TitlesResponse
import io.reactivex.rxjava3.core.Single
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WatchmodeApi {

    @GET("v1/list-titles/")
    fun getTitles(
        @Query("apiKey") apiKey: String,
        @Query("sort_by") sortBy: String = "popularity_desc",
        @Query("limit") limit: Int = 40
    ): Single<TitlesResponse>

    @GET("v1/title/{id}/details/")
    fun getTitleDetails(
        @Path("id") id: Int,
        @Query("apiKey") apiKey: String
    ): Single<TitleUI>
}
