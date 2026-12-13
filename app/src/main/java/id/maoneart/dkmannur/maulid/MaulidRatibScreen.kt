package id.maoneart.dkmannur.maulid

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
import id.maoneart.dkmannur.quran.QuranRepository
import id.maoneart.dkmannur.quran.SurahData
import id.maoneart.dkmannur.ui.theme.*

private data class MaulidPassage(
    val label: String,
    val arabic: String,
    val latin: String,
    val indonesia: String
)

private data class MaulidCollection(
    val id: String,
    val title: String,
    val subtitle: String,
    val arabicTitle: String,
    val passages: List<MaulidPassage> = emptyList()
)

private val maulidCollections = listOf(
    MaulidCollection(
        id = "haddad",
        title = "Ratib Al-Haddad",
        subtitle = "Habib Abdullah bin Alwi al-Haddad",
        arabicTitle = "راتب الحداد",
        passages = listOf(
            MaulidPassage(
                "1. Ayat Kursi (1x)",
                "اَللّٰهُ لَا اِلٰهَ اِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ ۞ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۞ لَهُ مَا فِي السَّمٰوٰتِ وَمَا فِي الْاَرْضِ",
                "Allāhu lā ilāha illā huwal hayyul qayyūm, lā ta’khudzuhū sinatuw-walā nawm, lahū mā fis-samāwāti wa mā fil ardh...",
                "Allah, tidak ada Tuhan selain Dia Yang Hidup kekal lagi terus menerus mengurus makhluk-Nya; tidak mengantuk dan tidak tidur..."
            ),
            MaulidPassage(
                "2. Aamanar-Rasulu (Al-Baqarah 285-286)",
                "اٰمَنَ الرَّسُوْلُ بِمَا اُنْزِلَ اِلَيْهِ مِنْ رَبِّهِ وَالْمُؤْمِنُوْنَ ۞ كُلٌّ اٰمَنَ بِاللّٰهِ وَمَلٰئِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ",
                "Āmanar-rasūlu bimā unzila ilayhi mir-rabbihī wal mu’minūn, kullun āmana billāhi wa malā-ikatihī wa kutubihī wa rusulih...",
                "Rasul telah beriman kepada Al-Qur’an yang diturunkan kepadanya dari Tuhannya, demikian pula orang-orang yang beriman..."
            ),
            MaulidPassage(
                "3. Tahlil & Tauhid (3x)",
                "لَا اِلٰهَ اِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ ۞ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
                "Lā ilāha illallāhu wahdahū lā syarīka lah, lahul mulku wa lahul hamdu yuhyī wa yumītu wa huwa ‘alā kulli syay-in qadīr (3x).",
                "Tiada Tuhan selain Allah Yang Maha Esa tiada sekutu bagi-Nya. Milik-Nya segala kerajaan dan pujian, Dia menghidupkan dan mematikan, dan Dia Maha Kuasa atas segala sesuatu."
            ),
            MaulidPassage(
                "4. Tasbih & Tahmid (3x)",
                "سُبْحَانَ اللّٰهِ وَالْحَمْدُ لِلّٰهِ وَلَا اِلٰهَ اِلَّا اللّٰهُ وَاللّٰهُ اَكْبَرُ (٣×) ۞ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ سُبْحَانَ اللّٰهِ الْعَظِيْمِ (٣×)",
                "Subhānallāhi walhamdulillāhi wa lā ilāha illallāhu wallāhu akbar (3x). Subhānallāhi wa bihamdihī subhānallāhil ‘azhīm (3x).",
                "Maha Suci Allah, segala puji bagi Allah, tiada Tuhan selain Allah, Allah Maha Besar. Maha Suci Allah dan dengan memuji-Nya, Maha Suci Allah Yang Maha Agung."
            ),
            MaulidPassage(
                "5. Bismillahilladzi Laa Yadhurru (3x)",
                "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْاَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
                "Bismillāhil-ladzī lā yadhurru ma‘as-mihī syay-un fil ardhi wa lā fis-samā-i wa huwas-samī‘ul ‘alīm (3x).",
                "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi dan di langit yang dapat membahayakan, dan Dia Maha Mendengar lagi Maha Mengetahui."
            ),
            MaulidPassage(
                "6. Radhitu Billahi Rabba & Istighfar",
                "رَضِيْنَا بِاللّٰهِ رَبًّا وَبِالْاِسْلَامِ دِيْنًا وَبِمُحَمَّدٍ نَبِيًّا (٣×) ۞ اَسْتَغْفِرُ اللّٰهَ رَبَّ الْبَرَايَا اَسْتَغْفِرُ اللّٰهَ مِنَ الْخَطَايَا (٤×)",
                "Radhīnā billāhi rabban wa bil islāmi dīnan wa bi Muhammadin nabiyyā (3x). Astaghfirullāha rabbal barāyā, astaghfirullāha minal khathāyā (4x).",
                "Kami ridha Allah sebagai Tuhan kami, Islam sebagai agama kami, dan Nabi Muhammad sebagai nabi kami. Aku memohon ampun kepada Allah Tuhan seluruh makhluk dari segala dosa."
            )
        )
    ),
    MaulidCollection(
        id = "athos",
        title = "Ratib Al-Athos",
        subtitle = "Habib Umar bin Abdurrahman al-Athos",
        arabicTitle = "راتب العطاس",
        passages = listOf(
            MaulidPassage(
                "1. Surat Al-Hasyr (Ayat 21-24)",
                "لَوْ اَنْزَلْنَا هٰذَا الْقُرْاٰنَ عَلٰى جَبَلٍ لَرَاَيْتَهُ خَاشِعًا مُتَصَدِّعًا مِنْ خَشْيَةِ اللّٰهِ",
                "Law anzalnā hādzal qur’āna ‘alā jabalin lara-aytahū khāsyi‘am-mutashaddi‘an min khasyyatillāh...",
                "Sekiranya Kami turunkan Al-Qur’an ini kepada sebuah gunung, pasti kamu akan melihatnya tunduk terpecah belah disebabkan takut kepada Allah..."
            ),
            MaulidPassage(
                "2. A‘udzu Bikalimatillahit-Tammati (3x)",
                "اَعُوْذُ بِكَلِمَاتِ اللّٰهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ (٣×)",
                "A‘ūdzu bikalimātillāhit-tāmmāti min syarri mā khalaq (3x).",
                "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan segala makhluk yang Dia ciptakan."
            ),
            MaulidPassage(
                "3. Yaa Lathiifan Bikhalqihi (3x)",
                "يَا لَطِيْفًا بِخَلْقِهِ يَا عَلِيْمًا بِخَلْقِهِ يَا خَبِيْرًا بِخَلْقِهِ اُلْطُفْ بِنَا يَا لَطِيْفُ يَا عَلِيْمُ يَا خَبِيْرُ",
                "Yā Lathīfan bikhalqihī yā ‘Alīman bikhalqihī yā Khabīran bikhalqihī, ulthuf binā yā Lathīfu yā ‘Alīmu yā Khabīr (3x).",
                "Wahai Yang Maha Lembut kepada makhluk-Nya, Maha Mengetahui dan Maha Teliti atas makhluk-Nya, berlemah-lembutlah kepada kami."
            ),
            MaulidPassage(
                "4. Hasbunallahu & Shalawat (7x)",
                "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ (٧×) ۞ اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ اَللّٰهُمَّ صَلِّ عَلَيْهِ وَسَلِّمْ (١٠×)",
                "Hasbunallāhu wa ni‘mal wakīl (7x). Allāhumma shalli ‘alā Muhammad, Allāhumma shalli ‘alayhi wa sallim (10x).",
                "Cukuplah Allah sebagai penolong kami dan sebaik-baik pelindung. Ya Allah limpahkan shalawat dan salam atas Nabi Muhammad."
            ),
            MaulidPassage(
                "5. Yaa Allah Biha (3x)",
                "يَا اللّٰهُ بِهَا يَا اللّٰهُ بِهَا يَا اللّٰهُ بِحُسْنِ الْخَاتِمَةِ",
                "Yā Allāhu bihā yā Allāhu bihā yā Allāhu bihusnil khātimah (3x).",
                "Ya Allah dengan rahmat-Mu, Ya Allah dengan berkah kalimat-Mu, wafatkanlah kami dalam keadaan husnul khatimah."
            )
        )
    ),
    MaulidCollection(
        id = "aydrus",
        title = "Ratib Al-Aydrus",
        subtitle = "Al-Imam Abdullah bin Abu Bakar al-Aydrus al-Akbar",
        arabicTitle = "راتب العيدروس",
        passages = listOf(
            MaulidPassage(
                "1. Pembukaan Al-Fatihah & Asmaul Husna",
                "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ ۞ اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ ۞ يَا رَحْمٰنُ يَا رَحِيْمُ يَا مَلِكُ يَا قُدُّوْسُ يَا سَلَامُ",
                "Bismillāhir-rahmānir-rahīm, Alhamdulillāhi rabbil ‘ālamīn. Yā Rahmān, Yā Rahīm, Yā Malik, Yā Quddūs, Yā Salām.",
                "Dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang. Wahai Dzat Yang Maha Pengasih, Maha Penyayang, Maha Merajai, Maha Suci, Maha Pemberi Keselamatan."
            ),
            MaulidPassage(
                "2. Tahlil & Tasbih Al-Aydrus",
                "لَا اِلٰهَ اِلَّا اللّٰهُ الْعَظِيْمُ الْحَلِيْمُ ۞ لَا اِلٰهَ اِلَّا اللّٰهُ رَبُّ الْعَرْشِ الْعَظِيْمِ ۞ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ",
                "Lā ilāha illallāhul ‘azhīmul halīm, Lā ilāha illallāhu rabbul ‘arsyil ‘azhīm, Subhānallāhi wa bihamdih.",
                "Tiada Tuhan selain Allah Yang Maha Agung lagi Maha Penyantun, Tiada Tuhan selain Allah Pemilik ‘Arsy yang agung, Maha Suci Allah dan segala puji bagi-Nya."
            ),
            MaulidPassage(
                "3. Shalawat & Doa Keselamatan",
                "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى اٰلِهِ وَصَحْبِهِ وَسَلِّمْ ۞ رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْاٰخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                "Allāhumma shalli ‘alā sayyidinā Muhammadin wa ‘alā ālihī wa shahbihī wa sallim. Rabbanā ātinā fid-dunyā hasanatan wa fil ākhirati hasanatan wa qinā ‘adzāban-nār.",
                "Ya Allah limpahkanlah shalawat dan salam kepada junjungan kami Nabi Muhammad beserta keluarga dan sahabatnya. Ya Tuhan kami, berilah kami kebaikan di dunia dan di akhirat serta lindungilah kami dari siksa neraka."
            )
        )
    ),
    MaulidCollection(
        id = "yasin",
        title = "Surat Yasin (83 Ayat)",
        subtitle = "Lengkap Arab, Latin & Terjemah Kemenag RI",
        arabicTitle = "سورة يس"
    ),
    MaulidCollection(
        id = "barzanji",
        title = "Maulid Al-Barzanji",
        subtitle = "Syaikh Ja’far al-Barzanji",
        arabicTitle = "مولد البرزنجي",
        passages = listOf(
            MaulidPassage(
                "Pembukaan (Ibtida’)",
                "اَبْتَدِئُ الْاِمْلَاءَ بِاسْمِ الذَّاتِ الْعَلِيَّةِ ۞ مُسْتَدِرًّا فَيْضَ الْبَرَكَاتِ عَلٰى مَا اَنَالَهُ وَاَوْلَاهُ",
                "Abtadi-ul imlā-a bismidz-dzātil ‘aliyyah, mustadirran faydlal barakāti ‘alā mā anālahū wa awlāh.",
                "Saya mulai membacakan kisah ini dengan menyebut nama Dzat Yang Maha Tinggi, seraya memohon limpahan keberkahan atas segala nikmat yang telah Dia karuniakan."
            ),
            MaulidPassage(
                "Shalawat Pembuka",
                "عَطِّرِ اللّٰهُمَّ قَبْرَهُ الْكَرِيْمَ بِعَرْفٍ شَذِيٍّ مِنْ صَلَاةٍ وَتَسْلِيْمٍ ۞ اَللّٰهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَيْهِ",
                "‘Aththirillāhumma qabrahul karīma bi’arfin syadziyyin min shalātin wa taslīm. Allāhumma shalli wa sallim wa bārik ‘alayh.",
                "Ya Allah, harumkanlah makam beliau yang mulia dengan keharuman shalawat dan salam yang semerbak."
            )
        )
    ),
    MaulidCollection(
        id = "dibai",
        title = "Maulid Ad-Diba'i",
        subtitle = "Imam Abdurrahman ad-Diba'i",
        arabicTitle = "مولد الديبعي",
        passages = listOf(
            MaulidPassage(
                "Yaa Rabbi Shalli",
                "يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ يَا رَبِّ صَلِّ عَلَيْهِ وَسَلِّمْ",
                "Yā Rabbi shalli ‘alā Muhammad, Yā Rabbi shalli ‘alayhi wa sallim.",
                "Ya Tuhan kami, limpahkanlah shalawat kepada Nabi Muhammad. Ya Tuhan kami, limpahkanlah shalawat dan salam atas beliau."
            ),
            MaulidPassage(
                "Ashraqal Badru",
                "اَشْرَقَ الْبَدْرُ عَلَيْنَا ۞ فَاخْتَفَتْ مِنْهُ الْبُدُوْرُ ۞ مِثْلَ حُسْنِكَ مَا رَاَيْنَا ۞ قَطُّ يَا وَجْهَ السُّرُوْرِ",
                "Asyraqal badru ‘alaynā fakhtafat minhul budūr, mitsla husnika mā ra-aynā qaththu yā wajhas-surūr.",
                "Telah terbit bulan purnama di atas kami, maka pudarlah cahaya purnama lainnya. Tak pernah kami melihat keelokan sepertimu wahai wajah pembawa kebahagiaan."
            )
        )
    ),
    MaulidCollection(
        id = "simtudduror",
        title = "Maulid Simtudduror",
        subtitle = "Habib Ali bin Muhammad al-Habsyi",
        arabicTitle = "سمط الدرر",
        passages = listOf(
            MaulidPassage(
                "Pembukaan Simtudduror",
                "يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ اَشْرَفِ بَدْرٍ فِي الْكَوْنِ اَشْرَقْ",
                "Yā Rabbi shalli ‘alā Muhammad, asyrafi badrin fil kawni asyraq.",
                "Ya Allah limpahkanlah shalawat kepada Nabi Muhammad, purnama paling mulia yang bersinar di alam semesta."
            ),
            MaulidPassage(
                "Untaian Mutiara Akhlak",
                "اَلْحَمْدُ لِلّٰهِ الْقَوِيِّ سُلْطَانُهُ ۞ اَلْوَاضِحِ بُرْهَانُهُ ۞ اَلْمَبْسُوْطِ فِي الْوُجُوْدِ كَرَمُهُ وَاِحْسَانُهُ",
                "Alhamdulillāhil qawiyyi sulthānuh, al-wādhihi burhānuh, al-mabsūthi fil wujūdi karamuhū wa ihsānuh.",
                "Segala puji bagi Allah yang Maha Kuat kekuasaan-Nya, yang nyata bukti-Nya, yang terhampar luas kemurahan dan kebaikan-Nya."
            )
        )
    ),
    MaulidCollection(
        id = "azab",
        title = "Maulid Al-‘Azab & Ahzab",
        subtitle = "Syaikh Muhammad al-‘Azab & Hizib Dzikir",
        arabicTitle = "مولد العزب",
        passages = listOf(
            MaulidPassage(
                "Pembukaan Maulid Al-‘Azab",
                "اَلْحَمْدُ لِلّٰهِ الَّذِيْ اَنْزَلَ عَلٰى عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَلْ لَهُ عِوَجًا ۞ وَصَلَّى اللّٰهُ عَلٰى سَيِّدِنَا مُحَمَّدٍ خَاتَمِ النَّبِيِّيْنَ",
                "Alhamdulillāhil-ladzī anzala ‘alā ‘abdihil kitāba walam yaj‘al lahū ‘iwajā, wa shallallāhu ‘alā sayyidinā Muhammadin khātamin-nabiyyīn.",
                "Segala puji bagi Allah yang telah menurunkan Al-Kitab kepada hamba-Nya tanpa kebengkokan, dan semoga shalawat tercurah atas Nabi Muhammad penutup para nabi."
            ),
            MaulidPassage(
                "Ahzab Perlindungan",
                "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ نِعْمَ الْمَوْلٰى وَنِعْمَ النَّصِيْرُ ۞ وَلَا حَوْلَ وَلَا قُوَّةَ اِلَّا بِاللّٰهِ الْعَلِيِّ الْعَظِيْمِ",
                "Hasbunallāhu wa ni‘mal wakīl, ni‘mal mawlā wa ni‘man nashīr, wa lā hawla wa lā quwwata illā billāhil ‘aliyyil ‘azhīm.",
                "Cukuplah Allah menjadi penolong kami dan Allah adalah sebaik-baik pelindung, sebaik-baik pemimpin dan sebaik-baik penolong."
            )
        )
    ),
    MaulidCollection(
        id = "qiyam",
        title = "Mahalul Qiyam & Sholawat",
        subtitle = "Yaa Nabi Salam ‘Alaika & Tibbil Qulub",
        arabicTitle = "محل القيام",
        passages = listOf(
            MaulidPassage(
                "Mahalul Qiyam (Yaa Nabi Salam ‘Alaika)",
                "يَا نَبِيْ سَلَامٌ عَلَيْكَ ۞ يَا رَسُوْلْ سَلَامٌ عَلَيْكَ ۞ يَا حَبِيْبْ سَلَامٌ عَلَيْكَ ۞ صَلَوَاتُ اللّٰهِ عَلَيْكَ",
                "Yā Nabī salāmun ‘alayka, Yā Rasūl salāmun ‘alayka, Yā Habīb salāmun ‘alayka, shalawātullāhi ‘alayka.",
                "Wahai Nabi, salam sejahtera atasmu. Wahai Rasul, salam sejahtera atasmu. Wahai Kekasih Allah, salam sejahtera atasmu. Shalawat Allah tercurah kepadamu."
            ),
            MaulidPassage(
                "Marhaban Yaa Nuural ‘Aini",
                "مَرْحَبًا يَا نُوْرَ الْعَيْنِ ۞ مَرْحَبًا جَدَّ الْحُسَيْنِ ۞ صَلَّى اللّٰهُ عَلٰى مُحَمَّدْ ۞ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمْ",
                "Marhaban yā nūral ‘ayni, marhaban jaddal Husayni, shallallāhu ‘alā Muhammad, shallallāhu ‘alayhi wa sallam.",
                "Selamat datang wahai cahaya mata, selamat datang kakek Al-Husain. Semoga Allah melimpahkan shalawat dan salam atas Nabi Muhammad."
            ),
            MaulidPassage(
                "Sholawat Tibbil Qulub",
                "اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ طِبِّ الْقُلُوْبِ وَدَوَائِهَا ۞ وَعَافِيَةِ الْاَبْدَانِ وَشِفَائِهَا ۞ وَنُوْرِ الْاَبْصَارِ وَضِيَائِهَا",
                "Allāhumma shalli ‘alā sayyidinā Muhammadin thibbil qulūbi wa dawā-ihā, wa ‘āfiyatil abdāni wa syifā-ihā, wa nūril abshāri wa dliyā-ihā.",
                "Ya Allah limpahkan shalawat kepada junjungan kami Nabi Muhammad, penyembuh dan obat hati, penyehat badan, serta cahaya penglihatan."
            )
        )
    )
)

@Composable
fun MaulidRatibScreen(onBackToHome: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var selectedCollection by remember { mutableStateOf<MaulidCollection?>(null) }
    var yasinSurah by remember { mutableStateOf<SurahData?>(null) }

    LaunchedEffect(Unit) {
        val surahs = QuranRepository.loadAllSurahs(context)
        yasinSurah = surahs.find { it.number == 36 }
    }

    BackHandler {
        if (selectedCollection != null) {
            selectedCollection = null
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
                        if (selectedCollection != null) selectedCollection = null else onBackToHome()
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
                        text = selectedCollection?.title ?: "Maulid, Ratib & Yasin",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = selectedCollection?.subtitle ?: "Pilih bacaan dari daftar di bawah",
                        fontSize = 11.5.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        val current = selectedCollection
        if (current == null) {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(maulidCollections, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCollection = item }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.subtitle,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = item.arabicTitle,
                                fontSize = 19.sp,
                                fontFamily = quranFont,
                                color = EmeraldDeep
                            )
                        }
                    }
                }
            }
        } else if (current.id == "yasin") {
            val yasin = yasinSurah
            if (yasin == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldDeep)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(yasin.ayahs, key = { it.number }) { ayah ->
                        PassageCard(
                            label = "Yasin • Ayat ${ayah.number}",
                            arabic = ayah.arabic,
                            latin = ayah.latin,
                            indonesia = ayah.indonesia,
                            quranFont = quranFont,
                            onCopy = {
                                clipboard.setText(AnnotatedString("Yasin Ayat ${ayah.number}\n${ayah.arabic}\n\n\"${ayah.indonesia}\""))
                                Toast.makeText(context, "Ayat disalin", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(current.passages, key = { it.label }) { p ->
                    PassageCard(
                        label = p.label,
                        arabic = p.arabic,
                        latin = p.latin,
                        indonesia = p.indonesia,
                        quranFont = quranFont,
                        onCopy = {
                            clipboard.setText(AnnotatedString("${p.label}\n${p.arabic}\n\n${p.indonesia}"))
                            Toast.makeText(context, "Bacaan disalin", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PassageCard(
    label: String,
    arabic: String,
    latin: String,
    indonesia: String,
    quranFont: FontFamily,
    onCopy: () -> Unit
) {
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
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldDeep
                    )
                }
                IconButton(onClick = onCopy, modifier = Modifier.size(30.dp)) {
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
                text = arabic,
                fontSize = 24.sp,
                fontFamily = quranFont,
                lineHeight = 46.sp,
                color = TextPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = latin,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                fontStyle = FontStyle.Italic,
                color = EmeraldDeep
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = indonesia,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = TextPrimary
            )
        }
    }
}
