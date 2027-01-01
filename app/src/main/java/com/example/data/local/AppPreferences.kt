package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.util.TimeZone
import com.example.data.audio.IptvSource
import com.example.data.audio.M3uPlaylistParser
import com.example.data.audio.VideoItem
import com.example.data.content.AdhanSoundMode
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.DhikrOverrideConfig
import com.example.data.content.IslamwebAudioItem
import com.example.data.content.IslamwebAudioRepository
import com.example.data.content.MuezzinCatalog
import com.example.data.content.MuezzinVoice
import com.example.data.content.NotificationDisplayStyle
import com.example.data.content.SalawatCatalog
import com.example.data.content.SalawatFormulaOverride
import com.example.data.content.SalawatStartMode
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.content.SalawatVoiceOption
import com.example.data.content.TickerContentType
import com.example.data.content.TickerPosition
import com.example.data.content.TickerShape
import com.example.data.content.TickerSize
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.MushafTafsirCatalog
import com.example.data.quran.PdfMushafEdition
import com.example.data.quran.QuranTvVerseBoxStyle
import com.example.data.quran.WordMeaningsStyle
import com.example.ui.theme.ReadingTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_preferences")

data class UserPreferences(
    val nightMode: Boolean = false,
    val readingTheme: ReadingTheme = ReadingTheme.LIGHT,
    val readerFontSizeSp: Float = 24f,
    val selectedCityId: String = "makkah",
    val selectedMethodId: String = "umm_al_qura",
    val useCustomLocation: Boolean = false,
    val customLatitude: Double = 21.3891,
    val customLongitude: Double = 39.8579,
    val customLocationName: String = "موقعي على الخريطة",
    val customTimeZoneId: String = TimeZone.getDefault().id,
    val lastReadSurah: Int = 1,
    val prayerNotificationsEnabled: Boolean = true,
    val fajrNotify: Boolean = true,
    val dhuhrNotify: Boolean = true,
    val asrNotify: Boolean = true,
    val maghribNotify: Boolean = true,
    val ishaNotify: Boolean = true,
    val morningAdhkarNotify: Boolean = true,
    val eveningAdhkarNotify: Boolean = true,
    val totalTasbihCount: Int = 0,
    val selectedReciterId: String = "alafasy",
    // Muezzin & Adhan Display Settings
    val selectedMuezzinId: String = "azan_001",
    val customMuezzinVoices: List<MuezzinVoice> = emptyList(),
    val adhanSoundMode: AdhanSoundMode = AdhanSoundMode.FULL_ADHAN,
    val preAdhanMinutes: Int = 0,
    val adhanDisplayStyle: NotificationDisplayStyle = NotificationDisplayStyle.EXPANDED_CARD,
    val showAdhanDuaInNotification: Boolean = true,
    val morningAdhkarHour: Int = 6,
    val morningAdhkarMinute: Int = 30,
    val eveningAdhkarHour: Int = 17,
    val eveningAdhkarMinute: Int = 0,
    // Salawat ("صلِّ على النبي ﷺ") Settings
    val salawatEnabled: Boolean = true,
    val salawatFormulaId: String = "salawat_1",
    val salawatVoiceId: String = "salawat_bundled_01",
    val customSalawatVoices: List<SalawatVoiceOption> = emptyList(),
    val salawatIntervalMinutes: Int = 30,
    val salawatSoundEnabled: Boolean = true,
    val salawatVolume: Float = 0.85f,
    val salawatVoiceRepeatCount: Int = 1,
    val salawatStartMode: SalawatStartMode = SalawatStartMode.ALWAYS,
    val salawatStartHour: Int = 6,
    val salawatStartMinute: Int = 0,
    val salawatEndHour: Int = 22,
    val salawatEndMinute: Int = 30,
    val salawatPosition: TickerPosition = TickerPosition.BOTTOM,
    val salawatOverrides: Map<String, SalawatFormulaOverride> = emptyMap(),
    val totalSalawatCount: Int = 0,
    // Floating Religious Notification Bar (Ticker) Settings
    val tickerEnabled: Boolean = true,
    val tickerContentType: TickerContentType = TickerContentType.ALL,
    val tickerIntervalSeconds: Int = 20,
    val tickerPosition: TickerPosition = TickerPosition.TOP,
    val tickerShape: TickerShape = TickerShape.CARD,
    val tickerSize: TickerSize = TickerSize.MEDIUM,
    // Permissions onboarding state
    val permissionsPromptShown: Boolean = false,
    // Mushaf, Tafsir, Word Meanings & PDF Editions
    val selectedMushafId: String = "uthmani",
    val mushafLayoutStyle: MushafLayoutStyle = MushafLayoutStyle.AYAH_BY_AYAH,
    val mushafLineHeightMultiplier: Float = 1.95f,
    val selectedTafsirId: String = "ar.muyassar",
    val showInlineTafsir: Boolean = false,
    val showWordMeanings: Boolean = true,
    val wordMeaningsStyle: WordMeaningsStyle = WordMeaningsStyle.SIRAJ,
    val pdfMushafEditions: List<PdfMushafEdition> = emptyList(),
    val activePdfMushafId: String? = null,
    // Custom Adhkar & Per-Dhikr Schedule Settings
    val adhkarDisplayWhen: AdhkarDisplayWhen = AdhkarDisplayWhen.AUTO_BY_TIME,
    val sleepAdhkarNotify: Boolean = true,
    val sleepAdhkarHour: Int = 22,
    val sleepAdhkarMinute: Int = 30,
    val afterPrayerAdhkarNotify: Boolean = true,
    val featuredDhikrId: String? = null,
    val dhikrConfigs: Map<String, DhikrOverrideConfig> = emptyMap(),
    // Cross-App Page Editing & Ordering
    val pageLayout: PageLayoutConfig = PageLayoutConfig(),
    // Quran TV Font, Color, Size & Motion Preferences
    val qtvFontId: String = "amiri",
    val qtvColorId: String = "white",
    val qtvFontSizeSp: Float = 27f,
    val qtvVerseVisible: Boolean = true,
    val qtvAyahNumberVisible: Boolean = true,
    val qtvVerseBoxStyle: QuranTvVerseBoxStyle = QuranTvVerseBoxStyle.TRANSPARENT_GLOW,
    val qtvAyahDurationSec: Float = 6.5f,
    val qtvRecitationSpeed: Float = 1.0f,
    val qtvTransitionSpeedMs: Int = 700,
    val qtvBackdropMotionSpeed: Float = 1.0f,
    val qtvBackdropId: String = "clouds",
    val qtvBackdropDim: Float = 0.45f,
    val qtvWordHighlightEnabled: Boolean = true,
    // Imported M3U / IPTV Channels & 24/7 Auto-Refresh Sources
    val importedIptvChannels: List<VideoItem> = emptyList(),
    val iptvSources: List<IptvSource> = emptyList(),
    val iptvAutoRefreshEnabled: Boolean = true,
    val iptvRefreshIntervalHours: Int = 6,
    val iptvLastGlobalRefreshAt: Long = 0L,
    // Imported Islamweb Audio Lists
    val islamwebImportedItems: List<IslamwebAudioItem> = emptyList()
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val NIGHT_MODE = booleanPreferencesKey("night_mode")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val FONT_SIZE = floatPreferencesKey("reader_font_size")
        val CITY_ID = stringPreferencesKey("city_id")
        val METHOD_ID = stringPreferencesKey("method_id")
        val USE_CUSTOM_LOC = booleanPreferencesKey("use_custom_location")
        val CUSTOM_LAT = doublePreferencesKey("custom_latitude")
        val CUSTOM_LON = doublePreferencesKey("custom_longitude")
        val CUSTOM_LOC_NAME = stringPreferencesKey("custom_location_name")
        val CUSTOM_TZ_ID = stringPreferencesKey("custom_tz_id")
        val LAST_SURAH = intPreferencesKey("last_read_surah")
        val PRAYER_NOTIFY = booleanPreferencesKey("prayer_notify_all")
        val FAJR_NOTIFY = booleanPreferencesKey("notify_fajr")
        val DHUHR_NOTIFY = booleanPreferencesKey("notify_dhuhr")
        val ASR_NOTIFY = booleanPreferencesKey("notify_asr")
        val MAGHRIB_NOTIFY = booleanPreferencesKey("notify_maghrib")
        val ISHA_NOTIFY = booleanPreferencesKey("notify_isha")
        val MORNING_NOTIFY = booleanPreferencesKey("notify_morning_adhkar")
        val EVENING_NOTIFY = booleanPreferencesKey("notify_evening_adhkar")
        val TASBIH_TOTAL = intPreferencesKey("tasbih_total")
        val RECITER_ID = stringPreferencesKey("reciter_id")
        // Muezzin & Notification Display
        val MUEZZIN_ID = stringPreferencesKey("muezzin_id")
        val ADHAN_SOUND_MODE = stringPreferencesKey("adhan_sound_mode")
        val PRE_ADHAN_MIN = intPreferencesKey("pre_adhan_min")
        val ADHAN_DISPLAY_STYLE = stringPreferencesKey("adhan_display_style")
        val SHOW_ADHAN_DUA = booleanPreferencesKey("show_adhan_dua")
        val MORNING_HOUR = intPreferencesKey("morning_hour")
        val MORNING_MIN = intPreferencesKey("morning_min")
        val EVENING_HOUR = intPreferencesKey("evening_hour")
        val EVENING_MIN = intPreferencesKey("evening_min")
        // Salawat
        val SALAWAT_ENABLED = booleanPreferencesKey("salawat_enabled")
        val SALAWAT_FORMULA_ID = stringPreferencesKey("salawat_formula_id")
        val SALAWAT_VOICE_ID = stringPreferencesKey("salawat_voice_id")
        val SALAWAT_INTERVAL_MIN = intPreferencesKey("salawat_interval_min")
        val SALAWAT_SOUND = booleanPreferencesKey("salawat_sound")
        val SALAWAT_VOLUME = floatPreferencesKey("salawat_volume")
        val SALAWAT_VOICE_REPEAT = intPreferencesKey("salawat_voice_repeat")
        val SALAWAT_START_MODE = stringPreferencesKey("salawat_start_mode")
        val SALAWAT_START_HOUR = intPreferencesKey("salawat_start_hour")
        val SALAWAT_START_MIN = intPreferencesKey("salawat_start_min")
        val SALAWAT_END_HOUR = intPreferencesKey("salawat_end_hour")
        val SALAWAT_END_MIN = intPreferencesKey("salawat_end_min")
        val SALAWAT_POSITION = stringPreferencesKey("salawat_position")
        val SALAWAT_OVERRIDES_JSON = stringPreferencesKey("salawat_overrides_json")
        val SALAWAT_TOTAL = intPreferencesKey("salawat_total")
        // Floating Religious Ticker
        val TICKER_ENABLED = booleanPreferencesKey("ticker_enabled")
        val TICKER_CONTENT = stringPreferencesKey("ticker_content")
        val TICKER_INTERVAL_SEC = intPreferencesKey("ticker_interval_sec")
        val TICKER_POSITION = stringPreferencesKey("ticker_position")
        val TICKER_SHAPE = stringPreferencesKey("ticker_shape")
        val TICKER_SIZE = stringPreferencesKey("ticker_size")
        val PERMISSIONS_PROMPT_SHOWN = booleanPreferencesKey("permissions_prompt_shown")
        // Mushaf, Tafsir, Word Meanings & PDF
        val MUSHAF_ID = stringPreferencesKey("mushaf_id")
        val MUSHAF_LAYOUT = stringPreferencesKey("mushaf_layout")
        val MUSHAF_LINE_HEIGHT = floatPreferencesKey("mushaf_line_height")
        val TAFSIR_ID = stringPreferencesKey("tafsir_id")
        val SHOW_INLINE_TAFSIR = booleanPreferencesKey("show_inline_tafsir")
        val SHOW_WORD_MEANINGS = booleanPreferencesKey("show_word_meanings")
        val WORD_MEANINGS_STYLE = stringPreferencesKey("word_meanings_style")
        val PDF_MUSHAF_LIST = stringPreferencesKey("pdf_mushaf_list")
        val ACTIVE_PDF_MUSHAF_ID = stringPreferencesKey("active_pdf_mushaf_id")
        // Custom Adhkar & Per-Dhikr Schedule
        val ADHKAR_DISPLAY_WHEN = stringPreferencesKey("adhkar_display_when")
        val SLEEP_ADHKAR_NOTIFY = booleanPreferencesKey("sleep_adhkar_notify")
        val SLEEP_ADHKAR_HOUR = intPreferencesKey("sleep_adhkar_hour")
        val SLEEP_ADHKAR_MIN = intPreferencesKey("sleep_adhkar_min")
        val AFTER_PRAYER_NOTIFY = booleanPreferencesKey("after_prayer_notify")
        val FEATURED_DHIKR_ID = stringPreferencesKey("featured_dhikr_id")
        val DHIKR_CONFIGS_JSON = stringPreferencesKey("dhikr_configs_json")
        // Page Customization & Ordering
        val PAGE_LAYOUT_JSON = stringPreferencesKey("page_layout_json")
        // Quran TV Font/Color/Speed
        val QTV_FONT_ID = stringPreferencesKey("qtv_font_id")
        val QTV_COLOR_ID = stringPreferencesKey("qtv_color_id")
        val QTV_FONT_SIZE = floatPreferencesKey("qtv_font_size")
        val QTV_VERSE_VISIBLE = booleanPreferencesKey("qtv_verse_visible")
        val QTV_AYAH_NUM_VISIBLE = booleanPreferencesKey("qtv_ayah_num_visible")
        val QTV_VERSE_BOX_STYLE = stringPreferencesKey("qtv_verse_box_style")
        val QTV_AYAH_DURATION_SEC = floatPreferencesKey("qtv_ayah_duration_sec")
        val QTV_RECITATION_SPEED = floatPreferencesKey("qtv_recitation_speed")
        val QTV_TRANSITION_MS = intPreferencesKey("qtv_transition_ms")
        val QTV_MOTION_SPEED = floatPreferencesKey("qtv_motion_speed")
        val QTV_BACKDROP_ID = stringPreferencesKey("qtv_backdrop_id")
        val QTV_BACKDROP_DIM = floatPreferencesKey("qtv_backdrop_dim")
        val QTV_WORD_HIGHLIGHT = booleanPreferencesKey("qtv_word_highlight")
        // Imported M3U / IPTV Channels & Custom Audio Voices
        val IMPORTED_IPTV_JSON = stringPreferencesKey("imported_iptv_json")
        val IPTV_SOURCES_JSON = stringPreferencesKey("iptv_sources_json")
        val IPTV_AUTO_REFRESH = booleanPreferencesKey("iptv_auto_refresh")
        val IPTV_REFRESH_INTERVAL_HOURS = intPreferencesKey("iptv_refresh_interval_hours")
        val IPTV_LAST_GLOBAL_REFRESH_AT = longPreferencesKey("iptv_last_global_refresh_at")
        val CUSTOM_MUEZZIN_VOICES_JSON = stringPreferencesKey("custom_muezzin_voices_json")
        val CUSTOM_SALAWAT_VOICES_JSON = stringPreferencesKey("custom_salawat_voices_json")
        val ISLAMWEB_IMPORTED_JSON = stringPreferencesKey("islamweb_imported_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.READING_THEME]
        val readingTheme = ReadingTheme.entries.firstOrNull { it.name == themeStr }
            ?: if (prefs[Keys.NIGHT_MODE] == true) ReadingTheme.NIGHT else ReadingTheme.LIGHT
        UserPreferences(
            nightMode = prefs[Keys.NIGHT_MODE] ?: false,
            readingTheme = readingTheme,
            readerFontSizeSp = prefs[Keys.FONT_SIZE] ?: 24f,
            selectedCityId = prefs[Keys.CITY_ID] ?: "makkah",
            selectedMethodId = prefs[Keys.METHOD_ID] ?: "umm_al_qura",
            useCustomLocation = prefs[Keys.USE_CUSTOM_LOC] ?: false,
            customLatitude = prefs[Keys.CUSTOM_LAT] ?: 21.3891,
            customLongitude = prefs[Keys.CUSTOM_LON] ?: 39.8579,
            customLocationName = prefs[Keys.CUSTOM_LOC_NAME] ?: "موقعي على الخريطة",
            customTimeZoneId = prefs[Keys.CUSTOM_TZ_ID] ?: TimeZone.getDefault().id,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIFY] ?: true,
            fajrNotify = prefs[Keys.FAJR_NOTIFY] ?: true,
            dhuhrNotify = prefs[Keys.DHUHR_NOTIFY] ?: true,
            asrNotify = prefs[Keys.ASR_NOTIFY] ?: true,
            maghribNotify = prefs[Keys.MAGHRIB_NOTIFY] ?: true,
            ishaNotify = prefs[Keys.ISHA_NOTIFY] ?: true,
            morningAdhkarNotify = prefs[Keys.MORNING_NOTIFY] ?: true,
            eveningAdhkarNotify = prefs[Keys.EVENING_NOTIFY] ?: true,
            totalTasbihCount = prefs[Keys.TASBIH_TOTAL] ?: 0,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: "alafasy",
            selectedMuezzinId = prefs[Keys.MUEZZIN_ID] ?: "azan_001",
            customMuezzinVoices = MuezzinCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_MUEZZIN_VOICES_JSON].orEmpty()),
            adhanSoundMode = AdhanSoundMode.entries.firstOrNull { it.name == prefs[Keys.ADHAN_SOUND_MODE] }
                ?: AdhanSoundMode.FULL_ADHAN,
            preAdhanMinutes = prefs[Keys.PRE_ADHAN_MIN] ?: 0,
            adhanDisplayStyle = NotificationDisplayStyle.entries.firstOrNull { it.name == prefs[Keys.ADHAN_DISPLAY_STYLE] }
                ?: NotificationDisplayStyle.EXPANDED_CARD,
            showAdhanDuaInNotification = prefs[Keys.SHOW_ADHAN_DUA] ?: true,
            morningAdhkarHour = prefs[Keys.MORNING_HOUR] ?: 6,
            morningAdhkarMinute = prefs[Keys.MORNING_MIN] ?: 30,
            eveningAdhkarHour = prefs[Keys.EVENING_HOUR] ?: 17,
            eveningAdhkarMinute = prefs[Keys.EVENING_MIN] ?: 0,
            salawatEnabled = prefs[Keys.SALAWAT_ENABLED] ?: true,
            salawatFormulaId = prefs[Keys.SALAWAT_FORMULA_ID] ?: "salawat_1",
            salawatVoiceId = prefs[Keys.SALAWAT_VOICE_ID] ?: "salawat_bundled_01",
            customSalawatVoices = SalawatVoiceCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_SALAWAT_VOICES_JSON].orEmpty()),
            salawatIntervalMinutes = prefs[Keys.SALAWAT_INTERVAL_MIN] ?: 30,
            salawatSoundEnabled = prefs[Keys.SALAWAT_SOUND] ?: true,
            salawatVolume = (prefs[Keys.SALAWAT_VOLUME] ?: 0.85f).coerceIn(0.1f, 1.0f),
            salawatVoiceRepeatCount = (prefs[Keys.SALAWAT_VOICE_REPEAT] ?: 1).coerceIn(1, 3),
            salawatStartMode = SalawatStartMode.entries.firstOrNull { it.name == prefs[Keys.SALAWAT_START_MODE] }
                ?: SalawatStartMode.ALWAYS,
            salawatStartHour = prefs[Keys.SALAWAT_START_HOUR] ?: 6,
            salawatStartMinute = prefs[Keys.SALAWAT_START_MIN] ?: 0,
            salawatEndHour = prefs[Keys.SALAWAT_END_HOUR] ?: 22,
            salawatEndMinute = prefs[Keys.SALAWAT_END_MIN] ?: 30,
            salawatPosition = TickerPosition.entries.firstOrNull { it.name == prefs[Keys.SALAWAT_POSITION] }
                ?: TickerPosition.BOTTOM,
            salawatOverrides = SalawatCatalog.decodeOverrides(prefs[Keys.SALAWAT_OVERRIDES_JSON].orEmpty()),
            totalSalawatCount = prefs[Keys.SALAWAT_TOTAL] ?: 0,
            tickerEnabled = prefs[Keys.TICKER_ENABLED] ?: true,
            tickerContentType = TickerContentType.entries.firstOrNull { it.name == prefs[Keys.TICKER_CONTENT] }
                ?: TickerContentType.ALL,
            tickerIntervalSeconds = prefs[Keys.TICKER_INTERVAL_SEC] ?: 20,
            tickerPosition = TickerPosition.entries.firstOrNull { it.name == prefs[Keys.TICKER_POSITION] }
                ?: TickerPosition.TOP,
            tickerShape = TickerShape.entries.firstOrNull { it.name == prefs[Keys.TICKER_SHAPE] }
                ?: TickerShape.CARD,
            tickerSize = TickerSize.entries.firstOrNull { it.name == prefs[Keys.TICKER_SIZE] }
                ?: TickerSize.MEDIUM,
            permissionsPromptShown = prefs[Keys.PERMISSIONS_PROMPT_SHOWN] ?: false,
            selectedMushafId = prefs[Keys.MUSHAF_ID] ?: "uthmani",
            mushafLayoutStyle = MushafLayoutStyle.entries.firstOrNull { it.name == prefs[Keys.MUSHAF_LAYOUT] }
                ?: MushafLayoutStyle.AYAH_BY_AYAH,
            mushafLineHeightMultiplier = prefs[Keys.MUSHAF_LINE_HEIGHT] ?: 1.95f,
            selectedTafsirId = prefs[Keys.TAFSIR_ID] ?: "ar.muyassar",
            showInlineTafsir = prefs[Keys.SHOW_INLINE_TAFSIR] ?: false,
            showWordMeanings = prefs[Keys.SHOW_WORD_MEANINGS] ?: true,
            wordMeaningsStyle = WordMeaningsStyle.entries.firstOrNull { it.name == prefs[Keys.WORD_MEANINGS_STYLE] }
                ?: WordMeaningsStyle.SIRAJ,
            pdfMushafEditions = MushafTafsirCatalog.decodePdfList(prefs[Keys.PDF_MUSHAF_LIST].orEmpty()),
            activePdfMushafId = prefs[Keys.ACTIVE_PDF_MUSHAF_ID],
            adhkarDisplayWhen = AdhkarDisplayWhen.entries.firstOrNull { it.name == prefs[Keys.ADHKAR_DISPLAY_WHEN] }
                ?: AdhkarDisplayWhen.AUTO_BY_TIME,
            sleepAdhkarNotify = prefs[Keys.SLEEP_ADHKAR_NOTIFY] ?: true,
            sleepAdhkarHour = prefs[Keys.SLEEP_ADHKAR_HOUR] ?: 22,
            sleepAdhkarMinute = prefs[Keys.SLEEP_ADHKAR_MIN] ?: 30,
            afterPrayerAdhkarNotify = prefs[Keys.AFTER_PRAYER_NOTIFY] ?: true,
            featuredDhikrId = prefs[Keys.FEATURED_DHIKR_ID],
            dhikrConfigs = CustomAdhkarCatalog.decodeConfigs(prefs[Keys.DHIKR_CONFIGS_JSON].orEmpty()),
            pageLayout = PageLayoutSerializer.decode(prefs[Keys.PAGE_LAYOUT_JSON].orEmpty()),
            qtvFontId = prefs[Keys.QTV_FONT_ID] ?: "amiri",
            qtvColorId = prefs[Keys.QTV_COLOR_ID] ?: "white",
            qtvFontSizeSp = (prefs[Keys.QTV_FONT_SIZE] ?: 27f).coerceIn(16f, 48f),
            qtvVerseVisible = prefs[Keys.QTV_VERSE_VISIBLE] ?: true,
            qtvAyahNumberVisible = prefs[Keys.QTV_AYAH_NUM_VISIBLE] ?: true,
            qtvVerseBoxStyle = QuranTvVerseBoxStyle.entries.firstOrNull { it.name == prefs[Keys.QTV_VERSE_BOX_STYLE] }
                ?: QuranTvVerseBoxStyle.TRANSPARENT_GLOW,
            qtvAyahDurationSec = (prefs[Keys.QTV_AYAH_DURATION_SEC] ?: 6.5f).coerceIn(2f, 20f),
            qtvRecitationSpeed = (prefs[Keys.QTV_RECITATION_SPEED] ?: 1.0f).coerceIn(0.6f, 1.8f),
            qtvTransitionSpeedMs = (prefs[Keys.QTV_TRANSITION_MS] ?: 700).coerceIn(250, 1600),
            qtvBackdropMotionSpeed = (prefs[Keys.QTV_MOTION_SPEED] ?: 1.0f).coerceIn(0f, 2.2f),
            qtvBackdropId = prefs[Keys.QTV_BACKDROP_ID] ?: "clouds",
            qtvBackdropDim = (prefs[Keys.QTV_BACKDROP_DIM] ?: 0.45f).coerceIn(0.05f, 0.85f),
            qtvWordHighlightEnabled = prefs[Keys.QTV_WORD_HIGHLIGHT] ?: true,
            importedIptvChannels = M3uPlaylistParser.decodeVideoItems(prefs[Keys.IMPORTED_IPTV_JSON].orEmpty()),
            iptvSources = M3uPlaylistParser.decodeIptvSources(prefs[Keys.IPTV_SOURCES_JSON].orEmpty()),
            iptvAutoRefreshEnabled = prefs[Keys.IPTV_AUTO_REFRESH] ?: true,
            iptvRefreshIntervalHours = (prefs[Keys.IPTV_REFRESH_INTERVAL_HOURS] ?: 6).coerceIn(1, 24),
            iptvLastGlobalRefreshAt = prefs[Keys.IPTV_LAST_GLOBAL_REFRESH_AT] ?: 0L,
            islamwebImportedItems = IslamwebAudioRepository.decodeItems(prefs[Keys.ISLAMWEB_IMPORTED_JSON].orEmpty())
        )
    }

    suspend fun setNightMode(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.NIGHT_MODE] = enabled
            it[Keys.READING_THEME] = if (enabled) ReadingTheme.NIGHT.name else ReadingTheme.LIGHT.name
        }
    }

    suspend fun setReadingTheme(theme: ReadingTheme) {
        context.dataStore.edit {
            it[Keys.READING_THEME] = theme.name
            if (theme == ReadingTheme.NIGHT) {
                it[Keys.NIGHT_MODE] = true
            }
        }
    }

    suspend fun setReaderFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE] = sizeSp.coerceIn(16f, 40f) }
    }

    suspend fun setCity(cityId: String, methodId: String) {
        context.dataStore.edit {
            it[Keys.CITY_ID] = cityId
            it[Keys.METHOD_ID] = methodId
            it[Keys.USE_CUSTOM_LOC] = false
        }
    }

    suspend fun setCustomLocation(
        latitude: Double,
        longitude: Double,
        name: String,
        timeZoneId: String,
        methodId: String? = null
    ) {
        context.dataStore.edit {
            it[Keys.USE_CUSTOM_LOC] = true
            it[Keys.CUSTOM_LAT] = latitude.coerceIn(-89.9, 89.9)
            it[Keys.CUSTOM_LON] = longitude.coerceIn(-180.0, 180.0)
            it[Keys.CUSTOM_LOC_NAME] = name.trim().ifBlank { "موقعي على الخريطة" }
            it[Keys.CUSTOM_TZ_ID] = timeZoneId.ifBlank { TimeZone.getDefault().id }
            if (methodId != null) {
                it[Keys.METHOD_ID] = methodId
            }
        }
    }

    suspend fun setMethod(methodId: String) {
        context.dataStore.edit { it[Keys.METHOD_ID] = methodId }
    }

    suspend fun setLastReadSurah(number: Int) {
        context.dataStore.edit { it[Keys.LAST_SURAH] = number }
    }

    suspend fun setPrayerNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_NOTIFY] = enabled }
    }

    suspend fun setSinglePrayerNotify(key: String, enabled: Boolean) {
        context.dataStore.edit {
            when (key) {
                "fajr" -> it[Keys.FAJR_NOTIFY] = enabled
                "dhuhr" -> it[Keys.DHUHR_NOTIFY] = enabled
                "asr" -> it[Keys.ASR_NOTIFY] = enabled
                "maghrib" -> it[Keys.MAGHRIB_NOTIFY] = enabled
                "isha" -> it[Keys.ISHA_NOTIFY] = enabled
                "morning" -> it[Keys.MORNING_NOTIFY] = enabled
                "evening" -> it[Keys.EVENING_NOTIFY] = enabled
            }
        }
    }

    suspend fun incrementTotalTasbih() {
        context.dataStore.edit {
            it[Keys.TASBIH_TOTAL] = (it[Keys.TASBIH_TOTAL] ?: 0) + 1
        }
    }

    suspend fun setReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    // Muezzin & Adhan Display setters
    suspend fun setMuezzin(muezzinId: String) {
        context.dataStore.edit { it[Keys.MUEZZIN_ID] = muezzinId }
    }

    suspend fun setAdhanSoundMode(mode: AdhanSoundMode) {
        context.dataStore.edit { it[Keys.ADHAN_SOUND_MODE] = mode.name }
    }

    suspend fun setPreAdhanMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRE_ADHAN_MIN] = minutes }
    }

    suspend fun setAdhanDisplayStyle(style: NotificationDisplayStyle) {
        context.dataStore.edit { it[Keys.ADHAN_DISPLAY_STYLE] = style.name }
    }

    suspend fun setShowAdhanDua(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ADHAN_DUA] = show }
    }

    suspend fun setAdhkarTime(isMorning: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            if (isMorning) {
                it[Keys.MORNING_HOUR] = hour
                it[Keys.MORNING_MIN] = minute
            } else {
                it[Keys.EVENING_HOUR] = hour
                it[Keys.EVENING_MIN] = minute
            }
        }
    }

    // Salawat setters
    suspend fun setSalawatEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SALAWAT_ENABLED] = enabled }
    }

    suspend fun setSalawatFormula(formulaId: String) {
        context.dataStore.edit { it[Keys.SALAWAT_FORMULA_ID] = formulaId }
    }

    suspend fun setSalawatVoice(voiceId: String) {
        context.dataStore.edit { it[Keys.SALAWAT_VOICE_ID] = voiceId }
    }

    suspend fun setSalawatInterval(minutes: Int) {
        context.dataStore.edit { it[Keys.SALAWAT_INTERVAL_MIN] = minutes.coerceIn(1, 720) }
    }

    suspend fun setSalawatSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SALAWAT_SOUND] = enabled }
    }

    suspend fun setSalawatVolume(volume: Float) {
        context.dataStore.edit { it[Keys.SALAWAT_VOLUME] = volume.coerceIn(0.1f, 1.0f) }
    }

    suspend fun setSalawatVoiceRepeatCount(count: Int) {
        context.dataStore.edit { it[Keys.SALAWAT_VOICE_REPEAT] = count.coerceIn(1, 3) }
    }

    suspend fun setSalawatStartMode(mode: SalawatStartMode) {
        context.dataStore.edit { it[Keys.SALAWAT_START_MODE] = mode.name }
    }

    suspend fun setSalawatStartTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.SALAWAT_START_HOUR] = hour.coerceIn(0, 23)
            it[Keys.SALAWAT_START_MIN] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setSalawatEndTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.SALAWAT_END_HOUR] = hour.coerceIn(0, 23)
            it[Keys.SALAWAT_END_MIN] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setSalawatPosition(position: TickerPosition) {
        context.dataStore.edit { it[Keys.SALAWAT_POSITION] = position.name }
    }

    suspend fun upsertSalawatOverride(override: SalawatFormulaOverride) {
        context.dataStore.edit { prefs ->
            val current = SalawatCatalog.decodeOverrides(prefs[Keys.SALAWAT_OVERRIDES_JSON].orEmpty()).toMutableMap()
            current[override.id] = override
            prefs[Keys.SALAWAT_OVERRIDES_JSON] = SalawatCatalog.encodeOverrides(current)
            if (override.isCustomAdded) {
                prefs[Keys.SALAWAT_FORMULA_ID] = override.id
            }
        }
    }

    suspend fun removeSalawatOverride(id: String) {
        context.dataStore.edit { prefs ->
            val current = SalawatCatalog.decodeOverrides(prefs[Keys.SALAWAT_OVERRIDES_JSON].orEmpty()).toMutableMap()
            current.remove(id)
            prefs[Keys.SALAWAT_OVERRIDES_JSON] = SalawatCatalog.encodeOverrides(current)
            if (prefs[Keys.SALAWAT_FORMULA_ID] == id) {
                prefs[Keys.SALAWAT_FORMULA_ID] = "salawat_1"
            }
        }
    }

    suspend fun incrementSalawatCount() {
        context.dataStore.edit {
            it[Keys.SALAWAT_TOTAL] = (it[Keys.SALAWAT_TOTAL] ?: 0) + 1
        }
    }

    // Floating Religious Ticker setters
    suspend fun setTickerEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TICKER_ENABLED] = enabled }
    }

    suspend fun setTickerContentType(type: TickerContentType) {
        context.dataStore.edit { it[Keys.TICKER_CONTENT] = type.name }
    }

    suspend fun setTickerIntervalSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.TICKER_INTERVAL_SEC] = seconds.coerceIn(3, 600) }
    }

    suspend fun setTickerPosition(position: TickerPosition) {
        context.dataStore.edit { it[Keys.TICKER_POSITION] = position.name }
    }

    suspend fun setTickerShape(shape: TickerShape) {
        context.dataStore.edit { it[Keys.TICKER_SHAPE] = shape.name }
    }

    suspend fun setTickerSize(size: TickerSize) {
        context.dataStore.edit { it[Keys.TICKER_SIZE] = size.name }
    }

    suspend fun setPermissionsPromptShown(shown: Boolean) {
        context.dataStore.edit { it[Keys.PERMISSIONS_PROMPT_SHOWN] = shown }
    }

    // Mushaf, Tafsir, Word Meanings & PDF setters
    suspend fun setMushafEdition(mushafId: String) {
        context.dataStore.edit { it[Keys.MUSHAF_ID] = mushafId }
    }

    suspend fun setMushafLayoutStyle(layout: MushafLayoutStyle) {
        context.dataStore.edit { it[Keys.MUSHAF_LAYOUT] = layout.name }
    }

    suspend fun setMushafLineHeight(multiplier: Float) {
        context.dataStore.edit { it[Keys.MUSHAF_LINE_HEIGHT] = multiplier.coerceIn(1.5f, 2.6f) }
    }

    suspend fun setTafsirEdition(tafsirId: String) {
        context.dataStore.edit { it[Keys.TAFSIR_ID] = tafsirId }
    }

    suspend fun setShowInlineTafsir(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_INLINE_TAFSIR] = show }
    }

    suspend fun setShowWordMeanings(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_WORD_MEANINGS] = show }
    }

    suspend fun setWordMeaningsStyle(style: WordMeaningsStyle) {
        context.dataStore.edit { it[Keys.WORD_MEANINGS_STYLE] = style.name }
    }

    suspend fun addPdfMushaf(edition: PdfMushafEdition) {
        context.dataStore.edit { prefs ->
            val current = MushafTafsirCatalog.decodePdfList(prefs[Keys.PDF_MUSHAF_LIST].orEmpty())
                .filterNot { it.uriString == edition.uriString }
            val updated = listOf(edition) + current
            prefs[Keys.PDF_MUSHAF_LIST] = MushafTafsirCatalog.encodePdfList(updated)
            prefs[Keys.ACTIVE_PDF_MUSHAF_ID] = edition.id
        }
    }

    suspend fun removePdfMushaf(id: String) {
        context.dataStore.edit { prefs ->
            val current = MushafTafsirCatalog.decodePdfList(prefs[Keys.PDF_MUSHAF_LIST].orEmpty())
                .filterNot { it.id == id }
            prefs[Keys.PDF_MUSHAF_LIST] = MushafTafsirCatalog.encodePdfList(current)
            if (prefs[Keys.ACTIVE_PDF_MUSHAF_ID] == id) {
                if (current.isNotEmpty()) prefs[Keys.ACTIVE_PDF_MUSHAF_ID] = current.first().id
                else prefs.remove(Keys.ACTIVE_PDF_MUSHAF_ID)
            }
        }
    }

    suspend fun selectActivePdfMushaf(id: String) {
        context.dataStore.edit { it[Keys.ACTIVE_PDF_MUSHAF_ID] = id }
    }

    suspend fun updatePdfMushafPage(id: String, page: Int) {
        context.dataStore.edit { prefs ->
            val current = MushafTafsirCatalog.decodePdfList(prefs[Keys.PDF_MUSHAF_LIST].orEmpty())
            val updated = current.map { if (it.id == id) it.copy(lastPage = page) else it }
            prefs[Keys.PDF_MUSHAF_LIST] = MushafTafsirCatalog.encodePdfList(updated)
        }
    }

    // Custom Adhkar & Per-Dhikr Schedule setters
    suspend fun setAdhkarDisplayWhen(mode: AdhkarDisplayWhen) {
        context.dataStore.edit { it[Keys.ADHKAR_DISPLAY_WHEN] = mode.name }
    }

    suspend fun setSleepAdhkarNotify(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SLEEP_ADHKAR_NOTIFY] = enabled }
    }

    suspend fun setSleepAdhkarTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.SLEEP_ADHKAR_HOUR] = hour
            it[Keys.SLEEP_ADHKAR_MIN] = minute
        }
    }

    suspend fun setAfterPrayerAdhkarNotify(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AFTER_PRAYER_NOTIFY] = enabled }
    }

    suspend fun setFeaturedDhikrId(dhikrId: String?) {
        context.dataStore.edit {
            if (dhikrId == null) it.remove(Keys.FEATURED_DHIKR_ID)
            else it[Keys.FEATURED_DHIKR_ID] = dhikrId
        }
    }

    suspend fun upsertDhikrConfig(config: DhikrOverrideConfig) {
        context.dataStore.edit { prefs ->
            val current = CustomAdhkarCatalog.decodeConfigs(prefs[Keys.DHIKR_CONFIGS_JSON].orEmpty()).toMutableMap()
            current[config.id] = config
            prefs[Keys.DHIKR_CONFIGS_JSON] = CustomAdhkarCatalog.encodeConfigs(current)
        }
    }

    suspend fun deleteCustomDhikr(id: String) {
        context.dataStore.edit { prefs ->
            val current = CustomAdhkarCatalog.decodeConfigs(prefs[Keys.DHIKR_CONFIGS_JSON].orEmpty()).toMutableMap()
            current.remove(id)
            prefs[Keys.DHIKR_CONFIGS_JSON] = CustomAdhkarCatalog.encodeConfigs(current)
            if (prefs[Keys.FEATURED_DHIKR_ID] == id) {
                prefs.remove(Keys.FEATURED_DHIKR_ID)
            }
        }
    }

    // Page Customization & Ordering setters
    suspend fun updatePageLayout(transform: (PageLayoutConfig) -> PageLayoutConfig) {
        context.dataStore.edit { prefs ->
            val current = PageLayoutSerializer.decode(prefs[Keys.PAGE_LAYOUT_JSON].orEmpty())
            val updated = transform(current)
            prefs[Keys.PAGE_LAYOUT_JSON] = PageLayoutSerializer.encode(updated)
        }
    }

    // Quran TV Styling & Speed setters
    suspend fun setQtvFontId(fontId: String) {
        context.dataStore.edit { it[Keys.QTV_FONT_ID] = fontId }
    }

    suspend fun setQtvColorId(colorId: String) {
        context.dataStore.edit { it[Keys.QTV_COLOR_ID] = colorId }
    }

    suspend fun setQtvFontSizeSp(sizeSp: Float) {
        context.dataStore.edit { it[Keys.QTV_FONT_SIZE] = sizeSp.coerceIn(16f, 48f) }
    }

    suspend fun setQtvVerseVisible(visible: Boolean) {
        context.dataStore.edit { it[Keys.QTV_VERSE_VISIBLE] = visible }
    }

    suspend fun setQtvAyahNumberVisible(visible: Boolean) {
        context.dataStore.edit { it[Keys.QTV_AYAH_NUM_VISIBLE] = visible }
    }

    suspend fun setQtvVerseBoxStyle(style: QuranTvVerseBoxStyle) {
        context.dataStore.edit { it[Keys.QTV_VERSE_BOX_STYLE] = style.name }
    }

    suspend fun setQtvAyahDurationSec(sec: Float) {
        context.dataStore.edit { it[Keys.QTV_AYAH_DURATION_SEC] = sec.coerceIn(2f, 20f) }
    }

    suspend fun setQtvRecitationSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.QTV_RECITATION_SPEED] = speed.coerceIn(0.6f, 1.8f) }
    }

    suspend fun setQtvTransitionSpeedMs(ms: Int) {
        context.dataStore.edit { it[Keys.QTV_TRANSITION_MS] = ms.coerceIn(250, 1600) }
    }

    suspend fun setQtvBackdropMotionSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.QTV_MOTION_SPEED] = speed.coerceIn(0f, 2.2f) }
    }

    suspend fun setQtvBackdropId(backdropId: String) {
        context.dataStore.edit { it[Keys.QTV_BACKDROP_ID] = backdropId }
    }

    suspend fun setQtvBackdropDim(dim: Float) {
        context.dataStore.edit { it[Keys.QTV_BACKDROP_DIM] = dim.coerceIn(0.05f, 0.85f) }
    }

    // Imported M3U / IPTV Channels & Sources setters
    suspend fun addImportedIptvChannels(newChannels: List<VideoItem>) {
        if (newChannels.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = M3uPlaylistParser.decodeVideoItems(prefs[Keys.IMPORTED_IPTV_JSON].orEmpty())
            val merged = (newChannels + current)
                .distinctBy { it.streamUrl.trim().lowercase() }
            prefs[Keys.IMPORTED_IPTV_JSON] = M3uPlaylistParser.encodeVideoItems(merged)
        }
    }

    suspend fun replaceIptvChannelsForSource(sourceId: String, newChannels: List<VideoItem>) {
        context.dataStore.edit { prefs ->
            val current = M3uPlaylistParser.decodeVideoItems(prefs[Keys.IMPORTED_IPTV_JSON].orEmpty())
                .filterNot { it.sourcePlaylistId == sourceId }
            val merged = (newChannels + current)
                .distinctBy { it.streamUrl.trim().lowercase() }
            prefs[Keys.IMPORTED_IPTV_JSON] = M3uPlaylistParser.encodeVideoItems(merged)
        }
    }

    suspend fun removeImportedIptvChannel(channelId: String) {
        context.dataStore.edit { prefs ->
            val current = M3uPlaylistParser.decodeVideoItems(prefs[Keys.IMPORTED_IPTV_JSON].orEmpty())
                .filterNot { it.id == channelId }
            prefs[Keys.IMPORTED_IPTV_JSON] = M3uPlaylistParser.encodeVideoItems(current)
        }
    }

    suspend fun clearImportedIptvChannels() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.IMPORTED_IPTV_JSON)
        }
    }

    suspend fun upsertIptvSource(source: IptvSource) {
        context.dataStore.edit { prefs ->
            val current = M3uPlaylistParser.decodeIptvSources(prefs[Keys.IPTV_SOURCES_JSON].orEmpty())
                .filterNot { it.id == source.id }
            prefs[Keys.IPTV_SOURCES_JSON] = M3uPlaylistParser.encodeIptvSources(listOf(source) + current)
        }
    }

    suspend fun removeIptvSourceAndChannels(sourceId: String) {
        context.dataStore.edit { prefs ->
            val sources = M3uPlaylistParser.decodeIptvSources(prefs[Keys.IPTV_SOURCES_JSON].orEmpty())
                .filterNot { it.id == sourceId }
            prefs[Keys.IPTV_SOURCES_JSON] = M3uPlaylistParser.encodeIptvSources(sources)
            val channels = M3uPlaylistParser.decodeVideoItems(prefs[Keys.IMPORTED_IPTV_JSON].orEmpty())
                .filterNot { it.sourcePlaylistId == sourceId }
            prefs[Keys.IMPORTED_IPTV_JSON] = M3uPlaylistParser.encodeVideoItems(channels)
        }
    }

    suspend fun setIptvAutoRefresh(enabled: Boolean, intervalHours: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IPTV_AUTO_REFRESH] = enabled
            prefs[Keys.IPTV_REFRESH_INTERVAL_HOURS] = intervalHours.coerceIn(1, 24)
        }
    }

    suspend fun setIptvLastGlobalRefreshAt(timestampMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.IPTV_LAST_GLOBAL_REFRESH_AT] = timestampMs
        }
    }

    // Custom Muezzin & Salawat audio voices setters
    suspend fun addCustomMuezzinVoice(voice: MuezzinVoice) {
        context.dataStore.edit { prefs ->
            val current = MuezzinCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_MUEZZIN_VOICES_JSON].orEmpty())
                .filterNot { it.id == voice.id }
            prefs[Keys.CUSTOM_MUEZZIN_VOICES_JSON] = MuezzinCatalog.encodeCustomVoices(listOf(voice) + current)
            prefs[Keys.MUEZZIN_ID] = voice.id
        }
    }

    suspend fun removeCustomMuezzinVoice(voiceId: String) {
        context.dataStore.edit { prefs ->
            val current = MuezzinCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_MUEZZIN_VOICES_JSON].orEmpty())
                .filterNot { it.id == voiceId }
            prefs[Keys.CUSTOM_MUEZZIN_VOICES_JSON] = MuezzinCatalog.encodeCustomVoices(current)
            if (prefs[Keys.MUEZZIN_ID] == voiceId) {
                prefs[Keys.MUEZZIN_ID] = "azan_001"
            }
        }
    }

    suspend fun addCustomSalawatVoice(voice: SalawatVoiceOption) {
        context.dataStore.edit { prefs ->
            val current = SalawatVoiceCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_SALAWAT_VOICES_JSON].orEmpty())
                .filterNot { it.id == voice.id }
            prefs[Keys.CUSTOM_SALAWAT_VOICES_JSON] = SalawatVoiceCatalog.encodeCustomVoices(listOf(voice) + current)
            prefs[Keys.SALAWAT_VOICE_ID] = voice.id
        }
    }

    suspend fun removeCustomSalawatVoice(voiceId: String) {
        context.dataStore.edit { prefs ->
            val current = SalawatVoiceCatalog.decodeCustomVoices(prefs[Keys.CUSTOM_SALAWAT_VOICES_JSON].orEmpty())
                .filterNot { it.id == voiceId }
            prefs[Keys.CUSTOM_SALAWAT_VOICES_JSON] = SalawatVoiceCatalog.encodeCustomVoices(current)
            if (prefs[Keys.SALAWAT_VOICE_ID] == voiceId) {
                prefs[Keys.SALAWAT_VOICE_ID] = "salawat_bundled_01"
            }
        }
    }

    suspend fun setQtvWordHighlightEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.QTV_WORD_HIGHLIGHT] = enabled
        }
    }

    suspend fun addIslamwebImportedItems(newItems: List<IslamwebAudioItem>) {
        context.dataStore.edit { prefs ->
            val current = IslamwebAudioRepository.decodeItems(prefs[Keys.ISLAMWEB_IMPORTED_JSON].orEmpty())
            val existingUrls = newItems.map { it.streamUrl }.toSet()
            val merged = newItems + current.filterNot { it.streamUrl in existingUrls }
            prefs[Keys.ISLAMWEB_IMPORTED_JSON] = IslamwebAudioRepository.encodeItems(merged.take(300))
        }
    }

    suspend fun removeIslamwebImportedItem(itemId: String) {
        context.dataStore.edit { prefs ->
            val current = IslamwebAudioRepository.decodeItems(prefs[Keys.ISLAMWEB_IMPORTED_JSON].orEmpty())
                .filterNot { it.id == itemId }
            prefs[Keys.ISLAMWEB_IMPORTED_JSON] = IslamwebAudioRepository.encodeItems(current)
        }
    }
}
