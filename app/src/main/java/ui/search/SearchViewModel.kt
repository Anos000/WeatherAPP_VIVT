package com.example.weatherapp.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SearchViewModel(
    private val repository: WeatherRepository,
    private val storage: SearchHistoryStorage
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(
            history = storage.getHistory()
        )
    )
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update {
            it.copy(
                query = query,
                errorMessage = null
            )
        }

        searchJob?.cancel()

        if (query.isBlank()) {
            _uiState.update {
                it.copy(
                    results = emptyList(),
                    isLoading = false,
                    errorMessage = null
                )
            }
            return
        }

        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(500)

            try {
                repository.getCurrentWeather(query)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        results = listOf(query.replaceFirstChar { c -> c.uppercase() })
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        results = emptyList(),
                        errorMessage = "Город не найден"
                    )
                }
            }
        }
    }

    fun selectCity(city: String) {
        val normalized = city.trim().replaceFirstChar { it.uppercase() }

        _uiState.update { state ->
            val newHistory = listOf(normalized) + state.history.filter { it != normalized }
            val finalHistory = newHistory.take(5)
            storage.saveHistory(finalHistory)
            state.copy(history = finalHistory)
        }
    }

    fun clearHistory() {
        storage.clearHistory()
        _uiState.update { it.copy(history = emptyList()) }
    }
}

class SearchViewModelFactory(
    private val repository: WeatherRepository,
    private val storage: SearchHistoryStorage
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SearchViewModel(repository, storage) as T
    }
}