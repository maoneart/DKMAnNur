package id.maoneart.dkmannur.tasbih

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class WiridItem(
    val id: String,
    val title: String,
    val arabic: String,
    val target: Int,
    val count: Int = 0
)

object TasbihRepository {
    private const val PREF_NAME = "dkm_tasbih_prefs"
    private const val KEY_WIRIDS = "wirid_list"
    private const val KEY_SOUND = "tasbih_sound"
    private const val KEY_VIBRATE = "tasbih_vibrate"

    private val defaultWirids = listOf(
        WiridItem("subhanallah", "Subhanallah", "سُبْحَانَ اللّٰهِ", 33, 0),
        WiridItem("alhamdulillah", "Alhamdulillah", "الْحَمْدُ لِلّٰهِ", 33, 0),
        WiridItem("allahuakbar", "Allahu Akbar", "اَللّٰهُ أَكْبَرُ", 33, 0),
        WiridItem("istighfar", "Astaghfirullahal 'Adzim", "أَسْتَغْفِرُ اللّٰهَ الْعَظِيمَ", 33, 0),
        WiridItem("tahlil", "Laa ilaaha illallah", "لَا إِلٰهَ إِلَّا اللّٰهُ", 100, 0)
    )

    fun getWirids(context: Context): List<WiridItem> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_WIRIDS, null) ?: return defaultWirids
        return try {
            val arr = JSONArray(raw)
            val list = (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                WiridItem(
                    id = obj.getString("id"),
                    title = obj.getString("t"),
                    arabic = obj.optString("ar", ""),
                    target = obj.optInt("tg", 33).coerceAtLeast(1),
                    count = obj.optInt("c", 0).coerceAtLeast(0)
                )
            }
            if (list.isEmpty()) defaultWirids else list
        } catch (_: Exception) {
            defaultWirids
        }
    }

    fun saveWirids(context: Context, list: List<WiridItem>) {
        val arr = JSONArray()
        list.forEach { w ->
            arr.put(
                JSONObject().apply {
                    put("id", w.id)
                    put("t", w.title)
                    put("ar", w.arabic)
                    put("tg", w.target)
                    put("c", w.count)
                }
            )
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_WIRIDS, arr.toString())
            .apply()
    }

    fun isSoundEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean(KEY_SOUND, true)

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND, enabled)
            .apply()
    }

    fun isVibrateEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getBoolean(KEY_VIBRATE, true)

    fun setVibrateEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_VIBRATE, enabled)
            .apply()
    }
}

@Suppress("DEPRECATION")
private fun triggerTasbihVibration(context: Context, isTargetReached: Boolean) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (isTargetReached) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0L, 120L, 60L, 180L), -1)
                )
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(75L, 255))
            }
        } else {
            vibrator.vibrate(if (isTargetReached) 220L else 75L)
        }
    } catch (_: Exception) {
    }
}

@Composable
fun TasbihScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var wirids by remember { mutableStateOf(TasbihRepository.getWirids(context)) }
    var soundEnabled by remember { mutableStateOf(TasbihRepository.isSoundEnabled(context)) }
    var vibrateEnabled by remember { mutableStateOf(TasbihRepository.isVibrateEnabled(context)) }

    var showWiridListDialog by remember { mutableStateOf(false) }
    var showAddWiridDialog by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { wirids.size.coerceAtLeast(1) })

    val soundPool = remember {
        SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .build()
    }
    val clickSoundId = remember(soundPool) { soundPool.load(context, R.raw.tasbih_click, 1) }
    val doneSoundId = remember(soundPool) { soundPool.load(context, R.raw.tasbih_done, 1) }

    DisposableEffect(soundPool) {
        onDispose {
            runCatching { soundPool.release() }
        }
    }

    BackHandler { onBackToHome() }

    val updateWiridAt: (Int, (WiridItem) -> WiridItem) -> Unit = { idx, transform ->
        if (idx in wirids.indices) {
            val updated = wirids.toMutableList()
            updated[idx] = transform(updated[idx])
            wirids = updated
            TasbihRepository.saveWirids(context, updated)
        }
    }

    val currentWirid = wirids.getOrNull(pagerState.currentPage)

    Box(modifier = Modifier.fillMaxSize()) {
        // Responsive Masjid An-Nur background
        Image(
            painter = painterResource(id = R.drawable.bg_masjid_soft),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = 0.78f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Emerald Top Bar matching Tashbih.jpg
            Surface(
                color = Color(0xFF0B856A),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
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

                    Text(
                        text = "Tasbih",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(onClick = { showWiridListDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Checklist,
                            contentDescription = "Daftar Wirid",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = { showAddWiridDialog = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Tambah Wirid",
                            tint = Color.White
                        )
                    }
                }
            }

            // Swipeable HorizontalPager for each Wirid!
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val wirid = wirids.getOrNull(pageIndex) ?: return@HorizontalPager
                val progress = (wirid.count.toFloat() / wirid.target.toFloat()).coerceIn(0f, 1f)
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(durationMillis = 180),
                    label = "tasbihProgress"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val nextCount = if (wirid.count >= wirid.target) 1 else wirid.count + 1
                            val reachedTarget = nextCount == wirid.target
                            updateWiridAt(pageIndex) { it.copy(count = nextCount) }

                            if (vibrateEnabled) {
                                triggerTasbihVibration(context, reachedTarget)
                            }
                            if (soundEnabled) {
                                runCatching {
                                    soundPool.play(
                                        if (reachedTarget) doneSoundId else clickSoundId,
                                        1.0f,
                                        1.0f,
                                        1,
                                        0,
                                        1.0f
                                    )
                                }
                            }
                        }
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Wirid Title & Slide Arrows
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                if (pageIndex > 0) {
                                    scope.launch { pagerState.animateScrollToPage(pageIndex - 1) }
                                }
                            },
                            enabled = pageIndex > 0
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "Wirid Sebelumnya",
                                tint = if (pageIndex > 0) Color(0xFF0B856A) else Color.Transparent,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = wirid.title,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (wirid.arabic.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = wirid.arabic,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldDeep,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                if (pageIndex < wirids.lastIndex) {
                                    scope.launch { pagerState.animateScrollToPage(pageIndex + 1) }
                                }
                            },
                            enabled = pageIndex < wirids.lastIndex
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "Wirid Berikutnya",
                                tint = if (pageIndex < wirids.lastIndex) Color(0xFF0B856A) else Color.Transparent,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.weight(0.4f))

                    // Responsive Circular Tasbih Counter matching Tashbih.jpg
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(2.6f),
                        contentAlignment = Alignment.Center
                    ) {
                        val ringSize = minOf(maxWidth * 0.72f, maxHeight * 0.92f, 256.dp)
                        Box(
                            modifier = Modifier
                                .size(ringSize)
                                .shadow(10.dp, CircleShape)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.96f)),
                            contentAlignment = Alignment.Center
                        ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            val strokeW = 10.dp.toPx()
                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                            val topLeft = Offset(strokeW / 2f, strokeW / 2f)

                            // Track ring
                            drawArc(
                                color = Color(0xFFECEFF1),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )

                            // Active progress arc
                            drawArc(
                                color = Color(0xFF0B856A),
                                startAngle = -90f,
                                sweepAngle = animatedProgress * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${wirid.count}",
                                fontSize = 62.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "/ ${wirid.target}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                        }
                    }
                    }

                    Spacer(modifier = Modifier.weight(0.4f))

                    // Pager indicator dots
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(wirids.size) { idx ->
                            val isSel = idx == pageIndex
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(if (isSel) 18.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSel) Color(0xFF0B856A) else Color(0xFF0B856A).copy(alpha = 0.25f)
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Ketuk layar untuk menghitung • Geser kanan/kiri untuk ganti wirid",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Action Bar matching Tashbih.jpg
            Surface(
                color = Color.White,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    TasbihBottomAction(
                        icon = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        label = if (soundEnabled) "Suara: On" else "Suara: Off",
                        tint = if (soundEnabled) Color(0xFF0B856A) else TextSecondary,
                        onClick = {
                            soundEnabled = !soundEnabled
                            TasbihRepository.setSoundEnabled(context, soundEnabled)
                        }
                    )

                    TasbihBottomAction(
                        icon = Icons.Rounded.Vibration,
                        label = if (vibrateEnabled) "Getar: On" else "Getar: Off",
                        tint = if (vibrateEnabled) Color(0xFF0B856A) else TextSecondary,
                        onClick = {
                            vibrateEnabled = !vibrateEnabled
                            TasbihRepository.setVibrateEnabled(context, vibrateEnabled)
                        }
                    )

                    TasbihBottomAction(
                        icon = Icons.Rounded.RemoveCircleOutline,
                        label = "Kurangi",
                        tint = TextPrimary,
                        onClick = {
                            if (currentWirid != null && currentWirid.count > 0) {
                                updateWiridAt(pagerState.currentPage) {
                                    it.copy(count = (it.count - 1).coerceAtLeast(0))
                                }
                            }
                        }
                    )

                    TasbihBottomAction(
                        icon = Icons.Rounded.Refresh,
                        label = "Reset",
                        tint = TextPrimary,
                        onClick = {
                            if (currentWirid != null) {
                                updateWiridAt(pagerState.currentPage) { it.copy(count = 0) }
                                Toast.makeText(context, "Hitungan ${currentWirid.title} direset", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }

    if (showWiridListDialog) {
        WiridListDialog(
            wirids = wirids,
            activeIndex = pagerState.currentPage,
            onSelect = { idx ->
                showWiridListDialog = false
                scope.launch { pagerState.animateScrollToPage(idx) }
            },
            onDelete = { idx ->
                if (wirids.size <= 1) {
                    Toast.makeText(context, "Minimal harus ada 1 wirid", Toast.LENGTH_SHORT).show()
                } else {
                    val updated = wirids.toMutableList().apply { removeAt(idx) }
                    wirids = updated
                    TasbihRepository.saveWirids(context, updated)
                }
            },
            onAddClick = {
                showWiridListDialog = false
                showAddWiridDialog = true
            },
            onDismiss = { showWiridListDialog = false }
        )
    }

    if (showAddWiridDialog) {
        AddWiridDialog(
            onSave = { title, arabic, target ->
                val newItem = WiridItem(
                    id = "custom_${System.currentTimeMillis()}",
                    title = title,
                    arabic = arabic,
                    target = target,
                    count = 0
                )
                val updated = wirids + newItem
                wirids = updated
                TasbihRepository.saveWirids(context, updated)
                showAddWiridDialog = false
                scope.launch { pagerState.animateScrollToPage(updated.lastIndex) }
                Toast.makeText(context, "Wirid \"$title\" ditambahkan", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showAddWiridDialog = false }
        )
    }
}

@Composable
private fun TasbihBottomAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary
        )
    }
}

@Composable
private fun WiridListDialog(
    wirids: List<WiridItem>,
    activeIndex: Int,
    onSelect: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onAddClick: () -> Unit,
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Daftar Wirid",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        TextButton(onClick = onAddClick) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = EmeraldDeep, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tambah", color = EmeraldDeep, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(wirids) { idx, w ->
                            val isActive = idx == activeIndex
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isActive) EmeraldSoft else Color(0xFFF6F9F8))
                                    .border(
                                        1.dp,
                                        if (isActive) EmeraldDeep else DividerLight,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelect(idx) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = w.title,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Hitungan: ${w.count} / ${w.target}",
                                        fontSize = 11.5.sp,
                                        color = EmeraldDeep
                                    )
                                }
                                if (w.arabic.isNotBlank()) {
                                    Text(
                                        text = w.arabic,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                IconButton(
                                    onClick = { onDelete(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Hapus",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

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
private fun AddWiridDialog(
    onSave: (String, String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("33") }
    val targetNum = targetText.toIntOrNull()
    val valid = title.isNotBlank() && targetNum != null && targetNum > 0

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
                        text = "Tambah Wirid Baru",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Nama Wirid (contoh: Shalawat Nabi)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text("Teks Arab (opsional)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = targetText,
                        onValueChange = { v ->
                            if (v.all { it.isDigit() } && v.length <= 4) targetText = v
                        },
                        label = { Text("Target Hitungan (contoh: 33, 99, 100)") },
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
                            Text("Batal", color = TextPrimary)
                        }
                        Button(
                            onClick = {
                                if (valid && targetNum != null) {
                                    onSave(title.trim(), arabic.trim(), targetNum)
                                }
                            },
                            enabled = valid,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Simpan", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
