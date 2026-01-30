package com.smartwake.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.data.AlarmRepository
import com.smartwake.alarm.AlarmChallages.MissionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val repository: AlarmRepository
) : ViewModel() {

    /* ---------- STATE ---------- */

    val alarms = repository.getAllAlarms()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    /* ---------- ADD ---------- */

    fun addAlarm(
        hour: Int,
        minute: Int,
        repeatDays: String,
        label: String,
        snooze: Boolean,
        mission: MissionType
    ) {
        viewModelScope.launch {
            repository.insert(
                AlarmEntity(
                    hour = hour,
                    minute = minute,
                    repeatDays = repeatDays,
                    label = label,
                    snooze = snooze,
                    enabled = true,
                    mission = mission.name
                )
            )
        }
    }

    /* ---------- UPDATE ---------- */

    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.update(alarm)
        }
    }

    /* ---------- TOGGLE ---------- */

    fun toggle(alarm: AlarmEntity, enabled: Boolean) {
        updateAlarm(alarm.copy(enabled = enabled))
    }

    /* ---------- DELETE ---------- */

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.delete(alarm)
        }
    }

    /* ---------- BONUS: CLEAR ALL ---------- */

    fun clearAll() {
        viewModelScope.launch {
            repository.deleteAll()
        }
    }
}
