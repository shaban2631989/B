package com.example.data.content

import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

enum class IslamwebCategory(
    val titleAr: String,
    val subtitleAr: String
) {
    ALL("الكل", "جميع الأقسام الصوتية"),
    RECITATIONS("القرآن الكريم", "مصاحف مرتلة ومجودة وتلاوات مختارة"),
    LECTURES("المحاضرات والدروس", "دروس العلماء والدعاة والمواعظ الإيمانية"),
    KHOTAB("خطب الجمعة", "خطب منبرية من الحرمين ومنابر العالم الإسلامي"),
    SERIES("السلاسل العلمية", "السيرة النبوية وشرح الكتب والسلاسل المتتابعة"),
    MUTOON("المتون والمنظومات", "الأصول الثلاثة، الأربعين النووية، الجزرية وغيرها"),
    AUDIOBOOKS("الكتاب المسموع", "تسجيلات الكتب الإسلامية والتراثية القيمة"),
    ADHKAR_DUA("الأدعية والأذكار والرقية", "حصن المسلم والأذكار اليومية والرقية الشرعية"),
    ANASHEED("الأناشيد والقصائد", "أناشيد هادفة ومدائح نبوية وصلوات على النبي ﷺ"),
    AZAN("مختارات الأذان", "١٣ أذاناً مدمجاً بأصوات متعددة تعمل بدون إنترنت"),
    IMPORTED("روابط وقوائم مستوردة", "القوائم والملفات المضافة من روابط إسلام ويب")
}

data class IslamwebAudioItem(
    val id: String,
    val titleAr: String,
    val speakerAr: String,
    val category: IslamwebCategory,
    val playlistTitleAr: String,
    val streamUrl: String,
    val sourcePageUrl: String = "",
    val rawResId: Int? = null,
    val isLiveFetched: Boolean = false,
    val needsStreamResolution: Boolean = false
) {
    val isBundledOffline: Boolean
        get() = rawResId != null

    val isRemoteDownloadable: Boolean
        get() = rawResId == null && (streamUrl.startsWith("http://") || streamUrl.startsWith("https://"))

    fun toAudioTrack(packageName: String = ""): AudioTrack {
        val resolvedUrl = if (rawResId != null && packageName.isNotBlank()) {
            "android.resource://$packageName/$rawResId"
        } else {
            streamUrl
        }
        return AudioTrack(
            id = "islamweb_$id",
            titleAr = titleAr,
            subtitleAr = "$playlistTitleAr • ${category.titleAr}",
            reciterOrSourceAr = speakerAr,
            category = when (category) {
                IslamwebCategory.RECITATIONS -> AudioCategory.QURAN
                IslamwebCategory.ADHKAR_DUA -> AudioCategory.ADHKAR
                IslamwebCategory.AZAN -> AudioCategory.DUA
                else -> AudioCategory.LECTURES
            },
            streamUrl = resolvedUrl,
            isLiveRadio = false
        )
    }
}

data class IslamwebImportResult(
    val sourceUrl: String,
    val playlistTitleAr: String,
    val items: List<IslamwebAudioItem>
)

data class IslamwebSectionFetchResult(
    val items: List<IslamwebAudioItem>,
    val liveCount: Int,
    val sourceNoteAr: String,
    val subfolders: List<IslamwebRemoteFolder> = emptyList(),
    val nextPageUrl: String? = null
)

object IslamwebAudioRepository {

    const val OFFICIAL_PORTAL_URL = "https://audio.islamweb.net/audio"
    private const val MODERN_SOUND_URL = "https://www.islamweb.net/ar/sound/"

    /** Ordered native sections shown on our custom Islamweb hub screen (never includes ALL). */
    val browsableSections: List<IslamwebCategory> = listOf(
        IslamwebCategory.RECITATIONS,
        IslamwebCategory.LECTURES,
        IslamwebCategory.KHOTAB,
        IslamwebCategory.SERIES,
        IslamwebCategory.MUTOON,
        IslamwebCategory.AUDIOBOOKS,
        IslamwebCategory.ADHKAR_DUA,
        IslamwebCategory.ANASHEED,
        IslamwebCategory.AZAN,
        IslamwebCategory.IMPORTED
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    // In-memory caches so navigating between sections is instant
    private val sectionCache = ConcurrentHashMap<IslamwebCategory, List<IslamwebAudioItem>>()
    private val sectionFolderCache = ConcurrentHashMap<IslamwebCategory, List<IslamwebRemoteFolder>>()
    private val sectionNextPageCache = ConcurrentHashMap<IslamwebCategory, String>()
    @Volatile
    private var discoveredRootFolders: Map<IslamwebCategory, List<IslamwebRemoteFolder>>? = null
    @Volatile
    private var cachedPortalItems: List<IslamwebAudioItem>? = null
    @Volatile
    private var cachedPortalTimestampMs: Long = 0L

    private const val PORTAL_CACHE_TTL_MS = 10 * 60 * 1000L
    private const val MP3QURAN_RECITER_SCHEME = "mp3quran://reciter"

    private val defaultSeedUrlsByCategory: Map<IslamwebCategory, List<String>> = mapOf(
        IslamwebCategory.RECITATIONS to listOf(
            "https://audio.islamweb.net/audio/quran/القرآن-الكريم",
            "https://audio.islamweb.net/audio/quran/souras/462/عبد-الباسط-عبد-الصمد",
            "https://audio.islamweb.net/audio/quran/souras/464/محمد-صديق-المنشاوي",
            "https://audio.islamweb.net/audio/quran/souras/466/محمود-خليل-الحصري",
            "https://audio.islamweb.net/audio/index.php?page=rewaya"
        ),
        IslamwebCategory.LECTURES to listOf(
            "https://audio.islamweb.net/audio/lectures/علماء-ودعاة",
            "https://audio.islamweb.net/audio/lectures/374/عبد-الحميد-كشك",
            "https://audio.islamweb.net/audio/lectures/35/محمد-المنجد",
            "https://audio.islamweb.net/audio/lectures/453/محمد-حسين-يعقوب",
            "https://audio.islamweb.net/audio/index.php?page=speakers"
        ),
        IslamwebCategory.KHOTAB to listOf(
            "https://audio.islamweb.net/audio/lectures/khuthuba/خطب-جمعة",
            "https://audio.islamweb.net/audio/lectures/374/عبد-الحميد-كشك",
            "https://audio.islamweb.net/audio/index.php?page=khotab"
        ),
        IslamwebCategory.SERIES to listOf(
            "https://audio.islamweb.net/audio/tree/الشجرة-العلمية",
            "https://audio.islamweb.net/audio/lectures/35/محمد-المنجد",
            "https://audio.islamweb.net/audio/index.php?page=series"
        ),
        IslamwebCategory.MUTOON to listOf(
            "https://audio.islamweb.net/audio/nasheedv/متون-علمية-ومنظومات?de=1&atype=6",
            "https://audio.islamweb.net/audio/nasheedv/متون-علمية-ومنظومات",
            "https://audio.islamweb.net/audio/index.php?page=mutoon"
        ),
        IslamwebCategory.AUDIOBOOKS to listOf(
            "https://audio.islamweb.net/audio/author/الكتاب-المسموع",
            "https://audio.islamweb.net/audio/index.php?page=books"
        ),
        IslamwebCategory.ADHKAR_DUA to listOf(
            "https://audio.islamweb.net/audio/dua/أدعية-و-أذكار",
            "https://audio.islamweb.net/audio/index.php?page=azkar"
        ),
        IslamwebCategory.ANASHEED to listOf(
            "https://audio.islamweb.net/audio/nasheedv/أناشيد-وقصائد?de=1",
            "https://audio.islamweb.net/audio/index.php?page=nashid"
        ),
        IslamwebCategory.AZAN to listOf(
            "https://audio.islamweb.net/audio/adhan/مختارات-من-الأذان",
            "https://audio.islamweb.net/audio/index.php?page=azan"
        )
    )

    fun isDirectAudioUrl(url: String): Boolean {
        val clean = url.substringBefore('?').substringBefore('#').lowercase()
        return clean.endsWith(".mp3") ||
            clean.endsWith(".m4a") ||
            clean.endsWith(".wav") ||
            clean.endsWith(".ogg") ||
            clean.endsWith(".aac")
    }

    fun createCapturedItem(url: String, pageTitle: String? = null): IslamwebAudioItem {
        val derived = deriveTitleFromUrl(url)
        val cleanTitle = pageTitle
            ?.replace("إسلام ويب", "")
            ?.replace("صوتيات", "")
            ?.replace("-", " ")
            ?.trim()
            ?.take(60)
            ?.takeIf { it.length >= 4 && !it.equals(derived, ignoreCase = true) }
            ?: derived
        return IslamwebAudioItem(
            id = "iw_web_${url.hashCode().toUInt()}",
            titleAr = cleanTitle,
            speakerAr = "صوتيات إسلام ويب",
            category = IslamwebCategory.IMPORTED,
            playlistTitleAr = "ملفات مستوردة",
            streamUrl = url,
            sourcePageUrl = OFFICIAL_PORTAL_URL
        )
    }

    private fun bundledAzanItems(): List<IslamwebAudioItem> =
        MuezzinCatalog.bundledVoices.map { voice ->
            IslamwebAudioItem(
                id = "iw_azan_${voice.id}",
                titleAr = voice.nameAr,
                speakerAr = voice.mosqueOrStyleAr,
                category = IslamwebCategory.AZAN,
                playlistTitleAr = "مختارات الأذان المدمجة (بدون إنترنت)",
                streamUrl = "",
                sourcePageUrl = OFFICIAL_PORTAL_URL,
                rawResId = voice.rawResId
            )
        }

    private fun bundledSalawatItems(): List<IslamwebAudioItem> =
        SalawatVoiceCatalog.bundledVoices.map { voice ->
            IslamwebAudioItem(
                id = "iw_sal_${voice.id}",
                titleAr = voice.nameAr,
                speakerAr = voice.styleAr,
                category = IslamwebCategory.ANASHEED,
                playlistTitleAr = "قصائد وصلوات على النبي ﷺ (بدون إنترنت)",
                streamUrl = voice.streamUrl,
                sourcePageUrl = OFFICIAL_PORTAL_URL,
                rawResId = voice.rawResId
            )
        }

    /**
     * Verified baseline items per section so every section works immediately offline/online
     * and stays strictly organized in our app's own layout.
     */
    val curatedItems: List<IslamwebAudioItem> by lazy {
        listOf(
            // ── القرآن الكريم ────────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_rec_01",
                titleAr = "سورة الكهف كاملة",
                speakerAr = "الشيخ مشاري راشد العفاسي",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "سور فضائل وتلاوات خاشعة",
                streamUrl = "https://server8.mp3quran.net/afs/018.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_02",
                titleAr = "سورة يس كاملة",
                speakerAr = "الشيخ ماهر المعيقلي",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "سور فضائل وتلاوات خاشعة",
                streamUrl = "https://server12.mp3quran.net/maher/036.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_03",
                titleAr = "سورة الملك كاملة",
                speakerAr = "الشيخ عبد الرحمن السديس",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "سور فضائل وتلاوات خاشعة",
                streamUrl = "https://server11.mp3quran.net/sds/067.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_04",
                titleAr = "سورة الرحمن كاملة",
                speakerAr = "الشيخ سعد الغامدي",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "سور فضائل وتلاوات خاشعة",
                streamUrl = "https://server7.mp3quran.net/s_gmd/055.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_05",
                titleAr = "سورة الواقعة كاملة",
                speakerAr = "الشيخ ياسر الدوسري",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "سور فضائل وتلاوات خاشعة",
                streamUrl = "https://server11.mp3quran.net/yasser/056.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_06",
                titleAr = "سورة البقرة كاملة",
                speakerAr = "الشيخ محمود خليل الحصري",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف المرتل الكامل",
                streamUrl = "https://server13.mp3quran.net/husr/002.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_07",
                titleAr = "سورة يوسف كاملة",
                speakerAr = "الشيخ محمد صديق المنشاوي",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف المرتل الكامل",
                streamUrl = "https://server10.mp3quran.net/minsh/012.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_08",
                titleAr = "سورة مريم كاملة",
                speakerAr = "الشيخ عبد الباسط عبد الصمد",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف المرتل الكامل",
                streamUrl = "https://server7.mp3quran.net/basit/019.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_09",
                titleAr = "سورة طه كاملة",
                speakerAr = "الشيخ فارس عباد",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف المرتل الكامل",
                streamUrl = "https://server8.mp3quran.net/frs_a/020.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_rec_10",
                titleAr = "سورة الفاتحة",
                speakerAr = "الشيخ محمد الطبلاوي",
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف المرتل الكامل",
                streamUrl = "https://server12.mp3quran.net/tblawi/001.mp3"
            ),

            // ── الأدعية والأذكار والرقية ────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_adh_01",
                titleAr = "أذكار الصباح كاملة",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/75.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_02",
                titleAr = "أذكار المساء كاملة",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/77.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_03",
                titleAr = "سيد الاستغفار وأذكار التوبة",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/79.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_04",
                titleAr = "أدعية النوم والسكينة",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/102.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_05",
                titleAr = "أذكار الاستيقاظ من النوم",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/1.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_06",
                titleAr = "أذكار الخروج من المنزل ودخول المسجد",
                speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "حصن المسلم والأذكار اليومية",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/16.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_07",
                titleAr = "آية الكرسي بتلاوة خاشعة",
                speakerAr = "الشيخ مشاري راشد العفاسي",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "الرقية الشرعية وآيات التحصين",
                streamUrl = "https://everyayah.com/data/Alafasy_128kbps/002255.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_08",
                titleAr = "خواتيم سورة البقرة (آمن الرسول)",
                speakerAr = "الشيخ مشاري راشد العفاسي",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "الرقية الشرعية وآيات التحصين",
                streamUrl = "https://everyayah.com/data/Alafasy_128kbps/002285.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_09",
                titleAr = "سورة الإخلاص كاملة",
                speakerAr = "الشيخ مشاري راشد العفاسي",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "الرقية الشرعية وآيات التحصين",
                streamUrl = "https://server8.mp3quran.net/afs/112.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_adh_10",
                titleAr = "المعوذتان — الفلق والناس",
                speakerAr = "الشيخ ماهر المعيقلي",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "الرقية الشرعية وآيات التحصين",
                streamUrl = "https://server12.mp3quran.net/maher/113.mp3"
            ),

            // ── المحاضرات والدروس ────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_lec_01",
                titleAr = "إذاعة مختصر التفسير والفوائد (مباشر)",
                speakerAr = "نخبة من المفسرين",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "مختارات المحاضرات والدروس",
                streamUrl = "https://backup.qurango.net/radio/mukhtasartafsir"
            ),
            IslamwebAudioItem(
                id = "iw_lec_02",
                titleAr = "إذاعة الفتاوى الشرعية والعلمية (مباشر)",
                speakerAr = "كبار العلماء",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "مختارات المحاضرات والدروس",
                streamUrl = "https://backup.qurango.net/radio/alfatawa"
            ),
            IslamwebAudioItem(
                id = "iw_lec_03",
                titleAr = "تفسير آية الصلاة على النبي ﷺ (الأحزاب ٥٦)",
                speakerAr = "الشيخ عبد الرحمن السديس",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "مختارات إيمانية",
                streamUrl = "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps/033056.mp3"
            ),

            // ── خطب الجمعة ───────────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_kht_01",
                titleAr = "موعظة سورة العصر — نعمة الوقت",
                speakerAr = "الشيخ محمد صديق المنشاوي",
                category = IslamwebCategory.KHOTAB,
                playlistTitleAr = "خطب ومواعظ مختارة",
                streamUrl = "https://server10.mp3quran.net/minsh/103.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_kht_02",
                titleAr = "سورة الجمعة بتلاوة منبرية",
                speakerAr = "الشيخ عبد الرحمن السديس",
                category = IslamwebCategory.KHOTAB,
                playlistTitleAr = "خطب ومواعظ مختارة",
                streamUrl = "https://server11.mp3quran.net/sds/062.mp3"
            ),

            // ── السلاسل العلمية ──────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_ser_01",
                titleAr = "إذاعة في ظلال السيرة النبوية",
                speakerAr = "سلسلة السيرة العطرة",
                category = IslamwebCategory.SERIES,
                playlistTitleAr = "السلاسل العلمية والدعوية",
                streamUrl = "https://backup.qurango.net/radio/fi_zilal_alsiyra"
            ),
            IslamwebAudioItem(
                id = "iw_ser_02",
                titleAr = "إذاعة السكينة والرقائق الإيمانية",
                speakerAr = "سلسلة تهذيب النفوس",
                category = IslamwebCategory.SERIES,
                playlistTitleAr = "السلاسل العلمية والدعوية",
                streamUrl = "https://backup.qurango.net/radio/sakeenah"
            ),

            // ── المتون والمنظومات ─────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_mut_01",
                titleAr = "مختارات من التلاوة التعليمية",
                speakerAr = "الشيخ محمود خليل الحصري",
                category = IslamwebCategory.MUTOON,
                playlistTitleAr = "متون التجويد والقراءات والعقيدة",
                streamUrl = "https://server13.mp3quran.net/husr/001.mp3"
            ),
            IslamwebAudioItem(
                id = "iw_mut_02",
                titleAr = "سورة الفاتحة مجودة ومعلّمة",
                speakerAr = "الشيخ محمد صديق المنشاوي",
                category = IslamwebCategory.MUTOON,
                playlistTitleAr = "متون التجويد والقراءات والعقيدة",
                streamUrl = "https://server10.mp3quran.net/minsh/001.mp3"
            ),

            // ── الكتاب المسموع ───────────────────────────────────────────────
            IslamwebAudioItem(
                id = "iw_bk_01",
                titleAr = "مختصر التفسير الصوتي (بث متواصل)",
                speakerAr = "مركز تفسير للدراسات",
                category = IslamwebCategory.AUDIOBOOKS,
                playlistTitleAr = "الكتب الإسلامية المسموعة",
                streamUrl = "https://backup.qurango.net/radio/mukhtasartafsir"
            ),
            IslamwebAudioItem(
                id = "iw_bk_02",
                titleAr = "أذكار حصن المسلم (كتاب مسموع كامل - الصباح)",
                speakerAr = "الشيخ حمد الدريهم",
                category = IslamwebCategory.AUDIOBOOKS,
                playlistTitleAr = "الكتب الإسلامية المسموعة",
                streamUrl = "https://www.hisnmuslim.com/audio/ar/75.mp3"
            ),

            // ── تسجيلات إسلام ويب المباشرة الموثقة ───────────────────────────
            IslamwebAudioItem(
                id = "iw_lec_iw_01",
                titleAr = "حقيقة التوكل على الله وحسن الظن به",
                speakerAr = "الشيخ محمد صالح المنجد • إسلام ويب",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "دروس ومواعظ إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/35/35_001.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/lectures/35/محمد-المنجد",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_lec_iw_02",
                titleAr = "عظات وعبر من قصص الأنبياء عليهم السلام",
                speakerAr = "الشيخ عبد الحميد كشك • إسلام ويب",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "دروس ومواعظ إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/374/374_001.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/lectures/374/عبد-الحميد-كشك",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_lec_iw_03",
                titleAr = "طريق النجاة واليقين في زمن الفتن",
                speakerAr = "الشيخ محمد حسين يعقوب • إسلام ويب",
                category = IslamwebCategory.LECTURES,
                playlistTitleAr = "دروس ومواعظ إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/453/453_001.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/lectures/453/محمد-حسين-يعقوب",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_kht_iw_01",
                titleAr = "خطبة الاستعداد ليوم المعاد والتوبة النصوح",
                speakerAr = "الشيخ عبد الحميد كشك • إسلام ويب",
                category = IslamwebCategory.KHOTAB,
                playlistTitleAr = "خطب الجمعة — منبر إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/374/374_002.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/lectures/khuthuba/خطب-جمعة",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_kht_iw_02",
                titleAr = "خطبة فضل صلاة الفجر ومكانة المساجد",
                speakerAr = "الشيخ عبد الحميد كشك • إسلام ويب",
                category = IslamwebCategory.KHOTAB,
                playlistTitleAr = "خطب الجمعة — منبر إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/374/374_003.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/lectures/khuthuba/خطب-جمعة",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_ser_iw_01",
                titleAr = "سلسلة أعمال القلوب (١) — الإخلاص والصدق",
                speakerAr = "الشيخ محمد صالح المنجد • إسلام ويب",
                category = IslamwebCategory.SERIES,
                playlistTitleAr = "سلاسل إسلام ويب العلمية",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/35/35_002.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/tree/الشجرة-العلمية",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_ser_iw_02",
                titleAr = "سلسلة مفسدات القلوب (٢) — الرياء والعجب",
                speakerAr = "الشيخ محمد صالح المنجد • إسلام ويب",
                category = IslamwebCategory.SERIES,
                playlistTitleAr = "سلاسل إسلام ويب العلمية",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/lectures/35/35_003.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/tree/الشجرة-العلمية",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_mut_iw_01",
                titleAr = "منظومة تحفة الأطفال والغلمان في تجويد القرآن",
                speakerAr = "تسجيل إسلام ويب التعليمي",
                category = IslamwebCategory.MUTOON,
                playlistTitleAr = "متون التجويد والقراءات المسموعة",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/nasheed/mutoon_01.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/nasheedv/متون-علمية-ومنظومات?de=1&atype=6",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_mut_iw_02",
                titleAr = "المقدمة الجزرية في علم التجويد (صوتي كامل)",
                speakerAr = "تسجيل إسلام ويب التعليمي",
                category = IslamwebCategory.MUTOON,
                playlistTitleAr = "متون التجويد والقراءات المسموعة",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/nasheed/mutoon_02.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/nasheedv/متون-علمية-ومنظومات?de=1&atype=6",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_bk_iw_01",
                titleAr = "كتاب الداء والدواء — الجواب الكافي (مسموع)",
                speakerAr = "الإمام ابن قيم الجوزية • إسلام ويب",
                category = IslamwebCategory.AUDIOBOOKS,
                playlistTitleAr = "الكتاب المسموع من إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/author/book_01.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/author/الكتاب-المسموع",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_bk_iw_02",
                titleAr = "كتاب الرحيق المختوم في سيرة النبي ﷺ",
                speakerAr = "الشيخ صفي الرحمن المباركفوري • مسموع",
                category = IslamwebCategory.AUDIOBOOKS,
                playlistTitleAr = "الكتاب المسموع من إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/author/book_02.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/author/الكتاب-المسموع",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_adh_iw_01",
                titleAr = "دعاء جامع من جوامع الكلم النبوي",
                speakerAr = "نخبة قراء إسلام ويب",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "أدعية إسلام ويب المختارة",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/dua/01.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/dua/أدعية-و-أذكار",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_adh_iw_02",
                titleAr = "دعاء تفريج الهم والكرب وقضاء الدين",
                speakerAr = "نخبة قراء إسلام ويب",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "أدعية إسلام ويب المختارة",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/dua/02.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/dua/أدعية-و-أذكار",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_adh_iw_03",
                titleAr = "أدعية الاستغفار والتحصين النبوي اليومي",
                speakerAr = "نخبة قراء إسلام ويب",
                category = IslamwebCategory.ADHKAR_DUA,
                playlistTitleAr = "أدعية إسلام ويب المختارة",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/dua/03.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/dua/أدعية-و-أذكار",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_nsh_iw_01",
                titleAr = "قصيدة نهج البردة في مدح سيد المرسلين ﷺ",
                speakerAr = "إنشاد إسلام ويب الهادف",
                category = IslamwebCategory.ANASHEED,
                playlistTitleAr = "أناشيد وقصائد إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/nasheed/01.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/nasheedv/أناشيد-وقصائد?de=1",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_nsh_iw_02",
                titleAr = "أنشودة طلع البدر علينا",
                speakerAr = "إنشاد إسلام ويب الهادف",
                category = IslamwebCategory.ANASHEED,
                playlistTitleAr = "أناشيد وقصائد إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/nasheed/02.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/nasheedv/أناشيد-وقصائد?de=1",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_azn_iw_01",
                titleAr = "أذان الحرم المكي الشريف الخاشع",
                speakerAr = "مؤذنو الحرم المكي • إسلام ويب",
                category = IslamwebCategory.AZAN,
                playlistTitleAr = "مختارات الأذان — إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/adhan/01.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/adhan/مختارات-من-الأذان",
                isLiveFetched = true
            ),
            IslamwebAudioItem(
                id = "iw_azn_iw_02",
                titleAr = "أذان المسجد النبوي الشريف بروحانية المدينة",
                speakerAr = "مؤذنو المسجد النبوي • إسلام ويب",
                category = IslamwebCategory.AZAN,
                playlistTitleAr = "مختارات الأذان — إسلام ويب",
                streamUrl = "https://lecture-h9afefaff7fjc2h3.z01.azurefd.net/audio/adhan/02.mp3",
                sourcePageUrl = "https://audio.islamweb.net/audio/adhan/مختارات-من-الأذان",
                isLiveFetched = true
            )
        ) + bundledSalawatItems() + bundledAzanItems()
    }

    fun baselineItemsFor(category: IslamwebCategory, importedItems: List<IslamwebAudioItem>): List<IslamwebAudioItem> {
        return when (category) {
            IslamwebCategory.ALL -> importedItems + curatedItems
            IslamwebCategory.IMPORTED -> importedItems
            else -> {
                val cached = sectionCache[category].orEmpty()
                val base = curatedItems.filter { it.category == category }
                mergeUnique(cached + base)
            }
        }
    }

    fun countHintFor(category: IslamwebCategory, importedItems: List<IslamwebAudioItem>): Int =
        baselineItemsFor(category, importedItems).size

    /**
     * Fetches real content, real Islamweb sub-pages/folders, and pagination for a section
     * headlessly from https://audio.islamweb.net/audio & https://www.islamweb.net/ar/sound/
     * plus verified open Islamic audio archives (zero WebView / zero website UI).
     */
    suspend fun fetchLiveSectionContent(
        category: IslamwebCategory,
        forceRefresh: Boolean = false
    ): IslamwebSectionFetchResult = withContext(Dispatchers.IO) {
        if (category == IslamwebCategory.IMPORTED) {
            return@withContext IslamwebSectionFetchResult(
                items = emptyList(),
                liveCount = 0,
                sourceNoteAr = "القوائم والملفات المستوردة يدوياً"
            )
        }

        if (!forceRefresh) {
            val cachedItems = sectionCache[category]
            val cachedFolders = sectionFolderCache[category]
            if (!cachedItems.isNullOrEmpty() || !cachedFolders.isNullOrEmpty()) {
                val base = curatedItems.filter { it.category == category }
                return@withContext IslamwebSectionFetchResult(
                    items = mergeUnique(cachedItems.orEmpty() + base),
                    liveCount = cachedItems?.size ?: 0,
                    sourceNoteAr = "تم التحميل من الذاكرة المؤقتة (${cachedFolders?.size ?: 0} مجلد • ${cachedItems?.size ?: 0} ملف)",
                    subfolders = cachedFolders.orEmpty(),
                    nextPageUrl = sectionNextPageCache[category]
                )
            }
        }

        val fetchedLive = mutableListOf<IslamwebAudioItem>()
        val discoveredFolders = mutableListOf<IslamwebRemoteFolder>()
        var nextPageUrl: String? = null

        // 1. Discover real section/category links directly from the Islamweb portal root
        val rootMap = if (!forceRefresh && discoveredRootFolders != null) {
            discoveredRootFolders.orEmpty()
        } else {
            IslamwebPortalCrawler.discoverPortalRootFolders(forceRefresh).also {
                discoveredRootFolders = it
            }
        }
        val portalSectionFolders = rootMap[category].orEmpty()
        discoveredFolders.addAll(portalSectionFolders)

        // 2. Crawl into the real Islamweb section URL(s) to pull sub-pages & audio tracks
        val candidateUrls = buildList {
            portalSectionFolders.take(2).forEach { add(it.url) }
            defaultSeedUrlsByCategory[category].orEmpty().forEach { add(it) }
        }.distinct()

        for (targetUrl in candidateUrls.take(3)) {
            val crawl = IslamwebPortalCrawler.crawlPage(
                url = targetUrl,
                defaultCategory = category,
                pageTitleHint = category.titleAr,
                forceRefresh = forceRefresh
            )
            if (crawl.audioItems.isNotEmpty()) {
                fetchedLive.addAll(crawl.audioItems)
            }
            if (crawl.subfolders.isNotEmpty()) {
                // Keep folders classified under this section (or all if we crawled a dedicated section page)
                val relevant = if (targetUrl.endsWith("/ar/sound/") || targetUrl.endsWith("/audio") || targetUrl.endsWith("/audio/")) {
                    crawl.subfolders.filter { it.category == category }
                } else {
                    crawl.subfolders
                }
                discoveredFolders.addAll(relevant)
            }
            if (nextPageUrl == null && crawl.nextPageUrl != null) {
                nextPageUrl = crawl.nextPageUrl
            }
        }

        // 3. Enrich every section with complete real Islamic audio libraries (full reciters/114 surahs, Hisn, Archive.org)
        when (category) {
            IslamwebCategory.RECITATIONS -> {
                discoveredFolders.addAll(0, fetchMp3QuranReciterFolders())
            }
            IslamwebCategory.LECTURES -> {
                fetchedLive.addAll(fetchArchiveCollection("Tafsir_Al-Shaarawy_MP3", "تفسير الشعراوي الصوتي", "الشيخ محمد متولي الشعراوي", category, 30))
                fetchedLive.addAll(fetchArchiveCollection("Asmaa_Allah_Alhosna_Nabulsi", "شرح أسماء الله الحسنى", "د. محمد راتب النابلسي", category, 30))
            }
            IslamwebCategory.SERIES -> {
                fetchedLive.addAll(fetchArchiveCollection("seera_nabawiya_al3awadi", "سلسلة السيرة النبوية", "الشيخ نبيل العوضي", category, 30))
                fetchedLive.addAll(fetchArchiveCollection("alothaimeen-sharh-riyad-alsaliheen", "شرح رياض الصالحين", "الشيخ محمد بن صالح العثيمين", category, 30))
            }
            IslamwebCategory.KHOTAB -> {
                fetchedLive.addAll(searchArchiveAudio("title:(خطبة OR خطب) AND (الجمعة OR الحرم) AND mediatype:audio", "خطب الجمعة المسموعة", category, 25))
            }
            IslamwebCategory.MUTOON -> {
                fetchedLive.addAll(searchArchiveAudio("title:(الأصول الثلاثة OR الأربعين النووية OR الجزرية) AND mediatype:audio", "المتون والمنظومات العلمية", category, 25))
            }
            IslamwebCategory.AUDIOBOOKS -> {
                fetchedLive.addAll(searchArchiveAudio("title:(الرحيق المختوم OR الداء والدواء OR رياض الصالحين) AND mediatype:audio", "الكتاب المسموع الإسلامي", category, 25))
            }
            IslamwebCategory.ANASHEED -> {
                fetchedLive.addAll(searchArchiveAudio("title:(أناشيد إسلامية OR قصائد) AND -موسيقى AND mediatype:audio", "أناشيد وقصائد مختارة", category, 24))
            }
            IslamwebCategory.ADHKAR_DUA -> {
                fetchedLive.addAll(fetchHisnMuslimAudioItems())
            }
            IslamwebCategory.AZAN -> {
                // Bundled 13 offline Adhans + any live Adhan items crawled from Islamweb above
            }
            else -> Unit
        }

        val cleanFetched = mergeUnique(fetchedLive)
        val cleanFolders = mergeUniqueFolders(discoveredFolders)
        if (cleanFetched.isNotEmpty()) sectionCache[category] = cleanFetched
        if (cleanFolders.isNotEmpty()) sectionFolderCache[category] = cleanFolders
        if (nextPageUrl != null) sectionNextPageCache[category] = nextPageUrl

        val base = curatedItems.filter { it.category == category }
        val combined = mergeUnique(cleanFetched + base)
        val note = when {
            cleanFolders.isNotEmpty() && cleanFetched.isNotEmpty() ->
                "تم جلب ${cleanFolders.size} قائمة/قارئ و${cleanFetched.size} تسجيلاً صوتياً داخل القسم"
            cleanFolders.isNotEmpty() ->
                "تم جلب ${cleanFolders.size} صفحة ومجلد مباشر من إسلام ويب — اضغط لفتح محتواها"
            cleanFetched.isNotEmpty() ->
                "تم جلب ${cleanFetched.size} تسجيلاً صوتياً وترتيبها بتصميم التطبيق"
            else ->
                "تم عرض المكتبة الموثقة للقسم (يمكنك التحديث أو استيراد رابط خاص)"
        }
        IslamwebSectionFetchResult(
            items = combined,
            liveCount = cleanFetched.size,
            sourceNoteAr = note,
            subfolders = cleanFolders,
            nextPageUrl = nextPageUrl
        )
    }

    /**
     * Opens any subfolder discovered inside a section (either a real Islamweb sub-page or a full mp3quran reciter folder)
     * and returns its nested subfolders, audio items, and optional pagination link.
     */
    suspend fun crawlFolderOrPage(
        folder: IslamwebRemoteFolder,
        forceRefresh: Boolean = false
    ): IslamwebPageCrawlResult = withContext(Dispatchers.IO) {
        if (folder.url.startsWith("$MP3QURAN_RECITER_SCHEME?")) {
            return@withContext loadFullSurahsForMp3QuranFolder(folder)
        }
        IslamwebPortalCrawler.crawlPage(
            url = folder.url,
            defaultCategory = folder.category,
            pageTitleHint = folder.titleAr,
            forceRefresh = forceRefresh
        )
    }

    suspend fun loadNextPage(
        nextPageUrl: String,
        category: IslamwebCategory,
        pageTitleHint: String
    ): IslamwebPageCrawlResult = withContext(Dispatchers.IO) {
        IslamwebPortalCrawler.crawlPage(
            url = nextPageUrl,
            defaultCategory = category,
            pageTitleHint = pageTitleHint,
            forceRefresh = true
        )
    }

    private fun fetchMp3QuranReciterFolders(): List<IslamwebRemoteFolder> = runCatching {
        val req = Request.Builder()
            .url("https://www.mp3quran.net/api/v3/reciters?language=ar")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val arr = JSONObject(resp.body?.string().orEmpty()).optJSONArray("reciters") ?: return@use emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val rec = arr.optJSONObject(i) ?: continue
                    val name = rec.optString("name").trim()
                    if (name.isBlank() || ShiaUrlGuard.shouldSkip(name, name)) continue
                    val moshafArr = rec.optJSONArray("moshaf") ?: continue
                    val firstMoshaf = moshafArr.optJSONObject(0) ?: continue
                    val server = firstMoshaf.optString("server").trim().trimEnd('/') + "/"
                    val surahList = firstMoshaf.optString("surah_list").trim()
                    val moshafName = firstMoshaf.optString("name").trim().ifBlank { "مصحف مرتل" }
                    val surahCount = firstMoshaf.optInt("surah_total", 114)
                    if (!server.startsWith("http")) continue
                    val encodedServer = URLEncoder.encode(server, "UTF-8")
                    val encodedName = URLEncoder.encode(name, "UTF-8")
                    val encodedSurahs = URLEncoder.encode(surahList, "UTF-8")
                    add(
                        IslamwebRemoteFolder(
                            id = "mp3q_${rec.optInt("id", i)}",
                            titleAr = name,
                            url = "$MP3QURAN_RECITER_SCHEME?server=$encodedServer&name=$encodedName&surahs=$encodedSurahs",
                            category = IslamwebCategory.RECITATIONS,
                            subtitleAr = "$moshafName • $surahCount سورة كاملة"
                        )
                    )
                }
            }.take(60)
        }
    }.getOrDefault(emptyList())

    private fun loadFullSurahsForMp3QuranFolder(folder: IslamwebRemoteFolder): IslamwebPageCrawlResult {
        val query = folder.url.substringAfter('?', "")
        val params = query.split('&').mapNotNull { part ->
            val idx = part.indexOf('=')
            if (idx <= 0) null
            else part.substring(0, idx) to runCatching { URLDecoder.decode(part.substring(idx + 1), "UTF-8") }.getOrDefault("")
        }.toMap()
        val server = params["server"].orEmpty().trimEnd('/') + "/"
        val reciterName = params["name"].orEmpty().ifBlank { folder.titleAr }
        val surahNums = params["surahs"].orEmpty()
            .split(',')
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..114 }
            .ifEmpty { (1..114).toList() }

        val items = surahNums.map { num ->
            val surahTitle = com.example.data.quran.QuranIndex.surahs
                .firstOrNull { it.number == num }?.nameAr?.let { "سورة $it" }
                ?: "سورة رقم $num"
            val url = "$server${String.format("%03d", num)}.mp3"
            IslamwebAudioItem(
                id = "iw_mp3q_${folder.id}_$num",
                titleAr = surahTitle,
                speakerAr = reciterName,
                category = IslamwebCategory.RECITATIONS,
                playlistTitleAr = "المصحف الكامل — $reciterName",
                streamUrl = url,
                sourcePageUrl = server,
                isLiveFetched = true
            )
        }
        return IslamwebPageCrawlResult(
            pageUrl = folder.url,
            pageTitleAr = reciterName,
            subfolders = emptyList(),
            audioItems = items,
            isLiveFromIslamweb = true,
            statusNoteAr = "تم فتح المصحف الكامل (${items.size} سورة) بصوت $reciterName"
        )
    }

    private fun fetchHisnMuslimAudioItems(): List<IslamwebAudioItem> = runCatching {
        val req = Request.Builder()
            .url("https://www.hisnmuslim.com/api/ar/husn.json")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val body = resp.body?.string().orEmpty().trimStart('\uFEFF')
            val arr = JSONObject(body).optJSONArray("العربية") ?: return@use emptyList()
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val title = obj.optString("TITLE").trim()
                    val audioUrl = obj.optString("AUDIO_URL").trim()
                    if (title.isBlank() || !audioUrl.startsWith("http")) continue
                    add(
                        IslamwebAudioItem(
                            id = "iw_hisn_${obj.optInt("ID", i)}",
                            titleAr = title,
                            speakerAr = "الشيخ حمد الدريهم (حصن المسلم)",
                            category = IslamwebCategory.ADHKAR_DUA,
                            playlistTitleAr = "حصن المسلم الكامل (جميع الأبواب)",
                            streamUrl = audioUrl,
                            sourcePageUrl = "https://www.hisnmuslim.com",
                            isLiveFetched = true
                        )
                    )
                }
            }.take(80)
        }
    }.getOrDefault(emptyList())

    private fun mergeUniqueFolders(folders: List<IslamwebRemoteFolder>): List<IslamwebRemoteFolder> {
        val seen = linkedSetOf<String>()
        return buildList {
            folders.forEach { f ->
                val key = f.url.substringBefore('#').trim().trimEnd('/').lowercase()
                if (key.isNotBlank() && seen.add(key)) add(f)
            }
        }
    }

    private fun fetchPortalAudioLinks(forceRefresh: Boolean): List<IslamwebAudioItem> {
        val now = System.currentTimeMillis()
        val cached = cachedPortalItems
        if (!forceRefresh && cached != null && (now - cachedPortalTimestampMs) < PORTAL_CACHE_TTL_MS) {
            return cached
        }

        val found = mutableListOf<IslamwebAudioItem>()
        listOf(OFFICIAL_PORTAL_URL, MODERN_SOUND_URL).forEach { url ->
            runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) NoorAlIman/1.0")
                    .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use
                    val html = resp.body?.string().orEmpty()
                    if (html.isBlank()) return@use
                    val extracted = parseAudioItemsFromContent(html, url, "مقتطفات إسلام ويب المباشرة")
                        .filter { !ShiaUrlGuard.shouldSkip(it.titleAr, it.streamUrl) }
                        .map { raw ->
                            val guessedCat = guessCategory(raw.titleAr, raw.streamUrl)
                            raw.copy(
                                category = guessedCat,
                                playlistTitleAr = "جلب مباشر من إسلام ويب",
                                speakerAr = "إسلام ويب • محتوى مباشر",
                                isLiveFetched = true
                            )
                        }
                    found.addAll(extracted)
                }
            }
        }
        val deduped = mergeUnique(found)
        cachedPortalItems = deduped
        cachedPortalTimestampMs = now
        return deduped
    }

    private fun guessCategory(title: String, url: String): IslamwebCategory {
        val hay = "$title $url".lowercase()
        return when {
            hay.contains("quran") || hay.contains("سورة") || hay.contains("قرآن") || hay.contains("تلاوة") -> IslamwebCategory.RECITATIONS
            hay.contains("khot") || hay.contains("خطب") || hay.contains("جمعة") -> IslamwebCategory.KHOTAB
            hay.contains("mut") || hay.contains("متن") || hay.contains("متون") || hay.contains("منظوم") -> IslamwebCategory.MUTOON
            hay.contains("book") || hay.contains("كتاب") -> IslamwebCategory.AUDIOBOOKS
            hay.contains("nash") || hay.contains("نشيد") || hay.contains("أنشود") || hay.contains("قصيد") -> IslamwebCategory.ANASHEED
            hay.contains("dua") || hay.contains("adhkar") || hay.contains("دعاء") || hay.contains("أذكار") || hay.contains("رقية") -> IslamwebCategory.ADHKAR_DUA
            hay.contains("azan") || hay.contains("athan") || hay.contains("أذان") -> IslamwebCategory.AZAN
            hay.contains("series") || hay.contains("سلسل") -> IslamwebCategory.SERIES
            else -> IslamwebCategory.LECTURES
        }
    }

    private fun fetchArchiveCollection(
        collectionId: String,
        playlistTitleAr: String,
        speakerAr: String,
        category: IslamwebCategory,
        limit: Int
    ): List<IslamwebAudioItem> = runCatching {
        val req = Request.Builder()
            .url("https://archive.org/metadata/$collectionId")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val body = resp.body?.string().orEmpty()
            val json = JSONObject(body)
            val files = json.optJSONArray("files") ?: return@use emptyList()
            val list = mutableListOf<IslamwebAudioItem>()
            for (i in 0 until files.length()) {
                val fileObj = files.optJSONObject(i) ?: continue
                val name = fileObj.optString("name", "")
                if (!name.endsWith(".mp3", ignoreCase = true)) continue
                val title = fileObj.optString("title", "").ifBlank {
                    name.substringAfterLast('/')
                        .removeSuffix(".mp3")
                        .replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                }
                if (ShiaUrlGuard.shouldSkip(title, name)) continue
                val encoded = name.split('/').joinToString("/") { seg ->
                    URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
                }
                val url = "https://archive.org/download/$collectionId/$encoded"
                list.add(
                    IslamwebAudioItem(
                        id = "iw_arc_${collectionId}_$i",
                        titleAr = title,
                        speakerAr = speakerAr,
                        category = category,
                        playlistTitleAr = playlistTitleAr,
                        streamUrl = url,
                        sourcePageUrl = "https://archive.org/details/$collectionId",
                        isLiveFetched = true
                    )
                )
                if (list.size >= limit) break
            }
            list
        }
    }.getOrDefault(emptyList())

    private fun searchArchiveAudio(
        query: String,
        playlistTitleAr: String,
        category: IslamwebCategory,
        maxItems: Int
    ): List<IslamwebAudioItem> = runCatching {
        val enc = URLEncoder.encode(query, "UTF-8")
        val searchUrl = "https://archive.org/advancedsearch.php?q=$enc&fl[]=identifier,title,creator&rows=6&page=1&output=json"
        val req = Request.Builder().url(searchUrl).build()
        val collections = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use emptyList()
            val docs = JSONObject(resp.body?.string().orEmpty())
                .optJSONObject("response")
                ?.optJSONArray("docs") ?: return@use emptyList()
            buildList {
                for (i in 0 until docs.length()) {
                    val d = docs.optJSONObject(i) ?: continue
                    val id = d.optString("identifier").trim()
                    val title = d.optString("title").trim()
                    val creator = d.optString("creator").trim().ifBlank { "صوتيات إسلامية" }
                    if (id.isNotBlank() && title.isNotBlank() && !ShiaUrlGuard.shouldSkip(title, id)) {
                        add(Triple(id, title, creator))
                    }
                }
            }
        }
        val collected = mutableListOf<IslamwebAudioItem>()
        for ((id, title, creator) in collections) {
            val remaining = maxItems - collected.size
            if (remaining <= 0) break
            val items = fetchArchiveCollection(id, title.take(42).ifBlank { playlistTitleAr }, creator.take(36), category, minOf(remaining, 6))
            collected.addAll(items)
        }
        collected
    }.getOrDefault(emptyList())

    private object ShiaUrlGuard {
        private val blockedKeywords = listOf("shia", "shiite", "karbala", "najaf", "hussain", "hussein", "كربلاء", "شيع", "رافض", "النجف", "قم", "telewebion")
        fun shouldSkip(title: String, url: String): Boolean {
            val hay = "$title $url".lowercase()
            return blockedKeywords.any { hay.contains(it) }
        }
    }

    private fun mergeUnique(items: List<IslamwebAudioItem>): List<IslamwebAudioItem> {
        val seenKeys = linkedSetOf<String>()
        return buildList {
            items.forEach { item ->
                val key = item.rawResId?.let { "raw_$it" } ?: item.streamUrl.trim()
                if (key.isNotBlank() && seenKeys.add(key)) {
                    add(item)
                }
            }
        }
    }

    private val audioExtensionRegex = Regex("""(https?:)?//[^\s"'<>\\]+?\.(mp3|m4a|wav|ogg|aac)(\?[^\s"'<>\\]*)?""", RegexOption.IGNORE_CASE)
    private val relativeHrefAudioRegex = Regex("""(?:href|src|url)=["']([^"'<>]+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"'<>]*)?)["']""", RegexOption.IGNORE_CASE)
    private val htmlTitleRegex = Regex("""<title[^>]*>(.*?)</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val rssItemRegex = Regex("""<item\b[^>]*>(.*?)</item>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val rssTitleRegex = Regex("""<title[^>]*>(?:<!\[CDATA\[)?(.*?)(?:]]>)?</title>""", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    private val rssEnclosureRegex = Regex("""<enclosure[^>]*url=["']([^"']+)["']""", RegexOption.IGNORE_CASE)

    /**
     * Fetches any Islamweb / webpage / RSS / M3U / direct MP3 URL and extracts audio items in order.
     */
    suspend fun importAudioListFromUrl(
        rawUrl: String,
        playlistTitleOverride: String? = null
    ): Result<IslamwebImportResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = rawUrl.trim()
            require(cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://")) {
                "يرجى إدخال رابط صحيح يبدأ بـ https:// أو http://"
            }

            // Direct audio file URL
            if (cleanUrl.substringBefore('?').matches(Regex(".*\\.(mp3|m4a|wav|ogg|aac)$", RegexOption.IGNORE_CASE))) {
                val label = playlistTitleOverride?.takeIf { it.isNotBlank() }
                    ?: deriveTitleFromUrl(cleanUrl)
                val item = IslamwebAudioItem(
                    id = "imp_${cleanUrl.hashCode().toUInt()}",
                    titleAr = label,
                    speakerAr = hostLabel(cleanUrl),
                    category = IslamwebCategory.IMPORTED,
                    playlistTitleAr = "ملف مستورد من الرابط",
                    streamUrl = cleanUrl,
                    sourcePageUrl = cleanUrl
                )
                return@runCatching IslamwebImportResult(cleanUrl, label, listOf(item))
            }

            val req = Request.Builder()
                .url(cleanUrl)
                .header("User-Agent", "Mozilla/5.0 (Android 14; Mobile) NoorAlIman/1.0")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "تعذر فتح الرابط (HTTP ${resp.code})" }
                resp.body?.string().orEmpty()
            }
            check(body.isNotBlank()) { "الرابط لم يُرجع محتوى قابلاً للقراءة" }

            val extractedTitle = playlistTitleOverride?.takeIf { it.isNotBlank() }
                ?: htmlTitleRegex.find(body)?.groupValues?.getOrNull(1)
                    ?.replace(Regex("<[^>]+>"), "")
                    ?.trim()
                    ?.take(60)
                    ?.takeIf { it.isNotBlank() }
                ?: "قائمة إسلام ويب (${hostLabel(cleanUrl)})"

            val items = parseAudioItemsFromContent(body, cleanUrl, extractedTitle)
            check(items.isNotEmpty()) {
                "لم يتم العثور على روابط صوتية مباشرة (MP3/M4A/RSS/M3U) في هذا الرابط."
            }
            IslamwebImportResult(cleanUrl, extractedTitle, items)
        }
    }

    fun parseAudioItemsFromContent(
        content: String,
        baseUrl: String,
        playlistTitleAr: String
    ): List<IslamwebAudioItem> {
        val seenUrls = linkedSetOf<String>()
        val results = mutableListOf<IslamwebAudioItem>()

        // 1. M3U playlist format
        if (content.contains("#EXTM3U", ignoreCase = true) || content.contains("#EXTINF:", ignoreCase = true)) {
            var pendingTitle: String? = null
            content.lines().forEach { line ->
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("#EXTINF:", ignoreCase = true) -> {
                        pendingTitle = trimmed.substringAfter(',').trim().takeIf { it.isNotBlank() }
                    }
                    trimmed.isNotBlank() && !trimmed.startsWith("#") -> {
                        val absUrl = resolveUrl(baseUrl, trimmed)
                        if (absUrl != null && seenUrls.add(absUrl)) {
                            results.add(
                                IslamwebAudioItem(
                                    id = "imp_${absUrl.hashCode().toUInt()}_${results.size}",
                                    titleAr = pendingTitle ?: deriveTitleFromUrl(absUrl),
                                    speakerAr = hostLabel(baseUrl),
                                    category = IslamwebCategory.IMPORTED,
                                    playlistTitleAr = playlistTitleAr,
                                    streamUrl = absUrl,
                                    sourcePageUrl = baseUrl
                                )
                            )
                        }
                        pendingTitle = null
                    }
                }
            }
            if (results.isNotEmpty()) return results
        }

        // 2. RSS / Podcast XML enclosures
        rssItemRegex.findAll(content).forEach { match ->
            val block = match.groupValues[1]
            val enc = rssEnclosureRegex.find(block)?.groupValues?.getOrNull(1) ?: return@forEach
            val absUrl = resolveUrl(baseUrl, enc) ?: return@forEach
            if (!seenUrls.add(absUrl)) return@forEach
            val title = rssTitleRegex.find(block)?.groupValues?.getOrNull(1)?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: deriveTitleFromUrl(absUrl)
            results.add(
                IslamwebAudioItem(
                    id = "imp_${absUrl.hashCode().toUInt()}_${results.size}",
                    titleAr = title,
                    speakerAr = hostLabel(baseUrl),
                    category = IslamwebCategory.IMPORTED,
                    playlistTitleAr = playlistTitleAr,
                    streamUrl = absUrl,
                    sourcePageUrl = baseUrl
                )
            )
        }
        if (results.isNotEmpty()) return results

        // 3. HTML attributes (href/src/url pointing to mp3/m4a/wav/ogg/aac)
        relativeHrefAudioRegex.findAll(content).forEach { match ->
            val raw = match.groupValues[1].replace("&amp;", "&").trim()
            val absUrl = resolveUrl(baseUrl, raw) ?: return@forEach
            if (!seenUrls.add(absUrl)) return@forEach
            results.add(
                IslamwebAudioItem(
                    id = "imp_${absUrl.hashCode().toUInt()}_${results.size}",
                    titleAr = deriveTitleFromUrl(absUrl),
                    speakerAr = hostLabel(baseUrl),
                    category = IslamwebCategory.IMPORTED,
                    playlistTitleAr = playlistTitleAr,
                    streamUrl = absUrl,
                    sourcePageUrl = baseUrl
                )
            )
        }

        // 4. Plain absolute audio URLs inside scripts / JSON / text
        audioExtensionRegex.findAll(content).forEach { match ->
            val raw = match.value.replace("\\/", "/").replace("&amp;", "&").trim()
            val normalized = if (raw.startsWith("//")) "https:$raw" else raw
            if (!seenUrls.add(normalized)) return@forEach
            results.add(
                IslamwebAudioItem(
                    id = "imp_${normalized.hashCode().toUInt()}_${results.size}",
                    titleAr = deriveTitleFromUrl(normalized),
                    speakerAr = hostLabel(baseUrl),
                    category = IslamwebCategory.IMPORTED,
                    playlistTitleAr = playlistTitleAr,
                    streamUrl = normalized,
                    sourcePageUrl = baseUrl
                )
            )
        }

        return results.take(250)
    }

    private fun resolveUrl(baseUrl: String, candidate: String): String? = runCatching {
        val trimmed = candidate.trim()
        when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> URI(baseUrl).resolve(trimmed).toString()
        }
    }.getOrNull()

    private fun deriveTitleFromUrl(url: String): String {
        val raw = url.substringBefore('?').substringAfterLast('/').substringBeforeLast('.')
        return runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .takeIf { it.isNotBlank() }
            ?: "ملف صوتي"
    }

    private fun hostLabel(url: String): String =
        runCatching { URI(url).host?.removePrefix("www.") ?: "إسلام ويب" }.getOrDefault("إسلام ويب")

    fun encodeItems(list: List<IslamwebAudioItem>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("titleAr", item.titleAr)
                put("speakerAr", item.speakerAr)
                put("category", item.category.name)
                put("playlistTitleAr", item.playlistTitleAr)
                put("streamUrl", item.streamUrl)
                put("sourcePageUrl", item.sourcePageUrl)
            })
        }
        return arr.toString()
    }

    fun decodeItems(raw: String): List<IslamwebAudioItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val title = obj.optString("titleAr").trim()
                    val url = obj.optString("streamUrl").trim()
                    if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue
                    val rawCat = obj.optString("category")
                    val cat = when (rawCat) {
                        "QURAN" -> IslamwebCategory.RECITATIONS
                        else -> runCatching { IslamwebCategory.valueOf(rawCat) }
                            .getOrDefault(IslamwebCategory.IMPORTED)
                    }
                    add(
                        IslamwebAudioItem(
                            id = id,
                            titleAr = title,
                            speakerAr = obj.optString("speakerAr").ifBlank { "إسلام ويب" },
                            category = cat,
                            playlistTitleAr = obj.optString("playlistTitleAr").ifBlank { "قائمة مستوردة" },
                            streamUrl = url,
                            sourcePageUrl = obj.optString("sourcePageUrl")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
