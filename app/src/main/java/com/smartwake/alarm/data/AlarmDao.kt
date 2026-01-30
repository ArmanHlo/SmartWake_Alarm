package com.smartwake.alarm.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AlarmDao {

    /* ================= INSERT ================= */

    // Insert returns generated ID
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(alarm: AlarmEntity): Long

    /* ================= UPDATE ================= */

    @Update
    suspend fun update(alarm: AlarmEntity)

    /* ================= DELETE ================= */

    @Delete
    suspend fun delete(alarm: AlarmEntity)

    @Query("DELETE FROM alarms")
    suspend fun deleteAll()

    /* ================= QUERIES ================= */

    // Sorted like real clock app (next alarm order)
    @Query("""
        SELECT * FROM alarms
        ORDER BY enabled DESC, hour ASC, minute ASC
    """)
    fun getAllAlarms(): Flow<List<AlarmEntity>>

    // Used after reboot
    @Query("""
        SELECT * FROM alarms
        WHERE enabled = 1
    """)
    suspend fun getEnabledAlarms(): List<AlarmEntity>

    // Optional: fetch single alarm
    @Query("""
        SELECT * FROM alarms
        WHERE id = :id
    """)
    suspend fun getAlarmById(id: Int): AlarmEntity?
}
