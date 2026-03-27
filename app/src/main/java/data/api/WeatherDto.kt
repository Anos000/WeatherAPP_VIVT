package com.example.weatherapp.data.api

import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition

data class WeatherResponse(
    val name: String,
    val main: MainDto,
    val weather: List<WeatherInfoDto>
)

data class ForecastResponse(
    val list: List<ForecastItemDto>
)

data class ForecastItemDto(
    val dt_txt: String,
    val main: MainDto,
    val weather: List<WeatherInfoDto>
)

data class MainDto(
    val temp: Double,
    val temp_min: Double,
    val temp_max: Double
)

data class WeatherInfoDto(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

fun WeatherResponse.toWeather(): Weather {
    val info = weather.firstOrNull()
    return Weather(
        cityName = name,
        temperature = main.temp,
        description = info?.description.orEmpty(),
        iconCode = info?.icon.orEmpty(),
        condition = mapCondition(info?.main, info?.icon)
    )
}

fun ForecastResponse.toForecastDays(): List<ForecastDay> {
    val grouped = list.groupBy { it.dt_txt.substringBefore(" ") }

    return grouped.values.take(5).map { items ->
        val first = items.first()
        val info = first.weather.firstOrNull()

        ForecastDay(
            dateText = first.dt_txt.substringBefore(" "),
            maxTemp = items.maxOf { it.main.temp_max },
            minTemp = items.minOf { it.main.temp_min },
            description = info?.description.orEmpty(),
            iconCode = info?.icon.orEmpty(),
            condition = mapCondition(info?.main, info?.icon)
        )
    }
}

private fun mapCondition(main: String?, icon: String?): WeatherCondition {
    return when (main?.lowercase()) {
        "clear" -> {
            if (icon?.contains("n") == true) WeatherCondition.NIGHT
            else WeatherCondition.SUNNY
        }
        "clouds" -> WeatherCondition.CLOUDY
        "rain", "drizzle" -> WeatherCondition.RAINY
        "snow" -> WeatherCondition.SNOW
        "thunderstorm" -> WeatherCondition.THUNDERSTORM
        "mist", "fog", "haze" -> WeatherCondition.FOG
        else -> WeatherCondition.OTHER
    }
}