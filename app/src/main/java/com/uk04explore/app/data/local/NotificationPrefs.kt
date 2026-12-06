package com.uk04explore.app.data.local

import android.content.Context

/** Small synchronous store for notification bookkeeping (read from workers and UI alike). */
class NotificationPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("uk04_notifications", Context.MODE_PRIVATE)

    /** ISO timestamp of the newest notification the user has opened the list after. */
    var lastSeenIso: String?
        get() = prefs.getString("last_seen", null)
        set(value) = prefs.edit().putString("last_seen", value).apply()

    /** ISO timestamp of the newest notification already shown as a phone alert by the background check. */
    var lastAlertedIso: String?
        get() = prefs.getString("last_alerted", null)
        set(value) = prefs.edit().putString("last_alerted", value).apply()

    var pushTokenSent: String?
        get() = prefs.getString("push_token", null)
        set(value) = prefs.edit().putString("push_token", value).apply()

    var askedPermission: Boolean
        get() = prefs.getBoolean("asked_permission", false)
        set(value) = prefs.edit().putBoolean("asked_permission", value).apply()
}
