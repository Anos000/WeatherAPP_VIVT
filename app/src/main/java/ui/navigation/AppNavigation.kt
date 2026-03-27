package com.example.weatherapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.home.HomeScreen
import com.example.weatherapp.ui.search.SearchScreen

@Composable
fun AppNavigation(
    repository: WeatherRepository,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            HomeScreen(
                repository = repository,
                navController = navController,
                isDarkTheme = isDarkTheme,
                onToggleTheme = onToggleTheme
            )
        }

        composable("search") {
            SearchScreen(
                repository = repository,
                navController = navController
            )
        }
    }
}