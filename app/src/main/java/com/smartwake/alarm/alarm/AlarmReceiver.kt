package com.smartwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.smartwake.alarm.AlarmActivity
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.data.AlarmDatabase
import com.smartwake.alarm.data.AlarmRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return

        val alarmId = intent.getIntExtra("ALARM_ID", -1)
        val missionName = intent.getStringExtra(AlarmService.EXTRA_MISSION) ?: MissionType.NONE.name

        Log.d("AlarmReceiver", "🔥 Alarm fired → id=$alarmId mission=$missionName")

        // If it's a one-time alarm (no repeat days), disable it now so it doesn't show as enabled in the UI
        if (alarmId != -1) {
            val repository = AlarmRepository(AlarmDatabase.getDatabase(context.applicationContext).alarmDao())
            CoroutineScope(Dispatchers.IO).launch {
                val alarm = repository.getAlarmById(alarmId)
                if (alarm != null && alarm.repeatDays.isBlank()) {
                    repository.update(alarm.copy(enabled = false))
                }
            }
        }

        // 🚀 Reverting to Activity: Open AlarmActivity directly
        val alarmIntent = Intent(context, AlarmActivity::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra(AlarmService.EXTRA_MISSION, missionName)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }
        context.startActivity(alarmIntent)

        // Start the alarm sound service
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra(AlarmService.EXTRA_MISSION, missionName)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
