package com.example.watchmode.di

import com.example.watchmode.data.api.WatchmodeApi
import com.example.watchmode.data.repository.WatchRepository
import com.example.watchmode.viewmodel.HomeViewModel
import com.example.watchmode.viewmodel.DetailsViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {

    single {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl("https://api.watchmode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
            .client(get())
            .build()
            .create(WatchmodeApi::class.java)
    }

    single { WatchRepository(get()) }

    viewModel { HomeViewModel(get()) }
    viewModel { (id: Int) -> DetailsViewModel(get(), id) }
}
