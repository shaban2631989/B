package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioEqPreset
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.AudioTrack
import com.example.data.audio.IptvSource
import com.example.data.audio.M3uPlaylistParser
import com.example.data.audio.MediaCatalog
import com.example.data.audio.VideoChannelCategory
import com.example.data.audio.VideoItem
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.quran.toArabicDigits
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.ProAudioPlayerPanel
import com.example.ui.components.ProVideoPlayerStage
import com.example.ui.components.ReorderItemControlsRow
import com.example.ui.theme.LiveRed
import com.example.ui.theme.SuccessGreen

@Composable
fun MediaPlayerScreen(
    selectedSubTab: Int,
    onSelectSubTab: (Int) -> Unit,
    activeVideo: VideoItem?,
    videoChannels: List<VideoItem>,
    isSyncingChannels: Boolean,
    localVideos: List<VideoItem>,
    onSelectVideo: (VideoItem) -> Unit,
    onPrevChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onSyncChannels: () -> Unit,
    onPickLocalVideos: (List<Uri>) -> Unit,
    onAddCustomVideoUrl: (String, String) -> Unit,
    isImportingIptv: Boolean = false,
    iptvImportStatus: String? = null,
    onDismissIptvStatus: () -> Unit = {},
    onImportIptvFile: (Uri, String?) -> Unit = { _, _ -> },
    onImportIptvUrl: (String, String?) -> Unit = { _, _ -> },
    onAddXtreamIptv: (String, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onRefreshIptvSource: (String) -> Unit = {},
    onRefreshAllIptvSources: () -> Unit = {},
    onRemoveIptvSource: (String) -> Unit = {},
    onSetIptvAutoRefresh: (Boolean, Int) -> Unit = { _, _ -> },
    onImportIptvRawText: (String, String?) -> Unit = { _, _ -> },
    onRemoveImportedIptv: (String) -> Unit = {},
    onClearImportedIptv: () -> Unit = {},
    localMp3Playlist: List<AudioTrack>,
    downloadedAudio: List<DownloadedAudioEntity>,
    playerState: AudioPlayerState,
    onPickLocalMp3s: (List<Uri>) -> Unit,
    onRemoveLocalMp3: (String) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onToggleAudioPlayPause: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onAudioNext: () -> Unit,
    onAudioPrev: () -> Unit,
    onSkipForward10s: () -> Unit,
    onSkipBackward10s: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSetAudioSpeed: (Float) -> Unit,
    onSetAudioVolume: (Float) -> Unit,
    onMarkAbLoopA: () -> Unit,
    onMarkAbLoopB: () -> Unit,
    onClearAbLoop: () -> Unit,
    onSelectEqPreset: (AudioEqPreset) -> Unit,
    onSetEqBand: (Int, Int) -> Unit,
    onSelectSleepTimer: (Int?) -> Unit,
    prefs: UserPreferences = UserPreferences(),
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {},
    onMoveLocalMp3: (String, Int) -> Unit = { _, _ -> }
) {
    var pendingIptvLabel by remember { mutableStateOf("") }
    var showIptvImportDialog by remember { mutableStateOf(false) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onPickLocalVideos(uris)
    }

    val iptvFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportIptvFile(uri, pendingIptvLabel.takeIf { it.isNotBlank() })
            showIptvImportDialog = false
            pendingIptvLabel = ""
        }
    }

    val mp3PickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onPickLocalMp3s(uris)
    }

    var showCustomUrlDialog by remember { mutableStateOf(false) }
    var channelQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VideoChannelCategory.ALL) }
    var mp3Query by remember { mutableStateOf("") }
    var isEditMode by remember { mutableStateOf(false) }

    val orderedChannels = remember(videoChannels, prefs.pageLayout.videoOrder) {
        PageLayoutSerializer.applyStringOrder(
            items = videoChannels,
            savedOrder = prefs.pageLayout.videoOrder,
            keyOf = { it.id }
        )
    }
    val filteredChannels = remember(
        channelQuery, selectedCategory, orderedChannels, isEditMode,
        prefs.pageLayout.hiddenVideoIds, prefs.pageLayout.customLabels
    ) {
        val q = channelQuery.trim()
        orderedChannels.filter { item ->
            val visibleOk = isEditMode || !prefs.pageLayout.hiddenVideoIds.contains(item.id)
            val catOk = selectedCategory == VideoChannelCategory.ALL || item.category == selectedCategory
            val customTitle = prefs.pageLayout.customLabels["video:${item.id}"]
            val qOk = q.isEmpty() ||
                item.titleAr.contains(q, ignoreCase = true) ||
                (customTitle?.contains(q, ignoreCase = true) == true) ||
                item.subtitleAr.contains(q, ignoreCase = true) ||
                item.sourceAr.contains(q, ignoreCase = true)
            visibleOk && catOk && qOk
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Pro Media Header + Mode Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "مشغل الفيديو و MP3 الاحترافي",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${videoChannels.size.toArabicDigits()} قناة إسلامية وقرآنية • أدوات تحكم متقدمة",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            PageEditToggleButton(
                                isEditing = isEditMode,
                                onToggle = { isEditMode = !isEditMode },
                                tag = "media_edit_toggle"
                            )
                        }

                        Spacer(Modifier.size(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = selectedSubTab == 0,
                                onClick = { onSelectSubTab(0) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.SmartDisplay, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text("مشغل الفيديو والقنوات") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("media_tab_video")
                            )
                            FilterChip(
                                selected = selectedSubTab == 1,
                                onClick = { onSelectSubTab(1) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                },
                                label = { Text("مشغل MP3 المتقدم") },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("media_tab_mp3")
                            )
                        }
                    }
                }
            }

            if (selectedSubTab == 0) {
                // PRO VIDEO PLAYER STAGE
                item {
                    val video = activeVideo ?: videoChannels.firstOrNull() ?: MediaCatalog.islamicVideoChannels.first()
                    val matchingAudio = remember(video.titleAr) {
                        AudioCatalog.worldRadioStations.firstOrNull {
                            it.track.titleAr.contains(video.titleAr.take(6), ignoreCase = true)
                        }?.track ?: AudioCatalog.radioStations.first()
                    }
                    ProVideoPlayerStage(
                        video = video,
                        isWide = isWide,
                        onPickVideo = { videoPickerLauncher.launch(arrayOf("video/*")) },
                        onPrevChannel = onPrevChannel,
                        onNextChannel = onNextChannel,
                        onSyncChannels = onSyncChannels,
                        isSyncingChannels = isSyncingChannels,
                        onListenAudioFallback = {
                            onPlayTrack(matchingAudio, AudioCatalog.radioStations)
                        },
                        allChannels = filteredChannels,
                        onSelectChannel = onSelectVideo,
                        onAddCustomUrl = { showCustomUrlDialog = true }
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { videoPickerLauncher.launch(arrayOf("video/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pick_local_video_btn")
                            ) {
                                Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("فتح فيديو / USB", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { showCustomUrlDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.AddLink, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("إضافة رابط بث", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        FilledTonalButton(
                            onClick = { showIptvImportDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("import_iptv_file_btn")
                        ) {
                            if (isImportingIptv) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                            } else {
                                Icon(Icons.Rounded.PlaylistAdd, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                            }
                            Text("إضافة IPTV / M3U أو حساب Xtream (تحديث ٢٤/٧)")
                        }

                        // Saved IPTV Sources & 24/7 Auto-Refresh Manager Card
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Sync,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                "تحديث القنوات و IPTV على مدار الساعة",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                if (prefs.iptvAutoRefreshEnabled)
                                                    "مفعّل تلقائياً كل ${prefs.iptvRefreshIntervalHours.toArabicDigits()} ساعات"
                                                else
                                                    "التحديث التلقائي متوقف",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = prefs.iptvAutoRefreshEnabled,
                                        onCheckedChange = { enabled ->
                                            onSetIptvAutoRefresh(enabled, prefs.iptvRefreshIntervalHours)
                                        },
                                        modifier = Modifier.testTag("iptv_auto_refresh_switch")
                                    )
                                }

                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(M3uPlaylistParser.refreshIntervalOptionsHours) { hours ->
                                        FilterChip(
                                            selected = prefs.iptvRefreshIntervalHours == hours,
                                            onClick = { onSetIptvAutoRefresh(true, hours) },
                                            label = {
                                                Text(
                                                    if (hours == 1) "كل ساعة"
                                                    else "كل ${hours.toArabicDigits()} س"
                                                )
                                            },
                                            modifier = Modifier.testTag("iptv_interval_$hours")
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = onRefreshAllIptvSources,
                                    enabled = !isImportingIptv && !isSyncingChannels,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("iptv_refresh_all_btn")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تحديث جميع القنوات ومصادر IPTV الآن")
                                }

                                if (prefs.iptvSources.isNotEmpty()) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Text(
                                        "مصادر IPTV المحفوظة (${prefs.iptvSources.size.toArabicDigits()}):",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    prefs.iptvSources.forEach { src ->
                                        IptvSourceRow(
                                            source = src,
                                            onRefresh = { onRefreshIptvSource(src.id) },
                                            onDelete = { onRemoveIptvSource(src.id) }
                                        )
                                    }
                                }
                            }
                        }

                        if (!iptvImportStatus.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = iptvImportStatus,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = onDismissIptvStatus) {
                                        Icon(
                                            Icons.Rounded.Close,
                                            contentDescription = "إغلاق التنبيه",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (localVideos.isNotEmpty()) {
                    item {
                        Text(
                            text = "فيديوهاتك المختارة (${localVideos.size.toArabicDigits()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(localVideos, key = { it.id + it.streamUrl }) { item ->
                        VideoListRow(
                            item = item,
                            isActive = activeVideo?.streamUrl == item.streamUrl,
                            onSelect = { onSelectVideo(item) }
                        )
                    }
                }

                // Channel Search + Category Filters
                item {
                    OutlinedTextField(
                        value = channelQuery,
                        onValueChange = { channelQuery = it },
                        placeholder = { Text("ابحث في القنوات (مصر قرآن، المجد، الناس، زاد، الرحمة...)") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("video_channel_search")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoChannelCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.titleAr) }
                            )
                        }
                    }
                }

                if (isEditMode) {
                    item {
                        PageEditModeBanner(
                            pageTitleAr = "القنوات والفيديو",
                            onReset = {
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(
                                        videoOrder = emptyList(),
                                        hiddenVideoIds = emptySet(),
                                        customLabels = cfg.customLabels.filterKeys { !it.startsWith("video:") }
                                    )
                                }
                            },
                            onDone = { isEditMode = false }
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "القنوات القرآنية والإسلامية (${filteredChannels.size.toArabicDigits()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        if (prefs.importedIptvChannels.isNotEmpty()) {
                            TextButton(
                                onClick = onClearImportedIptv,
                                modifier = Modifier.testTag("clear_iptv_channels_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "مسح IPTV (${prefs.importedIptvChannels.size.toArabicDigits()})",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                val allChannelKeys = orderedChannels.map { it.id }
                items(filteredChannels, key = { it.id }) { item ->
                    val isHidden = prefs.pageLayout.hiddenVideoIds.contains(item.id)
                    val displayTitle = prefs.pageLayout.customLabels["video:${item.id}"] ?: item.titleAr
                    val globalIdx = orderedChannels.indexOfFirst { it.id == item.id }
                    val displayItem = item.copy(
                        titleAr = displayTitle,
                        subtitleAr = if (isHidden) "مخفية حالياً" else item.subtitleAr
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        VideoListRow(
                            item = displayItem,
                            isActive = activeVideo?.id == item.id,
                            onSelect = { onSelectVideo(displayItem) },
                            onDeleteImported = if (item.isCustomImported) {
                                { onRemoveImportedIptv(item.id) }
                            } else null
                        )
                        if (isEditMode) {
                            ReorderItemControlsRow(
                                currentTitle = displayTitle,
                                canMoveUp = globalIdx > 0,
                                canMoveDown = globalIdx in 0 until orderedChannels.lastIndex,
                                isHidden = isHidden,
                                onMoveUp = {
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(videoOrder = PageLayoutSerializer.moveStringKey(allChannelKeys, item.id, -1))
                                    }
                                },
                                onMoveDown = {
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(videoOrder = PageLayoutSerializer.moveStringKey(allChannelKeys, item.id, 1))
                                    }
                                },
                                onToggleHidden = {
                                    onUpdatePageLayout { cfg ->
                                        val next = if (isHidden) cfg.hiddenVideoIds - item.id else cfg.hiddenVideoIds + item.id
                                        cfg.copy(hiddenVideoIds = next)
                                    }
                                },
                                onRename = { newName ->
                                    onUpdatePageLayout { cfg ->
                                        cfg.copy(customLabels = cfg.customLabels + ("video:${item.id}" to newName))
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                // PRO MP3 PLAYER DECK
                item {
                    ProAudioPlayerPanel(
                        playerState = playerState,
                        onTogglePlayPause = onToggleAudioPlayPause,
                        onNext = onAudioNext,
                        onPrev = onAudioPrev,
                        onSeek = onSeekAudio,
                        onSkipForward10s = onSkipForward10s,
                        onSkipBackward10s = onSkipBackward10s,
                        onToggleRepeat = onToggleRepeat,
                        onToggleShuffle = onToggleShuffle,
                        onSetSpeed = onSetAudioSpeed,
                        onSetVolume = onSetAudioVolume,
                        onMarkAbLoopA = onMarkAbLoopA,
                        onMarkAbLoopB = onMarkAbLoopB,
                        onClearAbLoop = onClearAbLoop,
                        onSelectEqPreset = onSelectEqPreset,
                        onSetEqBand = onSetEqBand,
                        onSelectSleepTimer = onSelectSleepTimer,
                        onPickMp3Files = { mp3PickerLauncher.launch(arrayOf("audio/*")) }
                    )
                }

                item {
                    OutlinedTextField(
                        value = mp3Query,
                        onValueChange = { mp3Query = it },
                        placeholder = { Text("ابحث في ملفات MP3 أو المحفوظات...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val filteredLocalMp3 = localMp3Playlist.filter {
                    mp3Query.isBlank() || it.titleAr.contains(mp3Query, ignoreCase = true)
                }
                item {
                    Text(
                        text = "ملفات MP3 من الجهاز / USB (${filteredLocalMp3.size.toArabicDigits()})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (filteredLocalMp3.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "اضغط «اختيار ملفات MP3 من الهاتف / USB» لإضافة الصوتيات والتحكم بسرعة التشغيل والمعادل الصوتي وتكرار A-B.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredLocalMp3, key = { it.id }) { track ->
                        val active = playerState.currentTrack?.id == track.id
                        val idxInAll = localMp3Playlist.indexOfFirst { it.id == track.id }
                        Column(modifier = Modifier.fillMaxWidth()) {
                            FocusAwareCard(
                                onClick = { onPlayTrack(track, filteredLocalMp3) },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    else MaterialTheme.colorScheme.surfaceContainer
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (active && playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(track.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(track.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onRemoveLocalMp3(track.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "إزالة من القائمة", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (isEditMode) {
                                ReorderItemControlsRow(
                                    currentTitle = track.titleAr,
                                    canMoveUp = idxInAll > 0,
                                    canMoveDown = idxInAll in 0 until localMp3Playlist.lastIndex,
                                    isHidden = false,
                                    onMoveUp = { onMoveLocalMp3(track.id, -1) },
                                    onMoveDown = { onMoveLocalMp3(track.id, 1) },
                                    onToggleHidden = { onRemoveLocalMp3(track.id) },
                                    onRename = null
                                )
                            }
                        }
                    }
                }

                val filteredOffline = downloadedAudio.filter {
                    mp3Query.isBlank() ||
                        it.titleAr.contains(mp3Query, ignoreCase = true) ||
                        it.reciterAr.contains(mp3Query, ignoreCase = true)
                }
                if (filteredOffline.isNotEmpty()) {
                    item {
                        Text(
                            text = "الصوتيات المحمّلة في التطبيق بدون إنترنت (${filteredOffline.size.toArabicDigits()})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val offlineQueue = filteredOffline.map { entity ->
                        AudioTrack(
                            id = entity.trackId,
                            titleAr = entity.titleAr,
                            subtitleAr = "${entity.category} • محفوظ محلياً",
                            reciterOrSourceAr = entity.reciterAr,
                            category = AudioCategory.QURAN,
                            streamUrl = entity.localFilePath,
                            isLiveRadio = false
                        )
                    }
                    items(offlineQueue, key = { it.id }) { track ->
                        val active = playerState.currentTrack?.id == track.id
                        FocusAwareCard(
                            onClick = { onPlayTrack(track, offlineQueue) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (active) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                else MaterialTheme.colorScheme.surfaceContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(26.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.reciterOrSourceAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onPlayTrack(track, offlineQueue) }) {
                                    Icon(
                                        imageVector = if (active && playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "تشغيل",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showIptvImportDialog) {
        var importMode by remember { mutableIntStateOf(1) } // 0 = File, 1 = URL, 2 = Xtream, 3 = Raw Text
        var iptvUrlInput by remember { mutableStateOf("") }
        var iptvRawText by remember { mutableStateOf("") }
        var xtreamServer by remember { mutableStateOf("") }
        var xtreamUser by remember { mutableStateOf("") }
        var xtreamPass by remember { mutableStateOf("") }
        var xtreamFormat by remember { mutableStateOf("m3u8") }
        AlertDialog(
            onDismissRequest = { showIptvImportDialog = false },
            title = { Text("إضافة IPTV أو ملف M3U") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = importMode == 1,
                                onClick = { importMode = 1 },
                                label = { Text("رابط M3U", maxLines = 1) },
                                modifier = Modifier.testTag("iptv_mode_url")
                            )
                        }
                        item {
                            FilterChip(
                                selected = importMode == 2,
                                onClick = { importMode = 2 },
                                label = { Text("حساب Xtream", maxLines = 1) },
                                modifier = Modifier.testTag("iptv_mode_xtream")
                            )
                        }
                        item {
                            FilterChip(
                                selected = importMode == 0,
                                onClick = { importMode = 0 },
                                label = { Text("ملف", maxLines = 1) },
                                modifier = Modifier.testTag("iptv_mode_file")
                            )
                        }
                        item {
                            FilterChip(
                                selected = importMode == 3,
                                onClick = { importMode = 3 },
                                label = { Text("نص M3U", maxLines = 1) },
                                modifier = Modifier.testTag("iptv_mode_text")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = pendingIptvLabel,
                        onValueChange = { pendingIptvLabel = it },
                        label = { Text("اسم القائمة أو الاشتراك (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    when (importMode) {
                        0 -> {
                            Text(
                                text = "يدعم ملفات .m3u و .m3u8 و .iptv و .txt و JSON من ذاكرة الهاتف أو USB.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = { iptvFileLauncher.launch(arrayOf("*/*")) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_pick_document_btn")
                            ) {
                                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("اختيار ملف M3U / IPTV من الجهاز")
                            }
                        }
                        1 -> {
                            OutlinedTextField(
                                value = iptvUrlInput,
                                onValueChange = { iptvUrlInput = it },
                                label = { Text("رابط قائمة القنوات (m3u / iptv)") },
                                placeholder = { Text("https://example.com/channels.m3u") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_url_input")
                            )
                            Text(
                                text = "يتم حفظ الرابط وتحديث قنواته تلقائياً على مدار الساعة.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        2 -> {
                            OutlinedTextField(
                                value = xtreamServer,
                                onValueChange = { xtreamServer = it },
                                label = { Text("عنوان الخادم (Server URL)") },
                                placeholder = { Text("http://server.com:8080") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_xtream_server")
                            )
                            OutlinedTextField(
                                value = xtreamUser,
                                onValueChange = { xtreamUser = it },
                                label = { Text("اسم المستخدم (Username)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_xtream_user")
                            )
                            OutlinedTextField(
                                value = xtreamPass,
                                onValueChange = { xtreamPass = it },
                                label = { Text("كلمة المرور (Password)") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_xtream_pass")
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = xtreamFormat == "m3u8",
                                    onClick = { xtreamFormat = "m3u8" },
                                    label = { Text("HLS (m3u8)") }
                                )
                                FilterChip(
                                    selected = xtreamFormat == "ts",
                                    onClick = { xtreamFormat = "ts" },
                                    label = { Text("MPEG-TS (ts)") }
                                )
                            }
                        }
                        else -> {
                            OutlinedTextField(
                                value = iptvRawText,
                                onValueChange = { iptvRawText = it },
                                label = { Text("ألصق محتوى ملف M3U أو روابط القنوات") },
                                placeholder = { Text("#EXTM3U\n#EXTINF:-1,اسم القناة\nhttps://...") },
                                minLines = 4,
                                maxLines = 7,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("iptv_raw_input")
                            )
                        }
                    }
                }
            },
            confirmButton = {
                when (importMode) {
                    1 -> {
                        val clean = iptvUrlInput.trim()
                        Button(
                            onClick = {
                                onImportIptvUrl(clean, pendingIptvLabel.takeIf { it.isNotBlank() })
                                showIptvImportDialog = false
                                pendingIptvLabel = ""
                            },
                            enabled = clean.startsWith("http://", ignoreCase = true) ||
                                clean.startsWith("https://", ignoreCase = true),
                            modifier = Modifier.testTag("iptv_confirm_url_btn")
                        ) {
                            Text("حفظ وتشغيل")
                        }
                    }
                    2 -> {
                        Button(
                            onClick = {
                                onAddXtreamIptv(
                                    pendingIptvLabel,
                                    xtreamServer,
                                    xtreamUser,
                                    xtreamPass,
                                    xtreamFormat
                                )
                                showIptvImportDialog = false
                                pendingIptvLabel = ""
                            },
                            enabled = xtreamServer.isNotBlank() && xtreamUser.isNotBlank() && xtreamPass.isNotBlank(),
                            modifier = Modifier.testTag("iptv_confirm_xtream_btn")
                        ) {
                            Text("اتصال وحفظ")
                        }
                    }
                    3 -> {
                        Button(
                            onClick = {
                                onImportIptvRawText(iptvRawText, pendingIptvLabel.takeIf { it.isNotBlank() })
                                showIptvImportDialog = false
                                pendingIptvLabel = ""
                            },
                            enabled = iptvRawText.isNotBlank(),
                            modifier = Modifier.testTag("iptv_confirm_text_btn")
                        ) {
                            Text("إضافة القنوات")
                        }
                    }
                    else -> Unit
                }
            },
            dismissButton = {
                TextButton(onClick = { showIptvImportDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    if (showCustomUrlDialog) {
        var titleInput by remember { mutableStateOf("") }
        var urlInput by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showCustomUrlDialog = false },
            title = { Text("إضافة رابط بث فيديو (HTTP / HTTPS)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("اسم القناة أو المقطع") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = urlInput,
                        onValueChange = { urlInput = it },
                        label = { Text("رابط الفيديو (m3u8 أو mp4 أو ts)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                val clean = urlInput.trim()
                Button(
                    onClick = {
                        onAddCustomVideoUrl(titleInput, clean)
                        showCustomUrlDialog = false
                    },
                    enabled = (clean.startsWith("https://", ignoreCase = true) ||
                        clean.startsWith("http://", ignoreCase = true)) && clean.length > 10
                ) {
                    Text("تشغيل")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomUrlDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun VideoListRow(
    item: VideoItem,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDeleteImported: (() -> Unit)? = null
) {
    FocusAwareCard(
        onClick = onSelect,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            else MaterialTheme.colorScheme.surfaceContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = if (item.isLive) LiveRed.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (item.isLive) Icons.Rounded.LiveTv else Icons.Rounded.SmartDisplay,
                        contentDescription = null,
                        tint = if (item.isLive) LiveRed else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.sourceAr} • ${item.subtitleAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (onDeleteImported != null) {
                IconButton(
                    onClick = onDeleteImported,
                    modifier = Modifier.testTag("delete_iptv_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف القناة المستوردة",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "تشغيل الفيديو",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun IptvSourceRow(
    source: IptvSource,
    onRefresh: () -> Unit,
    onDelete: () -> Unit
) {
    val updatedText = if (source.lastUpdatedAt > 0L) {
        val elapsedMin = ((System.currentTimeMillis() - source.lastUpdatedAt) / 60_000L).coerceAtLeast(0L)
        when {
            elapsedMin < 1L -> "محدّث الآن"
            elapsedMin < 60L -> "قبل ${elapsedMin.toInt().toArabicDigits()} د"
            else -> "قبل ${(elapsedMin / 60L).toInt().toArabicDigits()} س"
        }
    } else {
        "بانتظار التحديث"
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = source.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${source.type.titleAr} • ${source.channelCount.toArabicDigits()} قناة • $updatedText",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                source.lastError?.let { err ->
                    Text(
                        text = "تنبيه: $err",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                modifier = Modifier.testTag("refresh_iptv_source_${source.id}")
            ) {
                Icon(
                    Icons.Rounded.Refresh,
                    contentDescription = "تحديث المصدر",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_iptv_source_${source.id}")
            ) {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "حذف المصدر",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
