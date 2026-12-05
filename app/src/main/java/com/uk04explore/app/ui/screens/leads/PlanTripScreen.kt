package com.uk04explore.app.ui.screens.leads

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.uk04explore.app.data.remote.dto.PlanTripRequestBody
import com.uk04explore.app.ui.theme.Success
import com.uk04explore.app.viewmodel.LeadViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanTripScreen(leadViewModel: LeadViewModel, onBack: () -> Unit) {
    val state by leadViewModel.planTripState.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var destinations by remember { mutableStateOf("") }
    var travellers by remember { mutableStateOf("1") }
    var budget by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { leadViewModel.resetPlanTripState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plan Your Trip") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (state is UiState.Success) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Request sent!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Our team will reach out with a custom itinerary soon.", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onBack) { Text("Back to Home") }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Text("Tell us what you have in mind and we'll craft a custom itinerary for you.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = destinations, onValueChange = { destinations = it }, label = { Text("Destinations (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    Row {
                        OutlinedTextField(
                            value = travellers,
                            onValueChange = { travellers = it.filter { c -> c.isDigit() } },
                            label = { Text("Travellers") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        OutlinedTextField(
                            value = budget,
                            onValueChange = { budget = it.filter { c -> c.isDigit() } },
                            label = { Text("Budget (₹, optional)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Tell us more (optional)") }, minLines = 3, modifier = Modifier.fillMaxWidth())

                    if (state is UiState.Error) {
                        Spacer(Modifier.height(8.dp))
                        Text((state as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            leadViewModel.submitPlanTrip(
                                PlanTripRequestBody(
                                    name = name.trim(),
                                    phone = phone.trim(),
                                    email = email.trim().ifBlank { null },
                                    destinations = destinations.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    travellers = travellers.toIntOrNull() ?: 1,
                                    budget = budget.toDoubleOrNull(),
                                    message = message.trim().ifBlank { null },
                                ),
                            )
                        },
                        enabled = name.isNotBlank() && phone.isNotBlank() && state !is UiState.Loading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        if (state is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Send Request")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
