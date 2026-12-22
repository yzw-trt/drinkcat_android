package com.drinkcat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drinkcat.app.ui.theme.Aqua
import com.drinkcat.app.ui.theme.Coral
import com.drinkcat.app.ui.theme.Peach

@Composable
fun CatMascot(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    celebrating: Boolean = false,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val face = Color(0xFFFFE0B8)
        val ear = Color(0xFFF6C98A)
        val ink = Color(0xFF2B3A42)

        val leftEar = Path().apply {
            moveTo(w * 0.22f, h * 0.38f)
            lineTo(w * 0.16f, h * 0.08f)
            lineTo(w * 0.40f, h * 0.28f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.78f, h * 0.38f)
            lineTo(w * 0.84f, h * 0.08f)
            lineTo(w * 0.60f, h * 0.28f)
            close()
        }
        drawPath(leftEar, ear)
        drawPath(rightEar, ear)

        val leftInner = Path().apply {
            moveTo(w * 0.24f, h * 0.36f)
            lineTo(w * 0.20f, h * 0.16f)
            lineTo(w * 0.36f, h * 0.30f)
            close()
        }
        val rightInner = Path().apply {
            moveTo(w * 0.76f, h * 0.36f)
            lineTo(w * 0.80f, h * 0.16f)
            lineTo(w * 0.64f, h * 0.30f)
            close()
        }
        drawPath(leftInner, Color(0xFFF4A7B0))
        drawPath(rightInner, Color(0xFFF4A7B0))

        drawOval(
            color = face,
            topLeft = Offset(w * 0.14f, h * 0.24f),
            size = Size(w * 0.72f, h * 0.64f),
        )

        drawCircle(Color(0xFFFFC1C8).copy(alpha = 0.7f), radius = w * 0.07f, center = Offset(w * 0.30f, h * 0.60f))
        drawCircle(Color(0xFFFFC1C8).copy(alpha = 0.7f), radius = w * 0.07f, center = Offset(w * 0.70f, h * 0.60f))

        if (celebrating) {
            drawArc(
                color = ink,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.30f, h * 0.44f),
                size = Size(w * 0.12f, h * 0.10f),
                style = Stroke(width = w * 0.025f, cap = StrokeCap.Round),
            )
            drawArc(
                color = ink,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(w * 0.58f, h * 0.44f),
                size = Size(w * 0.12f, h * 0.10f),
                style = Stroke(width = w * 0.025f, cap = StrokeCap.Round),
            )
        } else {
            drawCircle(ink, radius = w * 0.035f, center = Offset(w * 0.36f, h * 0.50f))
            drawCircle(ink, radius = w * 0.035f, center = Offset(w * 0.64f, h * 0.50f))
            drawCircle(Color.White, radius = w * 0.012f, center = Offset(w * 0.372f, h * 0.488f))
            drawCircle(Color.White, radius = w * 0.012f, center = Offset(w * 0.652f, h * 0.488f))
        }

        drawOval(
            color = Coral,
            topLeft = Offset(w * 0.46f, h * 0.56f),
            size = Size(w * 0.08f, h * 0.06f),
        )
        val smile = Path().apply {
            moveTo(w * 0.44f, h * 0.66f)
            quadraticTo(w * 0.50f, h * 0.72f, w * 0.56f, h * 0.66f)
        }
        drawPath(smile, ink, style = Stroke(width = w * 0.018f, cap = StrokeCap.Round))

        val whisker = Stroke(width = w * 0.012f, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.10f, h * 0.58f), Offset(w * 0.28f, h * 0.60f), strokeWidth = whisker.width, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.10f, h * 0.66f), Offset(w * 0.28f, h * 0.64f), strokeWidth = whisker.width, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.90f, h * 0.58f), Offset(w * 0.72f, h * 0.60f), strokeWidth = whisker.width, cap = StrokeCap.Round)
        drawLine(ink.copy(alpha = 0.55f), Offset(w * 0.90f, h * 0.66f), Offset(w * 0.72f, h * 0.64f), strokeWidth = whisker.width, cap = StrokeCap.Round)

        val drop = Path().apply {
            moveTo(w * 0.50f, h * 0.86f)
            cubicTo(w * 0.42f, h * 0.94f, w * 0.42f, h * 1.02f, w * 0.50f, h * 1.04f)
            cubicTo(w * 0.58f, h * 1.02f, w * 0.58f, h * 0.94f, w * 0.50f, h * 0.86f)
            close()
        }
        drawPath(drop, Aqua)
        drawCircle(Peach.copy(alpha = 0.0f), radius = 1f)
    }
}
