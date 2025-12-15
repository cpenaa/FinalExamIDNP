package com.example.finalexamidnp.utils

// --- ReminderService.kt ---
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat

class ReminderForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "student_reminders_channel"
        const val EXTRA_TITLE = "extra_title"
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "Tienes una actividad pendiente"

        createNotificationChannel()

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Recordatorio de Estudio")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Usar icono propio
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        // Iniciar en primer plano (requiere permiso en AndroidManifest)
        startForeground(1, notification)

        // Detener el servicio después de mostrarla (lógica simple para el ejemplo)
        // En un caso real, esto podría mantenerse vivo si está reproduciendo sonido o tracking.
        return START_NOT_STICKY
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Recordatorios de Actividades",
            NotificationManager.IMPORTANCE_HIGH
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }
}