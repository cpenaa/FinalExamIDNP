package com.example.finalexamidnp.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        android.util.Log.d("ALARM_DEBUG", "¡RECEIVER RECIBIÓ LA SEÑAL!")

        val title = intent.getStringExtra(ReminderForegroundService.EXTRA_TITLE) ?: "Recordatorio"
        val serviceIntent = Intent(context, ReminderForegroundService::class.java).apply {
            putExtra(ReminderForegroundService.EXTRA_TITLE, title)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}