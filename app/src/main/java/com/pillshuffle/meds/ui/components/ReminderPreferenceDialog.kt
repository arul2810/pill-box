package com.pillshuffle.meds.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.formatTime12h
import com.pillshuffle.meds.ui.theme.PillBoxTheme

@Composable
fun ReminderPreferenceDialog(
    isFirstLaunch: Boolean,
    focusPeriod: MedicationPeriod?,
    medicationName: String?,
    currentMode: ReminderMode,
    currentSchedules: Map<MedicationPeriod, PeriodSchedule>,
    onConfirm: (ReminderMode, Map<MedicationPeriod, PeriodSchedule>) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic
    val context = LocalContext.current

    var selectedMode by remember(currentMode) { mutableStateOf(currentMode) }
    var draftSchedules by remember(currentSchedules) { mutableStateOf(currentSchedules) }
    var showAllPeriods by remember(focusPeriod) { mutableStateOf(focusPeriod == null) }

    val periodsToEdit = if (showAllPeriods || focusPeriod == null) {
        MedicationPeriod.entries
    } else {
        listOf(focusPeriod)
    }

    fun updateAlarmTime(period: MedicationPeriod, hour: Int, minute: Int) {
        val current = draftSchedules[period] ?: PeriodSchedule(period)
        draftSchedules = draftSchedules.toMutableMap().apply {
            put(period, current.copy(alarmHour = hour.coerceIn(0, 23), alarmMinute = minute.coerceIn(0, 59)))
        }
    }

    fun nudgeAlarmTime(period: MedicationPeriod, deltaMinutes: Int) {
        val current = draftSchedules[period] ?: PeriodSchedule(period)
        val total = (current.alarmHour * 60 + current.alarmMinute + deltaMinutes + 24 * 60) % (24 * 60)
        updateAlarmTime(period, total / 60, total % 60)
    }

    Dialog(
        onDismissRequest = {
            if (!isFirstLaunch) {
                onConfirm(selectedMode, draftSchedules)
            }
        },
        properties = DialogProperties(
            dismissOnBackPress = !isFirstLaunch,
            dismissOnClickOutside = !isFirstLaunch,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                shape = RoundedCornerShape(32.dp),
                color = colors.surfaceContainerLowest,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                    Text(
                        text = if (isFirstLaunch) {
                            "How Should We Remind You?"
                        } else {
                            "Choose Your Reminder Style"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )

                    Text(
                        text = if (isFirstLaunch) {
                            "Pick how Pill Box alerts you each day. You can change this anytime in Meal Times."
                        } else if (!medicationName.isNullOrBlank() && focusPeriod != null) {
                            "Saved $medicationName for ${focusPeriod.displayName}. Choose whether you want a gentle notification or a loud alarm."
                        } else {
                            "Choose whether you want gentle notifications or a loud alarm at your chosen time."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant
                    )

                    // Option 1: Gentle Notifications
                    ReminderModeOptionCard(
                        title = "Gentle Notifications",
                        subtitle = "Reminds you 1 hour before each meal deadline and every 10 minutes until taken.",
                        icon = Icons.Rounded.NotificationsActive,
                        selected = selectedMode == ReminderMode.NOTIFICATION,
                        onClick = { selectedMode = ReminderMode.NOTIFICATION }
                    )

                    // Option 2: Loud Alarm
                    ReminderModeOptionCard(
                        title = "Loud Alarm",
                        subtitle = "Rings continuously with your phone's alarm tone at the exact time you set below.",
                        icon = Icons.Rounded.Alarm,
                        selected = selectedMode == ReminderMode.ALARM,
                        onClick = { selectedMode = ReminderMode.ALARM }
                    )

                    // User-defined Alarm Time picker(s) shown whenever Loud Alarm is chosen
                    if (selectedMode == ReminderMode.ALARM) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = if (periodsToEdit.size == 1) {
                                        "Set ${periodsToEdit.first().displayName} Alarm Time"
                                    } else {
                                        "Set Your Daily Alarm Times"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                periodsToEdit.forEach { period ->
                                    val sch = draftSchedules[period] ?: PeriodSchedule(period)
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = "${period.displayName} (${period.mealLabel})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilledTonalButton(
                                                onClick = { nudgeAlarmTime(period, -15) },
                                                modifier = Modifier.heightIn(min = 52.dp),
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text("-15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }

                                            Surface(
                                                onClick = {
                                                    TimePickerDialog(
                                                        context,
                                                        { _, pickedH, pickedM -> updateAlarmTime(period, pickedH, pickedM) },
                                                        sch.alarmHour,
                                                        sch.alarmMinute,
                                                        false
                                                    ).show()
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 52.dp),
                                                shape = CircleShape,
                                                color = colors.primaryContainer,
                                                border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.5f))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = formatTime12h(sch.alarmTime),
                                                        style = MaterialTheme.typography.titleLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.onPrimaryContainer
                                                    )
                                                }
                                            }

                                            FilledTonalButton(
                                                onClick = { nudgeAlarmTime(period, 15) },
                                                modifier = Modifier.heightIn(min = 52.dp),
                                                shape = CircleShape,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text("+15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                if (focusPeriod != null && !showAllPeriods) {
                                    FilledTonalButton(
                                        onClick = { showAllPeriods = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp),
                                        shape = CircleShape
                                    ) {
                                        Text(
                                            text = "Adjust All Meal Alarm Times",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 16.dp)
                    ) {
                        Button(
                            onClick = { onConfirm(selectedMode, draftSchedules) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedMode == ReminderMode.ALARM) semantic.success else colors.primary,
                                contentColor = if (selectedMode == ReminderMode.ALARM) semantic.onSuccess else colors.onPrimary
                            )
                        ) {
                            Text(
                                text = if (selectedMode == ReminderMode.ALARM) {
                                    "Save Alarm Reminder"
                                } else {
                                    "Save Notification Reminder"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderModeOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(if (selected) colors.primary else colors.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) colors.onPrimaryContainer.copy(alpha = 0.85f) else colors.onSurfaceVariant
                )
            }
            if (selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = colors.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
