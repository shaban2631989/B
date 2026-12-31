package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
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
    onNavigate: (LibraryDestination) -> Unit,
    onBack: () -> Unit,
    onOpenSurah: (Int) -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onIncrementTasbih: () -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onSaveOfflineLectureAudio: (String, String, String, String, String, (String) -> Unit) -> Unit,
    onExportToPhone: (DownloadedAudioEntity, (String) -> Unit) -> Unit,
    onDeleteDownloaded: (DownloadedAudioEntity) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectMethod: (String) -> Unit,
    onSetSinglePrayerNotify: (String, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String) -> Unit,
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
            onOpenSettings = onOpenSettingsTab,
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
            onSelectMethod = onSelectMethod,
            onSetSinglePrayerNotify = onSetSinglePrayerNotify,
            onSelectMuezzin = onSelectMuezzin,
            onPreviewMuezzin = onPreviewMuezzin,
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
        LibraryItemCard("adhkar", "أذكار الصباح والمساء", "تعديل الأذكار، أذكار مضافة، وتوقيت خاص لكل ذكر", Icons.Rounded.Flare, MaterialTheme.colorScheme.secondary, LibraryDestination.Adhkar(0)),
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
    onOpenSettings: () -> Unit,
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
    val dueNowList = remember(prefs.dhikrConfigs) {
        CustomAdhkarCatalog.activeScheduledNow(prefs.dhikrConfigs)
    }
    val progressMap = remember { mutableStateMapOf<String, Int>() }
    val haptics = LocalHapticFeedback.current
    val fontSizeSp = prefs.readerFontSizeSp

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "أذكار الصباح والمساء",
            subtitleAr = "${prefs.adhkarDisplayWhen.titleAr} • اضغط للعد",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Rounded.Tune, contentDescription = "إعدادات وتعديل الأذكار")
                }
                IconButton(onClick = { entries.forEach { progressMap[it.item.id] = 0 } }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة العداد")
                }
            }
        )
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
            Spacer(Modifier.height(8.dp))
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
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(entries, key = { it.item.id }) { entry ->
                val dhikr = entry.item
                val count = progressMap[dhikr.id] ?: 0
                val done = count >= dhikr.targetCount
                val timeBadge = entry.formattedScheduleTimeAr()
                FocusAwareCard(
                    onClick = {
                        if (!done) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            progressMap[dhikr.id] = count + 1
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (timeBadge != null || entry.isCustomAdded) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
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
                                Text("اضغط للذكر", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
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
