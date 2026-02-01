package com.smartwake.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class StopwatchViewModel : ViewModel() {

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    private val _elapsedMillis = MutableStateFlow(0L)
    val elapsedMillis: StateFlow<Long> = _elapsedMillis

    private val _laps = MutableStateFlow<List<Long>>(emptyList())
    val laps: StateFlow<List<Long>> = _laps

    private var lastTime = 0L

    fun start() {
        if (_running.value) return
        _running.value = true
        lastTime = System.currentTimeMillis()

        viewModelScope.launch {
            while (_running.value) {
                delay(16)
                val now = System.currentTimeMillis()
                _elapsedMillis.value += now - lastTime
                lastTime = now
            }
        }
    }

    fun pause() {
        _running.value = false
    }

    fun lap() {
        _laps.value = _laps.value + _elapsedMillis.value
    }

    fun reset() {
        _running.value = false
        _elapsedMillis.value = 0L
        _laps.value = emptyList()
    }
}
