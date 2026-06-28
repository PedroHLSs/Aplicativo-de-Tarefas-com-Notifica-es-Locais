package com.example.todoreminder.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.todoreminder.data.Task

/**
 * Agenda e cancela os lembretes usando o AlarmManager.
 *
 * Usamos setExactAndAllowWhileIdle() para que a notificação seja disparada no
 * horário exato, mesmo que o aparelho esteja em modo de economia (Doze) ou
 * com o aplicativo fechado.
 */
class ReminderScheduler(private val context: Context) {

    private val alarmManager =
        context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    /** Agenda o lembrete da tarefa. Ignora horários no passado. */
    fun schedule(task: Task) {
        if (task.triggerAtMillis <= System.currentTimeMillis()) return

        val pendingIntent = buildPendingIntent(task)

        // A partir do Android 12 (S) é preciso checar a permissão de alarme exato.
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                task.triggerAtMillis,
                pendingIntent
            )
        } else {
            // Fallback: se o usuário não concedeu a permissão de alarme exato,
            // agendamos de forma aproximada para não perder o lembrete.
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                task.triggerAtMillis,
                pendingIntent
            )
        }
    }

    /** Cancela o lembrete agendado de uma tarefa. */
    fun cancel(task: Task) {
        alarmManager.cancel(buildPendingIntent(task))
    }

    private fun buildPendingIntent(task: Task): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TASK_ID, task.id)
            putExtra(ReminderReceiver.EXTRA_TITLE, task.title)
            putExtra(ReminderReceiver.EXTRA_MESSAGE, task.message)
            putExtra(ReminderReceiver.EXTRA_CATEGORY, task.category)
        }
        // O id da tarefa vira o requestCode, garantindo um PendingIntent único por tarefa.
        return PendingIntent.getBroadcast(
            context,
            task.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
