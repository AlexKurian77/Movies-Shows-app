package com.example.watchmode.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.watchmode.viewmodel.HomeViewModel
import com.example.watchmode.viewmodel.HomeUiState
import com.google.accompanist.placeholder.PlaceholderHighlight
import org.koin.androidx.compose.koinViewModel
import com.google.accompanist.placeholder.material.placeholder
import com.google.accompanist.placeholder.material.shimmer

@Composable
fun HomeScreen(
    onItemClick: (Int) -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showMovies by remember { mutableStateOf(true) }

    LaunchedEffect(uiState) {
        if (uiState is HomeUiState.Error) {
            snackbarHostState.showSnackbar(
                message = (uiState as HomeUiState.Error).message
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {

            // Tabs
            TabRow(selectedTabIndex = if (showMovies) 0 else 1) {
                Tab(selected = showMovies, onClick = { showMovies = true }, text = { Text("Movies") })
                Tab(selected = !showMovies, onClick = { showMovies = false }, text = { Text("Shows") })
            }

            Spacer(modifier = Modifier.height(12.dp))

            when (uiState) {

                HomeUiState.Loading -> {
                    LazyColumn {
                        items(6) {
                            ShimmerItem()
                        }
                    }
                }

                is HomeUiState.Success -> {
                    val data = if (showMovies)
                        (uiState as HomeUiState.Success).movies
                    else
                        (uiState as HomeUiState.Success).shows

                    LazyColumn {
                        items(data) { item ->
                            MovieListItem(
                                title = item.title ?: "Unknown",
                                posterUrl = item.poster,
                                rating = item.user_rating,
                                onClick = { onItemClick(item.id) }
                            )
                        }
                    }
                }

                is HomeUiState.Error -> {
                    // nothing, snackbar already shown
                }
            }
        }
    }
}
@Composable
fun ShimmerItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .placeholder(
                    visible = true,
                    highlight = PlaceholderHighlight.shimmer()
                )
        )
        Spacer(modifier = Modifier.width(16.dp))
        Box(
            modifier = Modifier
                .height(20.dp)
                .fillMaxWidth()
                .placeholder(
                    visible = true,
                    highlight = PlaceholderHighlight.shimmer()
                )
        )
    }
}

@Composable
fun MovieListItem(
    title: String,
    posterUrl: String?,
    rating: Double?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {

        AsyncImage(
            model = posterUrl,
            contentDescription = null,
            modifier = Modifier.size(100.dp)
        )

        Spacer(modifier = Modifier.width(16.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            if (rating != null) {
                Text(
                    text = "⭐ $rating",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}