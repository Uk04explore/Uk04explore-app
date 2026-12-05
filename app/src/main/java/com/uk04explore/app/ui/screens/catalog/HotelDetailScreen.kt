package com.uk04explore.app.ui.screens.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.CreateBookingRequest
import com.uk04explore.app.data.remote.dto.RoomType
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Slate500
import com.uk04explore.app.ui.theme.Warning
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelDetailScreen(
    hotelId: String,
    catalogViewModel: CatalogViewModel,
    bookingViewModel: BookingViewModel,
    onBack: () -> Unit,
) {
    val state by catalogViewModel.hotelDetail.collectAsState()
    val createState by bookingViewModel.createState.collectAsState()
    var showBookingSheet by remember { mutableStateOf(false) }

    LaunchedEffect(hotelId) {
        catalogViewModel.loadHotelDetail(hotelId)
        bookingViewModel.resetCreateState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hotel") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadHotelDetail(hotelId) })
                is UiState.Success -> {
                    val hotel = s.data
                    Column(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            NetworkImage(hotel.images.firstOrNull(), modifier = Modifier.fillMaxWidth().height(220.dp))
                            Column(Modifier.padding(20.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Text(hotel.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Warning, modifier = Modifier.size(18.dp))
                                        Text(" ${hotel.rating}")
                                    }
                                }
                                Text(hotel.location, color = Slate500)
                                Spacer(Modifier.height(10.dp))
                                Text("${formatInr(hotel.pricePerNight)} / night", fontWeight = FontWeight.Bold, color = Brand700, style = MaterialTheme.typography.titleLarge)

                                if (hotel.description.isNotBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    Text(hotel.description, style = MaterialTheme.typography.bodyMedium)
                                }

                                if (hotel.amenities.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Amenities")
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        hotel.amenities.take(6).forEach { Pill(it) }
                                    }
                                }

                                if (hotel.roomTypes.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Room types")
                                    Spacer(Modifier.height(6.dp))
                                    hotel.roomTypes.forEach { room ->
                                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                            Text("${room.name} (sleeps ${room.capacity})")
                                            Text(formatInr(room.pricePerNight), fontWeight = FontWeight.Bold)
                                        }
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
                                    Text("From", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                                    Text("${formatInr(hotel.pricePerNight)}/night", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = Brand700)
                                }
                                Button(onClick = { showBookingSheet = true }) { Text("Book Now") }
                            }
                        }
                    }

                    if (showBookingSheet) {
                        HotelBookingSheet(
                            hotelId = hotel.id,
                            basePricePerNight = hotel.pricePerNight,
                            roomTypes = hotel.roomTypes,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HotelBookingSheet(
    hotelId: String,
    basePricePerNight: Double,
    roomTypes: List<RoomType>,
    bookingViewModel: BookingViewModel,
    createState: UiState<com.uk04explore.app.data.remote.dto.Booking>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var checkInDate by remember { mutableStateOf("") }
    var nights by remember { mutableStateOf(1) }
    var selectedRoomType by remember { mutableStateOf(roomTypes.firstOrNull()?.name ?: "") }
    val contact = rememberContactFieldsState()

    val pricePerNight = roomTypes.firstOrNull { it.name == selectedRoomType }?.pricePerNight ?: basePricePerNight

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
            if (createState is UiState.Success) {
                BookingSuccessCard(createState.data)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            } else {
                Text("Complete your booking", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                DateField(label = "Check-in date", selectedIsoDate = checkInDate, onDateSelected = { checkInDate = it }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Text("Nights", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (nights > 1) nights-- }) { Text("-", style = MaterialTheme.typography.headlineSmall) }
                    Text("$nights", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton(onClick = { nights++ }) { Text("+", style = MaterialTheme.typography.headlineSmall) }
                }

                if (roomTypes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("Room type", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        roomTypes.forEach { room ->
                            FilterChip(selected = selectedRoomType == room.name, onClick = { selectedRoomType = room.name }, label = { Text(room.name) })
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                ContactFieldsSection(contact)

                if (createState is UiState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text(createState.message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(16.dp))
                Text("Estimated total: ${formatInr(pricePerNight * nights)}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        bookingViewModel.createBooking(
                            CreateBookingRequest(
                                bookingType = "Hotel",
                                refId = hotelId,
                                travelDate = checkInDate,
                                nights = nights,
                                roomType = selectedRoomType.ifBlank { null },
                                contactName = contact.name.value,
                                contactPhone = contact.phone.value,
                                contactEmail = contact.email.value,
                                notes = contact.notes.value.ifBlank { null },
                            ),
                        )
                    },
                    enabled = checkInDate.isNotBlank() && contact.isValid && createState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    if (createState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Confirm Booking")
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
