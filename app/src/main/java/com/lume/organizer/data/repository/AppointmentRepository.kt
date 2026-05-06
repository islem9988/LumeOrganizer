package com.lume.organizer.data.repository

import com.lume.organizer.data.local.dao.AppointmentDao
import com.lume.organizer.data.local.entity.AppointmentEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AppointmentRepository @Inject constructor(private val dao: AppointmentDao) {

    val allAppointments: Flow<List<AppointmentEntity>> = dao.getAllAppointments()

    fun getAppointmentsByDate(date: Long): Flow<List<AppointmentEntity>> =
        dao.getAppointmentsByDate(date)

    fun getAppointmentsByDateRange(start: Long, end: Long): Flow<List<AppointmentEntity>> =
        dao.getAppointmentsByDateRange(start, end)

    fun searchAppointments(query: String): Flow<List<AppointmentEntity>> =
        dao.searchAppointments(query)

    suspend fun insertAppointment(appointment: AppointmentEntity): Long =
        dao.insertAppointment(appointment)

    suspend fun updateAppointment(appointment: AppointmentEntity) =
        dao.updateAppointment(appointment)

    suspend fun deleteAppointment(appointment: AppointmentEntity) =
        dao.deleteAppointment(appointment)

    suspend fun deleteAppointmentById(id: String) =
        dao.deleteAppointmentById(id)
}
