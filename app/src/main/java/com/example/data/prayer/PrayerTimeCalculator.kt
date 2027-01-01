package com.example.data.prayer

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class CityOption(
    val id: String,
    val nameAr: String,
    val countryAr: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val defaultMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA
)

enum class CalculationMethod(
    val id: String,
    val nameAr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Double? = null
) {
    UMM_AL_QURA("umm_al_qura", "أم القرى (مكة المكرمة)", 18.5, 0.0, 90.0),
    EGYPT("egypt", "الهيئة المصرية العامة للمساحة", 19.5, 17.5),
    MWL("mwl", "رابطة العالم الإسلامي", 18.0, 17.0),
    ISNA("isna", "أمريكا الشمالية (ISNA)", 15.0, 15.0),
    KARACHI("karachi", "جامعة العلوم الإسلامية (كراتشي)", 18.0, 18.0)
}

enum class PrayerType(val key: String, val nameAr: String) {
    FAJR("fajr", "الفجر"),
    SUNRISE("sunrise", "الشروق"),
    DHUHR("dhuhr", "الظهر"),
    ASR("asr", "العصر"),
    MAGHRIB("maghrib", "المغرب"),
    ISHA("isha", "العشاء")
}

data class PrayerTimeEntry(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val timestampMillis: Long
) {
    fun formattedArabic(): String {
        val period = if (hour < 12) "ص" else "م"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%d:%02d %s", displayHour, minute, period)
    }
}

data class DailyPrayerSchedule(
    val city: CityOption,
    val method: CalculationMethod,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry,
    val remainingMillis: Long
)

object IslamicCities {
    val all: List<CityOption> = listOf(
        CityOption("makkah", "مكة المكرمة", "السعودية", 21.3891, 39.8579, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("madinah", "المدينة المنورة", "السعودية", 24.5247, 39.5692, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("riyadh", "الرياض", "السعودية", 24.7136, 46.6753, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("jeddah", "جدة", "السعودية", 21.4858, 39.1925, "Asia/Riyadh", CalculationMethod.UMM_AL_QURA),
        CityOption("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo", CalculationMethod.EGYPT),
        CityOption("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo", CalculationMethod.EGYPT),
        CityOption("quds", "القدس الشريف", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem", CalculationMethod.MWL),
        CityOption("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman", CalculationMethod.MWL),
        CityOption("dubai", "دبي", "الإمارات", 25.2048, 55.2708, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityOption("abudhabi", "أبوظبي", "الإمارات", 24.4539, 54.3773, "Asia/Dubai", CalculationMethod.UMM_AL_QURA),
        CityOption("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar", CalculationMethod.UMM_AL_QURA),
        CityOption("kuwait", "الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait", CalculationMethod.UMM_AL_QURA),
        CityOption("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad", CalculationMethod.MWL),
        CityOption("damascus", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus", CalculationMethod.MWL),
        CityOption("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca", CalculationMethod.MWL),
        CityOption("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis", CalculationMethod.MWL),
        CityOption("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers", CalculationMethod.MWL),
        CityOption("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul", CalculationMethod.MWL)
    )

    fun byId(id: String): CityOption = all.firstOrNull { it.id == id } ?: all.first()

    fun nearestByCoordinates(lat: Double, lon: Double): CityOption {
        return all.minByOrNull { city ->
            val dLat = lat - city.latitude
            val dLon = lon - city.longitude
            dLat * dLat + dLon * dLon
        } ?: all.first()
    }

    fun resolveEffectiveCity(
        selectedCityId: String,
        useCustomLocation: Boolean,
        customLat: Double,
        customLon: Double,
        customName: String,
        customTimeZoneId: String
    ): CityOption {
        if (!useCustomLocation) return byId(selectedCityId)
        val nearest = nearestByCoordinates(customLat, customLon)
        val tzId = customTimeZoneId.ifBlank { TimeZone.getDefault().id }
        return CityOption(
            id = "custom_map",
            nameAr = customName.trim().ifBlank { "موقعي المحدد على الخريطة" },
            countryAr = String.format(java.util.Locale.US, "%.4f°, %.4f°", customLat, customLon),
            latitude = customLat,
            longitude = customLon,
            timeZoneId = tzId,
            defaultMethod = nearest.defaultMethod
        )
    }
}

/**
 * Pure Kotlin offline astronomical prayer time calculator (based on USNO / Jean Meeus solar equations).
 */
object PrayerTimeCalculator {

    private fun degToRad(deg: Double) = deg * Math.PI / 180.0
    private fun radToDeg(rad: Double) = rad * 180.0 / Math.PI
    private fun fixAngle(a: Double): Double {
        var angle = a - 360.0 * floor(a / 360.0)
        if (angle < 0) angle += 360.0
        return angle
    }
    private fun fixHour(h: Double): Double {
        var hour = h - 24.0 * floor(h / 24.0)
        if (hour < 0) hour += 24.0
        return hour
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val declination = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        val eqt = q / 15.0 - fixHour(ra)
        return Pair(declination, eqt)
    }

    private fun computeTime(
        jd: Double,
        angleDeg: Double,
        lat: Double,
        longitude: Double,
        tzOffset: Double,
        isMorning: Boolean
    ): Double {
        val (decl, eqt) = sunPosition(jd)
        val noon = fixHour(12.0 + tzOffset - longitude / 15.0 - eqt)
        val num = -sin(degToRad(angleDeg)) - sin(degToRad(decl)) * sin(degToRad(lat))
        val den = cos(degToRad(decl)) * cos(degToRad(lat))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = radToDeg(acos(ratio)) / 15.0
        return if (isMorning) noon - t else noon + t
    }

    private fun computeAsrTime(
        jd: Double,
        lat: Double,
        longitude: Double,
        tzOffset: Double,
        shadowFactor: Double = 1.0 // Shafi'i / Standard
    ): Double {
        val (decl, eqt) = sunPosition(jd)
        val noon = fixHour(12.0 + tzOffset - longitude / 15.0 - eqt)
        val angle = -radToDeg(atan(1.0 / (shadowFactor + tan(degToRad(abs(lat - decl))))))
        val num = -sin(degToRad(angle)) - sin(degToRad(decl)) * sin(degToRad(lat))
        val den = cos(degToRad(decl)) * cos(degToRad(lat))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = radToDeg(acos(ratio)) / 15.0
        return noon + t
    }

    fun calculateSchedule(
        city: CityOption,
        method: CalculationMethod,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val entriesToday = calculateForDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            city = city,
            method = method,
            tz = tz
        )

        val upcoming = entriesToday.firstOrNull {
            it.type != PrayerType.SUNRISE && it.timestampMillis > nowMillis
        }

        val (nextPrayer, remaining) = if (upcoming != null) {
            upcoming to (upcoming.timestampMillis - nowMillis)
        } else {
            // Next Fajr is tomorrow
            val tomorrowCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, 1)
            }
            val tomorrowEntries = calculateForDate(
                year = tomorrowCal.get(Calendar.YEAR),
                month = tomorrowCal.get(Calendar.MONTH) + 1,
                day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
                city = city,
                method = method,
                tz = tz
            )
            val fajrTomorrow = tomorrowEntries.first { it.type == PrayerType.FAJR }
            fajrTomorrow to (fajrTomorrow.timestampMillis - nowMillis).coerceAtLeast(0L)
        }

        return DailyPrayerSchedule(
            city = city,
            method = method,
            entries = entriesToday,
            nextPrayer = nextPrayer,
            remainingMillis = remaining
        )
    }

    private fun calculateForDate(
        year: Int,
        month: Int,
        day: Int,
        city: CityOption,
        method: CalculationMethod,
        tz: TimeZone
    ): List<PrayerTimeEntry> {
        val baseCal = Calendar.getInstance(tz).apply {
            set(year, month - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(baseCal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)

        val (_, eqt) = sunPosition(jd)
        val dhuhr = fixHour(12.0 + tzOffsetHours - city.longitude / 15.0 - eqt) + (1.0 / 60.0) // 1 min safety
        val fajr = computeTime(jd, method.fajrAngle, city.latitude, city.longitude, tzOffsetHours, true)
        val sunrise = computeTime(jd, 0.833, city.latitude, city.longitude, tzOffsetHours, true)
        val asr = computeAsrTime(jd, city.latitude, city.longitude, tzOffsetHours, 1.0)
        val maghrib = computeTime(jd, 0.833, city.latitude, city.longitude, tzOffsetHours, false)
        val isha = if (method.ishaMinutesAfterMaghrib != null) {
            maghrib + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            computeTime(jd, method.ishaAngle, city.latitude, city.longitude, tzOffsetHours, false)
        }

        fun toEntry(type: PrayerType, hoursDouble: Double): PrayerTimeEntry {
            val totalMinutes = Math.round(fixHour(hoursDouble) * 60.0).toInt()
            val h = (totalMinutes / 60) % 24
            val m = totalMinutes % 60
            val c = Calendar.getInstance(tz).apply {
                set(year, month - 1, day, h, m, 0)
                set(Calendar.MILLISECOND, 0)
            }
            return PrayerTimeEntry(type, h, m, c.timeInMillis)
        }

        return listOf(
            toEntry(PrayerType.FAJR, fajr),
            toEntry(PrayerType.SUNRISE, sunrise),
            toEntry(PrayerType.DHUHR, dhuhr),
            toEntry(PrayerType.ASR, asr),
            toEntry(PrayerType.MAGHRIB, maghrib),
            toEntry(PrayerType.ISHA, isha)
        )
    }

    fun formatCountdown(millis: Long): String {
        val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }
}
