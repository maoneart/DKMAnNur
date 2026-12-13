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
import androidx.compose.ui.text.style.TextOverflow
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

                // Selamat Datang & Profil Singkat DKM An-Nur
                ProfileSectionCard(
                    icon = Icons.Rounded.Mosque,
                    title = "Selamat Datang di DKM An-Nur"
                ) {
                    Text(
                        text = "DKM Masjid An-Nur PT Indonesia Chemi-Con adalah organisasi yang bertanggung jawab untuk mengelola dan mengembangkan kegiatan keagamaan, sosial, dan kemasyarakatan di lingkungan PT Indonesia Chemi-Con.\n\nKami berkomitmen untuk menjadi pusat kegiatan keagamaan yang inklusif, edukatif, dan bermanfaat bagi karyawan dan masyarakat sekitar.",
                        fontSize = 13.5.sp,
                        lineHeight = 20.5.sp,
                        color = TextSecondary
                    )
                }

                // Sejarah & Fasilitas Masjid An-Nur
                ProfileSectionCard(
                    icon = Icons.Rounded.HistoryEdu,
                    title = "Sejarah & Fasilitas Masjid"
                ) {
                    Text(
                        text = "Masjid An-Nur PT Indonesia Chemi-Con dibangun pada tahun 2014 dengan tujuan menyediakan tempat ibadah yang nyaman dan memadai bagi karyawan dan masyarakat sekitar.",
                        fontSize = 13.5.sp,
                        lineHeight = 20.5.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Fasilitas Masjid An-Nur:",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val fasilitas = listOf(
                        "Ruang shalat yang luas dan nyaman",
                        "Fasilitas wudhu yang memadai",
                        "Perpustakaan keagamaan",
                        "Ruang kegiatan untuk pengajian dan ceramah",
                        "Fasilitas pendukung lainnya untuk kegiatan keagamaan dan sosial"
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        fasilitas.forEach { item ->
                            BulletPointItem(text = item)
                        }
                    }
                }

                // Visi & Misi DKM An-Nur
                ProfileSectionCard(
                    icon = Icons.Rounded.Flag,
                    title = "Visi & Misi DKM An-Nur"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldSoft)
                            .border(1.dp, EmeraldPrimary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "VISI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldDeep,
                                letterSpacing = 0.8.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "“Menjadi Organisasi Dakwah sebagai pusat pemantapan akidah, pengembangan ilmu, amal (sosial) dan akhlak yang mulia di lingkungan industri dan masyarakat sekitar.”",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontStyle = FontStyle.Italic,
                                lineHeight = 19.5.sp,
                                color = EmeraldDeep
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "MISI",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val misiList = listOf(
                        "Memfasilitasi prasarana ibadah dan mengkordinir sarana beribadah yang diberikan perusahaan.",
                        "Mensupport dakwah para ulama untuk mengantarkan Islam di lingkungan industri yang memiliki karakter keimanan yang kuat serta berkepribadian yang baik.",
                        "Menjaring kader, pendukung dan simpatisan da'wah Islam di lingkungan industri.",
                        "Mengadakan kegiatan yang bertujuan untuk meningkatkan kualitas keimanan, keilmuan dan pengalaman di lingkungan industri."
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        misiList.forEachIndexed { idx, misi ->
                            NumberedPointItem(number = idx + 1, text = misi)
                        }
                    }
                }

                // Beberapa Kegiatan DKM An-Nur
                ProfileSectionCard(
                    icon = Icons.Rounded.EventNote,
                    title = "Program & Kegiatan DKM An-Nur"
                ) {
                    val kegiatanList = listOf(
                        "Taklim Pekanan" to "Diisi oleh guru pengajar yang berkompeten di bidang pendidikan agama.",
                        "Tahsin (Ngaji Qur'an)" to "Program pengajian Al-Qur'an bagi karyawan agar mengerti hukum bacaan Al-Qur'an.",
                        "Taklim bagi Akhwat" to "Kajian khusus akhwat yang membahas hal-hal seputar wanita.",
                        "Kaderisasi" to "Dauroh Janaiz, Dauroh Juleha (juru sembelih halal), manajemen masjid, serta ziarah ke makam ulama.",
                        "Kajian Tematik" to "Kolaborasi bersama perusahaan dan organisasi dalam edukasi dampak negatif judi online bersama Ustadz Koh Denis Lim.",
                        "Spesial Ramadhan" to "Pelayanan pemberian takjil untuk berbuka puasa bagi karyawan."
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        kegiatanList.forEachIndexed { idx, (judul, deskripsi) ->
                            ActivityProgramItem(
                                number = idx + 1,
                                title = judul,
                                description = deskripsi
                            )
                        }
                    }
                }

                // Guru Pengajar Kami
                ProfileSectionCard(
                    icon = Icons.Rounded.School,
                    title = "Guru Pengajar Kami"
                ) {
                    val pengajarList = listOf(
                        "Habib Ahmad Zaky Bin Yahya" to R.drawable.guru_habib_zaky,
                        "Habib Abdullah Bin Fahmi Al Athos" to R.drawable.guru_habib_abdullah,
                        "Habib Haidar Bin Zein Al Athos" to R.drawable.guru_habib_haidar,
                        "Habib Musthofa Bin Sholeh Al Haddad" to R.drawable.guru_habib_musthofa,
                        "Ustadz Abi Rasim" to R.drawable.guru_ustadz_abi_rasim,
                        "Ustadzah Najmah Syahab" to R.drawable.guru_ustadzah_muslimah,
                        "Ustadzah Olis Nurhayati" to R.drawable.guru_ustadzah_muslimah
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        pengajarList.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { (nama, fotoRes) ->
                                    TeacherGridCard(
                                        name = nama,
                                        photoRes = fotoRes,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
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
                            title = "An-Nur Media Center (WhatsApp)",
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
                            value = "Dkm an-nur",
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

@Composable
private fun ProfileSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldDeep,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun BulletPointItem(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = EmeraldPrimary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun NumberedPointItem(number: Int, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(EmeraldSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$number",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldDeep
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ActivityProgramItem(
    number: Int,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6FAF8))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 1.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(EmeraldDeep),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$number",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun TeacherGridCard(
    name: String,
    photoRes: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF6FAF8))
            .border(1.dp, EmeraldPrimary.copy(alpha = 0.16f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = photoRes),
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .border(2.dp, EmeraldPrimary.copy(alpha = 0.35f), CircleShape)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp,
            textAlign = TextAlign.Center,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
