package com.pillshuffle.meds.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.pillshuffle.meds.data.AppDataState
import com.pillshuffle.meds.data.MedicationRepository
import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.TimeSlotCheckResult
import com.pillshuffle.meds.notifications.MedicationAlarmScheduler
import com.pillshuffle.meds.notifications.MedicationNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.LocalTime

sealed interface AppScreen {
    data object Home : AppScreen
    data class CardShuffle(
        val period: MedicationPeriod,
        val foodTiming: FoodTiming
    ) : AppScreen
    data object ManageMedications : AppScreen
    data object ScheduleSettings : AppScreen
    data object HowToGuide : AppScreen
}

data class SlotWarningPrompt(
    val period: MedicationPeriod,
    val foodTiming: FoodTiming,
    val checkResult: TimeSlotCheckResult
)

data class ReminderPromptState(
    val isFirstLaunch: Boolean,
    val focusPeriod: MedicationPeriod? = null,
    val medicationName: String? = null
)

class PillShuffleViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = MedicationRepository.getInstance(appContext)

    val appData: StateFlow<AppDataState> = repository.state

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _slotWarning = MutableStateFlow<SlotWarningPrompt?>(null)
    val slotWarning: StateFlow<SlotWarningPrompt?> = _slotWarning.asStateFlow()

    private val _reminderPrompt = MutableStateFlow<ReminderPromptState?>(
        if (!repository.state.value.hasChosenReminderPreference) {
            ReminderPromptState(isFirstLaunch = true)
        } else {
            null
        }
    )
    val reminderPrompt: StateFlow<ReminderPromptState?> = _reminderPrompt.asStateFlow()

    init {
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun navigateHome() {
        _slotWarning.value = null
        _currentScreen.value = AppScreen.Home
    }

    fun openManageMedications() {
        _currentScreen.value = AppScreen.ManageMedications
    }

    fun openScheduleSettings() {
        _currentScreen.value = AppScreen.ScheduleSettings
    }

    fun openHowToGuide() {
        _currentScreen.value = AppScreen.HowToGuide
    }

    fun openReminderPrompt(focusPeriod: MedicationPeriod? = null) {
        _reminderPrompt.value = ReminderPromptState(
            isFirstLaunch = false,
            focusPeriod = focusPeriod
        )
    }

    fun saveReminderPreference(
        mode: ReminderMode,
        updatedSchedules: Map<MedicationPeriod, PeriodSchedule>
    ) {
        repository.updateReminderPreference(mode, updatedSchedules)
        _reminderPrompt.value = null
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun setReminderMode(mode: ReminderMode) {
        repository.updateReminderPreference(mode)
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun onPeriodSlotClicked(
        period: MedicationPeriod,
        foodTiming: FoodTiming,
        now: LocalTime = LocalTime.now()
    ) {
        val state = repository.state.value
        val meds = state.medicationsFor(period, foodTiming)
        if (meds.isEmpty()) {
            openManageMedications()
            return
        }
        val schedule = state.schedules[period] ?: PeriodSchedule(period)
        val result = TimeSlotValidator.checkTimeSlot(schedule, now)
        if (result.isAllowed) {
            _slotWarning.value = null
            _currentScreen.value = AppScreen.CardShuffle(period, foodTiming)
        } else {
            _slotWarning.value = SlotWarningPrompt(
                period = period,
                foodTiming = foodTiming,
                checkResult = result
            )
        }
    }

    fun dismissSlotWarning() {
        _slotWarning.value = null
    }

    fun proceedWithSlotOverride() {
        val warning = _slotWarning.value ?: return
        _slotWarning.value = null
        _currentScreen.value = AppScreen.CardShuffle(warning.period, warning.foodTiming)
    }

    fun completeSlotSequence(period: MedicationPeriod, foodTiming: FoodTiming) {
        repository.markCompletedToday(period, foodTiming)
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun saveMedication(medication: Medication) {
        repository.upsertMedication(medication)
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
        // Ask the user how they would like to be reminded after every medication add/edit
        _reminderPrompt.value = ReminderPromptState(
            isFirstLaunch = false,
            focusPeriod = medication.period,
            medicationName = medication.name
        )
    }

    fun deleteMedication(medicationId: String) {
        repository.deleteMedication(medicationId)
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun savePeriodSchedule(schedule: PeriodSchedule) {
        repository.updateSchedule(schedule)
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun resetSchedulesToDefaults() {
        repository.resetSchedulesToDefault()
        MedicationAlarmScheduler.syncAllAlarms(appContext, repository.state.value)
    }

    fun sendTestReminder(period: MedicationPeriod) {
        val state = repository.state.value
        val schedule = state.schedules[period] ?: PeriodSchedule(period)
        val meds = state.medicationsForPeriod(period).ifEmpty {
            listOf(
                Medication(
                    name = "Sample Medication",
                    dosageMg = "500",
                    period = period,
                    foodTiming = FoodTiming.AFTER_FOOD
                )
            )
        }
        MedicationNotificationHelper.showReminder(
            context = appContext,
            period = period,
            schedule = schedule,
            pendingMeds = meds,
            reminderMode = state.reminderMode,
            isTest = true
        )
    }

    fun openFromNotification(periodName: String?, foodTimingName: String?) {
        val period = periodName?.let { runCatching { MedicationPeriod.valueOf(it) }.getOrNull() } ?: return
        MedicationNotificationHelper.cancelPeriodNotification(appContext, period)
        MedicationNotificationHelper.cancelTestNotification(appContext)
        val food = foodTimingName?.let { runCatching { FoodTiming.valueOf(it) }.getOrNull() }
            ?: if (repository.state.value.medicationsFor(period, FoodTiming.BEFORE_FOOD).isNotEmpty()) {
                FoodTiming.BEFORE_FOOD
            } else {
                FoodTiming.AFTER_FOOD
            }
        onPeriodSlotClicked(period, food)
    }
}
