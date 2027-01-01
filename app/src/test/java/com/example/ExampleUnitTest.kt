package com.example

import com.example.data.audio.AudioCatalog
import com.example.data.audio.M3uPlaylistParser
import com.example.data.audio.MediaCatalog
import com.example.data.audio.ShiaChannelFilter
import com.example.data.audio.VideoChannelCategory
import com.example.data.content.AdhkarRepository
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.quran.QuranTvCatalog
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
    assertTrue(SalawatVoiceCatalog.voices.size >= 10)
    assertTrue(SalawatVoiceCatalog.voices.all { it.streamUrl.startsWith("https://") })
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

    val parsed = M3uPlaylistParser.parse(sampleM3u, playlistLabel = "قائمتي")
    assertEquals(3, parsed.channels.size)
    assertEquals(1, parsed.filteredCount)
    assertEquals("القرآن الكريم مكة", parsed.channels[0].titleAr)
    assertTrue(parsed.channels[0].isCustomImported)
    assertEquals(VideoChannelCategory.CUSTOM_IPTV, parsed.channels[0].category)
    assertEquals("قناة المجد العلمية", parsed.channels[1].titleAr)
    assertEquals("قناة زاد", parsed.channels[2].titleAr)
  }
}

