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

data class AuthResponse(val success: Boolean, val accessToken: String, val user: User)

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
