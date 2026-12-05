package com.uk04explore.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.Booking
import com.uk04explore.app.ui.theme.Success

/** Shared contact-details state used by every booking form (daily service, private cab,
 * tour package, religious tour, hotel) so each screen doesn't redeclare the same three fields. */
class ContactFieldsState {
    var name: MutableState<String> = mutableStateOf("")
    var phone: MutableState<String> = mutableStateOf("")
    var email: MutableState<String> = mutableStateOf("")
    var notes: MutableState<String> = mutableStateOf("")

    val isValid: Boolean get() = name.value.isNotBlank() && phone.value.isNotBlank() && email.value.isNotBlank()
}

@Composable
fun rememberContactFieldsState() = remember { ContactFieldsState() }

@Composable
fun ContactFieldsSection(state: ContactFieldsState, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text("Contact details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = state.name.value,
            onValueChange = { state.name.value = it },
            label = { Text("Full name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.phone.value,
            onValueChange = { state.phone.value = it },
            label = { Text("Phone") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.email.value,
            onValueChange = { state.email.value = it },
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = state.notes.value,
            onValueChange = { state.notes.value = it },
            label = { Text("Notes (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
    }
}

@Composable
fun BookingSuccessCard(booking: Booking, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(56.dp))
        Spacer(Modifier.height(12.dp))
        Text("Booking confirmed!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Reference: ${booking.bookingRef}", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Text("Total amount: ${formatInr(booking.totalAmount)}", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text("Payment: ${booking.paymentStatus} · Status: ${booking.status}", style = MaterialTheme.typography.bodyMedium)
    }
}
