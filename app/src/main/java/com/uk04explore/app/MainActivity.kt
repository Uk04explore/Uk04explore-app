package com.uk04explore.app

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import com.uk04explore.app.navigation.AppNavGraph
import com.uk04explore.app.navigation.NavRoutes
import com.uk04explore.app.push.NotificationHelper
import com.uk04explore.app.ui.theme.UK04ExploreTheme

class MainActivity : ComponentActivity() {

    /** Route to open after a notification tap (consumed by the nav graph). */
    private val pendingRoute = mutableStateOf<String?>(null)

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* user's choice is respected */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as UK04Application).container
        pendingRoute.value = routeFrom(intent)
        askNotificationPermissionOnce(container)

        setContent {
            UK04ExploreTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavGraph(
                        container = container,
                        pendingRoute = pendingRoute.value,
                        onPendingRouteHandled = { pendingRoute.value = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        routeFrom(intent)?.let { pendingRoute.value = it }
    }

    private fun routeFrom(intent: Intent?): String? {
        if (intent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_NOTIFICATIONS, false) != true) return null
        val type = intent.getStringExtra(NotificationHelper.EXTRA_REF_TYPE).orEmpty()
        val id = intent.getStringExtra(NotificationHelper.EXTRA_REF_ID).orEmpty()
        return when {
            type == "TourPackage" && id.isNotBlank() -> NavRoutes.tourPackageDetail(id)
            type == "ReligiousTour" && id.isNotBlank() -> NavRoutes.religiousTourDetail(id)
            type == "Hotel" && id.isNotBlank() -> NavRoutes.hotelDetail(id)
            else -> NavRoutes.NOTIFICATIONS
        }
    }

    private fun askNotificationPermissionOnce(container: AppContainer) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        if (NotificationHelper.canPost(this) || container.notificationPrefs.askedPermission) return
        container.notificationPrefs.askedPermission = true
        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
