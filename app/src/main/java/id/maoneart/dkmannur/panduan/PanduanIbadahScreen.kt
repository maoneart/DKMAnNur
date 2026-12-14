package id.maoneart.dkmannur.panduan

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

private val PanduanBg = Color(0xFFF2F5F4)
private val PanduanHairline = Color(0xFFE4ECE8)
private val PanduanSearchFill = Color(0xFFE9F0ED)

private data class IbadahStep(
    val title: String,
    val description: String,
    val arabic: String,
    val latin: String,
    val translation: String
)

private data class IbadahGuide(
    val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val summary: String,
    val steps: List<IbadahStep>
)

private suspend fun loadPanduanIbadah(context: Context): List<IbadahGuide> = withContext(Dispatchers.IO) {
    try {
        val raw = context.assets.open("panduan_ibadah.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val arr = root.optJSONArray("guides") ?: return@withContext emptyList()
        val list = ArrayList<IbadahGuide>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val stepsArr = obj.optJSONArray("steps")
            val steps = mutableListOf<IbadahStep>()
            if (stepsArr != null) {
                for (j in 0 until stepsArr.length()) {
                    val s = stepsArr.getJSONObject(j)
                    steps.add(
                        IbadahStep(
                            title = s.optString("title", "").trim(),
                            description = s.optString("description", "").trim(),
                            arabic = s.optString("arabic", "").trim(),
                            latin = s.optString("latin", "").trim(),
                            translation = s.optString("translation", "").trim()
                        )
                    )
                }
            }
            list.add(
                IbadahGuide(
                    id = obj.optString("id", "guide_$i"),
                    category = obj.optString("category", "Umum"),
                    title = obj.optString("title", ""),
                    subtitle = obj.optString("subtitle", ""),
                    summary = obj.optString("summary", ""),
                    steps = steps
                )
            )
        }
        list
    } catch (_: Exception) {
        emptyList()
    }
}

private fun categoryAccentColor(category: String): Color = when (category) {
    "Thaharah" -> Color(0xFF0284C7)
    "Sholat Wajib" -> EmeraldDeep
    "Hari Raya & Jenazah" -> Color(0xFFD97706)
    "Sholat Sunnah" -> Color(0xFF7C3AED)
    else -> EmeraldDeep
}

@Composable
fun PanduanIbadahScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var guides by remember { mutableStateOf<List<IbadahGuide>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGuideId by remember { mutableStateOf<String?>(null) }
    var arabicFontSize by remember { mutableFloatStateOf(24f) }

    LaunchedEffect(Unit) {
        guides = loadPanduanIbadah(context)
        isLoading = false
    }

    val categories = remember(guides) {
        listOf("Semua") + guides.map { it.category }.distinct()
    }

    val trimmedQuery = searchQuery.trim()
    val filteredGuides = remember(guides, selectedCategory, trimmedQuery) {
        guides.filter { guide ->
            val matchCat = selectedCategory == "Semua" || guide.category == selectedCategory
            val matchQuery = if (trimmedQuery.isEmpty()) {
                true
            } else {
                guide.title.contains(trimmedQuery, ignoreCase = true) ||
                    guide.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                    guide.summary.contains(trimmedQuery, ignoreCase = true) ||
                    guide.category.contains(trimmedQuery, ignoreCase = true) ||
                    guide.steps.any { it.title.contains(trimmedQuery, ignoreCase = true) }
            }
            matchCat && matchQuery
        }
    }

    val selectedGuide = guides.find { it.id == selectedGuideId }

    BackHandler {
        when {
            selectedGuideId != null -> selectedGuideId = null
            searchQuery.isNotEmpty() -> {
                searchQuery = ""
                focusManager.clearFocus()
            }
            else -> onBackToHome()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PanduanBg)
            .navigationBarsPadding()
    ) {
        // Frosted Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.96f))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(PanduanSearchFill)
                        .clickable {
                            if (selectedGuideId != null) {
                                selectedGuideId = null
                            } else {
                                onBackToHome()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = EmeraldDeep,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedGuide?.title ?: "Panduan Ibadah Praktis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.3).sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = selectedGuide?.category ?: "Thaharah, Sholat 5 Waktu, Hari Raya & Sunnah",
                        fontSize = 11.5.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (selectedGuide != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(PanduanSearchFill)
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    arabicFontSize = (arabicFontSize - 2f).coerceAtLeast(18f)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A-",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .clickable {
                                    arabicFontSize = (arabicFontSize + 2f).coerceAtMost(34f)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "A+",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                    }
                }
            }

            if (selectedGuide == null) {
                // iOS Capsule Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 10.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(PanduanSearchFill)
                        .border(
                            width = 1.dp,
                            color = if (searchQuery.isNotEmpty()) {
                                EmeraldPrimary.copy(alpha = 0.45f)
                            } else {
                                Color.Transparent
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Cari",
                        tint = if (searchQuery.isNotEmpty()) EmeraldDeep else TextSecondary.copy(alpha = 0.75f),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari: Subuh, Idul Adha, Jenazah, Dhuha...",
                                fontSize = 13.sp,
                                color = TextSecondary.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary
                            ),
                            cursorBrush = SolidColor(EmeraldDeep),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(TextSecondary.copy(alpha = 0.22f))
                                .clickable { searchQuery = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus",
                                tint = TextPrimary,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val active = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (active) EmeraldDeep else PanduanSearchFill)
                                .clickable { selectedCategory = cat }
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else TextPrimary
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.8.dp, color = PanduanHairline)
        }

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = EmeraldDeep)
            }
        } else if (selectedGuide == null) {
            if (filteredGuides.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(PanduanSearchFill),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SearchOff,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Panduan tidak ditemukan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Coba kata kunci lain atau pilih kategori Semua.",
                            fontSize = 12.5.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredGuides, key = { it.id }) { guide ->
                        val accent = categoryAccentColor(guide.category)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .border(1.dp, PanduanHairline, RoundedCornerShape(20.dp))
                                .clickable {
                                    focusManager.clearFocus()
                                    selectedGuideId = guide.id
                                }
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (guide.category) {
                                        "Thaharah" -> Icons.Rounded.WaterDrop
                                        "Sholat Wajib" -> Icons.Rounded.Mosque
                                        "Hari Raya & Jenazah" -> Icons.Rounded.AutoAwesome
                                        else -> Icons.Rounded.MenuBook
                                    },
                                    contentDescription = guide.category,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(accent.copy(alpha = 0.12f))
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = guide.category,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${guide.steps.size} langkah",
                                        fontSize = 10.5.sp,
                                        color = TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = guide.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = guide.subtitle,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = TextSecondary.copy(alpha = 0.55f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        } else {
            val accent = categoryAccentColor(selectedGuide.category)
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (selectedGuide.summary.isNotBlank()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(accent.copy(alpha = 0.10f))
                                .border(1.dp, accent.copy(alpha = 0.22f), RoundedCornerShape(18.dp))
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = selectedGuide.summary,
                                    fontSize = 12.5.sp,
                                    lineHeight = 19.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    selectedGuide.steps,
                    key = { idx, step -> "${selectedGuide.id}_${idx}_${step.title}" }
                ) { idx, step ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .border(1.dp, PanduanHairline, RoundedCornerShape(20.dp))
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${idx + 1}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step.title,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }
                            if (step.arabic.isNotBlank()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = {
                                        val copyText = buildString {
                                            append("${selectedGuide.title} — ${step.title}\n\n")
                                            append(step.arabic)
                                            if (step.latin.isNotBlank()) append("\n\n${step.latin}")
                                            if (step.translation.isNotBlank()) append("\n\n\"${step.translation}\"")
                                        }
                                        clipboard.setText(AnnotatedString(copyText))
                                        Toast.makeText(context, "Bacaan disalin", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Salin",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        if (step.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = step.description,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = TextSecondary
                            )
                        }

                        if (step.arabic.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF7FBF9))
                                    .border(1.dp, PanduanHairline, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = step.arabic,
                                    fontSize = arabicFontSize.sp,
                                    fontFamily = quranFont,
                                    lineHeight = (arabicFontSize * 1.9f).sp,
                                    color = TextPrimary,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (step.latin.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = step.latin,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldDeep
                            )
                        }

                        if (step.translation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = step.translation,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
