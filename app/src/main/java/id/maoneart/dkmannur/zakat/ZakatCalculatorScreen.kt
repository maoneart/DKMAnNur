package id.maoneart.dkmannur.zakat

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.ui.theme.*
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

private enum class ZakatType(
    val shortLabel: String,
    val fullTitle: String,
    val ruleSummary: String
) {
    FITRAH(
        "Fitrah",
        "1. Zakat Fitrah",
        "Wajib bagi setiap Muslim menjelang Idul Fitri. Takaran 2,5 kg (3,5 liter) beras per jiwa atau uang senilai harga beras."
    ),
    PENGHASILAN(
        "Profesi",
        "2. Zakat Penghasilan / Profesi",
        "Kadar 2,5% dari penghasilan halal. Nisab setara 85 gram emas per tahun (atau ÷ 12 per bulan)."
    ),
    MAAL(
        "Maal",
        "3. Zakat Maal (Tabungan & Aset)",
        "Kadar 2,5% atas simpanan/tabungan/deposito yang mencapai nisab 85 gram emas dan dimiliki selama 1 tahun (haul)."
    ),
    EMAS_PERAK(
        "Emas/Perak",
        "4. Zakat Emas & Perak",
        "Kadar 2,5% setelah haul 1 tahun. Nisab Emas = 85 gram, Nisab Perak = 595 gram."
    ),
    PERDAGANGAN(
        "Usaha",
        "5. Zakat Perdagangan / Usaha",
        "Kadar 2,5% dari (Modal diputar + Keuntungan + Piutang lancar - Hutang jatuh tempo), nisab 85 gram emas & haul 1 tahun."
    ),
    PERTANIAN(
        "Pertanian",
        "6. Zakat Pertanian",
        "Nisab 653 kg gabah atau 520 kg beras setiap panen. Kadar 10% (air hujan) atau 5% (irigasi/biaya pengairan)."
    ),
    PETERNAKAN(
        "Ternak",
        "7. Zakat Peternakan",
        "Wajib setelah haul 1 tahun. Kambing/Domba mulai 40 ekor; Sapi/Kerbau mulai 30 ekor."
    ),
    RIKAZ(
        "Rikaz",
        "8. Zakat Rikaz (Barang Temuan)",
        "Harta temuan terpendam/berharga. Kadar wajib 20% langsung saat ditemukan tanpa syarat nisab maupun haul."
    )
}

@Composable
fun ZakatCalculatorScreen(onBackToHome: () -> Unit) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val rupiah = remember { NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 } }

    var selectedType by remember { mutableStateOf(ZakatType.FITRAH) }
    var goldPriceStr by remember { mutableStateOf("1500000") }

    // Fitrah
    var fitrahJiwaStr by remember { mutableStateOf("4") }
    var fitrahHargaBerasStr by remember { mutableStateOf("45000") }

    // Penghasilan
    var gajiBulanStr by remember { mutableStateOf("10000000") }
    var bonusBulanStr by remember { mutableStateOf("0") }
    var profesiModeTahunan by remember { mutableStateOf(false) }

    // Maal
    var tabunganStr by remember { mutableStateOf("150000000") }
    var hutangMaalStr by remember { mutableStateOf("0") }

    // Emas & Perak
    var isPerak by remember { mutableStateOf(false) }
    var beratLogamStr by remember { mutableStateOf("100") }
    var hargaPerakStr by remember { mutableStateOf("18000") }

    // Perdagangan
    var modalUsahaStr by remember { mutableStateOf("100000000") }
    var labaUsahaStr by remember { mutableStateOf("50000000") }
    var piutangUsahaStr by remember { mutableStateOf("0") }
    var hutangUsahaStr by remember { mutableStateOf("10000000") }

    // Pertanian
    var panenKgStr by remember { mutableStateOf("1000") }
    var hargaPanenKgStr by remember { mutableStateOf("14000") }
    var irigasiBerbiaya by remember { mutableStateOf(false) }

    // Peternakan
    var isSapi by remember { mutableStateOf(false) }
    var jumlahTernakStr by remember { mutableStateOf("45") }

    // Rikaz
    var nilaiRikazStr by remember { mutableStateOf("50000000") }

    fun toDouble(s: String): Double = s.replace("[^0-9]".toRegex(), "").toDoubleOrNull() ?: 0.0
    fun toInt(s: String): Int = s.replace("[^0-9]".toRegex(), "").toIntOrNull() ?: 0

    val goldPrice = toDouble(goldPriceStr).coerceAtLeast(100000.0)
    val nisabEmasRp = goldPrice * 85.0

    // Calculation results: Triple(isWajib, resultTitle, detailText)
    val calcResult = remember(
        selectedType, goldPriceStr, fitrahJiwaStr, fitrahHargaBerasStr,
        gajiBulanStr, bonusBulanStr, profesiModeTahunan,
        tabunganStr, hutangMaalStr, isPerak, beratLogamStr, hargaPerakStr,
        modalUsahaStr, labaUsahaStr, piutangUsahaStr, hutangUsahaStr,
        panenKgStr, hargaPanenKgStr, irigasiBerbiaya, isSapi, jumlahTernakStr, nilaiRikazStr
    ) {
        when (selectedType) {
            ZakatType.FITRAH -> {
                val jiwa = toInt(fitrahJiwaStr)
                val perJiwa = toDouble(fitrahHargaBerasStr)
                val totalRp = jiwa * perJiwa
                val totalKg = jiwa * 2.5
                Triple(
                    jiwa > 0,
                    rupiah.format(totalRp.roundToLong()),
                    "Setara $totalKg kg beras untuk $jiwa jiwa (2,5 kg/jiwa)."
                )
            }
            ZakatType.PENGHASILAN -> {
                val base = toDouble(gajiBulanStr) + toDouble(bonusBulanStr)
                val nisab = if (profesiModeTahunan) nisabEmasRp else nisabEmasRp / 12.0
                val wajib = base >= nisab && base > 0
                val zakat = if (wajib) base * 0.025 else 0.0
                val periode = if (profesiModeTahunan) "per tahun" else "per bulan"
                Triple(
                    wajib,
                    rupiah.format(zakat.roundToLong()),
                    "Nisab $periode: ${rupiah.format(nisab.roundToLong())} (85g emas). Kadar 2,5%."
                )
            }
            ZakatType.MAAL -> {
                val bersih = (toDouble(tabunganStr) - toDouble(hutangMaalStr)).coerceAtLeast(0.0)
                val wajib = bersih >= nisabEmasRp
                val zakat = if (wajib) bersih * 0.025 else 0.0
                Triple(
                    wajib,
                    rupiah.format(zakat.roundToLong()),
                    "Harta bersih: ${rupiah.format(bersih.roundToLong())} | Nisab (85g emas): ${rupiah.format(nisabEmasRp.roundToLong())}."
                )
            }
            ZakatType.EMAS_PERAK -> {
                val gram = toDouble(beratLogamStr)
                val nisabGram = if (isPerak) 595.0 else 85.0
                val hargaGram = if (isPerak) toDouble(hargaPerakStr) else goldPrice
                val wajib = gram >= nisabGram
                val zakatGram = if (wajib) gram * 0.025 else 0.0
                val zakatRp = zakatGram * hargaGram
                Triple(
                    wajib,
                    rupiah.format(zakatRp.roundToLong()),
                    "Nisab ${if (isPerak) "Perak 595g" else "Emas 85g"} • Kadar 2,5% = ${String.format(Locale.US, "%.2f", zakatGram)} gram."
                )
            }
            ZakatType.PERDAGANGAN -> {
                val bersih = (toDouble(modalUsahaStr) + toDouble(labaUsahaStr) + toDouble(piutangUsahaStr) - toDouble(hutangUsahaStr)).coerceAtLeast(0.0)
                val wajib = bersih >= nisabEmasRp
                val zakat = if (wajib) bersih * 0.025 else 0.0
                Triple(
                    wajib,
                    rupiah.format(zakat.roundToLong()),
                    "Aset usaha bersih: ${rupiah.format(bersih.roundToLong())} | Nisab: ${rupiah.format(nisabEmasRp.roundToLong())}."
                )
            }
            ZakatType.PERTANIAN -> {
                val kg = toDouble(panenKgStr)
                val harga = toDouble(hargaPanenKgStr)
                val wajib = kg >= 520.0
                val rate = if (irigasiBerbiaya) 0.05 else 0.10
                val zakatKg = if (wajib) kg * rate else 0.0
                val zakatRp = zakatKg * harga
                Triple(
                    wajib,
                    "${String.format(Locale.US, "%.1f", zakatKg)} kg (${rupiah.format(zakatRp.roundToLong())})",
                    "Nisab 520 kg beras (653 kg gabah) • Tarif ${if (irigasiBerbiaya) "5% (Irigasi)" else "10% (Tadah Hujan)"}."
                )
            }
            ZakatType.PETERNAKAN -> {
                val n = toInt(jumlahTernakStr)
                if (!isSapi) {
                    val wajib = n >= 40
                    val teksZakat = when {
                        n < 40 -> "0 ekor (Belum Nisab)"
                        n <= 120 -> "1 ekor kambing/domba"
                        n <= 200 -> "2 ekor kambing/domba"
                        n <= 399 -> "3 ekor kambing/domba"
                        else -> "${n / 100} ekor kambing/domba"
                    }
                    Triple(wajib, teksZakat, "Nisab Kambing/Domba mulai 40 ekor (haul 1 tahun).")
                } else {
                    val wajib = n >= 30
                    val teksZakat = if (!wajib) {
                        "0 ekor (Belum Nisab)"
                    } else {
                        val musinnah = n / 40
                        val sisa = n % 40
                        val tabi = if (sisa >= 30) 1 else 0
                        if (n in 30..39) "1 ekor Tabi' (sapi usia 1 tahun)"
                        else if (n in 40..59) "1 ekor Musinnah (sapi usia 2 tahun)"
                        else "$musinnah ekor Musinnah + $tabi ekor Tabi' (sesuai kelipatan 30/40)"
                    }
                    Triple(wajib, teksZakat, "Nisab Sapi/Kerbau mulai 30 ekor (haul 1 tahun).")
                }
            }
            ZakatType.RIKAZ -> {
                val nilai = toDouble(nilaiRikazStr)
                val zakat = nilai * 0.20
                Triple(
                    nilai > 0,
                    rupiah.format(zakat.roundToLong()),
                    "Kadar wajib 20% langsung saat ditemukan tanpa syarat nisab & haul."
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
    ) {
        // Header
        Surface(color = EmeraldDeep, shadowElevation = 4.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kalkulator Zakat Lengkap",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "8 Jenis Zakat dalam Islam • Nisab & Haul",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ZakatType.entries.forEach { zType ->
                        val selected = zType == selectedType
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.16f))
                                .clickable { selectedType = zType }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = zType.shortLabel,
                                color = if (selected) EmeraldDeep else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Penjelasan jenis zakat terpilih
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EmeraldSoft),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = selectedType.fullTitle,
                        color = EmeraldDeep,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = selectedType.ruleSummary,
                        color = TextPrimary,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // Form Input Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DividerLight, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedType in listOf(
                            ZakatType.PENGHASILAN,
                            ZakatType.MAAL,
                            ZakatType.EMAS_PERAK,
                            ZakatType.PERDAGANGAN
                        )
                    ) {
                        ZakatNumberField(
                            label = "Harga Emas Saat Ini (Rp / gram)",
                            value = goldPriceStr,
                            onValueChange = { goldPriceStr = it }
                        )
                    }

                    when (selectedType) {
                        ZakatType.FITRAH -> {
                            ZakatNumberField("Jumlah Jiwa (Orang)", fitrahJiwaStr) { fitrahJiwaStr = it }
                            ZakatNumberField("Harga 2,5 kg Beras / Jiwa (Rp)", fitrahHargaBerasStr) { fitrahHargaBerasStr = it }
                        }
                        ZakatType.PENGHASILAN -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = !profesiModeTahunan,
                                    onClick = { profesiModeTahunan = false },
                                    label = { Text("Per Bulan") }
                                )
                                FilterChip(
                                    selected = profesiModeTahunan,
                                    onClick = { profesiModeTahunan = true },
                                    label = { Text("Per Tahun") }
                                )
                            }
                            ZakatNumberField(
                                label = if (profesiModeTahunan) "Gaji / Pendapatan Setahun (Rp)" else "Gaji / Pendapatan Sebulan (Rp)",
                                value = gajiBulanStr,
                                onValueChange = { gajiBulanStr = it }
                            )
                            ZakatNumberField("Penghasilan Lain / Bonus (Rp)", bonusBulanStr) { bonusBulanStr = it }
                        }
                        ZakatType.MAAL -> {
                            ZakatNumberField("Total Tabungan / Deposito / Aset (Rp)", tabunganStr) { tabunganStr = it }
                            ZakatNumberField("Hutang Jatuh Tempo (Rp)", hutangMaalStr) { hutangMaalStr = it }
                        }
                        ZakatType.EMAS_PERAK -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !isPerak,
                                    onClick = { isPerak = false },
                                    label = { Text("Emas (Nisab 85g)") }
                                )
                                FilterChip(
                                    selected = isPerak,
                                    onClick = { isPerak = true },
                                    label = { Text("Perak (Nisab 595g)") }
                                )
                            }
                            ZakatNumberField("Berat Total (gram)", beratLogamStr) { beratLogamStr = it }
                            if (isPerak) {
                                ZakatNumberField("Harga Perak / gram (Rp)", hargaPerakStr) { hargaPerakStr = it }
                            }
                        }
                        ZakatType.PERDAGANGAN -> {
                            ZakatNumberField("Modal Diputar (Rp)", modalUsahaStr) { modalUsahaStr = it }
                            ZakatNumberField("Keuntungan Bersih (Rp)", labaUsahaStr) { labaUsahaStr = it }
                            ZakatNumberField("Piutang Lancar (Rp)", piutangUsahaStr) { piutangUsahaStr = it }
                            ZakatNumberField("Hutang Usaha Jatuh Tempo (Rp)", hutangUsahaStr) { hutangUsahaStr = it }
                        }
                        ZakatType.PERTANIAN -> {
                            ZakatNumberField("Hasil Panen Beras (kg)", panenKgStr) { panenKgStr = it }
                            ZakatNumberField("Harga Beras / kg (Rp)", hargaPanenKgStr) { hargaPanenKgStr = it }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !irigasiBerbiaya,
                                    onClick = { irigasiBerbiaya = false },
                                    label = { Text("Tadah Hujan (10%)") }
                                )
                                FilterChip(
                                    selected = irigasiBerbiaya,
                                    onClick = { irigasiBerbiaya = true },
                                    label = { Text("Irigasi / Berbiaya (5%)") }
                                )
                            }
                        }
                        ZakatType.PETERNAKAN -> {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = !isSapi,
                                    onClick = { isSapi = false },
                                    label = { Text("Kambing / Domba") }
                                )
                                FilterChip(
                                    selected = isSapi,
                                    onClick = { isSapi = true },
                                    label = { Text("Sapi / Kerbau") }
                                )
                            }
                            ZakatNumberField("Jumlah Hewan Ternak (Ekor)", jumlahTernakStr) { jumlahTernakStr = it }
                        }
                        ZakatType.RIKAZ -> {
                            ZakatNumberField("Perkiraan Nilai Barang Temuan (Rp)", nilaiRikazStr) { nilaiRikazStr = it }
                        }
                    }
                }
            }

            // Result Card
            val (isWajib, amountText, detailText) = calcResult
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = if (isWajib) EmeraldDeep else Color(0xFF334155)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Calculate, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isWajib) "STATUS: WAJIB ZAKAT" else "STATUS: BELUM WAJIB / BELUM NISAB",
                            color = GoldAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = amountText,
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = detailText,
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(
                                AnnotatedString("${selectedType.fullTitle}\nStatus: ${if (isWajib) "Wajib Zakat" else "Belum Nisab"}\nNominal: $amountText\n$detailText")
                            )
                            Toast.makeText(context, "Hasil perhitungan zakat disalin", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin Ringkasan Zakat", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ZakatNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() }) },
        label = { Text(label, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
