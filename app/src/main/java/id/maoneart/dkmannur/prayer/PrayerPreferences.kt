package id.maoneart.dkmannur.prayer

import android.content.Context
import id.maoneart.dkmannur.R

enum class PrayerNotifyMode {
    ADZAN,
    BELL,
    OFF;

    fun next(): PrayerNotifyMode = when (this) {
        ADZAN -> BELL
        BELL -> OFF
        OFF -> ADZAN
    }
}

data class AdzanVoiceOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val rawResId: Int
)

data class SavedLocation(
    val lat: Double,
    val lon: Double,
    val name: String
)

object PrayerPreferences {
    private const val PREF_NAME = "dkm_prayer_prefs"
    private const val KEY_LAT = "loc_lat"
    private const val KEY_LON = "loc_lon"
    private const val KEY_LOC_NAME = "loc_name"
    private const val KEY_ADZAN_VOICE = "adzan_voice_id"

    val adzanVoices = listOf(
        AdzanVoiceOption(
            id = "makkah",
            title = "Adzan Makkah (Masjidil Haram)",
            subtitle = "Syaikh Ali Ahmad Mulla",
            rawResId = R.raw.adzan_makkah
        ),
        AdzanVoiceOption(
            id = "madinah",
            title = "Adzan Madinah (Masjid Nabawi)",
            subtitle = "Syaikh Essam Al-Bukhari",
            rawResId = R.raw.adzan_madinah
        ),
        AdzanVoiceOption(
            id = "mishary",
            title = "Adzan Mishary Rashid Alafasy",
            subtitle = "Kuwait — Melodi Klasik",
            rawResId = R.raw.adzan_mishary
        ),
        AdzanVoiceOption(
            id = "merdu",
            title = "Adzan Syahdu Nusantara",
            subtitle = "Muadzin Masjid Agung",
            rawResId = R.raw.adzan_merdu
        )
    )

    fun getLocation(context: Context): SavedLocation {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val lat = prefs.getFloat(KEY_LAT, -6.2655f).toDouble()
        val lon = prefs.getFloat(KEY_LON, 107.0928f).toDouble()
        val name = prefs.getString(KEY_LOC_NAME, "Cibuntu, Kec. Cibitung") ?: "Cibuntu, Kec. Cibitung"
        return SavedLocation(lat, lon, name)
    }

    fun saveLocation(context: Context, lat: Double, lon: Double, name: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putFloat(KEY_LAT, lat.toFloat())
            .putFloat(KEY_LON, lon.toFloat())
            .putString(KEY_LOC_NAME, name)
            .apply()
    }

    fun getNotifyMode(context: Context, prayerId: String): PrayerNotifyMode {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val defaultMode = when (prayerId) {
            "subuh", "zuhur", "ashar", "maghrib", "isya" -> PrayerNotifyMode.ADZAN
            "terbit", "dhuha" -> PrayerNotifyMode.BELL
            else -> PrayerNotifyMode.OFF
        }
        val stored = prefs.getString("notify_$prayerId", defaultMode.name)
        return try {
            PrayerNotifyMode.valueOf(stored ?: defaultMode.name)
        } catch (_: Exception) {
            defaultMode
        }
    }

    fun setNotifyMode(context: Context, prayerId: String, mode: PrayerNotifyMode) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("notify_$prayerId", mode.name)
            .apply()
    }

    fun getSelectedAdzanVoice(context: Context): AdzanVoiceOption {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val id = prefs.getString(KEY_ADZAN_VOICE, "makkah")
        return adzanVoices.find { it.id == id } ?: adzanVoices.first()
    }

    fun setSelectedAdzanVoice(context: Context, voiceId: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ADZAN_VOICE, voiceId)
            .apply()
    }
}
