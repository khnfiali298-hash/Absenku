package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

object AttendanceDateUtils {
    private val hariId = listOf(
        "Minggu",
        "Senin",
        "Selasa",
        "Rabu",
        "Kamis",
        "Jumat",
        "Sabtu"
    )

    private val bulanId = listOf(
        "Januari",
        "Februari",
        "Maret",
        "April",
        "Mei",
        "Juni",
        "Juli",
        "Agustus",
        "September",
        "Oktober",
        "November",
        "Desember"
    )

    fun calendarFromMillis(millis: Long = System.currentTimeMillis()): Calendar {
        return Calendar.getInstance().apply { timeInMillis = millis }
    }

    fun getTodayKey(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun getMonthKey(calendar: Calendar = Calendar.getInstance()): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        return String.format(Locale.US, "%04d-%02d", year, month)
    }

    fun formatDateIndonesian(calendar: Calendar = Calendar.getInstance()): String {
        val dayOfWeekIndex = (calendar.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, hariId.lastIndex)
        val namaHari = hariId[dayOfWeekIndex]
        val tanggal = calendar.get(Calendar.DAY_OF_MONTH)
        val monthIndex = calendar.get(Calendar.MONTH).coerceIn(0, bulanId.lastIndex)
        val namaBulan = bulanId[monthIndex]
        val tahun = calendar.get(Calendar.YEAR)
        return "$namaHari, $tanggal $namaBulan $tahun"
    }

    fun formatTime(calendar: Calendar = Calendar.getInstance()): String {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)
        val second = calendar.get(Calendar.SECOND)
        return String.format(Locale.US, "%02d:%02d:%02d", hour, minute, second)
    }

    fun getTimezoneBadge(timeZone: TimeZone = TimeZone.getDefault()): String {
        val offsetHours = timeZone.rawOffset / (1000 * 60 * 60)
        return when {
            timeZone.id == "Asia/Jakarta" || timeZone.id == "Asia/Pontianak" || offsetHours == 7 -> "WIB"
            timeZone.id == "Asia/Makassar" || offsetHours == 8 -> "WITA"
            timeZone.id == "Asia/Jayapura" || offsetHours == 9 -> "WIT"
            else -> timeZone.getDisplayName(false, TimeZone.SHORT, Locale.US)
        }
    }
}
