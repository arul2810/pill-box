package com.pillshuffle.meds.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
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
import com.pillshuffle.meds.model.formatTime12h
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.theme.PillBoxTheme

@Composable
fun ScheduleSettingsScreen(
    schedules: Map<MedicationPeriod, PeriodSchedule>,
    onUpdateSchedule: (PeriodSchedule) -> Unit,
    onResetDefaults: () -> Unit,
    onSendTestNotification: (MedicationPeriod) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var testSentMessage by remember { mutableStateOf<String?>(null) }

    AmbientGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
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
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = colors.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "How Daily Reminders Work",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "We send your first reminder 1 hour before each deadline, then remind you every 10 minutes until you complete both check rounds.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onPrimaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                MedicationPeriod.entries.forEach { period ->
                    item(key = period.name) {
                        val schedule = schedules[period] ?: PeriodSchedule(period)
                        PeriodTimeEditorCard(
                            schedule = schedule,
                            onChange = onUpdateSchedule
                        )
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                onSendTestNotification(MedicationPeriod.MORNING)
                                testSentMessage = "Test medication alert sent! Check your notification shade."
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Send Test Reminder Now",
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
                                .height(58.dp),
                            shape = CircleShape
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

@Composable
private fun PeriodTimeEditorCard(
    schedule: PeriodSchedule,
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
                    text = "First reminder: ${schedule.formattedFirstReminder()} (1 hr before), then every 10 min until completed.",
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
                modifier = Modifier.height(54.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text("-15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            Surface(
                onClick = onPickTime,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp),
                shape = CircleShape,
                color = containerColor,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }

            FilledTonalButton(
                onClick = onPlus,
                modifier = Modifier.height(54.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 14.dp)
            ) {
                Text("+15m", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
