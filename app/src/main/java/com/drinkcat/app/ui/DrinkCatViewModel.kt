package com.drinkcat.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.drinkcat.app.DrinkCatApplication
import com.drinkcat.app.domain.CelebrationCopy
import com.drinkcat.app.domain.CelebrationMessages
import com.drinkcat.app.domain.DrinkCatState
import com.drinkcat.app.domain.HydrationAdvice
import com.drinkcat.app.domain.UserSettings
import com.drinkcat.app.domain.WeatherAdvice
import com.drinkcat.app.reminder.NotificationHelper
import com.drinkcat.app.reminder.ReminderWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class DrinkCatUiState(
    val persisted: DrinkCatState = DrinkCatState(),
    val advice: WeatherAdvice = HydrationAdvice.fallbackAdvice(com.drinkcat.app.domain.Gender.Unspecified, "正在获取天气与饮水建议…"),
    val refreshing: Boolean = false,
    val celebration: CelebrationCopy? = null,
) {
    val goalMl: Int get() = HydrationAdvice.effectiveGoalMl(persisted.settings, advice)
    val intervalMin: Int get() = HydrationAdvice.effectiveIntervalMin(persisted.settings, advice)
    val todayMl: Int get() = persisted.todayTotalMl
    val progress: Float get() = if (goalMl <= 0) 0f else (todayMl / goalMl.toFloat()).coerceAtMost(1f)
}

class DrinkCatViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as DrinkCatApplication
    private val repo = app.repository
    private val weather = app.weatherClient
    private val locations = app.locationResolver

    private val refreshing = MutableStateFlow(false)
    private val celebration = MutableStateFlow<CelebrationCopy?>(null)
    private val liveAdvice = MutableStateFlow<WeatherAdvice?>(null)

    val uiState: StateFlow<DrinkCatUiState> = combine(
        repo.state,
        refreshing,
        celebration,
        liveAdvice,
    ) { persisted, isRefreshing, cele, live ->
        val advice = live
            ?: persisted.cachedAdvice
            ?: HydrationAdvice.fallbackAdvice(persisted.settings.gender, "正在获取天气与饮水建议…")
        DrinkCatUiState(
            persisted = persisted,
            advice = advice,
            refreshing = isRefreshing,
            celebration = cele,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DrinkCatUiState())

    init {
        viewModelScope.launch {
            repo.ensureInitialized()
            refreshAdvice(force = false)
        }
    }

    fun addWater(ml: Int) {
        viewModelScope.launch {
            val before = repo.current()
            val after = repo.addWater(ml)
            maybeCelebrate(before, after)
        }
    }

    fun undoLast() {
        viewModelScope.launch { repo.undoLast() }
    }

    fun resetToday() {
        viewModelScope.launch { repo.resetToday() }
    }

    fun updateSettings(settings: UserSettings) {
        viewModelScope.launch {
            val genderChanged = repo.current().settings.gender != settings.gender
            repo.updateSettings(settings)
            if (settings.remindersEnabled) {
                ReminderWorker.schedule(app)
            } else {
                ReminderWorker.cancel(app)
            }
            if (genderChanged) {
                refreshAdvice(force = true)
            }
            maybeCelebrate(repo.current(), repo.current())
        }
    }

    fun refreshAdvice(force: Boolean = true) {
        viewModelScope.launch {
            refreshing.value = true
            val current = repo.current()
            val today = LocalDate.now().toString()
            val cached = current.cachedAdvice
            if (!force && current.cachedAdviceDay == today && cached != null && cached.dailyGoalMl > 0) {
                liveAdvice.value = cached
                refreshing.value = false
                return@launch
            }
            val fetched = withContext(Dispatchers.IO) {
                val location = locations.resolve()
                weather.fetchAdvice(current.settings.gender, location)
            }
            repo.saveAdvice(fetched)
            liveAdvice.value = fetched
            refreshing.value = false
        }
    }

    fun dismissCelebration() {
        celebration.value = null
    }

    private suspend fun maybeCelebrate(before: DrinkCatState, after: DrinkCatState) {
        val goal = HydrationAdvice.effectiveGoalMl(after.settings, liveAdvice.value ?: after.cachedAdvice)
        if (goal <= 0) return
        if (after.todayTotalMl < goal) return
        if (after.celebratedGoalDay == after.dayKey || after.celebratedGoalDay == LocalDate.now().toString()) return
        if (before.todayTotalMl >= goal && before.celebratedGoalDay == after.dayKey) return
        val copy = CelebrationMessages.random()
        repo.markCelebrated(LocalDate.now().toString())
        celebration.value = copy
        NotificationHelper.showCelebration(app, copy)
    }
}
