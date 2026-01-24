package com.smartwake.alarm.util

import java.util.Calendar

object RepeatDayFormatter {

    private val dayMap = mapOf(
        Calendar.SUNDAY to "Sun",
        Calendar.MONDAY to "Mon",
        Calendar.TUESDAY to "Tue",
        Calendar.WEDNESDAY to "Wed",
        Calendar.THURSDAY to "Thu",
        Calendar.FRIDAY to "Fri",
        Calendar.SATURDAY to "Sat"
    )

    fun format(repeatDays: String?): String {

        if (repeatDays.isNullOrBlank()) {
            return "Tomorrow"
        }

        val days = repeatDays
            .split(",")
            .mapNotNull { it.toIntOrNull() }
            .distinct()
            .sorted()

        if (days.size == 7) return "Every day"

        // Weekdays shortcut
        if (days == listOf(
                Calendar.MONDAY,
                Calendar.TUESDAY,
                Calendar.WEDNESDAY,
                Calendar.THURSDAY,
                Calendar.FRIDAY
            )
        ) {
            return "Mon, Tue, Wed, Thu, Fri"
        }

        // Weekend shortcut
        if (days == listOf(Calendar.SATURDAY, Calendar.SUNDAY)) {
            return "Sun, Sat"
        }

        return days.joinToString(", ") {
            dayMap[it] ?: ""
        }
    }
}
