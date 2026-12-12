package id.maoneart.dkmannur.calendar

import android.content.Context
import android.icu.util.IslamicCalendar
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.maoneart.dkmannur.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Date

data class CalendarAgendaItem(
    val id: Long,
    val dateKey: String, // yyyy-MM-dd
    val title: String,
    val note: String
)

data class HijriDayInfo(
    val day: Int,
    val monthIndex: Int, // 0..11
    val year: Int
)

data class CalendarCellData(
    val date: LocalDate,
    val isCurrentMonth: Boolean,
    val hijri: HijriDayInfo,
    val pasaran: String,
    val hasPuasa: Boolean,
    val puasaLabel: String?,
    val holidayLabel: String?,
    val hasAgenda: Boolean
)

object HijriCalendarHelper {
    private val hijriMonths = arrayOf(
        "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
        "Jumadil Awal", "Jumadal Akhirah", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    private val gregorianMonths = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val indonesianDays = arrayOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Ahad"
    )

    private val pasaranNames = arrayOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")

    private const val PREF_NAME = "dkm_calendar_prefs"
    private const val KEY_OFFSET = "hijri_day_offset"
    private const val KEY_AGENDAS = "user_agendas"

    fun getHijriOffset(context: Context): Int =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).getInt(KEY_OFFSET, 0)

    fun saveHijriOffset(context: Context, offset: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_OFFSET, offset.coerceIn(-2, 2))
            .apply()
    }

    fun getAgendas(context: Context): List<CalendarAgendaItem> {
        val raw = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_AGENDAS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                CalendarAgendaItem(
                    id = obj.getLong("id"),
                    dateKey = obj.getString("d"),
                    title = obj.getString("t"),
                    note = obj.optString("n", "")
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addAgenda(context: Context, dateKey: String, title: String, note: String) {
        val list = getAgendas(context).toMutableList()
        list.add(
            CalendarAgendaItem(
                id = System.currentTimeMillis(),
                dateKey = dateKey,
                title = title,
                note = note
            )
        )
        saveAgendaList(context, list)
    }

    fun deleteAgenda(context: Context, id: Long) {
        val list = getAgendas(context).filterNot { it.id == id }
        saveAgendaList(context, list)
    }

    private fun saveAgendaList(context: Context, list: List<CalendarAgendaItem>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("d", item.dateKey)
                    put("t", item.title)
                    put("n", item.note)
                }
            )
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_AGENDAS, arr.toString())
            .apply()
    }

    fun toArabicDigits(number: Int): String {
        val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        return number.toString().map { ch ->
            if (ch in '0'..'9') arabicDigits[ch - '0'] else ch
        }.joinToString("")
    }

    fun getPasaran(date: LocalDate): String {
        val days = ChronoUnit.DAYS.between(LocalDate.of(1970, 1, 1), date)
        val idx = (((days + 3) % 5 + 5) % 5).toInt()
        return pasaranNames[idx]
    }

    fun getDayName(date: LocalDate): String =
        indonesianDays[date.dayOfWeek.value - 1]

    fun getGregorianMonthYear(year: Int, month: Int): String =
        "${gregorianMonths[month - 1]} $year"

    fun formatFullGregorianWithPasaran(date: LocalDate): String {
        val dayName = getDayName(date)
        val pasaran = getPasaran(date)
        val mName = gregorianMonths[date.monthValue - 1]
        return "$dayName $pasaran, ${date.dayOfMonth} $mName ${date.year}"
    }

    fun formatShortDate(date: LocalDate): String =
        "${date.dayOfMonth} ${gregorianMonths[date.monthValue - 1]}"

    fun toHijri(date: LocalDate, offsetDays: Int): HijriDayInfo {
        val adjusted = date.plusDays(offsetDays.toLong())
        val cal = Calendar.getInstance().apply {
            set(adjusted.year, adjusted.monthValue - 1, adjusted.dayOfMonth, 12, 0, 0)
        }
        val islamic = IslamicCalendar().apply {
            time = Date(cal.timeInMillis)
        }
        return HijriDayInfo(
            day = islamic.get(IslamicCalendar.DAY_OF_MONTH),
            monthIndex = islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11),
            year = islamic.get(IslamicCalendar.YEAR)
        )
    }

    fun formatHijriFull(h: HijriDayInfo): String =
        "${h.day} ${hijriMonths[h.monthIndex]} ${h.year}"

    fun getHijriMonthSpanLabel(cells: List<CalendarCellData>): String {
        val currentMonthCells = cells.filter { it.isCurrentMonth }
        if (currentMonthCells.isEmpty()) return ""
        val first = currentMonthCells.first().hijri
        val last = currentMonthCells.last().hijri
        return if (first.monthIndex == last.monthIndex && first.year == last.year) {
            "${hijriMonths[first.monthIndex]} ${first.year}"
        } else if (first.year == last.year) {
            "${hijriMonths[first.monthIndex]} - ${hijriMonths[last.monthIndex]} ${last.year}"
        } else {
            "${hijriMonths[first.monthIndex]} ${first.year} - ${hijriMonths[last.monthIndex]} ${last.year}"
        }
    }

    fun getPuasaLabel(date: LocalDate, hijri: HijriDayInfo): String? {
        // 1 Syawal & 10-13 Dzulhijjah haram berpuasa
        if ((hijri.monthIndex == 9 && hijri.day == 1) ||
            (hijri.monthIndex == 11 && hijri.day in 10..13)
        ) {
            return null
        }
        val labels = mutableListOf<String>()
        if (hijri.monthIndex == 0 && hijri.day == 9) labels.add("Puasa Tasu'a")
        if (hijri.monthIndex == 0 && hijri.day == 10) labels.add("Puasa Asyura")
        if (hijri.monthIndex == 11 && hijri.day == 9) labels.add("Puasa Arafah")
        if (hijri.day in 13..15) labels.add("Puasa Ayyamul Bidh")
        if (date.dayOfWeek.value == 1) labels.add("Puasa Senin")
        if (date.dayOfWeek.value == 4) labels.add("Puasa Kamis")
        return if (labels.isEmpty()) null else labels.joinToString(" & ")
    }

    fun getHolidayLabel(date: LocalDate, hijri: HijriDayInfo): String? {
        // Hari Besar Islam
        val islamicHoliday = when (hijri.monthIndex to hijri.day) {
            0 to 1 -> "Tahun Baru Islam 1 Muharram ${hijri.year} H"
            2 to 12 -> "Maulid Nabi Muhammad SAW"
            6 to 27 -> "Isra Mi'raj Nabi Muhammad SAW"
            8 to 1 -> "Awal Ramadhan ${hijri.year} H"
            8 to 17 -> "Nuzulul Qur'an"
            9 to 1 -> "Hari Raya Idul Fitri 1 Syawal ${hijri.year} H"
            11 to 10 -> "Hari Raya Idul Adha 10 Dzulhijjah ${hijri.year} H"
            else -> null
        }
        if (islamicHoliday != null) return islamicHoliday

        // Hari Libur Nasional Tetap
        return when (date.monthValue to date.dayOfMonth) {
            1 to 1 -> "Tahun Baru Masehi"
            5 to 1 -> "Hari Buruh Internasional"
            6 to 1 -> "Hari Lahir Pancasila"
            8 to 17 -> "Hari Kemerdekaan RI"
            12 to 25 -> "Hari Raya Natal"
            else -> null
        }
    }

    fun buildMonthGrid(
        year: Int,
        month: Int,
        hijriOffset: Int,
        agendaDateKeys: Set<String>
    ): List<CalendarCellData> {
        val firstOfMonth = LocalDate.of(year, month, 1)
        // Week starts on Ahad (Sunday = 7 -> 0 columns offset; Monday = 1 -> 1; ... Saturday = 6 -> 6)
        val leadingDays = firstOfMonth.dayOfWeek.value % 7
        val startDate = firstOfMonth.minusDays(leadingDays.toLong())

        val totalCells = 42 // 6 weeks x 7 days
        return (0 until totalCells).map { i ->
            val d = startDate.plusDays(i.toLong())
            val h = toHijri(d, hijriOffset)
            val puasa = getPuasaLabel(d, h)
            val holiday = getHolidayLabel(d, h)
            val dateKey = d.toString()
            CalendarCellData(
                date = d,
                isCurrentMonth = d.monthValue == month && d.year == year,
                hijri = h,
                pasaran = getPasaran(d),
                hasPuasa = puasa != null,
                puasaLabel = puasa,
                holidayLabel = holiday,
                hasAgenda = dateKey in agendaDateKeys
            )
        }
    }
}

@Composable
fun HijriCalendarScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    var currentYearMonth by remember {
        val today = LocalDate.now()
        mutableStateOf(today.year to today.monthValue)
    }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var hijriOffset by remember { mutableStateOf(HijriCalendarHelper.getHijriOffset(context)) }
    var activeTab by remember { mutableStateOf(0) } // 0 = Hari Besar, 1 = Puasa

    var showOffsetDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }

    BackHandler { onBackToHome() }

    val cells = remember(currentYearMonth, hijriOffset) {
        HijriCalendarHelper.buildMonthGrid(
            year = currentYearMonth.first,
            month = currentYearMonth.second,
            hijriOffset = hijriOffset,
            agendaDateKeys = emptySet()
        )
    }
    val selectedHijri = remember(selectedDate, hijriOffset) {
        HijriCalendarHelper.toHijri(selectedDate, hijriOffset)
    }
    val hijriMonthSpan = remember(cells) {
        HijriCalendarHelper.getHijriMonthSpanLabel(cells)
    }

    val monthHolidays = remember(cells) {
        cells.filter { it.isCurrentMonth && it.holidayLabel != null }
    }
    val monthFasts = remember(cells) {
        cells.filter { it.isCurrentMonth && it.puasaLabel != null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        // Emerald Header matching Kalender.jpg
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0B856A))
                .statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = HijriCalendarHelper.formatFullGregorianWithPasaran(selectedDate),
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = HijriCalendarHelper.formatHijriFull(selectedHijri),
                        fontSize = 13.5.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                IconButton(onClick = { showInfoDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = "Info Kalender",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { showOffsetDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Koreksi Hijriyah",
                        tint = Color.White
                    )
                }
            }
        }

        // Month Navigator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = {
                val d = LocalDate.of(currentYearMonth.first, currentYearMonth.second, 1).minusMonths(1)
                currentYearMonth = d.year to d.monthValue
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Bulan Sebelumnya",
                    tint = EmeraldDeep,
                    modifier = Modifier.size(28.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = HijriCalendarHelper.getGregorianMonthYear(
                        currentYearMonth.first,
                        currentYearMonth.second
                    ),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = hijriMonthSpan,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            IconButton(onClick = {
                val d = LocalDate.of(currentYearMonth.first, currentYearMonth.second, 1).plusMonths(1)
                currentYearMonth = d.year to d.monthValue
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Bulan Berikutnya",
                    tint = EmeraldDeep,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // Day of Week Headers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            val headers = listOf("Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")
            headers.forEach { h ->
                Text(
                    text = h,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6x7 Calendar Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
        ) {
            cells.chunked(7).forEach { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    week.forEach { cell ->
                        val isSelected = cell.date == selectedDate
                        val isSunday = cell.date.dayOfWeek.value == 7
                        val isFriday = cell.date.dayOfWeek.value == 5

                        val dayTextColor = when {
                            !cell.isCurrentMonth && (isSunday || cell.holidayLabel != null) ->
                                Color(0xFFEF4444).copy(alpha = 0.35f)
                            !cell.isCurrentMonth -> Color(0xFFB0BEC5)
                            isSunday || cell.holidayLabel != null -> Color(0xFFE53935)
                            isFriday -> Color(0xFF0B856A)
                            else -> TextPrimary
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .background(Color(0xFFE4F6EE))
                                            .border(1.5.dp, Color(0xFF0B856A))
                                    } else {
                                        Modifier.border(0.4.dp, Color(0xFFF0F4F2))
                                    }
                                )
                                .clickable {
                                    selectedDate = cell.date
                                    if (!cell.isCurrentMonth) {
                                        currentYearMonth = cell.date.year to cell.date.monthValue
                                    }
                                }
                                .padding(horizontal = 3.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                // Top row: Hijri Arabic digit + Gregorian day
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (cell.isCurrentMonth) {
                                        Text(
                                            text = HijriCalendarHelper.toArabicDigits(cell.hijri.day),
                                            fontSize = 10.sp,
                                            color = if (isSunday || cell.holidayLabel != null) {
                                                Color(0xFFE53935)
                                            } else if (isFriday) {
                                                Color(0xFF0B856A)
                                            } else {
                                                TextPrimary
                                            }
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                    }
                                    Text(
                                        text = "${cell.date.dayOfMonth}",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = dayTextColor
                                    )
                                }

                                // Pasaran Jawa
                                if (cell.isCurrentMonth) {
                                    Text(
                                        text = cell.pasaran,
                                        fontSize = 9.5.sp,
                                        color = TextSecondary,
                                        maxLines = 1
                                    )
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                // Indicator Dots (Blue = Agenda, Red = Holiday, Yellow = Puasa)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.height(6.dp)
                                ) {
                                    if (cell.isCurrentMonth && cell.hasAgenda) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFF3B82F6))
                                        )
                                    }
                                    if (cell.isCurrentMonth && cell.holidayLabel != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFEF4444))
                                        )
                                    }
                                    if (cell.isCurrentMonth && cell.hasPuasa) {
                                        Box(
                                            modifier = Modifier
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFACC15))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom 2 Tabs: Hari Besar, Puasa
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            val tabTitles = listOf("Hari Besar", "Puasa")
            tabTitles.forEachIndexed { idx, title ->
                val selected = activeTab == idx
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = idx },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) TextPrimary else TextSecondary,
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (selected) 2.5.dp else 1.dp)
                            .background(if (selected) Color(0xFF0B856A) else DividerLight)
                    )
                }
            }
        }

        // Tab Content Area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFFAFAFA))
        ) {
            if (activeTab == 0) {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (monthHolidays.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tidak ada hari besar Islam / nasional di bulan ini.",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        items(monthHolidays, key = { it.date.toString() }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White,
                                shadowElevation = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.holidayLabel ?: "",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${HijriCalendarHelper.formatFullGregorianWithPasaran(item.date)} • ${HijriCalendarHelper.formatHijriFull(item.hijri)}",
                                            fontSize = 11.5.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(monthFasts, key = { it.date.toString() }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFACC15))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.puasaLabel ?: "",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${HijriCalendarHelper.formatFullGregorianWithPasaran(item.date)} • ${HijriCalendarHelper.formatHijriFull(item.hijri)}",
                                        fontSize = 11.5.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showOffsetDialog) {
        HijriOffsetDialog(
            currentOffset = hijriOffset,
            onSelect = { newOff ->
                HijriCalendarHelper.saveHijriOffset(context, newOff)
                hijriOffset = newOff
                showOffsetDialog = false
            },
            onDismiss = { showOffsetDialog = false }
        )
    }

    if (showInfoDialog) {
        Dialog(
            onDismissRequest = { showInfoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showInfoDialog = false }
                    )
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    shadowElevation = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Keterangan Warna Titik",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LegendRow(Color(0xFF3B82F6), "Agenda Pribadi / Masjid")
                        Spacer(modifier = Modifier.height(8.dp))
                        LegendRow(Color(0xFFEF4444), "Hari Besar Islam & Nasional")
                        Spacer(modifier = Modifier.height(8.dp))
                        LegendRow(Color(0xFFFACC15), "Puasa Sunnah (Senin, Kamis, Ayyamul Bidh)")
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = { showInfoDialog = false },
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
}

@Composable
private fun LegendRow(dotColor: Color, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = text, fontSize = 13.sp, color = TextPrimary)
    }
}

@Composable
private fun AddAgendaDialog(
    dateLabel: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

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
                        text = "Tambah Agenda ($dateLabel)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Judul Agenda") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Catatan (opsional)") },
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
                            onClick = { if (title.isNotBlank()) onSave(title.trim(), note.trim()) },
                            enabled = title.isNotBlank(),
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

@Composable
private fun HijriOffsetDialog(
    currentOffset: Int,
    onSelect: (Int) -> Unit,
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
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(
                        text = "Koreksi Tanggal Hijriyah",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Sesuaikan dengan hasil rukyatul hilal jika berbeda ±1 hari.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    (-2..2).forEach { off ->
                        val label = when {
                            off == 0 -> "Normal (0 hari)"
                            off > 0 -> "+$off hari"
                            else -> "$off hari"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(off) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentOffset == off,
                                onClick = { onSelect(off) },
                                colors = RadioButtonDefaults.colors(selectedColor = EmeraldDeep)
                            )
                            Text(text = label, fontSize = 14.sp, color = TextPrimary)
                        }
                    }
                }
            }
        }
    }
}
