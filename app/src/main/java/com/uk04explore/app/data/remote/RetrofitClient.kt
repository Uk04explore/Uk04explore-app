package com.uk04explore.app.data.remote

import com.google.gson.Gson
import okhttp3.*
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Holds the current access token in memory so the OkHttp interceptor can read it
 * synchronously; [com.uk04explore.app.data.repository.AuthRepository] keeps this in sync
 * with the persisted copy in [com.uk04explore.app.data.local.TokenManager]. */
object SessionCache {
    @Volatile var accessToken: String? = null
}

/** A simple in-memory cookie jar so the httpOnly refresh-token cookie the backend sets on
 * login survives for the lifetime of the process (cleared on app restart, same as the token
 * refresh that then requires a fresh login). */
object InMemoryCookieJar : CookieJar {
    private val store = mutableMapOf<String, List<Cookie>>()

    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        store[url.host] = cookies
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> = store[url.host] ?: emptyList()
}

private class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request().newBuilder().apply {
            SessionCache.accessToken?.let { addHeader("Authorization", "Bearer $it") }
        }.build()
        return chain.proceed(request)
    }
}

/** On a 401, tries once to refresh the access token using the stored refresh cookie, then
 * retries the original request. Mirrors the web client's silent-refresh behaviour. */
private class TokenAuthenticator(private val baseUrl: String) : Authenticator {
    private val plainClient = OkHttpClient.Builder().cookieJar(InMemoryCookieJar).build()
    private val gson = Gson()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null // avoid infinite retry loops

        val refreshRequest = Request.Builder().url("${baseUrl}auth/refresh").post(
            ByteArray(0).toRequestBody(null)
        ).build()

        return try {
            plainClient.newCall(refreshRequest).execute().use { refreshResponse ->
                if (!refreshResponse.isSuccessful) return null
                val body = refreshResponse.body?.string() ?: return null
                val json = gson.fromJson(body, Map::class.java)
                val newToken = json["accessToken"] as? String ?: return null
                SessionCache.accessToken = newToken
                response.request.newBuilder()
                    .header("Authorization", "Bearer $newToken")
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
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val client = OkHttpClient.Builder()
            .cookieJar(InMemoryCookieJar)
            .addInterceptor(AuthInterceptor())
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(baseUrl))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
