package com.example.weatherapp.data.model

data class Weather(
    val cityName: String,
    val temperature: Double,
    val description: String,
    val iconCode: String,
    val condition: WeatherCondition
)

data class ForecastDay(
    val dateText: String,
    val maxTemp: Double,
    val minTemp: Double,
    val description: String,
    val iconCode: String,
    val condition: WeatherCondition
)

enum class WeatherCondition {
    SUNNY,
    CLOUDY,
    RAINY,
    NIGHT,
    SNOW,
    THUNDERSTORM,
    FOG,
    OTHER
}