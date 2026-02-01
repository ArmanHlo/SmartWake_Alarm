package com.smartwake.alarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import com.smartwake.alarm.alarm.AlarmService
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.ui.screen.DismissSnoozeScreen
import com.smartwake.alarm.ui.screen.MissionRunnerScreen

class AlarmActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /* ------------------------------------------------------------
           🔒 SHOW OVER LOCK SCREEN & TURN SCREEN ON
           ------------------------------------------------------------ */

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }

        @Suppress("DEPRECATION")
        window.addFlags(
            WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )

        /* ------------------------------------------------------------
           🚫 DISABLE BACK BUTTON (ANTI-CHEAT)
           ------------------------------------------------------------ */

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // ❌ Alarm cannot be dismissed using back button
                }
            }
        )

        /* ------------------------------------------------------------
           🎯 READ MISSION
           ------------------------------------------------------------ */

        val missionName =
            intent.getStringExtra(AlarmService.EXTRA_MISSION)
                ?: MissionType.NONE.name

        val mission = MissionType.valueOf(missionName)

        /* ------------------------------------------------------------
           🎨 UI
           ------------------------------------------------------------ */

        setContent {
            MaterialTheme {

                if (mission == MissionType.NONE) {

                    // 🔔 No challenge → alarm keeps ringing
                    DismissSnoozeScreen(
                        onDismiss = { stopAlarmAndClose() },
                        onSnooze = {
                            // (you can add real snooze later)
                            stopAlarmAndClose()
                        }
                    )

                } else {

                    // 🔕 Challenge selected → pause alarm while solving
                    MissionRunnerScreen(
                        mission = mission,

                        onStart = {
                            pauseAlarm()
                        },

                        onSolved = {
                            stopAlarmAndClose()
                        },

                        onFailed = {
                            resumeAlarm()
                        }
                    )
                }
            }
        }
    }

    /* ------------------------------------------------------------
       🔕 PAUSE ALARM (WHEN CHALLENGE STARTS)
       ------------------------------------------------------------ */

    private fun pauseAlarm() {
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_PAUSE
        }
        startService(intent)
    }

    /* ------------------------------------------------------------
       🔔 RESUME ALARM (IF CHALLENGE FAILED)
       ------------------------------------------------------------ */

    private fun resumeAlarm() {
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_RESUME
        }
        startService(intent)
    }

    /* ------------------------------------------------------------
       ⏹️ STOP ALARM COMPLETELY
       ------------------------------------------------------------ */

    private fun stopAlarmAndClose() {
        val intent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP
        }
        startService(intent)
        finishAndRemoveTask()
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
