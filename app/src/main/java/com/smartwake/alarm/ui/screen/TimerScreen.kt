package com.smartwake.alarm.ui.screen

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaPlayer
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smartwake.alarm.R
import com.smartwake.alarm.viewmodel.TimerViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry

@SuppressLint("ContextCastToActivity")
@Composable
fun TimerScreen(backStackEntry: NavBackStackEntry) {
    val context = LocalContext.current
    val timerViewModel: TimerViewModel = viewModel(
        LocalContext.current as androidx.activity.ComponentActivity
    )

    val remainingSeconds by timerViewModel.remainingSeconds.collectAsState()
    val totalSeconds by timerViewModel.totalSeconds.collectAsState()
    val running by timerViewModel.running.collectAsState()

    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var alarmRinging by remember { mutableStateOf(false) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val backgroundStrokeWidth = with(LocalDensity.current) { 8.dp.toPx() }
    val progressStrokeWidth = with(LocalDensity.current) { 12.dp.toPx() }
    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryColorTransparent = primaryColor.copy(alpha = 0.1f)

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds == 0 && totalSeconds > 0 && !alarmRinging) {
            alarmRinging = true
            mediaPlayer = MediaPlayer.create(context, R.raw.alarm_sound).apply {
                isLooping = true
                start()
            }
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 500), 0))
            }
        }
    }

    fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.cancel()
        alarmRinging = false
    }

    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(40.dp))

        // --- ⏲️ PREMIUM CIRCULAR TIMER ---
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

            // Progress Arc
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(primaryColorTransparent, primaryColor)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = progressStrokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatTime(remainingSeconds),
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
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
            // Reset Button
            SmallFloatingActionButton(
                onClick = {
                    stopAlarm()
                    timerViewModel.reset()
                },
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset")
            }

            // Start/Pause Button
            val containerColor = if (running) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primary
            val contentColor = if (running) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimary
            
            LargeFloatingActionButton(
                onClick = {
                    if (alarmRinging) {
                        stopAlarm()
                        timerViewModel.reset()
                    } else {
                        if (running) timerViewModel.pause() else timerViewModel.start()
                    }
                },
                containerColor = if (alarmRinging) MaterialTheme.colorScheme.error else containerColor,
                contentColor = if (alarmRinging) MaterialTheme.colorScheme.onError else contentColor,
                shape = CircleShape
            ) {
                Icon(
                    imageVector = when {
                        alarmRinging -> Icons.Default.Stop
                        running -> Icons.Default.Pause
                        else -> Icons.Default.PlayArrow
                    },
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
            
            // Custom Time Button
            SmallFloatingActionButton(
                onClick = { showCustomDialog = true },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = CircleShape
            ) {
                Text("C", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(40.dp))

        // --- 🚩 PRESETS ---
        Text(
            "Quick Presets", 
            modifier = Modifier.align(Alignment.Start),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold
        )
        
        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(1, 5, 10, 30).forEach { mins ->
                PremiumPresetButton(
                    label = "${mins}m",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        stopAlarm()
                        timerViewModel.setTime(mins * 60)
                    }
                )
            }
        }

        if (showCustomDialog) {
            CustomTimeDialog(
                onDismiss = { showCustomDialog = false },
                onConfirm = { total ->
                    stopAlarm()
                    timerViewModel.setTime(total)
                    showCustomDialog = false
                }
            )
        }
    }
}

@Composable
fun PremiumPresetButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp),
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 4.dp)
    ) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun CustomTimeDialog(onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var minutes by remember { mutableStateOf("1") }
    var seconds by remember { mutableStateOf("0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Custom Timer", fontWeight = FontWeight.Bold) },
        text = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = minutes,
                    onValueChange = { if (it.length <= 2) minutes = it.filter { c -> c.isDigit() } },
                    label = { Text("Min") },
                    modifier = Modifier.width(80.dp),
                    shape = RoundedCornerShape(12.dp)
                )
                Text(" : ", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
                OutlinedTextField(
                    value = seconds,
                    onValueChange = { if (it.length <= 2) seconds = it.filter { c -> c.isDigit() } },
                    label = { Text("Sec") },
                    modifier = Modifier.width(80.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = minutes.toIntOrNull() ?: 0
                    val s = seconds.toIntOrNull() ?: 0
                    onConfirm(m * 60 + s)
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Set")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
