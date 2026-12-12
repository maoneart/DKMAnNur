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

data class QuranBookmark(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int
)

object QuranRepository {
    private var cachedSurahs: List<SurahData>? = null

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

    private const val PREF_NAME = "dkm_quran_prefs"
    private const val KEY_SURAH_NUM = "bm_surah_num"
    private const val KEY_SURAH_NAME = "bm_surah_name"
    private const val KEY_AYAH_NUM = "bm_ayah_num"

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
}
