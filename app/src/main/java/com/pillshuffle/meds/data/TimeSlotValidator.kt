package com.pillshuffle.meds.data

import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.TimeSlotCheckResult
import com.pillshuffle.meds.model.TimeSlotStatus
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object TimeSlotValidator {

    const val REMINDER_LEAD_MINUTES = 60L
    const val REMINDER_REPEAT_MINUTES = 10L

    /**
     * Checks whether [now] falls within [schedule]'s active window [startTime, endTime].
     */
    fun checkTimeSlot(
        schedule: PeriodSchedule,
        now: LocalTime = LocalTime.now()
    ): TimeSlotCheckResult {
        val status = when {
            now.isBefore(schedule.startTime) -> TimeSlotStatus.TOO_EARLY
            now.isAfter(schedule.endTime) -> TimeSlotStatus.TOO_LATE
            else -> TimeSlotStatus.WITHIN_SLOT
        }
        return TimeSlotCheckResult(
            status = status,
            schedule = schedule,
            currentTime = now
        )
    }

    /**
     * Computes the next reminder or alarm timestamp (epoch millis) for a period.
     *
     * Rules:
     * - Base start time is (deadline - 1 hour) for [ReminderMode.NOTIFICATION],
     *   or the user-defined [PeriodSchedule.alarmTime] for [ReminderMode.ALARM].
     * - If the period is already completed today -> schedule for tomorrow at base start time.
     * - If not completed today and current time is before base start time -> schedule today at base start time.
     * - If not completed today and current time is at or after base start time:
     *   - Schedule the next 10-minute follow-up today as long as it's still today.
     *   - If +10 min crosses midnight -> schedule tomorrow at base start time.
     */
    fun computeNextReminderMillis(
        schedule: PeriodSchedule,
        isCompletedToday: Boolean,
        reminderMode: ReminderMode = ReminderMode.NOTIFICATION,
        nowDateTime: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val today = nowDateTime.toLocalDate()
        val triggerTime = schedule.triggerStartTime(reminderMode)
        val firstTriggerToday = LocalDateTime.of(today, triggerTime)
        val firstTriggerTomorrow = LocalDateTime.of(today.plusDays(1), triggerTime)

        val targetDateTime = when {
            isCompletedToday -> firstTriggerTomorrow
            nowDateTime.isBefore(firstTriggerToday) -> firstTriggerToday
            else -> {
                val nextRepeat = nowDateTime.plusMinutes(REMINDER_REPEAT_MINUTES).withSecond(0).withNano(0)
                if (nextRepeat.toLocalDate() == today) {
                    nextRepeat
                } else {
                    firstTriggerTomorrow
                }
            }
        }
        return targetDateTime.atZone(zoneId).toInstant().toEpochMilli()
    }

    /**
     * Returns whether a reminder/alarm fired right now should alert the user.
     */
    fun shouldNotifyNow(
        schedule: PeriodSchedule,
        isCompletedToday: Boolean,
        reminderMode: ReminderMode = ReminderMode.NOTIFICATION,
        nowTime: LocalTime = LocalTime.now()
    ): Boolean {
        if (isCompletedToday) return false
        return !nowTime.isBefore(schedule.triggerStartTime(reminderMode))
    }

    fun todayIso(date: LocalDate = LocalDate.now()): String = date.toString()
}
