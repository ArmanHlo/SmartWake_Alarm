package com.smartwake.alarm.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AlarmEntity::class],
    version = 3, // ✅ Increased to 3 due to adding snoozeTime, snoozeLimit, and currentSnoozeCount to AlarmEntity
    exportSchema = false
)
abstract class AlarmDatabase : RoomDatabase() {

    abstract fun alarmDao(): AlarmDao

    companion object {

        @Volatile
        private var INSTANCE: AlarmDatabase? = null

        // app-wide safe context
        lateinit var appContext: Context
            private set

        fun getDatabase(context: Context): AlarmDatabase {

            appContext = context.applicationContext

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    appContext,
                    AlarmDatabase::class.java,
                    "alarm_db"
                )
                    // 🔥 wipes old schema automatically
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
