package com.uk04explore.app.data.remote.dto

import com.google.gson.annotations.SerializedName

// ---------- Generic wrappers ----------
data class ListResponse<T>(val success: Boolean, val count: Int, val data: List<T>)
data class ItemResponse<T>(val success: Boolean, val data: T)
data class MessageResponse(val success: Boolean, val message: String? = null)

// ---------- Auth ----------
data class User(
    @SerializedName("_id") val id: String,
    val name: String,
    val email: String,
    val phone: String? = null,
)

data class AuthResponse(
    val success: Boolean,
    val accessToken: String,
    // Only returned to native apps (X-Client: android) so the session survives app restarts.
    val refreshToken: String? = null,
    val user: User,
)

/** GET /auth/me responds with { success, user } (not "data"). */
data class MeResponse(val success: Boolean, val user: User?)

data class RefreshRequest(val refreshToken: String)

data class RegisterRequest(val name: String, val email: String, val phone: String, val password: String)
data class LoginRequest(val email: String, val password: String)

// ---------- Catalog ----------
data class Vehicle(
    @SerializedName("_id") val id: String,
    val name: String,
    val type: String,
    val seatingCapacity: Int,
    val images: List<String> = emptyList(),
    val pricePerKm: Double = 0.0,
    val pricePerDay: Double = 0.0,
    val features: List<String> = emptyList(),
    val description: String = "",
)

data class RouteItem(
    @SerializedName("_id") val id: String,
    val from: String,
    val to: String,
    val departureTime: String,
    val serviceType: String,
    val vehicle: Vehicle? = null,
    val totalSeats: Int,
    val pricePerSeat: Double,
    val distanceKm: Double? = null,
    val durationHrs: Double? = null,
)

data class ItineraryDay(val day: Int, val title: String, val description: String = "")

data class TourPackage(
    @SerializedName("_id") val id: String,
    val title: String,
    val category: String = "",
    val images: List<String> = emptyList(),
    val nights: Int,
    val days: Int,
    val price: Double,
    val discountPrice: Double? = null,
    val destinations: List<String> = emptyList(),
    val inclusions: List<String> = emptyList(),
    val exclusions: List<String> = emptyList(),
    val itinerary: List<ItineraryDay> = emptyList(),
    val description: String = "",
    val isFeatured: Boolean = false,
) {
    val effectivePrice: Double get() = discountPrice ?: price
}

data class ReligiousTour(
    @SerializedName("_id") val id: String,
    val title: String,
    val images: List<String> = emptyList(),
    val temples: List<String> = emptyList(),
    val nights: Int,
    val days: Int,
    val price: Double,
    val discountPrice: Double? = null,
    val inclusions: List<String> = emptyList(),
    val itinerary: List<ItineraryDay> = emptyList(),
    val description: String = "",
    val isFeatured: Boolean = false,
) {
    val effectivePrice: Double get() = discountPrice ?: price
}

data class RoomType(val name: String, val pricePerNight: Double, val capacity: Int)

data class Hotel(
    @SerializedName("_id") val id: String,
    val name: String,
    val location: String,
    val images: List<String> = emptyList(),
    val pricePerNight: Double,
    val rating: Double = 4.0,
    val amenities: List<String> = emptyList(),
    val roomTypes: List<RoomType> = emptyList(),
    val description: String = "",
)

// ---------- Bookings ----------
data class Traveller(val name: String? = null, val age: Int? = null, val gender: String? = null)

data class CreateBookingRequest(
    val bookingType: String,
    val refId: String? = null,
    val vehicle: String? = null,
    val travelDate: String,
    val returnDate: String? = null,
    val tripType: String? = null,
    val seats: Int? = null,
    val nights: Int? = null,
    val roomType: String? = null,
    val travellers: List<Traveller>? = null,
    val pickupLocation: String? = null,
    val dropLocation: String? = null,
    val contactName: String,
    val contactPhone: String,
    val contactEmail: String,
    val notes: String? = null,
)

data class Booking(
    @SerializedName("_id") val id: String,
    val bookingRef: String,
    val bookingType: String,
    val travelDate: String,
    val totalAmount: Double,
    val amountPaid: Double = 0.0,
    val paymentStatus: String,
    val paymentMethod: String,
    val status: String,
    val contactName: String,
    val contactPhone: String,
    val contactEmail: String,
    val createdAt: String,
)

// ---------- Plan trip / contact ----------
data class PlanTripRequestBody(
    val name: String,
    val phone: String,
    val email: String? = null,
    val destinations: List<String> = emptyList(),
    val travellers: Int = 1,
    val budget: Double? = null,
    val message: String? = null,
)

data class ContactRequestBody(
    val name: String,
    val email: String,
    val phone: String? = null,
    val subject: String? = null,
    val message: String,
)

// ---------- Website / app content (Admin → Website & App Content) ----------
data class HeroSlide(
    @SerializedName("_id") val id: String? = null,
    val kind: String = "image", // scene-mountain | scene-temple | image
    val image: String? = null,
    val eyebrow: String? = null,
    val title: String? = null,
    val highlight: String? = null,
    val subtitle: String? = null,
    val ctaLabel: String? = null,
    val ctaLink: String? = null,
)

data class SiteStat(val icon: String = "star", val value: Double = 0.0, val suffix: String? = null, val label: String = "")

data class Founder(
    @SerializedName("_id") val id: String? = null,
    val name: String = "",
    val role: String? = "Founder",
    val bio: String? = null,
    val photo: String? = null,
    val phone: String? = null,
    val instagram: String? = null,
)

data class Testimonial(val name: String = "", val place: String? = null, val text: String = "", val rating: Int? = 5)

data class Destination(val name: String = "", val location: String? = null, val image: String? = null)

data class SiteBrand(val name: String? = "UK04 Explore", val tagline: String? = null)

data class SiteAbout(
    val heading: String? = null,
    val intro: String? = null,
    val story: String? = null,
    val mission: String? = null,
    val coverImage: String? = null,
)

data class SiteContact(
    val phone: String? = null,
    val whatsapp: String? = null,
    val email: String? = null,
    val address: String? = null,
    val mapLink: String? = null,
    val instagram: String? = null,
    val facebook: String? = null,
    val youtube: String? = null,
)

data class SiteContent(
    val brand: SiteBrand? = null,
    val heroSlides: List<HeroSlide>? = null,
    val heroIntervalMs: Long? = null,
    val stats: List<SiteStat>? = null,
    val about: SiteAbout? = null,
    val founders: List<Founder>? = null,
    val testimonials: List<Testimonial>? = null,
    val destinations: List<Destination>? = null,
    val contact: SiteContact? = null,
)

data class GalleryItem(
    @SerializedName("_id") val id: String,
    val image: String,
    val caption: String? = null,
    val location: String? = null,
    val category: String? = null,
)

data class AppNotification(
    @SerializedName("_id") val id: String,
    val title: String,
    val body: String? = null,
    val image: String? = null,
    val type: String? = null,
    val refType: String? = null,
    val refId: String? = null,
    val link: String? = null,
    val createdAt: String? = null,
)

data class DeviceTokenRequest(val token: String, val platform: String = "android", val appVersion: String? = null)
