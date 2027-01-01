package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.audio.AudioCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.quran.Ayah
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.MushafTafsirCatalog
import com.example.data.quran.QuranIndex
import com.example.data.quran.QuranWordMeaningsCatalog
import com.example.data.quran.SurahMeta
import com.example.data.quran.toArabicDigits
import com.example.ui.QuranReaderState
import com.example.ui.components.AyahStudyBottomSheet
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.PdfMushafViewer
import com.example.ui.components.ReorderItemControlsRow
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.NightBackground
import com.example.ui.theme.NightInkPrimary
import com.example.ui.theme.ParchmentBackground
import com.example.ui.theme.ParchmentOutline
import com.example.ui.theme.ReadingTheme
import com.example.ui.theme.SepiaAccent
import com.example.ui.theme.SepiaBackground
import com.example.ui.theme.SepiaBorder
import com.example.ui.theme.SepiaInk
import com.example.ui.theme.SuccessGreen

@Composable
fun QuranScreen(
    quranState: QuranReaderState,
    prefs: UserPreferences,
    bookmarks: List<BookmarkEntity>,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    onOpenSurah: (Int) -> Unit,
    onCloseSurah: () -> Unit,
    onPlaySurahAudio: (Int) -> Unit,
    onDownloadSurahAudio: (Int) -> Unit,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onAdjustFontSize: (Float) -> Unit,
    onSelectReadingTheme: (ReadingTheme) -> Unit,
    onSelectAyahForStudy: (Ayah?) -> Unit,
    onSelectTafsirEdition: (String) -> Unit,
    onToggleInlineTafsir: (Boolean) -> Unit,
    onToggleWordMeanings: (Boolean) -> Unit,
    onSetMushafLayoutStyle: (MushafLayoutStyle) -> Unit,
    onAddPdfUri: (Uri, (String) -> Unit) -> Unit,
    onOpenPdfMushaf: (String) -> Unit,
    onClosePdfMushaf: () -> Unit,
    onUpdatePdfPage: (String, Int) -> Unit,
    onOpenSettingsTab: () -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {},
    onResetPageLayout: () -> Unit = {}
) {
    // Active PDF Mushaf Viewer takes precedence when opened
    val openPdfEdition = remember(quranState.viewingPdfMushafId, prefs.pdfMushafEditions) {
        prefs.pdfMushafEditions.firstOrNull { it.id == quranState.viewingPdfMushafId }
    }
    if (openPdfEdition != null) {
        PdfMushafViewer(
            edition = openPdfEdition,
            nightMode = prefs.nightMode || prefs.readingTheme == ReadingTheme.NIGHT,
            onPageChanged = { page -> onUpdatePdfPage(openPdfEdition.id, page) },
            onClose = onClosePdfMushaf
        )
        return
    }

    var searchQuery by remember { mutableStateOf("") }
    var isEditMode by remember { mutableStateOf(false) }
    val sortedSurahs = remember(prefs.pageLayout.quranSortMode, prefs.pageLayout.quranSurahOrder) {
        when (prefs.pageLayout.quranSortMode) {
            "ayahs_desc" -> QuranIndex.surahs.sortedByDescending { it.ayahCount }
            "ayahs_asc" -> QuranIndex.surahs.sortedBy { it.ayahCount }
            "revelation" -> QuranIndex.surahs.sortedWith(compareBy<SurahMeta> { it.revelationTypeAr }.thenBy { it.number })
            "custom" -> {
                val order = prefs.pageLayout.quranSurahOrder
                if (order.isEmpty()) QuranIndex.surahs
                else {
                    val rank = order.withIndex().associate { it.value to it.index }
                    QuranIndex.surahs.sortedBy { rank[it.number] ?: (1000 + it.number) }
                }
            }
            else -> QuranIndex.surahs
        }
    }
    val filteredSurahs = remember(searchQuery, sortedSurahs, isEditMode, prefs.pageLayout.hiddenSurahs, prefs.pageLayout.customLabels) {
        val visibleList = if (isEditMode) sortedSurahs else sortedSurahs.filterNot {
            prefs.pageLayout.hiddenSurahs.contains(it.number)
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) visibleList
        else visibleList.filter {
            val customName = prefs.pageLayout.customLabels["surah:${it.number}"]
            it.nameAr.contains(q, ignoreCase = true) ||
                (customName?.contains(q, ignoreCase = true) == true) ||
                it.transliteration.contains(q, ignoreCase = true) ||
                it.number.toString() == q
        }
    }
    val reciter = remember(prefs.selectedReciterId) {
        AudioCatalog.reciterById(prefs.selectedReciterId)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isDualPane = maxWidth >= 840.dp

        if (isDualPane) {
            Row(modifier = Modifier.fillMaxSize()) {
                SurahListPane(
                    surahs = filteredSurahs,
                    allSortedSurahNumbers = sortedSurahs.map { it.number },
                    selectedNumber = quranState.selectedSurahNumber,
                    prefs = prefs,
                    isEditMode = isEditMode,
                    onToggleEditMode = { isEditMode = !isEditMode },
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    downloadedIds = downloadedAudio.map { it.trackId }.toSet(),
                    reciterId = reciter.id,
                    onOpenSurah = onOpenSurah,
                    onPlaySurah = onPlaySurahAudio,
                    onAddPdfUri = onAddPdfUri,
                    onOpenPdfMushaf = onOpenPdfMushaf,
                    onOpenSettingsTab = onOpenSettingsTab,
                    onUpdatePageLayout = onUpdatePageLayout,
                    modifier = Modifier
                        .width(340.dp)
                        .fillMaxHeight()
                )
                HorizontalDivider(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                val selected = quranState.selectedSurahNumber
                if (selected != null) {
                    SurahReaderPane(
                        surah = QuranIndex.byNumber(selected),
                        state = quranState,
                        prefs = prefs,
                        isBookmarked = bookmarks.any { it.id == "surah_$selected" },
                        isDownloaded = downloadedAudio.any { it.trackId == "quran_${reciter.id}_$selected" },
                        downloadPct = downloadProgress["quran_${reciter.id}_$selected"],
                        showBackButton = false,
                        onBack = onCloseSurah,
                        onPlayAudio = { onPlaySurahAudio(selected) },
                        onDownloadAudio = { onDownloadSurahAudio(selected) },
                        onToggleBookmark = {
                            val meta = QuranIndex.byNumber(selected)
                            onToggleBookmark("surah_$selected", "quran", "سورة ${meta.nameAr}", "${meta.ayahCount} آية • ${meta.revelationTypeAr}")
                        },
                        onAdjustFontSize = onAdjustFontSize,
                        onSelectReadingTheme = onSelectReadingTheme,
                        onSelectAyahForStudy = onSelectAyahForStudy,
                        onToggleInlineTafsir = onToggleInlineTafsir,
                        onToggleWordMeanings = onToggleWordMeanings,
                        onSetMushafLayoutStyle = onSetMushafLayoutStyle,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "اختر سورة من القائمة للبدء في القراءة",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            val selected = quranState.selectedSurahNumber
            if (selected != null) {
                BackHandler { onCloseSurah() }
                SurahReaderPane(
                    surah = QuranIndex.byNumber(selected),
                    state = quranState,
                    prefs = prefs,
                    isBookmarked = bookmarks.any { it.id == "surah_$selected" },
                    isDownloaded = downloadedAudio.any { it.trackId == "quran_${reciter.id}_$selected" },
                    downloadPct = downloadProgress["quran_${reciter.id}_$selected"],
                    showBackButton = true,
                    onBack = onCloseSurah,
                    onPlayAudio = { onPlaySurahAudio(selected) },
                    onDownloadAudio = { onDownloadSurahAudio(selected) },
                    onToggleBookmark = {
                        val meta = QuranIndex.byNumber(selected)
                        onToggleBookmark("surah_$selected", "quran", "سورة ${meta.nameAr}", "${meta.ayahCount} آية • ${meta.revelationTypeAr}")
                    },
                    onAdjustFontSize = onAdjustFontSize,
                    onSelectReadingTheme = onSelectReadingTheme,
                    onSelectAyahForStudy = onSelectAyahForStudy,
                    onToggleInlineTafsir = onToggleInlineTafsir,
                    onToggleWordMeanings = onToggleWordMeanings,
                    onSetMushafLayoutStyle = onSetMushafLayoutStyle,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                SurahListPane(
                    surahs = filteredSurahs,
                    allSortedSurahNumbers = sortedSurahs.map { it.number },
                    selectedNumber = null,
                    prefs = prefs,
                    isEditMode = isEditMode,
                    onToggleEditMode = { isEditMode = !isEditMode },
                    searchQuery = searchQuery,
                    onSearchChange = { searchQuery = it },
                    downloadedIds = downloadedAudio.map { it.trackId }.toSet(),
                    reciterId = reciter.id,
                    onOpenSurah = onOpenSurah,
                    onPlaySurah = onPlaySurahAudio,
                    onAddPdfUri = onAddPdfUri,
                    onOpenPdfMushaf = onOpenPdfMushaf,
                    onOpenSettingsTab = onOpenSettingsTab,
                    onUpdatePageLayout = onUpdatePageLayout,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Ayah Tafsir & Word Meanings Bottom Sheet
    val studyAyah = quranState.selectedAyahForStudy
    val selectedSurahNum = quranState.selectedSurahNumber
    if (studyAyah != null && selectedSurahNum != null) {
        AyahStudyBottomSheet(
            surah = QuranIndex.byNumber(selectedSurahNum),
            ayah = studyAyah,
            tafsirText = quranState.tafsirByAyah[studyAyah.numberInSurah],
            selectedTafsirId = prefs.selectedTafsirId,
            wordMeaningsStyle = prefs.wordMeaningsStyle,
            onSelectTafsirEdition = onSelectTafsirEdition,
            onDismiss = { onSelectAyahForStudy(null) }
        )
    }
}

@Composable
private fun SurahListPane(
    surahs: List<SurahMeta>,
    allSortedSurahNumbers: List<Int>,
    selectedNumber: Int?,
    prefs: UserPreferences,
    isEditMode: Boolean,
    onToggleEditMode: () -> Unit,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    downloadedIds: Set<String>,
    reciterId: String,
    onOpenSurah: (Int) -> Unit,
    onPlaySurah: (Int) -> Unit,
    onAddPdfUri: (Uri, (String) -> Unit) -> Unit,
    onOpenPdfMushaf: (String) -> Unit,
    onOpenSettingsTab: () -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    var pdfMessage by remember { mutableStateOf<String?>(null) }
    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAddPdfUri(uri) { msg -> pdfMessage = msg }
        }
    }
    val activeMushaf = remember(prefs.selectedMushafId) { MushafTafsirCatalog.mushafById(prefs.selectedMushafId) }
    val activeTafsir = remember(prefs.selectedTafsirId) { MushafTafsirCatalog.tafsirById(prefs.selectedTafsirId) }

    Column(modifier = modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "القرآن الكريم",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "${activeMushaf.nameAr} • ${activeTafsir.nameAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            PageEditToggleButton(
                isEditing = isEditMode,
                onToggle = onToggleEditMode,
                tag = "quran_edit_toggle"
            )
            IconButton(onClick = onOpenSettingsTab) {
                Icon(
                    Icons.Rounded.Settings,
                    contentDescription = "إعدادات المصحف والتفسير",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (isEditMode) {
            Spacer(Modifier.height(8.dp))
            PageEditModeBanner(
                pageTitleAr = "فهرس السور",
                onReset = {
                    onUpdatePageLayout { cfg ->
                        cfg.copy(
                            quranSortMode = "mushaf",
                            quranSurahOrder = emptyList(),
                            hiddenSurahs = emptySet(),
                            customLabels = cfg.customLabels.filterKeys { !it.startsWith("surah:") }
                        )
                    }
                },
                onDone = onToggleEditMode
            )
        }

        Spacer(Modifier.height(8.dp))

        // Sort Modes Row
        val sortOptions = listOf(
            "mushaf" to "ترتيب المصحف",
            "ayahs_desc" to "الأطول",
            "ayahs_asc" to "الأقصر",
            "revelation" to "النزول",
            "custom" to "مخصص"
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sortOptions) { (mode, label) ->
                FilterChip(
                    selected = prefs.pageLayout.quranSortMode == mode,
                    onClick = {
                        onUpdatePageLayout { cfg -> cfg.copy(quranSortMode = mode) }
                    },
                    label = { Text(label) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        // Quick PDF Mushaf Editions Bar
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                AssistChip(
                    onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                    leadingIcon = {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    label = { Text("إضافة مصحف PDF") },
                    modifier = Modifier.testTag("quran_add_pdf_chip")
                )
            }
            items(prefs.pdfMushafEditions, key = { it.id }) { pdf ->
                FilterChip(
                    selected = pdf.id == prefs.activePdfMushafId,
                    onClick = { onOpenPdfMushaf(pdf.id) },
                    leadingIcon = {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    label = { Text("PDF: ${pdf.titleAr}") }
                )
            }
        }

        pdfMessage?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("ابحث باسم السورة أو رقمها...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("quran_search_field")
        )
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            items(surahs, key = { it.number }) { surah ->
                val isSelected = selectedNumber == surah.number
                val hasBundledText = QuranIndex.bundledVerses.containsKey(surah.number)
                val hasOfflineAudio = downloadedIds.contains("quran_${reciterId}_${surah.number}")
                val isHidden = prefs.pageLayout.hiddenSurahs.contains(surah.number)
                val displayName = prefs.pageLayout.customLabels["surah:${surah.number}"] ?: "سورة ${surah.nameAr}"
                val orderKeys = allSortedSurahNumbers.map { it.toString() }
                val idxInOrder = allSortedSurahNumbers.indexOf(surah.number)

                Column(modifier = Modifier.fillMaxWidth()) {
                    FocusAwareCard(
                        onClick = { onOpenSurah(surah.number) },
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = when {
                                isHidden -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceContainer
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("surah_item_${surah.number}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = surah.number.toArabicDigits(),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (hasOfflineAudio || hasBundledText) {
                                        Icon(
                                            Icons.Rounded.OfflinePin,
                                            contentDescription = "متاح بدون إنترنت",
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isHidden) "مخفية حالياً" else "${surah.revelationTypeAr} • ${surah.ayahCount} آية • جزء ${surah.juz}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onPlaySurah(surah.number) }) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "تشغيل سورة ${surah.nameAr}",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    if (isEditMode) {
                        ReorderItemControlsRow(
                            currentTitle = displayName,
                            canMoveUp = idxInOrder > 0,
                            canMoveDown = idxInOrder in 0 until allSortedSurahNumbers.lastIndex,
                            isHidden = isHidden,
                            onMoveUp = {
                                val moved = PageLayoutSerializer.moveStringKey(orderKeys, surah.number.toString(), -1)
                                    .mapNotNull { it.toIntOrNull() }
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(quranSortMode = "custom", quranSurahOrder = moved)
                                }
                            },
                            onMoveDown = {
                                val moved = PageLayoutSerializer.moveStringKey(orderKeys, surah.number.toString(), 1)
                                    .mapNotNull { it.toIntOrNull() }
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(quranSortMode = "custom", quranSurahOrder = moved)
                                }
                            },
                            onToggleHidden = {
                                onUpdatePageLayout { cfg ->
                                    val next = if (isHidden) cfg.hiddenSurahs - surah.number else cfg.hiddenSurahs + surah.number
                                    cfg.copy(hiddenSurahs = next)
                                }
                            },
                            onRename = { newName ->
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(customLabels = cfg.customLabels + ("surah:${surah.number}" to newName))
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SurahReaderPane(
    surah: SurahMeta,
    state: QuranReaderState,
    prefs: UserPreferences,
    isBookmarked: Boolean,
    isDownloaded: Boolean,
    downloadPct: Int?,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onPlayAudio: () -> Unit,
    onDownloadAudio: () -> Unit,
    onToggleBookmark: () -> Unit,
    onAdjustFontSize: (Float) -> Unit,
    onSelectReadingTheme: (ReadingTheme) -> Unit,
    onSelectAyahForStudy: (Ayah?) -> Unit,
    onToggleInlineTafsir: (Boolean) -> Unit,
    onToggleWordMeanings: (Boolean) -> Unit,
    onSetMushafLayoutStyle: (MushafLayoutStyle) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when (prefs.readingTheme) {
        ReadingTheme.LIGHT -> ParchmentBackground
        ReadingTheme.SEPIA -> SepiaBackground
        ReadingTheme.NIGHT -> NightBackground
    }
    val inkColor = when (prefs.readingTheme) {
        ReadingTheme.LIGHT -> MaterialTheme.colorScheme.onBackground
        ReadingTheme.SEPIA -> SepiaInk
        ReadingTheme.NIGHT -> NightInkPrimary
    }
    val accentColor = when (prefs.readingTheme) {
        ReadingTheme.SEPIA -> SepiaAccent
        else -> MaterialTheme.colorScheme.primary
    }
    val borderColor = when (prefs.readingTheme) {
        ReadingTheme.SEPIA -> SepiaBorder
        else -> ParchmentOutline.copy(alpha = 0.45f)
    }

    val activeMushaf = remember(prefs.selectedMushafId) { MushafTafsirCatalog.mushafById(prefs.selectedMushafId) }
    val activeTafsir = remember(prefs.selectedTafsirId) { MushafTafsirCatalog.tafsirById(prefs.selectedTafsirId) }
    val activeReciter = remember(prefs.selectedReciterId) { AudioCatalog.reciterById(prefs.selectedReciterId) }

    Column(modifier = modifier.background(bgColor)) {
        // Reader Top Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quran_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "العودة لقائمة السور",
                        tint = inkColor
                    )
                }
            }
            AsyncImage(
                model = activeReciter.avatarDrawable,
                contentDescription = activeReciter.nameAr,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
            )
            Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                Text(
                    text = "سورة ${surah.nameAr}",
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = AmiriFontFamily,
                    color = inkColor
                )
                Text(
                    text = "${activeReciter.nameAr} • ${activeMushaf.nameAr}" +
                        if (state.isOfflineCached) " • محفوظة" else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = inkColor.copy(alpha = 0.72f)
                )
            }
            IconButton(onClick = onPlayAudio, modifier = Modifier.testTag("quran_play_btn")) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "استماع للسورة", tint = accentColor)
            }
            if (downloadPct != null) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { downloadPct / 100f },
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = accentColor
                    )
                }
            } else {
                IconButton(onClick = onDownloadAudio, modifier = Modifier.testTag("quran_download_btn")) {
                    Icon(
                        imageVector = if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                        contentDescription = if (isDownloaded) "محمّلة للاستماع بدون إنترنت" else "تحميل بدون إنترنت",
                        tint = if (isDownloaded) SuccessGreen else accentColor
                    )
                }
            }
            IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("quran_bookmark_btn")) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = "إضافة للمحفوظات",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        // Reading Theme & Font Size Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ReadingTheme.entries.forEach { theme ->
                    val selected = prefs.readingTheme == theme
                    Surface(
                        onClick = { onSelectReadingTheme(theme) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accentColor else borderColor.copy(alpha = 0.35f)
                    ) {
                        Text(
                            theme.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else inkColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAdjustFontSize(-2f) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = inkColor)
                }
                Text(
                    "${prefs.readerFontSizeSp.toInt()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = inkColor
                )
                IconButton(onClick = { onAdjustFontSize(2f) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = inkColor)
                }
            }
        }

        // Quick Tafsir / Word Meanings / Mushaf Layout Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = prefs.showInlineTafsir,
                    onClick = { onToggleInlineTafsir(!prefs.showInlineTafsir) },
                    leadingIcon = { Icon(Icons.Rounded.AutoStories, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("التفسير المدمج") }
                )
            }
            item {
                FilterChip(
                    selected = prefs.showWordMeanings,
                    onClick = { onToggleWordMeanings(!prefs.showWordMeanings) },
                    label = { Text("معاني الكلمات") }
                )
            }
            item {
                val isContinuous = prefs.mushafLayoutStyle == MushafLayoutStyle.CONTINUOUS_PAGE
                FilterChip(
                    selected = isContinuous,
                    onClick = {
                        onSetMushafLayoutStyle(
                            if (isContinuous) MushafLayoutStyle.AYAH_BY_AYAH else MushafLayoutStyle.CONTINUOUS_PAGE
                        )
                    },
                    label = { Text(if (isContinuous) "وضع الصفحة المتصلة" else "وضع آية بآية") }
                )
            }
        }

        HorizontalDivider(color = borderColor)

        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = accentColor)
                        Spacer(Modifier.height(10.dp))
                        Text("جارٍ تحميل آيات السورة والتفسير...", color = inkColor)
                    }
                }
            }
            state.errorAr != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = state.errorAr,
                            style = MaterialTheme.typography.bodyLarge,
                            color = inkColor,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Surface(
                            onClick = { onBack() },
                            shape = RoundedCornerShape(16.dp),
                            color = accentColor
                        ) {
                            Text(
                                "العودة لقائمة السور",
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            text = "اضغط على أي آية لعرض التفسير (${activeTafsir.nameAr}) ومعاني الكلمات",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (surah.number != 1 && surah.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                fontFamily = AmiriFontFamily,
                                fontSize = (prefs.readerFontSizeSp + 2f).sp,
                                color = accentColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            )
                        }
                    }

                    if (prefs.mushafLayoutStyle == MushafLayoutStyle.CONTINUOUS_PAGE) {
                        item {
                            val combined = remember(state.verses) {
                                state.verses.joinToString("  ") { ayah ->
                                    "${ayah.textAr} ﴿${ayah.numberInSurah.toArabicDigits()}﴾"
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = bgColor,
                                border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = combined,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = prefs.readerFontSizeSp.sp,
                                    lineHeight = (prefs.readerFontSizeSp * prefs.mushafLineHeightMultiplier).sp,
                                    color = inkColor,
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }

                        // Quick Ayah Chips to open Tafsir & Word Meanings even in continuous page mode
                        item {
                            Text(
                                "اختر رقم الآية للتفسير ومعاني الكلمات:",
                                style = MaterialTheme.typography.labelMedium,
                                color = inkColor.copy(alpha = 0.78f)
                            )
                            Spacer(Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(state.verses, key = { it.numberInSurah }) { ayah ->
                                    Surface(
                                        onClick = { onSelectAyahForStudy(ayah) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = accentColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            "آية ${ayah.numberInSurah.toArabicDigits()}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accentColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        items(state.verses, key = { it.numberInSurah }) { ayah ->
                            val ayahTafsir = state.tafsirByAyah[ayah.numberInSurah]
                            val wordMeanings = remember(ayah.textAr, prefs.wordMeaningsStyle, prefs.showWordMeanings) {
                                if (prefs.showWordMeanings) {
                                    QuranWordMeaningsCatalog.extractMeaningsForAyah(ayah.textAr, prefs.wordMeaningsStyle)
                                } else emptyList()
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectAyahForStudy(ayah) }
                                    .padding(vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${ayah.textAr}  ﴿${ayah.numberInSurah.toArabicDigits()}﴾",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = prefs.readerFontSizeSp.sp,
                                    lineHeight = (prefs.readerFontSizeSp * prefs.mushafLineHeightMultiplier).sp,
                                    color = inkColor,
                                    textAlign = TextAlign.Justify,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (prefs.showWordMeanings && wordMeanings.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        wordMeanings.forEach { entry ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = accentColor.copy(alpha = 0.12f)
                                            ) {
                                                Text(
                                                    "${entry.wordAr}: ${entry.meaningAr}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = inkColor.copy(alpha = 0.88f),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (prefs.showInlineTafsir && !ayahTafsir.isNullOrBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = borderColor.copy(alpha = 0.25f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${activeTafsir.nameAr}: $ayahTafsir",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = inkColor.copy(alpha = 0.85f),
                                            lineHeight = 20.sp,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }

                                HorizontalDivider(color = borderColor.copy(alpha = 0.45f))
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(90.dp))
                    }
                }
            }
        }
    }
}
