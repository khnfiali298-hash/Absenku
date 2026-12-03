package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.absenKuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "absenku_preferences"
)

class AttendanceRepository(
    private val attendanceDao: AttendanceDao,
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(
        attendanceDao = AbsenKuDatabase.getInstance(context).attendanceDao(),
        dataStore = context.applicationContext.absenKuDataStore
    )

    val displayNameFlow: Flow<String> = dataStore.data.map { prefs ->
        prefs[KEY_USER_NAME]?.takeIf { it.isNotBlank() } ?: DEFAULT_USER_NAME
    }

    val attendanceRecordsFlow: Flow<List<AttendanceRecord>> =
        attendanceDao.observeAllRecords()

    suspend fun updateDisplayName(newName: String): Result<Unit> {
        return try {
            val trimmed = newName.trim()
            require(trimmed.length in 1..30) {
                "Nama pengguna harus antara 1 hingga 30 karakter."
            }
            dataStore.edit { prefs ->
                prefs[KEY_USER_NAME] = trimmed
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun recordCheckIn(record: AttendanceRecord): Result<Unit> {
        return try {
            attendanceDao.insertRecord(record)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAttendanceRecord(dateKey: String): Result<Unit> {
        return try {
            attendanceDao.deleteByDateKey(dateKey)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearAllAttendance(): Result<Unit> {
        return try {
            attendanceDao.clearAll()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private companion object {
        val KEY_USER_NAME = stringPreferencesKey("absenku_username_v1")
        const val DEFAULT_USER_NAME = "Karyawan"
    }
}
