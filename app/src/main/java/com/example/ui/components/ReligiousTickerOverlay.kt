package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.AdhkarDisplayWhen
import com.example.data.content.CustomAdhkarCatalog
import com.example.data.content.ReligiousTickerCatalog
import com.example.data.content.ReligiousTickerItem
import com.example.data.content.SalawatCatalog
import com.example.data.content.TickerContentType
import com.example.data.content.TickerPosition
import com.example.data.content.TickerShape
import com.example.data.content.TickerSize
import com.example.data.local.UserPreferences
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay

@Composable
fun BoxScope.ReligiousTickerOverlay(
    prefs: UserPreferences,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!prefs.tickerEnabled) return

    val items = remember(
        prefs.tickerContentType,
        prefs.featuredDhikrId,
        prefs.dhikrConfigs,
        prefs.adhkarDisplayWhen,
        prefs.salawatOverrides
    ) {
        val base = ReligiousTickerCatalog.filtered(prefs.tickerContentType, prefs.salawatOverrides)
        if (prefs.tickerContentType == TickerContentType.ALL || prefs.tickerContentType == TickerContentType.ADHKAR) {
            val allEffective = CustomAdhkarCatalog.allEffectiveItems(prefs.dhikrConfigs).filter { it.enabled }
            val featured = prefs.featuredDhikrId?.let { fid ->
                allEffective.firstOrNull { it.item.id == fid }
            }
            val dueNow = CustomAdhkarCatalog.activeScheduledNow(prefs.dhikrConfigs, windowMinutes = 45)
            val timeSuggested = when (prefs.adhkarDisplayWhen) {
                AdhkarDisplayWhen.SCHEDULED_ONLY -> dueNow
                AdhkarDisplayWhen.AUTO_BY_TIME -> {
                    val cat = CustomAdhkarCatalog.suggestedCategoryForNow()
                    dueNow + allEffective.filter { it.item.category == cat }.take(4)
                }
                AdhkarDisplayWhen.ALL_ENABLED -> dueNow + allEffective.take(6)
            }
            val customTickerItems = (listOfNotNull(featured) + timeSuggested)
                .distinctBy { it.item.id }
                .map { entry ->
                    val timeLabel = entry.formattedScheduleTimeAr()?.let { " • $it" } ?: ""
                    ReligiousTickerItem(
                        id = "dhikr_custom_${entry.item.id}",
                        type = TickerContentType.ADHKAR,
                        labelAr = if (entry.isCustomAdded) "ذكر مضاف" else "ذكر مجدول",
                        textAr = entry.item.textAr,
                        sourceAr = "${entry.item.category.titleAr}$timeLabel"
                    )
                }
            if (customTickerItems.isNotEmpty()) (customTickerItems + base).distinctBy { it.textAr }
            else base
        } else {
            base
        }
    }
    var currentIndex by remember(prefs.tickerContentType, prefs.featuredDhikrId, prefs.salawatOverrides) { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(prefs.tickerIntervalSeconds, prefs.tickerContentType, items.size) {
        while (true) {
            visible = true
            val showDurationMs = (prefs.tickerIntervalSeconds.coerceIn(3, 600) * 1000L)
            delay(showDurationMs)
            visible = false
            delay(650L)
            if (items.isNotEmpty()) {
                currentIndex = (currentIndex + 1) % items.size
            }
        }
    }

    val item = items.getOrNull(currentIndex % items.size.coerceAtLeast(1)) ?: return

    val alignment = when (prefs.tickerPosition) {
        TickerPosition.TOP -> Alignment.TopCenter
        TickerPosition.TOP_START -> Alignment.TopStart
        TickerPosition.TOP_END -> Alignment.TopEnd
        TickerPosition.CENTER -> Alignment.Center
        TickerPosition.BOTTOM -> Alignment.BottomCenter
        TickerPosition.BOTTOM_START -> Alignment.BottomStart
        TickerPosition.BOTTOM_END -> Alignment.BottomEnd
    }

    val isTopPos = prefs.tickerPosition == TickerPosition.TOP ||
        prefs.tickerPosition == TickerPosition.TOP_START ||
        prefs.tickerPosition == TickerPosition.TOP_END
    val isBottomPos = prefs.tickerPosition == TickerPosition.BOTTOM ||
        prefs.tickerPosition == TickerPosition.BOTTOM_START ||
        prefs.tickerPosition == TickerPosition.BOTTOM_END
    val isCornerPos = prefs.tickerPosition == TickerPosition.TOP_START ||
        prefs.tickerPosition == TickerPosition.TOP_END ||
        prefs.tickerPosition == TickerPosition.BOTTOM_START ||
        prefs.tickerPosition == TickerPosition.BOTTOM_END

    val shape = when (prefs.tickerShape) {
        TickerShape.PILL -> RoundedCornerShape(50)
        TickerShape.CARD -> RoundedCornerShape(18.dp)
        TickerShape.BANNER -> RectangleShape
    }

    val horizontalMargin = when (prefs.tickerShape) {
        TickerShape.BANNER -> 0.dp
        TickerShape.CARD -> 14.dp
        TickerShape.PILL -> 20.dp
    }

    val textSizeSp = when (prefs.tickerSize) {
        TickerSize.SMALL -> 13.sp
        TickerSize.MEDIUM -> 16.sp
        TickerSize.LARGE -> 20.sp
    }
    val paddingV = when (prefs.tickerSize) {
        TickerSize.SMALL -> 6.dp
        TickerSize.MEDIUM -> 10.dp
        TickerSize.LARGE -> 14.dp
    }

    val extraBottomOffset = if (isBottomPos) 72.dp else 8.dp
    val extraTopOffset = if (isTopPos) 8.dp else 0.dp

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { if (isTopPos) -it else it },
        exit = fadeOut() + slideOutVertically { if (isTopPos) -it else it },
        modifier = modifier
            .align(alignment)
            .padding(
                start = horizontalMargin,
                end = horizontalMargin,
                top = extraTopOffset,
                bottom = extraBottomOffset
            )
    ) {
        Surface(
            shape = shape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
            tonalElevation = 8.dp,
            shadowElevation = 8.dp,
            border = if (prefs.tickerShape == TickerShape.BANNER) null else BorderStroke(
                1.2.dp,
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
            ),
            modifier = Modifier
                .then(
                    if (prefs.tickerShape == TickerShape.BANNER) Modifier.fillMaxWidth()
                    else if (isCornerPos) Modifier.widthIn(max = 360.dp).fillMaxWidth(0.88f)
                    else Modifier.widthIn(max = 580.dp).fillMaxWidth()
                )
                .clickable {
                    currentIndex = (currentIndex + 1) % items.size
                }
                .testTag("religious_floating_ticker")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = paddingV),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(if (prefs.tickerSize == TickerSize.SMALL) 28.dp else 34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (prefs.tickerSize == TickerSize.SMALL) 15.dp else 18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = item.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        if (prefs.tickerSize != TickerSize.SMALL) {
                            Text(
                                text = "• ${item.sourceAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Text(
                        text = item.textAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = textSizeSp,
                        lineHeight = textSizeSp * 1.45f,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (prefs.tickerSize == TickerSize.SMALL) 1 else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { currentIndex = (currentIndex + 1) % items.size },
                    modifier = Modifier.testTag("ticker_next_btn")
                ) {
                    Icon(
                        Icons.Rounded.NavigateNext,
                        contentDescription = "الذكر التالي",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("ticker_settings_btn")
                ) {
                    Icon(
                        Icons.Rounded.Tune,
                        contentDescription = "تعديل شريط الذكر",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { visible = false },
                    modifier = Modifier.testTag("ticker_dismiss_btn")
                ) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "إخفاء مؤقت",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun SalawatReminderPopupCard(
    formulaId: String,
    overrides: Map<String, com.example.data.content.SalawatFormulaOverride>,
    totalCount: Int,
    onPlayVoice: () -> Unit,
    onConfirmSalawat: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formula = remember(formulaId, overrides) { SalawatCatalog.byId(formulaId, overrides) }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        shadowElevation = 10.dp,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
        modifier = modifier
            .widthIn(max = 480.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("salawat_popup_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "صلِّ على النبي ﷺ (الإجمالي: $totalCount)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    formula.textAr,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            IconButton(onClick = onPlayVoice) {
                Icon(
                    Icons.Rounded.VolumeUp,
                    contentDescription = "استماع للصيغة",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Surface(
                onClick = onConfirmSalawat,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    "صلّيت ﷺ",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.Close, contentDescription = "إغلاق")
            }
        }
    }
}
