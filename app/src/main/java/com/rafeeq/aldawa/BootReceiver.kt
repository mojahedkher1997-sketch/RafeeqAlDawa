package com.rafeeq.aldawa

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("rafeeq_alarms", Context.MODE_PRIVATE)
            prefs.all.forEach { (key, value) ->
                if (key.startsWith("alarm_") && value is String) {
                    val id = key.removePrefix("alarm_").toIntOrNull() ?: return@forEach
                    val parts = value.split("|")
                    if (parts.size == 4) {
                        AlarmScheduler.scheduleDailyAlarm(
                            context,
                            id,
                            parts[0],
                            parts[1],
                            parts[2].toInt(),
                            parts[3].toInt()
                        )
                    }
                }
            }
        }
    }
}
