package com.uk04explore.app.ui.screens.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.CreateBookingRequest
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteBookScreen(
    routeId: String,
    catalogViewModel: CatalogViewModel,
    bookingViewModel: BookingViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    val routesState by catalogViewModel.routes.collectAsState()
    val createState by bookingViewModel.createState.collectAsState()

    LaunchedEffect(Unit) {
        if (routesState !is UiState.Success) catalogViewModel.loadRoutes()
        bookingViewModel.resetCreateState()
    }

    val route = (routesState as? UiState.Success)?.data?.firstOrNull { it.id == routeId }

    var seats by remember { mutableStateOf(1) }
    var travelDate by remember { mutableStateOf("") }
    val contact = rememberContactFieldsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Seats") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (route == null) {
                FullScreenLoading()
                return@Box
            }

            if (createState is UiState.Success) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    BookingSuccessCard((createState as UiState.Success).data)
                    Button(onClick = onDone, modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth()) { Text("Done") }
                }
                return@Box
            }

            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            ) {
                Text("${route.from} → ${route.to}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Departs ${route.departureTime} · ${formatInr(route.pricePerSeat)} / seat")
                Spacer(Modifier.height(20.dp))

                DateField(label = "Travel date", selectedIsoDate = travelDate, onDateSelected = { travelDate = it }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))

                Text("Number of seats", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (seats > 1) seats-- }) { Text("-", style = MaterialTheme.typography.headlineSmall) }
                    Text("$seats", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton(onClick = { if (seats < route.totalSeats) seats++ }) { Text("+", style = MaterialTheme.typography.headlineSmall) }
                }

                Spacer(Modifier.height(16.dp))
                ContactFieldsSection(contact)

                if (createState is UiState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text((createState as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(20.dp))
                Text("Estimated total: ${formatInr(route.pricePerSeat * seats)}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        bookingViewModel.createBooking(
                            CreateBookingRequest(
                                bookingType = "DailyService",
                                refId = route.id,
                                travelDate = travelDate,
                                seats = seats,
                                contactName = contact.name.value,
                                contactPhone = contact.phone.value,
                                contactEmail = contact.email.value,
                                notes = contact.notes.value.ifBlank { null },
                            ),
                        )
                    },
                    enabled = travelDate.isNotBlank() && contact.isValid && createState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    if (createState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Confirm Booking")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
