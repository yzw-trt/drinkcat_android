package com.drinkcat.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.drinkcat.app.domain.CelebrationCopy
import com.drinkcat.app.ui.theme.Aqua
import com.drinkcat.app.ui.theme.AquaDeep
import com.drinkcat.app.ui.theme.Cream
import com.drinkcat.app.ui.theme.Ink
import com.drinkcat.app.ui.theme.InkMuted

@Composable
fun CelebrationDialog(
    copy: CelebrationCopy,
    onDismiss: () -> Unit,
) {
    Dialog(onDismissRequest = onDismiss) {
        CelebrationCard(copy = copy, onDismiss = onDismiss)
    }
}

@Composable
fun CelebrationCard(
    copy: CelebrationCopy,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Cream),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CatMascot(size = 88.dp, celebrating = true)
            Text(copy.title, style = MaterialTheme.typography.titleLarge, color = AquaDeep, textAlign = TextAlign.Center)
            Text(copy.headline, style = MaterialTheme.typography.titleMedium, color = Ink, textAlign = TextAlign.Center)
            Text(
                copy.body,
                style = MaterialTheme.typography.bodyMedium,
                color = InkMuted,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Aqua, contentColor = Color.White),
            ) {
                Text("继续保持，真棒")
            }
        }
    }
}

@Composable
fun CelebrationOverlay(
    copy: CelebrationCopy,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990F2430)),
        contentAlignment = Alignment.Center,
    ) {
        CelebrationCard(
            copy = copy,
            onDismiss = onDismiss,
            modifier = Modifier.padding(24.dp),
        )
    }
}
