package com.drinkcat.app.data

import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.HydrationAdvice
import com.drinkcat.app.domain.WeatherAdvice
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.roundToInt

class WeatherClient {
    fun fetchAdvice(gender: Gender): WeatherAdvice {
        val parsed = runCatching { parseWttr() }.getOrNull()
        if (parsed == null) {
            return HydrationAdvice.fallbackAdvice(gender)
        }
        val (tmin, tmax, place, weatherZh) = parsed
        if (tmax == null && tmin == null) {
            return HydrationAdvice.fallbackAdvice(gender)
        }
        val base = HydrationAdvice.baseGoalMl(gender)
        val goal = HydrationAdvice.adjustGoalMl(base, tmax ?: tmin)
        return WeatherAdvice(
            dailyGoalMl = goal,
            reminderIntervalMinutes = HydrationAdvice.intervalMinutes(goal),
            detail = HydrationAdvice.formatDetail(tmin, tmax, weatherZh, place) + " 请适量补水。",
            ok = true,
            place = place,
            weatherZh = weatherZh,
            feelsMinC = tmin?.roundToInt(),
            feelsMaxC = tmax?.roundToInt(),
            fetchedAtMillis = System.currentTimeMillis(),
            fromCacheOrFallback = false,
        )
    }

    private data class WttrSnapshot(
        val tmin: Float?,
        val tmax: Float?,
        val place: String,
        val weatherZh: String?,
    )

    private fun parseWttr(): WttrSnapshot {
        val raw = httpGet("https://wttr.in/?format=j1")
        val root = JSONObject(raw)
        val payload = root.optJSONObject("data")?.takeIf { it.has("weather") } ?: root
        val weather = payload.optJSONArray("weather") ?: JSONArray()
        if (weather.length() == 0) {
            return WttrSnapshot(null, null, "", null)
        }
        val day = weather.getJSONObject(0)
        val (minc, maxc) = feelsMinMax(day)
        val place = areaPlace(payload).ifBlank { areaPlace(root) }
        val hourly = day.optJSONArray("hourly") ?: JSONArray()
        val representative = pickRepresentativeHour(hourly)
        val desc = representative?.optJSONArray("weatherDesc")
            ?.optJSONObject(0)
            ?.optString("value")
            .orEmpty()
        val weatherZh = if (desc.isNotBlank()) HydrationAdvice.weatherToZh(desc) else null
        return WttrSnapshot(minc, maxc, place, weatherZh)
    }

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
        if (feels.isNotEmpty()) {
            return feels.min() to feels.max()
        }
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
            if (code !in 200..299) {
                error("HTTP $code")
            }
            return body
        } finally {
            conn.disconnect()
        }
    }
}
