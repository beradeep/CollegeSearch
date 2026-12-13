package com.bera.josaahelpertool

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.bera.josaahelpertool.navigation.Navigation
import com.bera.josaahelpertool.network.connectivity.ConnectivityObserver
import com.bera.josaahelpertool.network.connectivity.ConnectivityStatus
import com.bera.josaahelpertool.screens.home.NetworkErrorScreen
import com.bera.josaahelpertool.ui.theme.CollegeSearchTheme
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var connectivityObserver: ConnectivityObserver

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            CollegeSearchTheme {

                val status by connectivityObserver.observe()
                    .collectAsState(initial = ConnectivityStatus.Unknown)
                // Re-check only when connectivity changes, not on every recomposition.
                val hasHttpCache = remember(status) {
                    File(applicationContext.cacheDir, "http-cache").exists()
                }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    when {
                        // No status yet on cold start: show nothing (the window
                        // background matches the surface) instead of flashing the
                        // error screen or creating/disposing Navigation().
                        status == ConnectivityStatus.Unknown -> Unit
                        status == ConnectivityStatus.Available || hasHttpCache -> Navigation()
                        else -> NetworkErrorScreen(isVisible = true)
                    }
                }
            }
        }
    }
}
fun Activity.openAppSettings() {
    Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null)
    ).also(::startActivity)
}