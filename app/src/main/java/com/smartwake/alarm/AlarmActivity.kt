package com.smartwake.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.smartwake.alarm.alarm.AlarmService
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.alarm.AlarmScheduler
import com.smartwake.alarm.data.AlarmDatabase
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.data.AlarmRepository
import com.smartwake.alarm.ui.screen.ChallengeSuccessScreen
import com.smartwake.alarm.ui.screen.DismissSnoozeScreen
import com.smartwake.alarm.ui.screen.MissionRunnerScreen
import com.smartwake.alarm.ui.screen.SnoozeCountdownScreen
import com.smartwake.alarm.ui.screen.TimerDismissScreen
import com.smartwake.alarm.ui.theme.SmartWakeAlarmTheme
import kotlinx.coroutines.launch

class AlarmActivity : ComponentActivity() {

    private var alarmState by mutableStateOf<AlarmScreenState>(AlarmScreenState.Ringing(MissionType.NONE))
    private var alarmEntity by mutableStateOf<AlarmEntity?>(null)
    private var isSolved = false
    private var isMissionStarted by mutableStateOf(false)
    private var alarmId: Int = -1
    private var isTimerAlarm = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        alarmId = intent.getIntExtra("ALARM_ID", -1)
        isTimerAlarm = intent.getBooleanExtra("IS_TIMER", false)
        isMissionStarted = intent.getBooleanExtra(AlarmService.EXTRA_IS_STARTED, false)

        if (!isTimerAlarm) {
            val repository = AlarmRepository(AlarmDatabase.getDatabase(applicationContext).alarmDao())
            lifecycleScope.launch {
                val entity = repository.getAlarmById(alarmId)
                alarmEntity = entity
            }
        }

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

        updateStateFromIntent(intent)

        setContent {
            SmartWakeAlarmTheme {
                if (isTimerAlarm) {
                    TimerDismissScreen(
                        onDismiss = { 
                            stopTimerAlarm()
                        }
                    )
                } else {
                    val currentEntity = alarmEntity
                    val showSnooze = currentEntity?.let { 
                        it.snooze && it.currentSnoozeCount < it.snoozeLimit 
                    } ?: true
                    
                    when (val state = alarmState) {
                        is AlarmScreenState.Ringing -> {
                            DismissSnoozeScreen(
                                onDismiss = { stopAlarmAndClose() },
                                onSnooze = { snoozeAlarm(state.missionType) },
                                showSnooze = showSnooze
                            )
                        }
                        is AlarmScreenState.Challenge -> {
                            MissionRunnerScreen(
                                mission = state.missionType,
                                startedInitial = isMissionStarted,
                                showSnooze = showSnooze,
                                onStart = { 
                                    markMissionStarted()
                                    pauseAlarm() 
                                },
                                onSolved = {
                                    isSolved = true
                                    stopAlarm()
                                    disableOneTimeOrResetSnooze()
                                    alarmState = AlarmScreenState.Success
                                },
                                onFailed = { 
                                    isMissionStarted = false
                                    resumeAlarm() 
                                },
                                onSnooze = {
                                    snoozeAlarm(state.missionType)
                                }
                            )
                        }
                        is AlarmScreenState.Snoozed -> {
                            SnoozeCountdownScreen(
                                snoozeUntilMillis = state.untilMillis,
                                onDismiss = { stopAlarmAndClose() },
                                onFinished = {
                                    resumeAlarm()
                                    val currentMission = state.missionType
                                    alarmState = if (currentMission == MissionType.NONE) {
                                        AlarmScreenState.Ringing(MissionType.NONE)
                                    } else {
                                        AlarmScreenState.Challenge(currentMission)
                                    }
                                },
                                onStartMission = {
                                    resumeAlarm()
                                    val currentMission = state.missionType
                                    alarmState = if (currentMission == MissionType.NONE) {
                                        AlarmScreenState.Ringing(MissionType.NONE)
                                    } else {
                                        AlarmScreenState.Challenge(currentMission)
                                    }
                                    AlarmScheduler.cancel(this@AlarmActivity, alarmId)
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
    }

    private fun stopTimerAlarm() {
        val intent = Intent(this, TimerService::class.java).apply {
            action = TimerService.ACTION_STOP_ALARM_SOUND
        }
        startService(intent)
        finishAndRemoveTask()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasExtra("ALARM_ID")) {
            alarmId = intent.getIntExtra("ALARM_ID", -1)
        }
        if (intent.hasExtra(AlarmService.EXTRA_IS_STARTED)) {
            isMissionStarted = intent.getBooleanExtra(AlarmService.EXTRA_IS_STARTED, false)
        }
        updateStateFromIntent(intent)
    }

    private fun updateStateFromIntent(intent: Intent) {
        if (intent.hasExtra(AlarmService.EXTRA_SNOOZE_UNTIL)) {
            val until = intent.getLongExtra(AlarmService.EXTRA_SNOOZE_UNTIL, 0L)
            val missionName = intent.getStringExtra(AlarmService.EXTRA_MISSION) ?: MissionType.NONE.name
            val mission = MissionType.valueOf(missionName)
            alarmState = AlarmScreenState.Snoozed(until, mission)
            return
        }

        val missionName = intent.getStringExtra(AlarmService.EXTRA_MISSION) ?: MissionType.NONE.name
        val mission = MissionType.valueOf(missionName)
        
        if (alarmState !is AlarmScreenState.Snoozed && alarmState !is AlarmScreenState.Success) {
            alarmState = if (mission == MissionType.NONE) {
                AlarmScreenState.Ringing(mission)
            } else {
                AlarmScreenState.Challenge(mission)
            }
        }
    }

    private fun disableOneTimeOrResetSnooze() {
        if (alarmId != -1) {
            val repository = AlarmRepository(AlarmDatabase.getDatabase(applicationContext).alarmDao())
            lifecycleScope.launch {
                val current = repository.getAlarmById(alarmId)
                if (current != null) {
                    val updated = current.copy(currentSnoozeCount = 0)
                    if (updated.repeatDays.isNullOrBlank()) {
                        repository.update(updated.copy(enabled = false))
                    } else {
                        repository.update(updated)
                    }
                }
            }
        }
    }

    private fun snoozeAlarm(mission: MissionType) {
        val repository = AlarmRepository(AlarmDatabase.getDatabase(applicationContext).alarmDao())
        lifecycleScope.launch {
            val current = repository.getAlarmById(alarmId)
            val snoozeMinutes = current?.snoozeTime ?: 5
            val snoozeTime = System.currentTimeMillis() + (snoozeMinutes * 60 * 1000)
            
            if (current != null) {
                repository.update(current.copy(currentSnoozeCount = current.currentSnoozeCount + 1))
            }
            
            AlarmScheduler.schedule(this@AlarmActivity, snoozeTime, alarmId, mission)
            
            startService(Intent(this@AlarmActivity, AlarmService::class.java).apply { 
                action = AlarmService.ACTION_IS_SNOOZED 
                putExtra(AlarmService.EXTRA_SNOOZE_UNTIL, snoozeTime)
            })
            
            if (mission != MissionType.NONE) {
                alarmState = AlarmScreenState.Snoozed(snoozeTime, mission)
            } else {
                finishAndRemoveTask()
            }
        }
    }

    private fun markMissionStarted() {
        isMissionStarted = true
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
        disableOneTimeOrResetSnooze()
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
    data class Ringing(val missionType: MissionType) : AlarmScreenState
    data class Challenge(val missionType: MissionType) : AlarmScreenState
    data class Snoozed(val untilMillis: Long, val missionType: MissionType) : AlarmScreenState
    object Success : AlarmScreenState
}
