package com.uk04explore.app.ui.screens.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.ui.theme.*

data class HomeMenuItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val gradient: Pair<Color, Color>,
)

val homeMenuItems = listOf(
    HomeMenuItem("Our Fleet", "Browse vehicles", Icons.Filled.DirectionsCar, NavRoutes.FLEET, TileSkyA to TileSkyB),
    HomeMenuItem("Daily Services", "Shared seats", Icons.Filled.Schedule, NavRoutes.DAILY_SERVICES, TileEmeraldA to TileEmeraldB),
    HomeMenuItem("Tour Packages", "Multi-day trips", Icons.Filled.CardTravel, NavRoutes.TOUR_PACKAGES, TileAmberA to TileAmberB),
    HomeMenuItem("Religious Tours", "Char Dham Yatra", Icons.Filled.AccountBalance, NavRoutes.RELIGIOUS_TOURS, TilePurpleA to TilePurpleB),
    HomeMenuItem("Hotels", "Verified stays", Icons.Filled.Hotel, NavRoutes.HOTELS, TileTealA to TileTealB),
    HomeMenuItem("Plan Your Trip", "Custom itinerary", Icons.Filled.Map, NavRoutes.PLAN_TRIP, TileRoseA to TileRoseB),
    HomeMenuItem("Contact Us", "Message us", Icons.Filled.Mail, NavRoutes.CONTACT_US, Brand700 to Brand900),
)
