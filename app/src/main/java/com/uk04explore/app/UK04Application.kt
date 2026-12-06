package com.uk04explore.app

import android.app.Application
import com.uk04explore.app.push.NotificationWorker
import com.uk04explore.app.push.PushManager

class UK04Application : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Notifications: background check works now; Firebase push activates once configured.
        PushManager.init(this)
        NotificationWorker.schedule(this)
    }
}
