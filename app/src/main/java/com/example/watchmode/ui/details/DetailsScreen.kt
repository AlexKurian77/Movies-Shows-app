package com.example.watchmode.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.watchmode.viewmodel.DetailsViewModel
import com.example.watchmode.viewmodel.DetailsUiState
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.blur

@Composable
fun DetailsScreen(
    id: Int,
    onBack: () -> Unit,
    viewModel: DetailsViewModel = koinViewModel(parameters = { parametersOf(id) })
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState) {
        if (uiState is DetailsUiState.Error) {
            snackbarHostState.showSnackbar(
                message = (uiState as DetailsUiState.Error).message
            )
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        when (uiState) {
            DetailsUiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DetailsUiState.Success -> {
                val item = (uiState as DetailsUiState.Success).data

                // compute a small parallax/scale for the banner based on scroll
                val parallax = (scrollState.value / 3f).coerceAtMost(220f)
                val scale = 1f + (scrollState.value / 2000f).coerceAtMost(0.06f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .clip(RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                    ) {
                        // Banner with parallax and gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(420.dp)
                                .graphicsLayer {
                                    translationY = parallax * -1f
                                    scaleX = scale
                                    scaleY = scale
                                }
                        ) {
                            AsyncImage(
                                model = item.poster,
                                contentDescription = item.title ?: "Poster image",
                                modifier = Modifier
                                    .fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                placeholder = ColorPainter(Color(0xFF374151)),
                                error = ColorPainter(Color(0xFF374151))
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(30.dp)
                            )
                            // gradient overlay for readability at bottom
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0x88000000),
                                                Color(0xFF000000)
                                            ),
                                            startY = 180f
                                        )
                                    )
                            )

                            // Top overlay controls (back + favorite)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                IconButton(
                                    onClick = onBack,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .semantics { contentDescription = "Back" }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowBack,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }

                                // Favorite toggle
                                var favorited by remember { mutableStateOf(false) } // replace with state from ViewModel
                                IconButton(
                                    onClick = { favorited = !favorited },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .semantics { contentDescription = if (favorited) "Remove from watchlist" else "Add to watchlist" }
                                ) {
                                    Icon(
                                        imageVector = if (favorited) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        tint = if (favorited) Color(0xFFFFC107) else Color.White
                                    )
                                }
                            }
                        }
                        // Floating content 'sheet' that overlaps banner
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = (-28).dp)
                                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                                .zIndex(1f),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {

                                // Title + compact meta row
                                Text(
                                    text = item.title ?: "",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (!item.release_date.isNullOrEmpty()) {
                                        InfoChipWithIcon(icon = Icons.Default.CalendarToday, label = item.release_date ?: "N/A")
                                    }
                                    if (item.runtime_minutes != null) {
                                        InfoChipWithIcon(icon = Icons.Default.Schedule, label = "${item.runtime_minutes} min")
                                    }
                                    if (item.user_rating != null) {
                                        InfoChipWithIcon(icon = Icons.Default.Star, label = " ${item.user_rating}")
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Description / overview
                                Text(
                                    text = item.plot_overview ?: "No description available",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                                    lineHeight = 20.sp
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Action Row (play trailer, add to watchlist)
                                val uriHandler = LocalUriHandler.current
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            item.trailer?.let { uriHandler.openUri(it) }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = "Play Trailer")
                                    }

                                    OutlinedButton(
                                        onClick = { /* add to watchlist */ },
                                        modifier = Modifier
                                            .height(48.dp)
                                            .weight(1f)
                                    ) {
                                        Text(text = "Watchlist")
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))
                            }
                        }

                        // Add some bottom padding so content can scroll comfortably
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            is DetailsUiState.Error -> {
                // You can show a meaningful empty/error state here
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Failed to load details", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun InfoChipWithIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 2.dp,
        modifier = Modifier.semantics { contentDescription = label }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}