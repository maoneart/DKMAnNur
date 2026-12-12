package id.maoneart.dkmannur.quran

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.launch

@Composable
fun QuranScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<SurahData>>(emptyList()) }
    var juzList by remember { mutableStateOf<List<JuzData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // 0 = Tab Surah (Arab saja), 1 = Tab Juz (Arab + Latin + Terjemah)
    var activeTab by remember { mutableStateOf(0) }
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
                initialAyah = scrollToAyah,
                bookmark = bookmark,
                arabicFontSize = arabicFontSize,
                showLatin = surahShowLatin,
                showTranslation = surahShowTranslation,
                showSettingsPanel = showSettingsPanel,
                onToggleSettings = { showSettingsPanel = !showSettingsPanel },
                onFontSizeChange = { arabicFontSize = it },
                onToggleLatin = { surahShowLatin = !surahShowLatin },
                onToggleTranslation = { surahShowTranslation = !surahShowTranslation },
                onBookmarkAyah = { ayahNum ->
                    QuranRepository.saveBookmark(
                        context,
                        currentSurah.number,
                        currentSurah.latinName,
                        ayahNum
                    )
                    QuranRepository.recordSurahHistory(
                        context,
                        currentSurah.number,
                        currentSurah.latinName,
                        currentSurah.arabicName,
                        ayahNum
                    )
                    bookmark = QuranRepository.getBookmark(context)
                    surahHistory = QuranRepository.getSurahHistory(context)
                    Toast.makeText(
                        context,
                        "Ditandai: ${currentSurah.latinName} ayat $ayahNum",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                onRecordProgress = { ayahNum ->
                    QuranRepository.recordSurahHistory(
                        context,
                        currentSurah.number,
                        currentSurah.latinName,
                        currentSurah.arabicName,
                        ayahNum
                    )
                    surahHistory = QuranRepository.getSurahHistory(context)
                },
                onPrevSurah = if (currentSurah.number > 1) {
                    {
                        val prev = surahs.getOrNull(currentSurah.number - 2)
                        if (prev != null) {
                            QuranRepository.recordSurahHistory(context, prev.number, prev.latinName, prev.arabicName, 1)
                            surahHistory = QuranRepository.getSurahHistory(context)
                        }
                        selectedSurah = prev
                        scrollToAyah = null
                    }
                } else null,
                onNextSurah = if (currentSurah.number < surahs.size) {
                    {
                        val next = surahs.getOrNull(currentSurah.number)
                        if (next != null) {
                            QuranRepository.recordSurahHistory(context, next.number, next.latinName, next.arabicName, 1)
                            surahHistory = QuranRepository.getSurahHistory(context)
                        }
                        selectedSurah = next
                        scrollToAyah = null
                    }
                } else null,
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

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EmeraldSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Offline",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Tab Switcher: Surah, Juz, Riwayat
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFEEF6F2))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val tabs = listOf(
                        "Surah" to 0,
                        "Juz" to 1,
                        "Riwayat" to 2
                    )
                    tabs.forEach { (label, idx) ->
                        val selected = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(11.dp))
                                .background(if (selected) EmeraldDeep else Color.Transparent)
                                .clickable { onTabChange(idx) }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (selected) Color.White else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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

@Composable
private fun SurahDetailView(
    surah: SurahData,
    initialAyah: Int?,
    bookmark: QuranBookmark?,
    arabicFontSize: Float,
    showLatin: Boolean,
    showTranslation: Boolean,
    showSettingsPanel: Boolean,
    onToggleSettings: () -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleLatin: () -> Unit,
    onToggleTranslation: () -> Unit,
    onBookmarkAyah: (Int) -> Unit,
    onRecordProgress: (Int) -> Unit,
    onPrevSurah: (() -> Unit)?,
    onNextSurah: (() -> Unit)?,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var showJumpDialog by remember { mutableStateOf(false) }
    var highlightedAyah by remember(surah.number) { mutableStateOf(initialAyah) }
    var tappedAyah by remember { mutableStateOf<AyahData?>(null) }

    val isMushafMode = !showLatin && !showTranslation
    val mushafBlockSize = 12
    val mushafChunks = remember(surah.number) {
        surah.ayahs.chunked(mushafBlockSize)
    }

    val hasBismillah = surah.number != 1 && surah.number != 9
    // In Mushaf mode item 0 is MushafSurahHeaderCard (and Bismillah if hasBismillah), then chunks
    // In Card mode item 0 is Bismillah (if hasBismillah), then individual ayahs
    val cardOffset = if (hasBismillah) 1 else 0
    val mushafOffset = if (hasBismillah) 2 else 1

    LaunchedEffect(surah.number, initialAyah, isMushafMode) {
        highlightedAyah = initialAyah
        if (initialAyah != null && initialAyah > 0) {
            if (isMushafMode) {
                val chunkIdx = ((initialAyah - 1) / mushafBlockSize)
                    .coerceIn(0, (mushafChunks.size - 1).coerceAtLeast(0))
                listState.scrollToItem(chunkIdx + mushafOffset)
            } else {
                val idx = (initialAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
                listState.scrollToItem(idx + cardOffset)
            }
        } else {
            listState.scrollToItem(0)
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
                            text = "${surah.number}. ${surah.latinName}",
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${surah.meaning} • ${surah.ayahCount} Ayat",
                            fontSize = 11.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Pindah Ayat Button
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

        // Ayahs List (Mode Mushaf vs Mode Kartu)
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(if (isMushafMode) 10.dp else 12.dp),
            modifier = Modifier
                .fillMaxSize()
                .background(if (isMushafMode) Color(0xFFF7F2E7) else MintBackground)
        ) {
            if (isMushafMode) {
                item {
                    MushafSurahHeaderCard(surah = surah)
                }
                if (hasBismillah) {
                    item {
                        MushafBismillahBanner()
                    }
                }
                itemsIndexed(mushafChunks, key = { idx, _ -> "mushaf_${surah.number}_$idx" }) { _, chunk ->
                    val bookmarkedInSurah =
                        if (bookmark?.surahNumber == surah.number) bookmark.ayahNumber else null
                    MushafParagraphBlock(
                        ayahs = chunk,
                        arabicFontSize = arabicFontSize,
                        highlightedAyah = highlightedAyah,
                        bookmarkedAyah = bookmarkedInSurah,
                        onAyahTap = { ayah -> tappedAyah = ayah }
                    )
                }
            } else {
                if (hasBismillah) {
                    item {
                        BismillahBanner()
                    }
                }

                items(surah.ayahs, key = { it.number }) { ayah ->
                    val isBookmarked =
                        bookmark?.surahNumber == surah.number && bookmark.ayahNumber == ayah.number
                    AyahCard(
                        badgeText = "Ayat ${ayah.number}",
                        arabic = ayah.arabic,
                        latin = ayah.latin,
                        indonesia = ayah.indonesia,
                        arabicFontSize = arabicFontSize,
                        showLatin = showLatin,
                        showTranslation = showTranslation,
                        isBookmarked = isBookmarked,
                        onCopy = {
                            val copied =
                                "${surah.latinName} Ayat ${ayah.number}\n${ayah.arabic}\n\n\"${ayah.indonesia}\""
                            clipboard.setText(AnnotatedString(copied))
                            Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                        },
                        onBookmark = { onBookmarkAyah(ayah.number) }
                    )
                }
            }

            // Bottom Surah Navigation
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onPrevSurah != null) {
                        OutlinedButton(
                            onClick = {
                                scope.launch { listState.scrollToItem(0) }
                                onPrevSurah()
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
                                text = "Surat Sebelumnya",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldDeep
                            )
                        }
                    }
                    if (onNextSurah != null) {
                        Button(
                            onClick = {
                                scope.launch { listState.scrollToItem(0) }
                                onNextSurah()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text(
                                text = "Surat Berikutnya",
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
        JumpToAyahDialog(
            title = "Pindah Ayat (${surah.latinName})",
            maxAyah = surah.ayahCount,
            onJump = { targetAyah ->
                showJumpDialog = false
                highlightedAyah = targetAyah
                onRecordProgress(targetAyah)
                scope.launch {
                    if (isMushafMode) {
                        val chunkIdx = ((targetAyah - 1) / mushafBlockSize)
                            .coerceIn(0, (mushafChunks.size - 1).coerceAtLeast(0))
                        listState.animateScrollToItem(chunkIdx + mushafOffset)
                    } else {
                        val idx = (targetAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
                        listState.animateScrollToItem(idx + cardOffset)
                    }
                }
            },
            onDismiss = { showJumpDialog = false }
        )
    }

    val activeTapped = tappedAyah
    if (activeTapped != null) {
        MushafAyahActionDialog(
            surahName = surah.latinName,
            ayah = activeTapped,
            onBookmark = {
                onBookmarkAyah(activeTapped.number)
                highlightedAyah = activeTapped.number
                tappedAyah = null
            },
            onCopy = {
                val copied =
                    "${surah.latinName} Ayat ${activeTapped.number}\n${activeTapped.arabic}\n\n\"${activeTapped.indonesia}\""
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
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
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

            Text(
                text = arabic,
                fontSize = arabicFontSize.sp,
                lineHeight = (arabicFontSize * 1.68f).sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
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

private fun toArabicDigits(number: Int): String {
    val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return number.toString().map { ch ->
        if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
    }.joinToString("")
}

@Composable
private fun MushafSurahHeaderCard(surah: SurahData) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFFFFFCF5))
            .border(2.dp, EmeraldDeep, RoundedCornerShape(18.dp))
            .padding(4.dp)
            .border(1.dp, GoldAccent.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFFECF7F1), Color(0xFFFFFCF5), Color(0xFFECF7F1))
                ),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = surah.revelationPlace,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldDeep
                )
                Text(
                    text = "${surah.ayahCount} Ayat",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = surah.arabicName,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep
                )
                Text(
                    text = "${surah.latinName} (${surah.meaning})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(EmeraldDeep),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = toArabicDigits(surah.number),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun MushafBismillahBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFFFCF5))
            .border(1.dp, Color(0xFFD9CBB0), RoundedCornerShape(14.dp))
            .padding(vertical = 12.dp, horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = EmeraldDeep,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun MushafParagraphBlock(
    ayahs: List<AyahData>,
    arabicFontSize: Float,
    highlightedAyah: Int?,
    bookmarkedAyah: Int?,
    onAyahTap: (AyahData) -> Unit
) {
    val annotatedText = remember(ayahs, arabicFontSize, highlightedAyah, bookmarkedAyah) {
        buildAnnotatedString {
            ayahs.forEachIndexed { idx, ayah ->
                val isMarked = ayah.number == highlightedAyah || ayah.number == bookmarkedAyah
                pushStringAnnotation(tag = "AYAH", annotation = ayah.number.toString())
                withStyle(
                    SpanStyle(
                        color = if (isMarked) EmeraldDeep else Color(0xFF151E1B),
                        background = if (isMarked) Color(0xFFDDF3E8) else Color.Transparent,
                        fontWeight = if (isMarked) FontWeight.SemiBold else FontWeight.Normal
                    )
                ) {
                    append(ayah.arabic.trim())
                }
                append(" ")
                withStyle(
                    SpanStyle(
                        color = EmeraldDeep,
                        fontWeight = FontWeight.Bold,
                        fontSize = (arabicFontSize * 0.82f).sp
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFFFFCF5))
            .border(1.5.dp, Color(0xFFD6C9AF), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            @Suppress("DEPRECATION")
            ClickableText(
                text = annotatedText,
                style = TextStyle(
                    fontSize = arabicFontSize.sp,
                    lineHeight = (arabicFontSize * 1.85f).sp,
                    textAlign = TextAlign.Justify
                ),
                modifier = Modifier.fillMaxWidth(),
                onClick = { offset ->
                    annotatedText.getStringAnnotations(tag = "AYAH", start = offset, end = offset)
                        .firstOrNull()
                        ?.let { ann ->
                            val ayahNum = ann.item.toIntOrNull()
                            val found = ayahs.find { it.number == ayahNum }
                            if (found != null) onAyahTap(found)
                        }
                }
            )
        }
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
                        text = ayah.arabic,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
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
