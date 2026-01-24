package com.smartwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        if (intent == null) return

        val alarmId = intent.getIntExtra("ALARM_ID", -1)
        Log.d("AlarmReceiver", "Alarm fired → ID=$alarmId")

        val powerManager =
            context.getSystemService(Context.POWER_SERVICE) as PowerManager

        // 🔋 Keep CPU alive while alarm service starts
        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SmartWake:AlarmWakeLock:$alarmId"
        ).apply {
            setReferenceCounted(false)
            acquire(30_000) // ⏱ safety timeout
        }

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
        } catch (e: Exception) {
            Log.e("AlarmReceiver", "Failed to start AlarmService", e)
            if (wakeLock.isHeld) wakeLock.release()
        }

        // ❗ DO NOT release wakelock here
        // AlarmService will release after sound starts
    }
}
