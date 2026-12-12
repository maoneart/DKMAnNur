package id.maoneart.dkmannur.prayer

import android.icu.util.IslamicCalendar
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

data class PrayerTimeEntry(
    val id: String,
    val name: String,
    val hour: Int,
    val minute: Int
) {
    val formatted: String
        get() = String.format("%02d:%02d", hour, minute)

    val totalMinutes: Int
        get() = hour * 60 + minute
}

data class DailyPrayerSchedule(
    val entries: List<PrayerTimeEntry>,
    val timeZoneLabel: String
)

data class NextPrayerCountdown(
    val prayerName: String,
    val prayerTimeFormatted: String,
    val timeZoneLabel: String,
    val remainingHours: Long,
    val remainingMinutes: Long,
    val remainingSeconds: Long
) {
    val countdownFormatted: String
        get() = String.format("- %02d : %02d : %02d", remainingHours, remainingMinutes, remainingSeconds)
}

object PrayerTimeCalculator {

    private fun deg2rad(d: Double): Double = d * PI / 180.0
    private fun rad2deg(r: Double): Double = r * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(deg2rad(g)) + 0.020 * sin(deg2rad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = rad2deg(atan2(cos(deg2rad(e)) * sin(deg2rad(l)), cos(deg2rad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = rad2deg(asin(sin(deg2rad(e)) * sin(deg2rad(l))))
        return decl to eqt
    }

    private fun midDay(jd: Double, t: Double): Double {
        val (_, eqt) = sunPosition(jd + t)
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, t: Double, ccw: Boolean): Double {
        val (decl, _) = sunPosition(jd + t)
        val noon = midDay(jd, t)
        val num = -sin(deg2rad(angle)) - sin(deg2rad(decl)) * sin(deg2rad(lat))
        val den = cos(deg2rad(decl)) * cos(deg2rad(lat))
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        val d = rad2deg(acos(cosVal)) / 15.0
        return noon + if (ccw) -d else d
    }

    private fun asrTime(jd: Double, lat: Double, factor: Double, t: Double): Double {
        val (decl, _) = sunPosition(jd + t)
        val angle = -rad2deg(atan(1.0 / (factor + tan(abs(deg2rad(lat - decl))))))
        return sunAngleTime(jd, lat, angle, t, false)
    }

    private fun toHourMinute(hours: Double, addMinutes: Int = 0): Pair<Int, Int> {
        val totalMin = (fixHour(hours) * 60.0).roundToInt() + addMinutes
        val wrapped = ((totalMin % 1440) + 1440) % 1440
        return (wrapped / 60) to (wrapped % 60)
    }

    fun calculate(calendar: Calendar, lat: Double, lon: Double): DailyPrayerSchedule {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val tzHours = calendar.timeZone.getOffset(calendar.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - lon / (15.0 * 24.0)

        // Standar Kemenag RI: Subuh 20 deg, Isya 18 deg, Ashar Shafi'i (1)
        var fajr = sunAngleTime(jd, lat, 20.0, 5.0 / 24.0, true)
        var sunrise = sunAngleTime(jd, lat, 0.833, 6.0 / 24.0, true)
        var dhuhr = midDay(jd, 12.0 / 24.0)
        var asr = asrTime(jd, lat, 1.0, 13.0 / 24.0)
        var maghrib = sunAngleTime(jd, lat, 0.833, 18.0 / 24.0, false)
        var isha = sunAngleTime(jd, lat, 18.0, 18.0 / 24.0, false)

        val offset = tzHours - lon / 15.0
        fajr += offset
        sunrise += offset
        dhuhr += offset
        asr += offset
        maghrib += offset
        isha += offset

        // Tanpa ihtiyat +2m agar selaras dengan jadwal NU Online (Imsak -10m dari Subuh, Dhuha +25m dari Terbit)
        val subuhHm = toHourMinute(fajr, 0)
        val imsakHm = toHourMinute(fajr, -10)
        val terbitHm = toHourMinute(sunrise, 0)
        val dhuhaHm = toHourMinute(sunrise, 25)
        val zuhurHm = toHourMinute(dhuhr, 0)
        val asharHm = toHourMinute(asr, 0)
        val maghribHm = toHourMinute(maghrib, 0)
        val isyaHm = toHourMinute(isha, 0)

        val tzLabel = when (tzHours.roundToInt()) {
            7 -> "WIB"
            8 -> "WITA"
            9 -> "WIT"
            else -> TimeZone.getDefault().displayName
        }

        val entries = listOf(
            PrayerTimeEntry("imsak", "Imsak", imsakHm.first, imsakHm.second),
            PrayerTimeEntry("subuh", "Subuh", subuhHm.first, subuhHm.second),
            PrayerTimeEntry("terbit", "Terbit", terbitHm.first, terbitHm.second),
            PrayerTimeEntry("dhuha", "Dhuha", dhuhaHm.first, dhuhaHm.second),
            PrayerTimeEntry("zuhur", "Zuhur", zuhurHm.first, zuhurHm.second),
            PrayerTimeEntry("ashar", "Ashar", asharHm.first, asharHm.second),
            PrayerTimeEntry("maghrib", "Maghrib", maghribHm.first, maghribHm.second),
            PrayerTimeEntry("isya", "Isya'", isyaHm.first, isyaHm.second)
        )

        return DailyPrayerSchedule(entries = entries, timeZoneLabel = tzLabel)
    }

    fun getNextPrayerCountdown(now: Calendar, lat: Double, lon: Double): NextPrayerCountdown {
        val todaySchedule = calculate(now, lat, lon)
        // Wajib + Imsak/Dhuha: cari waktu sholat utama berikutnya (Subuh, Zuhur, Ashar, Maghrib, Isya)
        val mainIds = setOf("subuh", "zuhur", "ashar", "maghrib", "isya")
        val nowSec = now.get(Calendar.HOUR_OF_DAY) * 3600L +
            now.get(Calendar.MINUTE) * 60L +
            now.get(Calendar.SECOND)

        val nextToday = todaySchedule.entries
            .filter { it.id in mainIds }
            .firstOrNull { (it.hour * 3600L + it.minute * 60L) > nowSec }

        val targetEntry: PrayerTimeEntry
        val diffSeconds: Long
        val tzLabel: String

        if (nextToday != null) {
            targetEntry = nextToday
            tzLabel = todaySchedule.timeZoneLabel
            diffSeconds = (nextToday.hour * 3600L + nextToday.minute * 60L) - nowSec
        } else {
            val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val tomorrowSchedule = calculate(tomorrow, lat, lon)
            targetEntry = tomorrowSchedule.entries.first { it.id == "subuh" }
            tzLabel = tomorrowSchedule.timeZoneLabel
            diffSeconds = (86400L - nowSec) + (targetEntry.hour * 3600L + targetEntry.minute * 60L)
        }

        val h = diffSeconds / 3600L
        val m = (diffSeconds % 3600L) / 60L
        val s = diffSeconds % 60L

        return NextPrayerCountdown(
            prayerName = targetEntry.name,
            prayerTimeFormatted = targetEntry.formatted,
            timeZoneLabel = tzLabel,
            remainingHours = h,
            remainingMinutes = m,
            remainingSeconds = s
        )
    }

    fun calculateQiblaDirection(lat: Double, lon: Double): Double {
        val kaabaLat = deg2rad(21.4225)
        val kaabaLon = deg2rad(39.8262)
        val userLat = deg2rad(lat)
        val userLon = deg2rad(lon)
        val dLon = kaabaLon - userLon
        val y = sin(dLon) * cos(kaabaLat)
        val x = cos(userLat) * sin(kaabaLat) - sin(userLat) * cos(kaabaLat) * cos(dLon)
        return fixAngle(rad2deg(atan2(y, x)))
    }

    fun formatGregorianDate(cal: Calendar): String {
        val months = arrayOf(
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
        )
        return "${cal.get(Calendar.DAY_OF_MONTH)} ${months[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
    }

    fun formatHijriDate(cal: Calendar): String {
        return try {
            val islamic = IslamicCalendar()
            islamic.timeInMillis = cal.timeInMillis
            val months = arrayOf(
                "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
                "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
                "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
            )
            val d = islamic.get(IslamicCalendar.DAY_OF_MONTH)
            val m = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11)
            val y = islamic.get(IslamicCalendar.YEAR)
            "$d ${months[m]} $y"
        } catch (_: Exception) {
            ""
        }
    }
}
