package com.example.ui.components

import android.icu.util.IslamicCalendar
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.toTwoArabicDigits
import com.example.data.prayer.DailyPrayerSchedule
import com.example.data.prayer.PrayerTimeCalculator
import com.example.data.quran.toArabicDigits
import com.example.data.weather.CityWeatherState
import com.example.data.weather.WeatherConditionKind
import com.example.data.weather.WeatherService
import com.example.ui.MainTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Calendar
import kotlin.math.roundToInt

private val arabicDays = listOf("الأحد", "الإثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة", "السبت")
private val gregorianMonthsAr = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)
private val hijriMonthsAr = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
    "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
    "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
)

private data class LiveClockInfo(
    val hour12Ar: String,
    val minuteAr: String,
    val secondAr: String,
    val periodAr: String,
    val dayNameAr: String,
    val hijriDateAr: String,
    val gregorianDateAr: String
)

private fun readLiveClockInfo(): LiveClockInfo {
    val cal = Calendar.getInstance()
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val period = if (hour24 < 12) "ص" else "م"
    val dayIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val gregDay = cal.get(Calendar.DAY_OF_MONTH)
    val gregMonth = gregorianMonthsAr[cal.get(Calendar.MONTH).coerceIn(0, 11)]
    val gregYear = cal.get(Calendar.YEAR)

    val hijriCal = IslamicCalendar()
    val hDay = hijriCal.get(IslamicCalendar.DAY_OF_MONTH)
    val hMonth = hijriMonthsAr[hijriCal.get(IslamicCalendar.MONTH).coerceIn(0, 11)]
    val hYear = hijriCal.get(IslamicCalendar.YEAR)

    return LiveClockInfo(
        hour12Ar = hour12.toTwoArabicDigits(),
        minuteAr = cal.get(Calendar.MINUTE).toTwoArabicDigits(),
        secondAr = cal.get(Calendar.SECOND).toTwoArabicDigits(),
        periodAr = period,
        dayNameAr = arabicDays[dayIdx],
        hijriDateAr = "${hDay.toArabicDigits()} $hMonth ${hYear.toArabicDigits()} هـ",
        gregorianDateAr = "${gregDay.toArabicDigits()} $gregMonth ${gregYear.toArabicDigits()} م"
    )
}

private fun weatherIconFor(kind: WeatherConditionKind): Pair<ImageVector, Color> = when (kind) {
    WeatherConditionKind.CLEAR_DAY -> Icons.Rounded.WbSunny to Color(0xFFFFD54F)
    WeatherConditionKind.CLEAR_NIGHT -> Icons.Rounded.NightsStay to Color(0xFF90CAF9)
    WeatherConditionKind.PARTLY_CLOUDY -> Icons.Rounded.Cloud to Color(0xFFE0E0E0)
    WeatherConditionKind.CLOUDY -> Icons.Rounded.Cloud to Color(0xFFB0BEC5)
    WeatherConditionKind.FOG -> Icons.Rounded.Air to Color(0xFFCFD8DC)
    WeatherConditionKind.RAIN -> Icons.Rounded.WaterDrop to Color(0xFF4FC3F7)
    WeatherConditionKind.THUNDERSTORM -> Icons.Rounded.Thunderstorm to Color(0xFFFFB74D)
    WeatherConditionKind.SNOW -> Icons.Rounded.AcUnit to Color(0xFFE1F5FE)
}

/**
 * Modern Smart Launcher Dashboard for Android TV and Tablets:
 * Displays live 1-second digital Clock + Hijri/Gregorian Dates, Live Temperature & Weather,
 * Next Prayer Countdown, and D-Pad focusable Launcher shortcuts.
 */
@Composable
fun SmartLauncherTvTabletPanel(
    schedule: DailyPrayerSchedule,
    weather: CityWeatherState,
    isLargeTv: Boolean,
    onRefreshWeather: () -> Unit,
    onOpenTab: (MainTab) -> Unit,
    onOpenVideoPlayer: () -> Unit,
    onOpenMp3Player: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            tick = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val clock = remember(tick / 1000L) { readLiveClockInfo() }
    val (weatherIcon, weatherTint) = weatherIconFor(weather.conditionKind)

    Surface(
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, Color(0x40F3D48B)),
        tonalElevation = 8.dp,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("smart_launcher_tv_tablet_panel")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF07231B),
                            Color(0xFF0D382B),
                            Color(0xFF091B26)
                        )
                    )
                )
                .padding(if (isLargeTv) 24.dp else 18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 1) Live Smart Clock & Hijri/Gregorian Dates
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0x26FFFFFF),
                        border = BorderStroke(1.dp, Color(0x26FFFFFF)),
                        modifier = Modifier.weight(1.15f)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${clock.hour12Ar}:${clock.minuteAr}",
                                    fontSize = if (isLargeTv) 48.sp else 40.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = ":${clock.secondAr}",
                                    fontSize = if (isLargeTv) 24.sp else 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFF3D48B),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                                Text(
                                    text = clock.periodAr,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE2EDE9),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${clock.dayNameAr} • ${clock.hijriDateAr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF3D48B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = clock.gregorianDateAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                    }

                    // 2) Live Temperature & Weather Widget
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0x22FFFFFF),
                        border = BorderStroke(1.dp, Color(0x26FFFFFF)),
                        modifier = Modifier.weight(1.1f)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = weatherTint.copy(alpha = 0.18f),
                                        modifier = Modifier.size(46.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = weatherIcon,
                                                contentDescription = weather.conditionAr,
                                                tint = weatherTint,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                    }
                                    Column {
                                        Text(
                                            text = WeatherService.formatArabicTemp(weather.tempCelsius),
                                            fontSize = if (isLargeTv) 36.sp else 30.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = weather.cityNameAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color(0xFFF3D48B)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onRefreshWeather,
                                    modifier = Modifier.testTag("launcher_refresh_weather")
                                ) {
                                    if (weather.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = Color(0xFFF3D48B)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.Refresh,
                                            contentDescription = "تحديث الطقس",
                                            tint = Color.White.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = weather.conditionAr,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val maxStr = WeatherService.formatArabicTemp(weather.tempMaxCelsius)
                            val minStr = WeatherService.formatArabicTemp(weather.tempMinCelsius)
                            val humStr = weather.humidityPct?.let { "${it.toArabicDigits()}٪" } ?: "--"
                            val windStr = weather.windKmh?.let { "${it.roundToInt().toArabicDigits()} كم/س" } ?: "--"
                            Text(
                                text = "عظمى $maxStr • صغرى $minStr • رطوبة $humStr • رياح $windStr",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 3) Next Prayer Live Status Card (when wide TV/Tablet)
                    if (isLargeTv) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0x30D9B056),
                            border = BorderStroke(1.dp, Color(0x55F3D48B)),
                            modifier = Modifier.weight(0.9f)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Text(
                                    text = "الأذان القادم",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFF3D48B)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = schedule.nextPrayer.type.nameAr,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                                Text(
                                    text = schedule.nextPrayer.formattedArabic(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFF3D48B)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "متبقي ${PrayerTimeCalculator.formatCountdown(schedule.remainingMillis)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                // Smart Launcher Quick Dock Tiles (D-Pad Focusable)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SmartDockTile(
                        titleAr = "مشغل الفيديو",
                        icon = Icons.Rounded.SmartDisplay,
                        tint = Color(0xFFFF8A65),
                        onClick = onOpenVideoPlayer,
                        modifier = Modifier.weight(1f)
                    )
                    SmartDockTile(
                        titleAr = "مشغل MP3",
                        icon = Icons.Rounded.AudioFile,
                        tint = Color(0xFFF3D48B),
                        onClick = onOpenMp3Player,
                        modifier = Modifier.weight(1f)
                    )
                    SmartDockTile(
                        titleAr = "الإذاعات والقنوات",
                        icon = Icons.Rounded.Radio,
                        tint = Color(0xFF4FC3F7),
                        onClick = { onOpenTab(MainTab.AUDIO) },
                        modifier = Modifier.weight(1f)
                    )
                    SmartDockTile(
                        titleAr = "المصحف الشريف",
                        icon = Icons.Rounded.MenuBook,
                        tint = Color(0xFF81C784),
                        onClick = { onOpenTab(MainTab.QURAN) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun SmartDockTile(
    titleAr: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FocusAwareCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0x26FFFFFF)),
        defaultBorder = BorderStroke(1.dp, Color(0x22FFFFFF)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = titleAr, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = titleAr,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Compact Clock & Live Temperature Strip for Phone screens.
 */
@Composable
fun CompactPhoneClockWeatherBar(
    weather: CityWeatherState,
    onRefreshWeather: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tick by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            tick = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val clock = remember(tick / 1000L) { readLiveClockInfo() }
    val (weatherIcon, weatherTint) = weatherIconFor(weather.conditionKind)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${clock.hour12Ar}:${clock.minuteAr}:${clock.secondAr} ${clock.periodAr}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${clock.dayNameAr} • ${clock.hijriDateAr}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = weatherIcon,
                    contentDescription = weather.conditionAr,
                    tint = if (weather.conditionKind == WeatherConditionKind.CLEAR_DAY) Color(0xFFE09F1F) else weatherTint,
                    modifier = Modifier.size(22.dp)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Thermostat,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = WeatherService.formatArabicTemp(weather.tempCelsius),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = weather.conditionAr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                IconButton(onClick = onRefreshWeather) {
                    if (weather.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "تحديث الطقس",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
