package com.meuapp

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.meuapp.ui.SynapseApp
import com.meuapp.ui.theme.SynapseTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SynapseViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* best effort */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // v1.5.5: canais de notificação criados aqui, antes de qualquer
        // receiver disparar. Os receivers também criam o próprio canal
        // ao receber — criar duas vezes é seguro, o sistema ignora.
        createNotificationChannels()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val state by viewModel.state.collectAsState()
            SynapseTheme(darkTheme = state.darkTheme) {
                SynapseApp(viewModel = viewModel)
            }
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        manager.createNotificationChannel(
            NotificationChannel(
                "synapse_alarms",
                "Alarmes do Synapse",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Avisos de alarmes criados no Synapse" }
        )
        manager.createNotificationChannel(
            NotificationChannel(
                "synapse_reminders",
                "Lembretes do Synapse",
                NotificationManager.IMPORTANCE_HIGH
            ).apply { description = "Avisos de lembretes criados no Synapse" }
        )
    }
}
