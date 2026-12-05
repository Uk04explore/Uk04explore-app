package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
fun DailyServicesScreen(
    catalogViewModel: CatalogViewModel,
    onBack: () -> Unit,
    onBookRoute: (String) -> Unit,
) {
    val state by catalogViewModel.routes.collectAsState()

    LaunchedEffect(Unit) { catalogViewModel.loadRoutes() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daily Services") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadRoutes() })
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        EmptyState("No routes available right now.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(s.data) { route ->
                                Card(shape = RoundedCornerShape(16.dp)) {
                                    Column(Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(route.from, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.padding(horizontal = 6.dp).size(16.dp))
                                            Text(route.to, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row {
                                            Pill(route.serviceType)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Departs ${route.departureTime}", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        route.vehicle?.let {
                                            Spacer(Modifier.height(4.dp))
                                            Text("Vehicle: ${it.name}", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Spacer(Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Text("${formatInr(route.pricePerSeat)} / seat", fontWeight = FontWeight.Bold, color = Brand700)
                                            Button(onClick = { onBookRoute(route.id) }) { Text("Book Seats") }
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
