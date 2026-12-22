package com.drinkcat.app.data

import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.HydrationAdvice
import com.drinkcat.app.domain.LocationFix
import com.drinkcat.app.domain.WeatherAdvice
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

class WeatherClient {
    fun fetchAdvice(gender: Gender, location: LocationFix): WeatherAdvice {
        val weather = fetchWeather(location)
        if (weather == null) {
            val fallback = HydrationAdvice.fallbackAdvice(gender)
            val place = location.placeLabel.ifBlank { "未知" }
            return fallback.copy(
                detail = "未能获取天气，已按基础建议计算。所在地：${placeWithSource(location)}。",
                place = place,
                locationSource = location.source,
            )
        }
        val base = HydrationAdvice.baseGoalMl(gender)
        val goal = HydrationAdvice.adjustGoalMl(base, weather.tmax ?: weather.tmin)
        val place = location.placeLabel.ifBlank { weather.place }.ifBlank { "未知" }
        val detail = HydrationAdvice.formatDetail(
            weather.tmin,
            weather.tmax,
            weather.weatherZh,
            placeWithSource(location.copy(placeLabel = place)),
        ) + " 请适量补水。"
        return WeatherAdvice(
            dailyGoalMl = goal,
            reminderIntervalMinutes = HydrationAdvice.intervalMinutes(goal),
            detail = detail,
            ok = true,
            place = place,
            weatherZh = weather.weatherZh,
            feelsMinC = weather.tmin?.roundToInt(),
            feelsMaxC = weather.tmax?.roundToInt(),
            fetchedAtMillis = System.currentTimeMillis(),
            fromCacheOrFallback = false,
            locationSource = location.source,
        )
    }

    private data class WeatherSnapshot(
        val tmin: Float?,
        val tmax: Float?,
        val place: String,
        val weatherZh: String?,
    )

    private fun fetchWeather(location: LocationFix): WeatherSnapshot? {
        if (location.hasCoordinates) {
            openMeteo(location.latitude!!, location.longitude!!)?.let { return it }
            wttrByCoord(location.latitude!!, location.longitude!!)?.let { return it }
        }
        if (location.placeLabel.isNotBlank() && location.placeLabel != "未知") {
            wttrByPlace(location.placeLabel)?.let { return it }
        }
        return wttrByIp()
    }

    private fun openMeteo(lat: Double, lon: Double): WeatherSnapshot? = runCatching {
        val url =
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&daily=weather_code,apparent_temperature_max,apparent_temperature_min" +
                "&forecast_days=1&timezone=auto"
        val json = JSONObject(httpGet(url))
        val daily = json.optJSONObject("daily") ?: return@runCatching null
        val tmax = daily.optJSONArray("apparent_temperature_max")?.optDouble(0)?.toFloat()
        val tmin = daily.optJSONArray("apparent_temperature_min")?.optDouble(0)?.toFloat()
        if (tmax == null && tmin == null) return@runCatching null
        val code = daily.optJSONArray("weather_code")?.optInt(0)
        WeatherSnapshot(tmin, tmax, "", HydrationAdvice.weatherCodeToZh(code))
    }.getOrNull()

    private fun wttrByCoord(lat: Double, lon: Double): WeatherSnapshot? =
        parseWttr("https://wttr.in/$lat,$lon?format=j1")

    private fun wttrByPlace(place: String): WeatherSnapshot? {
        val encoded = java.net.URLEncoder.encode(place, "UTF-8")
        return parseWttr("https://wttr.in/$encoded?format=j1")
    }

    private fun wttrByIp(): WeatherSnapshot? = parseWttr("https://wttr.in/?format=j1")

    private fun parseWttr(url: String): WeatherSnapshot? = runCatching {
        val raw = httpGet(url)
        val root = JSONObject(raw)
        val payload = root.optJSONObject("data")?.takeIf { it.has("weather") } ?: root
        val weather = payload.optJSONArray("weather") ?: JSONArray()
        if (weather.length() == 0) return@runCatching null
        val day = weather.getJSONObject(0)
        val (minc, maxc) = feelsMinMax(day)
        if (minc == null && maxc == null) return@runCatching null
        val hourly = day.optJSONArray("hourly") ?: JSONArray()
        val representative = pickRepresentativeHour(hourly)
        val desc = representative?.optJSONArray("weatherDesc")
            ?.optJSONObject(0)
            ?.optString("value")
            .orEmpty()
        WeatherSnapshot(
            tmin = minc,
            tmax = maxc,
            place = areaPlace(payload).ifBlank { areaPlace(root) },
            weatherZh = if (desc.isNotBlank()) HydrationAdvice.weatherToZh(desc) else null,
        )
    }.getOrNull()

    private fun feelsMinMax(day: JSONObject): Pair<Float?, Float?> {
        val hourlies = day.optJSONArray("hourly") ?: JSONArray()
        val feels = mutableListOf<Float>()
        for (i in 0 until hourlies.length()) {
            val h = hourlies.optJSONObject(i) ?: continue
            val v = parseFloat(h.opt("FeelsLikeC"))
                ?: parseFloat(h.opt("feelslikeC"))
                ?: parseFloat(h.opt("feelsLikeC"))
            if (v != null) feels += v
        }
        if (feels.isNotEmpty()) return feels.min() to feels.max()
        return parseFloat(day.opt("mintempC")) to parseFloat(day.opt("maxtempC"))
    }

    private fun pickRepresentativeHour(hourlies: JSONArray): JSONObject? {
        if (hourlies.length() == 0) return null
        for (i in 0 until hourlies.length()) {
            val h = hourlies.optJSONObject(i) ?: continue
            if (h.optString("time") == "1200") return h
        }
        return hourlies.optJSONObject(hourlies.length() / 2)
    }

    private fun areaPlace(j: JSONObject): String {
        val nearest = j.optJSONArray("nearest_area")?.optJSONObject(0) ?: return ""
        val parts = mutableListOf<String>()
        for (key in listOf("areaName", "region", "country")) {
            val block = nearest.optJSONArray(key) ?: continue
            val value = block.optJSONObject(0)?.optString("value")?.trim().orEmpty()
            if (value.isNotEmpty()) parts += value
        }
        return parts.joinToString("，")
    }

    private fun parseFloat(value: Any?): Float? {
        if (value == null || value == JSONObject.NULL) return null
        val text = value.toString().trim()
        if (text.isEmpty()) return null
        return text.toFloatOrNull()
    }

    private fun placeWithSource(location: LocationFix): String {
        val place = location.placeLabel.ifBlank { "未知" }
        return if (location.source.isNotBlank() && location.source != "未知") {
            "$place（${location.source}）"
        } else {
            place
        }
    }

    private fun httpGet(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("User-Agent", "DrinkCat-Android/1.0")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) error("HTTP $code")
            return body
        } finally {
            conn.disconnect()
        }
    }
}
