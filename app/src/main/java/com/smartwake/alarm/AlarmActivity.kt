package com.smartwake.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartwake.alarm.alarm.AlarmService
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.ui.screen.ChallengeSuccessScreen
import com.smartwake.alarm.ui.screen.DismissSnoozeScreen
import com.smartwake.alarm.ui.screen.MissionRunnerScreen
import com.smartwake.alarm.ui.theme.SmartWakeAlarmTheme

class AlarmActivity : ComponentActivity() {

    private var alarmState by mutableStateOf<AlarmScreenState>(AlarmScreenState.Ringing)
    private var isSolved = false
    private var isMissionStarted by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sync with existing state if relaunched
        isMissionStarted = intent.getBooleanExtra(AlarmService.EXTRA_IS_STARTED, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD or
                    WindowManager.LayoutParams.FLAG_ALLOW_LOCK_WHILE_SCREEN_ON
        )

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { }
        })

        val missionName = intent.getStringExtra(AlarmService.EXTRA_MISSION) ?: MissionType.NONE.name
        val mission = MissionType.valueOf(missionName)

        alarmState = if (mission == MissionType.NONE) {
            AlarmScreenState.Ringing
        } else {
            AlarmScreenState.Challenge(mission)
        }

        setContent {
            SmartWakeAlarmTheme {
                when (val state = alarmState) {
                    is AlarmScreenState.Ringing -> {
                        DismissSnoozeScreen(
                            onDismiss = { stopAlarmAndClose() },
                            onSnooze = { stopAlarmAndClose() }
                        )
                    }
                    is AlarmScreenState.Challenge -> {
                        MissionRunnerScreen(
                            mission = state.missionType,
                            startedInitial = isMissionStarted,
                            onStart = { 
                                markMissionStarted()
                                pauseAlarm() 
                            },
                            onSolved = {
                                isSolved = true
                                stopAlarm()
                                alarmState = AlarmScreenState.Success
                            },
                            onFailed = { 
                                isMissionStarted = false
                                resumeAlarm() 
                            }
                        )
                    }
                    is AlarmScreenState.Success -> {
                        ChallengeSuccessScreen(
                            onFinished = { navigateToMainAndFinish() }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Ensure state is updated if relaunch intent carries new data
        if (intent.hasExtra(AlarmService.EXTRA_IS_STARTED)) {
            isMissionStarted = intent.getBooleanExtra(AlarmService.EXTRA_IS_STARTED, false)
        }
    }

    private fun markMissionStarted() {
        isMissionStarted = true
        // 🚀 Notify service so relauncher knows we are in the middle of a problem
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_MARK_STARTED
        }
        startService(intent)
    }

    private fun pauseAlarm() {
        startService(Intent(this, AlarmService::class.java).apply { action = AlarmService.ACTION_PAUSE })
    }

    private fun resumeAlarm() {
        startService(Intent(this, AlarmService::class.java).apply { action = AlarmService.ACTION_RESUME })
    }

    private fun stopAlarm() {
        startService(Intent(this, AlarmService::class.java).apply { action = AlarmService.ACTION_STOP })
    }

    private fun stopAlarmAndClose() {
        stopAlarm()
        finishAndRemoveTask()
    }

    private fun navigateToMainAndFinish() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}

private sealed interface AlarmScreenState {
    object Ringing : AlarmScreenState
    data class Challenge(val missionType: MissionType) : AlarmScreenState
    object Success : AlarmScreenState
}
