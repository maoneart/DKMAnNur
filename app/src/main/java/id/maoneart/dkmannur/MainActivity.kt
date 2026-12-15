package id.maoneart.dkmannur

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.ContextCompat
import id.maoneart.dkmannur.calendar.HijriCalendarScreen
import id.maoneart.dkmannur.hadith.DailyHadith
import id.maoneart.dkmannur.hadith.DailyHadithRepository
import id.maoneart.dkmannur.media.MediaShareScreen
import id.maoneart.dkmannur.menu.AllMenusScreen
import id.maoneart.dkmannur.menu.DkmMenuItem
import id.maoneart.dkmannur.menu.MenuCatalog
import id.maoneart.dkmannur.menu.MenuPreferences
import id.maoneart.dkmannur.prayer.NextPrayerCountdown
import id.maoneart.dkmannur.prayer.PrayerAlarmScheduler
import id.maoneart.dkmannur.prayer.PrayerLocationHelper
import id.maoneart.dkmannur.prayer.PrayerPreferences
import id.maoneart.dkmannur.prayer.PrayerScheduleScreen
import id.maoneart.dkmannur.prayer.PrayerTimeCalculator
import id.maoneart.dkmannur.prayer.QiblaCompassScreen
import id.maoneart.dkmannur.profile.MasjidProfileScreen
import java.util.Calendar
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.maoneart.dkmannur.quran.QuranScreen
import id.maoneart.dkmannur.maulid.MaulidRatibMode
import id.maoneart.dkmannur.maulid.MaulidRatibScreen
import id.maoneart.dkmannur.kitab.KitabScreen
import id.maoneart.dkmannur.tasbih.TasbihScreen
import id.maoneart.dkmannur.wirid.WiridTahlilScreen
import id.maoneart.dkmannur.panduan.PanduanIbadahScreen
import id.maoneart.dkmannur.zakat.ZakatCalculatorScreen
import id.maoneart.dkmannur.infak.InfakScreen
import id.maoneart.dkmannur.kegiatan.KegiatanScreen
import id.maoneart.dkmannur.about.AboutAppScreen
import id.maoneart.dkmannur.prayer.PrayerAdzanPlayer
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        PrayerAdzanPlayer.stop(this)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 901)
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            DKMAnNurTheme {
                DkmMainScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        PrayerAdzanPlayer.stop(this)
    }
}

data class ComingSoonFeature(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentColor: Color
)

data class MenuGridItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val bgBrush: Brush,
    val iconTint: Color = Color.White,
    val accentColor: Color
)

data class AdBannerItem(
    val drawableRes: Int,
    val featureTitle: String,
    val featureSubtitle: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun DkmMainScreen() {
    val context = LocalContext.current
    var activeComingSoon by remember { mutableStateOf<ComingSoonFeature?>(null) }
    var showQuranScreen by remember { mutableStateOf(false) }
    var showPrayerScreen by remember { mutableStateOf(false) }
    var showCalendarScreen by remember { mutableStateOf(false) }
    var showAllMenusScreen by remember { mutableStateOf(false) }
    var showQiblaDirect by remember { mutableStateOf(false) }
    var showTasbihScreen by remember { mutableStateOf(false) }
    var showRatibScreen by remember { mutableStateOf(false) }
    var showMaulidScreen by remember { mutableStateOf(false) }
    var showKitabScreen by remember { mutableStateOf(false) }
    var showWiridScreen by remember { mutableStateOf(false) }
    var showPanduanScreen by remember { mutableStateOf(false) }
    var showZakatScreen by remember { mutableStateOf(false) }
    var showInfakScreen by remember { mutableStateOf(false) }
    var showMediaShareScreen by remember { mutableStateOf(false) }
    var showKegiatanScreen by remember { mutableStateOf(false) }
    var showAboutScreen by remember { mutableStateOf(false) }
    var profileInitialTab by remember { mutableStateOf<Int?>(null) }
    var shortcutIds by remember { mutableStateOf(MenuPreferences.getHomeShortcutIds(context)) }

    var prayerLocation by remember { mutableStateOf(PrayerPreferences.getLocation(context)) }
    var nowCal by remember { mutableStateOf(Calendar.getInstance()) }
    var dailyHadith by remember { mutableStateOf<DailyHadith?>(null) }
    var hadithOffset by remember { mutableStateOf(0) }
    var showHadithDialog by remember { mutableStateOf(false) }

    LaunchedEffect(showQuranScreen, hadithOffset) {
        dailyHadith = DailyHadithRepository.getTodayHadith(context, hadithOffset)
    }

    LaunchedEffect(showPrayerScreen) {
        prayerLocation = PrayerPreferences.getLocation(context)
        PrayerAlarmScheduler.rescheduleAll(context)
        val hasFine = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            val fetched = PrayerLocationHelper.fetchCurrentLocation(context)
            if (fetched != null) {
                prayerLocation = fetched
                PrayerAlarmScheduler.rescheduleAll(context)
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowCal = Calendar.getInstance()
            delay(1000L)
        }
    }

    if (showPrayerScreen) {
        PrayerScheduleScreen(onBackToHome = { showPrayerScreen = false })
        return
    }

    val nextPrayer = remember(nowCal.timeInMillis, prayerLocation) {
        PrayerTimeCalculator.getNextPrayerCountdown(nowCal, prayerLocation.lat, prayerLocation.lon)
    }

    val openComingSoon: (String, String, ImageVector, Color) -> Unit = { title, sub, icon, color ->
        activeComingSoon = ComingSoonFeature(title, sub, icon, color)
    }

    val handleMenuAction: (DkmMenuItem) -> Unit = { menu ->
        when (menu.id) {
            "prayer" -> {
                showAllMenusScreen = false
                showPrayerScreen = true
            }
            "qibla" -> {
                showAllMenusScreen = false
                showQiblaDirect = true
            }
            "tasbih" -> {
                showAllMenusScreen = false
                showTasbihScreen = true
            }
            "ratib" -> {
                showAllMenusScreen = false
                showRatibScreen = true
            }
            "maulid", "maulid_ratib" -> {
                showAllMenusScreen = false
                showMaulidScreen = true
            }
            "kitab" -> {
                showAllMenusScreen = false
                showKitabScreen = true
            }
            "wirid_tahlil" -> {
                showAllMenusScreen = false
                showWiridScreen = true
            }
            "panduan_ibadah" -> {
                showAllMenusScreen = false
                showPanduanScreen = true
            }
            "zakat" -> {
                showAllMenusScreen = false
                showZakatScreen = true
            }
            "donasi" -> {
                showAllMenusScreen = false
                showInfakScreen = true
            }
            "media_share" -> {
                showAllMenusScreen = false
                showMediaShareScreen = true
            }
            "kajian" -> {
                showAllMenusScreen = false
                showKegiatanScreen = true
            }
            "tentang_aplikasi" -> {
                showAllMenusScreen = false
                showAboutScreen = true
            }
            "pengurus" -> {
                showAllMenusScreen = false
                profileInitialTab = 1
            }
            "video" -> {
                val ytUrl = "https://youtube.com/@an-nurmediacenter813?si=PyaXKczC6vaLJBWz"
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ytUrl))
                    context.startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(context, "Tidak dapat membuka YouTube", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {
                openComingSoon(
                    menu.fullTitle,
                    menu.comingSoonDesc.ifBlank {
                        "Layanan ${menu.fullTitle} Masjid An-Nur PT. Indonesia Chemi-Con sedang dalam tahap pengembangan."
                    },
                    menu.icon,
                    menu.accentColor
                )
            }
        }
    }

    if (showQiblaDirect) {
        val deg = remember(prayerLocation) {
            PrayerTimeCalculator.calculateQiblaDirection(prayerLocation.lat, prayerLocation.lon)
        }
        QiblaCompassScreen(
            location = prayerLocation,
            qiblaDegrees = deg,
            onBack = { showQiblaDirect = false }
        )
        return
    }

    if (showTasbihScreen) {
        TasbihScreen(onBackToHome = { showTasbihScreen = false })
        return
    }

    if (showRatibScreen) {
        MaulidRatibScreen(
            mode = MaulidRatibMode.RATIB,
            onBackToHome = { showRatibScreen = false }
        )
        return
    }

    if (showMaulidScreen) {
        MaulidRatibScreen(
            mode = MaulidRatibMode.MAULID,
            onBackToHome = { showMaulidScreen = false }
        )
        return
    }

    if (showKitabScreen) {
        KitabScreen(onBackToHome = { showKitabScreen = false })
        return
    }

    if (showWiridScreen) {
        WiridTahlilScreen(onBackToHome = { showWiridScreen = false })
        return
    }

    if (showPanduanScreen) {
        PanduanIbadahScreen(onBackToHome = { showPanduanScreen = false })
        return
    }

    if (showZakatScreen) {
        ZakatCalculatorScreen(onBackToHome = { showZakatScreen = false })
        return
    }

    if (showInfakScreen) {
        InfakScreen(onBackToHome = { showInfakScreen = false })
        return
    }

    if (showMediaShareScreen) {
        MediaShareScreen(onBackToHome = { showMediaShareScreen = false })
        return
    }

    val handleBottomNavClick: (String, ImageVector) -> Unit = { tabName, icon ->
        when (tabName) {
            "Beranda" -> {
                showCalendarScreen = false
                showQuranScreen = false
                showKegiatanScreen = false
                profileInitialTab = null
            }
            "Kalender" -> {
                showQuranScreen = false
                showKegiatanScreen = false
                profileInitialTab = null
                showCalendarScreen = true
            }
            "Al-Qur'an" -> {
                showCalendarScreen = false
                showKegiatanScreen = false
                profileInitialTab = null
                showQuranScreen = true
            }
            "Kegiatan" -> {
                showCalendarScreen = false
                showQuranScreen = false
                profileInitialTab = null
                showKegiatanScreen = true
            }
            "Profil Masjid" -> {
                showCalendarScreen = false
                showQuranScreen = false
                showKegiatanScreen = false
                profileInitialTab = 0
            }
            else -> openComingSoon(
                "Menu $tabName",
                "Halaman $tabName sedang dipersiapkan oleh tim pengembang DKM An-Nur.",
                icon,
                EmeraldDeep
            )
        }
    }

    if (showCalendarScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            HijriCalendarScreen(onBackToHome = { showCalendarScreen = false })
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DkmBottomNavBar(
                    activeTab = "Kalender",
                    onTabClick = handleBottomNavClick
                )
            }
            if (activeComingSoon != null) {
                ComingSoonDialog(
                    feature = activeComingSoon!!,
                    onDismiss = { activeComingSoon = null }
                )
            }
        }
        return
    }

    if (showQuranScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            QuranScreen(
                onBackToHome = { showQuranScreen = false },
                bottomBar = {
                    DkmBottomNavBar(
                        activeTab = "Al-Qur'an",
                        onTabClick = handleBottomNavClick
                    )
                }
            )
            if (activeComingSoon != null) {
                ComingSoonDialog(
                    feature = activeComingSoon!!,
                    onDismiss = { activeComingSoon = null }
                )
            }
        }
        return
    }

    if (showKegiatanScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            KegiatanScreen(onBackToHome = { showKegiatanScreen = false })
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DkmBottomNavBar(
                    activeTab = "Kegiatan",
                    onTabClick = handleBottomNavClick
                )
            }
            if (activeComingSoon != null) {
                ComingSoonDialog(
                    feature = activeComingSoon!!,
                    onDismiss = { activeComingSoon = null }
                )
            }
        }
        return
    }

    if (showAboutScreen) {
        AboutAppScreen(onBackToHome = { showAboutScreen = false })
        return
    }

    val pTab = profileInitialTab
    if (pTab != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            MasjidProfileScreen(
                initialTab = pTab,
                onBackToHome = { profileInitialTab = null }
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DkmBottomNavBar(
                    activeTab = "Profil Masjid",
                    onTabClick = handleBottomNavClick
                )
            }
            if (activeComingSoon != null) {
                ComingSoonDialog(
                    feature = activeComingSoon!!,
                    onDismiss = { activeComingSoon = null }
                )
            }
        }
        return
    }

    if (showAllMenusScreen) {
        Box(modifier = Modifier.fillMaxSize()) {
            AllMenusScreen(
                currentShortcutIds = shortcutIds,
                onShortcutsSaved = { newIds ->
                    MenuPreferences.saveHomeShortcutIds(context, newIds)
                    shortcutIds = MenuPreferences.getHomeShortcutIds(context)
                },
                onOpenMenu = handleMenuAction,
                onBack = { showAllMenusScreen = false }
            )
            if (activeComingSoon != null) {
                ComingSoonDialog(
                    feature = activeComingSoon!!,
                    onDismiss = { activeComingSoon = null }
                )
            }
        }
        return
    }

    val banners = remember {
        listOf(
            AdBannerItem(
                drawableRes = R.drawable.iklan_1,
                featureTitle = "Kegiatan Masjid An-Nur",
                featureSubtitle = "Informasi lengkap agenda dakwah, kajian, dan kegiatan jamaah Masjid An-Nur.",
                icon = Icons.Rounded.Mosque,
                accentColor = EmeraldDeep
            ),
            AdBannerItem(
                drawableRes = R.drawable.iklan_2,
                featureTitle = "Info Kas Masjid",
                featureSubtitle = "Laporan transparansi pemasukan, pengeluaran, dan saldo kas jamaah DKM An-Nur.",
                icon = Icons.Rounded.AccountBalanceWallet,
                accentColor = EmeraldPrimary
            ),
            AdBannerItem(
                drawableRes = R.drawable.iklan_3,
                featureTitle = "Sedekah & Infak Online",
                featureSubtitle = "Salurkan infak dan sedekah terbaik untuk kemakmuran Masjid An-Nur dan sesama.",
                icon = Icons.Rounded.VolunteerActivism,
                accentColor = Color(0xFFD97706)
            )
        )
    }

    val menuItems = remember(shortcutIds) {
        val selected = shortcutIds.mapNotNull { id ->
            MenuCatalog.getById(id)?.let { item ->
                MenuGridItem(
                    id = item.id,
                    title = item.gridLabel,
                    icon = item.icon,
                    bgBrush = item.bgBrush,
                    accentColor = item.accentColor
                )
            }
        }
        selected + MenuGridItem(
            id = "lainnya",
            title = "Lainnya",
            icon = Icons.Rounded.GridView,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFE2D9FB), Color(0xFFD2C4FA))),
            iconTint = Color(0xFF6B46E5),
            accentColor = Color(0xFF6B46E5)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
    ) {
        // Background image from Bacground.jpg
        Image(
            painter = painterResource(id = R.drawable.bg_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Scrollable main body
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 106.dp)
            ) {
                // Top Header
                DkmHeader(
                    onSearchClick = {
                        openComingSoon(
                            "Pencarian",
                            "Cari kajian, jadwal sholat, artikel islami, dan info kegiatan masjid dengan cepat.",
                            Icons.Rounded.Search,
                            EmeraldDeep
                        )
                    },
                    onNotificationClick = {
                        openComingSoon(
                            "Notifikasi",
                            "Pengingat waktu sholat, jadwal kajian rutin, dan pengumuman resmi DKM An-Nur.",
                            Icons.Rounded.Notifications,
                            EmeraldPrimary
                        )
                    }
                )

                Spacer(modifier = Modifier.height(2.dp))

                // Real-time Prayer Countdown Widget above Ads
                HomePrayerCountdownBar(
                    locationName = prayerLocation.name,
                    nextPrayer = nextPrayer,
                    onClick = { showPrayerScreen = true }
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Hero Carousel (Iklan 1, 2, 3)
                HeroBannerCarousel(
                    banners = banners,
                    onBannerClick = { banner ->
                        when (banner.featureTitle) {
                            "Kegiatan Masjid An-Nur" -> showKegiatanScreen = true
                            "Sedekah & Infak Online" -> showInfakScreen = true
                            else -> openComingSoon(
                                banner.featureTitle,
                                banner.featureSubtitle,
                                banner.icon,
                                banner.accentColor
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 4x2 Feature Grid
                FeatureMenuGrid(
                    items = menuItems,
                    onItemClick = { item ->
                        if (item.id == "lainnya") {
                            showAllMenusScreen = true
                        } else {
                            MenuCatalog.getById(item.id)?.let(handleMenuAction)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Hadis Hari Ini Card (Auto-updated daily via API & personalized by last Quran read)
                HadisHariIniCard(
                    hadith = dailyHadith,
                    onClick = { showHadithDialog = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Info & Kegiatan Terbaru Section
                InfoKegiatanSection(
                    onSeeAllClick = { showKegiatanScreen = true },
                    onEventClick = { showKegiatanScreen = true }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Didukung Oleh Section
                SupportedBySection(
                    onPartnerClick = { partnerName ->
                        openComingSoon(
                            partnerName,
                            "Profil dukungan dan kolaborasi $partnerName bersama DKM Masjid An-Nur.",
                            Icons.Rounded.Handshake,
                            EmeraldDeep
                        )
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Floating Bottom Navigation Bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                DkmBottomNavBar(
                    activeTab = "Beranda",
                    onTabClick = handleBottomNavClick
                )
            }
        }

        // Coming Soon Glassmorphic Modal
        if (activeComingSoon != null) {
            ComingSoonDialog(
                feature = activeComingSoon!!,
                onDismiss = { activeComingSoon = null }
            )
        }

        if (showHadithDialog && dailyHadith != null) {
            DailyHadithDetailDialog(
                hadith = dailyHadith!!,
                onNextHadith = { hadithOffset += 1 },
                onDismiss = { showHadithDialog = false }
            )
        }
    }
}

@Composable
private fun DkmHeader(
    onSearchClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_dkm),
            contentDescription = "Logo DKM An-Nur",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(48.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "DKM AN-NUR",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    letterSpacing = (-0.3).sp
                )
                Spacer(modifier = Modifier.width(7.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(EmeraldPrimary)
                        .padding(horizontal = 9.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Online",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Text(
                text = "Masjid An-Nur",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = EmeraldDeep
            )
            Text(
                text = "Media Dakwah, Informasi & Layanan Jamaah",
                fontSize = 10.5.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Search Button
        Surface(
            onClick = onSearchClick,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 3.dp,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Cari",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Notification Button with Red Badge
        Surface(
            onClick = onNotificationClick,
            shape = CircleShape,
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 3.dp,
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsNone,
                    contentDescription = "Notifikasi",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 9.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                )
            }
        }
    }
}

@Composable
private fun HeroBannerCarousel(
    banners: List<AdBannerItem>,
    onBannerClick: (AdBannerItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(pagerState) {
        while (true) {
            delay(4500)
            if (!pagerState.isScrollInProgress) {
                val next = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(next)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 14.dp),
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val banner = banners[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onBannerClick(banner) }
            ) {
                Image(
                    painter = painterResource(id = banner.drawableRes),
                    contentDescription = banner.featureTitle,
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Page indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(banners.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .height(7.dp)
                        .width(if (isSelected) 20.dp else 7.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) EmeraldDeep else EmeraldDeep.copy(alpha = 0.28f)
                        )
                )
            }
        }
    }
}

@Composable
private fun FeatureMenuGrid(
    items: List<MenuGridItem>,
    onItemClick: (MenuGridItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.chunked(4).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { item ->
                    Surface(
                        onClick = { onItemClick(item) },
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 98.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(item.bgBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.title,
                                    tint = item.iconTint,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(7.dp))
                            Text(
                                text = item.title,
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HadisHariIniCard(
    hadith: DailyHadith?,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.White, Color(0xFFEAF6F0))
                    )
                )
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EmeraldDeep)
                            .padding(horizontal = 11.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Hadis Hari Ini",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = "Selengkapnya",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hadith != null) "“${hadith.indonesia}”" else "Memuat hadis hari ini...",
                            fontSize = 13.sp,
                            lineHeight = 18.5.sp,
                            fontWeight = FontWeight.Medium,
                            fontStyle = FontStyle.Italic,
                            color = TextPrimary,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = hadith?.sourceLabel ?: "Hadis Arba'in Nawawi",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldDeep
                        )
                        val qLabel = hadith?.basedOnQuranLabel
                        if (!qLabel.isNullOrBlank()) {
                            Text(
                                text = qLabel,
                                fontSize = 10.sp,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFD6EFE3), Color(0xFFB7E1CE))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = EmeraldDeep,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoKegiatanSection(
    onSeeAllClick: () -> Unit,
    onEventClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EmeraldDeep),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Info & Kegiatan Terbaru",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSeeAllClick() }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lihat Semua",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldDeep
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = EmeraldDeep,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            onClick = onEventClick,
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Event thumbnail box
                Image(
                    painter = painterResource(id = R.drawable.poster_kegiatan),
                    contentDescription = "Poster Kajian Pekanan Masjid An-Nur",
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .width(84.dp)
                        .height(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(EmeraldPrimary)
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Kajian Pekanan",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "Kajian Pekanan Masjid An-Nur INC\nTaklim & Tahsin",
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Setiap Pekan",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "17.00 ~ Selesai",
                            fontSize = 10.5.sp,
                            color = TextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SupportedBySection(onPartnerClick: (String) -> Unit) {
    val partners = remember {
        listOf(
            "An-Nur Media" to R.drawable.partner_annur_media,
            "PT. Indonesia Chemi-Con" to R.drawable.partner_chemicon,
            "SPSI LEM" to R.drawable.partner_spsi,
            "Koperasi Karyawan Indonesia Chemi-Con" to R.drawable.partner_koperasi
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 11.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp, bottom = 14.dp, start = 10.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                partners.forEachIndexed { idx, (name, resId) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onPartnerClick(name) }
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = name,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (idx < partners.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(DividerLight)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .clip(RoundedCornerShape(50))
                .background(EmeraldDeep)
                .padding(horizontal = 14.dp, vertical = 3.dp)
        ) {
            Text(
                text = "Didukung oleh:",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun DkmBottomNavBar(
    activeTab: String = "Beranda",
    onTabClick: (String, ImageVector) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        // Floating Liquid Glass Pill (Instagram-inspired minimal icon-only dock)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = EmeraldDeep.copy(alpha = 0.18f),
                    spotColor = EmeraldDeep.copy(alpha = 0.20f)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.92f),
                            Color(0xFFF2FAF6).copy(alpha = 0.86f)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            EmeraldPrimary.copy(alpha = 0.22f)
                        )
                    ),
                    shape = RoundedCornerShape(32.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Tab 1: Beranda
                BottomNavItem(
                    label = "Beranda",
                    icon = if (activeTab == "Beranda") Icons.Rounded.Home else Icons.Outlined.Home,
                    selected = activeTab == "Beranda",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabClick("Beranda", Icons.Rounded.Home) }
                )

                // Tab 2: Kalender Hijriah
                BottomNavItem(
                    label = "Kalender",
                    icon = if (activeTab == "Kalender") Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                    selected = activeTab == "Kalender",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabClick("Kalender", Icons.Rounded.CalendarMonth) }
                )

                // Tab 3: Al-Qur'an Digital
                BottomNavItem(
                    label = "Al-Qur'an",
                    icon = if (activeTab == "Al-Qur'an") Icons.Rounded.MenuBook else Icons.Outlined.MenuBook,
                    selected = activeTab == "Al-Qur'an",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabClick("Al-Qur'an", Icons.Rounded.MenuBook) }
                )

                // Tab 4: Kegiatan
                BottomNavItem(
                    label = "Kegiatan",
                    icon = if (activeTab == "Kegiatan") Icons.Rounded.EventNote else Icons.Outlined.EventNote,
                    selected = activeTab == "Kegiatan",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabClick("Kegiatan", Icons.Rounded.EventNote) }
                )

                // Tab 5: Profil Masjid
                BottomNavItem(
                    label = "Profil Masjid",
                    icon = if (activeTab == "Profil Masjid") Icons.Rounded.Mosque else Icons.Outlined.Mosque,
                    selected = activeTab == "Profil Masjid",
                    modifier = Modifier.weight(1f),
                    onClick = { onTabClick("Profil Masjid", Icons.Rounded.Mosque) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "navIconScale"
    )
    val pillAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "navPillAlpha"
    )

    Box(
        modifier = modifier.fillMaxHeight(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(54.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            EmeraldPrimary.copy(alpha = 0.18f * pillAlpha),
                            EmeraldDeep.copy(alpha = 0.12f * pillAlpha)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = EmeraldPrimary.copy(alpha = 0.28f * pillAlpha),
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) EmeraldDeep else Color(0xFF4B5563),
                    modifier = Modifier
                        .size(25.dp)
                        .graphicsLayer(
                            scaleX = iconScale,
                            scaleY = iconScale
                        )
                )
                if (selected) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(EmeraldDeep)
                    )
                }
            }
        }
    }
}

@Composable
private fun ComingSoonDialog(
    feature: ComingSoonFeature,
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
                shape = RoundedCornerShape(26.dp),
                color = Color.White.copy(alpha = 0.97f),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = EmeraldSoft,
                        shape = RoundedCornerShape(26.dp)
                    )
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
                            .clip(RoundedCornerShape(20.dp))
                            .background(feature.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = feature.icon,
                            contentDescription = feature.title,
                            tint = feature.accentColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "FITUR COMING SOON",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFB45309),
                            letterSpacing = 0.8.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = feature.title,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = feature.subtitle,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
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
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Tutup",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePrayerCountdownBar(
    locationName: String,
    nextPrayer: NextPrayerCountdown,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 2.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = Color(0xFFEF4444),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = locationName,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = "${nextPrayer.prayerName} ${nextPrayer.prayerTimeFormatted} ${nextPrayer.timeZoneLabel}",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )

        Text(
            text = "${nextPrayer.countdownFormatted} menuju ${nextPrayer.prayerName}",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = EmeraldDeep
        )
    }
}

@Composable
private fun DailyHadithDetailDialog(
    hadith: DailyHadith,
    onNextHadith: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = androidx.compose.ui.platform.LocalClipboardManager.current
    val context = LocalContext.current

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
                .padding(horizontal = 20.dp, vertical = 28.dp),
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(EmeraldSoft)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = hadith.sourceLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                        IconButton(
                            onClick = {
                                val txt = "${hadith.title}\n\n${hadith.arabic}\n\n${hadith.indonesia}\n(${hadith.sourceLabel})"
                                clipboard.setText(androidx.compose.ui.text.AnnotatedString(txt))
                                Toast.makeText(context, "Hadis disalin", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Salin",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = hadith.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    if (!hadith.basedOnQuranLabel.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hadith.basedOnQuranLabel,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = EmeraldPrimary
                        )
                    }

                    if (hadith.arabic.isNotBlank()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = hadith.arabic,
                            fontSize = 21.sp,
                            lineHeight = 36.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = hadith.indonesia,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onNextHadith,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Hadis Lain", color = EmeraldDeep, fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
