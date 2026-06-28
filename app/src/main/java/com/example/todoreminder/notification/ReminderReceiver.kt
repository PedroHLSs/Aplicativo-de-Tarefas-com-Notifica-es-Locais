package com.example.todoreminder.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Recebe o "disparo" do AlarmManager no horário programado e exibe a
 * notificação. Funciona mesmo com o aplicativo fechado, pois o sistema
 * acorda este BroadcastReceiver.
 */
class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_MESSAGE = "extra_message"
        const val EXTRA_CATEGORY = "extra_category"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_TASK_ID, 0L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: "Lembrete"
        val message = intent.getStringExtra(EXTRA_MESSAGE) ?: ""
        val category = intent.getStringExtra(EXTRA_CATEGORY) ?: ""

        NotificationHelper(context).showReminder(
            notifId = id.toInt(),
            title = title,
            message = message,
            category = category
        )
    }
}
