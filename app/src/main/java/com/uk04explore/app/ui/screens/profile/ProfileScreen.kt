package com.uk04explore.app.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.uk04explore.app.R
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.components.clickableNoRipple
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.AuthViewModel
import android.content.Intent
import android.net.Uri

@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    onLoggedOut: () -> Unit,
    onGoToLogin: () -> Unit,
) {
    val user by authViewModel.currentUser.collectAsState()
    val context = LocalContext.current

    Column(
        Modifier
            .fillMaxSize()
            .background(Pine950)
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.size(60.dp).clip(CircleShape).background(Pine800),
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(user?.name ?: "Guest Explorer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(user?.email ?: "Browsing without an account", color = TextDim)
                user?.phone?.let { Text(it, color = TextDim) }
            }
        }

        Spacer(Modifier.height(32.dp))

        ProfileMenuRow(Icons.Filled.Map, "Plan Your Trip") { onNavigate(NavRoutes.PLAN_TRIP) }
        ProfileMenuRow(Icons.Filled.Collections, "About Us & Gallery") { onNavigate(NavRoutes.ABOUT) }
        ProfileMenuRow(Icons.Filled.Notifications, "Updates & Offers") { onNavigate(NavRoutes.NOTIFICATIONS) }
        ProfileMenuRow(Icons.AutoMirrored.Filled.ContactSupport, "Contact Us") { onNavigate(NavRoutes.CONTACT_US) }
        ProfileMenuRow(Icons.Filled.ChatBubble, "WhatsApp Us", iconTint = WhatsAppGreen) {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/918979836212?text=" + Uri.encode("Hi UK04 Explore, I have a travel enquiry.")))
            context.startActivity(intent)
        }

        Spacer(Modifier.weight(1f))

        if (user != null) {
            OutlinedButton(
                onClick = {
                    authViewModel.logout()
                    onLoggedOut()
                },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Logout")
            }
        } else {
            Button(
                onClick = onGoToLogin,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Pine950),
            ) {
                Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Login / Register", fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    iconTint: androidx.compose.ui.graphics.Color = Lime,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickableNoRipple(onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = iconTint)
        Spacer(Modifier.width(14.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
    }
}
