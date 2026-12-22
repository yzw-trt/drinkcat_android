package com.drinkcat.app

import android.app.Application
import com.drinkcat.app.data.DrinkCatRepository
import com.drinkcat.app.data.LocationResolver
import com.drinkcat.app.data.WeatherClient
import com.drinkcat.app.reminder.NotificationHelper
import com.drinkcat.app.reminder.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class DrinkCatApplication : Application() {
    lateinit var repository: DrinkCatRepository
        private set
    val weatherClient = WeatherClient()
    lateinit var locationResolver: LocationResolver
        private set
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        repository = DrinkCatRepository(this)
        locationResolver = LocationResolver(this)
        NotificationHelper.ensureChannels(this)
        appScope.launch {
            repository.ensureInitialized()
            val enabled = repository.current().settings.remindersEnabled
            if (enabled) {
                ReminderWorker.schedule(this@DrinkCatApplication)
            }
        }
    }
}
