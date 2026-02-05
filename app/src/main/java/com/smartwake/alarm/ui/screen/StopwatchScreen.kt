package com.smartwake.alarm.ui.screen

import android.annotation.SuppressLint
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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

    val backgroundStrokeWidth = with(LocalDensity.current) { 8.dp.toPx() }
    val progressStrokeWidth = with(LocalDensity.current) { 12.dp.toPx() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryColorTransparent = primaryColor.copy(alpha = 0.1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))
        
        // --- ⏱️ PREMIUM CIRCULAR STOPWATCH ---
        Box(
            modifier = Modifier.size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background Circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = Color.LightGray.copy(alpha = 0.1f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = backgroundStrokeWidth, cap = StrokeCap.Round)
                )
            }
            
            // Progress Arc (Seconds)
            val sweepAngle = ((elapsedMillis % 60000) / 60000f) * 360f
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColorTransparent, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = progressStrokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatStopwatchMain(elapsedMillis),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = ".${formatStopwatchMillis(elapsedMillis)}",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(Modifier.height(60.dp))

        // --- 🕹️ CONTROL BUTTONS ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Reset/Lap Button
            SmallFloatingActionButton(
                onClick = {
                    if (running) stopwatchViewModel.lap()
                    else stopwatchViewModel.reset()
                },
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = CircleShape
            ) {
                Icon(if (running) Icons.Default.Flag else Icons.Default.Refresh, contentDescription = null)
            }

            // Start/Pause Button
            val containerColor = if (running) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary
            val contentColor = if (running) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
            
            LargeFloatingActionButton(
                onClick = {
                    if (running) stopwatchViewModel.pause()
                    else stopwatchViewModel.start()
                },
                containerColor = containerColor,
                contentColor = contentColor,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = if (running) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
            
            Spacer(Modifier.size(48.dp)) // Padding to balance
        }

        Spacer(Modifier.height(40.dp))

        // --- 🚩 LAP LIST ---
        Text(
            "Laps", 
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
        
        Spacer(Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(laps.reversed()) { index, lap ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Lap ${laps.size - index}", 
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            formatStopwatch(lap),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

fun formatStopwatchMain(ms: Long): String {
    val minutes = ms / 60000
    val seconds = (ms % 60000) / 1000
    return "%02d:%02d".format(minutes, seconds)
}

fun formatStopwatchMillis(ms: Long): String {
    val millis = (ms % 1000) / 10
    return "%02d".format(millis)
}

fun formatStopwatch(ms: Long): String {
    val minutes = ms / 60000
    val seconds = (ms % 60000) / 1000
    val millis = (ms % 1000) / 10
    return "%02d:%02d.%02d".format(minutes, seconds, millis)
}
