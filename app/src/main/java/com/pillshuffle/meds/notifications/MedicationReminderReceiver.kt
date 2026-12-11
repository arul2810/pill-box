package com.pillshuffle.meds.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pillshuffle.meds.data.MedicationRepository
import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.MedicationPeriod
import java.time.LocalDateTime

class MedicationReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val periodName = intent.getStringExtra(MedicationAlarmScheduler.EXTRA_PERIOD) ?: return
        val period = runCatching { MedicationPeriod.valueOf(periodName) }.getOrNull() ?: return

        val repo = MedicationRepository.getInstance(context)
        repo.refreshFromDisk()
        val state = repo.state.value
        val schedule = state.schedules[period] ?: return

        // Handle Snooze 10 Min action from an Alarm notification
        if (intent.action == MedicationAlarmScheduler.ACTION_SNOOZE_ALARM) {
            MedicationNotificationHelper.cancelPeriodNotification(context, period)
            MedicationNotificationHelper.cancelTestNotification(context)
            val snoozeAtMillis = System.currentTimeMillis() + TimeSlotValidator.REMINDER_REPEAT_MINUTES * 60_000L
            MedicationAlarmScheduler.scheduleAlarmAt(context, period, snoozeAtMillis, state.reminderMode)
            return
        }

        val isCompletedToday = state.isPeriodFullyCompletedToday(period)
        val pendingMeds = state.pendingMedicationsForPeriodToday(period)
        val now = LocalDateTime.now()

        if (
            !isCompletedToday &&
            pendingMeds.isNotEmpty() &&
            TimeSlotValidator.shouldNotifyNow(schedule, false, state.reminderMode, now.toLocalTime())
        ) {
            MedicationNotificationHelper.showReminder(
                context = context,
                period = period,
                schedule = schedule,
                pendingMeds = pendingMeds,
                reminderMode = state.reminderMode
            )
        }

        val nextTriggerMillis = TimeSlotValidator.computeNextReminderMillis(
            schedule = schedule,
            isCompletedToday = isCompletedToday || pendingMeds.isEmpty(),
            reminderMode = state.reminderMode,
            nowDateTime = now
        )
        MedicationAlarmScheduler.scheduleAlarmAt(context, period, nextTriggerMillis, state.reminderMode)
    }
}
