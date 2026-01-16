package com.smartwake.alarm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.smartwake.alarm.alarm.AlarmService
import com.smartwake.alarm.uiscreen.AlarmScreen
import com.smartwake.alarm.uiscreen.ChallengeScreen

class MainActivity : ComponentActivity() {

    private var showChallenge by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        handleIntent(intent)

        setContent {
            if (showChallenge) {
                ChallengeScreen {
                    stopAlarmAndClose()
                }
            } else {
                AlarmScreen()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent?.let {
            handleIntent(it)
        }
    }

    private fun handleIntent(intent: Intent) {
        showChallenge = intent.getBooleanExtra("SHOW_CHALLENGE", false)
    }

    private fun stopAlarmAndClose() {
        stopService(Intent(this, AlarmService::class.java))
        showChallenge = false
        finish()
    }
}
