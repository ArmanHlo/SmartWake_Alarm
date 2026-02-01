package com.smartwake.alarm.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TimerViewModel : ViewModel() {

    private var timerJob: Job? = null

    private val _totalSeconds = MutableStateFlow(60)
    val totalSeconds: StateFlow<Int> = _totalSeconds

    private val _remainingSeconds = MutableStateFlow(60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    fun start() {
        if (_running.value) return

        _running.value = true
        timerJob?.cancel()

        timerJob = viewModelScope.launch {
            while (_remainingSeconds.value > 0) {
                delay(1000)
                _remainingSeconds.value--
            }
            _running.value = false
        }
    }

    fun pause() {
        timerJob?.cancel()
        _running.value = false
    }

    fun reset() {
        timerJob?.cancel()
        _remainingSeconds.value = _totalSeconds.value
        _running.value = false
    }

    fun setTime(seconds: Int) {
        timerJob?.cancel()
        _totalSeconds.value = seconds
        _remainingSeconds.value = seconds
        _running.value = false
    }
}
