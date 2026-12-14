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
import android.os.Build
import androidx.core.app.NotificationCompat
import id.maoneart.dkmannur.MainActivity
import id.maoneart.dkmannur.R
import java.util.Calendar

object PrayerAdzanPlayer {
    private var mediaPlayer: MediaPlayer? = null

    @Synchronized
    fun start(context: Context, rawResId: Int) {
        stop()
        try {
            val mp = MediaPlayer()
            val afd = context.resources.openRawResourceFd(rawResId) ?: return
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnCompletionListener {
                synchronized(this) {
                    if (mediaPlayer === it) mediaPlayer = null
                    runCatching { it.release() }
                }
            }
            mp.prepare()
            mp.start()
            mediaPlayer = mp
        } catch (_: Exception) {
            stop()
        }
    }

    @Synchronized
    fun stop() {
        val mp = mediaPlayer
        mediaPlayer = null
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
    }
}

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
    companion object {
        const val ACTION_STOP_ADZAN = "id.maoneart.dkmannur.ACTION_STOP_ADZAN"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (intent.action == ACTION_STOP_ADZAN) {
            PrayerAdzanPlayer.stop()
            val notifId = intent.getIntExtra("notif_id", 0)
            if (notifId != 0) nm.cancel(notifId) else nm.cancelAll()
            return
        }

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
            "dkm_adzan_player_v2"
        } else {
            "dkm_prayer_bell"
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                if (mode == PrayerNotifyMode.ADZAN) "Adzan (${voice.title})" else "Pengingat Waktu Sholat",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi waktu sholat DKM An-Nur"
                if (mode == PrayerNotifyMode.ADZAN) {
                    setSound(null, null)
                }
            }
            nm.createNotificationChannel(channel)
        }

        val notifId = prayerName.hashCode()
        val openIntent = PendingIntent.getActivity(
            context,
            notifId,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("stop_adzan", true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            notifId + 1,
            Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_STOP_ADZAN
                putExtra("notif_id", notifId)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Waktu $prayerName Telah Tiba ($prayerTime)")
            .setContentText(
                if (mode == PrayerNotifyMode.ADZAN) {
                    "Mengumandangkan ${voice.title} • Ketuk untuk hentikan"
                } else {
                    "Mari tunaikan sholat $prayerName tepat waktu."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .setDeleteIntent(stopIntent)

        if (mode == PrayerNotifyMode.ADZAN) {
            builder.addAction(0, "Hentikan Adzan", stopIntent)
        }

        nm.notify(notifId, builder.build())

        if (mode == PrayerNotifyMode.ADZAN) {
            PrayerAdzanPlayer.start(context, voice.rawResId)
        }

        PrayerAlarmScheduler.rescheduleAll(context)
    }
}
