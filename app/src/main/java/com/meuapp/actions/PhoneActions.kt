package com.meuapp.actions

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.AlarmClock
import android.provider.Settings
import androidx.core.content.ContextCompat
import com.meuapp.data.ReminderStore
import com.meuapp.receiver.AlarmReceiver
import com.meuapp.receiver.ReminderReceiver
import java.util.Calendar

sealed class CallOutcome {
    object NeedsPermission : CallOutcome()
    data class Started(val text: String) : CallOutcome()
    data class Dialer(val text: String) : CallOutcome()
}

/**
 * Secondary phone actions (alarm, reminder, call).
 *
 * Calls are sensitive: the chat asks for confirmation inside the app before
 * anything is dialed, and if the call permission is not granted the app
 * falls back to opening the dialer with the number filled in.
 */
class PhoneActions(private val context: Context) {

    fun hasCallPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Cria um alarme para a hora pedida.
     *
     * Primeiro tenta abrir o app de relógio do sistema (ACTION_SET_ALARM).
     * Nem todo celular tem um app que aceita esse pedido — no Poco/HyperOS
     * nada responde, e a versão antiga engolia o erro e só dizia que não
     * conseguiu. Agora o app checa antes se alguém responde ao pedido; se
     * ninguém responder, cria o alarme dentro do Synapse com o AlarmManager
     * (o mesmo mecanismo dos lembretes, que funciona) e avisa com uma
     * notificação sonora na hora. Se até isso falhar, o erro é mostrado
     * com o motivo, em vez de uma mensagem genérica.
     */
    fun setAlarm(hour: Int, minute: Int, label: String): String {
        ensureBatteryOptimizationExemption()
        val timeText = "%02d:%02d".format(hour, minute)
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            if (label.isNotEmpty()) putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val canOpen = context.packageManager.resolveActivity(
            intent, PackageManager.MATCH_DEFAULT_ONLY
        ) != null
        if (canOpen) {
            return try {
                context.startActivity(intent)
                "Abrindo o alarme do sistema para $timeText. Confirme lá para salvar."
            } catch (e: Exception) {
                setNativeAlarm(hour, minute, label)
            }
        }
        return setNativeAlarm(hour, minute, label)
    }

    /** Alarme criado pelo próprio Synapse (notificação sonora na hora). */
    private fun setNativeAlarm(hour: Int, minute: Int, label: String): String {
        val timeText = "%02d:%02d".format(hour, minute)
        return try {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val requestCode = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                action = "com.meuapp.ACTION_ALARM"
                putExtra(AlarmReceiver.EXTRA_TIME, timeText)
                putExtra(AlarmReceiver.EXTRA_LABEL, label)
                putExtra(AlarmReceiver.EXTRA_ID, requestCode)
            }
            val pending = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val canExact = ensureExactAlarmPermission()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
            }
            ReminderStore.saveAlarm(context, timeText, label, cal.timeInMillis, requestCode)
            val labelText = if (label.isNotBlank()) " — \"$label\"" else ""
            "O app de relógio deste celular não aceitou o alarme, então criei o alarme aqui dentro: " +
                "você recebe um aviso sonoro às $timeText$labelText. Quando tocar, é só dispensar a notificação."
        } catch (e: Exception) {
            "Não consegui criar o alarme para $timeText (${e.message ?: "erro desconhecido"}). " +
                "Tente criar o alarme direto no app de Relógio do celular."
        }
    }

    fun scheduleReminder(text: String, delayMinutes: Int): String {
        val triggerAt = System.currentTimeMillis() + delayMinutes * 60_000L
        return scheduleReminderAt(text, triggerAt, "daqui a $delayMinutes minuto(s)")
    }

    fun scheduleReminderAtTime(text: String, hour: Int, minute: Int): String {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        return scheduleReminderAt(text, cal.timeInMillis, "às ${"%02d:%02d".format(hour, minute)}")
    }

    private fun scheduleReminderAt(text: String, triggerAt: Long, whenText: String): String {
        ensureBatteryOptimizationExemption()
        return try {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val requestCode = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                action = "com.meuapp.ACTION_REMINDER"
                putExtra(ReminderReceiver.EXTRA_TEXT, text.ifEmpty { "Lembrete" })
                putExtra(ReminderReceiver.EXTRA_ID, requestCode)
            }
            val pending = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val canExact = ensureExactAlarmPermission()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
            ReminderStore.saveReminder(context, text, triggerAt, requestCode)
            "Lembrete criado $whenText: \"$text\". Vou te avisar com uma notificação."
        } catch (_: Exception) {
            "Não consegui criar o lembrete. Verifique se o app pode enviar notificações."
        }
    }

    /**
     * Android 12+: sem a permissão de alarme exato, o alarme cai para
     * setAndAllowWhileIdle (impreciso, pode não tocar na hora). Abre a
     * tela de concessão uma vez e retorna false — o alarme desta vez
     * usa o fallback impreciso, mas depois de conceder o próximo já
     * usa setExactAndAllowWhileIdle.
     */
    private fun ensureExactAlarmPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (alarmManager.canScheduleExactAlarms()) return true
        return try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            false
        } catch (_: Exception) {
            false
        }
    }

    /**
     * HyperOS/MIUI pode matar o alarme em repouso se o app estiver com
     * otimização de bateria. Pede a isenção na primeira criação de
     * alarme/lembrete; a tela pode não existir em alguns aparelhos.
     */
    private fun ensureBatteryOptimizationExemption() {
        try {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
            if (!powerManager.isIgnoringBatteryOptimizations(context.packageName)) {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        } catch (_: Exception) {
            // Tela de isenção não existe neste aparelho — segue sem ela.
        }
    }

    /** Called only after the user confirmed the call inside the app. */
    fun startCall(digits: String): CallOutcome {
        val clean = digits.filter { it.isDigit() || it == '+' }
        if (!hasCallPermission()) return CallOutcome.NeedsPermission
        return try {
            val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:$clean")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            CallOutcome.Started("Ligando para $clean.")
        } catch (_: Exception) {
            openDialer(clean)
        }
    }

    fun openDialer(digits: String): CallOutcome {
        return try {
            val clean = digits.filter { it.isDigit() || it == '+' }
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            CallOutcome.Dialer("Abri o discador com o número $clean. Toque em ligar para completar.")
        } catch (_: Exception) {
            CallOutcome.Dialer("Não consegui abrir o discador.")
        }
    }
}
