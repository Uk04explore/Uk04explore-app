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
import com.uk04explore.app.data.remote.dto.CreateBookingRequest
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Slate500
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.CatalogViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TourPackageDetailScreen(
    packageId: String,
    catalogViewModel: CatalogViewModel,
    bookingViewModel: BookingViewModel,
    onBack: () -> Unit,
) {
    val state by catalogViewModel.packageDetail.collectAsState()
    val createState by bookingViewModel.createState.collectAsState()
    var showBookingSheet by remember { mutableStateOf(false) }

    LaunchedEffect(packageId) {
        catalogViewModel.loadPackageDetail(packageId)
        bookingViewModel.resetCreateState()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tour Package") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding)) {
            when (val s = state) {
                is UiState.Loading, UiState.Idle -> FullScreenLoading()
                is UiState.Error -> FullScreenError(s.message, onRetry = { catalogViewModel.loadPackageDetail(packageId) })
                is UiState.Success -> {
                    val pkg = s.data
                    Column(Modifier.fillMaxSize()) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            NetworkImage(pkg.images.firstOrNull(), modifier = Modifier.fillMaxWidth().height(220.dp))
                            Column(Modifier.padding(20.dp)) {
                                Text(pkg.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text("${pkg.destinations.joinToString(", ")} · ${pkg.nights}N / ${pkg.days}D", color = Slate500)
                                Spacer(Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (pkg.discountPrice != null && pkg.discountPrice < pkg.price) {
                                        Text(formatInr(pkg.price), textDecoration = TextDecoration.LineThrough, color = Slate500)
                                        Spacer(Modifier.width(8.dp))
                                        Text(formatInr(pkg.discountPrice), fontWeight = FontWeight.Bold, color = Brand700, style = MaterialTheme.typography.titleLarge)
                                    } else {
                                        Text(formatInr(pkg.price), fontWeight = FontWeight.Bold, color = Brand700, style = MaterialTheme.typography.titleLarge)
                                    }
                                    Text(" / person")
                                }

                                if (pkg.description.isNotBlank()) {
                                    Spacer(Modifier.height(16.dp))
                                    Text(pkg.description, style = MaterialTheme.typography.bodyMedium)
                                }

                                if (pkg.inclusions.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Inclusions")
                                    Spacer(Modifier.height(6.dp))
                                    pkg.inclusions.forEach { inc ->
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp), tint = Brand700)
                                            Spacer(Modifier.width(6.dp))
                                            Text(inc)
                                        }
                                    }
                                }

                                if (pkg.itinerary.isNotEmpty()) {
                                    Spacer(Modifier.height(16.dp))
                                    SectionHeading("Itinerary")
                                    Spacer(Modifier.height(6.dp))
                                    pkg.itinerary.forEach { day ->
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
                                    Text(formatInr(pkg.effectivePrice), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge, color = Brand700)
                                }
                                Button(onClick = { showBookingSheet = true }) { Text("Book Now") }
                            }
                        }
                    }

                    if (showBookingSheet) {
                        PackageBookingSheet(
                            bookingType = "TourPackage",
                            refId = pkg.id,
                            unitPrice = pkg.effectivePrice,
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
fun PackageBookingSheet(
    bookingType: String,
    refId: String,
    unitPrice: Double,
    bookingViewModel: BookingViewModel,
    createState: UiState<com.uk04explore.app.data.remote.dto.Booking>,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var travelDate by remember { mutableStateOf("") }
    var travellers by remember { mutableStateOf(1) }
    val contact = rememberContactFieldsState()

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(20.dp).verticalScroll(rememberScrollState())) {
            if (createState is UiState.Success) {
                BookingSuccessCard(createState.data)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            } else {
                Text("Complete your booking", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                DateField(label = "Travel date", selectedIsoDate = travelDate, onDateSelected = { travelDate = it }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Text("Travellers", fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { if (travellers > 1) travellers-- }) { Text("-", style = MaterialTheme.typography.headlineSmall) }
                    Text("$travellers", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
                    IconButton(onClick = { travellers++ }) { Text("+", style = MaterialTheme.typography.headlineSmall) }
                }
                Spacer(Modifier.height(16.dp))
                ContactFieldsSection(contact)

                if (createState is UiState.Error) {
                    Spacer(Modifier.height(8.dp))
                    Text(createState.message, color = MaterialTheme.colorScheme.error)
                }

                Spacer(Modifier.height(16.dp))
                Text("Estimated total: ${formatInr(unitPrice * travellers)}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        bookingViewModel.createBooking(
                            CreateBookingRequest(
                                bookingType = bookingType,
                                refId = refId,
                                travelDate = travelDate,
                                travellers = List(travellers) { com.uk04explore.app.data.remote.dto.Traveller() },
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
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}
