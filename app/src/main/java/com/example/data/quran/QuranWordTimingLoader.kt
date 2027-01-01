package com.example.data.quran

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class WordSegment(
    val wordIndex: Int,
    val startMs: Long,
    val endMs: Long
)

object QuranWordTimingLoader {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    // Known Quran.com v4 ayah-by-ayah recitation IDs mapped to QuranTvCatalog reciter IDs
    private val quranComRecitationIds: Map<String, Int> = mapOf(
        "abdulbasit" to 2,   // AbdulBaset AbdulSamad (Murattal)
        "sudais" to 3,       // Abdur-Rahman as-Sudais
        "shatri" to 4,       // Abu Bakr al-Shatri
        "husary" to 6,       // Mahmoud Khalil Al-Husary
        "alafasy" to 7,      // Mishari Rashid al-Afasy
        "minshawi" to 9,     // Mohamed Siddiq al-Minshawi (Murattal)
        "shuraym" to 10      // Sa`ud ash-Shuraym
    )

    // Standalone Quranic waqf/annotation marks that should stick to the previous word
    private val standaloneMarkRegex = Regex("^[\\u06D6-\\u06ED\\u0610-\\u061A\\u0640]+$")

    private val segmentCache = HashMap<String, Map<Int, List<WordSegment>>>()

    fun isSmartTvDevice(context: Context): Boolean {
        val uiMode = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val isTvMode = uiMode?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
        val hasLeanback = runCatching {
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
        }.getOrDefault(false)
        return isTvMode || hasLeanback
    }

    fun splitAyahWords(text: String): List<String> {
        val rawTokens = text
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
        if (rawTokens.isEmpty()) return emptyList()
        val merged = mutableListOf<String>()
        for (token in rawTokens) {
            if (standaloneMarkRegex.matches(token) && merged.isNotEmpty()) {
                merged[merged.lastIndex] = "${merged.last()} $token"
            } else {
                merged.add(token)
            }
        }
        return merged
    }

    /**
     * Weighted proportional word timing fallback when exact API segments aren't available.
     * Gives longer Arabic words (more base letters and madd vowels) slightly longer durations.
     */
    fun estimateWordSegments(words: List<String>, durationMs: Long): List<WordSegment> {
        if (words.isEmpty()) return emptyList()
        val safeDuration = durationMs.coerceAtLeast(words.size * 300L)
        val leadPadding = (safeDuration * 0.03f).toLong().coerceAtMost(250L)
        val tailPadding = (safeDuration * 0.04f).toLong().coerceAtMost(350L)
        val usable = (safeDuration - leadPadding - tailPadding).coerceAtLeast(words.size * 200L)

        val weights = words.map { word ->
            val baseLetters = word.count { ch ->
                ch in '\u0621'..'\u063A' || ch in '\u0641'..'\u064A' || ch == '\u0671'
            }.coerceAtLeast(1)
            val maddBonus = word.count { ch -> ch == 'ا' || ch == 'و' || ch == 'ي' || ch == '\u0670' || ch == '\u0653' } * 0.45f
            val shaddaBonus = word.count { ch -> ch == '\u0651' } * 0.35f
            val waqfPause = if (word.any { ch -> ch in '\u06D6'..'\u06DC' }) 0.9f else 0f
            (baseLetters.toFloat() + maddBonus + shaddaBonus + waqfPause).coerceAtLeast(1.2f)
        }
        val totalWeight = weights.sum().coerceAtLeast(1f)
        var cursor = leadPadding
        return words.mapIndexed { idx, _ ->
            val span = if (idx == words.lastIndex) {
                (leadPadding + usable - cursor).coerceAtLeast(1L)
            } else {
                ((weights[idx] / totalWeight) * usable).toLong().coerceAtLeast(1L)
            }
            val start = cursor
            val end = cursor + span
            cursor = end
            WordSegment(wordIndex = idx, startMs = start, endMs = end)
        }
    }

    fun findActiveWordIndex(segments: List<WordSegment>, positionMs: Long): Int {
        if (segments.isEmpty()) return -1
        if (positionMs < 0L) return 0
        for (seg in segments) {
            if (positionMs in seg.startMs..seg.endMs) {
                return seg.wordIndex
            }
        }
        val before = segments.lastOrNull { positionMs > it.endMs }
        return before?.wordIndex ?: segments.first().wordIndex
    }

    suspend fun fetchSurahWordSegments(
        surahNumber: Int,
        reciterId: String
    ): Map<Int, List<WordSegment>> = withContext(Dispatchers.IO) {
        val recitationId = quranComRecitationIds[reciterId] ?: return@withContext emptyMap()
        val cacheKey = "${recitationId}_$surahNumber"
        synchronized(segmentCache) {
            segmentCache[cacheKey]?.let { return@withContext it }
        }
        runCatching {
            val url = "https://api.quran.com/api/v4/verses/by_chapter/$surahNumber?words=false&audio=$recitationId&per_page=300"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyMap()
                val body = resp.body?.string().orEmpty()
                val root = JSONObject(body)
                val versesArr = root.optJSONArray("verses") ?: return@runCatching emptyMap()
                val result = mutableMapOf<Int, List<WordSegment>>()
                for (i in 0 until versesArr.length()) {
                    val vObj = versesArr.optJSONObject(i) ?: continue
                    val ayahNumber = vObj.optInt("verse_number", 0)
                    if (ayahNumber <= 0) continue
                    val audioObj = vObj.optJSONObject("audio") ?: continue
                    val segArr = audioObj.optJSONArray("segments") ?: continue
                    val parsed = mutableListOf<WordSegment>()
                    for (j in 0 until segArr.length()) {
                        val tuple = segArr.optJSONArray(j) ?: continue
                        if (tuple.length() < 4) continue
                        // Quran.com segments: [word_position_0based_or_1based, end_pos, startMs, endMs]
                        val wordIdx = tuple.optInt(0, -1).coerceAtLeast(0)
                        val startMs = tuple.optLong(2, 0L)
                        val endMs = tuple.optLong(3, startMs)
                        if (endMs >= startMs) {
                            parsed.add(WordSegment(wordIdx, startMs, endMs))
                        }
                    }
                    if (parsed.isNotEmpty()) {
                        // Normalize to 0-based indices if API returned 1-based positions
                        val minIdx = parsed.minOf { it.wordIndex }
                        val normalized = if (minIdx == 1) {
                            parsed.map { it.copy(wordIndex = it.wordIndex - 1) }
                        } else {
                            parsed
                        }
                        result[ayahNumber] = normalized
                    }
                }
                if (result.isNotEmpty()) {
                    synchronized(segmentCache) {
                        segmentCache[cacheKey] = result
                    }
                }
                result
            }
        }.getOrDefault(emptyMap())
    }
}
