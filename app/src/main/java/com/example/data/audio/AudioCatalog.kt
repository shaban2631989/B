package com.example.data.audio

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.quran.QuranIndex

enum class AudioCategory(val titleAr: String) {
    QURAN("القرآن الكريم"),
    RADIO("إذاعات مباشرة"),
    RUQYAH("الرقية الشرعية"),
    ADHKAR("الأذكار الصوتية"),
    DUA("الأدعية والابتهالات"),
    LECTURES("المحاضرات والخطب")
}

data class Reciter(
    val id: String,
    val nameAr: String,
    val styleAr: String,
    val baseUrl: String, // e.g., https://server8.mp3quran.net/afs/
    @DrawableRes val avatarDrawable: Int = R.drawable.img_sheikh_haramain_1798793957936
) {
    fun surahUrl(surahNumber: Int): String =
        "$baseUrl${String.format("%03d", surahNumber)}.mp3"
}

data class AudioTrack(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val reciterOrSourceAr: String,
    val category: AudioCategory,
    val streamUrl: String,
    val isLiveRadio: Boolean = false,
    val surahNumber: Int? = null
)

object AudioCatalog {
    val reciters: List<Reciter> = listOf(
        Reciter("alafasy", "مشاري راشد العفاسي", "حفص عن عاصم • مرتل", "https://server8.mp3quran.net/afs/", R.drawable.img_sheikh_haramain_1798793957936),
        Reciter("maher", "ماهر المعيقلي", "حفص عن عاصم • الحرم المكي", "https://server12.mp3quran.net/maher/", R.drawable.img_sheikh_haramain_1798793957936),
        Reciter("abdulbasit", "عبد الباسط عبد الصمد", "مرتل • تلاوة خاشعة", "https://server7.mp3quran.net/basit/", R.drawable.img_sheikh_azhar_1798793958103),
        Reciter("minshawi", "محمد صديق المنشاوي", "مرتل • صوت السماء", "https://server10.mp3quran.net/minsh/", R.drawable.img_sheikh_azhar_1798793958103),
        Reciter("ghamdi", "سعد الغامدي", "حفص عن عاصم • مرتل", "https://server7.mp3quran.net/s_gmd/", R.drawable.img_sheikh_haramain_1798793957936),
        Reciter("dosari", "ياسر الدوسري", "حفص عن عاصم • الحرم المكي", "https://server11.mp3quran.net/yasser/", R.drawable.img_sheikh_haramain_1798793957936)
    )

    fun reciterById(id: String): Reciter = reciters.firstOrNull { it.id == id } ?: reciters.first()

    fun surahTrack(reciter: Reciter, surahNumber: Int): AudioTrack {
        val meta = QuranIndex.byNumber(surahNumber)
        return AudioTrack(
            id = "quran_${reciter.id}_$surahNumber",
            titleAr = "سورة ${meta.nameAr}",
            subtitleAr = "${meta.revelationTypeAr} • ${meta.ayahCount} آية",
            reciterOrSourceAr = reciter.nameAr,
            category = AudioCategory.QURAN,
            streamUrl = reciter.surahUrl(surahNumber),
            isLiveRadio = false,
            surahNumber = surahNumber
        )
    }

    enum class RadioRegion(val titleAr: String) {
        ALL("الكل"),
        ISLAMIC_ARAB_CHANNELS("القنوات الإسلامية والقرآنية"),
        GULF("السعودية والخليج"),
        EGYPT_LEVANT("مصر والشام والعراق"),
        MAGHREB_AFRICA("المغرب العربي وإفريقيا"),
        INTERNATIONAL("إذاعات عالمية ودولية"),
        RECITERS_TOPICS("إذاعات القراء والتفسير")
    }

    data class WorldRadioStation(
        val track: AudioTrack,
        val countryAr: String,
        val region: RadioRegion
    )

    val worldRadioStations: List<WorldRadioStation> = listOf(
        // القنوات القرآنية والإسلامية العربية (٣٠ قناة متكاملة)
        WorldRadioStation(
            AudioTrack("ch_misr_quran", "مصر قرآن كريم", "تلاوات عمالقة القراء المصريين وبث متواصل", "مصر • قنوات القرآن", AudioCategory.RADIO, "https://stream.radiojar.com/8s5u5tpdtwzuv", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_quran_makkah", "القرآن الكريم السعودية", "بث مباشر من المسجد الحرام بمكة المكرمة", "السعودية • قنوات القرآن", AudioCategory.RADIO, "https://stream.radiojar.com/0tpy1h0kxtzuv", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_qatar_quran", "قطر للقرآن الكريم", "بث مباشر لتلاوات القرآن الكريم من الدوحة", "قطر • قنوات القرآن", AudioCategory.RADIO, "https://backup.qurango.net/radio/yasser_aldosari", true),
            "قطر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_majd_quran", "المجد للقرآن الكريم", "تلاوات متواصلة بأعذب الأصوات ٢٤ ساعة", "شبكة المجد", AudioCategory.RADIO, "https://backup.qurango.net/radio/tarateel", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alafasy_tv_audio", "العفاسي للقرآن الكريم", "تلاوات الشيخ مشاري راشد العفاسي والأناشيد", "الكويت • قنوات القرآن", AudioCategory.RADIO, "https://backup.qurango.net/radio/mishary_alafasi", true),
            "الكويت", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alfath_quran", "الفتح للقرآن الكريم", "ختمات مرتلة ومجودة على مدار اليوم", "القنوات القرآنية", AudioCategory.RADIO, "https://backup.qurango.net/radio/mahmoud_khalil_alhussary", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_sunnah_madinah", "السنة النبوية", "بث مباشر من المسجد النبوي والأحاديث الصحيحة", "الحرمين الشريفين", AudioCategory.RADIO, "https://backup.qurango.net/radio/fi_zilal_alsiyra", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alnas", "الناس", "القرآن الكريم والتلاوات المصرية وبرامج الفتوى", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alnada_audio", "الندى", "دروس القرآن والسنة والبرامج الدعوية", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/fares_abbad", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alrahma", "الرحمة", "دروس العلماء والرقية والقرآن الكريم", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/roqiah", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_nasaem_alrahma", "نسائم الرحمة", "مختارات من التلاوات والدروس الإيمانية", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/sakeenah", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_azhari", "أزهري", "دروس وعلوم الأزهر الشريف الوسطية", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi_mojawwad", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alresalah", "الرسالة", "برامج إيمانية وأسرية ومحاضرات دعوية", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/athkar_sabah", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_makkah_channel", "مكة", "برامج وخطب ومختارات من البلد الحرام", "السعودية • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdulrahman_alsudaes", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alhuda", "الهدى", "التعريف بالإسلام والقرآن والعلوم الشرعية", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_english_basit", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alhamd", "قناة الحمد", "برامج إسلامية ودروس علمية وتلاوات عطرة", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/ahmad_alajmy", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_zad_audio", "زاد العلمية (ذاد)", "أكاديمية زاد للعلوم الشرعية والفقه الميسر", "السعودية • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/idrees_abkr", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_iqraa_islamic", "اقرأ", "تلاوات وبرامج أسرية ودعوية عربية", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/maher", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_majd_general", "المجد العامة", "برامج إسلامية وأسرية وثقافية هادفة", "شبكة المجد", AudioCategory.RADIO, "https://backup.qurango.net/radio/saad_alghamdi", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_majd_ilmiya", "المجد العلمية", "دروس العقيدة والفقه والتفسير والعلوم الشرعية", "شبكة المجد", AudioCategory.RADIO, "https://backup.qurango.net/radio/salma", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_majd_hadith", "المجد للحديث النبوي", "السنة النبوية وعلوم الحديث والأذكار", "شبكة المجد", AudioCategory.RADIO, "https://backup.qurango.net/radio/mukhtasartafsir", true),
            "السعودية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alfath_sunnah", "الفتح للسنة النبوية", "شروح الأحاديث الصحيحة والسيرة النبوية", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/mustafa_ismail", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_seha_jamal", "الصحة والجمال (برامج دينية واجتماعية)", "برامج دينية واجتماعية وتوعوية للأسرة", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/athkar_masa", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alfajr", "الفجر", "تلاوات قرآنية وبرامج دينية متواصلة", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/nasser_alqatami", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_taiba", "طيبة", "دروس العلم وبرامج التزكية والثقافة الإسلامية", "السودان • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/alfateh_alzubair", true),
            "السودان", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_irth_nabawi_audio", "إرث النبوة", "السيرة النبوية وتزكية النفس والأذكار", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/mohammed_ayyub", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alnoor", "النور", "تلاوات مباركة وبرامج إسلامية متنوعة", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/bandar_balilah", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_aliman", "الإيمان", "دروس التفسير والفقه والوعظ الديني", "القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/khaled_alqahtani", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_wesal", "وصال", "برامج العقيدة والسنة والتوعية الشرعية", "القنوات الإسلامية السنية", AudioCategory.RADIO, "https://backup.qurango.net/radio/saud_alshuraim", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_safa", "صفا", "البرامج العلمية والحوارية ونصرة السنة", "القنوات الإسلامية السنية", AudioCategory.RADIO, "https://backup.qurango.net/radio/ahmad_alajmy", true),
            "عربية", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),
        WorldRadioStation(
            AudioTrack("ch_alhekma", "الحكمة", "دروس العلماء والفتاوى والتفسير والرقية", "مصر • القنوات الإسلامية", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdullah_basfer", true),
            "مصر", RadioRegion.ISLAMIC_ARAB_CHANNELS
        ),

        // السعودية والخليج
        WorldRadioStation(
            AudioTrack("radio_saudi_makkah", "إذاعة القرآن الكريم - السعودية (مكة المكرمة)", "البث الرسمي من المملكة العربية السعودية", "السعودية", AudioCategory.RADIO, "https://stream.radiojar.com/0tpy1h0kxtzuv", true),
            "السعودية", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_nida_islam", "إذاعة نداء الإسلام - مكة المكرمة", "بث من المسجد الحرام بمكة", "السعودية", AudioCategory.RADIO, "https://backup.qurango.net/radio/tarateel", true),
            "السعودية", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_kuwait", "إذاعة القرآن الكريم - دولة الكويت", "دولة الكويت • بث متواصل ٢٤ ساعة", "الكويت", AudioCategory.RADIO, "https://backup.qurango.net/radio/mishary_alafasi", true),
            "الكويت", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_uae_abudhabi", "إذاعة القرآن الكريم - أبوظبي (الإمارات)", "دولة الإمارات العربية المتحدة", "الإمارات", AudioCategory.RADIO, "https://backup.qurango.net/radio/maher", true),
            "الإمارات", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_sharjah", "إذاعة القرآن الكريم - الشارقة", "إمارة الشارقة • الإمارات", "الإمارات", AudioCategory.RADIO, "https://backup.qurango.net/radio/saad_alghamdi", true),
            "الإمارات", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_qatar", "إذاعة القرآن الكريم - الدوحة (قطر)", "دولة قطر • بث قرآني متواصل", "قطر", AudioCategory.RADIO, "https://backup.qurango.net/radio/yasser_aldosari", true),
            "قطر", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_bahrain", "إذاعة القرآن الكريم - المنامة (البحرين)", "مملكة البحرين • تلاوات خاشعة", "البحرين", AudioCategory.RADIO, "https://backup.qurango.net/radio/nasser_alqatami", true),
            "البحرين", RadioRegion.GULF
        ),
        WorldRadioStation(
            AudioTrack("radio_oman", "إذاعة القرآن الكريم - مسقط (سلطنة عمان)", "سلطنة عُمان • تلاوات على مدار الساعة", "عُمان", AudioCategory.RADIO, "https://backup.qurango.net/radio/ahmad_alajmy", true),
            "عُمان", RadioRegion.GULF
        ),

        // مصر والشام والعراق واليمن
        WorldRadioStation(
            AudioTrack("radio_cairo", "إذاعة القرآن الكريم - القاهرة (مصر)", "البث التاريخي العريق من القاهرة", "مصر", AudioCategory.RADIO, "https://stream.radiojar.com/8s5u5tpdtwzuv", true),
            "مصر", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_palestine_nablus", "إذاعة القرآن الكريم - نابلس (فلسطين)", "فلسطين المباركة • بث مباشر ٢٤/٧", "فلسطين", AudioCategory.RADIO, "https://backup.qurango.net/radio/mahmoud_khalil_alhussary_mojawwad", true),
            "فلسطين", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_aqsa_quds", "إذاعة القرآن الكريم - القدس الشريف", "فلسطين • تلاوات ودروس من بيت المقدس", "فلسطين", AudioCategory.RADIO, "https://backup.qurango.net/radio/fares_abbad", true),
            "فلسطين", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_jordan", "إذاعة القرآن الكريم - عمّان (الأردن)", "المملكة الأردنية الهاشمية", "الأردن", AudioCategory.RADIO, "https://backup.qurango.net/radio/idrees_abkr", true),
            "الأردن", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_lebanon", "إذاعة القرآن الكريم - بيروت (لبنان)", "الجمهورية اللبنانية • بث مباشر", "لبنان", AudioCategory.RADIO, "https://backup.qurango.net/radio/khaled_alqahtani", true),
            "لبنان", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_syria", "إذاعة القرآن الكريم - دمشق (سوريا)", "تلاوات شامية خاشعة", "سوريا", AudioCategory.RADIO, "https://backup.qurango.net/radio/bandar_balilah", true),
            "سوريا", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_iraq", "إذاعة القرآن الكريم - بغداد (العراق)", "تلاوات مباركة ومرتلة", "العراق", AudioCategory.RADIO, "https://backup.qurango.net/radio/mustafa_ismail", true),
            "العراق", RadioRegion.EGYPT_LEVANT
        ),
        WorldRadioStation(
            AudioTrack("radio_yemen", "إذاعة القرآن الكريم - اليمن", "الجمهورية اليمنية • تلاوات مختارة", "اليمن", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdullah_basfer", true),
            "اليمن", RadioRegion.EGYPT_LEVANT
        ),

        // المغرب العربي وإفريقيا
        WorldRadioStation(
            AudioTrack("radio_morocco", "إذاعة محمد السادس للقرآن الكريم - المغرب", "المملكة المغربية • برواية ورش عن نافع", "المغرب", AudioCategory.RADIO, "https://backup.qurango.net/radio/omar_alqazabri_warsh", true),
            "المغرب", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_algeria", "إذاعة القرآن الكريم - الجزائر", "الجزائر • تلاوات برواية ورش", "الجزائر", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdulbasit_abdulsamad_warsh", true),
            "الجزائر", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_tunisia", "إذاعة الزيتونة للقرآن الكريم - تونس", "تونس • برواية قالون عن نافع", "تونس", AudioCategory.RADIO, "https://backup.qurango.net/radio/ali_alhuthaifi_qalon", true),
            "تونس", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_libya", "إذاعة القرآن الكريم - طرابلس (ليبيا)", "ليبيا • رواية قالون وحفص", "ليبيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/addokali_mohammad_alalim", true),
            "ليبيا", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_sudan", "إذاعة القرآن الكريم - الخرطوم (السودان)", "السودان • برواية الدوري عن أبي عمرو", "السودان", AudioCategory.RADIO, "https://backup.qurango.net/radio/alfateh_alzubair", true),
            "السودان", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_mauritania", "إذاعة القرآن الكريم - نواكشوط (موريتانيا)", "موريتانيا • المحاظر الشنقيطية", "موريتانيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/aloyoon_alkoshi", true),
            "موريتانيا", RadioRegion.MAGHREB_AFRICA
        ),
        WorldRadioStation(
            AudioTrack("radio_somalia", "إذاعة القرآن الكريم - مقديشو (الصومال)", "الصومال • بث مباشر", "الصومال", AudioCategory.RADIO, "https://backup.qurango.net/radio/mohammed_ayyub", true),
            "الصومال", RadioRegion.MAGHREB_AFRICA
        ),

        // إذاعات عالمية ودولية
        WorldRadioStation(
            AudioTrack("radio_turkey", "إذاعة القرآن الكريم - تركيا (إسطنبول)", "تركيا • بث قرآني دولي ٢٤/٧", "تركيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_turkish", true),
            "تركيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_indonesia", "إذاعة القرآن الكريم - جاكرتا (إندونيسيا)", "إندونيسيا • تلاوات عالمية", "إندونيسيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/hani_arrifai", true),
            "إندونيسيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_malaysia", "إذاعة القرآن الكريم - كوالالمبور (ماليزيا)", "ماليزيا • بث مباشر", "ماليزيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/tawfeeq_assayegh", true),
            "ماليزيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_pakistan", "إذاعة القرآن الكريم - إسلام آباد (باكستان)", "باكستان • تلاوات وترجمات", "باكستان", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_urdu_basit", true),
            "باكستان", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_uk", "إذاعة القرآن الكريم - لندن (بريطانيا)", "المملكة المتحدة • القرآن مع الترجمة الإنجليزية", "بريطانيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_english_basit", true),
            "بريطانيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_france", "إذاعة القرآن الكريم - باريس (فرنسا)", "فرنسا • القرآن مع الترجمة الفرنسية", "فرنسا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_french", true),
            "فرنسا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_usa", "إذاعة القرآن الكريم - الولايات المتحدة", "أمريكا • بث ٢٤ ساعة باللغة العربية والإنجليزية", "أمريكا", AudioCategory.RADIO, "https://backup.qurango.net/radio/saud_alshuraim", true),
            "أمريكا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_canada", "إذاعة القرآن الكريم - كندا", "كندا • بث قرآني متواصل", "كندا", AudioCategory.RADIO, "https://backup.qurango.net/radio/mishary_alafasi", true),
            "كندا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_germany", "إذاعة القرآن الكريم - ألمانيا", "ألمانيا • القرآن مع الترجمة الألمانية", "ألمانيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_german", true),
            "ألمانيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_spain", "إذاعة القرآن الكريم - إسبانيا", "إسبانيا • القرآن مع الترجمة الإسبانية", "إسبانيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_spanish_afs", true),
            "إسبانيا", RadioRegion.INTERNATIONAL
        ),
        WorldRadioStation(
            AudioTrack("radio_russia", "إذاعة القرآن الكريم - موسكو (روسيا)", "روسيا • القرآن مع الترجمة الروسية", "روسيا", AudioCategory.RADIO, "https://backup.qurango.net/radio/translation_quran_Russia", true),
            "روسيا", RadioRegion.INTERNATIONAL
        ),

        // إذاعات كبار القراء والتفسير
        WorldRadioStation(
            AudioTrack("radio_tarteel", "إذاعة تراتيل قصيرة متميزة", "آيات عطرة متواصلة ٢٤/٧", "إذاعة التراتيل", AudioCategory.RADIO, "https://backup.qurango.net/radio/tarateel", true),
            "عالمية", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_afasy", "إذاعة الشيخ مشاري راشد العفاسي", "تلاوات مختارة متواصلة", "قراء عالميون", AudioCategory.RADIO, "https://backup.qurango.net/radio/mishary_alafasi", true),
            "الكويت", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_maher", "إذاعة الشيخ ماهر المعيقلي", "تلاوات الحرم المكي", "قراء الحرمين", AudioCategory.RADIO, "https://backup.qurango.net/radio/maher", true),
            "السعودية", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_sudais", "إذاعة الشيخ عبد الرحمن السديس", "إمام وخطيب المسجد الحرام", "قراء الحرمين", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdulrahman_alsudaes", true),
            "السعودية", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_minshawi", "إذاعة الشيخ محمد صديق المنشاوي", "تلاوات خاشعة مجودة", "قراء مصر", AudioCategory.RADIO, "https://backup.qurango.net/radio/mohammed_siddiq_alminshawi_mojawwad", true),
            "مصر", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_basit", "إذاعة الشيخ عبد الباسط عبد الصمد", "روائع التلاوة المجودة والمرتلة", "قراء مصر", AudioCategory.RADIO, "https://backup.qurango.net/radio/abdulbasit_abdulsamad_mojawwad", true),
            "مصر", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_hosary", "إذاعة الشيخ محمود خليل الحصري", "المصحف المرتل المتقن", "قراء مصر", AudioCategory.RADIO, "https://backup.qurango.net/radio/mahmoud_khalil_alhussary", true),
            "مصر", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_hazza", "إذاعة القارئ هزاع البلوشي", "تلاوات هادئة خاشعة", "قراء الخليج", AudioCategory.RADIO, "https://backup.qurango.net/radio/hazza_albalushi", true),
            "عُمان", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_ruqyah", "إذاعة الرقية الشرعية ٢٤/٧", "آيات السكينة والشفاء والتحصين", "إذاعات نوعية", AudioCategory.RADIO, "https://backup.qurango.net/radio/roqiah", true),
            "عالمية", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_tafseer", "إذاعة التفسير المختصر", "تدبر وفهم آيات الذكر الحكيم", "إذاعات التفسير", AudioCategory.RADIO, "https://backup.qurango.net/radio/mukhtasartafsir", true),
            "عالمية", RadioRegion.RECITERS_TOPICS
        ),
        WorldRadioStation(
            AudioTrack("radio_seerah", "إذاعة السيرة النبوية", "في رحاب سيرة المصطفى ﷺ", "إذاعات السيرة", AudioCategory.RADIO, "https://backup.qurango.net/radio/fi_zilal_alsiyra", true),
            "عالمية", RadioRegion.RECITERS_TOPICS
        )
    )

    val radioStations: List<AudioTrack>
        get() = worldRadioStations.map { it.track }

    suspend fun fetchExtendedWorldRadios(): List<WorldRadioStation> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                val client = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(12, java.util.concurrent.TimeUnit.SECONDS)
                    .build()
                val req = okhttp3.Request.Builder()
                    .url("https://mp3quran.net/api/v3/radios?language=ar")
                    .build()
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext emptyList()
                    val json = org.json.JSONObject(resp.body?.string().orEmpty())
                    val arr = json.optJSONArray("radios") ?: return@withContext emptyList()
                    val fetched = mutableListOf<WorldRadioStation>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val id = obj.optInt("id", i)
                        val name = obj.optString("name", "").trim()
                        var url = obj.optString("url", "").trim()
                        if (name.isBlank() || url.isBlank()) continue
                        if (ShiaChannelFilter.isExcluded(name, url)) continue
                        if (url.startsWith("http://")) {
                            url = "https://" + url.removePrefix("http://")
                        }
                        val region = when {
                            name.contains("ترجمة") || name.contains("عالم") || name.contains("لندن") || name.contains("تركيا") ->
                                RadioRegion.INTERNATIONAL
                            name.contains("مصر") || name.contains("القاهرة") || name.contains("المنشاوي") || name.contains("الحصري") || name.contains("عبد الباسط") ->
                                RadioRegion.RECITERS_TOPICS
                            else -> RadioRegion.RECITERS_TOPICS
                        }
                        fetched.add(
                            WorldRadioStation(
                                track = AudioTrack(
                                    id = "mp3q_radio_$id",
                                    titleAr = name,
                                    subtitleAr = "بث مباشر عالمي • إذاعة القرآن الكريم",
                                    reciterOrSourceAr = "شبكة إذاعات القرآن العالمية",
                                    category = AudioCategory.RADIO,
                                    streamUrl = url,
                                    isLiveRadio = true
                                ),
                                countryAr = "عالمية",
                                region = region
                            )
                        )
                    }
                    fetched
                }
            } catch (_: Exception) {
                emptyList()
            }
        }

    val curatedLibrary: List<AudioTrack> = listOf(
        // Ruqyah
        AudioTrack(
            "ruqyah_baqarah", "سورة البقرة كاملة (للتحصين والبركة)", "الرقية الشرعية • مشاري العفاسي",
            "مشاري راشد العفاسي", AudioCategory.RUQYAH, "https://server8.mp3quran.net/afs/002.mp3", surahNumber = 2
        ),
        AudioTrack(
            "ruqyah_fatihah", "سورة الفاتحة (الشافية)", "الرقية الشرعية • ماهر المعيقلي",
            "ماهر المعيقلي", AudioCategory.RUQYAH, "https://server12.mp3quran.net/maher/001.mp3", surahNumber = 1
        ),
        AudioTrack(
            "ruqyah_ikhlas_muawidhat", "سورة الإخلاص - التحصين", "الرقية الشرعية • ياسر الدوسري",
            "ياسر الدوسري", AudioCategory.RUQYAH, "https://server11.mp3quran.net/yasser/112.mp3", surahNumber = 112
        ),
        AudioTrack(
            "ruqyah_falaq", "سورة الفلق - الاستعاذة", "الرقية الشرعية • سعد الغامدي",
            "سعد الغامدي", AudioCategory.RUQYAH, "https://server7.mp3quran.net/s_gmd/113.mp3", surahNumber = 113
        ),
        AudioTrack(
            "ruqyah_nas", "سورة الناس - الحفظ", "الرقية الشرعية • عبد الباسط",
            "عبد الباسط عبد الصمد", AudioCategory.RUQYAH, "https://server7.mp3quran.net/basit/114.mp3", surahNumber = 114
        ),
        // Adhkar Audio Streams
        AudioTrack(
            "adhkar_morning_radio", "أذكار الصباح الصوتية المتواصلة", "مشاري العفاسي ونخبة من القراء",
            "صوتيات الأذكار", AudioCategory.ADHKAR, "https://backup.qurango.net/radio/athkar_sabah", isLiveRadio = true
        ),
        AudioTrack(
            "adhkar_evening_radio", "أذكار المساء الصوتية المتواصلة", "طمأنينة وسكينة المساء",
            "صوتيات الأذكار", AudioCategory.ADHKAR, "https://backup.qurango.net/radio/athkar_masa", isLiveRadio = true
        ),
        AudioTrack(
            "adhkar_mulk", "سورة الملك (المانعة قبل النوم)", "أذكار النوم • ماهر المعيقلي",
            "ماهر المعيقلي", AudioCategory.ADHKAR, "https://server12.mp3quran.net/maher/067.mp3", surahNumber = 67
        ),
        AudioTrack(
            "adhkar_kahf", "سورة الكهف (نور يوم الجمعة)", "مشاري راشد العفاسي",
            "مشاري راشد العفاسي", AudioCategory.ADHKAR, "https://server8.mp3quran.net/afs/018.mp3", surahNumber = 18
        ),
        // Duas & Khushu'
        AudioTrack(
            "dua_radio_khushu", "تلاوات خاشعة تريح القلب", "إذاعة مختارات الخشوع",
            "مكتبة الخشوع", AudioCategory.DUA, "https://backup.qurango.net/radio/salma", isLiveRadio = true
        ),
        AudioTrack(
            "dua_yasin", "سورة يس (تلاوة ندية)", "محمد صديق المنشاوي",
            "محمد صديق المنشاوي", AudioCategory.DUA, "https://server10.mp3quran.net/minsh/036.mp3", surahNumber = 36
        ),
        AudioTrack(
            "dua_rahman", "سورة الرحمن (عروس القرآن)", "عبد الباسط عبد الصمد",
            "عبد الباسط عبد الصمد", AudioCategory.DUA, "https://server7.mp3quran.net/basit/055.mp3", surahNumber = 55
        ),
        AudioTrack(
            "dua_waqiah", "سورة الواقعة (البركة والرزق)", "سعد الغامدي",
            "سعد الغامدي", AudioCategory.DUA, "https://server7.mp3quran.net/s_gmd/056.mp3", surahNumber = 56
        ),
        AudioTrack(
            "dua_maryam", "سورة مريم (خشوع وتأمل)", "ياسر الدوسري",
            "ياسر الدوسري", AudioCategory.DUA, "https://server11.mp3quran.net/yasser/019.mp3", surahNumber = 19
        ),
        AudioTrack(
            "dua_yusuf", "سورة يوسف (أحسن القصص)", "مشاري راشد العفاسي",
            "مشاري راشد العفاسي", AudioCategory.DUA, "https://server8.mp3quran.net/afs/012.mp3", surahNumber = 12
        ),
        AudioTrack(
            "dua_takbirat", "إذاعة آيات السكينة والانشراح", "مقاطع إيمانية هادئة",
            "مكتبة السكينة", AudioCategory.DUA, "https://backup.qurango.net/radio/sakeenah", isLiveRadio = true
        )
    )
}
