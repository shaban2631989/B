package com.example.data.content

import com.example.data.quran.toArabicDigits
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar

enum class AdhkarDisplayWhen(val titleAr: String, val descAr: String) {
    AUTO_BY_TIME("تلقائياً حسب الوقت", "أذكار الصباح صباحاً، والمساء مساءً، والنوم ليلاً"),
    ALL_ENABLED("جميع الأذكار المفعّلة", "عرض كل الأذكار المفعّلة في أي وقت"),
    SCHEDULED_ONLY("في توقيتها المحدد فقط", "يُبرز الأذكار المجدولة عند اقتراب أو حلول وقتها")
}

data class DhikrOverrideConfig(
    val id: String,
    val customTextAr: String? = null,
    val customVirtueAr: String? = null,
    val customTargetCount: Int? = null,
    val enabled: Boolean = true,
    val scheduledHour: Int? = null,
    val scheduledMinute: Int? = null,
    val notifyAtScheduledTime: Boolean = false,
    val isCustomAdded: Boolean = false,
    val categoryName: String = DhikrCategory.MORNING.name
)

data class EffectiveDhikrItem(
    val item: DhikrItem,
    val enabled: Boolean,
    val scheduledHour: Int?,
    val scheduledMinute: Int?,
    val notifyAtScheduledTime: Boolean,
    val isCustomAdded: Boolean
) {
    fun formattedScheduleTimeAr(): String? {
        val h = scheduledHour ?: return null
        val m = scheduledMinute ?: 0
        val period = if (h < 12) "ص" else "م"
        val dispH = when {
            h == 0 -> 12
            h > 12 -> h - 12
            else -> h
        }
        return "${dispH.toArabicDigits()}:${m.toTwoArabicDigits()} $period"
    }
}

fun Int.toTwoArabicDigits(): String = if (this < 10) "٠${this.toArabicDigits()}" else this.toArabicDigits()

object CustomAdhkarCatalog {

    fun encodeConfigs(map: Map<String, DhikrOverrideConfig>): String {
        val arr = JSONArray()
        map.values.forEach { cfg ->
            arr.put(JSONObject().apply {
                put("id", cfg.id)
                if (cfg.customTextAr != null) put("text", cfg.customTextAr)
                if (cfg.customVirtueAr != null) put("virtue", cfg.customVirtueAr)
                if (cfg.customTargetCount != null) put("count", cfg.customTargetCount)
                put("enabled", cfg.enabled)
                if (cfg.scheduledHour != null) put("hour", cfg.scheduledHour)
                if (cfg.scheduledMinute != null) put("min", cfg.scheduledMinute)
                put("notify", cfg.notifyAtScheduledTime)
                put("custom", cfg.isCustomAdded)
                put("cat", cfg.categoryName)
            })
        }
        return arr.toString()
    }

    fun decodeConfigs(raw: String): Map<String, DhikrOverrideConfig> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            val result = linkedMapOf<String, DhikrOverrideConfig>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.getString("id")
                result[id] = DhikrOverrideConfig(
                    id = id,
                    customTextAr = if (obj.has("text")) obj.getString("text") else null,
                    customVirtueAr = if (obj.has("virtue")) obj.getString("virtue") else null,
                    customTargetCount = if (obj.has("count")) obj.getInt("count") else null,
                    enabled = obj.optBoolean("enabled", true),
                    scheduledHour = if (obj.has("hour")) obj.getInt("hour") else null,
                    scheduledMinute = if (obj.has("min")) obj.getInt("min") else null,
                    notifyAtScheduledTime = obj.optBoolean("notify", false),
                    isCustomAdded = obj.optBoolean("custom", false),
                    categoryName = obj.optString("cat", DhikrCategory.MORNING.name)
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    fun allEffectiveItems(configs: Map<String, DhikrOverrideConfig>): List<EffectiveDhikrItem> {
        val baseItems = AdhkarRepository.items.map { base ->
            val cfg = configs[base.id]
            EffectiveDhikrItem(
                item = base.copy(
                    textAr = cfg?.customTextAr ?: base.textAr,
                    virtueAr = cfg?.customVirtueAr ?: base.virtueAr,
                    targetCount = cfg?.customTargetCount ?: base.targetCount
                ),
                enabled = cfg?.enabled ?: true,
                scheduledHour = cfg?.scheduledHour,
                scheduledMinute = cfg?.scheduledMinute,
                notifyAtScheduledTime = cfg?.notifyAtScheduledTime ?: false,
                isCustomAdded = false
            )
        }

        val customItems = configs.values
            .filter { it.isCustomAdded && !it.customTextAr.isNullOrBlank() }
            .map { cfg ->
                val cat = DhikrCategory.entries.firstOrNull { it.name == cfg.categoryName }
                    ?: DhikrCategory.MORNING
                EffectiveDhikrItem(
                    item = DhikrItem(
                        id = cfg.id,
                        category = cat,
                        textAr = cfg.customTextAr.orEmpty(),
                        virtueAr = cfg.customVirtueAr ?: "ذكر مضاف من إعداداتك",
                        referenceAr = "ذكر مخصص",
                        targetCount = (cfg.customTargetCount ?: 1).coerceAtLeast(1)
                    ),
                    enabled = cfg.enabled,
                    scheduledHour = cfg.scheduledHour,
                    scheduledMinute = cfg.scheduledMinute,
                    notifyAtScheduledTime = cfg.notifyAtScheduledTime,
                    isCustomAdded = true
                )
            }

        return customItems + baseItems
    }

    fun effectiveForCategory(
        category: DhikrCategory,
        configs: Map<String, DhikrOverrideConfig>,
        onlyEnabled: Boolean = true
    ): List<EffectiveDhikrItem> {
        return allEffectiveItems(configs).filter { entry ->
            entry.item.category == category && (!onlyEnabled || entry.enabled)
        }
    }

    fun suggestedCategoryForNow(nowHour: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): DhikrCategory {
        return when (nowHour) {
            in 4..11 -> DhikrCategory.MORNING
            in 15..20 -> DhikrCategory.EVENING
            in 21..23, in 0..3 -> DhikrCategory.SLEEP
            else -> DhikrCategory.AFTER_PRAYER
        }
    }

    fun activeScheduledNow(
        configs: Map<String, DhikrOverrideConfig>,
        windowMinutes: Int = 30
    ): List<EffectiveDhikrItem> {
        val cal = Calendar.getInstance()
        val nowTotal = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        return allEffectiveItems(configs).filter { entry ->
            if (!entry.enabled) return@filter false
            val h = entry.scheduledHour ?: return@filter false
            val m = entry.scheduledMinute ?: 0
            val schedTotal = h * 60 + m
            kotlin.math.abs(nowTotal - schedTotal) <= windowMinutes
        }
    }
}
