package id.maoneart.dkmannur.quran

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import id.maoneart.dkmannur.R
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private enum class QuranReadMode(val label: String) {
    TAJWID("Tajwid"),
    PER_AYAT("Per Ayat"),
    PER_KATA("Per Kata")
}

private data class WordByWordItem(
    val arabic: String,
    val translation: String
)

private val builtInFatihahWbw: Map<Int, List<WordByWordItem>> = mapOf(
    1 to listOf(
        WordByWordItem("بِسْمِ", "Dengan nama"),
        WordByWordItem("اللّٰهِ", "Allah"),
        WordByWordItem("الرَّحْمٰنِ", "Yang Maha Pengasih"),
        WordByWordItem("الرَّحِيْمِ", "Maha Penyayang")
    ),
    2 to listOf(
        WordByWordItem("اَلْحَمْدُ", "Segala puji"),
        WordByWordItem("لِلّٰهِ", "bagi Allah"),
        WordByWordItem("رَبِّ", "Tuhan"),
        WordByWordItem("الْعٰلَمِيْنَ", "seluruh alam")
    ),
    3 to listOf(
        WordByWordItem("الرَّحْمٰنِ", "Yang Maha Pengasih"),
        WordByWordItem("الرَّحِيْمِ", "Maha Penyayang")
    ),
    4 to listOf(
        WordByWordItem("مٰلِكِ", "Pemilik"),
        WordByWordItem("يَوْمِ", "hari"),
        WordByWordItem("الدِّيْنِ", "Pembalasan (hari Kiamat)")
    ),
    5 to listOf(
        WordByWordItem("اِيَّاكَ", "Hanya kepada Engkaulah"),
        WordByWordItem("نَعْبُدُ", "kami menyembah"),
        WordByWordItem("وَاِيَّاكَ", "dan hanya kepada Engkaulah"),
        WordByWordItem("نَسْتَعِيْنُ", "kami mohon pertolongan")
    ),
    6 to listOf(
        WordByWordItem("اِهْدِنَا", "Berilah kami petunjuk"),
        WordByWordItem("الصِّرَاطَ", "jalan"),
        WordByWordItem("الْمُسْتَقِيْمَ", "yang lurus")
    ),
    7 to listOf(
        WordByWordItem("صِرَاطَ", "(yaitu) jalan"),
        WordByWordItem("الَّذِيْنَ", "orang-orang yang"),
        WordByWordItem("اَنْعَمْتَ", "telah Engkau beri nikmat"),
        WordByWordItem("عَلَيْهِمْ", "kepada mereka"),
        WordByWordItem("غَيْرِ", "bukan (jalan)"),
        WordByWordItem("الْمَغْضُوْبِ", "orang-orang yang dimurkai"),
        WordByWordItem("عَلَيْهِمْ", "kepada mereka"),
        WordByWordItem("وَلَا", "dan bukan (pula jalan)"),
        WordByWordItem("الضَّاۤلِّيْنَ", "orang-orang yang sesat")
    )
)

private suspend fun fetchWordByWordSurah(
    context: android.content.Context,
    surahNumber: Int
): Map<Int, List<WordByWordItem>> = withContext(Dispatchers.IO) {
    if (surahNumber == 1) return@withContext builtInFatihahWbw
    val prefs = context.getSharedPreferences("quran_wbw_cache", android.content.Context.MODE_PRIVATE)
    val cacheKey = "surah_wbw_$surahNumber"
    val rawJson = prefs.getString(cacheKey, null) ?: run {
        try {
            val url = URL("https://api.quran.com/api/v4/verses/by_chapter/$surahNumber?language=id&words=true&word_fields=text_uthmani&per_page=300")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            if (conn.responseCode == 200) {
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                prefs.edit().putString(cacheKey, body).apply()
                body
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    if (rawJson.isNullOrBlank()) return@withContext emptyMap()

    val result = mutableMapOf<Int, List<WordByWordItem>>()
    try {
        val root = JSONObject(rawJson)
        val verses = root.optJSONArray("verses") ?: return@withContext emptyMap()
        for (i in 0 until verses.length()) {
            val v = verses.getJSONObject(i)
            val verseNum = v.optInt("verse_number", 0)
            val wordsArr = v.optJSONArray("words") ?: continue
            val wordList = mutableListOf<WordByWordItem>()
            for (j in 0 until wordsArr.length()) {
                val w = wordsArr.getJSONObject(j)
                if (w.optString("char_type_name") != "word") continue
                val ar = w.optString("text_uthmani").ifBlank { w.optString("text") }
                val tr = w.optJSONObject("translation")?.optString("text").orEmpty()
                if (ar.isNotBlank()) {
                    wordList.add(WordByWordItem(arabic = ar, translation = tr))
                }
            }
            if (verseNum > 0 && wordList.isNotEmpty()) {
                result[verseNum] = wordList
            }
        }
    } catch (_: Exception) {
    }
    result
}

@Composable
fun QuranScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<SurahData>>(emptyList()) }
    var juzList by remember { mutableStateOf<List<JuzData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // 0 = Tab Surah, 1 = Tab Juz, 2 = Tab Riwayat
    var activeTab by remember { mutableStateOf(0) }
    var selectedReadMode by remember { mutableStateOf(QuranReadMode.PER_KATA) }
    var selectedSurah by remember { mutableStateOf<SurahData?>(null) }
    var selectedJuz by remember { mutableStateOf<JuzData?>(null) }
    var scrollToAyah by remember { mutableStateOf<Int?>(null) }
    var bookmark by remember { mutableStateOf(QuranRepository.getBookmark(context)) }
    var surahHistory by remember { mutableStateOf(QuranRepository.getSurahHistory(context)) }
    var searchQuery by remember { mutableStateOf("") }

    // Reading settings
    var arabicFontSize by remember { mutableStateOf(28f) }
    var showSettingsPanel by remember { mutableStateOf(false) }

    // Per-mode defaults:
    // Surah mode -> tanpa terjemah & tanpa latin (Arab saja)
    // Juz mode -> pakai tulisan Latin & Terjemah
    var surahShowLatin by remember { mutableStateOf(false) }
    var surahShowTranslation by remember { mutableStateOf(false) }
    var juzShowLatin by remember { mutableStateOf(true) }
    var juzShowTranslation by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        surahs = QuranRepository.loadAllSurahs(context)
        juzList = QuranRepository.loadAllJuz(context)
        isLoading = false
    }

    BackHandler {
        when {
            selectedSurah != null -> {
                selectedSurah = null
                scrollToAyah = null
                showSettingsPanel = false
            }
            selectedJuz != null -> {
                selectedJuz = null
                showSettingsPanel = false
            }
            else -> onBackToHome()
        }
    }

    val currentSurah = selectedSurah
    val currentJuz = selectedJuz

    when {
        currentSurah != null -> {
            SurahDetailView(
                surah = currentSurah,
                allSurahs = surahs,
                initialAyah = scrollToAyah,
                initialReadMode = selectedReadMode,
                onReadModeChange = { selectedReadMode = it },
                bookmark = bookmark,
                arabicFontSize = arabicFontSize,
                showLatin = surahShowLatin,
                showTranslation = surahShowTranslation,
                showSettingsPanel = showSettingsPanel,
                onToggleSettings = { showSettingsPanel = !showSettingsPanel },
                onFontSizeChange = { arabicFontSize = it },
                onToggleLatin = { surahShowLatin = !surahShowLatin },
                onToggleTranslation = { surahShowTranslation = !surahShowTranslation },
                onBookmarkAyah = { targetSurah, ayahNum ->
                    QuranRepository.saveBookmark(
                        context,
                        targetSurah.number,
                        targetSurah.latinName,
                        ayahNum
                    )
                    QuranRepository.recordSurahHistory(
                        context,
                        targetSurah.number,
                        targetSurah.latinName,
                        targetSurah.arabicName,
                        ayahNum
                    )
                    bookmark = QuranRepository.getBookmark(context)
                    surahHistory = QuranRepository.getSurahHistory(context)
                    Toast.makeText(
                        context,
                        "Ditandai: ${targetSurah.latinName} ayat $ayahNum",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onRecordProgress = { targetSurah, ayahNum ->
                    QuranRepository.recordSurahHistory(
                        context,
                        targetSurah.number,
                        targetSurah.latinName,
                        targetSurah.arabicName,
                        ayahNum
                    )
                    surahHistory = QuranRepository.getSurahHistory(context)
                },
                onBack = {
                    selectedSurah = null
                    scrollToAyah = null
                    showSettingsPanel = false
                }
            )
        }

        currentJuz != null -> {
            JuzDetailView(
                juz = currentJuz,
                bookmark = bookmark,
                arabicFontSize = arabicFontSize,
                showLatin = juzShowLatin,
                showTranslation = juzShowTranslation,
                showSettingsPanel = showSettingsPanel,
                onToggleSettings = { showSettingsPanel = !showSettingsPanel },
                onFontSizeChange = { arabicFontSize = it },
                onToggleLatin = { juzShowLatin = !juzShowLatin },
                onToggleTranslation = { juzShowTranslation = !juzShowTranslation },
                onBookmarkAyah = { surahNum, surahName, ayahNum ->
                    QuranRepository.saveBookmark(context, surahNum, surahName, ayahNum)
                    bookmark = QuranRepository.getBookmark(context)
                    Toast.makeText(
                        context,
                        "Ditandai: $surahName ayat $ayahNum",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onPrevJuz = if (currentJuz.number > 1) {
                    { selectedJuz = juzList.getOrNull(currentJuz.number - 2) }
                } else null,
                onNextJuz = if (currentJuz.number < juzList.size) {
                    { selectedJuz = juzList.getOrNull(currentJuz.number) }
                } else null,
                onBack = {
                    selectedJuz = null
                    showSettingsPanel = false
                }
            )
        }

        else -> {
            QuranIndexView(
                surahs = surahs,
                juzList = juzList,
                isLoading = isLoading,
                activeTab = activeTab,
                onTabChange = { activeTab = it },
                selectedReadMode = selectedReadMode,
                onSelectReadMode = { selectedReadMode = it },
                bookmark = bookmark,
                surahHistory = surahHistory,
                searchQuery = searchQuery,
                onSearchChange = { searchQuery = it },
                onOpenSurah = { surah, ayah ->
                    val targetAyah = ayah ?: 1
                    QuranRepository.recordSurahHistory(
                        context,
                        surah.number,
                        surah.latinName,
                        surah.arabicName,
                        targetAyah
                    )
                    surahHistory = QuranRepository.getSurahHistory(context)
                    selectedSurah = surah
                    scrollToAyah = ayah
                },
                onClearHistory = {
                    QuranRepository.clearSurahHistory(context)
                    surahHistory = emptyList()
                },
                onOpenJuz = { juz ->
                    selectedJuz = juz
                },
                onBack = onBackToHome
            )
        }
    }
}

@Composable
private fun QuranIndexView(
    surahs: List<SurahData>,
    juzList: List<JuzData>,
    isLoading: Boolean,
    activeTab: Int,
    onTabChange: (Int) -> Unit,
    selectedReadMode: QuranReadMode,
    onSelectReadMode: (QuranReadMode) -> Unit,
    bookmark: QuranBookmark?,
    surahHistory: List<SurahHistoryItem>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenSurah: (SurahData, Int?) -> Unit,
    onClearHistory: () -> Unit,
    onOpenJuz: (JuzData) -> Unit,
    onBack: () -> Unit
) {
    val filteredSurahs = remember(surahs, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) surahs
        else surahs.filter {
            it.latinName.lowercase().contains(q) ||
                it.meaning.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    val filteredJuz = remember(juzList, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) juzList
        else juzList.filter {
            "juz ${it.number}".contains(q) ||
                it.startLabel.lowercase().contains(q) ||
                it.endLabel.lowercase().contains(q) ||
                it.number.toString() == q
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Surface(
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = EmeraldSoft,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Al-Qur'an Digital",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "114 Surat • 30 Juz • Standar Kemenag RI",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        onClick = { onTabChange(if (activeTab == 2) 0 else 2) },
                        shape = RoundedCornerShape(50),
                        color = if (activeTab == 2) EmeraldDeep else EmeraldSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (activeTab == 2) Icons.Rounded.MenuBook else Icons.Rounded.History,
                                contentDescription = "Riwayat",
                                tint = if (activeTab == 2) Color.White else EmeraldDeep,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (activeTab == 2) "Daftar Surat" else "Riwayat",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (activeTab == 2) Color.White else EmeraldDeep
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 3 Cordoba Mode Cards: Tajwid | Per Kata | Per Ayat
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val modeItems = listOf(
                        Triple(QuranReadMode.PER_KATA, "Al-Qur'an\nPer Kata", Icons.Rounded.Translate),
                        Triple(QuranReadMode.TAJWID, "Al-Qur'an\nTajwid", Icons.Rounded.MenuBook),
                        Triple(QuranReadMode.PER_AYAT, "Al-Qur'an\nPer Ayat", Icons.Rounded.ViewAgenda)
                    )
                    modeItems.forEach { (mode, title, icon) ->
                        val isSelected = selectedReadMode == mode
                        Surface(
                            onClick = { onSelectReadMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) EmeraldDeep else Color(0xFFF3F8F5),
                            border = androidx.compose.foundation.BorderStroke(
                                1.2.dp,
                                if (isSelected) GoldAccent else DividerLight
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = title,
                                    tint = if (isSelected) GoldAccent else EmeraldDeep,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = title,
                                    fontSize = 11.sp,
                                    lineHeight = 13.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                if (activeTab != 2) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Search Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF1F7F4))
                            .border(1.dp, DividerLight, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Cari",
                            tint = TextSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (activeTab == 0) {
                                        "Cari surat (contoh: Yasin, Al-Kahfi, 36)..."
                                    } else {
                                        "Cari juz (contoh: Juz 30, Al-Mulk, 29)..."
                                    },
                                    fontSize = 12.5.sp,
                                    color = TextSecondary.copy(alpha = 0.7f)
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontSize = 13.sp,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(EmeraldDeep),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus",
                                tint = TextSecondary,
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onSearchChange("") }
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = EmeraldDeep)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Memuat Al-Qur'an 30 Juz...",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Banner Terakhir Dibaca cepat hanya di tab Surah / Juz
                if (bookmark != null && searchQuery.isEmpty() && activeTab != 2) {
                    item {
                        val bmSurah = surahs.find { it.number == bookmark.surahNumber }
                        if (bmSurah != null) {
                            Surface(
                                onClick = { onOpenSurah(bmSurah, bookmark.ayahNumber) },
                                shape = RoundedCornerShape(18.dp),
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(EmeraldDeep, EmeraldPrimary)
                                            )
                                        )
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = null,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Terakhir Dibaca",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "${bookmark.surahName} • Ayat ${bookmark.ayahNumber}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }

                if (activeTab == 0) {
                    items(filteredSurahs, key = { it.number }) { surah ->
                        Surface(
                            onClick = { onOpenSurah(surah, null) },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EmeraldSoft)
                                        .border(
                                            1.dp,
                                            EmeraldPrimary.copy(alpha = 0.3f),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${surah.number}",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.latinName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${surah.meaning} • ${surah.revelationPlace} • ${surah.ayahCount} Ayat",
                                        fontSize = 11.5.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Text(
                                    text = surah.arabicName,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }
                } else if (activeTab == 1) {
                    items(filteredJuz, key = { it.number }) { juz ->
                        Surface(
                            onClick = { onOpenJuz(juz) },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EmeraldDeep),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${juz.number}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Juz ${juz.number}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${juz.startLabel}  —  ${juz.endLabel}",
                                        fontSize = 11.5.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(EmeraldSoft)
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${juz.ayahs.size} Ayat",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = EmeraldDeep
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Tab 2: Riwayat (2 List: Baru Dibaca & Terakhir Dibaca)
                    val now = System.currentTimeMillis()
                    val threeDaysMs = 3L * 24L * 60L * 60L * 1000L
                    val baruDibacaList = surahHistory.filter { (now - it.updatedAt) < threeDaysMs }
                    val lamaDibacaList = surahHistory.filter { (now - it.updatedAt) >= threeDaysMs }

                    if (baruDibacaList.isEmpty() && lamaDibacaList.isEmpty() && bookmark == null) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = EmeraldDeep.copy(alpha = 0.5f),
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Belum Ada Riwayat Baca",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Surat yang baru Anda buka akan muncul di daftar Baru Dibaca, dan otomatis pindah ke Terakhir Dibaca bila sudah beberapa hari tidak dibuka.",
                                        fontSize = 12.5.sp,
                                        color = TextSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        // List 1: Baru Dibaca (< 3 hari)
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = EmeraldDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Baru Dibaca",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                if (surahHistory.isNotEmpty()) {
                                    Text(
                                        text = "Hapus Semua",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFDC2626),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onClearHistory() }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        if (baruDibacaList.isEmpty()) {
                            item {
                                Text(
                                    text = "Belum ada surat yang baru dibuka hari ini.",
                                    fontSize = 12.5.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        } else {
                            items(baruDibacaList, key = { "baru_${it.surahNumber}" }) { h ->
                                val hSurah = surahs.find { it.number == h.surahNumber }
                                HistorySurahRowCard(
                                    item = h,
                                    timeLabel = formatRelativeTime(now - h.updatedAt),
                                    badgeColor = EmeraldSoft,
                                    badgeTextColor = EmeraldDeep,
                                    onClick = {
                                        if (hSurah != null) onOpenSurah(hSurah, h.lastAyah)
                                    }
                                )
                            }
                        }

                        // List 2: Terakhir Dibaca (Bookmark + surat >= 3 hari tidak dibuka)
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = EmeraldDeep,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Terakhir Dibaca",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                        }

                        if (bookmark != null) {
                            item {
                                val bmSurah = surahs.find { it.number == bookmark.surahNumber }
                                if (bmSurah != null) {
                                    Surface(
                                        onClick = { onOpenSurah(bmSurah, bookmark.ayahNumber) },
                                        shape = RoundedCornerShape(16.dp),
                                        shadowElevation = 3.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(EmeraldDeep, EmeraldPrimary)
                                                    )
                                                )
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(Color.White.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bookmark,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Penanda Terakhir Dibaca",
                                                    fontSize = 10.5.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                )
                                                Text(
                                                    text = "${bookmark.surahName} • Ayat ${bookmark.ayahNumber}",
                                                    fontSize = 14.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (lamaDibacaList.isEmpty() && bookmark == null) {
                            item {
                                Text(
                                    text = "Surat yang sudah lebih dari 3 hari tidak dibuka akan pindah ke daftar ini.",
                                    fontSize = 12.5.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }
                        } else {
                            items(lamaDibacaList, key = { "lama_${it.surahNumber}" }) { h ->
                                val hSurah = surahs.find { it.number == h.surahNumber }
                                HistorySurahRowCard(
                                    item = h,
                                    timeLabel = formatRelativeTime(now - h.updatedAt),
                                    badgeColor = Color(0xFFFEF3C7),
                                    badgeTextColor = Color(0xFFB45309),
                                    onClick = {
                                        if (hSurah != null) onOpenSurah(hSurah, h.lastAyah)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

data class MushafPageData(
    val surah: SurahData,
    val pageInSurah: Int,
    val totalPagesInSurah: Int,
    val ayahs: List<AyahData>
)

private fun buildAllMushafPages(allSurahs: List<SurahData>): List<MushafPageData> {
    val result = ArrayList<MushafPageData>(700)
    for (s in allSurahs) {
        val pages = paginateSurahForMushaf(s)
        pages.forEachIndexed { idx, ayahs ->
            result.add(
                MushafPageData(
                    surah = s,
                    pageInSurah = idx + 1,
                    totalPagesInSurah = pages.size,
                    ayahs = ayahs
                )
            )
        }
    }
    return result
}

@Composable
private fun SurahDetailView(
    surah: SurahData,
    allSurahs: List<SurahData>,
    initialAyah: Int?,
    initialReadMode: QuranReadMode,
    onReadModeChange: (QuranReadMode) -> Unit,
    bookmark: QuranBookmark?,
    arabicFontSize: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    showSettingsPanel: Boolean,
    onToggleSettings: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleLatin: () -> Unit,
    onToggleTranslation: () -> Unit,
    onBookmarkAyah: (SurahData, Int) -> Unit,
    onRecordProgress: (SurahData, Int) -> Unit,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showJumpDialog by remember { mutableStateOf(false) }
    var highlightedAyah by remember(surah.number) { mutableStateOf(initialAyah) }
    var tappedAyah by remember { mutableStateOf<Pair<SurahData, AyahData>?>(null) }
    var isNightMode by remember { mutableStateOf(false) }
    var isFocusMode by remember { mutableStateOf(false) }

    var readMode by remember(surah.number, initialReadMode) {
        mutableStateOf(initialReadMode)
    }
    val isMushafMode = readMode != QuranReadMode.PER_AYAT
    val wbwBySurah = remember { mutableStateMapOf<Int, Map<Int, List<WordByWordItem>>>() }
    var isWbwLoading by remember { mutableStateOf(false) }

    val allMushafPages = remember(allSurahs) {
        buildAllMushafPages(allSurahs)
    }

    val initialGlobalPage = remember(surah.number, initialAyah, allMushafPages) {
        val idx = if (initialAyah != null && initialAyah > 0) {
            allMushafPages.indexOfFirst { p ->
                p.surah.number == surah.number && p.ayahs.any { it.number == initialAyah }
            }
        } else {
            allMushafPages.indexOfFirst { p -> p.surah.number == surah.number }
        }
        idx.coerceAtLeast(0)
    }

    val pagerState = rememberPagerState(
        initialPage = initialGlobalPage,
        pageCount = { allMushafPages.size.coerceAtLeast(1) }
    )

    val currentPageData = allMushafPages.getOrNull(pagerState.currentPage)
    val activeSurah = if (isMushafMode && currentPageData != null) currentPageData.surah else surah

    LaunchedEffect(readMode, activeSurah.number) {
        if (readMode == QuranReadMode.PER_KATA && !wbwBySurah.containsKey(activeSurah.number)) {
            isWbwLoading = true
            val fetched = fetchWordByWordSurah(context, activeSurah.number)
            if (fetched.isNotEmpty()) {
                wbwBySurah[activeSurah.number] = fetched
            }
            isWbwLoading = false
        }
    }

    val listState = rememberLazyListState()
    val hasBismillahCard = activeSurah.number != 1 && activeSurah.number != 9
    val cardOffset = if (hasBismillahCard) 1 else 0

    // Auto-record reading history when swiping to a new surah
    LaunchedEffect(activeSurah.number) {
        val firstAyahOnPage = currentPageData?.ayahs?.firstOrNull()?.number ?: 1
        onRecordProgress(activeSurah, firstAyahOnPage)
    }

    LaunchedEffect(surah.number, initialAyah, isMushafMode) {
        highlightedAyah = initialAyah
        if (initialAyah != null && initialAyah > 0) {
            if (isMushafMode) {
                val targetPage = allMushafPages.indexOfFirst { p ->
                    p.surah.number == surah.number && p.ayahs.any { it.number == initialAyah }
                }.coerceAtLeast(0)
                pagerState.scrollToPage(targetPage)
            } else {
                val idx = (initialAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
                listState.scrollToItem(idx + cardOffset)
            }
        } else {
            if (isMushafMode) pagerState.scrollToPage(initialGlobalPage) else listState.scrollToItem(0)
        }
    }

    val zoomedFontSize by animateFloatAsState(
        targetValue = if (isFocusMode) arabicFontSize + 5f else arabicFontSize,
        label = "focusZoom"
    )

    val pageBgColor = if (isNightMode) Color(0xFF131B18) else Color.White
    val pageTextColor = if (isNightMode) Color(0xFFEAF2EE) else Color(0xFF141816)
    val ayahMarkerColor = if (isNightMode) Color(0xFF6EE7B7) else Color(0xFF9E6B2B)
    val outerFrameColor = if (isNightMode) Color(0xFF2B5B4A) else Color(0xFF0E7A5F)
    val innerFrameColor = if (isNightMode) Color(0xFF9C7A3C).copy(alpha = 0.6f) else Color(0xFFC89B3C)
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBgColor)
            .navigationBarsPadding()
    ) {
        // Cordoba-style Dark Slate-Teal Top Bar (hidden in Focus/Zoom mode)
        AnimatedVisibility(
            visible = !isFocusMode,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = Color(0xFF3A4E4C),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Color.White
                            )
                        }

                        // Surah & Page Dropdown Pill
                        Surface(
                            onClick = { showJumpDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    Color.White.copy(alpha = 0.35f),
                                    RoundedCornerShape(10.dp)
                                )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isMushafMode && currentPageData != null) {
                                            "Hal ${currentPageData.pageInSurah}/${currentPageData.totalPagesInSurah} • Surat ${activeSurah.number}"
                                        } else {
                                            "${activeSurah.ayahCount} Ayat"
                                        },
                                        fontSize = 10.5.sp,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                    Text(
                                        text = activeSurah.latinName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Pindah Ayat",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // aA Settings Button
                        IconButton(onClick = onToggleSettings) {
                            Text(
                                text = "aA",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showSettingsPanel) GoldAccent else Color.White
                            )
                        }

                        // Pindah Ayat Button
                        IconButton(onClick = { showJumpDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.FormatListBulleted,
                                contentDescription = "Pindah Ayat",
                                tint = Color.White
                            )
                        }

                        // Night Mode Toggle
                        IconButton(onClick = { isNightMode = !isNightMode }) {
                            Icon(
                                imageVector = if (isNightMode) Icons.Rounded.LightMode else Icons.Rounded.Bedtime,
                                contentDescription = "Mode Malam",
                                tint = Color.White
                            )
                        }
                    }

                    // 3-Mode Switcher: Tajwid | Per Ayat | Per Kata
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.16f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        QuranReadMode.entries.forEach { mode ->
                            val selected = readMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Color.White else Color.Transparent)
                                    .clickable {
                                        readMode = mode
                                        onReadModeChange(mode)
                                        if (mode != QuranReadMode.TAJWID) {
                                            isFocusMode = false
                                        }
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.label,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) Color(0xFF3A4E4C) else Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }

                    // Settings Panel
                    ReadingSettingsPanel(
                        visible = showSettingsPanel,
                        arabicFontSize = arabicFontSize,
                        showLatin = showLatin,
                        showTranslation = showTranslation,
                        onFontSizeChange = onFontSizeChange,
                        onToggleLatin = onToggleLatin,
                        onToggleTranslation = onToggleTranslation
                    )
                }
            }
        }

        if (isMushafMode) {
            // RTL HorizontalPager spanning ALL 114 Surahs seamlessly (no prev/next buttons!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(pageBgColor)
                    .then(if (isFocusMode) Modifier.statusBarsPadding() else Modifier)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { globalIndex ->
                        val pageData = allMushafPages.getOrNull(globalIndex) ?: return@HorizontalPager
                        val pageSurah = pageData.surah
                        val pageAyahs = pageData.ayahs
                        val showBismillah = pageData.pageInSurah == 1 && pageSurah.number != 1 && pageSurah.number != 9
                        val bookmarkedInSurah =
                            if (bookmark?.surahNumber == pageSurah.number) bookmark.ayahNumber else null

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            val cordobaPageBg = if (isNightMode) Color(0xFF131B18) else Color.White

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(cordobaPageBg)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { isFocusMode = !isFocusMode }
                                    .padding(horizontal = if (isFocusMode) 4.dp else 8.dp, vertical = if (isFocusMode) 8.dp else 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Cordoba-style ornamental geometric Mushaf frame
                                val frameBandBg = if (isNightMode) Color(0xFF14352A) else Color(0xFF0E6E52)
                                val framePatternGold = if (isNightMode) Color(0xFFD8B76C) else Color(0xFFE5BA56)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(pageBgColor)
                                        .drawBehind {
                                            drawCordobaOrnamentalFrame(
                                                outerColor = outerFrameColor,
                                                innerColor = innerFrameColor,
                                                bandBgColor = frameBandBg,
                                                goldColor = framePatternGold,
                                                pageBgColor = pageBgColor
                                            )
                                        }
                                        .padding(16.dp)
                                ) {
                                    // Subtle Mushaf side margin markers (۞ / ع) like printed Quran Cordoba
                                    if (!isFocusMode) {
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.CenterStart)
                                                .fillMaxHeight()
                                                .padding(vertical = 48.dp, horizontal = 2.dp),
                                            verticalArrangement = Arrangement.SpaceBetween,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "۞",
                                                fontSize = 11.sp,
                                                fontFamily = quranFont,
                                                color = framePatternGold.copy(alpha = 0.78f)
                                            )
                                            Text(
                                                text = "ع",
                                                fontSize = 11.sp,
                                                fontFamily = quranFont,
                                                fontWeight = FontWeight.Bold,
                                                color = outerFrameColor.copy(alpha = 0.65f)
                                            )
                                        }
                                        Column(
                                            modifier = Modifier
                                                .align(Alignment.CenterEnd)
                                                .fillMaxHeight()
                                                .padding(vertical = 48.dp, horizontal = 2.dp),
                                            verticalArrangement = Arrangement.SpaceBetween,
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = "۩",
                                                fontSize = 11.sp,
                                                fontFamily = quranFont,
                                                color = outerFrameColor.copy(alpha = 0.70f)
                                            )
                                            Text(
                                                text = "۞",
                                                fontSize = 11.sp,
                                                fontFamily = quranFont,
                                                color = framePatternGold.copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState())
                                            .padding(
                                                horizontal = if (isFocusMode) 10.dp else 14.dp,
                                                vertical = if (isFocusMode) 10.dp else 8.dp
                                            ),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = if (pageSurah.number == 1 || (pageData.totalPagesInSurah == 1 && pageAyahs.size <= 7)) {
                                            Arrangement.Center
                                        } else {
                                            Arrangement.Top
                                        }
                                    ) {
                                        if (pageData.pageInSurah == 1) {
                                            MushafSurahHeaderCard(surah = pageSurah, isNightMode = isNightMode, quranFont = quranFont)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            if (showBismillah) {
                                                Text(
                                                    text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                                    fontSize = (zoomedFontSize * 0.90f).sp,
                                                    fontFamily = quranFont,
                                                    color = pageTextColor,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 8.dp)
                                                )
                                            }
                                        }

                                        if (readMode == QuranReadMode.PER_KATA) {
                                            val pageWbw = wbwBySurah[pageSurah.number]
                                                ?: if (pageSurah.number == 1) builtInFatihahWbw else emptyMap()
                                            if (isWbwLoading && pageWbw.isEmpty() && pageSurah.number == activeSurah.number) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 18.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = EmeraldDeep,
                                                        modifier = Modifier.size(26.dp),
                                                        strokeWidth = 2.5.dp
                                                    )
                                                }
                                            }
                                            MushafPerKataFlow(
                                                ayahs = pageAyahs,
                                                wbwMap = pageWbw,
                                                arabicFontSize = zoomedFontSize,
                                                quranFont = quranFont,
                                                textColor = pageTextColor,
                                                subTextColor = if (isNightMode) Color(0xFFB6C4BE) else Color(0xFF333B37),
                                                markerColor = ayahMarkerColor,
                                                lineGuideColor = if (isNightMode) Color(0xFF2B3E36) else Color(0xFFD6CEBC),
                                                highlightedAyah = if (activeSurah.number == pageSurah.number) highlightedAyah else null,
                                                bookmarkedAyah = bookmarkedInSurah,
                                                onSingleTap = { isFocusMode = !isFocusMode },
                                                onAyahLongPress = { ayah -> tappedAyah = pageSurah to ayah }
                                            )
                                            if (pageData.pageInSurah == pageData.totalPagesInSurah) {
                                                Spacer(modifier = Modifier.height(10.dp))
                                                MushafFooterBanner(
                                                    revelationType = pageSurah.revelationPlace,
                                                    isNightMode = isNightMode,
                                                    quranFont = quranFont
                                                )
                                            }
                                        } else {
                                            MushafPageFlowText(
                                                ayahs = pageAyahs,
                                                arabicFontSize = zoomedFontSize,
                                                quranFont = quranFont,
                                                textColor = pageTextColor,
                                                markerColor = ayahMarkerColor,
                                                lineGuideColor = if (isNightMode) Color(0xFF24332E) else Color(0xFFE5DFD0),
                                                highlightedAyah = if (activeSurah.number == pageSurah.number) highlightedAyah else null,
                                                bookmarkedAyah = bookmarkedInSurah,
                                                centerAlign = pageSurah.number == 1,
                                                onSingleTap = { isFocusMode = !isFocusMode },
                                                onAyahLongPress = { ayah -> tappedAyah = pageSurah to ayah }
                                            )
                                        }
                                    }
                                }

                                // Bottom Cordoba Page Number Badge (matching Ss cordoba 2.jpg)
                                Box(
                                    modifier = Modifier
                                        .offset(y = (-11).dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(cordobaPageBg)
                                        .border(1.4.dp, innerFrameColor, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 14.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${globalIndex + 1}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isNightMode) Color(0xFFEAF2EE) else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Subtle bottom bar (hidden in Focus/Zoom mode, no left/right buttons!)
            AnimatedVisibility(
                visible = !isFocusMode,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    color = if (isNightMode) Color(0xFF1A2420) else Color(0xFFF6FBF8),
                    shadowElevation = 6.dp
                ) {
                    val activeAyahs = currentPageData?.ayahs ?: emptyList()
                    val rangeLabel = if (activeAyahs.isNotEmpty()) {
                        "Ayat ${activeAyahs.first().number}–${activeAyahs.last().number} / ${activeSurah.ayahCount}"
                    } else {
                        "${activeSurah.ayahCount} Ayat"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${activeSurah.latinName} • $rangeLabel",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNightMode) Color.White else TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TajwidLegendDot(Color(0xFFD32F2F), "Mad", isNightMode)
                                TajwidLegendDot(Color(0xFFC2185B), "Ghunnah", isNightMode)
                                TajwidLegendDot(Color(0xFF1976D2), "Qalqalah", isNightMode)
                                TajwidLegendDot(Color(0xFF00796B), "Ikhfa", isNightMode)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TajwidLegendDot(Color(0xFFD32F2F), "Stop (قلى/م)", isNightMode)
                                TajwidLegendDot(Color(0xFF15803D), "Lanjut (لا/صلى)", isNightMode)
                                TajwidLegendDot(Color(0xFF0284C7), "Boleh (ج)", isNightMode)
                            }
                        }
                    }
                }
            }
        } else {
            // Card mode: Al-Qur'an Per Ayat
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MintBackground)
            ) {
                if (hasBismillahCard) {
                    item { BismillahBanner() }
                }

                items(surah.ayahs, key = { it.number }) { ayah ->
                    val isBookmarked =
                        bookmark?.surahNumber == surah.number && bookmark.ayahNumber == ayah.number
                    AyahCard(
                        badgeText = "Ayat ${ayah.number}",
                        arabic = ayah.arabic,
                        latin = ayah.latin,
                        indonesia = ayah.indonesia,
                        arabicFontSize = zoomedFontSize,
                        showLatin = showLatin,
                        showTranslation = true,
                        isBookmarked = isBookmarked,
                        onCopy = {
                            val copied =
                                "${surah.latinName} Ayat ${ayah.number}\n${ayah.arabic}\n\n\"${ayah.indonesia}\""
                            clipboard.setText(AnnotatedString(copied))
                            Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                        },
                        onBookmark = { onBookmarkAyah(activeSurah, ayah.number) }
                    )
                }
            }
        }
    }

    if (showJumpDialog) {
        JumpToAyahDialog(
            title = "Pindah Ayat (${activeSurah.latinName})",
            maxAyah = activeSurah.ayahCount,
            onJump = { targetAyah ->
                showJumpDialog = false
                highlightedAyah = targetAyah
                onRecordProgress(activeSurah, targetAyah)
                scope.launch {
                    if (isMushafMode) {
                        val targetPage = allMushafPages.indexOfFirst { p ->
                            p.surah.number == activeSurah.number && p.ayahs.any { it.number == targetAyah }
                        }.coerceAtLeast(0)
                        pagerState.animateScrollToPage(targetPage)
                    } else {
                        val idx = (targetAyah - 1).coerceIn(0, (activeSurah.ayahs.size - 1).coerceAtLeast(0))
                        listState.animateScrollToItem(idx + cardOffset)
                    }
                }
            },
            onDismiss = { showJumpDialog = false }
        )
    }

    val activeTapped = tappedAyah
    if (activeTapped != null) {
        val (tSurah, tAyah) = activeTapped
        MushafAyahActionDialog(
            surahName = tSurah.latinName,
            ayah = tAyah,
            onBookmark = {
                onBookmarkAyah(tSurah, tAyah.number)
                highlightedAyah = tAyah.number
                tappedAyah = null
            },
            onCopy = {
                val copied =
                    "${tSurah.latinName} Ayat ${tAyah.number}\n${tAyah.arabic}\n\n\"${tAyah.indonesia}\""
                clipboard.setText(AnnotatedString(copied))
                Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                tappedAyah = null
            },
            onDismiss = { tappedAyah = null }
        )
    }
}

@Composable
private fun JuzDetailView(
    juz: JuzData,
    bookmark: QuranBookmark?,
    arabicFontSize: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    showSettingsPanel: Boolean,
    onToggleSettings: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleLatin: () -> Unit,
    onToggleTranslation: () -> Unit,
    onBookmarkAyah: (Int, String, Int) -> Unit,
    onPrevJuz: (() -> Unit)?,
    onNextJuz: (() -> Unit)?,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showJumpDialog by remember { mutableStateOf(false) }

    // Group surahs present in this Juz for quick jump
    val surahsInJuz = remember(juz) {
        juz.ayahs.groupBy { it.surahNumber }.map { (sNum, items) ->
            Triple(sNum, items.first().surahName, items.first().ayah.number to items.last().ayah.number)
        }
    }

    LaunchedEffect(juz.number) {
        listState.scrollToItem(0)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Surface(
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = EmeraldSoft,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Juz ${juz.number}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${juz.startLabel} — ${juz.endLabel}",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Pindah Ayat di Juz Button
                    Surface(
                        onClick = { showJumpDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldSoft,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FormatListNumbered,
                                contentDescription = "Pindah Ayat",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Ayat",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Aa Settings Button
                    Surface(
                        onClick = onToggleSettings,
                        shape = RoundedCornerShape(12.dp),
                        color = if (showSettingsPanel) EmeraldDeep else EmeraldSoft,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Text(
                                text = "Aa",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showSettingsPanel) Color.White else EmeraldDeep
                            )
                        }
                    }
                }

                ReadingSettingsPanel(
                    visible = showSettingsPanel,
                    arabicFontSize = arabicFontSize,
                    showLatin = showLatin,
                    showTranslation = showTranslation,
                    onFontSizeChange = onFontSizeChange,
                    onToggleLatin = onToggleLatin,
                    onToggleTranslation = onToggleTranslation
                )
            }
        }

        // Juz Ayahs List
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(
                juz.ayahs,
                key = { _, item -> "${item.surahNumber}_${item.ayah.number}" }
            ) { _, item ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (item.isSurahStart) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(EmeraldDeep, EmeraldPrimary)
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.surahNumber}. ${item.surahName}",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = item.surahArabicName,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        if (item.surahNumber != 1 && item.surahNumber != 9) {
                            BismillahBanner()
                        }
                    }

                    val isBookmarked =
                        bookmark?.surahNumber == item.surahNumber &&
                            bookmark.ayahNumber == item.ayah.number

                    AyahCard(
                        badgeText = "${item.surahName} : ${item.ayah.number}",
                        arabic = item.ayah.arabic,
                        latin = item.ayah.latin,
                        indonesia = item.ayah.indonesia,
                        arabicFontSize = arabicFontSize,
                        showLatin = showLatin,
                        showTranslation = showTranslation,
                        isBookmarked = isBookmarked,
                        onCopy = {
                            val copied =
                                "${item.surahName} Ayat ${item.ayah.number}\n${item.ayah.arabic}\n\n\"${item.ayah.indonesia}\""
                            clipboard.setText(AnnotatedString(copied))
                            Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                        },
                        onBookmark = {
                            onBookmarkAyah(item.surahNumber, item.surahName, item.ayah.number)
                        }
                    )
                }
            }

            // Bottom Juz Navigation
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onPrevJuz != null) {
                        OutlinedButton(
                            onClick = {
                                scope.launch { listState.scrollToItem(0) }
                                onPrevJuz()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = EmeraldDeep
                            )
                            Text(
                                text = "Juz Sebelumnya",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldDeep
                            )
                        }
                    }
                    if (onNextJuz != null) {
                        Button(
                            onClick = {
                                scope.launch { listState.scrollToItem(0) }
                                onNextJuz()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text(
                                text = "Juz Berikutnya",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showJumpDialog) {
        JumpToJuzAyahDialog(
            juzNumber = juz.number,
            surahsInJuz = surahsInJuz,
            onJump = { targetSurahNum, targetAyahNum ->
                showJumpDialog = false
                val targetIndex = juz.ayahs.indexOfFirst {
                    it.surahNumber == targetSurahNum && it.ayah.number == targetAyahNum
                }
                if (targetIndex >= 0) {
                    scope.launch {
                        listState.animateScrollToItem(targetIndex)
                    }
                }
            },
            onDismiss = { showJumpDialog = false }
        )
    }
}

@Composable
private fun BismillahBanner() {
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            fontSize = 25.sp,
            fontFamily = quranFont,
            color = EmeraldDeep,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 12.dp)
        )
    }
}

@Composable
private fun AyahCard(
    badgeText: String,
    arabic: String,
    latin: String,
    indonesia: String,
    arabicFontSize: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    isBookmarked: Boolean,
    onCopy: () -> Unit,
    onBookmark: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isBookmarked) {
                    Modifier.border(1.5.dp, EmeraldPrimary, RoundedCornerShape(18.dp))
                } else Modifier
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldSoft)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Salin Ayat",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onBookmark,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Tandai Terakhir Dibaca",
                            tint = if (isBookmarked) EmeraldDeep else TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }
            val tajweedArabic = remember(arabic) {
                buildAnnotatedString {
                    appendCordobaTajweedArabic(
                        normalizeArabicForFont(arabic),
                        TextPrimary,
                        Color.Transparent
                    )
                }
            }
            Text(
                text = tajweedArabic,
                fontSize = arabicFontSize.sp,
                fontFamily = quranFont,
                lineHeight = (arabicFontSize * 2.0f).sp,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )

            if (showLatin) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = latin,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    fontStyle = FontStyle.Italic,
                    color = EmeraldDeep
                )
            }

            if (showTranslation) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = indonesia,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ReadingSettingsPanel(
    visible: Boolean,
    arabicFontSize: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    onFontSizeChange: (Float) -> Unit,
    onToggleLatin: () -> Unit,
    onToggleTranslation: () -> Unit
) {
    AnimatedVisibility(visible = visible) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF6FBF8))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Ukuran Huruf Arab (${arabicFontSize.toInt()}sp)",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallCircleButton(
                        text = "A-",
                        onClick = { onFontSizeChange((arabicFontSize - 2f).coerceAtLeast(20f)) }
                    )
                    SmallCircleButton(
                        text = "A+",
                        onClick = { onFontSizeChange((arabicFontSize + 2f).coerceAtMost(40f)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = showLatin,
                    onClick = onToggleLatin,
                    label = { Text("Teks Latin", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldDeep,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = showTranslation,
                    onClick = onToggleTranslation,
                    label = { Text("Terjemahan", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EmeraldDeep,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
private fun JumpToAyahDialog(
    title: String,
    maxAyah: Int,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var ayahInput by remember { mutableStateOf("") }
    val parsed = ayahInput.toIntOrNull()
    val isValid = parsed != null && parsed in 1..maxAyah

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Masukkan nomor ayat (1 – $maxAyah)",
                        fontSize = 12.5.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = ayahInput,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() } && v.length <= 3) {
                                ayahInput = v
                            }
                        },
                        placeholder = { Text("Contoh: 15") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Batal", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { if (parsed != null) onJump(parsed) },
                            enabled = isValid,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Pindah", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JumpToJuzAyahDialog(
    juzNumber: Int,
    surahsInJuz: List<Triple<Int, String, Pair<Int, Int>>>,
    onJump: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedSurahIdx by remember { mutableStateOf(0) }
    val current = surahsInJuz.getOrNull(selectedSurahIdx) ?: return
    val minAyah = current.third.first
    val maxAyah = current.third.second
    var ayahInput by remember(selectedSurahIdx) { mutableStateOf(minAyah.toString()) }
    val parsed = ayahInput.toIntOrNull()
    val isValid = parsed != null && parsed in minAyah..maxAyah

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "Pindah Ayat (Juz $juzNumber)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Pilih Surat:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(surahsInJuz) { idx, (sNum, sName, range) ->
                            val isSelected = idx == selectedSurahIdx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) EmeraldDeep else Color(0xFFF3F8F5))
                                    .clickable { selectedSurahIdx = idx }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$sNum. $sName",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                                Text(
                                    text = "Ayat ${range.first}-${range.second}",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.85f) else TextSecondary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nomor Ayat ($minAyah – $maxAyah):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = ayahInput,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() } && v.length <= 3) {
                                ayahInput = v
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Batal", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = { if (parsed != null) onJump(current.first, parsed) },
                            enabled = isValid,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Pindah", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SmallCircleButton(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = EmeraldSoft,
        modifier = Modifier.height(30.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Text(
                text = text,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldDeep
            )
        }
    }
}

private fun normalizeArabicForFont(text: String): String {
    return text
        .replace("\u08D6", "") // Kemenag Ruku' marker not in Amiri Quran
        .replace("\u06D5", "") // Kemenag waqf carrier not in Amiri Quran
        .replace("\u06D4", "") // Arabic full stop not in Amiri Quran
        .replace("  ", " ")
        .trim()
}

private fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

private fun paginateSurahForMushaf(surah: SurahData): List<List<AyahData>> {
    if (surah.number == 1 || surah.ayahs.sumOf { it.arabic.length } <= 520) {
        return listOf(surah.ayahs)
    }
    val pages = mutableListOf<List<AyahData>>()
    var current = mutableListOf<AyahData>()
    var charCount = 0
    for (ayah in surah.ayahs) {
        val limit = if (pages.isEmpty()) 520 else 700
        if (current.isNotEmpty() && charCount + ayah.arabic.length > limit) {
            pages.add(current)
            current = mutableListOf()
            charCount = 0
        }
        current.add(ayah)
        charCount += ayah.arabic.length + 12
    }
    if (current.isNotEmpty()) {
        pages.add(current)
    }
    return pages
}

@Composable
private fun MushafSurahHeaderCard(surah: SurahData, isNightMode: Boolean, quranFont: FontFamily) {
    val goldBorder = if (isNightMode) Color(0xFFD4B26A) else Color(0xFFC89B3C)
    val tealAccent = if (isNightMode) Color(0xFF4FB08D) else Color(0xFF0E7A5F)
    val outerBg = if (isNightMode) Color(0xFF1A2A24) else Color(0xFFFDF4DC)
    val innerBg = if (isNightMode) Color(0xFF131B18) else Color(0xFFFFFDF7)
    val textTint = if (isNightMode) Color(0xFFEAF2EE) else Color(0xFF141816)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(outerBg)
            .border(1.8.dp, goldBorder, RoundedCornerShape(8.dp))
            .padding(4.dp)
            .border(1.dp, tealAccent.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .clip(RoundedCornerShape(50))
                .background(innerBg)
                .border(1.4.dp, tealAccent, RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "سُوْرَةُ ${surah.arabicName}",
                fontSize = 21.sp,
                fontFamily = quranFont,
                fontWeight = FontWeight.Bold,
                color = textTint,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun getJuzForSurahAyah(surahNumber: Int, ayahNumber: Int): Int {
    val starts = listOf(
        1 to 1, 2 to 142, 2 to 253, 3 to 93, 4 to 24, 4 to 148, 5 to 82, 6 to 111, 7 to 88, 8 to 41,
        9 to 93, 11 to 6, 12 to 53, 15 to 1, 17 to 1, 18 to 75, 21 to 1, 23 to 1, 25 to 21, 27 to 56,
        29 to 46, 33 to 31, 36 to 28, 39 to 32, 41 to 47, 46 to 1, 51 to 31, 58 to 1, 67 to 1, 78 to 1
    )
    var juz = 1
    for (i in starts.indices) {
        val (s, a) = starts[i]
        if (surahNumber > s || (surahNumber == s && ayahNumber >= a)) {
            juz = i + 1
        }
    }
    return juz
}

@Composable
private fun CordobaHeaderPill(
    text: String,
    isNightMode: Boolean,
    showWings: Boolean = false
) {
    val goldColor = if (isNightMode) Color(0xFFD4B26A) else Color(0xFFC8A45D)
    val accentGreen = if (isNightMode) Color(0xFF66BB9A) else Color(0xFF1F7A54)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (showWings) {
            CordobaDiamondWing(color = goldColor, modifier = Modifier.padding(end = 4.dp))
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(if (isNightMode) Color(0xFF1A2521) else Color(0xFFFFFDF7))
                .border(1.2.dp, goldColor, RoundedCornerShape(50))
                .padding(1.5.dp)
                .border(0.6.dp, accentGreen.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 11.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNightMode) Color(0xFFEAF2EE) else TextPrimary
            )
        }
        if (showWings) {
            CordobaDiamondWing(color = goldColor, modifier = Modifier.padding(start = 4.dp))
        }
    }
}

@Composable
private fun CordobaDiamondWing(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .drawBehind {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension / 2f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(diamond, color = color)
                drawCircle(color = color.copy(alpha = 0.35f), radius = r * 0.35f, center = Offset(cx, cy))
            }
    )
}

private fun DrawScope.drawCordobaOrnamentalFrame(
    outerColor: Color,
    innerColor: Color,
    bandBgColor: Color,
    goldColor: Color,
    pageBgColor: Color
) {
    val laceHeight = 4.dp.toPx()
    val bandWidth = 10.dp.toPx()
    val totalFrame = laceHeight + bandWidth
    val outerCorner = 6.dp.toPx()
    val innerCorner = 3.dp.toPx()

    // Warm cream background behind outer scalloped lace
    drawRoundRect(
        color = pageBgColor,
        topLeft = Offset.Zero,
        size = size,
        cornerRadius = CornerRadius(outerCorner, outerCorner)
    )

    // Emerald-green ornamental band
    drawRoundRect(
        color = bandBgColor,
        topLeft = Offset(laceHeight, laceHeight),
        size = Size(size.width - laceHeight * 2f, size.height - laceHeight * 2f),
        cornerRadius = CornerRadius(outerCorner, outerCorner)
    )

    val step = 11.dp.toPx()
    val bandCenterOffset = laceHeight + bandWidth / 2f
    val diamondHalf = 3.8.dp.toPx()
    val laceHalfW = 4.2.dp.toPx()

    // Top & Bottom: outward pointed gold/green lace + repeating gold floral diamonds inside band
    var x = totalFrame + step * 0.5f
    while (x < size.width - totalFrame - step * 0.3f) {
        // Top outward lace petal
        val topLace = Path().apply {
            moveTo(x - laceHalfW, laceHeight)
            lineTo(x, 0.4.dp.toPx())
            lineTo(x + laceHalfW, laceHeight)
            close()
        }
        drawPath(topLace, color = goldColor)
        drawCircle(color = outerColor, radius = 1.dp.toPx(), center = Offset(x, laceHeight * 0.55f))

        // Top band gold diamond + cream jewel
        val topDiamond = Path().apply {
            moveTo(x, bandCenterOffset - diamondHalf)
            lineTo(x + diamondHalf, bandCenterOffset)
            lineTo(x, bandCenterOffset + diamondHalf)
            lineTo(x - diamondHalf, bandCenterOffset)
            close()
        }
        drawPath(topDiamond, color = goldColor)
        drawCircle(color = pageBgColor, radius = 1.3.dp.toPx(), center = Offset(x, bandCenterOffset))

        // Bottom outward lace petal
        val bottomLaceY = size.height - laceHeight
        val bottomLace = Path().apply {
            moveTo(x - laceHalfW, bottomLaceY)
            lineTo(x, size.height - 0.4.dp.toPx())
            lineTo(x + laceHalfW, bottomLaceY)
            close()
        }
        drawPath(bottomLace, color = goldColor)
        drawCircle(color = outerColor, radius = 1.dp.toPx(), center = Offset(x, size.height - laceHeight * 0.55f))

        // Bottom band gold diamond + cream jewel
        val bottomY = size.height - bandCenterOffset
        val bottomDiamond = Path().apply {
            moveTo(x, bottomY - diamondHalf)
            lineTo(x + diamondHalf, bottomY)
            lineTo(x, bottomY + diamondHalf)
            lineTo(x - diamondHalf, bottomY)
            close()
        }
        drawPath(bottomDiamond, color = goldColor)
        drawCircle(color = pageBgColor, radius = 1.3.dp.toPx(), center = Offset(x, bottomY))

        x += step
    }

    // Left & Right: outward pointed lace + repeating gold floral diamonds inside band
    var y = totalFrame + step * 0.5f
    while (y < size.height - totalFrame - step * 0.3f) {
        // Left outward lace petal
        val leftLace = Path().apply {
            moveTo(laceHeight, y - laceHalfW)
            lineTo(0.4.dp.toPx(), y)
            lineTo(laceHeight, y + laceHalfW)
            close()
        }
        drawPath(leftLace, color = goldColor)
        drawCircle(color = outerColor, radius = 1.dp.toPx(), center = Offset(laceHeight * 0.55f, y))

        // Left band gold diamond + cream jewel
        val leftDiamond = Path().apply {
            moveTo(bandCenterOffset, y - diamondHalf)
            lineTo(bandCenterOffset + diamondHalf, y)
            lineTo(bandCenterOffset, y + diamondHalf)
            lineTo(bandCenterOffset - diamondHalf, y)
            close()
        }
        drawPath(leftDiamond, color = goldColor)
        drawCircle(color = pageBgColor, radius = 1.3.dp.toPx(), center = Offset(bandCenterOffset, y))

        // Right outward lace petal
        val rightLaceX = size.width - laceHeight
        val rightLace = Path().apply {
            moveTo(rightLaceX, y - laceHalfW)
            lineTo(size.width - 0.4.dp.toPx(), y)
            lineTo(rightLaceX, y + laceHalfW)
            close()
        }
        drawPath(rightLace, color = goldColor)
        drawCircle(color = outerColor, radius = 1.dp.toPx(), center = Offset(size.width - laceHeight * 0.55f, y))

        // Right band gold diamond + cream jewel
        val rightX = size.width - bandCenterOffset
        val rightDiamond = Path().apply {
            moveTo(rightX, y - diamondHalf)
            lineTo(rightX + diamondHalf, y)
            lineTo(rightX, y + diamondHalf)
            lineTo(rightX - diamondHalf, y)
            close()
        }
        drawPath(rightDiamond, color = goldColor)
        drawCircle(color = pageBgColor, radius = 1.3.dp.toPx(), center = Offset(rightX, y))

        y += step
    }

    // Inner parchment area
    drawRoundRect(
        color = pageBgColor,
        topLeft = Offset(totalFrame, totalFrame),
        size = Size(size.width - totalFrame * 2f, size.height - totalFrame * 2f),
        cornerRadius = CornerRadius(innerCorner, innerCorner)
    )

    // Crisp gold outer & inner frame rules
    drawRoundRect(
        color = goldColor,
        topLeft = Offset(laceHeight, laceHeight),
        size = Size(size.width - laceHeight * 2f, size.height - laceHeight * 2f),
        cornerRadius = CornerRadius(outerCorner, outerCorner),
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawRoundRect(
        color = goldColor,
        topLeft = Offset(totalFrame, totalFrame),
        size = Size(size.width - totalFrame * 2f, size.height - totalFrame * 2f),
        cornerRadius = CornerRadius(innerCorner, innerCorner),
        style = Stroke(width = 1.5.dp.toPx())
    )
    drawRoundRect(
        color = innerColor.copy(alpha = 0.7f),
        topLeft = Offset(totalFrame + 2.5.dp.toPx(), totalFrame + 2.5.dp.toPx()),
        size = Size(size.width - (totalFrame + 2.5.dp.toPx()) * 2f, size.height - (totalFrame + 2.5.dp.toPx()) * 2f),
        cornerRadius = CornerRadius(innerCorner, innerCorner),
        style = Stroke(width = 0.8.dp.toPx())
    )

    // 4 Ornate Corner Medallions
    val cornerCenters = listOf(
        Offset(bandCenterOffset, bandCenterOffset),
        Offset(size.width - bandCenterOffset, bandCenterOffset),
        Offset(bandCenterOffset, size.height - bandCenterOffset),
        Offset(size.width - bandCenterOffset, size.height - bandCenterOffset)
    )
    val rosetteRadius = 6.dp.toPx()
    cornerCenters.forEach { center ->
        drawCircle(color = goldColor, radius = rosetteRadius, center = center)
        drawCircle(color = bandBgColor, radius = rosetteRadius * 0.65f, center = center)
        drawCircle(color = goldColor, radius = rosetteRadius * 0.35f, center = center)
        drawCircle(color = pageBgColor, radius = rosetteRadius * 0.16f, center = center)
    }
}

private fun AnnotatedString.Builder.appendCordobaTajweedArabic(
    text: String,
    defaultColor: Color,
    highlightBg: Color
) {
    val qalqalahLetters = setOf('ق', 'ط', 'ب', 'ج', 'د')
    val sukun = '\u0652'
    val shadda = '\u0651'
    val maddah = '\u0653'
    val tanwin = setOf('\u064B', '\u064C', '\u064D')

    val waqfStopSigns = setOf('\u06D7', '\u06D8') // قلى, م (Stop / Utama Berhenti)
    val waqfContinueSigns = setOf('\u06D6', '\u06D9') // صلى, لا (Lanjut / Terus)
    val waqfOptionalSigns = setOf('\u06DA', '\u06DB') // ج, ۛ (Boleh Stop/Lanjut)

    fun isWaqfSign(c: Char): Boolean {
        return c in waqfStopSigns || c in waqfContinueSigns || c in waqfOptionalSigns
    }

    fun isArabicMark(c: Char): Boolean {
        return !isWaqfSign(c) && (c in '\u064B'..'\u0670' || c in '\u06D6'..'\u06ED' || c in '\u08D3'..'\u08FF')
    }

    val runBuffer = StringBuilder()
    var activeColor: Color? = null

    fun flushRun() {
        val c = activeColor
        if (runBuffer.isNotEmpty() && c != null) {
            withStyle(SpanStyle(color = c, background = highlightBg)) {
                append(runBuffer.toString())
            }
            runBuffer.clear()
        }
    }

    var i = 0
    while (i < text.length) {
        val ch = text[i]
        if (isWaqfSign(ch)) {
            flushRun()
            val waqfColor = when (ch) {
                in waqfStopSigns -> Color(0xFFD32F2F) // Stop (Red)
                in waqfContinueSigns -> Color(0xFF15803D) // Lanjut (Green)
                else -> Color(0xFF0284C7) // Boleh Stop/Lanjut (Blue)
            }
            withStyle(SpanStyle(color = waqfColor, background = highlightBg)) {
                append(ch)
            }
            i++
            continue
        }
        var end = i + 1
        while (end < text.length && isArabicMark(text[end])) {
            end++
        }
        val cluster = text.substring(i, end)
        val color = when {
            maddah in cluster || '\u06E4' in cluster -> Color(0xFFD32F2F) // Mad (Red)
            (ch == 'ن' || ch == 'م') && shadda in cluster -> Color(0xFFC2185B) // Ghunnah (Magenta)
            ch in qalqalahLetters && sukun in cluster -> Color(0xFF1976D2) // Qalqalah (Blue)
            (ch == 'ن' && sukun in cluster) || cluster.any { it in tanwin } -> Color(0xFF00796B) // Nun Sukun / Tanwin (Green)
            else -> defaultColor
        }
        if (activeColor != null && activeColor != color) {
            flushRun()
        }
        activeColor = color
        runBuffer.append(cluster)
        i = end
    }
    flushRun()
}

@Composable
private fun MushafPageFlowText(
    ayahs: List<AyahData>,
    arabicFontSize: Float,
    quranFont: FontFamily,
    textColor: Color,
    markerColor: Color,
    lineGuideColor: Color,
    highlightedAyah: Int?,
    bookmarkedAyah: Int?,
    centerAlign: Boolean,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahData) -> Unit
) {
    val annotatedText = remember(ayahs, arabicFontSize, textColor, markerColor, highlightedAyah, bookmarkedAyah) {
        buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                val isMarked = ayah.number == highlightedAyah || ayah.number == bookmarkedAyah
                val hlBg = if (isMarked) Color(0xFFDDF3E8) else Color.Transparent
                pushStringAnnotation(tag = "AYAH", annotation = ayah.number.toString())
                appendCordobaTajweedArabic(normalizeArabicForFont(ayah.arabic), textColor, hlBg)
                append(" ")
                withStyle(
                    SpanStyle(
                        color = markerColor,
                        fontSize = (arabicFontSize * 0.9f).sp
                    )
                ) {
                    append("﴿${toArabicDigits(ayah.number)}﴾")
                }
                pop()
                if (idx < ayahs.lastIndex) {
                    append("  ")
                }
            }
        }
    }

    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = annotatedText,
            style = TextStyle(
                fontSize = arabicFontSize.sp,
                fontFamily = quranFont,
                lineHeight = (arabicFontSize * 2.1f).sp,
                textAlign = if (centerAlign) TextAlign.Center else TextAlign.Justify
            ),
            onTextLayout = { layoutResult = it },
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val lr = layoutResult ?: return@drawBehind
                    if (!centerAlign) {
                        val tickLen = 3.5.dp.toPx()
                        for (line in 0 until lr.lineCount) {
                            val y = lr.getLineBottom(line) - 0.5.dp.toPx()
                            drawLine(
                                color = lineGuideColor.copy(alpha = 0.78f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 0.85.dp.toPx()
                            )
                            // Subtle Cordoba end-ticks on each line divider
                            drawCircle(
                                color = lineGuideColor.copy(alpha = 0.75f),
                                radius = 1.2.dp.toPx(),
                                center = Offset(tickLen, y)
                            )
                            drawCircle(
                                color = lineGuideColor.copy(alpha = 0.75f),
                                radius = 1.2.dp.toPx(),
                                center = Offset(size.width - tickLen, y)
                            )
                        }
                    }
                }
                .pointerInput(ayahs) {
                    detectTapGestures(
                        onTap = { onSingleTap() },
                        onLongPress = { pos ->
                            val offset = layoutResult?.getOffsetForPosition(pos) ?: return@detectTapGestures
                            annotatedText.getStringAnnotations(tag = "AYAH", start = offset, end = offset)
                                .firstOrNull()
                                ?.let { ann ->
                                    val ayahNum = ann.item.toIntOrNull()
                                    val found = ayahs.find { it.number == ayahNum }
                                    if (found != null) onAyahLongPress(found)
                                }
                        }
                    )
                }
        )
    }
}

@Composable
private fun MushafAyahActionDialog(
    surahName: String,
    ayah: AyahData,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EmeraldSoft)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "$surahName • Ayat ${ayah.number}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = normalizeArabicForFont(ayah.arabic),
                        fontSize = 24.sp,
                        fontFamily = FontFamily(Font(R.font.lpmq_isep_misbah)),
                        lineHeight = 46.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = ayah.indonesia,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCopy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salin", color = EmeraldDeep, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onBookmark,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tandai", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private fun formatRelativeTime(diffMs: Long): String {
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 2 -> "Baru saja"
        mins < 60 -> "$mins menit lalu"
        hours < 24 -> "$hours jam lalu"
        days == 1L -> "Kemarin"
        else -> "$days hari lalu"
    }
}

@Composable
private fun HistorySurahRowCard(
    item: SurahHistoryItem,
    timeLabel: String,
    badgeColor: Color,
    badgeTextColor: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(EmeraldSoft)
                    .border(
                        1.dp,
                        EmeraldPrimary.copy(alpha = 0.3f),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${item.surahNumber}",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.surahName,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ayat ${item.lastAyah}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EmeraldDeep
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(badgeColor)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = timeLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = item.arabicName,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldDeep
            )
        }
    }
}

@Composable
private fun TajwidLegendDot(color: Color, label: String, isNightMode: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = if (isNightMode) Color(0xFFD1D5DB) else TextSecondary
        )
    }
}

private sealed interface MushafToken {
    data class Word(
        val arabic: String,
        val translation: String,
        val ayah: AyahData,
        val isMarked: Boolean
    ) : MushafToken

    data class AyahEnd(
        val ayah: AyahData,
        val isMarked: Boolean
    ) : MushafToken
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun MushafPerKataFlow(
    ayahs: List<AyahData>,
    wbwMap: Map<Int, List<WordByWordItem>>,
    arabicFontSize: Float,
    quranFont: FontFamily,
    textColor: Color,
    subTextColor: Color,
    markerColor: Color,
    lineGuideColor: Color,
    highlightedAyah: Int?,
    bookmarkedAyah: Int?,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahData) -> Unit
) {
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(6f, 5f), 0f) }

    val tokens = remember(ayahs, wbwMap, highlightedAyah, bookmarkedAyah) {
        val list = mutableListOf<MushafToken>()
        ayahs.forEach { ayah ->
            val isMarked = ayah.number == highlightedAyah || ayah.number == bookmarkedAyah
            val words = wbwMap[ayah.number] ?: normalizeArabicForFont(ayah.arabic)
                .split(Regex("\\s+"))
                .filter { it.isNotBlank() }
                .map { WordByWordItem(arabic = it, translation = "") }
            words.forEach { w ->
                list.add(MushafToken.Word(w.arabic, w.translation, ayah, isMarked))
            }
            list.add(MushafToken.AyahEnd(ayah, isMarked))
        }
        list
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxRowDp = maxWidth.value
        val arabicSp = (arabicFontSize * 0.74f).coerceIn(17.5f, 24f)

        val rows = remember(tokens, maxRowDp, arabicSp) {
            val isFatihah = ayahs.size == 7 && ayahs.firstOrNull()?.number == 1 && tokens.size == 36
            if (isFatihah && maxRowDp >= 280f) {
                listOf(
                    tokens.subList(0, 5),
                    tokens.subList(5, 11),
                    tokens.subList(11, 17),
                    tokens.subList(17, 22),
                    tokens.subList(22, 27),
                    tokens.subList(27, 32),
                    tokens.subList(32, 36)
                )
            } else {
                val packed = mutableListOf<List<MushafToken>>()
                var currentRow = mutableListOf<MushafToken>()
                var rowWidthDp = 0f
                val minGapDp = 6f

                for (t in tokens) {
                    val estDp = when (t) {
                        is MushafToken.Word -> {
                            val baseLetters = normalizeArabicForFont(t.arabic).count {
                                it !in '\u064B'..'\u0670' && it !in '\u06D6'..'\u06ED' && it !in '\u08D3'..'\u08FF'
                            }
                            val arW = (baseLetters * (arabicSp * 0.42f)).coerceAtLeast(26f)
                            val trW = if (t.translation.isBlank()) 0f
                            else (t.translation.length * 4.5f).coerceIn(28f, 68f)
                            maxOf(arW, trW) + 4f
                        }
                        is MushafToken.AyahEnd -> 30f
                    }
                    val needed = if (currentRow.isEmpty()) estDp else minGapDp + estDp
                    if (currentRow.isNotEmpty() && rowWidthDp + needed > maxRowDp) {
                        packed.add(currentRow)
                        currentRow = mutableListOf()
                        rowWidthDp = 0f
                    }
                    currentRow.add(t)
                    rowWidthDp += if (currentRow.size == 1) estDp else minGapDp + estDp
                }
                if (currentRow.isNotEmpty()) packed.add(currentRow)
                packed
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSingleTap
                    ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                rows.forEachIndexed { rowIdx, rowTokens ->
                    val isLastShortRow = rowIdx == rows.lastIndex && rowTokens.size <= 4
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .drawBehind {
                                val y = size.height
                                drawLine(
                                    color = lineGuideColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 0.8.dp.toPx(),
                                    pathEffect = dashEffect
                                )
                            }
                            .padding(bottom = 4.dp),
                        horizontalArrangement = if (isLastShortRow) {
                            Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
                        } else {
                            Arrangement.SpaceBetween
                        },
                        verticalAlignment = Alignment.Top
                    ) {
                        rowTokens.forEach { token ->
                            when (token) {
                                is MushafToken.Word -> {
                                    val tajweedWord = remember(token.arabic, textColor, token.isMarked) {
                                        buildAnnotatedString {
                                            appendCordobaTajweedArabic(
                                                normalizeArabicForFont(token.arabic),
                                                textColor,
                                                if (token.isMarked) Color(0xFFDDF3E8) else Color.Transparent
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(horizontal = 1.dp)
                                    ) {
                                        Text(
                                            text = tajweedWord,
                                            fontSize = arabicSp.sp,
                                            fontFamily = quranFont,
                                            maxLines = 1,
                                            softWrap = false,
                                            textAlign = TextAlign.Center
                                        )
                                        if (token.translation.isNotBlank()) {
                                            Text(
                                                text = token.translation,
                                                fontSize = 8.sp,
                                                lineHeight = 9.5.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                color = subTextColor,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.widthIn(max = 68.dp)
                                            )
                                        }
                                    }
                                }

                                is MushafToken.AyahEnd -> {
                                    Column(
                                        modifier = Modifier.combinedClickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = onSingleTap,
                                            onLongClick = { onAyahLongPress(token.ayah) }
                                        ),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CordobaAyahMedallion(
                                            arabicDigits = toArabicDigits(token.ayah.number),
                                            ringColor = markerColor,
                                            textColor = textColor,
                                            quranFont = quranFont
                                        )
                                        Text(
                                            text = "${token.ayah.number}",
                                            fontSize = 8.sp,
                                            lineHeight = 9.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = subTextColor,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MushafFooterBanner(
    revelationType: String,
    isNightMode: Boolean,
    quranFont: FontFamily
) {
    val labelAr = if (revelationType.contains("Mad", ignoreCase = true)) "مَدَنِيَّةٌ" else "مَكِّيَّةٌ"
    val borderColor = if (isNightMode) Color(0xFF4B7F6E) else Color(0xFFC8A45D)
    val bgColor = if (isNightMode) Color(0xFF1A2A24) else Color(0xFFFBF3DD)
    val textColor = if (isNightMode) Color(0xFFEAF2EE) else Color(0xFF1A1E1C)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.5.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(3.dp)
            .border(0.8.dp, Color(0xFF0E7A5F).copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = labelAr,
            fontSize = 19.sp,
            fontFamily = quranFont,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
private fun CordobaAyahMedallion(
    arabicDigits: String,
    ringColor: Color,
    textColor: Color,
    quranFont: FontFamily
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .drawBehind {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension / 2f - 1.dp.toPx()
                // Outer 8-point Cordoba rosette (two rotated diamonds)
                val diamond1 = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                val sq = r * 0.72f
                val diamond2 = Path().apply {
                    moveTo(cx - sq, cy - sq)
                    lineTo(cx + sq, cy - sq)
                    lineTo(cx + sq, cy + sq)
                    lineTo(cx - sq, cy + sq)
                    close()
                }
                drawPath(diamond1, color = ringColor, style = Stroke(width = 1.4.dp.toPx()))
                drawPath(diamond2, color = ringColor, style = Stroke(width = 1.1.dp.toPx()))
                drawCircle(color = ringColor.copy(alpha = 0.14f), radius = r * 0.65f, center = Offset(cx, cy))
                drawCircle(color = ringColor, radius = r * 0.65f, center = Offset(cx, cy), style = Stroke(width = 0.9.dp.toPx()))
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = arabicDigits,
            fontSize = 11.sp,
            fontFamily = quranFont,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}
