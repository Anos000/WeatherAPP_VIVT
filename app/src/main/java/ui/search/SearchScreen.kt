package com.example.weatherapp.ui.search
import androidx.compose.ui.platform.LocalContext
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.weatherapp.data.repository.WeatherRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    repository: WeatherRepository,
    navController: NavController
) {
    val context = LocalContext.current
    val storage = SearchHistoryStorage(context)

    val viewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(repository, storage)
    )

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Поиск города") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        SearchScreenContent(
            paddingValues = paddingValues,
            query = uiState.query,
            onQueryChange = viewModel::onQueryChange,
            isLoading = uiState.isLoading,
            results = uiState.results,
            history = uiState.history,
            errorMessage = uiState.errorMessage,
            onCityClick = { city ->
                viewModel.selectCity(city)
                navController.previousBackStackEntry
                    ?.savedStateHandle
                    ?.set("selectedCity", city)
                navController.popBackStack()
            },
            onClearHistory = viewModel::clearHistory
        )
    }
}

@Composable
private fun SearchScreenContent(
    paddingValues: PaddingValues,
    query: String,
    onQueryChange: (String) -> Unit,
    isLoading: Boolean,
    results: List<String>,
    history: List<String>,
    errorMessage: String?,
    onCityClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("Название города") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null -> {
                Text(errorMessage)
            }

            query.isBlank() -> {
                if (history.isNotEmpty()) {
                    Text("История поиска")
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(history) { city ->
                            TextButton(
                                onClick = { onCityClick(city) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.textButtonColors()
                            ) {
                                Text(city)
                            }
                        }

                        item {
                            TextButton(
                                onClick = onClearHistory,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Очистить историю")
                            }
                        }
                    }
                }
            }

            else -> {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results) { city ->
                        TextButton(
                            onClick = { onCityClick(city) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors()
                        ) {
                            Text(city)
                        }
                    }
                }
            }
        }
    }
}