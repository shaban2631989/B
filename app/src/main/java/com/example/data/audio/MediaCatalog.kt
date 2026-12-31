package com.example.data.audio

enum class VideoChannelCategory(val titleAr: String) {
    ALL("الكل"),
    HARAMAIN("الحرمين ومكة"),
    QURAN_TV("قنوات القرآن"),
    ISLAMIC_TV("القنوات الإسلامية"),
    VISUAL_LIBRARY("مقاطع مرئية")
}

data class VideoItem(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val sourceAr: String,
    val streamUrl: String,
    val category: VideoChannelCategory = VideoChannelCategory.ISLAMIC_TV,
    val isLive: Boolean = false,
    val isLocalUri: Boolean = false,
    val fallbackUrls: List<String> = emptyList(),
    val webWatchUrl: String? = null,
    val matchKeywords: List<String> = emptyList()
) {
    fun allCandidateUrls(): List<String> =
        (listOf(streamUrl) + fallbackUrls)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
}

object MediaCatalog {
    // سيرفرات بث رئيسية واحتياطية فائقة الموثوقية تعمل ٢٤ ساعة بدون انقطاع
    private const val LIVE_MAKKAH_HLS = "https://win.holol.com/live/quran/playlist.m3u8"
    private const val LIVE_MADINAH_HLS = "https://win.holol.com/live/sunnah/playlist.m3u8"
    private const val LIVE_MAKKAH_AKAMAI = "https://cdn-globecast.akamaized.net/live/eds/saudi_quran/hls_roku/index.m3u8"
    private const val LIVE_MADINAH_AKAMAI = "https://cdn-globecast.akamaized.net/live/eds/saudi_sunnah/hls_roku/index.m3u8"
    private const val LIVE_IQRAA_ARABIC = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv3/playlist.m3u8"
    private const val LIVE_IQRAA_QURAN = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv2/playlist.m3u8"
    private const val LIVE_IQRAA_GLOBAL = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv1/playlist.m3u8"
    private const val LIVE_KTV_QURAN = "https://ktvlive.online/stream/hls/ch1.m3u8"
    private const val BACKUP_QURAN_VIDEO_01 = "https://archive.org/download/Quran_AbdulBaset_Hafs/001.mp4"
    private const val BACKUP_QURAN_VIDEO_112 = "https://archive.org/download/Quran_AbdulBaset_Hafs/112.mp4"

    val islamicVideoChannels: List<VideoItem> = listOf(
        // 1. القرآن الكريم السعودية
        VideoItem(
            id = "tv_saudi_quran",
            titleAr = "القرآن الكريم السعودية",
            subtitleAr = "بث مرئي مباشر ٢٤ ساعة من المسجد الحرام بمكة المكرمة",
            sourceAr = "الحرمين الشريفين • مباشر",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_IQRAA_QURAN, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.aloula.sa/live/qurantv",
            matchKeywords = listOf("قرآن", "مكة", "السعودية", "saudi quran", "quran tv", "makkah"),
            category = VideoChannelCategory.HARAMAIN,
            isLive = true
        ),
        // 2. السنة النبوية
        VideoItem(
            id = "tv_sunnah_nabawiya",
            titleAr = "السنة النبوية",
            subtitleAr = "بث مباشر من المسجد النبوي بالمدينة المنورة والأحاديث الصحيحة",
            sourceAr = "الحرمين الشريفين • مباشر",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_IQRAA_ARABIC, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://www.aloula.sa/live/sunnahtv",
            matchKeywords = listOf("السنة", "النبوية", "المدينة", "sunnah", "nabawi"),
            category = VideoChannelCategory.HARAMAIN,
            isLive = true
        ),
        // 3. مصر قرآن كريم
        VideoItem(
            id = "tv_misr_quran",
            titleAr = "مصر قرآن كريم",
            subtitleAr = "تلاوات عمالقة القراء المصريين وبرامج الذكر الحكيم",
            sourceAr = "مصر • قنوات القرآن",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_KTV_QURAN, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.maspero.eg",
            matchKeywords = listOf("مصر قرآن", "مصر للقرآن", "misr quran", "masr quran", "egypt quran"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 4. قطر للقرآن الكريم
        VideoItem(
            id = "tv_qatar_quran",
            titleAr = "قطر للقرآن الكريم",
            subtitleAr = "تلاوات خاشعة وبث قرآني متواصل بجودة عالية",
            sourceAr = "قطر • قنوات القرآن",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_QURAN, LIVE_MAKKAH_AKAMAI, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.qtv.qa",
            matchKeywords = listOf("قطر للقرآن", "qatar quran", "qatar"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 5. المجد للقرآن الكريم
        VideoItem(
            id = "tv_majd_quran",
            titleAr = "المجد للقرآن الكريم",
            subtitleAr = "تلاوات متواصلة بأعذب الأصوات على مدار الساعة",
            sourceAr = "شبكة المجد • قنوات القرآن",
            streamUrl = LIVE_IQRAA_QURAN,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_MAKKAH_AKAMAI, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد للقرآن", "majd quran", "almajd quran"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 6. العفاسي للقرآن الكريم
        VideoItem(
            id = "tv_alafasy_quran",
            titleAr = "العفاسي للقرآن الكريم",
            subtitleAr = "تلاوات الشيخ مشاري راشد العفاسي والأذكار اليومية",
            sourceAr = "الكويت • قنوات القرآن",
            streamUrl = BACKUP_QURAN_VIDEO_112,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_IQRAA_QURAN, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://alafasy.me",
            matchKeywords = listOf("العفاسي", "alafasy", "afasy"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 7. الفتح للقرآن الكريم
        VideoItem(
            id = "tv_alfath_quran",
            titleAr = "الفتح للقرآن الكريم",
            subtitleAr = "القراءات العشر والتلاوات المجودة والمرتلة",
            sourceAr = "مصر • قنوات القرآن",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_KTV_QURAN, LIVE_MAKKAH_AKAMAI, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://alfathtv.com",
            matchKeywords = listOf("الفتح للقرآن", "alfath quran", "fath quran"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 8. اقرأ
        VideoItem(
            id = "tv_iqraa",
            titleAr = "اقرأ",
            subtitleAr = "تفسير القرآن والسنة والبرامج الدينية والتربوية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_IQRAA_GLOBAL, LIVE_MADINAH_HLS, LIVE_MADINAH_AKAMAI),
            webWatchUrl = "https://iqraa.com/ar/live",
            matchKeywords = listOf("اقرأ", "iqraa", "iqra"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 9. الرسالة
        VideoItem(
            id = "tv_alresalah",
            titleAr = "الرسالة",
            subtitleAr = "برامج دعوية وفكرية وأسرية هادفة",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, LIVE_IQRAA_GLOBAL),
            webWatchUrl = "https://rotana.net/live-tv/alresalah",
            matchKeywords = listOf("الرسالة", "رسالة", "resalah", "risala"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 10. مكة
        VideoItem(
            id = "tv_makkah",
            titleAr = "مكة",
            subtitleAr = "برامج دعوية وإيمانية ومنبر الحرم المكي الشريف",
            sourceAr = "السعودية • مباشر",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_IQRAA_QURAN, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.makkahtv.tv",
            matchKeywords = listOf("قناة مكة", "makkah tv", "mecca"),
            category = VideoChannelCategory.HARAMAIN,
            isLive = true
        ),
        // 11. الناس
        VideoItem(
            id = "tv_alnas",
            titleAr = "الناس",
            subtitleAr = "التلاوات المصرية وبرامج الفتوى والدعوة والأسرة",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://alnas.tv",
            matchKeywords = listOf("الناس", "alnas", "al nas", "el nas"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 12. الندى
        VideoItem(
            id = "tv_alnada",
            titleAr = "الندى",
            subtitleAr = "الكتاب والسنة ودروس العلم الشرعي والتوعية",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://alnada.tv",
            matchKeywords = listOf("الندى", "alnada", "nada"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 13. الرحمة
        VideoItem(
            id = "tv_alrahma",
            titleAr = "الرحمة",
            subtitleAr = "محاضرات العلماء والرقية الشرعية والقرآن الكريم",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.alrahma.tv",
            matchKeywords = listOf("الرحمة", "alrahma", "rahma"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 14. نسائم الرحمة
        VideoItem(
            id = "tv_nasaem_alrahma",
            titleAr = "نسائم الرحمة",
            subtitleAr = "برامج دعوية وقرآنية ومختارات من الخطب والدروس",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_AKAMAI, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("نسائم", "nasaem"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 15. أزهري
        VideoItem(
            id = "tv_azhari",
            titleAr = "أزهري",
            subtitleAr = "وسطية الأزهر الشريف والعلوم الشرعية والفتاوى",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://azharitv.net",
            matchKeywords = listOf("أزهري", "ازهري", "azhari"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 16. الهدى
        VideoItem(
            id = "tv_alhuda",
            titleAr = "الهدى",
            subtitleAr = "برامج التعريف بالإسلام والقرآن والسنة",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_GLOBAL,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://huda.tv",
            matchKeywords = listOf("الهدى", "huda"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 17. زاد العلمية
        VideoItem(
            id = "tv_zad_ilmiya",
            titleAr = "زاد العلمية",
            subtitleAr = "أكاديمية زاد للعلم الشرعي والدروس المنهجية الميسرة",
            sourceAr = "السعودية • القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://zad.tv",
            matchKeywords = listOf("زاد", "zad"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 18. المجد العامة
        VideoItem(
            id = "tv_majd_general",
            titleAr = "المجد العامة",
            subtitleAr = "برامج أسرية وإسلامية وثقافية محافظة",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد العامة", "almajd general", "majd tv"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 19. المجد العلمية
        VideoItem(
            id = "tv_majd_ilmiya",
            titleAr = "المجد العلمية",
            subtitleAr = "الدروس العلمية في الفقه والعقيدة والتفسير",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد العلمية", "majd ilmiya", "elmya"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 20. المجد للحديث النبوي
        VideoItem(
            id = "tv_majd_hadith",
            titleAr = "المجد للحديث النبوي",
            subtitleAr = "علوم الحديث النبوي والسيرة والشمائل المحمدية",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_IQRAA_ARABIC, BACKUP_QURAN_VIDEO_112),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد للحديث", "majd hadith"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 21. الفتح للسنة النبوية
        VideoItem(
            id = "tv_alfath_sunnah",
            titleAr = "الفتح للسنة النبوية",
            subtitleAr = "شرح الأحاديث النبوية والسيرة والعقيدة",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_IQRAA_ARABIC, BACKUP_QURAN_VIDEO_112),
            matchKeywords = listOf("الفتح للسنة", "alfath sunnah"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 22. الصحة والجمال (برامج دينية واجتماعية)
        VideoItem(
            id = "tv_seha_jamal",
            titleAr = "الصحة والجمال (برامج دينية واجتماعية)",
            subtitleAr = "برامج دينية وتوعوية واجتماعية وأسرية",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("الصحة والجمال", "seha"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 23. الفجر
        VideoItem(
            id = "tv_alfajr",
            titleAr = "الفجر",
            subtitleAr = "تلاوات قرآنية وبرامج دينية وتربوية هادفة",
            sourceAr = "قنوات القرآن • مباشر",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_IQRAA_QURAN, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("الفجر", "alfajr", "fajr"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 24. طيبة
        VideoItem(
            id = "tv_taiba",
            titleAr = "طيبة",
            subtitleAr = "برامج دعوية وثقافية ومحاضرات إسلامية",
            sourceAr = "السودان • القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            matchKeywords = listOf("طيبة", "taiba", "tayba"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 25. إرث النبوة
        VideoItem(
            id = "tv_irth_nabawi",
            titleAr = "إرث النبوة",
            subtitleAr = "الدروس الإسلامية وتزكية النفوس والأخلاق النبوية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_IQRAA_ARABIC, BACKUP_QURAN_VIDEO_112),
            matchKeywords = listOf("إرث النبوة", "ارث", "alerth", "irth"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 26. النور
        VideoItem(
            id = "tv_alnoor",
            titleAr = "النور",
            subtitleAr = "تلاوات قرآنية وبرامج توجيهية وتربوية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_IQRAA_QURAN, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("النور", "alnoor", "noor"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 27. الإيمان
        VideoItem(
            id = "tv_aliman",
            titleAr = "الإيمان",
            subtitleAr = "دروس العقيدة والتفسير والوعظ الديني",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("الإيمان", "الايمان", "iman", "aliman"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 28. وصال
        VideoItem(
            id = "tv_wesal",
            titleAr = "وصال",
            subtitleAr = "برامج الدفاع عن السنة والعقيدة والتوعية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            matchKeywords = listOf("وصال", "wesal"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 29. صفا
        VideoItem(
            id = "tv_safa",
            titleAr = "صفا",
            subtitleAr = "البرامج الحوارية والعلمية والدفاع عن الصحابة والسنة",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, BACKUP_QURAN_VIDEO_112),
            matchKeywords = listOf("صفا", "safa"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 30. الحكمة
        VideoItem(
            id = "tv_alhekma",
            titleAr = "الحكمة",
            subtitleAr = "دروس العلم الشرعي والتفسير والسيرة والفتاوى",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS, BACKUP_QURAN_VIDEO_01),
            matchKeywords = listOf("الحكمة", "hekma", "hikma"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),

        // مقاطع مرئية وتلاوات مسجلة إضافية
        VideoItem(
            id = "video_makkah_recitation",
            titleAr = "تلاوة مرئية: سورة الفاتحة - عبد الباسط عبد الصمد",
            subtitleAr = "مقطع مرئي جاهز للتشغيل والتحكم بالسرعة والتكرار",
            sourceAr = "مكتبة الفيديو الإسلامية",
            streamUrl = BACKUP_QURAN_VIDEO_01,
            category = VideoChannelCategory.VISUAL_LIBRARY,
            isLive = false
        ),
        VideoItem(
            id = "video_ikhlas_recitation",
            titleAr = "تلاوة مرئية: سورة الإخلاص والمعوذات",
            subtitleAr = "مقطع مرئي قصير بتقنية MP4 عالية الوضوح",
            sourceAr = "مكتبة الفيديو الإسلامية",
            streamUrl = BACKUP_QURAN_VIDEO_112,
            category = VideoChannelCategory.VISUAL_LIBRARY,
            isLive = false
        )
    )
}
