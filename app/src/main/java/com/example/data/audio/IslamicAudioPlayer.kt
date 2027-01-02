package com.example.data.audio

import android.content.ContentValues
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.local.DownloadedAudioEntity
import com.example.data.local.IslamicAppDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

enum class AudioEqPreset(val titleAr: String) {
    NORMAL("متوازن"),
    VOICE_CLARITY("وضوح الصوت والخطب"),
    QURAN_WARMTH("خشوع وتجويد دافئ"),
    BASS_BOOST("جهير عميق"),
    MOSQUE_HALL("حضور المسجد")
}

data class AudioPlayerState(
    val currentTrack: AudioTrack? = null,
    val queue: List<AudioTrack> = emptyList(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPlayingOffline: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val repeatOne: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
    val abLoopStartMs: Int? = null,
    val abLoopEndMs: Int? = null,
    val eqSupported: Boolean = false,
    val eqPreset: AudioEqPreset = AudioEqPreset.NORMAL,
    val eqBandLevels: List<Int> = listOf(0, 0, 0, 0, 0),
    val eqMinLevel: Int = -1500,
    val eqMaxLevel: Int = 1500,
    val eqBandFreqLabels: List<String> = listOf("60Hz", "230Hz", "910Hz", "3.6k", "14k"),
    val sleepTimerMinutesLeft: Int? = null,
    val errorAr: String? = null,
    val downloadProgress: Map<String, Int> = emptyMap() // trackId -> 0..100
)

class IslamicAudioPlayer(
    private val context: Context,
    private val dao: IslamicAppDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var progressJob: Job? = null
    private var sleepJob: Job? = null

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _state = MutableStateFlow(AudioPlayerState())
    val state: StateFlow<AudioPlayerState> = _state.asStateFlow()

    private val audioDir: File
        get() = File(context.filesDir, "offline_audio").apply { if (!exists()) mkdirs() }

    init {
        activeInstance = this
        scope.launch {
            _state.collect { s ->
                com.example.notifications.MediaPlaybackNotificationManager.updateNotification(context, s)
                com.example.widget.WidgetUpdateHelper.updateNowPlayingWidgets(context, s)
            }
        }
    }

    companion object {
        @Volatile
        var activeInstance: IslamicAudioPlayer? = null
    }

    fun play(track: AudioTrack, queue: List<AudioTrack> = listOf(track)) {
        scope.launch {
            _state.update {
                it.copy(
                    currentTrack = track,
                    queue = queue.ifEmpty { listOf(track) },
                    isBuffering = true,
                    isPlaying = false,
                    errorAr = null,
                    positionMs = 0,
                    durationMs = 0
                )
            }

            val isUriSource = track.streamUrl.startsWith("content://") ||
                track.streamUrl.startsWith("android.resource://") ||
                track.streamUrl.startsWith("file://")
            val isDirectLocalFile = !isUriSource && track.streamUrl.startsWith("/") && File(track.streamUrl).exists()
            val localEntity = if (isUriSource || isDirectLocalFile) null else withContext(Dispatchers.IO) { dao.getDownloadedAudio(track.id) }
            val localFile = localEntity?.let { File(it.localFilePath) }
            val useOffline = isUriSource || isDirectLocalFile || (localFile != null && localFile.exists() && localFile.length() > 1024L)
            val source = if (!isUriSource && !isDirectLocalFile && localFile != null && localFile.exists() && localFile.length() > 1024L) {
                localFile.absolutePath
            } else {
                track.streamUrl
            }

            _state.update { it.copy(isPlayingOffline = useOffline) }

            releasePlayer()

            try {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .build()
                    )
                    setOnPreparedListener { player ->
                        val vol = _state.value.volume.coerceIn(0f, 1f)
                        runCatching { player.setVolume(vol, vol) }
                        if (!track.isLiveRadio && _state.value.playbackSpeed != 1.0f) {
                            runCatching {
                                player.playbackParams = player.playbackParams.setSpeed(_state.value.playbackSpeed)
                            }
                        }
                        attachEqualizer(player)
                        player.start()
                        _state.update {
                            it.copy(
                                isBuffering = false,
                                isPlaying = true,
                                durationMs = if (track.isLiveRadio) 0 else player.duration.coerceAtLeast(0),
                                abLoopStartMs = null,
                                abLoopEndMs = null,
                                errorAr = null
                            )
                        }
                        startProgressPolling()
                    }
                    setOnCompletionListener {
                        if (_state.value.repeatOne && !track.isLiveRadio) {
                            it.seekTo(0)
                            it.start()
                        } else if (!track.isLiveRadio) {
                            skipNext()
                        } else {
                            _state.update { s -> s.copy(isPlaying = false) }
                        }
                    }
                    setOnErrorListener { _, _, _ ->
                        _state.update {
                            it.copy(
                                isBuffering = false,
                                isPlaying = false,
                                errorAr = "تعذّر تشغيل الصوت. تحقق من الاتصال أو صلاحية الملف المحلي."
                            )
                        }
                        true
                    }
                    if (source.startsWith("content://") ||
                        source.startsWith("android.resource://") ||
                        source.startsWith("file://")
                    ) {
                        setDataSource(context, Uri.parse(source))
                    } else if (source.startsWith("http://") || source.startsWith("https://")) {
                        val headers = mapOf(
                            "User-Agent" to "Mozilla/5.0 (Linux; Android 14; Mobile) NoorAlIman/1.0",
                            "Referer" to "https://audio.islamweb.net/"
                        )
                        setDataSource(context, Uri.parse(source), headers)
                    } else {
                        setDataSource(source)
                    }
                    prepareAsync()
                }
                mediaPlayer = mp
            } catch (_: Exception) {
                _state.update {
                    it.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorAr = "حدث خطأ أثناء فتح الملف الصوتي."
                    )
                }
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: run {
            _state.value.currentTrack?.let { play(it, _state.value.queue) }
            return
        }
        try {
            if (mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startProgressPolling()
            }
        } catch (_: Exception) {
            _state.value.currentTrack?.let { play(it, _state.value.queue) }
        }
    }

    fun stop() {
        releasePlayer()
        _state.update {
            it.copy(
                currentTrack = null,
                isPlaying = false,
                isBuffering = false,
                positionMs = 0,
                durationMs = 0,
                errorAr = null
            )
        }
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        val track = _state.value.currentTrack ?: return
        if (track.isLiveRadio) return
        try {
            mp.seekTo(positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(1)))
            _state.update { it.copy(positionMs = positionMs) }
        } catch (_: Exception) {
        }
    }

    fun skipNext() {
        val state = _state.value
        val q = state.queue
        val current = state.currentTrack ?: return
        if (q.size <= 1) return
        val next = if (state.shuffleEnabled) {
            val candidates = q.filter { it.id != current.id }
            candidates.randomOrNull() ?: q.first()
        } else {
            val idx = q.indexOfFirst { it.id == current.id }
            q[(idx + 1) % q.size]
        }
        play(next, q)
    }

    fun skipPrevious() {
        val state = _state.value
        val q = state.queue
        val current = state.currentTrack ?: return
        if (q.size <= 1) return
        val idx = q.indexOfFirst { it.id == current.id }
        val prev = q[if (idx <= 0) q.lastIndex else idx - 1]
        play(prev, q)
    }

    fun skipForward10s() {
        val state = _state.value
        if (state.currentTrack?.isLiveRadio != false) return
        val target = (state.positionMs + 10_000).coerceAtMost(state.durationMs.coerceAtLeast(1))
        seekTo(target)
    }

    fun skipBackward10s() {
        val state = _state.value
        if (state.currentTrack?.isLiveRadio != false) return
        val target = (state.positionMs - 10_000).coerceAtLeast(0)
        seekTo(target)
    }

    fun toggleRepeat() {
        _state.update { it.copy(repeatOne = !it.repeatOne) }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.update { it.copy(playbackSpeed = clamped) }
        val mp = mediaPlayer ?: return
        if (_state.value.currentTrack?.isLiveRadio == true) return
        runCatching {
            val wasPlaying = mp.isPlaying
            mp.playbackParams = mp.playbackParams.setSpeed(clamped)
            if (!wasPlaying && mp.isPlaying) {
                mp.pause()
                _state.update { it.copy(isPlaying = false) }
            }
        }
    }

    fun setPlayerVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        _state.update { it.copy(volume = v) }
        runCatching { mediaPlayer?.setVolume(v, v) }
    }

    fun markAbLoopPointA() {
        if (_state.value.currentTrack?.isLiveRadio != false) return
        val pos = _state.value.positionMs
        _state.update {
            val clearEnd = if (it.abLoopEndMs != null && it.abLoopEndMs <= pos) null else it.abLoopEndMs
            it.copy(abLoopStartMs = pos, abLoopEndMs = clearEnd)
        }
    }

    fun markAbLoopPointB() {
        if (_state.value.currentTrack?.isLiveRadio != false) return
        val pos = _state.value.positionMs
        val a = _state.value.abLoopStartMs ?: 0
        if (pos > a + 1000) {
            _state.update { it.copy(abLoopStartMs = a, abLoopEndMs = pos) }
        }
    }

    fun clearAbLoop() {
        _state.update { it.copy(abLoopStartMs = null, abLoopEndMs = null) }
    }

    fun applyEqPreset(preset: AudioEqPreset) {
        _state.update { it.copy(eqPreset = preset) }
        val eq = equalizer ?: return
        runCatching {
            val range = eq.bandLevelRange
            val minL = range[0].toInt()
            val maxL = range[1].toInt()
            val bands = eq.numberOfBands.toInt().coerceAtMost(5)
            val fractions = when (preset) {
                AudioEqPreset.NORMAL -> listOf(0f, 0f, 0f, 0f, 0f)
                AudioEqPreset.VOICE_CLARITY -> listOf(-0.25f, 0.1f, 0.45f, 0.6f, 0.25f)
                AudioEqPreset.QURAN_WARMTH -> listOf(0.35f, 0.4f, 0.2f, 0.3f, 0.15f)
                AudioEqPreset.BASS_BOOST -> listOf(0.8f, 0.45f, 0f, 0.1f, 0.2f)
                AudioEqPreset.MOSQUE_HALL -> listOf(0.3f, 0.25f, 0.4f, 0.55f, 0.45f)
            }
            val newLevels = mutableListOf<Int>()
            for (b in 0 until bands) {
                val frac = fractions.getOrElse(b) { 0f }
                val level = (if (frac >= 0f) frac * maxL else -frac * minL).toInt().coerceIn(minL, maxL)
                eq.setBandLevel(b.toShort(), level.toShort())
                newLevels.add(level)
            }
            _state.update { it.copy(eqBandLevels = newLevels) }
        }
    }

    fun setEqBandLevel(bandIndex: Int, level: Int) {
        val eq = equalizer ?: return
        runCatching {
            val range = eq.bandLevelRange
            val clamped = level.coerceIn(range[0].toInt(), range[1].toInt())
            eq.setBandLevel(bandIndex.toShort(), clamped.toShort())
            _state.update { s ->
                val updated = s.eqBandLevels.toMutableList()
                if (bandIndex in updated.indices) updated[bandIndex] = clamped
                s.copy(eqBandLevels = updated)
            }
        }
    }

    private fun attachEqualizer(player: MediaPlayer) {
        runCatching { equalizer?.release() }
        equalizer = null
        runCatching {
            val eq = Equalizer(0, player.audioSessionId).apply { enabled = true }
            equalizer = eq
            val range = eq.bandLevelRange
            val bands = eq.numberOfBands.toInt().coerceAtMost(5)
            val labels = (0 until bands).map { idx ->
                val hz = eq.getCenterFreq(idx.toShort()) / 1000
                if (hz >= 1000) String.format("%.1fk", hz / 1000f) else "${hz}Hz"
            }
            val levels = (0 until bands).map { idx -> eq.getBandLevel(idx.toShort()).toInt() }
            _state.update {
                it.copy(
                    eqSupported = true,
                    eqMinLevel = range[0].toInt(),
                    eqMaxLevel = range[1].toInt(),
                    eqBandFreqLabels = labels,
                    eqBandLevels = levels
                )
            }
            if (_state.value.eqPreset != AudioEqPreset.NORMAL) {
                applyEqPreset(_state.value.eqPreset)
            }
        }.onFailure {
            _state.update { it.copy(eqSupported = false) }
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerMinutesLeft = null) }
            return
        }
        _state.update { it.copy(sleepTimerMinutesLeft = minutes) }
        sleepJob = scope.launch {
            var remaining = minutes
            while (remaining > 0 && isActive) {
                delay(60_000L)
                remaining -= 1
                _state.update { it.copy(sleepTimerMinutesLeft = remaining.takeIf { r -> r > 0 }) }
            }
            if (remaining <= 0) {
                mediaPlayer?.let {
                    if (it.isPlaying) it.pause()
                }
                _state.update { it.copy(isPlaying = false, sleepTimerMinutesLeft = null) }
            }
        }
    }

    fun downloadForOffline(track: AudioTrack) {
        if (track.isLiveRadio) return
        if (_state.value.downloadProgress.containsKey(track.id)) return

        scope.launch(Dispatchers.IO) {
            _state.update {
                it.copy(downloadProgress = it.downloadProgress + (track.id to 0))
            }
            val safeName = track.id.replace(Regex("[^a-zA-Z0-9_]"), "_") + ".mp3"
            val target = File(audioDir, safeName)
            val temp = File(audioDir, "$safeName.part")
            try {
                val request = Request.Builder()
                    .url(track.streamUrl)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) NoorAlIman/1.0")
                    .header("Referer", "https://audio.islamweb.net/")
                    .build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) throw IllegalStateException("HTTP ${response.code}")
                    val body = response.body ?: throw IllegalStateException("Empty body")
                    val total = body.contentLength()
                    body.byteStream().use { input ->
                        temp.outputStream().use { output ->
                            val buf = ByteArray(16 * 1024)
                            var bytesRead = 0L
                            var lastPct = -1
                            while (true) {
                                val read = input.read(buf)
                                if (read == -1) break
                                output.write(buf, 0, read)
                                bytesRead += read
                                if (total > 0) {
                                    val pct = ((bytesRead * 100) / total).toInt().coerceIn(0, 99)
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        _state.update { s ->
                                            s.copy(downloadProgress = s.downloadProgress + (track.id to pct))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (target.exists()) target.delete()
                temp.renameTo(target)
                dao.saveDownloadedAudio(
                    DownloadedAudioEntity(
                        trackId = track.id,
                        titleAr = track.titleAr,
                        reciterAr = track.reciterOrSourceAr,
                        category = track.category.titleAr,
                        localFilePath = target.absolutePath,
                        fileSizeBytes = target.length()
                    )
                )
            } catch (_: Exception) {
                temp.delete()
                _state.update {
                    it.copy(errorAr = "تعذّر تحميل ${track.titleAr}. تأكد من الاتصال بالإنترنت.")
                }
            } finally {
                _state.update {
                    it.copy(downloadProgress = it.downloadProgress - track.id)
                }
            }
        }
    }

    fun downloadAll(tracks: List<AudioTrack>) {
        tracks.filter { !it.isLiveRadio }.forEach { track ->
            downloadForOffline(track)
        }
    }

    fun saveOfflineTtsAudio(
        trackId: String,
        titleAr: String,
        reciterOrSourceAr: String,
        categoryAr: String,
        textToSpeak: String,
        onComplete: (String) -> Unit
    ) {
        if (_state.value.downloadProgress.containsKey(trackId)) return
        scope.launch {
            _state.update { it.copy(downloadProgress = it.downloadProgress + (trackId to 25)) }
            val safeName = trackId.replace(Regex("[^a-zA-Z0-9_]"), "_") + ".wav"
            val target = File(audioDir, safeName)
            val ok = synthesizeArabicTextToFile(textToSpeak, target)
            if (ok && target.exists() && target.length() > 0L) {
                withContext(Dispatchers.IO) {
                    dao.saveDownloadedAudio(
                        DownloadedAudioEntity(
                            trackId = trackId,
                            titleAr = titleAr,
                            reciterAr = reciterOrSourceAr,
                            category = categoryAr,
                            localFilePath = target.absolutePath,
                            fileSizeBytes = target.length()
                        )
                    )
                }
                _state.update { it.copy(downloadProgress = it.downloadProgress - trackId) }
                onComplete("تم حفظ «$titleAr» للاستماع بدون إنترنت.")
            } else {
                _state.update { it.copy(downloadProgress = it.downloadProgress - trackId) }
                onComplete("تعذّر توليد الملف الصوتي. تأكد من توفر محرك النطق العربي.")
            }
        }
    }

    private suspend fun synthesizeArabicTextToFile(text: String, outFile: File): Boolean =
        suspendCancellableCoroutine { cont ->
            var engine: TextToSpeech? = null
            engine = TextToSpeech(context.applicationContext) { status ->
                if (status != TextToSpeech.SUCCESS) {
                    engine?.shutdown()
                    if (cont.isActive) cont.resume(false)
                    return@TextToSpeech
                }
                engine?.setLanguage(Locale.forLanguageTag("ar"))
                val utteranceId = "tts_dl_${System.currentTimeMillis()}"
                engine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(id: String?) {}
                    override fun onDone(id: String?) {
                        engine?.shutdown()
                        if (cont.isActive) cont.resume(true)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(id: String?) {
                        engine?.shutdown()
                        if (cont.isActive) cont.resume(false)
                    }
                })
                val res = engine?.synthesizeToFile(text.take(3800), null, outFile, utteranceId)
                if (res != TextToSpeech.SUCCESS) {
                    engine?.shutdown()
                    if (cont.isActive) cont.resume(false)
                }
            }
            cont.invokeOnCancellation {
                runCatching {
                    engine?.stop()
                    engine?.shutdown()
                }
            }
        }

    suspend fun exportToPhoneDownloads(entity: DownloadedAudioEntity): String = withContext(Dispatchers.IO) {
        val source = File(entity.localFilePath)
        if (!source.exists()) {
            return@withContext "الملف الصوتي غير موجود محلياً بعد."
        }
        val ext = if (source.name.endsWith(".wav", ignoreCase = true)) "wav" else "mp3"
        val mime = if (ext == "wav") "audio/wav" else "audio/mpeg"
        val cleanTitle = entity.titleAr.replace(Regex("[\\\\/:*?\"<>|]"), "_").take(60)
        val fileName = "$cleanTitle.$ext"

        return@withContext runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mime)
                    put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/NoorAlIman")
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: throw IllegalStateException("MediaStore insert failed")
                resolver.openOutputStream(uri)?.use { out ->
                    source.inputStream().use { input -> input.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "تم حفظ «${entity.titleAr}» في مجلد التنزيلات (Downloads/NoorAlIman) على الهاتف."
            } else {
                val destDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: audioDir
                if (!destDir.exists()) destDir.mkdirs()
                val dest = File(destDir, fileName)
                source.copyTo(dest, overwrite = true)
                "تم حفظ «${entity.titleAr}» في ملفات الموسيقى بالتطبيق على الهاتف."
            }
        }.getOrElse {
            "تعذّر نسخ الملف إلى مجلد التنزيلات."
        }
    }

    fun deleteDownloaded(entity: DownloadedAudioEntity) {
        scope.launch(Dispatchers.IO) {
            runCatching { File(entity.localFilePath).delete() }
            dao.deleteDownloadedAudio(entity.trackId)
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                val st = _state.value
                if (mp != null && st.isPlaying && st.currentTrack?.isLiveRadio == false) {
                    runCatching {
                        val pos = mp.currentPosition.coerceAtLeast(0)
                        val dur = mp.duration.coerceAtLeast(st.durationMs)
                        val a = st.abLoopStartMs
                        val b = st.abLoopEndMs
                        if (a != null && b != null && b > a && pos >= b) {
                            mp.seekTo(a)
                            _state.update { it.copy(positionMs = a, durationMs = dur) }
                        } else {
                            _state.update { it.copy(positionMs = pos, durationMs = dur) }
                        }
                    }
                }
                delay(300L)
            }
        }
    }

    private fun releasePlayer() {
        progressJob?.cancel()
        runCatching { equalizer?.release() }
        equalizer = null
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            reset()
            release()
        }
        mediaPlayer = null
    }
}

fun formatMillis(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return if (h > 0) String.format("%d:%02d:%02d", h, m, s)
    else String.format("%02d:%02d", m, s)
}
