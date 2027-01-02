package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import com.example.ui.theme.tvFocusable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.quran.QuranIndex
import com.example.data.quran.QuranTvBackdrop
import com.example.data.quran.QuranTvCatalog
import com.example.data.quran.QuranTvNatureEffect
import com.example.data.quran.QuranTvVerseBoxStyle
import com.example.data.quran.QuranWordTimingLoader
import com.example.data.quran.toArabicDigits
import com.example.ui.QuranTvState
import com.example.ui.theme.AmiriFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val CinemaBg = Color(0xFF141414)
private val CinemaBarBg = Color(0xFF1E1E1E)
private val SheetBg = Color(0xFFFBF9F4)
private val CardCream = Color(0xFFF4EFE4)
private val CardCreamBorder = Color(0xFFD6BE88)
private val ActiveGold = Color(0xFFF4C430)
private val ActiveGoldBorder = Color(0xFFC58A06)
private val DarkInk = Color(0xFF231F18)

private val quranTvTabs = listOf("آيات", "سورة", "جزء", "القارئ", "الخلفية", "الخط والمظهر")

private data class NatureParticle(
    val x: Float,
    val y: Float,
    val speed: Float,
    val size: Float,
    val phase: Float
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuranTvScreen(
    state: QuranTvState,
    onClose: () -> Unit,
    onSelectTab: (Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleTafsirOverlay: () -> Unit,
    onScrubToAyah: (Int) -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onSelectSurah: (Int) -> Unit,
    onSelectJuz: (Int) -> Unit,
    onSelectReciter: (String) -> Unit,
    onSelectBackdrop: (String) -> Unit,
    onSetFont: (String) -> Unit,
    onSetColor: (String) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetVerseVisible: (Boolean) -> Unit,
    onSetAyahNumberVisible: (Boolean) -> Unit,
    onSetVerseBoxStyle: (QuranTvVerseBoxStyle) -> Unit,
    onSetAyahDurationSec: (Float) -> Unit,
    onSetRecitationSpeed: (Float) -> Unit,
    onSetTransitionSpeedMs: (Int) -> Unit,
    onSetBackdropMotionSpeed: (Float) -> Unit,
    onSetBackdropDim: (Float) -> Unit,
    onSetWordHighlightEnabled: (Boolean) -> Unit = {},
    onSetPlayInBackground: (Boolean) -> Unit = {},
    onStopPlayback: () -> Unit = {},
    onImportCustomBackdrop: (Uri) -> Unit = {},
    onClearCustomBackdrop: () -> Unit = {},
    onClearCache: () -> Unit = {},
    onRefreshCacheStats: () -> Unit = {},
    onSetVerseAnimationStyle: (String) -> Unit = {}
) {
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onImportCustomBackdrop(uri)
    }

    var showRemoteSettingsMenu by remember { mutableStateOf(false) }
    val remoteFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        onRefreshCacheStats()
    }

    LaunchedEffect(state.isFullscreen, showRemoteSettingsMenu) {
        if (state.isFullscreen && !showRemoteSettingsMenu) {
            runCatching { remoteFocusRequester.requestFocus() }
        }
    }

    BackHandler {
        when {
            showRemoteSettingsMenu -> showRemoteSettingsMenu = false
            state.isSmartTv -> onClose()
            state.isFullscreen -> onToggleFullscreen()
            else -> onClose()
        }
    }

    val surah = remember(state.surahNumber) { QuranIndex.byNumber(state.surahNumber) }
    val currentAyah = state.verses.getOrNull(state.currentAyahIndex)
    val currentAyahNumber = currentAyah?.numberInSurah ?: (state.currentAyahIndex + 1)
    val currentJuz = remember(state.surahNumber, currentAyahNumber) {
        QuranTvCatalog.juzForPosition(state.surahNumber, currentAyahNumber)
    }
    val currentReciter = remember(state.reciterId) { QuranTvCatalog.reciterById(state.reciterId) }
    val currentBackdrop = remember(state.backdropId) { QuranTvCatalog.backdropById(state.backdropId) }
    val currentFont = remember(state.fontId) { QuranTvCatalog.fontById(state.fontId) }
    val currentColor = remember(state.colorId) { QuranTvCatalog.colorById(state.colorId) }
    val currentTafsir = state.tafsirByAyah[currentAyahNumber]

    Surface(
        color = CinemaBg,
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (state.isFullscreen) Modifier else Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
            )
            .focusRequester(remoteFocusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (keyEvent.key) {
                    Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                        if (!showRemoteSettingsMenu) {
                            showRemoteSettingsMenu = true
                            true
                        } else false
                    }
                    Key.Menu, Key.Settings, Key.Info -> {
                        showRemoteSettingsMenu = !showRemoteSettingsMenu
                        true
                    }
                    Key.DirectionLeft -> {
                        if (state.isFullscreen && !showRemoteSettingsMenu) {
                            onNextAyah()
                            true
                        } else false
                    }
                    Key.DirectionRight -> {
                        if (state.isFullscreen && !showRemoteSettingsMenu) {
                            onPrevAyah()
                            true
                        } else false
                    }
                    Key.MediaPlayPause -> {
                        onTogglePlayPause()
                        true
                    }
                    else -> false
                }
            }
            .testTag("quran_tv_screen")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 700.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (!state.isFullscreen) {
                    // Compact Cinema Top Bar with active Surah / Juz / Reciter / Quick Font button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CinemaBarBg)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.Tv,
                                contentDescription = null,
                                tint = ActiveGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "سورة ${surah.nameAr} • آية ${currentAyahNumber.toArabicDigits()} • جزء ${currentJuz.toArabicDigits()}",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { onSelectTab(5) },
                                modifier = Modifier.testTag("qtv_quick_font_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.TextFields,
                                    contentDescription = "تخصيص الخط والألوان والسرعة",
                                    tint = if (state.selectedTab == 5) ActiveGold else Color.White
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0x28F4C430)
                            ) {
                                Text(
                                    text = currentReciter.nameAr,
                                    color = ActiveGold,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Scenic 16:9 (or Fullscreen) Animated Quran TV Viewport
                val stageModifier = if (state.isFullscreen) {
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                } else {
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = 780.dp)
                        .aspectRatio(16f / 9f)
                }

                Box(
                    modifier = stageModifier
                        .background(Color.Black)
                        .clickable(enabled = state.isFullscreen && !showRemoteSettingsMenu) {
                            showRemoteSettingsMenu = true
                        }
                        .testTag("quran_tv_stage")
                ) {
                    QuranTvAnimatedBackdrop(
                        backdrop = currentBackdrop,
                        customBackdropUri = state.customBackdropUri,
                        isPlaying = state.isPlaying,
                        motionSpeed = state.backdropMotionSpeed,
                        modifier = Modifier.matchParentSize()
                    )

                    // User-adjustable Dim Vignette Scrim
                    val dimTop = (state.backdropDim * 0.65f).coerceIn(0.03f, 0.72f)
                    val dimMid = state.backdropDim.coerceIn(0.05f, 0.85f)
                    val dimBot = (state.backdropDim * 1.2f).coerceIn(0.08f, 0.92f)
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = dimTop),
                                        Color.Black.copy(alpha = dimMid),
                                        Color.Black.copy(alpha = dimBot)
                                    )
                                )
                            )
                    )

                    // Top Floating Toast Banner
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.statusBannerAr != null,
                        enter = fadeIn(tween(250)),
                        exit = fadeOut(tween(400)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 10.dp)
                    ) {
                        Surface(
                            color = Color(0xCC111111),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0x55F4C430))
                        ) {
                            Text(
                                text = state.statusBannerAr.orEmpty(),
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Offline Visual Auto-Advance Chip or Buffering Spinner
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (state.isBuffering || state.isLoadingVerses) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x99000000),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        color = ActiveGold,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else if (state.isOfflineVisualMode) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xAA000000)
                            ) {
                                Text(
                                    text = "عرض تلقائي (${state.ayahDurationSec.toInt().toArabicDigits()} ث)",
                                    color = ActiveGold,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Fullscreen & Quick Floating Controls Row (Font, Color, Backdrop, Fullscreen)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Quick Font Cycle
                        IconButton(
                            onClick = {
                                val list = QuranTvCatalog.fonts
                                val idx = list.indexOfFirst { it.id == state.fontId }
                                val next = list[(idx + 1).mod(list.size)]
                                onSetFont(next.id)
                            },
                            modifier = Modifier.testTag("qtv_quick_font_cycle")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x99000000),
                                border = BorderStroke(1.dp, Color(0x44FFFFFF)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("خط", color = ActiveGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Quick Color Cycle
                        IconButton(
                            onClick = {
                                val list = QuranTvCatalog.colors
                                val idx = list.indexOfFirst { it.id == state.colorId }
                                val next = list[(idx + 1).mod(list.size)]
                                onSetColor(next.id)
                            },
                            modifier = Modifier.testTag("qtv_quick_color_cycle")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(currentColor.textColorHex),
                                border = BorderStroke(1.5.dp, Color.White),
                                modifier = Modifier.size(22.dp)
                            ) {}
                        }

                        // Quick Nature Backdrop Cycle
                        IconButton(
                            onClick = {
                                val list = QuranTvCatalog.backdrops
                                val idx = list.indexOfFirst { it.id == state.backdropId }
                                val next = list[(idx + 1).mod(list.size)]
                                onSelectBackdrop(next.id)
                            },
                            modifier = Modifier.testTag("qtv_quick_backdrop_cycle")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x99000000),
                                border = BorderStroke(1.dp, Color(0x44FFFFFF)),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "تغيير الخلفية الطبيعية",
                                        tint = ActiveGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        // Fullscreen Expand / Collapse Toggle Button (48dp touch target)
                        IconButton(
                            onClick = onToggleFullscreen,
                            modifier = Modifier.testTag("quran_tv_fullscreen_btn")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0x88000000),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = if (state.isFullscreen) "تصغير الشاشة" else "ملء الشاشة",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Center Synchronized Ayah Zoom-Drift Display (respects visibility, font, color, size, style, transition speed)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = if (isWide) 48.dp else 20.dp, vertical = 26.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (state.isLoadingVerses && state.verses.isEmpty()) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = ActiveGold)
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "جاري تحميل سورة ${surah.nameAr}...",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        } else if (state.errorAr != null && state.verses.isEmpty()) {
                            Text(
                                text = state.errorAr,
                                color = Color(0xFFFFD5D5),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else if (currentAyah != null) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = state.verseVisible,
                                enter = fadeIn(tween(300)),
                                exit = fadeOut(tween(300))
                            ) {
                                val animMs = state.transitionSpeedMs.coerceIn(250, 1600)
                                val baseSize = if (state.isFullscreen) {
                                    (state.fontSizeSp + 6f).coerceAtMost(54f)
                                } else {
                                    when {
                                        currentAyah.textAr.length > 200 -> (state.fontSizeSp * 0.78f).coerceAtLeast(15f)
                                        currentAyah.textAr.length > 110 -> (state.fontSizeSp * 0.88f).coerceAtLeast(16f)
                                        else -> state.fontSizeSp
                                    }
                                }
                                val displayLineHeight = (baseSize * 1.62f).sp
                                val formattedAyah = if (state.ayahNumberVisible) {
                                    "${currentAyah.textAr}  ﴿${currentAyah.numberInSurah.toArabicDigits()}﴾"
                                } else {
                                    currentAyah.textAr
                                }

                                AnimatedContent(
                                    targetState = "${state.surahNumber}_${currentAyah.numberInSurah}_${state.fontId}_${state.colorId}_${state.verseAnimationStyle}_${state.ayahNumberVisible}",
                                    transitionSpec = {
                                        when (state.verseAnimationStyle) {
                                            "fade_smooth" -> {
                                                fadeIn(animationSpec = tween(animMs))
                                                    .togetherWith(fadeOut(animationSpec = tween((animMs * 0.8f).toInt())))
                                            }
                                            "slide_up" -> {
                                                (slideInVertically(animationSpec = tween(animMs)) { it / 3 } + fadeIn(animationSpec = tween(animMs)))
                                                    .togetherWith(slideOutVertically(animationSpec = tween((animMs * 0.8f).toInt())) { -it / 3 } + fadeOut(animationSpec = tween((animMs * 0.6f).toInt())))
                                            }
                                            "slide_horizontal" -> {
                                                (slideInHorizontally(animationSpec = tween(animMs)) { it / 3 } + fadeIn(animationSpec = tween(animMs)))
                                                    .togetherWith(slideOutHorizontally(animationSpec = tween((animMs * 0.8f).toInt())) { -it / 3 } + fadeOut(animationSpec = tween((animMs * 0.6f).toInt())))
                                            }
                                            "flip_3d" -> {
                                                (scaleIn(initialScale = 0.45f, animationSpec = tween(animMs)) + fadeIn(animationSpec = tween(animMs)))
                                                    .togetherWith(scaleOut(targetScale = 1.35f, animationSpec = tween((animMs * 0.8f).toInt())) + fadeOut(animationSpec = tween((animMs * 0.6f).toInt())))
                                            }
                                            "classic" -> {
                                                fadeIn(animationSpec = tween(animMs / 2))
                                                    .togetherWith(fadeOut(animationSpec = tween(animMs / 2)))
                                            }
                                            else -> { // "zoom_glow"
                                                (scaleIn(
                                                    initialScale = 0.72f,
                                                    animationSpec = tween(animMs)
                                                ) + fadeIn(animationSpec = tween((animMs * 0.75f).toInt()))).togetherWith(
                                                    scaleOut(
                                                        targetScale = 1.22f,
                                                        animationSpec = tween((animMs * 0.8f).toInt())
                                                    ) + slideOutVertically(animationSpec = tween((animMs * 0.8f).toInt())) { -it / 5 } +
                                                        fadeOut(animationSpec = tween((animMs * 0.6f).toInt()))
                                                )
                                            }
                                        }
                                    },
                                    label = "quran_tv_ayah_anim"
                                ) { _ ->
                                    val ayahWords = remember(currentAyah.textAr) {
                                        QuranWordTimingLoader.splitAyahWords(currentAyah.textAr)
                                    }
                                    val verseContent: @Composable () -> Unit = {
                                        if (state.wordHighlightEnabled && ayahWords.isNotEmpty()) {
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(
                                                    space = 6.dp,
                                                    alignment = Alignment.CenterHorizontally
                                                ),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ayahWords.forEachIndexed { wordIdx, word ->
                                                    val isActiveWord = wordIdx == state.currentWordIndex
                                                    Surface(
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (isActiveWord) Color(0x55F4C430) else Color.Transparent,
                                                        border = if (isActiveWord) BorderStroke(2.dp, ActiveGold) else null,
                                                        modifier = Modifier.testTag(if (isActiveWord) "qtv_active_word_box" else "qtv_word_$wordIdx")
                                                    ) {
                                                        Text(
                                                            text = word,
                                                            modifier = Modifier.padding(
                                                                horizontal = if (isActiveWord) 8.dp else 2.dp,
                                                                vertical = if (isActiveWord) 3.dp else 1.dp
                                                            ),
                                                            style = TextStyle(
                                                                fontFamily = currentFont.fontFamily,
                                                                fontSize = baseSize.sp,
                                                                lineHeight = displayLineHeight,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isActiveWord) ActiveGold else Color(currentColor.textColorHex),
                                                                textAlign = TextAlign.Center,
                                                                shadow = Shadow(
                                                                    color = Color(currentColor.shadowColorHex),
                                                                    offset = Offset(0f, 3f),
                                                                    blurRadius = 18f
                                                                )
                                                            )
                                                        )
                                                    }
                                                }
                                                if (state.ayahNumberVisible) {
                                                    Text(
                                                        text = "﴿${currentAyah.numberInSurah.toArabicDigits()}﴾",
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                                        style = TextStyle(
                                                            fontFamily = currentFont.fontFamily,
                                                            fontSize = (baseSize * 0.9f).sp,
                                                            lineHeight = displayLineHeight,
                                                            fontWeight = FontWeight.Bold,
                                                            color = ActiveGold
                                                        )
                                                    )
                                                }
                                            }
                                        } else {
                                            Text(
                                                text = formattedAyah,
                                                style = TextStyle(
                                                    fontFamily = currentFont.fontFamily,
                                                    fontSize = baseSize.sp,
                                                    lineHeight = displayLineHeight,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(currentColor.textColorHex),
                                                    textAlign = TextAlign.Center,
                                                    shadow = Shadow(
                                                        color = Color(currentColor.shadowColorHex),
                                                        offset = Offset(0f, 3f),
                                                        blurRadius = 18f
                                                    )
                                                )
                                            )
                                        }
                                    }

                                    when (state.verseBoxStyle) {
                                        QuranTvVerseBoxStyle.TRANSPARENT_GLOW -> verseContent()
                                        QuranTvVerseBoxStyle.GLASS_DARK -> {
                                            Surface(
                                                shape = RoundedCornerShape(18.dp),
                                                color = Color(0x9607090C),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    verseContent()
                                                }
                                            }
                                        }
                                        QuranTvVerseBoxStyle.GOLD_FRAME -> {
                                            Surface(
                                                shape = RoundedCornerShape(20.dp),
                                                color = Color(0xAA161209),
                                                border = BorderStroke(2.dp, ActiveGold),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Box(
                                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    verseContent()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Optional Tafsir Overlay inside bottom of stage
                    if (state.showTafsirOverlay && !currentTafsir.isNullOrBlank()) {
                        Surface(
                            color = Color(0xBA0D0D0D),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0x44F4C430)),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = currentTafsir,
                                color = Color(0xFFFFF4D2),
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    // Fullscreen Bottom Transport Overlay (with TV Settings Menu button)
                    if (state.isFullscreen && !showRemoteSettingsMenu) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 14.dp)
                                .background(Color(0x99000000), RoundedCornerShape(28.dp))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onPrevAyah,
                                modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                            ) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "الآية السابقة", tint = Color.White)
                            }
                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                            ) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = ActiveGold,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(
                                onClick = onNextAyah,
                                modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                            ) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "الآية التالية", tint = Color.White)
                            }
                            IconButton(
                                onClick = { showRemoteSettingsMenu = true },
                                modifier = Modifier
                                    .tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                                    .testTag("qtv_remote_settings_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = "قائمة إعدادات قرآن تي في",
                                    tint = ActiveGold
                                )
                            }
                        }
                    }

                    // Smart TV / Fullscreen Remote Settings Menu Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = state.isFullscreen && showRemoteSettingsMenu,
                        enter = fadeIn(tween(220)),
                        exit = fadeOut(tween(180)),
                        modifier = Modifier.matchParentSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x99000000))
                                .testTag("qtv_remote_settings_overlay"),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Surface(
                                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                                color = SheetBg,
                                border = BorderStroke(1.5.dp, ActiveGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 880.dp)
                                    .height(if (isWide) 390.dp else 430.dp)
                            ) {
                                Column(modifier = Modifier.fillMaxSize()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CinemaBarBg)
                                            .padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = ActiveGold)
                                            Spacer(Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "إعدادات قرآن تي في",
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "سورة ${surah.nameAr} • آية ${currentAyahNumber.toArabicDigits()} • ${currentReciter.nameAr}",
                                                    color = ActiveGold,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = onTogglePlayPause) {
                                                Icon(
                                                    if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                                    tint = ActiveGold
                                                )
                                            }
                                            TextButton(onClick = onClose) {
                                                Text("خروج", color = Color(0xFFFFB4AB))
                                            }
                                            IconButton(
                                                onClick = { showRemoteSettingsMenu = false },
                                                modifier = Modifier.testTag("qtv_remote_settings_close_btn")
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "إغلاق القائمة", tint = Color.White)
                                            }
                                        }
                                    }

                                    LazyRow(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color.White),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        items(quranTvTabs.size) { index ->
                                            val title = quranTvTabs[index]
                                            val selected = state.selectedTab == index
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier
                                                    .defaultMinSize(minWidth = 72.dp, minHeight = 48.dp)
                                                    .clickable { onSelectTab(index) }
                                                    .padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    text = title,
                                                    color = if (selected) DarkInk else Color(0xFF7B766B),
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    fontSize = 13.sp,
                                                    maxLines = 1
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Box(
                                                    modifier = Modifier
                                                        .width(42.dp)
                                                        .height(3.dp)
                                                        .background(
                                                            if (selected) ActiveGold else Color.Transparent,
                                                            RoundedCornerShape(2.dp)
                                                        )
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Color(0xFFE6DFCF))

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .padding(vertical = 6.dp)
                                    ) {
                                        when (state.selectedTab) {
                                            0 -> AyahControlTabPanel(
                                                surahNameAr = surah.nameAr,
                                                totalAyahs = surah.ayahCount,
                                                currentAyahNumber = currentAyahNumber,
                                                showTafsirOverlay = state.showTafsirOverlay,
                                                reciterNameAr = currentReciter.nameAr,
                                                juzNumber = currentJuz,
                                                onScrubToAyah = onScrubToAyah,
                                                onPrevAyah = onPrevAyah,
                                                onNextAyah = onNextAyah,
                                                onToggleTafsir = onToggleTafsirOverlay
                                            )
                                            1 -> SurahCarouselTabPanel(
                                                selectedSurahNumber = state.surahNumber,
                                                onSelectSurah = onSelectSurah
                                            )
                                            2 -> JuzCarouselTabPanel(
                                                activeJuzNumber = currentJuz,
                                                onSelectJuz = onSelectJuz
                                            )
                                            3 -> ReciterCarouselTabPanel(
                                                selectedReciterId = state.reciterId,
                                                onSelectReciter = onSelectReciter
                                            )
                                            4 -> BackdropCarouselTabPanel(
                                                selectedBackdropId = state.backdropId,
                                                customBackdropUri = state.customBackdropUri,
                                                onSelectBackdrop = onSelectBackdrop,
                                                onPickCustomPhoto = {
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                onClearCustomPhoto = onClearCustomBackdrop
                                            )
                                            else -> StyleAndMotionTabPanel(
                                                state = state,
                                                onSetFont = onSetFont,
                                                onSetColor = onSetColor,
                                                onSetFontSize = onSetFontSize,
                                                onSetVerseVisible = onSetVerseVisible,
                                                onSetAyahNumberVisible = onSetAyahNumberVisible,
                                                onSetWordHighlightEnabled = onSetWordHighlightEnabled,
                                                onSetVerseBoxStyle = onSetVerseBoxStyle,
                                                onSetAyahDurationSec = onSetAyahDurationSec,
                                                onSetRecitationSpeed = onSetRecitationSpeed,
                                                onSetTransitionSpeedMs = onSetTransitionSpeedMs,
                                                onSetBackdropMotionSpeed = onSetBackdropMotionSpeed,
                                                onSetBackdropDim = onSetBackdropDim,
                                                onSetPlayInBackground = onSetPlayInBackground,
                                                onStopPlayback = onStopPlayback,
                                                onClearCache = onClearCache,
                                                onRefreshCacheStats = onRefreshCacheStats,
                                                onSetVerseAnimationStyle = onSetVerseAnimationStyle
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!state.isFullscreen) {
                    // Cream / White Tab Strip & Selector Carousel
                    Surface(
                        color = SheetBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // 6 Scrollable Navigation Tabs: آيات | سورة | جزء | القارئ | الخلفية | الخط والمظهر
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                items(quranTvTabs.size) { index ->
                                    val title = quranTvTabs[index]
                                    val selected = state.selectedTab == index
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = Modifier
                                            .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                                            .clickable { onSelectTab(index) }
                                            .padding(horizontal = 10.dp)
                                            .testTag("quran_tv_tab_$index")
                                    ) {
                                        Text(
                                            text = title,
                                            color = if (selected) DarkInk else Color(0xFF7B766B),
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                            maxLines = 1
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(42.dp)
                                                .height(3.dp)
                                                .background(
                                                    if (selected) ActiveGold else Color.Transparent,
                                                    RoundedCornerShape(2.dp)
                                                )
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = Color(0xFFE6DFCF))

                            // Selected Tab Content Panel
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                when (state.selectedTab) {
                                    0 -> AyahControlTabPanel(
                                        surahNameAr = surah.nameAr,
                                        totalAyahs = surah.ayahCount,
                                        currentAyahNumber = currentAyahNumber,
                                        showTafsirOverlay = state.showTafsirOverlay,
                                        reciterNameAr = currentReciter.nameAr,
                                        juzNumber = currentJuz,
                                        onScrubToAyah = onScrubToAyah,
                                        onPrevAyah = onPrevAyah,
                                        onNextAyah = onNextAyah,
                                        onToggleTafsir = onToggleTafsirOverlay
                                    )

                                    1 -> SurahCarouselTabPanel(
                                        selectedSurahNumber = state.surahNumber,
                                        onSelectSurah = onSelectSurah
                                    )

                                    2 -> JuzCarouselTabPanel(
                                        activeJuzNumber = currentJuz,
                                        onSelectJuz = onSelectJuz
                                    )

                                    3 -> ReciterCarouselTabPanel(
                                        selectedReciterId = state.reciterId,
                                        onSelectReciter = onSelectReciter
                                    )

                                    4 -> BackdropCarouselTabPanel(
                                        selectedBackdropId = state.backdropId,
                                        customBackdropUri = state.customBackdropUri,
                                        onSelectBackdrop = onSelectBackdrop,
                                        onPickCustomPhoto = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        onClearCustomPhoto = onClearCustomBackdrop
                                    )

                                    else -> StyleAndMotionTabPanel(
                                        state = state,
                                        onSetFont = onSetFont,
                                        onSetColor = onSetColor,
                                        onSetFontSize = onSetFontSize,
                                        onSetVerseVisible = onSetVerseVisible,
                                        onSetAyahNumberVisible = onSetAyahNumberVisible,
                                        onSetWordHighlightEnabled = onSetWordHighlightEnabled,
                                        onSetVerseBoxStyle = onSetVerseBoxStyle,
                                        onSetAyahDurationSec = onSetAyahDurationSec,
                                        onSetRecitationSpeed = onSetRecitationSpeed,
                                        onSetTransitionSpeedMs = onSetTransitionSpeedMs,
                                        onSetBackdropMotionSpeed = onSetBackdropMotionSpeed,
                                        onSetBackdropDim = onSetBackdropDim,
                                        onSetPlayInBackground = onSetPlayInBackground,
                                        onStopPlayback = onStopPlayback,
                                        onClearCache = onClearCache,
                                        onRefreshCacheStats = onRefreshCacheStats,
                                        onSetVerseAnimationStyle = onSetVerseAnimationStyle
                                    )
                                }
                            }
                        }
                    }

                    // Dark Cinema Bottom Transport Bar (Close | Free Full Badge | Play/Pause)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CinemaBarBg)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("quran_tv_close_btn")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF2E2E2E),
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "إغلاق قرآن تي في",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color(0x22F4C430),
                            border = BorderStroke(1.dp, Color(0x66F4C430)),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ActiveGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "مجاني بالكامل • ${currentFont.titleAr} • ${currentBackdrop.titleAr}",
                                    color = Color(0xFFFFF3C4),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onTogglePlayPause,
                            modifier = Modifier.testTag("quran_tv_play_pause_btn")
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ActiveGold,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل التلاوة",
                                        tint = DarkInk,
                                        modifier = Modifier.size(24.dp)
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

@Composable
private fun QuranTvAnimatedBackdrop(
    backdrop: QuranTvBackdrop,
    customBackdropUri: String?,
    isPlaying: Boolean,
    motionSpeed: Float,
    modifier: Modifier = Modifier
) {
    val activeMotion = isPlaying && motionSpeed > 0.05f
    val infinite = rememberInfiniteTransition(label = "qtv_backdrop_motion")
    val scale by infinite.animateFloat(
        initialValue = 1.03f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qtv_scale"
    )
    val panX by infinite.animateFloat(
        initialValue = -16f,
        targetValue = 16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "qtv_panx"
    )

    // Continuous 60fps nature motion phase scaled smoothly by motionSpeed
    var phase by remember(backdrop.id) { mutableFloatStateOf(0f) }
    LaunchedEffect(activeMotion, motionSpeed, backdrop.effect) {
        if (!activeMotion || backdrop.effect == QuranTvNatureEffect.KEN_BURNS_PHOTO) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                    phase += dt * motionSpeed
                }
                lastNanos = frameNanos
            }
        }
    }

    val particles = remember(backdrop.effect) {
        val rng = Random(backdrop.effect.ordinal * 9137 + 19)
        List(58) {
            NatureParticle(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.9f,
                size = 0.6f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(backdrop.drawableRes)
    } else {
        null
    }

    Box(modifier = modifier) {
        AsyncImage(
            model = customBackdropUri ?: backdrop.drawableRes,
            contentDescription = backdrop.titleAr,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (activeMotion) {
                        val mult = motionSpeed.coerceIn(0.4f, 1.8f)
                        scaleX = 1.02f + (scale - 1.02f) * mult.coerceAtMost(1.25f)
                        scaleY = scaleX
                        translationX = panX * mult
                    } else {
                        scaleX = 1.05f
                        scaleY = 1.05f
                    }
                }
        )

        if (backdrop.effect != QuranTvNatureEffect.KEN_BURNS_PHOTO) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                when (backdrop.effect) {
                    QuranTvNatureEffect.ANIMATED_WATERFALL_MIST,
                    QuranTvNatureEffect.ANIMATED_AURORA_BOREALIS,
                    QuranTvNatureEffect.ANIMATED_DESERT_SANDSTORM,
                    QuranTvNatureEffect.ANIMATED_SUNRISE_RAYS,
                    QuranTvNatureEffect.ANIMATED_FALLING_LEAVES -> {
                        val particleColor = when (backdrop.effect) {
                            QuranTvNatureEffect.ANIMATED_WATERFALL_MIST -> Color(0xB8E7F7FF)
                            QuranTvNatureEffect.ANIMATED_AURORA_BOREALIS -> Color(0xB850FFC8)
                            QuranTvNatureEffect.ANIMATED_DESERT_SANDSTORM -> Color(0xB8E9B35E)
                            QuranTvNatureEffect.ANIMATED_SUNRISE_RAYS -> Color(0xB8FFD27A)
                            QuranTvNatureEffect.ANIMATED_FALLING_LEAVES -> Color(0xB8E7A748)
                            else -> Color.White
                        }
                        particles.take(36).forEach { p ->
                            val progress = (p.y + phase * p.speed * 0.16f) % 1f
                            val drift = sin(phase + p.phase) * 18f
                            drawCircle(
                                color = particleColor.copy(
                                    alpha = particleColor.alpha * (0.45f + 0.55f * kotlin.math.abs(sin(phase + p.phase)))
                                ),
                                radius = 2.8f * p.size,
                                center = Offset((p.x * w + drift + w) % w, progress * h)
                            )
                        }
                    }
                    QuranTvNatureEffect.ANIMATED_RAIN_FOREST -> {
                        particles.forEach { p ->
                            val py = ((p.y + phase * p.speed * 0.72f) % 1f) * h
                            val px = ((p.x + phase * 0.08f) % 1f) * w
                            val streakLen = 18f * p.size
                            drawLine(
                                color = Color(0x70D8F3FF),
                                start = Offset(px, py),
                                end = Offset(px - streakLen * 0.25f, py + streakLen),
                                strokeWidth = 1.6f * p.size,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    QuranTvNatureEffect.ANIMATED_SNOW_PEAKS -> {
                        particles.forEach { p ->
                            val py = ((p.y + phase * p.speed * 0.18f) % 1f) * h
                            val sway = sin(phase * 1.4f + p.phase) * 16f
                            val px = ((p.x * w + sway) + w) % w
                            drawCircle(
                                color = Color(0xB8FFFFFF),
                                radius = 2.6f * p.size,
                                center = Offset(px, py)
                            )
                        }
                    }
                    QuranTvNatureEffect.ANIMATED_STARFIELD_NIGHT -> {
                        particles.forEachIndexed { idx, p ->
                            val twinkle = 0.35f + 0.65f * ((sin(phase * 2.2f * p.speed + p.phase) + 1f) * 0.5f)
                            val cx = ((p.x + phase * 0.012f * p.speed) % 1f) * w
                            val cy = p.y * h * 0.85f
                            val radius = if (idx % 7 == 0) 3.4f * p.size else 1.8f * p.size
                            drawCircle(
                                color = Color(0xFFFFF4D2).copy(alpha = twinkle.coerceIn(0.15f, 0.95f)),
                                radius = radius,
                                center = Offset(cx, cy)
                            )
                        }
                        // Periodic gentle shooting star
                        val cometT = (phase * 0.22f) % 1f
                        if (cometT < 0.35f) {
                            val tNorm = cometT / 0.35f
                            val startX = w * (0.85f - tNorm * 0.55f)
                            val startY = h * (0.12f + tNorm * 0.28f)
                            drawLine(
                                brush = Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                                    start = Offset(startX, startY),
                                    end = Offset(startX + 48f, startY - 24f)
                                ),
                                start = Offset(startX, startY),
                                end = Offset(startX + 48f, startY - 24f),
                                strokeWidth = 2.4f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    QuranTvNatureEffect.ANIMATED_SPRING_FIREFLIES -> {
                        particles.take(36).forEach { p ->
                            val driftY = (1f - ((p.y + phase * p.speed * 0.11f) % 1f)) * h
                            val driftX = (p.x * w + sin(phase * 1.1f + p.phase) * 28f + w) % w
                            val glow = 0.35f + 0.65f * ((sin(phase * 2.5f + p.phase) + 1f) * 0.5f)
                            drawCircle(
                                color = Color(0xFFF6D55C).copy(alpha = 0.22f * glow),
                                radius = 11f * p.size,
                                center = Offset(driftX, driftY)
                            )
                            drawCircle(
                                color = Color(0xFFFFF7B8).copy(alpha = 0.85f * glow),
                                radius = 2.8f * p.size,
                                center = Offset(driftX, driftY)
                            )
                        }
                    }
                    QuranTvNatureEffect.ANIMATED_OCEAN_WAVES -> {
                        val waveColors = listOf(Color(0x3643BCCD), Color(0x286BE0F0), Color(0x22FFFFFF))
                        waveColors.forEachIndexed { layer, waveColor ->
                            val path = Path()
                            val baseH = h * (0.64f + layer * 0.1f)
                            val amp = 10f + layer * 4f
                            path.moveTo(0f, h)
                            path.lineTo(0f, baseH)
                            val steps = 28
                            for (i in 0..steps) {
                                val xPos = w * (i.toFloat() / steps)
                                val angle = (i.toFloat() / steps) * 2f * PI.toFloat() * (1.8f + layer * 0.5f) + phase * (1.6f - layer * 0.3f)
                                val yPos = baseH + sin(angle) * amp + cos(angle * 0.6f) * (amp * 0.35f)
                                path.lineTo(xPos, yPos)
                            }
                            path.lineTo(w, h)
                            path.close()
                            drawPath(path = path, color = waveColor)
                            // Shimmer crest
                            drawPath(
                                path = path,
                                color = Color.White.copy(alpha = 0.18f),
                                style = Stroke(width = 1.6f)
                            )
                        }
                    }
                    QuranTvNatureEffect.KEN_BURNS_PHOTO -> Unit
                }
            }
        }
    }
}

@Composable
private fun AyahControlTabPanel(
    surahNameAr: String,
    totalAyahs: Int,
    currentAyahNumber: Int,
    showTafsirOverlay: Boolean,
    reciterNameAr: String,
    juzNumber: Int,
    onScrubToAyah: (Int) -> Unit,
    onPrevAyah: () -> Unit,
    onNextAyah: () -> Unit,
    onToggleTafsir: () -> Unit
) {
    var sliderDraft by remember(currentAyahNumber, surahNameAr) {
        mutableFloatStateOf(currentAyahNumber.toFloat())
    }
    val safeMax = totalAyahs.coerceAtLeast(1).toFloat()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CardCream,
                border = BorderStroke(1.dp, CardCreamBorder)
            ) {
                Text(
                    text = "آية ${sliderDraft.toInt().coerceIn(1, totalAyahs).toArabicDigits()}",
                    color = DarkInk,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp)
            ) {
                Slider(
                    value = sliderDraft.coerceIn(1f, safeMax),
                    onValueChange = { sliderDraft = it },
                    onValueChangeFinished = {
                        onScrubToAyah(sliderDraft.toInt().coerceIn(1, totalAyahs))
                    },
                    valueRange = 1f..safeMax,
                    colors = SliderDefaults.colors(
                        thumbColor = ActiveGoldBorder,
                        activeTrackColor = ActiveGold,
                        inactiveTrackColor = Color(0xFFDED7C7)
                    ),
                    modifier = Modifier.testTag("quran_tv_ayah_slider")
                )
                Text(
                    text = "($surahNameAr)  ${totalAyahs.toArabicDigits()} آية",
                    color = Color(0xFF6B6559),
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            IconButton(
                onClick = onToggleTafsir,
                modifier = Modifier.testTag("quran_tv_tafsir_toggle")
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (showTafsirOverlay) ActiveGold else CardCream,
                    border = BorderStroke(1.dp, if (showTafsirOverlay) ActiveGoldBorder else CardCreamBorder),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Rounded.Language,
                            contentDescription = "عرض التفسير على الشاشة",
                            tint = DarkInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = onPrevAyah,
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(1.dp, CardCreamBorder),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = null, tint = DarkInk)
                    Spacer(Modifier.width(4.dp))
                    Text("السابقة", color = DarkInk, fontWeight = FontWeight.SemiBold)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "الشيخ $reciterNameAr",
                    color = DarkInk,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "الجزء ${juzNumber.toArabicDigits()} • انتقال تلقائي للآيات",
                    color = Color(0xFF6B6559),
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Surface(
                onClick = onNextAyah,
                shape = RoundedCornerShape(14.dp),
                color = ActiveGold,
                border = BorderStroke(1.dp, ActiveGoldBorder),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("التالية", color = DarkInk, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = DarkInk)
                }
            }
        }
    }
}

@Composable
private fun SurahCarouselTabPanel(
    selectedSurahNumber: Int,
    onSelectSurah: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedSurahNumber) {
        val idx = (selectedSurahNumber - 1).coerceIn(0, QuranIndex.surahs.lastIndex)
        listState.animateScrollToItem(idx)
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(QuranIndex.surahs, key = { it.number }) { surah ->
            val selected = surah.number == selectedSurahNumber
            Surface(
                onClick = { onSelectSurah(surah.number) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) ActiveGold else CardCream,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) ActiveGoldBorder else CardCreamBorder
                ),
                shadowElevation = if (selected) 4.dp else 0.dp,
                modifier = Modifier
                    .width(108.dp)
                    .height(104.dp)
                    .testTag("qtv_surah_${surah.number}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = surah.number.toArabicDigits(),
                        color = if (selected) DarkInk else Color(0xFF8B6B24),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = surah.nameAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${surah.ayahCount.toArabicDigits()} آية • ${surah.revelationTypeAr}",
                        color = if (selected) Color(0xFF3E2D00) else Color(0xFF7B7363),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun JuzCarouselTabPanel(
    activeJuzNumber: Int,
    onSelectJuz: (Int) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(activeJuzNumber) {
        val idx = (activeJuzNumber - 1).coerceIn(0, QuranTvCatalog.juzList.lastIndex)
        listState.animateScrollToItem(idx)
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(QuranTvCatalog.juzList, key = { it.number }) { juz ->
            val selected = juz.number == activeJuzNumber
            val startSurah = QuranIndex.byNumber(juz.startSurah)
            Surface(
                onClick = { onSelectJuz(juz.number) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) ActiveGold else CardCream,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) ActiveGoldBorder else CardCreamBorder
                ),
                shadowElevation = if (selected) 4.dp else 0.dp,
                modifier = Modifier
                    .width(108.dp)
                    .height(104.dp)
                    .testTag("qtv_juz_${juz.number}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الجزء ${juz.number.toArabicDigits()}",
                        color = if (selected) DarkInk else Color(0xFF8B6B24),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = juz.ordinalAr,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = startSurah.nameAr,
                        color = if (selected) Color(0xFF3E2D00) else Color(0xFF7B7363),
                        fontSize = 10.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ReciterCarouselTabPanel(
    selectedReciterId: String,
    onSelectReciter: (String) -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(selectedReciterId) {
        val idx = QuranTvCatalog.reciters.indexOfFirst { it.id == selectedReciterId }.coerceAtLeast(0)
        listState.animateScrollToItem(idx)
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        items(QuranTvCatalog.reciters, key = { it.id }) { reciter ->
            val selected = reciter.id == selectedReciterId
            Surface(
                onClick = { onSelectReciter(reciter.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) ActiveGold else Color.White,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) ActiveGoldBorder else CardCreamBorder
                ),
                shadowElevation = if (selected) 4.dp else 1.dp,
                modifier = Modifier
                    .width(114.dp)
                    .height(114.dp)
                    .testTag("qtv_reciter_${reciter.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(reciter.accentHex),
                        border = BorderStroke(2.dp, if (selected) Color.White else ActiveGold),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.RecordVoiceOver,
                                contentDescription = reciter.nameAr,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Text(
                        text = reciter.nameAr,
                        color = DarkInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        lineHeight = 14.sp,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = reciter.styleAr,
                        color = if (selected) Color(0xFF423100) else Color(0xFF7B7363),
                        fontSize = 9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BackdropCarouselTabPanel(
    selectedBackdropId: String,
    customBackdropUri: String?,
    onSelectBackdrop: (String) -> Unit,
    onPickCustomPhoto: () -> Unit,
    onClearCustomPhoto: () -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        item(key = "custom_photo_picker") {
            Surface(
                onClick = onPickCustomPhoto,
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(
                    width = if (customBackdropUri != null) 2.5.dp else 1.dp,
                    color = if (customBackdropUri != null) ActiveGold else CardCreamBorder
                ),
                modifier = Modifier
                    .width(136.dp)
                    .height(106.dp)
                    .testTag("qtv_pick_custom_backdrop_btn")
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Image,
                            contentDescription = "صورة خلفية مخصصة",
                            tint = ActiveGoldBorder,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (customBackdropUri != null) "تغيير صورتك" else "صورة من جهازك",
                            color = DarkInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                    if (customBackdropUri != null) {
                        IconButton(
                            onClick = onClearCustomPhoto,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "إزالة الصورة المخصصة",
                                tint = Color(0xFFB3261E),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
        items(QuranTvCatalog.backdrops, key = { it.id }) { backdrop ->
            val selected = backdrop.id == selectedBackdropId
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(backdrop.drawableRes)
            } else {
                null
            }
            Surface(
                onClick = { onSelectBackdrop(backdrop.id) },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    width = if (selected) 3.dp else 1.dp,
                    color = if (selected) ActiveGold else CardCreamBorder
                ),
                shadowElevation = if (selected) 5.dp else 1.dp,
                modifier = Modifier
                    .width(164.dp)
                    .height(106.dp)
                    .testTag("qtv_backdrop_${backdrop.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = backdrop.drawableRes,
                        contentDescription = backdrop.titleAr,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xC2000000))
                                )
                            )
                    )
                    if (selected) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "محددة",
                            tint = ActiveGold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(20.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (backdrop.effect != QuranTvNatureEffect.KEN_BURNS_PHOTO) Color(0xCC1E6A4E) else Color(0x991E1E1E),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    ) {
                        Text(
                            text = backdrop.isLiveAnimatedLabel,
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = backdrop.titleAr,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "مجاني",
                            color = ActiveGold,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StyleAndMotionTabPanel(
    state: QuranTvState,
    onSetFont: (String) -> Unit,
    onSetColor: (String) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetVerseVisible: (Boolean) -> Unit,
    onSetAyahNumberVisible: (Boolean) -> Unit,
    onSetWordHighlightEnabled: (Boolean) -> Unit,
    onSetVerseBoxStyle: (QuranTvVerseBoxStyle) -> Unit,
    onSetAyahDurationSec: (Float) -> Unit,
    onSetRecitationSpeed: (Float) -> Unit,
    onSetTransitionSpeedMs: (Int) -> Unit,
    onSetBackdropMotionSpeed: (Float) -> Unit,
    onSetBackdropDim: (Float) -> Unit,
    onSetPlayInBackground: (Boolean) -> Unit,
    onStopPlayback: () -> Unit,
    onClearCache: () -> Unit,
    onRefreshCacheStats: () -> Unit,
    onSetVerseAnimationStyle: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("qtv_style_panel"),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 0. Background Playback & Offline Cache Management
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(1.dp, CardCreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تشغيل في الخلفية بعد الخروج", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("استمرار صوت التلاوة مع شريط تحكم عائم في التطبيق", color = Color(0xFF6B6559), fontSize = 11.sp)
                        }
                        Switch(
                            checked = state.playInBackground,
                            onCheckedChange = onSetPlayInBackground,
                            modifier = Modifier.testTag("qtv_background_play_switch")
                        )
                    }
                    HorizontalDivider(color = CardCreamBorder.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ملفات التلاوة المحفوظة بدون إنترنت", color = DarkInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(
                                "${state.cachedFilesCount.toArabicDigits()} ملف • ${state.cacheSizeText}",
                                color = Color(0xFF6B6559),
                                fontSize = 11.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onRefreshCacheStats) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "تحديث الذاكرة", tint = DarkInk)
                            }
                            if (state.cachedFilesCount > 0) {
                                IconButton(onClick = onClearCache) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "مسح التخزين المؤقت", tint = Color(0xFFB3261E))
                                }
                            }
                        }
                    }
                    if (state.isPlaying || state.isBackgroundActive) {
                        OutlinedButton(
                            onClick = onStopPlayback,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, tint = Color(0xFFB3261E))
                            Spacer(Modifier.width(6.dp))
                            Text("إيقاف التلاوة نهائياً", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 1. Visibility Toggles (إظهار الآيات ورقم الآية)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(1.dp, CardCreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("إظهار نص الآيات على الشاشة", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("أو إخفاؤها للاستماع ومشاهدة الطبيعة فقط", color = Color(0xFF6B6559), fontSize = 11.sp)
                        }
                        Switch(
                            checked = state.verseVisible,
                            onCheckedChange = onSetVerseVisible,
                            modifier = Modifier.testTag("qtv_verse_visible_switch")
                        )
                    }
                    HorizontalDivider(color = CardCreamBorder.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("إظهار رقم الآية ﴿١﴾", color = DarkInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Switch(
                            checked = state.ayahNumberVisible,
                            onCheckedChange = onSetAyahNumberVisible,
                            modifier = Modifier.testTag("qtv_ayah_number_switch")
                        )
                    }
                    HorizontalDivider(color = CardCreamBorder.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("مربع تتبع الكلمة المنطوقة", color = DarkInk, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("ينتقل الإطار الذهبي تلقائياً من كلمة لأخرى مع تلاوة الشيخ", color = Color(0xFF6B6559), fontSize = 11.sp)
                        }
                        Switch(
                            checked = state.wordHighlightEnabled,
                            onCheckedChange = onSetWordHighlightEnabled,
                            modifier = Modifier.testTag("qtv_word_highlight_switch")
                        )
                    }
                }
            }
        }

        // 2. Font Family Selection (7 خطوط قرآنية وعربية)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("الخط القرآني ونوع الكتابة:", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranTvCatalog.fonts, key = { it.id }) { fontOpt ->
                        val selected = fontOpt.id == state.fontId
                        Surface(
                            onClick = { onSetFont(fontOpt.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ActiveGold else Color.White,
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) ActiveGoldBorder else CardCreamBorder
                            ),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 104.dp, minHeight = 76.dp)
                                .testTag("qtv_font_${fontOpt.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = fontOpt.sampleAr,
                                    fontFamily = fontOpt.fontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkInk
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = fontOpt.titleAr,
                                    fontSize = 11.sp,
                                    color = if (selected) DarkInk else Color(0xFF6B6559),
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Verse Text Color & Box Style
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("لون خط الآيات:", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(QuranTvCatalog.colors, key = { it.id }) { colorOpt ->
                        val selected = colorOpt.id == state.colorId
                        Surface(
                            onClick = { onSetColor(colorOpt.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) ActiveGold else Color.White,
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) ActiveGoldBorder else CardCreamBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("qtv_color_${colorOpt.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(colorOpt.textColorHex),
                                    border = BorderStroke(1.5.dp, Color(0xFF555555)),
                                    modifier = Modifier.size(22.dp)
                                ) {}
                                Text(colorOpt.titleAr, color = DarkInk, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Text("إطار وخلفية الآية:", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranTvVerseBoxStyle.entries) { style ->
                        FilterChip(
                            selected = state.verseBoxStyle == style,
                            onClick = { onSetVerseBoxStyle(style) },
                            label = { Text(style.titleAr) }
                        )
                    }
                }
            }
        }

        // 4. Font Size Control (حجم الخط 16..48)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardCream,
                border = BorderStroke(1.dp, CardCreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "حجم خط الآيات: ${state.fontSizeSp.toInt().toArabicDigits()} درجة",
                            color = DarkInk,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Row {
                            IconButton(onClick = { onSetFontSize(state.fontSizeSp - 2f) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "تصغير الخط", tint = DarkInk)
                            }
                            IconButton(onClick = { onSetFontSize(state.fontSizeSp + 2f) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "تكبير الخط", tint = DarkInk)
                            }
                        }
                    }
                    Slider(
                        value = state.fontSizeSp.coerceIn(16f, 48f),
                        onValueChange = onSetFontSize,
                        valueRange = 16f..48f,
                        colors = SliderDefaults.colors(
                            thumbColor = ActiveGoldBorder,
                            activeTrackColor = ActiveGold,
                            inactiveTrackColor = Color(0xFFDED7C7)
                        ),
                        modifier = Modifier.testTag("qtv_font_size_slider")
                    )
                }
            }
        }

        // 5. Speed Controls: Ayah Duration, Recitation Speed, Transition Animation, Nature Motion Speed, Dim
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, CardCreamBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "مدة بقاء الآية (للعرض الصامت): ${state.ayahDurationSec.toInt().toArabicDigits()} ثوانٍ",
                        color = DarkInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = state.ayahDurationSec.coerceIn(2f, 20f),
                        onValueChange = onSetAyahDurationSec,
                        valueRange = 2f..20f,
                        colors = SliderDefaults.colors(thumbColor = ActiveGoldBorder, activeTrackColor = ActiveGold)
                    )

                    Text(
                        text = "سرعة التلاوة والصوت: ${String.format("%.2f", state.recitationSpeed)}x",
                        color = DarkInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = state.recitationSpeed.coerceIn(0.6f, 1.8f),
                        onValueChange = onSetRecitationSpeed,
                        valueRange = 0.6f..1.8f,
                        colors = SliderDefaults.colors(thumbColor = ActiveGoldBorder, activeTrackColor = ActiveGold)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(0.75f, 1.0f, 1.25f, 1.5f)) { speed ->
                            FilterChip(
                                selected = kotlin.math.abs(state.recitationSpeed - speed) < 0.05f,
                                onClick = { onSetRecitationSpeed(speed) },
                                label = { Text("${speed}x") }
                            )
                        }
                    }

                    Text("سرعة ظهور وانتقال الآيات:", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf(350 to "سريع", 700 to "متوسط", 1200 to "هادئ مريح")) { (ms, label) ->
                            FilterChip(
                                selected = kotlin.math.abs(state.transitionSpeedMs - ms) <= 150,
                                onClick = { onSetTransitionSpeedMs(ms) },
                                label = { Text(label) },
                                modifier = Modifier.tvFocusable(shape = RoundedCornerShape(10.dp), focusedScale = 1.08f)
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Text("نوع أنميشن وحركة ظهور الآيات:", color = DarkInk, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val animStyles = listOf(
                        "zoom_glow" to "تكبير وتوهج سينمائي",
                        "fade_smooth" to "تلاشي ناعم هادئ",
                        "slide_up" to "صعود عمودي متدرج",
                        "slide_horizontal" to "انزلاق أفقي سلس",
                        "flip_3d" to "نبض وتدوير بارز",
                        "classic" to "انتقال كلاسيكي سريع"
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(animStyles) { (id, label) ->
                            val isSelected = state.verseAnimationStyle == id
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSetVerseAnimationStyle(id) },
                                label = { Text(label) },
                                modifier = Modifier
                                    .tvFocusable(shape = RoundedCornerShape(10.dp), focusedScale = 1.09f)
                                    .testTag("qtv_anim_$id")
                            )
                        }
                    }

                    Text(
                        text = "سرعة حركة الطبيعة والغيوم: ${if (state.backdropMotionSpeed < 0.08f) "ثابت" else "${String.format("%.1f", state.backdropMotionSpeed)}x"}",
                        color = DarkInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = state.backdropMotionSpeed.coerceIn(0f, 2.2f),
                        onValueChange = onSetBackdropMotionSpeed,
                        valueRange = 0f..2.2f,
                        colors = SliderDefaults.colors(thumbColor = ActiveGoldBorder, activeTrackColor = ActiveGold)
                    )

                    Text(
                        text = "درجة تعتيم الخلفية لوضوح الآية: ${(state.backdropDim * 100).toInt().toArabicDigits()}%",
                        color = DarkInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Slider(
                        value = state.backdropDim.coerceIn(0.05f, 0.85f),
                        onValueChange = onSetBackdropDim,
                        valueRange = 0.05f..0.85f,
                        colors = SliderDefaults.colors(thumbColor = ActiveGoldBorder, activeTrackColor = ActiveGold)
                    )
                }
            }
        }
    }
}
