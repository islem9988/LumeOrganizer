package com.lume.organizer.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lume.organizer.R

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val title = inputData.getString(NotificationHelper.EXTRA_TITLE) ?: "Reminder"
        val message = inputData.getString(NotificationHelper.EXTRA_MESSAGE) ?: ""
        val type = inputData.getString(NotificationHelper.EXTRA_TYPE) ?: NotificationHelper.TYPE_TASK
        val id = inputData.getString(NotificationHelper.EXTRA_ID) ?: "0"

        val channelId = when (type) {
            NotificationHelper.TYPE_APPOINTMENT -> NotificationHelper.CHANNEL_APPOINTMENTS
            else -> NotificationHelper.CHANNEL_TASKS
        }

        val notificationId = when (type) {
            NotificationHelper.TYPE_APPOINTMENT -> 20000 + id.hashCode()
            else -> 10000 + id.hashCode()
        }

        val helper = NotificationHelper(applicationContext)
        helper.showNotification(title, message, channelId, notificationId)

        return Result.success()
    }
}
