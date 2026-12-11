package com.pillshuffle.meds.model

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

enum class ReminderMode(val displayName: String, val shortSummary: String) {
    NOTIFICATION(
        displayName = "Notifications",
        shortSummary = "Gentle alert 1 hr before deadline, then every 10 min"
    ),
    ALARM(
        displayName = "Loud Alarm",
        shortSummary = "Continuous alarm ringtone at your chosen time"
    )
}

enum class MedicationPeriod(
    val displayName: String,
    val mealLabel: String,
    val defaultStartHour: Int,
    val defaultStartMinute: Int,
    val defaultEndHour: Int,
    val defaultEndMinute: Int,
    val defaultAlarmHour: Int,
    val defaultAlarmMinute: Int
) {
    MORNING(
        displayName = "Morning",
        mealLabel = "Breakfast",
        defaultStartHour = 5,
        defaultStartMinute = 0,
        defaultEndHour = 10,
        defaultEndMinute = 30,
        defaultAlarmHour = 9,
        defaultAlarmMinute = 30
    ),
    AFTERNOON(
        displayName = "Afternoon",
        mealLabel = "Lunch",
        defaultStartHour = 10,
        defaultStartMinute = 30,
        defaultEndHour = 14,
        defaultEndMinute = 0,
        defaultAlarmHour = 13,
        defaultAlarmMinute = 0
    ),
    DINNER(
        displayName = "Dinner",
        mealLabel = "Dinner",
        defaultStartHour = 17,
        defaultStartMinute = 0,
        defaultEndHour = 22,
        defaultEndMinute = 0,
        defaultAlarmHour = 21,
        defaultAlarmMinute = 0
    )
}

enum class FoodTiming(val displayName: String, val shortLabel: String) {
    BEFORE_FOOD("Before Food", "Before Food"),
    AFTER_FOOD("After Food", "After Food")
}

data class Medication(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val dosageMg: String,
    val period: MedicationPeriod,
    val foodTiming: FoodTiming,
    val note: String = "",
    val colorIndex: Int = 0
) {
    val formattedDosage: String
        get() {
            val trimmed = dosageMg.trim()
            return if (trimmed.lowercase(Locale.US).endsWith("mg")) {
                trimmed
            } else {
                "$trimmed mg"
            }
        }
}

data class PeriodSchedule(
    val period: MedicationPeriod,
    val startHour: Int = period.defaultStartHour,
    val startMinute: Int = period.defaultStartMinute,
    val endHour: Int = period.defaultEndHour,
    val endMinute: Int = period.defaultEndMinute,
    val alarmHour: Int = period.defaultAlarmHour,
    val alarmMinute: Int = period.defaultAlarmMinute
) {
    val startTime: LocalTime get() = LocalTime.of(startHour.coerceIn(0, 23), startMinute.coerceIn(0, 59))
    val endTime: LocalTime get() = LocalTime.of(endHour.coerceIn(0, 23), endMinute.coerceIn(0, 59))
    val alarmTime: LocalTime get() = LocalTime.of(alarmHour.coerceIn(0, 23), alarmMinute.coerceIn(0, 59))

    val firstReminderTime: LocalTime
        get() {
            val endTotalMinutes = endHour * 60 + endMinute
            val reminderMinutes = (endTotalMinutes - 60).coerceAtLeast(0)
            return LocalTime.of(reminderMinutes / 60, reminderMinutes % 60)
        }

    fun triggerStartTime(mode: ReminderMode): LocalTime = when (mode) {
        ReminderMode.NOTIFICATION -> firstReminderTime
        ReminderMode.ALARM -> alarmTime
    }

    fun formattedDeadline(): String = "Before ${formatTime12h(endTime)}"
    fun formattedWindow(): String = "${formatTime12h(startTime)} – ${formatTime12h(endTime)}"
    fun formattedFirstReminder(): String = formatTime12h(firstReminderTime)
    fun formattedAlarmTime(): String = formatTime12h(alarmTime)
}

data class CompletionRecord(
    val dateIso: String,
    val period: MedicationPeriod,
    val foodTiming: FoodTiming,
    val completedAtLabel: String
) {
    val key: String get() = completionKey(dateIso, period, foodTiming)

    companion object {
        fun completionKey(dateIso: String, period: MedicationPeriod, foodTiming: FoodTiming): String =
            "${dateIso}_${period.name}_${foodTiming.name}"
    }
}

enum class TimeSlotStatus {
    WITHIN_SLOT,
    TOO_EARLY,
    TOO_LATE
}

data class TimeSlotCheckResult(
    val status: TimeSlotStatus,
    val schedule: PeriodSchedule,
    val currentTime: LocalTime
) {
    val isAllowed: Boolean get() = status == TimeSlotStatus.WITHIN_SLOT
}

private val TIME_12H_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

fun formatTime12h(time: LocalTime): String = time.format(TIME_12H_FORMATTER)
