package com.example.todoreminder

import android.app.Application
import com.example.todoreminder.notification.NotificationHelper

/**
 * Classe Application do app. Usada para criar o canal de notificação
 * assim que o aplicativo é iniciado.
 */
class TodoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).createChannel()
    }
}
