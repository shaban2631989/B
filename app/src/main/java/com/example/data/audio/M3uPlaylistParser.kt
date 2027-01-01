package com.example.data.audio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class IptvSourceType(val titleAr: String) {
    M3U_URL("رابط M3U / IPTV"),
    XTREAM("حساب Xtream Codes")
}

data class IptvSource(
    val id: String,
    val name: String,
    val url: String,
    val type: IptvSourceType = IptvSourceType.M3U_URL,
    val serverUrl: String = "",
    val username: String = "",
    val password: String = "",
    val outputFormat: String = "m3u8",
    val refreshIntervalHours: Int = 6,
    val autoRefreshEnabled: Boolean = true,
    val lastUpdatedAt: Long = 0L,
    val channelCount: Int = 0,
    val lastError: String? = null
)

data class ParsedPlaylistResult(
    val channels: List<VideoItem>,
    val filteredCount: Int
)

/**
 * Parses M3U / M3U8 / IPTV playlists in multiple formats:
 * 1) Standard #EXTM3U / #EXTINF lines (with tvg-name, tvg-logo, group-title, #EXTGRP)
 * 2) IPTV plain-text lists ("Channel Name,http://...", "Channel Name|http://...", or bare stream URLs)
 * 3) JSON .iptv channel arrays or objects ({ "channels": [...] } / [{ "name": "...", "url": "..." }])
 * Also manages Xtream Codes M3U URL generation and persistent IptvSource serialization.
 */
object M3uPlaylistParser {

    val refreshIntervalOptionsHours: List<Int> = listOf(1, 3, 6, 12, 24)

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val supportedSchemes = listOf("http://", "https://", "rtmp://", "rtsp://", "mms://")

    fun buildXtreamM3uUrl(
        serverUrl: String,
        username: String,
        password: String,
        outputFormat: String = "m3u8"
    ): String {
        val rawServer = serverUrl.trim().trimEnd('/')
        require(rawServer.isNotBlank()) { "يرجى إدخال عنوان خادم IPTV" }
        val cleanUser = username.trim()
        require(cleanUser.isNotBlank()) { "يرجى إدخال اسم المستخدم" }
        val cleanPass = password.trim()
        require(cleanPass.isNotBlank()) { "يرجى إدخال كلمة المرور" }

        val normalizedServer = when {
            rawServer.startsWith("http://", ignoreCase = true) ||
                rawServer.startsWith("https://", ignoreCase = true) -> rawServer
            else -> "http://$rawServer"
        }.substringBefore("/get.php").trimEnd('/')

        val encUser = URLEncoder.encode(cleanUser, "UTF-8")
        val encPass = URLEncoder.encode(cleanPass, "UTF-8")
        val safeFmt = outputFormat.lowercase().takeIf { it == "ts" || it == "m3u8" } ?: "m3u8"
        return "$normalizedServer/get.php?username=$encUser&password=$encPass&type=m3u_plus&output=$safeFmt"
    }

    suspend fun fetchRemotePlaylist(playlistUrl: String): String = withContext(Dispatchers.IO) {
        val cleanUrl = playlistUrl.trim()
        require(
            cleanUrl.startsWith("http://", ignoreCase = true) ||
                cleanUrl.startsWith("https://", ignoreCase = true)
        ) {
            "الرابط يجب أن يبدأ بـ http:// أو https://"
        }
        val req = Request.Builder()
            .url(cleanUrl)
            .header("User-Agent", "Mozilla/5.0 (Android) NoorAlIman-IPTV/1.0")
            .build()
        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}")
            }
            resp.body?.string().orEmpty()
        }
    }

    fun parse(
        rawContent: String,
        playlistLabel: String = "ملف IPTV / M3U",
        sourcePlaylistId: String? = null
    ): ParsedPlaylistResult {
        val cleaned = rawContent.removePrefix("\uFEFF").trim()
        if (cleaned.isEmpty()) return ParsedPlaylistResult(emptyList(), 0)

        val label = playlistLabel.trim().ifBlank { "ملف IPTV / M3U" }
        val entries = when {
            cleaned.startsWith("[") || cleaned.startsWith("{") -> parseJsonIptv(cleaned, label, sourcePlaylistId)
            else -> parseM3uOrPlainText(cleaned, label, sourcePlaylistId)
        }

        val accepted = mutableListOf<VideoItem>()
        var filteredOut = 0
        val seenUrls = mutableSetOf<String>()

        for (item in entries) {
            val normalizedUrl = item.streamUrl.trim()
            if (normalizedUrl.isEmpty() || !seenUrls.add(normalizedUrl.lowercase())) continue
            if (ShiaChannelFilter.isExcluded(item.titleAr, normalizedUrl)) {
                filteredOut++
                continue
            }
            accepted.add(item)
        }
        return ParsedPlaylistResult(channels = accepted, filteredCount = filteredOut)
    }

    private fun parseM3uOrPlainText(
        content: String,
        playlistLabel: String,
        sourcePlaylistId: String?
    ): List<VideoItem> {
        val result = mutableListOf<VideoItem>()
        var pendingTitle: String? = null
        var pendingGroup: String? = null
        var pendingLogo: String? = null
        var index = 1

        content.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            when {
                line.startsWith("#EXTM3U", ignoreCase = true) -> Unit
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    val info = parseExtInfLine(line)
                    pendingTitle = info.title
                    if (!info.group.isNullOrBlank()) pendingGroup = info.group
                    if (!info.logo.isNullOrBlank()) pendingLogo = info.logo
                }
                line.startsWith("#EXTGRP:", ignoreCase = true) -> {
                    val grp = line.substringAfter(':').trim()
                    if (grp.isNotBlank()) pendingGroup = grp
                }
                line.startsWith("#") -> Unit
                hasStreamScheme(line) -> {
                    val splitPair = splitInlineNameAndUrl(line)
                    val streamUrl = splitPair.second
                    val title = pendingTitle?.takeIf { it.isNotBlank() }
                        ?: splitPair.first?.takeIf { it.isNotBlank() }
                        ?: deriveTitleFromUrl(streamUrl, index)
                    val group = pendingGroup?.takeIf { it.isNotBlank() } ?: playlistLabel
                    result.add(
                        buildVideoItem(
                            title = title,
                            url = streamUrl,
                            group = group,
                            playlistLabel = playlistLabel,
                            logoUrl = pendingLogo,
                            sourcePlaylistId = sourcePlaylistId
                        )
                    )
                    pendingTitle = null
                    pendingGroup = null
                    pendingLogo = null
                    index++
                }
            }
        }
        return result
    }

    private fun parseJsonIptv(
        jsonText: String,
        playlistLabel: String,
        sourcePlaylistId: String?
    ): List<VideoItem> {
        return runCatching {
            val array = when {
                jsonText.startsWith("[") -> JSONArray(jsonText)
                else -> {
                    val root = JSONObject(jsonText)
                    root.optJSONArray("channels")
                        ?: root.optJSONArray("items")
                        ?: root.optJSONArray("streams")
                        ?: root.optJSONArray("iptv")
                        ?: JSONArray()
                }
            }
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val url = sequenceOf("url", "streamUrl", "stream_url", "link", "src")
                        .map { obj.optString(it).trim() }
                        .firstOrNull { hasStreamScheme(it) }
                        ?: continue
                    val title = sequenceOf("name", "title", "titleAr", "channel", "tvg_name")
                        .map { obj.optString(it).trim() }
                        .firstOrNull { it.isNotBlank() }
                        ?: deriveTitleFromUrl(url, i + 1)
                    val group = sequenceOf("group", "groupTitle", "group_title", "category")
                        .map { obj.optString(it).trim() }
                        .firstOrNull { it.isNotBlank() }
                        ?: playlistLabel
                    val logo = sequenceOf("logo", "tvg_logo", "icon", "image")
                        .map { obj.optString(it).trim() }
                        .firstOrNull { it.startsWith("http", ignoreCase = true) }
                    add(
                        buildVideoItem(
                            title = title,
                            url = url,
                            group = group,
                            playlistLabel = playlistLabel,
                            logoUrl = logo,
                            sourcePlaylistId = sourcePlaylistId
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private data class ExtInfMeta(
        val title: String?,
        val group: String?,
        val logo: String?
    )

    private fun parseExtInfLine(line: String): ExtInfMeta {
        var inQuotes = false
        var splitIdx = -1
        for (i in line.indices) {
            val c = line[i]
            if (c == '"') inQuotes = !inQuotes
            else if (c == ',' && !inQuotes) {
                splitIdx = i
            }
        }
        val headerPart = if (splitIdx >= 0) line.substring(0, splitIdx) else line
        val trailingTitle = if (splitIdx >= 0 && splitIdx + 1 < line.length) {
            line.substring(splitIdx + 1).trim()
        } else {
            ""
        }

        val tvgName = extractAttr(headerPart, "tvg-name")
        val groupTitle = extractAttr(headerPart, "group-title")
        val tvgLogo = extractAttr(headerPart, "tvg-logo")
        val title = trailingTitle.takeIf { it.isNotBlank() } ?: tvgName?.takeIf { it.isNotBlank() }
        return ExtInfMeta(
            title = title,
            group = groupTitle,
            logo = tvgLogo?.takeIf { it.startsWith("http", ignoreCase = true) }
        )
    }

    private fun extractAttr(source: String, key: String): String? {
        val regex = Regex("""$key\s*=\s*"([^"]*)"""", RegexOption.IGNORE_CASE)
        return regex.find(source)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() }
    }

    private fun hasStreamScheme(text: String): Boolean {
        val lower = text.lowercase()
        return supportedSchemes.any { lower.contains(it) }
    }

    private fun splitInlineNameAndUrl(line: String): Pair<String?, String> {
        val schemeIdx = supportedSchemes
            .map { line.indexOf(it, ignoreCase = true) }
            .filter { it >= 0 }
            .minOrNull() ?: return null to line.trim()

        if (schemeIdx == 0) return null to line.trim()
        val prefix = line.substring(0, schemeIdx).trim().trimEnd(',', '|', ';', ':', '-', '\t').trim()
        val urlPart = line.substring(schemeIdx).trim().substringBefore(' ').trim()
        return prefix.takeIf { it.isNotBlank() } to urlPart
    }

    private fun deriveTitleFromUrl(url: String, index: Int): String {
        val segment = url.substringAfterLast('/').substringBefore('?').substringBeforeLast('.')
        return segment.takeIf { it.length in 2..36 && !it.equals("playlist", true) && !it.equals("index", true) }
            ?: "قناة IPTV $index"
    }

    private fun buildVideoItem(
        title: String,
        url: String,
        group: String,
        playlistLabel: String,
        logoUrl: String?,
        sourcePlaylistId: String?
    ): VideoItem {
        val cleanUrl = url.trim()
        val cleanTitle = title.trim()
        val idHash = abs((cleanUrl + "|" + cleanTitle).hashCode())
        val isVod = cleanUrl.endsWith(".mp4", ignoreCase = true) ||
            cleanUrl.endsWith(".mkv", ignoreCase = true) ||
            cleanUrl.endsWith(".mp3", ignoreCase = true)
        return VideoItem(
            id = "iptv_${sourcePlaylistId ?: "local"}_$idHash",
            titleAr = cleanTitle,
            subtitleAr = if (group != playlistLabel) "$group • $playlistLabel" else "$playlistLabel • بث مباشر",
            sourceAr = "IPTV / M3U",
            streamUrl = cleanUrl,
            category = VideoChannelCategory.CUSTOM_IPTV,
            isLive = !isVod,
            logoUrl = logoUrl,
            isCustomImported = true,
            sourcePlaylistId = sourcePlaylistId
        )
    }

    fun encodeVideoItems(items: List<VideoItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            val obj = JSONObject()
                .put("id", item.id)
                .put("titleAr", item.titleAr)
                .put("subtitleAr", item.subtitleAr)
                .put("sourceAr", item.sourceAr)
                .put("streamUrl", item.streamUrl)
                .put("isLive", item.isLive)
                .put("logoUrl", item.logoUrl.orEmpty())
                .put("sourcePlaylistId", item.sourcePlaylistId.orEmpty())
            arr.put(obj)
        }
        return arr.toString()
    }

    fun decodeVideoItems(json: String): List<VideoItem> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val url = obj.optString("streamUrl").trim()
                    val title = obj.optString("titleAr").trim()
                    if (url.isEmpty() || title.isEmpty()) continue
                    if (ShiaChannelFilter.isExcluded(title, url)) continue
                    add(
                        VideoItem(
                            id = obj.optString("id").ifBlank { "iptv_${abs(url.hashCode())}" },
                            titleAr = title,
                            subtitleAr = obj.optString("subtitleAr").ifBlank { "ملف IPTV / M3U" },
                            sourceAr = obj.optString("sourceAr").ifBlank { "IPTV / M3U" },
                            streamUrl = url,
                            category = VideoChannelCategory.CUSTOM_IPTV,
                            isLive = obj.optBoolean("isLive", true),
                            logoUrl = obj.optString("logoUrl").takeIf { it.isNotBlank() },
                            isCustomImported = true,
                            sourcePlaylistId = obj.optString("sourcePlaylistId").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun encodeIptvSources(sources: List<IptvSource>): String {
        val arr = JSONArray()
        sources.forEach { src ->
            arr.put(
                JSONObject()
                    .put("id", src.id)
                    .put("name", src.name)
                    .put("url", src.url)
                    .put("type", src.type.name)
                    .put("serverUrl", src.serverUrl)
                    .put("username", src.username)
                    .put("password", src.password)
                    .put("outputFormat", src.outputFormat)
                    .put("refreshIntervalHours", src.refreshIntervalHours)
                    .put("autoRefreshEnabled", src.autoRefreshEnabled)
                    .put("lastUpdatedAt", src.lastUpdatedAt)
                    .put("channelCount", src.channelCount)
                    .put("lastError", src.lastError.orEmpty())
            )
        }
        return arr.toString()
    }

    fun decodeIptvSources(json: String): List<IptvSource> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").trim()
                    val url = obj.optString("url").trim()
                    if (id.isEmpty() || url.isEmpty()) continue
                    val typeName = obj.optString("type")
                    val type = IptvSourceType.entries.firstOrNull { it.name == typeName }
                        ?: IptvSourceType.M3U_URL
                    add(
                        IptvSource(
                            id = id,
                            name = obj.optString("name").ifBlank { "قائمة IPTV" },
                            url = url,
                            type = type,
                            serverUrl = obj.optString("serverUrl"),
                            username = obj.optString("username"),
                            password = obj.optString("password"),
                            outputFormat = obj.optString("outputFormat").ifBlank { "m3u8" },
                            refreshIntervalHours = obj.optInt("refreshIntervalHours", 6).coerceIn(1, 24),
                            autoRefreshEnabled = obj.optBoolean("autoRefreshEnabled", true),
                            lastUpdatedAt = obj.optLong("lastUpdatedAt", 0L),
                            channelCount = obj.optInt("channelCount", 0).coerceAtLeast(0),
                            lastError = obj.optString("lastError").takeIf { it.isNotBlank() }
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
