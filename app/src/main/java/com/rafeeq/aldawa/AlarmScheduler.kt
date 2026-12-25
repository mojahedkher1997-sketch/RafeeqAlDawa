package com.rafeeq.aldawa

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

object AlarmScheduler {

    fun scheduleDailyAlarm(
        context: Context,
        id: Int,
        name: String,
        dosageText: String,
        hour: Int,
        minute: Int
    ) {
        saveAlarmData(context, id, name, dosageText, hour, minute)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("MED_ID", id)
            putExtra("MED_NAME", name)
            putExtra("MED_DOSAGE", dosageText)
            putExtra("MED_HOUR", hour)
            putExtra("MED_MINUTE", minute)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context, id: Int) {
        val prefs = context.getSharedPreferences("RafeeqAlarms", Context.MODE_PRIVATE)
        prefs.edit().remove("alarm_$id").apply()

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun saveAlarmData(
        context: Context,
        id: Int,
        name: String,
        dosageText: String,
        hour: Int,
        minute: Int
    ) {
        val prefs = context.getSharedPreferences("RafeeqAlarms", Context.MODE_PRIVATE)
        prefs.edit().putString("alarm_$id", "$name|$dosageText|$hour|$minute").apply()
    }
}
