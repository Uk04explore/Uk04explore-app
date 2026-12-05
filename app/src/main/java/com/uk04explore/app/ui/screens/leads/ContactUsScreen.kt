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
import com.uk04explore.app.data.remote.dto.ContactRequestBody
import com.uk04explore.app.ui.theme.Success
import com.uk04explore.app.viewmodel.LeadViewModel
import com.uk04explore.app.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(leadViewModel: LeadViewModel, onBack: () -> Unit) {
    val state by leadViewModel.contactState.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { leadViewModel.resetContactState() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Contact Us") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            if (state is UiState.Success) {
                Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Success, modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("Message sent!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("We'll get back to you shortly.", textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = onBack) { Text("Back to Home") }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
                    Text("Have a question? Send us a message and our team will reply by email.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = message, onValueChange = { message = it }, label = { Text("Message") }, minLines = 4, modifier = Modifier.fillMaxWidth())

                    if (state is UiState.Error) {
                        Spacer(Modifier.height(8.dp))
                        Text((state as UiState.Error).message, color = MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            leadViewModel.submitContact(
                                ContactRequestBody(
                                    name = name.trim(),
                                    email = email.trim(),
                                    phone = phone.trim().ifBlank { null },
                                    subject = subject.trim().ifBlank { null },
                                    message = message.trim(),
                                ),
                            )
                        },
                        enabled = name.isNotBlank() && email.isNotBlank() && message.isNotBlank() && state !is UiState.Loading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                    ) {
                        if (state is UiState.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Send Message")
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}
