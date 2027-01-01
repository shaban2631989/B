package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.AudioTrack
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.quran.QuranIndex
import com.example.data.quran.toArabicDigits
import com.example.ui.components.ArtworkBanner
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.ReorderItemControlsRow
import com.example.ui.theme.LiveRed
import com.example.ui.theme.SuccessGreen

@Composable
fun AudioLibraryScreen(
    prefs: UserPreferences,
    playerState: AudioPlayerState,
    downloadedAudio: List<DownloadedAudioEntity>,
    onSelectReciter: (String) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onExportToPhone: (DownloadedAudioEntity, (String) -> Unit) -> Unit,
    onDeleteDownloaded: (DownloadedAudioEntity) -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var audioStatusMsg by remember { mutableStateOf<String?>(null) }
    var radioQuery by remember { mutableStateOf("") }
    var selectedRadioRegion by remember { mutableStateOf(AudioCatalog.RadioRegion.ALL) }
    var extendedRadios by remember { mutableStateOf<List<AudioCatalog.WorldRadioStation>>(emptyList()) }
    var loadingWorldRadios by remember { mutableStateOf(true) }
    var isEditMode by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        extendedRadios = AudioCatalog.fetchExtendedWorldRadios()
        loadingWorldRadios = false
    }

    val allWorldRadiosRaw = remember(extendedRadios) {
        (AudioCatalog.worldRadioStations + extendedRadios).distinctBy {
            it.track.streamUrl.trim().trimEnd('/').lowercase()
        }
    }
    val allWorldRadios = remember(allWorldRadiosRaw, prefs.pageLayout.audioOrder) {
        PageLayoutSerializer.applyStringOrder(
            items = allWorldRadiosRaw,
            savedOrder = prefs.pageLayout.audioOrder,
            keyOf = { it.track.id }
        )
    }
    val filteredWorldRadios = remember(
        allWorldRadios, selectedRadioRegion, radioQuery, isEditMode,
        prefs.pageLayout.hiddenAudioIds, prefs.pageLayout.customLabels
    ) {
        val q = radioQuery.trim()
        allWorldRadios.filter { entry ->
            val visibleOk = isEditMode || !prefs.pageLayout.hiddenAudioIds.contains(entry.track.id)
            val regionOk = selectedRadioRegion == AudioCatalog.RadioRegion.ALL || entry.region == selectedRadioRegion
            val customTitle = prefs.pageLayout.customLabels["audio:${entry.track.id}"]
            val queryOk = q.isEmpty() ||
                entry.track.titleAr.contains(q, ignoreCase = true) ||
                (customTitle?.contains(q, ignoreCase = true) == true) ||
                entry.countryAr.contains(q, ignoreCase = true) ||
                entry.track.subtitleAr.contains(q, ignoreCase = true)
            visibleOk && regionOk && queryOk
        }
    }

    val tabs = listOf(
        "إذاعات العالم (${allWorldRadios.size})",
        "تلاوات كاملة",
        "مكتبة الصوتيات",
        "المحفوظات دون إنترنت (${downloadedAudio.size})"
    )
    val reciter = remember(prefs.selectedReciterId) {
        AudioCatalog.reciterById(prefs.selectedReciterId)
    }
    val downloadedIds = remember(downloadedAudio) {
        downloadedAudio.map { it.trackId }.toSet()
    }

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
                    drawableRes = R.drawable.img_radio_banner,
                    contentDescription = "إذاعة القرآن والمكتبة الصوتية",
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE6081D16), Color(0x66081D16))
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
                        text = "الصوتيات وإذاعات القرآن العالمية",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${allWorldRadios.size.toArabicDigits()} إذاعة قرآنية حول العالم • ٦ قراء كبار • تحميل بدون إنترنت",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF3D48B)
                    )
                }
            }
        }

        // Section Filter Tabs
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.size) { index ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(tabs[index]) },
                        modifier = Modifier.testTag("audio_tab_$index")
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                item {
                    OutlinedTextField(
                        value = radioQuery,
                        onValueChange = { radioQuery = it },
                        placeholder = { Text("ابحث باسم الإذاعة أو الدولة أو القارئ...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("world_radio_search")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudioCatalog.RadioRegion.entries) { region ->
                            FilterChip(
                                selected = selectedRadioRegion == region,
                                onClick = { selectedRadioRegion = region },
                                label = { Text(region.titleAr) }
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
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "المتوفر: ${filteredWorldRadios.size.toArabicDigits()} محطة",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (loadingWorldRadios) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            }
                        }
                        PageEditToggleButton(
                            isEditing = isEditMode,
                            onToggle = { isEditMode = !isEditMode },
                            tag = "audio_edit_toggle"
                        )
                    }
                }
                if (isEditMode) {
                    item {
                        PageEditModeBanner(
                            pageTitleAr = "الإذاعات",
                            onReset = {
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(
                                        audioOrder = emptyList(),
                                        hiddenAudioIds = emptySet(),
                                        customLabels = cfg.customLabels.filterKeys { !it.startsWith("audio:") }
                                    )
                                }
                            },
                            onDone = { isEditMode = false }
                        )
                    }
                }
                val radioQueue = filteredWorldRadios.map { it.track }
                val allRadioKeys = allWorldRadios.map { it.track.id }
                items(filteredWorldRadios, key = { it.track.id }) { entry ->
                    val isHidden = prefs.pageLayout.hiddenAudioIds.contains(entry.track.id)
                    val displayTitle = prefs.pageLayout.customLabels["audio:${entry.track.id}"] ?: entry.track.titleAr
                    val globalIdx = allWorldRadios.indexOfFirst { it.track.id == entry.track.id }
                    val displayTrack = entry.track.copy(
                        titleAr = displayTitle,
                        subtitleAr = if (isHidden) "مخفية حالياً" else entry.track.subtitleAr
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AudioTrackRow(
                            track = displayTrack,
                            isActive = playerState.currentTrack?.id == entry.track.id,
                            isPlaying = playerState.isPlaying && playerState.currentTrack?.id == entry.track.id,
                            isDownloaded = false,
                            downloadPct = null,
                            onPlay = { onPlayTrack(displayTrack, radioQueue) },
                            onDownload = null
                        )
                        if (isEditMode) {
                            ReorderItemControlsRow(
                                currentTitle = displayTitle,
                                canMoveUp = globalIdx > 0,
                                canMoveDown = globalIdx in 0 until allWorldRadios.lastIndex,
                                isHidden = isHidden,
                                onMoveUp = {
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(audioOrder = PageLayoutSerializer.moveStringKey(allRadioKeys, entry.track.id, -1))
                                    }
                                },
                                onMoveDown = {
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(audioOrder = PageLayoutSerializer.moveStringKey(allRadioKeys, entry.track.id, 1))
                                    }
                                },
                                onToggleHidden = {
                                    onUpdatePageLayout { cfg ->
                                        val next = if (isHidden) cfg.hiddenAudioIds - entry.track.id else cfg.hiddenAudioIds + entry.track.id
                                        cfg.copy(hiddenAudioIds = next)
                                    }
                                },
                                onRename = { newName ->
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(customLabels = cfg.customLabels + ("audio:${entry.track.id}" to newName))
                                    }
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                item {
                    Text(
                        "اختر القارئ:",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudioCatalog.reciters, key = { it.id }) { r ->
                            FilterChip(
                                selected = r.id == reciter.id,
                                onClick = { onSelectReciter(r.id) },
                                leadingIcon = {
                                    AsyncImage(
                                        model = r.avatarDrawable,
                                        contentDescription = r.nameAr,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                    )
                                },
                                label = { Text(r.nameAr) }
                            )
                        }
                    }
                }
                val surahTracks = QuranIndex.surahs.map { AudioCatalog.surahTrack(reciter, it.number) }
                items(surahTracks, key = { it.id }) { track ->
                    AudioTrackRow(
                        track = track,
                        isActive = playerState.currentTrack?.id == track.id,
                        isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                        isDownloaded = downloadedIds.contains(track.id),
                        downloadPct = playerState.downloadProgress[track.id],
                        onPlay = { onPlayTrack(track, surahTracks) },
                        onDownload = { onDownloadTrack(track) }
                    )
                }
            }
            2 -> {
                item {
                    val downloadable = remember { AudioCatalog.curatedLibrary.filter { !it.isLiveRadio } }
                    Button(
                        onClick = {
                            onDownloadAllTracks(downloadable)
                            audioStatusMsg = "بدأ تحميل صوتيات المكتبة (${downloadable.size} مقطع) للاستماع بدون إنترنت."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DownloadForOffline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("تحميل كل صوتيات المكتبة بدون إنترنت")
                    }
                    audioStatusMsg?.let { msg ->
                        Spacer(Modifier.height(6.dp))
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                items(AudioCatalog.curatedLibrary, key = { it.id }) { track ->
                    AudioTrackRow(
                        track = track,
                        isActive = playerState.currentTrack?.id == track.id,
                        isPlaying = playerState.isPlaying && playerState.currentTrack?.id == track.id,
                        isDownloaded = downloadedIds.contains(track.id),
                        downloadPct = playerState.downloadProgress[track.id],
                        onPlay = { onPlayTrack(track, AudioCatalog.curatedLibrary) },
                        onDownload = if (track.isLiveRadio) null else ({ onDownloadTrack(track) })
                    )
                }
            }
            3 -> {
                if (downloadedAudio.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "لا توجد صوتيات محمّلة بعد",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "اضغط على زر التحميل بجانب أي سورة أو رقية للاستماع إليها في أي وقت بدون إنترنت.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    val offlineQueue = downloadedAudio.map { entity ->
                        AudioTrack(
                            id = entity.trackId,
                            titleAr = entity.titleAr,
                            subtitleAr = "${(entity.fileSizeBytes / (1024 * 1024)).coerceAtLeast(1)} ميجابايت • بدون إنترنت",
                            reciterOrSourceAr = entity.reciterAr,
                            category = AudioCategory.QURAN,
                            streamUrl = entity.localFilePath,
                            isLiveRadio = false
                        )
                    }
                    items(downloadedAudio, key = { it.trackId }) { entity ->
                        val track = offlineQueue.first { it.id == entity.trackId }
                        FocusAwareCard(
                            onClick = { onPlayTrack(track, offlineQueue) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.OfflinePin,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entity.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${entity.reciterAr} • جاهز بدون إنترنت",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onPlayTrack(track, offlineQueue) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { onExportToPhone(entity) { msg -> audioStatusMsg = msg } }) {
                                    Icon(Icons.Rounded.SaveAlt, contentDescription = "حفظ في مجلد التنزيلات", tint = MaterialTheme.colorScheme.secondary)
                                }
                                IconButton(onClick = { onDeleteDownloaded(entity) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف التحميل", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    audioStatusMsg?.let { msg ->
                        item {
                            Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}

@Composable
private fun AudioTrackRow(
    track: AudioTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    isDownloaded: Boolean,
    downloadPct: Int?,
    onPlay: () -> Unit,
    onDownload: (() -> Unit)?
) {
    FocusAwareCard(
        onClick = onPlay,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("audio_track_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (track.isLiveRadio) LiveRed.copy(alpha = 0.14f)
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause
                        else if (track.isLiveRadio) Icons.Rounded.Radio
                        else Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = if (track.isLiveRadio) LiveRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isDownloaded) {
                        Icon(
                            Icons.Rounded.OfflinePin,
                            contentDescription = "محمّل",
                            tint = SuccessGreen,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "${track.reciterOrSourceAr} • ${track.subtitleAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onDownload != null) {
                if (downloadPct != null) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { downloadPct / 100f },
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                } else {
                    IconButton(onClick = onDownload) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                            contentDescription = "تحميل بدون إنترنت",
                            tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
