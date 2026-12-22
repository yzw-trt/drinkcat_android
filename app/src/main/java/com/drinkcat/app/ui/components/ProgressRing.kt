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
import com.drinkcat.app.ui.theme.Aqua
import com.drinkcat.app.ui.theme.AquaDeep
import com.drinkcat.app.ui.theme.InkMuted
import com.drinkcat.app.ui.theme.Success
import com.drinkcat.app.ui.theme.Track
import kotlin.math.min

@Composable
fun HydrationProgressRing(
    currentMl: Int,
    goalMl: Int,
    modifier: Modifier = Modifier,
) {
    val progress = if (goalMl <= 0) 0f else min(1f, currentMl / goalMl.toFloat())
    val pct = (progress * 100).toInt()
    val reached = goalMl > 0 && currentMl >= goalMl
    Box(modifier = modifier.size(176.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(176.dp)) {
            val stroke = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
            drawArc(
                color = Track,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke,
            )
            drawArc(
                color = if (reached) Success else Aqua,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                style = stroke,
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$currentMl",
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp, fontWeight = FontWeight.Bold),
                color = AquaDeep,
            )
            Text(
                text = "/ $goalMl ml",
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
            )
            Text(
                text = if (reached) "已达成 $pct%" else "$pct%",
                style = MaterialTheme.typography.titleMedium,
                color = if (reached) Success else Aqua,
            )
        }
    }
}
