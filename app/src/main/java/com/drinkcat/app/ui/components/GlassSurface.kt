package com.drinkcat.app.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.drinkcat.app.ui.theme.LocalGlass

@Composable
fun AtmosphereBackground(modifier: Modifier = Modifier) {
    val glass = LocalGlass.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(glass.gradientTop, glass.gradientMid, glass.gradientBottom),
                ),
            ),
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = glass.blobA,
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.12f, size.height * 0.08f),
            )
            drawCircle(
                color = glass.blobB,
                radius = size.minDimension * 0.36f,
                center = Offset(size.width * 0.92f, size.height * 0.22f),
            )
            drawCircle(
                color = glass.blobC,
                radius = size.minDimension * 0.40f,
                center = Offset(size.width * 0.30f, size.height * 0.88f),
            )
        }
    }
}

@Composable
fun GlassScene(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Modifier.blur(26.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
        } else {
            Modifier
        }
        AtmosphereBackground(Modifier.fillMaxSize().then(blurModifier))
        // 再铺一层未模糊的柔光，避免低版本只剩一块平板渐变
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            AtmosphereBackground(Modifier.fillMaxSize())
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    radius: Dp = 28.dp,
    strong: Boolean = false,
    opaque: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val glass = LocalGlass.current
    val shape = RoundedCornerShape(radius)
    val fill = when {
        opaque -> glass.glassFillStrong.copy(alpha = 0.96f)
        strong -> glass.glassFillStrong
        else -> glass.glassFill
    }
    Box(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = Color(0x22000000), spotColor = Color(0x14000000))
            .clip(shape)
            .background(fill)
            .border(1.dp, glass.glassBorder, shape),
        content = content,
    )
}
