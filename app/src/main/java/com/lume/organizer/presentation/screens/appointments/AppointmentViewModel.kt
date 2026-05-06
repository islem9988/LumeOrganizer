package com.lume.organizer.presentation.screens.appointments

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lume.organizer.data.local.entity.AppointmentEntity
import com.lume.organizer.data.repository.AppointmentRepository
import com.lume.organizer.notification.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppointmentUiState(
    val appointments: List<AppointmentEntity> = emptyList(),
    val isLoading: Boolean = false,
    val showAddEditDialog: Boolean = false,
    val selectedAppointment: AppointmentEntity? = null,
    val showDeleteConfirmation: Boolean = false
)

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val repository: AppointmentRepository,
    private val app: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentUiState())
    val uiState: StateFlow<AppointmentUiState> = _uiState.asStateFlow()
    private val notificationHelper = NotificationHelper(app.applicationContext)

    init {
        repository.allAppointments.onEach { appointments ->
            _uiState.value = _uiState.value.copy(
                appointments = appointments.sortedWith(
                    compareBy({ it.date }, { it.time })
                )
            )
        }.launchIn(viewModelScope)
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditDialog = true,
            selectedAppointment = null
        )
    }

    fun showEditDialog(appointment: AppointmentEntity) {
        _uiState.value = _uiState.value.copy(
            showAddEditDialog = true,
            selectedAppointment = appointment
        )
    }

    fun dismissDialog() {
        _uiState.value = _uiState.value.copy(
            showAddEditDialog = false,
            selectedAppointment = null
        )
    }

    fun addAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.insertAppointment(appointment)
            if (appointment.reminderEnabled) {
                notificationHelper.scheduleAppointmentReminder(
                    appointment.id,
                    appointment.title,
                    appointment.date + parseTimeToMillis(appointment.time)
                )
            }
        }
    }

    fun updateAppointment(appointment: AppointmentEntity) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(updatedAt = System.currentTimeMillis()))
            notificationHelper.cancelAppointmentReminder(appointment.id)
            if (appointment.reminderEnabled) {
                notificationHelper.scheduleAppointmentReminder(
                    appointment.id,
                    appointment.title,
                    appointment.date + parseTimeToMillis(appointment.time)
                )
            }
        }
    }

    fun deleteAppointment(appointment: AppointmentEntity) {
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = true,
            selectedAppointment = appointment
        )
    }

    fun confirmDelete() {
        viewModelScope.launch {
            _uiState.value.selectedAppointment?.let {
                repository.deleteAppointment(it)
                notificationHelper.cancelAppointmentReminder(it.id)
            }
            _uiState.value = _uiState.value.copy(
                showDeleteConfirmation = false,
                selectedAppointment = null
            )
        }
    }

    fun dismissDeleteConfirmation() {
        _uiState.value = _uiState.value.copy(
            showDeleteConfirmation = false,
            selectedAppointment = null
        )
    }

    private fun parseTimeToMillis(time: String): Long {
        val parts = time.split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull() ?: 12
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return (hour * 60 * 60 * 1000L) + (minute * 60 * 1000L)
    }
}
