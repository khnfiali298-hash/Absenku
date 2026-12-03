package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey val dateKey: String,
    val dateFormatted: String,
    val timeFormatted: String,
    val monthKey: String,
    val timestampMillis: Long
)
