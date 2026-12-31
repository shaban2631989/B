package com.example.data.quran

import androidx.annotation.DrawableRes
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ArefRuqaaFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.NotoNaskhFontFamily
import com.example.ui.theme.ReemKufiFontFamily
import com.example.ui.theme.ScheherazadeFontFamily
import com.example.ui.theme.TajawalFontFamily

data class QuranTvReciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val everyAyahFolder: String,
    val accentHex: Long
)

data class QuranTvJuz(
    val number: Int,
    val ordinalAr: String,
    val startSurah: Int,
    val startAyah: Int
)

enum class QuranTvNatureEffect {
    KEN_BURNS_PHOTO,
    ANIMATED_WATERFALL_MIST,
    ANIMATED_AURORA_BOREALIS,
    ANIMATED_DESERT_SANDSTORM,
    ANIMATED_SUNRISE_RAYS,
    ANIMATED_FALLING_LEAVES,
    ANIMATED_RAIN_FOREST,
    ANIMATED_OCEAN_WAVES,
    ANIMATED_SNOW_PEAKS,
    ANIMATED_STARFIELD_NIGHT,
    ANIMATED_SPRING_FIREFLIES
}

enum class QuranTvBackdropCategory(val titleAr: String) {
    ALL("جميع الخلفيات 8K"),
    WATERFALLS("شلالات وأمطار"),
    AURORA_SNOW("شفق قطبي وثلوج"),
    DESERT_GOLD("صحراء وشروق ذهبي"),
    SPACE_STARS("فضاء ونجوم ساطعة"),
    HARAMAIN("الحرمين الشريفين"),
    FORESTS("غابات وربيع ريان")
}

data class QuranTvBackdrop(
    val id: String,
    val titleAr: String,
    @DrawableRes val drawableRes: Int,
    val effect: QuranTvNatureEffect = QuranTvNatureEffect.KEN_BURNS_PHOTO,
    val isLiveAnimatedLabel: String = "8K حركة حية",
    val category: QuranTvBackdropCategory = QuranTvBackdropCategory.ALL,
    val resolutionBadge: String = "8K Ultra HD",
    val descriptionAr: String = "دقة 8K فائقة مع حركة طبيعية 60fps"
)

data class QuranTvFontOption(
    val id: String,
    val titleAr: String,
    val sampleAr: String,
    val fontFamily: FontFamily
)

data class QuranTvColorOption(
    val id: String,
    val titleAr: String,
    val textColorHex: Long,
    val shadowColorHex: Long
)

enum class QuranTvVerseBoxStyle(val titleAr: String) {
    TRANSPARENT_GLOW("حر متوهج"),
    GLASS_DARK("خلفية زجاجية"),
    GOLD_FRAME("إطار ذهبي مزخرف")
}

object QuranTvCatalog {

    val reciters: List<QuranTvReciter> = listOf(
        QuranTvReciter("sudais", "عبد الرحمن السديس", "الحرم المكي • مجاني", "Abdurrahmaan_As-Sudais_192kbps", 0xFF1B5E20),
        QuranTvReciter("shuraym", "سعود الشريم", "الحرم المكي • مجاني", "Saood_ash-Shuraym_128kbps", 0xFF00695C),
        QuranTvReciter("muaiqly", "ماهر المعيقلي", "تلاوة خاشعة • مجاني", "MaherAlMuaiqly128kbps", 0xFF1565C0),
        QuranTvReciter("alafasy", "مشاري العفاسي", "الكويت • مجاني", "Alafasy_128kbps", 0xFF2E7D32),
        QuranTvReciter("ghamdi", "سعد الغامدي", "مرتل عذب • مجاني", "Saad_Al-Ghamdi_128kbps", 0xFF6A1B9A),
        QuranTvReciter("hudhaify", "علي الحذيفي", "المسجد النبوي • مجاني", "Hudhaify_128kbps", 0xFF4E342E),
        QuranTvReciter("husary", "محمود خليل الحصري", "شيخ المقارئ • مجاني", "Husary_128kbps", 0xFF8D6E63),
        QuranTvReciter("minshawi", "محمد صديق المنشاوي", "تلاوة خاشعة • مجاني", "Minshawy_Murattal_128kbps", 0xFFAD1457),
        QuranTvReciter("abdulbasit", "عبد الباسط عبد الصمد", "مرتل ذهبي • مجاني", "Abdul_Basit_Murattal_192kbps", 0xFFBF360C),
        QuranTvReciter("shatri", "أبو بكر الشاطري", "حجازي مميز • مجاني", "Abu_Bakr_Ash-Shaatree_128kbps", 0xFF0277BD),
        QuranTvReciter("ajamy", "أحمد العجمي", "نبرة مؤثرة • مجاني", "Ahmed_ibn_Ali_al-Ajamy_128kbps_ketaballah.net", 0xFF37474F),
        QuranTvReciter("dossari", "ياسر الدوسري", "الحرم المكي • مجاني", "Yasser_Ad-Dussary_128kbps", 0xFF00838F),
        QuranTvReciter("qatami", "ناصر القطامي", "تلاوة ندية • مجاني", "Nasser_Alqatami_128kbps", 0xFF283593),
        QuranTvReciter("ayyoub", "محمد أيوب", "المسجد النبوي • مجاني", "Muhammad_Ayyoub_128kbps", 0xFF558B2F),
        QuranTvReciter("basfar", "عبد الله بصفر", "ترتيل واضح • مجاني", "Abdullah_Basfar_192kbps", 0xFF7B1FA2),
        QuranTvReciter("budair", "صلاح البدير", "المسجد النبوي • مجاني", "Salah_Al_Budair_128kbps", 0xFF455A64),
        QuranTvReciter("yassin", "سهل ياسين", "صوت هادئ • مجاني", "Sahl_Yassin_128kbps", 0xFF00695C),
        QuranTvReciter("qasim", "عبد المحسن القاسم", "المسجد النبوي • مجاني", "Muhsin_Al_Qasim_192kbps", 0xFF6D4C41),
        QuranTvReciter("qahtani", "خالد القحطاني", "تلاوة خاشعة • مجاني", "Khalid_Al_Qahtani_192kbps", 0xFFC62828),
        QuranTvReciter("jibreel", "محمد جبريل", "ترتيل مصري • مجاني", "Muhammad_Jibreel_128kbps", 0xFF3949AB)
    )

    val juzList: List<QuranTvJuz> = listOf(
        QuranTvJuz(1, "الأول", 1, 1),
        QuranTvJuz(2, "الثاني", 2, 142),
        QuranTvJuz(3, "الثالث", 2, 253),
        QuranTvJuz(4, "الرابع", 3, 93),
        QuranTvJuz(5, "الخامس", 4, 24),
        QuranTvJuz(6, "السادس", 4, 148),
        QuranTvJuz(7, "السابع", 5, 82),
        QuranTvJuz(8, "الثامن", 6, 111),
        QuranTvJuz(9, "التاسع", 7, 88),
        QuranTvJuz(10, "العاشر", 8, 41),
        QuranTvJuz(11, "الحادي عشر", 9, 93),
        QuranTvJuz(12, "الثاني عشر", 11, 6),
        QuranTvJuz(13, "الثالث عشر", 12, 53),
        QuranTvJuz(14, "الرابع عشر", 15, 1),
        QuranTvJuz(15, "الخامس عشر", 17, 1),
        QuranTvJuz(16, "السادس عشر", 18, 75),
        QuranTvJuz(17, "السابع عشر", 21, 1),
        QuranTvJuz(18, "الثامن عشر", 23, 1),
        QuranTvJuz(19, "التاسع عشر", 25, 21),
        QuranTvJuz(20, "العشرون", 27, 56),
        QuranTvJuz(21, "الحادي والعشرون", 29, 46),
        QuranTvJuz(22, "الثاني والعشرون", 33, 31),
        QuranTvJuz(23, "الثالث والعشرون", 36, 28),
        QuranTvJuz(24, "الرابع والعشرون", 39, 32),
        QuranTvJuz(25, "الخامس والعشرون", 41, 47),
        QuranTvJuz(26, "السادس والعشرون", 46, 1),
        QuranTvJuz(27, "السابع والعشرون", 51, 31),
        QuranTvJuz(28, "الثامن والعشرون", 58, 1),
        QuranTvJuz(29, "التاسع والعشرون", 67, 1),
        QuranTvJuz(30, "الثلاثون", 78, 1)
    )

    // ملف كبير من الخلفيات الطبيعية 8K عالية الجودة والمتحركة
    val backdrops: List<QuranTvBackdrop> = listOf(
        // 1. شلالات الوادي الأخضر 8K
        QuranTvBackdrop(
            id = "waterfall_mist",
            titleAr = "شلالات الوادي الأخضر",
            drawableRes = R.drawable.img_qtv_waterfall_1798755141018,
            effect = QuranTvNatureEffect.ANIMATED_WATERFALL_MIST,
            isLiveAnimatedLabel = "8K شلال حي",
            category = QuranTvBackdropCategory.WATERFALLS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "شلال جبلي عذب يتدفق في بحيرة فيروزية وسط رذاذ مائي متصاعد"
        ),
        // 2. الشفق القطبي الأسطوري 8K
        QuranTvBackdrop(
            id = "aurora_fjords",
            titleAr = "الشفق القطبي الأسطوري",
            drawableRes = R.drawable.img_qtv_aurora_1798755153954,
            effect = QuranTvNatureEffect.ANIMATED_AURORA_BOREALIS,
            isLiveAnimatedLabel = "8K شفق حي",
            category = QuranTvBackdropCategory.AURORA_SNOW,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "تموجات أورورا زمردية وأرجوانية مذهلة تنعكس على مياه الجليد"
        ),
        // 3. كثبان الصحراء الذهبية 8K
        QuranTvBackdrop(
            id = "desert_dunes",
            titleAr = "كثبان الصحراء وهلال الليل",
            drawableRes = R.drawable.img_qtv_desert_1798755166536,
            effect = QuranTvNatureEffect.ANIMATED_DESERT_SANDSTORM,
            isLiveAnimatedLabel = "8K رمال ذهبية",
            category = QuranTvBackdropCategory.DESERT_GOLD,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "كثبان رملية متموجة باللون الذهبي البديع تحت سماء مرصعة بالنجوم وهلال رقيق"
        ),
        // 4. أمطار السهول الاستوائية 8K
        QuranTvBackdrop(
            id = "rain_meadows",
            titleAr = "أمطار السهول الاستوائية",
            drawableRes = R.drawable.img_qtv_meadows_1798751985525,
            effect = QuranTvNatureEffect.ANIMATED_RAIN_FOREST,
            isLiveAnimatedLabel = "8K مطر حي",
            category = QuranTvBackdropCategory.WATERFALLS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "قطرات مطر ناعمة تهطل بانسيابية على سهول خضراء يانعة"
        ),
        // 5. ثلوج قمم الألب 8K
        QuranTvBackdrop(
            id = "snow_mountains",
            titleAr = "ثلوج قمم الجبال العالية",
            drawableRes = R.drawable.img_qtv_mountains_1798751984084,
            effect = QuranTvNatureEffect.ANIMATED_SNOW_PEAKS,
            isLiveAnimatedLabel = "8K ثلوج حية",
            category = QuranTvBackdropCategory.AURORA_SNOW,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "بلورات ثلج بيضاء تتساقط برقة فوق قمم الجبال الشاهقة"
        ),
        // 6. أعماق المجرة وسديم النجوم 8K
        QuranTvBackdrop(
            id = "stars_cosmos",
            titleAr = "أعماق المجرة وسديم النجوم",
            drawableRes = R.drawable.img_qtv_cosmos_1798751983179,
            effect = QuranTvNatureEffect.ANIMATED_STARFIELD_NIGHT,
            isLiveAnimatedLabel = "8K سديم وشهب",
            category = QuranTvBackdropCategory.SPACE_STARS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "سماء ليلية كونية مرصعة بالنجوم الوضاءة وشهب دورية متلألئة"
        ),
        // 7. أضواء ويراعات الربيع 8K
        QuranTvBackdrop(
            id = "fireflies_spring",
            titleAr = "أضواء ويراعات الربيع",
            drawableRes = R.drawable.img_qtv_meadows_1798751985525,
            effect = QuranTvNatureEffect.ANIMATED_SPRING_FIREFLIES,
            isLiveAnimatedLabel = "8K يراعات مضيئة",
            category = QuranTvBackdropCategory.FORESTS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "أضواء ذهبية متلألئة تهيم في سكون الطبيعة الربيعية الخلابة"
        ),
        // 8. أمواج المحيط الفيروزية 8K
        QuranTvBackdrop(
            id = "ocean_waves",
            titleAr = "أمواج المحيط الفيروزية",
            drawableRes = R.drawable.img_qtv_earth_1798751985036,
            effect = QuranTvNatureEffect.ANIMATED_OCEAN_WAVES,
            isLiveAnimatedLabel = "8K أمواج حية",
            category = QuranTvBackdropCategory.WATERFALLS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "حركة أمواج بحرية متتابعة مع شيمر فضي هادئ يبعث على الطمأنينة"
        ),
        // 9. سحب الغروب الذهبية 8K
        QuranTvBackdrop(
            id = "clouds_sky",
            titleAr = "سحب الغروب وشروق النور",
            drawableRes = R.drawable.img_qtv_clouds_1798751984668,
            effect = QuranTvNatureEffect.ANIMATED_SUNRISE_RAYS,
            isLiveAnimatedLabel = "8K أشعة النور",
            category = QuranTvBackdropCategory.SPACE_STARS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "سحب محلقة بحركة بطيئة مع أشعة شمسية ذهبية تنبثق بدفء"
        ),
        // 10. غابات الخريف وأوراق الذهب 8K
        QuranTvBackdrop(
            id = "autumn_forest",
            titleAr = "غابات الخريف الذهبية",
            drawableRes = R.drawable.img_qtv_waterfall_1798755141018,
            effect = QuranTvNatureEffect.ANIMATED_FALLING_LEAVES,
            isLiveAnimatedLabel = "8K أوراق متساقطة",
            category = QuranTvBackdropCategory.FORESTS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "تساقط أوراق ذهبية في حديقة خريفية مع نسيم عليل"
        ),
        // 11. نور الحرم المكي الشريف 8K
        QuranTvBackdrop(
            id = "kaaba_sanctuary",
            titleAr = "نور المسجد الحرام ومكة المكرمة",
            drawableRes = R.drawable.img_hero_mosque,
            effect = QuranTvNatureEffect.ANIMATED_SPRING_FIREFLIES,
            isLiveAnimatedLabel = "8K حرم مكي",
            category = QuranTvBackdropCategory.HARAMAIN,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "هيبة وسكينة المسجد الحرام بأنوار إيمانية مباركة"
        ),
        // 12. المسجد النبوي والأنوار المحمدية
        QuranTvBackdrop(
            id = "madinah_prophet",
            titleAr = "أنوار المسجد النبوي الشريف",
            drawableRes = R.drawable.img_hero_mosque,
            effect = QuranTvNatureEffect.ANIMATED_SUNRISE_RAYS,
            isLiveAnimatedLabel = "8K قباب ومآذن",
            category = QuranTvBackdropCategory.HARAMAIN,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "سكينة المدينة المنورة وجمال الروضة الشريفة"
        ),
        // 13. كوكب الأرض من الفضاء 8K
        QuranTvBackdrop(
            id = "earth_space",
            titleAr = "كوكب الأرض من الفضاء الخارجي",
            drawableRes = R.drawable.img_qtv_earth_1798751985036,
            effect = QuranTvNatureEffect.KEN_BURNS_PHOTO,
            isLiveAnimatedLabel = "8K دوران كوني",
            category = QuranTvBackdropCategory.SPACE_STARS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "عظمة خلق الله وتدبير الكون من مدار الأرض الأزرق"
        ),
        // 14. ليل الصحراء الصافية 8K
        QuranTvBackdrop(
            id = "desert_night",
            titleAr = "سكينة ليل الصحراء الصافية",
            drawableRes = R.drawable.img_qtv_desert_1798755166536,
            effect = QuranTvNatureEffect.ANIMATED_STARFIELD_NIGHT,
            isLiveAnimatedLabel = "8K نجوم ليلية",
            category = QuranTvBackdropCategory.DESERT_GOLD,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "صفاء الرمال وهدوء الليل تحت ضوء الهلال المنير"
        ),
        // 15. شفق القطب الشمالي والجليد 8K
        QuranTvBackdrop(
            id = "arctic_glacier",
            titleAr = "شفق القطب والبحيرات الجليدية",
            drawableRes = R.drawable.img_qtv_aurora_1798755153954,
            effect = QuranTvNatureEffect.ANIMATED_SNOW_PEAKS,
            isLiveAnimatedLabel = "8K ثلوج وشفق",
            category = QuranTvBackdropCategory.AURORA_SNOW,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "تساقط الثلج الرقيق مع انعكاسات الشفق القطبي المذهلة"
        ),
        // 16. واحة العمارة والزخرفة الإسلامية
        QuranTvBackdrop(
            id = "islamic_heritage",
            titleAr = "واحة العمارة والزخرفة الإسلامية",
            drawableRes = R.drawable.img_tv_banner,
            effect = QuranTvNatureEffect.KEN_BURNS_PHOTO,
            isLiveAnimatedLabel = "8K فن إسلامي",
            category = QuranTvBackdropCategory.HARAMAIN,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "جمال النقوش والزخارف الهندسية الإسلامية الأصيلة"
        ),
        // 17. روضة العلم والسكينة 8K
        QuranTvBackdrop(
            id = "library_serenity",
            titleAr = "روضة العلم والسكينة القرآني",
            drawableRes = R.drawable.img_library_banner,
            effect = QuranTvNatureEffect.ANIMATED_SPRING_FIREFLIES,
            isLiveAnimatedLabel = "8K سكينة علمية",
            category = QuranTvBackdropCategory.FORESTS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "جو من الهدوء والتدبر مع تلاوة آيات الذكر الحكيم"
        ),
        // 18. شلال الجبال العالية وضباب الفجر 8K
        QuranTvBackdrop(
            id = "mountains_mist",
            titleAr = "شلال الجبال العالية وضباب الفجر",
            drawableRes = R.drawable.img_qtv_waterfall_1798755141018,
            effect = QuranTvNatureEffect.ANIMATED_WATERFALL_MIST,
            isLiveAnimatedLabel = "8K رذاذ وضباب",
            category = QuranTvBackdropCategory.WATERFALLS,
            resolutionBadge = "8K Ultra HD",
            descriptionAr = "جريان الماء العذب وسط ضباب فجري نقي وأشعة الصباح"
        )
    )

    val fonts: List<QuranTvFontOption> = listOf(
        QuranTvFontOption("amiri", "خط الأميري المصحفي", "بِسْمِ اللَّهِ", AmiriFontFamily),
        QuranTvFontOption("scheherazade", "خط النسخ القرآني", "بِسْمِ اللَّهِ", ScheherazadeFontFamily),
        QuranTvFontOption("noto_naskh", "خط النسخ الصافي", "بِسْمِ اللَّهِ", NotoNaskhFontFamily),
        QuranTvFontOption("aref_ruqaa", "خط الرقعة", "بِسْمِ اللَّهِ", ArefRuqaaFontFamily),
        QuranTvFontOption("reem_kufi", "خط الكوفي الحديث", "بِسْمِ اللَّهِ", ReemKufiFontFamily),
        QuranTvFontOption("cairo", "خط القاهرة", "بِسْمِ اللَّهِ", CairoFontFamily),
        QuranTvFontOption("tajawal", "خط تجوال البسيط", "بِسْمِ اللَّهِ", TajawalFontFamily)
    )

    val colors: List<QuranTvColorOption> = listOf(
        QuranTvColorOption("white", "أبيض ناصع", 0xFFFFFFFF, 0xEC000000),
        QuranTvColorOption("gold", "ذهبي ملكي", 0xFFFFDF70, 0xEB1A1200),
        QuranTvColorOption("cream", "عاجي دافئ", 0xFFFFF4D2, 0xE60B1E16),
        QuranTvColorOption("emerald", "أخضر ناصع", 0xFFB8FFE2, 0xE6042218),
        QuranTvColorOption("sky", "أزرق سماوي", 0xFFC8EFFF, 0xE605192B),
        QuranTvColorOption("rose", "لؤلؤي وردي", 0xFFFFD8E6, 0xE6220812)
    )

    fun reciterById(id: String): QuranTvReciter =
        reciters.firstOrNull { it.id == id } ?: reciters.first()

    fun backdropById(id: String): QuranTvBackdrop =
        backdrops.firstOrNull { it.id == id } ?: backdrops.first()

    fun fontById(id: String): QuranTvFontOption =
        fonts.firstOrNull { it.id == id } ?: fonts.first()

    fun colorById(id: String): QuranTvColorOption =
        colors.firstOrNull { it.id == id } ?: colors.first()

    fun ayahAudioUrl(reciter: QuranTvReciter, surahNumber: Int, ayahNumber: Int): String {
        val s = surahNumber.coerceIn(1, 114).toString().padStart(3, '0')
        val a = ayahNumber.coerceAtLeast(1).toString().padStart(3, '0')
        return "https://everyayah.com/data/${reciter.everyAyahFolder}/$s$a.mp3"
    }

    fun juzForPosition(surahNumber: Int, ayahNumber: Int): Int {
        var current = 1
        for (juz in juzList) {
            if (surahNumber > juz.startSurah ||
                (surahNumber == juz.startSurah && ayahNumber >= juz.startAyah)
            ) {
                current = juz.number
            } else {
                break
            }
        }
        return current
    }
}
