package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.entity.UserSettings
import java.util.Calendar

enum class ReminderType(
    val id: Int,
    val title: String,
    val message: String
) {
    WORKOUT(1001, "Workout Reminder", "Time to hit your scheduled IronTrack training session."),
    MEAL(1002, "Nutrition Check-In", "Log your meals and macros to stay aligned with your daily target."),
    WATER(1003, "Hydration Reminder", "Drink a glass of water and log your hydration intake."),
    WEIGHT(1004, "Morning Weight Check", "Step on the scale and record today's body weight."),
    SLEEP(1005, "Sleep Schedule", "Wind down for recovery — aim for 7–9 hours of quality sleep.")
}

object ReminderScheduler {
    const val CHANNEL_ID = "irontrack_reminders"
    const val EXTRA_REMINDER_TYPE = "extra_reminder_type"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "IronTrack Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Optional local reminders for workouts, meals, hydration, weight, and sleep."
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun syncReminders(context: Context, settings: UserSettings) {
        scheduleOrCancel(context, ReminderType.WORKOUT, settings.workoutReminderEnabled, settings.workoutReminderHour, settings.workoutReminderMinute)
        scheduleOrCancel(context, ReminderType.MEAL, settings.mealReminderEnabled, settings.mealReminderHour, settings.mealReminderMinute)
        scheduleOrCancel(context, ReminderType.WATER, settings.waterReminderEnabled, settings.waterReminderHour, settings.waterReminderMinute)
        scheduleOrCancel(context, ReminderType.WEIGHT, settings.weightReminderEnabled, settings.weightReminderHour, settings.weightReminderMinute)
        scheduleOrCancel(context, ReminderType.SLEEP, settings.sleepReminderEnabled, settings.sleepReminderHour, settings.sleepReminderMinute)
    }

    private fun scheduleOrCancel(
        context: Context,
        type: ReminderType,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_REMINDER_TYPE, type.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            type.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }
}
