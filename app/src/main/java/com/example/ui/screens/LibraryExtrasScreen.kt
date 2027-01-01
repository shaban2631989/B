package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioCatalog
import com.example.data.audio.AudioCategory
import com.example.data.audio.AudioTrack
import com.example.data.content.AdhkarRepository
import com.example.data.content.HisnRepository
import com.example.data.content.MuezzinCatalog
import com.example.data.content.RuqyahRepository
import com.example.data.local.BookmarkEntity
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.UserPreferences
import com.example.data.prayer.CalculationMethod
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.IslamicCities
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.prayer.PrayerType
import com.example.data.quran.toArabicDigits
import com.example.ui.LibraryDestination
import com.example.ui.components.FocusAwareCard
import com.example.ui.components.MapLocationPickerDialog
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SuccessGreen

@Composable
fun HisnScreen(
    bookmarks: List<BookmarkEntity>,
    fontSizeSp: Float,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("الكل") }
    val filtered = remember(selectedCategory) {
        if (selectedCategory == "الكل") HisnRepository.duas
        else HisnRepository.duas.filter { it.categoryAr == selectedCategory }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "حصن المسلم",
            subtitleAr = "أذكار وأدعية صحيحة من الكتاب والسنة",
            onBack = onBack
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(HisnRepository.categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = cat },
                    label = { Text(cat) }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { dua ->
                val isBookmarked = bookmarks.any { it.id == "hisn_${dua.id}" }
                FocusAwareCard(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(dua.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(dua.categoryAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                onToggleBookmark("hisn_${dua.id}", "hisn", dua.titleAr, dua.referenceAr)
                            }) {
                                Icon(
                                    if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "حفظ الدعاء",
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = dua.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = fontSizeSp.coerceAtMost(24f).sp,
                            lineHeight = (fontSizeSp.coerceAtMost(24f) * 1.75f).sp
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(dua.referenceAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}

@Composable
fun RuqyahScreen(
    fontSizeSp: Float,
    downloadedAudio: List<DownloadedAudioEntity>,
    downloadProgress: Map<String, Int>,
    onPlayTrack: (AudioTrack, List<AudioTrack>) -> Unit,
    onDownloadTrack: (AudioTrack) -> Unit,
    onDownloadAllTracks: (List<AudioTrack>) -> Unit,
    onBack: () -> Unit
) {
    val progress = remember { mutableStateMapOf<String, Int>() }
    val haptics = LocalHapticFeedback.current
    val ruqyahTracks = remember { AudioCatalog.curatedLibrary.filter { it.category == AudioCategory.RUQYAH } }
    val downloadedIds = remember(downloadedAudio) { downloadedAudio.map { it.trackId }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "الرقية الشرعية",
            subtitleAr = "القرآن والسنة للشفاء والتحصين",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { progress.clear() }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "إعادة تعيين")
                }
            }
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                FocusAwareCard(
                    onClick = {
                        if (ruqyahTracks.isNotEmpty()) onPlayTrack(ruqyahTracks.first(), ruqyahTracks)
                    },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("تشغيل الرقية الشرعية الصوتية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("استمع لسور التحصين كاملة أو حمّلها بدون إنترنت", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        OutlinedButton(
                            onClick = { onDownloadAllTracks(ruqyahTracks) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.DownloadForOffline, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("تحميل كل الرقى الصوتية للهاتف بدون إنترنت")
                        }
                    }
                }
            }

            items(ruqyahTracks, key = { "rq_track_${it.id}" }) { track ->
                val isDownloaded = downloadedIds.contains(track.id)
                val pct = downloadProgress[track.id]
                FocusAwareCard(
                    onClick = { onPlayTrack(track, ruqyahTracks) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                if (isDownloaded) "محمّل • متاح بدون إنترنت" else track.reciterOrSourceAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (pct != null) {
                            CircularProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            IconButton(onClick = { onDownloadTrack(track) }) {
                                Icon(
                                    if (isDownloaded) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                                    contentDescription = "تحميل الرقية بدون إنترنت",
                                    tint = if (isDownloaded) SuccessGreen else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            items(RuqyahRepository.items, key = { it.id }) { item ->
                val count = progress[item.id] ?: 0
                val done = count >= item.repeatCount
                FocusAwareCard(
                    onClick = {
                        if (!done) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            progress[item.id] = count + 1
                        }
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.surfaceContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(item.sectionAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Text(item.titleAr, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = item.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = fontSizeSp.coerceAtMost(24f).sp,
                            lineHeight = (fontSizeSp.coerceAtMost(24f) * 1.75f).sp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(item.noteAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "التكرار: ${count.toArabicDigits()} / ${item.repeatCount.toArabicDigits()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (done) SuccessGreen else MaterialTheme.colorScheme.primary
                            )
                            if (done) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "مكتمل", tint = SuccessGreen)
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
fun TasbihScreen(
    totalSaved: Int,
    onIncrementTotal: () -> Unit,
    onBack: () -> Unit
) {
    var selectedIdx by remember { mutableIntStateOf(0) }
    val (phrase, target) = AdhkarRepository.tasbihPresets[selectedIdx]
    var currentCount by remember { mutableIntStateOf(0) }
    val haptics = LocalHapticFeedback.current
    val animatedProgress by animateFloatAsState(
        targetValue = (currentCount.toFloat() / target).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 350f),
        label = "tasbih_ring"
    )
    val ringColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SubScreenTopBar(
            titleAr = "المسبحة الإلكترونية",
            subtitleAr = "إجمالي تسبيحك المحفوظ: ${totalSaved.toArabicDigits()}",
            onBack = onBack,
            trailing = {
                IconButton(onClick = { currentCount = 0 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "تصفير العداد")
                }
            }
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AdhkarRepository.tasbihPresets.size) { i ->
                FilterChip(
                    selected = i == selectedIdx,
                    onClick = {
                        selectedIdx = i
                        currentCount = 0
                    },
                    label = { Text(AdhkarRepository.tasbihPresets[i].first) }
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = phrase,
            fontFamily = AmiriFontFamily,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .clickable {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    currentCount += 1
                    onIncrementTotal()
                }
                .testTag("tasbih_tap_circle"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = currentCount.toArabicDigits(),
                    style = MaterialTheme.typography.displayLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "الهدف: ${target.toArabicDigits()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "اضغط في أي مكان داخل الحلقة للتسبيح",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.weight(1.4f))
    }
}

@Composable
fun PrayerTimesDetailScreen(
    schedule: DailyPrayerSchedule,
    prefs: UserPreferences,
    onSelectCity: (String) -> Unit,
    onSaveCustomMapLocation: (Double, Double, String, String) -> Unit = { _, _, _, _ -> },
    onSelectMethod: (String) -> Unit,
    onSetSinglePrayerNotify: (String, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String) -> Unit,
    onImportCustomMuezzinAudio: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onRemoveCustomMuezzinVoice: (String) -> Unit = {},
    onOpenMuezzinSettings: () -> Unit,
    onBack: () -> Unit
) {
    var showMapPicker by remember { mutableStateOf(false) }
    var muezzinStatus by remember { mutableStateOf<String?>(null) }
    val muezzinPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomMuezzinAudio(uri) { msg -> muezzinStatus = msg }
        }
    }
    if (showMapPicker) {
        MapLocationPickerDialog(
            initialLatitude = schedule.city.latitude,
            initialLongitude = schedule.city.longitude,
            initialName = if (prefs.useCustomLocation) prefs.customLocationName else schedule.city.nameAr,
            onDismiss = { showMapPicker = false },
            onSaveLocation = { lat, lon, name, tz ->
                onSaveCustomMapLocation(lat, lon, name, tz)
            }
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "المؤذن ومواقيت الصلاة",
            subtitleAr = "${schedule.city.nameAr} • ${schedule.method.nameAr}",
            onBack = onBack,
            trailing = {
                IconButton(onClick = onOpenMuezzinSettings) {
                    Icon(Icons.Rounded.Settings, contentDescription = "إعدادات المؤذن والإشعارات")
                }
            }
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("الصلاة القادمة", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                        Text(
                            "${schedule.nextPrayer.type.nameAr} — ${schedule.nextPrayer.formattedArabic()}",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            "متبقي ${PrayerTimeCalculator.formatCountdown(schedule.remainingMillis)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        )
                    }
                }
            }

            item {
                val allMuezzins = remember(prefs.customMuezzinVoices) {
                    MuezzinCatalog.allVoices(prefs.customMuezzinVoices)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "صوت المؤذن (${allMuezzins.size.toArabicDigits()} أصوات):",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedButton(onClick = { muezzinPicker.launch(arrayOf("audio/*")) }) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("إضافة أذان")
                    }
                }
                muezzinStatus?.let { msg ->
                    Spacer(Modifier.height(4.dp))
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allMuezzins, key = { it.id }) { voice ->
                        FilterChip(
                            selected = voice.id == prefs.selectedMuezzinId,
                            onClick = { onSelectMuezzin(voice.id) },
                            leadingIcon = {
                                AsyncImage(
                                    model = voice.avatarDrawable,
                                    contentDescription = voice.nameAr,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                )
                            },
                            label = { Text(voice.nameAr) }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                FocusAwareCard(
                    onClick = { onPreviewMuezzin(prefs.selectedMuezzinId) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val activeMuezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId, prefs.customMuezzinVoices)
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = activeMuezzin.avatarDrawable,
                            contentDescription = activeMuezzin.nameAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("سماع صوت المؤذن المختار", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(activeMuezzin.nameAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (activeMuezzin.isCustomImported) {
                            IconButton(onClick = { onRemoveCustomMuezzinVoice(activeMuezzin.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الأذان المضاف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("اختر المدينة أو حدد على الخريطة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { showMapPicker = true }) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("الخريطة")
                    }
                }
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IslamicCities.all, key = { it.id }) { city ->
                        FilterChip(
                            selected = !prefs.useCustomLocation && city.id == prefs.selectedCityId,
                            onClick = { onSelectCity(city.id) },
                            label = { Text(city.nameAr) }
                        )
                    }
                }
            }

            items(schedule.entries, key = { it.type.key }) { entry ->
                val isNext = entry.type == schedule.nextPrayer.type
                val notifyEnabled = when (entry.type) {
                    PrayerType.FAJR -> prefs.fajrNotify
                    PrayerType.DHUHR -> prefs.dhuhrNotify
                    PrayerType.ASR -> prefs.asrNotify
                    PrayerType.MAGHRIB -> prefs.maghribNotify
                    PrayerType.ISHA -> prefs.ishaNotify
                    PrayerType.SUNRISE -> false
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isNext) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                entry.type.nameAr,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                entry.formattedArabic(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (entry.type != PrayerType.SUNRISE) {
                            Switch(
                                checked = notifyEnabled,
                                onCheckedChange = { onSetSinglePrayerNotify(entry.type.key, it) }
                            )
                        }
                    }
                }
            }

            item {
                Text("طريقة الحساب:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CalculationMethod.entries) { method ->
                        FilterChip(
                            selected = method.id == prefs.selectedMethodId,
                            onClick = { onSelectMethod(method.id) },
                            label = { Text(method.nameAr) }
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(92.dp)) }
        }
    }
}

@Composable
fun BookmarksScreen(
    bookmarks: List<BookmarkEntity>,
    onOpenSurah: (Int) -> Unit,
    onOpenDestination: (LibraryDestination) -> Unit,
    onRemoveBookmark: (BookmarkEntity) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            titleAr = "المحفوظات والمفضلة",
            subtitleAr = "${bookmarks.size} عنصر محفوظ",
            onBack = onBack
        )
        if (bookmarks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f), modifier = Modifier.size(56.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("لا توجد محفوظات بعد", style = MaterialTheme.typography.titleMedium)
                    Text("احفظ السور والأحاديث والقصص للرجوع إليها سريعاً", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(bookmarks, key = { it.id }) { bm ->
                    FocusAwareCard(
                        onClick = {
                            when (bm.category) {
                                "quran" -> bm.id.removePrefix("surah_").toIntOrNull()?.let(onOpenSurah)
                                "hadith" -> onOpenDestination(LibraryDestination.Nawawi)
                                "story" -> onOpenDestination(LibraryDestination.Stories)
                                "hisn" -> onOpenDestination(LibraryDestination.Hisn)
                                "lecture" -> onOpenDestination(LibraryDestination.Lectures)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bm.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(bm.subtitleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { onRemoveBookmark(bm) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف من المحفوظات", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(92.dp)) }
            }
        }
    }
}
