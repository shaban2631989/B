package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.content.SalawatCatalog
import com.example.data.content.SalawatFormula
import com.example.data.content.SalawatFormulaOverride
import com.example.data.content.SalawatStartMode
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.content.TickerPosition
import com.example.data.local.UserPreferences
import com.example.data.quran.toArabicDigits
import com.example.ui.theme.AmiriFontFamily

@Composable
fun SalawatSettingsCard(
    prefs: UserPreferences,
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
    onTriggerSalawatNow: () -> Unit
) {
    val allFormulas = remember(prefs.salawatOverrides) {
        SalawatCatalog.allEffectiveFormulas(prefs.salawatOverrides)
    }
    var showAllFormulas by remember { mutableStateOf(false) }
    var editingFormula by remember { mutableStateOf<SalawatFormula?>(null) }
    var addingCustom by remember { mutableStateOf(false) }
    var pickingStartTime by remember { mutableStateOf(false) }
    var pickingEndTime by remember { mutableStateOf(false) }
    var manualIntervalInput by remember(prefs.salawatIntervalMinutes) {
        mutableStateOf(prefs.salawatIntervalMinutes.toString())
    }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val salawatAudioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportCustomSalawatAudio(uri) { msg -> statusMsg = msg }
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("ذكر «صلِّ على النبي ﷺ» الصوتي", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "إجمالي صلواتك المسجلة: ${prefs.totalSalawatCount.toArabicDigits()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Switch(
                    checked = prefs.salawatEnabled,
                    onCheckedChange = onSetSalawatEnabled,
                    modifier = Modifier.testTag("settings_salawat_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("تفعيل النطق الصوتي لصيغة الصلاة", modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.salawatSoundEnabled,
                    onCheckedChange = onSetSalawatSound
                )
            }

            // Volume Control
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "مستوى الصوت (${(prefs.salawatVolume * 100).toInt().toArabicDigits()}٪)",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    OutlinedButton(onClick = { onPreviewSalawatVoice(null) }) {
                        Text("سماع الصوت")
                    }
                }
                Slider(
                    value = prefs.salawatVolume,
                    onValueChange = onSetSalawatVolume,
                    valueRange = 0.1f..1.0f
                )
            }

            // Repeat count per voice reminder
            Text("عدد مرات ترديد الصوت في كل تذكير:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(1 to "مرة واحدة", 2 to "مرتان", 3 to "٣ مرات").forEach { (cnt, label) ->
                    FilterChip(
                        selected = prefs.salawatVoiceRepeatCount == cnt,
                        onClick = { onSetSalawatVoiceRepeatCount(cnt) },
                        label = { Text(label) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Multiple authentic Sheikh & Reciter Salawat Human Voices + Custom Audio Files
            val allSalawatVoices = remember(prefs.customSalawatVoices) {
                SalawatVoiceCatalog.allVoices(prefs.customSalawatVoices)
            }
            val currentSalawatVoice = SalawatVoiceCatalog.byId(prefs.salawatVoiceId, prefs.customSalawatVoices)
            Text(
                "صوت القارئ أو الشيخ للصلاة على النبي ﷺ (${allSalawatVoices.size.toArabicDigits()} أصوات):",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                "المختار حالياً: ${currentSalawatVoice.nameAr} • ${currentSalawatVoice.styleAr}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            OutlinedButton(
                onClick = { salawatAudioPicker.launch(arrayOf("audio/*")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("import_salawat_audio_btn")
            ) {
                Icon(Icons.Rounded.UploadFile, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("إضافة ملف صوتي للصلاة على النبي ﷺ من الجهاز")
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allSalawatVoices, key = { it.id }) { voice ->
                    val isSelected = voice.id == currentSalawatVoice.id
                    Surface(
                        onClick = {
                            onSetSalawatVoice(voice.id)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.testTag("salawat_voice_${voice.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsyncImage(
                                model = voice.avatarDrawable,
                                contentDescription = voice.nameAr,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Column {
                                Text(
                                    text = voice.nameAr,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = voice.styleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (voice.isCustomImported) {
                                IconButton(
                                    onClick = { onRemoveCustomSalawatVoice(voice.id) }
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف الصوت المضاف",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Start time / active schedule ("متى تبدأ")
            Text("متى يبدأ تذكير الصلاة على النبي ﷺ؟", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SalawatStartMode.entries) { mode ->
                    FilterChip(
                        selected = prefs.salawatStartMode == mode,
                        onClick = { onSetSalawatStartMode(mode) },
                        label = { Text(mode.titleAr) }
                    )
                }
            }
            Text(
                prefs.salawatStartMode.descAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (prefs.salawatStartMode != SalawatStartMode.ALWAYS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { pickingStartTime = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("يبدأ: ${formatTimeAr(prefs.salawatStartHour, prefs.salawatStartMinute)}")
                    }
                    if (prefs.salawatStartMode == SalawatStartMode.DAYTIME_WINDOW) {
                        OutlinedButton(
                            onClick = { pickingEndTime = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("ينتهي: ${formatTimeAr(prefs.salawatEndHour, prefs.salawatEndMinute)}")
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Repeat Interval ("كل كام تردد الصلاة") - Presets + Manual Input
            Text(
                "كل كم تتكرر الصلاة؟ (حالياً كل ${prefs.salawatIntervalMinutes.toArabicDigits()} دقيقة)",
                style = MaterialTheme.typography.labelLarge
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SalawatCatalog.intervalMinutesOptions) { mins ->
                    val label = if (mins >= 60) "كل ${(mins / 60).toArabicDigits()} ساعة"
                    else "كل ${mins.toArabicDigits()} د"
                    FilterChip(
                        selected = prefs.salawatIntervalMinutes == mins,
                        onClick = { onSetSalawatInterval(mins) },
                        label = { Text(label) }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = {
                    val next = (prefs.salawatIntervalMinutes - 1).coerceAtLeast(1)
                    onSetSalawatInterval(next)
                }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الدقائق")
                }
                OutlinedTextField(
                    value = manualIntervalInput,
                    onValueChange = { txt -> manualIntervalInput = txt.filter { it.isDigit() } },
                    label = { Text("تحديد يدوي (دقيقة)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = {
                    val next = (prefs.salawatIntervalMinutes + 1).coerceAtMost(720)
                    onSetSalawatInterval(next)
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = "زيادة الدقائق")
                }
                Button(onClick = {
                    val parsed = manualIntervalInput.toIntOrNull()?.coerceIn(1, 720) ?: 30
                    manualIntervalInput = parsed.toString()
                    onSetSalawatInterval(parsed)
                }) {
                    Text("تطبيق")
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Where does Salawat appear on screen ("أين يخرج")
            Text("أين يظهر تذكير «صلِّ على النبي ﷺ» على الشاشة؟", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(TickerPosition.entries) { pos ->
                    FilterChip(
                        selected = prefs.salawatPosition == pos,
                        onClick = { onSetSalawatPosition(pos) },
                        label = { Text(pos.titleAr) },
                        modifier = Modifier.testTag("salawat_pos_${pos.name.lowercase()}")
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // All Salawat Formulas + Edit / Add Custom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "جميع صيغ الصلاة على النبي ﷺ (${allFormulas.size.toArabicDigits()}):",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = { addingCustom = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة صيغة")
                }
            }

            val displayedFormulas = if (showAllFormulas) allFormulas else allFormulas.take(4)
            displayedFormulas.forEach { formula ->
                val selected = formula.id == prefs.salawatFormulaId
                val ov = prefs.salawatOverrides[formula.id]
                val isCustom = ov?.isCustomAdded == true
                val isEdited = ov != null && !isCustom
                Surface(
                    onClick = { onSetSalawatFormula(formula.id) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            formula.textAr,
                            fontFamily = AmiriFontFamily,
                            fontSize = 18.sp,
                            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            formula.virtueAr + if (isCustom) " • صيغة مضافة" else if (isEdited) " • معدّلة" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { onPreviewSalawatVoice(formula.id) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = "تشغيل صوتي للصيغة", tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { editingFormula = formula }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "تعديل الصيغة", tint = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = {
                                onSaveSalawatOfflineAudio(formula.id) { msg -> statusMsg = msg }
                            }) {
                                Icon(Icons.Rounded.Download, contentDescription = "حفظ كملف صوتي دون إنترنت", tint = MaterialTheme.colorScheme.primary)
                            }
                            if (isEdited || isCustom) {
                                IconButton(onClick = { onRemoveSalawatOverride(formula.id) }) {
                                    Icon(
                                        if (isCustom) Icons.Rounded.DeleteOutline else Icons.Rounded.Restore,
                                        contentDescription = if (isCustom) "حذف الصيغة" else "استعادة الصيغة الأصلية",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (allFormulas.size > 4) {
                OutlinedButton(
                    onClick = { showAllFormulas = !showAllFormulas },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (showAllFormulas) "إخفاء الصيغ الإضافية"
                        else "عرض جميع صيغ الصلاة على النبي (${allFormulas.size.toArabicDigits()})"
                    )
                }
            }

            statusMsg?.let { msg ->
                Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            Button(
                onClick = onTriggerSalawatNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("test_salawat_btn")
            ) {
                Text("تجربة تذكير «صلِّ على النبي ﷺ» الصوتي والمرئي الآن")
            }
        }
    }

    if (pickingStartTime) {
        DhikrTimePickerDialog(
            titleAr = "وقت بداية التذكير بالصلاة على النبي ﷺ",
            initialHour = prefs.salawatStartHour,
            initialMinute = prefs.salawatStartMinute,
            initialNotify = true,
            allowClearTime = false,
            onConfirm = { h, m, _ ->
                onSetSalawatStartTime(h, m)
                if (prefs.salawatStartMode == SalawatStartMode.ALWAYS) {
                    onSetSalawatStartMode(SalawatStartMode.FROM_START_TIME)
                }
                pickingStartTime = false
            },
            onClear = { pickingStartTime = false },
            onDismiss = { pickingStartTime = false }
        )
    }

    if (pickingEndTime) {
        DhikrTimePickerDialog(
            titleAr = "وقت نهاية التذكير اليومي",
            initialHour = prefs.salawatEndHour,
            initialMinute = prefs.salawatEndMinute,
            initialNotify = true,
            allowClearTime = false,
            onConfirm = { h, m, _ ->
                onSetSalawatEndTime(h, m)
                pickingEndTime = false
            },
            onClear = { pickingEndTime = false },
            onDismiss = { pickingEndTime = false }
        )
    }

    editingFormula?.let { target ->
        val existingOv = prefs.salawatOverrides[target.id]
        SalawatFormulaEditorDialog(
            titleAr = "تعديل صيغة الصلاة على النبي ﷺ",
            initialTextAr = target.textAr,
            initialVirtueAr = target.virtueAr,
            onSave = { newText, newVirtue ->
                onUpsertSalawatOverride(
                    SalawatFormulaOverride(
                        id = target.id,
                        customTextAr = newText.trim(),
                        customVirtueAr = newVirtue.trim().ifBlank { "صيغة معدّلة للصلاة على النبي ﷺ" },
                        isCustomAdded = existingOv?.isCustomAdded ?: false
                    )
                )
                editingFormula = null
            },
            onDismiss = { editingFormula = null }
        )
    }

    if (addingCustom) {
        SalawatFormulaEditorDialog(
            titleAr = "إضافة صيغة صلاة على النبي ﷺ",
            initialTextAr = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            initialVirtueAr = "صيغة مخصصة مضافة",
            onSave = { newText, newVirtue ->
                onUpsertSalawatOverride(
                    SalawatFormulaOverride(
                        id = "salawat_custom_${System.currentTimeMillis()}",
                        customTextAr = newText.trim(),
                        customVirtueAr = newVirtue.trim().ifBlank { "صيغة مخصصة للصلاة على النبي ﷺ" },
                        isCustomAdded = true
                    )
                )
                addingCustom = false
            },
            onDismiss = { addingCustom = false }
        )
    }
}

@Composable
private fun SalawatFormulaEditorDialog(
    titleAr: String,
    initialTextAr: String,
    initialVirtueAr: String,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var textAr by remember { mutableStateOf(initialTextAr) }
    var virtueAr by remember { mutableStateOf(initialVirtueAr) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleAr, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = textAr,
                    onValueChange = { textAr = it },
                    label = { Text("نص الصيغة (سيتم قراءته صوتياً)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = virtueAr,
                    onValueChange = { virtueAr = it },
                    label = { Text("الفضل أو الملاحظة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (textAr.isNotBlank()) onSave(textAr, virtueAr) },
                enabled = textAr.isNotBlank()
            ) {
                Text("حفظ الصيغة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
