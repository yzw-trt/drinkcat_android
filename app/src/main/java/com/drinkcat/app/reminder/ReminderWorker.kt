package com.drinkcat.app.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.drinkcat.app.DrinkCatApplication
import com.drinkcat.app.domain.HydrationAdvice
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? DrinkCatApplication ?: return Result.success()
        val repo = app.repository
        repo.ensureInitialized()
        val state = repo.current()
        if (!state.settings.remindersEnabled) return Result.success()

        val goal = HydrationAdvice.effectiveGoalMl(state.settings, state.cachedAdvice)
        if (goal > 0 && state.todayTotalMl >= goal) {
            return Result.success()
        }

        val interval = HydrationAdvice.effectiveIntervalMin(state.settings, state.cachedAdvice)
        val lastDrink = parseLastDrink(state.lastDrinkIso)
            ?: state.sessionStartMillis.takeIf { it > 0L }
            ?: System.currentTimeMillis()
        val now = System.currentTimeMillis()
        val elapsedMin = (now - lastDrink) / 60_000L
        if (elapsedMin < interval) return Result.success()

        val lastReminder = state.lastReminderAtMillis
        if (lastReminder > 0L && now - lastReminder < 30 * 60_000L) {
            return Result.success()
        }

        NotificationHelper.showReminder(applicationContext, interval)
        repo.markReminderSent(now)
        return Result.success()
    }

    private fun parseLastDrink(iso: String?): Long? {
        if (iso.isNullOrBlank()) return null
        return runCatching {
            LocalDateTime.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.recoverCatching {
            Instant.parse(iso).toEpochMilli()
        }.getOrNull()
    }

    companion object {
        private const val UNIQUE_NAME = "drinkcat_hydration_reminder"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<ReminderWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        }
    }
}
