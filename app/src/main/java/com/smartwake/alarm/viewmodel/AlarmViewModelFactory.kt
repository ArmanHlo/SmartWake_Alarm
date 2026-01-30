package com.smartwake.alarm.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.smartwake.alarm.data.AlarmDatabase
import com.smartwake.alarm.data.AlarmRepository

class AlarmViewModelFactory(
    context: Context
) : ViewModelProvider.Factory {

    // Always hold application context only
    private val appContext = context.applicationContext

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(AlarmViewModel::class.java)) {

            // Initialize database singleton
            val database = AlarmDatabase.getDatabase(appContext)

            val repository = AlarmRepository(
                alarmDao = database.alarmDao()
            )

            @Suppress("UNCHECKED_CAST")
            return AlarmViewModel(repository) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
