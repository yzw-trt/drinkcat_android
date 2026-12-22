package com.drinkcat.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drinkcat.app.domain.DrinkRecord
import com.drinkcat.app.domain.WeatherAdvice
import com.drinkcat.app.ui.components.CatMascot
import com.drinkcat.app.ui.components.GlassCard
import com.drinkcat.app.ui.components.GlassScene
import com.drinkcat.app.ui.components.HydrationProgressRing
import com.drinkcat.app.ui.theme.LocalGlass
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

data class HomeUiModel(
    val todayMl: Int,
    val goalMl: Int,
    val intervalMin: Int,
    val records: List<DrinkRecord>,
    val advice: WeatherAdvice,
    val refreshing: Boolean,
    val remindersEnabled: Boolean,
)

@Composable
fun HomeScreen(
    model: HomeUiModel,
    onAddWater: (Int) -> Unit,
    onUndo: () -> Unit,
    onRefreshAdvice: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlass.current
    val reached = model.goalMl > 0 && model.todayMl >= model.goalMl
    GlassScene(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CatMascot(size = 56.dp, celebrating = reached)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("DrinkCat · 喝水喵", style = MaterialTheme.typography.titleLarge, color = glass.accentDeep)
                    Text("今日饮水", style = MaterialTheme.typography.bodyMedium, color = glass.textMuted)
                }
                GlassCard(radius = 18.dp) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "设置", tint = glass.accentDeep)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    HydrationProgressRing(currentMl = model.todayMl, goalMl = model.goalMl)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (reached) {
                            "今日目标已达成 · 给自己点个赞吧"
                        } else {
                            "还差 ${(model.goalMl - model.todayMl).coerceAtLeast(0)} ml 就满格啦"
                        },
                        color = if (reached) glass.success else glass.textMuted,
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Text("快速记一笔", style = MaterialTheme.typography.titleMedium, color = glass.text)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickAddButton("+100 ml", Modifier.weight(1f)) { onAddWater(100) }
                QuickAddButton("+200 ml", Modifier.weight(1f)) { onAddWater(200) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickAddButton("+250 ml", Modifier.weight(1f)) { onAddWater(250) }
                QuickAddButton("+500 ml", Modifier.weight(1f)) { onAddWater(500) }
            }
            Spacer(Modifier.height(10.dp))
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(enabled = model.records.isNotEmpty(), onClick = onUndo),
                radius = 18.dp,
            ) {
                Text(
                    "撤销上一笔",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(vertical = 12.dp),
                    color = if (model.records.isNotEmpty()) glass.accentDeep else glass.textMuted,
                    style = MaterialTheme.typography.labelLarge,
                )
            }

            Spacer(Modifier.height(14.dp))
            WeatherAdviceCard(
                advice = model.advice,
                goalMl = model.goalMl,
                intervalMin = model.intervalMin,
                refreshing = model.refreshing,
                onRefresh = onRefreshAdvice,
            )

            Spacer(Modifier.height(14.dp))
            Text("今日记录", style = MaterialTheme.typography.titleMedium, color = glass.text)
            Spacer(Modifier.height(8.dp))
            if (model.records.isEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth(), radius = 22.dp) {
                    Text(
                        "今天还没有记录，先喝一口吧～",
                        modifier = Modifier.padding(16.dp),
                        color = glass.textMuted,
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    model.records.asReversed().forEach { record ->
                        RecordRow(record)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun QuickAddButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val glass = LocalGlass.current
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(glass.accent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = Color.White, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WeatherAdviceCard(
    advice: WeatherAdvice,
    goalMl: Int,
    intervalMin: Int,
    refreshing: Boolean,
    onRefresh: () -> Unit,
) {
    val glass = LocalGlass.current
    GlassCard(modifier = Modifier.fillMaxWidth(), strong = true) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(glass.chip),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = glass.accentDeep)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("天气与智能建议", style = MaterialTheme.typography.titleMedium, color = glass.text)
                    Text(
                        when {
                            advice.locationSource.isNotBlank() -> "定位来源：${advice.locationSource}"
                            advice.ok -> "已结合当地天气微调目标"
                            else -> "当前使用基础饮水建议"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.textMuted,
                    )
                }
                if (refreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = glass.accent)
                } else {
                    GlassCard(
                        modifier = Modifier.clickable(onClick = onRefresh),
                        radius = 16.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "刷新建议", modifier = Modifier.size(16.dp), tint = glass.accentDeep)
                            Spacer(Modifier.width(4.dp))
                            Text("刷新", color = glass.accentDeep, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                advice.detail.ifBlank { "正在获取天气与饮水建议…" },
                style = MaterialTheme.typography.bodyMedium,
                color = glass.text,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdviceChip("建议目标 ${advice.dailyGoalMl} ml")
                AdviceChip("间隔 ${advice.reminderIntervalMinutes} 分钟")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "当前生效：目标 $goalMl ml · 提醒间隔 $intervalMin 分钟",
                style = MaterialTheme.typography.bodySmall,
                color = glass.textMuted,
            )
        }
    }
}

@Composable
private fun AdviceChip(text: String) {
    val glass = LocalGlass.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(glass.chip)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(text, color = glass.accentDeep, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun RecordRow(record: DrinkRecord) {
    val glass = LocalGlass.current
    val time = Instant.ofEpochMilli(record.timestampMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    GlassCard(modifier = Modifier.fillMaxWidth(), radius = 20.dp) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(glass.accent),
            )
            Spacer(Modifier.width(12.dp))
            Text(time, style = MaterialTheme.typography.titleMedium, color = glass.text, modifier = Modifier.weight(1f))
            Text("+${record.amountMl} ml", color = glass.accentDeep, fontWeight = FontWeight.SemiBold)
        }
    }
}
