package id.maoneart.dkmannur.kitab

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

private val kitabBooks = listOf(
    KitabBook(
        id = "arbain",
        title = "Kitab Arbain Nawawi",
        author = "Imam Yahya bin Syaraf an-Nawawi",
        arabicTitle = "الأربعون النووية",
        sections = listOf(
            KitabSection(
                "Hadis 1 • Amal Tergantung Niat",
                "اِنَّمَا الْاَعْمَالُ بِالنِّيَّاتِ، وَاِنَّمَا لِكُلِّ امْرِئٍ مَا نَوٰى، فَمَنْ كَانَتْ هِجْرَتُهُ اِلَى اللّٰهِ وَرَسُوْلِهِ فَهِجْرَتُهُ اِلَى اللّٰهِ وَرَسُوْلِهِ",
                "Innamal a‘mālu bin-niyyāt, wa innamā likullim-ri’in mā nawā, faman kānat hijratuhū ilallāhi wa rasūlihī fahijratuhū ilallāhi wa rasūlih.",
                "Sesungguhnya setiap amal perbuatan tergantung pada niatnya, dan setiap orang akan mendapatkan balasan sesuai apa yang ia niatkan. (HR. Bukhari & Muslim)"
            ),
            KitabSection(
                "Hadis 2 • Islam, Iman & Ihsan",
                "اَلْاِسْلَامُ اَنْ تَشْهَدَ اَنْ لَا اِلٰهَ اِلَّا اللّٰهُ وَاَنَّ مُحَمَّدًا رَسُوْلُ اللّٰهِ، وَتُقِيْمَ الصَّلٰوةَ، وَتُؤْتِيَ الزَّكٰوةَ، وَتَصُوْمَ رَمَضَانَ، وَتَحُجَّ الْبَيْتَ اِنِ اسْتَطَعْتَ اِلَيْهِ سَبِيْلًا",
                "Al-Islāmu an tasyhada an lā ilāha illallāhu wa anna Muhammadan rasūlullāh, wa tuqīmash-shalāta wa tu’tiyaz-zakāta wa tashūma ramadhān...",
                "Islam adalah engkau bersaksi tiada Tuhan selain Allah dan Muhammad utusan Allah, mendirikan sholat, menunaikan zakat, berpuasa Ramadhan, dan berhaji bila mampu. (HR. Muslim)"
            ),
            KitabSection(
                "Hadis 3 • Lima Pondasi Islam",
                "بُنِيَ الْاِسْلَامُ عَلٰى خَمْسٍ: شَهَادَةِ اَنْ لَا اِلٰهَ اِلَّا اللّٰهُ وَاَنَّ مُحَمَّدًا رَسُوْلُ اللّٰهِ، وَاِقَامِ الصَّلٰوةِ، وَاِيْتَاءِ الزَّكٰوةِ، وَحَجِّ الْبَيْتِ، وَصَوْمِ رَمَضَانَ",
                "Buniyal islāmu ‘alā khamsin: syahādati an lā ilāha illallāhu wa anna Muhammadan rasūlullāh, wa iqāmish-shalāh, wa ītā-iz-zakāh, wa hajjil bayt, wa shawmi ramadhān.",
                "Islam dibangun di atas lima perkara: syahadat, mendirikan sholat, menunaikan zakat, haji ke Baitullah, dan puasa Ramadhan. (HR. Bukhari & Muslim)"
            ),
            KitabSection(
                "Hadis 6 • Halal, Haram & Syubhat",
                "اِنَّ الْحَلَالَ بَيِّنٌ وَاِنَّ الْحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا اُمُوْرٌ مُشْتَبِهَاتٌ لَا يَعْلَمُهُنَّ كَثِيْرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ فَقَدِ اسْتَبْرَاَ لِدِيْنِهِ وَعِرْضِهِ",
                "Innal halāla bayyinun wa innal harāma bayyinun, wa baynahumā umūrun musytabihāt... famanittaqasy-syubuhāti faqadistabra-a lidīnihī wa ‘irdhih.",
                "Sesungguhnya yang halal itu jelas dan yang haram itu jelas, di antara keduanya ada perkara syubhat (samar). Siapa menjaga diri dari syubhat, ia telah menjaga agama dan kehormatannya. (HR. Bukhari & Muslim)"
            ),
            KitabSection(
                "Hadis 7 • Agama Adalah Nasihat",
                "اَلدِّيْنُ النَّصِيْحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلّٰهِ وَلِكِتَابِهِ وَلِرَسُوْلِهِ وَلِاَئِمَّةِ الْمُسْلِمِيْنَ وَعَامَّتِهِمْ",
                "Ad-dīnun-nashīhah. Qulnā: liman? Qāla: lillāhi wa likitābihī wa lirasūlihī wa li-a’immatil muslimīna wa ‘āmmatihim.",
                "Agama itu adalah nasihat. Kami bertanya: 'Untuk siapa?' Nabi bersabda: 'Untuk Allah, kitab-Nya, Rasul-Nya, para pemimpin kaum muslimin, dan kaum muslimin umumnya.' (HR. Muslim)"
            ),
            KitabSection(
                "Hadis 12 • Meninggalkan yang Tidak Bermanfaat",
                "مِنْ حُسْنِ اِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيْهِ",
                "Min husni islāmil mar’i tarkuhū mā lā ya‘nīh.",
                "Di antara tanda kebaikan keislaman seseorang adalah meninggalkan hal-hal yang tidak bermanfaat baginya. (HR. Tirmidzi)"
            ),
            KitabSection(
                "Hadis 13 • Mencintai Saudara Seiman",
                "لَا يُؤْمِنُ اَحَدُكُمْ حَتّٰى يُحِبَّ لِاَخِيْهِ مَا يُحِبُّ لِنَفْسِهِ",
                "Lā yu’minu ahadukum hattā yuhibba li-akhīhi mā yuhibbu linafsih.",
                "Tidak sempurna iman salah seorang di antara kalian hingga ia mencintai bagi saudaranya apa yang ia cintai bagi dirinya sendiri. (HR. Bukhari & Muslim)"
            ),
            KitabSection(
                "Hadis 15 • Adab Berkata Baik & Memuliakan Tamu",
                "مَنْ كَانَ يُؤْمِنُ بِاللّٰهِ وَالْيَوْمِ الْاٰخِرِ فَلْيَقُلْ خَيْرًا اَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللّٰهِ وَالْيَوْمِ الْاٰخِرِ فَلْيُكْرِمْ جَارَهُ وَضَيْفَهُ",
                "Man kāna yu’minu billāhi wal yawmil ākhiri falyaqul khayran aw liyashmut... falyukrim jārahū wa dhayfah.",
                "Barang siapa beriman kepada Allah dan hari akhir hendaklah ia berkata baik atau diam, serta hendaklah memuliakan tetangga dan tamunya. (HR. Bukhari & Muslim)"
            ),
            KitabSection(
                "Hadis 16 • Larangan Marah",
                "لَا تَغْضَبْ، فَرَدَّدَ مِرَارًا، قَالَ: لَا تَغْضَبْ",
                "Lā taghdhab, faraddada mirāran, qāla: Lā taghdhab.",
                "Janganlah engkau marah. Orang itu mengulang permintaannya beberapa kali, dan Nabi tetap bersabda: 'Janganlah engkau marah.' (HR. Bukhari)"
            ),
            KitabSection(
                "Hadis 18 • Bertakwa & Akhlak Mulia",
                "اِتَّقِ اللّٰهَ حَيْثُمَا كُنْتَ، وَاَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
                "Ittaqillāha haytsumā kunta, wa atbi‘is-sayyi’atal hasanata tamhuhā, wa khāliqin-nāsa bikhuluqin hasan.",
                "Bertakwalah kepada Allah di mana saja engkau berada, iringilah keburukan dengan kebaikan niscaya kebaikan itu menghapusnya, dan pergaulilah manusia dengan akhlak yang baik. (HR. Tirmidzi)"
            ),
            KitabSection(
                "Hadis 21 • Istiqamah dalam Iman",
                "قُلْ اٰمَنْتُ بِاللّٰهِ ثُمَّ اسْتَقِمْ",
                "Qul āmantu billāhi tsummastaqim.",
                "Katakanlah: 'Aku beriman kepada Allah', kemudian beristiqamahlah (teguh pendirian di jalan ketaatan). (HR. Muslim)"
            ),
            KitabSection(
                "Hadis 23 • Kesucian Sebagian dari Iman",
                "اَلطُّهُوْرُ شَطْرُ الْاِيْمَانِ، وَالْحَمْدُ لِلّٰهِ تَمْلَأُ الْمِيْزَانَ، وَسُبْحَانَ اللّٰهِ وَالْحَمْدُ لِلّٰهِ تَمْلَاٰنِ مَا بَيْنَ السَّمَاءِ وَالْاَرْضِ",
                "Ath-thuhūru syathrul īmān, walhamdulillāhi tamla-ul mīzān, wa subhānallāhi walhamdulillāhi tamla-āni mā baynas-samā-i wal ardh.",
                "Kesucian itu adalah sebagian dari iman, bacaan Alhamdulillah memenuhi timbangan amal, dan Subhanallah walhamdulillah memenuhi antara langit dan bumi. (HR. Muslim)"
            ),
            KitabSection(
                "Hadis 32 • Larangan Membahayakan Diri & Orang Lain",
                "لَا ضَرَرَ وَلَا ضِرَارَ",
                "Lā dharara wa lā dhirār.",
                "Tidak boleh membahayakan diri sendiri dan tidak boleh membalas bahaya kepada orang lain. (HR. Ibnu Majah & Ad-Daruquthni)"
            ),
            KitabSection(
                "Hadis 40 • Hidup di Dunia Bagaikan Musafir",
                "كُنْ فِي الدُّنْيَا كَاَنَّكَ غَرِيْبٌ اَوْ عَابِرُ سَبِيْلٍ",
                "Kun fid-dunyā ka-annaka gharībun aw ‘ābiru sabīl.",
                "Jadilah engkau di dunia ini seakan-akan orang asing atau seorang pengembara (musafir). (HR. Bukhari)"
            )
        )
    ),
    KitabBook(
        id = "safinah",
        title = "Kitab Safinatun Najah",
        author = "Syaikh Salim bin Sumair al-Hadhrami",
        arabicTitle = "سفينة النجاة",
        sections = listOf(
            KitabSection(
                "Mukadimah Kitab",
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۞ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ وَبِهِ نَسْتَعِيْنُ عَلٰى اُمُوْرِ الدُّنْيَا وَالدِّيْنِ وَصَلَّى اللّٰهُ وَسَلَّمَ عَلٰى سَيِّدِنَا مُحَمَّدٍ خَاتَمِ النَّبِيِّيْنَ",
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
                "Fasal 3 • Tanda-Tanda Baligh (3 Perkara)",
                "عَلَامَاتُ الْبُلُوْغِ ثَلَاثٌ: تَمَامُ خَمْسَ عَشْرَةَ سَنَةً فِي الذَّكَرِ وَالْاُنْثٰى، وَالْاِحْتِلَامُ فِي الذَّكَرِ وَالْاُنْثٰى لِتِسْعِ سِنِيْنَ، وَالْحَيْضُ فِي الْاُنْثٰى لِتِسْعِ سِنِيْنَ",
                "‘Alāmātul bulūghi tsalātsun: tamāmu khamsa ‘asyrata sanatan fidz-dzakari wal untsā, wal ihtilāmu litis‘i sinīn, wal haydhu fil untsā litis‘i sinīn.",
                "Tanda baligh ada 3: (1) Genap umur 15 tahun (laki-laki/perempuan), (2) Keluar mani / mimpi basah usia minimal 9 tahun, (3) Haid bagi perempuan usia minimal 9 tahun."
            ),
            KitabSection(
                "Fasal 4 • Fardhu / Rukun Wudhu (6 Perkara)",
                "فُرُوْضُ الْوُضُوْءِ سِتَّةٌ: الْاَوَّلُ النِّيَّةُ، الثَّانِيْ غَسْلُ الْوَجْهِ، الثَّالِثُ غَسْلُ الْيَدَيْنِ مَعَ الْمِرْفَقَيْنِ، الرَّابِعُ مَسْحُ شَيْءٍ مِنَ الرَّأْسِ، الْخَامِسُ غَسْلُ الرِّجْلَيْنِ مَعَ الْكَعْبَيْنِ، السَّادِسُ التَّرْتِيْبُ",
                "Furūdhul wudhū-i sittah: (1) An-niyyah, (2) Ghaslul wajhi, (3) Ghaslul yadayni ma‘al mirfaqayn, (4) Mashu syay-in minar-ra’si, (5) Ghaslur-rijlayni ma‘al ka‘bayn, (6) At-tartīb.",
                "Rukun Wudhu ada 6: (1) Niat, (2) Membasuh wajah, (3) Membasuh kedua tangan hingga siku, (4) Mengusap sebagian kepala, (5) Membasuh kedua kaki hingga mata kaki, (6) Tertib (berurutan)."
            ),
            KitabSection(
                "Fasal 5 • Pembatal Wudhu (4 Perkara)",
                "نَوَاقِضُ الْوُضُوْءِ اَرْبَعَةُ اَشْيَاءَ: الْاَوَّلُ الْخَارِجُ مِنْ اَحَدِ السَّبِيْلَيْنِ مِنْ قُبُلٍ اَوْ دُبُرٍ رِيْحٌ اَوْ غَيْرُهُ اِلَّا الْمَنِيَّ، الثَّانِيْ زَوَالُ الْعَقْلِ بِنَوْمٍ اَوْ غَيْرِهِ، الثَّالِثُ الْتِقَاءُ بَشَرَتَيْ رَجُلٍ وَامْرَاَةٍ كَبِيْرَيْنِ مِنْ غَيْرِ حَائِلٍ، الرَّابِعُ مَسُّ قُبُلِ الْاٰدَمِيِّ اَوْ حَلْقَةِ دُبُرِهِ بِبَطْنِ الرَّاحَةِ",
                "Nawāqidul wudhū-i arba‘atu asyyā’: al-khāriju min ahadis-sabīlayn illal maniyy, zawālul ‘aqli binawmin aw ghayrih, iltiqā-u basyaratay rajulin wamra-atin ajnabiyyayn, wa massu qubulil ādamiyyi bibathnir-rāhah.",
                "Pembatal wudhu ada 4: (1) Keluar sesuatu dari qubul/dubur selain mani, (2) Hilang akal karena tidur/pingsan (kecuali tidur duduk mantap), (3) Bersentuhan kulit laki-laki dan perempuan bukan mahram tanpa penghalang, (4) Menyentuh kemaluan dengan telapak tangan."
            ),
            KitabSection(
                "Fasal 6 • Rukun Sholat (17 Perkara)",
                "اَرْكَانُ الصَّلٰوةِ سَبْعَةَ عَشَرَ: النِّيَّةُ، تَكْبِيْرَةُ الْاِحْرَامِ، الْقِيَامُ عَلَى الْقَادِرِ فِي الْفَرْضِ، قِرَاءَةُ الْفَاتِحَةِ، الرُّكُوْعُ، الطُّمَأْنِيْنَةُ فِيْهِ، الْاِعْتِدَالُ، الطُّمَأْنِيْنَةُ فِيْهِ، السُّجُوْدُ مَرَّتَيْنِ، الطُّمَأْنِيْنَةُ فِيْهِ، الْجُلُوْسُ بَيْنَ السَّجْدَتَيْنِ، الطُّمَأْنِيْنَةُ فِيْهِ، التَّشَهُّدُ الْاَخِيْرُ، الْقُعُوْدُ فِيْهِ، الصَّلَاةُ عَلَى النَّبِيِّ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ، السَّلَامُ، التَّرْتِيْبُ",
                "Arkānush-shalāti sab‘ata ‘asyara: an-niyyah, takbīratul ihrām, al-qiyām, qirā-atul fātihah, ar-rukū‘, al-i‘tidāl, as-sujūd, al-julūs baynas-sajdatayn, tuma’nīnah pada keempatnya, tasyahhud akhir, duduk tasyahhud, shalawat atas Nabi, salam, dan tertib.",
                "Rukun Sholat ada 17 perkara: Niat, Takbiratul Ihram, Berdiri bagi yang mampu, Membaca Al-Fatihah, Ruku', Tuma'ninah ruku', I'tidal, Tuma'ninah i'tidal, Sujud 2x, Tuma'ninah sujud, Duduk antara dua sujud, Tuma'ninah duduk, Tasyahhud akhir, Duduk tasyahhud akhir, Shalawat Nabi, Salam pertama, dan Tertib."
            )
        )
    ),
    KitabBook(
        id = "mukhtar",
        title = "Kitab Mukhtarul Ahadits",
        author = "Sayyid Ahmad al-Hasyimi",
        arabicTitle = "مختار الأحاديث",
        sections = listOf(
            KitabSection(
                "Hadis Pilihan 1 • Pintu Surga",
                "اٰتِيْ بَابَ الْجَنَّةِ يَوْمَ الْقِيَامَةِ فَاَسْتَفْتِحُ، فَيَقُوْلُ الْخَازِنُ: مَنْ اَنْتَ؟ فَاَقُوْلُ: مُحَمَّدٌ، فَيَقُوْلُ: بِكَ اُمِرْتُ لَا اَفْتَحُ لِاَحَدٍ قَبْلَكَ",
                "Ātī bābal jannati yawmal qiyāmati fasta-ftihu, fayaqūlul khāzinu: man anta? Fa-aqūlu: Muhammad. Fayaqūlu: bika umirtu lā aftahu li-ahadin qablak.",
                "Aku (Nabi Muhammad) datang ke pintu surga pada hari kiamat lalu meminta dibukakan. Penjaga surga bertanya: 'Siapa engkau?' Aku menjawab: 'Muhammad.' Maka ia berkata: 'Demi engkau aku diperintahkan tidak membukakan bagi siapa pun sebelummu.' (HR. Ahmad & Muslim)"
            ),
            KitabSection(
                "Hadis Pilihan 2 • Sebaik-baik Manusia",
                "خَيْرُ النَّاسِ اَنْفَعُهُمْ لِلنَّاسِ",
                "Khayrun-nāsi anfa‘uhum lin-nās.",
                "Sebaik-baik manusia adalah yang paling bermanfaat bagi sesama manusia. (HR. Ath-Thabrani)"
            ),
            KitabSection(
                "Hadis Pilihan 3 • Kewajiban Menuntut Ilmu",
                "طَلَبُ الْعِلْمِ فَرِيْضَةٌ عَلٰى كُلِّ مُسْلِمٍ",
                "Thalabul ‘ilmi farīdhatun ‘alā kulli muslim.",
                "Menuntut ilmu itu wajib atas setiap muslim (laki-laki maupun perempuan). (HR. Ibnu Majah)"
            ),
            KitabSection(
                "Hadis Pilihan 4 • Menyebarkan Salam & Memberi Makan",
                "اَفْشُوا السَّلَامَ، وَاَطْعِمُوا الطَّعَامَ، وَصِلُوا الْاَرْحَامَ، وَصَلُّوْا بِاللَّيْلِ وَالنَّاسُ نِيَامٌ، تَدْخُلُوا الْجَنَّةَ بِسَلَامٍ",
                "Afsyus-salām, wa ath‘imuth-tha‘ām, wa shilul arhām, wa shallū bil-layli wan-nāsu niyām, tadkhulul jannata bisalām.",
                "Sebarkanlah salam, berilah makan orang yang membutuhkan, sambunglah silaturahmi, dan sholatlah di malam hari ketika manusia tidur, niscaya kalian masuk surga dengan selamat. (HR. Tirmidzi)"
            ),
            KitabSection(
                "Hadis Pilihan 5 • Doa Mustajab Orang Tua & Musafir",
                "ثَلَاثُ دَعَوَاتٍ مُسْتَجَابَاتٌ لَا شَكَّ فِيْهِنَّ: دَعْوَةُ الْمَظْلُوْمِ، وَدَعْوَةُ الْمُسَافِرِ، وَدَعْوَةُ الْوَالِدِ عَلٰى وَلَدِهِ",
                "Tsalātsu da‘awātin mustajābātun lā syakka fīhinna: da‘watul mazhlūm, wa da‘watul musāfir, wa da‘watul wālidi ‘alā waladih.",
                "Tiga doa yang pasti dikabulkan tanpa keraguan: doa orang yang terzalimi, doa musafir, dan doa orang tua untuk anaknya. (HR. Abu Dawud & Tirmidzi)"
            ),
            KitabSection(
                "Hadis Pilihan 6 • Keutamaan Akhlak Mulia",
                "اَكْمَلُ الْمُؤْمِنِيْنَ اِيْمَانًا اَحْسَنُهُمْ خُلُقًا",
                "Akmalul mu’minīna īmānan ahsanuhum khuluqā.",
                "Orang mukmin yang paling sempurna imannya adalah yang paling baik akhlaknya. (HR. Abu Dawud & Tirmidzi)"
            ),
            KitabSection(
                "Hadis Pilihan 7 • Senyum Adalah Sedekah",
                "تَبَسُّمُكَ فِيْ وَجْهِ اَخِيْكَ لَكَ صَدَقَةٌ",
                "Tabassumuka fī wajhi akhīka laka shadaqah.",
                "Senyummu di hadapan saudaramu adalah sedekah bagimu. (HR. Tirmidzi)"
            ),
            KitabSection(
                "Hadis Pilihan 8 • Berkah di Waktu Pagi",
                "اَللّٰهُمَّ بَارِكْ لِاُمَّتِيْ فِيْ بُكُوْرِهَا",
                "Allāhumma bārik li-ummatī fī bukūrihā.",
                "Ya Allah berkahilah umatku di waktu pagi mereka. (HR. Abu Dawud & Tirmidzi)"
            )
        )
    )
)

@Composable
fun KitabScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var selectedBook by remember { mutableStateOf<KitabBook?>(null) }

    BackHandler {
        if (selectedBook != null) {
            selectedBook = null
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
                        if (selectedBook != null) selectedBook = null else onBackToHome()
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
                        text = selectedBook?.author ?: "Arbain Nawawi, Safinatun Najah & Mukhtarul Ahadits",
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
                items(kitabBooks, key = { it.id }) { book ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedBook = book }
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
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = sec.latin,
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp,
                                fontStyle = FontStyle.Italic,
                                color = EmeraldDeep
                            )
                            Spacer(modifier = Modifier.height(5.dp))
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
