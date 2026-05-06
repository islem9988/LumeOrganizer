package com.lume.organizer.presentation.screens.pomodoro

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.R
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PomodoroUiState(
    val timeRemaining: Long = 25 * 60,
    val isRunning: Boolean = false,
    val sessionType: PomodoroSession = PomodoroSession.WORK,
    val completedSessions: Int = 0,
    val totalFocusTime: Long = 0,
    val showSettings: Boolean = false
)

sealed class PomodoroSession(@StringRes val labelRes: Int, val duration: Long) {
    object WORK : PomodoroSession(R.string.work, 25 * 60)
    object SHORT_BREAK : PomodoroSession(R.string.short_break, 5 * 60)
    object LONG_BREAK : PomodoroSession(R.string.long_break, 15 * 60)
}

@HiltViewModel
class PomodoroViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var sessionJob: kotlinx.coroutines.Job? = null

    fun startTimer() {
        if (_uiState.value.isRunning) return
        sessionJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRunning = true)
            while (isActive && _uiState.value.timeRemaining > 0) {
                delay(1000)
                _uiState.value = _uiState.value.copy(
                    timeRemaining = _uiState.value.timeRemaining - 1
                )
            }
            if (_uiState.value.timeRemaining <= 0) {
                completeSession()
            }
        }
    }

    fun pauseTimer() {
        sessionJob?.cancel()
        _uiState.value = _uiState.value.copy(isRunning = false)
    }

    fun resetTimer() {
        sessionJob?.cancel()
        _uiState.value = _uiState.value.copy(
            timeRemaining = _uiState.value.sessionType.duration,
            isRunning = false
        )
    }

    fun setSessionType(type: PomodoroSession) {
        pauseTimer()
        _uiState.value = _uiState.value.copy(
            sessionType = type,
            timeRemaining = type.duration
        )
    }

    private fun completeSession() {
        sessionJob?.cancel()
        val current = _uiState.value
        if (current.sessionType == PomodoroSession.WORK) {
            val newCompleted = current.completedSessions + 1
            val nextType = if (newCompleted % 4 == 0) {
                PomodoroSession.LONG_BREAK
            } else {
                PomodoroSession.SHORT_BREAK
            }
            _uiState.value = current.copy(
                isRunning = false,
                completedSessions = newCompleted,
                totalFocusTime = current.totalFocusTime + PomodoroSession.WORK.duration,
                sessionType = nextType,
                timeRemaining = nextType.duration
            )
        } else {
            _uiState.value = current.copy(
                isRunning = false,
                sessionType = PomodoroSession.WORK,
                timeRemaining = PomodoroSession.WORK.duration
            )
        }
    }

    fun formatTime(seconds: Long): String {
        val minutes = seconds / 60
        val secs = seconds % 60
        return String.format("%02d:%02d", minutes, secs)
    }

    override fun onCleared() {
        super.onCleared()
        sessionJob?.cancel()
    }
}
