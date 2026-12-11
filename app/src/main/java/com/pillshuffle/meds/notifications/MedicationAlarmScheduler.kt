package com.pillshuffle.meds.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.pillshuffle.meds.MainActivity
import com.pillshuffle.meds.data.AppDataState
import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.ReminderMode
import java.time.LocalDateTime

object MedicationAlarmScheduler {

    const val EXTRA_PERIOD = "extra_period"
    const val ACTION_SNOOZE_ALARM = "com.pillshuffle.meds.ACTION_SNOOZE_ALARM"

    fun syncAllAlarms(context: Context, state: AppDataState) {
        MedicationNotificationHelper.ensureChannels(context)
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
                    reminderMode = state.reminderMode,
                    nowDateTime = now
                )
                scheduleAlarmAt(context, period, nextTriggerMillis, state.reminderMode)
            }
        }
    }

    fun scheduleAlarmAt(
        context: Context,
        period: MedicationPeriod,
        triggerAtMillis: Long,
        reminderMode: ReminderMode
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, period)
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canExact) {
            if (reminderMode == ReminderMode.ALARM) {
                val showIntent = PendingIntent.getActivity(
                    context,
                    period.ordinal + 900,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                    pendingIntent
                )
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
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
