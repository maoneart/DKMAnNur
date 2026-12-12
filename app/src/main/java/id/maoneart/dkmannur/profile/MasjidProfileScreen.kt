package id.maoneart.dkmannur.profile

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*

@Composable
fun MasjidProfileScreen(
    initialTab: Int = 0, // 0 = Profil & Sejarah, 1 = Bagan Struktur DKM
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(initialTab) }

    BackHandler { onBackToHome() }

    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .navigationBarsPadding()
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
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToHome) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Profil Masjid & DKM An-Nur",
                            fontSize = 17.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "PT. Indonesia Chemi-Con • Periode 2025–2028",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                // 2 Tabs: Profil & Sejarah | Bagan Pengurus
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Profil & Sejarah" to 0, "Bagan Struktur DKM" to 1).forEach { (title, idx) ->
                        val selected = activeTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (selected) Color.White else Color.Transparent)
                                .clickable { activeTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color(0xFF0B856A) else Color.White
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == 0) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Photo Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(175.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.bg_masjid_soft),
                                contentDescription = "Masjid An-Nur",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xFF074E3E).copy(alpha = 0.82f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.logo_dkm),
                                    contentDescription = null,
                                    modifier = Modifier.size(46.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Masjid An-Nur",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "PT. Indonesia Chemi-Con",
                                        fontSize = 12.5.sp,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(EmeraldSoft)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "“Khidmatul Islam Wal Muslimin”",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    color = EmeraldDeep
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Kompleks PT. Indonesia Chemi-Con, Kawasan Industri EJIP (East Jakarta Industrial Park) Plot 4C, Cikarang Selatan, Kabupaten Bekasi, Jawa Barat 17550.",
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Sejarah & Peran Masjid An-Nur
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.HistoryEdu,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tentang & Sejarah Masjid An-Nur",
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Masjid An-Nur merupakan masjid perusahaan yang berdiri di dalam kompleks PT. Indonesia Chemi-Con, Kawasan Industri EJIP Plot 4C, Cikarang Selatan. Masjid ini menjadi pusat kegiatan ibadah harian, sholat Jumat, serta pembinaan rohani Islam bagi seluruh karyawan dan keluarga besar perusahaan.\n\nDikelola secara resmi oleh Dewan Kemakmuran Masjid (DKM An-Nur) dengan masa bakti periode 2025–2028, berbagai program dakwah dan sosial dijalankan melalui bidang Ta'lim, Tahsin, PHBI & Kajian Akbar, Ekonomi, Sosial & K5, Kaderisasi, serta dakwah digital melalui An-Nur Media Center.",
                            fontSize = 13.5.sp,
                            lineHeight = 21.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Quick button to view Bagan
                Surface(
                    onClick = { activeTab = 1 },
                    shape = RoundedCornerShape(16.dp),
                    color = EmeraldSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Lihat Bagan Struktur Organisasi",
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                            Text(
                                text = "Susunan Pengurus DKM An-Nur 2025–2028",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = EmeraldDeep
                        )
                    }
                }

                // Kontak & Media Sosial Resmi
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
                        Text(
                            text = "Informasi & Media Resmi DKM An-Nur",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )

                        ContactRowItem(
                            icon = Icons.Rounded.Chat,
                            title = "WhatsApp Center",
                            value = "+62 812-9797-4593",
                            tint = Color(0xFF16A34A),
                            onClick = { openUrl("https://wa.me/6281297974593") }
                        )
                        ContactRowItem(
                            icon = Icons.Rounded.PlayCircle,
                            title = "YouTube",
                            value = "AN-NUR MEDIA CENTER",
                            tint = Color(0xFFDC2626),
                            onClick = { openUrl("https://youtube.com/@an-nurmediacenter813?si=PyaXKczC6vaLJBWz") }
                        )
                        ContactRowItem(
                            icon = Icons.Rounded.PhotoCamera,
                            title = "Instagram",
                            value = "@an_nur_mediacenter",
                            tint = Color(0xFFD946EF),
                            onClick = { openUrl("https://instagram.com/an_nur_mediacenter") }
                        )
                        ContactRowItem(
                            icon = Icons.Rounded.Public,
                            title = "Facebook",
                            value = "Dkm An-nur",
                            tint = Color(0xFF2563EB),
                            onClick = { openUrl("https://facebook.com") }
                        )
                    }
                }
            }
        } else {
            // Tab 2: Bagan Struktur Organisasi DKM (Zoomable!)
            ZoomableBaganView()
        }
    }
}

@Composable
private fun ZoomableBaganView() {
    var scale by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F8F5))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(0.dp))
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
                painter = painterResource(id = R.drawable.bagan_dkm),
                contentDescription = "Struktur Organisasi DKM An-Nur 2025-2028",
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
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cubit atau ketuk 2x pada bagan untuk memperbesar",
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

@Composable
private fun ContactRowItem(
    icon: ImageVector,
    title: String,
    value: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6FAF8))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 11.sp, color = TextSecondary)
            Text(text = value, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Icon(
            imageVector = Icons.Rounded.OpenInNew,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}
