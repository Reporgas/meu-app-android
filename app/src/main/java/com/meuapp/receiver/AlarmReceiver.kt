package com.meuapp.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

/**
 * Recebe o alarme criado pelo próprio Synapse (quando o app de relógio
 * do celular não aceita o pedido de alarme do sistema) e mostra um aviso
 * sonoro na hora. Mesmo padrão do ReminderReceiver.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val time = intent.getStringExtra(EXTRA_TIME).orEmpty()
        val label = intent.getStringExtra(EXTRA_LABEL).orEmpty()
        val id = intent.getIntExtra(EXTRA_ID, 0)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID, "Alarmes do Synapse", NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Avisos de alarmes criados no Synapse" }
        manager.createNotificationChannel(channel)
        val text = if (label.isNotBlank()) "$time — $label" else time
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Synapse — alarme")
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .build()
        manager.notify(id, notification)
    }

    companion object {
        const val EXTRA_TIME = "alarm_time"
        const val EXTRA_LABEL = "alarm_label"
        const val EXTRA_ID = "alarm_id"
        const val CHANNEL_ID = "synapse_alarms"
    }
}
