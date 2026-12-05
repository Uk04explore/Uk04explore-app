package com.uk04explore.app.data.repository

import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.dto.*

class CatalogRepository(private val api: ApiService) {
    suspend fun vehicles(): List<Vehicle> = api.getVehicles().data
    suspend fun routes(): List<RouteItem> = api.getRoutes().data
    suspend fun tourPackages(featuredOnly: Boolean = false): List<TourPackage> =
        api.getTourPackages(if (featuredOnly) true else null).data
    suspend fun tourPackage(id: String): TourPackage = api.getTourPackage(id).data
    suspend fun religiousTours(featuredOnly: Boolean = false): List<ReligiousTour> =
        api.getReligiousTours(if (featuredOnly) true else null).data
    suspend fun religiousTour(id: String): ReligiousTour = api.getReligiousTour(id).data
    suspend fun hotels(): List<Hotel> = api.getHotels().data
    suspend fun hotel(id: String): Hotel = api.getHotel(id).data
}
