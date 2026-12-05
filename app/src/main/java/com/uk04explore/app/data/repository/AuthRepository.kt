package com.uk04explore.app.data.repository

import com.uk04explore.app.data.local.TokenManager
import com.uk04explore.app.data.remote.ApiService
import com.uk04explore.app.data.remote.SessionCache
import com.uk04explore.app.data.remote.dto.LoginRequest
import com.uk04explore.app.data.remote.dto.RegisterRequest
import com.uk04explore.app.data.remote.dto.User
import kotlinx.coroutines.flow.first

class AuthRepository(private val api: ApiService, private val tokenManager: TokenManager) {

    suspend fun restoreSession(): User? {
        val token = tokenManager.accessTokenFlow.first() ?: return null
        SessionCache.accessToken = token
        return try {
            api.me().data
        } catch (e: Exception) {
            null
        }
    }

    suspend fun login(email: String, password: String): User {
        val response = api.login(LoginRequest(email, password))
        SessionCache.accessToken = response.accessToken
        tokenManager.saveSession(response.accessToken, response.user.name, response.user.email)
        return response.user
    }

    suspend fun register(name: String, email: String, phone: String, password: String): User {
        val response = api.register(RegisterRequest(name, email, phone, password))
        SessionCache.accessToken = response.accessToken
        tokenManager.saveSession(response.accessToken, response.user.name, response.user.email)
        return response.user
    }

    suspend fun logout() {
        SessionCache.accessToken = null
        tokenManager.clearSession()
    }
}
