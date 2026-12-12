package id.maoneart.dkmannur.quran

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun QuranScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    var surahs by remember { mutableStateOf<List<SurahData>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedSurah by remember { mutableStateOf<SurahData?>(null) }
    var scrollToAyah by remember { mutableStateOf<Int?>(null) }
    var bookmark by remember { mutableStateOf(QuranRepository.getBookmark(context)) }
    var searchQuery by remember { mutableStateOf("") }

    // Reading settings
    var arabicFontSize by remember { mutableStateOf(27f) }
    var showLatin by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(true) }
    var showSettingsPanel by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        surahs = QuranRepository.loadAllSurahs(context)
        isLoading = false
    }

    BackHandler {
        if (selectedSurah != null) {
            selectedSurah = null
            scrollToAyah = null
            showSettingsPanel = false
        } else {
            onBackToHome()
        }
    }

    val currentSurah = selectedSurah
    if (currentSurah != null) {
        SurahDetailView(
            surah = currentSurah,
            initialAyah = scrollToAyah,
            bookmark = bookmark,
            arabicFontSize = arabicFontSize,
            showLatin = showLatin,
            showTranslation = showTranslation,
            showSettingsPanel = showSettingsPanel,
            onToggleSettings = { showSettingsPanel = !showSettingsPanel },
            onFontSizeChange = { arabicFontSize = it },
            onToggleLatin = { showLatin = !showLatin },
            onToggleTranslation = { showTranslation = !showTranslation },
            onBookmarkAyah = { ayahNum ->
                QuranRepository.saveBookmark(
                    context,
                    currentSurah.number,
                    currentSurah.latinName,
                    ayahNum
                )
                bookmark = QuranRepository.getBookmark(context)
                Toast.makeText(
                    context,
                    "Ditandai: ${currentSurah.latinName} ayat $ayahNum",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onPrevSurah = if (currentSurah.number > 1) {
                {
                    selectedSurah = surahs.getOrNull(currentSurah.number - 2)
                    scrollToAyah = null
                }
            } else null,
            onNextSurah = if (currentSurah.number < surahs.size) {
                {
                    selectedSurah = surahs.getOrNull(currentSurah.number)
                    scrollToAyah = null
                }
            } else null,
            onBack = {
                selectedSurah = null
                scrollToAyah = null
                showSettingsPanel = false
            }
        )
    } else {
        SurahListView(
            surahs = surahs,
            isLoading = isLoading,
            bookmark = bookmark,
            searchQuery = searchQuery,
            onSearchChange = { searchQuery = it },
            onOpenSurah = { surah, ayah ->
                selectedSurah = surah
                scrollToAyah = ayah
            },
            onBack = onBackToHome
        )
    }
}

@Composable
private fun SurahListView(
    surahs: List<SurahData>,
    isLoading: Boolean,
    bookmark: QuranBookmark?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenSurah: (SurahData, Int?) -> Unit,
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

                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF1F7F4))
                        .border(1.dp, DividerLight, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Cari Surat",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari surat (contoh: Yasin, Al-Kahfi, 36)...",
                                fontSize = 13.sp,
                                color = TextSecondary.copy(alpha = 0.7f)
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.5.sp,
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
                // Last Read / Bookmark Banner
                if (bookmark != null && searchQuery.isEmpty()) {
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
                            // Surah number badge
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(EmeraldSoft)
                                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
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
    onPrevSurah: (() -> Unit)?,
    onNextSurah: (() -> Unit)?,
    onBack: () -> Unit
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    LaunchedEffect(surah.number, initialAyah) {
        if (initialAyah != null && initialAyah > 0) {
            val idx = (initialAyah - 1).coerceIn(0, (surah.ayahs.size - 1).coerceAtLeast(0))
            // Account for Bismillah header item if surah != 1 and != 9
            val offset = if (surah.number != 1 && surah.number != 9) 1 else 0
            listState.scrollToItem(idx + offset)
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
                        .padding(horizontal = 16.dp, vertical = 12.dp),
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

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${surah.number}. ${surah.latinName}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${surah.meaning} • ${surah.ayahCount} Ayat",
                            fontSize = 11.5.sp,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        onClick = onToggleSettings,
                        shape = RoundedCornerShape(12.dp),
                        color = if (showSettingsPanel) EmeraldDeep else EmeraldSoft,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Pengaturan Teks",
                                tint = if (showSettingsPanel) Color.White else EmeraldDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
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
                AnimatedVisibility(visible = showSettingsPanel) {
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
        }

        // Ayahs List
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            if (surah.number != 1 && surah.number != 9) {
                item {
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
            }

            items(surah.ayahs, key = { it.number }) { ayah ->
                val isBookmarked = bookmark?.surahNumber == surah.number && bookmark.ayahNumber == ayah.number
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
                        // Top bar: Ayah number + Copy & Bookmark buttons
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
                                    text = "Ayat ${ayah.number}",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(
                                    onClick = {
                                        val copied = "${surah.latinName} Ayat ${ayah.number}\n${ayah.arabic}\n\n\"${ayah.indonesia}\""
                                        clipboard.setText(AnnotatedString(copied))
                                        Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                                    },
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
                                    onClick = { onBookmarkAyah(ayah.number) },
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

                        // Arabic Text
                        Text(
                            text = ayah.arabic,
                            fontSize = arabicFontSize.sp,
                            lineHeight = (arabicFontSize * 1.65f).sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (showLatin) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = ayah.latin,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldDeep
                            )
                        }

                        if (showTranslation) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = ayah.indonesia,
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = TextSecondary
                            )
                        }
                    }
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
