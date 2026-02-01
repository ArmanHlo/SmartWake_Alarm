package com.smartwake.alarm.ui.screen

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smartwake.alarm.viewmodel.StopwatchViewModel

@SuppressLint("ContextCastToActivity")
@Composable
fun StopwatchScreen() {

    val stopwatchViewModel: StopwatchViewModel = viewModel(
        LocalContext.current as androidx.activity.ComponentActivity
    )

    val running by stopwatchViewModel.running.collectAsState()
    val elapsedMillis by stopwatchViewModel.elapsedMillis.collectAsState()
    val laps by stopwatchViewModel.laps.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                formatStopwatch(elapsedMillis),
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(28.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                Button(
                    onClick = {
                        if (running) stopwatchViewModel.pause()
                        else stopwatchViewModel.start()
                    }
                ) {
                    Text(if (running) "Pause" else "Start")
                }

                OutlinedButton(
                    onClick = {
                        if (running) stopwatchViewModel.lap()
                        else stopwatchViewModel.reset()
                    }
                ) {
                    Text(if (running) "Lap" else "Reset")
                }
            }
        }


        Divider(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            thickness = 0.8.dp
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.7f)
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

