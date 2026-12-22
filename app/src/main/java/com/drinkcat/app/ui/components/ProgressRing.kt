package com.drinkcat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drinkcat.app.ui.theme.LocalGlass
import kotlin.math.min

@Composable
fun HydrationProgressRing(
    currentMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier,
) {
    val glass = LocalGlass.current
    val progress = if (goalMl <= 0) 0f else min(1f, currentMl / goalMl.toFloat())
    val pct = (progress * 100).toInt()
    val reached = goalMl > 0 && currentMl >= goalMl
    Box(modifier = modifier.size(188.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(188.dp)) {
            val stroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = glass.track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke,
            )
            drawArc(
                color = if (reached) glass.success else glass.accent,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = stroke,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$currentMl",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 38.sp, fontWeight = FontWeight.Bold),
                color = glass.accentDeep,
            )
            Text(
                text = "/ $goalMl ml",
                style = MaterialTheme.typography.bodyMedium,
                color = glass.textMuted,
            )
            Text(
                text = if (reached) "已达成 $pct%" else "$pct%",
                style = MaterialTheme.typography.titleMedium,
                color = if (reached) glass.success else glass.accent,
            )
        }
    }
}
