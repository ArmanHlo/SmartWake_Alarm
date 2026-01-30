package com.smartwake.alarm.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun StopwatchScreen() {

    var running by remember { mutableStateOf(false) }
    var elapsedMillis by remember { mutableStateOf(0L) }
    var laps by remember { mutableStateOf(listOf<Long>()) }

    /* ---------- STOPWATCH LOOP ---------- */

    LaunchedEffect(running) {
        var lastTime = System.currentTimeMillis()

        while (running) {
            delay(16) // ~60fps
            val now = System.currentTimeMillis()
            elapsedMillis += now - lastTime
            lastTime = now
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(40.dp))

        /* ---------- TIME DISPLAY ---------- */

        Text(
            formatStopwatch(elapsedMillis),
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        /* ---------- BUTTONS ---------- */

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            Button(
                onClick = { running = !running }
            ) {
                Text(if (running) "Pause" else "Start")
            }

            OutlinedButton(
                onClick = {
                    if (running) {
                        laps = laps + elapsedMillis
                    } else {
                        elapsedMillis = 0L
                        laps = emptyList()
                    }
                }
            ) {
                Text(if (running) "Lap" else "Reset")
            }
        }

        Spacer(Modifier.height(24.dp))

        /* ---------- LAP LIST ---------- */

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(laps.reversed()) { index, lap ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Lap ${laps.size - index}")
                    Text(formatStopwatch(lap))
                }
            }
        }
    }
}

/* ---------- FORMAT TIME ---------- */

fun formatStopwatch(ms: Long): String {
    val minutes = ms / 60000
    val seconds = (ms % 60000) / 1000
    val millis = (ms % 1000) / 10

    return "%02d:%02d.%02d".format(minutes, seconds, millis)
}
