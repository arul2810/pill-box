package com.pillshuffle.meds.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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

object MedicationNotificationHelper {

    const val CHANNEL_ID = "pillshuffle_medication_reminders"
    const val EXTRA_OPEN_PERIOD = "extra_open_period"
    const val EXTRA_OPEN_FOOD_TIMING = "extra_open_food_timing"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Medication Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminds you 1 hour before each meal deadline and every 10 minutes until completed."
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 200, 350)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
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

    fun showReminderNotification(
        context: Context,
        period: MedicationPeriod,
        schedule: PeriodSchedule,
        pendingMeds: List<Medication>,
        isTest: Boolean = false
    ) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return

        val firstFoodTiming = pendingMeds.firstOrNull()?.foodTiming ?: FoodTiming.BEFORE_FOOD
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_PERIOD, period.name)
            putExtra(EXTRA_OPEN_FOOD_TIMING, firstFoodTiming.name)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            period.ordinal + 500,
            openIntent,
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

        val title = if (isTest) {
            "Test Reminder: ${period.displayName} Medications"
        } else {
            "Time for ${period.displayName} Medications"
        }
        val shortText = "${pendingMeds.size} medication(s) due ${schedule.formattedDeadline()}. Tap to start."
        val expandedText = buildString {
            append("Due ${schedule.formattedDeadline()} (${schedule.formattedWindow()}).\n")
            summaryLines.forEach { line ->
                append(line)
                append("\n")
            }
            append("Repeats every 10 minutes until you finish both check rounds.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_pill_notification)
            .setContentTitle(title)
            .setContentText(shortText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(0, "Take Medications Now", pendingIntent)
            .build()

        val notificationId = if (isTest) 9999 else 1000 + period.ordinal
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun cancelPeriodNotification(context: Context, period: MedicationPeriod) {
        NotificationManagerCompat.from(context).cancel(1000 + period.ordinal)
    }
}
