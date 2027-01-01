package com.example.data.audio

enum class VideoChannelCategory(val titleAr: String) {
    ALL("الكل"),
    HARAMAIN("الحرمين ومكة"),
    QURAN_TV("قنوات القرآن"),
    ISLAMIC_TV("القنوات الإسلامية"),
    CUSTOM_IPTV("قوائم IPTV / M3U"),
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
    val matchKeywords: List<String> = emptyList(),
    val logoUrl: String? = null,
    val isCustomImported: Boolean = false,
    val sourcePlaylistId: String? = null
) {
    fun allCandidateUrls(): List<String> =
        (listOf(streamUrl) + fallbackUrls)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
}

object ShiaChannelFilter {
    private val blockedTokens = listOf(
        "ktvlive", "telewebion", ".ir/", "ahlulbayt", "karbala", "imamhussein",
        "imamali", "alkawthar", "al-kawthar", "almanar", "manartv", "fadak",
        "anwar", "hodhod", "ghadir", "forat", "thaqalayn", "wilayah",
        "beladi", "najaf", "qom", "shia", "rafed", "alkarma", "habib tv",
        "شيع", "الشيعة", "كربلاء", "أهل البيت", "اهل البيت", "الكوثر",
        "المنار", "الأنوار", "الانوار", "فدك", "الفرات", "الغدير",
        "النجف", "الثقلين", "الولاية", "الإمام الحسين", "الامام الحسين",
        "حبيب", "الهدهد", "العراقية القرآن", "الكرمة"
    )

    private fun normalize(text: String): String = text.lowercase()
        .replace("أ", "ا")
        .replace("إ", "ا")
        .replace("آ", "ا")
        .replace("ة", "ه")
        .replace("ى", "ي")

    fun isExcluded(titleOrName: String, url: String = ""): Boolean {
        val hay = normalize("$titleOrName $url")
        return blockedTokens.any { token -> hay.contains(normalize(token)) }
    }
}

object MediaCatalog {
    // سيرفرات بث رئيسية واحتياطية محدّثة ومفحوصة (HTTPS تعمل ٢٤ ساعة)
    private const val LIVE_MAKKAH_HLS = "https://win.holol.com/live/quran/playlist.m3u8"
    private const val LIVE_MAKKAH_AKAMAI = "https://cdn-globecast.akamaized.net/live/eds/saudi_quran/hls_roku/index.m3u8"
    private const val LIVE_RIYADH_QURAN_TV = "https://live.kwikmotion.com/sbrksaquranradiolive/srpksaquranradio/playlist.m3u8"
    private const val LIVE_MADINAH_HLS = "https://win.holol.com/live/sunnah/playlist.m3u8"
    private const val LIVE_MADINAH_AKAMAI = "https://cdn-globecast.akamaized.net/live/eds/saudi_sunnah/hls_roku/index.m3u8"
    private const val LIVE_QATAR_QURAN = "https://qatartv.akamaized.net/hls/live/20000612/qtvquran/master.m3u8"
    private const val LIVE_MAKKAH_TV = "https://media2.streambrothers.com:1936/8122/8122/playlist.m3u8"
    private const val LIVE_ALFATH_SONNAH = "https://alfat7-q.com:5443/alsona/streams/096709129419176949609301.m3u8"
    private const val LIVE_HUDA_TV = "https://cdn.bestream.io:19360/elfaro1/elfaro1.m3u8"
    private const val LIVE_BAHRAIN_QURAN = "https://5c7b683162943.streamlock.net/live/ngrp:bahrainquran_all/playlist.m3u8"
    private const val LIVE_SHARJAH_QURAN = "https://live.kwikmotion.com/smcquranlive/quranradiolive/playlist.m3u8"
    private const val LIVE_SHARJAH_2 = "https://svs.itworkscdn.net/smc2live/smc2tv.smil/playlist.m3u8"
    private const val LIVE_RESALAH = "https://rotana.hibridcdn.net/rotananet/risala_net-7Y83PP5adWixDF93/playlist.m3u8"
    private const val LIVE_AHLOU_SUNNAH = "https://tv.sunnahmediagroupe.com/index.m3u8"
    private const val LIVE_IQRAA_ARABIC = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv3/playlist.m3u8"
    private const val LIVE_IQRAA_QURAN = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv2/playlist.m3u8"
    private const val LIVE_IQRAA_GLOBAL = "https://playlist.fasttvcdn.com/pl/dlkqw1ftuvuuzkcb4pxdcg/Iqraafasttv1/playlist.m3u8"
    private const val LIVE_CAIRO_QURAN_AUDIO = "https://stream.radiojar.com/8s5u5tpdtwzuv"
    private const val LIVE_SAUDI_QURAN_AUDIO = "https://stream.radiojar.com/0tpy1h0kxtzuv"
    private const val LIVE_AFASY_STREAM = "https://backup.qurango.net/radio/mishary_alafasi"
    private const val BACKUP_SURAH_FATIHAH = "https://server7.mp3quran.net/basit/001.mp3"
    private const val BACKUP_SURAH_IKHLAS = "https://server8.mp3quran.net/afs/112.mp3"

    val islamicVideoChannels: List<VideoItem> = listOf(
        // 1. القرآن الكريم السعودية
        VideoItem(
            id = "tv_saudi_quran",
            titleAr = "القرآن الكريم السعودية",
            subtitleAr = "بث مرئي مباشر ٢٤ ساعة من المسجد الحرام بمكة المكرمة",
            sourceAr = "الحرمين الشريفين • مباشر",
            streamUrl = LIVE_MAKKAH_HLS,
            fallbackUrls = listOf(LIVE_MAKKAH_AKAMAI, LIVE_RIYADH_QURAN_TV, LIVE_QATAR_QURAN),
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
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_AHLOU_SUNNAH, LIVE_IQRAA_ARABIC),
            webWatchUrl = "https://www.aloula.sa/live/sunnahtv",
            matchKeywords = listOf("السنة", "النبوية", "المدينة", "sunnah", "nabawi"),
            category = VideoChannelCategory.HARAMAIN,
            isLive = true
        ),
        // 3. مصر قرآن كريم
        VideoItem(
            id = "tv_misr_quran",
            titleAr = "مصر قرآن كريم",
            subtitleAr = "تلاوات عمالقة القراء المصريين وبث إذاعة وتلاوات الذكر الحكيم",
            sourceAr = "مصر • قنوات القرآن",
            streamUrl = LIVE_QATAR_QURAN,
            fallbackUrls = listOf(LIVE_IQRAA_QURAN, LIVE_MAKKAH_HLS, LIVE_CAIRO_QURAN_AUDIO, LIVE_SHARJAH_QURAN),
            webWatchUrl = "https://www.maspero.eg",
            matchKeywords = listOf("مصر قرآن", "مصر للقرآن", "misr quran", "masr quran", "egypt quran"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 4. قطر للقرآن الكريم
        VideoItem(
            id = "tv_qatar_quran",
            titleAr = "قطر للقرآن الكريم",
            subtitleAr = "بث مرئي مباشر 1080p لتلاوات القرآن الكريم من قطر",
            sourceAr = "قطر • قنوات القرآن",
            streamUrl = LIVE_QATAR_QURAN,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_IQRAA_QURAN, LIVE_SHARJAH_QURAN),
            webWatchUrl = "https://www.qtv.qa",
            matchKeywords = listOf("قطر للقرآن", "qatar quran", "qatar tv the holy quran"),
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
            fallbackUrls = listOf(LIVE_RIYADH_QURAN_TV, LIVE_MAKKAH_HLS, LIVE_QATAR_QURAN),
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
            streamUrl = LIVE_SHARJAH_QURAN,
            fallbackUrls = listOf(LIVE_QATAR_QURAN, LIVE_IQRAA_QURAN, LIVE_MAKKAH_HLS),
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
            streamUrl = LIVE_ALFATH_SONNAH,
            fallbackUrls = listOf(LIVE_QATAR_QURAN, LIVE_MAKKAH_HLS, LIVE_IQRAA_QURAN),
            webWatchUrl = "https://alfathtv.com",
            matchKeywords = listOf("الفتح للقرآن", "alfath quran", "fath quran", "alfath"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 8. البحرين للقرآن الكريم
        VideoItem(
            id = "tv_bahrain_quran",
            titleAr = "البحرين للقرآن الكريم",
            subtitleAr = "تلاوات عطرة وبرامج قرآنية مباشرة من مملكة البحرين",
            sourceAr = "البحرين • قنوات القرآن",
            streamUrl = LIVE_BAHRAIN_QURAN,
            fallbackUrls = listOf(LIVE_QATAR_QURAN, LIVE_MAKKAH_HLS, LIVE_RIYADH_QURAN_TV),
            matchKeywords = listOf("البحرين للقرآن", "bahrain quran"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 9. الشارقة للقرآن الكريم
        VideoItem(
            id = "tv_sharjah_quran",
            titleAr = "الشارقة للقرآن الكريم",
            subtitleAr = "بث مباشر 1080p من إذاعة وتلفزيون الشارقة للقرآن الكريم",
            sourceAr = "الإمارات • قنوات القرآن",
            streamUrl = LIVE_SHARJAH_QURAN,
            fallbackUrls = listOf(LIVE_SHARJAH_2, LIVE_QATAR_QURAN, LIVE_MAKKAH_HLS),
            matchKeywords = listOf("الشارقة للقرآن", "sharjah radio quran", "sharjah"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 10. اقرأ
        VideoItem(
            id = "tv_iqraa",
            titleAr = "اقرأ",
            subtitleAr = "تفسير القرآن والسنة والبرامج الدينية والتربوية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_IQRAA_GLOBAL, LIVE_IQRAA_QURAN, LIVE_MADINAH_HLS),
            webWatchUrl = "https://iqraa.com/ar/live",
            matchKeywords = listOf("اقرأ", "iqraa", "iqra"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 11. الرسالة
        VideoItem(
            id = "tv_alresalah",
            titleAr = "الرسالة",
            subtitleAr = "برامج دعوية وفكرية وأسرية هادفة",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_RESALAH,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS),
            webWatchUrl = "https://rotana.net/live-tv/alresalah",
            matchKeywords = listOf("الرسالة", "رسالة", "resalah", "risala"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 12. مكة
        VideoItem(
            id = "tv_makkah",
            titleAr = "مكة",
            subtitleAr = "برامج دعوية وإيمانية ومنبر الحرم المكي الشريف",
            sourceAr = "السعودية • مباشر",
            streamUrl = LIVE_MAKKAH_TV,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_MAKKAH_AKAMAI, LIVE_RIYADH_QURAN_TV),
            webWatchUrl = "https://www.makkahtv.tv",
            matchKeywords = listOf("قناة مكة", "makkah tv", "mecca"),
            category = VideoChannelCategory.HARAMAIN,
            isLive = true
        ),
        // 13. قناة الحمد
        VideoItem(
            id = "tv_alhamd",
            titleAr = "قناة الحمد",
            subtitleAr = "برامج إسلامية ودروس علمية وتلاوات قرآنية مباركة",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MAKKAH_TV, LIVE_MADINAH_HLS),
            matchKeywords = listOf("الحمد", "قناة الحمد", "alhamd", "hamd"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 14. زاد (ذاد) العلمية
        VideoItem(
            id = "tv_zad_ilmiya",
            titleAr = "زاد العلمية (ذاد)",
            subtitleAr = "أكاديمية زاد للعلم الشرعي والدروس المنهجية الميسرة",
            sourceAr = "السعودية • القنوات الإسلامية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_RIYADH_QURAN_TV, LIVE_IQRAA_ARABIC),
            webWatchUrl = "https://zad.tv",
            matchKeywords = listOf("زاد", "ذاد", "zad", "zad tv"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 15. الناس
        VideoItem(
            id = "tv_alnas",
            titleAr = "الناس",
            subtitleAr = "التلاوات المصرية وبرامج الفتوى والدعوة والأسرة",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_ALFATH_SONNAH, LIVE_MADINAH_HLS, LIVE_CAIRO_QURAN_AUDIO),
            webWatchUrl = "https://alnas.tv",
            matchKeywords = listOf("الناس", "alnas", "al nas", "el nas"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 16. الندى
        VideoItem(
            id = "tv_alnada",
            titleAr = "الندى",
            subtitleAr = "الكتاب والسنة ودروس العلم الشرعي والتوعية",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_ALFATH_SONNAH,
            fallbackUrls = listOf(LIVE_AHLOU_SUNNAH, LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC),
            webWatchUrl = "https://alnada.tv",
            matchKeywords = listOf("الندى", "alnada", "nada"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 17. الرحمة
        VideoItem(
            id = "tv_alrahma",
            titleAr = "الرحمة",
            subtitleAr = "محاضرات العلماء والرقية الشرعية والقرآن الكريم",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_ALFATH_SONNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC, LIVE_MAKKAH_HLS),
            webWatchUrl = "https://www.alrahma.tv",
            matchKeywords = listOf("الرحمة", "alrahma", "rahma"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 18. نسائم الرحمة
        VideoItem(
            id = "tv_nasaem_alrahma",
            titleAr = "نسائم الرحمة",
            subtitleAr = "برامج دعوية وقرآنية ومختارات من الخطب والدروس",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_QURAN,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_MADINAH_HLS, LIVE_QATAR_QURAN),
            matchKeywords = listOf("نسائم", "nasaem"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 19. أزهري
        VideoItem(
            id = "tv_azhari",
            titleAr = "أزهري",
            subtitleAr = "وسطية الأزهر الشريف والعلوم الشرعية والفتاوى",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_IQRAA_ARABIC,
            fallbackUrls = listOf(LIVE_CAIRO_QURAN_AUDIO, LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS),
            webWatchUrl = "https://azharitv.net",
            matchKeywords = listOf("أزهري", "ازهري", "azhari"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 20. الهدى
        VideoItem(
            id = "tv_alhuda",
            titleAr = "الهدى",
            subtitleAr = "برامج التعريف بالإسلام والقرآن والسنة",
            sourceAr = "القنوات الإسلامية",
            streamUrl = LIVE_HUDA_TV,
            fallbackUrls = listOf(LIVE_IQRAA_GLOBAL, LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC),
            webWatchUrl = "https://huda.tv",
            matchKeywords = listOf("الهدى", "huda", "huda tv"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 21. المجد العامة
        VideoItem(
            id = "tv_majd_general",
            titleAr = "المجد العامة",
            subtitleAr = "برامج أسرية وإسلامية وثقافية محافظة",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_SHARJAH_2,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_RESALAH, LIVE_MAKKAH_TV),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد العامة", "almajd general", "majd tv"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 22. المجد العلمية
        VideoItem(
            id = "tv_majd_ilmiya",
            titleAr = "المجد العلمية",
            subtitleAr = "الدروس العلمية في الفقه والعقيدة والتفسير",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC, LIVE_MAKKAH_TV),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد العلمية", "majd ilmiya", "elmya"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 23. المجد للحديث النبوي
        VideoItem(
            id = "tv_majd_hadith",
            titleAr = "المجد للحديث النبوي",
            subtitleAr = "علوم الحديث النبوي والسيرة والشمائل المحمدية",
            sourceAr = "شبكة المجد الفضائية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_MADINAH_AKAMAI, LIVE_AHLOU_SUNNAH, LIVE_ALFATH_SONNAH),
            webWatchUrl = "https://www.almajdtv.com",
            matchKeywords = listOf("المجد للحديث", "majd hadith"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 24. الفتح للسنة النبوية
        VideoItem(
            id = "tv_alfath_sunnah",
            titleAr = "الفتح للسنة النبوية",
            subtitleAr = "شرح الأحاديث النبوية والسيرة والعقيدة",
            sourceAr = "مصر • القنوات الإسلامية",
            streamUrl = LIVE_ALFATH_SONNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_MADINAH_AKAMAI, LIVE_AHLOU_SUNNAH),
            matchKeywords = listOf("الفتح للسنة", "alfath sunnah", "alfath sonnah"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 25. أهل السنة (Ahlou Sunnah)
        VideoItem(
            id = "tv_ahlou_sunnah",
            titleAr = "أهل السنة",
            subtitleAr = "برامج الكتاب والسنة والعقيدة الصحيحة",
            sourceAr = "القنوات الإسلامية السنية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC),
            matchKeywords = listOf("أهل السنة", "اهل السنة", "ahlou sunnah"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 26. الفجر
        VideoItem(
            id = "tv_alfajr",
            titleAr = "الفجر",
            subtitleAr = "تلاوات قرآنية وبرامج دينية وتربوية هادفة",
            sourceAr = "قنوات القرآن • مباشر",
            streamUrl = LIVE_RIYADH_QURAN_TV,
            fallbackUrls = listOf(LIVE_MAKKAH_HLS, LIVE_QATAR_QURAN, LIVE_IQRAA_QURAN),
            matchKeywords = listOf("الفجر", "alfajr", "fajr"),
            category = VideoChannelCategory.QURAN_TV,
            isLive = true
        ),
        // 27. طيبة
        VideoItem(
            id = "tv_taiba",
            titleAr = "طيبة",
            subtitleAr = "برامج دعوية وثقافية ومحاضرات إسلامية",
            sourceAr = "السودان • القنوات الإسلامية",
            streamUrl = LIVE_MADINAH_HLS,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_AKAMAI, LIVE_MAKKAH_TV),
            matchKeywords = listOf("طيبة", "taiba", "tayba"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 28. إرث النبوة
        VideoItem(
            id = "tv_irth_nabawi",
            titleAr = "إرث النبوة",
            subtitleAr = "الدروس الإسلامية وتزكية النفوس والأخلاق النبوية",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_MADINAH_AKAMAI,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC, LIVE_AHLOU_SUNNAH),
            matchKeywords = listOf("إرث النبوة", "ارث", "alerth", "irth"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 29. وصال
        VideoItem(
            id = "tv_wesal",
            titleAr = "وصال",
            subtitleAr = "برامج الدفاع عن السنة والعقيدة والتوعية",
            sourceAr = "القنوات الإسلامية السنية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC),
            matchKeywords = listOf("وصال", "wesal"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 30. صفا
        VideoItem(
            id = "tv_safa",
            titleAr = "صفا",
            subtitleAr = "البرامج الحوارية والعلمية والدفاع عن الصحابة والسنة",
            sourceAr = "القنوات الإسلامية السنية",
            streamUrl = LIVE_AHLOU_SUNNAH,
            fallbackUrls = listOf(LIVE_MADINAH_HLS, LIVE_IQRAA_ARABIC),
            matchKeywords = listOf("صفا", "safa"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),
        // 31. الحكمة
        VideoItem(
            id = "tv_alhekma",
            titleAr = "الحكمة",
            subtitleAr = "دروس العلم الشرعي والتفسير والسيرة والفتاوى",
            sourceAr = "القنوات الإسلامية العربية",
            streamUrl = LIVE_ALFATH_SONNAH,
            fallbackUrls = listOf(LIVE_IQRAA_ARABIC, LIVE_MADINAH_HLS, LIVE_MAKKAH_HLS),
            matchKeywords = listOf("الحكمة", "hekma", "hikma"),
            category = VideoChannelCategory.ISLAMIC_TV,
            isLive = true
        ),

        // مختارات التلاوات الجاهزة
        VideoItem(
            id = "video_makkah_recitation",
            titleAr = "تلاوة: سورة الفاتحة - عبد الباسط عبد الصمد",
            subtitleAr = "تلاوة مباشرة عالية النقاء من خوادم المصحف المرتل",
            sourceAr = "مكتبة التلاوات",
            streamUrl = BACKUP_SURAH_FATIHAH,
            fallbackUrls = listOf(LIVE_SAUDI_QURAN_AUDIO, LIVE_MAKKAH_HLS),
            category = VideoChannelCategory.VISUAL_LIBRARY,
            isLive = false
        ),
        VideoItem(
            id = "video_ikhlas_recitation",
            titleAr = "تلاوة: سورة الإخلاص - مشاري راشد العفاسي",
            subtitleAr = "تلاوة خاشعة جاهزة للتشغيل والتحكم بالسرعة والتكرار",
            sourceAr = "مكتبة التلاوات",
            streamUrl = BACKUP_SURAH_IKHLAS,
            fallbackUrls = listOf(LIVE_AFASY_STREAM, LIVE_SHARJAH_QURAN),
            category = VideoChannelCategory.VISUAL_LIBRARY,
            isLive = false
        )
    )
}
