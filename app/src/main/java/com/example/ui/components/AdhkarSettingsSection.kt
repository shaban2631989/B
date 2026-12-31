package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.sp
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.DhikrCategory
import com.example.data.content.DhikrOverrideConfig
import com.example.data.content.EffectiveDhikrItem
import com.example.data.content.toTwoArabicDigits
import com.example.data.local.UserPreferences
import com.example.data.quran.toArabicDigits
import com.example.ui.theme.AmiriFontFamily

@Composable
fun AdhkarSettingsCard(
    prefs: UserPreferences,
    onSetAdhkarDisplayWhen: (AdhkarDisplayWhen) -> Unit,
    onSetAdhkarTime: (Boolean, Int, Int) -> Unit,
    onSetSleepAdhkarNotify: (Boolean) -> Unit,
    onSetSleepAdhkarTime: (Int, Int) -> Unit,
    onSetAfterPrayerAdhkarNotify: (Boolean) -> Unit,
    onSetFeaturedDhikrId: (String?) -> Unit,
    onUpsertDhikrConfig: (DhikrOverrideConfig) -> Unit,
    onDeleteCustomDhikr: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<DhikrCategory?>(null) }
    var showAllItems by remember { mutableStateOf(false) }
    var timePickerTarget by remember { mutableStateOf<TimePickerTarget?>(null) }
    var editingDhikr by remember { mutableStateOf<EffectiveDhikrItem?>(null) }
    var creatingNewDhikr by remember { mutableStateOf(false) }

    val allEffective = remember(prefs.dhikrConfigs) {
        CustomAdhkarCatalog.allEffectiveItems(prefs.dhikrConfigs)
    }
    val filteredItems = remember(allEffective, selectedCategory) {
        if (selectedCategory == null) allEffective
        else allEffective.filter { it.item.category == selectedCategory }
    }
    val visibleItems = remember(filteredItems, showAllItems) {
        if (showAllItems) filteredItems else filteredItems.take(5)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Flare, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "تعديل وإعدادات الأذكار وتوقيت كل ذكر",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "تحكم في متى تُعرض الأذكار، أي ذكر يظهر، وحدد توقيتاً خاصاً لكل ذكر",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. When Adhkar are displayed
            Text("متى يتم عرض الأذكار؟", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AdhkarDisplayWhen.entries) { mode ->
                    FilterChip(
                        selected = prefs.adhkarDisplayWhen == mode,
                        onClick = { onSetAdhkarDisplayWhen(mode) },
                        label = { Text(mode.titleAr) },
                        modifier = Modifier.testTag("adhkar_when_${mode.name.lowercase()}")
                    )
                }
            }
            Text(
                prefs.adhkarDisplayWhen.descAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 2. Sleep & After-Prayer schedules + custom Morning/Evening time pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "موعد أذكار الصباح: ${formatTimeAr(prefs.morningAdhkarHour, prefs.morningAdhkarMinute)}",
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    timePickerTarget = TimePickerTarget.Category(
                        title = "تحديد وقت أذكار الصباح",
                        hour = prefs.morningAdhkarHour,
                        minute = prefs.morningAdhkarMinute,
                        onSave = { h, m, _ -> onSetAdhkarTime(true, h, m) }
                    )
                }) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل الوقت")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "موعد أذكار المساء: ${formatTimeAr(prefs.eveningAdhkarHour, prefs.eveningAdhkarMinute)}",
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    timePickerTarget = TimePickerTarget.Category(
                        title = "تحديد وقت أذكار المساء",
                        hour = prefs.eveningAdhkarHour,
                        minute = prefs.eveningAdhkarMinute,
                        onSave = { h, m, _ -> onSetAdhkarTime(false, h, m) }
                    )
                }) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("تعديل الوقت")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("أذكار النوم (${formatTimeAr(prefs.sleepAdhkarHour, prefs.sleepAdhkarMinute)})")
                }
                OutlinedButton(onClick = {
                    timePickerTarget = TimePickerTarget.Category(
                        title = "تحديد وقت أذكار النوم",
                        hour = prefs.sleepAdhkarHour,
                        minute = prefs.sleepAdhkarMinute,
                        onSave = { h, m, _ -> onSetSleepAdhkarTime(h, m) }
                    )
                }) {
                    Text("الوقت")
                }
                Spacer(Modifier.width(6.dp))
                Switch(checked = prefs.sleepAdhkarNotify, onCheckedChange = onSetSleepAdhkarNotify)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("أذكار ما بعد الصلاة المفروضة", modifier = Modifier.weight(1f))
                Switch(checked = prefs.afterPrayerAdhkarNotify, onCheckedChange = onSetAfterPrayerAdhkarNotify)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Which Dhikr to feature automatically in Ticker / Reminders
            Text("أي ذكر يتم عرضه تلقائياً على الشاشة؟", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = prefs.featuredDhikrId == null,
                        onClick = { onSetFeaturedDhikrId(null) },
                        label = { Text("تلقائي حسب الوقت") }
                    )
                }
                items(allEffective.filter { it.enabled }.take(12), key = { "feat_${it.item.id}" }) { entry ->
                    FilterChip(
                        selected = prefs.featuredDhikrId == entry.item.id,
                        onClick = { onSetFeaturedDhikrId(entry.item.id) },
                        label = {
                            Text(
                                entry.item.textAr.take(22) + if (entry.item.textAr.length > 22) "..." else "",
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 4. Add custom Dhikr & Edit/Schedule each Dhikr
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "تعديل الأذكار وتوقيت كل ذكر:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { creatingNewDhikr = true },
                    modifier = Modifier.testTag("add_custom_dhikr_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("إضافة ذكر")
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("الكل (${allEffective.size.toArabicDigits()})") }
                    )
                }
                items(DhikrCategory.entries) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.titleAr) }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleItems.forEach { entry ->
                    val existingCfg = prefs.dhikrConfigs[entry.item.id]
                    val isFeatured = prefs.featuredDhikrId == entry.item.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (entry.enabled) MaterialTheme.colorScheme.surfaceContainerHigh
                        else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        entry.item.category.titleAr + if (entry.isCustomAdded) " • ذكر مضاف" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        entry.item.textAr,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 16.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (entry.enabled) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = entry.enabled,
                                    onCheckedChange = { checked ->
                                        onUpsertDhikrConfig(
                                            (existingCfg ?: DhikrOverrideConfig(
                                                id = entry.item.id,
                                                categoryName = entry.item.category.name
                                            )).copy(enabled = checked)
                                        )
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val timeBadge = entry.formattedScheduleTimeAr()
                                OutlinedButton(
                                    onClick = {
                                        timePickerTarget = TimePickerTarget.SingleDhikr(
                                            entry = entry,
                                            existingCfg = existingCfg
                                        )
                                    }
                                ) {
                                    Icon(Icons.Rounded.AccessTime, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (timeBadge != null) "توقيت: $timeBadge" else "تحديد وقت")
                                }

                                OutlinedButton(onClick = { editingDhikr = entry }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("تعديل")
                                }

                                IconButton(onClick = {
                                    onSetFeaturedDhikrId(if (isFeatured) null else entry.item.id)
                                }) {
                                    Icon(
                                        Icons.Rounded.Star,
                                        contentDescription = "تثبيت الذكر للعرض التلقائي",
                                        tint = if (isFeatured) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (entry.isCustomAdded) {
                                    IconButton(onClick = { onDeleteCustomDhikr(entry.item.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف الذكر",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (filteredItems.size > 5) {
                OutlinedButton(
                    onClick = { showAllItems = !showAllItems },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (showAllItems) "عرض عدد أقل"
                        else "عرض جميع الأذكار (${filteredItems.size.toArabicDigits()}) وتعديل أوقاتها"
                    )
                }
            }
        }
    }

    // Per-Dhikr / Category Time Picker Dialog
    timePickerTarget?.let { target ->
        when (target) {
            is TimePickerTarget.Category -> {
                DhikrTimePickerDialog(
                    titleAr = target.title,
                    initialHour = target.hour,
                    initialMinute = target.minute,
                    initialNotify = true,
                    allowClearTime = false,
                    onConfirm = { h, m, n ->
                        target.onSave(h, m, n)
                        timePickerTarget = null
                    },
                    onClear = { timePickerTarget = null },
                    onDismiss = { timePickerTarget = null }
                )
            }
            is TimePickerTarget.SingleDhikr -> {
                val entry = target.entry
                val cfg = target.existingCfg ?: DhikrOverrideConfig(
                    id = entry.item.id,
                    isCustomAdded = entry.isCustomAdded,
                    categoryName = entry.item.category.name,
                    customTextAr = if (entry.isCustomAdded) entry.item.textAr else null,
                    customVirtueAr = if (entry.isCustomAdded) entry.item.virtueAr else null,
                    customTargetCount = if (entry.isCustomAdded) entry.item.targetCount else null
                )
                DhikrTimePickerDialog(
                    titleAr = "توقيت ظهور الذكر",
                    initialHour = entry.scheduledHour ?: 8,
                    initialMinute = entry.scheduledMinute ?: 0,
                    initialNotify = if (entry.scheduledHour == null) true else entry.notifyAtScheduledTime,
                    allowClearTime = true,
                    onConfirm = { h, m, notify ->
                        onUpsertDhikrConfig(
                            cfg.copy(
                                scheduledHour = h,
                                scheduledMinute = m,
                                notifyAtScheduledTime = notify,
                                enabled = true
                            )
                        )
                        timePickerTarget = null
                    },
                    onClear = {
                        onUpsertDhikrConfig(
                            cfg.copy(
                                scheduledHour = null,
                                scheduledMinute = null,
                                notifyAtScheduledTime = false
                            )
                        )
                        timePickerTarget = null
                    },
                    onDismiss = { timePickerTarget = null }
                )
            }
        }
    }

    // Edit existing Dhikr Dialog
    editingDhikr?.let { entry ->
        val cfg = prefs.dhikrConfigs[entry.item.id]
        DhikrEditorDialog(
            titleAr = "تعديل الذكر",
            initialText = entry.item.textAr,
            initialVirtue = entry.item.virtueAr,
            initialCount = entry.item.targetCount,
            initialCategory = entry.item.category,
            initialHour = entry.scheduledHour,
            initialMinute = entry.scheduledMinute,
            initialNotify = entry.notifyAtScheduledTime,
            onSave = { text, virtue, count, category, hour, min, notify ->
                onUpsertDhikrConfig(
                    (cfg ?: DhikrOverrideConfig(id = entry.item.id, isCustomAdded = entry.isCustomAdded)).copy(
                        customTextAr = text,
                        customVirtueAr = virtue,
                        customTargetCount = count,
                        categoryName = category.name,
                        scheduledHour = hour,
                        scheduledMinute = min,
                        notifyAtScheduledTime = notify,
                        enabled = true
                    )
                )
                editingDhikr = null
            },
            onDismiss = { editingDhikr = null }
        )
    }

    // Create new custom Dhikr Dialog
    if (creatingNewDhikr) {
        DhikrEditorDialog(
            titleAr = "إضافة ذكر جديد بتوقيت خاص",
            initialText = "",
            initialVirtue = "ذكر يومي مخصص",
            initialCount = 3,
            initialCategory = selectedCategory ?: DhikrCategory.MORNING,
            initialHour = 9,
            initialMinute = 0,
            initialNotify = true,
            onSave = { text, virtue, count, category, hour, min, notify ->
                if (text.isNotBlank()) {
                    val newId = "custom_${System.currentTimeMillis()}"
                    onUpsertDhikrConfig(
                        DhikrOverrideConfig(
                            id = newId,
                            customTextAr = text.trim(),
                            customVirtueAr = virtue.trim().ifBlank { "ذكر مضاف" },
                            customTargetCount = count.coerceAtLeast(1),
                            enabled = true,
                            scheduledHour = hour,
                            scheduledMinute = min,
                            notifyAtScheduledTime = notify,
                            isCustomAdded = true,
                            categoryName = category.name
                        )
                    )
                }
                creatingNewDhikr = false
            },
            onDismiss = { creatingNewDhikr = false }
        )
    }
}

private sealed class TimePickerTarget {
    data class Category(
        val title: String,
        val hour: Int,
        val minute: Int,
        val onSave: (Int, Int, Boolean) -> Unit
    ) : TimePickerTarget()

    data class SingleDhikr(
        val entry: EffectiveDhikrItem,
        val existingCfg: DhikrOverrideConfig?
    ) : TimePickerTarget()
}

@Composable
fun DhikrTimePickerDialog(
    titleAr: String,
    initialHour: Int,
    initialMinute: Int,
    initialNotify: Boolean,
    allowClearTime: Boolean,
    onConfirm: (Int, Int, Boolean) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    var isPm by remember { mutableStateOf(initialHour >= 12) }
    var hour12 by remember {
        mutableIntStateOf(
            when {
                initialHour == 0 -> 12
                initialHour > 12 -> initialHour - 12
                else -> initialHour
            }
        )
    }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var notifyEnabled by remember { mutableStateOf(initialNotify) }

    val hour24 = when {
        isPm && hour12 == 12 -> 12
        isPm -> hour12 + 12
        !isPm && hour12 == 12 -> 0
        else -> hour12
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleAr, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "الوقت المختار: ${formatTimeAr(hour24, minute)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !isPm,
                        onClick = { isPm = false },
                        label = { Text("صباحاً (ص)") }
                    )
                    FilterChip(
                        selected = isPm,
                        onClick = { isPm = true },
                        label = { Text("مساءً (م)") }
                    )
                }

                // Hour stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("الساعة:", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { hour12 = if (hour12 <= 1) 12 else hour12 - 1 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الساعة")
                        }
                        Text(
                            hour12.toArabicDigits(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { hour12 = if (hour12 >= 12) 1 else hour12 + 1 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة الساعة")
                        }
                    }
                }

                // Minute stepper + presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("الدقيقة:", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { minute = if (minute < 5) 55 else minute - 5 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الدقائق")
                        }
                        Text(
                            minute.toTwoArabicDigits(),
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { minute = (minute + 5) % 60 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة الدقائق")
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0, 15, 30, 45).forEach { m ->
                        FilterChip(
                            selected = minute == m,
                            onClick = { minute = m },
                            label = { Text(":${m.toTwoArabicDigits()}") }
                        )
                    }
                }

                if (allowClearTime) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إرسال إشعار وتنبيه عند هذا الوقت", modifier = Modifier.weight(1f))
                        Switch(checked = notifyEnabled, onCheckedChange = { notifyEnabled = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(hour24, minute, notifyEnabled) }) {
                Text("حفظ التوقيت")
            }
        },
        dismissButton = {
            Row {
                if (allowClearTime) {
                    TextButton(onClick = onClear) {
                        Text("إلغاء التوقيت", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("إغلاق")
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DhikrEditorDialog(
    titleAr: String,
    initialText: String,
    initialVirtue: String,
    initialCount: Int,
    initialCategory: DhikrCategory,
    initialHour: Int?,
    initialMinute: Int?,
    initialNotify: Boolean,
    onSave: (String, String, Int, DhikrCategory, Int?, Int?, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var textAr by remember { mutableStateOf(initialText) }
    var virtueAr by remember { mutableStateOf(initialVirtue) }
    var count by remember { mutableIntStateOf(initialCount.coerceAtLeast(1)) }
    var category by remember { mutableStateOf(initialCategory) }
    var hasSchedule by remember { mutableStateOf(initialHour != null) }
    var schedHour by remember { mutableIntStateOf(initialHour ?: 8) }
    var schedMinute by remember { mutableIntStateOf(initialMinute ?: 0) }
    var notify by remember { mutableStateOf(initialNotify) }
    var showInnerTimePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleAr, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = textAr,
                    onValueChange = { textAr = it },
                    label = { Text("نص الذكر") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = virtueAr,
                    onValueChange = { virtueAr = it },
                    label = { Text("الفضل أو الملاحظة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("القسم:", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DhikrCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.titleAr) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("عدد التكرار:", style = MaterialTheme.typography.labelLarge)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (count > 1) count -= 1 }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص التكرار")
                        }
                        Text(count.toArabicDigits(), style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { count += 1 }) {
                            Icon(Icons.Rounded.Add, contentDescription = "زيادة التكرار")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("توقيت معين يظهر فيه الذكر", modifier = Modifier.weight(1f))
                    Switch(checked = hasSchedule, onCheckedChange = { hasSchedule = it })
                }

                if (hasSchedule) {
                    OutlinedButton(
                        onClick = { showInnerTimePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AccessTime, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("الوقت المحدد: ${formatTimeAr(schedHour, schedMinute)}")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        textAr,
                        virtueAr,
                        count,
                        category,
                        if (hasSchedule) schedHour else null,
                        if (hasSchedule) schedMinute else null,
                        if (hasSchedule) notify else false
                    )
                },
                enabled = textAr.isNotBlank()
            ) {
                Text("حفظ الذكر")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )

    if (showInnerTimePicker) {
        DhikrTimePickerDialog(
            titleAr = "اختر وقت ظهور الذكر",
            initialHour = schedHour,
            initialMinute = schedMinute,
            initialNotify = notify,
            allowClearTime = true,
            onConfirm = { h, m, n ->
                schedHour = h
                schedMinute = m
                notify = n
                hasSchedule = true
                showInnerTimePicker = false
            },
            onClear = {
                hasSchedule = false
                showInnerTimePicker = false
            },
            onDismiss = { showInnerTimePicker = false }
        )
    }
}

@Composable
fun DueDhikrPopupCard(
    due: EffectiveDhikrItem,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shadowElevation = 8.dp,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        modifier = modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("due_dhikr_popup")
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text(
                    "حان موعد الذكر • ${due.formattedScheduleTimeAr() ?: due.item.category.titleAr}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
                }
            }
            Text(
                text = due.item.textAr,
                fontFamily = AmiriFontFamily,
                fontSize = 19.sp,
                lineHeight = 32.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "التكرار المطلوب: ${due.item.targetCount.toArabicDigits()} مرة",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
                Button(onClick = onDismiss) {
                    Text("تم الذكر")
                }
            }
        }
    }
}

fun formatTimeAr(hour24: Int, minute: Int): String {
    val period = if (hour24 < 12) "ص" else "م"
    val dispH = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return "${dispH.toArabicDigits()}:${minute.toTwoArabicDigits()} $period"
}
