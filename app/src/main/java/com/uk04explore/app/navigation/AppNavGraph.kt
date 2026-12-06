package com.uk04explore.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.uk04explore.app.AppContainer
import com.uk04explore.app.ui.components.MainScaffold
import com.uk04explore.app.ui.components.MainTab
import com.uk04explore.app.ui.screens.auth.LoginScreen
import com.uk04explore.app.ui.screens.auth.RegisterScreen
import com.uk04explore.app.ui.screens.auth.SplashScreen
import com.uk04explore.app.ui.screens.booking.MyBookingsScreen
import com.uk04explore.app.ui.screens.booking.PrivateCabBookScreen
import com.uk04explore.app.ui.screens.booking.RouteBookScreen
import com.uk04explore.app.ui.screens.catalog.*
import com.uk04explore.app.ui.screens.home.HomeScreen
import com.uk04explore.app.ui.screens.leads.ContactUsScreen
import com.uk04explore.app.ui.screens.leads.PlanTripScreen
import com.uk04explore.app.ui.screens.profile.ProfileScreen
import com.uk04explore.app.ui.screens.about.AboutScreen
import com.uk04explore.app.ui.screens.notifications.NotificationsScreen
import com.uk04explore.app.viewmodel.*

@Composable
fun AppNavGraph(
    container: AppContainer,
    pendingRoute: String? = null,
    onPendingRouteHandled: () -> Unit = {},
) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(container)

    val authViewModel: AuthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    val catalogViewModel: CatalogViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    val bookingViewModel: BookingViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    val leadViewModel: LeadViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    val contentViewModel: ContentViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
    val unread by contentViewModel.unread.collectAsState()
    val sessionChecked by authViewModel.sessionChecked.collectAsState()

    // Opened from a phone notification → go straight to that trip (after the splash has finished).
    LaunchedEffect(pendingRoute, sessionChecked) {
        if (pendingRoute != null && sessionChecked) {
            kotlinx.coroutines.delay(600)
            navController.navigate(pendingRoute) { launchSingleTop = true }
            contentViewModel.loadNotifications()
            onPendingRouteHandled()
        }
    }

    fun goToMainTab(tab: MainTab) {
        navController.navigate(tab.route) {
            popUpTo(NavRoutes.HOME) { inclusive = false }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = NavRoutes.SPLASH) {
        composable(NavRoutes.SPLASH) {
            SplashScreen(authViewModel) { isLoggedIn ->
                val destination = if (isLoggedIn) NavRoutes.HOME else NavRoutes.LOGIN
                navController.navigate(destination) { popUpTo(NavRoutes.SPLASH) { inclusive = true } }
            }
        }

        composable(NavRoutes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoggedIn = { navController.navigate(NavRoutes.HOME) { popUpTo(NavRoutes.LOGIN) { inclusive = true } } },
                onGoToRegister = { navController.navigate(NavRoutes.REGISTER) },
                onContinueAsGuest = { navController.navigate(NavRoutes.HOME) { popUpTo(NavRoutes.LOGIN) { inclusive = true } } },
            )
        }

        composable(NavRoutes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegistered = { navController.navigate(NavRoutes.HOME) { popUpTo(NavRoutes.LOGIN) { inclusive = true } } },
                onGoToLogin = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.HOME) {
            MainScaffold(currentTab = MainTab.HOME, onTabSelected = { goToMainTab(it) }, unreadUpdates = unread) { modifier ->
                Box(modifier) {
                    HomeScreen(authViewModel = authViewModel, contentViewModel = contentViewModel, onNavigate = { navController.navigate(it) })
                }
            }
        }

        composable(NavRoutes.ABOUT) {
            MainScaffold(currentTab = MainTab.ABOUT, onTabSelected = { goToMainTab(it) }, unreadUpdates = unread) { modifier ->
                Box(modifier) { AboutScreen(contentViewModel = contentViewModel) }
            }
        }

        composable(NavRoutes.NOTIFICATIONS) {
            MainScaffold(currentTab = MainTab.UPDATES, onTabSelected = { goToMainTab(it) }, unreadUpdates = unread) { modifier ->
                Box(modifier) {
                    NotificationsScreen(contentViewModel = contentViewModel, onNavigate = { navController.navigate(it) })
                }
            }
        }

        composable(NavRoutes.MY_BOOKINGS) {
            MainScaffold(currentTab = MainTab.BOOKINGS, onTabSelected = { goToMainTab(it) }, unreadUpdates = unread) { modifier ->
                Box(modifier.background(Color(0xFF052E1A)).statusBarsPadding()) {
                    MyBookingsScreen(
                        authViewModel = authViewModel,
                        bookingViewModel = bookingViewModel,
                        onGoToLogin = { navController.navigate(NavRoutes.LOGIN) },
                    )
                }
            }
        }

        composable(NavRoutes.PROFILE) {
            MainScaffold(currentTab = MainTab.PROFILE, onTabSelected = { goToMainTab(it) }, unreadUpdates = unread) { modifier ->
                Box(modifier.background(Color(0xFF052E1A)).statusBarsPadding()) {
                    ProfileScreen(
                        authViewModel = authViewModel,
                        onNavigate = { navController.navigate(it) },
                        onLoggedOut = { navController.navigate(NavRoutes.LOGIN) { popUpTo(0) { inclusive = true } } },
                        onGoToLogin = { navController.navigate(NavRoutes.LOGIN) },
                    )
                }
            }
        }

        composable(NavRoutes.FLEET) {
            FleetScreen(
                catalogViewModel = catalogViewModel,
                onBack = { navController.popBackStack() },
                onBookVehicle = { navController.navigate(NavRoutes.privateCabBook(it)) },
            )
        }

        composable(
            NavRoutes.PRIVATE_CAB_BOOK,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val vehicleId = backStackEntry.arguments?.getString("vehicleId").orEmpty()
            PrivateCabBookScreen(
                vehicleId = vehicleId,
                catalogViewModel = catalogViewModel,
                bookingViewModel = bookingViewModel,
                onBack = { navController.popBackStack() },
                onDone = { navController.navigate(NavRoutes.MY_BOOKINGS) { popUpTo(NavRoutes.HOME) } },
            )
        }

        composable(NavRoutes.DAILY_SERVICES) {
            DailyServicesScreen(
                catalogViewModel = catalogViewModel,
                onBack = { navController.popBackStack() },
                onBookRoute = { navController.navigate(NavRoutes.routeBook(it)) },
            )
        }

        composable(
            NavRoutes.ROUTE_BOOK,
            arguments = listOf(navArgument("routeId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val routeId = backStackEntry.arguments?.getString("routeId").orEmpty()
            RouteBookScreen(
                routeId = routeId,
                catalogViewModel = catalogViewModel,
                bookingViewModel = bookingViewModel,
                onBack = { navController.popBackStack() },
                onDone = { navController.navigate(NavRoutes.MY_BOOKINGS) { popUpTo(NavRoutes.HOME) } },
            )
        }

        composable(NavRoutes.TOUR_PACKAGES) {
            TourPackagesScreen(
                catalogViewModel = catalogViewModel,
                onBack = { navController.popBackStack() },
                onOpenPackage = { navController.navigate(NavRoutes.tourPackageDetail(it)) },
            )
        }

        composable(
            NavRoutes.TOUR_PACKAGE_DETAIL,
            arguments = listOf(navArgument(NavRoutes.ARG_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(NavRoutes.ARG_ID).orEmpty()
            TourPackageDetailScreen(
                packageId = id,
                catalogViewModel = catalogViewModel,
                bookingViewModel = bookingViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.RELIGIOUS_TOURS) {
            ReligiousToursScreen(
                catalogViewModel = catalogViewModel,
                onBack = { navController.popBackStack() },
                onOpenTour = { navController.navigate(NavRoutes.religiousTourDetail(it)) },
            )
        }

        composable(
            NavRoutes.RELIGIOUS_TOUR_DETAIL,
            arguments = listOf(navArgument(NavRoutes.ARG_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(NavRoutes.ARG_ID).orEmpty()
            ReligiousTourDetailScreen(
                tourId = id,
                catalogViewModel = catalogViewModel,
                bookingViewModel = bookingViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.HOTELS) {
            HotelsScreen(
                catalogViewModel = catalogViewModel,
                onBack = { navController.popBackStack() },
                onOpenHotel = { navController.navigate(NavRoutes.hotelDetail(it)) },
            )
        }

        composable(
            NavRoutes.HOTEL_DETAIL,
            arguments = listOf(navArgument(NavRoutes.ARG_ID) { type = NavType.StringType }),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(NavRoutes.ARG_ID).orEmpty()
            HotelDetailScreen(
                hotelId = id,
                catalogViewModel = catalogViewModel,
                bookingViewModel = bookingViewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(NavRoutes.PLAN_TRIP) {
            PlanTripScreen(leadViewModel = leadViewModel, onBack = { navController.popBackStack() })
        }

        composable(NavRoutes.CONTACT_US) {
            ContactUsScreen(leadViewModel = leadViewModel, onBack = { navController.popBackStack() })
        }
    }
}
