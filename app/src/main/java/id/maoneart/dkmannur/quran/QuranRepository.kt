package id.maoneart.dkmannur.quran

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class AyahData(
    val number: Int,
    val arabic: String,
    val latin: String,
    val indonesia: String
)

data class SurahData(
    val number: Int,
    val arabicName: String,
    val latinName: String,
    val ayahCount: Int,
    val revelationPlace: String,
    val meaning: String,
    val ayahs: List<AyahData>
)

data class JuzAyahItem(
    val surahNumber: Int,
    val surahName: String,
    val surahArabicName: String,
    val isSurahStart: Boolean,
    val ayah: AyahData
)

data class JuzData(
    val number: Int,
    val startLabel: String,
    val endLabel: String,
    val ayahs: List<JuzAyahItem>
)

data class QuranBookmark(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int
)

data class SurahHistoryItem(
    val surahNumber: Int,
    val surahName: String,
    val arabicName: String,
    val lastAyah: Int,
    val updatedAt: Long
)

object QuranRepository {
    private var cachedSurahs: List<SurahData>? = null
    private var cachedJuzList: List<JuzData>? = null

    // Standar awal 30 Juz Mushaf Utsmani / Kemenag RI (surah, ayah)
    private val juzStarts = listOf(
        1 to 1,    // Juz 1
        2 to 142,  // Juz 2
        2 to 253,  // Juz 3
        3 to 93,   // Juz 4
        4 to 24,   // Juz 5
        4 to 148,  // Juz 6
        5 to 82,   // Juz 7
        6 to 111,  // Juz 8
        7 to 88,   // Juz 9
        8 to 41,   // Juz 10
        9 to 93,   // Juz 11
        11 to 6,   // Juz 12
        12 to 53,  // Juz 13
        15 to 1,   // Juz 14
        17 to 1,   // Juz 15
        18 to 75,  // Juz 16
        21 to 1,   // Juz 17
        23 to 1,   // Juz 18
        25 to 21,  // Juz 19
        27 to 56,  // Juz 20
        29 to 46,  // Juz 21
        33 to 31,  // Juz 22
        36 to 28,  // Juz 23
        39 to 32,  // Juz 24
        41 to 47,  // Juz 25
        46 to 1,   // Juz 26
        51 to 31,  // Juz 27
        58 to 1,   // Juz 28
        67 to 1,   // Juz 29
        78 to 1    // Juz 30
    )

    suspend fun loadAllSurahs(context: Context): List<SurahData> {
        cachedSurahs?.let { return it }
        return withContext(Dispatchers.IO) {
            val jsonString = context.assets.open("quran_data.json")
                .bufferedReader()
                .use { it.readText() }
            val arr = JSONArray(jsonString)
            val list = ArrayList<SurahData>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val ayArr = obj.getJSONArray("ay")
                val ayList = ArrayList<AyahData>(ayArr.length())
                for (j in 0 until ayArr.length()) {
                    val ayObj = ayArr.getJSONObject(j)
                    ayList.add(
                        AyahData(
                            number = ayObj.getInt("n"),
                            arabic = ayObj.getString("ar"),
                            latin = ayObj.getString("lt"),
                            indonesia = ayObj.getString("id")
                        )
                    )
                }
                list.add(
                    SurahData(
                        number = obj.getInt("n"),
                        arabicName = obj.getString("ar"),
                        latinName = obj.getString("nm"),
                        ayahCount = obj.getInt("c"),
                        revelationPlace = obj.getString("tp"),
                        meaning = obj.getString("ar_i"),
                        ayahs = ayList
                    )
                )
            }
            cachedSurahs = list
            list
        }
    }

    suspend fun loadAllJuz(context: Context): List<JuzData> {
        cachedJuzList?.let { return it }
        val surahs = loadAllSurahs(context)
        return withContext(Dispatchers.Default) {
            // Flatten all ayahs with surah metadata
            val flat = ArrayList<JuzAyahItem>(6300)
            for (s in surahs) {
                for (a in s.ayahs) {
                    flat.add(
                        JuzAyahItem(
                            surahNumber = s.number,
                            surahName = s.latinName,
                            surahArabicName = s.arabicName,
                            isSurahStart = a.number == 1,
                            ayah = a
                        )
                    )
                }
            }

            // Find index of each Juz start
            val startIndices = juzStarts.map { (sNum, aNum) ->
                flat.indexOfFirst { it.surahNumber == sNum && it.ayah.number == aNum }
                    .coerceAtLeast(0)
            }

            val juzList = ArrayList<JuzData>(30)
            for (i in startIndices.indices) {
                val from = startIndices[i]
                val to = if (i + 1 < startIndices.size) startIndices[i + 1] else flat.size
                val slice = flat.subList(from, to)
                val first = slice.first()
                val last = slice.last()
                juzList.add(
                    JuzData(
                        number = i + 1,
                        startLabel = "${first.surahName} : ${first.ayah.number}",
                        endLabel = "${last.surahName} : ${last.ayah.number}",
                        ayahs = slice
                    )
                )
            }
            cachedJuzList = juzList
            juzList
        }
    }

    private const val PREF_NAME = "dkm_quran_prefs"
    private const val KEY_SURAH_NUM = "bm_surah_num"
    private const val KEY_SURAH_NAME = "bm_surah_name"
    private const val KEY_AYAH_NUM = "bm_ayah_num"
    private const val KEY_HISTORY = "surah_read_history"

    fun getBookmark(context: Context): QuranBookmark? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val surahNum = prefs.getInt(KEY_SURAH_NUM, -1)
        if (surahNum <= 0) return null
        return QuranBookmark(
            surahNumber = surahNum,
            surahName = prefs.getString(KEY_SURAH_NAME, "") ?: "",
            ayahNumber = prefs.getInt(KEY_AYAH_NUM, 1)
        )
    }

    fun saveBookmark(context: Context, surahNumber: Int, surahName: String, ayahNumber: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_SURAH_NUM, surahNumber)
            .putString(KEY_SURAH_NAME, surahName)
            .putInt(KEY_AYAH_NUM, ayahNumber)
            .apply()
    }

    fun getSurahHistory(context: Context): List<SurahHistoryItem> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<SurahHistoryItem>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    SurahHistoryItem(
                        surahNumber = obj.getInt("s"),
                        surahName = obj.getString("n"),
                        arabicName = obj.optString("ar", ""),
                        lastAyah = obj.optInt("a", 1),
                        updatedAt = obj.optLong("t", 0L)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordSurahHistory(
        context: Context,
        surahNumber: Int,
        surahName: String,
        arabicName: String,
        ayahNumber: Int
    ) {
        val current = getSurahHistory(context)
            .filterNot { it.surahNumber == surahNumber }
            .toMutableList()
        current.add(
            0,
            SurahHistoryItem(
                surahNumber = surahNumber,
                surahName = surahName,
                arabicName = arabicName,
                lastAyah = ayahNumber,
                updatedAt = System.currentTimeMillis()
            )
        )
        val trimmed = current.take(15)
        val arr = JSONArray()
        for (item in trimmed) {
            val obj = org.json.JSONObject().apply {
                put("s", item.surahNumber)
                put("n", item.surahName)
                put("ar", item.arabicName)
                put("a", item.lastAyah)
                put("t", item.updatedAt)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_HISTORY, arr.toString())
            .apply()
    }

    fun clearSurahHistory(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_HISTORY)
            .apply()
    }
}
