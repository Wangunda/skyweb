package com.beicode.skyweb

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.beicode.skyweb.data.SessionManager
import com.beicode.skyweb.ui.navigation.SkywebNavHost
import com.beicode.skyweb.ui.theme.SkywebTheme

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        createMorningBriefNotificationChannel()
        requestNotificationPermissionIfNeeded()

        val sessionManager = SessionManager(applicationContext)
        setContent {
            SkywebTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SkywebNavHost(sessionManager = sessionManager)
                }
            }
        }
    }

    private fun createMorningBriefNotificationChannel() {
        val channel = NotificationChannel(
            getString(R.string.morning_brief_channel_id),
            getString(R.string.morning_brief_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!granted) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
