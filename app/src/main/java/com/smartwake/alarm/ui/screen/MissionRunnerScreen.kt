package com.smartwake.alarm.ui.screen

import androidx.compose.runtime.*
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.AlarmChallages.MathChallengeScreen
import com.smartwake.alarm.AlarmChallages.MemoryChallengeScreen
import com.smartwake.alarm.AlarmChallages.PatternMatchScreen
import com.smartwake.alarm.AlarmChallages.QuickReactionTapScreen

@Composable
fun MissionRunnerScreen(
    mission: MissionType,
    onStart: () -> Unit,
    onSolved: () -> Unit,
    onFailed: () -> Unit
) {
    var started by remember { mutableStateOf(false) }

    if (!started) {

        StartChallengeScreen(
            onStart = {
                onStart()      // pause alarm
                started = true
            }
        )


    } else {

        // 🎯 Actual challenge UI
        when (mission) {

            MissionType.MATH -> {
                MathChallengeScreen(
                    onSuccess = { onSolved() },
                    onFailure = { onFailed() }
                )
            }

            MissionType.MEMORY -> {
                MemoryChallengeScreen(
                    onSuccess = { onSolved() },
                    onFailure = { onFailed() }
                )
            }

            MissionType.PATTERN -> {
                PatternMatchScreen(
                    onSuccess = { onSolved() },
                    onFailure = { onFailed() }
                )
            }

            MissionType.REACTION -> {
                QuickReactionTapScreen(
                    onSuccess = { onSolved() },
                    onFailure = { onFailed() }
                )
            }

            MissionType.NONE -> {
                onFailed()
            }
        }
    }
}
