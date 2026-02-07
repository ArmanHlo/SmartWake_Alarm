package com.smartwake.alarm.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.lifecycle.AndroidViewModel
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.smartwake.alarm.TimerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val _totalSeconds = MutableStateFlow(60)
    val totalSeconds: StateFlow<Int> = _totalSeconds

    private val _remainingSeconds = MutableStateFlow(60)
    val remainingSeconds: StateFlow<Int> = _remainingSeconds

    private val _running = MutableStateFlow(false)
    val running: StateFlow<Boolean> = _running

    private val timerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val remainingMillis = intent?.getLongExtra(TimerService.TIME_EXTRA, 0L) ?: 0L
            _remainingSeconds.value = (remainingMillis / 1000).toInt()
            if (_remainingSeconds.value == 0) {
                _running.value = false
            }
        }
    }

    init {
        LocalBroadcastManager.getInstance(application).registerReceiver(
            timerReceiver,
            IntentFilter(TimerService.TIMER_UPDATE)
        )
    }

    fun start() {
        if (_running.value) return
        _running.value = true
        val intent = Intent(getApplication(), TimerService::class.java).apply {
            putExtra(TimerService.TIME_EXTRA, _remainingSeconds.value * 1000L)
        }
        getApplication<Application>().startService(intent)
    }

    fun pause() {
        _running.value = false
        getApplication<Application>().stopService(Intent(getApplication(), TimerService::class.java))
    }

    fun reset() {
        pause()
        _remainingSeconds.value = _totalSeconds.value
    }

    fun setTime(seconds: Int) {
        pause()
        _totalSeconds.value = seconds
        _remainingSeconds.value = seconds
    }

    override fun onCleared() {
        LocalBroadcastManager.getInstance(getApplication()).unregisterReceiver(timerReceiver)
        super.onCleared()
    }
}
