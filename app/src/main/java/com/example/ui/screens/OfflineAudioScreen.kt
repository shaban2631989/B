package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import com.example.data.content.LecturesRepository
import com.example.data.content.MuezzinCatalog
import com.example.data.content.ScholarArchiveLoader
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.UserPreferences
import com.example.data.quran.QuranIndex
import com.example.data.quran.toArabicDigits
import com.example.ui.components.FocusAwareCard
import com.example.ui.theme.SuccessGreen
import kotlinx.coroutines.launch

@Composable
fun LibraryOfflineAudioScreen(
    prefs: UserPreferences,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    onSelectReciter: (String) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onSaveOfflineLectureAudio: (String, String, String, String, String, (String) -> Unit) -> Unit,
    onExportToPhone: (DownloadedAudioEntity, (String) -> Unit) -> Unit,
    onDeleteDownloaded: (DownloadedAudioEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedSection by remember { mutableIntStateOf(0) }
    val sections = listOf(
        "الكل والرقية والأدعية",
        "تلاوات القرآن",
        "محاضرات وخطب المشايخ",
        "المحفوظات على الهاتف (${downloadedAudio.size.toArabicDigits()})"
    )
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var scholarTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var adhanTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        val loadedLectures = buildList {
            for (scholar in LecturesRepository.scholars.filter { it.archiveCollectionId != null }.take(4)) {
                addAll(ScholarArchiveLoader.fetchScholarAudioTracks(scholar).take(4))
            }
        }
        scholarTracks = loadedLectures

        val loadedAdhan = buildList {
            for (voice in MuezzinCatalog.allVoices(prefs.customMuezzinVoices).filter { it.rawResId != null || it.localFilePath != null || it.archiveCollectionId != null }) {
                MuezzinCatalog.resolveAdhanTrack(voice, context.packageName)?.let { add(it) }
            }
        }
        adhanTracks = loadedAdhan
    }

    val downloadedIds = remember(downloadedAudio) { downloadedAudio.map { it.trackId }.toSet() }
    val reciter = remember(prefs.selectedReciterId) { AudioCatalog.reciterById(prefs.selectedReciterId) }
    val curatedDownloadable = remember { AudioCatalog.curatedLibrary.filter { !it.isLiveRadio } }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "تحميل صوتيات المكتبة",
            subtitleAr = "احفظ التلاوات والرقية والمحاضرات للاستماع بدون إنترنت",
            onBack = onBack
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections.size) { idx ->
                FilterChip(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    label = { Text(sections[idx]) },
                    modifier = Modifier.testTag("offline_audio_tab_$idx")
                )
            }
        }

        statusBanner?.let { msg ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedSection) {
                0 -> {
                    item {
                        Button(
                            onClick = {
                                val batch = curatedDownloadable + adhanTracks
                                onDownloadAllTracks(batch)
                                statusBanner = "بدأ تحميل ${batch.size.toArabicDigits()} ملفاً صوتياً من المكتبة."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("download_all_library_audio_btn")
                        ) {
                            Icon(Icons.Rounded.DownloadForOffline, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("تحميل كل الرقى والأدعية والأذان بدون إنترنت")
                        }
                    }

                    items(curatedDownloadable, key = { it.id }) { track ->
                        DownloadableAudioCard(
                            track = track,
                            isDownloaded = downloadedIds.contains(track.id),
                            downloadPct = downloadProgress[track.id],
                            onPlay = { onPlayTrack(track, curatedDownloadable) },
                            onDownload = { onDownloadTrack(track) }
                        )
                    }

                    if (adhanTracks.isNotEmpty()) {
                        item {
                            Text(
                                "أصوات الأذان والمؤذنين",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        items(adhanTracks, key = { it.id }) { track ->
                            DownloadableAudioCard(
                                track = track,
                                isDownloaded = downloadedIds.contains(track.id),
                                downloadPct = downloadProgress[track.id],
                                onPlay = { onPlayTrack(track, adhanTracks) },
                                onDownload = { onDownloadTrack(track) }
                            )
                        }
                    }
                }

                1 -> {
                    item {
                        Text("اختر القارئ لتحميل السور:", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AudioCatalog.reciters, key = { it.id }) { r ->
                                FilterChip(
                                    selected = r.id == reciter.id,
                                    onClick = { onSelectReciter(r.id) },
                                    label = { Text(r.nameAr) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val shortSurahs = remember(reciter.id) {
                            (listOf(1, 18, 36, 55, 67) + (78..114)).distinct()
                                .map { AudioCatalog.surahTrack(reciter, it) }
                        }
                        OutlinedButton(
                            onClick = {
                                onDownloadAllTracks(shortSurahs)
                                statusBanner = "بدأ تحميل السور المختارة وجزء عم بصوت ${reciter.nameAr}."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DownloadForOffline, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تحميل جزء عم والسور المباركة (${reciter.nameAr})")
                        }
                    }
                    val allSurahTracks = QuranIndex.surahs.map { AudioCatalog.surahTrack(reciter, it.number) }
                    items(allSurahTracks, key = { it.id }) { track ->
                        DownloadableAudioCard(
                            track = track,
                            isDownloaded = downloadedIds.contains(track.id),
                            downloadPct = downloadProgress[track.id],
                            onPlay = { onPlayTrack(track, allSurahTracks) },
                            onDownload = { onDownloadTrack(track) }
                        )
                    }
                }

                2 -> {
                    if (scholarTracks.isNotEmpty()) {
                        item {
                            Button(
                                onClick = {
                                    onDownloadAllTracks(scholarTracks)
                                    statusBanner = "بدأ تحميل محاضرات المشايخ الصوتية."
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.DownloadForOffline, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("تحميل جميع المحاضرات الصوتية (${scholarTracks.size.toArabicDigits()})")
                            }
                        }
                        items(scholarTracks, key = { it.id }) { track ->
                            DownloadableAudioCard(
                                track = track,
                                isDownloaded = downloadedIds.contains(track.id),
                                downloadPct = downloadProgress[track.id],
                                onPlay = { onPlayTrack(track, scholarTracks) },
                                onDownload = { onDownloadTrack(track) }
                            )
                        }
                    }

                    item {
                        Text(
                            "حفظ الدروس والخطب صوتياً دون إنترنت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    items(LecturesRepository.lectures, key = { "lec_dl_${it.id}" }) { lecture ->
                        val offlineId = "lecture_tts_${lecture.id}"
                        val isSaved = downloadedIds.contains(offlineId)
                        val pct = downloadProgress[offlineId]
                        FocusAwareCard(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lecture.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${lecture.scholarNameAr} • ${lecture.durationAr}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (pct != null) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                                } else {
                                    IconButton(onClick = {
                                        onSaveOfflineLectureAudio(
                                            offlineId,
                                            lecture.titleAr,
                                            lecture.scholarNameAr,
                                            AudioCategory.LECTURES.titleAr,
                                            "${lecture.titleAr}. ${lecture.scholarNameAr}. ${lecture.fullTextAr}"
                                        ) { msg -> statusBanner = msg }
                                    }) {
                                        Icon(
                                            if (isSaved) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                            contentDescription = "حفظ المحاضرة صوتياً",
                                            tint = if (isSaved) SuccessGreen else MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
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
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        Icons.Rounded.OfflinePin,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("لا توجد صوتيات محمّلة بعد", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "اختر أي تلاوة أو رقية أو محاضرة لتحميلها والاستماع إليها بدون إنترنت أو حفظها في مجلد التنزيلات.",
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
                                subtitleAr = "${entity.category} • بدون إنترنت",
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
                                    Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = SuccessGreen)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entity.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${entity.reciterAr} • ${entity.category}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { onPlayTrack(track, offlineQueue) }) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        scope.launch {
                                            onExportToPhone(entity) { msg -> statusBanner = msg }
                                        }
                                    }) {
                                        Icon(
                                            Icons.Rounded.SaveAlt,
                                            contentDescription = "حفظ في مجلد تنزيلات الهاتف",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteDownloaded(entity) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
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
private fun DownloadableAudioCard(
    track: AudioTrack,
    isDownloaded: Boolean,
    downloadPct: Int?,
    onPlay: () -> Unit,
    onDownload: () -> Unit
) {
    FocusAwareCard(
        onClick = onPlay,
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
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    track.titleAr,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    if (isDownloaded) "محمّل • متاح بدون إنترنت" else "${track.reciterOrSourceAr} • ${track.subtitleAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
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
                        contentDescription = "تحميل للهاتف بدون إنترنت",
                        tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
