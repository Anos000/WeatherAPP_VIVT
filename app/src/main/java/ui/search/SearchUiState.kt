package com.example.weatherapp.ui.search

data class SearchUiState(
    val query: String = "",
    val results: List<String> = emptyList(),
    val history: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)