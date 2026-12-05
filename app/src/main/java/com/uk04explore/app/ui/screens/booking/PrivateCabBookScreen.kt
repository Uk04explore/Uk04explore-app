package com.uk04explore.app.ui.screens.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.CreateBookingRequest
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

private val tripTypes = listOf("OneDay", "Outstation", "RoundTrip")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateCabBookScreen(
    vehicleId: String,
    catalogViewModel: CatalogViewModel,
    bookingViewModel: BookingViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit,
) {
    val vehiclesState by catalogViewModel.vehicles.collectAsState()
    val createState by bookingViewModel.createState.collectAsState()

    LaunchedEffect(Unit) {
        if (vehiclesState !is UiState.Success) catalogViewModel.loadVehicles()
        bookingViewModel.resetCreateState()
    }

    val vehicle = (vehiclesState as? UiState.Success)?.data?.firstOrNull { it.id == vehicleId }

    var tripType by remember { mutableStateOf(tripTypes[0]) }
    var travelDate by remember { mutableStateOf("") }
    var returnDate by remember { mutableStateOf("") }
    var pickup by remember { mutableStateOf("") }
    var drop by remember { mutableStateOf("") }
    val contact = rememberContactFieldsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book Private Cab") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            if (vehicle == null) {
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

            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text(vehicle.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${formatInr(vehicle.pricePerKm)}/km · ${formatInr(vehicle.pricePerDay)}/day")
                Spacer(Modifier.height(20.dp))

                Text("Trip type", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    tripTypes.forEach { type ->
                        FilterChip(selected = tripType == type, onClick = { tripType = type }, label = { Text(type) })
                    }
                }

                Spacer(Modifier.height(16.dp))
                DateField(label = "Pickup date", selectedIsoDate = travelDate, onDateSelected = { travelDate = it }, modifier = Modifier.fillMaxWidth())

                if (tripType == "RoundTrip") {
                    Spacer(Modifier.height(12.dp))
                    DateField(label = "Return date", selectedIsoDate = returnDate, onDateSelected = { returnDate = it }, modifier = Modifier.fillMaxWidth())
                }

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = pickup, onValueChange = { pickup = it }, label = { Text("Pickup location") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = drop, onValueChange = { drop = it }, label = { Text("Drop location") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Spacer(Modifier.height(16.dp))
                ContactFieldsSection(contact)

                if (createState is UiState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text((createState as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(20.dp))
                val formValid = travelDate.isNotBlank() && pickup.isNotBlank() && drop.isNotBlank() &&
                    (tripType != "RoundTrip" || returnDate.isNotBlank()) && contact.isValid

                Button(
                    onClick = {
                        bookingViewModel.createBooking(
                            CreateBookingRequest(
                                bookingType = "PrivateCab",
                                vehicle = vehicle.id,
                                travelDate = travelDate,
                                returnDate = if (tripType == "RoundTrip") returnDate else null,
                                tripType = tripType,
                                pickupLocation = pickup,
                                dropLocation = drop,
                                contactName = contact.name.value,
                                contactPhone = contact.phone.value,
                                contactEmail = contact.email.value,
                                notes = contact.notes.value.ifBlank { null },
                            ),
                        )
                    },
                    enabled = formValid && createState !is UiState.Loading,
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
