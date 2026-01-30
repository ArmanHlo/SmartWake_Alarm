package com.smartwake.alarm.ui.screen

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun TimerScreen() {

    // total timer duration (seconds)
    var totalSeconds by remember { mutableStateOf(60) } // default 1 min
    var remainingSeconds by remember { mutableStateOf(totalSeconds) }

    var running by remember { mutableStateOf(false) }

    /* ---------- TIMER LOOP ---------- */

    LaunchedEffect(running) {
        while (running && remainingSeconds > 0) {
            delay(1000)
            remainingSeconds--
        }

        if (remainingSeconds == 0) running = false
    }

    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()

    /* ---------- UI ---------- */

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        /* ---------- PROGRESS RING ---------- */

        Box(contentAlignment = Alignment.Center) {

            Canvas(modifier = Modifier.size(260.dp)) {

                drawArc(
                    color = Color.DarkGray,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 16f,
                        cap = StrokeCap.Round
                    )
                )

                drawArc(
                    color = Color(0xFFFFA000),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 16f,
                        cap = StrokeCap.Round
                    )
                )
            }

            Text(
                formatTime(remainingSeconds),
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(32.dp))

        /* ---------- BUTTONS ---------- */

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            Button(
                onClick = {
                    if (!running && remainingSeconds == 0)
                        remainingSeconds = totalSeconds

                    running = !running
                }
            ) {
                Text(if (running) "Pause" else "Start")
            }

            OutlinedButton(
                onClick = {
                    running = false
                    remainingSeconds = totalSeconds
                }
            ) {
                Text("Reset")
            }
        }

        Spacer(Modifier.height(24.dp))

        /* ---------- QUICK TIME SELECT ---------- */

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimePresetButton("1 min") {
                totalSeconds = 60
                remainingSeconds = totalSeconds
            }
            TimePresetButton("5 min") {
                totalSeconds = 300
                remainingSeconds = totalSeconds
            }
            TimePresetButton("10 min") {
                totalSeconds = 600
                remainingSeconds = totalSeconds
            }
        }
    }
}

/* ---------- PRESET BUTTON ---------- */

@Composable
fun TimePresetButton(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Text(label)
    }
}

/* ---------- FORMAT TIME ---------- */

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
