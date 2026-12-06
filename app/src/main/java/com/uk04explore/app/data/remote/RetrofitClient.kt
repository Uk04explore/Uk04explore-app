package com.uk04explore.app.data.remote

import com.google.gson.Gson
import com.uk04explore.app.BuildConfig
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Holds the current tokens in memory so OkHttp can read them synchronously.
 * [com.uk04explore.app.data.repository.AuthRepository] keeps this in sync with DataStore and
 * registers [onTokensRefreshed] so silently-refreshed tokens are persisted too. */
object SessionCache {
    @Volatile var accessToken: String? = null
    @Volatile var refreshToken: String? = null
    @Volatile var onTokensRefreshed: ((access: String, refresh: String?) -> Unit)? = null
}

/** Cookie jar kept for parity with the website (the API also sets an httpOnly refresh cookie). */
object InMemoryCookieJar : CookieJar {
    private val store = mutableMapOf<String, List<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        store[url.host] = cookies
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host] ?: emptyList()
}

/** Identifies the app to the API (so it returns a refresh token in the body) and adds the bearer token. */
private class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            header("X-Client", "android")
            header("X-App-Version", BuildConfig.VERSION_NAME)
            SessionCache.accessToken?.let { header("Authorization", "Bearer $it") }
        }.build()
        return chain.proceed(request)
    }
}

/** On a 401, refreshes the access token once (using the stored refresh token, which survives app
 * restarts) and retries the original request. */
private class TokenAuthenticator(private val baseUrl: String) : Authenticator {
    private val plainClient = OkHttpClient.Builder()
        .cookieJar(InMemoryCookieJar)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()
    private val json = "application/json; charset=utf-8".toMediaType()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null // avoid infinite retry loops
        if (response.request.url.encodedPath.contains("/auth/")) return null
        val refreshToken = SessionCache.refreshToken
        if (refreshToken.isNullOrBlank() && SessionCache.accessToken.isNullOrBlank()) return null

        val body = gson.toJson(mapOf("refreshToken" to (refreshToken ?: ""))).toRequestBody(json)
        val refreshRequest = Request.Builder()
            .url("${baseUrl}auth/refresh")
            .header("X-Client", "android")
            .post(body)
            .build()

        return try {
            plainClient.newCall(refreshRequest).execute().use { refreshResponse ->
                if (!refreshResponse.isSuccessful) return null
                val raw = refreshResponse.body?.string() ?: return null
                val parsed = gson.fromJson(raw, Map::class.java)
                val newAccess = parsed["accessToken"] as? String ?: return null
                val newRefresh = parsed["refreshToken"] as? String ?: refreshToken
                SessionCache.accessToken = newAccess
                SessionCache.refreshToken = newRefresh
                SessionCache.onTokensRefreshed?.invoke(newAccess, newRefresh)
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newAccess")
                    .build()
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}

object RetrofitClient {
    @Volatile private var instance: ApiService? = null

    fun getInstance(baseUrl: String): ApiService {
        return instance ?: synchronized(this) {
            instance ?: build(baseUrl).also { instance = it }
        }
    }

    private fun build(baseUrl: String): ApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .cookieJar(InMemoryCookieJar)
            .addInterceptor(AuthInterceptor())
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(baseUrl))
            // Render's free plan sleeps when idle; the first request can take ~30-50 s to wake it.
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
