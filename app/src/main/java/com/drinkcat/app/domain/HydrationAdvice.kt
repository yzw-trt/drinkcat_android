package com.drinkcat.app.domain

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

object HydrationAdvice {
    const val DEFAULT_INTERVAL_MIN = 90

    fun baseGoalMl(gender: Gender): Int = when (gender) {
        Gender.Male -> 2500
        Gender.Female -> 2200
        Gender.Unspecified -> 2300
    }

    fun adjustGoalMl(baseMl: Int, feelsMaxC: Float?): Int {
        if (feelsMaxC == null) return baseMl
        val extra = when {
            feelsMaxC > 28f -> min(0.20f, (feelsMaxC - 28f) * 0.015f)
            feelsMaxC < 10f -> -0.05f
            else -> 0f
        }
        val adjusted = (baseMl * (1f + extra)).roundToInt()
        return adjusted.coerceIn(1200, 4000)
    }

    fun intervalMinutes(goalMl: Int): Int {
        val cups = max(1, (goalMl / 250f).roundToInt())
        val span = 16 * 60
        return (span / cups).coerceIn(45, 120)
    }

    fun fallbackAdvice(gender: Gender, reason: String = "未能获取天气与体感温度，使用基础饮水建议。"): WeatherAdvice {
        val goal = baseGoalMl(gender)
        return WeatherAdvice(
            dailyGoalMl = goal,
            reminderIntervalMinutes = intervalMinutes(goal),
            detail = reason,
            ok = false,
            fromCacheOrFallback = true,
        )
    }

    fun effectiveGoalMl(settings: UserSettings, advice: WeatherAdvice?): Int {
        if (settings.manualGoalMl > 0) return settings.manualGoalMl
        return advice?.dailyGoalMl ?: baseGoalMl(settings.gender)
    }

    fun effectiveIntervalMin(settings: UserSettings, advice: WeatherAdvice?): Int {
        if (settings.manualIntervalMin > 0) return settings.manualIntervalMin
        return advice?.reminderIntervalMinutes ?: DEFAULT_INTERVAL_MIN
    }

    fun weatherToZh(raw: String): String {
        val u = raw.trim().uppercase()
        if (u.isEmpty()) return "未知"
        val pairs = listOf(
            "THUNDER" to "雷阵雨",
            "BLIZZARD" to "暴雪",
            "SLEET" to "雨夹雪",
            "DRIZZLE" to "小雨",
            "RAIN" to "雨",
            "SNOW" to "雪",
            "FOG" to "雾",
            "MIST" to "薄雾",
            "OVERCAST" to "阴",
            "PARTLY CLOUDY" to "多云",
            "CLOUDY" to "多云",
            "SUNNY" to "晴",
            "CLEAR" to "晴",
        )
        for ((en, zh) in pairs) {
            if (en in u) return zh
        }
        return "多云"
    }

    fun formatDetail(
        feelsMinC: Float?,
        feelsMaxC: Float?,
        weatherZh: String?,
        place: String,
    ): String {
        val ref = place.trim().ifEmpty { "未知" }
        if (feelsMaxC == null && feelsMinC == null) {
            return "未能获取天气与体感温度，使用基础饮水建议。"
        }
        val tempPart = when {
            feelsMinC != null && feelsMaxC != null -> {
                var lo = feelsMinC.roundToInt()
                var hi = feelsMaxC.roundToInt()
                if (lo > hi) {
                    val tmp = lo
                    lo = hi
                    hi = tmp
                }
                "体感温度${lo}-${hi}℃"
            }
            feelsMaxC != null -> "体感温度${feelsMaxC.roundToInt()}℃"
            else -> "体感温度${feelsMinC!!.roundToInt()}℃"
        }
        return if (!weatherZh.isNullOrBlank()) {
            "今日天气${weatherZh}，${tempPart}，所在地：${ref}。"
        } else {
            "今日${tempPart}，所在地：${ref}。"
        }
    }

    fun weatherCodeToZh(code: Int?): String? {
        if (code == null) return null
        return when (code) {
            0 -> "晴"
            1 -> "晴间多云"
            2 -> "多云"
            3 -> "阴"
            45, 48 -> "雾"
            in 51..57 -> "小雨"
            in 61..67 -> "雨"
            in 71..77 -> "雪"
            in 80..82 -> "阵雨"
            in 85..86 -> "阵雪"
            in 95..99 -> "雷阵雨"
            else -> "多云"
        }
    }
}
