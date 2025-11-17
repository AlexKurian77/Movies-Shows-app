package com.example.watchmode.viewmodel

import androidx.lifecycle.ViewModel
import com.example.watchmode.data.model.TitleDetailsResponse
import com.example.watchmode.data.model.TitleUI
import com.example.watchmode.data.repository.WatchRepository
import io.reactivex.rxjava3.disposables.CompositeDisposable
import io.reactivex.rxjava3.kotlin.addTo
import io.reactivex.rxjava3.kotlin.subscribeBy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed class DetailsUiState {
    object Loading : DetailsUiState()
    data class Success(val data: TitleUI) : DetailsUiState()
    data class Error(val message: String) : DetailsUiState()
}

class DetailsViewModel(
    private val repository: WatchRepository,
    private val id: Int
) : ViewModel() {

    private val disposables = CompositeDisposable()

    private val _uiState = MutableStateFlow<DetailsUiState>(DetailsUiState.Loading)
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    init {
        fetchDetails()
    }

    private fun fetchDetails() {
        repository.getTitleDetails(id)
            .subscribeBy(
                onSuccess = { item ->
                    _uiState.value = DetailsUiState.Success(item)
                },
                onError = { e ->
                    _uiState.value = DetailsUiState.Error(e.localizedMessage ?: "Unknown error")
                }
            )
            .addTo(disposables)
    }

    override fun onCleared() {
        super.onCleared()
        disposables.clear()
    }
}
