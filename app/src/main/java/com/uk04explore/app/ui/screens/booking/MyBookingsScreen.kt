package com.uk04explore.app.ui.screens.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.Booking
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.Brand700
import com.uk04explore.app.ui.theme.Danger
import com.uk04explore.app.ui.theme.Slate500
import com.uk04explore.app.ui.theme.Success
import com.uk04explore.app.ui.theme.Warning
import com.uk04explore.app.viewmodel.AuthViewModel
import com.uk04explore.app.viewmodel.BookingViewModel
import com.uk04explore.app.viewmodel.UiState

@Composable
fun MyBookingsScreen(
    authViewModel: AuthViewModel,
    bookingViewModel: BookingViewModel,
    onGoToLogin: () -> Unit,
) {
    val user by authViewModel.currentUser.collectAsState()
    val state by bookingViewModel.myBookings.collectAsState()
    val cancelState by bookingViewModel.cancelState.collectAsState()

    LaunchedEffect(user) {
        if (user != null) bookingViewModel.loadMyBookings()
    }
    LaunchedEffect(cancelState) {
        if (cancelState is UiState.Success) bookingViewModel.resetCancelState()
    }

    Box(Modifier.fillMaxSize()) {
        if (user == null) {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Login to see your bookings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("Sign in to view and manage your trips, cancel bookings, and get receipts.", color = Slate500, textAlign = TextAlign.Center)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onGoToLogin,
                    colors = ButtonDefaults.buttonColors(containerColor = Brand700),
                    modifier = Modifier.height(50.dp),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Login / Register")
                }
            }
            return@Box
        }

        when (val s = state) {
            is UiState.Loading, UiState.Idle -> FullScreenLoading()
            is UiState.Error -> FullScreenError(s.message, onRetry = { bookingViewModel.loadMyBookings() })
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyState("You haven't booked anything yet. Explore our services from Home!")
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(s.data) { booking ->
                            BookingCard(booking, onCancel = { bookingViewModel.cancelBooking(booking.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingCard(booking: Booking, onCancel: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text(booking.bookingType, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Pill(booking.status, background = statusColor(booking.status).copy(alpha = 0.15f), contentColor = statusColor(booking.status))
            }
            Spacer(Modifier.height(6.dp))
            Text("Ref: ${booking.bookingRef}", color = Slate500, style = MaterialTheme.typography.bodyMedium)
            Text("Travel date: ${booking.travelDate.take(10)}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text(formatInr(booking.totalAmount), fontWeight = FontWeight.Bold, color = Brand700)
                    Text("Payment: ${booking.paymentStatus}", style = MaterialTheme.typography.bodyMedium, color = Slate500)
                }
                if (booking.status != "Cancelled" && booking.status != "Completed") {
                    OutlinedButton(onClick = onCancel) { Text("Cancel") }
                }
            }
        }
    }
}

private fun statusColor(status: String) = when (status) {
    "Confirmed", "Completed" -> Success
    "Cancelled" -> Danger
    else -> Warning
}
