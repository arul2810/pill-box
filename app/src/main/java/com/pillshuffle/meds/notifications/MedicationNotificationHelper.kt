package com.pillshuffle.meds.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pillshuffle.meds.MainActivity
import com.pillshuffle.meds.R
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode

object MedicationNotificationHelper {

    const val NOTIFICATION_CHANNEL_ID = "pillshuffle_medication_reminders"
    const val ALARM_CHANNEL_ID = "pillshuffle_medication_alarms"
    const val EXTRA_OPEN_PERIOD = "extra_open_period"
    const val EXTRA_OPEN_FOOD_TIMING = "extra_open_food_timing"

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val reminderChannel = NotificationChannel(
            NOTIFICATION_CHANNEL_ID,
            "Medication Notifications",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Gentle reminders 1 hour before each meal deadline and every 10 minutes until completed."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 200, 350)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(reminderChannel)

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val alarmAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val alarmChannel = NotificationChannel(
            ALARM_CHANNEL_ID,
            "Medication Loud Alarms",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Loud continuous alarm ringtone at your chosen medication alarm time."
            setSound(alarmSound, alarmAudioAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 600, 300, 600, 300, 600)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            setBypassDnd(true)
        }
        manager.createNotificationChannel(alarmChannel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showReminder(
        context: Context,
        period: MedicationPeriod,
        schedule: PeriodSchedule,
        pendingMeds: List<Medication>,
        reminderMode: ReminderMode,
        isTest: Boolean = false
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val firstFoodTiming = pendingMeds.firstOrNull()?.foodTiming ?: FoodTiming.BEFORE_FOOD
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_PERIOD, period.name)
            putExtra(EXTRA_OPEN_FOOD_TIMING, firstFoodTiming.name)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            period.ordinal + 500,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, MedicationReminderReceiver::class.java).apply {
            action = MedicationAlarmScheduler.ACTION_SNOOZE_ALARM
            putExtra(MedicationAlarmScheduler.EXTRA_PERIOD, period.name)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            period.ordinal + 700,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val beforeList = pendingMeds.filter { it.foodTiming == FoodTiming.BEFORE_FOOD }
        val afterList = pendingMeds.filter { it.foodTiming == FoodTiming.AFTER_FOOD }
        val summaryLines = buildList {
            if (beforeList.isNotEmpty()) {
                add("Before Food: " + beforeList.joinToString(", ") { "${it.name} (${it.formattedDosage})" })
            }
            if (afterList.isNotEmpty()) {
                add("After Food: " + afterList.joinToString(", ") { "${it.name} (${it.formattedDosage})" })
            }
        }

        val isAlarm = reminderMode == ReminderMode.ALARM
        val channelId = if (isAlarm) ALARM_CHANNEL_ID else NOTIFICATION_CHANNEL_ID

        val title = when {
            isTest && isAlarm -> "Test Alarm: ${period.displayName} Medications"
            isTest -> "Test Reminder: ${period.displayName} Medications"
            isAlarm -> "ALARM: Time for ${period.displayName} Medications"
            else -> "Time for ${period.displayName} Medications"
        }
        val shortText = if (isAlarm) {
            "${pendingMeds.size} medication(s) • Alarm set for ${schedule.formattedAlarmTime()}. Tap to stop & take."
        } else {
            "${pendingMeds.size} medication(s) due ${schedule.formattedDeadline()}. Tap to start."
        }
        val expandedText = buildString {
            if (isAlarm) {
                append("Medication alarm (${schedule.formattedAlarmTime()}) • ${schedule.formattedWindow()}.\n")
            } else {
                append("Due ${schedule.formattedDeadline()} (${schedule.formattedWindow()}).\n")
            }
            summaryLines.forEach { line ->
                append(line)
                append("\n")
            }
            append("Repeats every 10 minutes until you complete both check rounds.")
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_pill_notification)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(if (isAlarm) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, if (isAlarm) "Stop Alarm & Take" else "Take Medications Now", openPendingIntent)

        if (isAlarm) {
            builder.addAction(0, "Snooze 10 Min", snoozePendingIntent)
            builder.setOngoing(true)
        }

        val notification = builder.build()
        if (isAlarm) {
            // Ring continuously with the alarm ringtone until tapped, snoozed, or cleared
            notification.flags = notification.flags or Notification.FLAG_INSISTENT
        }

        val notificationId = if (isTest) 9999 else 1000 + period.ordinal
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun cancelPeriodNotification(context: Context, period: MedicationPeriod) {
        NotificationManagerCompat.from(context).cancel(1000 + period.ordinal)
    }

    fun cancelTestNotification(context: Context) {
        NotificationManagerCompat.from(context).cancel(9999)
    }
}
