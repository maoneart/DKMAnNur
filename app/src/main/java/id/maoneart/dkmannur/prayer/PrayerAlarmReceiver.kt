package id.maoneart.dkmannur.prayer

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import androidx.core.app.NotificationCompat
import id.maoneart.dkmannur.MainActivity
import id.maoneart.dkmannur.R
import java.util.Calendar

object PrayerAdzanPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var activeNotifId: Int = 0

    fun isDeviceSilentOrDnd(context: Context): Boolean {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        if (ringerMode != AudioManager.RINGER_MODE_NORMAL) return true

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val filter = nm?.currentInterruptionFilter ?: NotificationManager.INTERRUPTION_FILTER_ALL
        return filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
            filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
    }

    @Synchronized
    fun start(context: Context, rawResId: Int, notifId: Int = 0) {
        stop(context)
        if (isDeviceSilentOrDnd(context)) return
        val appContext = context.applicationContext
        try {
            val mp = MediaPlayer()
            val afd = appContext.resources.openRawResourceFd(rawResId) ?: return
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            activeNotifId = notifId
            mp.setOnCompletionListener {
                synchronized(this) {
                    if (mediaPlayer === it) {
                        mediaPlayer = null
                        val finishedId = activeNotifId
                        activeNotifId = 0
                        if (finishedId != 0) {
                            val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                            nm?.cancel(finishedId)
                        }
                    }
                    runCatching { it.release() }
                }
            }
            mp.prepare()
            mp.start()
            mediaPlayer = mp
        } catch (_: Exception) {
            stop(appContext)
        }
    }

    @Synchronized
    fun stop(context: Context? = null) {
        val mp = mediaPlayer
        mediaPlayer = null
        val prevNotifId = activeNotifId
        activeNotifId = 0
        if (mp != null) {
            runCatching {
                if (mp.isPlaying) mp.stop()
            }
            runCatching { mp.release() }
        }
        if (context != null && prevNotifId != 0) {
            val nm = context.applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.cancel(prevNotifId)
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
        const val ACTION_STOP_ADZAN = "id.maoneart.dkmannur.kotlin.ACTION_STOP_ADZAN"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (intent.action == ACTION_STOP_ADZAN) {
            PrayerAdzanPlayer.stop(context)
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

        val isSilent = PrayerAdzanPlayer.isDeviceSilentOrDnd(context)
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

        val willPlayAdzan = mode == PrayerNotifyMode.ADZAN && !isSilent
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_fg)
            .setContentTitle("Waktu $prayerName Telah Tiba ($prayerTime)")
            .setContentText(
                when {
                    willPlayAdzan -> "Mengumandangkan ${voice.title} • Ketuk untuk hentikan"
                    mode == PrayerNotifyMode.ADZAN -> "Mode senyap aktif — suara adzan diredam"
                    else -> "Mari tunaikan sholat $prayerName tepat waktu."
                }
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openIntent)
            .setDeleteIntent(stopIntent)

        if (willPlayAdzan) {
            builder.addAction(0, "Hentikan Adzan", stopIntent)
        }

        nm.notify(notifId, builder.build())

        if (willPlayAdzan) {
            PrayerAdzanPlayer.start(context, voice.rawResId, notifId)
        }

        PrayerAlarmScheduler.rescheduleAll(context)
    }
}
