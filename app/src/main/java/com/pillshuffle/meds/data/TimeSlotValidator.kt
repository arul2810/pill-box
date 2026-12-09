package com.pillshuffle.meds.data

import com.pillshuffle.meds.model.PeriodSchedule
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
     * Computes the next notification timestamp (epoch millis) for a period.
     *
     * Rules:
     * - If the period is already completed today -> schedule for tomorrow at (deadline - 1 hour).
     * - If not completed today and current time is before (deadline - 1 hour) -> schedule today at (deadline - 1 hour).
     * - If not completed today and current time is at or after (deadline - 1 hour):
     *   - Schedule the next 10-minute reminder today (aligned or +10 min from now) as long as it's still today.
     *   - If +10 min crosses midnight -> schedule tomorrow at (deadline - 1 hour).
     */
    fun computeNextReminderMillis(
        schedule: PeriodSchedule,
        isCompletedToday: Boolean,
        nowDateTime: LocalDateTime = LocalDateTime.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): Long {
        val today = nowDateTime.toLocalDate()
        val firstReminderToday = LocalDateTime.of(today, schedule.firstReminderTime)
        val firstReminderTomorrow = LocalDateTime.of(today.plusDays(1), schedule.firstReminderTime)

        val targetDateTime = when {
            isCompletedToday -> firstReminderTomorrow
            nowDateTime.isBefore(firstReminderToday) -> firstReminderToday
            else -> {
                val nextRepeat = nowDateTime.plusMinutes(REMINDER_REPEAT_MINUTES).withSecond(0).withNano(0)
                if (nextRepeat.toLocalDate() == today) {
                    nextRepeat
                } else {
                    firstReminderTomorrow
                }
            }
        }
        return targetDateTime.atZone(zoneId).toInstant().toEpochMilli()
    }

    /**
     * Returns whether a reminder fired right now should actually alert the user
     * (true only if period is incomplete today and current time is at/after 1 hour before deadline).
     */
    fun shouldNotifyNow(
        schedule: PeriodSchedule,
        isCompletedToday: Boolean,
        nowTime: LocalTime = LocalTime.now()
    ): Boolean {
        if (isCompletedToday) return false
        return !nowTime.isBefore(schedule.firstReminderTime)
    }

    fun todayIso(date: LocalDate = LocalDate.now()): String = date.toString()
}
