package com.meuapp.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.meuapp.data.ReminderStore

/**
 * Depois de reiniciar o celular os alarmes do AlarmManager somem —
 * o Android não os restaura sozinho. Este receiver reagenda tudo
 * que o [ReminderStore] persistiu e ainda não venceu.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON"
        ) {
            ReminderStore.rescheduleAll(context)
        }
    }
}
