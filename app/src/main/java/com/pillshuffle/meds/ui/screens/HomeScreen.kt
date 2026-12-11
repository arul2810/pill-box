package com.pillshuffle.meds.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pillshuffle.meds.data.AppDataState
import com.pillshuffle.meds.data.TimeSlotValidator
import com.pillshuffle.meds.model.CompletionRecord
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.PeriodSchedule
import com.pillshuffle.meds.model.ReminderMode
import com.pillshuffle.meds.model.TimeSlotStatus
import com.pillshuffle.meds.model.formatTime12h
import com.pillshuffle.meds.ui.SlotWarningPrompt
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.components.PillFlowerLogo
import com.pillshuffle.meds.ui.theme.PillBoxTheme
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    appData: AppDataState,
    hasNotificationPermission: Boolean,
    slotWarning: SlotWarningPrompt?,
    onRequestNotificationPermission: () -> Unit,
    onPeriodSlotClicked: (MedicationPeriod, FoodTiming, LocalTime) -> Unit,
    onDismissSlotWarning: () -> Unit,
    onOverrideSlotWarning: () -> Unit,
    onOpenManageMedications: () -> Unit,
    onOpenScheduleSettings: () -> Unit,
    onOpenHowToGuide: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var currentTime by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTime = LocalTime.now()
            delay(15_000L)
        }
    }

    val todayLabel = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US))
    }

    val totalScheduledSlots = MedicationPeriod.entries.sumOf { period ->
        FoodTiming.entries.count { food -> appData.medicationsFor(period, food).isNotEmpty() }
    }
    val completedSlots = MedicationPeriod.entries.sumOf { period ->
        FoodTiming.entries.count { food ->
            appData.medicationsFor(period, food).isNotEmpty() && appData.isSlotCompletedToday(period, food)
        }
    }

    AmbientGlowBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 620.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
            // Modern Material 3 Header with Flower Logo & Tonal Clock Pill
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PillFlowerLogo(size = 52.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Pill Box",
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.onBackground
                            )
                            Text(
                                text = todayLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.surfaceContainerLowest,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = formatTime12h(currentTime),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            Text(
                                text = "$completedSlots / $totalScheduledSlots done",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (completedSlots == totalScheduledSlots && totalScheduledSlots > 0) {
                                    semantic.success
                                } else {
                                    colors.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }

            // Notification Permission Banner (M3 Tonal Warning Card)
            if (!hasNotificationPermission) {
                item {
                    Surface(
                        onClick = onRequestNotificationPermission,
                        shape = RoundedCornerShape(24.dp),
                        color = semantic.warningContainer,
                        border = BorderStroke(1.5.dp, semantic.warning.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = semantic.warning,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Turn On Medication Alerts",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = semantic.onWarningContainer
                                )
                                Text(
                                    text = "Tap to allow reminders 1 hour before each meal and every 10 minutes until done.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = semantic.onWarningContainer.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Modern Material 3 Pill Action Row: Filled Primary + Filled Tonal + How-To Guide
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onOpenManageMedications,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Edit Meds",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onOpenScheduleSettings,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 60.dp),
                            shape = CircleShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = colors.secondaryContainer,
                                contentColor = colors.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Meal Times",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenHowToGuide,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        border = BorderStroke(1.5.dp, colors.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surfaceContainerLowest,
                            contentColor = colors.primary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "How to Use Pill Box (Guide)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (appData.medications.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = colors.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Welcome to Pill Box",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onPrimaryContainer
                            )
                            Text(
                                text = "Add your daily medications and mg dosages for Morning, Afternoon, or Dinner to get started.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onPrimaryContainer.copy(alpha = 0.88f)
                            )
                            Button(
                                onClick = onOpenManageMedications,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                )
                            ) {
                                Text(
                                    text = "+ Add Your First Medication",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "TODAY'S SCHEDULE",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                )
            }

            // Morning, Afternoon, Dinner Summary Cards
            MedicationPeriod.entries.forEach { period ->
                item(key = period.name) {
                    val schedule = appData.schedules[period] ?: PeriodSchedule(period)
                    val timeCheck = TimeSlotValidator.checkTimeSlot(schedule, currentTime)
                    val beforeMeds = appData.medicationsFor(period, FoodTiming.BEFORE_FOOD)
                    val afterMeds = appData.medicationsFor(period, FoodTiming.AFTER_FOOD)
                    val beforeDone = appData.completionFor(period, FoodTiming.BEFORE_FOOD)
                    val afterDone = appData.completionFor(period, FoodTiming.AFTER_FOOD)
                    val allDone = appData.isPeriodFullyCompletedToday(period) &&
                        (beforeMeds.isNotEmpty() || afterMeds.isNotEmpty())

                    PeriodSummaryCard(
                        period = period,
                        schedule = schedule,
                        reminderMode = appData.reminderMode,
                        timeStatus = timeCheck.status,
                        allCompleted = allDone,
                        beforeMeds = beforeMeds,
                        afterMeds = afterMeds,
                        beforeCompletion = beforeDone,
                        afterCompletion = afterDone,
                        onFoodSlotClick = { foodTiming ->
                            onPeriodSlotClicked(period, foodTiming, currentTime)
                        }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
        }
    }

    // Modern Material 3 Time Slot Check Dialog
    if (slotWarning != null) {
        val status = slotWarning.checkResult.status
        val schedule = slotWarning.checkResult.schedule
        val titleText = when (status) {
            TimeSlotStatus.TOO_EARLY -> "Too Early for ${slotWarning.period.displayName}"
            TimeSlotStatus.TOO_LATE -> "${slotWarning.period.displayName} Time Passed"
            TimeSlotStatus.WITHIN_SLOT -> ""
        }
        val explanation = when (status) {
            TimeSlotStatus.TOO_EARLY ->
                "It is ${formatTime12h(slotWarning.checkResult.currentTime)} right now.\n\n" +
                    "${slotWarning.period.displayName} medications are scheduled for ${schedule.formattedWindow()} (${schedule.formattedDeadline()})."
            TimeSlotStatus.TOO_LATE ->
                "It is ${formatTime12h(slotWarning.checkResult.currentTime)} right now.\n\n" +
                    "The ${slotWarning.period.displayName} window was ${schedule.formattedWindow()} (${schedule.formattedDeadline()})."
            TimeSlotStatus.WITHIN_SLOT -> ""
        }

        AlertDialog(
            onDismissRequest = onDismissSlotWarning,
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(32.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(semantic.warningContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccessTime,
                        contentDescription = null,
                        tint = semantic.warning,
                        modifier = Modifier.size(36.dp)
                    )
                }
            },
            title = {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "You can adjust meal times in Meal Times settings, or continue if your doctor advised taking this now.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = onDismissSlotWarning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {
                    Text("Go Back (Safe)", style = MaterialTheme.typography.titleLarge)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = onOverrideSlotWarning,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    border = BorderStroke(1.5.dp, colors.outline),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface)
                ) {
                    Text(
                        text = "Take Anyway",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1
                    )
                }
            }
        )
    }
}

@Composable
private fun PeriodSummaryCard(
    period: MedicationPeriod,
    schedule: PeriodSchedule,
    reminderMode: ReminderMode,
    timeStatus: TimeSlotStatus,
    allCompleted: Boolean,
    beforeMeds: List<Medication>,
    afterMeds: List<Medication>,
    beforeCompletion: CompletionRecord?,
    afterCompletion: CompletionRecord?,
    onFoodSlotClick: (FoodTiming) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    val periodIcon: ImageVector = when (period) {
        MedicationPeriod.MORNING -> Icons.Rounded.WbTwilight
        MedicationPeriod.AFTERNOON -> Icons.Rounded.WbSunny
        MedicationPeriod.DINNER -> Icons.Rounded.NightsStay
    }
    val periodAccent: Color = when (period) {
        MedicationPeriod.MORNING -> semantic.morningAccent
        MedicationPeriod.AFTERNOON -> semantic.afternoonAccent
        MedicationPeriod.DINNER -> semantic.dinnerAccent
    }
    val periodContainer: Color = when (period) {
        MedicationPeriod.MORNING -> semantic.morningContainer
        MedicationPeriod.AFTERNOON -> semantic.afternoonContainer
        MedicationPeriod.DINNER -> semantic.dinnerContainer
    }

    val badgeText: String
    val badgeBg: Color
    val badgeFg: Color
    when {
        allCompleted -> {
            badgeText = "ALL DONE"
            badgeBg = semantic.successContainer
            badgeFg = semantic.onSuccessContainer
        }
        timeStatus == TimeSlotStatus.WITHIN_SLOT -> {
            badgeText = "ACTIVE NOW"
            badgeBg = colors.primaryContainer
            badgeFg = colors.onPrimaryContainer
        }
        timeStatus == TimeSlotStatus.TOO_EARLY -> {
            badgeText = "UPCOMING"
            badgeBg = colors.surfaceContainerHigh
            badgeFg = colors.onSurfaceVariant
        }
        else -> {
            badgeText = "TIME PASSED"
            badgeBg = semantic.warningContainer
            badgeFg = semantic.onWarningContainer
        }
    }

    val borderStroke = when {
        allCompleted -> BorderStroke(2.dp, semantic.success.copy(alpha = 0.5f))
        timeStatus == TimeSlotStatus.WITHIN_SLOT -> BorderStroke(2.dp, colors.primary)
        else -> BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLowest,
        shadowElevation = if (timeStatus == TimeSlotStatus.WITHIN_SLOT) 4.dp else 1.5.dp,
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(periodContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = periodIcon,
                            contentDescription = null,
                            tint = periodAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = period.displayName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = CircleShape,
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = schedule.formattedDeadline(),
                        style = MaterialTheme.typography.titleMedium,
                        color = periodAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Text(
                        text = schedule.formattedWindow(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (reminderMode == ReminderMode.ALARM) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Alarm set for ${schedule.formattedAlarmTime()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            // Before Food Sub-Card
            FoodTimingSubCard(
                foodTiming = FoodTiming.BEFORE_FOOD,
                medications = beforeMeds,
                completion = beforeCompletion,
                accentColor = periodAccent,
                accentContainer = periodContainer,
                onClick = { onFoodSlotClick(FoodTiming.BEFORE_FOOD) }
            )

            // After Food Sub-Card
            FoodTimingSubCard(
                foodTiming = FoodTiming.AFTER_FOOD,
                medications = afterMeds,
                completion = afterCompletion,
                accentColor = periodAccent,
                accentContainer = periodContainer,
                onClick = { onFoodSlotClick(FoodTiming.AFTER_FOOD) }
            )
        }
    }
}

@Composable
private fun FoodTimingSubCard(
    foodTiming: FoodTiming,
    medications: List<Medication>,
    completion: CompletionRecord?,
    accentColor: Color,
    accentContainer: Color,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    val isDone = completion != null
    val hasMeds = medications.isNotEmpty()

    val bgColor = when {
        isDone -> semantic.successContainer
        hasMeds -> colors.surfaceContainerLow
        else -> colors.surfaceContainerLow.copy(alpha = 0.55f)
    }
    val borderColor = when {
        isDone -> semantic.success.copy(alpha = 0.45f)
        hasMeds -> colors.outlineVariant.copy(alpha = 0.7f)
        else -> colors.outlineVariant.copy(alpha = 0.4f)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.Restaurant,
                        contentDescription = null,
                        tint = if (isDone) semantic.success else accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = foodTiming.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isDone) semantic.onSuccessContainer else colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (isDone) {
                    Text(
                        text = "Taken ${completion!!.completedAtLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.success,
                        fontWeight = FontWeight.Bold
                    )
                } else if (hasMeds) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentContainer)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Start (${medications.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Start taking medications",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                } else {
                    Text(
                        text = "+ Add",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (hasMeds) {
                medications.forEach { med ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "• ${med.name}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isDone) semantic.onSuccessContainer else colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = med.formattedDosage,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (isDone) semantic.success else colors.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Text(
                    text = "No medications scheduled",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}
