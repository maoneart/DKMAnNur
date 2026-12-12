package id.maoneart.dkmannur.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import id.maoneart.dkmannur.MainActivity
import id.maoneart.dkmannur.R
import java.util.Calendar

object PrayerAlarmScheduler {
    fun rescheduleAll(context: Context) {
        val loc = PrayerPreferences.getLocation(context)
        val now = Calendar.getInstance()
        val today = PrayerTimeCalculator.calculate(now, loc.lat, loc.lon)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        today.entries.forEachIndexed { idx, entry ->
            val mode = PrayerPreferences.getNotifyMode(context, entry.id)
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("prayer_id", entry.id)
                putExtra("prayer_name", entry.name)
                putExtra("prayer_time", entry.formatted)
                putExtra("mode", mode.name)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                1000 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (mode == PrayerNotifyMode.OFF) {
                alarmManager.cancel(pi)
            } else {
                val target = (now.clone() as Calendar).apply {
                    set(Calendar.HOUR_OF_DAY, entry.hour)
                    set(Calendar.MINUTE, entry.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (target.timeInMillis <= System.currentTimeMillis()) {
                    target.add(Calendar.DAY_OF_MONTH, 1)
                }
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            target.timeInMillis,
                            pi
                        )
                    } else {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            target.timeInMillis,
                            pi
                        )
                    }
                } catch (_: SecurityException) {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        target.timeInMillis,
                        pi
                    )
                }
            }
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prayerName = intent.getStringExtra("prayer_name") ?: "Sholat"
        val prayerTime = intent.getStringExtra("prayer_time") ?: ""
        val modeName = intent.getStringExtra("mode") ?: PrayerNotifyMode.BELL.name
        val mode = try {
            PrayerNotifyMode.valueOf(modeName)
        } catch (_: Exception) {
            PrayerNotifyMode.BELL
        }

        if (mode == PrayerNotifyMode.OFF) return

        val voice = PrayerPreferences.getSelectedAdzanVoice(context)
        val channelId = if (mode == PrayerNotifyMode.ADZAN) {
            "dkm_adzan_${voice.id}"
        } else {
            "dkm_prayer_bell"
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                if (mode == PrayerNotifyMode.ADZAN) "Adzan (${voice.title})" else "Pengingat Waktu Sholat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi waktu sholat DKM An-Nur"
                if (mode == PrayerNotifyMode.ADZAN) {
                    val soundUri = Uri.parse("android.resource://${context.packageName}/${voice.rawResId}")
                    val audioAttr = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(soundUri, audioAttr)
                }
            }
            nm.createNotificationChannel(channel)
        }

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Waktu $prayerName Telah Tiba ($prayerTime)")
            .setContentText(
                if (mode == PrayerNotifyMode.ADZAN) {
                    "Mengumandangkan ${voice.title} • DKM An-Nur"
                } else {
                    "Mari tunaikan sholat $prayerName tepat waktu."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .build()

        nm.notify(prayerName.hashCode(), notif)

        // Play adzan preview cleanly if channel sound isn't triggered in foreground
        if (mode == PrayerNotifyMode.ADZAN) {
            try {
                val mp = MediaPlayer.create(context, voice.rawResId)
                mp?.setOnCompletionListener { it.release() }
                mp?.start()
            } catch (_: Exception) {
            }
        }

        PrayerAlarmScheduler.rescheduleAll(context)
    }
}
