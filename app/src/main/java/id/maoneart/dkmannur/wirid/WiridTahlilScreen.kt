package id.maoneart.dkmannur.wirid

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*

private data class WiridItem(
    val title: String,
    val repeatTarget: Int = 1,
    val arabic: String,
    val latin: String,
    val translation: String
)

private enum class WiridTab(val label: String) {
    WIRID("Wirid Sholat"),
    TAHLIL("Tahlil & Arwah"),
    DOA("Doa Pilihan")
}

private val wiridSholatItems = listOf(
    WiridItem(
        title = "1. Istighfar (Dibaca 3x)",
        repeatTarget = 3,
        arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ الَّذِيْ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ وَأَتُوْبُ إِلَيْهِ",
        latin = "Astaghfirullāhal-'aẓīmal-lażī lā ilāha illā huwal-ḥayyul-qayyūmu wa atūbu ilaih.",
        translation = "Aku memohon ampun kepada Allah Yang Maha Agung, tiada Tuhan selain Dia Yang Maha Hidup lagi Maha Mengurus segala sesuatu, dan aku bertaubat kepada-Nya."
    ),
    WiridItem(
        title = "2. Pujian Keselamatan",
        repeatTarget = 1,
        arabic = "اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
        latin = "Allāhumma antas-salām, wa minkas-salām, tabārakta yā żal-jalāli wal-ikrām.",
        translation = "Ya Allah, Engkaulah sumber keselamatan dan dari-Mu datangnya keselamatan. Maha Berkah Engkau wahai Dzat Yang Maha Agung lagi Maha Mulia."
    ),
    WiridItem(
        title = "3. Doa Tolak Penghalang",
        repeatTarget = 1,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ، اَللّٰهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ وَلَا مُعْطِيَ لِمَا مَنَعْتَ وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
        latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr. Allāhumma lā māni'a limā a'ṭaita wa lā mu'ṭiya limā mana'ta wa lā yanfa'u żal-jaddi minkal-jadd.",
        translation = "Tiada Tuhan selain Allah Yang Maha Esa. Ya Allah, tiada yang dapat menghalangi apa yang Engkau berikan, dan tiada yang dapat memberi apa yang Engkau tahan."
    ),
    WiridItem(
        title = "4. Ayat Kursi (Al-Baqarah: 255)",
        repeatTarget = 1,
        arabic = "اَللّٰهُ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۗ لَهُ مَا فِي السَّمٰوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۗ يَعْلَمُ مَا بَيْنَ أَيْدِيْهِمْ وَمَا خَلْفَهُمْ ۗ وَلَا يُحِيْطُوْنَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمٰوَاتِ وَالْأَرْضَ ۚ وَلَا يَئُوْدُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
        latin = "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta'khużuhū sinatuw wa lā naum...",
        translation = "Allah, tidak ada Tuhan selain Dia Yang Hidup kekal lagi terus menerus mengurus makhluk-Nya..."
    ),
    WiridItem(
        title = "5. Tasbih — Subḥānallāh (33x)",
        repeatTarget = 33,
        arabic = "سُبْحَانَ اللّٰهِ",
        latin = "Subḥānallāh (33x)",
        translation = "Maha Suci Allah."
    ),
    WiridItem(
        title = "6. Tahmid — Alḥamdulillāh (33x)",
        repeatTarget = 33,
        arabic = "اَلْحَمْدُ لِلّٰهِ",
        latin = "Alḥamdulillāh (33x)",
        translation = "Segala puji bagi Allah."
    ),
    WiridItem(
        title = "7. Takbir — Allāhu Akbar (33x)",
        repeatTarget = 33,
        arabic = "اَللّٰهُ أَكْبَرُ",
        latin = "Allāhu Akbar (33x)",
        translation = "Allah Maha Besar."
    ),
    WiridItem(
        title = "8. Penggenap ke-100 & Doa Setelah Sholat",
        repeatTarget = 1,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ",
        latin = "Lā ilāha illallāhu waḥdahū lā syarīka lah, lahul-mulku wa lahul-ḥamdu wa huwa 'alā kulli syai'in qadīr.",
        translation = "Tiada Tuhan selain Allah Yang Maha Esa, tidak ada sekutu bagi-Nya. Milik-Nya segala kerajaan dan pujian, dan Dia Maha Kuasa atas segala sesuatu."
    )
)

private val tahlilItems = listOf(
    WiridItem(
        title = "1. Ila Hadhratin Nabi & Tawassul Al-Fatihah",
        repeatTarget = 1,
        arabic = "إِلٰى حَضْرَةِ النَّبِيِّ الْمُصْطَفٰى سَيِّدِنَا مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ وَعَلٰى آلِهِ وَأَصْحَابِهِ أَجْمَعِيْنَ، ثُمَّ إِلٰى أَرْوَاحِ آبَائِنَا وَأُمَّهَاتِنَا وَجَمِيْعِ الْمُسْلِمِيْنَ وَالْمُسْلِمَاتِ، اَلْفَاتِحَةْ",
        latin = "Ilā ḥaḍratin-nabiyyil-muṣṭafā sayyidinā Muḥammadin ṣallallāhu 'alaihi wa sallam... Al-Fātiḥah.",
        translation = "Kepada kehadirat Nabi Muhammad SAW beserta keluarga dan sahabat, serta kepada arwah orang tua dan seluruh kaum muslimin, Al-Fatihah."
    ),
    WiridItem(
        title = "2. Surat Al-Ikhlas (Dibaca 3x)",
        repeatTarget = 3,
        arabic = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۝ قُلْ هُوَ اللّٰهُ أَحَدٌ ۝ اَللّٰهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُوْلَدْ ۝ وَلَمْ يَكُنْ لَّهُ كُفُوًا أَحَدٌ",
        latin = "Qul huwallāhu aḥad, Allāhuṣ-ṣamad, lam yalid wa lam yūlad, wa lam yakul lahū kufuwan aḥad.",
        translation = "Katakanlah: Dialah Allah Yang Maha Esa, tempat bergantung segala sesuatu, tidak beranak dan tidak diperanakkan, serta tiada yang setara dengan-Nya."
    ),
    WiridItem(
        title = "3. Surat Al-Falaq & An-Nas",
        repeatTarget = 1,
        arabic = "قُلْ أَعُوْذُ بِرَبِّ الْفَلَقِ ۝ ... وَقُلْ أَعُوْذُ بِرَبِّ النَّاسِ ۝ ...",
        latin = "Qul a'ūżu birabbil-falaq... wa qul a'ūżu birabbin-nās...",
        translation = "Aku berlindung kepada Tuhan yang menguasai subuh... dan Tuhan manusia..."
    ),
    WiridItem(
        title = "4. Istighfar (Dibaca 3x)",
        repeatTarget = 3,
        arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
        latin = "Astaghfirullāhal-'aẓīm (3x)",
        translation = "Aku memohon ampun kepada Allah Yang Maha Agung."
    ),
    WiridItem(
        title = "5. Bacaan Tahlil (33x / 100x)",
        repeatTarget = 33,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
        latin = "Lā ilāha illallāh",
        translation = "Tiada Tuhan selain Allah."
    ),
    WiridItem(
        title = "6. Penutup Kalimat Tayyibah",
        repeatTarget = 1,
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ مُحَمَّدٌ رَّسُوْلُ اللّٰهِ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ",
        latin = "Lā ilāha illallāhu Muḥammadur-rasūlullāhi ṣallallāhu 'alaihi wa sallam.",
        translation = "Tiada Tuhan selain Allah, Nabi Muhammad adalah utusan Allah SAW."
    ),
    WiridItem(
        title = "7. Sholawat Nabi (3x)",
        repeatTarget = 3,
        arabic = "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ، اَللّٰهُمَّ صَلِّ عَلَيْهِ وَسَلِّمْ",
        latin = "Allāhumma ṣalli 'alā sayyidinā Muḥammad, Allāhumma ṣalli 'alaihi wa sallim.",
        translation = "Ya Allah, limpahkanlah rahmat dan keselamatan kepada junjungan kami Nabi Muhammad SAW."
    ),
    WiridItem(
        title = "8. Doa Tahlil & Doa Arwah",
        repeatTarget = 1,
        arabic = "اَللّٰهُمَّ اغْفِرْ لَهُمْ وَارْحَمْهُمْ وَعَافِهِمْ وَاعْفُ عَنْهُمْ، وَأَكْرِمْ نُزُلَهُمْ وَوَسِّعْ مَدْخَلَهُمْ، اَللّٰهُمَّ لَا تَحْرِمْنَا أَجْرَهُمْ وَلَا تَفْتِنَّا بَعْدَهُمْ وَاغْفِرْ لَنَا وَلَهُمْ",
        latin = "Allāhummaghfir lahum warḥamhum wa 'āfihim wa'fu 'anhum, wa akrim nuzulahum wa wassi' madkhalahum, Allāhumma lā taḥrimnā ajrahum wa lā taftinnā ba'dahum waghfir lanā wa lahum.",
        translation = "Ya Allah, ampunilah mereka, rahmatilah mereka, sejahterakanlah dan maafkanlah kesalahan mereka, muliakanlah tempat persinggahan mereka, dan ampunilah kami serta mereka."
    )
)

private val doaPilihanItems = listOf(
    WiridItem(
        title = "1. Doa Kedua Orang Tua",
        repeatTarget = 1,
        arabic = "رَبِّ اغْفِرْ لِيْ وَلِوَالِدَيَّ وَارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا",
        latin = "Rabbighfir lī wa liwālidayya warḥamhumā kamā rabbayānī ṣaghīrā.",
        translation = "Ya Tuhanku, ampunilah aku dan kedua orang tuaku, dan sayangilah keduanya sebagaimana mereka menyayangiku di waktu kecil."
    ),
    WiridItem(
        title = "2. Doa Kebaikan Dunia & Akhirat (Sapu Jagat)",
        repeatTarget = 1,
        arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        latin = "Rabbanā ātinā fid-dunyā ḥasanatan wa fil-ākhirati ḥasanatan wa qinā 'ażāban-nār.",
        translation = "Ya Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, serta peliharalah kami dari siksa neraka."
    ),
    WiridItem(
        title = "3. Doa Selamat & Keberkahan Hidup",
        repeatTarget = 1,
        arabic = "اَللّٰهُمَّ إِنَّا نَسْأَلُكَ سَلَامَةً فِي الدِّيْنِ وَعَافِيَةً فِي الْجَسَدِ وَزِيَادَةً فِي الْعِلْمِ وَبَرَكَةً فِي الرِّزْقِ وَتَوْبَةً قَبْلَ الْمَوْتِ وَرَحْمَةً عِنْدَ الْمَوْتِ وَمَغْفِرَةً بَعْدَ الْمَوْتِ",
        latin = "Allāhumma innā nas'aluka salāmatan fid-dīn, wa 'āfiyatan fil-jasad, wa ziyādatan fil-'ilm, wa barakatan fir-rizq, wa taubatan qablal-maut, wa raḥmatan 'indal-maut, wa maghfiratan ba'dal-maut.",
        translation = "Ya Allah, kami memohon keselamatan dalam agama, kesehatan jasmani, bertambahnya ilmu, keberkahan rezeki, taubat sebelum wafat, rahmat saat wafat, dan ampunan setelah wafat."
    ),
    WiridItem(
        title = "4. Sayyidul Istighfar (Penghulu Istighfar)",
        repeatTarget = 1,
        arabic = "اَللّٰهُمَّ أَنْتَ رَبِّيْ لَا إِلٰهَ إِلَّا أَنْتَ، خَلَقْتَنِيْ وَأَنَا عَبْدُكَ، وَأَنَا عَلٰى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ فَإِنَّهُ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
        latin = "Allāhumma anta rabbī lā ilāha illā anta, khalaqtanī wa ana 'abduka... faghfir lī fa innahū lā yaghfiruż-żunūba illā ant.",
        translation = "Ya Allah, Engkau adalah Tuhanku, tiada Tuhan selain Engkau. Engkau menciptakanku dan aku adalah hamba-Mu... ampunilah aku, karena sesungguhnya tiada yang dapat mengampuni dosa selain Engkau."
    ),
    WiridItem(
        title = "5. Doa Setelah Adzan",
        repeatTarget = 1,
        arabic = "اَللّٰهُمَّ رَبَّ هٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ، آتِ سَيِّدَنَا مُحَمَّدًا الْوَسِيْلَةَ وَالْفَضِيْلَةَ وَابْعَثْهُ مَقَامًا مَحْمُوْدًا الَّذِيْ وَعَدْتَهُ",
        latin = "Allāhumma rabba hāżihid-da'watit-tāmmah waṣ-ṣalātil-qā'imah, āti sayyidanā Muḥammadanil-wasīlata wal-faḍīlah wab'aṡhu maqāmam maḥmūdanil-lażī wa'adtah.",
        translation = "Ya Allah, Tuhan pemilik seruan yang sempurna ini dan sholat yang akan didirikan, berikanlah Nabi Muhammad wasilah dan keutamaan serta bangkitkanlah beliau pada kedudukan yang terpuji."
    )
)

@Composable
fun WiridTahlilScreen(onBackToHome: () -> Unit) {
    BackHandler { onBackToHome() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val arabicFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var activeTab by remember { mutableStateOf(WiridTab.WIRID) }
    val counts = remember { mutableStateMapOf<String, Int>() }

    val currentItems = when (activeTab) {
        WiridTab.WIRID -> wiridSholatItems
        WiridTab.TAHLIL -> tahlilItems
        WiridTab.DOA -> doaPilihanItems
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
    ) {
        // Header
        Surface(
            color = EmeraldDeep,
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onBackToHome,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wirid, Doa & Tahlil",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Bacaan dzikir ba'da sholat, tahlil & doa harian",
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 12.sp
                        )
                    }
                    IconButton(
                        onClick = {
                            counts.clear()
                            Toast.makeText(context, "Hitungan wirid direset", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset Hitungan",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WiridTab.entries.forEach { tab ->
                        val selected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) Color.White else Color.White.copy(alpha = 0.15f))
                                .clickable { activeTab = tab }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                color = if (selected) EmeraldDeep else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(currentItems) { index, item ->
                val countKey = "${activeTab.name}_$index"
                val curCount = counts[countKey] ?: 0
                val isDone = item.repeatTarget > 1 && curCount >= item.repeatTarget

                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = if (isDone) EmeraldPrimary else DividerLight,
                            shape = RoundedCornerShape(18.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = item.title,
                                color = EmeraldDeep,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("${item.title}\n\n${item.arabic}\n\n${item.latin}\n\nArtinya: ${item.translation}")
                                    )
                                    Toast.makeText(context, "Bacaan disalin", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Salin Bacaan",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = item.arabic,
                            fontFamily = arabicFont,
                            fontSize = 23.sp,
                            lineHeight = 42.sp,
                            color = TextPrimary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = item.latin,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic,
                            color = EmeraldDeep,
                            lineHeight = 19.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = item.translation,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 19.sp
                        )

                        if (item.repeatTarget > 1) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDone) EmeraldSoft else MintBackground)
                                    .clickable {
                                        counts[countKey] = if (curCount < item.repeatTarget) curCount + 1 else 0
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (isDone) "Selesai (${item.repeatTarget}x) • Ketuk untuk ulang"
                                    else "Ketuk untuk hitung bacaan",
                                    color = if (isDone) EmeraldDeep else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isDone) EmeraldDeep else EmeraldPrimary
                                ) {
                                    Text(
                                        text = "$curCount / ${item.repeatTarget}",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
