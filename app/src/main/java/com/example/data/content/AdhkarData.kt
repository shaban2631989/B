package com.example.data.content

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack

enum class DhikrCategory(val titleAr: String, val subtitleAr: String) {
    MORNING("أذكار الصباح", "حصن المسلم منذ الفجر حتى الضحى"),
    EVENING("أذكار المساء", "السكينة والطمأنينة من العصر حتى الليل"),
    AFTER_PRAYER("أذكار بعد الصلاة", "ما يُقال بعد التسليم من الصلوات المفروضة"),
    SLEEP("أذكار النوم", "الأذكار المأثورة قبل المنام")
}

data class DhikrItem(
    val id: String,
    val category: DhikrCategory,
    val textAr: String,
    val virtueAr: String,
    val referenceAr: String,
    val targetCount: Int,
    val audioUrl: String = "https://www.hisnmuslim.com/audio/ar/75.mp3",
    val everyAyahCode: String? = null,
    val fullSurahNumber: Int? = null
)

data class AdhkarSheikhOption(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    @DrawableRes val avatarDrawable: Int,
    val everyAyahFolder: String,
    val continuousStreamUrl: String,
    val mp3QuranBaseUrl: String = "https://server8.mp3quran.net/afs"
)

object AdhkarRepository {
    val sheikhs: List<AdhkarSheikhOption> = listOf(
        AdhkarSheikhOption(
            id = "alafasy",
            nameAr = "مشاري راشد العفاسي",
            styleAr = "صوت خاشع ومؤثر",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Alafasy_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/mishary_alafasi",
            mp3QuranBaseUrl = "https://server8.mp3quran.net/afs"
        ),
        AdhkarSheikhOption(
            id = "durayhem",
            nameAr = "الشيخ حمد الدريهم",
            styleAr = "حصن المسلم • مطابق للنص",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Alafasy_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/athkar_sabah",
            mp3QuranBaseUrl = "https://server8.mp3quran.net/afs"
        ),
        AdhkarSheikhOption(
            id = "abbad",
            nameAr = "الشيخ فارس عباد",
            styleAr = "نبرة إيمانية هادئة",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103,
            everyAyahFolder = "Fares_Abbad_64kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/fares_abbad",
            mp3QuranBaseUrl = "https://server8.mp3quran.net/frs_a"
        ),
        AdhkarSheikhOption(
            id = "maher",
            nameAr = "ماهر المعيقلي",
            styleAr = "إمام الحرم المكي",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "MaherAlMuaiqly128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/maher",
            mp3QuranBaseUrl = "https://server12.mp3quran.net/maher"
        ),
        AdhkarSheikhOption(
            id = "ghamdi",
            nameAr = "سعد الغامدي",
            styleAr = "ترتيل عذب ومرتب",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Ghamadi_40kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/saad_alghamdi",
            mp3QuranBaseUrl = "https://server7.mp3quran.net/s_gmd"
        ),
        AdhkarSheikhOption(
            id = "sudais",
            nameAr = "عبد الرحمن السديس",
            styleAr = "المسجد الحرام بمكة",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/abdulrahman_alsudaes",
            mp3QuranBaseUrl = "https://server11.mp3quran.net/sds"
        ),
        AdhkarSheikhOption(
            id = "dossari",
            nameAr = "ياسر الدوسري",
            styleAr = "الحرم المكي • صوت مؤثر",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Yasser_Ad-Dussary_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/yasser_aldosari",
            mp3QuranBaseUrl = "https://server11.mp3quran.net/yasser"
        ),
        AdhkarSheikhOption(
            id = "minshawi",
            nameAr = "محمد صديق المنشاوي",
            styleAr = "مرتل • صوت السماء",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103,
            everyAyahFolder = "Minshawy_Murattal_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi_mojawwad",
            mp3QuranBaseUrl = "https://server10.mp3quran.net/minsh"
        ),
        AdhkarSheikhOption(
            id = "abdulbasit",
            nameAr = "عبد الباسط عبد الصمد",
            styleAr = "تلاوة مصرية خاشعة",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103,
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad",
            mp3QuranBaseUrl = "https://server7.mp3quran.net/basit"
        ),
        AdhkarSheikhOption(
            id = "husary",
            nameAr = "محمود خليل الحصري",
            styleAr = "شيخ المقارئ • مرتل",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103,
            everyAyahFolder = "Husary_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/mahmoud_khalil_alhussary",
            mp3QuranBaseUrl = "https://server13.mp3quran.net/husr"
        ),
        AdhkarSheikhOption(
            id = "shuraym",
            nameAr = "سعود الشريم",
            styleAr = "المسجد الحرام بمكة",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Saood_ash-Shuraym_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/saud_alshuraim",
            mp3QuranBaseUrl = "https://server7.mp3quran.net/shur"
        ),
        AdhkarSheikhOption(
            id = "hudhaify",
            nameAr = "علي الحذيفي",
            styleAr = "المسجد النبوي الشريف",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936,
            everyAyahFolder = "Hudhaify_128kbps",
            continuousStreamUrl = "https://backup.qurango.net/radio/ali_alhuthaifi",
            mp3QuranBaseUrl = "https://server9.mp3quran.net/hthfi"
        )
    )

    fun sheikhById(id: String): AdhkarSheikhOption =
        sheikhs.firstOrNull { it.id == id } ?: sheikhs.first()

    fun resolveDhikrTrack(
        dhikr: DhikrItem,
        sheikhId: String,
        trackIdPrefix: String = "dhikr"
    ): AudioTrack {
        val sheikh = sheikhById(sheikhId)
        val (url, sourceLabel) = when {
            dhikr.fullSurahNumber != null -> {
                val surahPad = dhikr.fullSurahNumber.toString().padStart(3, '0')
                "${sheikh.mp3QuranBaseUrl}/$surahPad.mp3" to sheikh.nameAr
            }
            dhikr.everyAyahCode != null -> {
                "https://everyayah.com/data/${sheikh.everyAyahFolder}/${dhikr.everyAyahCode}.mp3" to sheikh.nameAr
            }
            else -> {
                // Non-Quranic Prophetic adhkar always play exact matching Hisn Al-Muslim recording
                dhikr.audioUrl to "الشيخ حمد الدريهم (حصن المسلم — مطابق للنص)"
            }
        }
        return AudioTrack(
            id = "${trackIdPrefix}_${dhikr.id}",
            titleAr = dhikr.textAr.take(42),
            subtitleAr = "${dhikr.category.titleAr} • ${dhikr.referenceAr}",
            reciterOrSourceAr = sourceLabel,
            category = AudioCategory.ADHKAR,
            streamUrl = url,
            isLiveRadio = false
        )
    }

    val items: List<DhikrItem> = listOf(
        // MORNING
        DhikrItem(
            "m1", DhikrCategory.MORNING,
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            "من قالها حين يصبح أُجير من الجن حتى يمسي.",
            "آية الكرسي - سورة البقرة ٢٥٥",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/75.mp3",
            everyAyahCode = "002255"
        ),
        DhikrItem(
            "m2", DhikrCategory.MORNING,
            "قُلْ هُوَ اللَّهُ أَحَدٌ، اللَّهُ الصَّمَدُ، لَمْ يَلِدْ وَلَمْ يُولَدْ، وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ.",
            "من قالها ثلاثاً حين يصبح وحين يمسي كفته من كل شيء.",
            "سورة الإخلاص",
            3,
            audioUrl = "https://server8.mp3quran.net/afs/112.mp3",
            fullSurahNumber = 112
        ),
        DhikrItem(
            "m3", DhikrCategory.MORNING,
            "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ، مِن شَرِّ مَا خَلَقَ، وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ، وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ، وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ.",
            "المعوذات ثلاث مرات للحفظ والتحصين.",
            "سورة الفلق",
            3,
            audioUrl = "https://server8.mp3quran.net/afs/113.mp3",
            fullSurahNumber = 113
        ),
        DhikrItem(
            "m4", DhikrCategory.MORNING,
            "قُلْ أَعُوذُ بِرَبِّ النَّاسِ، مَلِكِ النَّاسِ، إِلَٰهِ النَّاسِ، مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ، الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ، مِنَ الْجِنَّةِ وَالنَّاسِ.",
            "المعوذات ثلاث مرات للحفظ والتحصين.",
            "سورة الناس",
            3,
            audioUrl = "https://server8.mp3quran.net/afs/114.mp3",
            fullSurahNumber = 114
        ),
        DhikrItem(
            "m5", DhikrCategory.MORNING,
            "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ.",
            "ذكر عظيم في افتتاح الصباح بالتوكل على الله.",
            "رواه مسلم",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/77.mp3"
        ),
        DhikrItem(
            "m6", DhikrCategory.MORNING,
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            "سيد الاستغفار: من قالها موقناً بها فمات من يومه دخل الجنة.",
            "رواه البخاري",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/79.mp3"
        ),
        DhikrItem(
            "m7", DhikrCategory.MORNING,
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            "من قالها ثلاثاً لم يضره شيء.",
            "رواه أبو داود والترمذي",
            3,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/86.mp3"
        ),
        DhikrItem(
            "m8", DhikrCategory.MORNING,
            "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            "كان حقاً على الله أن يرضيه يوم القيامة.",
            "رواه أحمد وأبو داود",
            3,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/87.mp3"
        ),
        DhikrItem(
            "m9", DhikrCategory.MORNING,
            "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ.",
            "حُطّت خطاياه وإن كانت مثل زبد البحر.",
            "متفق عليه",
            100,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/91.mp3"
        ),
        // EVENING
        DhikrItem(
            "e1", DhikrCategory.EVENING,
            "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            "من قالها حين يمسي أُجير من الجن حتى يصبح.",
            "آية الكرسي - سورة البقرة ٢٥٥",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/75.mp3",
            everyAyahCode = "002255"
        ),
        DhikrItem(
            "e2", DhikrCategory.EVENING,
            "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا.",
            "استفتاح المساء بالثناء والتوكل على الله.",
            "رواه مسلم",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/77.mp3"
        ),
        DhikrItem(
            "e3", DhikrCategory.EVENING,
            "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            "من أذكار المساء الثابتة عن النبي ﷺ.",
            "رواه الترمذي",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/78.mp3"
        ),
        DhikrItem(
            "e4", DhikrCategory.EVENING,
            "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            "حفظ من الهوام والشرور في المساء.",
            "رواه مسلم",
            3,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/97.mp3"
        ),
        DhikrItem(
            "e5", DhikrCategory.EVENING,
            "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            "من قالها سبعاً كفاه الله ما أهمه من أمر الدنيا والآخرة.",
            "رواه أبو داود",
            7,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/83.mp3"
        ),
        DhikrItem(
            "e6", DhikrCategory.EVENING,
            "اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَٰهَ إِلَّا أَنْتَ.",
            "طلب العافية الكاملة في الجسد والسمع والبصر.",
            "رواه أبو داود",
            3,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/82.mp3"
        ),
        DhikrItem(
            "e7", DhikrCategory.EVENING,
            "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ.",
            "أدركته شفاعة النبي ﷺ يوم القيامة.",
            "رواه الطبراني",
            10,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/53.mp3"
        ),
        // AFTER PRAYER
        DhikrItem(
            "p1", DhikrCategory.AFTER_PRAYER,
            "أَسْتَغْفِرُ اللَّهَ (ثلاثاً)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            "أول ما يقوله النبي ﷺ بعد السلام من الصلاة.",
            "رواه مسلم",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/66.mp3"
        ),
        DhikrItem(
            "p2", DhikrCategory.AFTER_PRAYER,
            "سُبْحَانَ اللَّهِ.",
            "يُسبَّح الله دبر كل صلاة ثلاثاً وثلاثين.",
            "متفق عليه",
            33,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/69.mp3"
        ),
        DhikrItem(
            "p3", DhikrCategory.AFTER_PRAYER,
            "الْحَمْدُ لِلَّهِ.",
            "يُحمد الله دبر كل صلاة ثلاثاً وثلاثين.",
            "متفق عليه",
            33,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/69.mp3"
        ),
        DhikrItem(
            "p4", DhikrCategory.AFTER_PRAYER,
            "اللَّهُ أَكْبَرُ.",
            "يُكبَّر الله دبر كل صلاة ثلاثاً وثلاثين.",
            "متفق عليه",
            33,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/69.mp3"
        ),
        DhikrItem(
            "p5", DhikrCategory.AFTER_PRAYER,
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ.",
            "تمام المائة: غُفرت خطاياه وإن كانت مثل زبد البحر.",
            "رواه مسلم",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/68.mp3"
        ),
        // SLEEP
        DhikrItem(
            "s1", DhikrCategory.SLEEP,
            "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            "من أذكار الاضطجاع للنوم.",
            "متفق عليه",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/102.mp3"
        ),
        DhikrItem(
            "s2", DhikrCategory.SLEEP,
            "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            "يُقال عند وضع اليد اليمنى تحت الخد الأيمن.",
            "رواه أبو داود",
            3,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/104.mp3"
        ),
        DhikrItem(
            "s3", DhikrCategory.SLEEP,
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            "ذكر مأثور عند النوم.",
            "رواه البخاري",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/105.mp3"
        ),
        DhikrItem(
            "s4", DhikrCategory.SLEEP,
            "سُبْحَانَ اللَّهِ (٣٣)، الْحَمْدُ لِلَّهِ (٣٣)، اللَّهُ أَكْبَرُ (٣٤).",
            "خير من خادم لمن واظب عليها عند المنام.",
            "متفق عليه",
            1,
            audioUrl = "https://www.hisnmuslim.com/audio/ar/106.mp3"
        )
    )

    val tasbihPresets: List<Pair<String, Int>> = listOf(
        "سُبْحَانَ اللَّهِ" to 33,
        "الْحَمْدُ لِلَّهِ" to 33,
        "اللَّهُ أَكْبَرُ" to 33,
        "لَا إِلَٰهَ إِلَّا اللَّهُ" to 100,
        "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ" to 100,
        "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ" to 100
    )

    fun byCategory(category: DhikrCategory): List<DhikrItem> = items.filter { it.category == category }
}
