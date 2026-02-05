package com.smartwake.alarm.ui.screen

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.AlarmChallages.MathChallengeScreen
import com.smartwake.alarm.AlarmChallages.MemoryChallengeScreen
import com.smartwake.alarm.AlarmChallages.PatternMatchScreen
import com.smartwake.alarm.AlarmChallages.QuickReactionTapScreen
import kotlinx.coroutines.delay

@Composable
fun MissionRunnerScreen(
    mission: MissionType,
    startedInitial: Boolean = false,
    isPreview: Boolean = false,
    onStart: () -> Unit,
    onSolved: () -> Unit,
    onFailed: () -> Unit
) {
    var started by remember { mutableStateOf(startedInitial) }
    var solvedCount by remember { mutableStateOf(0) }
    val totalQuestions = if (isPreview) 1 else 3

    var timeLeft by remember { mutableStateOf(60) }

    // Sync state if it changes from outside
    LaunchedEffect(startedInitial) {
        started = startedInitial
    }

    // 🕒 Global Timer: 1 minute to complete or do something
    LaunchedEffect(started, solvedCount) {
        if (started && !isPreview) {
            Log.d("MissionRunner", "Timer started for question ${solvedCount + 1}")
            timeLeft = 60
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            
            Log.d("MissionRunner", "Timer expired! Resetting to wake up screen.")
            // ⏰ Timeout: Alarm starts ringing again and returns to wake up screen
            started = false 
            onFailed()
        }
    }

    if (!started) {
        StartChallengeScreen(
            onStart = {
                Log.d("MissionRunner", "Starting challenge...")
                onStart() // pause alarm
                started = true
                solvedCount = 0 
            }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // 🕒 Timer & Progress Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question: ${solvedCount + 1}/$totalQuestions",
                    style = MaterialTheme.typography.titleMedium
                )
                
                if (!isPreview) {
                    CircularProgressIndicator(
                        progress = timeLeft / 60f,
                        modifier = Modifier.size(40.dp),
                        strokeWidth = 4.dp,
                        color = if (timeLeft < 10) Color.Red else MaterialTheme.colorScheme.primary
                    )
                    
                    Text(
                        text = "${timeLeft}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (timeLeft < 10) Color.Red else Color.Unspecified
                    )
                } else {
                    Text(
                        text = "PREVIEW MODE",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                key(solvedCount) {
                    when (mission) {
                        MissionType.MATH -> {
                            MathChallengeScreen(
                                onSuccess = {
                                    if (solvedCount + 1 >= totalQuestions) {
                                        onSolved()
                                    } else {
                                        solvedCount++
                                    }
                                },
                                onFailure = { 
                                    if (!isPreview) {
                                        started = false
                                        onFailed()
                                    }
                                }
                            )
                        }

                        MissionType.MEMORY -> {
                            MemoryChallengeScreen(
                                onSuccess = {
                                    if (solvedCount + 1 >= totalQuestions) {
                                        onSolved()
                                    } else {
                                        solvedCount++
                                    }
                                },
                                onFailure = { 
                                    if (!isPreview) {
                                        started = false
                                        onFailed()
                                    }
                                }
                            )
                        }

                        MissionType.PATTERN -> {
                            PatternMatchScreen(
                                onSuccess = {
                                    if (solvedCount + 1 >= totalQuestions) {
                                        onSolved()
                                    } else {
                                        solvedCount++
                                    }
                                },
                                onFailure = { 
                                    if (!isPreview) {
                                        started = false
                                        onFailed()
                                    }
                                }
                            )
                        }

                        MissionType.REACTION -> {
                            QuickReactionTapScreen(
                                onSuccess = {
                                    if (solvedCount + 1 >= totalQuestions) {
                                        onSolved()
                                    } else {
                                        solvedCount++
                                    }
                                },
                                onFailure = { 
                                    if (!isPreview) {
                                        started = false
                                        onFailed()
                                    }
                                }
                            )
                        }

                        MissionType.NONE -> {
                            started = false
                            onFailed()
                        }
                    }
                }
            }
        }
    }
}
