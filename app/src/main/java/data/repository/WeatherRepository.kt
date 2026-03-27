package com.example.weatherapp.data.repository

import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather

interface WeatherRepository {
    suspend fun getCurrentWeather(city: String): Weather
    suspend fun getForecast(city: String): List<ForecastDay>
}