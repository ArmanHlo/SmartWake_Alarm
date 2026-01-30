package com.smartwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import com.smartwake.alarm.AlarmChallages.MissionType

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (intent == null) {
            Log.e("AlarmReceiver", "Null intent received")
            return
        }

        val alarmId = intent.getIntExtra("ALARM_ID", -1)

        val missionName = intent.getStringExtra(
            AlarmService.EXTRA_MISSION
        ) ?: MissionType.NONE.name

        Log.d(
            "AlarmReceiver",
            "🔥 Alarm fired → id=$alarmId mission=$missionName"
        )

        val powerManager =
            context.getSystemService(Context.POWER_SERVICE) as PowerManager

        // 🔋 Keep CPU alive while AlarmService starts
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SmartWake:AlarmWakeLock:$alarmId"
        ).apply {
            setReferenceCounted(false)
            acquire(30_000) // 30 seconds safety
        }

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
            putExtra(AlarmService.EXTRA_MISSION, missionName)
        }

        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }

        } catch (e: Exception) {

            Log.e("AlarmReceiver", "Failed to start AlarmService", e)

            if (wakeLock.isHeld) {
                wakeLock.release()
            }
        }

        // ❗ DO NOT release wakelock here
        // AlarmService will release after sound starts
    }
}
