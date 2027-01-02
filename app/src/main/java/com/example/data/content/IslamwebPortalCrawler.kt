package com.example.data.content

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.Charset
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class IslamwebRemoteFolder(
    val id: String,
    val titleAr: String,
    val url: String,
    val category: IslamwebCategory,
    val subtitleAr: String = "مجلد صوتي من إسلام ويب"
)

data class IslamwebPageCrawlResult(
    val pageUrl: String,
    val pageTitleAr: String,
    val subfolders: List<IslamwebRemoteFolder>,
    val audioItems: List<IslamwebAudioItem>,
    val nextPageUrl: String? = null,
    val isLiveFromIslamweb: Boolean = false,
    val statusNoteAr: String = ""
)

/**
 * Headless HTML/playlist crawler for https://audio.islamweb.net/audio and https://www.islamweb.net/ar/sound/
 * Fetches real sections, sub-pages, pagination, and audio links strictly as structured data
 * (zero WebView UI / zero website styling).
 */
object IslamwebPortalCrawler {

    const val PORTAL_LEGACY_URL = "https://audio.islamweb.net/audio"
    const val PORTAL_SOUND_URL = "https://www.islamweb.net/ar/sound/"
    const val PORTAL_AUDIO_URL = "https://www.islamweb.net/ar/audio/"

    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val pageCache = ConcurrentHashMap<String, Pair<Long, IslamwebPageCrawlResult>>()
    private val resolvedAudioCache = ConcurrentHashMap<String, String>()
    private const val CACHE_TTL_MS = 10 * 60 * 1000L

    private val islamwebDirectAudioRegex = Regex(
        """<(?:a|button|div|span)\b[^>]*?\b(?:url|data-file)\s*=\s*["'](https?://[^"']+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"']*)?)["'][^>]*?\btitle_data\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val islamwebDirectAudioReverseRegex = Regex(
        """<(?:a|button|div|span)\b[^>]*?\btitle_data\s*=\s*["']([^"']+)["'][^>]*?\b(?:url|data-file)\s*=\s*["'](https?://[^"']+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"']*)?)["']""",
        RegexOption.IGNORE_CASE
    )
    private val metaContentUrlRegex = Regex(
        """<meta\b[^>]*?\bitemprop\s*=\s*["']contentUrl["'][^>]*?\bcontent\s*=\s*["'](https?://[^"']+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"']*)?)["']""",
        RegexOption.IGNORE_CASE
    )
    private val anchorRegex = Regex(
        """<a\b[^>]*href\s*=\s*["']([^"'#]+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val audioTagSrcRegex = Regex(
        """<(?:audio|source)\b[^>]*\bsrc\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val dataAudioAttrRegex = Regex(
        """\bdata-(?:src|audio|mp3|url|file|stream|sound)\s*=\s*["']([^"']+)["']""",
        RegexOption.IGNORE_CASE
    )
    private val jsAudioFieldRegex = Regex(
        """["']?(?:file|mp3|audioUrl|audio_url|stream|sound_url|mediaUrl)["']?\s*[:=]\s*["']((?:https?:)?//[^"'\\]+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"'\\]*)?|/[^"'\\]+\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"'\\]*)?)["']""",
        RegexOption.IGNORE_CASE
    )
    private val directAudioUrlRegex = Regex(
        """(https?:)?//[^\s"'<>\\]+?\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^\s"'<>\\]*)?""",
        RegexOption.IGNORE_CASE
    )
    private val titleTagRegex = Regex(
        """<title[^>]*>(.*?)</title>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val metaCharsetRegex = Regex(
        """charset\s*=\s*["']?([a-zA-Z0-9_-]+)""",
        RegexOption.IGNORE_CASE
    )
    private val stripTagsRegex = Regex("""<[^>]+>""")
    private val numericEntityRegex = Regex("""&#(\d+);""")
    private val hexEntityRegex = Regex("""&#[xX]([0-9a-fA-F]+);""")
    private val multiSpaceRegex = Regex("""\s+""")

    private val blockedNavKeywords = listOf(
        "javascript:", "mailto:", "tel:", "facebook.com", "twitter.com", "x.com",
        "instagram.com", "youtube.com", "whatsapp", "telegram", "login", "register",
        "signup", "privacy", "terms", "contact", "about", "policy", "search?",
        "rss.xml", "favicon", ".css", ".js", ".png", ".jpg", ".jpeg", ".gif", ".svg", ".pdf",
        "shia", "shiite", "karbala", "najaf", "hussain", "hussein", "كربلاء", "شيع", "النجف", "رافض", "telewebion"
    )

    private val navNoiseTitles = setOf(
        "الرئيسية", "اتصل بنا", "من نحن", "تسجيل الدخول", "دخول", "اشتراك",
        "بحث", "المزيد", "أعلى", "English", "Français", "Deutsch", "Español",
        "Bahasa", "Türkçe", "اردو", "النسخة الإنجليزية", "سياسة الخصوصية", "الشروط والأحكام",
        "فهرس الموقع", "خريطة الموقع", "أضف للمفضلة", "مشاركة", "طباعة"
    )

    /**
     * Fetches the main Islamweb audio portal pages and extracts real category/section folders.
     */
    suspend fun discoverPortalRootFolders(forceRefresh: Boolean = false): Map<IslamwebCategory, List<IslamwebRemoteFolder>> =
        withContext(Dispatchers.IO) {
            val grouped = linkedMapOf<IslamwebCategory, MutableList<IslamwebRemoteFolder>>()
            val seenUrls = linkedSetOf<String>()

            val portalUrls = listOf(PORTAL_LEGACY_URL, PORTAL_SOUND_URL, PORTAL_AUDIO_URL)
            for (portalUrl in portalUrls) {
                val fetched = fetchHtmlWithCharset(portalUrl) ?: continue
                val (finalUrl, html) = fetched
                val parsed = parsePageHtml(
                    html = html,
                    pageUrl = finalUrl,
                    defaultCategory = IslamwebCategory.LECTURES,
                    pageTitleHint = "صوتيات إسلام ويب"
                )
                parsed.subfolders.forEach { folder ->
                    if (seenUrls.add(normalizeUrlKey(folder.url))) {
                        grouped.getOrPut(folder.category) { mutableListOf() }.add(folder)
                    }
                }
                // Stop early once we got a rich live discovery from the primary portal
                if (seenUrls.size >= 18 && !forceRefresh) break
            }
            grouped
        }

    /**
     * Crawls any Islamweb page (section root, scholar, reciter, album, series, pagination page)
     * and extracts subfolders, audio tracks (both direct MP3 and resolvable player pages), and next page link.
     */
    suspend fun crawlPage(
        url: String,
        defaultCategory: IslamwebCategory,
        pageTitleHint: String = "",
        forceRefresh: Boolean = false
    ): IslamwebPageCrawlResult = withContext(Dispatchers.IO) {
        val cleanUrl = url.trim()
        val now = System.currentTimeMillis()
        if (!forceRefresh) {
            pageCache[cleanUrl]?.let { (ts, cached) ->
                if (now - ts < CACHE_TTL_MS) return@withContext cached
            }
        }

        val fetched = fetchHtmlWithCharset(cleanUrl)
            ?: return@withContext IslamwebPageCrawlResult(
                pageUrl = cleanUrl,
                pageTitleAr = pageTitleHint.ifBlank { defaultCategory.titleAr },
                subfolders = emptyList(),
                audioItems = emptyList(),
                isLiveFromIslamweb = false,
                statusNoteAr = "تعذر الاتصال برابط إسلام ويب حالياً"
            )

        val (finalUrl, html) = fetched

        // If the URL itself turned out to be an M3U or RSS playlist, parse via existing repository parser
        if (html.contains("#EXTM3U", ignoreCase = true) || html.contains("<enclosure", ignoreCase = true)) {
            val playlistItems = IslamwebAudioRepository.parseAudioItemsFromContent(
                content = html,
                baseUrl = finalUrl,
                playlistTitleAr = pageTitleHint.ifBlank { defaultCategory.titleAr }
            ).map { it.copy(category = defaultCategory, isLiveFetched = true) }

            val res = IslamwebPageCrawlResult(
                pageUrl = finalUrl,
                pageTitleAr = pageTitleHint.ifBlank { defaultCategory.titleAr },
                subfolders = emptyList(),
                audioItems = playlistItems,
                isLiveFromIslamweb = true,
                statusNoteAr = "تم استخراج ${playlistItems.size} ملف صوتي من قائمة إسلام ويب"
            )
            pageCache[cleanUrl] = now to res
            return@withContext res
        }

        val result = parsePageHtml(html, finalUrl, defaultCategory, pageTitleHint)
        pageCache[cleanUrl] = now to result
        result
    }

    /**
     * Pure parser function (also directly unit-testable without network!).
     */
    fun parsePageHtml(
        html: String,
        pageUrl: String,
        defaultCategory: IslamwebCategory,
        pageTitleHint: String = ""
    ): IslamwebPageCrawlResult {
        val pageTitle = cleanHtmlText(
            titleTagRegex.find(html)?.groupValues?.getOrNull(1).orEmpty()
        )
            .replace("إسلام ويب", "")
            .replace("اسلام ويب", "")
            .replace(" - ", " ")
            .trim()
            .take(70)
            .ifBlank { pageTitleHint.ifBlank { defaultCategory.titleAr } }

        val seenAudioUrls = linkedSetOf<String>()
        val audioItems = mutableListOf<IslamwebAudioItem>()
        val seenFolderUrls = linkedSetOf<String>()
        val subfolders = mutableListOf<IslamwebRemoteFolder>()
        var nextPageUrl: String? = null

        val currentNorm = normalizeUrlKey(pageUrl)

        fun addDirectAudio(rawUrl: String, titleHint: String?, playlistLabel: String) {
            val abs = resolveUrl(pageUrl, rawUrl.replace("\\/", "/").replace("&amp;", "&")) ?: return
            val norm = normalizeUrlKey(abs)
            if (isBlocked(titleHint.orEmpty(), abs)) return
            if (!seenAudioUrls.add(norm)) return
            val title = titleHint?.takeIf { it.length >= 2 } ?: deriveTitleFromUrl(abs)
            audioItems.add(
                IslamwebAudioItem(
                    id = "iw_live_${norm.hashCode().toUInt()}_${audioItems.size}",
                    titleAr = title,
                    speakerAr = pageTitle.ifBlank { "صوتيات إسلام ويب" },
                    category = if (defaultCategory == IslamwebCategory.ALL) {
                        classifyCategory(title, abs)
                    } else {
                        defaultCategory
                    },
                    playlistTitleAr = playlistLabel,
                    streamUrl = abs,
                    sourcePageUrl = pageUrl,
                    isLiveFetched = true,
                    needsStreamResolution = !IslamwebAudioRepository.isDirectAudioUrl(abs)
                )
            )
        }

        // 0. Extract direct Islamweb custom attributes: url="...mp3" title_data="..." and data-file="...mp3"
        islamwebDirectAudioRegex.findAll(html).forEach { m ->
            val src = m.groupValues[1].trim()
            val rawTitle = cleanHtmlText(m.groupValues[2]).trim()
            if (src.isNotBlank() && !src.startsWith("data:")) {
                addDirectAudio(src, rawTitle.ifBlank { null }, "تسجيلات إسلام ويب المباشرة")
            }
        }
        islamwebDirectAudioReverseRegex.findAll(html).forEach { m ->
            val rawTitle = cleanHtmlText(m.groupValues[1]).trim()
            val src = m.groupValues[2].trim()
            if (src.isNotBlank() && !src.startsWith("data:")) {
                addDirectAudio(src, rawTitle.ifBlank { null }, "تسجيلات إسلام ويب المباشرة")
            }
        }
        metaContentUrlRegex.findAll(html).forEach { m ->
            val src = m.groupValues[1].trim()
            if (src.isNotBlank()) {
                addDirectAudio(src, pageTitle, "تسجيلات إسلام ويب")
            }
        }

        // 1. Extract <audio src="..."> and <source src="...">
        audioTagSrcRegex.findAll(html).forEach { m ->
            val src = m.groupValues[1].trim()
            if (src.isNotBlank() && !src.startsWith("data:")) {
                addDirectAudio(src, pageTitle, "تسجيلات الصفحة (إسلام ويب)")
            }
        }

        // 2. Extract data-src / data-audio / data-mp3 attributes
        dataAudioAttrRegex.findAll(html).forEach { m ->
            val src = m.groupValues[1].trim()
            if (IslamwebAudioRepository.isDirectAudioUrl(src) || looksLikeDirectDownloadEndpoint(src)) {
                addDirectAudio(src, pageTitle, "تسجيلات الصفحة (إسلام ويب)")
            }
        }

        // 3. Extract inline JS audio player fields (file: "...mp3", etc.)
        jsAudioFieldRegex.findAll(html).forEach { m ->
            val src = m.groupValues[1].trim()
            addDirectAudio(src, null, "تسجيلات مشغل إسلام ويب")
        }

        // 4. Parse all anchors <a href="...">title</a>
        anchorRegex.findAll(html).forEach { m ->
            val rawHref = m.groupValues[1].replace("&amp;", "&").trim()
            val rawText = cleanHtmlText(m.groupValues[2])
            if (rawHref.isBlank() || isBlocked(rawText, rawHref)) return@forEach

            val absUrl = resolveUrl(pageUrl, rawHref) ?: return@forEach
            val norm = normalizeUrlKey(absUrl)
            if (norm == currentNorm) return@forEach

            // Detect pagination next link
            if (nextPageUrl == null && isNextPageLink(rawText, rawHref)) {
                nextPageUrl = absUrl
                return@forEach
            }

            // Direct MP3/M4A/WAV/OGG/AAC link or downloadmp3.php endpoint
            if (IslamwebAudioRepository.isDirectAudioUrl(absUrl) || looksLikeDirectDownloadEndpoint(absUrl)) {
                val cleanTitle = rawText
                    .replace("تحميل", "")
                    .replace("استماع", "")
                    .replace("mp3", "", ignoreCase = true)
                    .trim()
                    .takeIf { it.length >= 3 }
                addDirectAudio(absUrl, cleanTitle, pageTitle.ifBlank { "صوتيات إسلام ويب" })
                return@forEach
            }

            // Stay inside Islamweb audio/sound domain for folders & track pages
            if (!isIslamwebAudioPage(absUrl)) return@forEach

            val title = rawText.trim().take(80)
            if (title.length < 3 || title in navNoiseTitles) return@forEach
            if (title.all { it.isDigit() || it == '.' || it == '-' || it == '»' || it == '«' }) return@forEach

            val classified = if (defaultCategory == IslamwebCategory.ALL) {
                classifyCategory(title, absUrl)
            } else {
                // On the portal root we classify strictly by link/title; inside a section keep the section
                if (isPortalRootUrl(pageUrl)) classifyCategory(title, absUrl) else defaultCategory
            }

            if (looksLikeSingleAudioTrackPage(absUrl)) {
                if (seenAudioUrls.add(norm)) {
                    audioItems.add(
                        IslamwebAudioItem(
                            id = "iw_trk_${norm.hashCode().toUInt()}_${audioItems.size}",
                            titleAr = title,
                            speakerAr = pageTitle.ifBlank { "إسلام ويب" },
                            category = classified,
                            playlistTitleAr = pageTitle.ifBlank { classified.titleAr },
                            streamUrl = absUrl,
                            sourcePageUrl = pageUrl,
                            isLiveFetched = true,
                            needsStreamResolution = true
                        )
                    )
                }
            } else if (seenFolderUrls.add(norm) && subfolders.size < 120) {
                subfolders.add(
                    IslamwebRemoteFolder(
                        id = "iw_fld_${norm.hashCode().toUInt()}",
                        titleAr = title,
                        url = absUrl,
                        category = classified,
                        subtitleAr = if (isPortalRootUrl(pageUrl)) "قسم من إسلام ويب" else "صفحة فرعية • إسلام ويب"
                    )
                )
            }
        }

        // 5. Fallback scan for raw absolute .mp3/.m4a URLs embedded anywhere in scripts/JSON
        directAudioUrlRegex.findAll(html).forEach { m ->
            val raw = m.value.replace("\\/", "/").replace("&amp;", "&").trim()
            val normalized = if (raw.startsWith("//")) "https:$raw" else raw
            if (IslamwebAudioRepository.isDirectAudioUrl(normalized)) {
                addDirectAudio(normalized, null, "ملفات صوتية مستخرجة من الصفحة")
            }
        }

        val note = when {
            audioItems.isNotEmpty() && subfolders.isNotEmpty() ->
                "تم جلب ${audioItems.size} مادة صوتية و${subfolders.size} قسماً/صفحة مباشرة من إسلام ويب"
            audioItems.isNotEmpty() ->
                "تم جلب ${audioItems.size} مادة صوتية مباشرة من إسلام ويب"
            subfolders.isNotEmpty() ->
                "تم جلب ${subfolders.size} قسماً وقائمة فرعية مباشرة من إسلام ويب — اضغط لفتح محتواها"
            else ->
                "لم تُعثر على روابط إضافية في هذه الصفحة"
        }

        return IslamwebPageCrawlResult(
            pageUrl = pageUrl,
            pageTitleAr = pageTitle,
            subfolders = subfolders,
            audioItems = audioItems.take(250),
            nextPageUrl = nextPageUrl,
            isLiveFromIslamweb = audioItems.isNotEmpty() || subfolders.isNotEmpty(),
            statusNoteAr = note
        )
    }

    /**
     * Resolves an indirect Islamweb track/player/download URL to a direct playable MP3/audio URL.
     */
    suspend fun resolvePlayableAudioUrl(rawUrl: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = rawUrl.trim()
            require(clean.startsWith("http://") || clean.startsWith("https://")) {
                "رابط غير صالح"
            }
            if (IslamwebAudioRepository.isDirectAudioUrl(clean)) return@runCatching clean
            resolvedAudioCache[clean]?.let { return@runCatching it }

            val req = Request.Builder()
                .url(clean)
                .header("User-Agent", USER_AGENT)
                .header("Accept-Language", "ar,en;q=0.8")
                .header("Referer", PORTAL_LEGACY_URL)
                .build()

            client.newCall(req).execute().use { resp ->
                check(resp.isSuccessful) { "تعذر الوصول إلى الملف الصوتي (HTTP ${resp.code})" }
                val finalUrl = resp.request.url.toString()
                val contentType = resp.header("Content-Type").orEmpty().lowercase()

                if (contentType.startsWith("audio/") ||
                    contentType.contains("mpeg") ||
                    contentType.contains("octet-stream") ||
                    IslamwebAudioRepository.isDirectAudioUrl(finalUrl)
                ) {
                    resolvedAudioCache[clean] = finalUrl
                    return@runCatching finalUrl
                }

                val bytes = resp.body?.bytes() ?: ByteArray(0)
                val html = decodeHtmlBytes(bytes, contentType)

                // Prefer direct Islamweb attributes, meta contentUrl, audio/source tags, downloadmp3.php, then raw MP3 URLs
                val candidate = islamwebDirectAudioRegex.find(html)?.groupValues?.getOrNull(1)
                    ?: islamwebDirectAudioReverseRegex.find(html)?.groupValues?.getOrNull(2)
                    ?: metaContentUrlRegex.find(html)?.groupValues?.getOrNull(1)
                    ?: audioTagSrcRegex.find(html)?.groupValues?.getOrNull(1)
                    ?: dataAudioAttrRegex.find(html)?.groupValues?.getOrNull(1)
                        ?.takeIf { IslamwebAudioRepository.isDirectAudioUrl(it) || looksLikeDirectDownloadEndpoint(it) }
                    ?: jsAudioFieldRegex.find(html)?.groupValues?.getOrNull(1)
                    ?: anchorRegex.findAll(html)
                        .map { it.groupValues[1].replace("&amp;", "&").trim() }
                        .firstOrNull { IslamwebAudioRepository.isDirectAudioUrl(it) || looksLikeDirectDownloadEndpoint(it) }
                    ?: directAudioUrlRegex.find(html)?.value?.replace("\\/", "/")?.replace("&amp;", "&")

                check(!candidate.isNullOrBlank()) {
                    "لم يتم العثور على رابط صوتي مباشر داخل صفحة إسلام ويب هذه"
                }

                val absCandidate = resolveUrl(finalUrl, candidate)
                    ?: error("تعذر تكوين رابط الصوت النهائي")

                // If candidate is a downloadmp3.php endpoint, follow redirects once to grab final CDN URL
                val resolved = if (looksLikeDirectDownloadEndpoint(absCandidate) && !IslamwebAudioRepository.isDirectAudioUrl(absCandidate)) {
                    resolveRedirectTarget(absCandidate) ?: absCandidate
                } else {
                    absCandidate
                }
                resolvedAudioCache[clean] = resolved
                resolved
            }
        }
    }

    private fun resolveRedirectTarget(url: String): String? = runCatching {
        val req = Request.Builder()
            .url(url)
            .head()
            .header("User-Agent", USER_AGENT)
            .header("Referer", PORTAL_LEGACY_URL)
            .build()
        client.newCall(req).execute().use { resp ->
            val finalUrl = resp.request.url.toString()
            if (resp.isSuccessful && (
                    IslamwebAudioRepository.isDirectAudioUrl(finalUrl) ||
                        resp.header("Content-Type").orEmpty().lowercase().startsWith("audio/")
                    )
            ) finalUrl else null
        }
    }.getOrNull()

    private fun fetchHtmlWithCharset(url: String): Pair<String, String>? = runCatching {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "ar,en-US;q=0.8,en;q=0.6")
            .header("Referer", PORTAL_LEGACY_URL)
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@use null
            val bytes = resp.body?.bytes() ?: return@use null
            if (bytes.isEmpty()) return@use null
            val html = decodeHtmlBytes(bytes, resp.header("Content-Type").orEmpty())
            resp.request.url.toString() to html
        }
    }.getOrNull()

    internal fun decodeHtmlBytes(bytes: ByteArray, contentTypeHeader: String): String {
        val headerCharset = metaCharsetRegex.find(contentTypeHeader)?.groupValues?.getOrNull(1)
        val previewAscii = String(bytes.copyOfRange(0, minOf(bytes.size, 1500)), Charsets.ISO_8859_1)
        val metaCharset = metaCharsetRegex.find(previewAscii)?.groupValues?.getOrNull(1)
        val rawName = (headerCharset ?: metaCharset)?.trim()?.lowercase()
        val chosen = when (rawName) {
            "windows-1256", "cp1256", "win1256" -> runCatching { Charset.forName("windows-1256") }.getOrDefault(Charsets.UTF_8)
            "iso-8859-6" -> runCatching { Charset.forName("ISO-8859-6") }.getOrDefault(Charsets.UTF_8)
            else -> Charsets.UTF_8
        }
        val decoded = String(bytes, chosen)
        // If UTF-8 produced lots of replacement chars on legacy Arabic pages, retry windows-1256
        if (chosen == Charsets.UTF_8 && decoded.count { it == '\uFFFD' } > 8) {
            val cp1256 = runCatching { Charset.forName("windows-1256") }.getOrNull()
            if (cp1256 != null) {
                val alt = String(bytes, cp1256)
                if (alt.count { it == '\uFFFD' } < decoded.count { it == '\uFFFD' }) {
                    return alt
                }
            }
        }
        return decoded
    }

    fun classifyCategory(title: String, url: String): IslamwebCategory {
        val hay = "$title $url".lowercase()
        return when {
            hay.contains("quran") || hay.contains("rewaya") || hay.contains("sura") ||
                hay.contains("readlist") || hay.contains("fullsurah") || hay.contains("قرآن") ||
                hay.contains("تلاوة") || hay.contains("مصحف") || hay.contains("رواية") ||
                hay.contains("قراء") || hay.contains("سورة") -> IslamwebCategory.RECITATIONS

            hay.contains("khotab") || hay.contains("khotba") || hay.contains("khutba") ||
                hay.contains("خطب") || hay.contains("خطبة") || hay.contains("جمعة") -> IslamwebCategory.KHOTAB

            hay.contains("mutoon") || hay.contains("moton") || hay.contains("matn") ||
                hay.contains("متن") || hay.contains("متون") || hay.contains("منظوم") ||
                hay.contains("شاطبية") || hay.contains("جزرية") || hay.contains("آجرومية") -> IslamwebCategory.MUTOON

            hay.contains("book") || hay.contains("library") || hay.contains("الكتاب المسموع") ||
                hay.contains("كتب مسموعة") || hay.contains("كتاب مسموع") -> IslamwebCategory.AUDIOBOOKS

            hay.contains("nashid") || hay.contains("nasheed") || hay.contains("anashid") ||
                hay.contains("أناشيد") || hay.contains("اناشيد") || hay.contains("نشيد") ||
                hay.contains("قصائد") || hay.contains("قصيدة") || hay.contains("مدائح") -> IslamwebCategory.ANASHEED

            hay.contains("azan") || hay.contains("athan") || hay.contains("adhan") ||
                hay.contains("أذان") || hay.contains("اذان") || hay.contains("مؤذن") -> IslamwebCategory.AZAN

            hay.contains("azkar") || hay.contains("adhkar") || hay.contains("doaa") ||
                hay.contains("dua") || hay.contains("ruqya") || hay.contains("roqya") ||
                hay.contains("أذكار") || hay.contains("اذكار") || hay.contains("أدعية") ||
                hay.contains("ادعية") || hay.contains("دعاء") || hay.contains("رقية") -> IslamwebCategory.ADHKAR_DUA

            hay.contains("series") || hay.contains("silsila") || hay.contains("سلسل") ||
                hay.contains("سلاسل") || hay.contains("دورة") || hay.contains("شرح ") -> IslamwebCategory.SERIES

            else -> IslamwebCategory.LECTURES
        }
    }

    private fun isIslamwebAudioPage(url: String): Boolean {
        val lower = url.lowercase()
        val host = runCatching { URI(url).host?.lowercase().orEmpty() }.getOrDefault("")
        if (!host.endsWith("islamweb.net")) return false
        return lower.contains("audio.islamweb.net") ||
            lower.contains("/ar/sound") ||
            lower.contains("/ar/audio") ||
            lower.contains("/audio/") ||
            lower.contains("page=")
    }

    private fun isPortalRootUrl(url: String): Boolean {
        val clean = url.substringBefore('?').substringBefore('#').trimEnd('/').lowercase()
        return clean == "https://audio.islamweb.net/audio" ||
            clean == "https://audio.islamweb.net" ||
            clean == "https://www.islamweb.net/ar/sound" ||
            clean == "https://www.islamweb.net/ar/audio"
    }

    private fun looksLikeDirectDownloadEndpoint(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("downloadmp3") ||
            lower.contains("download.php") ||
            lower.contains("/download/") && (lower.contains("audio") || lower.contains("mp3") || lower.contains("id="))
    }

    private fun looksLikeSingleAudioTrackPage(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("audioid=") ||
            lower.contains("page=audioinfo") ||
            lower.contains("page=listen") ||
            lower.contains("page=fullsurah") ||
            lower.contains("listen.php") ||
            lower.contains("soundid=") ||
            Regex("""/ar/sound/\d+""").containsMatchIn(lower) ||
            Regex("""/ar/audio/\d+""").containsMatchIn(lower)
    }

    private fun isNextPageLink(title: String, href: String): Boolean {
        val t = title.trim()
        val h = href.lowercase()
        return (t == "التالي" || t == "التالى" || t == "الصفحة التالية" || t.equals("next", ignoreCase = true) || t == "»") &&
            (h.contains("page") || h.contains("pageno") || h.contains("start=") || h.contains("offset="))
    }

    private fun isBlocked(title: String, url: String): Boolean {
        val hay = "$title $url".lowercase()
        return blockedNavKeywords.any { hay.contains(it) }
    }

    private fun normalizeUrlKey(url: String): String =
        url.substringBefore('#').trim().trimEnd('/').lowercase()

    private fun resolveUrl(baseUrl: String, candidate: String): String? = runCatching {
        val trimmed = candidate.trim()
        when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.startsWith("//") -> "https:$trimmed"
            else -> URI(baseUrl).resolve(trimmed).toString()
        }
    }.getOrNull()

    private fun deriveTitleFromUrl(url: String): String {
        val raw = url.substringBefore('?').substringAfterLast('/').substringBeforeLast('.')
        return runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
            .replace('_', ' ')
            .replace('-', ' ')
            .trim()
            .takeIf { it.isNotBlank() }
            ?: "ملف صوتي"
    }

    internal fun cleanHtmlText(raw: String): String {
        var text = stripTagsRegex.replace(raw, " ")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&#39;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&laquo;", "«")
            .replace("&raquo;", "»")
        text = numericEntityRegex.replace(text) { m ->
            m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: ""
        }
        text = hexEntityRegex.replace(text) { m ->
            m.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: ""
        }
        return multiSpaceRegex.replace(text, " ").trim()
    }
}
