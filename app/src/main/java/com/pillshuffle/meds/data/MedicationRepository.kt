package com.pillshuffle.meds.data

import android.content.Context
import com.pillshuffle.meds.model.CompletionRecord
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.formatTime12h
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.LocalTime
import java.util.UUID

data class AppDataState(
    val medications: List<Medication> = emptyList(),
    val schedules: Map<MedicationPeriod, PeriodSchedule> = defaultSchedules(),
    val completions: Map<String, CompletionRecord> = emptyMap(),
    val reminderMode: ReminderMode = ReminderMode.NOTIFICATION,
    val hasChosenReminderPreference: Boolean = false
) {
    fun medicationsFor(period: MedicationPeriod, foodTiming: FoodTiming): List<Medication> =
        medications.filter { it.period == period && it.foodTiming == foodTiming }

    fun medicationsForPeriod(period: MedicationPeriod): List<Medication> =
        medications.filter { it.period == period }

    fun completionFor(
        period: MedicationPeriod,
        foodTiming: FoodTiming,
        dateIso: String = LocalDate.now().toString()
    ): CompletionRecord? = completions[CompletionRecord.completionKey(dateIso, period, foodTiming)]

    fun isSlotCompletedToday(
        period: MedicationPeriod,
        foodTiming: FoodTiming,
        dateIso: String = LocalDate.now().toString()
    ): Boolean = completionFor(period, foodTiming, dateIso) != null

    /**
     * A period is considered fully completed for today once every food slot (Before / After Food)
     * that actually has scheduled medications is completed.
     */
    fun isPeriodFullyCompletedToday(
        period: MedicationPeriod,
        dateIso: String = LocalDate.now().toString()
    ): Boolean {
        val beforeMeds = medicationsFor(period, FoodTiming.BEFORE_FOOD)
        val afterMeds = medicationsFor(period, FoodTiming.AFTER_FOOD)
        if (beforeMeds.isEmpty() && afterMeds.isEmpty()) return true
        val beforeDone = beforeMeds.isEmpty() || isSlotCompletedToday(period, FoodTiming.BEFORE_FOOD, dateIso)
        val afterDone = afterMeds.isEmpty() || isSlotCompletedToday(period, FoodTiming.AFTER_FOOD, dateIso)
        return beforeDone && afterDone
    }

    fun pendingMedicationsForPeriodToday(
        period: MedicationPeriod,
        dateIso: String = LocalDate.now().toString()
    ): List<Medication> {
        val pending = mutableListOf<Medication>()
        if (!isSlotCompletedToday(period, FoodTiming.BEFORE_FOOD, dateIso)) {
            pending.addAll(medicationsFor(period, FoodTiming.BEFORE_FOOD))
        }
        if (!isSlotCompletedToday(period, FoodTiming.AFTER_FOOD, dateIso)) {
            pending.addAll(medicationsFor(period, FoodTiming.AFTER_FOOD))
        }
        return pending
    }

    companion object {
        fun defaultSchedules(): Map<MedicationPeriod, PeriodSchedule> = mapOf(
            MedicationPeriod.MORNING to PeriodSchedule(MedicationPeriod.MORNING),
            MedicationPeriod.AFTERNOON to PeriodSchedule(MedicationPeriod.AFTERNOON),
            MedicationPeriod.DINNER to PeriodSchedule(MedicationPeriod.DINNER)
        )
    }
}

class MedicationRepository private constructor(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadState())
    val state: StateFlow<AppDataState> = _state.asStateFlow()

    fun refreshFromDisk() {
        _state.value = loadState()
    }

    fun upsertMedication(medication: Medication) {
        val current = _state.value
        val existingIdx = current.medications.indexOfFirst { it.id == medication.id }
        val updated = if (existingIdx >= 0) {
            current.medications.toMutableList().apply { set(existingIdx, medication) }
        } else {
            val nextColor = current.medications.size % 5
            current.medications + medication.copy(colorIndex = nextColor)
        }
        saveAndEmit(current.copy(medications = updated))
    }

    fun deleteMedication(medicationId: String) {
        val current = _state.value
        val updated = current.medications.filterNot { it.id == medicationId }
        saveAndEmit(current.copy(medications = updated))
    }

    fun updateSchedule(schedule: PeriodSchedule) {
        val current = _state.value
        val updated = current.schedules.toMutableMap().apply {
            put(schedule.period, schedule)
        }
        saveAndEmit(current.copy(schedules = updated))
    }

    fun updateReminderPreference(
        mode: ReminderMode,
        updatedSchedules: Map<MedicationPeriod, PeriodSchedule>? = null
    ) {
        val current = _state.value
        saveAndEmit(
            current.copy(
                reminderMode = mode,
                schedules = updatedSchedules ?: current.schedules,
                hasChosenReminderPreference = true
            )
        )
    }

    fun resetSchedulesToDefault() {
        val current = _state.value
        saveAndEmit(current.copy(schedules = AppDataState.defaultSchedules()))
    }

    fun markCompletedToday(
        period: MedicationPeriod,
        foodTiming: FoodTiming,
        dateIso: String = LocalDate.now().toString(),
        nowTime: LocalTime = LocalTime.now()
    ) {
        val current = _state.value
        val record = CompletionRecord(
            dateIso = dateIso,
            period = period,
            foodTiming = foodTiming,
            completedAtLabel = formatTime12h(nowTime)
        )
        val updated = current.completions.toMutableMap().apply {
            put(record.key, record)
        }
        saveAndEmit(current.copy(completions = updated))
    }

    fun clearCompletionToday(
        period: MedicationPeriod,
        foodTiming: FoodTiming,
        dateIso: String = LocalDate.now().toString()
    ) {
        val current = _state.value
        val key = CompletionRecord.completionKey(dateIso, period, foodTiming)
        val updated = current.completions.toMutableMap().apply { remove(key) }
        saveAndEmit(current.copy(completions = updated))
    }

    private fun saveAndEmit(newState: AppDataState) {
        persistState(newState)
        _state.value = newState
    }

    private fun loadState(): AppDataState {
        val meds = parseMedications(prefs.getString(KEY_MEDICATIONS, null))
        val schedules = parseSchedules(prefs.getString(KEY_SCHEDULES, null))
        val completions = parseCompletions(prefs.getString(KEY_COMPLETIONS, null))
        val mode = prefs.getString(KEY_REMINDER_MODE, null)
            ?.let { runCatching { ReminderMode.valueOf(it) }.getOrNull() }
            ?: ReminderMode.NOTIFICATION
        val hasChosen = prefs.getBoolean(KEY_HAS_CHOSEN_REMINDER, false)
        return AppDataState(
            medications = meds,
            schedules = schedules,
            completions = completions,
            reminderMode = mode,
            hasChosenReminderPreference = hasChosen
        )
    }

    private fun persistState(state: AppDataState) {
        val medsJson = JSONArray().apply {
            state.medications.forEach { med ->
                put(
                    JSONObject().apply {
                        put("id", med.id)
                        put("name", med.name)
                        put("dosageMg", med.dosageMg)
                        put("period", med.period.name)
                        put("foodTiming", med.foodTiming.name)
                        put("note", med.note)
                        put("colorIndex", med.colorIndex)
                    }
                )
            }
        }

        val schedulesJson = JSONArray().apply {
            state.schedules.values.forEach { sch ->
                put(
                    JSONObject().apply {
                        put("period", sch.period.name)
                        put("startHour", sch.startHour)
                        put("startMinute", sch.startMinute)
                        put("endHour", sch.endHour)
                        put("endMinute", sch.endMinute)
                        put("alarmHour", sch.alarmHour)
                        put("alarmMinute", sch.alarmMinute)
                    }
                )
            }
        }

        val todayIso = LocalDate.now().toString()
        val yesterdayIso = LocalDate.now().minusDays(1).toString()
        val completionsJson = JSONArray().apply {
            state.completions.values
                .filter { it.dateIso == todayIso || it.dateIso == yesterdayIso }
                .forEach { rec ->
                    put(
                        JSONObject().apply {
                            put("dateIso", rec.dateIso)
                            put("period", rec.period.name)
                            put("foodTiming", rec.foodTiming.name)
                            put("completedAtLabel", rec.completedAtLabel)
                        }
                    )
                }
        }

        prefs.edit()
            .putString(KEY_MEDICATIONS, medsJson.toString())
            .putString(KEY_SCHEDULES, schedulesJson.toString())
            .putString(KEY_COMPLETIONS, completionsJson.toString())
            .putString(KEY_REMINDER_MODE, state.reminderMode.name)
            .putBoolean(KEY_HAS_CHOSEN_REMINDER, state.hasChosenReminderPreference)
            .apply()
    }

    private fun parseMedications(raw: String?): List<Medication> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                Medication(
                    id = obj.optString("id", UUID.randomUUID().toString()),
                    name = obj.getString("name"),
                    dosageMg = obj.getString("dosageMg"),
                    period = MedicationPeriod.valueOf(obj.getString("period")),
                    foodTiming = FoodTiming.valueOf(obj.getString("foodTiming")),
                    note = obj.optString("note", ""),
                    colorIndex = obj.optInt("colorIndex", i % 5)
                )
            }
        }.getOrElse { emptyList() }
    }

    private fun parseSchedules(raw: String?): Map<MedicationPeriod, PeriodSchedule> {
        val defaults = AppDataState.defaultSchedules().toMutableMap()
        if (raw.isNullOrBlank()) return defaults
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val period = MedicationPeriod.valueOf(obj.getString("period"))
                defaults[period] = PeriodSchedule(
                    period = period,
                    startHour = obj.optInt("startHour", period.defaultStartHour),
                    startMinute = obj.optInt("startMinute", period.defaultStartMinute),
                    endHour = obj.optInt("endHour", period.defaultEndHour),
                    endMinute = obj.optInt("endMinute", period.defaultEndMinute),
                    alarmHour = obj.optInt("alarmHour", period.defaultAlarmHour),
                    alarmMinute = obj.optInt("alarmMinute", period.defaultAlarmMinute)
                )
            }
        }
        return defaults
    }

    private fun parseCompletions(raw: String?): Map<String, CompletionRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val arr = JSONArray(raw)
            buildMap {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val record = CompletionRecord(
                        dateIso = obj.getString("dateIso"),
                        period = MedicationPeriod.valueOf(obj.getString("period")),
                        foodTiming = FoodTiming.valueOf(obj.getString("foodTiming")),
                        completedAtLabel = obj.getString("completedAtLabel")
                    )
                    put(record.key, record)
                }
            }
        }.getOrElse { emptyMap() }
    }

    companion object {
        private const val PREFS_NAME = "pillshuffle_prefs_v1"
        private const val KEY_MEDICATIONS = "medications"
        private const val KEY_SCHEDULES = "schedules"
        private const val KEY_COMPLETIONS = "completions"
        private const val KEY_REMINDER_MODE = "reminder_mode"
        private const val KEY_HAS_CHOSEN_REMINDER = "has_chosen_reminder_pref"

        @Volatile
        private var instance: MedicationRepository? = null

        fun getInstance(context: Context): MedicationRepository {
            return instance ?: synchronized(this) {
                instance ?: MedicationRepository(context).also { instance = it }
            }
        }
    }
}
