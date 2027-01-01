package com.example

import com.example.data.audio.AudioCatalog
import com.example.data.audio.M3uPlaylistParser
import com.example.data.audio.MediaCatalog
import com.example.data.audio.ShiaChannelFilter
import com.example.data.audio.VideoChannelCategory
import com.example.data.content.AdhkarRepository
import com.example.data.content.IslamwebAudioRepository
import com.example.data.content.MuezzinCatalog
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.quran.QuranTvCatalog
import com.example.data.quran.QuranWordTimingLoader
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun shiaChannelsExcludedAndKeyChannelsPresent() {
    assertTrue(ShiaChannelFilter.isExcluded("Alquran (1080p)", "https://ktvlive.online/stream/hls/ch1.m3u8"))
    assertTrue(ShiaChannelFilter.isExcluded("قناة كربلاء", "https://example.com/live.m3u8"))
    assertTrue(ShiaChannelFilter.isExcluded("Quran TV", "https://ncdn.telewebion.ir/quran/live/playlist.m3u8"))
    assertFalse(ShiaChannelFilter.isExcluded("مصر قرآن كريم", "https://qatartv.akamaized.net/hls/live/20000612/qtvquran/master.m3u8"))

    val channels = MediaCatalog.islamicVideoChannels
    assertTrue(channels.any { it.id == "tv_misr_quran" })
    assertTrue(channels.any { it.id == "tv_majd_quran" })
    assertTrue(channels.any { it.id == "tv_alhamd" })
    assertTrue(channels.any { it.id == "tv_zad_ilmiya" })
    assertTrue(channels.none { ch ->
      ch.allCandidateUrls().any { url -> ShiaChannelFilter.isExcluded(ch.titleAr, url) || url.contains("archive.org") }
    })

    val radios = AudioCatalog.worldRadioStations
    assertTrue(radios.any { it.track.id == "ch_alhamd" })
    assertTrue(radios.any { it.track.id == "ch_zad_audio" })
    assertTrue(radios.none { ShiaChannelFilter.isExcluded(it.track.titleAr, it.track.streamUrl) })
  }

  @Test
  fun salawatAndAdhkarHaveMultipleAuthenticHumanVoices() {
    assertEquals(5, SalawatVoiceCatalog.bundledVoices.size)
    assertTrue(SalawatVoiceCatalog.bundledVoices.all { it.rawResId != null && it.rawResId != 0 })
    assertTrue(
      SalawatVoiceCatalog.resolveStreamUrl(
        SalawatVoiceCatalog.bundledVoices.first(),
        "com.example.test"
      ).startsWith("android.resource://com.example.test/")
    )
    assertTrue(SalawatVoiceCatalog.voices.size >= 15)
    assertTrue(SalawatVoiceCatalog.voices.all { it.rawResId != null || it.streamUrl.startsWith("https://") })
    assertTrue(AdhkarRepository.sheikhs.size >= 10)
    val ghamdi = QuranTvCatalog.reciterById("ghamdi")
    assertEquals("Ghamadi_40kbps", ghamdi.everyAyahFolder)
  }

  @Test
  fun m3uAndIptvPlaylistParserExtractsValidChannelsAndFiltersShia() {
    val sampleM3u = """
      #EXTM3U
      #EXTINF:-1 tvg-name="قناة القرآن" group-title="قرآنية",القرآن الكريم مكة
      #EXTVLCOPT:http-user-agent=VLC
      https://win.holol.com/live/quran/playlist.m3u8
      #EXTINF:-1 group-title="إسلامية",قناة كربلاء
      https://example.com/karbala.m3u8
      قناة المجد العلمية|https://tv.sunnahmediagroupe.com/index.m3u8
      قناة زاد,http://live.example.net/zad/stream.ts
    """.trimIndent()

    val parsed = M3uPlaylistParser.parse(sampleM3u, playlistLabel = "قائمتي", sourcePlaylistId = "src_1")
    assertEquals(3, parsed.channels.size)
    assertEquals(1, parsed.filteredCount)
    assertEquals("القرآن الكريم مكة", parsed.channels[0].titleAr)
    assertTrue(parsed.channels[0].isCustomImported)
    assertEquals("src_1", parsed.channels[0].sourcePlaylistId)
    assertEquals(VideoChannelCategory.CUSTOM_IPTV, parsed.channels[0].category)
    assertEquals("قناة المجد العلمية", parsed.channels[1].titleAr)
    assertEquals("قناة زاد", parsed.channels[2].titleAr)
  }

  @Test
  fun xtreamUrlBuilderAndBundledAdhanCatalogAreValid() {
    val url = M3uPlaylistParser.buildXtreamM3uUrl(
      serverUrl = "iptv.example.com:8080/",
      username = "user 1",
      password = "p@ss",
      outputFormat = "ts"
    )
    assertEquals(
      "http://iptv.example.com:8080/get.php?username=user+1&password=p%40ss&type=m3u_plus&output=ts",
      url
    )

    assertEquals(13, MuezzinCatalog.bundledVoices.size)
    assertTrue(MuezzinCatalog.bundledVoices.all { it.rawResId != null && it.rawResId != 0 })
    assertTrue(MuezzinCatalog.allVoices().size >= 18)
  }

  @Test
  fun quranWordTimingSplitsWaqfAndTracksActiveWord() {
    val words = QuranWordTimingLoader.splitAyahWords("بِسْمِ اللَّهِ الرَّحْمَٰنِ ۚ الرَّحِيمِ")
    assertEquals(4, words.size)
    assertTrue(words[2].contains("ۚ"))

    val segs = QuranWordTimingLoader.estimateWordSegments(words, 4000L)
    assertEquals(4, segs.size)
    assertEquals(0, QuranWordTimingLoader.findActiveWordIndex(segs, segs[0].startMs))
    assertEquals(3, QuranWordTimingLoader.findActiveWordIndex(segs, segs[3].startMs + 5L))
    assertTrue(segs.zipWithNext().all { (a, b) -> b.startMs >= a.endMs })
  }

  @Test
  fun islamwebParserExtractsOrderedM3uRssAndHtmlAudioLinks() {
    val m3u = """
      #EXTM3U
      #EXTINF:120,سورة الكهف
      https://server8.mp3quran.net/afs/018.mp3
      #EXTINF:90,أذكار الصباح
      https://www.hisnmuslim.com/audio/ar/75.mp3
    """.trimIndent()
    val m3uItems = IslamwebAudioRepository.parseAudioItemsFromContent(m3u, "https://audio.islamweb.net/list.m3u", "قائمة")
    assertEquals(2, m3uItems.size)
    assertEquals("سورة الكهف", m3uItems[0].titleAr)

    assertEquals("https://audio.islamweb.net/audio", IslamwebAudioRepository.OFFICIAL_PORTAL_URL)
    assertTrue(IslamwebAudioRepository.isDirectAudioUrl("https://audio.islamweb.net/audio/sample.mp3?download=1"))
    assertFalse(IslamwebAudioRepository.isDirectAudioUrl("https://audio.islamweb.net/audio"))

    val html = """<a href="/audio/lecture1.mp3">محاضرة 1</a><source src="https://cdn.example.com/dua.m4a">"""
    val htmlItems = IslamwebAudioRepository.parseAudioItemsFromContent(html, "https://audio.islamweb.net/ar/", "إسلام ويب")
    assertEquals(2, htmlItems.size)
    assertEquals("https://audio.islamweb.net/audio/lecture1.mp3", htmlItems[0].streamUrl)
    assertEquals("https://cdn.example.com/dua.m4a", htmlItems[1].streamUrl)

    // Verify all native sections are defined and populated (except user IMPORTED)
    val sections = IslamwebAudioRepository.browsableSections
    assertEquals(10, sections.size)
    assertFalse(sections.contains(com.example.data.content.IslamwebCategory.ALL))
    sections.filter { it != com.example.data.content.IslamwebCategory.IMPORTED }.forEach { cat ->
      assertTrue("Section $cat should have baseline items", IslamwebAudioRepository.baselineItemsFor(cat, emptyList()).isNotEmpty())
    }
    val azanItems = IslamwebAudioRepository.baselineItemsFor(com.example.data.content.IslamwebCategory.AZAN, emptyList())
    assertEquals(13, azanItems.size)
    assertTrue(azanItems.all { it.isBundledOffline && !it.isRemoteDownloadable })
  }

  @Test
  fun islamwebCrawlerExtractsFoldersTracksPaginationAndWindows1256() {
    val sampleHtml = """
      <html>
      <head><title>صوتيات إسلام ويب - المحاضرات</title></head>
      <body>
        <a href="/audio/index.php?page=rewaya&rewayaid=1">القرآن الكريم برواية حفص</a>
        <a href="/audio/index.php?page=khotab">خطب الجمعة</a>
        <a href="/audio/index.php?page=audioinfo&audioid=55432">محاضرة فضل التوبة</a>
        <a href="/audio/downloadmp3.php?audioid=9981">تحميل درس الإخلاص</a>
        <a href="/audio/index.php?page=speakers&pageno=2">التالي</a>
        <a href="/audio/index.php?page=khotab&shia=1">قناة كربلاء</a>
        <audio src="https://cdn.example.com/sermon.mp3"></audio>
      </body>
      </html>
    """.trimIndent()

    val parsed = com.example.data.content.IslamwebPortalCrawler.parsePageHtml(
      html = sampleHtml,
      pageUrl = "https://audio.islamweb.net/audio",
      defaultCategory = com.example.data.content.IslamwebCategory.ALL
    )
    assertTrue(parsed.isLiveFromIslamweb)
    // Shia link excluded, valid folders kept
    assertTrue(parsed.subfolders.any { it.category == com.example.data.content.IslamwebCategory.RECITATIONS })
    assertTrue(parsed.subfolders.any { it.category == com.example.data.content.IslamwebCategory.KHOTAB })
    assertTrue(parsed.subfolders.none { it.titleAr.contains("كربلاء") })
    // Direct MP3 + downloadmp3 + track page extracted
    assertTrue(parsed.audioItems.any { it.streamUrl == "https://cdn.example.com/sermon.mp3" && !it.needsStreamResolution })
    assertTrue(parsed.audioItems.any { it.streamUrl.contains("audioid=55432") && it.needsStreamResolution })
    assertTrue(parsed.audioItems.any { it.streamUrl.contains("downloadmp3.php?audioid=9981") })
    // Pagination detected
    assertEquals("https://audio.islamweb.net/audio/index.php?page=speakers&pageno=2", parsed.nextPageUrl)

    // Test Windows-1256 Arabic decoding
    val cp1256 = java.nio.charset.Charset.forName("windows-1256")
    val arabicSample = """<meta charset="windows-1256"><title>القرآن الكريم</title>"""
    val decoded = com.example.data.content.IslamwebPortalCrawler.decodeHtmlBytes(arabicSample.toByteArray(cp1256), "")
    assertTrue(decoded.contains("القرآن الكريم"))
  }

  @Test
  fun writtenAdhkarResolveToExactMatchingFullAudioRecordings() {
    val ikhlas = AdhkarRepository.items.first { it.id == "m2" }
    val ikhlasTrack = AdhkarRepository.resolveDhikrTrack(ikhlas, "alafasy")
    assertTrue(ikhlasTrack.streamUrl.endsWith("/112.mp3"))

    val eveningKursi = AdhkarRepository.items.first { it.id == "e1" }
    assertFalse(eveningKursi.textAr.contains("..."))

    val morningDua = AdhkarRepository.items.first { it.id == "m5" }
    val morningTrack = AdhkarRepository.resolveDhikrTrack(morningDua, "alafasy")
    assertEquals("https://www.hisnmuslim.com/audio/ar/77.mp3", morningTrack.streamUrl)
  }
}

