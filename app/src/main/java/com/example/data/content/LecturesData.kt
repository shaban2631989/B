package com.example.data.content

import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class Scholar(
    val id: String,
    val nameAr: String,
    val titleAr: String,
    val countryAr: String,
    val specialtyAr: String,
    val bioAr: String,
    val archiveCollectionId: String? = null,
    val fallbackRadioUrl: String? = null
)

data class SermonLecture(
    val id: String,
    val scholarId: String,
    val scholarNameAr: String,
    val titleAr: String,
    val categoryAr: String, // خطب الجمعة، محاضرات إيمانية، تفسير وتدبر، السيرة النبوية، العلم والفتاوى
    val durationAr: String,
    val summaryAr: String,
    val fullTextAr: String,
    val keyPointsAr: List<String>,
    val referenceAr: String
)

object LecturesRepository {

    val categories: List<String> = listOf(
        "الكل",
        "خطب الجمعة",
        "محاضرات إيمانية",
        "تفسير وتدبر",
        "السيرة النبوية",
        "العلم والفتاوى"
    )

    val scholars: List<Scholar> = listOf(
        Scholar(
            id = "shaarawy",
            nameAr = "الشيخ محمد متولي الشعراوي",
            titleAr = "إمام الدعاة ومفسر القرآن",
            countryAr = "مصر",
            specialtyAr = "تفسير وتدبر",
            bioAr = "عالم جليل ومفسر بارز للقرآن الكريم بأسلوب سلس يربط المعاني القرآنية بواقع الإنسان وإيمانه.",
            archiveCollectionId = "Tafsir_Al-Shaarawy_MP3",
            fallbackRadioUrl = "https://backup.qurango.net/radio/mukhtasartafsir"
        ),
        Scholar(
            id = "uthaymeen",
            nameAr = "الشيخ محمد بن صالح العثيمين",
            titleAr = "العلامة الفقيه المربي",
            countryAr = "السعودية",
            specialtyAr = "العلم والفتاوى",
            bioAr = "من كبار علماء الأمة، عُرف بالدقة العلمية والتأصيل الفقهي والترفق بطلاب العلم وعامة الناس.",
            archiveCollectionId = "alothaimeen-sharh-riyad-alsaliheen",
            fallbackRadioUrl = "https://backup.qurango.net/radio/alfatawa"
        ),
        Scholar(
            id = "ibnbaz",
            nameAr = "الشيخ عبد العزيز بن باز",
            titleAr = "سماحة المفتي العام سابقاً",
            countryAr = "السعودية",
            specialtyAr = "العلم والفتاوى",
            bioAr = "عالم رباني جمع بين العلم والعمل والعبادة والنصح للأمة في العقيدة والفتاوى والآداب الشرعية.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/alfatawa"
        ),
        Scholar(
            id = "nabil_awadi",
            nameAr = "الشيخ نبيل العوضي",
            titleAr = "داعية وباحث في السيرة والتاريخ",
            countryAr = "الكويت",
            specialtyAr = "السيرة النبوية",
            bioAr = "اشتهر بسلاسله الصوتية والمرئية المؤثرة في السيرة النبوية وقصص الأنبياء وسير الصحابة.",
            archiveCollectionId = "seera_nabawiya_al3awadi",
            fallbackRadioUrl = "https://backup.qurango.net/radio/fi_zilal_alsiyra"
        ),
        Scholar(
            id = "nabulsi",
            nameAr = "د. محمد راتب النابلسي",
            titleAr = "مفكر إسلامي وباحث في الإعجاز",
            countryAr = "سوريا",
            specialtyAr = "محاضرات إيمانية",
            bioAr = "تميّزت دروسه بالجمع بين الإعجاز العلمي والتربية الروحية وشرح أسماء الله الحسنى.",
            archiveCollectionId = "Asmaa_Allah_Alhosna_Nabulsi",
            fallbackRadioUrl = "https://backup.qurango.net/radio/sakeenah"
        ),
        Scholar(
            id = "arifi",
            nameAr = "د. محمد العريفي",
            titleAr = "داعية وأستاذ جامعي",
            countryAr = "السعودية",
            specialtyAr = "خطب الجمعة",
            bioAr = "له خطب منبرية ومحاضرات شبابية واسعة الانتشار في الأخلاق، الهمة، ونهاية العالم.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/fi_zilal_alsiyra"
        ),
        Scholar(
            id = "abdelkafy",
            nameAr = "د. عمر عبد الكافي",
            titleAr = "داعية ومربٍ إسلامي",
            countryAr = "مصر",
            specialtyAr = "محاضرات إيمانية",
            bioAr = "تتركز محاضراته على إصلاح القلوب، بر الوالدين، تربية الأسرة، والدار الآخرة بأسلوب رقيق.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/sakeenah"
        ),
        Scholar(
            id = "kishk",
            nameAr = "الشيخ عبد الحميد كشك",
            titleAr = "فارس المنابر",
            countryAr = "مصر",
            specialtyAr = "خطب الجمعة",
            bioAr = "من أشهر خطباء القرن العشرين، عُرف بقوة بيانه وحضوره المنبري ودفاعه عن القيم الإسلامية.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/mukhtasartafsir"
        ),
        Scholar(
            id = "maghamsi",
            nameAr = "الشيخ صالح المغامسي",
            titleAr = "عالم وباحث في التدبر",
            countryAr = "السعودية",
            specialtyAr = "تفسير وتدبر",
            bioAr = "عُرف بوقفاته اللطيفة في تدبر آيات القرآن الكريم واستنباط الدروس الإيمانية والتربوية.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/mukhtasartafsir"
        ),
        Scholar(
            id = "sudais",
            nameAr = "الشيخ عبد الرحمن السديس",
            titleAr = "إمام وخطيب المسجد الحرام",
            countryAr = "السعودية",
            specialtyAr = "خطب الجمعة",
            bioAr = "إمام وخطيب الحرم المكي الشريف، تتميز خطبه بالرصانة واللغة العربية الفصيحة وجمع كلمة المسلمين.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/tarateel"
        ),
        Scholar(
            id = "shuraim",
            nameAr = "الشيخ سعود الشريم",
            titleAr = "إمام وخطيب المسجد الحرام سابقاً",
            countryAr = "السعودية",
            specialtyAr = "خطب الجمعة",
            bioAr = "خطيب وأديب وفقيه تميزت خطبه في المسجد الحرام بالعمق الشرعي والأسلوب البلاغي الرفيع.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/tarateel"
        ),
        Scholar(
            id = "masry",
            nameAr = "الشيخ محمود المصري",
            titleAr = "داعية وباحث في السيرة",
            countryAr = "مصر",
            specialtyAr = "السيرة النبوية",
            bioAr = "قدم مئات الدروس في السيرة النبوية وقصص الصحابة وأخلاق الأسرة المسلمة.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/fi_zilal_alsiyra"
        ),
        Scholar(
            id = "shouman",
            nameAr = "د. حازم شومان",
            titleAr = "داعية في الرقائق والشباب",
            countryAr = "مصر",
            specialtyAr = "محاضرات إيمانية",
            bioAr = "محاضرات حماسية وإيمانية موجهة للشباب حول التوبة، الثبات، وطلب العلم، وحسن التوكل.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/sakeenah"
        ),
        Scholar(
            id = "mishari_badar",
            nameAr = "الشيخ بدر المشاري",
            titleAr = "داعية ومؤرخ إسلامي",
            countryAr = "السعودية",
            specialtyAr = "السيرة النبوية",
            bioAr = "اشتهر بالسرد القصصي المؤثر لأحداث السيرة النبوية والخلفاء الراشدين ومواقف السلف.",
            fallbackRadioUrl = "https://backup.qurango.net/radio/fi_zilal_alsiyra"
        )
    )

    val lectures: List<SermonLecture> = listOf(
        // الشعراوي
        SermonLecture(
            id = "lec_shaarawy_1",
            scholarId = "shaarawy",
            scholarNameAr = "الشيخ محمد متولي الشعراوي",
            titleAr = "أسرار الرزق والتوكل في سورة الذاريات",
            categoryAr = "تفسير وتدبر",
            durationAr = "٢٨ دقيقة",
            summaryAr = "خواطر إيمانية حول قوله تعالى: (وَفِي السَّمَاءِ رِزْقُكُمْ وَمَا تُوعَدُونَ) والفرق بين السبب والمسبب.",
            fullTextAr = "إن المؤمن الحق يعلم أن الرزق بيد الله وحده، وأن الأسباب التي يسعى فيها الإنسان ليست هي الرازقة، وإنما هي وسائل أمر الله بالأخذ بها تعبداً.\n\nيقول الحق تبارك وتعالى: (وَفِي السَّمَاءِ رِزْقُكُمْ وَمَا تُوعَدُونَ * فَوَرَبِّ السَّمَاءِ وَالْأَرْضِ إِنَّهُ لَحَقٌّ مِّثْلَ مَا أَنَّكُمْ تَنطِقُونَ). تأمل كيف أقسم الله بذاته العلية على ضمان الرزق، وجعله مثل نطقك الذي لا يشك فيه إنسان.\n\nفلا يحملنّك استبطاء الرزق على أن تطلبه بمعصية الله، فإن ما عند الله لا يُنال إلا بطاعته. اعمل بالأسباب بجوارحك، وتوكل على الله بقلبك، تجد السكينة والبركة في القليل قبل الكثير.",
            keyPointsAr = listOf(
                "الرزق مضمون من السماء والسعي بالأسباب عبادة.",
                "البركة في الطاعة والرضا لا في مجرد كثرة المال.",
                "التوكل الصادق يزيل قلق القلب."
            ),
            referenceAr = "سورة الذاريات: ٢٢-٢٣"
        ),
        SermonLecture(
            id = "lec_shaarawy_2",
            scholarId = "shaarawy",
            scholarNameAr = "الشيخ محمد متولي الشعراوي",
            titleAr = "معية الله للصابرين عند الشدائد",
            categoryAr = "تفسير وتدبر",
            durationAr = "٢٤ دقيقة",
            summaryAr = "تأمل في قوله تعالى (إِنَّ اللَّهَ مَعَ الصَّابِرِينَ) وكيف يحوّل الصبر المحنة إلى منحة.",
            fullTextAr = "الصبر هو حبس النفس على ما تكره ابتغاء مرضاة الله. ولم يذكر الله معيّته الخاصة في القرآن إلا مع أهل التقوى والإحسان والصبر.\n\nعندما يشتد البلاء، يظن العبد أن الأمور أُغلقت، ولكن الله يفتح بالصبر أبواباً من اللطف والسكينة لم تكن في الحسبان. الصبر عند الصدمة الأولى هو علامة الإيمان الراسخ، وجزاؤه أجرٌ بغير حساب: (إِنَّمَا يُوَفَّى الصَّابِرُونَ أَجْرَهُم بِغَيْرِ حِسَابٍ).",
            keyPointsAr = listOf(
                "الصبر الحقيقي يكون عند الصدمة الأولى.",
                "معية الله للصابرين تعني النصر والتأييد والسكينة.",
                "أجر الصابرين يُعطى بغير حساب يوم القيامة."
            ),
            referenceAr = "سورة البقرة: ١٥٣ • سورة الزمر: ١٠"
        ),
        // ابن عثيمين
        SermonLecture(
            id = "lec_uthaymeen_1",
            scholarId = "uthaymeen",
            scholarNameAr = "الشيخ محمد بن صالح العثيمين",
            titleAr = "الإخلاص ومتابعة النبي ﷺ شرطا قبول العمل",
            categoryAr = "العلم والفتاوى",
            durationAr = "٣٢ دقيقة",
            summaryAr = "تأصيل علمي واضح حول معنى النية الخالصة والاتّباع الصحيح للسنة النبوية.",
            fullTextAr = "اعلم رحمك الله أن كل عمل صالح يتقرب به العبد إلى ربه لا يُقبل إلا بتوافر شرطين عظيمين:\n\nالأول: الإخلاص لله عز وجل، بأن يقصد العامل بعمله وجه الله والدار الآخرة، لا رياءً ولا سمعةً ولا ثناءً من الناس.\n\nالثاني: المتابعة لرسول الله ﷺ، بأن يكون العمل موافقاً لما جاء به الشرع في سببه وجنسه وقدره وكيفيته وزمانه ومكانه.\n\nوقد جمع الله الشرطين في قوله تعالى: (فَمَن كَانَ يَرْجُو لِقَاءَ رَبِّهِ فَلْيَعْمَلْ عَمَلًا صَالِحًا وَلَا يُشْرِكْ بِعِبَادَةِ رَبِّهِ أَحَدًا).",
            keyPointsAr = listOf(
                "الإخلاص ينقّي القلب من الشرك والرياء.",
                "المتابعة تحفظ العبادة من البدع والمحدثات.",
                "قليلٌ موافق للسنة خير من كثيرٍ على غير هدي."
            ),
            referenceAr = "سورة الكهف: ١١٠"
        ),
        SermonLecture(
            id = "lec_uthaymeen_2",
            scholarId = "uthaymeen",
            scholarNameAr = "الشيخ محمد بن صالح العثيمين",
            titleAr = "فضل الذكر وأثره في انشراح الصدر",
            categoryAr = "محاضرات إيمانية",
            durationAr = "٢٢ دقيقة",
            summaryAr = "بيان يسر عبادة الذكر وعظم ثوابها وأثرها في طمأنينة القلب.",
            fullTextAr = "ذكر الله تعالى أيسر العبادات مؤونةً، وأعظمها أجراً، وأقواها أثراً في طمأنينة القلب. يذكر العبد ربه قائماً وقاعداً وعلى جنبه، في حال صحته ومرضه، وفي سفره وإقامته.\n\nوإذا واظب المسلم على أذكار الصباح والمساء وأدبار الصلوات، حفظه الله من الشيطان وبارك له في وقته وعمره ورزقه نوراً في قلبه ووجهه.",
            keyPointsAr = listOf(
                "الذكر لا يشترط له وقت ولا جهد شاق.",
                "المداومة على الأذكار حصن للمسلم طوال اليوم.",
                "من ذكر الله في نفسه ذكره الله في نفسه."
            ),
            referenceAr = "سورة الأحزاب: ٤١-٤٢"
        ),
        // ابن باز
        SermonLecture(
            id = "lec_ibnbaz_1",
            scholarId = "ibnbaz",
            scholarNameAr = "الشيخ عبد العزيز بن باز",
            titleAr = "وصايا جامعة في المحافظة على الصلاة",
            categoryAr = "العلم والفتاوى",
            durationAr = "٢٥ دقيقة",
            summaryAr = "كلمة ناصحة في تعظيم شأن الصلاة والخشوع فيها وأدائها في أوقاتها.",
            fullTextAr = "الصلاة عمود الإسلام، وأعظم أركانه بعد الشهادتين، وهي أول ما يُحاسب عليه العبد يوم القيامة. المحافظة عليها في أوقاتها مع الخشوع والطمأنينة عنوان الصلاح والفلاح.\n\nقال الله تعالى: (قَدْ أَفْلَحَ الْمُؤْمِنُونَ * الَّذِينَ هُمْ فِي صَلَاتِهِمْ خَاشِعُونَ). فالواجب على كل مسلم ومسلمة العناية بها، وتعليم الأهل والأولاد أداءها والقيام بها على الوجه المشروع.",
            keyPointsAr = listOf(
                "الصلاة أول ما يُحاسب عنه العبد يوم القيامة.",
                "الطمأنينة والخشوع روح الصلاة ولبّها.",
                "تعاهد الأسرة والأبناء بالصلاة واجب عظيم."
            ),
            referenceAr = "سورة المؤمنون: ١-٢"
        ),
        // نبيل العوضي
        SermonLecture(
            id = "lec_awadi_1",
            scholarId = "nabil_awadi",
            scholarNameAr = "الشيخ نبيل العوضي",
            titleAr = "رحمة النبي ﷺ بأمته يوم القيامة",
            categoryAr = "السيرة النبوية",
            durationAr = "٣٥ دقيقة",
            summaryAr = "مشاهد مؤثرة من حرص النبي ﷺ على أمته في الدنيا ويوم العرض الأكبر.",
            fullTextAr = "لم تعرف البشرية قلباً أرحم من قلب محمد ﷺ؛ بكى شوقاً إلينا قبل أن نُولد، ودعا لنا في حياته، وادّخر دعوته المستجابة شفاعةً لأمته يوم القيامة.\n\nعندما يشتد الكرب في المحشر، يخرّ النبي ﷺ ساجداً تحت العرش يثني على الله بمحامد يفتحها الله عليه، حتى يقال له: يا محمد ارفع رأسك، سل تُعطَ، واشفع تُشفّع. فيقول بأبي هو وأمي: أمتي أمتي.\n\nفحريٌّ بنا أن نكثر من الصلاة والسلام عليه، وأن نتمسك بسنته وننشر أخلاقه بين الناس.",
            keyPointsAr = listOf(
                "محبة النبي ﷺ لأمته وادّخاره الشفاعة لها.",
                "الالتزام بالسنة أصدق برهان على محبته ﷺ.",
                "الإكثار من الصلاة على النبي ﷺ يوم الجمعة وفي كل وقت."
            ),
            referenceAr = "سورة التوبة: ١٢٨"
        ),
        SermonLecture(
            id = "lec_awadi_2",
            scholarId = "nabil_awadi",
            scholarNameAr = "الشيخ نبيل العوضي",
            titleAr = "دروس الهجرة النبوية وبناء الأمل",
            categoryAr = "السيرة النبوية",
            durationAr = "٤٠ دقيقة",
            summaryAr = "تأملات في ثبات النبي ﷺ وصاحبه أبي بكر في الغار: (لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا).",
            fullTextAr = "لم تكن الهجرة هروباً من مواجهة، بل كانت تخطيطاً ربانياً لبناء دولة الإسلام. أخذ النبي ﷺ بكل الأسباب البشرية: الراحلة، الدليل، التمويه، والكتمان، ومع ذلك بقي القلب متعلقاً بالله وحده.\n\nوفي أحرج لحظة داخل غار ثور، والأعداء على بابه، يطمئن رسول الله ﷺ صاحبه بأعظم كلمة يقين: (لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا). من كان الله معه فلن يضيع أبداً.",
            keyPointsAr = listOf(
                "الأخذ بالأسباب لا ينافي صدق التوكل على الله.",
                "الصحبة الصالحة سند في الشدائد كأبي بكر الصديق.",
                "الفرج يأتي عند اشتداد الأزمات."
            ),
            referenceAr = "سورة التوبة: ٤٠"
        ),
        // النابلسي
        SermonLecture(
            id = "lec_nabulsi_1",
            scholarId = "nabulsi",
            scholarNameAr = "د. محمد راتب النابلسي",
            titleAr = "سكينة القلب بمعرفة الله وبأسمائه الحسنى",
            categoryAr = "محاضرات إيمانية",
            durationAr = "٣٦ دقيقة",
            summaryAr = "كيف تورث معرفة أسماء الله (اللطيف، الحكيم، الودود) طمأنينةً لا تزول.",
            fullTextAr = "أصل الدين معرفة الله؛ لأنك إذا عرفت الآمر ثم عرفت الأمر، تفانيت في طاعة الآمر. كل مخلوق يخاف من المجهول، إلا المؤمن الذي عرف ربه بأسمائه الحسنى وصفاته العُلى.\n\nفإن عرفت أنه (اللطيف) اطمأننت في البلاء، وإن عرفت أنه (الرزاق) لم تذل نفسك لمخلوق، وإن عرفت أنه (الغفور التواب) لم تقنط مهما عظمت ذنوبك. ابحث عن الله في آياته الكونية والقرآنية تجد سعادةً لا تضاهيها سعادة الدنيا.",
            keyPointsAr = listOf(
                "معرفة الله هي أساس السعادة والطمأنينة.",
                "التأمل في الكون والنفس يعمّق الإيمان.",
                "أسماء الله الحسنى منهج عملي للسلوك اليومي."
            ),
            referenceAr = "سورة الأعراف: ١٨٠"
        ),
        // العريفي
        SermonLecture(
            id = "lec_arifi_1",
            scholarId = "arifi",
            scholarNameAr = "د. محمد العريفي",
            titleAr = "استمتع بحياتك في ضوء السيرة النبوية",
            categoryAr = "خطب الجمعة",
            durationAr = "٣٠ دقيقة",
            summaryAr = "مهارات التعامل مع الناس وكسب القلوب مستمدة من هدي النبي ﷺ.",
            fullTextAr = "كان النبي ﷺ يملك القلوب بابتسامته الصادقة، وحسن استماعه، وتقديره لمن حوله صغاراً وكباراً. لم يكن فظاً ولا غليظ القلب، بل كان ألين الناس عريكةً وأكرمهم عشرة.\n\nاجعل لك من هديه نصيباً: ابدأ بالسلام، تغافل عن الهفوات، شجّع أهل بيتك، واختر أطيب الكلام، وستجد حياتك تتحول إلى سعادة ومودة.",
            keyPointsAr = listOf(
                "الابتسامة والكلمة الطيبة صدقة ومفتاح للقلوب.",
                "التغافل عن الزلات يحفظ البيوت والعلاقات.",
                "السيرة النبوية مدرسة عملية لفن التعامل."
            ),
            referenceAr = "سورة آل عمران: ١٥٩"
        ),
        // عمر عبد الكافي
        SermonLecture(
            id = "lec_abdelkafy_1",
            scholarId = "abdelkafy",
            scholarNameAr = "د. عمر عبد الكافي",
            titleAr = "البيوت المطمئنة وبر الوالدين",
            categoryAr = "محاضرات إيمانية",
            durationAr = "٣٤ دقيقة",
            summaryAr = "أسس بناء أسرة سعيدة يظلها القرآن والرحمة وبر الوالدين.",
            fullTextAr = "أعظم استثمار يقدمه الإنسان في دنياه هو بيت صالح يقوم على المودة والرحمة وذكر الله. البيت الذي يُقرأ فيه القرآن تحضره الملائكة وتهجره الشياطين.\n\nولا تنسَ باب الجنة الأوسط: رضا الوالدين. كلمة طيبة، قبلة على الرأس، دعاء في ظهر الغيب، وسؤال دائم عنهما يفتح لك أبواب الرزق والتوفيق في الدنيا والآخرة.",
            keyPointsAr = listOf(
                "بر الوالدين أسرع أبواب التوفيق والبركة.",
                "إحياء البيوت بتلاوة القرآن والذكر يورث السكينة.",
                "القدوة الصالحة أبلغ من كثرة المواعظ للأبناء."
            ),
            referenceAr = "سورة الإسراء: ٢٣-٢٤"
        ),
        // كشك
        SermonLecture(
            id = "lec_kishk_1",
            scholarId = "kishk",
            scholarNameAr = "الشيخ عبد الحميد كشك",
            titleAr = "خطبة عن محاسبة النفس والاستعداد للقاء الله",
            categoryAr = "خطب الجمعة",
            durationAr = "٣٨ دقيقة",
            summaryAr = "خطبة منبرية بليغة توقظ القلوب الغافلة وتدعو إلى التوبة الصادقة.",
            fullTextAr = "يا أيها الإنسان، العمر ساعات وأنفاس معدودة، كل يوم يمضي يقرّبك من الآخرة ويبعدك عن الدنيا. حاسب نفسك قبل أن تُحاسب، وزن أعمالك قبل أن تُوزن عليك.\n\nإن الله يبسط يده بالليل ليتوب مسيء النهار، ويبسط يده بالنهار ليتوب مسيء الليل. فبادر قبل فوات الأوان بردّ المظالم، وإقامة الصلاة، وصلة الأرحام، وترك الذنوب.",
            keyPointsAr = listOf(
                "العمر رأس مال المؤمن الحقيقي.",
                "التوبة النصوح تمحو ما قبلها وتفتح صفحة جديدة.",
                "رد المظالم وصلة الرحم من أعظم القربات."
            ),
            referenceAr = "سورة الحشر: ١٨"
        ),
        // صالح المغامسي
        SermonLecture(
            id = "lec_maghamsi_1",
            scholarId = "maghamsi",
            scholarNameAr = "الشيخ صالح المغامسي",
            titleAr = "تأملات في سورة يوسف وحسن الظن بالله",
            categoryAr = "تفسير وتدبر",
            durationAr = "٢٧ دقيقة",
            summaryAr = "وقفات رقراقة حول لطف الله الخفي في قصة يوسف عليه السلام.",
            fullTextAr = "ما من محنة ينزلها الله بالعبد المؤمن إلا وفي طياتها رحمة خفية يدركها حين يأذن الله. انظر إلى يوسف عليه السلام؛ أُلقي في الجب، ثم بيع عبداً، ثم أُدخل السجن ظلماً، وكل مرحلة كانت تمهيداً لتمكينه في الأرض.\n\nفلا تستعجل الفرج، بل أحسن الظن بربك، فإنه (لَطِيفٌ لِّمَا يَشَاءُ إِنَّهُ هُوَ الْعَلِيمُ الْحَكِيمُ).",
            keyPointsAr = listOf(
                "لطف الله يجري في أقداره وإن خفيت حكمته عنا.",
                "حسن الظن بالله عبادة قلبية عظيمة.",
                "ثبات يوسف في السجن رفعه إلى التمكين."
            ),
            referenceAr = "سورة يوسف: ١٠٠"
        ),
        // السديس
        SermonLecture(
            id = "lec_sudais_1",
            scholarId = "sudais",
            scholarNameAr = "الشيخ عبد الرحمن السديس",
            titleAr = "خطبة الحرم المكي: الاعتصام بالكتاب والسنة",
            categoryAr = "خطب الجمعة",
            durationAr = "٢٢ دقيقة",
            summaryAr = "خطبة جمعة من رحاب المسجد الحرام حول الوحدة، الوسطية، ولزوم هدي القرآن.",
            fullTextAr = "عباد الله: اتقوا الله حق التقوى، وتمسكوا بالعروة الوثقى. إن صلاح هذه الأمة وعزتها في اجتماع كلمتها على كتاب ربها وسنة نبيها ﷺ، بعيداً عن الغلو والجفاء والتفرق.\n\nأصلحوا ذات بينكم، وتعاونوا على البر والتقوى، وعمّروا أوقاتكم بالقرآن وذكر الله ونفع الناس، فإن ذلك سبب الأمن والرخاء والبركة في الأوطان.",
            keyPointsAr = listOf(
                "القرآن والسنة مصدر العزة والاجتماع.",
                "الوسطية والاعتدال منهج الإسلام القويم.",
                "إصلاح ذات البين من أفضل القربات."
            ),
            referenceAr = "سورة آل عمران: ١٠٣"
        ),
        // الشريم
        SermonLecture(
            id = "lec_shuraim_1",
            scholarId = "shuraim",
            scholarNameAr = "الشيخ سعود الشريم",
            titleAr = "خطبة المسجد الحرام: نعمة الوقت واغتنام المواسم",
            categoryAr = "خطب الجمعة",
            durationAr = "٢١ دقيقة",
            summaryAr = "خطبة بليغة في الحفاظ على الوقت والمسارعة في الخيرات.",
            fullTextAr = "أيها المسلمون: إن الليل والنهار يعملان فيكم فاعملوا فيهما، وإن الدنيا مزرعة الآخرة. كم من إنسان أمّل أملاً فلم يدركه، وبنى صرحاً فلم يسكنه.\n\nفاغتنموا أوقات الفراغ والصحة والشباب في طاعة الله، وبادروا بالصدقات والصلوات وصلة الأرحام، فالسعيد من وُفّق لاغتنام المواسم الفاضلة.",
            keyPointsAr = listOf(
                "الوقت هو الحياة، وإضاعته حسرة.",
                "المسارعة إلى الخيرات علامة التوفيق.",
                "اغتنام الصحة والفراغ قبل حلول الشغل والمرض."
            ),
            referenceAr = "سورة العصر: ١-٣"
        ),
        // محمود المصري
        SermonLecture(
            id = "lec_masry_1",
            scholarId = "masry",
            scholarNameAr = "الشيخ محمود المصري",
            titleAr = "شمائل المصطفى ﷺ في بيته ومع أهله",
            categoryAr = "السيرة النبوية",
            durationAr = "٣٣ دقيقة",
            summaryAr = "دروس عملية من حياة النبي ﷺ الزوجية والأسرية وتواضعه مع أهل بيته.",
            fullTextAr = "قال ﷺ: (خيركم خيركم لأهله وأنا خيركم لأهلي). كان النبي ﷺ في مهنة أهله، يخيط ثوبه، ويخصف نعله، ويداعب أهله، ويستمع لهم بحب واحترام.\n\nإن الرجولة الحقة في الإسلام ليست بالشدة على الأهل، بل بالرحمة والمودة وحسن العشرة والقيام بالمسؤولية على أكمل وجه.",
            keyPointsAr = listOf(
                "الخيرية الحقيقية تبدأ من حسن التعامل مع الأهل.",
                "التواضع والمشاركة في شؤون المنزل سنة نبوية.",
                "الرفق في البيت يجلب البركة والمودة."
            ),
            referenceAr = "رواه الترمذي"
        ),
        // حازم شومان
        SermonLecture(
            id = "lec_shouman_1",
            scholarId = "shouman",
            scholarNameAr = "د. حازم شومان",
            titleAr = "جدّد قلبك واقترب من الله",
            categoryAr = "محاضرات إيمانية",
            durationAr = "٣١ دقيقة",
            summaryAr = "رسالة إيمانية للشباب للعودة إلى الله وترك الفتور وبدء صفحة نقية.",
            fullTextAr = "لا تقل فات الأوان، ولا تقل ذنوبي كثيرة؛ فإن الله يفرح بتوبتك فرحاً عظيماً! كل ما تحتاجه هو خطوة صادقة من القلب، ركعتان في جوف الليل، ودمعة ندم، وعزم على الثبات.\n\nابدأ اليوم بورد قرآن ثابت، وحافظ على الفجر في وقته، واختر صحبة تعينك على الطاعة، وستشعر بحلاوة الإيمان تملأ صدرك.",
            keyPointsAr = listOf(
                "باب التوبة مفتوح لا يُغلق أمام صادق.",
                "صلاة الفجر وورد القرآن أساس الثبات.",
                "الصحبة الصالحة طوق النجاة من الفتور."
            ),
            referenceAr = "سورة الزمر: ٥٣"
        ),
        // بدر المشاري
        SermonLecture(
            id = "lec_mishari_badar_1",
            scholarId = "mishari_badar",
            scholarNameAr = "الشيخ بدر المشاري",
            titleAr = "مواقف مضيئة من سيرة الصديق والفاروق",
            categoryAr = "السيرة النبوية",
            durationAr = "٣٧ دقيقة",
            summaryAr = "قصص ملهمة في التضحية والعدل والثبات من سير الخلفاء الراشدين.",
            fullTextAr = "لقد ربّى النبي ﷺ جيلاً فريداً حمل همّ هذا الدين بأرواحه وأمواله. فهذا أبو بكر الصديق يسبق الناس في كل أبواب الخير حتى جمع في يوم واحد الصيام والصدقة واتباع الجنازة وعيادة المريض.\n\nوهذا عمر الفاروق يبكي خشيةً من أن تتعثر دابة في أرض بعيدة فيُسأل عنها يوم القيامة! إن قراءة سيرهم تحيي الهمم وتوقظ الضمائر.",
            keyPointsAr = listOf(
                "المسارعة في الخيرات سمة الصالحين.",
                "العدل واستشعار المسؤولية أساس القيادة الراشدة.",
                "القدوات التاريخية تصنع الهمم العالية."
            ),
            referenceAr = "سورة التوبة: ١٠٠"
        )
    )

    fun lecturesFor(scholarId: String?, category: String, query: String): List<SermonLecture> {
        return lectures.filter { item ->
            val matchScholar = scholarId == null || item.scholarId == scholarId
            val matchCat = category == "الكل" || item.categoryAr == category
            val q = query.trim()
            val matchQuery = q.isBlank() ||
                item.titleAr.contains(q) ||
                item.scholarNameAr.contains(q) ||
                item.summaryAr.contains(q)
            matchScholar && matchCat && matchQuery
        }
    }

    fun scholarById(id: String): Scholar? = scholars.firstOrNull { it.id == id }
}

/**
 * Dynamically loads real MP3 audio files from Internet Archive metadata API
 * for scholars who have public MP3 collections, so users can stream & download lectures offline.
 */
object ScholarArchiveLoader {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun fetchScholarAudioTracks(scholar: Scholar): List<AudioTrack> = withContext(Dispatchers.IO) {
        val collectionId = scholar.archiveCollectionId ?: return@withContext emptyList()
        try {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$collectionId")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val body = resp.body?.string().orEmpty()
                val json = JSONObject(body)
                val files = json.optJSONArray("files") ?: return@withContext emptyList()
                val result = mutableListOf<AudioTrack>()
                for (i in 0 until files.length()) {
                    val fileObj = files.getJSONObject(i)
                    val name = fileObj.optString("name", "")
                    if (name.endsWith(".mp3", ignoreCase = true)) {
                        val title = fileObj.optString("title", "").ifBlank {
                            name.substringAfterLast('/').removeSuffix(".mp3").replace('_', ' ').replace('-', ' ')
                        }
                        val encodedName = name.split('/').joinToString("/") { seg ->
                            URLEncoder.encode(seg, "UTF-8").replace("+", "%20")
                        }
                        val url = "https://archive.org/download/$collectionId/$encodedName"
                        result.add(
                            AudioTrack(
                                id = "lec_mp3_${scholar.id}_${i}",
                                titleAr = title,
                                subtitleAr = "محاضرة صوتية • قابلة للتحميل",
                                reciterOrSourceAr = scholar.nameAr,
                                category = AudioCategory.LECTURES,
                                streamUrl = url,
                                isLiveRadio = false
                            )
                        )
                    }
                    if (result.size >= 30) break
                }
                result
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
