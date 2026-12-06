package com.uk04explore.app.push

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.uk04explore.app.BuildConfig
import com.uk04explore.app.data.local.NotificationPrefs
import com.uk04explore.app.data.remote.RetrofitClient
import java.util.concurrent.TimeUnit

/**
 * Works TODAY without Firebase: every ~30 minutes (when online) asks the API for notifications
 * newer than the last one shown and posts them as phone alerts — so a new trip plan added from
 * the admin reaches users even before push is switched on. When Firebase is enabled this keeps
 * running as a safety net; duplicates are avoided via the last-alerted timestamp.
 */
class NotificationWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val prefs = NotificationPrefs(applicationContext)
        return try {
            val api = RetrofitClient.getInstance(BuildConfig.API_BASE_URL)
            val since = prefs.lastAlertedIso
            val items = api.getNotifications(since = since, limit = 10).data
            if (since == null) {
                // First run after install: remember where we are, don't flood with old news.
                prefs.lastAlertedIso = items.firstOrNull()?.createdAt ?: java.time.Instant.now().toString()
                return Result.success()
            }
            items.reversed().take(3).forEach {
                NotificationHelper.show(applicationContext, it.id, it.title, it.body, it.refType, it.refId)
            }
            items.firstOrNull()?.createdAt?.let { prefs.lastAlertedIso = it }
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val NAME = "uk04-new-trip-check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<NotificationWorker>(30, TimeUnit.MINUTES)
                .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(NAME, ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
