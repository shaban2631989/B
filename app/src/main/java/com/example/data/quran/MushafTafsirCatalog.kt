package com.example.data.quran

import org.json.JSONArray
import org.json.JSONObject

data class MushafEdition(
    val id: String,
    val nameAr: String,
    val descriptionAr: String,
    val apiIdentifier: String,
    val cacheBucket: Int
)

enum class MushafLayoutStyle(val titleAr: String) {
    AYAH_BY_AYAH("آية بآية مع التفسير"),
    CONTINUOUS_PAGE("صفحة مصحف متصلة")
}

data class TafsirEdition(
    val id: String,
    val nameAr: String,
    val authorAr: String,
    val apiIdentifier: String,
    val cacheBucket: Int
)

enum class WordMeaningsStyle(val titleAr: String, val descAr: String) {
    SIRAJ("غريب القرآن ومعاني الكلمات", "شرح الألفاظ القرآنية الصعبة أثناء القراءة"),
    CONCISE("مختصر معاني المفردات", "معانٍ لغوية موجزة وميسرة للكلمات")
}

data class PdfMushafEdition(
    val id: String,
    val titleAr: String,
    val uriString: String,
    val totalPages: Int,
    val lastPage: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)

data class WordMeaningEntry(
    val wordAr: String,
    val meaningAr: String
)

object MushafTafsirCatalog {

    val mushafEditions: List<MushafEdition> = listOf(
        MushafEdition(
            id = "uthmani",
            nameAr = "مصحف المدينة العثماني",
            descriptionAr = "الرسم العثماني الكامل بالتشكيل (رواية حفص)",
            apiIdentifier = "quran-uthmani",
            cacheBucket = 0
        ),
        MushafEdition(
            id = "simple",
            nameAr = "المصحف الإملائي بالتشكيل",
            descriptionAr = "رسم إملائي حديث واضح التشكيل",
            apiIdentifier = "quran-simple",
            cacheBucket = 1000
        ),
        MushafEdition(
            id = "clean",
            nameAr = "المصحف المبسط بدون تشكيل",
            descriptionAr = "خط صافٍ سهل القراءة والبحث بدون حركات",
            apiIdentifier = "quran-simple-clean",
            cacheBucket = 2000
        ),
        MushafEdition(
            id = "uthmani_min",
            nameAr = "العثماني الميسّر",
            descriptionAr = "رسم عثماني مخفف لعلامات الوقف والتجويد",
            apiIdentifier = "quran-uthmani-min",
            cacheBucket = 3000
        )
    )

    val tafsirEditions: List<TafsirEdition> = listOf(
        TafsirEdition(
            id = "ar.muyassar",
            nameAr = "التفسير الميسر",
            authorAr = "مجمع الملك فهد لطباعة المصحف الشريف",
            apiIdentifier = "ar.muyassar",
            cacheBucket = 10000
        ),
        TafsirEdition(
            id = "ar.jalalayn",
            nameAr = "تفسير الجلالين",
            authorAr = "جلال الدين المحلي وجلال الدين السيوطي",
            apiIdentifier = "ar.jalalayn",
            cacheBucket = 11000
        ),
        TafsirEdition(
            id = "ar.qurtubi",
            nameAr = "تفسير القرطبي",
            authorAr = "الجامع لأحكام القرآن",
            apiIdentifier = "ar.qurtubi",
            cacheBucket = 12000
        ),
        TafsirEdition(
            id = "ar.waseet",
            nameAr = "التفسير الوسيط",
            authorAr = "د. محمد سيد طنطاوي",
            apiIdentifier = "ar.waseet",
            cacheBucket = 13000
        )
    )

    fun mushafById(id: String): MushafEdition =
        mushafEditions.firstOrNull { it.id == id } ?: mushafEditions.first()

    fun tafsirById(id: String): TafsirEdition =
        tafsirEditions.firstOrNull { it.id == id } ?: tafsirEditions.first()

    fun encodePdfList(list: List<PdfMushafEdition>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.titleAr)
                put("uri", item.uriString)
                put("totalPages", item.totalPages)
                put("lastPage", item.lastPage)
                put("addedAt", item.addedAt)
            })
        }
        return arr.toString()
    }

    fun decodePdfList(raw: String): List<PdfMushafEdition> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PdfMushafEdition(
                            id = obj.getString("id"),
                            titleAr = obj.getString("title"),
                            uriString = obj.getString("uri"),
                            totalPages = obj.optInt("totalPages", 1),
                            lastPage = obj.optInt("lastPage", 0),
                            addedAt = obj.optLong("addedAt", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    // Bundled offline Tafsir fallback for core bundled surahs
    val bundledTafsir: Map<Int, Map<Int, String>> = mapOf(
        1 to mapOf(
            1 to "أبتدئ قراءة القرآن باسم الله مستعيناً به، الله هو الإله المعبود بحق، الرحمن ذو الرحمة الواسعة، الرحيم بعباده المؤمنين.",
            2 to "الثناء التام والكمال لله وحده ربّ الخلائق جميعاً ومربيهم بنعمه.",
            3 to "الرحمن الذي وسعت رحمته كل شيء، الرحيم بالمؤمنين يوم القيامة.",
            4 to "المالك المتصرف وحده في يوم الحساب والجزاء.",
            5 to "نخصّك وحدك بالعبادة والطاعة، ونطلب منك وحدك العون والتوفيق في كل أمورنا.",
            6 to "دلّنا وأرشدنا وثبّتنا على الطريق الواضح الموصل إلى رضاك وجنتك.",
            7 to "طريق الذين أنعمت عليهم بالهداية من النبيين والصديقين، غير طريق من علم الحق وتركه ومن تاه عن الحق بجهله."
        ),
        112 to mapOf(
            1 to "قل يا محمد للناس: هو الله الواحد الأحد المتفرّد بالألوهية والكمال الذي لا شريك له.",
            2 to "الله المقصود في كل الحوائج، الكامل في غناه عن خلقه وافتقار الخلق إليه.",
            3 to "لم يكن له ولد، ولم يولد من أب أو أم؛ لتنزّهه عن المشابهة والحاجة.",
            4 to "ولم يكن له مثيل ولا نظير ولا مكافئ في ذاته أو أسمائه أو صفاته أو أفعاله."
        ),
        113 to mapOf(
            1 to "قل أعتصم وأتحصّن برب الصبح الذي يفلقه بنوره عن ظلمة الليل.",
            2 to "من أذى وشر جميع المخلوقات من إنس وجن ودواب.",
            3 to "ومن شر الليل إذا أقبل بظلامه الشديد وما ينتشر فيه من الشرور.",
            4 to "ومن شر الساحرات اللاتي ينفخن في العقد السحرية لإيذاء الناس.",
            5 to "ومن شر الحاسد الذي يتمنى زوال النعمة عن غيره إذا أظهر حسده."
        ),
        114 to mapOf(
            1 to "قل ألتجئ وأعتصم برب الناس خالقهم ومربيهم.",
            2 to "ملك الناس المتصرف في شؤونهم جميعاً.",
            3 to "إله الناس ومعبودهم الحق الذي لا معبود بحق سواه.",
            4 to "من شر الشيطان الذي يلقي الوساوس في القلب ثم يتوارى ويخنس عند ذكر الله.",
            5 to "الذي يبث الشكوك والشرور في قلوب الناس وصدورهم.",
            6 to "من شياطين الجن وشياطين الإنس على حد سواء."
        )
    )
}

object QuranWordMeaningsCatalog {

    private val diacriticsRegex = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
    private val nonArabicLettersRegex = Regex("[^\\u0621-\\u064A\\s]")

    private val dictionary: Map<String, String> = mapOf(
        "الرحمن" to "ذو الرحمة الواسعة الشاملة لجميع الخلائق",
        "الرحيم" to "الموصل رحمته الخاصة لعباده المؤمنين",
        "الحمد" to "الثناء على الله بصفات كماله ونعمه",
        "رب" to "المالك المصلح المدبر لشؤون الخلق",
        "العالمين" to "كل ما سوى الله من المخلوقات",
        "مالك" to "المتصرف تصرف الملك المطلق",
        "الدين" to "يوم الحساب والجزاء",
        "نعبد" to "نتذلل ونخضع لك بالطاعة وحدك",
        "نستعين" to "نطلب منك العون والتأييد",
        "اهدنا" to "أرشدنا ووفقنا وثبتنا",
        "الصراط" to "الطريق الواضح المستقيم",
        "المستقيم" to "الذي لا اعوجاج فيه وهو الإسلام",
        "المغضوب" to "من عرفوا الحق واستكبروا عن اتباعه",
        "الضالين" to "التائهين عن الحق على غير هدى",
        "احد" to "الواحد المتفرد الذي لا شريك له",
        "الصمد" to "السيد المقصود في الحوائج الذي لا جوف له",
        "يلد" to "يتخذ ولداً",
        "يولد" to "يخرج من أصل قبله",
        "كفوا" to "مكافئاً ونظيراً ومثيلاً",
        "اعوذ" to "ألتجئ وأعتصم وأتحصن",
        "الفلق" to "الصبح الذي ينفلق عنه الليل",
        "غاسق" to "الليل حين يشتد ظلامه",
        "وقب" to "دخل وانتشر ظلامه",
        "النفاثات" to "السواحر اللاتي ينفخن بالسحر",
        "العقد" to "الخيوط المعقودة في السحر",
        "حاسد" to "متمني زوال النعمة عن غيره",
        "الوسواس" to "الشيطان كثير الإغواء بالخواطر السيئة",
        "الخناس" to "الذي ينقبض ويتأخر عند ذكر الله",
        "صدور" to "قلوب ونفوس",
        "القيوم" to "القائم بنفسه المقيم لغيره",
        "سنة" to "نعاس وبداية نوم",
        "يشفع" to "يتوسط بالدعاء لغيره",
        "كرسيه" to "موضع قدمي الرب جل جلاله، أعظم مخلوقاته",
        "يؤوده" to "يثقله ويشق عليه",
        "حفظهما" to "حراسة السماوات والأرض وتدبيرهما",
        "العلي" to "الرفيع قدراً وقهراً وذاتاً",
        "العظيم" to "الكامل في عظمته وجلاله",
        "الكوثر" to "الخير الكثير ونهر في الجنة للنبي ﷺ",
        "انحر" to "اذبح الأضحية خالصة لله",
        "شانئك" to "مبغضك وكارهك",
        "الابتر" to "المقطوع الأثر والذكر والخير",
        "الزلزلة" to "الاهتزاز الشديد",
        "اثقالها" to "ما في باطنها من الموتى والكنوز",
        "اوحى" to "أذن وأمر",
        "تحدث" to "تخبر بما عُمل على ظهرها",
        "يصدر" to "يرجع وينصرف",
        "اشتاتا" to "متفرقين جماعات متباينة",
        "مثقال" to "وزن وقدر",
        "ذرة" to "أصغر نملة أو هباءة",
        "الكتاب" to "القرآن الكريم الذي لا يأتيه الباطل",
        "ريب" to "شك وارتياب",
        "هدى" to "بيان ودلالة إلى الحق",
        "المتقين" to "الذين يتقون عذاب الله بفعل أوامره",
        "الغيب" to "ما غاب عن الحس وأخبر به الوحي",
        "يقيمون" to "يؤدونها كاملة بأركانها وخشوعها",
        "ينفقون" to "يبذلون في الزكاة ووجوه الخير",
        "المفلحون" to "الفائزون بالمطلوب والناجون من المرهوب",
        "التقوى" to "جعل وقاية بين العبد وعذاب الله بطاعته",
        "الايمان" to "التصديق الجازم بالقلب والقول والعمل",
        "سبحان" to "تنزيهاً وتقديساً لله عن كل نقص",
        "بصيرا" to "المحيط علماً وبصراً بظواهر الأشياء وبواطنها",
        "قدير" to "تام القدرة لا يعجزه شيء",
        "العزيز" to "الغالب القاهر الذي لا يُغلب",
        "الحكيم" to "الذي يضع كل شيء في موضعه الصحيح",
        "المهيمن" to "الرقيب الشاهد الحافظ لكل شيء",
        "التواب" to "الذي يتوب على من رجع إليه وأناب"
    )

    fun normalizeArabic(text: String): String {
        val noDiacritics = text
            .replace(diacriticsRegex, "")
            .replace("ٱ", "ا")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
            .replace("ـ", "")
        return noDiacritics.replace(nonArabicLettersRegex, " ")
    }

    fun stripDiacriticsForDisplay(text: String): String =
        text.replace(diacriticsRegex, "").replace("ٱ", "ا")

    fun extractMeaningsForAyah(
        ayahText: String,
        style: WordMeaningsStyle = WordMeaningsStyle.SIRAJ
    ): List<WordMeaningEntry> {
        val words = normalizeArabic(ayahText)
            .split(Regex("\\s+"))
            .filter { it.length >= 2 }

        val found = linkedMapOf<String, String>()
        for (rawWord in words) {
            val candidates = buildList {
                add(rawWord)
                if (rawWord.startsWith("و") || rawWord.startsWith("ف") || rawWord.startsWith("ب") || rawWord.startsWith("ل") || rawWord.startsWith("ك")) {
                    add(rawWord.drop(1))
                }
                if (rawWord.startsWith("وال") || rawWord.startsWith("فال") || rawWord.startsWith("بال") || rawWord.startsWith("كال")) {
                    add(rawWord.drop(1))
                    add(rawWord.drop(3))
                }
                if (rawWord.startsWith("ال") && rawWord.length > 3) {
                    add(rawWord.drop(2))
                }
            }
            val matchedKey = candidates.firstOrNull { dictionary.containsKey(it) }
            if (matchedKey != null && !found.containsKey(matchedKey)) {
                val meaning = dictionary.getValue(matchedKey)
                val formatted = if (style == WordMeaningsStyle.CONCISE) {
                    meaning.split("،").first().trim()
                } else meaning
                found[rawWord] = formatted
            }
        }
        return found.entries.map { WordMeaningEntry(it.key, it.value) }
    }
}
