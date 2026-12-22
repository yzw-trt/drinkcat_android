package com.drinkcat.app.domain

enum class Gender(val storage: String, val label: String) {
    Unspecified("unspecified", "未指定"),
    Male("male", "男"),
    Female("female", "女");

    companion object {
        fun fromStorage(value: String?): Gender =
            entries.firstOrNull { it.storage == value } ?: Unspecified
    }
}

data class DrinkRecord(
    val id: String,
    val timestampMillis: Long,
    val amountMl: Int,
)

data class UserSettings(
    val gender: Gender = Gender.Unspecified,
    val manualGoalMl: Int = 0,
    val manualIntervalMin: Int = 0,
    val remindersEnabled: Boolean = true,
)

data class WeatherAdvice(
    val dailyGoalMl: Int,
    val reminderIntervalMinutes: Int,
    val detail: String,
    val ok: Boolean,
    val place: String = "",
    val weatherZh: String? = null,
    val feelsMinC: Int? = null,
    val feelsMaxC: Int? = null,
    val fetchedAtMillis: Long = 0L,
    val fromCacheOrFallback: Boolean = false,
    val locationSource: String = "",
)

data class CelebrationCopy(
    val title: String,
    val headline: String,
    val body: String,
)

data class DrinkCatState(
    val settings: UserSettings = UserSettings(),
    val dayKey: String = "",
    val records: List<DrinkRecord> = emptyList(),
    val lastDrinkIso: String? = null,
    val cachedAdvice: WeatherAdvice? = null,
    val cachedAdviceDay: String = "",
    val celebratedGoalDay: String = "",
    val lastReminderAtMillis: Long = 0L,
    val sessionStartMillis: Long = 0L,
) {
    val todayTotalMl: Int get() = records.sumOf { it.amountMl }
}

data class LocationFix(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val placeLabel: String = "",
    val source: String = "未知",
) {
    val hasCoordinates: Boolean get() = latitude != null && longitude != null
}
