package com.uk04explore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.uk04explore.app.navigation.AppNavGraph
import com.uk04explore.app.ui.theme.UK04ExploreTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as UK04Application).container

        setContent {
            UK04ExploreTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavGraph(container)
                }
            }
        }
    }
}
