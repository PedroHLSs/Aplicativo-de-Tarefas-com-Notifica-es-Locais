package com.example.todoreminder.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.todoreminder.data.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Os alarmes do AlarmManager são apagados quando o aparelho é reiniciado.
 * Este receiver é chamado após o boot e reagenda todos os lembretes futuros
 * que ainda estão ativos.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        // goAsync() mantém o receiver vivo enquanto a corrotina consulta o banco.
        val pendingResult = goAsync()
        val appContext = context.applicationContext

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = TaskDatabase.getInstance(appContext).taskDao()
                val scheduler = ReminderScheduler(appContext)
                val agora = System.currentTimeMillis()

                dao.getAllTasksOnce()
                    .filter { it.reminderEnabled && it.triggerAtMillis > agora }
                    .forEach { scheduler.schedule(it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
