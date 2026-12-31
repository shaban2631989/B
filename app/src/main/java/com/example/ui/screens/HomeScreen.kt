package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioTrack
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.quran.QuranIndex
import com.example.data.weather.CityWeatherState
import com.example.ui.LibraryDestination
import com.example.ui.MainTab
import com.example.ui.components.ArtworkBanner
import com.example.ui.components.CompactPhoneClockWeatherBar
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.NestedIconFolder
import com.example.ui.components.NestedIconFolderCard
import com.example.ui.components.NestedIconFolderDialog
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.ReorderItemControlsRow
import com.example.ui.components.SectionHeader
import com.example.ui.components.SmartLauncherTvTabletPanel
import com.example.ui.components.buildHomeNestedIconFolders
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LiveRed

private data class QuickSection(
    val key: String,
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val tintColor: Color,
    val onClick: () -> Unit,
    val tag: String
)

@Composable
fun HomeScreen(
    schedule: DailyPrayerSchedule,
    weatherState: CityWeatherState,
    prefs: UserPreferences,
    downloadedCount: Int,
    onToggleNightMode: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenTab: (MainTab) -> Unit,
    onOpenMediaPlayer: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenQuranTv: () -> Unit,
    onOpenLibrary: (LibraryDestination) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {},
    onResetPageLayout: () -> Unit = {}
) {
    val lastSurah = QuranIndex.byNumber(prefs.lastReadSurah)
    var activeFolderDialog by remember { mutableStateOf<NestedIconFolder?>(null) }
    var isEditMode by remember { mutableStateOf(false) }
    val nestedFolders = buildHomeNestedIconFolders(
        totalTasbihCount = prefs.totalTasbihCount,
        downloadedCount = downloadedCount,
        onOpenTab = onOpenTab,
        onOpenMediaPlayer = onOpenMediaPlayer,
        onOpenSurah = onOpenSurah,
        onOpenQuranTv = onOpenQuranTv,
        lastReadSurah = lastSurah.number,
        onOpenLibrary = onOpenLibrary,
        onToggleNightMode = onToggleNightMode
    )
    val rawSections = listOf(
        QuickSection(
            "quran", "القرآن الكريم", "١١٤ سورة • قراءة واستماع",
            Icons.Rounded.MenuBook, MaterialTheme.colorScheme.primary,
            { onOpenTab(MainTab.QURAN) }, "home_quran_card"
        ),
        QuickSection(
            "quran_tv", "قرآن تي في", "تلاوة مرئية مجانية • ٣٠ جزءاً",
            Icons.Rounded.Tv, Color(0xFFD49B1A),
            onOpenQuranTv, "home_quran_tv_card"
        ),
        QuickSection(
            "media", "مشغل الفيديو و MP3", "قنوات البث وملفات الجهاز",
            Icons.Rounded.SmartDisplay, Color(0xFFB74B28),
            { onOpenTab(MainTab.MEDIA) }, "home_media_card"
        ),
        QuickSection(
            "muezzin", "المؤذن والمواقيت", "أوقات الصلاة والتنبيهات",
            Icons.Rounded.AccessTimeFilled, MaterialTheme.colorScheme.tertiary,
            { onOpenLibrary(LibraryDestination.PrayerTimes) }, "home_muezzin_card"
        ),
        QuickSection(
            "adhkar", "أذكار الصباح والمساء", "عداد تفاعلي مع التنبيه",
            Icons.Rounded.Flare, MaterialTheme.colorScheme.secondary,
            { onOpenLibrary(LibraryDestination.Adhkar(0)) }, "home_adhkar_card"
        ),
        QuickSection(
            "stories", "قصص الأنبياء", "١٤ قصة مع العبر",
            Icons.Rounded.AutoStories, Color(0xFF8B5E1A),
            { onOpenLibrary(LibraryDestination.Stories) }, "home_stories_card"
        ),
        QuickSection(
            "nawawi", "الأربعين النووية", "٤٢ حديثاً مع الشرح",
            Icons.Rounded.HistoryEdu, Color(0xFF285F6B),
            { onOpenLibrary(LibraryDestination.Nawawi) }, "home_nawawi_card"
        ),
        QuickSection(
            "hisn", "حصن المسلم", "أدعية اليوم والليلة",
            Icons.Rounded.Shield, Color(0xFF1E6A4E),
            { onOpenLibrary(LibraryDestination.Hisn) }, "home_hisn_card"
        ),
        QuickSection(
            "ruqyah", "الرقية الشرعية", "مكتوبة ومسموعة كاملة",
            Icons.Rounded.Spa, Color(0xFF5D4678),
            { onOpenLibrary(LibraryDestination.Ruqyah) }, "home_ruqyah_card"
        ),
        QuickSection(
            "lectures", "محاضرات وخطب المشايخ", "١٤ عالماً • خطب ودروس",
            Icons.Rounded.RecordVoiceOver, Color(0xFF0E6B5C),
            { onOpenLibrary(LibraryDestination.Lectures) }, "home_lectures_card"
        ),
        QuickSection(
            "tasbih", "المسبحة الإلكترونية", "إجمالي تسبيحك: ${prefs.totalTasbihCount}",
            Icons.Rounded.TouchApp, Color(0xFF8C5324),
            { onOpenLibrary(LibraryDestination.Tasbih) }, "home_tasbih_card"
        )
    )
    val orderedAllSections = PageLayoutSerializer.applyStringOrder(
        items = rawSections,
        savedOrder = prefs.pageLayout.homeSectionOrder,
        keyOf = { it.key }
    )
    val sections = if (isEditMode) orderedAllSections else orderedAllSections.filterNot {
        prefs.pageLayout.hiddenHomeSections.contains(it.key)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 600.dp
        val isLargeTv = maxWidth >= 900.dp
        val columns = when {
            maxWidth >= 960.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp,
                top = 12.dp, bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.Mosque,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "نور الإيمان",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "السلام عليكم • ${schedule.city.nameAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PageEditToggleButton(
                            isEditing = isEditMode,
                            onToggle = { isEditMode = !isEditMode },
                            tag = "home_edit_toggle"
                        )
                        IconButton(
                            onClick = { onOpenLibrary(LibraryDestination.Bookmarks) },
                            modifier = Modifier.testTag("home_bookmarks_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Bookmark,
                                contentDescription = "المحفوظات",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = onToggleNightMode,
                            modifier = Modifier.testTag("home_night_mode_toggle")
                        ) {
                            Icon(
                                imageVector = if (prefs.nightMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "تبديل وضع القراءة الليلية",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            if (isEditMode) {
                item {
                    PageEditModeBanner(
                        pageTitleAr = "الرئيسية",
                        onReset = {
                            onUpdatePageLayout { cfg ->
                                cfg.copy(
                                    homeSectionOrder = emptyList(),
                                    hiddenHomeSections = emptySet(),
                                    customLabels = cfg.customLabels.filterKeys { !it.startsWith("home:") }
                                )
                            }
                        },
                        onDone = { isEditMode = false }
                    )
                }
            }

            // Smart Launcher Dashboard (Clock + Live Weather + Next Prayer) on TV & Tablet,
            // or sleek compact Clock + Temperature pill on Phones
            item {
                if (isWide) {
                    SmartLauncherTvTabletPanel(
                        schedule = schedule,
                        weather = weatherState,
                        isLargeTv = isLargeTv,
                        onRefreshWeather = onRefreshWeather,
                        onOpenTab = onOpenTab,
                        onOpenVideoPlayer = { onOpenMediaPlayer(0) },
                        onOpenMp3Player = { onOpenMediaPlayer(1) }
                    )
                } else {
                    CompactPhoneClockWeatherBar(
                        weather = weatherState,
                        onRefreshWeather = onRefreshWeather
                    )
                }
            }

            // Hero Mosque Prayer Banner
            item {
                FocusAwareCard(
                    onClick = { onOpenLibrary(LibraryDestination.PrayerTimes) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isWide) 210.dp else 196.dp)
                        .testTag("hero_prayer_card"),
                    defaultBorder = null
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ArtworkBanner(
                            drawableRes = R.drawable.img_hero_mosque,
                            contentDescription = "بانر مواقيت الصلاة والمسجد",
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xD907241B),
                                            Color(0x990A2E23),
                                            Color(0x3307241B)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x33FFFFFF),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = "الصلاة القادمة • ${schedule.city.nameAr}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFF4D6),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }
                                if (downloadedCount > 0) {
                                    Surface(
                                        color = Color(0xCC0D5C46),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(
                                            text = "$downloadedCount سورة بدون إنترنت",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Column {
                                Text(
                                    text = "${schedule.nextPrayer.type.nameAr} — ${schedule.nextPrayer.formattedArabic()}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "متبقي ${PrayerTimeCalculator.formatCountdown(schedule.remainingMillis)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFF3D48B),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Prayer Times Strip
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(schedule.entries) { entry ->
                        val isNext = entry.type == schedule.nextPrayer.type
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isNext) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainer,
                            tonalElevation = if (isNext) 4.dp else 0.dp,
                            modifier = Modifier.width(88.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = entry.type.nameAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isNext) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = entry.formattedArabic(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isNext) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Continue Reading & Live Radio Row (stacked on compact, side-by-side on wide/TV)
            item {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        ContinueReadingCard(
                            surahName = lastSurah.nameAr,
                            details = "${lastSurah.revelationTypeAr} • ${lastSurah.ayahCount} آية • جزء ${lastSurah.juz}",
                            onClick = { onOpenSurah(lastSurah.number) },
                            modifier = Modifier.weight(1f)
                        )
                        LiveRadioQuickCard(
                            onPlay = {
                                onPlayTrack(AudioCatalog.radioStations.first(), AudioCatalog.radioStations)
                            },
                            onMore = { onOpenTab(MainTab.AUDIO) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ContinueReadingCard(
                            surahName = lastSurah.nameAr,
                            details = "${lastSurah.revelationTypeAr} • ${lastSurah.ayahCount} آية • جزء ${lastSurah.juz}",
                            onClick = { onOpenSurah(lastSurah.number) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        LiveRadioQuickCard(
                            onPlay = {
                                onPlayTrack(AudioCatalog.radioStations.first(), AudioCatalog.radioStations)
                            },
                            onMore = { onOpenTab(MainTab.AUDIO) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Icon-Inside-Icon Nested Launcher Hub
            item {
                SectionHeader(
                    titleAr = "أيقونات ذكية متداخلة (أيقونة داخل أيقونة)",
                    subtitleAr = "اضغط على أي مجلد لفتح خدماته أو اختر الأيقونة الفرعية مباشرة"
                )
            }

            val folderCols = if (isWide) 3 else 2
            val folderRows = nestedFolders.chunked(folderCols)
            items(folderRows) { rowFolders ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowFolders.forEach { folder ->
                        NestedIconFolderCard(
                            folder = folder,
                            onOpenFolderDialog = { activeFolderDialog = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(folderCols - rowFolders.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Section Title
            item {
                SectionHeader(
                    titleAr = "جميع الأقسام السريعة",
                    subtitleAr = "يعمل بكفاءة على الهاتف والتابلت وشاشات Android TV"
                )
            }

            // Responsive Adaptive Grid
            val currentKeys = orderedAllSections.map { it.key }
            val rows = sections.chunked(columns)
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { sec ->
                        val isHidden = prefs.pageLayout.hiddenHomeSections.contains(sec.key)
                        val displayTitle = prefs.pageLayout.customLabels["home:${sec.key}"] ?: sec.titleAr
                        val globalIndex = orderedAllSections.indexOfFirst { it.key == sec.key }
                        Column(modifier = Modifier.weight(1f)) {
                            FocusAwareCard(
                                onClick = sec.onClick,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(126.dp)
                                    .testTag(sec.tag),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isHidden) {
                                        MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = sec.tintColor.copy(alpha = 0.14f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                sec.icon,
                                                contentDescription = displayTitle,
                                                tint = sec.tintColor,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = displayTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isHidden) "مخفي حالياً" else sec.subtitleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (isEditMode) {
                                ReorderItemControlsRow(
                                    currentTitle = displayTitle,
                                    canMoveUp = globalIndex > 0,
                                    canMoveDown = globalIndex in 0 until orderedAllSections.lastIndex,
                                    isHidden = isHidden,
                                    onMoveUp = {
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(
                                                homeSectionOrder = PageLayoutSerializer.moveStringKey(currentKeys, sec.key, -1)
                                            )
                                        }
                                    },
                                    onMoveDown = {
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(
                                                homeSectionOrder = PageLayoutSerializer.moveStringKey(currentKeys, sec.key, 1)
                                            )
                                        }
                                    },
                                    onToggleHidden = {
                                        onUpdatePageLayout { cfg ->
                                            val updated = if (isHidden) {
                                                cfg.hiddenHomeSections - sec.key
                                            } else {
                                                cfg.hiddenHomeSections + sec.key
                                            }
                                            cfg.copy(hiddenHomeSections = updated)
                                        }
                                    },
                                    onRename = { newName ->
                                        onUpdatePageLayout { cfg ->
                                            cfg.copy(customLabels = cfg.customLabels + ("home:${sec.key}" to newName))
                                        }
                                    }
                                )
                            }
                        }
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            // Daily Verse Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "آية اليوم",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "﴿ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾",
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            lineHeight = 40.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "سورة الرعد • آية ٢٨",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    activeFolderDialog?.let { folder ->
        NestedIconFolderDialog(
            folder = folder,
            onDismiss = { activeFolderDialog = null }
        )
    }
}

@Composable
private fun ContinueReadingCard(
    surahName: String,
    details: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FocusAwareCard(
        onClick = onClick,
        modifier = modifier.testTag("continue_reading_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "متابعة قراءة القرآن",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "سورة $surahName",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmiriFontFamily,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.MenuBook,
                        contentDescription = "فتح السورة",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveRadioQuickCard(
    onPlay: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    FocusAwareCard(
        onClick = onPlay,
        modifier = modifier.testTag("live_radio_quick_card"),
        defaultBorder = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
        ) {
            ArtworkBanner(
                drawableRes = R.drawable.img_radio_banner,
                contentDescription = "إذاعة القرآن الكريم المباشرة",
                modifier = Modifier.matchParentSize()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xE60B1E19), Color(0x880B1E19))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LiveRed)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "بث مباشر ٢٤ ساعة",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFD98A)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "إذاعة القرآن الكريم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "اضغط للاستماع الفوري",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onMore) {
                        Icon(
                            Icons.Rounded.Radio,
                            contentDescription = "كل الإذاعات",
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFD9B056),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "تشغيل الإذاعة",
                                tint = Color(0xFF0A261D)
                            )
                        }
                    }
                }
            }
        }
    }
}
