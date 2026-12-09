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

        val isCompletedToday = state.isPeriodFullyCompletedToday(period)
        val pendingMeds = state.pendingMedicationsForPeriodToday(period)
        val now = LocalDateTime.now()

        if (!isCompletedToday && pendingMeds.isNotEmpty() && TimeSlotValidator.shouldNotifyNow(schedule, false, now.toLocalTime())) {
            MedicationNotificationHelper.showReminderNotification(
                context = context,
                period = period,
                schedule = schedule,
                pendingMeds = pendingMeds
            )
        }

        // Schedule next trigger: +10 minutes if still incomplete today, or tomorrow's 1-hour-before reminder if done.
        val nextTriggerMillis = TimeSlotValidator.computeNextReminderMillis(
            schedule = schedule,
            isCompletedToday = isCompletedToday || pendingMeds.isEmpty(),
            nowDateTime = now
        )
        MedicationAlarmScheduler.scheduleAlarmAt(context, period, nextTriggerMillis)
    }
}
