package com.uk04explore.app.data.repository

import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.dto.Booking
import com.uk04explore.app.data.remote.dto.CreateBookingRequest

class BookingRepository(private val api: ApiService) {
    suspend fun create(request: CreateBookingRequest): Booking = api.createBooking(request).data
    suspend fun myBookings(): List<Booking> = api.myBookings().data
    suspend fun cancel(id: String): Booking = api.cancelBooking(id).data
}
