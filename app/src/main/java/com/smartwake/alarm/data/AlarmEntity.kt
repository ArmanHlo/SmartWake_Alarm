package com.smartwake.alarm.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartwake.alarm.AlarmChallages.MissionType

@Entity(tableName = "alarms")
data class AlarmEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val hour: Int,
    val minute: Int,

    val enabled: Boolean = true,

    // Example: "1,2,3,4,5"
    val repeatDays: String = "",

    val label: String = "Alarm",

    val snooze: Boolean = true,

    // ✅ mission stored as String (Room safe)
    val mission: String = MissionType.MATH.name
) {

    // Helper to safely convert back to enum
    fun missionType(): MissionType =
        runCatching { MissionType.valueOf(mission) }
            .getOrDefault(MissionType.MATH)
}
