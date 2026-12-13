package id.maoneart.dkmannur.kitab

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.maoneart.dkmannur.R
import id.maoneart.dkmannur.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class KitabSection(
    val label: String,
    val arabic: String,
    val latin: String,
    val indonesia: String
)

private data class KitabBook(
    val id: String,
    val title: String,
    val author: String,
    val arabicTitle: String,
    val sections: List<KitabSection>
)

private suspend fun loadArbainFromAssets(context: Context): List<KitabSection> = withContext(Dispatchers.IO) {
    try {
        val raw = context.assets.open("arbain_nawawi.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val arr = root.optJSONArray("data") ?: return@withContext emptyList()
        val list = mutableListOf<KitabSection>()
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val no = obj.optString("no", "${i + 1}")
            val judul = obj.optString("judul", "Hadis $no")
            val arab = obj.optString("arab", "").trim()
            val indo = obj.optString("indo", "").trim()
            if (arab.isNotBlank()) {
                list.add(
                    KitabSection(
                        label = "Hadis $no • $judul",
                        arabic = arab,
                        latin = "",
                        indonesia = indo
                    )
                )
            }
        }
        list
    } catch (_: Exception) {
        emptyList()
    }
}

private val safinahSections = listOf(
    KitabSection(
        "Mukadimah Kitab",
        "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۞ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ وَبِهِ نَسْتَعِيْنُ عَلٰى اُمُوْرِ الدُّنْيَا وَالدِّيْنِ وَصَلَّى اللّٰهُ وَسَلَّمَ عَلٰى سَيِّدِنَا مُحَمَّدٍ خَاتَمِ النَّبِيِّيْنَ وَاٰلِهِ وَصَحْبِهِ اَجْمَعِيْنَ وَلَا حَوْلَ وَلَا قُوَّةَ اِلَّا بِاللّٰهِ الْعَلِيِّ الْعَظِيْمِ",
        "Bismillāhir-rahmānir-rahīm. Alhamdulillāhi rabbil ‘ālamīn wa bihī nasta‘īnu ‘alā umūrid-dunyā wad-dīn...",
        "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Segala puji bagi Allah Tuhan semesta alam, kepada-Nya kami memohon pertolongan dalam urusan dunia dan agama."
    ),
    KitabSection(
        "Fasal 1 • Rukun Islam (5 Perkara)",
        "اَرْكَانُ الْاِسْلَامِ خَمْسَةٌ: شَهَادَةُ اَنْ لَا اِلٰهَ اِلَّا اللّٰهُ وَاَنَّ مُحَمَّدًا رَسُوْلُ اللّٰهِ، وَاِقَامُ الصَّلٰوةِ، وَاِيْتَاءُ الزَّكٰوةِ، وَصَوْمُ رَمَضَانَ، وَحِجُّ الْبَيْتِ مَنِ اسْتَطَاعَ اِلَيْهِ سَبِيْلًا",
        "Arkānul islāmi khamsah: syahādatu an lā ilāha illallāhu wa anna Muhammadan rasūlullāh, wa iqāmush-shalāh, wa ītā-uz-zakāh, wa shawmu ramadhān, wa hijjul bayti manistathā‘a ilayhi sabīlā.",
        "Rukun Islam ada 5: (1) Syahadatain, (2) Mendirikan sholat, (3) Menunaikan zakat, (4) Puasa Ramadhan, (5) Haji ke Baitullah bagi yang mampu."
    ),
    KitabSection(
        "Fasal 2 • Rukun Iman (6 Perkara)",
        "اَرْكَانُ الْاِيْمَانِ سِتَّةٌ: اَنْ تُؤْمِنَ بِاللّٰهِ، وَمَلٰئِكَتِهِ، وَكُتُبِهِ، وَرُسُلِهِ، وَالْيَوْمِ الْاٰخِرِ، وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ مِنَ اللّٰهِ تَعَالٰى",
        "Arkānul īmāni sittah: an tu’mina billāhi, wa malā-ikatihī, wa kutubihī, wa rusulihī, wal yawmil ākhiri, wa tu’mina bil qadari khayrihī wa syarrihī minallāhi ta‘ālā.",
        "Rukun Iman ada 6: Beriman kepada Allah, malaikat-malaikat-Nya, kitab-kitab-Nya, rasul-rasul-Nya, hari akhir, serta takdir baik dan buruk dari Allah Ta'ala."
    ),
    KitabSection(
        "Fasal 3 • Makna Kalimat Tauhid (Laa Ilaaha Illallah)",
        "وَمَعْنٰى لَا اِلٰهَ اِلَّا اللّٰهُ: لَا مَعْبُوْدَ بِحَقٍّ فِي الْوُجُوْدِ اِلَّا اللّٰهُ",
        "Wa ma‘nā lā ilāha illallāh: lā ma‘būda bihaqqin fil wujūdi illallāh.",
        "Makna Laa Ilaaha Illallah adalah tiada sesembahan yang berhak disembah dengan benar di alam wujud ini melainkan Allah."
    ),
    KitabSection(
        "Fasal 4 • Tanda-Tanda Baligh (3 Perkara)",
        "عَلَامَاتُ الْبُلُوْغِ ثَلَاثٌ: تَمَامُ خَمْسَ عَشْرَةَ سَنَةً فِي الذَّكَرِ وَالْاُنْثٰى، وَالْاِحْتِلَامُ فِي الذَّكَرِ وَالْاُنْثٰى لِتِسْعِ سِنِيْنَ، وَالْحَيْضُ فِي الْاُنْثٰى لِتِسْعِ سِنِيْنَ",
        "‘Alāmātul bulūghi tsalātsun: tamāmu khamsa ‘asyrata sanatan fidz-dzakari wal untsā, wal ihtilāmu litis‘i sinīn, wal haydhu fil untsā litis‘i sinīn.",
        "Tanda baligh ada 3: (1) Genap umur 15 tahun (laki-laki/perempuan), (2) Keluar mani / mimpi basah usia minimal 9 tahun, (3) Haid bagi perempuan usia minimal 9 tahun."
    ),
    KitabSection(
        "Fasal 4 • Syarat Istinja’ dengan Batu (8 Syarat)",
        "شُرُوْطُ اِجْزَاءِ الْحِجَارَةِ ثَمَانِيَةٌ: اَنْ يَكُوْنَ بِثَلَاثَةِ اَحْجَارٍ، وَاَنْ يُنْقِيَ الْمَحَلَّ، وَاَنْ لَا يَجِفَّ النَّجَسُ، وَلَا يَنْتَقِلَ، وَلَا يَطْرَاَ عَلَيْهِ اٰخَرُ، وَلَا يُجَاوِزَ صَفْحَتَهُ وَحَشَفَتَهُ، وَلَا يُصِيْبَهُ مَاءٌ، وَاَنْ تَكُوْنَ الْاَحْجَارُ طَاهِرَةً",
        "Syurūthu ijzā-il hijārati tsamāniyah: an yakūna bitsalātsati ahjār, wa an yunqiyal mahall, wa an lā yajiffan-najis...",
        "Syarat mencukupkan istinja’ dengan batu ada 8: menggunakan 3 batu, membersihkan tempat keluarnya kotoran, najis belum kering, najis tidak berpindah, tidak terkena najis lain, tidak melampaui area dubur/hasyafah, tidak terkena air, dan batu harus suci."
    ),
    KitabSection(
        "Fasal 5 • Air Sedikit & Air Banyak (Dua Qullah)",
        "اَلْمَاءُ قَلِيْلٌ وَكَثِيْرٌ: فَالْقَلِيْلُ مَا دُوْنَ الْقُلَّتَيْنِ، وَالْكَثِيْرُ قُلَّتَانِ فَأَكْثَرُ ۞ اَلْقَلِيْلُ يَتَنَجَّسُ بِوُقُوْعِ النَّجَاسَةِ فِيْهِ وَاِنْ لَمْ يَتَغَيَّرْ، وَالْكَثِيْرُ لَا يَتَنَجَّسُ اِلَّا اِذَا تَغَيَّرَ طَعْمُهُ اَوْ لَوْنُهُ اَوْ رِيْحُهُ",
        "Al-mā-u qalīlun wa katsīr: fal qalīlu mā dūnal qullatayn, wal katsīru qullatāni fa-aktsar...",
        "Air terbagi dua: air sedikit (< 2 qullah, ±216 liter) dan air banyak (≥ 2 qullah). Air sedikit menjadi najis bila kejatuhan najis meski tidak berubah; air banyak tidak najis kecuali berubah rasa, warna, atau baunya."
    ),
    KitabSection(
        "Fasal 6 • Fardhu / Rukun Wudhu (6 Perkara)",
        "فُرُوْضُ الْوُضُوْءِ سِتَّةٌ: الْاَوَّلُ النِّيَّةُ، الثَّانِيْ غَسْلُ الْوَجْهِ، الثَّالِثُ غَسْلُ الْيَدَيْنِ مَعَ الْمِرْفَقَيْنِ، الرَّابِعُ مَسْحُ شَيْءٍ مِنَ الرَّأْسِ، الْخَامِسُ غَسْلُ الرِّجْلَيْنِ مَعَ الْكَعْبَيْنِ، السَّادِسُ التَّرْتِيْبُ",
        "Furūdhul wudhū-i sittah: (1) An-niyyah, (2) Ghaslul wajhi, (3) Ghaslul yadayni ma‘al mirfaqayn, (4) Mashu syay-in minar-ra’si, (5) Ghaslur-rijlayni ma‘al ka‘bayn, (6) At-tartīb.",
        "Rukun Wudhu ada 6: (1) Niat, (2) Membasuh wajah, (3) Membasuh kedua tangan hingga siku, (4) Mengusap sebagian kepala, (5) Membasuh kedua kaki hingga mata kaki, (6) Tertib (berurutan)."
    ),
    KitabSection(
        "Fasal 6 • Pembatal Wudhu (4 Perkara)",
        "نَوَاقِضُ الْوُضُوْءِ اَرْبَعَةُ اَشْيَاءَ: الْاَوَّلُ الْخَارِجُ مِنْ اَحَدِ السَّبِيْلَيْنِ مِنْ قُبُلٍ اَوْ دُبُرٍ رِيْحٌ اَوْ غَيْرُهُ اِلَّا الْمَنِيَّ، الثَّانِيْ زَوَالُ الْعَقْلِ بِنَوْمٍ اَوْ غَيْرِهِ، الثَّالِثُ الْتِقَاءُ بَشَرَتَيْ رَجُلٍ وَامْرَاَةٍ كَبِيْرَيْنِ مِنْ غَيْرِ حَائِلٍ، الرَّابِعُ مَسُّ قُبُلِ الْاٰدَمِيِّ اَوْ حَلْقَةِ دُبُرِهِ بِبَطْنِ الرَّاحَةِ",
        "Nawāqidul wudhū-i arba‘atu asyyā’: al-khāriju min ahadis-sabīlayn illal maniyy, zawālul ‘aqli binawmin aw ghayrih, iltiqā-u basyaratay rajulin wamra-atin ajnabiyyayn, wa massu qubulil ādamiyyi bibathnir-rāhah.",
        "Pembatal wudhu ada 4: (1) Keluar sesuatu dari qubul/dubur selain mani, (2) Hilang akal karena tidur/pingsan (kecuali tidur duduk mantap), (3) Bersentuhan kulit laki-laki dan perempuan bukan mahram tanpa penghalang, (4) Menyentuh kemaluan dengan telapak tangan."
    ),
    KitabSection(
        "Fasal 7 • Sebab Mandi Wajib (6 Perkara)",
        "اَلْمُوْجِبَاتُ لِلْغُسْلِ سِتَّةٌ: اِيْلَاجُ الْحَشَفَةِ فِي الْفَرْجِ، وَخُرُوْجُ الْمَنِيِّ، وَالْحَيْضُ، وَالنِّفَاسُ، وَالْوِلَادَةُ، وَالْمَوْتُ",
        "Al-mūjibātu lil ghusli sittah: īlājul hasyafati fil farji, wa khurūjul maniyyi, wal haydhu, wan-nifāsu, wal wilādatu, wal mawt.",
        "Perkara yang mewajibkan mandi besar ada 6: (1) Masuknya hasyafah ke dalam farji, (2) Keluar mani, (3) Haid, (4) Nifas, (5) Melahirkan, (6) Meninggal dunia."
    ),
    KitabSection(
        "Fasal 8 • Sebab & Fardhu Tayamum",
        "اَسْبَابُ التَّيَمُّمِ ثَلَاثَةٌ: فَقْدُ الْمَاءِ، وَالْمَرَضُ، وَالْاِحْتِيَاجُ اِلَيْهِ لِعَطَشِ حَيَوَانٍ مُحْتَرَمٍ ۞ فُرُوْضُ التَّيَمُّمِ خَمْسَةٌ: النِّيَّةُ، وَنَقْلُ التُّرَابِ، وَمَسْحُ الْوَجْهِ، وَمَسْحُ الْيَدَيْنِ اِلَى الْمِرْفَقَيْنِ، وَالتَّرْتِيْبُ",
        "Asbābut-tayammumi tsalātsah: faqdul mā’, wal maradh, wal ihtiyāju ilayhi li‘athasyi hayawānin muhtaram. Furūdhut-tayammumi khamsah...",
        "Sebab tayamum ada 3: tidak ada air, sakit, dan butuh air untuk minum hewan yang dimuliakan. Fardhu tayamum ada 5: niat, memindahkan debu suci, mengusap wajah, mengusap kedua tangan hingga siku, dan tertib."
    ),
    KitabSection(
        "Fasal 9 • Macam Najis & Cara Menyucikannya",
        "اَلنَّجَاسَاتُ ثَلَاثٌ: مُغَلَّظَةٌ، وَمُخَفَّفَةٌ، وَمُتَوَسِّطَةٌ ۞ اَلْمُغَلَّظَةُ نَجَاسَةُ الْكَلْبِ وَالْخِنْزِيْرِ، تُغْسَلُ سَبْعَ مَرَّاتٍ اِحْدَاهُنَّ بِالتُّرَابِ",
        "An-najāsātu tsalātsun: mughallazhah, wa mukhaffafah, wa mutawassithah...",
        "Najis terbagi 3: (1) Mughallazah (anjing & babi) disucikan dengan basuhan 7x salah satunya dengan tanah suci, (2) Mukhaffafah (kencing bayi laki-laki < 2 tahun yang hanya minum ASI) cukup dipercikkan air, (3) Mutawassithah dibersihkan hingga hilang warna, bau, dan rasanya."
    ),
    KitabSection(
        "Fasal 10 • Ketentuan Haid & Nifas",
        "اَقَلُّ الْحَيْضِ يَوْمٌ وَلَيْلَةٌ، وَغَالِبُهُ سِتٌّ اَوْ سَبْعٌ، وَاَكْثَرُهُ خَمْسَةَ عَشَرَ يَوْمًا بِلَيَالِيْهَا ۞ اَقَلُّ النِّفَاسِ مَجَّةٌ، وَغَالِبُهُ اَرْبَعُوْنَ يَوْمًا، وَاَكْثَرُهُ سِتُّوْنَ يَوْمًا",
        "Aqallul haydhi yawmun wa laylah, wa ghālibuhū sittun aw sab‘, wa aktsaruhū khamsata ‘asyara yawman. Aqallun-nifāsi majjah, wa ghālibuhū arba‘ūna yawman, wa aktsaruhū sittūna yawman.",
        "Minimal masa haid 24 jam, umumnya 6–7 hari, maksimal 15 hari. Minimal nifas sekejap, umumnya 40 hari, maksimal 60 hari."
    ),
    KitabSection(
        "Fasal 11 • Syarat Sah Sholat (8 Perkara)",
        "شُرُوْطُ الصَّلٰوةِ ثَمَانِيَةٌ: طَهَارَةُ الْحَدَثَيْنِ، وَالطَّهَارَةُ عَنِ النَّجَاسَةِ فِي الثَّوْبِ وَالْبَدَنِ وَالْمَكَانِ، وَسَتْرُ الْعَوْرَةِ، وَاسْتِقْبَالُ الْقِبْلَةِ، وَدُخُوْلُ الْوَقْتِ، وَالْعِلْمُ بِفَرْضِيَّتِهَا، وَاَنْ لَا يَعْتَقِدَ فَرْضًا مِنْ فُرُوْضِهَا سُنَّةً، وَاجْتِنَابُ الْمُبْطِلَاتِ",
        "Syurūthush-shalāti tsamāniyah: thahāratul hadatsayn, wath-thahāratu ‘anin-najāsah, wa satrul ‘awrah, wastiqbālul qiblah, wa dukhūlul waqt...",
        "Syarat sah sholat ada 8: suci dari hadas kecil & besar, suci pakaian/badan/tempat dari najis, menutup aurat, menghadap kiblat, masuk waktu, mengetahui kefarduannya, tidak meyakini rukun sebagai sunnah, dan menjauhi pembatal sholat."
    ),
    KitabSection(
        "Fasal 12 • Rukun Sholat (17 Perkara)",
        "اَرْكَانُ الصَّلٰوةِ سَبْعَةَ عَشَرَ: النِّيَّةُ، تَكْبِيْرَةُ الْاِحْرَامِ، الْقِيَامُ عَلَى الْقَادِرِ فِي الْفَرْضِ، قِرَاءَةُ الْفَاتِحَةِ، الرُّكُوْعُ، الطُّمَأْنِيْنَةُ فِيْهِ، الْاِعْتِدَالُ، الطُّمَأْنِيْنَةُ فِيْهِ، السُّجُوْدُ مَرَّتَيْنِ، الطُّمَأْنِيْنَةُ فِيْهِ، الْجُلُوْسُ بَيْنَ السَّجْدَتَيْنِ، الطُّمَأْنِيْنَةُ فِيْهِ، التَّشَهُّدُ الْاَخِيْرُ، الْقُعُوْدُ فِيْهِ، الصَّلَاةُ عَلَى النَّبِيِّ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ، السَّلَامُ، التَّرْتِيْبُ",
        "Arkānush-shalāti sab‘ata ‘asyara: an-niyyah, takbīratul ihrām, al-qiyām, qirā-atul fātihah, ar-rukū‘, al-i‘tidāl, as-sujūd, al-julūs baynas-sajdatayn, tuma’nīnah pada keempatnya, tasyahhud akhir, duduk tasyahhud, shalawat atas Nabi, salam, dan tertib.",
        "Rukun Sholat ada 17 perkara: Niat, Takbiratul Ihram, Berdiri bagi yang mampu, Membaca Al-Fatihah, Ruku', Tuma'ninah ruku', I'tidal, Tuma'ninah i'tidal, Sujud 2x, Tuma'ninah sujud, Duduk antara dua sujud, Tuma'ninah duduk, Tasyahhud akhir, Duduk tasyahhud akhir, Shalawat Nabi, Salam pertama, dan Tertib."
    ),
    KitabSection(
        "Fasal 13 • Pembatal Sholat (14 Perkara)",
        "تَبْطُلُ الصَّلٰوةُ بِاَرْبَعَ عَشْرَةَ خَصْلَةً: بِالْحَدَثِ، وَبِوُقُوْعِ النَّجَاسَةِ، وَانْكِشَافِ الْعَوْرَةِ، وَالنُّطْقِ بِحَرْفَيْنِ، وَبِالْمُفَطِّرِ عَمْدًا، وَالْاَكْلِ الْكَثِيْرِ نَاسِيًا، وَثَلَاثِ حَرَكَاتٍ مُتَوَالِيَاتٍ، وَالْوَثْبَةِ الْفَاحِشَةِ، وَالضَّرْبَةِ الْمُفْرِطَةِ، وَزِيَادَةِ رُكْنٍ فِعْلِيٍّ عَمْدًا، وَالتَّقَدُّمِ عَلَى الْاِمَامِ بِرُكْنَيْنِ فِعْلِيَّيْنِ، وَنِيَّةِ قَطْعِ الصَّلٰوةِ، وَتَعْلِيْقِ قَطْعِهَا بِشَيْءٍ، وَالتَّرَدُّدِ فِي قَطْعِهَا",
        "Tabthulush-shalātu bi-arba‘a ‘asyrata khashlah...",
        "Sholat batal karena 14 hal: berhadas, terkena najis yang tidak langsung dibuang, terbuka aurat, berbicara sengaja, melakukan pembatal puasa sengaja, makan banyak meski lupa, 3 gerakan berturut-turut, melompat keras, memukul keras, menambah rukun fi'li sengaja, mendahului/tertinggal imam 2 rukun fi'li tanpa udzur, niat memutus sholat, menggantungkan niat batal, dan ragu-ragu membatalkan sholat."
    ),
    KitabSection(
        "Fasal 14 • Kewajiban Puasa Ramadhan (5 Sebab)",
        "يَجِبُ صَوْمُ رَمَضَانَ بِاَحَدِ اُمُوْرٍ خَمْسَةٍ: بِكَمَالِ شَعْبَانَ ثَلَاثِيْنَ يَوْمًا، وَبِرُؤْيَةِ الْهِلَالِ، وَبِثُبُوْتِهِ بِعَدْلِ شَهَادَةٍ، وَبِاِخْبَارِ عَدْلِ رِوَايَةٍ، وَبِظَنِّ دُخُوْلِ رَمَضَانَ بِالْاِجْتِهَادِ",
        "Yajibu shawmu ramadhāna bi-ahadi umūrin khamsah...",
        "Puasa Ramadhan wajib dengan salah satu dari 5 hal: sempurnanya Sya'ban 30 hari, melihat hilal, penetapan hilal dengan saksi adil, kabar perawi terpercaya, atau dugaan kuat melalui ijtihad."
    ),
    KitabSection(
        "Fasal 16 • Larangan Orang Berhadats Kecil & Besar",
        "مَنْ اَنْتَقَضَ وُضُوْؤُهُ حَرُمَ عَلَيْهِ اَرْبَعَةُ اَشْيَاءَ: الصَّلٰوةُ، وَالطَّوَافُ، وَمَسُّ الْمُصْحَفِ، وَحَمْلُهُ",
        "Manintaqadha wudhū-uhū haruma ‘alayhi arba‘atu asyyā’: ash-shalāh, wath-thawāf, wa massul mush-haf, wa hamluh.",
        "Orang yang batal wudhunya diharamkan 4 hal: sholat, thawaf, menyentuh mushaf Al-Qur’an, dan membawanya."
    ),
    KitabSection(
        "Fasal 17 • Batasan Aurat dalam Sholat",
        "اَلْعَوْرَاتُ اَرْبَعٌ: عَوْرَةُ الرَّجُلِ مُطْلَقًا وَالْاَمَةِ فِي الصَّلٰوةِ مَا بَيْنَ السُّرَّةِ وَالرُّكْبَةِ، وَعَوْرَةُ الْحُرَّةِ فِي الصَّلٰوةِ جَمِيْعُ بَدَنِهَا مَا سِوَى الْوَجْهِ وَالْكَفَّيْنِ",
        "Al-‘awrātu arba‘: ‘awratur-rajuli mā baynas-surrati war-rukbah, wa ‘awratul hurrati fish-shalāti jamī‘u badanihā mā siwal wajhi wal kaffayn.",
        "Aurat laki-laki mutlak antara pusar dan lutut; aurat perempuan merdeka dalam sholat adalah seluruh tubuh kecuali wajah dan kedua telapak tangan."
    ),
    KitabSection(
        "Fasal 18 • Waktu Sholat, Jama’ah, Jamak & Qashar",
        "اَوْقَاتُ الصَّلٰوةِ خَمْسٌ: الظُّهْرُ وَالْعَصْرُ وَالْمَغْرِبُ وَالْعِشَاءُ وَالصُّبْحُ ۞ وَيَجُوْزُ الْجَمْعُ وَالْقَصْرُ فِي السَّفَرِ الطَّوِيْلِ الْمُبَاحِ",
        "Awqātush-shalāti khamsun: azh-zhuhru wal ‘ashru wal maghribu wal ‘isyā-u wash-shubh. Wa yajūzul jam‘u wal qashru fis-safarith-thawīl.",
        "Waktu sholat wajib ada lima (Dzuhur, Ashar, Maghrib, Isya, Subuh). Dalam safar jauh yang mubah (minimal ±82 km) dibolehkan menjamak dan mengqashar sholat empat rakaat menjadi dua rakaat."
    ),
    KitabSection(
        "Fasal 19 • Syarat Sah Sholat Jumat (6 Syarat)",
        "شُرُوْطُ الْجُمُعَةِ سِتَّةٌ: اَنْ تَكُوْنَ كُلُّهَا فِيْ وَقْتِ الظُّهْرِ، وَاَنْ تُقَامَ فِيْ بَلَدٍ، وَاَنْ تُصَلّٰى جَمَاعَةً، وَاَنْ يَكُوْنُوْا اَرْبَعِيْنَ، وَاَنْ لَا تَسْبِقَهَا جُمُعَةٌ فِيْ تِلْكَ الْبَلَدِ، وَاَنْ يَتَقَدَّمَهَا خُطْبَتَانِ",
        "Syurūthul jum‘ati sittah: an takūna kullahā fī waqtizh-zhuhri, wa an tuqāma fī balad, wa an tushallā jamā‘atan, wa an yakūnū arba‘īn...",
        "Syarat sah sholat Jumat ada 6: seluruhnya di waktu Dzuhur, didirikan di suatu pemukiman/desa/kota, berjamaah, minimal 40 orang mukim merdeka baligh, tidak didahului Jumat lain di tempat itu, dan didahului dua khutbah."
    ),
    KitabSection(
        "Fasal 20 • Tata Cara Sholat Jenazah (4 Takbir)",
        "تَكْبِيْرَاتُ صَلٰوةِ الْجَنَازَةِ اَرْبَعٌ: الْاُوْلٰى قِرَاءَةُ الْفَاتِحَةِ، وَالثَّانِيَةُ الصَّلَاةُ عَلَى النَّبِيِّ، وَالثَّالِثَةُ الدُّعَاءُ لِلْمَيِّتِ، وَالرَّابِعَةُ الدُّعَاءُ ثُمَّ السَّلَامُ",
        "Takbīrātu shalātil janāzati arba‘: al-ūlā qirā-atul fātihah, wats-tsāniyatu ash-shalātu ‘alan-nabiyy, wats-tsālitsatu ad-du‘ā-u lil mayyit, war-rābi‘atu ad-du‘ā-u tsummas-salām.",
        "Sholat jenazah terdiri dari 4 takbir: takbir 1 membaca Al-Fatihah, takbir 2 membaca shalawat Nabi, takbir 3 mendoakan jenazah (Allahummaghfirlahu...), dan takbir 4 doa penutup lalu salam."
    )
)

private val mukhtarSections = listOf(
    KitabSection(
        "Bab Hamzah (ا) • Pintu Surga di Hari Kiamat",
        "اٰتِيْ بَابَ الْجَنَّةِ يَوْمَ الْقِيَامَةِ فَاَسْتَفْتِحُ، فَيَقُوْلُ الْخَازِنُ: مَنْ اَنْتَ؟ فَاَقُوْلُ: مُحَمَّدٌ، فَيَقُوْلُ: بِكَ اُمِرْتُ لَا اَفْتَحُ لِاَحَدٍ قَبْلَكَ",
        "Ātī bābal jannati yawmal qiyāmati fastaftih, fayaqūlul khāzinu: man anta? Fa-aqūlu: Muhammad. Fayaqūlu: bika umirtu lā aftahu li-ahadin qablak.",
        "Aku datang ke pintu surga pada hari kiamat lalu meminta dibukakan. Penjaga surga bertanya: 'Siapa engkau?' Aku menjawab: 'Muhammad.' Maka ia berkata: 'Demi engkau aku diperintahkan tidak membukakan bagi siapa pun sebelummu.' (HR. Ahmad & Muslim)"
    ),
    KitabSection(
        "Bab Hamzah (ا) • Sebarkan Salam & Silaturahmi",
        "اَفْشُوا السَّلَامَ، وَاَطْعِمُوا الطَّعَامَ، وَصِلُوا الْاَرْحَامَ، وَصَلُّوْا بِاللَّيْلِ وَالنَّاسُ نِيَامٌ، تَدْخُلُوا الْجَنَّةَ بِسَلَامٍ",
        "Afsyus-salām, wa ath‘imuth-tha‘ām, wa shilul arhām, wa shallū bil-layli wan-nāsu niyām, tadkhulul jannata bisalām.",
        "Sebarkanlah salam, berilah makan orang yang membutuhkan, sambunglah silaturahmi, dan sholatlah di malam hari ketika manusia tidur, niscaya kalian masuk surga dengan selamat. (HR. Tirmidzi)"
    ),
    KitabSection(
        "Bab Hamzah (ا) • Kesempurnaan Iman & Akhlak",
        "اَكْمَلُ الْمُؤْمِنِيْنَ اِيْمَانًا اَحْسَنُهُمْ خُلُقًا",
        "Akmalul mu’minīna īmānan ahsanuhum khuluqā.",
        "Orang mukmin yang paling sempurna imannya adalah yang paling baik akhlaknya. (HR. Abu Dawud & Tirmidzi)"
    ),
    KitabSection(
        "Bab Ba (ب) • Misi Menyempurnakan Akhlak",
        "اِنَّمَا بُعِثْتُ لِاُتَمِّمَ مَكَارِمَ الْاَخْلَاقِ",
        "Innamā bu‘itstu li-utammima makārimal akhlāq.",
        "Sesungguhnya aku diutus hanyalah untuk menyempurnakan kemuliaan akhlak. (HR. Ahmad & Al-Baihaqi)"
    ),
    KitabSection(
        "Bab Ta (ت) • Keutamaan Taubat",
        "اَلتَّائِبُ مِنَ الذَّنْبِ كَمَنْ لَا ذَنْبَ لَهُ",
        "At-tā-ibu minadz-dzanbi kaman lā dzanba lah.",
        "Orang yang bertaubat dari dosa adalah seperti orang yang tidak memiliki dosa sama sekali. (HR. Ibnu Majah)"
    ),
    KitabSection(
        "Bab Ta (ت) • Senyum Adalah Sedekah",
        "تَبَسُّمُكَ فِيْ وَجْهِ اَخِيْكَ لَكَ صَدَقَةٌ",
        "Tabassumuka fī wajhi akhīka laka shadaqah.",
        "Senyummu di hadapan saudaramu adalah sedekah bagimu. (HR. Tirmidzi)"
    ),
    KitabSection(
        "Bab Tsa (ث) • Tiga Perkara Manisnya Iman",
        "ثَلَاثٌ مَنْ كُنَّ فِيْهِ وَجَدَ حَلَاوَةَ الْاِيْمَانِ: اَنْ يَكُوْنَ اللّٰهُ وَرَسُوْلُهُ اَحَبَّ اِلَيْهِ مِمَّا سِوَاهُمَا، وَاَنْ يُحِبَّ الْمَرْءَ لَا يُحِبُّهُ اِلَّا لِلّٰهِ",
        "Tsalātsun man kunna fīhi wajada halāwatal īmān: an yakūnallāhu wa rasūluhū ahabba ilayhi mimmā siwāhumā...",
        "Tiga perkara yang barangsiapa ada pada dirinya akan merasakan manisnya iman: Allah dan Rasul-Nya lebih dicintai daripada selain keduanya, mencintai sesama hanya karena Allah, dan benci kembali kepada kekufuran. (HR. Bukhari & Muslim)"
    ),
    KitabSection(
        "Bab Tsa (ث) • Tiga Doa Mustajab",
        "ثَلَاثُ دَعَوَاتٍ مُسْتَجَابَاتٌ لَا شَكَّ فِيْهِنَّ: دَعْوَةُ الْمَظْلُوْمِ، وَدَعْوَةُ الْمُسَافِرِ، وَدَعْوَةُ الْوَالِدِ عَلٰى وَلَدِهِ",
        "Tsalātsu da‘awātin mustajābātun lā syakka fīhinna: da‘watul mazhlūm, wa da‘watul musāfir, wa da‘watul wālidi ‘alā waladih.",
        "Tiga doa yang pasti dikabulkan tanpa keraguan: doa orang yang terzalimi, doa musafir, dan doa orang tua untuk anaknya. (HR. Abu Dawud & Tirmidzi)"
    ),
    KitabSection(
        "Bab Jim (ج) • Kunci Kebaikan",
        "جَامِعُ الْخَيْرِ كُلِّهِ اِتْيَانُ الْمَعْرُوْفِ",
        "Jāmi‘ul khayri kullihī ityānul ma‘rūf.",
        "Kunci terkumpulnya seluruh kebaikan adalah melakukan perbuatan baik kepada sesama."
    ),
    KitabSection(
        "Bab Ha (ح) • Malu Bagian dari Iman",
        "اَلْحَيَاءُ مِنَ الْاِيْمَانِ، وَالْاِيْمَانُ فِي الْجَنَّةِ",
        "Al-hayā-u minal īmān, wal īmānu fil jannah.",
        "Sifat malu adalah bagian dari iman, dan iman tempatnya di surga. (HR. Tirmidzi)"
    ),
    KitabSection(
        "Bab Kha (خ) • Sebaik-baik Manusia",
        "خَيْرُ النَّاسِ اَنْفَعُهُمْ لِلنَّاسِ",
        "Khayrun-nāsi anfa‘uhum lin-nās.",
        "Sebaik-baik manusia adalah yang paling bermanfaat bagi sesama manusia. (HR. Ath-Thabrani)"
    ),
    KitabSection(
        "Bab Kha (خ) • Belajar & Mengajarkan Al-Qur’an",
        "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْاٰنَ وَعَلَّمَهُ",
        "Khayrukum man ta‘allamal qur’āna wa ‘allamah.",
        "Sebaik-baik kalian adalah orang yang mempelajari Al-Qur’an dan mengajarkannya. (HR. Bukhari)"
    ),
    KitabSection(
        "Bab Dal (د) • Menunjukkan Kebaikan",
        "اَلدَّالُّ عَلَى الْخَيْرِ كَفَاعِلِهِ",
        "Ad-dāllu ‘alal khayri kafā‘ilih.",
        "Orang yang menunjukkan kepada kebaikan mendapat pahala seperti orang yang melakukannya. (HR. Tirmidzi)"
    ),
    KitabSection(
        "Bab Ra (ر) • Ridha Allah pada Ridha Orang Tua",
        "رِضَا الرَّبِّ فِيْ رِضَا الْوَالِدِ، وَسَخَطُ الرَّبِّ فِيْ سَخَطِ الْوَالِدِ",
        "Ridhār-rabbi fī ridhāl wālid, wa sakhathur-rabbi fī sakhathil wālid.",
        "Keridhaan Allah tergantung pada keridhaan orang tua, dan murka Allah tergantung pada murka orang tua. (HR. Tirmidzi)"
    ),
    KitabSection(
        "Bab Tha (ط) • Kewajiban Menuntut Ilmu",
        "طَلَبُ الْعِلْمِ فَرِيْضَةٌ عَلٰى كُلِّ مُسْلِمٍ",
        "Thalabul ‘ilmi farīdhatun ‘alā kulli muslim.",
        "Menuntut ilmu itu wajib atas setiap muslim. (HR. Ibnu Majah)"
    ),
    KitabSection(
        "Bab Sin (س) • Salam & Ketenangan Hati",
        "اَلْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُوْنَ مِنْ لِسَانِهِ وَيَدِهِ",
        "Al-muslimu man salimal muslimūna min lisānihī wa yadih.",
        "Seorang muslim sejati adalah yang kaum muslimin selamat dari gangguan lisan dan tangannya. (HR. Bukhari & Muslim)"
    ),
    KitabSection(
        "Bab ‘Ain (ع) • Kebersihan Sebagian dari Iman",
        "اَلطُّهُوْرُ شَطْرُ الْاِيْمَانِ",
        "Ath-thuhūru syathrul īmān.",
        "Kesucian dan kebersihan itu adalah sebagian dari iman. (HR. Muslim)"
    ),
    KitabSection(
        "Bab Fa (ف) • Keutamaan Memberi Kemudahan",
        "مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللّٰهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ",
        "Man naffasa ‘an mu’minin kurbatan min kurabid-dunyā naffasallāhu ‘anhu kurbatan min kurabi yawmil qiyāmah.",
        "Barangsiapa melapangkan satu kesusahan seorang mukmin di dunia, niscaya Allah melapangkan darinya satu kesusahan di hari kiamat. (HR. Muslim)"
    ),
    KitabSection(
        "Bab Qaf (ق) • Berkata Baik atau Diam",
        "قُلْ اٰمَنْتُ بِاللّٰهِ ثُمَّ اسْتَقِمْ",
        "Qul āmantu billāhi tsummastaqim.",
        "Katakanlah: 'Aku beriman kepada Allah', lalu beristiqamahlah. (HR. Muslim)"
    ),
    KitabSection(
        "Bab Lam (ل) • Tidak Sempurna Iman Tanpa Kasih Sayang",
        "لَا يَرْحَمُ اللّٰهُ مَنْ لَا يَرْحَمُ النَّاسَ",
        "Lā yarhamullāhu man lā yarhamun-nās.",
        "Allah tidak menyayangi orang yang tidak menyayangi sesama manusia. (HR. Bukhari & Muslim)"
    ),
    KitabSection(
        "Bab Mim (م) • Barangsiapa Menempuh Jalan Ilmu",
        "مَنْ سَلَكَ طَرِيْقًا يَلْتَمِسُ فِيْهِ عِلْمًا سَهَّلَ اللّٰهُ لَهُ بِهِ طَرِيْقًا اِلَى الْجَنَّةِ",
        "Man salaka tharīqan yaltamisu fīhi ‘ilman sahhalallāhu lahū bihī tharīqan ilal jannah.",
        "Barang siapa menempuh jalan untuk mencari ilmu, niscaya Allah mudahkan baginya jalan menuju surga. (HR. Muslim)"
    ),
    KitabSection(
        "Bab Ya (ي) • Permudah dan Beri Kabar Gembira",
        "يَسِّرُوْا وَلَا تُعَسِّرُوْا، وَبَشِّرُوْا وَلَا تُنَفِّرُوْا",
        "Yassirū wa lā tu‘assirū, wa basysyirū wa lā tunaffirū.",
        "Permudahlah dan jangan persulit, berilah kabar gembira dan jangan membuat orang lari. (HR. Bukhari & Muslim)"
    )
)

@Composable
fun KitabScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var arbainSections by remember { mutableStateOf<List<KitabSection>>(emptyList()) }
    var selectedBookId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        arbainSections = loadArbainFromAssets(context)
    }

    val books = remember(arbainSections) {
        listOf(
            KitabBook(
                id = "arbain",
                title = "Kitab Arbain Nawawi",
                author = "Imam Yahya bin Syaraf an-Nawawi",
                arabicTitle = "الأربعون النووية",
                sections = arbainSections
            ),
            KitabBook(
                id = "safinah",
                title = "Kitab Safinatun Najah",
                author = "Syaikh Salim bin Sumair al-Hadhrami",
                arabicTitle = "سفينة النجاة",
                sections = safinahSections
            ),
            KitabBook(
                id = "mukhtar",
                title = "Kitab Mukhtarul Ahadits",
                author = "Sayyid Ahmad al-Hasyimi",
                arabicTitle = "مختار الأحاديث",
                sections = mukhtarSections
            )
        )
    }

    val selectedBook = books.find { it.id == selectedBookId }

    BackHandler {
        if (selectedBookId != null) {
            selectedBookId = null
        } else {
            onBackToHome()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Surface(
            color = EmeraldDeep,
            shadowElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (selectedBookId != null) selectedBookId = null else onBackToHome()
                    },
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedBook?.title ?: "Kitab Hadis & Fiqih",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = selectedBook?.author ?: "Arbain Nawawi (42 Hadis), Safinatun Najah & Mukhtarul Ahadits",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        val current = selectedBook
        if (current == null) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(books, key = { it.id }) { book ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedBookId = book.id }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = book.title,
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${book.author} • ${book.sections.size} Bab/Hadis",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = book.arabicTitle,
                                fontSize = 19.sp,
                                fontFamily = quranFont,
                                color = EmeraldDeep
                            )
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(current.sections, key = { it.label }) { sec ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(50))
                                        .background(EmeraldSoft)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = sec.label,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString("${sec.label}\n${sec.arabic}\n\n${sec.indonesia}"))
                                        Toast.makeText(context, "Teks kitab disalin", Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = "Salin",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = sec.arabic,
                                fontSize = 23.sp,
                                fontFamily = quranFont,
                                lineHeight = 44.sp,
                                color = TextPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (sec.latin.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = sec.latin,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = EmeraldDeep
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = sec.indonesia,
                                fontSize = 13.sp,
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
