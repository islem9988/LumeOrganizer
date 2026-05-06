package com.lume.organizer.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.*
import com.lume.organizer.MainActivity
import com.lume.organizer.R
import java.util.concurrent.TimeUnit

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_TASKS = "lume_tasks_v2"
        const val CHANNEL_APPOINTMENTS = "lume_appointments_v2"
        const val CHANNEL_REMINDERS = "lume_reminders_v2"

        const val WORK_TASK_PREFIX = "task_reminder_"
        const val WORK_APPT_PREFIX = "appt_reminder_"

        const val EXTRA_TITLE = "title"
        const val EXTRA_MESSAGE = "message"
        const val EXTRA_TYPE = "type"
        const val EXTRA_ID = "id"

        const val TYPE_TASK = "task"
        const val TYPE_APPOINTMENT = "appointment"
    }

    init { createChannels() }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)

            val taskChannel = NotificationChannel(
                CHANNEL_TASKS,
                "Task Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for your tasks"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 250, 250, 250)
            }

            val apptChannel = NotificationChannel(
                CHANNEL_APPOINTMENTS,
                "Appointment Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Reminders for your appointments"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 200, 300)
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "General Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General app reminders"
                enableLights(true)
                enableVibration(false)
            }

            manager.createNotificationChannels(listOf(taskChannel, apptChannel, reminderChannel))
        }
    }

    fun scheduleTaskReminder(taskId: String, taskTitle: String, dueTimeMillis: Long) {
        val workManager = WorkManager.getInstance(context)

        val delay10min = dueTimeMillis - System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(10)
        if (delay10min > 0) {
            val data10 = Data.Builder()
                .putString(EXTRA_TITLE, "Task Reminder")
                .putString(EXTRA_MESSAGE, "Due in 10 minutes: $taskTitle")
                .putString(EXTRA_TYPE, TYPE_TASK)
                .putString(EXTRA_ID, taskId)
                .build()

            val work10 = OneTimeWorkRequest.Builder(ReminderWorker::class.java)
                .setInputData(data10)
                .setInitialDelay(delay10min, TimeUnit.MILLISECONDS)
                .addTag("${WORK_TASK_PREFIX}${taskId}_10min")
                .build()

            workManager.enqueueUniqueWork(
                "${WORK_TASK_PREFIX}${taskId}_10min",
                ExistingWorkPolicy.REPLACE,
                work10
            )
        }
    }

    fun scheduleAppointmentReminder(appointmentId: String, title: String, dateTimeMillis: Long) {
        val workManager = WorkManager.getInstance(context)

        val delay2hrs = dateTimeMillis - System.currentTimeMillis() - TimeUnit.HOURS.toMillis(2)
        if (delay2hrs > 0) {
            val data2hrs = Data.Builder()
                .putString(EXTRA_TITLE, "Upcoming Appointment")
                .putString(EXTRA_MESSAGE, "In 2 hours: $title")
                .putString(EXTRA_TYPE, TYPE_APPOINTMENT)
                .putString(EXTRA_ID, appointmentId)
                .build()

            val work2hrs = OneTimeWorkRequest.Builder(ReminderWorker::class.java)
                .setInputData(data2hrs)
                .setInitialDelay(delay2hrs, TimeUnit.MILLISECONDS)
                .addTag("${WORK_APPT_PREFIX}${appointmentId}_2hrs")
                .build()

            workManager.enqueueUniqueWork(
                "${WORK_APPT_PREFIX}${appointmentId}_2hrs",
                ExistingWorkPolicy.REPLACE,
                work2hrs
            )
        }

        val delay20min = dateTimeMillis - System.currentTimeMillis() - TimeUnit.MINUTES.toMillis(20)
        if (delay20min > 0) {
            val data20min = Data.Builder()
                .putString(EXTRA_TITLE, "Appointment Soon")
                .putString(EXTRA_MESSAGE, "In 20 minutes: $title")
                .putString(EXTRA_TYPE, TYPE_APPOINTMENT)
                .putString(EXTRA_ID, appointmentId)
                .build()

            val work20min = OneTimeWorkRequest.Builder(ReminderWorker::class.java)
                .setInputData(data20min)
                .setInitialDelay(delay20min, TimeUnit.MILLISECONDS)
                .addTag("${WORK_APPT_PREFIX}${appointmentId}_20min")
                .build()

            workManager.enqueueUniqueWork(
                "${WORK_APPT_PREFIX}${appointmentId}_20min",
                ExistingWorkPolicy.REPLACE,
                work20min
            )
        }
    }

    fun cancelTaskReminder(taskId: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork("${WORK_TASK_PREFIX}${taskId}_10min")
    }

    fun cancelAppointmentReminder(appointmentId: String) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork("${WORK_APPT_PREFIX}${appointmentId}_2hrs")
        workManager.cancelUniqueWork("${WORK_APPT_PREFIX}${appointmentId}_20min")
    }

    fun showNotification(title: String, message: String, channelId: String, notificationId: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val iconRes = when (channelId) {
            CHANNEL_TASKS -> R.drawable.ic_notification_task
            CHANNEL_APPOINTMENTS -> R.drawable.ic_notification_appointment
            else -> R.drawable.ic_notification_reminder
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(iconRes)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setColor(context.getColor(R.color.notification_color))
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
