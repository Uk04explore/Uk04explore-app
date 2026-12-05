package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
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
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FleetScreen(
    catalogViewModel: CatalogViewModel,
    onBack: () -> Unit,
    onBookVehicle: (String) -> Unit,
) {
    val state by catalogViewModel.vehicles.collectAsState()

    LaunchedEffect(Unit) { catalogViewModel.loadVehicles() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Our Fleet") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadVehicles() })
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState("No vehicles available right now.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            items(s.data) { vehicle ->
                                Card(shape = RoundedCornerShape(16.dp)) {
                                    NetworkImage(vehicle.images.firstOrNull(), modifier = Modifier.fillMaxWidth().height(160.dp))
                                    Column(Modifier.padding(16.dp)) {
                                        Text(vehicle.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Pill(vehicle.type)
                                            Spacer(Modifier.width(8.dp))
                                            Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("${vehicle.seatingCapacity} seats")
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        if (vehicle.description.isNotBlank()) {
                                            Text(vehicle.description, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Column {
                                                if (vehicle.pricePerDay > 0) Text("${formatInr(vehicle.pricePerDay)} / day", fontWeight = FontWeight.Bold, color = Brand700)
                                                if (vehicle.pricePerKm > 0) Text("${formatInr(vehicle.pricePerKm)} / km", style = MaterialTheme.typography.bodyMedium)
                                            }
                                            Button(onClick = { onBookVehicle(vehicle.id) }) { Text("Book Now") }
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
}
