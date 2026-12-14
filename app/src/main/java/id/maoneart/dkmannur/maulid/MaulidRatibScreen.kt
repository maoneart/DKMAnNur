package id.maoneart.dkmannur.maulid

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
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

enum class MaulidRatibMode {
    RATIB,
    MAULID
}

private val ratibCollectionIds = setOf("haddad", "athos", "aydrus")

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
    val surahNumber: Int? = null,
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
                "1. Tawassul & Al-Fatihah (1x)",
                "اَلْفَاتِحَةَ اِلٰى حَضْرَةِ سَيِّدِنَا وَشَفِيْعِنَا وَنَبِيِّنَا مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ، وَاِلٰى رُوْحِ صَاحِبِ الرَّاتِبِ قُطْبِ الْاِرْشَادِ الْحَبِيْبِ عَبْدِ اللّٰهِ بْنِ عَلَوِيْ الْحَدَّادِ، اَلْفَاتِحَةْ",
                "Al-Fātihah ilā hadhrati sayyidinā Muhammadin shallallāhu ‘alayhi wa sallam, wa ilā rūhi shāhibir-rātib al-Habīb ‘Abdillāhi bin ‘Alawī al-Haddād, al-Fātihah...",
                "Membaca Surah Al-Fatihah ditujukan kepada Nabi Muhammad SAW serta ruh penyusun Ratib, Quthbul Irsyad Al-Habib Abdullah bin Alawi al-Haddad."
            ),
            MaulidPassage(
                "2. Ayat Kursi (1x)",
                "اَللّٰهُ لَا اِلٰهَ اِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ ۞ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۞ لَهُ مَا فِي السَّمٰوٰتِ وَمَا فِي الْاَرْضِ ۞ مَنْ ذَا الَّذِيْ يَشْفَعُ عِنْدَهُ اِلَّا بِاِذْنِهِ ۞ وَسِعَ كُرْسِيُّهُ السَّمٰوٰتِ وَالْاَرْضَ ۞ وَلَا يَؤُوْدُهُ حِفْظُهُمَا وَهُوَ الْعَلِيُّ الْعَظِيْمُ",
                "Allāhu lā ilāha illā huwal hayyul qayyūm, lā ta’khudzuhū sinatuw-walā nawm, lahū mā fis-samāwāti wa mā fil ardh, man dzal-ladzī yasyfa‘u ‘indahū illā bi-idznih... wa lā ya-ūduhū hifzhuhumā wa huwal ‘aliyyul ‘azhīm.",
                "Allah, tidak ada Tuhan selain Dia Yang Hidup kekal lagi terus menerus mengurus makhluk-Nya; tidak mengantuk dan tidak tidur... dan Dia tidak merasa berat memelihara keduanya."
            ),
            MaulidPassage(
                "3. Aamanar-Rasulu (Al-Baqarah 285-286)",
                "اٰمَنَ الرَّسُوْلُ بِمَا اُنْزِلَ اِلَيْهِ مِنْ رَبِّهِ وَالْمُؤْمِنُوْنَ ۞ كُلٌّ اٰمَنَ بِاللّٰهِ وَمَلٰئِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ ۞ لَا يُكَلِّفُ اللّٰهُ نَفْسًا اِلَّا وُسْعَهَا ۞ رَبَّنَا وَلَا تُحَمِّلْنَا مَا لَا طَاقَةَ لَنَا بِهِ ۞ وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا ۞ اَنْتَ مَوْلٰنَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِيْنَ",
                "Āmanar-rasūlu bimā unzila ilayhi mir-rabbihī wal mu’minūn... Lā yukallifullāhu nafsan illā wus‘ahā... Wa‘fu ‘annā waghfir lanā warhamnā, anta mawlānā fanshurnā ‘alal qawmil kāfirīn.",
                "Rasul telah beriman kepada Al-Qur’an yang diturunkan kepadanya... Allah tidak membebani seseorang melainkan sesuai kesanggupannya... Maafkanlah kami, ampunilah kami, dan rahmatilah kami."
            ),
            MaulidPassage(
                "4. Tahlil & Tauhid (3x)",
                "لَا اِلٰهَ اِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ ۞ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ (٣×)",
                "Lā ilāha illallāhu wahdahū lā syarīka lah, lahul mulku wa lahul hamdu yuhyī wa yumītu wa huwa ‘alā kulli syay-in qadīr (3x).",
                "Tiada Tuhan selain Allah Yang Maha Esa tiada sekutu bagi-Nya. Milik-Nya segala kerajaan dan pujian, Dia menghidupkan dan mematikan, dan Dia Maha Kuasa atas segala sesuatu."
            ),
            MaulidPassage(
                "5. Tasbih & Tahmid (3x)",
                "سُبْحَانَ اللّٰهِ وَالْحَمْدُ لِلّٰهِ وَلَا اِلٰهَ اِلَّا اللّٰهُ وَاللّٰهُ اَكْبَرُ (٣×) ۞ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ سُبْحَانَ اللّٰهِ الْعَظِيْمِ (٣×)",
                "Subhānallāhi walhamdulillāhi wa lā ilāha illallāhu wallāhu akbar (3x). Subhānallāhi wa bihamdihī subhānallāhil ‘azhīm (3x).",
                "Maha Suci Allah, segala puji bagi Allah, tiada Tuhan selain Allah, Allah Maha Besar. Maha Suci Allah dan dengan memuji-Nya, Maha Suci Allah Yang Maha Agung."
            ),
            MaulidPassage(
                "6. Bismillahilladzi Laa Yadhurru (3x)",
                "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْاَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ (٣×)",
                "Bismillāhil-ladzī lā yadhurru ma‘as-mihī syay-un fil ardhi wa lā fis-samā-i wa huwas-samī‘ul ‘alīm (3x).",
                "Dengan nama Allah yang bersama nama-Nya tidak ada sesuatu pun di bumi dan di langit yang dapat membahayakan, dan Dia Maha Mendengar lagi Maha Mengetahui."
            ),
            MaulidPassage(
                "7. Radhitu Billahi Rabba & Hasbunallah (3x / 7x)",
                "رَضِيْنَا بِاللّٰهِ رَبًّا وَبِالْاِسْلَامِ دِيْنًا وَبِمُحَمَّدٍ نَبِيًّا (٣×) ۞ حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ (٧×)",
                "Radhīnā billāhi rabban wa bil islāmi dīnan wa bi Muhammadin nabiyyā (3x). Hasbunallāhu wa ni‘mal wakīl (7x).",
                "Kami ridha Allah sebagai Tuhan kami, Islam sebagai agama kami, dan Nabi Muhammad sebagai nabi kami. Cukuplah Allah sebagai penolong kami dan sebaik-baik pelindung."
            ),
            MaulidPassage(
                "8. Ya ‘Aliyyu Ya Kabiir & Ya Lathiifan Lam Yazal (3x)",
                "يَا عَلِيُّ يَا كَبِيْرُ، يَا عَلِيْمُ يَا قَدِيْرُ، يَا سَمِيْعُ يَا بَصِيْرُ، يَا لَطِيْفُ يَا خَبِيْرُ (٣×) ۞ يَا لَطِيْفًا لَمْ يَزَلْ اُلْطُفْ بِنَا فِيْمَا نَزَلْ (٣×)",
                "Yā ‘Aliyyu yā Kabīr, yā ‘Alīmu yā Qadīr, yā Samī‘u yā Bashīr, yā Lathīfu yā Khabīr (3x). Yā Lathīfan lam yazal, ulthuf binā fīmā nazal (3x).",
                "Wahai Yang Maha Tinggi lagi Maha Besar, Maha Mengetahui lagi Maha Kuasa, Maha Mendengar lagi Maha Melihat, Maha Lembut lagi Maha Teliti. Berlemah-lembutlah kepada kami dalam segala ketetapan-Mu."
            ),
            MaulidPassage(
                "9. Istighfar, Dzikir Tahlil & Doa Penutup Ratib Al-Haddad",
                "اَسْتَغْفِرُ اللّٰهَ رَبَّ الْبَرَايَا اَسْتَغْفِرُ اللّٰهَ مِنَ الْخَطَايَا (٤×) ۞ لَا اِلٰهَ اِلَّا اللّٰهُ (٢٠×) ۞ مُحَمَّدٌ رَسُوْلُ اللّٰهِ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ ۞ اَللّٰهُمَّ صَلِّ وَسَلِّمْ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى اٰلِهِ وَصَحْبِهِ اَجْمَعِيْنَ",
                "Astaghfirullāha rabbal barāyā, astaghfirullāha minal khathāyā (4x). Lā ilāha illallāh (20x). Muhammadur-rasūlullāhi shallallāhu ‘alayhi wa sallam. Allāhumma shalli wa sallim ‘alā sayyidinā Muhammad...",
                "Aku memohon ampun kepada Allah Tuhan seluruh makhluk dari segala dosa. Tiada Tuhan selain Allah, Nabi Muhammad adalah utusan Allah. Ya Allah limpahkan shalawat dan salam atas beliau."
            )
        )
    ),
    MaulidCollection(
        id = "athos",
        title = "Ratib Al-Athas",
        subtitle = "Habib Umar bin Abdurrahman al-Athas",
        arabicTitle = "راتب العطاس",
        passages = listOf(
            MaulidPassage(
                "1. Tawassul & Ta‘awudz (3x)",
                "اَلْفَاتِحَةُ اِلٰى حَضْرَةِ سَيِّدِنَا مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ وَاِلٰى رُوْحِ الْحَبِيْبِ عُمَرَ بْنِ عَبْدِ الرَّحْمٰنِ الْعَطَّاسِ ۞ اَعُوْذُ بِاللّٰهِ السَّمِيْعِ الْعَلِيْمِ مِنَ الشَّيْطَانِ الرَّجِيْمِ (٣×)",
                "Al-Fātihah ilā hadhrati sayyidinā Muhammadin wa ilā rūhil Habīb ‘Umar bin ‘Abdir-Rahmān al-‘Aththās. A‘ūdzu billāhis-samī‘il-‘alīmi minasy-syaithānir-rajīm (3x).",
                "Membaca Al-Fatihah untuk Nabi Muhammad SAW dan Habib Umar bin Abdurrahman al-Athos, dilanjutkan berlindung kepada Allah dari godaan setan yang terkutuk."
            ),
            MaulidPassage(
                "2. Surat Al-Hasyr (Ayat 21-24)",
                "لَوْ اَنْزَلْنَا هٰذَا الْقُرْاٰنَ عَلٰى جَبَلٍ لَرَاَيْتَهُ خَاشِعًا مُتَصَدِّعًا مِنْ خَشْيَةِ اللّٰهِ ۞ هُوَ اللّٰهُ الَّذِيْ لَا اِلٰهَ اِلَّا هُوَ عَالِمُ الْغَيْبِ وَالشَّهَادَةِ هُوَ الرَّحْمٰنُ الرَّحِيْمُ ۞ هُوَ اللّٰهُ الْخَالِقُ الْبَارِئُ الْمُصَوِّرُ لَهُ الْاَسْمَاءُ الْحُسْنٰى",
                "Law anzalnā hādzal qur’āna ‘alā jabalin lara-aytahū khāsyi‘am-mutashaddi‘an min khasyyatillāh... Huwallāhul-ladzī lā ilāha illā huwa ‘ālimul ghaybi wasy-syahādati huwar-rahmānur-rahīm...",
                "Sekiranya Kami turunkan Al-Qur’an ini kepada sebuah gunung, pasti kamu melihatnya tunduk terpecah belah karena takut kepada Allah. Dialah Allah Pemilik Asmaul Husna."
            ),
            MaulidPassage(
                "3. A‘udzu Bikalimatillah & Bismillahilladzi (3x)",
                "اَعُوْذُ بِكَلِمَاتِ اللّٰهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ (٣×) ۞ بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْاَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ (٣×)",
                "A‘ūdzu bikalimātillāhit-tāmmāti min syarri mā khalaq (3x). Bismillāhil-ladzī lā yadhurru ma‘as-mihī syay-un fil ardhi wa lā fis-samā-i wa huwas-samī‘ul ‘alīm (3x).",
                "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan segala makhluk. Dengan nama Allah yang bersama nama-Nya tiada sesuatu pun yang membahayakan."
            ),
            MaulidPassage(
                "4. Yaa Lathiifan Bikhalqihi (3x)",
                "يَا لَطِيْفًا بِخَلْقِهِ يَا عَلِيْمًا بِخَلْقِهِ يَا خَبِيْرًا بِخَلْقِهِ اُلْطُفْ بِنَا يَا لَطِيْفُ يَا عَلِيْمُ يَا خَبِيْرُ (٣×)",
                "Yā Lathīfan bikhalqihī yā ‘Alīman bikhalqihī yā Khabīran bikhalqihī, ulthuf binā yā Lathīfu yā ‘Alīmu yā Khabīr (3x).",
                "Wahai Yang Maha Lembut kepada makhluk-Nya, Maha Mengetahui dan Maha Teliti atas makhluk-Nya, berlemah-lembutlah kepada kami."
            ),
            MaulidPassage(
                "5. Hasbunallahu, Shalawat & Istighfar",
                "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ (٧×) ۞ اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ اَللّٰهُمَّ صَلِّ عَلَيْهِ وَسَلِّمْ (١٠×) ۞ اَسْتَغْفِرُ اللّٰهَ (١١×)",
                "Hasbunallāhu wa ni‘mal wakīl (7x). Allāhumma shalli ‘alā Muhammad, Allāhumma shalli ‘alayhi wa sallim (10x). Astaghfirullāh (11x).",
                "Cukuplah Allah sebagai penolong kami. Ya Allah limpahkan shalawat dan salam atas Nabi Muhammad. Aku memohon ampun kepada Allah."
            ),
            MaulidPassage(
                "6. Yaa Allah Biha & Doa Penutup Ratib Al-Athos",
                "يَا اللّٰهُ بِهَا يَا اللّٰهُ بِهَا يَا اللّٰهُ بِحُسْنِ الْخَاتِمَةِ (٣×) ۞ اَللّٰهُمَّ اِنَّا نَسْتَحْفِظُكَ وَنَسْتَوْدِعُكَ اَدْيَانَنَا وَاَبْدَانَنَا وَاَنْفُسَنَا وَاَمْوَالَنَا وَاَهْلَنَا وَكُلَّ شَيْءٍ اَعْطَيْتَنَا",
                "Yā Allāhu bihā yā Allāhu bihā yā Allāhu bihusnil khātimah (3x). Allāhumma innā nastahfidzuka wa nastaudi‘uka adyānanā wa abdānanā wa anfusanā wa amwālanā wa ahlanā wa kulla syay-in a‘thaytanā.",
                "Ya Allah wafatkanlah kami dalam keadaan husnul khatimah. Ya Allah sesungguhnya kami memohon penjagaan dan menitipkan kepada-Mu agama, raga, jiwa, harta, dan keluarga kami."
            )
        )
    ),
    MaulidCollection(
        id = "aydrus",
        title = "Ratib Al-Aydrus (Syamsis Syumus)",
        subtitle = "Al-Imam Abdullah bin Abu Bakar al-Aydrus al-Akbar",
        arabicTitle = "راتب العيدروس",
        passages = listOf(
            MaulidPassage(
                "1. Tawassul & Al-Fatihah",
                "اَلْفَاتِحَةَ عَلٰى نِيَّةِ حِفْظِ الظَّاهِرِ وَالْبَاطِنِ وَالنَّفْسِ وَالْاَهْلِ وَالْمَالِ وَالدِّيْنِ وَالدُّنْيَا وَالْاٰخِرَةِ وَاِلٰى حَضْرَةِ صَاحِبِ الرَّاتِبِ الْحَبِيْبِ عَبْدِ اللّٰهِ بْنِ اَبِيْ بَكْرٍ الْعَيْدَرُوْسِ",
                "Al-Fātihah ‘alā niyyati hifzhizh-zhāhiri wal bāthin... wa ilā hadhrati shāhibir-rātib al-Habīb ‘Abdillāhi bin Abī Bakrin al-‘Aydarūs...",
                "Membaca Al-Fatihah dengan niat penjagaan lahir batin, keluarga, harta, agama, dunia dan akhirat, serta untuk penyusun Ratib Al-Habib Abdullah bin Abu Bakar Al-Aydrus."
            ),
            MaulidPassage(
                "2. Awal Surat Al-Baqarah (Ayat 1-5) & Ayat Kursi",
                "الۤمّۤ ۞ ذٰلِكَ الْكِتٰبُ لَا رَيْبَ فِيْهِ هُدًى لِّلْمُتَّقِيْنَ ۞ الَّذِيْنَ يُؤْمِنُوْنَ بِالْغَيْبِ وَيُقِيْمُوْنَ الصَّلٰوةَ ۞ اَللّٰهُ لَا اِلٰهَ اِلَّا هُوَ الْحَيُّ الْقَيُّوْمُ",
                "Alif lām mīm. Dzālikal kitābu lā rayba fīhi hudal-lil muttaqīn... Allāhu lā ilāha illā huwal hayyul qayyūm...",
                "Alif Lam Mim. Kitab Al-Qur’an ini tiada keraguan padanya, petunjuk bagi orang bertakwa... Dilanjutkan Ayat Kursi dan akhir Surah Al-Baqarah."
            ),
            MaulidPassage(
                "3. Tahlil (3x) & Tasbih (3x / 9x)",
                "لَا اِلٰهَ اِلَّا اللّٰهُ، لَا اِلٰهَ اِلَّا اللّٰهُ، لَا اِلٰهَ اِلَّا اللّٰهُ مُحَمَّدٌ رَسُوْلُ اللّٰهِ ۞ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ سُبْحَانَ اللّٰهِ الْعَظِيْمِ (٣×) ۞ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ (٩×)",
                "Lā ilāha illallāh, Lā ilāha illallāh, Lā ilāha illallāhu Muhammadur-rasūlullāh. Subhānallāhi wa bihamdihī subhānallāhil ‘azhīm (3x). Subhānallāhi wa bihamdih (9x).",
                "Tiada Tuhan selain Allah, Muhammad utusan Allah. Maha Suci Allah dengan segala puji bagi-Nya, Maha Suci Allah Yang Maha Agung."
            ),
            MaulidPassage(
                "4. Doa Penutup Ratib Al-Aydrus",
                "اَللّٰهُمَّ اِنِّيْ اَسْاَلُكَ مِنْ فُجَاءَةِ الْخَيْرِ وَاَعُوْذُ بِكَ مِنْ فُجَاءَةِ الشَّرِّ ۞ رَبَّنَا اغْفِرْ لَنَا وَتُبْ عَلَيْنَا اِنَّكَ اَنْتَ التَّوَّابُ الرَّحِيْمُ ۞ اَللّٰهُمَّ اِنِّيْ اَسْاَلُكَ رِضَاكَ وَالْجَنَّةَ وَاَعُوْذُ بِكَ مِنْ سَخَطِكَ وَالنَّارِ",
                "Allāhumma innī as-aluka min fujā-atil khayri wa a‘ūdzu bika min fujā-atisy-syarr. Rabbanaghfir lanā wa tub ‘alaynā innaka antat-tawwābur-rahīm. Allāhumma innī as-aluka ridhāka wal jannata wa a‘ūdzu bika min sakhathika wan-nār.",
                "Ya Allah aku memohon kepada-Mu kebaikan yang datang tiba-tiba dan berlindung dari keburukan yang datang tiba-tiba. Ya Allah aku memohon ridha-Mu dan surga serta berlindung dari murka-Mu dan neraka."
            )
        )
    ),
    MaulidCollection(
        id = "yasin",
        title = "Surat Yasin (83 Ayat)",
        subtitle = "Lengkap Arab, Latin & Terjemah Kemenag RI",
        arabicTitle = "سورة يس",
        surahNumber = 36
    ),
    MaulidCollection(
        id = "barzanji",
        title = "Maulid Barzanji",
        subtitle = "Syaikh Ja’far bin Hasan al-Barzanji",
        arabicTitle = "مولد البرزنجي",
        passages = listOf(
            MaulidPassage(
                "1. Pujian Awal & Rawi 1 (Abtadi-ul Imlaa’a)",
                "اَلْجَنَّةُ وَنَعِيْمُهَا سَعْدٌ لِمَنْ يُصَلِّيْ وَيُسَلِّمُ وَيُبَارِكُ عَلَيْهِ ۞ اَبْتَدِئُ الْاِمْلَاءَ بِاسْمِ الذَّاتِ الْعَلِيَّةِ ۞ مُسْتَدِرًّا فَيْضَ الْبَرَكَاتِ عَلٰى مَا اَنَالَهُ وَاَوْلَاهُ",
                "Al-jannatu wa na‘īmuhā sa‘dun liman yushallī wa yusallimu wa yubāriku ‘alayh. Abtadi-ul imlā-a bismidz-dzātil ‘aliyyah, mustadirran faydlal barakāti ‘alā mā anālahū wa awlāh.",
                "Surga dan kenikmatannya adalah keberuntungan bagi siapa yang bershalawat dan memberi salam kepada Nabi. Aku mulai membacakan kisah ini dengan menyebut nama Dzat Yang Maha Tinggi."
            ),
            MaulidPassage(
                "2. Pujian & Shalawat atas Cahaya Nubuwwah",
                "وَاُثْنِيْ بِحَمْدٍ مَوَارِدُهُ سَائِغَةٌ هَنِيَّةٌ ۞ وَاُصَلِّيْ وَاُسَلِّمُ عَلَى النُّوْرِ الْمَوْصُوْفِ بِالتَّقَدُّمِ وَالْاَوَّلِيَّةِ ۞ الْمُنْتَقِلِ فِي الْغُرَرِ الْكَرِيْمَةِ وَالْجِبَاهِ",
                "Wa utsnī bihamdin mawāriduhū sā-ighatun haniyyah, wa ushallī wa usallimu ‘alan-nūril maushūfi bit-taqaddumi wal awwaliyyah, al-muntaqili fil ghuraril karīmati wal jibāh.",
                "Dan aku memuji dengan pujian yang indah, serta bershalawat dan salam atas cahaya yang disifati dengan keutamaan dan keawalan, yang berpindah pada keturunan mulia."
            ),
            MaulidPassage(
                "3. Shalawat Barzanji (Sela Rawi)",
                "يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ يَا رَبِّ صَلِّ عَلَيْهِ وَسَلِّمْ ۞ يَا رَبِّ بَلِّغْهُ الْوَسِيْلَةْ ۞ يَا رَبِّ خُصَّهُ بِالْفَضِيْلَةْ",
                "Yā Rabbi shalli ‘alā Muhammad, Yā Rabbi shalli ‘alayhi wa sallim. Yā Rabbi ballighhul wasīlah, Yā Rabbi khushshahū bil fadhīlah.",
                "Ya Allah limpahkanlah shalawat atas Nabi Muhammad, sampaikanlah beliau pada derajat wasilah dan khususkan beliau dengan keutamaan."
            ),
            MaulidPassage(
                "4. Permohonan Ridha & Ampunan",
                "يَا رَبِّ وَارْضَ عَنِ الصَّحَابَةْ ۞ يَا رَبِّ وَارْضَ عَنِ السُّلَالَةْ ۞ يَا رَبِّ وَارْحَمْ وَالِدِيْنَا ۞ يَا رَبِّ وَارْحَمْنَا جَمِيْعًا",
                "Yā Rabbi wardha ‘anish-shahābah, Yā Rabbi wardha ‘anis-sulālah. Yā Rabbi warham wālidīnā, Yā Rabbi warhamnā jamī‘ā.",
                "Ya Allah ridhailah para sahabat dan keturunan beliau, sayangilah kedua orang tua kami, serta rahmatilah kami semuanya."
            )
        )
    ),
    MaulidCollection(
        id = "dibai",
        title = "Maulid Diba'i",
        subtitle = "Imam Wajihuddin Abdurrahman ad-Diba'i",
        arabicTitle = "مولد الديبعي",
        passages = listOf(
            MaulidPassage(
                "1. Niat & Pembukaan Majelis Diba'i",
                "نَوَيْنَا قِرَاءَةَ الْمَوْلِدِ الدِّيْبَعِيْ مِثْلَ مَا نَوَى صَاحِبُ الْمَوْلِدِ الشَّيْخُ عَبْدُ الرَّحْمٰنِ الدِّيْبَعِيُّ ۞ يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ يَا رَبِّ صَلِّ عَلَيْهِ وَسَلِّمْ",
                "Nawaynā qirā-atal mawlidid-dība‘ī mitsla mā nawā shāhibul mawlid. Yā Rabbi shalli ‘alā Muhammad, Yā Rabbi shalli ‘alayhi wa sallim.",
                "Kami berniat membaca Maulid ad-Diba’i sebagaimana niat penyusunnya. Ya Allah limpahkan shalawat dan salam atas Nabi Muhammad."
            ),
            MaulidPassage(
                "2. Inna Fatahna & Laqad Jaa-akum",
                "اِنَّا فَتَحْنَا لَكَ فَتْحًا مُّبِيْنًا ۞ لَقَدْ جَاءَكُمْ رَسُوْلٌ مِّنْ اَنْفُسِكُمْ عَزِيْزٌ عَلَيْهِ مَا عَنِتُّمْ حَرِيْصٌ عَلَيْكُمْ بِالْمُؤْمِنِيْنَ رَءُوْفٌ رَّحِيْمٌ",
                "Innā fatakhnā laka fatham-mubīnā. Laqad jā-akum rasūlum-min anfusikum ‘azīzun ‘alayhi mā ‘anittum harīshun ‘alaykum bil mu’minīna ra-ūfur-rahīm.",
                "Sesungguhnya Kami telah memberikan kepadamu kemenangan yang nyata. Sungguh telah datang kepadamu seorang Rasul dari kaummu sendiri yang sangat penyantun lagi penyayang terhadap orang mukmin."
            ),
            MaulidPassage(
                "3. Ashraqal Badru ‘Alayna",
                "اَشْرَقَ الْبَدْرُ عَلَيْنَا ۞ فَاخْتَفَتْ مِنْهُ الْبُدُوْرُ ۞ مِثْلَ حُسْنِكَ مَا رَاَيْنَا ۞ قَطُّ يَا وَجْهَ السُّرُوْرِ",
                "Asyraqal badru ‘alaynā fakhtafat minhul budūr, mitsla husnika mā ra-aynā qaththu yā wajhas-surūr.",
                "Telah terbit bulan purnama di atas kami, maka pudarlah cahaya purnama lainnya. Tak pernah kami melihat keelokan sepertimu wahai wajah pembawa kebahagiaan."
            ),
            MaulidPassage(
                "4. Doa Penutup Maulid Diba'i",
                "اَلْحَمْدُ لِلّٰهِ رَبِّ الْعٰلَمِيْنَ ۞ اَللّٰهُمَّ بِحُرْمَةِ هٰذَا النَّبِيِّ الْكَرِيْمِ وَاٰلِهِ وَاَصْحَابِهِ السَّالِكِيْنَ عَلٰى مَنْهَجِهِ الْقَوِيْمِ ۞ اِجْعَلْنَا مِنْ خِيَارِ اُمَّتِهِ وَاحْشُرْنَا غَدًا فِيْ زُمْرَتِهِ",
                "Alhamdulillāhi rabbil ‘ālamīn. Allāhumma bihurmati hādzan-nabiyyil karīmi wa ālihī wa ash-hābihis-sālikīna ‘alā manhajihil qawīm, ij‘alnā min khiyāri ummatihī wahsyurnā ghadan fī zumratih.",
                "Segala puji bagi Allah Tuhan semesta alam. Ya Allah dengan kemuliaan Nabi yang mulia ini, jadikanlah kami sebaik-baik umatnya dan kumpulkan kami kelak dalam golongannya."
            )
        )
    ),
    MaulidCollection(
        id = "simtudduror",
        title = "Maulid Simthud Durar",
        subtitle = "Habib Ali bin Muhammad al-Habsyi",
        arabicTitle = "سمط الدرر",
        passages = listOf(
            MaulidPassage(
                "1. Sholawat Pembuka Simtudduror",
                "يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ مَا لَاحَ فِي الْاُفْقِ نُوْرُ كَوْكَبْ ۞ يَا رَبِّ صَلِّ عَلٰى مُحَمَّدْ ۞ اَلْفَاتِحِ الْخَاتِمِ الْمُقَرَّبْ",
                "Yā Rabbi shalli ‘alā Muhammad, mā lāha fil ufuqi nūru kawkab. Yā Rabbi shalli ‘alā Muhammad, al-fātihil khātimil muqarrab.",
                "Ya Tuhan limpahkan shalawat kepada Nabi Muhammad selama cahaya bintang masih bersinar di ufuk, sang pembuka, penutup para nabi, dan kekasih yang didekatkan."
            ),
            MaulidPassage(
                "2. Pasal Pertama & Kedua (Alhamdulillahil Qawiyyi)",
                "اَلْحَمْدُ لِلّٰهِ الْقَوِيِّ سُلْطَانُهُ ۞ اَلْوَاضِحِ بُرْهَانُهُ ۞ اَلْمَبْسُوْطِ فِي الْوُجُوْدِ كَرَمُهُ وَاِحْسَانُهُ",
                "Alhamdulillāhil qawiyyi sulthānuh, al-wādhihi burhānuh, al-mabsūthi fil wujūdi karamuhū wa ihsānuh.",
                "Segala puji bagi Allah yang Maha Kuat kekuasaan-Nya, yang nyata bukti-Nya, yang terhampar luas di alam semesta kemurahan dan kebaikan-Nya."
            ),
            MaulidPassage(
                "3. Pasal Kelima (Mahalul Qiyam Simtudduror)",
                "اَشْرَقَ الْكَوْنُ ابْتِهَاجًا ۞ بِوُجُوْدِ الْمُصْطَفٰى اَحْمَدْ ۞ وَلِاَهْلِ الْكَوْنِ اُنْسٌ ۞ وَسُرُوْرٌ قَدْ تَجَدَّدْ",
                "Asyraqal kaunubtihājan biwujūdil Mushthafā Ahmad, wa li-ahlil kauni unsun wa surūrun qad tajaddad.",
                "Alam semesta bersinar penuh kegembiraan dengan hadirnya Al-Musthafa Ahmad, dan bagi penghuni alam tercurah kehangatan serta kebahagiaan yang terus bersemi."
            ),
            MaulidPassage(
                "4. Doa Penutup Simtudduror",
                "وَلَمَّا نَظَمَ الْفِكْرُ مِنْ دَرَارِيِّ الْاَوْصَافِ الْمُحَمَّدِيَّةِ عُقُوْدًا ۞ تَوَجَّهْتُ اِلَى اللّٰهِ مُتَوَسِّلًا بِسَيِّدِيْ وَحَبِيْبِيْ مُحَمَّدٍ صَلَّى اللّٰهُ عَلَيْهِ وَسَلَّمَ اَنْ يَجْعَلَ سَعْيِيْ فِيْهِ مَشْكُوْرًا",
                "Wa lammā nazhamal fikru min darāriyyil aushāfil muhammadiyyati ‘uqūdā, tawajjahtu ilallāhi mutawassilan bisayyidī wa habībī Muhammadin an yaj‘ala sa‘yī fīhi masykūrā.",
                "Ketika pemikiran telah merangkai mutiara sifat Muhammad sebagai kalung yang indah, aku menghadap Allah bertawasul dengan Nabi Muhammad agar usahaku ini diterima dan disyukuri."
            )
        )
    ),
    MaulidCollection(
        id = "azab",
        title = "Surat Al-Ahzab (73 Ayat)",
        subtitle = "Lengkap Arab, Latin & Terjemah Kemenag RI",
        arabicTitle = "سورة الأحزاب",
        surahNumber = 33
    ),
    MaulidCollection(
        id = "qiyam",
        title = "Surat Al-Qiyamah (40 Ayat)",
        subtitle = "Lengkap Arab, Latin & Terjemah Kemenag RI",
        arabicTitle = "سورة القيامة",
        surahNumber = 75
    )
)

private suspend fun loadRatibDataFromAssets(context: Context): Map<String, List<MaulidPassage>> = withContext(Dispatchers.IO) {
    try {
        val raw = context.assets.open("ratib_data.json").bufferedReader().use { it.readText() }
        val root = JSONObject(raw)
        val result = mutableMapOf<String, List<MaulidPassage>>()
        val keys = root.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val arr = root.optJSONArray(key) ?: continue
            val list = mutableListOf<MaulidPassage>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val no = obj.optInt("no", i + 1)
                val customLabel = obj.optString("label", "").trim()
                val ar = obj.optString("arabic", "").trim()
                val lt = obj.optString("latin", "").trim()
                val tr = obj.optString("translation", "").trim()
                if (ar.isNotBlank()) {
                    list.add(
                        MaulidPassage(
                            label = if (customLabel.isNotBlank()) customLabel else "Bagian $no",
                            arabic = ar,
                            latin = lt,
                            indonesia = tr
                        )
                    )
                }
            }
            if (list.isNotEmpty()) {
                result[key] = list
            }
        }
        result
    } catch (_: Exception) {
        emptyMap()
    }
}

@Composable
fun MaulidRatibScreen(
    mode: MaulidRatibMode = MaulidRatibMode.MAULID,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val quranFont = remember { FontFamily(Font(R.font.lpmq_isep_misbah)) }

    var selectedCollectionId by remember(mode) { mutableStateOf<String?>(null) }
    var surahMap by remember { mutableStateOf<Map<Int, SurahData>>(emptyMap()) }
    var externalData by remember { mutableStateOf<Map<String, List<MaulidPassage>>>(emptyMap()) }

    LaunchedEffect(mode) {
        if (mode == MaulidRatibMode.MAULID && surahMap.isEmpty()) {
            val neededSurahs = setOf(33, 36, 75)
            val surahs = QuranRepository.loadAllSurahs(context)
            surahMap = surahs.filter { it.number in neededSurahs }.associateBy { it.number }
        }
        if (externalData.isEmpty()) {
            externalData = loadRatibDataFromAssets(context)
        }
    }

    val collections = remember(externalData, mode) {
        val filtered = when (mode) {
            MaulidRatibMode.RATIB -> maulidCollections.filter { it.id in ratibCollectionIds }
            MaulidRatibMode.MAULID -> maulidCollections.filter { it.id !in ratibCollectionIds }
        }
        filtered.map { col ->
            val ext = externalData[col.id]
            if (!ext.isNullOrEmpty()) col.copy(passages = ext) else col
        }
    }
    val selectedCollection = collections.find { it.id == selectedCollectionId }
    val defaultHeaderTitle = if (mode == MaulidRatibMode.RATIB) "Ratib" else "Maulid & Surat Pilihan"
    val defaultHeaderSubtitle = if (mode == MaulidRatibMode.RATIB) {
        "Pilih bacaan Ratib dari daftar di bawah"
    } else {
        "Pilih bacaan Maulid & Surat Pilihan"
    }

    BackHandler {
        if (selectedCollectionId != null) {
            selectedCollectionId = null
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
                        if (selectedCollectionId != null) selectedCollectionId = null else onBackToHome()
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
                        text = selectedCollection?.title ?: defaultHeaderTitle,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = selectedCollection?.subtitle ?: defaultHeaderSubtitle,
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
                items(collections, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, DividerLight, RoundedCornerShape(16.dp))
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedCollectionId = item.id }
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
        } else if (current.surahNumber != null) {
            val surah = surahMap[current.surahNumber]
            if (surah == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldDeep)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(surah.ayahs, key = { it.number }) { ayah ->
                        PassageCard(
                            label = "${surah.latinName} • Ayat ${ayah.number}",
                            arabic = ayah.arabic,
                            latin = ayah.latin,
                            indonesia = ayah.indonesia,
                            quranFont = quranFont,
                            onCopy = {
                                clipboard.setText(AnnotatedString("${surah.latinName} Ayat ${ayah.number}\n${ayah.arabic}\n\n\"${ayah.indonesia}\""))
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
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(12.dp))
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
                Spacer(modifier = Modifier.width(8.dp))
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
            if (latin.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = latin,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    fontStyle = FontStyle.Italic,
                    color = EmeraldDeep
                )
            }
            if (indonesia.isNotBlank()) {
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
}
