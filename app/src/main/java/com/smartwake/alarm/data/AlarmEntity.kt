package com.smartwake.alarm.data

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.smartwake.alarm.AlarmChallages.MissionType
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "alarms")
data class AlarmEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val hour: Int,
    val minute: Int,

    val enabled: Boolean = true,

    val repeatDays: String = "",

    val label: String = "Alarm",

    val snooze: Boolean = true,
    val snoozeTime: Int = 5,
    val snoozeLimit: Int = 3,
    val currentSnoozeCount: Int = 0,

    val mission: String = MissionType.MATH.name
) : Parcelable {

    fun missionType(): MissionType =
        runCatching { MissionType.valueOf(mission) }
            .getOrDefault(MissionType.MATH)
}
