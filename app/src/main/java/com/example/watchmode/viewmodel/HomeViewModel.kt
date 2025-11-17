package com.example.watchmode.viewmodel

import androidx.lifecycle.ViewModel

import com.example.watchmode.data.model.TitleItem
import com.example.watchmode.data.model.TitleUI
import com.example.watchmode.data.repository.WatchRepository
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.kotlin.addTo
import io.reactivex.rxjava3.kotlin.subscribeBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val movies: List<TitleUI>,
        val shows: List<TitleUI>
    ) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel(
    private val repository: WatchRepository
) : ViewModel() {

    private val disposables = CompositeDisposable()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        fetchData()
    }

    fun fetchData() {
        _uiState.value = HomeUiState.Loading

        repository.getMoviesAndShows()
            .subscribeBy(
                onSuccess = { pair ->
                    val (movies, shows) = pair
                    _uiState.value = HomeUiState.Success(movies, shows)
                },
                onError = { e ->
                    _uiState.value = HomeUiState.Error(e.localizedMessage ?: "Unknown error")
                }
            )
            .addTo(disposables)
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}
