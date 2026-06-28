package com.example.todoreminder.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.todoreminder.MainActivity
import com.example.todoreminder.R

/**
 * Responsável por criar o canal de notificações e por exibir o lembrete
 * com o nome da tarefa e a mensagem personalizada.
 */
class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "canal_lembretes"
        private const val CHANNEL_NAME = "Lembretes de Tarefas"
        private const val CHANNEL_DESC = "Notificações dos lembretes das suas tarefas"
    }

    /** Cria o canal de notificação (necessário a partir do Android 8.0 / API 26). */
    fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC
            enableVibration(true)
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    /**
     * Monta e exibe a notificação do lembrete.
     *
     * @param notifId  Identificador único da notificação (usamos o id da tarefa).
     * @param title    Nome da tarefa.
     * @param message  Mensagem personalizada do lembrete.
     * @param category Categoria da tarefa (exibida junto ao título).
     */
    fun showReminder(notifId: Int, title: String, message: String, category: String) {
        // No Android 13+ a notificação só aparece se a permissão foi concedida.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val contentText = if (message.isNotBlank()) message else "Está na hora de: $title"
        val contentTitle = if (category.isNotBlank()) "$category • $title" else title

        // Ao tocar na notificação, o app é aberto.
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}
