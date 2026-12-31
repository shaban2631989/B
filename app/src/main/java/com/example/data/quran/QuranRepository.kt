package com.example.data.quran

import com.example.data.local.CachedSurahEntity
import com.example.data.local.IslamicAppDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class SurahLoadResult {
    data class Success(
        val verses: List<Ayah>,
        val tafsirByAyah: Map<Int, String>,
        val isFromOfflineCache: Boolean
    ) : SurahLoadResult()

    data class Error(val messageAr: String) : SurahLoadResult()
}

class QuranRepository(private val dao: IslamicAppDao) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun loadSurahVerses(
        surahNumber: Int,
        mushafEditionId: String = "uthmani",
        tafsirEditionId: String = "ar.muyassar"
    ): SurahLoadResult = withContext(Dispatchers.IO) {
        val mushaf = MushafTafsirCatalog.mushafById(mushafEditionId)
        val tafsir = MushafTafsirCatalog.tafsirById(tafsirEditionId)

        val versesPair = loadEditionVerses(surahNumber, mushaf)
            ?: return@withContext SurahLoadResult.Error(
                "تعذّر تحميل السورة الآن. يرجى التحقق من الاتصال بالإنترنت."
            )

        val tafsirMap = loadTafsirForSurah(surahNumber, tafsir)

        SurahLoadResult.Success(
            verses = versesPair.first,
            tafsirByAyah = tafsirMap,
            isFromOfflineCache = versesPair.second
        )
    }

    private suspend fun loadEditionVerses(
        surahNumber: Int,
        mushaf: MushafEdition
    ): Pair<List<Ayah>, Boolean>? {
        val cacheKey = mushaf.cacheBucket + surahNumber

        // 1. Check Room offline cache first for exact selected Mushaf script
        dao.getCachedSurah(cacheKey)?.let { cached ->
            val parsed = parseVersesJson(cached.versesJson)
            if (parsed.isNotEmpty()) {
                return parsed to true
            }
        }

        // 2. If default Uthmani and bundled offline verses exist, return immediately
        if (mushaf.id == "uthmani") {
            QuranIndex.bundledVerses[surahNumber]?.let {
                return it to true
            }
        }

        // 3. Fetch selected Mushaf edition from AlQuran Cloud API and cache in Room
        val fetched = fetchEditionFromNetwork(surahNumber, mushaf.apiIdentifier, cacheKey)
        if (fetched != null) {
            return fetched to false
        }

        // 4. Offline fallback using bundled verses (adapted if clean/simple requested)
        val fallback = QuranIndex.bundledVerses[surahNumber] ?: return null
        val adapted = if (mushaf.id == "clean") {
            fallback.map { Ayah(it.numberInSurah, QuranWordMeaningsCatalog.stripDiacriticsForDisplay(it.textAr)) }
        } else {
            fallback
        }
        return adapted to true
    }

    private suspend fun loadTafsirForSurah(
        surahNumber: Int,
        tafsir: TafsirEdition
    ): Map<Int, String> {
        val cacheKey = tafsir.cacheBucket + surahNumber

        dao.getCachedSurah(cacheKey)?.let { cached ->
            val parsed = parseVersesJson(cached.versesJson)
            if (parsed.isNotEmpty()) {
                return parsed.associate { it.numberInSurah to it.textAr }
            }
        }

        val fetched = fetchEditionFromNetwork(surahNumber, tafsir.apiIdentifier, cacheKey)
        if (fetched != null) {
            return fetched.associate { it.numberInSurah to it.textAr }
        }

        return MushafTafsirCatalog.bundledTafsir[surahNumber].orEmpty()
    }

    private suspend fun fetchEditionFromNetwork(
        surahNumber: Int,
        apiIdentifier: String,
        cacheKey: Int
    ): List<Ayah>? {
        return try {
            val request = Request.Builder()
                .url("https://api.alquran.cloud/v1/surah/$surahNumber/$apiIdentifier")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val data = json.getJSONObject("data")
                val ayahsArr = data.getJSONArray("ayahs")
                val verses = mutableListOf<Ayah>()
                val saveArr = JSONArray()
                for (i in 0 until ayahsArr.length()) {
                    val obj = ayahsArr.getJSONObject(i)
                    val num = obj.getInt("numberInSurah")
                    val text = obj.getString("text")
                    verses.add(Ayah(num, text))
                    saveArr.put(JSONObject().apply {
                        put("n", num)
                        put("t", text)
                    })
                }
                dao.saveCachedSurah(CachedSurahEntity(cacheKey, saveArr.toString()))
                verses
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseVersesJson(raw: String): List<Ayah> {
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(Ayah(o.getInt("n"), o.getString("t")))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
