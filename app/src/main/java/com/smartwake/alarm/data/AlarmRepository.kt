package com.smartwake.alarm.data

import com.smartwake.alarm.alarm.AlarmScheduler
import kotlinx.coroutines.flow.Flow

class AlarmRepository(
    private val alarmDao: AlarmDao
) {

    fun getAllAlarms(): Flow<List<AlarmEntity>> =
        alarmDao.getAllAlarms()

    suspend fun getEnabledAlarms(): List<AlarmEntity> =
        alarmDao.getEnabledAlarms()

    suspend fun insert(alarm: AlarmEntity): Long {

        val id = alarmDao.insert(alarm)

        if (alarm.enabled) {
            val triggerTime =
                AlarmScheduler.calculateNextTriggerTime(
                    alarm.hour,
                    alarm.minute,
                    alarm.repeatDays
                )

            AlarmScheduler.schedule(
                context = AlarmDatabase.appContext,
                triggerAtMillis = triggerTime,
                alarmId = id.toInt()
            )
        }

        return id
    }

    suspend fun update(alarm: AlarmEntity) {

        alarmDao.update(alarm)

        if (alarm.enabled) {
            val triggerTime =
                AlarmScheduler.calculateNextTriggerTime(
                    alarm.hour,
                    alarm.minute,
                    alarm.repeatDays
                )

            AlarmScheduler.schedule(
                context = AlarmDatabase.appContext,
                triggerAtMillis = triggerTime,
                alarmId = alarm.id
            )
        } else {
            AlarmScheduler.cancel(
                context = AlarmDatabase.appContext,
                alarmId = alarm.id
            )
        }
    }

    suspend fun delete(alarm: AlarmEntity) {
        alarmDao.delete(alarm)
        AlarmScheduler.cancel(
            context = AlarmDatabase.appContext,
            alarmId = alarm.id
        )
    }
}
