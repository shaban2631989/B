package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.IptvSource
import com.example.data.audio.IptvSourceType
import com.example.data.audio.M3uPlaylistParser
import com.example.data.content.MuezzinCatalog
import com.example.data.content.MuezzinVoice
import com.example.data.content.SalawatVoiceCatalog
import com.example.data.content.SalawatVoiceOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `parse json iptv and round trip serialize`() {
    val jsonIptv = """
      {"channels":[
        {"name":"السنة النبوية مباشر","url":"https://win.holol.com/live/sunnah/playlist.m3u8","group":"الحرمين"},
        {"name":"قطر للقرآن","url":"https://qatartv.akamaized.net/hls/live/20000612/qtvquran/master.m3u8"}
      ]}
    """.trimIndent()
    val parsed = M3uPlaylistParser.parse(jsonIptv, playlistLabel = "ملف IPTV", sourcePlaylistId = "src_json")
    assertEquals(2, parsed.channels.size)

    val encoded = M3uPlaylistParser.encodeVideoItems(parsed.channels)
    val decoded = M3uPlaylistParser.decodeVideoItems(encoded)
    assertEquals(2, decoded.size)
    assertEquals("السنة النبوية مباشر", decoded[0].titleAr)
    assertEquals("src_json", decoded[0].sourcePlaylistId)
    assertTrue(decoded[0].isCustomImported)
  }

  @Test
  fun `iptv sources and custom audio voices round trip serialize`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val sources = listOf(
      IptvSource(
        id = "xt1",
        name = "باقة إسلامية",
        url = "http://srv:8080/get.php?username=a&password=b&type=m3u_plus&output=m3u8",
        type = IptvSourceType.XTREAM,
        serverUrl = "http://srv:8080",
        username = "a",
        password = "b",
        refreshIntervalHours = 3,
        channelCount = 12
      )
    )
    val decodedSources = M3uPlaylistParser.decodeIptvSources(M3uPlaylistParser.encodeIptvSources(sources))
    assertEquals(1, decodedSources.size)
    assertEquals(IptvSourceType.XTREAM, decodedSources[0].type)
    assertEquals(3, decodedSources[0].refreshIntervalHours)
    assertEquals(12, decodedSources[0].channelCount)

    val customMuezzin = listOf(
      MuezzinVoice(
        id = "custom_1",
        nameAr = "أذان خاص",
        mosqueOrStyleAr = "ملف مضاف",
        archiveCollectionId = null,
        fileKeyword = null,
        localFilePath = "/tmp/azan_custom.mp3",
        isCustomImported = true
      )
    )
    val decodedMuezzin = MuezzinCatalog.decodeCustomVoices(MuezzinCatalog.encodeCustomVoices(customMuezzin))
    assertEquals(1, decodedMuezzin.size)
    assertTrue(decodedMuezzin[0].isCustomImported)

    val firstBundledUri = MuezzinCatalog.resolveOfflineUriString(MuezzinCatalog.bundledVoices.first(), context.packageName)
    assertNotNull(firstBundledUri)
    assertTrue(firstBundledUri!!.startsWith("android.resource://"))

    val customSalawat = listOf(
      SalawatVoiceOption(
        id = "cs_1",
        nameAr = "صلاة مخصصة",
        styleAr = "ملف مضاف",
        streamUrl = "file:///tmp/salawat.mp3",
        isCustomImported = true
      )
    )
    val decodedSalawat = SalawatVoiceCatalog.decodeCustomVoices(SalawatVoiceCatalog.encodeCustomVoices(customSalawat))
    assertEquals(1, decodedSalawat.size)
    assertTrue(decodedSalawat[0].isCustomImported)
  }

  @Test
  fun `islamweb legacy category decoding maps cleanly`() {
    val decodedLegacy = com.example.data.content.IslamwebAudioRepository.decodeItems(
      """[{"id":"old_1","titleAr":"سورة","speakerAr":"قارئ","category":"QURAN","playlistTitleAr":"قائمة","streamUrl":"https://server8.mp3quran.net/afs/018.mp3"}]"""
    )
    assertEquals(1, decodedLegacy.size)
    assertEquals(com.example.data.content.IslamwebCategory.RECITATIONS, decodedLegacy[0].category)
  }
}
