package com.example.weatherapp.ui.home
import androidx.compose.runtime.collectAsState
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.weatherapp.data.model.ForecastDay
import com.example.weatherapp.data.model.Weather
import com.example.weatherapp.data.model.WeatherCondition
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.theme.CardCloudy
import com.example.weatherapp.ui.theme.CardRainy
import com.example.weatherapp.ui.theme.CardSnow
import com.example.weatherapp.ui.theme.CardSunny

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: WeatherRepository,
    navController: NavController,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModelFactory(repository))
) {
    val uiState by viewModel.uiState.collectAsState()

    val selectedCity by navController.currentBackStackEntry
        ?.savedStateHandle
        ?.getStateFlow<String?>("selectedCity", null)
        ?.collectAsState() ?: remember { mutableStateOf(null) }

    LaunchedEffect(Unit) {
        viewModel.loadWeather("Moscow")
    }

    LaunchedEffect(selectedCity) {
        selectedCity?.let { city ->
            viewModel.loadWeather(city)
            navController.currentBackStackEntry
                ?.savedStateHandle
                ?.remove<String>("selectedCity")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(uiState.weather?.cityName ?: "Погода") },
                actions = {
                    IconButton(onClick = onToggleTheme) {
                        Text(if (isDarkTheme) "☀️" else "🌙")
                    }

                    IconButton(onClick = { navController.navigate("search") }) {
                        Icon(Icons.Default.Search, contentDescription = "Поиск")
                    }
                }
            )
        }
    ) { paddingValues ->
        when {
            uiState.isLoading && uiState.weather == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.errorMessage ?: "Ошибка",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(onClick = { viewModel.loadWeather(uiState.cityName) }) {
                            Text("Повторить")
                        }
                    }
                }
            }

            uiState.weather != null -> {
                WeatherContent(
                    weather = uiState.weather!!,
                    forecast = uiState.forecast,
                    paddingValues = paddingValues
                )
            }
        }
    }
}

@Composable
private fun WeatherContent(
    weather: Weather,
    forecast: List<ForecastDay>,
    paddingValues: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            WeatherCard(weather = weather)
        }

        item {
            Text(
                text = "Прогноз на 5 дней",
                style = MaterialTheme.typography.titleLarge
            )
        }

        items(forecast) { item ->
            ForecastItemCard(item)
        }
    }
}

@Composable
private fun WeatherCard(weather: Weather) {
    val cardColor by animateColorAsState(
        targetValue = when (weather.condition) {
            WeatherCondition.SUNNY -> CardSunny
            WeatherCondition.CLOUDY -> CardCloudy
            WeatherCondition.RAINY -> CardRainy
            WeatherCondition.SNOW -> CardSnow
            WeatherCondition.NIGHT -> Color(0xFF3949AB)
            else -> MaterialTheme.colorScheme.primaryContainer
        },
        animationSpec = tween(700),
        label = "weatherCardColor"
    )

    var tempVisible by remember { mutableStateOf(false) }

    LaunchedEffect(weather) {
        tempVisible = true
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = weather.condition,
                label = "weatherIcon"
            ) { condition ->
                Text(
                    text = conditionToEmoji(condition),
                    style = MaterialTheme.typography.displayLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedVisibility(
                visible = tempVisible,
                enter = fadeIn() + scaleIn(initialScale = 0.85f)
            ) {
                Text(
                    text = "${weather.temperature.toInt()}°C",
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = weather.description.replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            val progress = ((weather.temperature + 30) / 70).coerceIn(0.0, 1.0).toFloat()
            LinearProgressIndicator(
                progress = progress,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ForecastItemCard(item: ForecastDay) {
    Card(modifier = Modifier.fillMaxWidth()) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(item.dateText)
            Text(conditionToEmoji(item.condition))
            Text("${item.maxTemp.toInt()}° / ${item.minTemp.toInt()}°")
        }
    }
}

private fun conditionToEmoji(condition: WeatherCondition): String {
    return when (condition) {
        WeatherCondition.SUNNY -> "☀️"
        WeatherCondition.CLOUDY -> "☁️"
        WeatherCondition.RAINY -> "🌧️"
        WeatherCondition.NIGHT -> "🌙"
        WeatherCondition.SNOW -> "❄️"
        WeatherCondition.THUNDERSTORM -> "⛈️"
        WeatherCondition.FOG -> "🌫️"
        WeatherCondition.OTHER -> "🌤️"
    }
}