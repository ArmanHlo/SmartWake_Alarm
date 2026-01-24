package com.smartwake.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartwake.alarm.data.AlarmEntity
import com.smartwake.alarm.data.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val repository: AlarmRepository
) : ViewModel() {

    val alarms = repository.getAllAlarms()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    fun addAlarm(
        hour: Int,
        minute: Int,
        repeatDays: String,
        label: String,
        snooze: Boolean
    ) {
        viewModelScope.launch {
            repository.insert(
                AlarmEntity(
                    hour = hour,
                    minute = minute,
                    repeatDays = repeatDays,
                    label = label,
                    snooze = snooze,
                    enabled = true
                )
            )
        }
    }

    fun updateAlarm(alarm: AlarmEntity) {
        viewModelScope.launch {
            repository.update(alarm)
        }
    }

    fun toggle(alarm: AlarmEntity, enabled: Boolean) {
        updateAlarm(alarm.copy(enabled = enabled))
    }
}
