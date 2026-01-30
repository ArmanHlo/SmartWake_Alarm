package com.smartwake.alarm.data

import com.smartwake.alarm.alarm.AlarmScheduler
import com.smartwake.alarm.AlarmChallages.MissionType
import kotlinx.coroutines.flow.Flow

class AlarmRepository(
    private val alarmDao: AlarmDao
) {

    /* ============================================================
       READ
       ============================================================ */

    fun getAllAlarms(): Flow<List<AlarmEntity>> =
        alarmDao.getAllAlarms()

    suspend fun getEnabledAlarms(): List<AlarmEntity> =
        alarmDao.getEnabledAlarms()

    /* ============================================================
       INSERT
       ============================================================ */

    suspend fun insert(alarm: AlarmEntity): Long {

        val id = alarmDao.insert(alarm)
        val newAlarm = alarm.copy(id = id.toInt())

        scheduleIfEnabled(newAlarm)

        return id
    }

    /* ============================================================
       UPDATE
       ============================================================ */

    suspend fun update(alarm: AlarmEntity) {

        alarmDao.update(alarm)

        if (alarm.enabled) {
            scheduleIfEnabled(alarm)
        } else {
            cancelAlarm(alarm.id)
        }
    }

    /* ============================================================
       DELETE ONE
       ============================================================ */

    suspend fun delete(alarm: AlarmEntity) {

        alarmDao.delete(alarm)
        cancelAlarm(alarm.id)
    }

    /* ============================================================
       DELETE ALL
       ============================================================ */

    suspend fun deleteAll() {

        val enabledAlarms = alarmDao.getEnabledAlarms()

        enabledAlarms.forEach {
            cancelAlarm(it.id)
        }

        alarmDao.deleteAll()
    }

    /* ============================================================
       INTERNAL HELPERS
       ============================================================ */

    private fun scheduleIfEnabled(alarm: AlarmEntity) {

        val triggerTime =
            AlarmScheduler.calculateNextTriggerTime(
                alarm.hour,
                alarm.minute,
                alarm.repeatDays
            )

        val mission = parseMission(alarm.mission)

        AlarmScheduler.schedule(
            context = AlarmDatabase.appContext,
            triggerAtMillis = triggerTime,
            alarmId = alarm.id,
            mission = mission
        )
    }

    private fun cancelAlarm(id: Int) {
        AlarmScheduler.cancel(
            context = AlarmDatabase.appContext,
            alarmId = id
        )
    }

    /* ============================================================
       SAFE ENUM PARSER
       ============================================================ */

    private fun parseMission(value: String): MissionType =
        runCatching { MissionType.valueOf(value) }
            .getOrDefault(MissionType.MATH)
}
