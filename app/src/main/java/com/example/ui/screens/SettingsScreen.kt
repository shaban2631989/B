package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tv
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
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
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ViewList
import com.example.data.local.PageLayoutConfig
import com.example.data.local.PageLayoutSerializer
import com.example.data.local.UserPreferences
import com.example.data.prayer.IslamicCities
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.WordMeaningsStyle
import com.example.data.quran.toArabicDigits
import com.example.notifications.AdhanReminderReceiver
import com.example.ui.MainTab
import com.example.ui.components.AdhkarSettingsCard
import com.example.ui.components.MushafTafsirSettingsCard
import com.example.ui.components.PageEditModeBanner
import com.example.ui.components.PageEditToggleButton
import com.example.ui.components.PermissionsManagementCard
import com.example.ui.components.SalawatSettingsCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.ReadingTheme

private val defaultSettingsSectionOrder = listOf(
    "layout_customize",
    "permissions",
    "mushaf_tafsir",
    "muezzin",
    "notifications",
    "adhkar",
    "salawat",
    "ticker",
    "theme",
    "font",
    "reciter_city",
    "tv_info"
)

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    adhanPreviewLoading: Boolean,
    onSetNightMode: (Boolean) -> Unit,
    onSetReadingTheme: (ReadingTheme) -> Unit,
    onAdjustFontSize: (Float) -> Unit,
    onSelectCity: (String) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSetPrayerNotificationsEnabled: (Boolean) -> Unit,
    onSetSinglePrayerNotify: (String, Boolean) -> Unit,
    onSelectMuezzin: (String) -> Unit,
    onPreviewMuezzin: (String) -> Unit,
    onSetAdhanSoundMode: (AdhanSoundMode) -> Unit,
    onSetPreAdhanMinutes: (Int) -> Unit,
    onSetAdhanDisplayStyle: (NotificationDisplayStyle) -> Unit,
    onSetShowAdhanDua: (Boolean) -> Unit,
    onSetAdhkarTime: (Boolean, Int, Int) -> Unit,
    onSetSalawatEnabled: (Boolean) -> Unit,
    onSetSalawatFormula: (String) -> Unit,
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
    var isEditMode by remember { mutableStateOf(false) }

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
            val muezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId)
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        "المؤذن، أصوات الأذان، الصلاة على النبي ﷺ، وترتيب الصفحات",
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
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.ViewList, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("ترتيب شريط التنقل وصفحات التطبيق", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("قدّم أو أخّر أي تبويب في الشريط السفلي / الجانبي", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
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

                    "permissions" -> PermissionsManagementCard(
                        onDetectCityFromLocation = onDetectCityFromLocation,
                        onNotificationsGranted = onNotificationsGranted
                    )

                    "mushaf_tafsir" -> MushafTafsirSettingsCard(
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

                    "muezzin" -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Mosque, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("إعدادات المؤذن وأصوات الأذان", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("اختر صوت المؤذن وطريقة التنبيه عند دخول الوقت", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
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

                    Text("صوت المؤذن:", style = MaterialTheme.typography.labelLarge)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MuezzinCatalog.voices, key = { it.id }) { voice ->
                            FilterChip(
                                selected = voice.id == prefs.selectedMuezzinId,
                                onClick = { onSelectMuezzin(voice.id) },
                                label = { Text(voice.nameAr) },
                                modifier = Modifier.testTag("muezzin_chip_${voice.id}")
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onPreviewMuezzin(prefs.selectedMuezzinId) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("سماع ومعاينة صوت ${MuezzinCatalog.byId(prefs.selectedMuezzinId).nameAr}")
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
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(10.dp))
                        Text("إعدادات عرض إشعار الأذان والأذكار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
                                val muezzin = MuezzinCatalog.byId(prefs.selectedMuezzinId)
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

                    "salawat" -> {
            SalawatSettingsCard(
                prefs = prefs,
                onSetSalawatEnabled = onSetSalawatEnabled,
                onSetSalawatFormula = onSetSalawatFormula,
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

                    "ticker" -> {
            var manualTickerSecInput by remember(prefs.tickerIntervalSeconds) {
                mutableStateOf(prefs.tickerIntervalSeconds.toString())
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("شريط الإشعارات الدينية على الشاشة", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("يظهر تلقائياً على الشاشة بأذكار وأحاديث وصلوات مختارة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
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

                    "theme" -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("المظهر ووضع القراءة الليلية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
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
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("حجم خط القراءة (${prefs.readerFontSizeSp.toInt()})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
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

                    "reciter_city" -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("القارئ الافتراضي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AudioCatalog.reciters, key = { it.id }) { reciter ->
                            FilterChip(
                                selected = reciter.id == prefs.selectedReciterId,
                                onClick = { onSelectReciter(reciter.id) },
                                label = { Text(reciter.nameAr) }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("المدينة لمواقيت الصلاة:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IslamicCities.all, key = { it.id }) { city ->
                            FilterChip(
                                selected = city.id == prefs.selectedCityId,
                                onClick = { onSelectCity(city.id) },
                                label = { Text(city.nameAr) }
                            )
                        }
                    }
                }
            }
                    }

                    else -> {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Tv, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("دعم الهواتف والتابلت وأندرويد تي في", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "يتحول التصميم تلقائياً إلى شريط جانبي وقراءة مزدوجة على الشاشات الكبيرة مع دعم التنقل بالريموت.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
