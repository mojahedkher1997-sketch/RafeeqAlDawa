package com.rafeeq.aldawa

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import java.util.Locale

class AlarmReceiver : BroadcastReceiver() {

    companion object {
        private var tts: TextToSpeech? = null
    }

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("MED_ID", 0)
        val medName = intent.getStringExtra("MED_NAME") ?: "الدواء"
        val medDosage = intent.getStringExtra("MED_DOSAGE") ?: ""
        val hour = intent.getIntExtra("MED_HOUR", 8)
        val minute = intent.getIntExtra("MED_MINUTE", 0)

        AlarmScheduler.scheduleDailyAlarm(context, id, medName, medDosage, hour, minute)

        showNotification(context, id, medName, medDosage)
        speakMedicineName(context.applicationContext, medName, medDosage)
    }

    private fun showNotification(context: Context, id: Int, name: String, dosage: String) {
        val channelId = "rafeeq_aldawa_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "تنبيهات الأدوية",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات صوتية ونصية لمواعيد الأدوية"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            id,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("موعد دواء: $name")
            .setContentText("الجرعة المحددة: $dosage")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        manager.notify(id, notification)
    }

    private fun speakMedicineName(context: Context, name: String, dosage: String) {
        val textToSpeak = "حان الآن موعد دواء $name، الجرعة $dosage"
        tts?.shutdown()
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("ar")
                tts?.setSpeechRate(0.9f)
                tts?.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "MED_TTS")
            }
        }
    }
}
