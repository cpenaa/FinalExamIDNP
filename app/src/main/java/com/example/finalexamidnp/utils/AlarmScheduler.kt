package com.example.finalexamidnp.utils

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.finalexamidnp.data.db.entities.StudentActivity
import android.os.Build;
import android.provider.Settings;

class AlarmScheduler(private val context: Context) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(activity: StudentActivity) {
        val daysInMillis = activity.reminderDaysBefore * 24 * 60 * 60 * 1000L
        val triggerTime = activity.dueDate - daysInMillis

        // LOG CRÍTICO
        android.util.Log.d("ALARM_DEBUG", "Intentando programar alarma para ID: ${activity.id}")
        android.util.Log.d("ALARM_DEBUG", "Fecha Disparo: ${java.util.Date(triggerTime)}")

        // Validación: ¿Es fecha futura?
        if (triggerTime <= System.currentTimeMillis()) {
            android.util.Log.e("ALARM_DEBUG", "ERROR: La fecha es en el pasado. No se programará.")
            return
        }

        // Validación: ¿Tenemos permiso? (Android 12+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                android.util.Log.e("ALARM_DEBUG", "ERROR: No hay permiso SCHEDULE_EXACT_ALARM")
                // Aquí deberías pedir al usuario que vaya a ajustes, pero para prueba basta saberlo.
                return
            }
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(ReminderForegroundService.EXTRA_TITLE, "Recordatorio: ${activity.title}")
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            activity.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )

        android.util.Log.d("ALARM_DEBUG", "¡ÉXITO! Alarma programada en el sistema.")
    }

    fun cancel(activity: StudentActivity) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            activity.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}