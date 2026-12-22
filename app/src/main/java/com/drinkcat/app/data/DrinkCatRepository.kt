package com.drinkcat.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.drinkcat.app.domain.DrinkCatState
import com.drinkcat.app.domain.DrinkRecord
import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.UserSettings
import com.drinkcat.app.domain.WeatherAdvice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID

private val Context.drinkCatStore: DataStore<Preferences> by preferencesDataStore(name = "drinkcat_store")

class DrinkCatRepository(private val context: Context) {
    private val store = context.drinkCatStore

    val state: Flow<DrinkCatState> = store.data.map { prefs -> prefs.toState().touchDay() }

    suspend fun current(): DrinkCatState = state.first()

    suspend fun ensureInitialized() {
        store.edit { prefs ->
            if (prefs[Keys.SESSION_START] == null) {
                prefs[Keys.SESSION_START] = System.currentTimeMillis()
            }
            val today = LocalDate.now().toString()
            if (prefs[Keys.DAY_KEY] != today) {
                prefs[Keys.DAY_KEY] = today
                prefs[Keys.RECORDS] = "[]"
                prefs[Keys.LAST_DRINK_ISO] = ""
            }
        }
    }

    suspend fun addWater(amountMl: Int): DrinkCatState {
        store.edit { prefs ->
            val today = LocalDate.now().toString()
            if (prefs[Keys.DAY_KEY] != today) {
                prefs[Keys.DAY_KEY] = today
                prefs[Keys.RECORDS] = "[]"
            }
            val records = decodeRecords(prefs[Keys.RECORDS]).toMutableList()
            records += DrinkRecord(
                id = UUID.randomUUID().toString(),
                timestampMillis = System.currentTimeMillis(),
                amountMl = amountMl,
            )
            prefs[Keys.RECORDS] = encodeRecords(records)
            prefs[Keys.LAST_DRINK_ISO] = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
            prefs[Keys.LAST_REMINDER] = 0L
        }
        return current()
    }

    suspend fun undoLast(): DrinkCatState {
        store.edit { prefs ->
            val records = decodeRecords(prefs[Keys.RECORDS]).toMutableList()
            if (records.isNotEmpty()) {
                records.removeAt(records.lastIndex)
                prefs[Keys.RECORDS] = encodeRecords(records)
                prefs[Keys.LAST_DRINK_ISO] = records.lastOrNull()?.let {
                    java.time.Instant.ofEpochMilli(it.timestampMillis)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDateTime()
                        .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                }.orEmpty()
            }
        }
        return current()
    }

    suspend fun resetToday(): DrinkCatState {
        store.edit { prefs ->
            prefs[Keys.DAY_KEY] = LocalDate.now().toString()
            prefs[Keys.RECORDS] = "[]"
            prefs[Keys.LAST_DRINK_ISO] = ""
            prefs[Keys.CELEBRATED_DAY] = ""
            prefs[Keys.LAST_REMINDER] = 0L
            prefs[Keys.SESSION_START] = System.currentTimeMillis()
        }
        return current()
    }

    suspend fun updateSettings(settings: UserSettings) {
        store.edit { prefs ->
            prefs[Keys.GENDER] = settings.gender.storage
            prefs[Keys.MANUAL_GOAL] = settings.manualGoalMl
            prefs[Keys.MANUAL_INTERVAL] = settings.manualIntervalMin
            prefs[Keys.REMINDERS] = settings.remindersEnabled
        }
    }

    suspend fun saveAdvice(advice: WeatherAdvice) {
        store.edit { prefs ->
            prefs[Keys.ADVICE_JSON] = encodeAdvice(advice)
            prefs[Keys.ADVICE_DAY] = LocalDate.now().toString()
        }
    }

    suspend fun markCelebrated(dayKey: String) {
        store.edit { prefs ->
            prefs[Keys.CELEBRATED_DAY] = dayKey
        }
    }

    suspend fun markReminderSent(atMillis: Long) {
        store.edit { prefs ->
            prefs[Keys.LAST_REMINDER] = atMillis
        }
    }

    private fun Preferences.toState(): DrinkCatState {
        val adviceJson = this[Keys.ADVICE_JSON]
        return DrinkCatState(
            settings = UserSettings(
                gender = Gender.fromStorage(this[Keys.GENDER]),
                manualGoalMl = this[Keys.MANUAL_GOAL] ?: 0,
                manualIntervalMin = this[Keys.MANUAL_INTERVAL] ?: 0,
                remindersEnabled = this[Keys.REMINDERS] ?: true,
            ),
            dayKey = this[Keys.DAY_KEY].orEmpty(),
            records = decodeRecords(this[Keys.RECORDS]),
            lastDrinkIso = this[Keys.LAST_DRINK_ISO]?.ifBlank { null },
            cachedAdvice = adviceJson?.let { decodeAdvice(it) },
            cachedAdviceDay = this[Keys.ADVICE_DAY].orEmpty(),
            celebratedGoalDay = this[Keys.CELEBRATED_DAY].orEmpty(),
            lastReminderAtMillis = this[Keys.LAST_REMINDER] ?: 0L,
            sessionStartMillis = this[Keys.SESSION_START] ?: 0L,
        )
    }

    private fun DrinkCatState.touchDay(): DrinkCatState {
        val today = LocalDate.now().toString()
        return if (dayKey == today) this else copy(
            dayKey = today,
            records = emptyList(),
            lastDrinkIso = null,
        )
    }

    private object Keys {
        val GENDER = stringPreferencesKey("gender")
        val MANUAL_GOAL = intPreferencesKey("manual_goal_ml")
        val MANUAL_INTERVAL = intPreferencesKey("manual_interval_min")
        val REMINDERS = booleanPreferencesKey("reminders_enabled")
        val DAY_KEY = stringPreferencesKey("day_key")
        val RECORDS = stringPreferencesKey("records_json")
        val LAST_DRINK_ISO = stringPreferencesKey("last_drink_iso")
        val ADVICE_JSON = stringPreferencesKey("cached_advice_json")
        val ADVICE_DAY = stringPreferencesKey("cached_advice_day")
        val CELEBRATED_DAY = stringPreferencesKey("celebrated_goal_day")
        val LAST_REMINDER = longPreferencesKey("last_reminder_at")
        val SESSION_START = longPreferencesKey("session_start")
    }

    companion object {
        fun encodeRecords(records: List<DrinkRecord>): String {
            val arr = JSONArray()
            records.forEach { rec ->
                arr.put(
                    JSONObject()
                        .put("id", rec.id)
                        .put("ts", rec.timestampMillis)
                        .put("ml", rec.amountMl),
                )
            }
            return arr.toString()
        }

        fun decodeRecords(raw: String?): List<DrinkRecord> {
            if (raw.isNullOrBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        add(
                            DrinkRecord(
                                id = o.optString("id"),
                                timestampMillis = o.optLong("ts"),
                                amountMl = o.optInt("ml"),
                            ),
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        fun encodeAdvice(advice: WeatherAdvice): String = JSONObject()
            .put("daily_goal_ml", advice.dailyGoalMl)
            .put("reminder_interval_minutes", advice.reminderIntervalMinutes)
            .put("detail", advice.detail)
            .put("ok", advice.ok)
            .put("place", advice.place)
            .put("weather_zh", advice.weatherZh)
            .put("feels_min_c", advice.feelsMinC)
            .put("feels_max_c", advice.feelsMaxC)
            .put("fetched_at", advice.fetchedAtMillis)
            .put("fallback", advice.fromCacheOrFallback)
            .put("location_source", advice.locationSource)
            .toString()

        fun decodeAdvice(raw: String): WeatherAdvice? = runCatching {
            val o = JSONObject(raw)
            WeatherAdvice(
                dailyGoalMl = o.optInt("daily_goal_ml"),
                reminderIntervalMinutes = o.optInt("reminder_interval_minutes", 90),
                detail = o.optString("detail"),
                ok = o.optBoolean("ok", true),
                place = o.optString("place"),
                weatherZh = o.optString("weather_zh").ifBlank { null },
                feelsMinC = if (o.has("feels_min_c") && !o.isNull("feels_min_c")) o.optInt("feels_min_c") else null,
                feelsMaxC = if (o.has("feels_max_c") && !o.isNull("feels_max_c")) o.optInt("feels_max_c") else null,
                fetchedAtMillis = o.optLong("fetched_at"),
                fromCacheOrFallback = o.optBoolean("fallback", false),
                locationSource = o.optString("location_source"),
            )
        }.getOrNull()
    }
}
