package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.uk04explore.app.data.remote.dto.User
import com.uk04explore.app.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _sessionChecked = MutableStateFlow(false)
    val sessionChecked: StateFlow<Boolean> = _sessionChecked.asStateFlow()

    private val _authState = MutableStateFlow<UiState<User>>(UiState.Idle)
    val authState: StateFlow<UiState<User>> = _authState.asStateFlow()

    init {
        viewModelScope.launch {
            _currentUser.value = repository.restoreSession()
            _sessionChecked.value = true
        }
    }

    fun login(email: String, password: String) {
        _authState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val user = repository.login(email, password)
                _currentUser.value = user
                _authState.value = UiState.Success(user)
            } catch (e: Exception) {
                _authState.value = UiState.Error(e.toUserMessage())
            }
        }
    }

    fun register(name: String, email: String, phone: String, password: String) {
        _authState.value = UiState.Loading
        viewModelScope.launch {
            try {
                val user = repository.register(name, email, phone, password)
                _currentUser.value = user
                _authState.value = UiState.Success(user)
            } catch (e: Exception) {
                _authState.value = UiState.Error(e.toUserMessage())
            }
        }
    }

    fun resetAuthState() {
        _authState.value = UiState.Idle
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentUser.value = null
        }
    }
}
