package com.smartwake.alarm.ui.screen

import androidx.compose.runtime.Composable
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.AlarmChallages.MemoryChallengeScreen
import com.smartwake.alarm.AlarmChallages.PatternMatchScreen
import com.smartwake.alarm.AlarmChallages.QuickReactionTapScreen

@Composable
fun MissionRunnerScreen(
    mission: MissionType,
    onSolved: () -> Unit
) {

    when (mission) {

        MissionType.MATH -> {
            ChallengeScreen(onSolved = onSolved)
        }

        MissionType.MEMORY -> {
            MemoryChallengeScreen(onSuccess = onSolved)
        }

        MissionType.PATTERN -> {
            PatternMatchScreen(onSuccess = onSolved)
        }

        MissionType.REACTION -> {
            QuickReactionTapScreen(onSuccess = onSolved)
        }

        MissionType.NONE -> {
            onSolved()
        }
    }
}
