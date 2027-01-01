package com.example.data.content

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class MuezzinVoice(
    val id: String,
    val nameAr: String,
    val mosqueOrStyleAr: String,
    val archiveCollectionId: String?,
    val fileKeyword: String?,
    @DrawableRes val avatarDrawable: Int = R.drawable.img_sheikh_haramain_1798793957936
)

enum class AdhanSoundMode(val titleAr: String, val descAr: String) {
    FULL_ADHAN("أذان كامل", "تشغيل صوت الأذان الكامل عند دخول الوقت"),
    SHORT_TAKBIR("تكبير قصير", "نغمة تنبيه قصيرة مع التكبير"),
    VIBRATE_ONLY("اهتزاز فقط", "تنبيه بالاهتزاز دون صوت"),
    SILENT("صامت", "إشعار مرئي فقط دون صوت أو اهتزاز")
}

enum class NotificationDisplayStyle(val titleAr: String) {
    EXPANDED_CARD("إشعار موسّع بالتفاصيل"),
    COMPACT_BANNER("إشعار مختصر"),
    QUIET_BADGE("شريط حالة هادئ")
}

data class SalawatFormula(
    val id: String,
    val textAr: String,
    val virtueAr: String
)

data class SalawatFormulaOverride(
    val id: String,
    val customTextAr: String,
    val customVirtueAr: String = "صيغة مخصصة للصلاة على النبي ﷺ",
    val isCustomAdded: Boolean = false
)

enum class SalawatStartMode(val titleAr: String, val descAr: String) {
    ALWAYS("في أي وقت (٢٤ ساعة)", "يعمل التذكير تلقائياً طوال اليوم دون تقييد بوقت"),
    FROM_START_TIME("بدءاً من ساعة محددة", "يبدأ التذكير اليومي من الوقت الذي تحدده"),
    DAYTIME_WINDOW("خلال فترة محددة", "يعمل بين ساعة البداية وساعة النهاية فقط")
}

enum class TickerContentType(val titleAr: String) {
    ALL("الكل (أذكار وأحاديث وصلوات)"),
    ADHKAR("أذكار وتسبيح"),
    SALAWAT("الصلاة على النبي ﷺ"),
    HADITH("أحاديث نبوية"),
    DUA("أدعية قرآنية ونبوية")
}

enum class TickerPosition(val titleAr: String) {
    TOP("أعلى الشاشة"),
    TOP_START("أعلى اليمين"),
    TOP_END("أعلى اليسار"),
    CENTER("منتصف الشاشة"),
    BOTTOM("أسفل الشاشة"),
    BOTTOM_START("أسفل اليمين"),
    BOTTOM_END("أسفل اليسار")
}

enum class TickerShape(val titleAr: String) {
    PILL("كبسولة"),
    CARD("بطاقة"),
    BANNER("شريط ممتد")
}

enum class TickerSize(val titleAr: String) {
    SMALL("صغير"),
    MEDIUM("متوسط"),
    LARGE("كبير")
}

data class ReligiousTickerItem(
    val id: String,
    val type: TickerContentType,
    val labelAr: String,
    val textAr: String,
    val sourceAr: String
)

object MuezzinCatalog {
    val voices: List<MuezzinVoice> = listOf(
        MuezzinVoice(
            id = "makkah",
            nameAr = "أذان الحرم المكي (علي أحمد ملا)",
            mosqueOrStyleAr = "المسجد الحرام • نبرة مكة المهيبة",
            archiveCollectionId = "MakkahAzan",
            fileKeyword = "mp3"
        ),
        MuezzinVoice(
            id = "alafasy",
            nameAr = "الشيخ مشاري راشد العفاسي",
            mosqueOrStyleAr = "صوت ندي خاشع • الكويت",
            archiveCollectionId = "adhan.notifications",
            fileKeyword = "afasy"
        ),
        MuezzinVoice(
            id = "madinah",
            nameAr = "أذان المسجد النبوي الشريف",
            mosqueOrStyleAr = "المدينة المنورة • روحانية هادئة",
            archiveCollectionId = "Mp3CollectionAdzan",
            fileKeyword = "madinah"
        ),
        MuezzinVoice(
            id = "abdulbasit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            mosqueOrStyleAr = "الأسلوب المصري الكلاسيكي",
            archiveCollectionId = "Mp3CollectionAdzan",
            fileKeyword = "abdul",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        MuezzinVoice(
            id = "aqsa",
            nameAr = "أذان المسجد الأقصى المبارك",
            mosqueOrStyleAr = "القدس الشريف • مقام حجازي",
            archiveCollectionId = "Mp3CollectionAdzan",
            fileKeyword = "aqsa",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        MuezzinVoice(
            id = "offline_tts",
            nameAr = "نداء الأذان الصوتي (بدون إنترنت)",
            mosqueOrStyleAr = "يعمل دائماً بدون إنترنت",
            archiveCollectionId = null,
            fileKeyword = null,
            avatarDrawable = R.drawable.img_hero_mosque
        )
    )

    val preAdhanOptions: List<Int> = listOf(0, 5, 10, 15)

    fun byId(id: String): MuezzinVoice = voices.firstOrNull { it.id == id } ?: voices.first()

    suspend fun resolveAdhanTrack(voice: MuezzinVoice): AudioTrack? = withContext(Dispatchers.IO) {
        val collectionId = voice.archiveCollectionId ?: return@withContext null
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(12, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .build()
            val req = Request.Builder().url("https://archive.org/metadata/$collectionId").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val json = JSONObject(resp.body?.string().orEmpty())
                val files = json.optJSONArray("files") ?: return@withContext null
                var fallbackFile: String? = null
                var matchedFile: String? = null
                for (i in 0 until files.length()) {
                    val name = files.getJSONObject(i).optString("name", "")
                    if (name.endsWith(".mp3", ignoreCase = true)) {
                        if (fallbackFile == null) fallbackFile = name
                        if (voice.fileKeyword != null && name.contains(voice.fileKeyword, ignoreCase = true)) {
                            matchedFile = name
                            break
                        }
                    }
                }
                val chosen = matchedFile ?: fallbackFile ?: return@withContext null
                val encoded = chosen.split('/').joinToString("/") {
                    URLEncoder.encode(it, "UTF-8").replace("+", "%20")
                }
                AudioTrack(
                    id = "adhan_preview_${voice.id}",
                    titleAr = voice.nameAr,
                    subtitleAr = voice.mosqueOrStyleAr,
                    reciterOrSourceAr = "صوت الأذان",
                    category = AudioCategory.ADHKAR,
                    streamUrl = "https://archive.org/download/$collectionId/$encoded",
                    isLiveRadio = false
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}

data class SalawatVoiceOption(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val streamUrl: String,
    @DrawableRes val avatarDrawable: Int = R.drawable.img_sheikh_haramain_1798793957936
)

object SalawatVoiceCatalog {
    val voices: List<SalawatVoiceOption> = listOf(
        SalawatVoiceOption(
            id = "salawat_durayhem_ibrahim",
            nameAr = "الشيخ حمد الدريهم (الصلاة الإبراهيمية)",
            styleAr = "اللهم صلِّ على محمد وعلى آل محمد...",
            streamUrl = "https://www.hisnmuslim.com/audio/ar/53.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_durayhem_azwaj",
            nameAr = "الشيخ حمد الدريهم (على أزواجه وذريته)",
            styleAr = "اللهم صلِّ على محمد وعلى أزواجه وذريته...",
            streamUrl = "https://www.hisnmuslim.com/audio/ar/54.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_durayhem_fadl",
            nameAr = "الشيخ حمد الدريهم (فضل الصلاة على النبي ﷺ)",
            styleAr = "من صلى عليّ صلاةً صلى الله عليه بها عشراً",
            streamUrl = "https://www.hisnmuslim.com/audio/ar/ar_7esn_AlMoslem_by_Doors_108.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_alafasy",
            nameAr = "الشيخ مشاري راشد العفاسي",
            styleAr = "قوله تعالى ﴿إِنَّ اللَّهَ وَمَلَائِكَتَهُ يُصَلُّونَ عَلَى النَّبِيِّ...﴾",
            streamUrl = "https://everyayah.com/data/Alafasy_128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_sudais",
            nameAr = "الشيخ عبد الرحمن السديس",
            styleAr = "الحرم المكي • آية الصلاة على النبي ﷺ",
            streamUrl = "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_maher",
            nameAr = "الشيخ ماهر المعيقلي",
            styleAr = "الحرم المكي • تلاوة خاشعة ندية",
            streamUrl = "https://everyayah.com/data/MaherAlMuaiqly128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_dossari",
            nameAr = "الشيخ ياسر الدوسري",
            styleAr = "الحرم المكي • نبرة مؤثرة",
            streamUrl = "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_shuraym",
            nameAr = "الشيخ سعود الشريم",
            styleAr = "الحرم المكي الشريف • مرتل",
            streamUrl = "https://everyayah.com/data/Saood_ash-Shuraym_128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        ),
        SalawatVoiceOption(
            id = "salawat_minshawi",
            nameAr = "الشيخ محمد صديق المنشاوي",
            styleAr = "صوت السماء • تلاوة مصرية خاشعة",
            streamUrl = "https://everyayah.com/data/Minshawy_Murattal_128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        SalawatVoiceOption(
            id = "salawat_abdulbasit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            styleAr = "مرتل • الحنجرة الذهبية",
            streamUrl = "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        SalawatVoiceOption(
            id = "salawat_husary",
            nameAr = "الشيخ محمود خليل الحصري",
            styleAr = "شيخ المقارئ المصرية • مرتل متقن",
            streamUrl = "https://everyayah.com/data/Husary_128kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        SalawatVoiceOption(
            id = "salawat_abbad",
            nameAr = "الشيخ فارس عباد",
            styleAr = "نبرة هادئة وخاشعة",
            streamUrl = "https://everyayah.com/data/Fares_Abbad_64kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_azhar_1798793958103
        ),
        SalawatVoiceOption(
            id = "salawat_ghamdi",
            nameAr = "الشيخ سعد الغامدي",
            styleAr = "ترتيل عذب وهادئ",
            streamUrl = "https://everyayah.com/data/Ghamadi_40kbps/033056.mp3",
            avatarDrawable = R.drawable.img_sheikh_haramain_1798793957936
        )
    )

    fun byId(id: String): SalawatVoiceOption =
        voices.firstOrNull { it.id == id } ?: voices.first()
}

object SalawatCatalog {
    val formulas: List<SalawatFormula> = listOf(
        SalawatFormula(
            "salawat_1",
            "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ ﷺ",
            "من صلى عليّ صلاةً صلى الله عليه بها عشراً."
        ),
        SalawatFormula(
            "salawat_2",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
            "الصلاة الإبراهيمية الكاملة كما علمها النبي ﷺ لأصحابه."
        ),
        SalawatFormula(
            "salawat_3",
            "صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ تَسْلِيماً كَثِيراً",
            "صيغة مختصرة خفيفة على اللسان عظيمة الأجر."
        ),
        SalawatFormula(
            "salawat_4",
            "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِهِ وَصَحْبِهِ أَجْمَعِينَ",
            "تجمع بين الصلاة والسلام والبركة على النبي ﷺ وآله وصحبه."
        ),
        SalawatFormula(
            "salawat_5",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ عَبْدِكَ وَنَبِيِّكَ وَرَسُولِكَ النَّبِيِّ الْأُمِّيِّ",
            "صيغة مأثورة تزيد القلب محبةً وتعظيماً لرسول الله ﷺ."
        ),
        SalawatFormula(
            "salawat_6",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ كُلَّمَا ذَكَرَهُ الذَّاكِرُونَ وَغَفَلَ عَنْ ذِكْرِهِ الْغَافِلُونَ",
            "صيغة عظيمة في المداومة على ذكر النبي ﷺ."
        ),
        SalawatFormula(
            "salawat_7",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ النَّبِيِّ الْأُمِّيِّ وَعَلَى آلِ مُحَمَّدٍ وَأَعْطِهِ الْوَسِيلَةَ وَالْفَضِيلَةَ وَابْعَثْهُ مَقَاماً مَحْمُوداً الَّذِي وَعَدْتَهُ",
            "تجمع بين الصلاة على النبي ﷺ والدعاء له بالمقام المحمود."
        ),
        SalawatFormula(
            "salawat_8",
            "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ عَدَدَ خَلْقِكَ وَرِضَا نَفْسِكَ وَزِنَةَ عَرْشِكَ وَمِدَادَ كَلِمَاتِكَ",
            "صيغة مباركة بمضاعفة الأجر والثواب."
        ),
        SalawatFormula(
            "salawat_9",
            "عَلَيْهِ الصَّلَاةُ وَالسَّلَامُ",
            "صيغة سريعة سهلة للتكرار الصوتي المستمر."
        ),
        SalawatFormula(
            "salawat_10",
            "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى أَزْوَاجِهِ وَذُرِّيَّتِهِ كَمَا صَلَّيْتَ عَلَى آلِ إِبْرَاهِيمَ",
            "صيغة واردة في الصحيحين."
        )
    )

    val intervalMinutesOptions: List<Int> = listOf(1, 5, 10, 15, 30, 60, 120)

    fun byId(
        id: String,
        overrides: Map<String, SalawatFormulaOverride> = emptyMap()
    ): SalawatFormula {
        return allEffectiveFormulas(overrides).firstOrNull { it.id == id } ?: formulas.first()
    }

    fun allEffectiveFormulas(overrides: Map<String, SalawatFormulaOverride>): List<SalawatFormula> {
        val base = formulas.map { item ->
            val ov = overrides[item.id]
            if (ov != null && ov.customTextAr.isNotBlank()) {
                item.copy(textAr = ov.customTextAr, virtueAr = ov.customVirtueAr)
            } else {
                item
            }
        }
        val custom = overrides.values
            .filter { it.isCustomAdded && it.customTextAr.isNotBlank() }
            .map { ov -> SalawatFormula(ov.id, ov.customTextAr, ov.customVirtueAr) }
        return custom + base
    }

    fun encodeOverrides(map: Map<String, SalawatFormulaOverride>): String {
        val arr = JSONArray()
        map.values.forEach { ov ->
            arr.put(JSONObject().apply {
                put("id", ov.id)
                put("text", ov.customTextAr)
                put("virtue", ov.customVirtueAr)
                put("custom", ov.isCustomAdded)
            })
        }
        return arr.toString()
    }

    fun decodeOverrides(raw: String): Map<String, SalawatFormulaOverride> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            val result = linkedMapOf<String, SalawatFormulaOverride>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                result[id] = SalawatFormulaOverride(
                    id = id,
                    customTextAr = obj.optString("text", ""),
                    customVirtueAr = obj.optString("virtue", "صيغة مخصصة للصلاة على النبي ﷺ"),
                    isCustomAdded = obj.optBoolean("custom", false)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun isWithinSchedule(
        mode: SalawatStartMode,
        startHour: Int,
        startMinute: Int,
        endHour: Int,
        endMinute: Int,
        nowCal: Calendar = Calendar.getInstance()
    ): Boolean {
        val nowMin = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
        val startMin = startHour * 60 + startMinute
        val endMin = endHour * 60 + endMinute
        return when (mode) {
            SalawatStartMode.ALWAYS -> true
            SalawatStartMode.FROM_START_TIME -> nowMin >= startMin
            SalawatStartMode.DAYTIME_WINDOW -> {
                if (startMin <= endMin) nowMin in startMin..endMin
                else nowMin >= startMin || nowMin <= endMin
            }
        }
    }
}

object ReligiousTickerCatalog {
    val items: List<ReligiousTickerItem> = listOf(
        ReligiousTickerItem("t1", TickerContentType.ADHKAR, "ذكر", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ", "كلمتان خفيفتان على اللسان ثقيلتان في الميزان"),
        ReligiousTickerItem("t2", TickerContentType.ADHKAR, "تسبيح", "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ", "رواه البخاري ومسلم"),
        ReligiousTickerItem("t3", TickerContentType.ADHKAR, "استغفار", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ", "غفر الله ذنوبه"),
        ReligiousTickerItem("t4", TickerContentType.ADHKAR, "حوقلة", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "كنز من كنوز الجنة"),
        ReligiousTickerItem("t5", TickerContentType.HADITH, "حديث شريف", "قَالَ ﷺ: «أَحَبُّ الْأَعْمَالِ إِلَى اللَّهِ أَدْوَمُهَا وَإِنْ قَلَّ»", "متفق عليه"),
        ReligiousTickerItem("t6", TickerContentType.HADITH, "حديث شريف", "قَالَ ﷺ: «اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ»", "رواه الترمذي"),
        ReligiousTickerItem("t7", TickerContentType.HADITH, "حديث شريف", "قَالَ ﷺ: «الدُّعَاءُ هُوَ الْعِبَادَةُ»", "رواه الترمذي وأبو داود"),
        ReligiousTickerItem("t8", TickerContentType.HADITH, "حديث شريف", "قَالَ ﷺ: «مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ»", "رواه مسلم"),
        ReligiousTickerItem("t9", TickerContentType.HADITH, "حديث شريف", "قَالَ ﷺ: «لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ»", "متفق عليه"),
        ReligiousTickerItem("t10", TickerContentType.DUA, "دعاء مأثور", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "سورة البقرة: ٢٠١"),
        ReligiousTickerItem("t11", TickerContentType.DUA, "دعاء الكرب", "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "دعاء ذي النون"),
        ReligiousTickerItem("t12", TickerContentType.DUA, "دعاء الثبات", "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ", "رواه الترمذي"),
        ReligiousTickerItem("t13", TickerContentType.DUA, "دعاء العلم والرزق", "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا", "رواه ابن ماجه")
    )

    val intervalSecondsOptions: List<Int> = listOf(5, 10, 15, 20, 30, 60, 120)

    fun filtered(
        type: TickerContentType,
        salawatOverrides: Map<String, SalawatFormulaOverride> = emptyMap()
    ): List<ReligiousTickerItem> {
        val salawatItems = SalawatCatalog.allEffectiveFormulas(salawatOverrides).map { f ->
            ReligiousTickerItem(
                id = "ticker_${f.id}",
                type = TickerContentType.SALAWAT,
                labelAr = "صلاة على النبي ﷺ",
                textAr = f.textAr,
                sourceAr = f.virtueAr
            )
        }
        return when (type) {
            TickerContentType.ALL -> salawatItems + items
            TickerContentType.SALAWAT -> salawatItems
            else -> items.filter { it.type == type }
        }
    }
}
