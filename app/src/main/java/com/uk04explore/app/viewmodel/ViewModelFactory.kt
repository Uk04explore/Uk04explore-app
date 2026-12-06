package com.uk04explore.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.uk04explore.app.AppContainer

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            AuthViewModel::class.java -> AuthViewModel(container.authRepository) as T
            CatalogViewModel::class.java -> CatalogViewModel(container.catalogRepository) as T
            BookingViewModel::class.java -> BookingViewModel(container.bookingRepository) as T
            LeadViewModel::class.java -> LeadViewModel(container.leadRepository) as T
            ContentViewModel::class.java -> ContentViewModel(container.contentRepository, container.notificationPrefs) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
        }
    }
}
