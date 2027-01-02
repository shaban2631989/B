package com.example

import android.Manifest
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SmartDisplay
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import com.example.data.content.TickerPosition
import com.example.data.local.PageLayoutSerializer
import com.example.permissions.AppPermissionHelper
import com.example.ui.LibraryDestination
import com.example.ui.MainTab
import com.example.ui.MainViewModel
import com.example.ui.components.DueDhikrPopupCard
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.NowPlayingBottomSheet
import com.example.ui.components.PermissionsPromptDialog
import com.example.ui.components.QuranTvBackgroundMiniBar
import com.example.ui.components.ReligiousTickerOverlay
import com.example.ui.components.SalawatReminderPopupCard
import com.example.ui.screens.AudioLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.MediaPlayerScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.QuranTvScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.NoorAlImanTheme
import com.example.ui.theme.tvFocusable
import com.example.widget.WidgetUpdateHelper

class MainActivity : ComponentActivity() {
    private val latestIntentState = mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        latestIntentState.value = intent
        WidgetUpdateHelper.updateAll(this)
        setContent {
            val viewModel: MainViewModel = viewModel()
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val activeIntent by latestIntentState

            LaunchedEffect(activeIntent) {
                activeIntent?.let { handleDeepLinkIntent(it, viewModel) }
            }

            NoorAlImanTheme(darkTheme = prefs.nightMode) {
                NoorAlImanApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        latestIntentState.value = intent
    }

    private fun handleDeepLinkIntent(intent: Intent, viewModel: MainViewModel) {
        val targetTab = intent.getStringExtra("target_tab")
        val targetLibrary = intent.getStringExtra("target_library")
        val targetQtv = intent.getBooleanExtra("target_qtv", false)

        if (targetQtv) {
            viewModel.openQuranTv()
        } else if (targetTab != null) {
            val parsedTab = runCatching { MainTab.valueOf(targetTab) }.getOrNull()
            if (parsedTab != null) {
                viewModel.selectTab(parsedTab)
            }
            when (targetLibrary) {
                "ADHKAR" -> viewModel.openLibrarySection(LibraryDestination.Adhkar())
                "ISLAMWEB" -> viewModel.openLibrarySection(LibraryDestination.IslamwebAudio)
            }
        }
        intent.removeExtra("target_tab")
        intent.removeExtra("target_library")
        intent.removeExtra("target_qtv")
    }
}

private data class NavDestination(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(MainTab.HOME, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(MainTab.QURAN, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    NavDestination(MainTab.LIBRARY, Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    NavDestination(MainTab.AUDIO, Icons.Rounded.Headphones, Icons.Outlined.Headphones),
    NavDestination(MainTab.MEDIA, Icons.Rounded.SmartDisplay, Icons.Outlined.SmartDisplay),
    NavDestination(MainTab.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun NoorAlImanApp(viewModel: MainViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val libraryDestination by viewModel.libraryDestination.collectAsStateWithLifecycle()
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val schedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val quranState by viewModel.quranState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val downloadedAudio by viewModel.downloadedAudio.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val showNowPlaying by viewModel.showNowPlayingSheet.collectAsStateWithLifecycle()
    val showSalawatPopup by viewModel.showSalawatPopup.collectAsStateWithLifecycle()
    val dueDhikrPopup by viewModel.dueDhikrPopup.collectAsStateWithLifecycle()
    val adhanPreviewLoading by viewModel.adhanPreviewLoading.collectAsStateWithLifecycle()
    val localMp3Playlist by viewModel.localMp3Playlist.collectAsStateWithLifecycle()
    val localVideos by viewModel.localVideos.collectAsStateWithLifecycle()
    val videoChannels by viewModel.videoChannels.collectAsStateWithLifecycle()
    val isSyncingChannels by viewModel.isSyncingChannels.collectAsStateWithLifecycle()
    val isImportingIptv by viewModel.isImportingIptv.collectAsStateWithLifecycle()
    val iptvImportStatus by viewModel.iptvImportStatus.collectAsStateWithLifecycle()
    val activeVideo by viewModel.activeVideo.collectAsStateWithLifecycle()
    val mediaSubTab by viewModel.mediaSubTab.collectAsStateWithLifecycle()
    val quranTvState by viewModel.quranTvState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var permissionStatus by remember { mutableStateOf(AppPermissionHelper.readStatus(context)) }
    val startupPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionStatus = AppPermissionHelper.readStatus(context)
        if (results[Manifest.permission.POST_NOTIFICATIONS] == true) {
            viewModel.rescheduleNotifications()
        }
        if (results[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            viewModel.detectCityFromLocation()
        }
        viewModel.markPermissionsPromptShown()
    }

    if (selectedTab != MainTab.HOME) {
        BackHandler { viewModel.selectTab(MainTab.HOME) }
    }

    val orderedNavDestinations = remember(prefs.pageLayout.navTabOrder) {
        PageLayoutSerializer.applyStringOrder(
            items = navDestinations,
            savedOrder = prefs.pageLayout.navTabOrder,
            keyOf = { it.tab.name }
        )
    }

    val showTvPlayerSettings by viewModel.showTvPlayerSettingsDialog.collectAsStateWithLifecycle()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (keyEvent.key) {
                    Key.Menu, Key.Settings, Key.Info -> {
                        if (!quranTvState.isOpen) {
                            viewModel.onRemoteMenuPressed()
                            true
                        } else false
                    }
                    Key.MediaPlayPause -> {
                        viewModel.toggleMediaPlayPause()
                        true
                    }
                    Key.MediaNext -> {
                        viewModel.mediaNext()
                        true
                    }
                    Key.MediaPrevious -> {
                        viewModel.mediaPrev()
                        true
                    }
                    Key.MediaStop -> {
                        viewModel.stopAllMedia()
                        true
                    }
                    else -> false
                }
            }
    ) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 4.dp
                    ) {
                        orderedNavDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.titleAr
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.tab.titleAr,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier
                                    .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.09f)
                                    .testTag("nav_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    // Tablet & Android TV modern ergonomic side NavigationRail
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.height(14.dp))
                        Icon(
                            Icons.Rounded.Mosque,
                            contentDescription = "نور الإيمان",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(16.dp))
                        orderedNavDestinations.forEach { dest ->
                            val selected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.titleAr
                                    )
                                },
                                label = { Text(dest.tab.titleAr, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier
                                    .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.09f)
                                    .testTag("rail_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (selectedTab) {
                        MainTab.HOME -> HomeScreen(
                            schedule = schedule,
                            weatherState = weatherState,
                            prefs = prefs,
                            downloadedCount = downloadedAudio.size,
                            onToggleNightMode = viewModel::toggleNightMode,
                            onRefreshWeather = { viewModel.refreshWeather() },
                            onOpenTab = viewModel::selectTab,
                            onOpenMediaPlayer = viewModel::openMediaPlayer,
                            onOpenSurah = viewModel::openSurah,
                            onOpenQuranTv = viewModel::openQuranTv,
                            onOpenLibrary = viewModel::openLibrarySection,
                            onPlayTrack = viewModel::playTrack,
                            onUpdatePageLayout = viewModel::updatePageLayout,
                            onResetPageLayout = viewModel::resetAllPageLayouts
                        )
                        MainTab.QURAN -> QuranScreen(
                            quranState = quranState,
                            prefs = prefs,
                            bookmarks = bookmarks,
                            downloadedAudio = downloadedAudio,
                            downloadProgress = playerState.downloadProgress,
                            onOpenSurah = viewModel::openSurah,
                            onCloseSurah = viewModel::closeSurahReader,
                            onPlaySurahAudio = viewModel::playSurahAudio,
                            onDownloadSurahAudio = viewModel::downloadSurahAudio,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onAdjustFontSize = viewModel::adjustFontSize,
                            onSelectReadingTheme = viewModel::setReadingTheme,
                            onSelectAyahForStudy = viewModel::selectAyahForStudy,
                            onSelectTafsirEdition = viewModel::setTafsirEdition,
                            onToggleInlineTafsir = viewModel::setShowInlineTafsir,
                            onToggleWordMeanings = viewModel::setShowWordMeanings,
                            onSetMushafLayoutStyle = viewModel::setMushafLayoutStyle,
                            onAddPdfUri = viewModel::addPdfMushafFromUri,
                            onOpenPdfMushaf = viewModel::openPdfMushaf,
                            onClosePdfMushaf = viewModel::closePdfMushaf,
                            onUpdatePdfPage = viewModel::updatePdfMushafPage,
                            onOpenSettingsTab = { viewModel.selectTab(MainTab.SETTINGS) },
                            onUpdatePageLayout = viewModel::updatePageLayout,
                            onResetPageLayout = viewModel::resetAllPageLayouts
                        )
                        MainTab.LIBRARY -> LibraryScreen(
                            destination = libraryDestination,
                            prefs = prefs,
                            schedule = schedule,
                            bookmarks = bookmarks,
                            downloadedAudio = downloadedAudio,
                            downloadProgress = playerState.downloadProgress,
                            playerState = playerState,
                            onNavigate = viewModel::openLibrarySection,
                            onBack = viewModel::backFromLibrarySection,
                            onOpenSurah = viewModel::openSurah,
                            onToggleBookmark = viewModel::toggleBookmark,
                            onIncrementTasbih = viewModel::incrementTasbih,
                            onPlayTrack = viewModel::playTrack,
                            onToggleAudioPlayPause = viewModel.audioPlayer::togglePlayPause,
                            onSkipNextAudio = viewModel.audioPlayer::skipNext,
                            onSkipPrevAudio = viewModel.audioPlayer::skipPrevious,
                            onDownloadTrack = viewModel::downloadTrack,
                            onDownloadAllTracks = viewModel::downloadAllTracks,
                            onSaveOfflineLectureAudio = viewModel::saveOfflineLectureAudio,
                            onExportToPhone = viewModel::exportDownloadedToPhone,
                            onDeleteDownloaded = viewModel::deleteDownloaded,
                            onSelectReciter = viewModel::selectReciter,
                            onSelectCity = viewModel::selectCity,
                            onSaveCustomMapLocation = viewModel::setCustomMapLocation,
                            onSelectMethod = viewModel::selectMethod,
                            onSetSinglePrayerNotify = viewModel::setSinglePrayerNotify,
                            onSelectMuezzin = viewModel::selectMuezzin,
                            onPreviewMuezzin = viewModel::previewMuezzinVoice,
                            onImportCustomMuezzinAudio = viewModel::importCustomMuezzinAudio,
                            onRemoveCustomMuezzinVoice = viewModel::removeCustomMuezzinVoice,
                            onImportIslamwebUrl = viewModel::importIslamwebAudioFromUrl,
                            onRemoveIslamwebItem = viewModel::removeIslamwebImportedItem,
                            onOpenSettingsTab = { viewModel.selectTab(MainTab.SETTINGS) },
                            onUpdatePageLayout = viewModel::updatePageLayout,
                            onResetPageLayout = viewModel::resetAllPageLayouts
                        )
                        MainTab.AUDIO -> AudioLibraryScreen(
                            prefs = prefs,
                            playerState = playerState,
                            downloadedAudio = downloadedAudio,
                            onSelectReciter = viewModel::selectReciter,
                            onPlayTrack = viewModel::playTrack,
                            onDownloadTrack = viewModel::downloadTrack,
                            onDownloadAllTracks = viewModel::downloadAllTracks,
                            onExportToPhone = viewModel::exportDownloadedToPhone,
                            onDeleteDownloaded = viewModel::deleteDownloaded,
                            onUpdatePageLayout = viewModel::updatePageLayout
                        )
                        MainTab.MEDIA -> MediaPlayerScreen(
                            selectedSubTab = mediaSubTab,
                            onSelectSubTab = viewModel::setMediaSubTab,
                            activeVideo = activeVideo,
                            videoChannels = videoChannels,
                            isSyncingChannels = isSyncingChannels,
                            localVideos = localVideos,
                            onSelectVideo = viewModel::selectVideo,
                            onPrevChannel = viewModel::prevVideoChannel,
                            onNextChannel = viewModel::nextVideoChannel,
                            onSyncChannels = viewModel::refreshLiveVideoChannels,
                            onPickLocalVideos = viewModel::openLocalVideoUris,
                            onAddCustomVideoUrl = viewModel::addCustomVideoUrl,
                            isImportingIptv = isImportingIptv,
                            iptvImportStatus = iptvImportStatus,
                            onDismissIptvStatus = viewModel::clearIptvImportStatus,
                            onImportIptvFile = viewModel::importIptvFromUri,
                            onImportIptvUrl = viewModel::importIptvFromUrl,
                            onAddXtreamIptv = viewModel::addXtreamIptvSource,
                            onRefreshIptvSource = viewModel::refreshIptvSource,
                            onRefreshAllIptvSources = viewModel::refreshAllIptvSources,
                            onRemoveIptvSource = viewModel::removeIptvSource,
                            onSetIptvAutoRefresh = viewModel::setIptvAutoRefresh,
                            onImportIptvRawText = viewModel::importIptvFromRawText,
                            onRemoveImportedIptv = viewModel::removeImportedIptvChannel,
                            onClearImportedIptv = viewModel::clearImportedIptvChannels,
                            localMp3Playlist = localMp3Playlist,
                            downloadedAudio = downloadedAudio,
                            playerState = playerState,
                            onPickLocalMp3s = { uris -> viewModel.addLocalMp3Uris(uris, autoPlay = true) },
                            onRemoveLocalMp3 = viewModel::removeLocalMp3,
                            onPlayTrack = viewModel::playTrack,
                            onToggleAudioPlayPause = viewModel.audioPlayer::togglePlayPause,
                            onSeekAudio = viewModel.audioPlayer::seekTo,
                            onAudioNext = viewModel.audioPlayer::skipNext,
                            onAudioPrev = viewModel.audioPlayer::skipPrevious,
                            onSkipForward10s = viewModel.audioPlayer::skipForward10s,
                            onSkipBackward10s = viewModel.audioPlayer::skipBackward10s,
                            onToggleRepeat = viewModel.audioPlayer::toggleRepeat,
                            onToggleShuffle = viewModel.audioPlayer::toggleShuffle,
                            onSetAudioSpeed = viewModel.audioPlayer::setPlaybackSpeed,
                            onSetAudioVolume = viewModel.audioPlayer::setPlayerVolume,
                            onMarkAbLoopA = viewModel.audioPlayer::markAbLoopPointA,
                            onMarkAbLoopB = viewModel.audioPlayer::markAbLoopPointB,
                            onClearAbLoop = viewModel.audioPlayer::clearAbLoop,
                            onSelectEqPreset = viewModel.audioPlayer::applyEqPreset,
                            onSetEqBand = viewModel.audioPlayer::setEqBandLevel,
                            onSelectSleepTimer = viewModel.audioPlayer::setSleepTimer,
                            prefs = prefs,
                            onUpdatePageLayout = viewModel::updatePageLayout,
                            onMoveLocalMp3 = viewModel::moveLocalMp3
                        )
                        MainTab.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            adhanPreviewLoading = adhanPreviewLoading,
                            onSetNightMode = viewModel::setNightMode,
                            onSetReadingTheme = viewModel::setReadingTheme,
                            onAdjustFontSize = viewModel::adjustFontSize,
                            onSelectCity = viewModel::selectCity,
                            onSaveCustomMapLocation = viewModel::setCustomMapLocation,
                            onSelectReciter = viewModel::selectReciter,
                            onSetPrayerNotificationsEnabled = viewModel::setPrayerNotificationsEnabled,
                            onSetSinglePrayerNotify = viewModel::setSinglePrayerNotify,
                            onSelectMuezzin = viewModel::selectMuezzin,
                            onPreviewMuezzin = viewModel::previewMuezzinVoice,
                            onImportCustomMuezzinAudio = viewModel::importCustomMuezzinAudio,
                            onRemoveCustomMuezzinVoice = viewModel::removeCustomMuezzinVoice,
                            onSetAdhanSoundMode = viewModel::setAdhanSoundMode,
                            onSetPreAdhanMinutes = viewModel::setPreAdhanMinutes,
                            onSetAdhanDisplayStyle = viewModel::setAdhanDisplayStyle,
                            onSetShowAdhanDua = viewModel::setShowAdhanDua,
                            onSetAdhkarTime = viewModel::setAdhkarTime,
                            onSetSalawatEnabled = viewModel::setSalawatEnabled,
                            onSetSalawatFormula = viewModel::setSalawatFormula,
                            onSetSalawatVoice = viewModel::setSalawatVoice,
                            onImportCustomSalawatAudio = viewModel::importCustomSalawatAudio,
                            onRemoveCustomSalawatVoice = viewModel::removeCustomSalawatVoice,
                            onSetSalawatInterval = viewModel::setSalawatInterval,
                            onSetSalawatSound = viewModel::setSalawatSoundEnabled,
                            onSetSalawatVolume = viewModel::setSalawatVolume,
                            onSetSalawatVoiceRepeatCount = viewModel::setSalawatVoiceRepeatCount,
                            onSetSalawatStartMode = viewModel::setSalawatStartMode,
                            onSetSalawatStartTime = viewModel::setSalawatStartTime,
                            onSetSalawatEndTime = viewModel::setSalawatEndTime,
                            onSetSalawatPosition = viewModel::setSalawatPosition,
                            onUpsertSalawatOverride = viewModel::upsertSalawatOverride,
                            onRemoveSalawatOverride = viewModel::removeSalawatOverride,
                            onPreviewSalawatVoice = viewModel::previewSalawatVoice,
                            onSaveSalawatOfflineAudio = viewModel::saveSalawatOfflineAudio,
                            onTriggerSalawatNow = { viewModel.triggerSalawatReminder(sendSystemNotification = true) },
                            onSetTickerEnabled = viewModel::setTickerEnabled,
                            onSetTickerContentType = viewModel::setTickerContentType,
                            onSetTickerIntervalSeconds = viewModel::setTickerIntervalSeconds,
                            onSetTickerPosition = viewModel::setTickerPosition,
                            onSetTickerShape = viewModel::setTickerShape,
                            onSetTickerSize = viewModel::setTickerSize,
                            onDetectCityFromLocation = viewModel::detectCityFromLocation,
                            onNotificationsGranted = viewModel::rescheduleNotifications,
                            onSelectMushafEdition = viewModel::setMushafEdition,
                            onSetMushafLayoutStyle = viewModel::setMushafLayoutStyle,
                            onSetMushafLineHeight = viewModel::setMushafLineHeight,
                            onSelectTafsirEdition = viewModel::setTafsirEdition,
                            onSetShowInlineTafsir = viewModel::setShowInlineTafsir,
                            onSetShowWordMeanings = viewModel::setShowWordMeanings,
                            onSetWordMeaningsStyle = viewModel::setWordMeaningsStyle,
                            onAddPdfUri = viewModel::addPdfMushafFromUri,
                            onOpenPdfMushaf = viewModel::openPdfMushaf,
                            onRemovePdfMushaf = viewModel::removePdfMushaf,
                            onSetAdhkarDisplayWhen = viewModel::setAdhkarDisplayWhen,
                            onSetSleepAdhkarNotify = viewModel::setSleepAdhkarNotify,
                            onSetSleepAdhkarTime = viewModel::setSleepAdhkarTime,
                            onSetAfterPrayerAdhkarNotify = viewModel::setAfterPrayerAdhkarNotify,
                            onSetFeaturedDhikrId = viewModel::setFeaturedDhikrId,
                            onUpsertDhikrConfig = viewModel::upsertDhikrConfig,
                            onDeleteCustomDhikr = viewModel::deleteCustomDhikr,
                            onUpdatePageLayout = viewModel::updatePageLayout,
                            onResetPageLayout = viewModel::resetAllPageLayouts
                        )
                    }

                    // Customizable Floating Religious Notification Bar (Adhkar & Hadiths)
                    ReligiousTickerOverlay(
                        prefs = prefs,
                        onOpenSettings = { viewModel.selectTab(MainTab.SETTINGS) }
                    )

                    // Interactive Salawat ("صلِّ على النبي ﷺ") Popup with configurable screen position
                    val salawatAlign = when (prefs.salawatPosition) {
                        TickerPosition.TOP -> Alignment.TopCenter
                        TickerPosition.TOP_START -> Alignment.TopStart
                        TickerPosition.TOP_END -> Alignment.TopEnd
                        TickerPosition.CENTER -> Alignment.Center
                        TickerPosition.BOTTOM -> Alignment.BottomCenter
                        TickerPosition.BOTTOM_START -> Alignment.BottomStart
                        TickerPosition.BOTTOM_END -> Alignment.BottomEnd
                    }
                    val salawatTopPad = if (
                        prefs.salawatPosition == TickerPosition.TOP ||
                        prefs.salawatPosition == TickerPosition.TOP_START ||
                        prefs.salawatPosition == TickerPosition.TOP_END
                    ) 74.dp else 0.dp
                    val salawatBottomPad = if (
                        prefs.salawatPosition == TickerPosition.BOTTOM ||
                        prefs.salawatPosition == TickerPosition.BOTTOM_START ||
                        prefs.salawatPosition == TickerPosition.BOTTOM_END
                    ) 92.dp else 0.dp
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showSalawatPopup,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(salawatAlign)
                            .padding(top = salawatTopPad, bottom = salawatBottomPad)
                    ) {
                        SalawatReminderPopupCard(
                            formulaId = prefs.salawatFormulaId,
                            overrides = prefs.salawatOverrides,
                            totalCount = prefs.totalSalawatCount,
                            onPlayVoice = { viewModel.previewSalawatVoice() },
                            onConfirmSalawat = viewModel::confirmAndCountSalawat,
                            onDismiss = viewModel::dismissSalawatPopup
                        )
                    }

                    // Per-Dhikr Scheduled Popup Alert
                    androidx.compose.animation.AnimatedVisibility(
                        visible = dueDhikrPopup != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 92.dp)
                    ) {
                        dueDhikrPopup?.let { due ->
                            DueDhikrPopupCard(
                                due = due,
                                onDismiss = viewModel::dismissDueDhikrPopup
                            )
                        }
                    }

                    // Persistent Floating Mini-Players (Quran TV background + Audio)
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .then(
                                if (useNavRail) Modifier.navigationBarsPadding()
                                else Modifier
                            )
                            .padding(bottom = 4.dp)
                    ) {
                        AnimatedVisibility(
                            visible = !quranTvState.isOpen && quranTvState.isBackgroundActive,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            QuranTvBackgroundMiniBar(
                                state = quranTvState,
                                onOpen = viewModel::openQuranTv,
                                onTogglePlayPause = viewModel::toggleQuranTvPlayPause,
                                onNext = viewModel::nextQuranTvAyah,
                                onStop = viewModel::stopQuranTvPlayback
                            )
                        }
                        MiniAudioPlayerBar(
                            playerState = playerState,
                            onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
                            onClose = viewModel.audioPlayer::stop,
                            onExpand = { viewModel.setShowNowPlayingSheet(true) },
                            onOpenVideoPlayer = { viewModel.openMediaPlayer(0) },
                            onOpenMp3Player = { viewModel.openMediaPlayer(1) }
                        )
                    }
                }
            }
        }
    }

    if (!prefs.permissionsPromptShown &&
        (permissionStatus.missingRuntimePermissions.isNotEmpty() || !permissionStatus.exactAlarmGranted)
    ) {
        PermissionsPromptDialog(
            status = permissionStatus,
            onGrantRuntimePermissions = {
                val missing = permissionStatus.missingRuntimePermissions
                if (missing.isNotEmpty()) {
                    startupPermLauncher.launch(missing)
                }
            },
            onOpenExactAlarmSettings = {
                viewModel.markPermissionsPromptShown()
                runCatching {
                    context.startActivity(AppPermissionHelper.buildExactAlarmSettingsIntent(context))
                }
            },
            onDismiss = viewModel::markPermissionsPromptShown
        )
    }

    if (showNowPlaying) {
        NowPlayingBottomSheet(
            playerState = playerState,
            onDismiss = { viewModel.setShowNowPlayingSheet(false) },
            onTogglePlayPause = viewModel.audioPlayer::togglePlayPause,
            onNext = viewModel.audioPlayer::skipNext,
            onPrev = viewModel.audioPlayer::skipPrevious,
            onSeek = viewModel.audioPlayer::seekTo,
            onToggleRepeat = viewModel.audioPlayer::toggleRepeat,
            onSelectSleepTimer = viewModel.audioPlayer::setSleepTimer,
            onToggleShuffle = viewModel.audioPlayer::toggleShuffle,
            onSetSpeed = viewModel.audioPlayer::setPlaybackSpeed,
            onSkipForward10s = viewModel.audioPlayer::skipForward10s,
            onSkipBackward10s = viewModel.audioPlayer::skipBackward10s
        )
    }

    if (quranTvState.isOpen) {
        QuranTvScreen(
            state = quranTvState,
            onClose = viewModel::closeQuranTv,
            onSelectTab = viewModel::setQuranTvTab,
            onTogglePlayPause = viewModel::toggleQuranTvPlayPause,
            onToggleFullscreen = viewModel::toggleQuranTvFullscreen,
            onToggleTafsirOverlay = viewModel::toggleQuranTvTafsirOverlay,
            onScrubToAyah = viewModel::scrubQuranTvToAyah,
            onPrevAyah = viewModel::prevQuranTvAyah,
            onNextAyah = viewModel::nextQuranTvAyah,
            onSelectSurah = { surahNum ->
                viewModel.loadQuranTvSurah(surahNum, targetAyahNumber = 1, autoPlay = true)
            },
            onSelectJuz = viewModel::selectQuranTvJuz,
            onSelectReciter = viewModel::selectQuranTvReciter,
            onSelectBackdrop = viewModel::selectQuranTvBackdrop,
            onSetFont = viewModel::setQtvFont,
            onSetColor = viewModel::setQtvColor,
            onSetFontSize = viewModel::setQtvFontSize,
            onSetVerseVisible = viewModel::setQtvVerseVisible,
            onSetAyahNumberVisible = viewModel::setQtvAyahNumberVisible,
            onSetVerseBoxStyle = viewModel::setQtvVerseBoxStyle,
            onSetAyahDurationSec = viewModel::setQtvAyahDurationSec,
            onSetRecitationSpeed = viewModel::setQtvRecitationSpeed,
            onSetTransitionSpeedMs = viewModel::setQtvTransitionSpeedMs,
            onSetBackdropMotionSpeed = viewModel::setQtvBackdropMotionSpeed,
            onSetBackdropDim = viewModel::setQtvBackdropDim,
            onSetWordHighlightEnabled = viewModel::setQtvWordHighlightEnabled,
            onSetPlayInBackground = viewModel::setQuranTvPlayInBackground,
            onStopPlayback = viewModel::stopQuranTvPlayback,
            onImportCustomBackdrop = viewModel::importCustom8kBackdrop,
            onClearCustomBackdrop = { viewModel.setQuranTvCustomBackdrop(null) },
            onClearCache = viewModel::clearQuranTvCache,
            onRefreshCacheStats = viewModel::refreshQuranTvCacheStats,
            onSetVerseAnimationStyle = viewModel::setQtvVerseAnimationStyle
        )
    }

    if (showTvPlayerSettings) {
        Dialog(onDismissRequest = { viewModel.setShowTvPlayerSettingsDialog(false) }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .testTag("universal_tv_player_settings_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "إعدادات المشغل والتحكم بالريموت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.setShowTvPlayerSettingsDialog(false) },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                        }
                    }

                    val activeTitle = playerState.currentTrack?.titleAr
                        ?: activeVideo?.titleAr
                        ?: "لا يوجد تشغيل نشط"
                    Text(
                        text = "المشغل الحالي: $activeTitle",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.mediaPrev() },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                        ) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق")
                        }
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.toggleMediaPlayPause() },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                        ) {
                            Icon(
                                if (playerState.isPlaying || quranTvState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل أو إيقاف"
                            )
                        }
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.mediaNext() },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "التالي")
                        }
                        androidx.compose.material3.IconButton(
                            onClick = { viewModel.stopAllMedia(); viewModel.setShowTvPlayerSettingsDialog(false) },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = "إيقاف كلي")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.setShowTvPlayerSettingsDialog(false)
                                if (playerState.currentTrack != null) {
                                    viewModel.setShowNowPlayingSheet(true)
                                } else {
                                    viewModel.selectTab(MainTab.MEDIA)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.07f)
                        ) {
                            Text("فتح إعدادات المشغل الكاملة")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.setShowTvPlayerSettingsDialog(false)
                                viewModel.openQuranTv()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.07f)
                        ) {
                            Text("قرآن تي في")
                        }
                    }
                }
            }
        }
    }
}
