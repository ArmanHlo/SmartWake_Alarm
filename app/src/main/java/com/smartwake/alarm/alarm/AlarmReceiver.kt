package com.smartwake.alarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        // 🔑 Extract alarm ID (important for multiple alarms)
        val alarmId = intent?.getIntExtra("ALARM_ID", -1) ?: -1

        // 🔔 Wake device briefly so service + notification work reliably
        val powerManager =
            context.getSystemService(Context.POWER_SERVICE) as PowerManager

        val wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "SmartWake:AlarmWakeLock"
        )

        wakeLock.acquire(10_000) // 10 seconds max

        // 🔊 Start foreground alarm service
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_ID", alarmId)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        // 🔓 Release wakelock safely
        if (wakeLock.isHeld) {
            wakeLock.release()
        }
    }
}
