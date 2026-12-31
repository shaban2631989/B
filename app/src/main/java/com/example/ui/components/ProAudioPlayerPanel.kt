package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.audio.AudioEqPreset
import com.example.data.audio.AudioPlayerState
import com.example.data.audio.formatMillis
import com.example.data.quran.toArabicDigits
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ProAudioPlayerPanel(
    playerState: AudioPlayerState,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Int) -> Unit,
    onSkipForward10s: () -> Unit,
    onSkipBackward10s: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleShuffle: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetVolume: (Float) -> Unit,
    onMarkAbLoopA: () -> Unit,
    onMarkAbLoopB: () -> Unit,
    onClearAbLoop: () -> Unit,
    onSelectEqPreset: (AudioEqPreset) -> Unit,
    onSetEqBand: (Int, Int) -> Unit,
    onSelectSleepTimer: (Int?) -> Unit,
    onPickMp3Files: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEqPanel by remember { mutableStateOf(false) }
    var showToolsPanel by remember { mutableStateOf(true) }
    val track = playerState.currentTrack

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Live Audio Spectrum Bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AudioFile,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track?.titleAr ?: "مشغل MP3 الاحترافي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track?.reciterOrSourceAr ?: "يدعم MP3 / WAV / AAC / FLAC • معادل صوت وسرعة وتكرار A-B",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Spectrum Visualizer
                AudioSpectrumVisualizer(isPlaying = playerState.isPlaying)
            }

            // Seekbar + Remaining Time
            if (track != null && !track.isLiveRadio) {
                Column {
                    Slider(
                        value = playerState.positionMs.toFloat(),
                        onValueChange = { onSeek(it.toInt()) },
                        valueRange = 0f..(playerState.durationMs.coerceAtLeast(1)).toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.secondary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            formatMillis(playerState.positionMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val remaining = (playerState.durationMs - playerState.positionMs).coerceAtLeast(0)
                        Text(
                            "-${formatMillis(remaining)} / ${formatMillis(playerState.durationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Primary Transport Bar (Shuffle, Prev, -10s, Play/Pause, +10s, Next, Repeat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "تشغيل عشوائي",
                        tint = if (playerState.shuffleEnabled) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "السابق")
                }
                IconButton(onClick = onSkipBackward10s, enabled = track != null && !track.isLiveRadio) {
                    Icon(Icons.Rounded.Replay10, contentDescription = "رجوع ١٠ ثوانٍ")
                }
                FilledIconButton(
                    onClick = onTogglePlayPause,
                    enabled = track != null,
                    modifier = Modifier.size(58.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    if (playerState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (playerState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                IconButton(onClick = onSkipForward10s, enabled = track != null && !track.isLiveRadio) {
                    Icon(Icons.Rounded.Forward10, contentDescription = "تقديم ١٠ ثوانٍ")
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "التالي")
                }
                IconButton(onClick = onToggleRepeat) {
                    Icon(
                        Icons.Rounded.RepeatOne,
                        contentDescription = "تكرار المقطع",
                        tint = if (playerState.repeatOne) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Pro Tool Toggle Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = showToolsPanel,
                    onClick = { showToolsPanel = !showToolsPanel },
                    leadingIcon = { Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("السرعة والتكرار") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = showEqPanel,
                    onClick = { showEqPanel = !showEqPanel },
                    leadingIcon = { Icon(Icons.Rounded.Equalizer, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("معادل الصوت EQ") },
                    modifier = Modifier.weight(1f)
                )
            }

            // Speed, Volume, A-B Loop & Sleep Timer Tools
            AnimatedVisibility(visible = showToolsPanel) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Speed Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "سرعة التشغيل (${playerState.playbackSpeed}x)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)) { spd ->
                                FilterChip(
                                    selected = abs(playerState.playbackSpeed - spd) < 0.01f,
                                    onClick = { onSetSpeed(spd) },
                                    label = { Text("${spd}x") }
                                )
                            }
                        }

                        // Volume Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "مستوى الصوت",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = playerState.volume,
                                onValueChange = onSetVolume,
                                valueRange = 0f..1f,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                "${(playerState.volume * 100).roundToInt().toArabicDigits()}٪",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.width(38.dp)
                            )
                        }

                        // A-B Loop Control for Quran Hifz / Lecture Review
                        if (track != null && !track.isLiveRadio) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Loop,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text("تكرار A-B:", style = MaterialTheme.typography.labelMedium)
                                OutlinedButton(
                                    onClick = onMarkAbLoopA,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        playerState.abLoopStartMs?.let { "A: ${formatMillis(it)}" } ?: "نقطة A",
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = onMarkAbLoopB,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        playerState.abLoopEndMs?.let { "B: ${formatMillis(it)}" } ?: "نقطة B",
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }
                                if (playerState.abLoopStartMs != null || playerState.abLoopEndMs != null) {
                                    OutlinedButton(onClick = onClearAbLoop) {
                                        Text("مسح", fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Sleep Timer
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.NightlightRound,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("مؤقت النوم:", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(listOf(null to "إيقاف", 15 to "١٥ د", 30 to "٣٠ د", 45 to "٤٥ د", 60 to "٦٠ د")) { (mins, label) ->
                                    val selected = playerState.sleepTimerMinutesLeft == mins || (mins == null && playerState.sleepTimerMinutesLeft == null)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectSleepTimer(mins) },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Equalizer 5-Band Hardware Panel
            AnimatedVisibility(visible = showEqPanel) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (playerState.eqSupported) "معادل الصوت الخماسي (Equalizer)"
                            else "أنماط الصوت (يُفعّل المعادل فور تشغيل ملف صوتي)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(AudioEqPreset.entries) { preset ->
                                FilterChip(
                                    selected = playerState.eqPreset == preset,
                                    onClick = { onSelectEqPreset(preset) },
                                    label = { Text(preset.titleAr) }
                                )
                            }
                        }
                        if (playerState.eqSupported && playerState.eqBandLevels.isNotEmpty()) {
                            playerState.eqBandLevels.forEachIndexed { idx, level ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = playerState.eqBandFreqLabels.getOrElse(idx) { "B${idx + 1}" },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.width(46.dp)
                                    )
                                    Slider(
                                        value = level.toFloat(),
                                        onValueChange = { onSetEqBand(idx, it.toInt()) },
                                        valueRange = playerState.eqMinLevel.toFloat()..playerState.eqMaxLevel.toFloat()
                                            .coerceAtLeast(playerState.eqMinLevel + 100f),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onPickMp3Files,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_local_mp3_btn")
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("اختيار ملفات MP3 من الهاتف / USB")
            }
        }
    }
}

@Composable
private fun AudioSpectrumVisualizer(isPlaying: Boolean) {
    val transition = rememberInfiniteTransition(label = "audio_spectrum")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(26.dp)
    ) {
        for (i in 0..5) {
            val frac = if (isPlaying) {
                (0.28f + 0.72f * abs(sin(phase + i * 0.9f))).coerceIn(0.2f, 1f)
            } else {
                0.22f
            }
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height((24f * frac).dp)
                    .clip(CircleShape)
                    .background(
                        if (isPlaying) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
            )
        }
    }
}
