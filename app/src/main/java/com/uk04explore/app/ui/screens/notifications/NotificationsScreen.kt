package com.uk04explore.app.ui.screens.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.data.remote.dto.AppNotification
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.components.*
import com.uk04explore.app.ui.theme.*
import com.uk04explore.app.viewmodel.ContentViewModel
import com.uk04explore.app.viewmodel.UiState
import java.time.Duration
import java.time.Instant

private fun timeAgo(iso: String?): String = try {
    val d = Duration.between(Instant.parse(iso), Instant.now())
    when {
        d.toMinutes() < 60 -> "${d.toMinutes().coerceAtLeast(1)} min ago"
        d.toHours() < 24 -> "${d.toHours()} h ago"
        else -> "${d.toDays()} d ago"
    }
} catch (e: Exception) {
    ""
}

fun AppNotification.route(): String? = when {
    refType == "TourPackage" && !refId.isNullOrBlank() -> NavRoutes.tourPackageDetail(refId)
    refType == "ReligiousTour" && !refId.isNullOrBlank() -> NavRoutes.religiousTourDetail(refId)
    refType == "Hotel" && !refId.isNullOrBlank() -> NavRoutes.hotelDetail(refId)
    !link.isNullOrBlank() -> NavRoutes.fromWebPath(link)
    type == "new-trip" -> NavRoutes.TOUR_PACKAGES
    else -> null
}

/** New trip plans and offers published from the admin dashboard. */
@Composable
fun NotificationsScreen(contentViewModel: ContentViewModel, onNavigate: (String) -> Unit) {
    val state by contentViewModel.notifications.collectAsState()

    LaunchedEffect(Unit) { contentViewModel.loadNotifications() }
    LaunchedEffect(state) { if (state is UiState.Success) contentViewModel.markAllSeen() }

    Column(Modifier.fillMaxSize().background(Uk04Backdrop).statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Updates", color = Color.White, fontWeight = FontWeight.Black, fontSize = 26.sp)
                Text("New trips, yatras and offers", color = TextDim, fontSize = 13.sp)
            }
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(50)).background(Glass).clickableNoRipple { contentViewModel.loadNotifications() },
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Filled.Refresh, "Refresh", tint = Color.White) }
        }

        when (val s = state) {
            is UiState.Success -> if (s.data.isEmpty()) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.NotificationsActive, null, tint = Lime, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("No updates yet", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("New trip plans will show up here as soon as they're added.", color = TextDim, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(s.data, key = { it.id }) { n ->
                        val target = n.route()
                        GlassCard(Modifier.fillMaxWidth().clickableNoRipple { target?.let(onNavigate) }) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (!n.image.isNullOrBlank()) {
                                    RemoteImage(n.image, Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)))
                                } else {
                                    Box(
                                        Modifier.size(64.dp).clip(RoundedCornerShape(14.dp)).background(Lime.copy(alpha = 0.15f)).border(1.dp, Lime.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            when {
                                                n.type == "offer" -> Icons.Filled.LocalOffer
                                                n.refType == "ReligiousTour" -> Icons.Filled.TempleHindu
                                                else -> Icons.Filled.Terrain
                                            },
                                            null, tint = Lime,
                                        )
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(n.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    if (!n.body.isNullOrBlank()) Text(n.body, color = TextDim, fontSize = 13.sp, maxLines = 3)
                                    Text(timeAgo(n.createdAt), color = Lime, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Error -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(s.message, color = TextDim)
                    Spacer(Modifier.height(12.dp))
                    LimeButton("Try again") { contentViewModel.loadNotifications() }
                }
            }
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Lime) }
        }
    }
}
