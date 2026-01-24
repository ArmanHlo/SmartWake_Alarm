package com.smartwake.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val repeatDays: String = "",   // "1,2,3,4,5"
    val label: String = "Alarm",
    val snooze: Boolean = true
)
