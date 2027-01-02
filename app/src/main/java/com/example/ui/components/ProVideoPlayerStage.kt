package com.example.ui.components

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import com.example.ui.theme.tvFocusable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.PlayerView
import com.example.data.audio.VideoItem
import com.example.data.audio.formatMillis
import com.example.data.quran.toArabicDigits
import com.example.ui.theme.LiveRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class VideoAspectMode(
    val labelAr: String,
    val ratio: Float,
    val resizeMode: Int
) {
    FIT_16_9("١٦:٩ قياسي", 16f / 9f, 0),       // AspectRatioFrameLayout.RESIZE_MODE_FIT
    ZOOM_FILL("تكبير وملء", 16f / 9f, 4),      // AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    STRETCH_FILL("تمديد كامل", 16f / 9f, 3),    // AspectRatioFrameLayout.RESIZE_MODE_FILL
    CINEMA_21_9("سينما ٢١:٩", 21f / 9f, 1),    // AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
    CLASSIC_4_3("كلاسيكي ٤:٣", 4f / 3f, 0)
}

enum class VideoQualityPreset(val labelAr: String, val maxWidth: Int, val maxHeight: Int) {
    AUTO("تلقائي", Int.MAX_VALUE, Int.MAX_VALUE),
    HIGH("عالية HD", 1920, 1080),
    MEDIUM("متوسطة 480p", 854, 480),
    SAVER("توفير 360p", 640, 360)
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(UnstableApi::class)
@Composable
fun ProVideoPlayerStage(
    video: VideoItem,
    isWide: Boolean,
    onPickVideo: () -> Unit,
    onPrevChannel: () -> Unit = {},
    onNextChannel: () -> Unit = {},
    onSyncChannels: () -> Unit = {},
    isSyncingChannels: Boolean = false,
    onListenAudioFallback: (() -> Unit)? = null,
    allChannels: List<VideoItem> = emptyList(),
    onSelectChannel: (VideoItem) -> Unit = {},
    onAddCustomUrl: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val candidateUrls = remember(video) { video.allCandidateUrls() }

    var candidateIndex by remember(video.id, candidateUrls) { mutableIntStateOf(0) }
    var retryNonce by remember(video.id) { mutableIntStateOf(0) }
    var isPlaying by remember(video.id) { mutableStateOf(false) }
    var isBuffering by remember(video.id) { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var audioOnlyMode by remember { mutableStateOf(false) }
    var isEmbeddedWebActive by remember(video.id) { mutableStateOf(false) }
    var isLooping by remember { mutableStateOf(false) }
    var isLandscapeForced by remember { mutableStateOf(false) }
    var videoVolume by remember { mutableFloatStateOf(1.0f) }
    var videoBrightness by remember { mutableFloatStateOf(1.0f) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var aspectMode by remember { mutableStateOf(VideoAspectMode.FIT_16_9) }
    var qualityPreset by remember { mutableStateOf(VideoQualityPreset.AUTO) }
    var sleepTimerMinutes by remember { mutableStateOf<Int?>(null) }
    var sleepRemainingSec by remember { mutableIntStateOf(0) }

    var isFullScreenDialog by remember { mutableStateOf(false) }
    var isControlsLocked by remember { mutableStateOf(false) }
    var showAdvancedDrawer by remember { mutableStateOf(true) }
    var showQuickChannelsDrawer by remember { mutableStateOf(true) }
    var showRemotePlayerSettings by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var hideTimeoutSeconds by remember { mutableIntStateOf(5) } // default 5 seconds
    var positionMs by remember(video.id) { mutableLongStateOf(0L) }
    var durationMs by remember(video.id) { mutableLongStateOf(0L) }
    var abStartMs by remember(video.id) { mutableStateOf<Long?>(null) }
    var abEndMs by remember(video.id) { mutableStateOf<Long?>(null) }
    var errorMsg by remember(video.id, candidateIndex, retryNonce) { mutableStateOf<String?>(null) }

    // Auto-hide controls after timeout seconds of inactivity when playing
    LaunchedEffect(controlsVisible, hideTimeoutSeconds, isPlaying, isControlsLocked) {
        if (controlsVisible && isPlaying && !isControlsLocked) {
            delay(hideTimeoutSeconds * 1000L)
            controlsVisible = false
        }
    }

    val activeUrl = candidateUrls.getOrElse(candidateIndex) { video.streamUrl }

    val okHttpClient = remember {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val exoPlayer = remember {
        val httpFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                playWhenReady = true
            }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                exoPlayer.release()
                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    // Track Media3 player callbacks & automatic candidate fallback
    DisposableEffect(exoPlayer, candidateUrls, candidateIndex) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    errorMsg = null
                    val dur = exoPlayer.duration
                    if (dur != C.TIME_UNSET && dur > 0) durationMs = dur
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (candidateIndex + 1 < candidateUrls.size) {
                    // Try next fallback server immediately
                    candidateIndex += 1
                } else {
                    isBuffering = false
                    isPlaying = false
                    errorMsg = "تعذّر تشغيل السيرفر (${error.errorCodeName}). تم توفير سيرفرات احتياطية ومشغل ويب مدمج."
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // Load active URL whenever channel, candidateIndex, or manual retry changes
    LaunchedEffect(activeUrl, retryNonce, isEmbeddedWebActive) {
        if (isEmbeddedWebActive) {
            exoPlayer.pause()
            return@LaunchedEffect
        }
        isBuffering = true
        errorMsg = null
        val uri = Uri.parse(activeUrl)
        val itemBuilder = MediaItem.Builder().setUri(uri)
        if (activeUrl.contains(".m3u8", ignoreCase = true)) {
            itemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        exoPlayer.setMediaItem(itemBuilder.build())
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Apply volume, speed, repeat, quality & audio-only track parameters
    LaunchedEffect(isMuted, videoVolume, playbackSpeed, isLooping, qualityPreset, audioOnlyMode) {
        exoPlayer.volume = if (isMuted) 0f else videoVolume.coerceIn(0f, 1f)
        if (!video.isLive) {
            exoPlayer.setPlaybackSpeed(playbackSpeed)
        } else {
            exoPlayer.setPlaybackSpeed(1.0f)
        }
        exoPlayer.repeatMode = if (isLooping) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
        val paramsBuilder = exoPlayer.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, audioOnlyMode)
        if (qualityPreset == VideoQualityPreset.AUTO) {
            paramsBuilder.clearVideoSizeConstraints()
        } else {
            paramsBuilder.setMaxVideoSize(qualityPreset.maxWidth, qualityPreset.maxHeight)
        }
        exoPlayer.trackSelectionParameters = paramsBuilder.build()
    }

    // Position ticker + A-B loop watcher
    LaunchedEffect(video.id, isPlaying, abStartMs, abEndMs) {
        while (isActive) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            positionMs = pos
            val dur = exoPlayer.duration
            if (dur != C.TIME_UNSET && dur > 0L) durationMs = dur

            val a = abStartMs
            val b = abEndMs
            if (!video.isLive && a != null && b != null && b > a && pos >= b) {
                exoPlayer.seekTo(a)
                positionMs = a
            }
            delay(350L)
        }
    }

    // Sleep timer countdown
    LaunchedEffect(sleepTimerMinutes) {
        val mins = sleepTimerMinutes ?: return@LaunchedEffect
        sleepRemainingSec = mins * 60
        while (isActive && sleepRemainingSec > 0) {
            delay(1000L)
            sleepRemainingSec--
        }
        if (sleepRemainingSec <= 0 && sleepTimerMinutes != null) {
            exoPlayer.pause()
            sleepTimerMinutes = null
        }
    }

    fun toggleOrientation() {
        isLandscapeForced = !isLandscapeForced
        activity?.requestedOrientation = if (isLandscapeForced) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        if (isLandscapeForced && !isFullScreenDialog) {
            isFullScreenDialog = true
        }
    }

    fun openWebStream(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    fun shareChannel() {
        runCatching {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "شاهد قناة ${video.titleAr} على تطبيق نور الإيمان:\n${video.webWatchUrl ?: video.streamUrl}")
                type = "text/plain"
            }
            context.startActivity(Intent.createChooser(sendIntent, "مشاركة قناة ${video.titleAr}"))
        }
    }

    @Composable
    fun VideoSurfaceContent(containerModifier: Modifier) {
        Box(
            modifier = containerModifier
                .background(Color.Black)
                .clickable { controlsVisible = !controlsVisible },
            contentAlignment = Alignment.Center
        ) {
            if (isEmbeddedWebActive) {
                // In-App High Performance Web Live Stream View
                val webUrl = video.webWatchUrl ?: "https://www.aloula.sa/live/qurantv"
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            webViewClient = WebViewClient()
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.mediaPlaybackRequiresUserGesture = false
                            settings.useWideViewPort = true
                            settings.loadWithOverviewMode = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            loadUrl(webUrl)
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = exoPlayer
                            resizeMode = aspectMode.resizeMode
                        }
                    },
                    update = { view ->
                        if (view.player != exoPlayer) view.player = exoPlayer
                        if (view.resizeMode != aspectMode.resizeMode) {
                            view.resizeMode = aspectMode.resizeMode
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Software brightness veil
            if (videoBrightness < 0.99f && !isEmbeddedWebActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = (1f - videoBrightness).coerceIn(0f, 0.72f)))
                )
            }

            // Audio-only energy-saving cover
            if (audioOnlyMode && errorMsg == null && !isEmbeddedWebActive) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xE60B1E19)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = Color(0xFFF3D48B),
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "وضع الاستماع الصوتي فقط (${video.titleAr})",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { audioOnlyMode = false }) {
                        Text("إظهار الصورة", color = Color(0xFFF3D48B))
                    }
                }
            }

            if (isBuffering && errorMsg == null && !isEmbeddedWebActive) {
                CircularProgressIndicator(color = Color(0xFFF3D48B))
            }

            // Rich Recovery Overlay when candidate URLs encounter errors
            errorMsg?.let { err ->
                if (!isEmbeddedWebActive) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xF0081412))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.VideoLibrary,
                            contentDescription = null,
                            tint = Color(0xFFF3D48B),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = err,
                            color = Color.White,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (candidateUrls.size > 1) {
                                Button(
                                    onClick = {
                                        candidateIndex = (candidateIndex + 1) % candidateUrls.size
                                        retryNonce++
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF0E6B52),
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("سيرفر بديل ${(candidateIndex + 1).toArabicDigits()}", fontSize = 11.sp)
                                }
                            }
                            Button(
                                onClick = { isEmbeddedWebActive = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFC58A06),
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("مشغل الويب المدمج", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (onListenAudioFallback != null) {
                                OutlinedButton(onClick = onListenAudioFallback) {
                                    Icon(Icons.Rounded.Radio, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                    Spacer(Modifier.width(4.dp))
                                    Text("بث صوتي فوري", color = Color.White, fontSize = 11.sp)
                                }
                            }
                            OutlinedButton(onClick = onNextChannel) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFFF3D48B))
                                Spacer(Modifier.width(4.dp))
                                Text("القناة التالية", color = Color(0xFFF3D48B), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Top Badges Row (Live + Server Indicator)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (video.isLive) {
                    Surface(color = LiveRed, shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "بث مباشر",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (isEmbeddedWebActive) {
                    Surface(color = Color(0xFFC58A06), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "مشغل الويب المدمج",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else if (candidateUrls.size > 1) {
                    Surface(color = Color(0x99000000), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "سيرفر ${(candidateIndex + 1).toArabicDigits()}/${candidateUrls.size.toArabicDigits()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF3D48B),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (!isControlsLocked) {
                Surface(
                    color = Color(0x99000000),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${aspectMode.labelAr} • ${qualityPreset.labelAr}" +
                            if (sleepRemainingSec > 0) " • مؤقت ${(sleepRemainingSec / 60 + 1).toArabicDigits()}د" else "",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF3D48B),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    @Composable
    fun VideoProControlDeck(inFullScreen: Boolean) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            // Header: Title + Sync Channels + Lock Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.titleAr,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${video.sourceAr} • ${video.subtitleAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB8CCC5),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showRemotePlayerSettings = !showRemotePlayerSettings },
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                            .testTag("video_tv_settings_btn")
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "إعدادات المشغل",
                            tint = if (showRemotePlayerSettings) Color(0xFF10B981) else Color(0xFFF3D48B)
                        )
                    }
                    IconButton(
                        onClick = onSyncChannels,
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                            .testTag("video_sync_channels_btn")
                    ) {
                        if (isSyncingChannels) {
                            CircularProgressIndicator(
                                color = Color(0xFFF3D48B),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "تحديث سيرفرات البث",
                                tint = Color(0xFFF3D48B)
                            )
                        }
                    }
                    IconButton(
                        onClick = { isControlsLocked = !isControlsLocked },
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                            .testTag("video_lock_btn")
                    ) {
                        Icon(
                            imageVector = if (isControlsLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                            contentDescription = if (isControlsLocked) "فتح القفل" else "قفل أزرار التحكم",
                            tint = if (isControlsLocked) Color(0xFFF3D48B) else Color.White
                        )
                    }
                }
            }

            if (!isControlsLocked) {
                // Timeline Slider for recorded videos / MP4
                if (!video.isLive && durationMs > 0L) {
                    Slider(
                        value = positionMs.toFloat(),
                        onValueChange = { target ->
                            positionMs = target.toLong()
                            exoPlayer.seekTo(target.toLong())
                        },
                        valueRange = 0f..durationMs.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = Color(0xFFF3D48B),
                            activeTrackColor = Color(0xFFF3D48B)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(formatMillis(positionMs.toInt()), style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8CCC5))
                        Text(formatMillis(durationMs.toInt()), style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8CCC5))
                    }
                }

                // Servers Switcher Strip (سيرفرات البث البديلة)
                if (candidateUrls.size > 1 && !isEmbeddedWebActive) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("السيرفر: ", color = Color(0xFFF3D48B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(candidateUrls.indices.toList()) { idx ->
                                val selected = candidateIndex == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Color(0xFFF3D48B) else Color(0x2EFFFFFF),
                                    border = BorderStroke(1.dp, if (selected) Color(0xFFF3D48B) else Color(0x40FFFFFF)),
                                    modifier = Modifier
                                        .tvFocusable(shape = RoundedCornerShape(10.dp), focusedScale = 1.09f) {
                                            candidateIndex = idx
                                            retryNonce++
                                        }
                                        .testTag("video_server_chip_$idx")
                                ) {
                                    Text(
                                        text = "سيرفر ${(idx + 1).toArabicDigits()}${if (idx == 0) " (أساسي)" else " (احتياطي)"}",
                                        color = if (selected) Color(0xFF0A1412) else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // ROW 1: Primary Transport & Channel Zapping Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onPrevChannel,
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.16f)
                            .testTag("video_prev_channel_btn")
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = "القناة السابقة", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    IconButton(
                        onClick = {
                            val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                            exoPlayer.seekTo(target)
                            positionMs = target
                        },
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.16f)
                            .testTag("video_rewind_10s_btn")
                    ) {
                        Icon(Icons.Rounded.Replay10, contentDescription = "رجوع ١٠ ثوانٍ", tint = Color.White, modifier = Modifier.size(26.dp))
                    }

                    Surface(
                        onClick = {
                            if (isEmbeddedWebActive) {
                                isEmbeddedWebActive = false
                                retryNonce++
                            } else {
                                if (exoPlayer.isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    if (exoPlayer.playbackState == Player.STATE_IDLE || errorMsg != null) {
                                        retryNonce++
                                    }
                                    exoPlayer.play()
                                }
                            }
                        },
                        shape = CircleShape,
                        color = Color(0xFFF3D48B),
                        modifier = Modifier
                            .size(50.dp)
                            .tvFocusable(shape = CircleShape, focusedScale = 1.18f)
                            .testTag("video_play_pause_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying && !isEmbeddedWebActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "إيقاف مؤقت" else "تشغيل",
                                tint = Color(0xFF0A1412),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            val maxDur = if (durationMs > 0L) durationMs else Long.MAX_VALUE
                            val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur)
                            exoPlayer.seekTo(target)
                            positionMs = target
                        },
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.16f)
                            .testTag("video_forward_10s_btn")
                    ) {
                        Icon(Icons.Rounded.Forward10, contentDescription = "تقديم ١٠ ثوانٍ", tint = Color.White, modifier = Modifier.size(26.dp))
                    }

                    IconButton(
                        onClick = onNextChannel,
                        modifier = Modifier
                            .tvFocusable(shape = CircleShape, focusedScale = 1.16f)
                            .testTag("video_next_channel_btn")
                    ) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "القناة التالية", tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(Modifier.height(4.dp))

                // ROW 2: Multi-Tool Pill Buttons Bar (Scrollable, 48dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProVideoPillButton(
                        icon = if (inFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        label = if (inFullScreen) "تصغير" else "ملء الشاشة",
                        active = inFullScreen,
                        onClick = { isFullScreenDialog = !inFullScreen },
                        tag = "video_fullscreen_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.ScreenRotation,
                        label = if (isLandscapeForced) "عمودي" else "تدوير أفقي",
                        active = isLandscapeForced,
                        onClick = { toggleOrientation() },
                        tag = "video_rotate_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.AspectRatio,
                        label = aspectMode.labelAr,
                        active = aspectMode != VideoAspectMode.FIT_16_9,
                        onClick = {
                            val modes = VideoAspectMode.entries
                            aspectMode = modes[(modes.indexOf(aspectMode) + 1) % modes.size]
                        },
                        tag = "video_aspect_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Language,
                        label = if (isEmbeddedWebActive) "مشغل ExoPlayer" else "مشغل الويب المدمج",
                        active = isEmbeddedWebActive,
                        onClick = {
                            isEmbeddedWebActive = !isEmbeddedWebActive
                            if (!isEmbeddedWebActive) retryNonce++
                        },
                        tag = "video_toggle_web_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.HighQuality,
                        label = qualityPreset.labelAr,
                        active = qualityPreset != VideoQualityPreset.AUTO,
                        onClick = {
                            val presets = VideoQualityPreset.entries
                            qualityPreset = presets[(presets.indexOf(qualityPreset) + 1) % presets.size]
                        },
                        tag = "video_quality_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.SwapHoriz,
                        label = if (candidateUrls.size > 1) "سيرفر ${(candidateIndex + 1).toArabicDigits()}" else "إعادة البث",
                        active = candidateIndex > 0,
                        onClick = {
                            if (candidateUrls.size > 1) {
                                candidateIndex = (candidateIndex + 1) % candidateUrls.size
                            } else {
                                retryNonce++
                            }
                        },
                        tag = "video_switch_server_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.GraphicEq,
                        label = "صوت فقط",
                        active = audioOnlyMode,
                        onClick = { audioOnlyMode = !audioOnlyMode },
                        tag = "video_audio_only_btn"
                    )
                    ProVideoPillButton(
                        icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                        label = if (isMuted) "مكتوم" else "الصوت",
                        active = isMuted,
                        onClick = { isMuted = !isMuted },
                        tag = "video_mute_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Repeat,
                        label = if (isLooping) "تكرار مفعل" else "تكرار",
                        active = isLooping,
                        onClick = { isLooping = !isLooping },
                        tag = "video_repeat_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Bedtime,
                        label = sleepRemainingSec.takeIf { it > 0 }?.let { "${it / 60 + 1}د" } ?: "مؤقت نوم",
                        active = sleepTimerMinutes != null,
                        onClick = {
                            sleepTimerMinutes = when (sleepTimerMinutes) {
                                null -> 15
                                15 -> 30
                                30 -> 60
                                else -> null
                            }
                        },
                        tag = "video_sleep_timer_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Share,
                        label = "مشاركة",
                        active = false,
                        onClick = { shareChannel() },
                        tag = "video_share_btn"
                    )
                    if (onAddCustomUrl != null) {
                        ProVideoPillButton(
                            icon = Icons.Rounded.AddLink,
                            label = "رابط خاص",
                            active = false,
                            onClick = onAddCustomUrl,
                            tag = "video_add_link_btn"
                        )
                    }
                    ProVideoPillButton(
                        icon = Icons.Rounded.FolderOpen,
                        label = "ملف USB",
                        active = false,
                        onClick = onPickVideo,
                        tag = "video_pick_file_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Speed,
                        label = "إخفاء: ${hideTimeoutSeconds.toArabicDigits()}ث",
                        active = hideTimeoutSeconds != 5,
                        onClick = {
                            hideTimeoutSeconds = when (hideTimeoutSeconds) {
                                3 -> 5
                                5 -> 10
                                10 -> 15
                                15 -> 30
                                else -> 3
                            }
                            controlsVisible = true
                        },
                        tag = "video_hide_timeout_btn"
                    )
                    ProVideoPillButton(
                        icon = Icons.Rounded.Tune,
                        label = if (showAdvancedDrawer) "إخفاء الأدوات" else "المزيد",
                        active = showAdvancedDrawer,
                        onClick = { showAdvancedDrawer = !showAdvancedDrawer },
                        tag = "video_more_tools_btn"
                    )
                }

                // ROW 3: Quick Channels Carousel
                if (allChannels.isNotEmpty() && showQuickChannelsDrawer) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "تنقل سريع بين القنوات:",
                            color = Color(0xFFF3D48B),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        items(allChannels, key = { it.id }) { ch ->
                            val isSel = ch.id == video.id
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSel) Color(0xFFF3D48B) else Color(0x28FFFFFF),
                                border = BorderStroke(1.dp, if (isSel) Color(0xFFF3D48B) else Color(0x3DFFFFFF)),
                                modifier = Modifier
                                    .clickable {
                                        if (ch.id != video.id) {
                                            isEmbeddedWebActive = false
                                            onSelectChannel(ch)
                                        }
                                    }
                                    .testTag("video_quick_channel_${ch.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        Icons.Rounded.SmartDisplay,
                                        contentDescription = null,
                                        tint = if (isSel) Color(0xFF0A1412) else Color(0xFFF3D48B),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = ch.titleAr,
                                        color = if (isSel) Color(0xFF0A1412) else Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                // ROW 4: Expanded Pro Sliders & Controls Drawer
                if (showAdvancedDrawer) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0x1FFFFFFF),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Brightness & Volume Stepper + Sliders
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Brightness6, contentDescription = "السطوع", tint = Color(0xFFF3D48B), modifier = Modifier.size(18.dp))
                                Text(" السطوع", color = Color.White, fontSize = 11.sp)
                                Slider(
                                    value = videoBrightness,
                                    onValueChange = { videoBrightness = it },
                                    valueRange = 0.25f..1.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFFF3D48B),
                                        activeTrackColor = Color(0xFFF3D48B)
                                    ),
                                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp)
                                )
                                IconButton(
                                    onClick = { videoVolume = (videoVolume - 0.15f).coerceAtLeast(0f); isMuted = videoVolume < 0.02f }
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = "خفض الصوت", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                                Slider(
                                    value = videoVolume,
                                    onValueChange = {
                                        videoVolume = it
                                        isMuted = it < 0.02f
                                    },
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = Color(0xFF8BE2C6),
                                        activeTrackColor = Color(0xFF2FA17E)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { videoVolume = (videoVolume + 0.15f).coerceAtMost(1f); isMuted = false }
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "رفع الصوت", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }

                            // Quality Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.HighQuality, contentDescription = null, tint = Color(0xFFF3D48B), modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("الجودة:", color = Color(0xFFF3D48B), fontSize = 11.sp)
                                Spacer(Modifier.width(8.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(VideoQualityPreset.entries) { preset ->
                                        FilterChip(
                                            selected = qualityPreset == preset,
                                            onClick = { qualityPreset = preset },
                                            label = { Text(preset.labelAr, fontSize = 11.sp) }
                                        )
                                    }
                                }
                            }

                            // Speed for non-live videos
                            if (!video.isLive) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color(0xFFF3D48B), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("السرعة:", color = Color(0xFFF3D48B), fontSize = 11.sp)
                                    Spacer(Modifier.width(8.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
                                            FilterChip(
                                                selected = abs(playbackSpeed - spd) < 0.01f,
                                                onClick = { playbackSpeed = spd },
                                                label = { Text("${spd}x", fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Loop, contentDescription = null, tint = Color(0xFFF3D48B), modifier = Modifier.size(16.dp))
                                    OutlinedButton(
                                        onClick = { abStartMs = positionMs },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(abStartMs?.let { "A:${formatMillis(it.toInt())}" } ?: "نقطة A", color = Color.White, fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val start = abStartMs ?: 0L
                                            if (positionMs > start + 1000L) abEndMs = positionMs
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(abEndMs?.let { "B:${formatMillis(it.toInt())}" } ?: "نقطة B", color = Color.White, fontSize = 11.sp)
                                    }
                                    if (abStartMs != null || abEndMs != null) {
                                        OutlinedButton(onClick = { abStartMs = null; abEndMs = null }) {
                                            Text("مسح", color = Color(0xFFF3D48B), fontSize = 11.sp)
                                        }
                                    }
                                }
                            } else {
                                // Live Stream Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            exoPlayer.seekToDefaultPosition()
                                            exoPlayer.play()
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("العودة للحظة المباشرة", color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (onListenAudioFallback != null) {
                                        OutlinedButton(
                                            onClick = onListenAudioFallback,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Radio, contentDescription = null, tint = Color(0xFFF3D48B), modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("راديو صوتي", color = Color(0xFFF3D48B), fontSize = 11.sp, maxLines = 1)
                                        }
                                    }
                                    video.webWatchUrl?.let { webUrl ->
                                        OutlinedButton(onClick = { openWebStream(webUrl) }) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        }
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
    fun TvRemotePlayerSettingsOverlay() {
        Dialog(onDismissRequest = { showRemotePlayerSettings = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF0F1D19),
                border = BorderStroke(2.dp, Color(0xFFF3D48B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("video_remote_settings_dialog")
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "إعدادات مشغل الفيديو والريموت",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF3D48B)
                        )
                        IconButton(
                            onClick = { showRemotePlayerSettings = false },
                            modifier = Modifier.tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = Color.White)
                        }
                    }

                    Text("أبعاد شاشة التلفاز:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoAspectMode.entries) { mode ->
                            FilterChip(
                                selected = aspectMode == mode,
                                onClick = { aspectMode = mode },
                                label = { Text(mode.labelAr, fontSize = 12.sp) },
                                modifier = Modifier.tvFocusable(shape = RoundedCornerShape(10.dp), focusedScale = 1.09f)
                            )
                        }
                    }

                    Text("جودة البث:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(VideoQualityPreset.entries) { preset ->
                            FilterChip(
                                selected = qualityPreset == preset,
                                onClick = { qualityPreset = preset },
                                label = { Text(preset.labelAr, fontSize = 12.sp) },
                                modifier = Modifier.tvFocusable(shape = RoundedCornerShape(10.dp), focusedScale = 1.09f)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { isFullScreenDialog = !isFullScreenDialog; showRemotePlayerSettings = false },
                            modifier = Modifier
                                .weight(1f)
                                .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.06f)
                        ) {
                            Text(if (isFullScreenDialog) "إنهاء ملء الشاشة" else "ملء الشاشة", color = Color(0xFFF3D48B))
                        }
                        OutlinedButton(
                            onClick = { audioOnlyMode = !audioOnlyMode },
                            modifier = Modifier
                                .weight(1f)
                                .tvFocusable(shape = RoundedCornerShape(12.dp), focusedScale = 1.06f)
                        ) {
                            Text(if (audioOnlyMode) "إظهار الصورة" else "صوت فقط", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showRemotePlayerSettings) {
        TvRemotePlayerSettingsOverlay()
    }

    if (!isFullScreenDialog) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0A1412),
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .focusable()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (keyEvent.key) {
                        Key.Menu, Key.Settings, Key.Info -> {
                            showRemotePlayerSettings = !showRemotePlayerSettings
                            controlsVisible = true
                            true
                        }
                        Key.ChannelUp, Key.PageUp -> {
                            onNextChannel()
                            true
                        }
                        Key.ChannelDown, Key.PageDown -> {
                            onPrevChannel()
                            true
                        }
                        Key.MediaPlayPause -> {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            Column {
                VideoSurfaceContent(
                    containerModifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isWide) Modifier.height(440.dp)
                            else Modifier.aspectRatio(aspectMode.ratio)
                        )
                )
                AnimatedVisibility(
                    visible = controlsVisible || isControlsLocked,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    VideoProControlDeck(inFullScreen = false)
                }
            }
        }
    } else {
        Dialog(
            onDismissRequest = {
                isFullScreenDialog = false
                if (isLandscapeForced) {
                    isLandscapeForced = false
                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BackHandler {
                if (showRemotePlayerSettings) {
                    showRemotePlayerSettings = false
                } else {
                    isFullScreenDialog = false
                    if (isLandscapeForced) {
                        isLandscapeForced = false
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .focusable()
                    .onPreviewKeyEvent { keyEvent ->
                        if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (keyEvent.key) {
                            Key.Menu, Key.Settings, Key.Info -> {
                                showRemotePlayerSettings = !showRemotePlayerSettings
                                controlsVisible = true
                                true
                            }
                            Key.ChannelUp, Key.PageUp -> {
                                onNextChannel()
                                true
                            }
                            Key.ChannelDown, Key.PageDown -> {
                                onPrevChannel()
                                true
                            }
                            Key.MediaPlayPause -> {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                                true
                            }
                            else -> false
                        }
                    }
            ) {
                VideoSurfaceContent(containerModifier = Modifier.fillMaxSize())
                IconButton(
                    onClick = {
                        isFullScreenDialog = false
                        if (isLandscapeForced) {
                            isLandscapeForced = false
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .tvFocusable(shape = CircleShape, focusedScale = 1.15f)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "إغلاق ملء الشاشة", tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color(0xB8081411))
                ) {
                    AnimatedVisibility(
                        visible = controlsVisible || isControlsLocked,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        VideoProControlDeck(inFullScreen = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProVideoPillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) Color(0xFFF3D48B) else Color(0x24FFFFFF),
        border = BorderStroke(
            1.dp,
            if (active) Color(0xFFF3D48B) else Color(0x3DFFFFFF)
        ),
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .tvFocusable(shape = RoundedCornerShape(14.dp), focusedScale = 1.09f, onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF0A1412) else Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = if (active) Color(0xFF0A1412) else Color.White,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
