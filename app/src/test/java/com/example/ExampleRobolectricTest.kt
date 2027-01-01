package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.audio.M3uPlaylistParser
import org.junit.Assert.assertEquals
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
    val parsed = M3uPlaylistParser.parse(jsonIptv, playlistLabel = "ملف IPTV")
    assertEquals(2, parsed.channels.size)

    val encoded = M3uPlaylistParser.encodeVideoItems(parsed.channels)
    val decoded = M3uPlaylistParser.decodeVideoItems(encoded)
    assertEquals(2, decoded.size)
    assertEquals("السنة النبوية مباشر", decoded[0].titleAr)
    assertTrue(decoded[0].isCustomImported)
  }
}
