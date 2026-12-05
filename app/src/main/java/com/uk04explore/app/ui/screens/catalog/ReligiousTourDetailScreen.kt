package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Slate500
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReligiousTourDetailScreen(
    tourId: String,
    catalogViewModel: CatalogViewModel,
    bookingViewModel: BookingViewModel,
    onBack: () -> Unit,
) {
    val state by catalogViewModel.religiousTourDetail.collectAsState()
    val createState by bookingViewModel.createState.collectAsState()
    var showBookingSheet by remember { mutableStateOf(false) }

    LaunchedEffect(tourId) {
        catalogViewModel.loadReligiousTourDetail(tourId)
        bookingViewModel.resetCreateState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Religious Tour") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadReligiousTourDetail(tourId) })
                is UiState.Success -> {
                    val tour = s.data
                    Column(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            NetworkImage(tour.images.firstOrNull(), modifier = Modifier.fillMaxWidth().height(220.dp))
                            Column(Modifier.padding(20.dp)) {
                                Text(tour.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("${tour.temples.joinToString(", ")} · ${tour.nights}N / ${tour.days}D", color = Slate500)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (tour.discountPrice != null && tour.discountPrice < tour.price) {
                                        Text(formatInr(tour.price), textDecoration = TextDecoration.LineThrough, color = Slate500)
                                        Spacer(Modifier.width(8.dp))
                                        Text(formatInr(tour.discountPrice), fontWeight = FontWeight.Bold, color = Brand700, style = MaterialTheme.typography.titleLarge)
                                    } else {
                                        Text(formatInr(tour.price), fontWeight = FontWeight.Bold, color = Brand700, style = MaterialTheme.typography.titleLarge)
                                    }
                                    Text(" / person")
                                }

                                if (tour.description.isNotBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    Text(tour.description, style = MaterialTheme.typography.bodyMedium)
                                }

                                if (tour.inclusions.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Inclusions")
                                    Spacer(Modifier.height(6.dp))
                                    tour.inclusions.forEach { inc ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Brand700)
                                            Spacer(Modifier.width(6.dp))
                                            Text(inc)
                                        }
                                    }
                                }

                                if (tour.itinerary.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Itinerary")
                                    Spacer(Modifier.height(6.dp))
                                    tour.itinerary.forEach { day ->
                                        Text("Day ${day.day}: ${day.title}", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                                        if (day.description.isNotBlank()) Text(day.description, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                Spacer(Modifier.height(90.dp))
                            }
                        }

                        Surface(shadowElevation = 8.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("Starting from", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                                    Text(formatInr(tour.effectivePrice), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = Brand700)
                                }
                                Button(onClick = { showBookingSheet = true }) { Text("Book Now") }
                            }
                        }
                    }

                    if (showBookingSheet) {
                        PackageBookingSheet(
                            bookingType = "ReligiousTour",
                            refId = tour.id,
                            unitPrice = tour.effectivePrice,
                            bookingViewModel = bookingViewModel,
                            createState = createState,
                            onDismiss = { showBookingSheet = false },
                        )
                    }
                }
            }
        }
    }
}
