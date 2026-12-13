package id.maoneart.dkmannur.kegiatan

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*

private data class KajianScheduleItem(
    val dayLabel: String,
    val weekLabel: String,
    val speakers: List<String>,
    val badge: String? = null,
    val badgeColor: Color = Color(0xFFEC4899)
)

private data class KajianContactItem(
    val name: String,
    val role: String,
    val phoneDisplay: String,
    val waNumber: String,
    val accent: Color
)

@Composable
fun KegiatanScreen(
    initialTab: Int = 0, // 0 = Jadwal Kajian, 1 = Poster Resmi
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(initialTab) }

    BackHandler { onBackToHome() }

    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    val taklimItems = remember {
        listOf(
            KajianScheduleItem(
                dayLabel = "Rabu",
                weekLabel = "Pekan Pertama",
                speakers = listOf("Habib Abdullah Bin Fahmi Al Athos")
            ),
            KajianScheduleItem(
                dayLabel = "Kamis",
                weekLabel = "Pekan Kedua",
                speakers = listOf("Ustadz Varian Ghani")
            ),
            KajianScheduleItem(
                dayLabel = "Rabu",
                weekLabel = "Pekan Ketiga",
                speakers = listOf(
                    "Habib Haidar bin Zein Al Athos",
                    "Habib Musthofa Bin Sholeh Al Haddad"
                )
            ),
            KajianScheduleItem(
                dayLabel = "Jum'at",
                weekLabel = "Pekan Ketiga",
                speakers = listOf("Ustadzah Najmah Syahab"),
                badge = "Khusus Akhwat",
                badgeColor = Color(0xFFDB2777)
            ),
            KajianScheduleItem(
                dayLabel = "Kamis",
                weekLabel = "Pekan Keempat",
                speakers = listOf("Habib Ahmad Zaky Bin Yahya")
            )
        )
    }

    val tahsinItems = remember {
        listOf(
            KajianScheduleItem(
                dayLabel = "Rabu",
                weekLabel = "Pekan Kedua &\nPekan Keempat",
                speakers = listOf("Ustadz Abi Rasim Al Fathur"),
                badge = "Ikhwan",
                badgeColor = EmeraldDeep
            ),
            KajianScheduleItem(
                dayLabel = "Rabu",
                weekLabel = "Pekan Kedua &\nPekan Keempat",
                speakers = listOf("Ustadzah Olis Nurhayati"),
                badge = "Akhwat",
                badgeColor = Color(0xFFDB2777)
            )
        )
    }

    val contacts = remember {
        listOf(
            KajianContactItem(
                name = "An-Nur Media",
                role = "Informasi Umum DKM",
                phoneDisplay = "0812-9797-4593",
                waNumber = "6281297974593",
                accent = EmeraldDeep
            ),
            KajianContactItem(
                name = "Firman S.",
                role = "Koordinator Ta'lim",
                phoneDisplay = "0896-3601-6369",
                waNumber = "6289636016369",
                accent = Color(0xFFEA580C)
            ),
            KajianContactItem(
                name = "Aditya B. P.",
                role = "Koordinator Tahsin",
                phoneDisplay = "0822-1033-0933",
                waNumber = "6282210330933",
                accent = Color(0xFF0284C7)
            ),
            KajianContactItem(
                name = "Anggita",
                role = "Khusus Kajian Akhwat",
                phoneDisplay = "0812-8188-4189",
                waNumber = "6281281884189",
                accent = Color(0xFFDB2777)
            )
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
    ) {
        // Header
        Surface(
            color = Color(0xFF0B856A),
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
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kegiatan Masjid An-Nur",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Kajian Pekanan • Taklim & Tahsin",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                // 2-Tab Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Jadwal Kajian", "Poster Resmi").forEachIndexed { index, label ->
                        val selected = activeTab == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color.White else Color.Transparent)
                                .clickable { activeTab = index }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) EmeraldDeep else Color.White
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Highlight Waktu & Poster Preview Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clickable { activeTab = 1 }
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.poster_kegiatan),
                                contentDescription = "Poster Kajian Pekanan Masjid An-Nur INC",
                                contentScale = ContentScale.Crop,
                                alignment = Alignment.TopCenter,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xFF062E26).copy(alpha = 0.85f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Kajian Pekanan Masjid An-Nur INC",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "Waktu: 17.00 WIB ~ Selesai",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.White.copy(alpha = 0.2f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ZoomIn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Lihat Poster",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 1: Taklim
                KajianGroupCard(
                    title = "Taklim",
                    subtitle = "Kajian Rutin Pekanan",
                    accentColor = Color(0xFFEA580C),
                    items = taklimItems
                )

                // Section 2: Tahsin
                KajianGroupCard(
                    title = "Tahsin (Ngaji Al-Qur'an)",
                    subtitle = "Pembinaan Bacaan Al-Qur'an",
                    accentColor = EmeraldDeep,
                    items = tahsinItems
                )

                // Section 3: Kontak Informasi Kajian
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.ContactPhone,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kontak Informasi Kajian",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        contacts.forEach { contact ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF6FAF8))
                                    .clickable { openUrl("https://wa.me/${contact.waNumber}") }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(contact.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Chat,
                                        contentDescription = contact.name,
                                        tint = contact.accent,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${contact.name} • ${contact.role}",
                                        fontSize = 11.5.sp,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.phoneDisplay,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = "WhatsApp",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D),
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            ZoomablePosterView()
        }
    }
}

@Composable
private fun KajianGroupCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    items: List<KajianScheduleItem>
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "17.00 ~ Selesai",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF6FAF8))
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .width(108.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = item.dayLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = accentColor,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = item.weekLabel,
                                fontSize = 10.5.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (item.badge != null) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(item.badgeColor.copy(alpha = 0.15f))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = item.badge,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = item.badgeColor
                                    )
                                }
                            }
                            item.speakers.forEach { speaker ->
                                Text(
                                    text = speaker,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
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
}

@Composable
private fun ZoomablePosterView() {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A2622))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (scale * zoom).coerceIn(1f, 4f)
                        scale = newScale
                        offset = if (newScale > 1f) {
                            Offset(
                                x = (offset.x + pan.x).coerceIn(-600f, 600f),
                                y = (offset.y + pan.y).coerceIn(-800f, 800f)
                            )
                        } else {
                            Offset.Zero
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (scale > 1.1f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.2f
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.poster_kegiatan),
                contentDescription = "Poster Resmi Kajian Pekanan Masjid An-Nur INC",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y
                    )
            )
        }

        Surface(
            color = Color.White,
            shadowElevation = 6.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cubit atau ketuk 2x pada poster untuk memperbesar",
                    fontSize = 11.5.sp,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                if (scale > 1.05f) {
                    Text(
                        text = "Reset Zoom",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(EmeraldSoft)
                            .clickable {
                                scale = 1f
                                offset = Offset.Zero
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
