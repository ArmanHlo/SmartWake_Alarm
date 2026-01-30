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
           🚫 DISABLE BACK BUTTON & BACK GESTURE (ANTI-CHEAT)
           ------------------------------------------------------------ */

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // ❌ Alarm cannot be dismissed
                }
            }
        )

        /* ------------------------------------------------------------
           🎯 READ MISSION
           ------------------------------------------------------------ */

        val missionName =
            intent.getStringExtra(AlarmService.EXTRA_MISSION)
                ?: MissionType.MATH.name

        val mission = MissionType.valueOf(missionName)

        /* ------------------------------------------------------------
           🎯 UI
           ------------------------------------------------------------ */

        setContent {
            MaterialTheme {
                MissionRunnerScreen(
                    mission = mission,
                    onSolved = { stopAlarmAndClose() }
                )
            }
        }
    }

    /* ------------------------------------------------------------
       ✅ THE ONLY PLACE WHERE ALARM IS STOPPED
       ------------------------------------------------------------ */

    private fun stopAlarmAndClose() {

        val stopIntent = Intent(this, AlarmService::class.java).apply {
            action = AlarmService.ACTION_STOP
        }

        startService(stopIntent)

        finishAndRemoveTask()
    }

    override fun onDestroy() {
        super.onDestroy()
        // ❌ DO NOTHING HERE
    }
}
