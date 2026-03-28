package com.example.weatherapp.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.example.weatherapp.data.repository.WeatherRepository
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun homeScreen_displaysForecastTitleAndCity() {
        val fakeRepository = object : WeatherRepository {
            override suspend fun getCurrentWeather(city: String): Weather {
                return Weather(
                    cityName = "Москва",
                    temperature = 11.0,
                    description = "Пасмурно",
                    iconCode = "04d",
                    condition = WeatherCondition.CLOUDY
                )
            }

            override suspend fun getForecast(city: String): List<ForecastDay> {
                return listOf(
                    ForecastDay(
                        dateText = "2026-03-27",
                        maxTemp = 10.0,
                        minTemp = 7.0,
                        description = "Пасмурно",
                        iconCode = "04d",
                        condition = WeatherCondition.CLOUDY
                    )
                )
            }
        }

        composeTestRule.setContent {
            val navController = rememberNavController()

            HomeScreen(
                repository = fakeRepository,
                navController = navController,
                isDarkTheme = false,
                onToggleTheme = {}
            )
        }

        composeTestRule.onNodeWithText("Москва").assertIsDisplayed()
        composeTestRule.onNodeWithText("Прогноз на 5 дней").assertIsDisplayed()
    }
}