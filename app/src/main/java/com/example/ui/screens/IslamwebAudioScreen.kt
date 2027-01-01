package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.AudioTrack
import com.example.data.content.IslamwebAudioItem
import com.example.data.content.IslamwebAudioRepository
import com.example.data.content.IslamwebCategory
import com.example.data.content.IslamwebPortalCrawler
import com.example.data.content.IslamwebRemoteFolder
import com.example.data.local.DownloadedAudioEntity
import com.example.data.quran.toArabicDigits
import com.example.ui.components.FocusAwareCard
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

private data class SectionVisualStyle(
    val icon: ImageVector,
    val accent: Color
)

@Composable
private fun sectionStyleFor(category: IslamwebCategory): SectionVisualStyle {
    val cs = MaterialTheme.colorScheme
    return when (category) {
        IslamwebCategory.RECITATIONS -> SectionVisualStyle(Icons.AutoMirrored.Rounded.MenuBook, cs.primary)
        IslamwebCategory.LECTURES -> SectionVisualStyle(Icons.Rounded.RecordVoiceOver, cs.tertiary)
        IslamwebCategory.KHOTAB -> SectionVisualStyle(Icons.Rounded.Campaign, cs.secondary)
        IslamwebCategory.SERIES -> SectionVisualStyle(Icons.Rounded.AutoStories, Color(0xFF2B6F7B))
        IslamwebCategory.MUTOON -> SectionVisualStyle(Icons.Rounded.School, Color(0xFF6B5393))
        IslamwebCategory.AUDIOBOOKS -> SectionVisualStyle(Icons.Rounded.AutoStories, Color(0xFF8A5A2B))
        IslamwebCategory.ADHKAR_DUA -> SectionVisualStyle(Icons.Rounded.VolunteerActivism, SuccessGreen)
        IslamwebCategory.ANASHEED -> SectionVisualStyle(Icons.Rounded.MusicNote, Color(0xFF9C4B62))
        IslamwebCategory.AZAN -> SectionVisualStyle(Icons.Rounded.Mosque, cs.secondary)
        IslamwebCategory.IMPORTED -> SectionVisualStyle(Icons.Rounded.CloudDownload, cs.primary)
        IslamwebCategory.ALL -> SectionVisualStyle(Icons.Rounded.LibraryMusic, cs.primary)
    }
}

@Composable
fun IslamwebAudioScreen(
    importedItems: List<IslamwebAudioItem>,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    playerState: AudioPlayerState,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onImportFromUrl: (String, String, (String) -> Unit) -> Unit,
    onRemoveImportedItem: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val packageName = context.packageName
    val scope = rememberCoroutineScope()

    // Pure native navigation: null = Sections Hub, non-null = Section Root or nested Islamweb Folder
    var selectedSection by remember { mutableStateOf<IslamwebCategory?>(null) }
    var folderStack by remember { mutableStateOf<List<IslamwebRemoteFolder>>(emptyList()) }
    var hubSearchQuery by remember { mutableStateOf("") }
    var sectionSearchQuery by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var importUrl by remember { mutableStateOf(IslamwebAudioRepository.OFFICIAL_PORTAL_URL) }
    var importPlaylistTitle by remember { mutableStateOf("صوتيات إسلام ويب") }
    var isImporting by remember { mutableStateOf(false) }
    var isLoadingSection by remember { mutableStateOf(false) }
    var isLoadingMore by remember { mutableStateOf(false) }
    var resolvingItemId by remember { mutableStateOf<String?>(null) }
    var refreshTrigger by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Section root caches
    val loadedSectionItems = remember { mutableStateMapOf<IslamwebCategory, List<IslamwebAudioItem>>() }
    val loadedSectionFolders = remember { mutableStateMapOf<IslamwebCategory, List<IslamwebRemoteFolder>>() }
    val loadedSectionNotes = remember { mutableStateMapOf<IslamwebCategory, String>() }
    val loadedSectionNextPage = remember { mutableStateMapOf<IslamwebCategory, String?>() }

    // Nested folder caches keyed by folder.url
    val loadedFolderItems = remember { mutableStateMapOf<String, List<IslamwebAudioItem>>() }
    val loadedFolderChildren = remember { mutableStateMapOf<String, List<IslamwebRemoteFolder>>() }
    val loadedFolderNotes = remember { mutableStateMapOf<String, String>() }
    val loadedFolderNextPage = remember { mutableStateMapOf<String, String?>() }

    // Multi-level back stack: pop folder -> return to hub -> leave Islamweb screen
    BackHandler(enabled = selectedSection != null) {
        if (folderStack.isNotEmpty()) {
            folderStack = folderStack.dropLast(1)
            sectionSearchQuery = ""
        } else {
            selectedSection = null
            sectionSearchQuery = ""
            statusMessage = null
        }
    }

    val currentSection = selectedSection
    val currentFolder = folderStack.lastOrNull()

    // Automatically crawl real Islamweb content whenever entering a section or nested folder
    LaunchedEffect(currentSection, currentFolder?.url, refreshTrigger) {
        val cat = currentSection ?: return@LaunchedEffect
        if (cat == IslamwebCategory.IMPORTED) return@LaunchedEffect

        isLoadingSection = true
        if (currentFolder == null) {
            val res = IslamwebAudioRepository.fetchLiveSectionContent(
                category = cat,
                forceRefresh = refreshTrigger > 0
            )
            loadedSectionItems[cat] = res.items
            loadedSectionFolders[cat] = res.subfolders
            loadedSectionNotes[cat] = res.sourceNoteAr
            loadedSectionNextPage[cat] = res.nextPageUrl
        } else {
            val crawled = IslamwebAudioRepository.crawlFolderOrPage(
                folder = currentFolder,
                forceRefresh = refreshTrigger > 0
            )
            loadedFolderItems[currentFolder.url] = crawled.audioItems
            loadedFolderChildren[currentFolder.url] = crawled.subfolders
            loadedFolderNotes[currentFolder.url] = crawled.statusNoteAr
            loadedFolderNextPage[currentFolder.url] = crawled.nextPageUrl
        }
        isLoadingSection = false
    }

    val downloadedById = remember(downloadedAudio) {
        downloadedAudio.associateBy { it.trackId }
    }

    val allCachedAndCurated = remember(
        importedItems,
        loadedSectionItems.values.sumOf { it.size },
        loadedFolderItems.values.sumOf { it.size }
    ) {
        val dynamic = loadedSectionItems.values.flatten() + loadedFolderItems.values.flatten()
        val base = importedItems + dynamic + IslamwebAudioRepository.curatedItems
        val seen = linkedSetOf<String>()
        base.filter { item ->
            val key = item.rawResId?.let { "raw_$it" } ?: item.streamUrl
            key.isNotBlank() && seen.add(key)
        }
    }

    fun resolveAndExecute(
        item: IslamwebAudioItem,
        queue: List<AudioTrack>,
        isDownload: Boolean
    ) {
        val baseTrack = item.toAudioTrack(packageName)
        val local = downloadedById[baseTrack.id]
        if (local != null) {
            if (isDownload) {
                statusMessage = "«${item.titleAr}» محفوظ بالفعل ويعمل بدون إنترنت."
            } else {
                onPlayTrack(baseTrack.copy(streamUrl = local.localFilePath), queue)
            }
            return
        }
        if (!item.needsStreamResolution || item.isBundledOffline || IslamwebAudioRepository.isDirectAudioUrl(item.streamUrl)) {
            if (isDownload) {
                onDownloadTrack(baseTrack)
                statusMessage = "بدأ تنزيل «${item.titleAr}» للاستماع بدون إنترنت."
            } else {
                onPlayTrack(baseTrack, queue)
            }
            return
        }

        scope.launch {
            resolvingItemId = item.id
            statusMessage = "جاري جلب رابط التشغيل المباشر من إسلام ويب..."
            val result = IslamwebPortalCrawler.resolvePlayableAudioUrl(item.streamUrl)
            resolvingItemId = null
            result.onSuccess { directUrl ->
                val resolvedTrack = baseTrack.copy(streamUrl = directUrl)
                if (isDownload) {
                    onDownloadTrack(resolvedTrack)
                    statusMessage = "بدأ تنزيل «${item.titleAr}» من إسلام ويب."
                } else {
                    onPlayTrack(resolvedTrack, listOf(resolvedTrack) + queue.filter { it.id != resolvedTrack.id })
                    statusMessage = null
                }
            }.onFailure { err ->
                statusMessage = err.message ?: "تعذر استخراج رابط الصوت المباشر من هذه الصفحة."
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (currentSection == null) {
            SubScreenTopBar(
                titleAr = "صوتيات إسلام ويب",
                subtitleAr = "جميع الأقسام والمحتوى المباشر بتصميم التطبيق",
                onBack = onBack,
                trailing = {
                    IconButton(
                        onClick = {
                            importUrl = IslamwebAudioRepository.OFFICIAL_PORTAL_URL
                            showImportDialog = true
                        },
                        modifier = Modifier.testTag("islamweb_import_link_btn")
                    ) {
                        Icon(
                            Icons.Rounded.AddLink,
                            contentDescription = "استيراد رابط من إسلام ويب",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        } else {
            val topTitle = currentFolder?.titleAr ?: currentSection.titleAr
            val itemCount = if (currentFolder != null) {
                loadedFolderItems[currentFolder.url]?.size ?: 0
            } else if (currentSection == IslamwebCategory.IMPORTED) {
                importedItems.size
            } else {
                loadedSectionItems[currentSection]?.size
                    ?: IslamwebAudioRepository.countHintFor(currentSection, importedItems)
            }
            val folderCount = if (currentFolder != null) {
                loadedFolderChildren[currentFolder.url]?.size ?: 0
            } else {
                loadedSectionFolders[currentSection]?.size ?: 0
            }
            SubScreenTopBar(
                titleAr = topTitle,
                subtitleAr = buildString {
                    if (folderCount > 0) append("${folderCount.toArabicDigits()} قائمة • ")
                    append("${itemCount.toArabicDigits()} ملف صوتي")
                },
                onBack = {
                    if (folderStack.isNotEmpty()) {
                        folderStack = folderStack.dropLast(1)
                        sectionSearchQuery = ""
                    } else {
                        selectedSection = null
                        sectionSearchQuery = ""
                        statusMessage = null
                    }
                },
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentSection != IslamwebCategory.IMPORTED) {
                            IconButton(
                                onClick = { refreshTrigger++ },
                                modifier = Modifier.testTag("islamweb_refresh_section_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "تحديث محتوى القسم من إسلام ويب",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                importUrl = currentFolder?.url ?: IslamwebAudioRepository.OFFICIAL_PORTAL_URL
                                showImportDialog = true
                            },
                            modifier = Modifier.testTag("islamweb_import_section_btn")
                        ) {
                            Icon(
                                Icons.Rounded.AddLink,
                                contentDescription = "إضافة رابط صوتي",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        }

        AnimatedVisibility(visible = statusMessage != null, enter = fadeIn(), exit = fadeOut()) {
            statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { statusMessage = null }) {
                            Text("إخفاء")
                        }
                    }
                }
            }
        }

        if (currentSection == null) {
            IslamwebSectionsHub(
                importedItems = importedItems,
                loadedSectionItems = loadedSectionItems,
                loadedSectionFolders = loadedSectionFolders,
                allItems = allCachedAndCurated,
                downloadedById = downloadedById,
                downloadProgress = downloadProgress,
                resolvingItemId = resolvingItemId,
                playerState = playerState,
                packageName = packageName,
                searchQuery = hubSearchQuery,
                onSearchChange = { hubSearchQuery = it },
                onSelectSection = { cat ->
                    selectedSection = cat
                    folderStack = emptyList()
                    sectionSearchQuery = ""
                    statusMessage = null
                },
                onOpenImportDialog = {
                    importUrl = IslamwebAudioRepository.OFFICIAL_PORTAL_URL
                    showImportDialog = true
                },
                onRefreshAll = {
                    scope.launch {
                        statusMessage = "جاري جلب جميع الأقسام والقوائم من رابط إسلام ويب..."
                        var totalTracks = 0
                        var totalFolders = 0
                        IslamwebAudioRepository.browsableSections
                            .filter { it != IslamwebCategory.IMPORTED }
                            .forEach { cat ->
                                val r = IslamwebAudioRepository.fetchLiveSectionContent(cat, forceRefresh = true)
                                loadedSectionItems[cat] = r.items
                                loadedSectionFolders[cat] = r.subfolders
                                loadedSectionNotes[cat] = r.sourceNoteAr
                                loadedSectionNextPage[cat] = r.nextPageUrl
                                totalTracks += r.liveCount
                                totalFolders += r.subfolders.size
                            }
                        statusMessage = "تم تحديث الأقسام: ${totalFolders.toArabicDigits()} قائمة/قارئ و${totalTracks.toArabicDigits()} تسجيلاً صوتياً."
                    }
                },
                onPlayItem = { item, queue -> resolveAndExecute(item, queue, isDownload = false) },
                onTogglePlayPause = onTogglePlayPause,
                onDownloadItem = { item, queue -> resolveAndExecute(item, queue, isDownload = true) },
                onRemoveImportedItem = onRemoveImportedItem
            )
        } else {
            val activeItems = when {
                currentFolder != null -> loadedFolderItems[currentFolder.url].orEmpty()
                currentSection == IslamwebCategory.IMPORTED -> importedItems
                else -> loadedSectionItems[currentSection]
                    ?: IslamwebAudioRepository.baselineItemsFor(currentSection, importedItems)
            }
            val activeFolders = when {
                currentFolder != null -> loadedFolderChildren[currentFolder.url].orEmpty()
                else -> loadedSectionFolders[currentSection].orEmpty()
            }
            val activeNote = when {
                currentFolder != null -> loadedFolderNotes[currentFolder.url]
                else -> loadedSectionNotes[currentSection]
            }
            val activeNextPage = when {
                currentFolder != null -> loadedFolderNextPage[currentFolder.url]
                else -> loadedSectionNextPage[currentSection]
            }

            IslamwebSectionContentView(
                section = currentSection,
                folderStack = folderStack,
                subfolders = activeFolders,
                items = activeItems,
                sourceNote = activeNote,
                nextPageUrl = activeNextPage,
                isLoading = isLoadingSection,
                isLoadingMore = isLoadingMore,
                resolvingItemId = resolvingItemId,
                downloadedById = downloadedById,
                downloadProgress = downloadProgress,
                playerState = playerState,
                packageName = packageName,
                searchQuery = sectionSearchQuery,
                onSearchChange = { sectionSearchQuery = it },
                onBreadcrumbRootClick = {
                    folderStack = emptyList()
                    sectionSearchQuery = ""
                },
                onBreadcrumbFolderClick = { index ->
                    folderStack = folderStack.take(index + 1)
                    sectionSearchQuery = ""
                },
                onOpenFolder = { folder ->
                    folderStack = folderStack + folder
                    sectionSearchQuery = ""
                    statusMessage = null
                },
                onLoadMore = { nextUrl ->
                    scope.launch {
                        isLoadingMore = true
                        val more = IslamwebAudioRepository.loadNextPage(
                            nextPageUrl = nextUrl,
                            category = currentSection,
                            pageTitleHint = currentFolder?.titleAr ?: currentSection.titleAr
                        )
                        if (currentFolder != null) {
                            val mergedItems = (loadedFolderItems[currentFolder.url].orEmpty() + more.audioItems)
                                .distinctBy { it.rawResId?.let { r -> "raw_$r" } ?: it.streamUrl }
                            val mergedFolders = (loadedFolderChildren[currentFolder.url].orEmpty() + more.subfolders)
                                .distinctBy { it.url }
                            loadedFolderItems[currentFolder.url] = mergedItems
                            loadedFolderChildren[currentFolder.url] = mergedFolders
                            loadedFolderNextPage[currentFolder.url] = more.nextPageUrl
                        } else {
                            val mergedItems = (loadedSectionItems[currentSection].orEmpty() + more.audioItems)
                                .distinctBy { it.rawResId?.let { r -> "raw_$r" } ?: it.streamUrl }
                            val mergedFolders = (loadedSectionFolders[currentSection].orEmpty() + more.subfolders)
                                .distinctBy { it.url }
                            loadedSectionItems[currentSection] = mergedItems
                            loadedSectionFolders[currentSection] = mergedFolders
                            loadedSectionNextPage[currentSection] = more.nextPageUrl
                        }
                        statusMessage = more.statusNoteAr
                        isLoadingMore = false
                    }
                },
                onPlayItem = { item, queue -> resolveAndExecute(item, queue, isDownload = false) },
                onTogglePlayPause = onTogglePlayPause,
                onDownloadItem = { item, queue -> resolveAndExecute(item, queue, isDownload = true) },
                onDownloadAll = { remoteItems ->
                    val directReady = remoteItems
                        .filter { !it.needsStreamResolution || IslamwebAudioRepository.isDirectAudioUrl(it.streamUrl) }
                        .map { it.toAudioTrack() }
                        .filter { !downloadedById.containsKey(it.id) }
                    val needsResolve = remoteItems.count { it.needsStreamResolution && !IslamwebAudioRepository.isDirectAudioUrl(it.streamUrl) }
                    if (directReady.isNotEmpty()) {
                        onDownloadAllTracks(directReady)
                        statusMessage = buildString {
                            append("بدأ تنزيل ${directReady.size.toArabicDigits()} ملف صوتي مباشر إلى الجهاز.")
                            if (needsResolve > 0) {
                                append(" كما يمكنك تنزيل بقية الملفات (${needsResolve.toArabicDigits()}) فردياً بالضغط على زر التنزيل.")
                            }
                        }
                    } else if (needsResolve > 0) {
                        statusMessage = "اضغط على زر التنزيل بجانب كل تسجيل لجلب رابطه المباشر من إسلام ويب وتنزيله."
                    } else {
                        statusMessage = "جميع الملفات القابلة للتنزيل محمّلة بالفعل."
                    }
                },
                onRemoveImportedItem = onRemoveImportedItem,
                onOpenImportDialog = {
                    importUrl = currentFolder?.url ?: IslamwebAudioRepository.OFFICIAL_PORTAL_URL
                    showImportDialog = true
                }
            )
        }
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { if (!isImporting) showImportDialog = false },
            title = { Text("استيراد قسم أو قائمة من إسلام ويب") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "أدخل رابط أي صفحة داخل إسلام ويب أو قائمة M3U / RSS / MP3 وسيتم جلب جميع الملفات الصوتية منها داخل التطبيق بتصميمنا الخاص.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = importUrl,
                        onValueChange = { importUrl = it },
                        label = { Text("رابط الصفحة أو الملف الصوتي") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("islamweb_import_url_field")
                    )
                    OutlinedTextField(
                        value = importPlaylistTitle,
                        onValueChange = { importPlaylistTitle = it },
                        label = { Text("اسم القائمة (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isImporting && importUrl.isNotBlank(),
                    onClick = {
                        isImporting = true
                        onImportFromUrl(importUrl.trim(), importPlaylistTitle.trim()) { msg ->
                            isImporting = false
                            statusMessage = msg
                            showImportDialog = false
                            selectedSection = IslamwebCategory.IMPORTED
                            folderStack = emptyList()
                        }
                    },
                    modifier = Modifier.testTag("islamweb_confirm_import_btn")
                ) {
                    if (isImporting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("استيراد")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isImporting,
                    onClick = { showImportDialog = false }
                ) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
private fun IslamwebSectionsHub(
    importedItems: List<IslamwebAudioItem>,
    loadedSectionItems: Map<IslamwebCategory, List<IslamwebAudioItem>>,
    loadedSectionFolders: Map<IslamwebCategory, List<IslamwebRemoteFolder>>,
    allItems: List<IslamwebAudioItem>,
    downloadedById: Map<String, DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    resolvingItemId: String?,
    playerState: AudioPlayerState,
    packageName: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSelectSection: (IslamwebCategory) -> Unit,
    onOpenImportDialog: () -> Unit,
    onRefreshAll: () -> Unit,
    onPlayItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onDownloadItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onRemoveImportedItem: (String) -> Unit
) {
    val sections = IslamwebAudioRepository.browsableSections
    val trimmedQuery = searchQuery.trim()
    val searchResults = remember(trimmedQuery, allItems) {
        if (trimmedQuery.isEmpty()) emptyList()
        else allItems.filter {
            it.titleAr.contains(trimmedQuery, ignoreCase = true) ||
                it.speakerAr.contains(trimmedQuery, ignoreCase = true) ||
                it.playlistTitleAr.contains(trimmedQuery, ignoreCase = true) ||
                it.category.titleAr.contains(trimmedQuery, ignoreCase = true)
        }
    }
    val searchTracks = remember(searchResults, downloadedById, packageName) {
        searchResults.map { item ->
            val base = item.toAudioTrack(packageName)
            val local = downloadedById[base.id]
            if (local != null) base.copy(streamUrl = local.localFilePath) else base
        }
    }
    val downloadedIslamwebCount = remember(downloadedById) {
        downloadedById.keys.count { it.startsWith("islamweb_") }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 720.dp -> 3
            maxWidth >= 320.dp -> 2
            else -> 1
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("islamweb_sections_hub_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val cs = MaterialTheme.colorScheme
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.22f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        cs.primaryContainer,
                                        cs.surfaceContainerHigh,
                                        cs.secondaryContainer.copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = cs.primary,
                                    modifier = Modifier.size(52.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Rounded.Headphones,
                                            contentDescription = null,
                                            tint = cs.onPrimary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "مكتبة صوتيات إسلام ويب",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onPrimaryContainer
                                    )
                                    Text(
                                        text = "يجلب الأقسام والصفحات الفرعية والتسجيلات مباشرة من الرابط بتصميم التطبيق",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatBadgePill("${sections.size.toArabicDigits()} أقسام", cs.primary)
                                StatBadgePill("${allItems.size.toArabicDigits()} ملف صوتي", cs.tertiary)
                                if (downloadedIslamwebCount > 0) {
                                    StatBadgePill("${downloadedIslamwebCount.toArabicDigits()} محفوظة", SuccessGreen)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = onRefreshAll,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("islamweb_refresh_all_btn")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("جلب جميع الأقسام", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onOpenImportDialog,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("islamweb_open_import_dialog_btn")
                                ) {
                                    Icon(Icons.Rounded.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("استيراد رابط", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("ابحث في جميع أقسام صوتيات إسلام ويب...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("islamweb_search_input")
                )
            }

            if (trimmedQuery.isNotEmpty()) {
                item {
                    Text(
                        text = "نتائج البحث (${searchResults.size.toArabicDigits()})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (searchResults.isEmpty()) {
                    item { EmptyAudioPlaceholder("لا توجد نتائج مطابقة للبحث في الأقسام.") }
                } else {
                    items(searchResults, key = { "srch_${it.id}" }) { item ->
                        IslamwebAudioRowCard(
                            item = item,
                            queueTracks = searchTracks,
                            downloadedById = downloadedById,
                            downloadProgress = downloadProgress,
                            isResolving = resolvingItemId == item.id,
                            playerState = playerState,
                            packageName = packageName,
                            onPlayItem = onPlayItem,
                            onTogglePlayPause = onTogglePlayPause,
                            onDownloadItem = onDownloadItem,
                            onRemoveImportedItem = onRemoveImportedItem
                        )
                    }
                }
            } else {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الأقسام الصوتية",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "افتح أي قسم لجلب كل ما بداخله",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val rows = sections.chunked(columns)
                items(rows.size, key = { "row_$it" }) { rowIdx ->
                    val rowItems = rows[rowIdx]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { cat ->
                            val count = if (cat == IslamwebCategory.IMPORTED) {
                                importedItems.size
                            } else {
                                loadedSectionItems[cat]?.size
                                    ?: IslamwebAudioRepository.countHintFor(cat, importedItems)
                            }
                            val fldCount = loadedSectionFolders[cat]?.size ?: 0
                            SectionTileCard(
                                category = cat,
                                count = count,
                                folderCount = fldCount,
                                onClick = { onSelectSection(cat) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}

@Composable
private fun StatBadgePill(label: String, tint: Color) {
    Surface(shape = RoundedCornerShape(50), color = tint.copy(alpha = 0.14f)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun SectionTileCard(
    category: IslamwebCategory,
    count: Int,
    folderCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = sectionStyleFor(category)
    FocusAwareCard(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.testTag("islamweb_section_${category.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(style.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = category.titleAr,
                        tint = style.accent,
                        modifier = Modifier.size(25.dp)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = category.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    minLines = 2,
                    lineHeight = 16.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(shape = RoundedCornerShape(50), color = style.accent.copy(alpha = 0.12f)) {
                Text(
                    text = when {
                        folderCount > 0 -> "${folderCount.toArabicDigits()} قائمة • ${count.toArabicDigits()} ملف"
                        category == IslamwebCategory.AZAN -> "${count.toArabicDigits()} مدمجة بدون نت"
                        category == IslamwebCategory.IMPORTED && count == 0 -> "أضف رابطاً"
                        else -> "${count.toArabicDigits()} مادة صوتية"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = style.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun IslamwebSectionContentView(
    section: IslamwebCategory,
    folderStack: List<IslamwebRemoteFolder>,
    subfolders: List<IslamwebRemoteFolder>,
    items: List<IslamwebAudioItem>,
    sourceNote: String?,
    nextPageUrl: String?,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    resolvingItemId: String?,
    downloadedById: Map<String, DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    playerState: AudioPlayerState,
    packageName: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onBreadcrumbRootClick: () -> Unit,
    onBreadcrumbFolderClick: (Int) -> Unit,
    onOpenFolder: (IslamwebRemoteFolder) -> Unit,
    onLoadMore: (String) -> Unit,
    onPlayItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onDownloadItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onDownloadAll: (List<IslamwebAudioItem>) -> Unit,
    onRemoveImportedItem: (String) -> Unit,
    onOpenImportDialog: () -> Unit
) {
    val style = sectionStyleFor(section)
    val q = searchQuery.trim()
    val filteredFolders = remember(subfolders, q) {
        if (q.isEmpty()) subfolders
        else subfolders.filter {
            it.titleAr.contains(q, ignoreCase = true) ||
                it.subtitleAr.contains(q, ignoreCase = true)
        }
    }
    val filteredItems = remember(items, q) {
        if (q.isEmpty()) items
        else items.filter {
            it.titleAr.contains(q, ignoreCase = true) ||
                it.speakerAr.contains(q, ignoreCase = true) ||
                it.playlistTitleAr.contains(q, ignoreCase = true)
        }
    }
    val queueTracks = remember(filteredItems, downloadedById, packageName) {
        filteredItems.map { item ->
            val base = item.toAudioTrack(packageName)
            val local = downloadedById[base.id]
            if (local != null) base.copy(streamUrl = local.localFilePath) else base
        }
    }
    val downloadableRemoteItems = remember(filteredItems, downloadedById) {
        filteredItems.filter { it.isRemoteDownloadable && !downloadedById.containsKey(it.toAudioTrack().id) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("islamweb_section_detail_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Native Breadcrumb trail when inside nested Islamweb folders
        if (folderStack.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = onBreadcrumbRootClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(section.titleAr, fontWeight = FontWeight.Bold)
                    }
                    folderStack.forEachIndexed { idx, folder ->
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = { onBreadcrumbFolderClick(idx) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = folder.titleAr,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (idx == folderStack.lastIndex) FontWeight.Bold else FontWeight.Normal,
                                color = if (idx == folderStack.lastIndex) style.accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Section Accent Header Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = style.accent.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, style.accent.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(style.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (folderStack.isNotEmpty()) Icons.Rounded.FolderOpen else style.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = folderStack.lastOrNull()?.subtitleAr ?: section.subtitleAr,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (!sourceNote.isNullOrBlank()) {
                            Text(
                                text = sourceNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (isLoading) {
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)))
                    Text(
                        text = "جاري الدخول إلى رابط إسلام ويب وجلب القوائم والصوتيات...",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("ابحث في القوائم والملفات الصوتية...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "مسح البحث")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("islamweb_section_search_input")
            )
        }

        if (filteredItems.isNotEmpty() || section == IslamwebCategory.IMPORTED) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (section != IslamwebCategory.AZAN && filteredItems.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { onDownloadAll(downloadableRemoteItems) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("islamweb_download_all_btn")
                        ) {
                            Icon(Icons.Rounded.DownloadForOffline, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (downloadableRemoteItems.isEmpty()) "كل الملفات محمّلة"
                                else "تنزيل الكل (${downloadableRemoteItems.size.toArabicDigits()})",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (section == IslamwebCategory.IMPORTED) {
                        Button(
                            onClick = onOpenImportDialog,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AddLink, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("إضافة رابط جديد", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Subfolders / Reciters / Scholars discovered from Islamweb inside this section
        if (filteredFolders.isNotEmpty()) {
            item(key = "hdr_subfolders") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = style.accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (section == IslamwebCategory.RECITATIONS && folderStack.isEmpty()) {
                            "القرّاء والروايات وقوائم المصحف (${filteredFolders.size.toArabicDigits()})"
                        } else {
                            "القوائم والصفحات الفرعية (${filteredFolders.size.toArabicDigits()})"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            items(filteredFolders, key = { "fld_${it.id}_${it.url.hashCode()}" }) { folder ->
                FocusAwareCard(
                    onClick = { onOpenFolder(folder) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("islamweb_folder_${folder.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(style.accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = folder.titleAr,
                                tint = style.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = folder.titleAr,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = folder.subtitleAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowForwardIos,
                            contentDescription = "فتح",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Audio items grouped cleanly by playlist in our app's own order
        if (filteredItems.isEmpty() && filteredFolders.isEmpty() && !isLoading) {
            item {
                EmptyAudioPlaceholder(
                    message = if (section == IslamwebCategory.IMPORTED) {
                        "لم تقم باستيراد أي روابط بعد. اضغط «إضافة رابط جديد» لجلب صوتيات من أي صفحة أو قائمة M3U/RSS."
                    } else {
                        "لا توجد ملفات مطابقة للبحث في هذه الصفحة."
                    }
                )
            }
        } else {
            val grouped = filteredItems.groupBy { it.playlistTitleAr }
            grouped.forEach { (playlistTitle, groupItems) ->
                item(key = "hdr_${section.name}_${folderStack.size}_$playlistTitle") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(style.accent)
                        )
                        Text(
                            text = playlistTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = groupItems.size.toArabicDigits(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                items(groupItems, key = { "${section.name}_${folderStack.size}_${it.id}" }) { item ->
                    IslamwebAudioRowCard(
                        item = item,
                        queueTracks = queueTracks,
                        downloadedById = downloadedById,
                        downloadProgress = downloadProgress,
                        isResolving = resolvingItemId == item.id,
                        playerState = playerState,
                        packageName = packageName,
                        onPlayItem = onPlayItem,
                        onTogglePlayPause = onTogglePlayPause,
                        onDownloadItem = onDownloadItem,
                        onRemoveImportedItem = onRemoveImportedItem
                    )
                }
            }
        }

        // Pagination button to pull more items from Islamweb's next page
        if (!nextPageUrl.isNullOrBlank()) {
            item(key = "load_more_btn") {
                Button(
                    onClick = { onLoadMore(nextPageUrl) },
                    enabled = !isLoadingMore,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                        .testTag("islamweb_load_more_btn")
                ) {
                    if (isLoadingMore) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("جاري جلب المزيد...")
                    } else {
                        Icon(Icons.Rounded.ExpandMore, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("جلب المزيد من الصفحة التالية")
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun IslamwebAudioRowCard(
    item: IslamwebAudioItem,
    queueTracks: List<AudioTrack>,
    downloadedById: Map<String, DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    isResolving: Boolean,
    playerState: AudioPlayerState,
    packageName: String,
    onPlayItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onTogglePlayPause: () -> Unit,
    onDownloadItem: (IslamwebAudioItem, List<AudioTrack>) -> Unit,
    onRemoveImportedItem: (String) -> Unit
) {
    val baseTrack = item.toAudioTrack(packageName)
    val localEntity = downloadedById[baseTrack.id]
    val isCurrent = playerState.currentTrack?.id == baseTrack.id
    val isPlayingNow = isCurrent && (playerState.isPlaying || playerState.isBuffering)
    val progressPct = downloadProgress[baseTrack.id]
    val isAvailableOffline = item.isBundledOffline || localEntity != null
    val style = sectionStyleFor(item.category)

    FocusAwareCard(
        onClick = {
            if (isCurrent) {
                onTogglePlayPause()
            } else {
                onPlayItem(item, queueTracks)
            }
        },
        shape = RoundedCornerShape(16.dp),
        defaultBorder = if (isCurrent) {
            BorderStroke(1.8.dp, style.accent)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isCurrent) style.accent else style.accent.copy(alpha = 0.14f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isResolving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.2.dp,
                                color = style.accent
                            )
                        } else {
                            Icon(
                                imageVector = when {
                                    isPlayingNow -> Icons.Rounded.Pause
                                    isCurrent -> Icons.Rounded.GraphicEq
                                    else -> Icons.Rounded.PlayArrow
                                },
                                contentDescription = "تشغيل ${item.titleAr}",
                                tint = if (isCurrent) Color.White else style.accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = when {
                                item.isBundledOffline -> item.speakerAr
                                localEntity != null -> "${item.speakerAr} • محمّل"
                                else -> item.speakerAr
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAvailableOffline) SuccessGreen
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (item.isLiveFetched) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "إسلام ويب",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                if (item.isBundledOffline) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.OfflinePin,
                            contentDescription = "مدمج ويعمل بدون إنترنت",
                            tint = SuccessGreen,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                } else if (progressPct != null) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progressPct / 100f },
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "$progressPct",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    IconButton(
                        onClick = { onDownloadItem(item, queueTracks) },
                        modifier = Modifier.testTag("islamweb_dl_${item.id}")
                    ) {
                        Icon(
                            imageVector = if (localEntity != null) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                            contentDescription = if (localEntity != null) "محفوظ بدون إنترنت" else "تنزيل الملف الصوتي",
                            tint = if (localEntity != null) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (item.category == IslamwebCategory.IMPORTED) {
                    IconButton(onClick = { onRemoveImportedItem(item.id) }) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "حذف الملف المستورد",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (isCurrent && playerState.durationMs > 0L) {
                LinearProgressIndicator(
                    progress = { (playerState.positionMs.toFloat() / playerState.durationMs.toFloat()).coerceIn(0f, 1f) },
                    color = style.accent,
                    trackColor = style.accent.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
    }
}

@Composable
private fun EmptyAudioPlaceholder(message: String) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                Icons.Rounded.LibraryMusic,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
