package com.pillshuffle.meds.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pillshuffle.meds.data.AppDataState
import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.MedicationPeriod
import java.time.LocalDateTime

object MedicationAlarmScheduler {

    const val EXTRA_PERIOD = "extra_period"

    fun syncAllAlarms(context: Context, state: AppDataState) {
        MedicationNotificationHelper.ensureChannel(context)
        val now = LocalDateTime.now()
        MedicationPeriod.entries.forEach { period ->
            val meds = state.medicationsForPeriod(period)
            if (meds.isEmpty()) {
                cancelAlarm(context, period)
                MedicationNotificationHelper.cancelPeriodNotification(context, period)
            } else {
                val schedule = state.schedules[period] ?: return@forEach
                val completedToday = state.isPeriodFullyCompletedToday(period)
                if (completedToday) {
                    MedicationNotificationHelper.cancelPeriodNotification(context, period)
                }
                val nextTriggerMillis = TimeSlotValidator.computeNextReminderMillis(
                    schedule = schedule,
                    isCompletedToday = completedToday,
                    nowDateTime = now
                )
                scheduleAlarmAt(context, period, nextTriggerMillis)
            }
        }
    }

    fun scheduleAlarmAt(context: Context, period: MedicationPeriod, triggerAtMillis: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, period)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context, period: MedicationPeriod) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context, period))
    }

    private fun buildPendingIntent(context: Context, period: MedicationPeriod): PendingIntent {
        val intent = Intent(context, MedicationReminderReceiver::class.java).apply {
            action = "com.pillshuffle.meds.ACTION_REMIND_${period.name}"
            putExtra(EXTRA_PERIOD, period.name)
        }
        return PendingIntent.getBroadcast(
            context,
            2000 + period.ordinal,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
