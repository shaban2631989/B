package com.example.data.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class LiveStreamCandidate(
    val title: String,
    val url: String
)

object LiveChannelResolver {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(14, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    /**
     * Fetches active live Quran & Arabic Islamic HLS streams from:
     * 1) MP3Quran Live TV API (https://www.mp3quran.net/api/v3/live-tv?language=ar)
     * 2) IPTV-Org Religious & Arabic playlists (https://iptv-org.github.io/iptv/categories/religious.m3u & ara.m3u)
     * and enriches/updates the app's 30+ channels with live verified HTTPS stream URLs.
     */
    suspend fun resolveLiveChannels(baseList: List<VideoItem>): List<VideoItem> = withContext(Dispatchers.IO) {
        val fetched = coroutineScope {
            val mp3QuranDeferred = async { fetchMp3QuranLiveTv() }
            val religiousDeferred = async { fetchM3uStreams("https://iptv-org.github.io/iptv/categories/religious.m3u") }
            val arabicDeferred = async { fetchM3uStreams("https://iptv-org.github.io/iptv/languages/ara.m3u") }
            mp3QuranDeferred.await() + religiousDeferred.await() + arabicDeferred.await()
        }.filter { cand ->
            cand.url.startsWith("https://", ignoreCase = true) &&
                !ShiaChannelFilter.isExcluded(cand.title, cand.url)
        }.distinctBy { it.url }

        if (fetched.isEmpty()) return@withContext baseList

        val enriched = baseList.filterNot {
            ShiaChannelFilter.isExcluded(it.titleAr, it.streamUrl)
        }.map { channel ->
            if (!channel.isLive || channel.isLocalUri) {
                channel
            } else {
                val keys = (listOf(channel.titleAr) + channel.matchKeywords)
                    .map { normalizeText(it) }
                    .filter { it.length >= 2 }
                val matches = fetched.filter { candidate ->
                    val cTitle = normalizeText(candidate.title)
                    keys.any { k -> cTitle.contains(k) }
                }.map { it.url }

                if (matches.isNotEmpty()) {
                    val safeFallbacks = channel.fallbackUrls.filterNot { ShiaChannelFilter.isExcluded("", it) }
                    val merged = (matches + channel.streamUrl + safeFallbacks).distinct()
                    channel.copy(
                        streamUrl = merged.first(),
                        fallbackUrls = merged.drop(1)
                    )
                } else {
                    channel
                }
            }
        }

        // Also append verified Sunni live Quran/Islamic channels not already listed
        val existingUrls = enriched.flatMap { it.allCandidateUrls() }.toSet()
        val islamicFilter = listOf("قرآن", "سنة", "مكة", "المدينة", "اقرأ", "مجد", "رحمة", "الرسالة", "quran", "sunnah", "makkah", "ahlou sunnah")
        val extras = fetched.filter { cand ->
            cand.url !in existingUrls &&
                !ShiaChannelFilter.isExcluded(cand.title, cand.url) &&
                islamicFilter.any { kw -> normalizeText(cand.title).contains(normalizeText(kw)) }
        }.take(8).mapIndexed { idx, cand ->
            VideoItem(
                id = "live_discovered_$idx",
                titleAr = cand.title,
                subtitleAr = "بث مباشر محدّث تلقائياً",
                sourceAr = "بث مباشر محدّث",
                streamUrl = cand.url,
                category = VideoChannelCategory.QURAN_TV,
                isLive = true
            )
        }

        enriched + extras
    }

    private fun fetchMp3QuranLiveTv(): List<LiveStreamCandidate> {
        return runCatching {
            val req = Request.Builder()
                .url("https://www.mp3quran.net/api/v3/live-tv?language=ar")
                .header("User-Agent", "Mozilla/5.0 (Android) NoorAlIman/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string().orEmpty()
                val root = JSONObject(body)
                val arr = root.optJSONArray("livetv") ?: return emptyList()
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val name = obj.optString("name").trim()
                        val url = obj.optString("url").trim()
                        if (name.isNotEmpty() && url.isNotEmpty()) {
                            add(LiveStreamCandidate(name, url))
                        }
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun fetchM3uStreams(playlistUrl: String): List<LiveStreamCandidate> {
        return runCatching {
            val req = Request.Builder()
                .url(playlistUrl)
                .header("User-Agent", "Mozilla/5.0 (Android) NoorAlIman/1.0")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val lines = resp.body?.string().orEmpty().lineSequence().toList()
                val result = mutableListOf<LiveStreamCandidate>()
                var pendingTitle: String? = null
                for (rawLine in lines) {
                    val line = rawLine.trim()
                    if (line.startsWith("#EXTINF", ignoreCase = true)) {
                        pendingTitle = line.substringAfterLast(',').trim()
                    } else if (line.startsWith("http", ignoreCase = true)) {
                        val title = pendingTitle?.takeIf { it.isNotBlank() } ?: "قناة مباشرة"
                        result.add(LiveStreamCandidate(title = title, url = line))
                        pendingTitle = null
                    }
                }
                result
            }
        }.getOrDefault(emptyList())
    }

    private fun normalizeText(text: String): String {
        return text.lowercase()
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ة", "ه")
            .replace("ى", "ي")
            .replace("قناة ", "")
            .trim()
    }
}
