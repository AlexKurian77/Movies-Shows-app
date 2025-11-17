package com.example.watchmode.data.model

import com.google.gson.annotations.SerializedName

data class ShowListResponse(
    @SerializedName("results")
    val results: List<Show>?
)
