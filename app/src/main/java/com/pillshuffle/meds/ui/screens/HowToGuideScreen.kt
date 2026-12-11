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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.theme.PillBoxTheme

private data class GuideStep(
    val title: String,
    val description: String,
    val tip: String,
    val icon: ImageVector,
    val accentColor: Color,
    val containerColor: Color
)

@Composable
fun HowToGuideScreen(
    onOpenManageMedications: () -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    val steps = listOf(
        GuideStep(
            title = "Add Your Medications",
            description = "Tap Edit Meds on the Home screen, then tap + Add New Medication. Type the medicine name, pick its mg dose, and choose Morning, Afternoon, or Dinner.",
            tip = "Choose Before Food or After Food and add a short pill description (like \"1 small white tablet\") to make checking even easier.",
            icon = Icons.Rounded.AddCircle,
            accentColor = colors.primary,
            containerColor = colors.primaryContainer
        ),
        GuideStep(
            title = "Set Your Meal Times",
            description = "Tap Meal Times to set when you normally take Morning, Afternoon, and Dinner medications.",
            tip = "Default deadlines are Before 10:30 AM, Before 2:00 PM, and Before 10:00 PM. Adjust with -15m / +15m or tap any time.",
            icon = Icons.Rounded.Schedule,
            accentColor = semantic.morningAccent,
            containerColor = semantic.morningContainer
        ),
        GuideStep(
            title = "Tap a Meal on Home",
            description = "Each meal card is split into Before Food and After Food. Tap Start when you are ready to take those pills.",
            tip = "Pill Box checks the time first. If you tap outside the scheduled window, it warns you so you never take a dose at the wrong time by mistake.",
            icon = Icons.Rounded.Restaurant,
            accentColor = semantic.afternoonAccent,
            containerColor = semantic.afternoonContainer
        ),
        GuideStep(
            title = "Round 1: Gather Your Pills",
            description = "Big colorful cards show one medication at a time with its exact mg dose. Pick up each pill and swipe the card right—or tap Got Pill • Next.",
            tip = "Take your time—you can tap Previous anytime if you want to see the previous card again.",
            icon = Icons.Rounded.SwipeRight,
            accentColor = semantic.dinnerAccent,
            containerColor = semantic.dinnerContainer
        ),
        GuideStep(
            title = "Round 2: Double-Check & Take",
            description = "After gathering all pills, Round 2 turns green so you can verify each pill in your hand matches the name and mg dose before swallowing.",
            tip = "Unsure about a pill? Tap Wrong Pill? to pause safely and double-check the bottle label or call family.",
            icon = Icons.Rounded.VerifiedUser,
            accentColor = semantic.success,
            containerColor = semantic.successContainer
        ),
        GuideStep(
            title = "Choose Notifications or Loud Alarm",
            description = "Pick gentle notifications (1 hour before each meal deadline) or a continuous loud alarm at the exact time you set for each meal.",
            tip = "You can switch between Notifications and Loud Alarm or change alarm times anytime in Meal Times—and whenever you add or edit a medication.",
            icon = Icons.Rounded.NotificationsActive,
            accentColor = semantic.warning,
            containerColor = semantic.warningContainer
        )
    )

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
                    text = "How-To Guide",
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
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(26.dp),
                        color = colors.primaryContainer
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Easy 6-Step Guide",
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.onPrimaryContainer
                            )
                            Text(
                                text = "Everything stays private on your phone. Follow these simple steps to set up and take your daily medications safely.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onPrimaryContainer.copy(alpha = 0.88f)
                            )
                        }
                    }
                }

                itemsIndexed(steps) { index, step ->
                    GuideStepCard(stepNumber = index + 1, step = step)
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onOpenManageMedications,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {
                            Text(
                                text = "Add My Medications Now",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        FilledTonalButton(
                            onClick = onBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(58.dp),
                            shape = CircleShape
                        ) {
                            Text(
                                text = "Got It • Back to Home",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun GuideStepCard(
    stepNumber: Int,
    step: GuideStep
) {
    val colors = MaterialTheme.colorScheme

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(step.containerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = step.accentColor,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "STEP $stepNumber",
                        style = MaterialTheme.typography.labelMedium,
                        color = step.accentColor,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                text = step.description,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainerLow
            ) {
                Text(
                    text = "Tip: ${step.tip}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                )
            }
        }
    }
}
