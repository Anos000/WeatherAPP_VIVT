package com.example.weatherapp.data.repository

import com.example.weatherapp.data.api.WeatherApi
import com.example.weatherapp.data.api.toForecastDays
import com.example.weatherapp.data.api.toWeather
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather

class WeatherRepositoryImpl(
    private val api: WeatherApi,
    private val apiKey: String
) : WeatherRepository {

    override suspend fun getCurrentWeather(city: String): Weather {
        return api.getCurrentWeather(city, apiKey).toWeather()
    }

    override suspend fun getForecast(city: String): List<ForecastDay> {
        return api.getForecast(city, apiKey).toForecastDays()
    }
}