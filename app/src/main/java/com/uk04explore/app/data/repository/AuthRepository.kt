package com.uk04explore.app.data.repository

import com.uk04explore.app.data.local.TokenManager
import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.SessionCache
import com.uk04explore.app.data.remote.dto.AuthResponse
import com.uk04explore.app.data.remote.dto.LoginRequest
import com.uk04explore.app.data.remote.dto.RegisterRequest
import com.uk04explore.app.data.remote.dto.User
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AuthRepository(private val api: ApiService, private val tokenManager: TokenManager) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        // Persist tokens that OkHttp refreshes silently in the background.
        SessionCache.onTokensRefreshed = { access, refresh ->
            scope.launch { tokenManager.saveTokens(access, refresh) }
        }
    }

    suspend fun restoreSession(): User? {
        val token = tokenManager.getAccessToken() ?: return null
        SessionCache.accessToken = token
        SessionCache.refreshToken = tokenManager.getRefreshToken()
        return try {
            api.me().user
        } catch (e: retrofit2.HttpException) {
            if (e.code() == 401) logout()
            null
        } catch (e: Exception) {
            null // offline / server waking up: keep tokens, try again next launch
        }
    }

    private suspend fun persist(response: AuthResponse): User {
        SessionCache.accessToken = response.accessToken
        SessionCache.refreshToken = response.refreshToken
        tokenManager.saveSession(response.accessToken, response.user.name, response.user.email, response.refreshToken)
        return response.user
    }

    suspend fun login(email: String, password: String): User = persist(api.login(LoginRequest(email, password)))

    suspend fun register(name: String, email: String, phone: String, password: String): User =
        persist(api.register(RegisterRequest(name, email, phone, password)))

    suspend fun logout() {
        SessionCache.accessToken = null
        SessionCache.refreshToken = null
        tokenManager.clearSession()
    }
}
