package com.smartwake.alarm.ui.screen

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaPlayer
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.smartwake.alarm.R
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import com.smartwake.alarm.viewmodel.TimerViewModel


@SuppressLint("ContextCastToActivity")
@Composable
fun TimerScreen(backStackEntry: NavBackStackEntry) {

    /* ---------- CONTEXT ---------- */
    val context = LocalContext.current

    /* ---------- COROUTINE ---------- */
    val scope = rememberCoroutineScope()
    var timerJob by remember { mutableStateOf<Job?>(null) }

    /* ---------- ALARM SOUND ---------- */
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var alarmRinging by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    /* ---------- CUSTOM TIME ---------- */
    var showCustomDialog by remember { mutableStateOf(false) }
    var customMinutes by remember { mutableStateOf(1) }
    var customSeconds by remember { mutableStateOf(0) }

    /* ---------- TIMER STATE ---------- */
    val timerViewModel: TimerViewModel = viewModel(
        LocalContext.current as androidx.activity.ComponentActivity
    )



    val remainingSeconds by timerViewModel.remainingSeconds.collectAsState()
    val totalSeconds by timerViewModel.totalSeconds.collectAsState()
    val running by timerViewModel.running.collectAsState()

    /* ---------- ALARM TRIGGER ---------- */
    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds == 0 && !alarmRinging) {
            alarmRinging = true

            mediaPlayer = MediaPlayer.create(context, R.raw.alarm_sound).apply {
                isLooping = true
                start()
            }

            val vibrator =
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(
                        longArrayOf(0, 500, 500),
                        0
                    )
                )
            }
        }
    }


    fun stopAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null

        val vibrator =
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        vibrator.cancel()

        alarmRinging = false
    }

    val progress =
        if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds else 0f

    /* ---------- UI ---------- */
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        /* ---------- PROGRESS ---------- */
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

        /* ---------- START / RESET ---------- */
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            Button(
                enabled = !alarmRinging,
                onClick = {
                    if (running) {
                        timerViewModel.pause()
                    } else {
                        timerViewModel.start()
                    }
                }
            ) {
                Text(if (running) "Pause" else "Start")
            }

            OutlinedButton(
                onClick = {
                    stopAlarm()
                    timerViewModel.reset()
                }
            ) {
                Text("Reset")
            }

        }

        /* ---------- STOP ALARM ---------- */
        if (alarmRinging) {
            Spacer(Modifier.height(16.dp))
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                onClick = {
                    stopAlarm()
                }
            ) {
                Text("Stop Alarm", color = Color.White)
            }
        }

        Spacer(Modifier.height(24.dp))

        /* ---------- PRESETS ---------- */
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {

            TimePresetButton("1 min") {
                stopAlarm()
                timerViewModel.setTime(60)
            }

            TimePresetButton("5 min") {
                stopAlarm()
                timerViewModel.setTime(300)
            }

            TimePresetButton("10 min") {
                stopAlarm()
                timerViewModel.setTime(600)
            }
        }


        Spacer(Modifier.height(12.dp))

        OutlinedButton(onClick = { showCustomDialog = true }) {
            Text("Custom Time")
        }

        /* ---------- CUSTOM TIME DIALOG ---------- */
        if (showCustomDialog) {
            AlertDialog(
                onDismissRequest = { showCustomDialog = false },
                title = { Text("Set Custom Time") },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {

                        Text(
                            "%02d:%02d".format(customMinutes, customSeconds),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

                            OutlinedTextField(
                                value = customMinutes.toString(),
                                onValueChange = {
                                    customMinutes =
                                        it.toIntOrNull()?.coerceIn(0, 60) ?: 0
                                },
                                label = { Text("Minutes") },
                                singleLine = true,
                                modifier = Modifier.width(100.dp)
                            )

                            OutlinedTextField(
                                value = customSeconds.toString(),
                                onValueChange = {
                                    customSeconds =
                                        it.toIntOrNull()?.coerceIn(0, 59) ?: 0
                                },
                                label = { Text("Seconds") },
                                singleLine = true,
                                modifier = Modifier.width(100.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val total = customMinutes * 60 + customSeconds
                            if (total > 0) {
                                stopAlarm()
                                timerViewModel.setTime(total)
                            }
                            showCustomDialog = false
                        }
                    ) {
                        Text("Set")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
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

/* ---------- FORMAT ---------- */
fun formatTime(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
