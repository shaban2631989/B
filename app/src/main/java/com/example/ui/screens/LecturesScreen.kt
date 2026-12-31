package com.example.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import com.example.data.content.LecturesRepository
import com.example.data.content.Scholar
import com.example.data.content.ScholarArchiveLoader
import com.example.data.content.SermonLecture
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.ui.components.FocusAwareCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SuccessGreen
import java.util.Locale

@Composable
fun LecturesScreen(
    bookmarks: List<BookmarkEntity>,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    fontSizeSp: Float,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onSaveOfflineLectureAudio: (String, String, String, String, String, (String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    var selectedScholarId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf("الكل") }
    var searchQuery by remember { mutableStateOf("") }
    var selectedLecture by remember { mutableStateOf<SermonLecture?>(null) }

    var archiveTracks by remember { mutableStateOf<List<AudioTrack>>(emptyList()) }
    var isLoadingArchive by remember { mutableStateOf(false) }

    val selectedScholar = remember(selectedScholarId) {
        selectedScholarId?.let { LecturesRepository.scholarById(it) }
    }

    LaunchedEffect(selectedScholarId) {
        val scholar = selectedScholar
        if (scholar?.archiveCollectionId != null) {
            isLoadingArchive = true
            archiveTracks = ScholarArchiveLoader.fetchScholarAudioTracks(scholar)
            isLoadingArchive = false
        } else {
            archiveTracks = emptyList()
            isLoadingArchive = false
        }
    }

    if (selectedLecture != null) {
        val lecture = selectedLecture!!
        BackHandler { selectedLecture = null }
        LectureReaderView(
            lecture = lecture,
            scholar = LecturesRepository.scholarById(lecture.scholarId),
            isBookmarked = bookmarks.any { it.id == "lecture_${lecture.id}" },
            fontSizeSp = fontSizeSp,
            onToggleBookmark = {
                onToggleBookmark(
                    "lecture_${lecture.id}",
                    "lecture",
                    lecture.titleAr,
                    lecture.scholarNameAr
                )
            },
            onPlayScholarStream = { scholar ->
                val url = scholar.fallbackRadioUrl
                if (url != null) {
                    val track = AudioTrack(
                        id = "radio_scholar_${scholar.id}",
                        titleAr = "دروس ومحاضرات ${scholar.nameAr}",
                        subtitleAr = scholar.specialtyAr,
                        reciterOrSourceAr = scholar.nameAr,
                        category = AudioCategory.LECTURES,
                        streamUrl = url,
                        isLiveRadio = true
                    )
                    onPlayTrack(track, listOf(track))
                }
            },
            isSavedOffline = downloadedAudio.any { it.trackId == "lecture_tts_${lecture.id}" },
            isDownloadingOffline = downloadProgress.containsKey("lecture_tts_${lecture.id}"),
            onSaveOffline = { onResult ->
                onSaveOfflineLectureAudio(
                    "lecture_tts_${lecture.id}",
                    lecture.titleAr,
                    lecture.scholarNameAr,
                    "المحاضرات والخطب",
                    "${lecture.titleAr}. ${lecture.scholarNameAr}. ${lecture.fullTextAr}",
                    onResult
                )
            },
            onBack = { selectedLecture = null }
        )
        return
    }

    val filteredLectures = remember(selectedScholarId, selectedCategory, searchQuery) {
        LecturesRepository.lecturesFor(selectedScholarId, selectedCategory, searchQuery)
    }
    val downloadedIds = remember(downloadedAudio) { downloadedAudio.map { it.trackId }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "محاضرات وخطب المشايخ",
            subtitleAr = "١٤ عالماً وداعية • خطب جمعة ودروس إيمانية",
            onBack = onBack
        )

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("ابحث باسم الشيخ، الخطبة، أو الموضوع...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("lectures_search_field")
        )

        Spacer(Modifier.height(8.dp))

        // Scholars filter row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedScholarId == null,
                    onClick = { selectedScholarId = null },
                    label = { Text("جميع المشايخ") },
                    modifier = Modifier.testTag("scholar_chip_all")
                )
            }
            items(LecturesRepository.scholars, key = { it.id }) { scholar ->
                FilterChip(
                    selected = selectedScholarId == scholar.id,
                    onClick = {
                        selectedScholarId = if (selectedScholarId == scholar.id) null else scholar.id
                    },
                    label = { Text(scholar.nameAr) },
                    modifier = Modifier.testTag("scholar_chip_${scholar.id}")
                )
            }
        }

        // Category filter row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LecturesRepository.categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val cols = if (maxWidth >= 760.dp) 2 else 1
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Selected Scholar Spotlight Card
                if (selectedScholar != null) {
                    item {
                        ScholarSpotlightCard(
                            scholar = selectedScholar,
                            isLoadingAudio = isLoadingArchive,
                            audioCount = archiveTracks.size,
                            onPlayStream = {
                                val firstTrack = archiveTracks.firstOrNull() ?: selectedScholar.fallbackRadioUrl?.let { url ->
                                    AudioTrack(
                                        id = "radio_scholar_${selectedScholar.id}",
                                        titleAr = "دروس ${selectedScholar.nameAr}",
                                        subtitleAr = selectedScholar.specialtyAr,
                                        reciterOrSourceAr = selectedScholar.nameAr,
                                        category = AudioCategory.LECTURES,
                                        streamUrl = url,
                                        isLiveRadio = true
                                    )
                                }
                                if (firstTrack != null) {
                                    onPlayTrack(firstTrack, archiveTracks.ifEmpty { listOf(firstTrack) })
                                }
                            }
                        )
                    }

                    if (archiveTracks.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "المكتبة الصوتية للشيخ (${archiveTracks.size} درس)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(onClick = { onDownloadAllTracks(archiveTracks) }) {
                                    Icon(Icons.Rounded.DownloadForOffline, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("تحميل الكل")
                                }
                            }
                        }
                        items(archiveTracks, key = { it.id }) { track ->
                            val isDownloaded = downloadedIds.contains(track.id)
                            val pct = downloadProgress[track.id]
                            FocusAwareCard(
                                onClick = { onPlayTrack(track, archiveTracks) },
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
                                            Icon(
                                                Icons.Rounded.GraphicEq,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            track.titleAr,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            if (isDownloaded) "محمّل • متاح بدون إنترنت" else track.subtitleAr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (pct != null) {
                                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                                            CircularProgressIndicator(
                                                progress = { pct / 100f },
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.5.dp
                                            )
                                        }
                                    } else {
                                        IconButton(onClick = { onDownloadTrack(track) }) {
                                            Icon(
                                                if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                                contentDescription = "تحميل المحاضرة",
                                                tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Lectures & Khutbahs List
                items(filteredLectures.chunked(cols)) { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { lecture ->
                            val isBookmarked = bookmarks.any { it.id == "lecture_${lecture.id}" }
                            FocusAwareCard(
                                onClick = { selectedLecture = lecture },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lecture_card_${lecture.id}")
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                lecture.categoryAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            lecture.durationAr,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = {
                                            onToggleBookmark(
                                                "lecture_${lecture.id}",
                                                "lecture",
                                                lecture.titleAr,
                                                lecture.scholarNameAr
                                            )
                                        }) {
                                            Icon(
                                                if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "حفظ المحاضرة",
                                                tint = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        lecture.titleAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        lecture.scholarNameAr,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        lecture.summaryAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }

                if (filteredLectures.isEmpty()) {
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
                                    Icons.Rounded.RecordVoiceOver,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("لا توجد محاضرات مطابقة لبحثك", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "جرّب اختيار جميع المشايخ أو تغيير كلمة البحث.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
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
private fun ScholarSpotlightCard(
    scholar: Scholar,
    isLoadingAudio: Boolean,
    audioCount: Int,
    onPlayStream: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(scholar.nameAr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        "${scholar.titleAr} • ${scholar.countryAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(scholar.bioAr, style = MaterialTheme.typography.bodyMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(onClick = onPlayStream) {
                    Icon(Icons.Rounded.Radio, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (audioCount > 0) "تشغيل الصوتيات ($audioCount)" else "استماع لإذاعة العلم")
                }
                if (isLoadingAudio) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                }
            }
        }
    }
}

@Composable
private fun LectureReaderView(
    lecture: SermonLecture,
    scholar: Scholar?,
    isBookmarked: Boolean,
    fontSizeSp: Float,
    onToggleBookmark: () -> Unit,
    onPlayScholarStream: (Scholar) -> Unit,
    isSavedOffline: Boolean,
    isDownloadingOffline: Boolean,
    onSaveOffline: ((String) -> Unit) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var offlineSaveMsg by remember { mutableStateOf<String?>(null) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = engine?.setLanguage(Locale.forLanguageTag("ar"))
                ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) { isSpeaking = true }
            override fun onDone(utteranceId: String?) { isSpeaking = false }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) { isSpeaking = false }
        })
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = lecture.titleAr,
            subtitleAr = "${lecture.scholarNameAr} • ${lecture.categoryAr}",
            onBack = {
                tts.stop()
                onBack()
            },
            trailing = {
                IconButton(onClick = onToggleBookmark) {
                    Icon(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "حفظ المحاضرة",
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = {
                            if (isSpeaking) {
                                tts.stop()
                                isSpeaking = false
                            } else {
                                val textToSpeak = "${lecture.titleAr}. ${lecture.scholarNameAr}. ${lecture.fullTextAr}"
                                tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, lecture.id)
                                isSpeaking = true
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSpeaking) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("lecture_tts_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (isSpeaking) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSpeaking) "إيقاف القراءة الصوتية"
                                else if (ttsReady) "قراءة صوتية بدون إنترنت"
                                else "استماع بالنص الصوتي",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSpeaking) MaterialTheme.colorScheme.onErrorContainer
                                else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }

                    if (scholar?.fallbackRadioUrl != null) {
                        OutlinedButton(onClick = { onPlayScholarStream(scholar) }) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("إذاعة الدروس")
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { onSaveOffline { msg -> offlineSaveMsg = msg } },
                    enabled = !isDownloadingOffline,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isDownloadingOffline) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            if (isSavedOffline) Icons.Rounded.OfflinePin else Icons.Rounded.DownloadForOffline,
                            contentDescription = null,
                            tint = if (isSavedOffline) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (isSavedOffline) "تم الحفظ في الصوتيات دون إنترنت"
                        else "حفظ المحاضرة كملف صوتي دون إنترنت"
                    )
                }
                offlineSaveMsg?.let { msg ->
                    Spacer(Modifier.height(4.dp))
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Text(
                        "${lecture.durationAr} • ${lecture.referenceAr}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            item {
                Text(
                    text = lecture.fullTextAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = fontSizeSp.coerceAtMost(24f).sp,
                    lineHeight = (fontSizeSp.coerceAtMost(24f) * 1.85f).sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "أبرز الفوائد والمحاور",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        lecture.keyPointsAr.forEach { pt ->
                            Text("• $pt", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}
