package com.smartwake.alarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.util.Log
import com.smartwake.alarm.AlarmActivity
import java.util.Calendar

object AlarmScheduler {

    private const val ALARM_ACTION = "SMARTWAKE_ALARM_TRIGGER"

    /* ============================================================
       PUBLIC API
       ============================================================ */

    fun schedule(
        context: Context,
        triggerAtMillis: Long,
        alarmId: Int
    ) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = ALARM_ACTION
            putExtra("ALARM_ID", alarmId)
        }

        val alarmPendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            if (!alarmManager.canScheduleExactAlarms()) {
                context.startActivity(
                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
                return
            }

            val showIntent = PendingIntent.getActivity(
                context,
                alarmId,
                Intent(context, AlarmActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            alarmManager.setAlarmClock(
                AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                alarmPendingIntent
            )

        } else {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                alarmPendingIntent
            )
        }

        Log.d("AlarmScheduler", "Alarm scheduled id=$alarmId at $triggerAtMillis")
    }

    fun cancel(context: Context, alarmId: Int) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = ALARM_ACTION
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            alarmId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    /* ============================================================
       NEXT TRIGGER TIME
       ============================================================ */

    fun calculateNextTriggerTime(
        hour: Int,
        minute: Int,
        repeatDays: String?
    ): Long {

        val now = Calendar.getInstance()

        val base = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // 🔔 ONE-TIME ALARM
        if (repeatDays.isNullOrBlank()) {
            if (base.timeInMillis <= now.timeInMillis) {
                base.add(Calendar.DAY_OF_YEAR, 1)
            }
            return base.timeInMillis
        }

        // 🔁 REPEATING ALARM
        val repeatSet = repeatDays
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .toSet()

        for (i in 0..7) {
            val check = base.clone() as Calendar
            check.add(Calendar.DAY_OF_YEAR, i)

            val dayOfWeek = check.get(Calendar.DAY_OF_WEEK)

            if (repeatSet.contains(dayOfWeek) &&
                check.timeInMillis > now.timeInMillis
            ) {
                return check.timeInMillis
            }
        }

        // Fallback safety
        base.add(Calendar.DAY_OF_YEAR, 1)
        return base.timeInMillis
    }

    /* ============================================================
       UI TEXT (Google Clock style)
       ============================================================ */

    fun repeatDaysToText(repeatDays: String?): String {

        if (repeatDays.isNullOrBlank()) return "Tomorrow"

        val days = repeatDays
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .sorted()

        return when (days) {
            listOf(1, 2, 3, 4, 5, 6, 7) -> "Every day"
            listOf(2, 3, 4, 5, 6) -> "Mon, Tue, Wed, Thu, Fri"
            listOf(1, 7) -> "Sun, Sat"
            else -> days.joinToString(", ") { dayToText(it) }
        }
    }

    private fun dayToText(day: Int): String =
        when (day) {
            Calendar.SUNDAY -> "Sun"
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> ""
        }
}
