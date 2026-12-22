package com.drinkcat.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.drinkcat.app.domain.Gender
import com.drinkcat.app.domain.UserSettings
import com.drinkcat.app.ui.components.GlassCard
import com.drinkcat.app.ui.components.GlassScene
import com.drinkcat.app.ui.theme.LocalGlass

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    suggestedGoalMl: Int,
    suggestedIntervalMin: Int,
    onBack: () -> Unit,
    onSave: (UserSettings) -> Unit,
    onResetToday: () -> Unit,
    modifier: Modifier = Modifier,
    initialShowResetDialog: Boolean = false,
) {
    val glass = LocalGlass.current
    var gender by remember(settings) { mutableStateOf(settings.gender) }
    var goalText by remember(settings) { mutableStateOf(settings.manualGoalMl.toString()) }
    var intervalText by remember(settings) { mutableStateOf(settings.manualIntervalMin.toString()) }
    var reminders by remember(settings) { mutableStateOf(settings.remindersEnabled) }
    var showReset by remember { mutableStateOf(initialShowResetDialog) }

    GlassScene(modifier = modifier) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text("设置", color = glass.text) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "返回", tint = glass.text)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    "修改每日目标或提醒间隔为 0，表示使用天气智能建议。建议开启定位权限，城市和天气会更准确。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textMuted,
                )

                SettingsCard(title = "性别（影响基础建议）") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Gender.entries.forEach { item ->
                            FilterChip(
                                selected = gender == item,
                                onClick = { gender = item },
                                label = { Text(item.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = glass.accent,
                                    selectedLabelColor = Color.White,
                                    containerColor = glass.glassFillStrong,
                                    labelColor = glass.text,
                                ),
                            )
                        }
                    }
                }

                SettingsCard(title = "每日目标") {
                    OutlinedTextField(
                        value = goalText,
                        onValueChange = { goalText = it.filter { ch -> ch.isDigit() }.take(4) },
                        modifier = Modifier.fillMaxWidth(),
                        suffix = { Text("ml") },
                        supportingText = {
                            Text(if ((goalText.toIntOrNull() ?: 0) == 0) "自动（天气建议 $suggestedGoalMl ml）" else "手动目标")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                }

                SettingsCard(title = "提醒间隔") {
                    OutlinedTextField(
                        value = intervalText,
                        onValueChange = { intervalText = it.filter { ch -> ch.isDigit() }.take(3) },
                        modifier = Modifier.fillMaxWidth(),
                        suffix = { Text("分钟") },
                        supportingText = {
                            Text(if ((intervalText.toIntOrNull() ?: 0) == 0) "自动（建议 $suggestedIntervalMin 分钟）" else "手动间隔")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                    )
                }

                SettingsCard(title = "喝水提醒") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("开启定时提醒", style = MaterialTheme.typography.titleMedium, color = glass.text)
                            Text("达标后当天不再打扰", style = MaterialTheme.typography.bodySmall, color = glass.textMuted)
                        }
                        Switch(checked = reminders, onCheckedChange = { reminders = it })
                    }
                }

                Button(
                    onClick = {
                        onSave(
                            UserSettings(
                                gender = gender,
                                manualGoalMl = goalText.toIntOrNull() ?: 0,
                                manualIntervalMin = intervalText.toIntOrNull() ?: 0,
                                remindersEnabled = reminders,
                            ),
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = glass.accent),
                ) {
                    Text("保存设置")
                }

                OutlinedButton(
                    onClick = { showReset = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text("重置今日记录", color = glass.accentDeep)
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("重置今日记录") },
            text = { Text("将清空今日饮水累计与记录，界面设置会保留。确定继续吗？") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showReset = false
                        onResetToday()
                    },
                ) { Text("确定重置") }
            },
            dismissButton = {
                TextButton(onClick = { showReset = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    val glass = LocalGlass.current
    GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = glass.text)
            content()
        }
    }
}
