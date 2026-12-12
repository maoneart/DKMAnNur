package id.maoneart.dkmannur.prayer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

@Composable
fun PrayerScheduleScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var location by remember { mutableStateOf(PrayerPreferences.getLocation(context)) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var nowCal by remember { mutableStateOf(Calendar.getInstance()) }
    var isUpdatingGps by remember { mutableStateOf(false) }

    var showAdzanDialog by remember { mutableStateOf(false) }
    var showQiblaDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var selectedVoice by remember { mutableStateOf(PrayerPreferences.getSelectedAdzanVoice(context)) }

    // Track notification modes per prayer ID
    var notifyModes by remember {
        mutableStateOf(
            listOf("imsak", "subuh", "terbit", "dhuha", "zuhur", "ashar", "maghrib", "isya")
                .associateWith { PrayerPreferences.getNotifyMode(context, it) }
        )
    }

    // Real-time 1-second ticker for countdown
    LaunchedEffect(Unit) {
        while (true) {
            nowCal = Calendar.getInstance()
            delay(1000L)
        }
    }

    val refreshGps: () -> Unit = {
        scope.launch {
            isUpdatingGps = true
            val fetched = PrayerLocationHelper.fetchCurrentLocation(context)
            if (fetched != null) {
                location = fetched
                PrayerAlarmScheduler.rescheduleAll(context)
                Toast.makeText(context, "Lokasi diperbarui: ${fetched.name}", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "GPS tidak aktif, pastikan lokasi dinyalakan", Toast.LENGTH_SHORT).show()
            }
            isUpdatingGps = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            refreshGps()
        } else {
            Toast.makeText(context, "Izin lokasi diperlukan untuk menyesuaikan jadwal daerah", Toast.LENGTH_SHORT).show()
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    // Auto-fetch GPS on open if permission already granted
    LaunchedEffect(Unit) {
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            val fetched = PrayerLocationHelper.fetchCurrentLocation(context)
            if (fetched != null) {
                location = fetched
                PrayerAlarmScheduler.rescheduleAll(context)
            }
        }
    }

    BackHandler { onBackToHome() }

    val nextCountdown = remember(nowCal.timeInMillis, location) {
        PrayerTimeCalculator.getNextPrayerCountdown(nowCal, location.lat, location.lon)
    }
    val daySchedule = remember(selectedDate.timeInMillis, location) {
        PrayerTimeCalculator.calculate(selectedDate, location.lat, location.lon)
    }
    val qiblaDegrees = remember(location) {
        PrayerTimeCalculator.calculateQiblaDirection(location.lat, location.lon)
    }

    if (showQiblaDialog) {
        QiblaCompassScreen(
            location = location,
            qiblaDegrees = qiblaDegrees,
            onBack = { showQiblaDialog = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Dynamic-height Emerald Gradient Header + Mosque Silhouette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0E886D), Color(0xFF07614C))
                        )
                    )
            ) {
                // Subtle mosque skyline silhouette at bottom of header
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .align(Alignment.BottomCenter)
                ) {
                    val w = size.width
                    val h = size.height
                    val path = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.65f)
                        lineTo(w * 0.12f, h * 0.65f)
                        lineTo(w * 0.14f, h * 0.28f)
                        lineTo(w * 0.16f, h * 0.65f)
                        lineTo(w * 0.30f, h * 0.65f)
                        quadraticBezierTo(w * 0.42f, h * 0.10f, w * 0.54f, h * 0.65f)
                        lineTo(w * 0.68f, h * 0.65f)
                        quadraticBezierTo(w * 0.76f, h * 0.30f, w * 0.84f, h * 0.65f)
                        lineTo(w * 0.88f, h * 0.22f)
                        lineTo(w * 0.90f, h * 0.65f)
                        lineTo(w, h * 0.65f)
                        lineTo(w, h)
                        close()
                    }
                    drawPath(path = path, color = Color(0xFF054B3A).copy(alpha = 0.35f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Action Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBackToHome) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Kembali",
                                tint = Color.White
                            )
                        }
                        Text(
                            text = "Jadwal Shalat",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = {
                            val text = buildString {
                                appendLine("Jadwal Sholat ${location.name}")
                                appendLine(PrayerTimeCalculator.formatGregorianDate(selectedDate))
                                appendLine()
                                daySchedule.entries.forEach {
                                    appendLine("${it.name}: ${it.formatted} ${daySchedule.timeZoneLabel}")
                                }
                                appendLine("\n— Aplikasi DKM An-Nur")
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Jadwal Sholat"))
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Bagikan",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Info Perhitungan",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { showAdzanDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Pilih Suara Adzan",
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Location Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFFF5252),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = location.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Next Prayer Highlight
                    Text(
                        text = "${nextCountdown.prayerName} ${nextCountdown.prayerTimeFormatted} ${nextCountdown.timeZoneLabel}",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Real-time Countdown
                    Text(
                        text = nextCountdown.countdownFormatted,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.92f),
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Update GPS & Arah Kiblat Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val hasFine = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    val hasCoarse = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.ACCESS_COARSE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasFine || hasCoarse) {
                                        refreshGps()
                                    } else {
                                        locationPermissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.ACCESS_FINE_LOCATION,
                                                Manifest.permission.ACCESS_COARSE_LOCATION
                                            )
                                        )
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MyLocation,
                                contentDescription = "Update GPS",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isUpdatingGps) "Mencari GPS..." else "Update",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { showQiblaDialog = true }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = "Arah Kiblat",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Arah Kiblat",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Floating Date Card cleanly overlapping bottom edge without covering Update / Arah Kiblat
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .offset(y = (-24).dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = {
                        selectedDate = (selectedDate.clone() as Calendar).apply {
                            add(Calendar.DAY_OF_MONTH, -1)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Hari Sebelumnya",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = PrayerTimeCalculator.formatGregorianDate(selectedDate),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        val hijri = PrayerTimeCalculator.formatHijriDate(selectedDate)
                        if (hijri.isNotEmpty()) {
                            Text(
                                text = hijri,
                                fontSize = 12.5.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(onClick = {
                        selectedDate = (selectedDate.clone() as Calendar).apply {
                            add(Calendar.DAY_OF_MONTH, 1)
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Hari Berikutnya",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        // Scrollable Prayer Time List
        Column(
            modifier = Modifier
                .weight(1f)
                .offset(y = (-12).dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            daySchedule.entries.forEach { entry ->
                val mode = notifyModes[entry.id] ?: PrayerNotifyMode.OFF
                val isNextPrayer = entry.name == nextCountdown.prayerName

                PrayerTimeRowItem(
                    entry = entry,
                    mode = mode,
                    isHighlighted = isNextPrayer,
                    onToggleNotify = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context, Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        val nextMode = mode.next()
                        PrayerPreferences.setNotifyMode(context, entry.id, nextMode)
                        notifyModes = notifyModes.toMutableMap().apply { put(entry.id, nextMode) }
                        PrayerAlarmScheduler.rescheduleAll(context)
                        val label = when (nextMode) {
                            PrayerNotifyMode.ADZAN -> "Suara Adzan aktif untuk ${entry.name}"
                            PrayerNotifyMode.BELL -> "Notifikasi pengingat aktif untuk ${entry.name}"
                            PrayerNotifyMode.OFF -> "Notifikasi ${entry.name} dinonaktifkan"
                        }
                        Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Active Adzan Voice Selector Banner
            Surface(
                onClick = { showAdzanDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = EmeraldSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EmeraldPrimary.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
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
                            .background(EmeraldDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RecordVoiceOver,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Suara Adzan Aktif",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = selectedVoice.title,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Ganti",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = EmeraldDeep,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (showAdzanDialog) {
        AdzanVoicePickerDialog(
            selectedVoice = selectedVoice,
            onSelect = { voice ->
                PrayerPreferences.setSelectedAdzanVoice(context, voice.id)
                selectedVoice = voice
                PrayerAlarmScheduler.rescheduleAll(context)
                Toast.makeText(context, "Suara adzan dipilih: ${voice.title}", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAdzanDialog = false }
        )
    }

    if (showInfoDialog) {
        PrayerInfoDialog(
            location = location,
            onDismiss = { showInfoDialog = false }
        )
    }
}

@Composable
private fun PrayerTimeRowItem(
    entry: PrayerTimeEntry,
    mode: PrayerNotifyMode,
    isHighlighted: Boolean,
    onToggleNotify: () -> Unit
) {
    val icon: ImageVector = when (entry.id) {
        "imsak" -> Icons.Rounded.NightsStay
        "subuh" -> Icons.Rounded.WbTwilight
        "terbit" -> Icons.Rounded.WbSunny
        "dhuha" -> Icons.Rounded.LightMode
        "zuhur" -> Icons.Rounded.WbSunny
        "ashar" -> Icons.Rounded.WbCloudy
        "maghrib" -> Icons.Rounded.WbTwilight
        else -> Icons.Rounded.Bedtime
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (isHighlighted) EmeraldSoft.copy(alpha = 0.65f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isHighlighted) EmeraldDeep else TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = entry.name,
            fontSize = 15.5.sp,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Medium,
            color = if (isHighlighted) EmeraldDeep else TextPrimary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = entry.formatted,
            fontSize = 15.5.sp,
            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.SemiBold,
            color = if (isHighlighted) EmeraldDeep else TextPrimary
        )
        Spacer(modifier = Modifier.width(14.dp))

        IconButton(
            onClick = onToggleNotify,
            modifier = Modifier.size(34.dp)
        ) {
            when (mode) {
                PrayerNotifyMode.ADZAN -> Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = "Suara Adzan Aktif",
                    tint = EmeraldDeep,
                    modifier = Modifier.size(22.dp)
                )
                PrayerNotifyMode.BELL -> Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifikasi Lonceng Aktif",
                    tint = TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
                PrayerNotifyMode.OFF -> Icon(
                    imageVector = Icons.Rounded.NotificationsOff,
                    contentDescription = "Notifikasi Mati",
                    tint = TextSecondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AdzanVoicePickerDialog(
    selectedVoice: AdzanVoiceOption,
    onSelect: (AdzanVoiceOption) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var playingId by remember { mutableStateOf<String?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
    }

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
                .padding(horizontal = 20.dp),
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
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Pilih Suara Adzan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Tekan ikon play untuk mendengar contoh suara adzan.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrayerPreferences.adzanVoices.forEach { voice ->
                            val isSelected = voice.id == selectedVoice.id
                            val isPlaying = playingId == voice.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) EmeraldSoft else Color(0xFFF6F9F8))
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) EmeraldDeep else DividerLight,
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelect(voice) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { onSelect(voice) },
                                    colors = RadioButtonDefaults.colors(selectedColor = EmeraldDeep)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = voice.title,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = voice.subtitle,
                                        fontSize = 11.5.sp,
                                        color = TextSecondary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        try {
                                            mediaPlayer?.stop()
                                            mediaPlayer?.release()
                                            mediaPlayer = null
                                        } catch (_: Exception) {
                                        }
                                        if (isPlaying) {
                                            playingId = null
                                        } else {
                                            val mp = MediaPlayer.create(context, voice.rawResId)
                                            mp?.setOnCompletionListener {
                                                playingId = null
                                                it.release()
                                            }
                                            mp?.start()
                                            mediaPlayer = mp
                                            playingId = voice.id
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.StopCircle else Icons.Rounded.PlayCircle,
                                        contentDescription = "Putar Contoh",
                                        tint = EmeraldDeep,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Selesai", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QiblaDirectionDialog(
    locationName: String,
    qiblaDegrees: Double,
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
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(EmeraldSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Explore,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Arah Kiblat",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = locationName,
                        fontSize = 12.5.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f°", qiblaDegrees),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep
                    )
                    Text(
                        text = "dari arah Utara (Barat Laut menuju Ka'bah)",
                        fontSize = 12.5.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerInfoDialog(
    location: SavedLocation,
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
                        text = "Metode Perhitungan",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Menggunakan standar Kementerian Agama RI (Subuh 20°, Isya 18°, Ashar Syafi'i, Ihtiyat +2 menit) yang disesuaikan otomatis dengan koordinat GPS daerah Anda.\n\nKoordinat: ${String.format(Locale.US, "%.4f, %.4f", location.lat, location.lon)}",
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        Text("Mengerti", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
