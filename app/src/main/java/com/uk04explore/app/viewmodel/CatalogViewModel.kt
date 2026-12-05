package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uk04explore.app.data.remote.dto.*
import com.uk04explore.app.data.repository.CatalogRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(private val repository: CatalogRepository) : ViewModel() {

    private val _vehicles = MutableStateFlow<UiState<List<Vehicle>>>(UiState.Idle)
    val vehicles: StateFlow<UiState<List<Vehicle>>> = _vehicles.asStateFlow()

    private val _routes = MutableStateFlow<UiState<List<RouteItem>>>(UiState.Idle)
    val routes: StateFlow<UiState<List<RouteItem>>> = _routes.asStateFlow()

    private val _packages = MutableStateFlow<UiState<List<TourPackage>>>(UiState.Idle)
    val packages: StateFlow<UiState<List<TourPackage>>> = _packages.asStateFlow()

    private val _religiousTours = MutableStateFlow<UiState<List<ReligiousTour>>>(UiState.Idle)
    val religiousTours: StateFlow<UiState<List<ReligiousTour>>> = _religiousTours.asStateFlow()

    private val _hotels = MutableStateFlow<UiState<List<Hotel>>>(UiState.Idle)
    val hotels: StateFlow<UiState<List<Hotel>>> = _hotels.asStateFlow()

    private val _packageDetail = MutableStateFlow<UiState<TourPackage>>(UiState.Idle)
    val packageDetail: StateFlow<UiState<TourPackage>> = _packageDetail.asStateFlow()

    private val _religiousTourDetail = MutableStateFlow<UiState<ReligiousTour>>(UiState.Idle)
    val religiousTourDetail: StateFlow<UiState<ReligiousTour>> = _religiousTourDetail.asStateFlow()

    private val _hotelDetail = MutableStateFlow<UiState<Hotel>>(UiState.Idle)
    val hotelDetail: StateFlow<UiState<Hotel>> = _hotelDetail.asStateFlow()

    fun loadVehicles() = load(_vehicles) { repository.vehicles() }
    fun loadRoutes() = load(_routes) { repository.routes() }
    fun loadPackages() = load(_packages) { repository.tourPackages() }
    fun loadReligiousTours() = load(_religiousTours) { repository.religiousTours() }
    fun loadHotels() = load(_hotels) { repository.hotels() }

    fun loadPackageDetail(id: String) = load(_packageDetail) { repository.tourPackage(id) }
    fun loadReligiousTourDetail(id: String) = load(_religiousTourDetail) { repository.religiousTour(id) }
    fun loadHotelDetail(id: String) = load(_hotelDetail) { repository.hotel(id) }

    private fun <T> load(target: MutableStateFlow<UiState<T>>, call: suspend () -> T) {
        target.value = UiState.Loading
        viewModelScope.launch {
            target.value = try {
                UiState.Success(call())
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }
}
