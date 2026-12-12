package id.maoneart.dkmannur.hadith

import android.content.Context
import id.maoneart.dkmannur.quran.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

data class DailyHadith(
    val number: Int,
    val title: String,
    val arabic: String,
    val indonesia: String,
    val sourceLabel: String,
    val basedOnQuranLabel: String?
)

object DailyHadithRepository {
    private const val PREF_NAME = "dkm_hadith_prefs"
    private const val KEY_CACHE_KEY = "cache_key"
    private const val KEY_NO = "hadith_no"
    private const val KEY_TITLE = "hadith_title"
    private const val KEY_ARAB = "hadith_arab"
    private const val KEY_INDO = "hadith_indo"

    private val fallbackHadiths = listOf(
        DailyHadith(
            number = 1,
            title = "Amalan Bergantung pada Niat",
            arabic = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            indonesia = "Sesungguhnya setiap amalan tergantung pada niatnya, dan setiap orang akan mendapatkan apa yang ia niatkan.",
            sourceLabel = "HR. Bukhari & Muslim (Arba'in No. 1)",
            basedOnQuranLabel = null
        ),
        DailyHadith(
            number = 15,
            title = "Berkata Baik atau Diam",
            arabic = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            indonesia = "Barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia berkata baik atau diam.",
            sourceLabel = "HR. Bukhari & Muslim (Arba'in No. 15)",
            basedOnQuranLabel = null
        ),
        DailyHadith(
            number = 18,
            title = "Takwa & Akhlak Mulia",
            arabic = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            indonesia = "Bertakwalah kepada Allah di mana saja kamu berada, iringilah keburukan dengan kebaikan niscaya ia menghapusnya, dan pergauilah manusia dengan akhlak yang baik.",
            sourceLabel = "HR. Tirmidzi (Arba'in No. 18)",
            basedOnQuranLabel = null
        )
    )

    suspend fun getTodayHadith(context: Context, forceOffset: Int = 0): DailyHadith {
        val today = LocalDate.now()
        val bookmark = QuranRepository.getBookmark(context)
        val lastHistory = QuranRepository.getSurahHistory(context).firstOrNull()

        val surahNum = bookmark?.surahNumber ?: lastHistory?.surahNumber ?: 0
        val ayahNum = bookmark?.ayahNumber ?: lastHistory?.lastAyah ?: 0
        val surahName = bookmark?.surahName ?: lastHistory?.surahName

        val quranLabel = if (surahName != null && surahNum > 0) {
            "Disesuaikan dengan bacaan: $surahName ayat $ayahNum"
        } else {
            null
        }

        val hadithId = ((today.dayOfYear + surahNum * 7 + ayahNum + forceOffset) % 42) + 1
        val cacheKey = "${today}_$hadithId"

        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_CACHE_KEY, null) == cacheKey) {
            val cachedIndo = prefs.getString(KEY_INDO, "") ?: ""
            if (cachedIndo.isNotBlank()) {
                return DailyHadith(
                    number = prefs.getInt(KEY_NO, hadithId),
                    title = prefs.getString(KEY_TITLE, "Hadis Hari Ini") ?: "Hadis Hari Ini",
                    arabic = prefs.getString(KEY_ARAB, "") ?: "",
                    indonesia = cachedIndo,
                    sourceLabel = "Hadis Arba'in Nawawi No. $hadithId",
                    basedOnQuranLabel = quranLabel
                )
            }
        }

        return withContext(Dispatchers.IO) {
            try {
                val url = URL("https://api.myquran.com/v2/hadits/arbain/$hadithId")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "DKMAnNurApp/1.0")
                    connectTimeout = 6000
                    readTimeout = 6000
                }
                val code = conn.responseCode
                if (code == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val data = JSONObject(body).getJSONObject("data")
                    val no = data.optString("no", hadithId.toString()).toIntOrNull() ?: hadithId
                    val title = data.optString("judul", "Hadis Hari Ini").trim()
                    val arab = data.optString("arab", "").trim()
                    val indo = data.optString("indo", "").trim()
                    if (indo.isNotBlank()) {
                        prefs.edit()
                            .putString(KEY_CACHE_KEY, cacheKey)
                            .putInt(KEY_NO, no)
                            .putString(KEY_TITLE, title)
                            .putString(KEY_ARAB, arab)
                            .putString(KEY_INDO, indo)
                            .apply()
                        return@withContext DailyHadith(
                            number = no,
                            title = title,
                            arabic = arab,
                            indonesia = indo,
                            sourceLabel = "Hadis Arba'in Nawawi No. $no",
                            basedOnQuranLabel = quranLabel
                        )
                    }
                }
            } catch (_: Exception) {
            }

            val fb = fallbackHadiths[(hadithId - 1) % fallbackHadiths.size]
            fb.copy(basedOnQuranLabel = quranLabel)
        }
    }
}
