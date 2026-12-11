package com.pillshuffle.meds.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.theme.PillBoxTheme
import java.util.UUID

@Composable
fun ManageMedicationsScreen(
    medications: List<Medication>,
    onSaveMedication: (Medication) -> Unit,
    onDeleteMedication: (String) -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var editingMed by remember { mutableStateOf<Medication?>(null) }
    var isAddingNew by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Medication?>(null) }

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
            // Top bar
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
                    text = "Medications",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Huge M3 Pill CTA (responsive heightIn for large accessibility font scales)
            Button(
                onClick = { isAddingNew = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .heightIn(min = 64.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Add New Medication",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MedicationPeriod.entries.forEach { period ->
                    val periodMeds = medications
                        .filter { it.period == period }
                        .sortedBy { it.foodTiming.ordinal }

                    item(key = "header_${period.name}") {
                        Text(
                            text = "${period.displayName.uppercase()} (${periodMeds.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            letterSpacing = 1.4.sp,
                            modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 2.dp)
                        )
                    }

                    if (periodMeds.isEmpty()) {
                        item(key = "empty_${period.name}") {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "No ${period.displayName.lowercase()} medications yet.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(periodMeds, key = { it.id }) { med ->
                            MedicationManageCard(
                                medication = med,
                                onEdit = { editingMed = med },
                                onDelete = { pendingDelete = med }
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(20.dp)) }
            }
            }
        }
    }

    if (isAddingNew || editingMed != null) {
        MedicationEditorDialog(
            initial = editingMed,
            onDismiss = {
                isAddingNew = false
                editingMed = null
            },
            onSave = { med ->
                onSaveMedication(med)
                isAddingNew = false
                editingMed = null
            }
        )
    }

    if (pendingDelete != null) {
        val med = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(32.dp),
            title = {
                Text(
                    text = "Remove ${med.name}?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface
                )
            },
            text = {
                Text(
                    text = "This will delete ${med.name} (${med.formattedDosage}) from ${med.period.displayName} • ${med.foodTiming.displayName}.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMedication(med.id)
                        pendingDelete = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) {
                    Text("Yes, Remove", style = MaterialTheme.typography.titleLarge)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = CircleShape
                ) {
                    Text("Cancel", style = MaterialTheme.typography.titleMedium)
                }
            }
        )
    }
}

@Composable
private fun MedicationManageCard(
    medication: Medication,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLowest,
        shadowElevation = 1.5.dp,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medication.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = CircleShape,
                        color = colors.secondaryContainer
                    ) {
                        Text(
                            text = medication.foodTiming.displayName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer
                ) {
                    Text(
                        text = medication.formattedDosage,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            if (medication.note.isNotBlank()) {
                Text(
                    text = medication.note,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onEdit,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                FilledTonalButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 54.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.errorContainer,
                        contentColor = colors.onErrorContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicationEditorDialog(
    initial: Medication?,
    onDismiss: () -> Unit,
    onSave: (Medication) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var dosageMg by remember {
        mutableStateOf(
            initial?.dosageMg?.replace("mg", "", ignoreCase = true)?.trim() ?: ""
        )
    }
    var period by remember { mutableStateOf(initial?.period ?: MedicationPeriod.MORNING) }
    var foodTiming by remember { mutableStateOf(initial?.foodTiming ?: FoodTiming.BEFORE_FOOD) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickDosages = listOf("5", "10", "20", "50", "100", "250", "500", "1000")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            shape = RoundedCornerShape(32.dp),
            color = colors.surfaceContainerLowest,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = if (initial == null) "Add Medication" else "Edit Medication",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onSurface
                )

                // Medication Name
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Medication Name",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            errorMessage = null
                        },
                        placeholder = {
                            Text("e.g., Metformin", style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceVariant)
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(color = colors.onSurface),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedContainerColor = colors.surfaceContainerLow,
                            unfocusedContainerColor = colors.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Dosage (mg)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Dosage (mg)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = dosageMg,
                        onValueChange = { input ->
                            dosageMg = input.filter { it.isDigit() || it == '.' }
                            errorMessage = null
                        },
                        placeholder = {
                            Text("e.g., 500", style = MaterialTheme.typography.titleLarge, color = colors.onSurfaceVariant)
                        },
                        suffix = {
                            Text("mg", style = MaterialTheme.typography.titleLarge, color = colors.primary, fontWeight = FontWeight.Bold)
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(color = colors.onSurface),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedContainerColor = colors.surfaceContainerLow,
                            unfocusedContainerColor = colors.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickDosages.forEach { preset ->
                            val selected = dosageMg == preset
                            Surface(
                                onClick = {
                                    dosageMg = preset
                                    errorMessage = null
                                },
                                shape = CircleShape,
                                color = if (selected) colors.primary else colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                            ) {
                                Text(
                                    text = "$preset mg",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) colors.onPrimary else colors.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                // Time Period Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Time of Day",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MedicationPeriod.entries.forEach { option ->
                            val selected = period == option
                            Surface(
                                onClick = { period = option },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(58.dp),
                                shape = CircleShape,
                                color = if (selected) colors.primary else colors.surfaceContainerLow,
                                border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = option.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) colors.onPrimary else colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Before / After Food Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Before or After Food",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FoodTiming.entries.forEach { option ->
                            val selected = foodTiming == option
                            Surface(
                                onClick = { foodTiming = option },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(60.dp),
                                shape = CircleShape,
                                color = if (selected) semantic.success else colors.surfaceContainerLow,
                                border = BorderStroke(1.5.dp, if (selected) semantic.success else colors.outlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = option.displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) semantic.onSuccess else colors.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Optional Pill Note
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pill Look / Note (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = {
                            Text("e.g., 1 small white tablet with water", style = MaterialTheme.typography.bodyLarge, color = colors.onSurfaceVariant)
                        },
                        textStyle = MaterialTheme.typography.titleMedium.copy(color = colors.onSurface),
                        singleLine = true,
                        shape = RoundedCornerShape(20.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedContainerColor = colors.surfaceContainerLow,
                            unfocusedContainerColor = colors.surfaceContainerLow
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.error
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val trimmedDose = dosageMg.trim()
                        when {
                            trimmedName.isEmpty() -> errorMessage = "Please enter the medication name."
                            trimmedDose.isEmpty() -> errorMessage = "Please enter the dosage in mg."
                            else -> {
                                onSave(
                                    Medication(
                                        id = initial?.id ?: UUID.randomUUID().toString(),
                                        name = trimmedName,
                                        dosageMg = trimmedDose,
                                        period = period,
                                        foodTiming = foodTiming,
                                        note = note.trim(),
                                        colorIndex = initial?.colorIndex ?: 0
                                    )
                                )
                            }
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
                    Text(
                        text = "Save Medication",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Text("Cancel", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
