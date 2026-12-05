package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uk04explore.app.data.remote.dto.ContactRequestBody
import com.uk04explore.app.data.remote.dto.PlanTripRequestBody
import com.uk04explore.app.data.repository.LeadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LeadViewModel(private val repository: LeadRepository) : ViewModel() {

    private val _planTripState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val planTripState: StateFlow<UiState<Unit>> = _planTripState.asStateFlow()

    private val _contactState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val contactState: StateFlow<UiState<Unit>> = _contactState.asStateFlow()

    fun submitPlanTrip(body: PlanTripRequestBody) {
        _planTripState.value = UiState.Loading
        viewModelScope.launch {
            _planTripState.value = try {
                repository.submitPlanTrip(body)
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun resetPlanTripState() {
        _planTripState.value = UiState.Idle
    }

    fun submitContact(body: ContactRequestBody) {
        _contactState.value = UiState.Loading
        viewModelScope.launch {
            _contactState.value = try {
                repository.submitContact(body)
                UiState.Success(Unit)
            } catch (e: Exception) {
                UiState.Error(e.toUserMessage())
            }
        }
    }

    fun resetContactState() {
        _contactState.value = UiState.Idle
    }
}
