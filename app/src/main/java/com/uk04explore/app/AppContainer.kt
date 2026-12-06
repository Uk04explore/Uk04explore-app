package com.uk04explore.app

import android.content.Context
import com.uk04explore.app.data.local.NotificationPrefs
import com.uk04explore.app.data.local.TokenManager
import com.uk04explore.app.data.remote.RetrofitClient
import com.uk04explore.app.data.repository.AuthRepository
import com.uk04explore.app.data.repository.BookingRepository
import com.uk04explore.app.data.repository.CatalogRepository
import com.uk04explore.app.data.repository.ContentRepository
import com.uk04explore.app.data.repository.LeadRepository

/** Minimal manual service locator (no Hilt/Dagger) - keeps the build light and dependency-free
 * while still giving every screen a single shared instance of each repository. */
class AppContainer(context: Context) {
    private val api = RetrofitClient.getInstance(BuildConfig.API_BASE_URL)
    private val tokenManager = TokenManager(context.applicationContext)

    val notificationPrefs = NotificationPrefs(context.applicationContext)
    val authRepository = AuthRepository(api, tokenManager)
    val catalogRepository = CatalogRepository(api)
    val bookingRepository = BookingRepository(api)
    val leadRepository = LeadRepository(api)
    val contentRepository = ContentRepository(api)
}
