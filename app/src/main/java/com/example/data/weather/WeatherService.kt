package com.example.data.weather

import com.example.data.prayer.CityOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

enum class WeatherConditionKind {
    CLEAR_DAY,
    CLEAR_NIGHT,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    THUNDERSTORM,
    SNOW
}

data class CityWeatherState(
    val cityId: String = "makkah",
    val cityNameAr: String = "مكة المكرمة",
    val tempCelsius: Double? = null,
    val apparentTempCelsius: Double? = null,
    val tempMaxCelsius: Double? = null,
    val tempMinCelsius: Double? = null,
    val humidityPct: Int? = null,
    val windKmh: Double? = null,
    val weatherCode: Int? = null,
    val isDay: Boolean = true,
    val conditionAr: String = "جارٍ تحديث الطقس...",
    val conditionKind: WeatherConditionKind = WeatherConditionKind.CLEAR_DAY,
    val isLoading: Boolean = false,
    val errorAr: String? = null,
    val lastUpdatedMillis: Long? = null
)

object WeatherService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchCityWeather(city: CityOption): CityWeatherState = withContext(Dispatchers.IO) {
        val url =
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=${city.latitude}" +
                "&longitude=${city.longitude}" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,is_day,weather_code,wind_speed_10m" +
                "&daily=temperature_2m_max,temperature_2m_min" +
                "&forecast_days=1" +
                "&timezone=auto"

        runCatching {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext CityWeatherState(
                        cityId = city.id,
                        cityNameAr = city.nameAr,
                        conditionAr = "تعذّر جلب حالة الطقس",
                        isLoading = false,
                        errorAr = "HTTP ${resp.code}"
                    )
                }
                val body = resp.body?.string().orEmpty()
                val root = JSONObject(body)
                val current = root.getJSONObject("current")
                val temp = current.optDouble("temperature_2m")
                val apparent = current.optDouble("apparent_temperature")
                val humidity = current.optInt("relative_humidity_2m")
                val isDay = current.optInt("is_day", 1) == 1
                val code = current.optInt("weather_code", 0)
                val wind = current.optDouble("wind_speed_10m")

                val daily = root.optJSONObject("daily")
                val maxArr = daily?.optJSONArray("temperature_2m_max")
                val minArr = daily?.optJSONArray("temperature_2m_min")
                val maxTemp = if (maxArr != null && maxArr.length() > 0) maxArr.optDouble(0) else null
                val minTemp = if (minArr != null && minArr.length() > 0) minArr.optDouble(0) else null

                val (labelAr, kind) = describeWmoCode(code, isDay)

                CityWeatherState(
                    cityId = city.id,
                    cityNameAr = city.nameAr,
                    tempCelsius = temp.takeIf { !it.isNaN() },
                    apparentTempCelsius = apparent.takeIf { !it.isNaN() },
                    tempMaxCelsius = maxTemp?.takeIf { !it.isNaN() },
                    tempMinCelsius = minTemp?.takeIf { !it.isNaN() },
                    humidityPct = humidity,
                    windKmh = wind.takeIf { !it.isNaN() },
                    weatherCode = code,
                    isDay = isDay,
                    conditionAr = labelAr,
                    conditionKind = kind,
                    isLoading = false,
                    errorAr = null,
                    lastUpdatedMillis = System.currentTimeMillis()
                )
            }
        }.getOrElse {
            CityWeatherState(
                cityId = city.id,
                cityNameAr = city.nameAr,
                conditionAr = "غير متصل • اضغط للتحديث",
                isLoading = false,
                errorAr = "تحقق من اتصال الإنترنت"
            )
        }
    }

    private fun describeWmoCode(code: Int, isDay: Boolean): Pair<String, WeatherConditionKind> = when (code) {
        0 -> if (isDay) "صافٍ ومشمس" to WeatherConditionKind.CLEAR_DAY
        else "صافٍ ليلاً" to WeatherConditionKind.CLEAR_NIGHT
        1, 2 -> "غائم جزئياً" to WeatherConditionKind.PARTLY_CLOUDY
        3 -> "غائم كلياً" to WeatherConditionKind.CLOUDY
        45, 48 -> "ضباب خفيف" to WeatherConditionKind.FOG
        51, 53, 55, 56, 57 -> "رذاذ خفيف" to WeatherConditionKind.RAIN
        61, 63, 65, 66, 67, 80, 81, 82 -> "أمطار متفرقة" to WeatherConditionKind.RAIN
        71, 73, 75, 77, 85, 86 -> "أجواء ثلجية" to WeatherConditionKind.SNOW
        95, 96, 99 -> "عواصف رعدية" to WeatherConditionKind.THUNDERSTORM
        else -> if (isDay) "معتدل وصافٍ" to WeatherConditionKind.CLEAR_DAY
        else "أجواء هادئة" to WeatherConditionKind.CLEAR_NIGHT
    }

    fun formatArabicTemp(value: Double?): String {
        if (value == null) return "--°"
        return "${toArabicDigitsSigned(value.roundToInt())}°"
    }

    fun toArabicDigitsSigned(num: Int): String {
        val arabic = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
        val str = num.toString()
        return buildString {
            for (ch in str) {
                if (ch in '0'..'9') append(arabic[ch - '0']) else append(ch)
            }
        }
    }
}
