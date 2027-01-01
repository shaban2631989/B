package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.audio.AudioCatalog
import com.example.data.content.AdhanSoundMode
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.DhikrOverrideConfig
import com.example.data.content.MuezzinCatalog
import com.example.data.content.NotificationDisplayStyle
import com.example.data.content.ReligiousTickerCatalog
import com.example.data.content.SalawatCatalog
import com.example.data.content.SalawatFormulaOverride
import com.example.data.content.SalawatStartMode
import com.example.data.content.TickerContentType
import com.example.data.content.TickerPosition
import com.example.data.content.TickerShape
import com.example.data.content.TickerSize
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.prayer.IslamicCities
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.MushafTafsirCatalog
import com.example.data.quran.WordMeaningsStyle
import com.example.data.quran.toArabicDigits
import com.example.notifications.AdhanReminderReceiver
import com.example.ui.MainTab
import com.example.ui.components.AdhkarSettingsCard
import com.example.ui.components.MapLocationPickerDialog
import com.example.ui.components.MushafTafsirSettingsCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.PermissionsManagementCard
import com.example.ui.components.SalawatSettingsCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ReadingTheme
import java.util.Locale

private val defaultSettingsSectionOrder = listOf(
    "reciter_city",
    "muezzin",
    "notifications",
    "adhkar",
    "salawat",
    "ticker",
    "mushaf_tafsir",
    "theme",
    "font",
    "permissions",
    "layout_customize",
    "tv_info"
)

@Composable
private fun SettingsAccordionSection(
    sectionKey: String,
    titleAr: String,
    summaryAr: String,
    icon: ImageVector,
    avatarDrawable: Int? = null,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = onToggle,
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_accordion_$sectionKey")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (avatarDrawable != null) {
                        AsyncImage(
                            model = avatarDrawable,
                            contentDescription = titleAr,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleAr,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = summaryAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "إخفاء الخيارات" else "إظهار الخيارات",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    content()
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    adhanPreviewLoading: Boolean,
    onSetNightMode: (Boolean) -> Unit,
    onSetReadingTheme: (ReadingTheme) -> Unit,
    onAdjustFontSize: (Float) -> Unit,
    onSelectCity: (String) -> Unit,
    onSaveCustomMapLocation: (Double, Double, String, String) -> Unit = { _, _, _, _ -> },
    onSelectReciter: (String) -> Unit,
    onSetPrayerNotificationsEnabled: (Boolean) -> Unit,
    onSetSinglePrayerNotify: (String, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String) -> Unit,
    onImportCustomMuezzinAudio: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onRemoveCustomMuezzinVoice: (String) -> Unit = {},
    onSetAdhanSoundMode: (AdhanSoundMode) -> Unit,
    onSetPreAdhanMinutes: (Int) -> Unit,
    onSetAdhanDisplayStyle: (NotificationDisplayStyle) -> Unit,
    onSetShowAdhanDua: (Boolean) -> Unit,
    onSetAdhkarTime: (Boolean, Int, Int) -> Unit,
    onSetSalawatEnabled: (Boolean) -> Unit,
    onSetSalawatFormula: (String) -> Unit,
    onSetSalawatVoice: (String) -> Unit = {},
    onImportCustomSalawatAudio: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onRemoveCustomSalawatVoice: (String) -> Unit = {},
    onSetSalawatInterval: (Int) -> Unit,
    onSetSalawatSound: (Boolean) -> Unit,
    onSetSalawatVolume: (Float) -> Unit,
    onSetSalawatVoiceRepeatCount: (Int) -> Unit,
    onSetSalawatStartMode: (SalawatStartMode) -> Unit,
    onSetSalawatStartTime: (Int, Int) -> Unit,
    onSetSalawatEndTime: (Int, Int) -> Unit,
    onSetSalawatPosition: (TickerPosition) -> Unit,
    onUpsertSalawatOverride: (SalawatFormulaOverride) -> Unit,
    onRemoveSalawatOverride: (String) -> Unit,
    onPreviewSalawatVoice: (String?) -> Unit,
    onSaveSalawatOfflineAudio: (String, (String) -> Unit) -> Unit,
    onTriggerSalawatNow: () -> Unit,
    onSetTickerEnabled: (Boolean) -> Unit,
    onSetTickerContentType: (TickerContentType) -> Unit,
    onSetTickerIntervalSeconds: (Int) -> Unit,
    onSetTickerPosition: (TickerPosition) -> Unit,
    onSetTickerShape: (TickerShape) -> Unit,
    onSetTickerSize: (TickerSize) -> Unit,
    onDetectCityFromLocation: () -> String,
    onNotificationsGranted: () -> Unit,
    onSelectMushafEdition: (String) -> Unit,
    onSetMushafLayoutStyle: (MushafLayoutStyle) -> Unit,
    onSetMushafLineHeight: (Float) -> Unit,
    onSelectTafsirEdition: (String) -> Unit,
    onSetShowInlineTafsir: (Boolean) -> Unit,
    onSetShowWordMeanings: (Boolean) -> Unit,
    onSetWordMeaningsStyle: (WordMeaningsStyle) -> Unit,
    onAddPdfUri: (Uri, (String) -> Unit) -> Unit,
    onOpenPdfMushaf: (String) -> Unit,
    onRemovePdfMushaf: (String) -> Unit,
    onSetAdhkarDisplayWhen: (AdhkarDisplayWhen) -> Unit,
    onSetSleepAdhkarNotify: (Boolean) -> Unit,
    onSetSleepAdhkarTime: (Int, Int) -> Unit,
    onSetAfterPrayerAdhkarNotify: (Boolean) -> Unit,
    onSetFeaturedDhikrId: (String?) -> Unit,
    onUpsertDhikrConfig: (DhikrOverrideConfig) -> Unit,
    onDeleteCustomDhikr: (String) -> Unit,
    onUpdatePageLayout: ((PageLayoutConfig) -> PageLayoutConfig) -> Unit = {},
    onResetPageLayout: () -> Unit = {}
) {
    val context = LocalContext.current
    var notifyStatusMessage by remember { mutableStateOf<String?>(null) }
    var muezzinImportStatus by remember { mutableStateOf<String?>(null) }
    var isEditMode by remember { mutableStateOf(false) }
    var expandedSections by remember { mutableStateOf(setOf<String>()) }
    var showMapPickerDialog by remember { mutableStateOf(false) }

    val muezzinAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomMuezzinAudio(uri) { msg -> muezzinImportStatus = msg }
        }
    }

    val effectiveCity = remember(
        prefs.selectedCityId,
        prefs.useCustomLocation,
        prefs.customLatitude,
        prefs.customLongitude,
        prefs.customLocationName,
        prefs.customTimeZoneId
    ) {
        IslamicCities.resolveEffectiveCity(
            selectedCityId = prefs.selectedCityId,
            useCustomLocation = prefs.useCustomLocation,
            customLat = prefs.customLatitude,
            customLon = prefs.customLongitude,
            customName = prefs.customLocationName,
            customTimeZoneId = prefs.customTimeZoneId
        )
    }

    if (showMapPickerDialog) {
        MapLocationPickerDialog(
            initialLatitude = effectiveCity.latitude,
            initialLongitude = effectiveCity.longitude,
            initialName = if (prefs.useCustomLocation) prefs.customLocationName else effectiveCity.nameAr,
            onDismiss = { showMapPickerDialog = false },
            onSaveLocation = { lat, lon, name, tz ->
                onSaveCustomMapLocation(lat, lon, name, tz)
            }
        )
    }

    fun toggleSection(key: String) {
        expandedSections = if (expandedSections.contains(key)) {
            expandedSections - key
        } else {
            expandedSections + key
        }
    }

    val orderedSectionKeys = remember(prefs.pageLayout.settingsOrder) {
        PageLayoutSerializer.applyStringOrder(
            items = defaultSettingsSectionOrder,
            savedOrder = prefs.pageLayout.settingsOrder,
            keyOf = { it }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onSetPrayerNotificationsEnabled(true)
            val muezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId, prefs.customMuezzinVoices)
            AdhanReminderReceiver.showNotification(
                context,
                "تم تفعيل إشعارات نور الإيمان",
                "المؤذن المختار: ${muezzin.nameAr} • ستصلك تنبيهات الصلاة والأذكار في موعدها",
                9001,
                soundMode = prefs.adhanSoundMode,
                displayStyle = prefs.adhanDisplayStyle
            )
            notifyStatusMessage = "تم تفعيل الإشعارات وإرسال إشعار تجريبي."
        } else {
            notifyStatusMessage = "لم يُمنح إذن الإشعارات. يمكنك تفعيله من إعدادات الجهاز."
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "الإعدادات والتنبيهات",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "اضغط على أي قسم لعرض خياراته وتعديلها بسهولة",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PageEditToggleButton(
                    isEditing = isEditMode,
                    onToggle = { isEditMode = !isEditMode },
                    tag = "settings_edit_toggle"
                )
            }
        }

        if (isEditMode) {
            item {
                PageEditModeBanner(
                    pageTitleAr = "الإعدادات",
                    onReset = {
                        onUpdatePageLayout { cfg -> cfg.copy(settingsOrder = emptyList()) }
                    },
                    onDone = { isEditMode = false }
                )
            }
        }

        items(orderedSectionKeys, key = { it }) { sectionKey ->
            val idx = orderedSectionKeys.indexOf(sectionKey)
            val isExpanded = expandedSections.contains(sectionKey)
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isEditMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "ترتيب القسم:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IconButton(
                            onClick = {
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(
                                        settingsOrder = PageLayoutSerializer.moveStringKey(orderedSectionKeys, sectionKey, -1)
                                    )
                                }
                            },
                            enabled = idx > 0
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "تقديم القسم")
                        }
                        IconButton(
                            onClick = {
                                onUpdatePageLayout { cfg ->
                                    cfg.copy(
                                        settingsOrder = PageLayoutSerializer.moveStringKey(orderedSectionKeys, sectionKey, 1)
                                    )
                                }
                            },
                            enabled = idx in 0 until orderedSectionKeys.lastIndex
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "تأخير القسم")
                        }
                    }
                }

                when (sectionKey) {
                    "reciter_city" -> {
                        val activeReciter = AudioCatalog.reciterById(prefs.selectedReciterId)
                        val locSummary = if (prefs.useCustomLocation) {
                            "${prefs.customLocationName} (${String.format(Locale.US, "%.2f, %.2f", prefs.customLatitude, prefs.customLongitude)})"
                        } else {
                            effectiveCity.nameAr
                        }
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "القارئ والموقع الدقيق للأذان",
                            summaryAr = "${activeReciter.nameAr} • $locSummary",
                            icon = Icons.Rounded.RecordVoiceOver,
                            avatarDrawable = activeReciter.avatarDrawable,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("القارئ الافتراضي:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(AudioCatalog.reciters, key = { it.id }) { reciter ->
                                        FilterChip(
                                            selected = reciter.id == prefs.selectedReciterId,
                                            onClick = { onSelectReciter(reciter.id) },
                                            leadingIcon = {
                                                AsyncImage(
                                                    model = reciter.avatarDrawable,
                                                    contentDescription = reciter.nameAr,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(24.dp)
                                                        .clip(CircleShape)
                                                )
                                            },
                                            label = { Text(reciter.nameAr) }
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                Text("الموقع الدقيق لحساب مواقيت الصلاة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = { showMapPickerDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_open_map_picker_btn")
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        if (prefs.useCustomLocation) {
                                            "تعديل الموقع على الخريطة (${prefs.customLocationName})"
                                        } else {
                                            "إضافة الموقع الدقيق على الخريطة"
                                        }
                                    )
                                }
                                Text("أو اختر مدينة جاهزة:", style = MaterialTheme.typography.labelLarge)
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
                        }
                    }

                    "muezzin" -> {
                        val allMuezzins = remember(prefs.customMuezzinVoices) {
                            MuezzinCatalog.allVoices(prefs.customMuezzinVoices)
                        }
                        val activeMuezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId, prefs.customMuezzinVoices)
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "المؤذن وأصوات الأذان",
                            summaryAr = "${allMuezzins.size.toArabicDigits()} أصوات • ${activeMuezzin.nameAr}",
                            icon = Icons.Rounded.Mosque,
                            avatarDrawable = activeMuezzin.avatarDrawable,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "صوت المؤذن (${MuezzinCatalog.bundledVoices.size.toArabicDigits()} أذان مدمج + المضافة):",
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (adhanPreviewLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                    } else {
                                        IconButton(
                                            onClick = { onPreviewMuezzin(prefs.selectedMuezzinId) },
                                            modifier = Modifier.testTag("preview_muezzin_btn")
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = "معاينة صوت الأذان", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                                Button(
                                    onClick = { muezzinAudioPicker.launch(arrayOf("audio/*")) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("import_muezzin_audio_btn")
                                ) {
                                    Icon(Icons.Rounded.UploadFile, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("إضافة ملف صوتي للمؤذن (MP3 / M4A / WAV)")
                                }
                                muezzinImportStatus?.let { msg ->
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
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
                                            label = { Text(voice.nameAr) },
                                            modifier = Modifier.testTag("muezzin_chip_${voice.id}")
                                        )
                                    }
                                }
                                if (prefs.customMuezzinVoices.isNotEmpty()) {
                                    Text(
                                        "الأذانات المضافة من الجهاز (${prefs.customMuezzinVoices.size.toArabicDigits()}):",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    prefs.customMuezzinVoices.forEach { custom ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(custom.nameAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                                    Text(custom.mosqueOrStyleAr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                                IconButton(onClick = { onPreviewMuezzin(custom.id) }) {
                                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "تشغيل الأذان المضاف", tint = MaterialTheme.colorScheme.primary)
                                                }
                                                IconButton(onClick = { onRemoveCustomMuezzinVoice(custom.id) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف الأذان المضاف", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = { onPreviewMuezzin(prefs.selectedMuezzinId) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("سماع ومعاينة صوت ${activeMuezzin.nameAr}")
                                }
                                Text("وضع صوت الأذان:", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(AdhanSoundMode.entries) { mode ->
                                        FilterChip(
                                            selected = prefs.adhanSoundMode == mode,
                                            onClick = { onSetAdhanSoundMode(mode) },
                                            label = { Text(mode.titleAr) }
                                        )
                                    }
                                }
                                Text("التنبيه قبل الأذان بـ:", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(MuezzinCatalog.preAdhanOptions) { mins ->
                                        FilterChip(
                                            selected = prefs.preAdhanMinutes == mins,
                                            onClick = { onSetPreAdhanMinutes(mins) },
                                            label = { Text(if (mins == 0) "بدون تنبيه مسبق" else "قبل ${mins.toArabicDigits()} دقيقة") }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "notifications" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "إشعارات الأذان والأذكار",
                            summaryAr = if (prefs.prayerNotificationsEnabled) "مفعّلة • ${prefs.adhanDisplayStyle.titleAr}" else "متوقفة مؤقتاً",
                            icon = Icons.Rounded.NotificationsActive,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("تفعيل تنبيهات الصلوات", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = prefs.prayerNotificationsEnabled,
                                        onCheckedChange = onSetPrayerNotificationsEnabled,
                                        modifier = Modifier.testTag("settings_notify_master_switch")
                                    )
                                }
                                Text("شكل عرض الإشعار:", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(NotificationDisplayStyle.entries) { style ->
                                        FilterChip(
                                            selected = prefs.adhanDisplayStyle == style,
                                            onClick = { onSetAdhanDisplayStyle(style) },
                                            label = { Text(style.titleAr) }
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("عرض دعاء ما بعد الأذان داخل الإشعار", modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = prefs.showAdhanDuaInNotification,
                                        onCheckedChange = onSetShowAdhanDua
                                    )
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("تذكير أذكار الصباح (${prefs.morningAdhkarHour.toArabicDigits()}:${String.format("%02d", prefs.morningAdhkarMinute)} ص)")
                                    Switch(
                                        checked = prefs.morningAdhkarNotify,
                                        onCheckedChange = { onSetSinglePrayerNotify("morning", it) }
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(5 to 30, 6 to 30, 7 to 30)) { (h, m) ->
                                        FilterChip(
                                            selected = prefs.morningAdhkarHour == h && prefs.morningAdhkarMinute == m,
                                            onClick = { onSetAdhkarTime(true, h, m) },
                                            label = { Text("${h.toArabicDigits()}:${String.format("%02d", m)} ص") }
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val dispH = if (prefs.eveningAdhkarHour > 12) prefs.eveningAdhkarHour - 12 else prefs.eveningAdhkarHour
                                    Text("تذكير أذكار المساء (${dispH.toArabicDigits()}:${String.format("%02d", prefs.eveningAdhkarMinute)} م)")
                                    Switch(
                                        checked = prefs.eveningAdhkarNotify,
                                        onCheckedChange = { onSetSinglePrayerNotify("evening", it) }
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(16 to 30, 17 to 0, 18 to 0)) { (h, m) ->
                                        val dispH = h - 12
                                        FilterChip(
                                            selected = prefs.eveningAdhkarHour == h && prefs.eveningAdhkarMinute == m,
                                            onClick = { onSetAdhkarTime(false, h, m) },
                                            label = { Text("${dispH.toArabicDigits()}:${String.format("%02d", m)} م") }
                                        )
                                    }
                                }
                                Button(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                                            != PackageManager.PERMISSION_GRANTED
                                        ) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            val muezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId, prefs.customMuezzinVoices)
                                            val dua = if (prefs.showAdhanDuaInNotification) "\nاللَّهُمَّ رَبَّ هَذِهِ الدَّعْوَةِ التَّامَّةِ..." else ""
                                            AdhanReminderReceiver.showNotification(
                                                context,
                                                "تجربة إشعار الأذان (${muezzin.nameAr})",
                                                "الوضع: ${prefs.adhanSoundMode.titleAr} • العرض: ${prefs.adhanDisplayStyle.titleAr}$dua",
                                                9002,
                                                soundMode = prefs.adhanSoundMode,
                                                displayStyle = prefs.adhanDisplayStyle
                                            )
                                            notifyStatusMessage = "تم إرسال إشعار تجريبي بالإعدادات المختارة."
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_test_notification_btn")
                                ) {
                                    Text("تفعيل واختبار إشعار الأذان والأذكار الآن")
                                }
                                notifyStatusMessage?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }

                    "adhkar" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "جدولة الأذكار والذكر المميز",
                            summaryAr = "${prefs.adhkarDisplayWhen.titleAr} • بعد الصلاة: ${if (prefs.afterPrayerAdhkarNotify) "نعم" else "لا"}",
                            icon = Icons.Rounded.Spa,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            AdhkarSettingsCard(
                                prefs = prefs,
                                onSetAdhkarDisplayWhen = onSetAdhkarDisplayWhen,
                                onSetAdhkarTime = onSetAdhkarTime,
                                onSetSleepAdhkarNotify = onSetSleepAdhkarNotify,
                                onSetSleepAdhkarTime = onSetSleepAdhkarTime,
                                onSetAfterPrayerAdhkarNotify = onSetAfterPrayerAdhkarNotify,
                                onSetFeaturedDhikrId = onSetFeaturedDhikrId,
                                onUpsertDhikrConfig = onUpsertDhikrConfig,
                                onDeleteCustomDhikr = onDeleteCustomDhikr
                            )
                        }
                    }

                    "salawat" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "التذكير بالصلاة على النبي ﷺ",
                            summaryAr = if (prefs.salawatEnabled) "كل ${prefs.salawatIntervalMinutes.toArabicDigits()} دقيقة • تسجيل بشري" else "متوقف",
                            icon = Icons.Rounded.Favorite,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            SalawatSettingsCard(
                                prefs = prefs,
                                onSetSalawatEnabled = onSetSalawatEnabled,
                                onSetSalawatFormula = onSetSalawatFormula,
                                onSetSalawatVoice = onSetSalawatVoice,
                                onImportCustomSalawatAudio = onImportCustomSalawatAudio,
                                onRemoveCustomSalawatVoice = onRemoveCustomSalawatVoice,
                                onSetSalawatInterval = onSetSalawatInterval,
                                onSetSalawatSound = onSetSalawatSound,
                                onSetSalawatVolume = onSetSalawatVolume,
                                onSetSalawatVoiceRepeatCount = onSetSalawatVoiceRepeatCount,
                                onSetSalawatStartMode = onSetSalawatStartMode,
                                onSetSalawatStartTime = onSetSalawatStartTime,
                                onSetSalawatEndTime = onSetSalawatEndTime,
                                onSetSalawatPosition = onSetSalawatPosition,
                                onUpsertSalawatOverride = onUpsertSalawatOverride,
                                onRemoveSalawatOverride = onRemoveSalawatOverride,
                                onPreviewSalawatVoice = onPreviewSalawatVoice,
                                onSaveSalawatOfflineAudio = onSaveSalawatOfflineAudio,
                                onTriggerSalawatNow = onTriggerSalawatNow
                            )
                        }
                    }

                    "ticker" -> {
                        var manualTickerSecInput by remember(prefs.tickerIntervalSeconds) {
                            mutableStateOf(prefs.tickerIntervalSeconds.toString())
                        }
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "شريط الإشعارات الدينية على الشاشة",
                            summaryAr = if (prefs.tickerEnabled) "مفعّل • كل ${prefs.tickerIntervalSeconds.toArabicDigits()} ثانية • ${prefs.tickerPosition.titleAr}" else "متوقف",
                            icon = Icons.Rounded.AutoAwesome,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("تفعيل الشريط العائم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = prefs.tickerEnabled,
                                        onCheckedChange = onSetTickerEnabled,
                                        modifier = Modifier.testTag("settings_ticker_switch")
                                    )
                                }
                                Text("محتوى الشريط:", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(TickerContentType.entries) { type ->
                                        FilterChip(
                                            selected = prefs.tickerContentType == type,
                                            onClick = { onSetTickerContentType(type) },
                                            label = { Text(type.titleAr) }
                                        )
                                    }
                                }
                                Text("أين يخرج الذكر على الشاشة؟", style = MaterialTheme.typography.labelLarge)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(TickerPosition.entries) { pos ->
                                        FilterChip(
                                            selected = prefs.tickerPosition == pos,
                                            onClick = { onSetTickerPosition(pos) },
                                            label = { Text(pos.titleAr) },
                                            modifier = Modifier.testTag("ticker_pos_${pos.name.lowercase()}")
                                        )
                                    }
                                }
                                Text("شكل الشريط:", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TickerShape.entries.forEach { shape ->
                                        FilterChip(
                                            selected = prefs.tickerShape == shape,
                                            onClick = { onSetTickerShape(shape) },
                                            label = { Text(shape.titleAr) },
                                            modifier = Modifier.testTag("ticker_shape_${shape.name.lowercase()}")
                                        )
                                    }
                                }
                                Text("حجم الشريط:", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TickerSize.entries.forEach { size ->
                                        FilterChip(
                                            selected = prefs.tickerSize == size,
                                            onClick = { onSetTickerSize(size) },
                                            label = { Text(size.titleAr) },
                                            modifier = Modifier.testTag("ticker_size_${size.name.lowercase()}")
                                        )
                                    }
                                }
                                Text(
                                    "مدة تغيير الذكر تلقائياً: كل ${prefs.tickerIntervalSeconds.toArabicDigits()} ثانية",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Slider(
                                    value = prefs.tickerIntervalSeconds.toFloat().coerceIn(3f, 180f),
                                    onValueChange = { onSetTickerIntervalSeconds(it.toInt().coerceIn(3, 600)) },
                                    valueRange = 3f..180f
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    IconButton(onClick = {
                                        onSetTickerIntervalSeconds((prefs.tickerIntervalSeconds - 5).coerceAtLeast(3))
                                    }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الثواني")
                                    }
                                    OutlinedTextField(
                                        value = manualTickerSecInput,
                                        onValueChange = { txt -> manualTickerSecInput = txt.filter { it.isDigit() } },
                                        label = { Text("تحديد المدة يدوياً (ثانية)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("ticker_manual_seconds_input")
                                    )
                                    IconButton(onClick = {
                                        onSetTickerIntervalSeconds((prefs.tickerIntervalSeconds + 5).coerceAtMost(600))
                                    }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "زيادة الثواني")
                                    }
                                    Button(onClick = {
                                        val sec = manualTickerSecInput.toIntOrNull()?.coerceIn(3, 600) ?: 20
                                        manualTickerSecInput = sec.toString()
                                        onSetTickerIntervalSeconds(sec)
                                    }) {
                                        Text("تطبيق")
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(ReligiousTickerCatalog.intervalSecondsOptions) { sec ->
                                        FilterChip(
                                            selected = prefs.tickerIntervalSeconds == sec,
                                            onClick = { onSetTickerIntervalSeconds(sec) },
                                            label = { Text("كل ${sec.toArabicDigits()} ثانية") }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "mushaf_tafsir" -> {
                        val activeMushaf = MushafTafsirCatalog.mushafById(prefs.selectedMushafId)
                        val activeTafsir = MushafTafsirCatalog.tafsirById(prefs.selectedTafsirId)
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "المصحف والتفسير وملفات PDF",
                            summaryAr = "${activeMushaf.nameAr} • ${activeTafsir.nameAr}",
                            icon = Icons.Rounded.MenuBook,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            MushafTafsirSettingsCard(
                                prefs = prefs,
                                onSelectMushafEdition = onSelectMushafEdition,
                                onSetMushafLayoutStyle = onSetMushafLayoutStyle,
                                onSetMushafLineHeight = onSetMushafLineHeight,
                                onSelectTafsirEdition = onSelectTafsirEdition,
                                onSetShowInlineTafsir = onSetShowInlineTafsir,
                                onSetShowWordMeanings = onSetShowWordMeanings,
                                onSetWordMeaningsStyle = onSetWordMeaningsStyle,
                                onAddPdfUri = onAddPdfUri,
                                onOpenPdfMushaf = onOpenPdfMushaf,
                                onRemovePdfMushaf = onRemovePdfMushaf
                            )
                        }
                    }

                    "theme" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "المظهر ووضع القراءة الليلية",
                            summaryAr = "${prefs.readingTheme.labelAr} • ليلي: ${if (prefs.nightMode) "مفعّل" else "مغلق"}",
                            icon = Icons.Rounded.DarkMode,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("تفعيل الوضع الليلي للتطبيق", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Switch(
                                        checked = prefs.nightMode,
                                        onCheckedChange = onSetNightMode,
                                        modifier = Modifier.testTag("settings_night_switch")
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ReadingTheme.entries.forEach { theme ->
                                        FilterChip(
                                            selected = prefs.readingTheme == theme,
                                            onClick = { onSetReadingTheme(theme) },
                                            label = { Text(theme.labelAr) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "font" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "حجم خط القراءة",
                            summaryAr = "الحجم الحالي: ${prefs.readerFontSizeSp.toInt().toArabicDigits()} درجة",
                            icon = Icons.Rounded.TextFields,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Slider(
                                    value = prefs.readerFontSizeSp,
                                    onValueChange = { newVal -> onAdjustFontSize(newVal - prefs.readerFontSizeSp) },
                                    valueRange = 18f..36f
                                )
                                Text(
                                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = prefs.readerFontSizeSp.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    "permissions" -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "أذونات الموقع والإشعارات",
                            summaryAr = "التحقق من صلاحيات الأذان التلقائي والموقع الدقيق",
                            icon = Icons.Rounded.Security,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            PermissionsManagementCard(
                                onDetectCityFromLocation = onDetectCityFromLocation,
                                onNotificationsGranted = onNotificationsGranted
                            )
                        }
                    }

                    "layout_customize" -> {
                        val defaultTabs = remember { MainTab.entries.toList() }
                        val orderedTabs = remember(prefs.pageLayout.navTabOrder) {
                            PageLayoutSerializer.applyStringOrder(
                                items = defaultTabs,
                                savedOrder = prefs.pageLayout.navTabOrder,
                                keyOf = { it.name }
                            )
                        }
                        val tabKeys = orderedTabs.map { it.name }
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "ترتيب شريط التنقل وصفحات التطبيق",
                            summaryAr = "تخصيص ترتيب التبويبات والأقسام",
                            icon = Icons.Rounded.ViewList,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                orderedTabs.forEachIndexed { tIdx, tab ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${(tIdx + 1).toArabicDigits()}. ${tab.titleAr}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Row {
                                                IconButton(
                                                    onClick = {
                                                        onUpdatePageLayout { cfg ->
                                                            cfg.copy(navTabOrder = PageLayoutSerializer.moveStringKey(tabKeys, tab.name, -1))
                                                        }
                                                    },
                                                    enabled = tIdx > 0
                                                ) {
                                                    Icon(Icons.Rounded.ArrowUpward, contentDescription = "تقديم ${tab.titleAr}")
                                                }
                                                IconButton(
                                                    onClick = {
                                                        onUpdatePageLayout { cfg ->
                                                            cfg.copy(navTabOrder = PageLayoutSerializer.moveStringKey(tabKeys, tab.name, 1))
                                                        }
                                                    },
                                                    enabled = tIdx < orderedTabs.lastIndex
                                                ) {
                                                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "تأخير ${tab.titleAr}")
                                                }
                                            }
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = onResetPageLayout,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("settings_reset_all_layouts_btn")
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("استعادة الترتيب الافتراضي لكل صفحات التطبيق")
                                }
                            }
                        }
                    }

                    else -> {
                        SettingsAccordionSection(
                            sectionKey = sectionKey,
                            titleAr = "دعم الشاشات الكبيرة وأندرويد تي في",
                            summaryAr = "التحول التلقائي للتابلت والريموت",
                            icon = Icons.Rounded.Tv,
                            isExpanded = isExpanded,
                            onToggle = { toggleSection(sectionKey) }
                        ) {
                            Text(
                                text = "يتحول التصميم تلقائياً إلى شريط جانبي وقراءة مزدوجة على الشاشات الكبيرة وأجهزة أندرويد تي في مع دعم كامل للتنقل بالريموت.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(92.dp)) }
    }
}
