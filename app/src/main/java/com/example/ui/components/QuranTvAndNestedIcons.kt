package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTimeFilled
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Flare
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.quran.toArabicDigits
import com.example.ui.LibraryDestination
import com.example.ui.MainTab
import com.example.ui.theme.AmiriFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

data class QuranTvVerse(
    val surahNumber: Int,
    val surahNameAr: String,
    val ayahNumber: Int,
    val arabicText: String
)

private val quranTvFeaturedVerses = listOf(
    QuranTvVerse(13, "الرعد", 28, "﴿ الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ ﴾"),
    QuranTvVerse(2, "البقرة", 255, "﴿ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ﴾"),
    QuranTvVerse(24, "النور", 35, "﴿ اللَّهُ نُورُ السَّمَاوَاتِ وَالْأَرْضِ ۚ مَثَلُ نُورِهِ كَمِشْكَاةٍ فِيهَا مِصْبَاحٌ ﴾"),
    QuranTvVerse(55, "الرحمن", 60, "﴿ هَلْ جَزَاءُ الْإِحْسَانِ إِلَّا الْإِحْسَانُ ﴾"),
    QuranTvVerse(94, "الشرح", 5, "﴿ فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا ﴾"),
    QuranTvVerse(39, "الزمر", 53, "﴿ قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ ﴾"),
    QuranTvVerse(1, "الفاتحة", 5, "﴿ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ﴾"),
    QuranTvVerse(112, "الإخلاص", 1, "﴿ قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ﴾")
)

private data class ScenicTheme(
    val titleAr: String,
    val gradient: List<Color>,
    val glowColor: Color
)

private val scenicThemes = listOf(
    ScenicTheme("زمرد الحرم", listOf(Color(0xFF041D16), Color(0xFF0A3A2B), Color(0xFF102A33)), Color(0xFFF3D48B)),
    ScenicTheme("ليل المدينة", listOf(Color(0xFF071326), Color(0xFF102744), Color(0xFF191D3A)), Color(0xFF7BE0FF)),
    ScenicTheme("فجر مكة الذهبي", listOf(Color(0xFF21130A), Color(0xFF3E2614), Color(0xFF182A26)), Color(0xFFFFD178)),
    ScenicTheme("سكينة الطبيعة", listOf(Color(0xFF082221), Color(0xFF12463E), Color(0xFF1D4F40)), Color(0xFFA7F3D0))
)

/**
 * Glowing Scenic Quran TV Card inspired by Quran Majeed TV (com.pakdata.qurantv),
 * featuring nested control icons inside the card and a Full-Screen Quran TV mode.
 */
@Composable
fun QuranTvGlowCard(
    onPlaySurah: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var verseIndex by remember { mutableIntStateOf(0) }
    var themeIndex by remember { mutableIntStateOf(0) }
    var fullScreenTv by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(9_000L)
            verseIndex = (verseIndex + 1) % quranTvFeaturedVerses.size
        }
    }

    val verse = quranTvFeaturedVerses[verseIndex]
    val theme = scenicThemes[themeIndex]
    val infiniteTransition = rememberInfiniteTransition(label = "quran_tv_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(2600), RepeatMode.Reverse),
        label = "glow_alpha"
    )

    FocusAwareCard(
        onClick = { fullScreenTv = true },
        shape = RoundedCornerShape(24.dp),
        defaultBorder = BorderStroke(1.2.dp, theme.glowColor.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("quran_tv_glow_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(theme.gradient))
                .padding(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Header with nested icon-inside-icon badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(modifier = Modifier.size(44.dp)) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = theme.glowColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.dp, theme.glowColor.copy(alpha = 0.6f)),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Tv,
                                        contentDescription = null,
                                        tint = theme.glowColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF0A2E23),
                                border = BorderStroke(1.dp, theme.glowColor),
                                modifier = Modifier
                                    .size(18.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = theme.glowColor,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                        Column {
                            Text(
                                text = "شاشة القرآن المتوهجة • Quran TV",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "سورة ${verse.surahNameAr} • آية ${verse.ayahNumber.toArabicDigits()} • ${theme.titleAr}",
                                style = MaterialTheme.typography.labelSmall,
                                color = theme.glowColor
                            )
                        }
                    }

                    IconButton(onClick = { fullScreenTv = true }) {
                        Icon(
                            Icons.Rounded.Fullscreen,
                            contentDescription = "عرض ملء الشاشة",
                            tint = Color.White
                        )
                    }
                }

                // Glowing Animated Quran Verse
                AnimatedContent(
                    targetState = verse,
                    transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(500)) },
                    label = "quran_tv_verse"
                ) { currentVerse ->
                    Text(
                        text = currentVerse.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 23.sp,
                        lineHeight = 40.sp,
                        textAlign = TextAlign.Center,
                        color = Color.White,
                        style = TextStyle(
                            shadow = Shadow(
                                color = theme.glowColor.copy(alpha = glowAlpha),
                                offset = Offset.Zero,
                                blurRadius = 22f
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                }

                // Nested Interactive Mini-Icons Bar inside the card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NestedCardIconButton(
                        icon = Icons.Rounded.SkipPrevious,
                        labelAr = "السابقة",
                        tint = Color.White,
                        onClick = {
                            verseIndex = if (verseIndex <= 0) quranTvFeaturedVerses.lastIndex else verseIndex - 1
                        }
                    )
                    NestedCardIconButton(
                        icon = Icons.Rounded.PlayArrow,
                        labelAr = "تلاوة",
                        tint = theme.glowColor,
                        onClick = { onPlaySurah(verse.surahNumber) }
                    )
                    NestedCardIconButton(
                        icon = Icons.Rounded.MenuBook,
                        labelAr = "السورة",
                        tint = Color(0xFFA7F3D0),
                        onClick = { onOpenSurah(verse.surahNumber) }
                    )
                    NestedCardIconButton(
                        icon = Icons.Rounded.Palette,
                        labelAr = "الخلفية",
                        tint = Color(0xFF90CAF9),
                        onClick = { themeIndex = (themeIndex + 1) % scenicThemes.size }
                    )
                    NestedCardIconButton(
                        icon = Icons.Rounded.SkipNext,
                        labelAr = "التالية",
                        tint = Color.White,
                        onClick = {
                            verseIndex = (verseIndex + 1) % quranTvFeaturedVerses.size
                        }
                    )
                }
            }
        }
    }

    if (fullScreenTv) {
        QuranTvFullScreenDialog(
            verse = verse,
            theme = theme,
            glowAlpha = glowAlpha,
            onPrevVerse = { verseIndex = if (verseIndex <= 0) quranTvFeaturedVerses.lastIndex else verseIndex - 1 },
            onNextVerse = { verseIndex = (verseIndex + 1) % quranTvFeaturedVerses.size },
            onSwitchTheme = { themeIndex = (themeIndex + 1) % scenicThemes.size },
            onPlaySurah = { onPlaySurah(verse.surahNumber) },
            onOpenSurah = {
                fullScreenTv = false
                onOpenSurah(verse.surahNumber)
            },
            onDismiss = { fullScreenTv = false }
        )
    }
}

@Composable
private fun NestedCardIconButton(
    icon: ImageVector,
    labelAr: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color(0x22FFFFFF),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = labelAr, tint = tint, modifier = Modifier.size(20.dp))
            Text(labelAr, style = MaterialTheme.typography.labelSmall, color = Color.White, fontSize = 10.sp)
        }
    }
}

@Composable
private fun QuranTvFullScreenDialog(
    verse: QuranTvVerse,
    theme: ScenicTheme,
    glowAlpha: Float,
    onPrevVerse: () -> Unit,
    onNextVerse: () -> Unit,
    onSwitchTheme: () -> Unit,
    onPlaySurah: () -> Unit,
    onOpenSurah: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.radialGradient(theme.gradient))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x33FFFFFF)
                ) {
                    Text(
                        text = "Quran TV • سورة ${verse.surahNameAr} (${verse.ayahNumber.toArabicDigits()})",
                        style = MaterialTheme.typography.titleSmall,
                        color = theme.glowColor,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق وضع التلفاز", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            AnimatedContent(
                targetState = verse,
                transitionSpec = { fadeIn(tween(700)) togetherWith fadeOut(tween(500)) },
                modifier = Modifier.align(Alignment.Center),
                label = "fullscreen_tv_verse"
            ) { current ->
                Text(
                    text = current.arabicText,
                    fontFamily = AmiriFontFamily,
                    fontSize = 34.sp,
                    lineHeight = 58.sp,
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    style = TextStyle(
                        shadow = Shadow(
                            color = theme.glowColor.copy(alpha = glowAlpha),
                            offset = Offset.Zero,
                            blurRadius = 30f
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                NestedCardIconButton(Icons.Rounded.SkipPrevious, "السابقة", Color.White, onPrevVerse)
                NestedCardIconButton(Icons.Rounded.PlayArrow, "استماع", theme.glowColor, onPlaySurah)
                NestedCardIconButton(Icons.Rounded.MenuBook, "المصحف", Color(0xFFA7F3D0), onOpenSurah)
                NestedCardIconButton(Icons.Rounded.Palette, theme.titleAr, Color(0xFF90CAF9), onSwitchTheme)
                NestedCardIconButton(Icons.Rounded.SkipNext, "التالية", Color.White, onNextVerse)
            }
        }
    }
}

/**
 * Icon-Inside-Icon Launcher Folder Model ("أيقونة داخل الأيقونة"):
 * Each parent icon displays a 2x2 mosaic of real nested mini-icons inside its icon box,
 * plus interactive nested sub-app icons on tap or direct quick access.
 */
data class NestedSubAction(
    val titleAr: String,
    val subtitleAr: String,
    val icon: ImageVector,
    val tint: Color,
    val onClick: () -> Unit
)

data class NestedIconFolder(
    val id: String,
    val titleAr: String,
    val subtitleAr: String,
    val primaryIcon: ImageVector,
    val accentColor: Color,
    val subActions: List<NestedSubAction>,
    val testTag: String
)

@Composable
fun buildHomeNestedIconFolders(
    totalTasbihCount: Int,
    downloadedCount: Int,
    onOpenTab: (MainTab) -> Unit,
    onOpenMediaPlayer: (Int) -> Unit,
    onOpenSurah: (Int) -> Unit,
    onOpenQuranTv: () -> Unit,
    lastReadSurah: Int,
    onOpenLibrary: (LibraryDestination) -> Unit,
    onToggleNightMode: () -> Unit
): List<NestedIconFolder> = listOf(
    NestedIconFolder(
        id = "folder_quran",
        titleAr = "القرآن والتفسير",
        subtitleAr = "٤ أيقونات داخل المجلد",
        primaryIcon = Icons.Rounded.MenuBook,
        accentColor = Color(0xFF0E6B52),
        testTag = "home_quran_card",
        subActions = listOf(
            NestedSubAction("قراءة المصحف", "آخر قراءة", Icons.Rounded.MenuBook, Color(0xFF0E6B52)) { onOpenSurah(lastReadSurah) },
            NestedSubAction("قرآن تي في", "تلاوة مرئية", Icons.Rounded.Tv, Color(0xFFD49B1A)) { onOpenQuranTv() },
            NestedSubAction("مصحف PDF", "طبعات وتفسير", Icons.Rounded.PictureAsPdf, Color(0xFFB74B28)) { onOpenTab(MainTab.SETTINGS) },
            NestedSubAction("المحفوظات", "الآيات المرجعية", Icons.Rounded.Bookmark, Color(0xFFD4A024)) { onOpenLibrary(LibraryDestination.Bookmarks) }
        )
    ),
    NestedIconFolder(
        id = "folder_media",
        titleAr = "الفيديو والإذاعة و MP3",
        subtitleAr = "قنوات ومشغلات مباشرة",
        primaryIcon = Icons.Rounded.SmartDisplay,
        accentColor = Color(0xFFB74B28),
        testTag = "home_media_card",
        subActions = listOf(
            NestedSubAction("مشغل الفيديو", "بث وملفات USB", Icons.Rounded.SmartDisplay, Color(0xFFB74B28)) { onOpenMediaPlayer(0) },
            NestedSubAction("مشغل MP3", "ملفات الجهاز", Icons.Rounded.AudioFile, Color(0xFFD4A024)) { onOpenMediaPlayer(1) },
            NestedSubAction("إذاعات العالم", "قنوات القرآن", Icons.Rounded.Radio, Color(0xFF0288D1)) { onOpenTab(MainTab.AUDIO) },
            NestedSubAction("قرآن تي في", "تلاوة مرئية مجانية", Icons.Rounded.Tv, Color(0xFF2E7D32)) { onOpenQuranTv() }
        )
    ),
    NestedIconFolder(
        id = "folder_muezzin",
        titleAr = "المؤذن والمواقيت",
        subtitleAr = "الأذان والمدن والتنبيهات",
        primaryIcon = Icons.Rounded.AccessTimeFilled,
        accentColor = Color(0xFF1565C0),
        testTag = "home_muezzin_card",
        subActions = listOf(
            NestedSubAction("مواقيت الصلاة", "الجدول اليومي", Icons.Rounded.AccessTimeFilled, Color(0xFF1565C0)) { onOpenLibrary(LibraryDestination.PrayerTimes) },
            NestedSubAction("أصوات المؤذنين", "الحرمين ومصر", Icons.Rounded.Mosque, Color(0xFF0E6B52)) { onOpenTab(MainTab.SETTINGS) },
            NestedSubAction("إشعارات الأذان", "تخصيص التنبيه", Icons.Rounded.NotificationsActive, Color(0xFFE65100)) { onOpenTab(MainTab.SETTINGS) },
            NestedSubAction("اختيار المدينة", "الطقس والمواقيت", Icons.Rounded.LocationCity, Color(0xFF5D4678)) { onOpenTab(MainTab.SETTINGS) }
        )
    ),
    NestedIconFolder(
        id = "folder_adhkar",
        titleAr = "الأذكار والتحصين",
        subtitleAr = "الصباح والمساء وصلِّ على النبي",
        primaryIcon = Icons.Rounded.Flare,
        accentColor = Color(0xFF8B5E1A),
        testTag = "home_adhkar_card",
        subActions = listOf(
            NestedSubAction("أذكار الصباح", "عداد تفاعلي", Icons.Rounded.Flare, Color(0xFFD4A024)) { onOpenLibrary(LibraryDestination.Adhkar(0)) },
            NestedSubAction("صلِّ على النبي ﷺ", "صوت وصيغ", Icons.Rounded.VolunteerActivism, Color(0xFF0E6B52)) { onOpenTab(MainTab.SETTINGS) },
            NestedSubAction("حصن المسلم", "أدعية شاملة", Icons.Rounded.Shield, Color(0xFF1E6A4E)) { onOpenLibrary(LibraryDestination.Hisn) },
            NestedSubAction("الرقية الشرعية", "قراءة واستماع", Icons.Rounded.Spa, Color(0xFF5D4678)) { onOpenLibrary(LibraryDestination.Ruqyah) }
        )
    ),
    NestedIconFolder(
        id = "folder_library",
        titleAr = "المكتبة والخطب",
        subtitleAr = "الأنبياء والأربعين والمشايخ",
        primaryIcon = Icons.Rounded.AutoStories,
        accentColor = Color(0xFF285F6B),
        testTag = "home_library_card",
        subActions = listOf(
            NestedSubAction("قصص الأنبياء", "١٤ قصة وعبرة", Icons.Rounded.AutoStories, Color(0xFF8B5E1A)) { onOpenLibrary(LibraryDestination.Stories) },
            NestedSubAction("الأربعين النووية", "٤٢ حديثاً", Icons.Rounded.HistoryEdu, Color(0xFF285F6B)) { onOpenLibrary(LibraryDestination.Nawawi) },
            NestedSubAction("خطب المشايخ", "١٤ عالماً", Icons.Rounded.RecordVoiceOver, Color(0xFF0E6B5C)) { onOpenLibrary(LibraryDestination.Lectures) },
            NestedSubAction("المسبحة", "تسبيح: ${totalTasbihCount.toArabicDigits()}", Icons.Rounded.TouchApp, Color(0xFF8C5324)) { onOpenLibrary(LibraryDestination.Tasbih) }
        )
    ),
    NestedIconFolder(
        id = "folder_offline_settings",
        titleAr = "بدون إنترنت والإعدادات",
        subtitleAr = "${downloadedCount.toArabicDigits()} ملف محفوظ",
        primaryIcon = Icons.Rounded.OfflinePin,
        accentColor = Color(0xFF1E6A4E),
        testTag = "home_offline_card",
        subActions = listOf(
            NestedSubAction("بدون إنترنت", "مكتبة التحميل", Icons.Rounded.OfflinePin, Color(0xFF1E6A4E)) { onOpenLibrary(LibraryDestination.OfflineAudio) },
            NestedSubAction("شريط الأذكار", "تخصيص الظهور", Icons.Rounded.AutoAwesome, Color(0xFFD4A024)) { onOpenTab(MainTab.SETTINGS) },
            NestedSubAction("الوضع الليلي", "تبديل المظهر", Icons.Rounded.DarkMode, Color(0xFF455A64)) { onToggleNightMode() },
            NestedSubAction("كل الإعدادات", "التحكم الكامل", Icons.Rounded.Settings, Color(0xFF0E6B52)) { onOpenTab(MainTab.SETTINGS) }
        )
    )
)

/**
 * Icon-Inside-Icon Launcher Card: displays a parent launcher box containing a 2x2 mosaic of
 * nested sub-icons right inside the main icon, plus an interactive popup folder when tapped.
 */
@Composable
fun NestedIconFolderCard(
    folder: NestedIconFolder,
    onOpenFolderDialog: (NestedIconFolder) -> Unit,
    modifier: Modifier = Modifier
) {
    FocusAwareCard(
        onClick = { onOpenFolderDialog(folder) },
        modifier = modifier.testTag(folder.testTag),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Literal "Icon Inside Icon": 2x2 nested sub-icons inside main rounded icon + corner badge
                Box(modifier = Modifier.size(60.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = folder.accentColor.copy(alpha = 0.13f),
                        border = BorderStroke(1.2.dp, folder.accentColor.copy(alpha = 0.42f)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MiniMosaicCell(folder.subActions[0], Modifier.weight(1f))
                                MiniMosaicCell(folder.subActions[1], Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                MiniMosaicCell(folder.subActions[2], Modifier.weight(1f))
                                MiniMosaicCell(folder.subActions[3], Modifier.weight(1f))
                            }
                        }
                    }

                    // Primary parent icon badge tucked neatly at bottom corner
                    Surface(
                        shape = CircleShape,
                        color = folder.accentColor,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surfaceContainer),
                        modifier = Modifier
                            .size(24.dp)
                            .align(Alignment.BottomEnd)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = folder.primaryIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = folder.titleAr,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = folder.subtitleAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick nested sub-icons strip right inside the card for 1-tap access
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                folder.subActions.forEach { sub ->
                    Surface(
                        onClick = sub.onClick,
                        shape = RoundedCornerShape(10.dp),
                        color = sub.tint.copy(alpha = 0.12f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        Box(
                            modifier = Modifier.padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = sub.icon,
                                contentDescription = sub.titleAr,
                                tint = sub.tint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniMosaicCell(
    action: NestedSubAction,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = action.tint.copy(alpha = 0.18f),
        modifier = modifier.fillMaxSize()
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = action.icon,
                contentDescription = null,
                tint = action.tint,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@Composable
fun NestedIconFolderDialog(
    folder: NestedIconFolder,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = folder.accentColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(folder.primaryIcon, contentDescription = null, tint = folder.accentColor)
                    }
                }
                Text(folder.titleAr, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                folder.subActions.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { sub ->
                            FocusAwareCard(
                                onClick = {
                                    onDismiss()
                                    sub.onClick()
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        sub.tint.copy(alpha = 0.25f),
                                        MaterialTheme.shapes.large
                                    )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = sub.tint.copy(alpha = 0.16f),
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(sub.icon, contentDescription = sub.titleAr, tint = sub.tint)
                                        }
                                    }
                                    Text(
                                        text = sub.titleAr,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = sub.subtitleAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
