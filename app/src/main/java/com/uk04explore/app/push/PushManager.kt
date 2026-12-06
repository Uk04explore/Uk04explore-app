package com.uk04explore.app.push

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.messaging.FirebaseMessaging
import com.uk04explore.app.BuildConfig
import com.uk04explore.app.data.local.NotificationPrefs
import com.uk04explore.app.data.remote.RetrofitClient
import com.uk04explore.app.data.remote.dto.DeviceTokenRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Firebase Cloud Messaging bootstrap — DORMANT until configured.
 *
 * Turn on later in one of two ways (no Kotlin changes):
 *  A) Put the 4 values in gradle.properties: uk04.firebase.appId / apiKey / projectId / senderId
 *  B) Or drop google-services.json into app/ and apply the com.google.gms.google-services plugin.
 * Then the app subscribes to the "all" topic (what the backend sends to) and registers its token.
 */
object PushManager {
    private const val TAG = "PushManager"
    const val TOPIC_ALL = "all"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun init(context: Context) {
        NotificationHelper.ensureChannel(context)
        val app = firebaseApp(context) ?: run {
            Log.i(TAG, "Firebase not configured — using in-app + background-check notifications")
            return
        }
        try {
            val messaging = FirebaseMessaging.getInstance()
            messaging.subscribeToTopic(TOPIC_ALL)
            messaging.token.addOnSuccessListener { token -> registerToken(context, token) }
            Log.i(TAG, "FCM ready for ${app.options.projectId}")
        } catch (e: Exception) {
            Log.w(TAG, "FCM init failed: ${e.message}")
        }
    }

    private fun firebaseApp(context: Context): FirebaseApp? {
        FirebaseApp.getApps(context).firstOrNull()?.let { return it } // google-services.json route
        if (BuildConfig.FIREBASE_APP_ID.isBlank() || BuildConfig.FIREBASE_API_KEY.isBlank() || BuildConfig.FIREBASE_PROJECT_ID.isBlank()) return null
        return try {
            val options = FirebaseOptions.Builder()
                .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                .setApiKey(BuildConfig.FIREBASE_API_KEY)
                .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID)
                .build()
            FirebaseApp.initializeApp(context, options)
        } catch (e: Exception) {
            Log.w(TAG, "Firebase init failed: ${e.message}")
            null
        }
    }

    fun registerToken(context: Context, token: String) {
        val prefs = NotificationPrefs(context)
        if (prefs.pushTokenSent == token) return
        scope.launch {
            try {
                RetrofitClient.getInstance(BuildConfig.API_BASE_URL)
                    .registerDevice(DeviceTokenRequest(token = token, appVersion = BuildConfig.VERSION_NAME))
                prefs.pushTokenSent = token
            } catch (e: Exception) {
                Log.w(TAG, "Device registration failed, will retry next launch: ${e.message}")
            }
        }
    }
}
