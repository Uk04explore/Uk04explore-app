package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uk04explore.app.data.remote.dto.Booking
import com.uk04explore.app.data.remote.dto.CreateBookingRequest
import com.uk04explore.app.data.repository.BookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingViewModel(private val repository: BookingRepository) : ViewModel() {

    private val _createState = MutableStateFlow<UiState<Booking>>(UiState.Idle)
    val createState: StateFlow<UiState<Booking>> = _createState.asStateFlow()

    private val _myBookings = MutableStateFlow<UiState<List<Booking>>>(UiState.Idle)
    val myBookings: StateFlow<UiState<List<Booking>>> = _myBookings.asStateFlow()

    private val _cancelState = MutableStateFlow<UiState<Booking>>(UiState.Idle)
    val cancelState: StateFlow<UiState<Booking>> = _cancelState.asStateFlow()

    fun createBooking(request: CreateBookingRequest) {
        _createState.value = UiState.Loading
        viewModelScope.launch {
            _createState.value = try {
                UiState.Success(repository.create(request))
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun resetCreateState() {
        _createState.value = UiState.Idle
    }

    fun loadMyBookings() {
        _myBookings.value = UiState.Loading
        viewModelScope.launch {
            _myBookings.value = try {
                UiState.Success(repository.myBookings())
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun cancelBooking(id: String) {
        _cancelState.value = UiState.Loading
        viewModelScope.launch {
            _cancelState.value = try {
                val cancelled = repository.cancel(id)
                loadMyBookings()
                UiState.Success(cancelled)
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun resetCancelState() {
        _cancelState.value = UiState.Idle
    }
}
