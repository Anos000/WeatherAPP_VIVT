package com.example.weatherapp.ui.home

import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather

data class HomeUiState(
    val isLoading: Boolean = false,
    val cityName: String = "Moscow",
    val weather: Weather? = null,
    val forecast: List<ForecastDay> = emptyList(),
    val errorMessage: String? = null
)