package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceDateUtils
import com.example.data.AttendanceRecord
import com.example.data.AttendanceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class ToastKind {
    SUCCESS,
    INFO,
    ERROR
}

data class ToastFeedback(
    val message: String,
    val kind: ToastKind
)

class AbsenKuViewModel(
    private val repository: AttendanceRepository
) : ViewModel() {

    val currentTimeMillis: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = System.currentTimeMillis()
    )

    val displayNameState: StateFlow<String> = repository.displayNameFlow
        .catch { error ->
            if (error is CancellationException) throw error
            emit("Karyawan")
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = "Karyawan"
        )

    val recordsState: StateFlow<UiState<List<AttendanceRecord>>> =
        repository.attendanceRecordsFlow
            .map<List<AttendanceRecord>, UiState<List<AttendanceRecord>>> { records ->
                UiState.Success(records)
            }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.message ?: "Gagal memuat riwayat absensi."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _isMutating = MutableStateFlow(false)
    val isMutating: StateFlow<Boolean> = _isMutating.asStateFlow()

    private val _toastEvent = MutableSharedFlow<ToastFeedback>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<ToastFeedback> = _toastEvent.asSharedFlow()

    fun checkInToday() {
        if (_isMutating.value) return
        val nowMillis = System.currentTimeMillis()
        val calendar = AttendanceDateUtils.calendarFromMillis(nowMillis)
        val dateKey = AttendanceDateUtils.getTodayKey(calendar)
        val dateFormatted = AttendanceDateUtils.formatDateIndonesian(calendar)
        val timeFormatted = AttendanceDateUtils.formatTime(calendar)
        val monthKey = AttendanceDateUtils.getMonthKey(calendar)
        val tzBadge = AttendanceDateUtils.getTimezoneBadge()

        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.recordCheckIn(
                AttendanceRecord(
                    dateKey = dateKey,
                    dateFormatted = dateFormatted,
                    timeFormatted = timeFormatted,
                    monthKey = monthKey,
                    timestampMillis = nowMillis
                )
            )
            _isMutating.value = false
            result.onSuccess {
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = "Berangkat kerja dicatat pukul $timeFormatted $tzBadge",
                        kind = ToastKind.SUCCESS
                    )
                )
            }.onFailure { error ->
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = error.localizedMessage ?: "Gagal mencatat absensi.",
                        kind = ToastKind.ERROR
                    )
                )
            }
        }
    }

    fun cancelTodayCheckIn(dateKey: String) {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.deleteAttendanceRecord(dateKey)
            _isMutating.value = false
            result.onSuccess {
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = "Absensi hari ini dibatalkan.",
                        kind = ToastKind.INFO
                    )
                )
            }.onFailure { error ->
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = error.localizedMessage ?: "Gagal membatalkan absensi.",
                        kind = ToastKind.ERROR
                    )
                )
            }
        }
    }

    fun clearHistory() {
        if (_isMutating.value) return
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.clearAllAttendance()
            _isMutating.value = false
            result.onSuccess {
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = "Seluruh riwayat absensi telah dihapus.",
                        kind = ToastKind.INFO
                    )
                )
            }.onFailure { error ->
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = error.localizedMessage ?: "Gagal menghapus riwayat.",
                        kind = ToastKind.ERROR
                    )
                )
            }
        }
    }

    fun updateDisplayName(rawName: String) {
        if (_isMutating.value) return
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) {
            _toastEvent.tryEmit(
                ToastFeedback(
                    message = "Nama tidak boleh kosong.",
                    kind = ToastKind.ERROR
                )
            )
            return
        }
        viewModelScope.launch {
            _isMutating.value = true
            val result = repository.updateDisplayName(trimmed)
            _isMutating.value = false
            result.onSuccess {
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = "Nama pengguna diperbarui.",
                        kind = ToastKind.SUCCESS
                    )
                )
            }.onFailure { error ->
                _toastEvent.tryEmit(
                    ToastFeedback(
                        message = error.localizedMessage ?: "Gagal menyimpan nama.",
                        kind = ToastKind.ERROR
                    )
                )
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
