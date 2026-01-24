package com.smartwake.alarm.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartwake.alarm.data.AlarmDatabase
import com.smartwake.alarm.data.AlarmRepository

class AlarmViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(AlarmViewModel::class.java)) {

            // 🔥 This initializes AlarmDatabase.appContext
            val dao = AlarmDatabase
                .getDatabase(context.applicationContext)
                .alarmDao()

            val repository = AlarmRepository(dao)

            @Suppress("UNCHECKED_CAST")
            return AlarmViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
