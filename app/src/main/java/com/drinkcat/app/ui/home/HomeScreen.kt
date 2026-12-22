package com.drinkcat.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.drinkcat.app.domain.DrinkRecord
import com.drinkcat.app.domain.WeatherAdvice
import com.drinkcat.app.ui.components.CatMascot
import com.drinkcat.app.ui.components.HydrationProgressRing
import com.drinkcat.app.ui.theme.Aqua
import com.drinkcat.app.ui.theme.AquaDeep
import com.drinkcat.app.ui.theme.AquaSoft
import com.drinkcat.app.ui.theme.CardWhite
import com.drinkcat.app.ui.theme.Cream
import com.drinkcat.app.ui.theme.Ink
import com.drinkcat.app.ui.theme.InkMuted
import com.drinkcat.app.ui.theme.SkyMist
import com.drinkcat.app.ui.theme.Success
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
    val reached = model.goalMl > 0 && model.todayMl >= model.goalMl
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE7F8FD), SkyMist, Cream),
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CatMascot(size = 58.dp, celebrating = reached)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("DrinkCat · 喝水喵", style = MaterialTheme.typography.titleLarge, color = AquaDeep)
                Text("今日饮水", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Outlined.Settings, contentDescription = "设置", tint = AquaDeep)
            }
        }

        Spacer(Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            HydrationProgressRing(currentMl = model.todayMl, goalMl = model.goalMl)
        }
        if (reached) {
            Text(
                text = "今日目标已达成 · 给自己点个赞吧",
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 4.dp),
                color = Success,
                style = MaterialTheme.typography.titleMedium,
            )
        } else {
            Text(
                text = "还差 ${(model.goalMl - model.todayMl).coerceAtLeast(0)} ml 就满格啦",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = InkMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(12.dp))
        Text("快速记一笔", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAddButton("+100 ml", Modifier.weight(1f)) { onAddWater(100) }
            QuickAddButton("+200 ml", Modifier.weight(1f)) { onAddWater(200) }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickAddButton("+250 ml", Modifier.weight(1f)) { onAddWater(250) }
            QuickAddButton("+500 ml", Modifier.weight(1f)) { onAddWater(500) }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedButton(
            onClick = onUndo,
            enabled = model.records.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("撤销上一笔")
        }

        Spacer(Modifier.height(12.dp))
        WeatherAdviceCard(
            advice = model.advice,
            goalMl = model.goalMl,
            intervalMin = model.intervalMin,
            refreshing = model.refreshing,
            onRefresh = onRefreshAdvice,
        )

        Spacer(Modifier.height(12.dp))
        Text("今日记录", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (model.records.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    "今天还没有记录，先喝一口吧～",
                    modifier = Modifier.padding(16.dp),
                    color = InkMuted,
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

@Composable
private fun QuickAddButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Color.White),
        contentPadding = PaddingValues(horizontal = 8.dp),
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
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
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AquaSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.WaterDrop, contentDescription = null, tint = AquaDeep)
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("天气与智能建议", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (advice.ok) "已结合当地天气微调目标" else "当前使用基础饮水建议",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (refreshing) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Aqua)
                } else {
                    FilledTonalButton(onClick = onRefresh, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "刷新建议", modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("刷新")
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(advice.detail.ifBlank { "正在获取天气与饮水建议…" }, style = MaterialTheme.typography.bodyMedium, color = Ink)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AdviceChip("建议目标 ${advice.dailyGoalMl} ml")
                AdviceChip("间隔 ${advice.reminderIntervalMinutes} 分钟")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "当前生效：目标 $goalMl ml · 提醒间隔 $intervalMin 分钟",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun AdviceChip(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(AquaSoft)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(text, color = AquaDeep, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun RecordRow(record: DrinkRecord) {
    val time = Instant.ofEpochMilli(record.timestampMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalTime()
        .format(DateTimeFormatter.ofPattern("HH:mm"))
    Card(
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(Aqua),
            )
            Spacer(Modifier.width(12.dp))
            Text(time, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            Text("+${record.amountMl} ml", color = AquaDeep, fontWeight = FontWeight.SemiBold)
        }
    }
}
