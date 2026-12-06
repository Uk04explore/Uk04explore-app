package com.uk04explore.app.data.remote

import com.uk04explore.app.data.remote.dto.*
import retrofit2.http.*

interface ApiService {

    // ---- Auth ----
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthResponse

    @GET("auth/me")
    suspend fun me(): MeResponse

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): AuthResponse

    // ---- Catalog (public reads) ----
    @GET("vehicles")
    suspend fun getVehicles(): ListResponse<Vehicle>

    @GET("routes")
    suspend fun getRoutes(): ListResponse<RouteItem>

    @GET("tour-packages")
    suspend fun getTourPackages(@Query("featured") featured: Boolean? = null): ListResponse<TourPackage>

    @GET("tour-packages/{id}")
    suspend fun getTourPackage(@Path("id") id: String): ItemResponse<TourPackage>

    @GET("religious-tours")
    suspend fun getReligiousTours(@Query("featured") featured: Boolean? = null): ListResponse<ReligiousTour>

    @GET("religious-tours/{id}")
    suspend fun getReligiousTour(@Path("id") id: String): ItemResponse<ReligiousTour>

    @GET("hotels")
    suspend fun getHotels(): ListResponse<Hotel>

    @GET("hotels/{id}")
    suspend fun getHotel(@Path("id") id: String): ItemResponse<Hotel>

    // ---- Bookings (requires auth) ----
    @POST("bookings")
    suspend fun createBooking(@Body body: CreateBookingRequest): ItemResponse<Booking>

    @GET("bookings/mine")
    suspend fun myBookings(): ListResponse<Booking>

    @PATCH("bookings/mine/{id}/cancel")
    suspend fun cancelBooking(@Path("id") id: String, @Body body: Map<String, String> = emptyMap()): ItemResponse<Booking>

    // ---- Website / app content ----
    @GET("site")
    suspend fun getSite(): ItemResponse<SiteContent>

    @GET("gallery")
    suspend fun getGallery(@Query("limit") limit: Int? = null): ListResponse<GalleryItem>

    @GET("notifications")
    suspend fun getNotifications(
        @Query("since") since: String? = null,
        @Query("limit") limit: Int? = 30,
    ): ListResponse<AppNotification>

    @POST("notifications/devices")
    suspend fun registerDevice(@Body body: DeviceTokenRequest): MessageResponse

    // ---- Plan trip / contact ----
    @POST("plan-trip")
    suspend fun submitPlanTrip(@Body body: PlanTripRequestBody): ItemResponse<Map<String, Any>>

    @POST("contact")
    suspend fun submitContact(@Body body: ContactRequestBody): ItemResponse<Map<String, Any>>
}
