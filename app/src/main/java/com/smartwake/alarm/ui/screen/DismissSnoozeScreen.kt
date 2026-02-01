package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DismissSnoozeScreen(
    onDismiss: () -> Unit,
    onSnooze: () -> Unit
) {
    var dragOffset by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)), // dark premium bg
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Alarm Ringing",
                color = Color.White,
                fontSize = 28.sp
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Swipe Card
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(80.dp)
                    .clip(RoundedCornerShape(40.dp))
                    .background(Color(0xFF1E293B))
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                when {
                                    dragOffset > 200 -> onSnooze()
                                    dragOffset < -200 -> onDismiss()
                                }
                                dragOffset = 0f
                            }
                        ) { _, dragAmount ->
                            dragOffset += dragAmount
                        }
                    },
                contentAlignment = Alignment.Center
            ) {

                // Hints
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "◀ Dismiss",
                        color = Color.Red,
                        modifier = Modifier.padding(start = 16.dp)
                    )
                    Text(
                        text = "Snooze ▶",
                        color = Color.Green,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }

                // Draggable knob
                Box(
                    modifier = Modifier
                        .offset(x = (dragOffset / 3).dp)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text("⏰", fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Swipe to Snooze or Dismiss",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }
    }
}
