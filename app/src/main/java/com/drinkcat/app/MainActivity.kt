package com.drinkcat.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.drinkcat.app.ui.DrinkCatViewModel
import com.drinkcat.app.ui.components.CelebrationDialog
import com.drinkcat.app.ui.home.HomeScreen
import com.drinkcat.app.ui.home.HomeUiModel
import com.drinkcat.app.ui.settings.SettingsScreen
import com.drinkcat.app.ui.theme.DrinkCatTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DrinkCatTheme {
                val vm: DrinkCatViewModel = viewModel()
                val state by vm.uiState.collectAsStateWithLifecycle()
                val nav = rememberNavController()
                val notificationLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) { }
                val locationLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions(),
                ) {
                    vm.refreshAdvice(force = true)
                }

                LaunchedEffect(Unit) {
                    locationLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION,
                        ),
                    )
                }

                LaunchedEffect(state.persisted.settings.remindersEnabled) {
                    if (state.persisted.settings.remindersEnabled &&
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                    ) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                Scaffold(containerColor = Color.Transparent) { padding ->
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(padding),
                    ) {
                        NavHost(navController = nav, startDestination = "home") {
                            composable("home") {
                                HomeScreen(
                                    model = HomeUiModel(
                                        todayMl = state.todayMl,
                                        goalMl = state.goalMl,
                                        intervalMin = state.intervalMin,
                                        records = state.persisted.records,
                                        advice = state.advice,
                                        refreshing = state.refreshing,
                                        remindersEnabled = state.persisted.settings.remindersEnabled,
                                    ),
                                    onAddWater = vm::addWater,
                                    onUndo = vm::undoLast,
                                    onRefreshAdvice = { vm.refreshAdvice(force = true) },
                                    onOpenSettings = { nav.navigate("settings") },
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    settings = state.persisted.settings,
                                    suggestedGoalMl = state.advice.dailyGoalMl,
                                    suggestedIntervalMin = state.advice.reminderIntervalMinutes,
                                    onBack = { nav.popBackStack() },
                                    onSave = {
                                        vm.updateSettings(it)
                                        nav.popBackStack()
                                    },
                                    onResetToday = vm::resetToday,
                                )
                            }
                        }
                        state.celebration?.let { copy ->
                            CelebrationDialog(copy = copy, onDismiss = vm::dismissCelebration)
                        }
                    }
                }
            }
        }
    }
}
