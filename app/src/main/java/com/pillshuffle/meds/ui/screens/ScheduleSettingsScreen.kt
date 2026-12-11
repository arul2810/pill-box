package com.pillshuffle.meds.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.formatTime12h
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.theme.PillBoxTheme

@Composable
fun ScheduleSettingsScreen(
    schedules: Map<MedicationPeriod, PeriodSchedule>,
    reminderMode: ReminderMode,
    onChangeReminderMode: (ReminderMode) -> Unit,
    onUpdateSchedule: (PeriodSchedule) -> Unit,
    onResetDefaults: () -> Unit,
    onSendTestReminder: (MedicationPeriod) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var testSentMessage by remember { mutableStateOf<String?>(null) }

    AmbientGlowBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilledTonalButton(
                        onClick = onBack,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Meal Times",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onBackground,
                        maxLines = 1
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Reminder Mode Switcher Card (Notifications vs Loud Alarm)
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surfaceContainerLowest,
                            shadowElevation = 1.5.dp,
                            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Reminder Style",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = if (reminderMode == ReminderMode.ALARM) {
                                        "Loud Alarm rings continuously at the exact alarm time you pick for each meal."
                                    } else {
                                        "Notifications alert you 1 hour before each deadline, then every 10 minutes until done."
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.onSurfaceVariant
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ReminderModePill(
                                        modifier = Modifier.weight(1f),
                                        label = "Notifications",
                                        icon = Icons.Rounded.NotificationsActive,
                                        selected = reminderMode == ReminderMode.NOTIFICATION,
                                        onClick = { onChangeReminderMode(ReminderMode.NOTIFICATION) }
                                    )
                                    ReminderModePill(
                                        modifier = Modifier.weight(1f),
                                        label = "Loud Alarm",
                                        icon = Icons.Rounded.Alarm,
                                        selected = reminderMode == ReminderMode.ALARM,
                                        onClick = { onChangeReminderMode(ReminderMode.ALARM) }
                                    )
                                }
                            }
                        }
                    }

                    MedicationPeriod.entries.forEach { period ->
                        item(key = period.name) {
                            val schedule = schedules[period] ?: PeriodSchedule(period)
                            PeriodTimeEditorCard(
                                schedule = schedule,
                                reminderMode = reminderMode,
                                onChange = onUpdateSchedule
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = {
                                    onSendTestReminder(MedicationPeriod.MORNING)
                                    testSentMessage = if (reminderMode == ReminderMode.ALARM) {
                                        "Test Alarm sent! Tap the alarm notification to stop or snooze."
                                    } else {
                                        "Test Notification sent! Check your notification shade."
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 64.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                )
                            ) {
                                Icon(
                                    imageVector = if (reminderMode == ReminderMode.ALARM) {
                                        Icons.Rounded.Alarm
                                    } else {
                                        Icons.Rounded.NotificationsActive
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (reminderMode == ReminderMode.ALARM) {
                                        "Send Test Alarm Now"
                                    } else {
                                        "Send Test Notification Now"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (testSentMessage != null) {
                                Text(
                                    text = testSentMessage!!,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = semantic.success,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    onResetDefaults()
                                    testSentMessage = "Restored defaults: Morning 10:30 AM, Afternoon 2:00 PM, Dinner 10:00 PM."
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 58.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Restore,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Reset Default Times",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
private fun ReminderModePill(
    modifier: Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 58.dp),
        shape = CircleShape,
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) colors.onPrimary else colors.onSurface,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PeriodTimeEditorCard(
    schedule: PeriodSchedule,
    reminderMode: ReminderMode,
    onChange: (PeriodSchedule) -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    fun openTimePicker(hour: Int, minute: Int, onPicked: (Int, Int) -> Unit) {
        TimePickerDialog(
            context,
            { _, pickedHour, pickedMinute -> onPicked(pickedHour, pickedMinute) },
            hour,
            minute,
            false
        ).show()
    }

    fun adjustStart(deltaMinutes: Int) {
        val currentTotal = schedule.startHour * 60 + schedule.startMinute
        val endTotal = schedule.endHour * 60 + schedule.endMinute
        val updated = (currentTotal + deltaMinutes).coerceIn(0, (endTotal - 30).coerceAtLeast(0))
        onChange(schedule.copy(startHour = updated / 60, startMinute = updated % 60))
    }

    fun adjustEnd(deltaMinutes: Int) {
        val startTotal = schedule.startHour * 60 + schedule.startMinute
        val currentTotal = schedule.endHour * 60 + schedule.endMinute
        val updated = (currentTotal + deltaMinutes).coerceIn((startTotal + 30).coerceAtMost(23 * 60 + 45), 23 * 60 + 45)
        onChange(schedule.copy(endHour = updated / 60, endMinute = updated % 60))
    }

    fun adjustAlarm(deltaMinutes: Int) {
        val currentTotal = schedule.alarmHour * 60 + schedule.alarmMinute
        val updated = (currentTotal + deltaMinutes + 24 * 60) % (24 * 60)
        onChange(schedule.copy(alarmHour = updated / 60, alarmMinute = updated % 60))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLowest,
        shadowElevation = 1.5.dp,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "${schedule.period.displayName} (${schedule.period.mealLabel})",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onSurface
            )

            // User-defined Alarm Time prominently highlighted when Loud Alarm is selected
            if (reminderMode == ReminderMode.ALARM) {
                TimeAdjustRow(
                    label = "Alarm Ring Time",
                    timeText = formatTime12h(schedule.alarmTime),
                    containerColor = semantic.warningContainer,
                    contentColor = semantic.onWarningContainer,
                    onMinus = { adjustAlarm(-15) },
                    onPlus = { adjustAlarm(15) },
                    onPickTime = {
                        openTimePicker(schedule.alarmHour, schedule.alarmMinute) { h, m ->
                            onChange(schedule.copy(alarmHour = h, alarmMinute = m))
                        }
                    }
                )
            }

            TimeAdjustRow(
                label = "Slot Starts",
                timeText = formatTime12h(schedule.startTime),
                containerColor = colors.surfaceContainerLow,
                contentColor = colors.onSurface,
                onMinus = { adjustStart(-15) },
                onPlus = { adjustStart(15) },
                onPickTime = {
                    openTimePicker(schedule.startHour, schedule.startMinute) { h, m ->
                        val startTotal = h * 60 + m
                        val endTotal = schedule.endHour * 60 + schedule.endMinute
                        if (startTotal < endTotal) {
                            onChange(schedule.copy(startHour = h, startMinute = m))
                        }
                    }
                }
            )

            TimeAdjustRow(
                label = "Take Before",
                timeText = formatTime12h(schedule.endTime),
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                onMinus = { adjustEnd(-15) },
                onPlus = { adjustEnd(15) },
                onPickTime = {
                    openTimePicker(schedule.endHour, schedule.endMinute) { h, m ->
                        val startTotal = schedule.startHour * 60 + schedule.startMinute
                        val endTotal = h * 60 + m
                        if (endTotal > startTotal) {
                            onChange(schedule.copy(endHour = h, endMinute = m))
                        }
                    }
                }
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = semantic.successContainer
            ) {
                Text(
                    text = if (reminderMode == ReminderMode.ALARM) {
                        "Alarm rings at ${schedule.formattedAlarmTime()}, repeating every 10 min until completed."
                    } else {
                        "First notification: ${schedule.formattedFirstReminder()} (1 hr before), then every 10 min until completed."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.onSuccessContainer,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun TimeAdjustRow(
    label: String,
    timeText: String,
    containerColor: Color,
    contentColor: Color,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onPickTime: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onMinus,
                modifier = Modifier.heightIn(min = 54.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("-15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Surface(
                onClick = onPickTime,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 54.dp),
                shape = CircleShape,
                color = containerColor,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = contentColor,
                        maxLines = 1
                    )
                }
            }

            FilledTonalButton(
                onClick = onPlus,
                modifier = Modifier.heightIn(min = 54.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text("+15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
