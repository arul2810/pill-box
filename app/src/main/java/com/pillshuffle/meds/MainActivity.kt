package com.pillshuffle.meds

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pillshuffle.meds.notifications.MedicationNotificationHelper
import com.pillshuffle.meds.ui.AppScreen
import com.pillshuffle.meds.ui.PillShuffleViewModel
import com.pillshuffle.meds.ui.components.ReminderPreferenceDialog
import com.pillshuffle.meds.ui.screens.CardShuffleScreen
import com.pillshuffle.meds.ui.screens.HomeScreen
import com.pillshuffle.meds.ui.screens.HowToGuideScreen
import com.pillshuffle.meds.ui.screens.ManageMedicationsScreen
import com.pillshuffle.meds.ui.screens.ScheduleSettingsScreen
import com.pillshuffle.meds.ui.theme.PillShuffleTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PillShuffleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        handleNotificationIntent(intent)

        setContent {
            PillShuffleTheme {
                val appData by viewModel.appData.collectAsStateWithLifecycle()
                val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val slotWarning by viewModel.slotWarning.collectAsStateWithLifecycle()
                val reminderPrompt by viewModel.reminderPrompt.collectAsStateWithLifecycle()

                var hasNotifPermission by remember {
                    mutableStateOf(MedicationNotificationHelper.hasNotificationPermission(this))
                }

                val notifPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotifPermission = granted || MedicationNotificationHelper.hasNotificationPermission(this)
                }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifPermission) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                if (currentScreen !is AppScreen.Home) {
                    BackHandler {
                        viewModel.navigateHome()
                    }
                }

                when (val screen = currentScreen) {
                    AppScreen.Home -> {
                        HomeScreen(
                            appData = appData,
                            hasNotificationPermission = hasNotifPermission,
                            slotWarning = slotWarning,
                            onRequestNotificationPermission = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            },
                            onPeriodSlotClicked = { period, foodTiming, now ->
                                viewModel.onPeriodSlotClicked(period, foodTiming, now)
                            },
                            onDismissSlotWarning = { viewModel.dismissSlotWarning() },
                            onOverrideSlotWarning = { viewModel.proceedWithSlotOverride() },
                            onOpenManageMedications = { viewModel.openManageMedications() },
                            onOpenScheduleSettings = { viewModel.openScheduleSettings() },
                            onOpenHowToGuide = { viewModel.openHowToGuide() }
                        )
                    }

                    is AppScreen.CardShuffle -> {
                        val meds = appData.medicationsFor(screen.period, screen.foodTiming)
                        CardShuffleScreen(
                            period = screen.period,
                            foodTiming = screen.foodTiming,
                            medications = meds,
                            onAllRoundsCompleted = {
                                viewModel.completeSlotSequence(screen.period, screen.foodTiming)
                            },
                            onBack = { viewModel.navigateHome() }
                        )
                    }

                    AppScreen.ManageMedications -> {
                        ManageMedicationsScreen(
                            medications = appData.medications,
                            onSaveMedication = { viewModel.saveMedication(it) },
                            onDeleteMedication = { viewModel.deleteMedication(it) },
                            onBack = { viewModel.navigateHome() }
                        )
                    }

                    AppScreen.ScheduleSettings -> {
                        ScheduleSettingsScreen(
                            schedules = appData.schedules,
                            reminderMode = appData.reminderMode,
                            onChangeReminderMode = { viewModel.setReminderMode(it) },
                            onUpdateSchedule = { viewModel.savePeriodSchedule(it) },
                            onResetDefaults = { viewModel.resetSchedulesToDefaults() },
                            onSendTestReminder = { viewModel.sendTestReminder(it) },
                            onBack = { viewModel.navigateHome() }
                        )
                    }

                    AppScreen.HowToGuide -> {
                        HowToGuideScreen(
                            onOpenManageMedications = { viewModel.openManageMedications() },
                            onBack = { viewModel.navigateHome() }
                        )
                    }
                }

                // Prompt on first launch AND after every medication add/edit
                val prompt = reminderPrompt
                if (prompt != null) {
                    ReminderPreferenceDialog(
                        isFirstLaunch = prompt.isFirstLaunch,
                        focusPeriod = prompt.focusPeriod,
                        medicationName = prompt.medicationName,
                        currentMode = appData.reminderMode,
                        currentSchedules = appData.schedules,
                        onConfirm = { mode, updatedSchedules ->
                            viewModel.saveReminderPreference(mode, updatedSchedules)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val periodName = intent?.getStringExtra(MedicationNotificationHelper.EXTRA_OPEN_PERIOD)
        val foodName = intent?.getStringExtra(MedicationNotificationHelper.EXTRA_OPEN_FOOD_TIMING)
        if (!periodName.isNullOrBlank()) {
            viewModel.openFromNotification(periodName, foodName)
        }
    }
}
