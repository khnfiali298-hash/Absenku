package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records ORDER BY timestampMillis DESC")
    fun observeAllRecords(): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: AttendanceRecord)

    @Query("DELETE FROM attendance_records WHERE dateKey = :dateKey")
    suspend fun deleteByDateKey(dateKey: String)

    @Query("DELETE FROM attendance_records")
    suspend fun clearAll()
}
