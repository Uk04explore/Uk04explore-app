package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Slate500
import com.uk04explore.app.ui.theme.Warning
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelsScreen(
    catalogViewModel: CatalogViewModel,
    onBack: () -> Unit,
    onOpenHotel: (String) -> Unit,
) {
    val state by catalogViewModel.hotels.collectAsState()

    LaunchedEffect(Unit) { catalogViewModel.loadHotels() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hotels") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadHotels() })
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState("No hotels available right now.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(s.data) { hotel ->
                                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.clickableNoRipple { onOpenHotel(hotel.id) }) {
                                    NetworkImage(hotel.images.firstOrNull(), modifier = Modifier.fillMaxWidth().height(150.dp))
                                    Column(Modifier.padding(16.dp)) {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text(hotel.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Filled.Star, contentDescription = null, tint = Warning, modifier = Modifier.size(16.dp))
                                                Text(" ${hotel.rating}")
                                            }
                                        }
                                        Text(hotel.location, color = Slate500, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(8.dp))
                                        Text("${formatInr(hotel.pricePerNight)} / night", fontWeight = FontWeight.Bold, color = Brand700)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
