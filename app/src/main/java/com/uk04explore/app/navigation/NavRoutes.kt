package com.uk04explore.app.navigation

object NavRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"

    const val FLEET = "fleet"
    const val PRIVATE_CAB_BOOK = "private_cab_book/{vehicleId}"
    fun privateCabBook(vehicleId: String) = "private_cab_book/$vehicleId"

    const val DAILY_SERVICES = "daily_services"
    const val ROUTE_BOOK = "route_book/{routeId}"
    fun routeBook(routeId: String) = "route_book/$routeId"

    const val TOUR_PACKAGES = "tour_packages"
    const val TOUR_PACKAGE_DETAIL = "tour_package/{id}"
    fun tourPackageDetail(id: String) = "tour_package/$id"

    const val RELIGIOUS_TOURS = "religious_tours"
    const val RELIGIOUS_TOUR_DETAIL = "religious_tour/{id}"
    fun religiousTourDetail(id: String) = "religious_tour/$id"

    const val HOTELS = "hotels"
    const val HOTEL_DETAIL = "hotel/{id}"
    fun hotelDetail(id: String) = "hotel/$id"

    const val MY_BOOKINGS = "my_bookings"
    const val PROFILE = "profile"
    const val PLAN_TRIP = "plan_trip"
    const val CONTACT_US = "contact_us"

    const val ABOUT = "about"
    const val NOTIFICATIONS = "notifications"

    const val ARG_ID = "id"

    /** Maps a website path from Admin content (hero button links etc.) to an in-app route. */
    fun fromWebPath(path: String?): String? {
        val p = path?.trim()?.removePrefix("https://uk04explore.com")?.substringBefore('?')?.trimEnd('/') ?: return null
        val parts = p.trim('/').split('/')
        return when (parts.firstOrNull()) {
            "daily-services" -> DAILY_SERVICES
            "fleet", "private-cab", "rentals" -> FLEET
            "tour-packages" -> parts.getOrNull(1)?.let { tourPackageDetail(it) } ?: TOUR_PACKAGES
            "religious-tours" -> parts.getOrNull(1)?.let { religiousTourDetail(it) } ?: RELIGIOUS_TOURS
            "hotels" -> parts.getOrNull(1)?.let { hotelDetail(it) } ?: HOTELS
            "plan-your-trip" -> PLAN_TRIP
            "contact" -> CONTACT_US
            "about" -> ABOUT
            "account", "login" -> PROFILE
            "" -> HOME
            else -> null
        }
    }
}
