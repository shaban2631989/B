package com.example.data.local

import org.json.JSONArray
import org.json.JSONObject

data class PageLayoutConfig(
    val navTabOrder: List<String> = emptyList(),
    val homeSectionOrder: List<String> = emptyList(),
    val hiddenHomeSections: Set<String> = emptySet(),
    val libraryOrder: List<String> = emptyList(),
    val hiddenLibraryItems: Set<String> = emptySet(),
    val audioOrder: List<String> = emptyList(),
    val hiddenAudioIds: Set<String> = emptySet(),
    val videoOrder: List<String> = emptyList(),
    val hiddenVideoIds: Set<String> = emptySet(),
    val quranSortMode: String = "mushaf", // "mushaf", "ayahs_desc", "ayahs_asc", "revelation"
    val quranSurahOrder: List<Int> = emptyList(),
    val hiddenSurahs: Set<Int> = emptySet(),
    val settingsOrder: List<String> = emptyList(),
    val customLabels: Map<String, String> = emptyMap()
)

object PageLayoutSerializer {
    fun encode(cfg: PageLayoutConfig): String {
        val root = JSONObject()
        root.put("navTabOrder", JSONArray(cfg.navTabOrder))
        root.put("homeSectionOrder", JSONArray(cfg.homeSectionOrder))
        root.put("hiddenHomeSections", JSONArray(cfg.hiddenHomeSections.toList()))
        root.put("libraryOrder", JSONArray(cfg.libraryOrder))
        root.put("hiddenLibraryItems", JSONArray(cfg.hiddenLibraryItems.toList()))
        root.put("audioOrder", JSONArray(cfg.audioOrder))
        root.put("hiddenAudioIds", JSONArray(cfg.hiddenAudioIds.toList()))
        root.put("videoOrder", JSONArray(cfg.videoOrder))
        root.put("hiddenVideoIds", JSONArray(cfg.hiddenVideoIds.toList()))
        root.put("quranSortMode", cfg.quranSortMode)
        root.put("quranSurahOrder", JSONArray(cfg.quranSurahOrder))
        root.put("hiddenSurahs", JSONArray(cfg.hiddenSurahs.toList()))
        root.put("settingsOrder", JSONArray(cfg.settingsOrder))
        val labelsObj = JSONObject()
        cfg.customLabels.forEach { (k, v) -> labelsObj.put(k, v) }
        root.put("customLabels", labelsObj)
        return root.toString()
    }

    fun decode(raw: String): PageLayoutConfig {
        if (raw.isBlank()) return PageLayoutConfig()
        return runCatching {
            val root = JSONObject(raw)
            val labels = mutableMapOf<String, String>()
            root.optJSONObject("customLabels")?.let { obj ->
                val it = obj.keys()
                while (it.hasNext()) {
                    val key = it.next()
                    labels[key] = obj.optString(key)
                }
            }
            PageLayoutConfig(
                navTabOrder = root.optStringList("navTabOrder"),
                homeSectionOrder = root.optStringList("homeSectionOrder"),
                hiddenHomeSections = root.optStringList("hiddenHomeSections").toSet(),
                libraryOrder = root.optStringList("libraryOrder"),
                hiddenLibraryItems = root.optStringList("hiddenLibraryItems").toSet(),
                audioOrder = root.optStringList("audioOrder"),
                hiddenAudioIds = root.optStringList("hiddenAudioIds").toSet(),
                videoOrder = root.optStringList("videoOrder"),
                hiddenVideoIds = root.optStringList("hiddenVideoIds").toSet(),
                quranSortMode = root.optString("quranSortMode", "mushaf"),
                quranSurahOrder = root.optIntList("quranSurahOrder"),
                hiddenSurahs = root.optIntList("hiddenSurahs").toSet(),
                settingsOrder = root.optStringList("settingsOrder"),
                customLabels = labels
            )
        }.getOrDefault(PageLayoutConfig())
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i)
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    private fun JSONObject.optIntList(key: String): List<Int> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                add(arr.optInt(i))
            }
        }
    }

    fun <T> applyStringOrder(
        items: List<T>,
        savedOrder: List<String>,
        keyOf: (T) -> String
    ): List<T> {
        if (savedOrder.isEmpty()) return items
        val rank = savedOrder.withIndex().associate { it.value to it.index }
        return items.sortedBy { rank[keyOf(it)] ?: Int.MAX_VALUE }
    }

    fun moveStringKey(
        currentDisplayedKeys: List<String>,
        key: String,
        delta: Int
    ): List<String> {
        val mutable = currentDisplayedKeys.toMutableList()
        val idx = mutable.indexOf(key)
        if (idx < 0) return mutable
        val target = (idx + delta).coerceIn(0, mutable.lastIndex)
        if (target == idx) return mutable
        mutable.removeAt(idx)
        mutable.add(target, key)
        return mutable
    }
}
