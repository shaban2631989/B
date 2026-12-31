package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.quran.MushafLayoutStyle
import com.example.data.quran.MushafTafsirCatalog
import com.example.data.quran.WordMeaningsStyle
import com.example.data.quran.toArabicDigits

@Composable
fun MushafTafsirSettingsCard(
    prefs: UserPreferences,
    onSelectMushafEdition: (String) -> Unit,
    onSetMushafLayoutStyle: (MushafLayoutStyle) -> Unit,
    onSetMushafLineHeight: (Float) -> Unit,
    onSelectTafsirEdition: (String) -> Unit,
    onSetShowInlineTafsir: (Boolean) -> Unit,
    onSetShowWordMeanings: (Boolean) -> Unit,
    onSetWordMeaningsStyle: (WordMeaningsStyle) -> Unit,
    onAddPdfUri: (Uri, (String) -> Unit) -> Unit,
    onOpenPdfMushaf: (String) -> Unit,
    onRemovePdfMushaf: (String) -> Unit
) {
    var pdfFeedback by remember { mutableStateOf<String?>(null) }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAddPdfUri(uri) { msg -> pdfFeedback = msg }
        }
    }

    val activeMushaf = remember(prefs.selectedMushafId) {
        MushafTafsirCatalog.mushafById(prefs.selectedMushafId)
    }
    val activeTafsir = remember(prefs.selectedTafsirId) {
        MushafTafsirCatalog.tafsirById(prefs.selectedTafsirId)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "المصحف والتفسير ومعاني الكلمات و PDF",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "اختر رسم المصحف وكتاب التفسير ومعاني المفردات وأضف طبعات PDF",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 1. Mushaf Script Selection
            Text("طبعة ورسم المصحف:", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MushafTafsirCatalog.mushafEditions, key = { it.id }) { edition ->
                    FilterChip(
                        selected = edition.id == prefs.selectedMushafId,
                        onClick = { onSelectMushafEdition(edition.id) },
                        label = { Text(edition.nameAr) },
                        modifier = Modifier.testTag("mushaf_chip_${edition.id}")
                    )
                }
            }
            Text(
                activeMushaf.descriptionAr,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 2. Mushaf Display Layout & Line Spacing
            Text("طريقة عرض المصحف:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MushafLayoutStyle.entries.forEach { layout ->
                    FilterChip(
                        selected = prefs.mushafLayoutStyle == layout,
                        onClick = { onSetMushafLayoutStyle(layout) },
                        label = { Text(layout.titleAr) },
                        modifier = Modifier.testTag("mushaf_layout_${layout.name.lowercase()}")
                    )
                }
            }

            Column {
                Text(
                    "تباعد أسطر المصحف (${String.format("%.2f", prefs.mushafLineHeightMultiplier)})",
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = prefs.mushafLineHeightMultiplier,
                    onValueChange = onSetMushafLineHeight,
                    valueRange = 1.55f..2.55f
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 3. Tafsir & Explanation Selection
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.AutoStories, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(8.dp))
                Text("الشرح والتفسير:", style = MaterialTheme.typography.labelLarge)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MushafTafsirCatalog.tafsirEditions, key = { it.id }) { tafsir ->
                    FilterChip(
                        selected = tafsir.id == prefs.selectedTafsirId,
                        onClick = { onSelectTafsirEdition(tafsir.id) },
                        label = { Text(tafsir.nameAr) },
                        modifier = Modifier.testTag("tafsir_chip_${tafsir.id}")
                    )
                }
            }
            Text(
                "${activeTafsir.nameAr} — ${activeTafsir.authorAr}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("عرض التفسير تلقائياً أسفل كل آية", modifier = Modifier.weight(1f))
                Switch(
                    checked = prefs.showInlineTafsir,
                    onCheckedChange = onSetShowInlineTafsir,
                    modifier = Modifier.testTag("settings_inline_tafsir_switch")
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 4. Word Meanings Customization
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("إظهار معاني الكلمات القرآنية", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        prefs.wordMeaningsStyle.descAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = prefs.showWordMeanings,
                    onCheckedChange = onSetShowWordMeanings,
                    modifier = Modifier.testTag("settings_word_meanings_switch")
                )
            }

            if (prefs.showWordMeanings) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WordMeaningsStyle.entries.forEach { style ->
                        FilterChip(
                            selected = prefs.wordMeaningsStyle == style,
                            onClick = { onSetWordMeaningsStyle(style) },
                            label = { Text(style.titleAr) }
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 5. Add & Manage PDF Mushaf Editions
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("طبعات المصحف PDF", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "أضف أي نسخة مصحف PDF من جهازك واقرأها داخل التطبيق",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_pdf_mushaf_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("إضافة طبعة مصحف PDF من الجهاز")
            }

            pdfFeedback?.let {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }

            if (prefs.pdfMushafEditions.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    prefs.pdfMushafEditions.forEach { pdf ->
                        val isActive = pdf.id == prefs.activePdfMushafId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pdf.titleAr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${pdf.totalPages.toArabicDigits()} صفحة • آخر صفحة: ${(pdf.lastPage + 1).toArabicDigits()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(onClick = { onOpenPdfMushaf(pdf.id) }) {
                                    Text("فتح")
                                }
                                IconButton(onClick = { onRemovePdfMushaf(pdf.id) }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "حذف طبعة ${pdf.titleAr}",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
