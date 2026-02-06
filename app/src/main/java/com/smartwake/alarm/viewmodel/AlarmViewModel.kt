package com.smartwake.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartwake.alarm.AlarmChallages.MissionType
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.data.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(private val repository: AlarmRepository) : ViewModel() {

    val alarms: StateFlow<List<AlarmEntity>> = repository.getAllAlarms()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addAlarm(
        hour: Int,
        minute: Int,
        repeatDays: String,
        label: String,
        snooze: Boolean,
        mission: MissionType
    ) {
        viewModelScope.launch {
            val newAlarm = AlarmEntity(
                hour = hour,
                minute = minute,
                repeatDays = repeatDays,
                label = label,
                snooze = snooze,
                mission = mission.name
            )
            repository.insert(newAlarm)
        }
    }

    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.update(alarm)
        }
    }

    fun deleteAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.delete(alarm)
        }
    }

    fun toggle(alarm: AlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarm.copy(enabled = enabled)
            repository.update(updated)
        }
    }
}
