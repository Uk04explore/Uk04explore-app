package com.uk04explore.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "uk04_prefs")

/** Persists the customer's tokens and basic profile across app restarts. */
class TokenManager(private val context: Context) {

    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_NAME = stringPreferencesKey("user_name")
        private val USER_EMAIL = stringPreferencesKey("user_email")
    }

    val accessTokenFlow: Flow<String?> = context.dataStore.data.map { it[ACCESS_TOKEN] }

    suspend fun getAccessToken(): String? = context.dataStore.data.first()[ACCESS_TOKEN]

    suspend fun getRefreshToken(): String? = context.dataStore.data.first()[REFRESH_TOKEN]

    suspend fun saveSession(token: String, name: String, email: String, refreshToken: String? = null) {
        context.dataStore.edit {
            it[ACCESS_TOKEN] = token
            it[USER_NAME] = name
            it[USER_EMAIL] = email
            if (!refreshToken.isNullOrBlank()) it[REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveTokens(access: String, refresh: String?) {
        context.dataStore.edit {
            it[ACCESS_TOKEN] = access
            if (!refresh.isNullOrBlank()) it[REFRESH_TOKEN] = refresh
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(ACCESS_TOKEN)
            it.remove(REFRESH_TOKEN)
            it.remove(USER_NAME)
            it.remove(USER_EMAIL)
        }
    }
}
