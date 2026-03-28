package com.example.weatherapp.ui.home

import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.example.weatherapp.data.repository.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun loadWeather_success_updatesUiState() = runTest {
        val fakeRepository = object : WeatherRepository {
            override suspend fun getCurrentWeather(city: String): Weather {
                return Weather(
                    cityName = city,
                    temperature = 15.0,
                    description = "Пасмурно",
                    iconCode = "04d",
                    condition = WeatherCondition.CLOUDY
                )
            }

            override suspend fun getForecast(city: String): List<ForecastDay> {
                return listOf(
                    ForecastDay(
                        dateText = "2026-03-27",
                        maxTemp = 15.0,
                        minTemp = 10.0,
                        description = "Пасмурно",
                        iconCode = "04d",
                        condition = WeatherCondition.CLOUDY
                    )
                )
            }
        }

        val viewModel = HomeViewModel(fakeRepository)

        viewModel.loadWeather("Воронеж")
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals("Воронеж", state.cityName)
        assertNotNull(state.weather)
        assertEquals("Пасмурно", state.weather?.description)
        assertEquals(1, state.forecast.size)
    }
}