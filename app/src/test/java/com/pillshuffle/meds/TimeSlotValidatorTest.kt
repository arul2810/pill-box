package com.pillshuffle.meds

import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.TimeSlotStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

class TimeSlotValidatorTest {

    private val zone: ZoneId = ZoneId.of("UTC")

    @Test
    fun defaultDeadlinesMatchRequirements() {
        val morning = PeriodSchedule(MedicationPeriod.MORNING)
        val afternoon = PeriodSchedule(MedicationPeriod.AFTERNOON)
        val dinner = PeriodSchedule(MedicationPeriod.DINNER)

        assertEquals(LocalTime.of(10, 30), morning.endTime)
        assertEquals(LocalTime.of(14, 0), afternoon.endTime)
        assertEquals(LocalTime.of(22, 0), dinner.endTime)

        // First reminders are 1 hour before each deadline
        assertEquals(LocalTime.of(9, 30), morning.firstReminderTime)
        assertEquals(LocalTime.of(13, 0), afternoon.firstReminderTime)
        assertEquals(LocalTime.of(21, 0), dinner.firstReminderTime)
    }

    @Test
    fun timeSlotValidationDistinguishesEarlyActiveAndLate() {
        val morning = PeriodSchedule(MedicationPeriod.MORNING) // 05:00 - 10:30

        val early = TimeSlotValidator.checkTimeSlot(morning, LocalTime.of(4, 30))
        assertEquals(TimeSlotStatus.TOO_EARLY, early.status)
        assertFalse(early.isAllowed)

        val active = TimeSlotValidator.checkTimeSlot(morning, LocalTime.of(8, 15))
        assertEquals(TimeSlotStatus.WITHIN_SLOT, active.status)
        assertTrue(active.isAllowed)

        val exactCutoff = TimeSlotValidator.checkTimeSlot(morning, LocalTime.of(10, 30))
        assertEquals(TimeSlotStatus.WITHIN_SLOT, exactCutoff.status)
        assertTrue(exactCutoff.isAllowed)

        val late = TimeSlotValidator.checkTimeSlot(morning, LocalTime.of(11, 0))
        assertEquals(TimeSlotStatus.TOO_LATE, late.status)
        assertFalse(late.isAllowed)
    }

    @Test
    fun reminderStartsOneHourBeforeAndRepeatsEveryTenMinutesUntilDone() {
        val morning = PeriodSchedule(MedicationPeriod.MORNING) // deadline 10:30 -> first reminder 09:30
        val today = LocalDate.of(2026, 12, 9)

        // At 08:00, next reminder should be 09:30 today (1 hour before 10:30)
        val beforeFirst = TimeSlotValidator.computeNextReminderMillis(
            schedule = morning,
            isCompletedToday = false,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(8, 0)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today, LocalTime.of(9, 30)),
            Instant.ofEpochMilli(beforeFirst).atZone(zone).toLocalDateTime()
        )

        // At 09:30 when NOT completed, next reminder should be +10 minutes (09:40)
        val firstFired = TimeSlotValidator.computeNextReminderMillis(
            schedule = morning,
            isCompletedToday = false,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(9, 30)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today, LocalTime.of(9, 40)),
            Instant.ofEpochMilli(firstFired).atZone(zone).toLocalDateTime()
        )

        // Once completed today, next reminder jumps to tomorrow 09:30
        val completed = TimeSlotValidator.computeNextReminderMillis(
            schedule = morning,
            isCompletedToday = true,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(9, 35)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today.plusDays(1), LocalTime.of(9, 30)),
            Instant.ofEpochMilli(completed).atZone(zone).toLocalDateTime()
        )
    }

    @Test
    fun alarmModeUsesUserDefinedAlarmTimeAndRepeatsEveryTenMinutes() {
        val customMorning = PeriodSchedule(
            period = MedicationPeriod.MORNING,
            alarmHour = 8,
            alarmMinute = 15
        )
        val today = LocalDate.of(2026, 12, 11)

        // Before 8:15 AM -> schedules today at user-defined 8:15 AM
        val beforeAlarm = TimeSlotValidator.computeNextReminderMillis(
            schedule = customMorning,
            isCompletedToday = false,
            reminderMode = ReminderMode.ALARM,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(7, 30)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today, LocalTime.of(8, 15)),
            Instant.ofEpochMilli(beforeAlarm).atZone(zone).toLocalDateTime()
        )
        assertFalse(TimeSlotValidator.shouldNotifyNow(customMorning, false, ReminderMode.ALARM, LocalTime.of(8, 0)))

        // At 8:15 AM -> fires and schedules next repeat at 8:25 AM
        assertTrue(TimeSlotValidator.shouldNotifyNow(customMorning, false, ReminderMode.ALARM, LocalTime.of(8, 15)))
        val repeatAlarm = TimeSlotValidator.computeNextReminderMillis(
            schedule = customMorning,
            isCompletedToday = false,
            reminderMode = ReminderMode.ALARM,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(8, 15)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today, LocalTime.of(8, 25)),
            Instant.ofEpochMilli(repeatAlarm).atZone(zone).toLocalDateTime()
        )

        // Completed today -> schedules tomorrow at 8:15 AM
        val tomorrowAlarm = TimeSlotValidator.computeNextReminderMillis(
            schedule = customMorning,
            isCompletedToday = true,
            reminderMode = ReminderMode.ALARM,
            nowDateTime = LocalDateTime.of(today, LocalTime.of(8, 20)),
            zoneId = zone
        )
        assertEquals(
            LocalDateTime.of(today.plusDays(1), LocalTime.of(8, 15)),
            Instant.ofEpochMilli(tomorrowAlarm).atZone(zone).toLocalDateTime()
        )
    }

    @Test
    fun dosageFormattingAppendsMgCleanly() {
        val med1 = Medication(name = "Metformin", dosageMg = "500", period = MedicationPeriod.MORNING, foodTiming = FoodTiming.AFTER_FOOD)
        val med2 = Medication(name = "Aspirin", dosageMg = "75 mg", period = MedicationPeriod.AFTERNOON, foodTiming = FoodTiming.AFTER_FOOD)
        assertEquals("500 mg", med1.formattedDosage)
        assertEquals("75 mg", med2.formattedDosage)
    }
}
