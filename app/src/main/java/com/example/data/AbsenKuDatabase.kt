package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AttendanceRecord::class], version = 1, exportSchema = false)
abstract class AbsenKuDatabase : RoomDatabase() {
    abstract fun attendanceDao(): AttendanceDao

    companion object {
        @Volatile
        private var instance: AbsenKuDatabase? = null

        fun getInstance(context: Context): AbsenKuDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AbsenKuDatabase::class.java,
                    "absenku.db"
                ).build().also { instance = it }
            }
        }
    }
}
