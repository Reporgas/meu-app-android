package com.meuapp.data

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.meuapp.receiver.AlarmReceiver
import com.meuapp.receiver.ReminderReceiver
import org.json.JSONArray
import org.json.JSONObject

/**
 * Persiste os alarmes e lembretes agendados pelo próprio Synapse
 * (AlarmManager) para reagendá-los depois de reiniciar o celular.
 *
 * SharedPreferences comum (não criptografado): alarme/lembrete não é
 * segredo — só texto, hora e requestCode. Alarmes do app de Relógio
 * do sistema não passam por aqui: o próprio Relógio sobrevive ao boot.
 */
object ReminderStore {

    private const val PREFS = "synapse_scheduled"
    private const val KEY_ITEMS = "items"

    data class ScheduledItem(
        val type: String, // "alarm" ou "reminder"
        val text: String, // alarme: label; lembrete: texto do lembrete
        val timeText: String, // alarme: "HH:MM"; lembrete: ""
        val triggerAt: Long,
        val requestCode: Int,
    )

    fun saveAlarm(context: Context, timeText: String, label: String, triggerAt: Long, requestCode: Int) {
        save(context, ScheduledItem("alarm", label, timeText, triggerAt, requestCode))
    }

    fun saveReminder(context: Context, text: String, triggerAt: Long, requestCode: Int) {
        save(context, ScheduledItem("reminder", text, "", triggerAt, requestCode))
    }

    private fun save(context: Context, item: ScheduledItem) {
        val items = load(context).toMutableList()
        items.removeAll { it.requestCode == item.requestCode }
        items.add(item)
        persist(context, items)
    }

    fun load(context: Context): List<ScheduledItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { i ->
                val obj = array.optJSONObject(i) ?: return@mapNotNull null
                ScheduledItem(
                    type = obj.optString("type"),
                    text = obj.optString("text"),
                    timeText = obj.optString("timeText"),
                    triggerAt = obj.optLong("triggerAt"),
                    requestCode = obj.optInt("requestCode"),
                )
            }.filter { it.type.isNotEmpty() && it.triggerAt > 0 }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persist(context: Context, items: List<ScheduledItem>) {
        val array = JSONArray()
        for (item in items) {
            array.put(JSONObject().apply {
                put("type", item.type)
                put("text", item.text)
                put("timeText", item.timeText)
                put("triggerAt", item.triggerAt)
                put("requestCode", item.requestCode)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_ITEMS, array.toString()).apply()
    }

    /** Restaura do backup e reagenda o que ainda não venceu. */
    fun restoreAll(context: Context, items: List<ScheduledItem>) {
        persist(context, items)
        rescheduleAll(context)
    }

    /** Reagenda tudo que ainda não venceu (chamado pelo BootReceiver). */
    fun rescheduleAll(context: Context) {
        val now = System.currentTimeMillis()
        val items = load(context).filter { it.triggerAt > now }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        for (item in items) {
            val pending = pendingFor(context, item) ?: continue
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, item.triggerAt, pending)
            }
        }
        // Descarta os vencidos durante o desligamento.
        persist(context, items)
    }

    private fun pendingFor(context: Context, item: ScheduledItem): PendingIntent? {
        val intent = when (item.type) {
            "alarm" -> Intent(context, AlarmReceiver::class.java).apply {
                action = "com.meuapp.ACTION_ALARM"
                putExtra(AlarmReceiver.EXTRA_TIME, item.timeText)
                putExtra(AlarmReceiver.EXTRA_LABEL, item.text)
                putExtra(AlarmReceiver.EXTRA_ID, item.requestCode)
            }
            "reminder" -> Intent(context, ReminderReceiver::class.java).apply {
                action = "com.meuapp.ACTION_REMINDER"
                putExtra(ReminderReceiver.EXTRA_TEXT, item.text.ifEmpty { "Lembrete" })
                putExtra(ReminderReceiver.EXTRA_ID, item.requestCode)
            }
            else -> return null
        }
        return PendingIntent.getBroadcast(
            context, item.requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
