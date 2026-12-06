package com.uk04explore.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.theme.*

enum class MainTab(val route: String, val label: String, val icon: ImageVector) {
    HOME(NavRoutes.HOME, "Home", Icons.Filled.Home),
    BOOKINGS(NavRoutes.MY_BOOKINGS, "Bookings", Icons.Filled.EventNote),
    ABOUT(NavRoutes.ABOUT, "Gallery", Icons.Filled.Collections),
    UPDATES(NavRoutes.NOTIFICATIONS, "Updates", Icons.Filled.Notifications),
    PROFILE(NavRoutes.PROFILE, "Profile", Icons.Filled.Person),
}

/** Dark glass bottom bar from the app mockups; the selected tab sits in a lime-glow pill. */
@Composable
fun MainScaffold(
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    unreadUpdates: Int = 0,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        containerColor = Pine950,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .background(Brush.verticalGradient(listOf(Pine900, Color(0xFF03200F))))
                    .border(1.dp, GlassBorder, RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    MainTab.values().forEach { tab ->
                        val selected = currentTab == tab
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickableNoRipple { onTabSelected(tab) }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (selected) Brush.verticalGradient(listOf(Color(0xFF2E7D3F), Pine700)) else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent)))
                                    .then(if (selected) Modifier.border(1.dp, Lime.copy(alpha = 0.6f), RoundedCornerShape(50)) else Modifier)
                                    .padding(horizontal = 16.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                BadgedBox(badge = {
                                    if (tab == MainTab.UPDATES && unreadUpdates > 0) {
                                        Badge(containerColor = Color(0xFFEF4444)) { Text(if (unreadUpdates > 9) "9+" else "$unreadUpdates", fontSize = 9.sp) }
                                    }
                                }) {
                                    Icon(tab.icon, tab.label, tint = if (selected) Lime else Color.White.copy(alpha = 0.85f), modifier = Modifier.size(24.dp))
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                tab.label,
                                color = if (selected) Lime else Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        content(Modifier.padding(padding))
    }
}
