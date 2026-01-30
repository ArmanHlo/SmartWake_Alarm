package com.smartwake.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.smartwake.alarm.alarm.AlarmScheduler
import com.smartwake.alarm.data.AlarmDatabase
import com.smartwake.alarm.AlarmChallages.MissionType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {

        when (intent?.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {

                Log.d("BootReceiver", "System event: ${intent.action}")

                // 🔥 Avoid ANR
                val pendingResult = goAsync()

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        rescheduleAllAlarms(context.applicationContext)
                    } catch (e: Exception) {
                        Log.e("BootReceiver", "Reschedule failed", e)
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
        }
    }

    private suspend fun rescheduleAllAlarms(appContext: Context) {

        val dao = AlarmDatabase
            .getDatabase(appContext)
            .alarmDao()

        val alarms = dao.getEnabledAlarms()

        alarms.forEach { alarm ->

            val triggerTime =
                AlarmScheduler.calculateNextTriggerTime(
                    hour = alarm.hour,
                    minute = alarm.minute,
                    repeatDays = alarm.repeatDays
                )

            if (triggerTime > System.currentTimeMillis()) {

                val mission = try {
                    MissionType.valueOf(alarm.mission)
                } catch (_: Exception) {
                    MissionType.MATH // fallback safety
                }

                AlarmScheduler.schedule(
                    context = appContext,
                    triggerAtMillis = triggerTime,
                    alarmId = alarm.id,
                    mission = mission
                )

                Log.d(
                    "BootReceiver",
                    "Rescheduled alarm id=${alarm.id} mission=${mission.name}"
                )
            }
        }

        Log.d(
            "BootReceiver",
            "Successfully rescheduled ${alarms.size} alarms"
        )
    }
}
