package com.lume.organizer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.lume.organizer.R

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val helper = NotificationHelper(context)

        when (intent.action) {
            "com.lume.organizer.TASK_REMINDER" -> {
                val taskTitle = intent.getStringExtra("taskTitle") ?: "Task Reminder"
                val taskId = intent.getStringExtra("taskId") ?: ""
                helper.showNotification(
                    title = "Task Reminder",
                    message = "Time to work on: $taskTitle",
                    channelId = NotificationHelper.CHANNEL_TASKS,
                    notificationId = 10000 + taskId.hashCode()
                )
            }
            "com.lume.organizer.APPT_REMINDER" -> {
                val apptTitle = intent.getStringExtra("apptTitle") ?: "Appointment Reminder"
                val apptTime = intent.getStringExtra("apptTime") ?: ""
                helper.showNotification(
                    title = "Appointment Reminder",
                    message = "Upcoming: $apptTitle at $apptTime",
                    channelId = NotificationHelper.CHANNEL_APPOINTMENTS,
                    notificationId = 20000 + apptTitle.hashCode()
                )
            }
            "android.intent.action.BOOT_COMPLETED" -> {
                schedulePendingReminders(context)
            }
            else -> {
                helper.showNotification(
                    title = "Lume Organizer",
                    message = "You have pending tasks to complete",
                    channelId = NotificationHelper.CHANNEL_REMINDERS,
                    notificationId = 30000
                )
            }
        }
    }

    private fun schedulePendingReminders(context: Context) {
        val workManager = WorkManager.getInstance(context)
        val request = OneTimeWorkRequest.Builder(ReminderWorker::class.java)
            .setInputData(workDataOf("type" to "boot_reschedule"))
            .build()
        workManager.enqueue(request)
    }
}
