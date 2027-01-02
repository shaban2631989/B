package com.example.ui

import android.app.Application
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.AudioTrack
import com.example.data.audio.IslamicAudioPlayer
import com.example.data.audio.IptvSource
import com.example.data.audio.IptvSourceType
import com.example.data.audio.LiveChannelResolver
import com.example.data.audio.M3uPlaylistParser
import com.example.data.audio.MediaCatalog
import com.example.data.audio.VideoItem
import com.example.data.content.MuezzinVoice
import com.example.data.content.SalawatVoiceOption
import com.example.data.weather.CityWeatherState
import com.example.data.weather.WeatherService
import com.example.data.content.AdhanSoundMode
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.DhikrOverrideConfig
import com.example.data.content.EffectiveDhikrItem
import com.example.data.content.IslamwebAudioRepository
import com.example.data.content.MuezzinCatalog
import com.example.data.content.NotificationDisplayStyle
import com.example.data.content.SalawatCatalog
import com.example.data.content.SalawatFormulaOverride
import com.example.data.content.SalawatStartMode
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.content.TickerContentType
import com.example.data.content.TickerPosition
import com.example.data.content.TickerShape
import com.example.data.content.TickerSize
import com.example.data.local.AppDatabase
import com.example.data.local.AppPreferences
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PageLayoutConfig
import com.example.data.local.UserPreferences
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.IslamicCities
import com.example.data.prayer.PrayerTimeCalculator
import android.content.Intent
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.media3.common.AudioAttributes as Media3AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.quran.Ayah
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.PdfMushafEdition
import com.example.data.quran.QuranAudioCacheManager
import com.example.data.quran.QuranIndex
import com.example.data.quran.QuranRepository
import com.example.data.quran.QuranTvCatalog
import com.example.data.quran.QuranWordTimingLoader
import com.example.data.quran.WordSegment
import com.example.data.quran.QuranTvVerseBoxStyle
import com.example.data.quran.SurahLoadResult
import com.example.data.quran.WordMeaningsStyle
import com.example.notifications.AdhanReminderReceiver
import com.example.notifications.NotificationScheduler
import com.example.permissions.AppPermissionHelper
import com.example.ui.theme.ReadingTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

enum class MainTab(val titleAr: String) {
    HOME("الرئيسية"),
    QURAN("القرآن"),
    LIBRARY("المكتبة"),
    AUDIO("الإذاعة"),
    MEDIA("فيديو/MP3"),
    SETTINGS("الإعدادات")
}

sealed class LibraryDestination {
    data object Hub : LibraryDestination()
    data class Adhkar(val initialTab: Int = 0) : LibraryDestination()
    data object Stories : LibraryDestination()
    data object Nawawi : LibraryDestination()
    data object Lectures : LibraryDestination()
    data object OfflineAudio : LibraryDestination()
    data object Hisn : LibraryDestination()
    data object Ruqyah : LibraryDestination()
    data object Tasbih : LibraryDestination()
    data object PrayerTimes : LibraryDestination()
    data object Bookmarks : LibraryDestination()
    data object IslamwebAudio : LibraryDestination()
}

data class QuranReaderState(
    val selectedSurahNumber: Int? = null,
    val isLoading: Boolean = false,
    val verses: List<Ayah> = emptyList(),
    val tafsirByAyah: Map<Int, String> = emptyMap(),
    val selectedAyahForStudy: Ayah? = null,
    val viewingPdfMushafId: String? = null,
    val isOfflineCached: Boolean = false,
    val errorAr: String? = null
)

data class QuranTvState(
    val isOpen: Boolean = false,
    val isFullscreen: Boolean = false,
    val selectedTab: Int = 0, // 0=آيات, 1=سورة, 2=جزء, 3=القارئ, 4=الخلفية, 5=الخط والمظهر
    val surahNumber: Int = 1,
    val currentAyahIndex: Int = 0,
    val verses: List<Ayah> = emptyList(),
    val tafsirByAyah: Map<Int, String> = emptyMap(),
    val reciterId: String = "sudais",
    val backdropId: String = "clouds",
    val fontId: String = "amiri",
    val colorId: String = "white",
    val fontSizeSp: Float = 27f,
    val verseVisible: Boolean = true,
    val ayahNumberVisible: Boolean = true,
    val verseBoxStyle: QuranTvVerseBoxStyle = QuranTvVerseBoxStyle.TRANSPARENT_GLOW,
    val ayahDurationSec: Float = 6.5f,
    val recitationSpeed: Float = 1.0f,
    val transitionSpeedMs: Int = 700,
    val backdropMotionSpeed: Float = 1.0f,
    val backdropDim: Float = 0.45f,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isLoadingVerses: Boolean = false,
    val showTafsirOverlay: Boolean = false,
    val isOfflineVisualMode: Boolean = false,
    val playInBackground: Boolean = true,
    val isBackgroundActive: Boolean = false,
    val isAyahCached: Boolean = false,
    val cachedFilesCount: Int = 0,
    val cacheSizeText: String = "٠ ميجابايت",
    val customBackdropUri: String? = null,
    val statusBannerAr: String? = null,
    val errorAr: String? = null,
    val isSmartTv: Boolean = false,
    val wordHighlightEnabled: Boolean = true,
    val currentWordIndex: Int = -1,
    val wordSegmentsByAyah: Map<Int, List<WordSegment>> = emptyMap(),
    val verseAnimationStyle: String = "zoom_glow"
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val db = AppDatabase.getInstance(appContext)
    private val dao = db.islamicDao()
    private val prefsRepo = AppPreferences(appContext)
    private val quranRepo = QuranRepository(dao)
    val audioPlayer = IslamicAudioPlayer(appContext, dao)

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloadedAudio: StateFlow<List<DownloadedAudioEntity>> = dao.observeDownloadedAudio()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerState: StateFlow<AudioPlayerState> = audioPlayer.state

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _libraryDestination = MutableStateFlow<LibraryDestination>(LibraryDestination.Hub)
    val libraryDestination: StateFlow<LibraryDestination> = _libraryDestination.asStateFlow()

    private val _prayerSchedule = MutableStateFlow(computeSchedule(UserPreferences()))
    val prayerSchedule: StateFlow<DailyPrayerSchedule> = _prayerSchedule.asStateFlow()

    private val _quranState = MutableStateFlow(QuranReaderState())
    val quranState: StateFlow<QuranReaderState> = _quranState.asStateFlow()

    private val _showNowPlayingSheet = MutableStateFlow(false)
    val showNowPlayingSheet: StateFlow<Boolean> = _showNowPlayingSheet.asStateFlow()

    private val _showSalawatPopup = MutableStateFlow(false)
    val showSalawatPopup: StateFlow<Boolean> = _showSalawatPopup.asStateFlow()

    private val _dueDhikrPopup = MutableStateFlow<EffectiveDhikrItem?>(null)
    val dueDhikrPopup: StateFlow<EffectiveDhikrItem?> = _dueDhikrPopup.asStateFlow()

    private val _adhanPreviewLoading = MutableStateFlow(false)
    val adhanPreviewLoading: StateFlow<Boolean> = _adhanPreviewLoading.asStateFlow()

    private val _weatherState = MutableStateFlow(CityWeatherState(isLoading = true))
    val weatherState: StateFlow<CityWeatherState> = _weatherState.asStateFlow()

    private val _localMp3Playlist = MutableStateFlow<List<AudioTrack>>(emptyList())
    val localMp3Playlist: StateFlow<List<AudioTrack>> = _localMp3Playlist.asStateFlow()

    private val _localVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val localVideos: StateFlow<List<VideoItem>> = _localVideos.asStateFlow()

    private val _resolvedBaseChannels = MutableStateFlow(MediaCatalog.islamicVideoChannels)
    val videoChannels: StateFlow<List<VideoItem>> = combine(
        _resolvedBaseChannels,
        preferences
    ) { base, prefs ->
        (prefs.importedIptvChannels + base).distinctBy { it.id }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = MediaCatalog.islamicVideoChannels
    )

    private val _isSyncingChannels = MutableStateFlow(false)
    val isSyncingChannels: StateFlow<Boolean> = _isSyncingChannels.asStateFlow()

    private val _isImportingIptv = MutableStateFlow(false)
    val isImportingIptv: StateFlow<Boolean> = _isImportingIptv.asStateFlow()

    private val _iptvImportStatus = MutableStateFlow<String?>(null)
    val iptvImportStatus: StateFlow<String?> = _iptvImportStatus.asStateFlow()

    private val _activeVideo = MutableStateFlow<VideoItem?>(MediaCatalog.islamicVideoChannels.first())
    val activeVideo: StateFlow<VideoItem?> = _activeVideo.asStateFlow()

    private val _mediaSubTab = MutableStateFlow(0) // 0 = Video, 1 = MP3
    val mediaSubTab: StateFlow<Int> = _mediaSubTab.asStateFlow()

    private val _quranTvState = MutableStateFlow(QuranTvState())
    val quranTvState: StateFlow<QuranTvState> = _quranTvState.asStateFlow()

    private var qtvExoPlayer: ExoPlayer? = null
    private var qtvLoadedSurah: Int = -1
    private var qtvLoadedReciterId: String = ""
    private var qtvPrefetchJob: Job? = null
    private var qtvVisualTimerJob: Job? = null
    private var qtvWordSyncJob: Job? = null
    private var qtvWordSegmentsJob: Job? = null
    private var qtvBannerJob: Job? = null
    private var qtvPlayToken: Long = 0L

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale.forLanguageTag("ar"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }

        // Auto-sync live Quran & Islamic TV stream links in the background
        refreshLiveVideoChannels()
        refreshQuranTvCacheStats()

        // 24/7 Automatic IPTV & live channels refresh loop
        viewModelScope.launch {
            delay(15_000L) // let preferences emit initial values first
            while (isActive) {
                val prefs = preferences.value
                if (prefs.iptvAutoRefreshEnabled) {
                    val now = System.currentTimeMillis()
                    val globalIntervalMs = prefs.iptvRefreshIntervalHours.coerceIn(1, 24) * 3_600_000L
                    if (now - prefs.iptvLastGlobalRefreshAt >= globalIntervalMs) {
                        refreshLiveVideoChannels()
                        runCatching { prefsRepo.setIptvLastGlobalRefreshAt(now) }
                    }
                    prefs.iptvSources
                        .filter { it.autoRefreshEnabled }
                        .forEach { src ->
                            val srcIntervalMs = src.refreshIntervalHours.coerceIn(1, 24) * 3_600_000L
                            if (now - src.lastUpdatedAt >= srcIntervalMs) {
                                refreshIptvSourceInternal(src, showBanner = false)
                            }
                        }
                }
                delay(60_000L)
            }
        }

        // Keep prayer countdown ticking smoothly every second
        viewModelScope.launch {
            while (isActive) {
                _prayerSchedule.value = computeSchedule(preferences.value)
                delay(1000L)
            }
        }

        // Reschedule notifications and refresh live weather whenever preferences/city change
        var lastWeatherKey: String? = null
        viewModelScope.launch {
            preferences.collect { prefs ->
                val sched = computeSchedule(prefs)
                _prayerSchedule.value = sched
                runCatching { NotificationScheduler.scheduleAll(appContext, sched, prefs) }
                val weatherKey = if (prefs.useCustomLocation) {
                    "custom:${prefs.customLatitude}:${prefs.customLongitude}"
                } else {
                    prefs.selectedCityId
                }
                if (weatherKey != lastWeatherKey) {
                    lastWeatherKey = weatherKey
                    refreshWeather(prefs.selectedCityId)
                }
                _quranTvState.update {
                    it.copy(
                        backdropId = prefs.qtvBackdropId,
                        fontId = prefs.qtvFontId,
                        colorId = prefs.qtvColorId,
                        fontSizeSp = prefs.qtvFontSizeSp,
                        verseVisible = prefs.qtvVerseVisible,
                        ayahNumberVisible = prefs.qtvAyahNumberVisible,
                        verseBoxStyle = prefs.qtvVerseBoxStyle,
                        ayahDurationSec = prefs.qtvAyahDurationSec,
                        recitationSpeed = prefs.qtvRecitationSpeed,
                        transitionSpeedMs = prefs.qtvTransitionSpeedMs,
                        backdropMotionSpeed = prefs.qtvBackdropMotionSpeed,
                        backdropDim = prefs.qtvBackdropDim
                    )
                }
            }
        }

        // In-app Salawat reminder loop based on user's configured interval & start schedule
        viewModelScope.launch {
            while (isActive) {
                val prefs = preferences.value
                val intervalMs = (prefs.salawatIntervalMinutes.coerceAtLeast(1) * 60_000L)
                delay(intervalMs)
                val latest = preferences.value
                if (latest.salawatEnabled &&
                    SalawatCatalog.isWithinSchedule(
                        mode = latest.salawatStartMode,
                        startHour = latest.salawatStartHour,
                        startMinute = latest.salawatStartMinute,
                        endHour = latest.salawatEndHour,
                        endMinute = latest.salawatEndMinute
                    )
                ) {
                    triggerSalawatReminder(sendSystemNotification = false)
                }
            }
        }

        // Per-Dhikr scheduled time watcher (displays the Dhikr automatically at its scheduled minute)
        viewModelScope.launch {
            var lastTriggeredKey = ""
            while (isActive) {
                val cal = java.util.Calendar.getInstance()
                val h = cal.get(java.util.Calendar.HOUR_OF_DAY)
                val m = cal.get(java.util.Calendar.MINUTE)
                val minuteKey = "${cal.get(java.util.Calendar.DAY_OF_YEAR)}_${h}_${m}"
                val due = CustomAdhkarCatalog.allEffectiveItems(preferences.value.dhikrConfigs)
                    .firstOrNull { entry ->
                        entry.enabled && entry.scheduledHour == h && (entry.scheduledMinute ?: 0) == m
                    }
                if (due != null) {
                    val fullKey = "${due.item.id}_$minuteKey"
                    if (fullKey != lastTriggeredKey) {
                        lastTriggeredKey = fullKey
                        _dueDhikrPopup.value = due
                    }
                }
                delay(20_000L)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        releaseQuranTvPlayer()
        tts?.stop()
        tts?.shutdown()
    }

    private fun computeSchedule(prefs: UserPreferences): DailyPrayerSchedule {
        val city = IslamicCities.resolveEffectiveCity(
            selectedCityId = prefs.selectedCityId,
            useCustomLocation = prefs.useCustomLocation,
            customLat = prefs.customLatitude,
            customLon = prefs.customLongitude,
            customName = prefs.customLocationName,
            customTimeZoneId = prefs.customTimeZoneId
        )
        val method = CalculationMethod.entries.firstOrNull { it.id == prefs.selectedMethodId }
            ?: city.defaultMethod
        return PrayerTimeCalculator.calculateSchedule(city, method)
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        if (tab == MainTab.LIBRARY) {
            _libraryDestination.value = LibraryDestination.Hub
        }
    }

    fun openLibrarySection(destination: LibraryDestination) {
        _selectedTab.value = MainTab.LIBRARY
        _libraryDestination.value = destination
    }

    fun backFromLibrarySection() {
        _libraryDestination.value = LibraryDestination.Hub
    }

    fun openSurah(surahNumber: Int) {
        _selectedTab.value = MainTab.QURAN
        viewModelScope.launch {
            prefsRepo.setLastReadSurah(surahNumber)
            val currentPrefs = preferences.value
            _quranState.update {
                it.copy(
                    selectedSurahNumber = surahNumber,
                    isLoading = true,
                    selectedAyahForStudy = null,
                    viewingPdfMushafId = null,
                    errorAr = null
                )
            }
            when (
                val result = quranRepo.loadSurahVerses(
                    surahNumber = surahNumber,
                    mushafEditionId = currentPrefs.selectedMushafId,
                    tafsirEditionId = currentPrefs.selectedTafsirId
                )
            ) {
                is SurahLoadResult.Success -> {
                    _quranState.update {
                        it.copy(
                            selectedSurahNumber = surahNumber,
                            isLoading = false,
                            verses = result.verses,
                            tafsirByAyah = result.tafsirByAyah,
                            isOfflineCached = result.isFromOfflineCache
                        )
                    }
                }
                is SurahLoadResult.Error -> {
                    _quranState.update {
                        it.copy(
                            selectedSurahNumber = surahNumber,
                            isLoading = false,
                            errorAr = result.messageAr
                        )
                    }
                }
            }
        }
    }

    fun closeSurahReader() {
        _quranState.update { it.copy(selectedSurahNumber = null, selectedAyahForStudy = null) }
    }

    fun toggleNightMode() {
        viewModelScope.launch {
            prefsRepo.setNightMode(!preferences.value.nightMode)
        }
    }

    fun setNightMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNightMode(enabled) }
    }

    fun setReadingTheme(theme: ReadingTheme) {
        viewModelScope.launch { prefsRepo.setReadingTheme(theme) }
    }

    fun adjustFontSize(delta: Float) {
        viewModelScope.launch {
            prefsRepo.setReaderFontSize(preferences.value.readerFontSizeSp + delta)
        }
    }

    fun selectCity(cityId: String) {
        val city = IslamicCities.byId(cityId)
        viewModelScope.launch {
            prefsRepo.setCity(city.id, city.defaultMethod.id)
        }
    }

    fun selectMethod(methodId: String) {
        viewModelScope.launch { prefsRepo.setMethod(methodId) }
    }

    fun setPrayerNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setPrayerNotificationsEnabled(enabled) }
    }

    fun setSinglePrayerNotify(key: String, enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSinglePrayerNotify(key, enabled) }
    }

    fun incrementTasbih() {
        viewModelScope.launch {
            prefsRepo.incrementTotalTasbih()
            com.example.widget.WidgetUpdateHelper.updateTasbih(appContext, preferences.value.totalTasbihCount + 1, null)
        }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch { prefsRepo.setReciter(reciterId) }
    }

    // Muezzin & Adhan Display Actions
    fun selectMuezzin(muezzinId: String) {
        viewModelScope.launch { prefsRepo.setMuezzin(muezzinId) }
    }

    fun previewMuezzinVoice(muezzinId: String) {
        val voice = MuezzinCatalog.byId(muezzinId, preferences.value.customMuezzinVoices)
        viewModelScope.launch {
            _adhanPreviewLoading.value = true
            val track = MuezzinCatalog.resolveAdhanTrack(voice, appContext.packageName)
            _adhanPreviewLoading.value = false
            if (track != null) {
                audioPlayer.play(track, listOf(track))
            } else {
                // Offline fallback via Arabic TTS Adhan call
                if (ttsReady) {
                    tts?.speak(
                        "الله أكبر الله أكبر، أشهد أن لا إله إلا الله، أشهد أن محمداً رسول الله، حي على الصلاة، حي على الفلاح، الله أكبر الله أكبر، لا إله إلا الله",
                        TextToSpeech.QUEUE_FLUSH,
                        null,
                        "adhan_preview"
                    )
                }
            }
        }
    }

    fun importCustomMuezzinAudio(uri: Uri, onResult: (String) -> Unit = {}) {
        viewModelScope.launch {
            runCatching {
                val rawName = queryDisplayName(uri)
                    ?.substringBeforeLast('.')
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: "أذان مخصص"
                val destFile = copyAudioUriToAppDir(uri, "custom_adhan", "azan_custom_${System.currentTimeMillis()}")
                val voice = MuezzinVoice(
                    id = "custom_azan_${System.currentTimeMillis()}",
                    nameAr = rawName,
                    mosqueOrStyleAr = "ملف صوتي مضاف • يعمل بدون إنترنت",
                    archiveCollectionId = null,
                    fileKeyword = null,
                    rawResId = null,
                    localFilePath = destFile.absolutePath,
                    isCustomImported = true
                )
                prefsRepo.addCustomMuezzinVoice(voice)
                onResult("تمت إضافة الأذان «$rawName» وتعيينه للمؤذن بنجاح.")
            }.onFailure { err ->
                onResult("تعذّر استيراد الملف الصوتي: ${err.localizedMessage ?: "تأكد من سلامة الملف"}")
            }
        }
    }

    fun removeCustomMuezzinVoice(voiceId: String) {
        viewModelScope.launch {
            val target = preferences.value.customMuezzinVoices.firstOrNull { it.id == voiceId }
            target?.localFilePath?.let { path ->
                runCatching { File(path).delete() }
            }
            prefsRepo.removeCustomMuezzinVoice(voiceId)
        }
    }

    private suspend fun copyAudioUriToAppDir(uri: Uri, dirName: String, baseFileName: String): File =
        withContext(Dispatchers.IO) {
            val ext = queryDisplayName(uri)
                ?.substringAfterLast('.', "")
                ?.lowercase()
                ?.takeIf { it in setOf("mp3", "m4a", "wav", "ogg", "aac", "flac") }
                ?: "mp3"
            val dir = File(appContext.filesDir, dirName).apply { if (!exists()) mkdirs() }
            val dest = File(dir, "$baseFileName.$ext")
            val input = appContext.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("تعذّر فتح الملف الصوتي")
            input.use { src ->
                dest.outputStream().use { out -> src.copyTo(out) }
            }
            if (!dest.exists() || dest.length() == 0L) {
                throw IllegalStateException("الملف الصوتي فارغ")
            }
            dest
        }

    fun setAdhanSoundMode(mode: AdhanSoundMode) {
        viewModelScope.launch { prefsRepo.setAdhanSoundMode(mode) }
    }

    fun setPreAdhanMinutes(minutes: Int) {
        viewModelScope.launch { prefsRepo.setPreAdhanMinutes(minutes) }
    }

    fun setAdhanDisplayStyle(style: NotificationDisplayStyle) {
        viewModelScope.launch { prefsRepo.setAdhanDisplayStyle(style) }
    }

    fun setShowAdhanDua(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowAdhanDua(show) }
    }

    fun setAdhkarTime(isMorning: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch { prefsRepo.setAdhkarTime(isMorning, hour, minute) }
    }

    // Salawat ("صلِّ على النبي ﷺ") Actions
    fun setSalawatEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSalawatEnabled(enabled) }
    }

    fun setSalawatFormula(formulaId: String) {
        viewModelScope.launch { prefsRepo.setSalawatFormula(formulaId) }
    }

    fun setSalawatVoice(voiceId: String) {
        viewModelScope.launch { prefsRepo.setSalawatVoice(voiceId) }
        previewSalawatVoice(
            formulaId = preferences.value.salawatFormulaId,
            voiceIdOverride = voiceId
        )
    }

    fun setSalawatInterval(minutes: Int) {
        viewModelScope.launch { prefsRepo.setSalawatInterval(minutes) }
    }

    fun setSalawatSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSalawatSoundEnabled(enabled) }
    }

    fun setSalawatVolume(volume: Float) {
        viewModelScope.launch { prefsRepo.setSalawatVolume(volume) }
    }

    fun setSalawatVoiceRepeatCount(count: Int) {
        viewModelScope.launch { prefsRepo.setSalawatVoiceRepeatCount(count) }
    }

    fun setSalawatStartMode(mode: SalawatStartMode) {
        viewModelScope.launch { prefsRepo.setSalawatStartMode(mode) }
    }

    fun setSalawatStartTime(hour: Int, minute: Int) {
        viewModelScope.launch { prefsRepo.setSalawatStartTime(hour, minute) }
    }

    fun setSalawatEndTime(hour: Int, minute: Int) {
        viewModelScope.launch { prefsRepo.setSalawatEndTime(hour, minute) }
    }

    fun setSalawatPosition(position: TickerPosition) {
        viewModelScope.launch { prefsRepo.setSalawatPosition(position) }
    }

    fun upsertSalawatOverride(override: SalawatFormulaOverride) {
        viewModelScope.launch { prefsRepo.upsertSalawatOverride(override) }
    }

    fun removeSalawatOverride(id: String) {
        viewModelScope.launch { prefsRepo.removeSalawatOverride(id) }
    }

    fun confirmAndCountSalawat() {
        viewModelScope.launch {
            prefsRepo.incrementSalawatCount()
            _showSalawatPopup.value = false
        }
    }

    fun dismissSalawatPopup() {
        _showSalawatPopup.value = false
    }

    fun previewSalawatVoice(formulaId: String? = null, voiceIdOverride: String? = null) {
        val prefs = preferences.value
        val formula = SalawatCatalog.byId(formulaId ?: prefs.salawatFormulaId, prefs.salawatOverrides)
        val voice = SalawatVoiceCatalog.byId(voiceIdOverride ?: prefs.salawatVoiceId, prefs.customSalawatVoices)
        val humanTrack = AudioTrack(
            id = "salawat_human_${voice.id}_${formula.id}",
            titleAr = "صلِّ على النبي ﷺ: ${formula.textAr.take(36)}",
            subtitleAr = voice.styleAr,
            reciterOrSourceAr = when {
                voice.rawResId != null -> "${voice.nameAr} • مدمج بدون إنترنت"
                voice.isCustomImported -> "${voice.nameAr} • ملف مضاف"
                else -> "${voice.nameAr} • تسجيل بشري حقيقي"
            },
            category = AudioCategory.ADHKAR,
            streamUrl = SalawatVoiceCatalog.resolveStreamUrl(voice, appContext.packageName),
            isLiveRadio = false
        )
        playTrack(humanTrack, listOf(humanTrack))
    }

    fun importCustomSalawatAudio(uri: Uri, onResult: (String) -> Unit = {}) {
        viewModelScope.launch {
            runCatching {
                val rawName = queryDisplayName(uri)
                    ?.substringBeforeLast('.')
                    ?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: "صلاة على النبي ﷺ مخصصة"
                val destFile = copyAudioUriToAppDir(uri, "custom_salawat", "salawat_custom_${System.currentTimeMillis()}")
                val voice = SalawatVoiceOption(
                    id = "custom_salawat_${System.currentTimeMillis()}",
                    nameAr = rawName,
                    styleAr = "ملف صوتي مضاف • يعمل بدون إنترنت",
                    streamUrl = Uri.fromFile(destFile).toString(),
                    isCustomImported = true
                )
                prefsRepo.addCustomSalawatVoice(voice)
                onResult("تمت إضافة صوت الصلاة «$rawName» وتفعيله بنجاح.")
            }.onFailure { err ->
                onResult("تعذّر استيراد ملف الصوت: ${err.localizedMessage ?: "تأكد من سلامة الملف"}")
            }
        }
    }

    fun removeCustomSalawatVoice(voiceId: String) {
        viewModelScope.launch {
            val target = preferences.value.customSalawatVoices.firstOrNull { it.id == voiceId }
            target?.streamUrl?.let { url ->
                if (url.startsWith("file://")) {
                    runCatching { Uri.parse(url).path?.let { File(it).delete() } }
                }
            }
            prefsRepo.removeCustomSalawatVoice(voiceId)
        }
    }

    fun saveSalawatOfflineAudio(formulaId: String, onComplete: (String) -> Unit) {
        val prefs = preferences.value
        val formula = SalawatCatalog.byId(formulaId, prefs.salawatOverrides)
        val voice = SalawatVoiceCatalog.byId(prefs.salawatVoiceId, prefs.customSalawatVoices)
        if (voice.rawResId != null || voice.isCustomImported) {
            onComplete("صوت «${voice.nameAr}» محفوظ بالفعل داخل التطبيق ويعمل بدون إنترنت.")
            return
        }
        val humanTrack = AudioTrack(
            id = "salawat_human_${voice.id}_${formula.id}",
            titleAr = "صلِّ على النبي ﷺ: ${formula.textAr.take(36)}",
            subtitleAr = voice.styleAr,
            reciterOrSourceAr = "${voice.nameAr} • تسجيل بشري حقيقي",
            category = AudioCategory.ADHKAR,
            streamUrl = voice.streamUrl,
            isLiveRadio = false
        )
        downloadTrack(humanTrack)
        onComplete("تم تحميل صوت ${voice.nameAr} للصلاة على النبي ﷺ بدون إنترنت")
    }

    private fun speakSalawatText(text: String, volume: Float, repeatCount: Int) {
        if (!ttsReady) return
        val spoken = text.replace("ﷺ", "صلى الله عليه وسلم")
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume.coerceIn(0.1f, 1.0f))
        }
        val count = repeatCount.coerceIn(1, 3)
        for (i in 0 until count) {
            val mode = if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(spoken, mode, params, "salawat_tts_$i")
        }
    }

    fun triggerSalawatReminder(sendSystemNotification: Boolean = true) {
        val prefs = preferences.value
        val formula = SalawatCatalog.byId(prefs.salawatFormulaId, prefs.salawatOverrides)
        _showSalawatPopup.value = true
        if (prefs.salawatSoundEnabled) {
            previewSalawatVoice(formula.id)
        }
        if (sendSystemNotification) {
            AdhanReminderReceiver.showNotification(
                appContext,
                "صلِّ على النبي ﷺ",
                "${formula.textAr}\n${formula.virtueAr}",
                4001,
                soundMode = if (prefs.salawatSoundEnabled) AdhanSoundMode.SHORT_TAKBIR else AdhanSoundMode.SILENT,
                displayStyle = prefs.adhanDisplayStyle
            )
        }
    }

    // Floating Religious Ticker Actions
    fun setTickerEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setTickerEnabled(enabled) }
    }

    fun setTickerContentType(type: TickerContentType) {
        viewModelScope.launch { prefsRepo.setTickerContentType(type) }
    }

    fun setTickerIntervalSeconds(seconds: Int) {
        viewModelScope.launch { prefsRepo.setTickerIntervalSeconds(seconds) }
    }

    fun setTickerPosition(position: TickerPosition) {
        viewModelScope.launch { prefsRepo.setTickerPosition(position) }
    }

    fun setTickerShape(shape: TickerShape) {
        viewModelScope.launch { prefsRepo.setTickerShape(shape) }
    }

    fun setTickerSize(size: TickerSize) {
        viewModelScope.launch { prefsRepo.setTickerSize(size) }
    }

    fun toggleBookmark(id: String, category: String, titleAr: String, subtitleAr: String) {
        viewModelScope.launch {
            val exists = bookmarks.value.any { it.id == id }
            if (exists) {
                dao.deleteBookmark(id)
            } else {
                dao.insertBookmark(BookmarkEntity(id, category, titleAr, subtitleAr))
            }
        }
    }

    fun playSurahAudio(surahNumber: Int) {
        val reciter = AudioCatalog.reciterById(preferences.value.selectedReciterId)
        val queue = (1..114).map { AudioCatalog.surahTrack(reciter, it) }
        val target = queue[surahNumber - 1]
        audioPlayer.play(target, queue)
    }

    fun downloadSurahAudio(surahNumber: Int) {
        val reciter = AudioCatalog.reciterById(preferences.value.selectedReciterId)
        audioPlayer.downloadForOffline(AudioCatalog.surahTrack(reciter, surahNumber))
    }

    fun playTrack(track: AudioTrack, queue: List<AudioTrack>) {
        if (_quranTvState.value.isBackgroundActive && _quranTvState.value.isPlaying) {
            stopQuranTvPlayback()
        }
        audioPlayer.play(track, queue)
    }

    fun downloadTrack(track: AudioTrack) {
        audioPlayer.downloadForOffline(track)
    }

    fun deleteDownloaded(entity: DownloadedAudioEntity) {
        audioPlayer.deleteDownloaded(entity)
    }

    fun setShowNowPlayingSheet(show: Boolean) {
        _showNowPlayingSheet.value = show
    }

    fun markPermissionsPromptShown() {
        viewModelScope.launch { prefsRepo.setPermissionsPromptShown(true) }
    }

    fun rescheduleNotifications() {
        val prefs = preferences.value
        val sched = computeSchedule(prefs)
        _prayerSchedule.value = sched
        runCatching { NotificationScheduler.scheduleAll(appContext, sched, prefs) }
    }

    fun detectCityFromLocation(): String {
        val coords = AppPermissionHelper.getLastKnownCoordinates(appContext)
        val city = AppPermissionHelper.detectNearestCity(appContext)
        if (coords != null) {
            val (lat, lon) = coords
            val label = if (city != null) "موقعي (${city.nameAr})" else "موقعي عبر GPS"
            val tzId = java.util.TimeZone.getDefault().id
            val methodId = city?.defaultMethod?.id ?: IslamicCities.nearestByCoordinates(lat, lon).defaultMethod.id
            viewModelScope.launch {
                prefsRepo.setCustomLocation(
                    latitude = lat,
                    longitude = lon,
                    name = label,
                    timeZoneId = tzId,
                    methodId = methodId
                )
            }
            return "تم تحديد إحداثيات موقعك بدقة ($label) لحساب الأذان الصحيح"
        }
        val fallbackCity = city
            ?: return "تعذر قراءة الموقع حالياً، يمكنك تحديد موقعك من الخريطة أو اختيار مدينتك."
        viewModelScope.launch {
            prefsRepo.setCity(fallbackCity.id, fallbackCity.defaultMethod.id)
        }
        return "تم تحديد أقرب مدينة تلقائياً: ${fallbackCity.nameAr} (${fallbackCity.countryAr})"
    }

    fun setCustomMapLocation(
        latitude: Double,
        longitude: Double,
        locationName: String,
        timeZoneId: String = java.util.TimeZone.getDefault().id
    ) {
        val nearest = IslamicCities.nearestByCoordinates(latitude, longitude)
        viewModelScope.launch {
            prefsRepo.setCustomLocation(
                latitude = latitude,
                longitude = longitude,
                name = locationName,
                timeZoneId = timeZoneId,
                methodId = nearest.defaultMethod.id
            )
        }
    }

    // Mushaf, Tafsir, Word Meanings & PDF Mushaf Actions
    fun setMushafEdition(mushafId: String) {
        viewModelScope.launch {
            prefsRepo.setMushafEdition(mushafId)
            val openSurahNum = _quranState.value.selectedSurahNumber
            if (openSurahNum != null) {
                reloadOpenSurah(openSurahNum, mushafId, preferences.value.selectedTafsirId)
            }
        }
    }

    fun setMushafLayoutStyle(layout: MushafLayoutStyle) {
        viewModelScope.launch { prefsRepo.setMushafLayoutStyle(layout) }
    }

    fun setMushafLineHeight(multiplier: Float) {
        viewModelScope.launch { prefsRepo.setMushafLineHeight(multiplier) }
    }

    fun setTafsirEdition(tafsirId: String) {
        viewModelScope.launch {
            prefsRepo.setTafsirEdition(tafsirId)
            val openSurahNum = _quranState.value.selectedSurahNumber
            if (openSurahNum != null) {
                reloadOpenSurah(openSurahNum, preferences.value.selectedMushafId, tafsirId)
            }
        }
    }

    private suspend fun reloadOpenSurah(surahNumber: Int, mushafId: String, tafsirId: String) {
        _quranState.update { it.copy(isLoading = true) }
        when (val result = quranRepo.loadSurahVerses(surahNumber, mushafId, tafsirId)) {
            is SurahLoadResult.Success -> {
                _quranState.update {
                    it.copy(
                        isLoading = false,
                        verses = result.verses,
                        tafsirByAyah = result.tafsirByAyah,
                        isOfflineCached = result.isFromOfflineCache,
                        errorAr = null
                    )
                }
            }
            is SurahLoadResult.Error -> {
                _quranState.update { it.copy(isLoading = false, errorAr = result.messageAr) }
            }
        }
    }

    fun setShowInlineTafsir(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowInlineTafsir(show) }
    }

    fun setShowWordMeanings(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowWordMeanings(show) }
    }

    fun setWordMeaningsStyle(style: WordMeaningsStyle) {
        viewModelScope.launch { prefsRepo.setWordMeaningsStyle(style) }
    }

    fun selectAyahForStudy(ayah: Ayah?) {
        _quranState.update { it.copy(selectedAyahForStudy = ayah) }
    }

    fun addPdfMushafFromUri(uri: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                try {
                    appContext.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Temporary URI permission still works for current session
                }

                val displayName = queryDisplayName(uri)
                    ?.removeSuffix(".pdf")
                    ?.removeSuffix(".PDF")
                    ?.takeIf { it.isNotBlank() }
                    ?: "مصحف PDF مضاف"

                val totalPages = countPdfPages(uri).coerceAtLeast(1)
                val edition = PdfMushafEdition(
                    id = "pdf_${System.currentTimeMillis()}",
                    titleAr = displayName,
                    uriString = uri.toString(),
                    totalPages = totalPages
                )
                prefsRepo.addPdfMushaf(edition)
                onResult("تمت إضافة طبعة «$displayName» (${totalPages} صفحة) بنجاح.")
            }.onFailure {
                onResult("تعذّر قراءة ملف الـ PDF المختار. تأكد من سلامة الملف.")
            }
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return runCatching {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && nameIdx >= 0) cursor.getString(nameIdx) else null
            }
        }.getOrNull()
    }

    private fun countPdfPages(uri: Uri): Int {
        return runCatching {
            appContext.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    renderer.pageCount
                }
            } ?: 1
        }.getOrDefault(1)
    }

    fun removePdfMushaf(id: String) {
        viewModelScope.launch {
            if (_quranState.value.viewingPdfMushafId == id) {
                _quranState.update { it.copy(viewingPdfMushafId = null) }
            }
            prefsRepo.removePdfMushaf(id)
        }
    }

    fun openPdfMushaf(id: String) {
        viewModelScope.launch {
            prefsRepo.selectActivePdfMushaf(id)
        }
        _selectedTab.value = MainTab.QURAN
        _quranState.update { it.copy(viewingPdfMushafId = id) }
    }

    fun closePdfMushaf() {
        _quranState.update { it.copy(viewingPdfMushafId = null) }
    }

    fun updatePdfMushafPage(id: String, page: Int) {
        viewModelScope.launch {
            prefsRepo.updatePdfMushafPage(id, page)
        }
    }

    // Custom Adhkar & Per-Dhikr Schedule Actions
    fun setAdhkarDisplayWhen(mode: AdhkarDisplayWhen) {
        viewModelScope.launch { prefsRepo.setAdhkarDisplayWhen(mode) }
    }

    fun setSleepAdhkarNotify(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSleepAdhkarNotify(enabled) }
    }

    fun setSleepAdhkarTime(hour: Int, minute: Int) {
        viewModelScope.launch { prefsRepo.setSleepAdhkarTime(hour, minute) }
    }

    fun setAfterPrayerAdhkarNotify(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAfterPrayerAdhkarNotify(enabled) }
    }

    fun setFeaturedDhikrId(dhikrId: String?) {
        viewModelScope.launch { prefsRepo.setFeaturedDhikrId(dhikrId) }
    }

    fun upsertDhikrConfig(config: DhikrOverrideConfig) {
        viewModelScope.launch { prefsRepo.upsertDhikrConfig(config) }
    }

    fun deleteCustomDhikr(id: String) {
        viewModelScope.launch { prefsRepo.deleteCustomDhikr(id) }
    }

    fun dismissDueDhikrPopup() {
        _dueDhikrPopup.value = null
    }

    fun downloadAllTracks(tracks: List<AudioTrack>) {
        audioPlayer.downloadAll(tracks)
    }

    fun saveOfflineLectureAudio(
        trackId: String,
        titleAr: String,
        reciterOrSourceAr: String,
        categoryAr: String,
        textToSpeak: String,
        onComplete: (String) -> Unit
    ) {
        audioPlayer.saveOfflineTtsAudio(trackId, titleAr, reciterOrSourceAr, categoryAr, textToSpeak, onComplete)
    }

    fun exportDownloadedToPhone(entity: DownloadedAudioEntity, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val msg = audioPlayer.exportToPhoneDownloads(entity)
            onResult(msg)
        }
    }

    // Weather Refresh for Tablet & Android TV Smart Launcher
    fun refreshWeather(cityId: String = preferences.value.selectedCityId) {
        val prefs = preferences.value
        val city = IslamicCities.resolveEffectiveCity(
            selectedCityId = cityId,
            useCustomLocation = prefs.useCustomLocation,
            customLat = prefs.customLatitude,
            customLon = prefs.customLongitude,
            customName = prefs.customLocationName,
            customTimeZoneId = prefs.customTimeZoneId
        )
        viewModelScope.launch {
            _weatherState.update {
                it.copy(cityId = city.id, cityNameAr = city.nameAr, isLoading = true, errorAr = null)
            }
            val result = WeatherService.fetchCityWeather(city)
            _weatherState.value = result
        }
    }

    // Video & MP3 Player Actions
    fun setMediaSubTab(subTab: Int) {
        _mediaSubTab.value = subTab.coerceIn(0, 1)
    }

    fun openMediaPlayer(subTab: Int) {
        _mediaSubTab.value = subTab.coerceIn(0, 1)
        _selectedTab.value = MainTab.MEDIA
    }

    fun selectVideo(item: VideoItem) {
        // Pause background audio when starting a video stream
        if (audioPlayer.state.value.isPlaying) {
            audioPlayer.togglePlayPause()
        }
        if (_quranTvState.value.isBackgroundActive && _quranTvState.value.isPlaying) {
            stopQuranTvPlayback()
        }
        _activeVideo.value = item
    }

    fun refreshLiveVideoChannels() {
        if (_isSyncingChannels.value) return
        viewModelScope.launch {
            _isSyncingChannels.value = true
            runCatching {
                val resolved = LiveChannelResolver.resolveLiveChannels(MediaCatalog.islamicVideoChannels)
                _resolvedBaseChannels.value = resolved
                val currentId = _activeVideo.value?.id
                if (currentId != null) {
                    resolved.firstOrNull { it.id == currentId }?.let { updated ->
                        if (updated.streamUrl != _activeVideo.value?.streamUrl ||
                            updated.fallbackUrls != _activeVideo.value?.fallbackUrls
                        ) {
                            _activeVideo.value = updated
                        }
                    }
                }
            }
            _isSyncingChannels.value = false
        }
    }

    fun nextVideoChannel() {
        val list = _localVideos.value + videoChannels.value
        if (list.isEmpty()) return
        val currentId = _activeVideo.value?.id
        val idx = list.indexOfFirst { it.id == currentId }
        val next = list[(idx + 1).mod(list.size)]
        selectVideo(next)
    }

    fun prevVideoChannel() {
        val list = _localVideos.value + videoChannels.value
        if (list.isEmpty()) return
        val currentId = _activeVideo.value?.id
        val idx = list.indexOfFirst { it.id == currentId }
        val prev = if (idx <= 0) list.last() else list[idx - 1]
        selectVideo(prev)
    }

    fun openLocalVideoUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        uris.forEach { uri ->
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        val added = uris.map { uri ->
            val name = queryDisplayName(uri)
                ?.substringBeforeLast('.')
                ?.takeIf { it.isNotBlank() }
                ?: "فيديو محلي"
            VideoItem(
                id = "local_vid_${uri.toString().hashCode()}",
                titleAr = name,
                subtitleAr = "فيديو من الجهاز / الذاكرة الخارجية",
                sourceAr = "ملف محلي • بدون إنترنت",
                streamUrl = uri.toString(),
                isLive = false,
                isLocalUri = true
            )
        }
        _localVideos.update { existing ->
            (added + existing).distinctBy { it.streamUrl }
        }
        selectVideo(added.first())
        _mediaSubTab.value = 0
        _selectedTab.value = MainTab.MEDIA
    }

    fun addCustomVideoUrl(title: String, url: String) {
        val cleanUrl = url.trim()
        if (!cleanUrl.startsWith("https://", ignoreCase = true) && !cleanUrl.startsWith("http://", ignoreCase = true)) return
        val item = VideoItem(
            id = "custom_vid_${cleanUrl.hashCode()}",
            titleAr = title.trim().ifBlank { "بث فيديو مخصص" },
            subtitleAr = "رابط بث مباشر",
            sourceAr = "رابط مخصص",
            streamUrl = cleanUrl,
            isLive = cleanUrl.contains(".m3u8", ignoreCase = true) || cleanUrl.contains(".ts", ignoreCase = true)
        )
        _localVideos.update { existing ->
            (listOf(item) + existing).distinctBy { it.streamUrl }
        }
        selectVideo(item)
    }

    fun clearIptvImportStatus() {
        _iptvImportStatus.value = null
    }

    fun importIptvFromUri(uri: Uri, customLabel: String? = null) {
        viewModelScope.launch {
            _isImportingIptv.value = true
            _iptvImportStatus.value = "جاري قراءة ملف القنوات..."
            runCatching {
                val fileName = queryDisplayName(uri)
                    ?.substringBeforeLast('.')
                    ?.takeIf { it.isNotBlank() }
                val label = customLabel?.trim()?.takeIf { it.isNotBlank() } ?: fileName ?: "ملف M3U / IPTV"
                val rawText = withContext(Dispatchers.IO) {
                    appContext.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                        it.readText()
                    }.orEmpty()
                }
                val parsed = M3uPlaylistParser.parse(rawText, playlistLabel = label)
                if (parsed.channels.isEmpty()) {
                    _iptvImportStatus.value = "لم يتم العثور على روابط قنوات صالحة داخل الملف."
                } else {
                    prefsRepo.addImportedIptvChannels(parsed.channels)
                    selectVideo(parsed.channels.first())
                    _mediaSubTab.value = 0
                    _selectedTab.value = MainTab.MEDIA
                    _iptvImportStatus.value = "تم استيراد ${parsed.channels.size} قناة بنجاح من «$label»."
                }
            }.onFailure { err ->
                _iptvImportStatus.value = "تعذّرت قراءة الملف: ${err.localizedMessage ?: "خطأ غير متوقع"}"
            }
            _isImportingIptv.value = false
        }
    }

    fun importIptvFromUrl(url: String, customLabel: String? = null) {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank()) return
        val label = customLabel?.trim()?.takeIf { it.isNotBlank() }
            ?: Uri.parse(cleanUrl).lastPathSegment?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
            ?: "قائمة IPTV"
        val source = IptvSource(
            id = "src_${System.currentTimeMillis()}",
            name = label,
            url = cleanUrl,
            type = IptvSourceType.M3U_URL,
            refreshIntervalHours = preferences.value.iptvRefreshIntervalHours,
            autoRefreshEnabled = preferences.value.iptvAutoRefreshEnabled
        )
        viewModelScope.launch {
            refreshIptvSourceInternal(source, showBanner = true, selectFirstChannel = true)
        }
    }

    fun addXtreamIptvSource(
        name: String,
        serverUrl: String,
        username: String,
        password: String,
        outputFormat: String = "m3u8"
    ) {
        viewModelScope.launch {
            runCatching {
                val generatedUrl = M3uPlaylistParser.buildXtreamM3uUrl(
                    serverUrl = serverUrl,
                    username = username,
                    password = password,
                    outputFormat = outputFormat
                )
                val label = name.trim().ifBlank { "حساب Xtream IPTV" }
                val source = IptvSource(
                    id = "xtream_${System.currentTimeMillis()}",
                    name = label,
                    url = generatedUrl,
                    type = IptvSourceType.XTREAM,
                    serverUrl = serverUrl.trim(),
                    username = username.trim(),
                    password = password.trim(),
                    outputFormat = outputFormat,
                    refreshIntervalHours = preferences.value.iptvRefreshIntervalHours,
                    autoRefreshEnabled = preferences.value.iptvAutoRefreshEnabled
                )
                refreshIptvSourceInternal(source, showBanner = true, selectFirstChannel = true)
            }.onFailure { err ->
                _iptvImportStatus.value = err.localizedMessage ?: "بيانات حساب Xtream IPTV غير مكتملة."
            }
        }
    }

    fun refreshIptvSource(sourceId: String) {
        val source = preferences.value.iptvSources.firstOrNull { it.id == sourceId } ?: return
        viewModelScope.launch {
            refreshIptvSourceInternal(source, showBanner = true, selectFirstChannel = false)
        }
    }

    fun refreshAllIptvSources() {
        val sources = preferences.value.iptvSources
        viewModelScope.launch {
            refreshLiveVideoChannels()
            if (sources.isEmpty()) {
                _iptvImportStatus.value = "تم تحديث روابط القنوات الأساسية بنجاح."
                return@launch
            }
            _isImportingIptv.value = true
            var updatedTotal = 0
            for (src in sources) {
                val ok = refreshIptvSourceInternal(src, showBanner = false, selectFirstChannel = false)
                if (ok) updatedTotal++
            }
            prefsRepo.setIptvLastGlobalRefreshAt(System.currentTimeMillis())
            _iptvImportStatus.value = "تم تحديث $updatedTotal من ${sources.size} مصادر IPTV."
            _isImportingIptv.value = false
        }
    }

    private suspend fun refreshIptvSourceInternal(
        source: IptvSource,
        showBanner: Boolean,
        selectFirstChannel: Boolean = false
    ): Boolean {
        if (showBanner) {
            _isImportingIptv.value = true
            _iptvImportStatus.value = "جاري تحديث قائمة «${source.name}»..."
        }
        return try {
            val rawText = M3uPlaylistParser.fetchRemotePlaylist(source.url)
            val parsed = M3uPlaylistParser.parse(
                rawContent = rawText,
                playlistLabel = source.name,
                sourcePlaylistId = source.id
            )
            if (parsed.channels.isEmpty()) {
                prefsRepo.upsertIptvSource(
                    source.copy(
                        lastUpdatedAt = System.currentTimeMillis(),
                        channelCount = 0,
                        lastError = "لم يتم العثور على قنوات صالحة"
                    )
                )
                if (showBanner) {
                    _iptvImportStatus.value = "لم يتم العثور على قنوات صالحة في «${source.name}»."
                }
                false
            } else {
                prefsRepo.replaceIptvChannelsForSource(source.id, parsed.channels)
                prefsRepo.upsertIptvSource(
                    source.copy(
                        lastUpdatedAt = System.currentTimeMillis(),
                        channelCount = parsed.channels.size,
                        lastError = null
                    )
                )
                if (selectFirstChannel) {
                    selectVideo(parsed.channels.first())
                    _mediaSubTab.value = 0
                    _selectedTab.value = MainTab.MEDIA
                }
                if (showBanner) {
                    _iptvImportStatus.value = "تم حفظ وتحديث ${parsed.channels.size} قناة من «${source.name}» (يتحدث تلقائياً كل ${source.refreshIntervalHours} ساعة)."
                }
                true
            }
        } catch (err: Exception) {
            prefsRepo.upsertIptvSource(
                source.copy(
                    lastError = err.localizedMessage ?: "تعذّر الاتصال بالمصدر"
                )
            )
            if (showBanner) {
                _iptvImportStatus.value = "تعذّر تحديث «${source.name}»: ${err.localizedMessage ?: "تحقق من الرابط والإنترنت"}"
            }
            false
        } finally {
            if (showBanner) {
                _isImportingIptv.value = false
            }
        }
    }

    fun removeIptvSource(sourceId: String) {
        viewModelScope.launch {
            prefsRepo.removeIptvSourceAndChannels(sourceId)
            if (_activeVideo.value?.sourcePlaylistId == sourceId) {
                _activeVideo.value = _resolvedBaseChannels.value.firstOrNull()
            }
            _iptvImportStatus.value = "تم حذف مصدر IPTV وقنواته."
        }
    }

    fun setIptvAutoRefresh(enabled: Boolean, intervalHours: Int) {
        viewModelScope.launch {
            prefsRepo.setIptvAutoRefresh(enabled, intervalHours)
            preferences.value.iptvSources.forEach { src ->
                prefsRepo.upsertIptvSource(
                    src.copy(
                        autoRefreshEnabled = enabled,
                        refreshIntervalHours = intervalHours.coerceIn(1, 24)
                    )
                )
            }
        }
    }

    fun importIptvFromRawText(rawText: String, customLabel: String? = null) {
        if (rawText.isBlank()) return
        viewModelScope.launch {
            _isImportingIptv.value = true
            val label = customLabel?.trim()?.takeIf { it.isNotBlank() } ?: "قائمة IPTV مخصصة"
            val parsed = M3uPlaylistParser.parse(rawText, playlistLabel = label)
            if (parsed.channels.isEmpty()) {
                _iptvImportStatus.value = "النص المدخل لا يحتوي على روابط قنوات M3U أو IPTV صالحة."
            } else {
                prefsRepo.addImportedIptvChannels(parsed.channels)
                selectVideo(parsed.channels.first())
                _mediaSubTab.value = 0
                _selectedTab.value = MainTab.MEDIA
                _iptvImportStatus.value = "تمت إضافة ${parsed.channels.size} قناة بنجاح."
            }
            _isImportingIptv.value = false
        }
    }

    fun removeImportedIptvChannel(channelId: String) {
        viewModelScope.launch {
            prefsRepo.removeImportedIptvChannel(channelId)
            if (_activeVideo.value?.id == channelId) {
                _activeVideo.value = videoChannels.value.firstOrNull { it.id != channelId }
            }
        }
    }

    fun clearImportedIptvChannels() {
        viewModelScope.launch {
            prefsRepo.clearImportedIptvChannels()
            preferences.value.iptvSources.forEach { prefsRepo.removeIptvSourceAndChannels(it.id) }
            if (_activeVideo.value?.isCustomImported == true) {
                _activeVideo.value = _resolvedBaseChannels.value.firstOrNull()
            }
            _iptvImportStatus.value = "تم مسح جميع قنوات ومصادر IPTV / M3U المضافة."
        }
    }

    fun addLocalMp3Uris(uris: List<Uri>, autoPlay: Boolean = true) {
        if (uris.isEmpty()) return
        uris.forEach { uri ->
            runCatching {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }
        val added = uris.map { uri ->
            val name = queryDisplayName(uri)
                ?.substringBeforeLast('.')
                ?.takeIf { it.isNotBlank() }
                ?: "مقطع MP3 محلي"
            AudioTrack(
                id = "local_mp3_${uri.toString().hashCode()}",
                titleAr = name,
                subtitleAr = "ملف MP3 من الهاتف / USB",
                reciterOrSourceAr = "مشغل MP3 المحلي",
                category = AudioCategory.LECTURES,
                streamUrl = uri.toString(),
                isLiveRadio = false
            )
        }
        val updated = (added + _localMp3Playlist.value).distinctBy { it.streamUrl }
        _localMp3Playlist.value = updated
        if (autoPlay) {
            audioPlayer.play(added.first(), updated)
        }
    }

    fun removeLocalMp3(trackId: String) {
        _localMp3Playlist.update { list -> list.filterNot { it.id == trackId } }
    }

    fun moveLocalMp3(trackId: String, delta: Int) {
        _localMp3Playlist.update { list ->
            val mutable = list.toMutableList()
            val idx = mutable.indexOfFirst { it.id == trackId }
            if (idx < 0) return@update list
            val target = (idx + delta).coerceIn(0, mutable.lastIndex)
            if (target == idx) return@update list
            val item = mutable.removeAt(idx)
            mutable.add(target, item)
            mutable
        }
    }

    // =========================================================================
    // Quran TV (100% Free Full Experience inspired by Quran Majeed TV)
    // =========================================================================

    fun openQuranTv() {
        if (audioPlayer.state.value.isPlaying) {
            audioPlayer.togglePlayPause()
        }
        val current = _quranTvState.value
        val tvMode = QuranWordTimingLoader.isSmartTvDevice(appContext)
        _quranTvState.update {
            it.copy(
                isOpen = true,
                isFullscreen = tvMode || it.isFullscreen,
                isSmartTv = tvMode,
                wordHighlightEnabled = preferences.value.qtvWordHighlightEnabled,
                isBackgroundActive = false
            )
        }
        refreshQuranTvCacheStats()
        if (current.verses.isEmpty()) {
            loadQuranTvSurah(
                surahNumber = current.surahNumber,
                targetAyahNumber = 1,
                autoPlay = true
            )
        } else {
            if (!current.isPlaying) {
                _quranTvState.update { it.copy(isPlaying = true) }
                playQuranTvCurrentAyah()
            }
            fetchQuranTvWordSegments(current.surahNumber, current.reciterId)
            startQuranTvWordSyncLoop()
        }
    }

    fun closeQuranTv() {
        if (_quranTvState.value.playInBackground && _quranTvState.value.isPlaying) {
            _quranTvState.update {
                it.copy(isOpen = false, isFullscreen = false, isBackgroundActive = true)
            }
            showQuranTvBanner("تستمر تلاوة قرآن تي في في الخلفية")
        } else {
            releaseQuranTvPlayer()
            _quranTvState.update {
                it.copy(
                    isOpen = false,
                    isFullscreen = false,
                    isPlaying = false,
                    isBuffering = false,
                    isBackgroundActive = false
                )
            }
        }
    }

    fun stopQuranTvPlayback() {
        releaseQuranTvPlayer()
        _quranTvState.update {
            it.copy(
                isOpen = false,
                isFullscreen = false,
                isPlaying = false,
                isBuffering = false,
                isBackgroundActive = false
            )
        }
    }

    fun setQuranTvPlayInBackground(enabled: Boolean) {
        _quranTvState.update { it.copy(playInBackground = enabled) }
        showQuranTvBanner(if (enabled) "تم تفعيل تشغيل قرآن تي في في الخلفية" else "تم إيقاف التشغيل في الخلفية")
    }

    fun setQuranTvCustomBackdrop(uriString: String?) {
        _quranTvState.update { it.copy(customBackdropUri = uriString) }
        showQuranTvBanner(if (uriString != null) "تم تعيين خلفية 8K مخصصة من الجهاز" else "تمت استعادة الخلفيات الافتراضية")
    }

    fun clearQuranTvCache() {
        viewModelScope.launch(Dispatchers.IO) {
            QuranAudioCacheManager.clearCache(appContext)
            val count = QuranAudioCacheManager.getCachedFilesCount(appContext)
            val sizeText = QuranAudioCacheManager.getCacheSizeMb(appContext)
            _quranTvState.update {
                it.copy(
                    cachedFilesCount = count,
                    cacheSizeText = sizeText,
                    isAyahCached = false,
                    customBackdropUri = null
                )
            }
            showQuranTvBanner("تم إفراغ الذاكرة المؤقتة للتلاوات والخلفيات")
        }
    }

    fun refreshQuranTvCacheStats() {
        viewModelScope.launch(Dispatchers.IO) {
            val count = QuranAudioCacheManager.getCachedFilesCount(appContext)
            val sizeText = QuranAudioCacheManager.getCacheSizeMb(appContext)
            _quranTvState.update {
                it.copy(cachedFilesCount = count, cacheSizeText = sizeText)
            }
        }
    }

    fun importCustom8kBackdrop(uri: Uri) {
        viewModelScope.launch {
            val savedPath = QuranAudioCacheManager.saveCustomBackdropOffline(appContext, uri)
            if (savedPath != null) {
                _quranTvState.update { it.copy(customBackdropUri = savedPath) }
                refreshQuranTvCacheStats()
                showQuranTvBanner("تم حفظ الخلفية 8K بنجاح للتشغيل بدون إنترنت")
            } else {
                setQuranTvCustomBackdrop(uri.toString())
            }
        }
    }

    fun setQuranTvTab(tabIndex: Int) {
        _quranTvState.update { it.copy(selectedTab = tabIndex.coerceIn(0, 5)) }
    }

    fun toggleQuranTvFullscreen() {
        _quranTvState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun toggleQuranTvTafsirOverlay() {
        _quranTvState.update { it.copy(showTafsirOverlay = !it.showTafsirOverlay) }
    }

    fun selectQuranTvBackdrop(backdropId: String) {
        val backdrop = QuranTvCatalog.backdropById(backdropId)
        _quranTvState.update { it.copy(backdropId = backdrop.id, customBackdropUri = null) }
        viewModelScope.launch { prefsRepo.setQtvBackdropId(backdrop.id) }
        showQuranTvBanner("الخلفية: ${backdrop.titleAr}")
    }

    fun setQtvFont(fontId: String) {
        val opt = QuranTvCatalog.fontById(fontId)
        _quranTvState.update { it.copy(fontId = opt.id) }
        viewModelScope.launch { prefsRepo.setQtvFontId(opt.id) }
        showQuranTvBanner("الخط: ${opt.titleAr}")
    }

    fun setQtvColor(colorId: String) {
        val opt = QuranTvCatalog.colorById(colorId)
        _quranTvState.update { it.copy(colorId = opt.id) }
        viewModelScope.launch { prefsRepo.setQtvColorId(opt.id) }
        showQuranTvBanner("اللون: ${opt.titleAr}")
    }

    fun setQtvFontSize(sizeSp: Float) {
        val clamped = sizeSp.coerceIn(16f, 48f)
        _quranTvState.update { it.copy(fontSizeSp = clamped) }
        viewModelScope.launch { prefsRepo.setQtvFontSizeSp(clamped) }
    }

    fun setQtvVerseVisible(visible: Boolean) {
        _quranTvState.update { it.copy(verseVisible = visible) }
        viewModelScope.launch { prefsRepo.setQtvVerseVisible(visible) }
    }

    fun setQtvAyahNumberVisible(visible: Boolean) {
        _quranTvState.update { it.copy(ayahNumberVisible = visible) }
        viewModelScope.launch { prefsRepo.setQtvAyahNumberVisible(visible) }
    }

    fun setQtvVerseBoxStyle(style: QuranTvVerseBoxStyle) {
        _quranTvState.update { it.copy(verseBoxStyle = style) }
        viewModelScope.launch { prefsRepo.setQtvVerseBoxStyle(style) }
    }

    fun setQtvAyahDurationSec(sec: Float) {
        val clamped = sec.coerceIn(2f, 20f)
        _quranTvState.update { it.copy(ayahDurationSec = clamped) }
        viewModelScope.launch { prefsRepo.setQtvAyahDurationSec(clamped) }
    }

    fun setQtvRecitationSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.6f, 1.8f)
        _quranTvState.update { it.copy(recitationSpeed = clamped) }
        viewModelScope.launch { prefsRepo.setQtvRecitationSpeed(clamped) }
        runCatching {
            qtvExoPlayer?.playbackParameters = PlaybackParameters(clamped)
        }
    }

    fun setQtvTransitionSpeedMs(ms: Int) {
        val clamped = ms.coerceIn(250, 1600)
        _quranTvState.update { it.copy(transitionSpeedMs = clamped) }
        viewModelScope.launch { prefsRepo.setQtvTransitionSpeedMs(clamped) }
    }

    fun setQtvBackdropMotionSpeed(speed: Float) {
        val clamped = speed.coerceIn(0f, 2.2f)
        _quranTvState.update { it.copy(backdropMotionSpeed = clamped) }
        viewModelScope.launch { prefsRepo.setQtvBackdropMotionSpeed(clamped) }
    }

    fun setQtvBackdropDim(dim: Float) {
        val clamped = dim.coerceIn(0.05f, 0.85f)
        _quranTvState.update { it.copy(backdropDim = clamped) }
        viewModelScope.launch { prefsRepo.setQtvBackdropDim(clamped) }
    }

    fun setQtvWordHighlightEnabled(enabled: Boolean) {
        _quranTvState.update {
            it.copy(
                wordHighlightEnabled = enabled,
                currentWordIndex = if (enabled) it.currentWordIndex else -1
            )
        }
        viewModelScope.launch { prefsRepo.setQtvWordHighlightEnabled(enabled) }
    }

    val showTvPlayerSettingsDialog = MutableStateFlow(false)

    fun setShowTvPlayerSettingsDialog(show: Boolean) {
        showTvPlayerSettingsDialog.value = show
    }

    fun setQtvVerseAnimationStyle(style: String) {
        _quranTvState.update { it.copy(verseAnimationStyle = style) }
    }

    fun onRemoteMenuPressed() {
        if (_quranTvState.value.isOpen) {
            _quranTvState.update { it.copy(isFullscreen = false) }
        } else if (_activeVideo.value != null) {
            showTvPlayerSettingsDialog.update { !it }
        } else if (audioPlayer.state.value.currentTrack != null) {
            _showNowPlayingSheet.value = !_showNowPlayingSheet.value
        } else {
            showTvPlayerSettingsDialog.update { !it }
        }
    }

    fun toggleMediaPlayPause() {
        if (_quranTvState.value.isOpen) {
            toggleQuranTvPlayPause()
        } else {
            audioPlayer.togglePlayPause()
        }
    }

    fun mediaNext() {
        if (_quranTvState.value.isOpen) {
            nextQuranTvAyah()
        } else if (_activeVideo.value != null) {
            nextVideoChannel()
        } else {
            audioPlayer.skipNext()
        }
    }

    fun mediaPrev() {
        if (_quranTvState.value.isOpen) {
            prevQuranTvAyah()
        } else if (_activeVideo.value != null) {
            prevVideoChannel()
        } else {
            audioPlayer.skipPrevious()
        }
    }

    fun stopAllMedia() {
        if (_quranTvState.value.isOpen) {
            stopQuranTvPlayback()
        }
        audioPlayer.stop()
    }

    fun importIslamwebAudioFromUrl(
        rawUrl: String,
        playlistTitleOverride: String = "",
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = IslamwebAudioRepository.importAudioListFromUrl(
                rawUrl = rawUrl,
                playlistTitleOverride = playlistTitleOverride.ifBlank { null }
            )
            result.onSuccess { imported ->
                prefsRepo.addIslamwebImportedItems(imported.items)
                onResult("تم استيراد ${imported.items.size} ملفاً صوتياً من «${imported.playlistTitleAr}» بترتيبها.")
            }.onFailure { err ->
                onResult(err.localizedMessage ?: "تعذّر استيراد الصوتيات من هذا الرابط.")
            }
        }
    }

    fun removeIslamwebImportedItem(itemId: String) {
        viewModelScope.launch {
            prefsRepo.removeIslamwebImportedItem(itemId)
        }
    }

    // Cross-App Page Editing & Ordering Actions
    fun updatePageLayout(transform: (PageLayoutConfig) -> PageLayoutConfig) {
        viewModelScope.launch { prefsRepo.updatePageLayout(transform) }
    }

    fun resetAllPageLayouts() {
        viewModelScope.launch { prefsRepo.updatePageLayout { PageLayoutConfig() } }
    }

    fun selectQuranTvReciter(reciterId: String) {
        val reciter = QuranTvCatalog.reciterById(reciterId)
        val state = _quranTvState.value
        val surah = QuranIndex.byNumber(state.surahNumber)
        qtvLoadedReciterId = ""
        _quranTvState.update {
            it.copy(
                reciterId = reciter.id,
                isPlaying = true,
                isOfflineVisualMode = false,
                currentWordIndex = 0,
                wordSegmentsByAyah = emptyMap()
            )
        }
        showQuranTvBanner("${surah.nameAr} • الشيخ ${reciter.nameAr}")
        fetchQuranTvWordSegments(state.surahNumber, reciter.id)
        if (state.verses.isNotEmpty()) {
            playQuranTvCurrentAyah()
        }
    }

    fun selectQuranTvJuz(juzNumber: Int) {
        val juz = QuranTvCatalog.juzList.firstOrNull { it.number == juzNumber } ?: return
        val surah = QuranIndex.byNumber(juz.startSurah)
        showQuranTvBanner("الجزء ${juz.ordinalAr} • سورة ${surah.nameAr}")
        loadQuranTvSurah(
            surahNumber = juz.startSurah,
            targetAyahNumber = juz.startAyah,
            autoPlay = true
        )
    }

    fun loadQuranTvSurah(
        surahNumber: Int,
        targetAyahNumber: Int = 1,
        autoPlay: Boolean = true
    ) {
        val surah = QuranIndex.byNumber(surahNumber)
        val reciter = QuranTvCatalog.reciterById(_quranTvState.value.reciterId)
        qtvPlayToken++
        qtvLoadedSurah = -1
        qtvVisualTimerJob?.cancel()
        qtvPrefetchJob?.cancel()
        runCatching { qtvExoPlayer?.stop() }

        _quranTvState.update {
            it.copy(
                surahNumber = surah.number,
                currentAyahIndex = (targetAyahNumber - 1).coerceAtLeast(0),
                isLoadingVerses = true,
                errorAr = null
            )
        }
        showQuranTvBanner("سورة ${surah.nameAr} • ${reciter.nameAr}")

        viewModelScope.launch {
            val prefs = preferences.value
            when (
                val res = quranRepo.loadSurahVerses(
                    surahNumber = surah.number,
                    mushafEditionId = prefs.selectedMushafId,
                    tafsirEditionId = prefs.selectedTafsirId
                )
            ) {
                is SurahLoadResult.Success -> {
                    val idx = res.verses.indexOfFirst { it.numberInSurah == targetAyahNumber }
                        .takeIf { it >= 0 } ?: 0
                    _quranTvState.update {
                        it.copy(
                            isLoadingVerses = false,
                            verses = res.verses,
                            tafsirByAyah = res.tafsirByAyah,
                            currentAyahIndex = idx,
                            currentWordIndex = 0,
                            wordSegmentsByAyah = emptyMap(),
                            isPlaying = autoPlay,
                            errorAr = null
                        )
                    }
                    fetchQuranTvWordSegments(surah.number, reciter.id)
                    val canStart = autoPlay && (_quranTvState.value.isOpen || _quranTvState.value.playInBackground)
                    if (canStart) {
                        playQuranTvCurrentAyah()
                    }
                }
                is SurahLoadResult.Error -> {
                    _quranTvState.update {
                        it.copy(
                            isLoadingVerses = false,
                            isPlaying = false,
                            errorAr = res.messageAr
                        )
                    }
                }
            }
        }
    }

    fun toggleQuranTvPlayPause() {
        val state = _quranTvState.value
        if (state.isPlaying) {
            qtvPlayToken++
            qtvVisualTimerJob?.cancel()
            runCatching { qtvExoPlayer?.pause() }
            _quranTvState.update { it.copy(isPlaying = false, isBuffering = false) }
        } else {
            if (audioPlayer.state.value.isPlaying) {
                audioPlayer.togglePlayPause()
            }
            _quranTvState.update { it.copy(isPlaying = true) }
            val exo = qtvExoPlayer
            val playlistReady = exo != null &&
                !state.isOfflineVisualMode &&
                qtvLoadedSurah == state.surahNumber &&
                qtvLoadedReciterId == state.reciterId &&
                exo.mediaItemCount > 0 &&
                exo.playbackState != Player.STATE_IDLE &&
                exo.playbackState != Player.STATE_ENDED
            if (playlistReady && exo != null) {
                runCatching {
                    exo.playbackParameters = PlaybackParameters(state.recitationSpeed)
                    exo.playWhenReady = true
                    exo.play()
                }.onFailure { playQuranTvCurrentAyah() }
            } else {
                playQuranTvCurrentAyah()
            }
        }
    }

    fun scrubQuranTvToAyah(ayahNumber: Int) {
        val state = _quranTvState.value
        val verses = state.verses
        if (verses.isEmpty()) return
        val idx = verses.indexOfFirst { it.numberInSurah == ayahNumber }
            .takeIf { it >= 0 }
            ?: (ayahNumber - 1).coerceIn(0, verses.lastIndex)
        if (idx == state.currentAyahIndex) return
        _quranTvState.update { it.copy(currentAyahIndex = idx) }
        if (state.isPlaying) {
            playQuranTvCurrentAyah()
        }
    }

    fun nextQuranTvAyah() {
        advanceQuranTvAyah()
    }

    fun prevQuranTvAyah() {
        val state = _quranTvState.value
        if (state.verses.isEmpty()) return
        if (state.currentAyahIndex > 0) {
            _quranTvState.update { it.copy(currentAyahIndex = it.currentAyahIndex - 1) }
            if (state.isPlaying) playQuranTvCurrentAyah()
        } else {
            val prevSurah = if (state.surahNumber > 1) state.surahNumber - 1 else 114
            loadQuranTvSurah(prevSurah, targetAyahNumber = 1, autoPlay = state.isPlaying)
        }
    }

    private fun advanceQuranTvAyah() {
        val state = _quranTvState.value
        val canRun = state.isOpen || state.playInBackground
        if (!canRun || state.verses.isEmpty()) return
        if (state.currentAyahIndex < state.verses.lastIndex) {
            _quranTvState.update { it.copy(currentAyahIndex = it.currentAyahIndex + 1) }
            if (state.isPlaying) {
                playQuranTvCurrentAyah()
            }
        } else {
            val nextSurah = if (state.surahNumber < 114) state.surahNumber + 1 else 1
            loadQuranTvSurah(nextSurah, targetAyahNumber = 1, autoPlay = state.isPlaying)
        }
    }

    private fun ensureQtvExoPlayer(): ExoPlayer {
        qtvExoPlayer?.let { return it }
        val attrs = Media3AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()
        val exo = ExoPlayer.Builder(appContext)
            .setAudioAttributes(attrs, false)
            .build()
        exo.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_PLAYLIST_CHANGED) return
                val st = _quranTvState.value
                val canRun = st.isOpen || st.playInBackground
                if (!canRun || !st.isPlaying) return
                val idx = exo.currentMediaItemIndex.takeIf { it in st.verses.indices } ?: return
                val ayah = st.verses.getOrNull(idx) ?: return
                val reciter = QuranTvCatalog.reciterById(st.reciterId)
                val cached = QuranAudioCacheManager.getCachedAyahFile(
                    appContext, reciter.everyAyahFolder, st.surahNumber, ayah.numberInSurah
                ) != null
                if (st.currentAyahIndex != idx || st.isAyahCached != cached) {
                    _quranTvState.update {
                        it.copy(
                            currentAyahIndex = idx,
                            isAyahCached = cached,
                            isOfflineVisualMode = false
                        )
                    }
                }
                prefetchQtvAdjacentAyahs(st.surahNumber, reciter, st.verses, idx)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val st = _quranTvState.value
                val canRun = st.isOpen || st.playInBackground
                when (playbackState) {
                    Player.STATE_READY -> {
                        _quranTvState.update {
                            it.copy(isBuffering = false, isOfflineVisualMode = false)
                        }
                    }
                    Player.STATE_BUFFERING -> {
                        if (st.isPlaying && !st.isAyahCached) {
                            _quranTvState.update { it.copy(isBuffering = true) }
                        }
                    }
                    Player.STATE_ENDED -> {
                        if (st.isPlaying && canRun && st.verses.isNotEmpty()) {
                            val nextSurah = if (st.surahNumber < 114) st.surahNumber + 1 else 1
                            loadQuranTvSurah(nextSurah, targetAyahNumber = 1, autoPlay = true)
                        }
                    }
                    else -> Unit
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val st = _quranTvState.value
                val canRun = st.isOpen || st.playInBackground
                if (st.isPlaying && canRun) {
                    startQuranTvOfflineVisualTimer(qtvPlayToken)
                }
            }
        })
        qtvExoPlayer = exo
        return exo
    }

    private fun prefetchQtvAdjacentAyahs(
        surahNumber: Int,
        reciter: com.example.data.quran.QuranTvReciter,
        verses: List<Ayah>,
        fromIndex: Int
    ) {
        qtvPrefetchJob?.cancel()
        qtvPrefetchJob = viewModelScope.launch(Dispatchers.IO) {
            var downloadedAny = false
            for (offset in 0..3) {
                val ayah = verses.getOrNull(fromIndex + offset) ?: continue
                val existing = QuranAudioCacheManager.getCachedAyahFile(
                    appContext, reciter.everyAyahFolder, surahNumber, ayah.numberInSurah
                )
                if (existing == null) {
                    val url = QuranTvCatalog.ayahAudioUrl(reciter, surahNumber, ayah.numberInSurah)
                    val saved = QuranAudioCacheManager.cacheAyahAudio(
                        appContext, reciter.everyAyahFolder, surahNumber, ayah.numberInSurah, url
                    )
                    if (saved != null) downloadedAny = true
                }
            }
            if (downloadedAny) {
                val currentIdx = _quranTvState.value.currentAyahIndex
                val currentAyah = verses.getOrNull(currentIdx)
                val nowCached = currentAyah != null && QuranAudioCacheManager.getCachedAyahFile(
                    appContext, reciter.everyAyahFolder, surahNumber, currentAyah.numberInSurah
                ) != null
                _quranTvState.update {
                    it.copy(
                        isAyahCached = nowCached,
                        cachedFilesCount = QuranAudioCacheManager.getCachedFilesCount(appContext),
                        cacheSizeText = QuranAudioCacheManager.getCacheSizeMb(appContext)
                    )
                }
            }
        }
    }

    private fun playQuranTvCurrentAyah() {
        val state = _quranTvState.value
        val canRun = state.isOpen || state.playInBackground
        if (!canRun || !state.isPlaying || state.verses.isEmpty()) return
        val targetIdx = state.currentAyahIndex.coerceIn(0, state.verses.lastIndex)
        val ayah = state.verses[targetIdx]
        val reciter = QuranTvCatalog.reciterById(state.reciterId)
        val token = ++qtvPlayToken

        val cachedFile = QuranAudioCacheManager.getCachedAyahFile(
            appContext, reciter.everyAyahFolder, state.surahNumber, ayah.numberInSurah
        )
        qtvVisualTimerJob?.cancel()

        _quranTvState.update {
            it.copy(
                isBuffering = cachedFile == null,
                isAyahCached = cachedFile != null,
                isOfflineVisualMode = false,
                errorAr = null
            )
        }

        // Prefetch current and next 3 ayahs so transitions stay seamless & offline-ready
        prefetchQtvAdjacentAyahs(state.surahNumber, reciter, state.verses, targetIdx)

        runCatching {
            val exo = ensureQtvExoPlayer()
            exo.playbackParameters = PlaybackParameters(state.recitationSpeed)
            val alreadyLoaded = qtvLoadedSurah == state.surahNumber &&
                qtvLoadedReciterId == reciter.id &&
                exo.mediaItemCount == state.verses.size &&
                exo.playbackState != Player.STATE_IDLE &&
                exo.playbackState != Player.STATE_ENDED

            if (alreadyLoaded) {
                if (exo.currentMediaItemIndex != targetIdx) {
                    exo.seekToDefaultPosition(targetIdx)
                }
                exo.playWhenReady = true
                exo.play()
            } else {
                // Load full Surah playlist into ExoPlayer for 100% gapless transitions between ayahs
                val items = state.verses.mapIndexed { idx, v ->
                    val localFile = QuranAudioCacheManager.getCachedAyahFile(
                        appContext, reciter.everyAyahFolder, state.surahNumber, v.numberInSurah
                    )
                    val uri = if (localFile != null) {
                        Uri.fromFile(localFile)
                    } else {
                        Uri.parse(QuranTvCatalog.ayahAudioUrl(reciter, state.surahNumber, v.numberInSurah))
                    }
                    MediaItem.Builder()
                        .setMediaId("${state.surahNumber}_$idx")
                        .setUri(uri)
                        .build()
                }
                qtvLoadedSurah = state.surahNumber
                qtvLoadedReciterId = reciter.id
                exo.setMediaItems(items, targetIdx, 0L)
                exo.prepare()
                exo.playWhenReady = true
            }
            startQuranTvWordSyncLoop()
        }.onFailure {
            startQuranTvOfflineVisualTimer(token)
        }
    }

    private fun fetchQuranTvWordSegments(surahNumber: Int, reciterId: String) {
        qtvWordSegmentsJob?.cancel()
        qtvWordSegmentsJob = viewModelScope.launch {
            val segments = QuranWordTimingLoader.fetchSurahWordSegments(surahNumber, reciterId)
            val st = _quranTvState.value
            if (st.surahNumber == surahNumber && st.reciterId == reciterId && segments.isNotEmpty()) {
                _quranTvState.update { it.copy(wordSegmentsByAyah = segments) }
            }
        }
    }

    private fun startQuranTvWordSyncLoop() {
        qtvWordSyncJob?.cancel()
        qtvWordSyncJob = viewModelScope.launch {
            while (true) {
                delay(65L)
                val st = _quranTvState.value
                if (!st.isOpen || !st.isPlaying || !st.wordHighlightEnabled) {
                    continue
                }
                val ayah = st.verses.getOrNull(st.currentAyahIndex) ?: continue
                val exo = qtvExoPlayer ?: continue
                if (st.isOfflineVisualMode) continue
                val posMs = runCatching { exo.currentPosition }.getOrDefault(0L).coerceAtLeast(0L)
                val durMs = runCatching { exo.duration }.getOrDefault(0L)
                val apiSegs = st.wordSegmentsByAyah[ayah.numberInSurah]
                val targetWordIdx = if (!apiSegs.isNullOrEmpty()) {
                    QuranWordTimingLoader.findActiveWordIndex(apiSegs, posMs)
                } else if (durMs > 0L) {
                    val words = QuranWordTimingLoader.splitAyahWords(ayah.textAr)
                    val est = QuranWordTimingLoader.estimateWordSegments(words, durMs)
                    QuranWordTimingLoader.findActiveWordIndex(est, posMs)
                } else {
                    0
                }
                if (targetWordIdx != st.currentWordIndex) {
                    _quranTvState.update { it.copy(currentWordIndex = targetWordIdx) }
                }
            }
        }
    }

    private fun startQuranTvOfflineVisualTimer(token: Long) {
        releaseQuranTvPlayerInstanceOnly()
        _quranTvState.update {
            it.copy(
                isBuffering = false,
                isOfflineVisualMode = true
            )
        }
        qtvVisualTimerJob?.cancel()
        qtvVisualTimerJob = viewModelScope.launch {
            val ms = (_quranTvState.value.ayahDurationSec * 1000L).toLong().coerceIn(2000L, 20000L)
            delay(ms)
            val canPlay = _quranTvState.value.isOpen || _quranTvState.value.playInBackground
            if (token == qtvPlayToken && _quranTvState.value.isPlaying && canPlay) {
                advanceQuranTvAyah()
            }
        }
    }

    private fun showQuranTvBanner(text: String) {
        _quranTvState.update { it.copy(statusBannerAr = text) }
        qtvBannerJob?.cancel()
        qtvBannerJob = viewModelScope.launch {
            delay(3200L)
            _quranTvState.update { it.copy(statusBannerAr = null) }
        }
    }

    private fun releaseQuranTvPlayerInstanceOnly() {
        qtvLoadedSurah = -1
        qtvLoadedReciterId = ""
        runCatching {
            qtvExoPlayer?.stop()
            qtvExoPlayer?.release()
        }
        qtvExoPlayer = null
    }

    private fun releaseQuranTvPlayer() {
        qtvPlayToken++
        qtvVisualTimerJob?.cancel()
        qtvWordSyncJob?.cancel()
        qtvWordSegmentsJob?.cancel()
        qtvPrefetchJob?.cancel()
        qtvBannerJob?.cancel()
        releaseQuranTvPlayerInstanceOnly()
    }
}
