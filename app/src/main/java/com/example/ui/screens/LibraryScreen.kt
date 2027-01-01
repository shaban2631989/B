package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.AudioTrack
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.AdhkarRepository
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.DhikrCategory
import com.example.data.content.NawawiRepository
import com.example.data.content.ProphetStory
import com.example.data.content.StoriesRepository
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.quran.toArabicDigits
import com.example.ui.LibraryDestination
import com.example.ui.components.ArtworkBanner
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.ReorderItemControlsRow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun LibraryScreen(
    destination: LibraryDestination,
    prefs: UserPreferences,
    schedule: DailyPrayerSchedule,
    bookmarks: List<BookmarkEntity>,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    playerState: AudioPlayerState = AudioPlayerState(),
    onNavigate: (LibraryDestination) -> Unit,
    onBack: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onIncrementTasbih: () -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onToggleAudioPlayPause: () -> Unit = {},
    onSkipNextAudio: () -> Unit = {},
    onSkipPrevAudio: () -> Unit = {},
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onSaveOfflineLectureAudio: (String, String, String, String, String, (String) -> Unit) -> Unit,
    onExportToPhone: (DownloadedAudioEntity, (String) -> Unit) -> Unit,
    onDeleteDownloaded: (DownloadedAudioEntity) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSelectCity: (String) -> Unit,
    onSaveCustomMapLocation: (Double, Double, String, String) -> Unit = { _, _, _, _ -> },
    onSelectMethod: (String) -> Unit,
    onSetSinglePrayerNotify: (String, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String) -> Unit,
    onImportCustomMuezzinAudio: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onRemoveCustomMuezzinVoice: (String) -> Unit = {},
    onImportIslamwebUrl: (String, String, (String) -> Unit) -> Unit = { _, _, _ -> },
    onRemoveIslamwebItem: (String) -> Unit = {},
    onOpenSettingsTab: () -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {},
    onResetPageLayout: () -> Unit = {}
) {
    if (destination != LibraryDestination.Hub) {
        BackHandler { onBack() }
    }

    when (destination) {
        LibraryDestination.Hub -> LibraryHubScreen(
            onNavigate = onNavigate,
            bookmarkCount = bookmarks.size,
            downloadedCount = downloadedAudio.size,
            prefs = prefs,
            onUpdatePageLayout = onUpdatePageLayout
        )
        is LibraryDestination.Adhkar -> AdhkarReaderScreen(
            initialTab = destination.initialTab,
            prefs = prefs,
            playerState = playerState,
            downloadedAudio = downloadedAudio,
            downloadProgress = downloadProgress,
            onOpenSettings = onOpenSettingsTab,
            onPlayTrack = onPlayTrack,
            onDownloadTrack = onDownloadTrack,
            onToggleAudioPlayPause = onToggleAudioPlayPause,
            onSkipNextAudio = onSkipNextAudio,
            onSkipPrevAudio = onSkipPrevAudio,
            onBack = onBack
        )
        LibraryDestination.Stories -> StoriesListAndReaderScreen(
            bookmarks = bookmarks,
            fontSizeSp = prefs.readerFontSizeSp,
            onToggleBookmark = onToggleBookmark,
            onBack = onBack
        )
        LibraryDestination.Nawawi -> NawawiScreen(
            bookmarks = bookmarks,
            fontSizeSp = prefs.readerFontSizeSp,
            onToggleBookmark = onToggleBookmark,
            onBack = onBack
        )
        LibraryDestination.Lectures -> LecturesScreen(
            bookmarks = bookmarks,
            downloadedAudio = downloadedAudio,
            downloadProgress = downloadProgress,
            fontSizeSp = prefs.readerFontSizeSp,
            onToggleBookmark = onToggleBookmark,
            onPlayTrack = onPlayTrack,
            onDownloadTrack = onDownloadTrack,
            onDownloadAllTracks = onDownloadAllTracks,
            onSaveOfflineLectureAudio = onSaveOfflineLectureAudio,
            onBack = onBack
        )
        LibraryDestination.OfflineAudio -> LibraryOfflineAudioScreen(
            prefs = prefs,
            downloadedAudio = downloadedAudio,
            downloadProgress = downloadProgress,
            onSelectReciter = onSelectReciter,
            onPlayTrack = onPlayTrack,
            onDownloadTrack = onDownloadTrack,
            onDownloadAllTracks = onDownloadAllTracks,
            onSaveOfflineLectureAudio = onSaveOfflineLectureAudio,
            onExportToPhone = onExportToPhone,
            onDeleteDownloaded = onDeleteDownloaded,
            onBack = onBack
        )
        LibraryDestination.Hisn -> HisnScreen(
            bookmarks = bookmarks,
            fontSizeSp = prefs.readerFontSizeSp,
            onToggleBookmark = onToggleBookmark,
            onBack = onBack
        )
        LibraryDestination.Ruqyah -> RuqyahScreen(
            fontSizeSp = prefs.readerFontSizeSp,
            downloadedAudio = downloadedAudio,
            downloadProgress = downloadProgress,
            onPlayTrack = onPlayTrack,
            onDownloadTrack = onDownloadTrack,
            onDownloadAllTracks = onDownloadAllTracks,
            onBack = onBack
        )
        LibraryDestination.Tasbih -> TasbihScreen(
            totalSaved = prefs.totalTasbihCount,
            onIncrementTotal = onIncrementTasbih,
            onBack = onBack
        )
        LibraryDestination.PrayerTimes -> PrayerTimesDetailScreen(
            schedule = schedule,
            prefs = prefs,
            onSelectCity = onSelectCity,
            onSaveCustomMapLocation = onSaveCustomMapLocation,
            onSelectMethod = onSelectMethod,
            onSetSinglePrayerNotify = onSetSinglePrayerNotify,
            onSelectMuezzin = onSelectMuezzin,
            onPreviewMuezzin = onPreviewMuezzin,
            onImportCustomMuezzinAudio = onImportCustomMuezzinAudio,
            onRemoveCustomMuezzinVoice = onRemoveCustomMuezzinVoice,
            onOpenMuezzinSettings = onOpenSettingsTab,
            onBack = onBack
        )
        LibraryDestination.Bookmarks -> BookmarksScreen(
            bookmarks = bookmarks,
            onOpenSurah = onOpenSurah,
            onOpenDestination = onNavigate,
            onRemoveBookmark = { b -> onToggleBookmark(b.id, b.category, b.titleAr, b.subtitleAr) },
            onBack = onBack
        )
        LibraryDestination.IslamwebAudio -> IslamwebAudioScreen(
            importedItems = prefs.islamwebImportedItems,
            downloadedAudio = downloadedAudio,
            downloadProgress = downloadProgress,
            playerState = playerState,
            onPlayTrack = onPlayTrack,
            onTogglePlayPause = onToggleAudioPlayPause,
            onDownloadTrack = onDownloadTrack,
            onDownloadAllTracks = onDownloadAllTracks,
            onImportFromUrl = onImportIslamwebUrl,
            onRemoveImportedItem = onRemoveIslamwebItem,
            onBack = onBack
        )
    }
}

private data class LibraryItemCard(
    val key: String,
    val titleAr: String,
    val descAr: String,
    val icon: ImageVector,
    val color: Color,
    val dest: LibraryDestination
)

@Composable
private fun LibraryHubScreen(
    onNavigate: (LibraryDestination) -> Unit,
    bookmarkCount: Int,
    downloadedCount: Int,
    prefs: UserPreferences,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit
) {
    var isEditMode by remember { mutableStateOf(false) }
    val rawCards = listOf(
        LibraryItemCard("islamweb_audio", "صوتيات إسلام ويب", "قوائم وملفات مرتبة • استيراد روابط وتنزيل بدون إنترنت", Icons.Rounded.LibraryMusic, Color(0xFF0A7E64), LibraryDestination.IslamwebAudio),
        LibraryItemCard("adhkar", "أذكار الصباح والمساء", "مشغل وتنزيل صوتي لكل ذكر مطابق للنص المكتوب", Icons.Rounded.Flare, MaterialTheme.colorScheme.secondary, LibraryDestination.Adhkar(0)),
        LibraryItemCard("offline_audio", "صوتيات المكتبة بدون إنترنت", "تحميل التلاوات والرقية والمحاضرات والأذان للهاتف ($downloadedCount)", Icons.Rounded.DownloadForOffline, Color(0xFF0E7490), LibraryDestination.OfflineAudio),
        LibraryItemCard("lectures", "محاضرات وخطب المشايخ", "١٤ عالماً وداعية • خطب جمعة ودروس صوتية ومكتوبة", Icons.Rounded.RecordVoiceOver, Color(0xFF0E6B5C), LibraryDestination.Lectures),
        LibraryItemCard("stories", "قصص الأنبياء", "١٤ قصة قرآنية مع العبر والدروس المستفادة", Icons.Rounded.AutoStories, Color(0xFF8B5E1A), LibraryDestination.Stories),
        LibraryItemCard("nawawi", "الأربعين النووية", "٤٢ حديثاً صحيحاً مع الراوي والتخريج والشرح", Icons.Rounded.HistoryEdu, Color(0xFF285F6B), LibraryDestination.Nawawi),
        LibraryItemCard("hisn", "حصن المسلم", "أدعية اليوم والليلة مصنفة وسهلة البحث", Icons.Rounded.Shield, MaterialTheme.colorScheme.primary, LibraryDestination.Hisn),
        LibraryItemCard("ruqyah", "الرقية الشرعية", "آيات الشفاء والأدعية النبوية مع الاستماع والتحميل", Icons.Rounded.Spa, Color(0xFF5D4678), LibraryDestination.Ruqyah),
        LibraryItemCard("tasbih", "المسبحة الإلكترونية", "عداد ذكي مع الأذكار المأثورة وحفظ الإجمالي", Icons.Rounded.TouchApp, Color(0xFF8C5324), LibraryDestination.Tasbih),
        LibraryItemCard("prayer_times", "المؤذن ومواقيت الصلاة", "جدول الصلاة الكامل، المدينة، وطريقة الحساب", Icons.Rounded.AccessTimeFilled, MaterialTheme.colorScheme.tertiary, LibraryDestination.PrayerTimes),
        LibraryItemCard("bookmarks", "المحفوظات ($bookmarkCount)", "السور والأحاديث والقصص والمحاضرات المفضلة", Icons.Rounded.Bookmark, MaterialTheme.colorScheme.secondary, LibraryDestination.Bookmarks)
    )
    val orderedAllCards = PageLayoutSerializer.applyStringOrder(
        items = rawCards,
        savedOrder = prefs.pageLayout.libraryOrder,
        keyOf = { it.key }
    )
    val visibleCards = if (isEditMode) orderedAllCards else orderedAllCards.filterNot {
        prefs.pageLayout.hiddenLibraryItems.contains(it.key)
    }
    val allKeys = orderedAllCards.map { it.key }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 700.dp) 2 else 1
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    ArtworkBanner(
                        drawableRes = R.drawable.img_library_banner,
                        contentDescription = "المكتبة الإسلامية",
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xE60B211A), Color(0x550B211A))
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "المكتبة الإسلامية الشاملة",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "الأذكار • الخطب والمحاضرات • القصص • الحديث • حصن المسلم",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF3D48B)
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "أقسام المكتبة (${visibleCards.size.toArabicDigits()})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    PageEditToggleButton(
                        isEditing = isEditMode,
                        onToggle = { isEditMode = !isEditMode },
                        tag = "library_edit_toggle"
                    )
                }
            }

            if (isEditMode) {
                item {
                    PageEditModeBanner(
                        pageTitleAr = "المكتبة",
                        onReset = {
                            onUpdatePageLayout { cfg ->
                                cfg.copy(
                                    libraryOrder = emptyList(),
                                    hiddenLibraryItems = emptySet(),
                                    customLabels = cfg.customLabels.filterKeys { !it.startsWith("lib:") }
                                )
                            }
                        },
                        onDone = { isEditMode = false }
                    )
                }
            }

            items(visibleCards.chunked(cols)) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        val isHidden = prefs.pageLayout.hiddenLibraryItems.contains(item.key)
                        val displayTitle = prefs.pageLayout.customLabels["lib:${item.key}"] ?: item.titleAr
                        val globalIdx = orderedAllCards.indexOfFirst { it.key == item.key }
                        Column(modifier = Modifier.weight(1f)) {
                            FocusAwareCard(
                                onClick = { onNavigate(item.dest) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isHidden) {
                                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = item.color.copy(alpha = 0.14f),
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(item.icon, contentDescription = null, tint = item.color, modifier = Modifier.size(24.dp))
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(displayTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            if (isHidden) "مخفي حالياً" else item.descAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (isEditMode) {
                                ReorderItemControlsRow(
                                    currentTitle = displayTitle,
                                    canMoveUp = globalIdx > 0,
                                    canMoveDown = globalIdx in 0 until orderedAllCards.lastIndex,
                                    isHidden = isHidden,
                                    onMoveUp = {
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(libraryOrder = PageLayoutSerializer.moveStringKey(allKeys, item.key, -1))
                                        }
                                    },
                                    onMoveDown = {
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(libraryOrder = PageLayoutSerializer.moveStringKey(allKeys, item.key, 1))
                                        }
                                    },
                                    onToggleHidden = {
                                        onUpdatePageLayout { cfg ->
                                            val next = if (isHidden) cfg.hiddenLibraryItems - item.key else cfg.hiddenLibraryItems + item.key
                                            cfg.copy(hiddenLibraryItems = next)
                                        }
                                    },
                                    onRename = { newName ->
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(customLabels = cfg.customLabels + ("lib:${item.key}" to newName))
                                        }
                                    }
                                )
                            }
                        }
                    }
                    repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}

@Composable
internal fun SubScreenTopBar(
    titleAr: String,
    subtitleAr: String? = null,
    onBack: () -> Unit,
    trailing: @Composable () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع")
        }
        Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
            Text(titleAr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (subtitleAr != null) {
                Text(subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing()
    }
}

@Composable
private fun AdhkarReaderScreen(
    initialTab: Int,
    prefs: UserPreferences,
    playerState: AudioPlayerState,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    onOpenSettings: () -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onSkipNextAudio: () -> Unit,
    onSkipPrevAudio: () -> Unit,
    onBack: () -> Unit
) {
    val defaultCategoryIdx = remember(initialTab, prefs.adhkarDisplayWhen) {
        if (initialTab == 0 && prefs.adhkarDisplayWhen == AdhkarDisplayWhen.AUTO_BY_TIME) {
            DhikrCategory.entries.indexOf(CustomAdhkarCatalog.suggestedCategoryForNow()).coerceAtLeast(0)
        } else {
            initialTab.coerceIn(0, DhikrCategory.entries.lastIndex)
        }
    }
    var selectedCategoryIdx by remember { mutableIntStateOf(defaultCategoryIdx) }
    var selectedSheikhId by remember { mutableStateOf(AdhkarRepository.sheikhs.first().id) }
    val selectedSheikh = remember(selectedSheikhId) { AdhkarRepository.sheikhById(selectedSheikhId) }
    val category = DhikrCategory.entries[selectedCategoryIdx]
    val entries = remember(category, prefs.dhikrConfigs, prefs.adhkarDisplayWhen) {
        val enabledList = CustomAdhkarCatalog.effectiveForCategory(
            category = category,
            configs = prefs.dhikrConfigs,
            onlyEnabled = true
        )
        if (prefs.adhkarDisplayWhen == AdhkarDisplayWhen.SCHEDULED_ONLY) {
            enabledList.sortedByDescending { it.scheduledHour != null }
        } else {
            enabledList
        }
    }
    val downloadedById = remember(downloadedAudio) {
        downloadedAudio.associateBy { it.trackId }
    }
    val baseTracks = remember(entries, selectedSheikhId) {
        entries.map { entry ->
            AdhkarRepository.resolveDhikrTrack(entry.item, selectedSheikhId, trackIdPrefix = "dhikr")
        }
    }
    val orderedTracks = remember(baseTracks, downloadedById) {
        baseTracks.map { base ->
            val local = downloadedById[base.id]
            if (local != null) base.copy(streamUrl = local.localFilePath) else base
        }
    }
    val activeDhikrIndex = remember(playerState.currentTrack?.id, entries) {
        val currentId = playerState.currentTrack?.id ?: return@remember -1
        entries.indexOfFirst { currentId == "dhikr_${it.item.id}" }
    }
    val isCategoryPlaying = activeDhikrIndex >= 0 && (playerState.isPlaying || playerState.isBuffering)

    val listState = rememberLazyListState()
    LaunchedEffect(activeDhikrIndex) {
        if (activeDhikrIndex in entries.indices) {
            listState.animateScrollToItem(activeDhikrIndex)
        }
    }

    val dueNowList = remember(prefs.dhikrConfigs) {
        CustomAdhkarCatalog.activeScheduledNow(prefs.dhikrConfigs)
    }
    val progressMap = remember { mutableStateMapOf<String, Int>() }
    val haptics = LocalHapticFeedback.current
    val fontSizeSp = prefs.readerFontSizeSp

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "أذكار الصباح والمساء",
            subtitleAr = "${selectedSheikh.nameAr} • قراءة واستماع متسلسل",
            onBack = onBack,
            trailing = {
                IconButton(
                    onClick = {
                        if (activeDhikrIndex >= 0) {
                            onToggleAudioPlayPause()
                        } else if (orderedTracks.isNotEmpty()) {
                            onPlayTrack(orderedTracks.first(), orderedTracks)
                        }
                    },
                    modifier = Modifier.testTag("adhkar_sequential_play_btn")
                ) {
                    Icon(
                        imageVector = if (isCategoryPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "تشغيل الأذكار بالترتيب صوت وقراءة",
                        tint = if (isCategoryPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "إعدادات وتعديل الأذكار")
                }
                IconButton(onClick = { entries.forEach { progressMap[it.item.id] = 0 } }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العداد")
                }
            }
        )

        // اختيار الشيخ لقراءة وتسجيلات الأذكار مع الصورة الشخصية
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdhkarRepository.sheikhs, key = { it.id }) { sheikh ->
                val isSelected = sheikh.id == selectedSheikhId
                Surface(
                    onClick = {
                        selectedSheikhId = sheikh.id
                        if (activeDhikrIndex >= 0) {
                            val updatedQueue = entries.map { e ->
                                AdhkarRepository.resolveDhikrTrack(e.item, sheikh.id, trackIdPrefix = "dhikr")
                            }
                            updatedQueue.getOrNull(activeDhikrIndex)?.let { t ->
                                onPlayTrack(t, updatedQueue)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.testTag("adhkar_sheikh_${sheikh.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AsyncImage(
                            model = sheikh.avatarDrawable,
                            contentDescription = sheikh.nameAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = sheikh.nameAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = sheikh.styleAr,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // شريط التشغيل والقراءة المتسلسلة على الشاشة
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (activeDhikrIndex >= 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
            else MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    AsyncImage(
                        model = selectedSheikh.avatarDrawable,
                        contentDescription = selectedSheikh.nameAr,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = if (activeDhikrIndex >= 0) {
                                "يُقرأ الآن (${(activeDhikrIndex + 1).toArabicDigits()} من ${entries.size.toArabicDigits()}) • ${selectedSheikh.nameAr}"
                            } else {
                                "تشغيل الأذكار بالترتيب صوتاً وقراءة"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (activeDhikrIndex >= 0) {
                                entries[activeDhikrIndex].item.textAr.take(46) + "..."
                            } else {
                                "ينتقل تلقائياً للذكر التالي مع التمرير على الشاشة"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (activeDhikrIndex >= 0) {
                        IconButton(onClick = onSkipPrevAudio) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "الذكر السابق")
                        }
                    }
                    Button(
                        onClick = {
                            if (activeDhikrIndex >= 0) {
                                onToggleAudioPlayPause()
                            } else if (orderedTracks.isNotEmpty()) {
                                onPlayTrack(orderedTracks.first(), orderedTracks)
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("adhkar_start_ordered_btn")
                    ) {
                        Icon(
                            imageVector = if (isCategoryPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (isCategoryPlaying) "إيقاف" else "تشغيل بالترتيب", fontSize = 11.sp)
                    }
                    if (activeDhikrIndex >= 0) {
                        IconButton(onClick = onSkipNextAudio) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "الذكر التالي")
                        }
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(DhikrCategory.entries.size) { i ->
                FilterChip(
                    selected = i == selectedCategoryIdx,
                    onClick = { selectedCategoryIdx = i },
                    label = { Text(DhikrCategory.entries[i].titleAr) }
                )
            }
        }
        if (dueNowList.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "أذكار حان توقيتها الآن: ${dueNowList.first().item.textAr.take(42)}...",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(entries, key = { _, entry -> entry.item.id }) { index, entry ->
                val dhikr = entry.item
                val count = progressMap[dhikr.id] ?: 0
                val done = count >= dhikr.targetCount
                val timeBadge = entry.formattedScheduleTimeAr()
                val isSeqPlaying = activeDhikrIndex == index
                FocusAwareCard(
                    onClick = {
                        if (!done) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            progressMap[dhikr.id] = count + 1
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            isSeqPlaying -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                            done -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        }
                    ),
                    defaultBorder = if (isSeqPlaying) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (isSeqPlaying || timeBadge != null || entry.isCustomAdded) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSeqPlaying) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                "يُقرأ الآن (${(index + 1).toArabicDigits()})",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                if (timeBadge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            "توقيت: $timeBadge",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                if (entry.isCustomAdded) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            "ذكر مضاف",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                        }
                        Text(
                            text = dhikr.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = fontSizeSp.coerceAtMost(26f).sp,
                            lineHeight = (fontSizeSp.coerceAtMost(26f) * 1.75f).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${dhikr.virtueAr} — (${dhikr.referenceAr})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Inline Audio Player & Offline Download Bar inside every written Dhikr
                        val dhikrBaseTrack = baseTracks.getOrNull(index)
                        val dhikrPlayableTrack = orderedTracks.getOrNull(index)
                        val isDhikrDownloaded = dhikrBaseTrack != null && downloadedById.containsKey(dhikrBaseTrack.id)
                        val dhikrDlPct = dhikrBaseTrack?.let { downloadProgress[it.id] }
                        val audioProgress = if (isSeqPlaying && playerState.durationMs > 0L) {
                            (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSeqPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = BorderStroke(
                                1.dp,
                                if (isSeqPlaying) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (isSeqPlaying) {
                                                onToggleAudioPlayPause()
                                            } else if (dhikrPlayableTrack != null) {
                                                val subQueue = orderedTracks.drop(index) + orderedTracks.take(index)
                                                onPlayTrack(dhikrPlayableTrack, subQueue)
                                            }
                                        },
                                        modifier = Modifier.testTag("play_dhikr_${dhikr.id}")
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (isSeqPlaying && isCategoryPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "تشغيل صوت الذكر",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dhikrBaseTrack?.reciterOrSourceAr ?: selectedSheikh.nameAr,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when {
                                                isDhikrDownloaded -> "محفوظ على الجهاز • يعمل بدون إنترنت"
                                                isSeqPlaying && playerState.durationMs > 0L -> "جاري التشغيل • مطابق للنص المكتوب"
                                                else -> "استمع أو نزّل الملف الصوتي للذكر"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDhikrDownloaded) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (dhikrDlPct != null) {
                                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(
                                                progress = { dhikrDlPct / 100f },
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.5.dp
                                            )
                                        }
                                    } else if (dhikrBaseTrack != null) {
                                        IconButton(
                                            onClick = {
                                                if (!isDhikrDownloaded) {
                                                    onDownloadTrack(dhikrBaseTrack)
                                                }
                                            },
                                            modifier = Modifier.testTag("download_dhikr_${dhikr.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (isDhikrDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                                contentDescription = "تنزيل صوت الذكر بدون إنترنت",
                                                tint = if (isDhikrDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                if (isSeqPlaying) {
                                    LinearProgressIndicator(
                                        progress = { audioProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (count.toFloat() / dhikr.targetCount).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (done) SuccessGreen else MaterialTheme.colorScheme.secondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${count.toArabicDigits()} / ${dhikr.targetCount.toArabicDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (done) SuccessGreen else MaterialTheme.colorScheme.primary
                            )
                            if (done) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("مكتمل", style = MaterialTheme.typography.labelMedium, color = SuccessGreen)
                                }
                            } else {
                                Text("اضغط على البطاقة للعد", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}

@Composable
private fun StoriesListAndReaderScreen(
    bookmarks: List<BookmarkEntity>,
    fontSizeSp: Float,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedStory by remember { mutableStateOf<ProphetStory?>(null) }

    if (selectedStory != null) {
        val story = selectedStory!!
        val isBookmarked = bookmarks.any { it.id == "story_${story.id}" }
        BackHandler { selectedStory = null }
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                titleAr = "قصة ${story.prophetNameAr}",
                subtitleAr = story.titleAr,
                onBack = { selectedStory = null },
                trailing = {
                    IconButton(onClick = {
                        onToggleBookmark("story_${story.id}", "story", "قصة ${story.prophetNameAr}", story.titleAr)
                    }) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "حفظ القصة",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            "${story.eraAr} • ${story.quranRefAr}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                item {
                    Text(
                        text = story.fullStoryAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = fontSizeSp.coerceAtMost(24f).sp,
                        lineHeight = (fontSizeSp.coerceAtMost(24f) * 1.8f).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("الدروس والعبر المستفادة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            story.lessonsAr.forEach { lesson ->
                                Text("• $lesson", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(92.dp)) }
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            SubScreenTopBar(
                titleAr = "قصص الأنبياء",
                subtitleAr = "١٤ قصة مباركة مع العبر والدروس",
                onBack = onBack
            )
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(StoriesRepository.stories, key = { it.id }) { story ->
                    FocusAwareCard(
                        onClick = { selectedStory = story },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(story.prophetNameAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(story.titleAr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(story.summaryAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(92.dp)) }
            }
        }
    }
}

@Composable
private fun NawawiScreen(
    bookmarks: List<BookmarkEntity>,
    fontSizeSp: Float,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var expandedId by remember { mutableStateOf<Int?>(null) }
    val filtered = remember(query) {
        if (query.isBlank()) NawawiRepository.hadiths
        else NawawiRepository.hadiths.filter {
            it.titleAr.contains(query.trim()) || it.textAr.contains(query.trim()) || it.number.toString() == query.trim()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "الأربعين النووية",
            subtitleAr = "٤٢ حديثاً جامعاً للإمام النووي مع الشرح",
            onBack = onBack
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("ابحث في الأحاديث...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.number }) { hadith ->
                val isBookmarked = bookmarks.any { it.id == "hadith_${hadith.number}" }
                val isExpanded = expandedId == hadith.number
                FocusAwareCard(
                    onClick = { expandedId = if (isExpanded) null else hadith.number },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    "الحديث ${hadith.number.toArabicDigits()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                hadith.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                onToggleBookmark("hadith_${hadith.number}", "hadith", "الحديث ${hadith.number}: ${hadith.titleAr}", hadith.sourceAr)
                            }) {
                                Icon(
                                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "حفظ الحديث",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = hadith.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = fontSizeSp.coerceAtMost(23f).sp,
                            lineHeight = (fontSizeSp.coerceAtMost(23f) * 1.75f).sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "الراوي: ${hadith.narratorAr} • ${hadith.sourceAr}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        AnimatedVisibility(visible = isExpanded) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Spacer(Modifier.height(8.dp))
                                Text("الشرح المختصر والفوائد:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(hadith.explanationAr, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}
