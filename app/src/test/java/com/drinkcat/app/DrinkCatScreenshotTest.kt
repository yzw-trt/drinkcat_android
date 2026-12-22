package com.drinkcat.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.drinkcat.app.domain.CelebrationMessages
import com.drinkcat.app.domain.DrinkRecord
import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.UserSettings
import com.drinkcat.app.domain.WeatherAdvice
import com.drinkcat.app.ui.components.CelebrationOverlay
import com.drinkcat.app.ui.home.HomeScreen
import com.drinkcat.app.ui.home.HomeUiModel
import com.drinkcat.app.ui.settings.SettingsScreen
import com.drinkcat.app.ui.theme.DrinkCatTheme
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DrinkCatScreenshotTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_6.copy(
            screenHeight = 2880,
            softButtons = false,
            locale = "zh-rCN",
        ),
        theme = "android:Theme.Material.Light.NoActionBar",
        renderingMode = SessionParams.RenderingMode.NORMAL,
        showSystemUi = false,
    )

    @Test
    fun home() {
        paparazzi.snapshot(name = "home") {
            DrinkCatTheme {
                HomeScreen(
                    model = sampleHome(todayMl = 1250, goalMl = 2000, records = sampleRecords()),
                    onAddWater = {},
                    onUndo = {},
                    onRefreshAdvice = {},
                    onOpenSettings = {},
                )
            }
        }
    }

    @Test
    fun celebration() {
        paparazzi.snapshot(name = "celebration") {
            DrinkCatTheme {
                Box(Modifier.fillMaxSize()) {
                    HomeScreen(
                        model = sampleHome(
                            todayMl = 2000,
                            goalMl = 2000,
                            records = sampleRecords() + DrinkRecord("6", ts(17, 5), 750),
                        ),
                        onAddWater = {},
                        onUndo = {},
                        onRefreshAdvice = {},
                        onOpenSettings = {},
                    )
                    CelebrationOverlay(
                        copy = CelebrationMessages.preview(),
                        onDismiss = {},
                    )
                }
            }
        }
    }

    @Test
    fun homeDark() {
        paparazzi.snapshot(name = "home_dark") {
            DrinkCatTheme(darkTheme = true) {
                HomeScreen(
                    model = sampleHome(todayMl = 1250, goalMl = 2000, records = sampleRecords()),
                    onAddWater = {},
                    onUndo = {},
                    onRefreshAdvice = {},
                    onOpenSettings = {},
                )
            }
        }
    }

    @Test
    fun settings() {
        paparazzi.snapshot(name = "settings") {
            DrinkCatTheme {
                SettingsScreen(
                    settings = UserSettings(
                        gender = Gender.Female,
                        manualGoalMl = 0,
                        manualIntervalMin = 0,
                        remindersEnabled = true,
                    ),
                    suggestedGoalMl = 2200,
                    suggestedIntervalMin = 80,
                    onBack = {},
                    onSave = {},
                    onResetToday = {},
                )
            }
        }
    }

    private fun sampleHome(
        todayMl: Int,
        goalMl: Int,
        records: List<DrinkRecord>,
    ) = HomeUiModel(
        todayMl = todayMl,
        goalMl = goalMl,
        intervalMin = 80,
        records = records,
        advice = WeatherAdvice(
            dailyGoalMl = 2000,
            reminderIntervalMinutes = 80,
            detail = "今日天气多云，体感温度16-23℃，所在地：上海（设备定位）。 请适量补水。",
            ok = true,
            place = "上海",
            weatherZh = "多云",
            feelsMinC = 16,
            feelsMaxC = 23,
            locationSource = "设备定位",
        ),
        refreshing = false,
        remindersEnabled = true,
    )

    private fun sampleRecords() = listOf(
        DrinkRecord("1", ts(8, 10), 250),
        DrinkRecord("2", ts(10, 5), 250),
        DrinkRecord("3", ts(12, 20), 200),
        DrinkRecord("4", ts(14, 40), 250),
        DrinkRecord("5", ts(16, 15), 300),
    )

    private fun ts(hour: Int, minute: Int): Long =
        LocalDate.of(2026, 4, 8)
            .atTime(hour, minute)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
}
