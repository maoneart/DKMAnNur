package id.maoneart.dkmannur.menu

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class MenuCategory(val title: String) {
    IBADAH("Ibadah & Al-Qur'an"),
    DAKWAH("Dakwah & Edukasi"),
    LAYANAN("Layanan Masjid & Sosial")
}

data class DkmMenuItem(
    val id: String,
    val gridLabel: String,
    val fullTitle: String,
    val category: MenuCategory,
    val icon: ImageVector,
    val bgBrush: Brush,
    val accentColor: Color,
    val comingSoonDesc: String = ""
)

object MenuCatalog {
    const val MAX_HOME_SHORTCUTS = 7

    val allMenus: List<DkmMenuItem> = listOf(
        // Ibadah & Al-Qur'an
        DkmMenuItem(
            id = "quran",
            gridLabel = "Al-Qur'an\nDigital",
            fullTitle = "Al-Qur'an Digital",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.MenuBook,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF10A884), Color(0xFF0A7D61))),
            accentColor = Color(0xFF0A7D61)
        ),
        DkmMenuItem(
            id = "prayer",
            gridLabel = "Jadwal\nSholat",
            fullTitle = "Jadwal Sholat",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.Schedule,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFFFA534), Color(0xFFF2790C))),
            accentColor = Color(0xFFF2790C)
        ),
        DkmMenuItem(
            id = "qibla",
            gridLabel = "Arah\nKiblat",
            fullTitle = "Arah Kiblat",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.Explore,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF14B8A6), Color(0xFF0F766E))),
            accentColor = Color(0xFF0F766E)
        ),
        DkmMenuItem(
            id = "calendar",
            gridLabel = "Kalender\nHijriah",
            fullTitle = "Kalender Hijriah",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.CalendarMonth,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFFF5C8A), Color(0xFFE02B5F))),
            accentColor = Color(0xFFE02B5F)
        ),
        DkmMenuItem(
            id = "hadis",
            gridLabel = "Hadis &\nDoa",
            fullTitle = "Hadis & Doa Harian",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.AutoStories,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))),
            accentColor = Color(0xFF15803D),
            comingSoonDesc = "Kumpulan hadis shahih dan doa harian lengkap dengan bacaan Arab, Latin, dan artinya."
        ),
        DkmMenuItem(
            id = "tasbih",
            gridLabel = "Tasbih\nDigital",
            fullTitle = "Tasbih Digital",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.TouchApp,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF06B6D4), Color(0xFF0E7490))),
            accentColor = Color(0xFF0E7490),
            comingSoonDesc = "Penghitung dzikir harian dengan getaran haptic dan target dzikir pagi-petang."
        ),
        DkmMenuItem(
            id = "ratib",
            gridLabel = "Ratib",
            fullTitle = "Ratib (Al-Haddad, Al-Athas & Al-Aydrus)",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.LibraryBooks,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF0D9488), Color(0xFF0F766E))),
            accentColor = Color(0xFF0F766E)
        ),
        DkmMenuItem(
            id = "maulid",
            gridLabel = "Maulid &\nYasin",
            fullTitle = "Maulid, Sholawat & Yasin",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.AutoStories,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
            accentColor = Color(0xFF047857)
        ),
        DkmMenuItem(
            id = "kitab",
            gridLabel = "Kitab\nHadis & Fiqih",
            fullTitle = "Kitab Arbain, Safinah & Mukhtar",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.MenuBook,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF15803D), Color(0xFF166534))),
            accentColor = Color(0xFF166534)
        ),
        DkmMenuItem(
            id = "wirid_tahlil",
            gridLabel = "Wirid &\nTahlil",
            fullTitle = "Wirid, Doa & Tahlil",
            category = MenuCategory.IBADAH,
            icon = Icons.Rounded.Mosque,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF047857))),
            accentColor = Color(0xFF047857)
        ),

        // Dakwah & Edukasi
        DkmMenuItem(
            id = "video",
            gridLabel = "Video\nDakwah",
            fullTitle = "Video Dakwah",
            category = MenuCategory.DAKWAH,
            icon = Icons.Rounded.PlayArrow,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF7B5CFA), Color(0xFF5634E6))),
            accentColor = Color(0xFF5634E6)
        ),
        DkmMenuItem(
            id = "media_share",
            gridLabel = "Media\nShare",
            fullTitle = "Media Share Dakwah",
            category = MenuCategory.DAKWAH,
            icon = Icons.Rounded.Share,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFF97316), Color(0xFFEA580C))),
            accentColor = Color(0xFFEA580C)
        ),
        DkmMenuItem(
            id = "artikel",
            gridLabel = "Artikel\nIslami",
            fullTitle = "Artikel Islami",
            category = MenuCategory.DAKWAH,
            icon = Icons.Rounded.Article,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF3688FA), Color(0xFF1A62D6))),
            accentColor = Color(0xFF1A62D6),
            comingSoonDesc = "Bacaan kajian fiqih, akhlak, dan artikel keislaman dari Tim Dakwah DKM An-Nur."
        ),
        DkmMenuItem(
            id = "kajian",
            gridLabel = "Kajian\nIslam",
            fullTitle = "Kajian Islam",
            category = MenuCategory.DAKWAH,
            icon = Icons.Rounded.RecordVoiceOver,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9))),
            accentColor = Color(0xFF6D28D9),
            comingSoonDesc = "Jadwal dan materi kajian rutin mingguan Masjid An-Nur PT. Indonesia Chemi-Con."
        ),
        DkmMenuItem(
            id = "tanya_ustadz",
            gridLabel = "Tanya\nUstadz",
            fullTitle = "Tanya Ustadz",
            category = MenuCategory.DAKWAH,
            icon = Icons.Rounded.QuestionAnswer,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFBE185D))),
            accentColor = Color(0xFFBE185D),
            comingSoonDesc = "Konsultasi seputar ibadah dan muamalah langsung bersama asatidz DKM An-Nur."
        ),

        // Layanan Masjid & Sosial
        DkmMenuItem(
            id = "kegiatan",
            gridLabel = "Kegiatan\nMasjid",
            fullTitle = "Kegiatan Masjid An-Nur",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.EventNote,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF0369A1))),
            accentColor = Color(0xFF0369A1)
        ),
        DkmMenuItem(
            id = "profil_masjid",
            gridLabel = "Profil\nMasjid",
            fullTitle = "Profil Masjid",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.Mosque,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF289DF8), Color(0xFF0D74D1))),
            accentColor = Color(0xFF0D74D1),
            comingSoonDesc = "Sejarah, fasilitas, dan informasi lengkap Masjid An-Nur PT. Indonesia Chemi-Con."
        ),
        DkmMenuItem(
            id = "pengurus",
            gridLabel = "Pengurus\nDKM",
            fullTitle = "Pengurus DKM",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.Groups,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF39C16C), Color(0xFF1D964B))),
            accentColor = Color(0xFF1D964B),
            comingSoonDesc = "Struktur kepengurusan dan bidang-bidang pelayanan jamaah DKM An-Nur."
        ),
        DkmMenuItem(
            id = "donasi",
            gridLabel = "Donasi &\nInfak",
            fullTitle = "Donasi & Rekening Infak",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.VolunteerActivism,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFF43F5E), Color(0xFFE11D48))),
            accentColor = Color(0xFFE11D48)
        ),
        DkmMenuItem(
            id = "kas",
            gridLabel = "Info Kas\nMasjid",
            fullTitle = "Info Kas Masjid",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.AccountBalanceWallet,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF10B981), Color(0xFF047857))),
            accentColor = Color(0xFF047857),
            comingSoonDesc = "Laporan transparansi pemasukan, pengeluaran, dan saldo kas jamaah DKM An-Nur."
        ),
        DkmMenuItem(
            id = "zakat",
            gridLabel = "Kalkulator\nZakat",
            fullTitle = "Kalkulator Zakat Lengkap",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.Calculate,
            bgBrush = Brush.linearGradient(listOf(Color(0xFFF59E0B), Color(0xFFB45309))),
            accentColor = Color(0xFFB45309)
        ),
        DkmMenuItem(
            id = "tentang_aplikasi",
            gridLabel = "Tentang\nAplikasi",
            fullTitle = "Tentang Aplikasi",
            category = MenuCategory.LAYANAN,
            icon = Icons.Rounded.Info,
            bgBrush = Brush.linearGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
            accentColor = Color(0xFF1E293B)
        )
    )

    val defaultShortcutIds = listOf(
        "quran",
        "ratib",
        "maulid",
        "kitab",
        "prayer",
        "calendar",
        "profil_masjid"
    )

    fun getById(id: String): DkmMenuItem? = allMenus.find { it.id == id }
}

object MenuPreferences {
    private const val PREF_NAME = "dkm_menu_prefs"
    private const val KEY_SHORTCUTS = "home_shortcut_ids"

    fun getHomeShortcutIds(context: Context): List<String> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SHORTCUTS, null) ?: return MenuCatalog.defaultShortcutIds
        val parsed = raw.split(",")
            .map { it.trim() }
            .flatMap { id ->
                if (id == "maulid_ratib") listOf("ratib", "maulid") else listOf(id)
            }
            .filter { MenuCatalog.getById(it) != null }
            .distinct()
            .take(MenuCatalog.MAX_HOME_SHORTCUTS)
        return if (parsed.isEmpty()) MenuCatalog.defaultShortcutIds else parsed
    }

    fun saveHomeShortcutIds(context: Context, ids: List<String>) {
        val clean = ids.distinct().take(MenuCatalog.MAX_HOME_SHORTCUTS)
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SHORTCUTS, clean.joinToString(","))
            .apply()
    }

    fun resetDefaults(context: Context): List<String> {
        saveHomeShortcutIds(context, MenuCatalog.defaultShortcutIds)
        return MenuCatalog.defaultShortcutIds
    }
}
