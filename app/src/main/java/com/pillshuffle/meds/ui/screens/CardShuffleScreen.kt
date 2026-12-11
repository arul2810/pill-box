package com.pillshuffle.meds.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pillshuffle.meds.model.FoodTiming
import com.pillshuffle.meds.model.Medication
import com.pillshuffle.meds.model.MedicationPeriod
import com.pillshuffle.meds.model.formatTime12h
import com.pillshuffle.meds.ui.components.AmbientGlowBackground
import com.pillshuffle.meds.ui.theme.CardGradientStyle
import com.pillshuffle.meds.ui.theme.FigmaCardStyles
import com.pillshuffle.meds.ui.theme.PillBoxTheme
import com.pillshuffle.meds.ui.theme.Round2CardStyles
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.abs

private enum class ShufflePhase {
    ROUND_1_GATHER,
    BETWEEN_ROUNDS,
    ROUND_2_CONFIRM,
    COMPLETED
}

private fun cardInstanceKey(phase: ShufflePhase, medication: Medication, index: Int): String =
    "${phase.name}_${medication.id}_$index"

@Composable
fun CardShuffleScreen(
    period: MedicationPeriod,
    foodTiming: FoodTiming,
    medications: List<Medication>,
    onAllRoundsCompleted: () -> Unit,
    onBack: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    var phase by remember { mutableStateOf(ShufflePhase.ROUND_1_GATHER) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var showWrongPillDialog by remember { mutableStateOf(false) }
    var completedTimeText by remember { mutableStateOf("") }

    // Targets ONLY one specific card key so clicking Next/Confirm moves strictly one medicine at a time.
    var swipeTargetCardKey by remember { mutableStateOf<String?>(null) }

    val haptics = LocalHapticFeedback.current

    val topGlow = when (phase) {
        ShufflePhase.ROUND_1_GATHER -> semantic.glowPrimary
        ShufflePhase.BETWEEN_ROUNDS -> semantic.glowWarm
        ShufflePhase.ROUND_2_CONFIRM, ShufflePhase.COMPLETED -> semantic.success
    }
    val bottomGlow = when (phase) {
        ShufflePhase.ROUND_1_GATHER -> semantic.glowWarm
        ShufflePhase.BETWEEN_ROUNDS -> semantic.success
        ShufflePhase.ROUND_2_CONFIRM, ShufflePhase.COMPLETED -> semantic.glowWarm
    }

    fun advanceCard(completedCardKey: String) {
        // Ignore stale duplicate callbacks
        val expectedMed = medications.getOrNull(currentIndex) ?: return
        val expectedKey = cardInstanceKey(phase, expectedMed, currentIndex)
        if (completedCardKey != expectedKey) return

        swipeTargetCardKey = null
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)

        if (currentIndex + 1 < medications.size) {
            currentIndex += 1
        } else {
            when (phase) {
                ShufflePhase.ROUND_1_GATHER -> {
                    phase = ShufflePhase.BETWEEN_ROUNDS
                }
                ShufflePhase.ROUND_2_CONFIRM -> {
                    completedTimeText = formatTime12h(LocalTime.now())
                    onAllRoundsCompleted()
                    phase = ShufflePhase.COMPLETED
                }
                else -> Unit
            }
        }
    }

    AmbientGlowBackground(
        topAccentColor = topGlow,
        bottomAccentColor = bottomGlow
    ) {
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
                    .widthIn(max = 540.dp)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                // Modern Material 3 Top Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FilledTonalButton(
                        onClick = onBack,
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = colors.secondaryContainer,
                            contentColor = colors.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Home",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(start = 10.dp)
                    ) {
                        Text(
                            text = period.displayName.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            letterSpacing = 1.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = foodTiming.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onBackground,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 2-Round Material 3 Segmented Stepper
                RoundStepperBanner(phase = phase)

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(
                    targetState = phase,
                    transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
                    modifier = Modifier.weight(1f),
                    label = "shufflePhase"
                ) { currentPhase ->
                    when (currentPhase) {
                        ShufflePhase.ROUND_1_GATHER, ShufflePhase.ROUND_2_CONFIRM -> {
                            val isRound2 = currentPhase == ShufflePhase.ROUND_2_CONFIRM
                            val safeIndex = currentIndex.coerceIn(0, (medications.size - 1).coerceAtLeast(0))
                            val activeMed = medications.getOrNull(safeIndex)
                            val activeCardKey = activeMed?.let { cardInstanceKey(currentPhase, it, safeIndex) }

                            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                val availableHeight = maxHeight
                                val availableWidth = maxWidth
                                val isTightViewport = availableHeight < 470.dp

                                // Reserve space for subtitle, dots, and bottom buttons when non-scrolling;
                                // on compact/zoomed/landscape viewports, allow vertical scroll with a full readable card!
                                val stackDepthStep = if (isTightViewport) 12.dp else 18.dp
                                val topHeadroom = stackDepthStep * 2 + 6.dp
                                val reservedChrome = if (safeIndex > 0 || isRound2) 215.dp else 155.dp
                                val computedCardHeight = if (isTightViewport) {
                                    320.dp
                                } else {
                                    (availableHeight - reservedChrome - topHeadroom).coerceIn(290.dp, 420.dp)
                                }
                                val computedCardWidth = availableWidth.coerceAtMost(440.dp)

                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .then(if (isTightViewport) Modifier.verticalScroll(rememberScrollState()) else Modifier),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isRound2) {
                                            "Check pill in hand matches the dose, then swipe"
                                        } else {
                                            "Pick up this medicine, then swipe for next"
                                        },
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = if (isRound2) semantic.success else colors.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    val remaining = medications.drop(safeIndex)
                                    val visibleStack = remaining.take(4)

                                    val deckModifier = if (isTightViewport) {
                                        Modifier
                                            .width(computedCardWidth)
                                            .height(computedCardHeight + topHeadroom)
                                            .padding(top = topHeadroom)
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    }

                                    Box(
                                        modifier = deckModifier,
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(computedCardWidth)
                                                .height(computedCardHeight + topHeadroom)
                                                .padding(top = topHeadroom),
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            for (depth in visibleStack.lastIndex downTo 0) {
                                                val med = visibleStack[depth]
                                                val absoluteIdx = safeIndex + depth
                                                val thisKey = cardInstanceKey(currentPhase, med, absoluteIdx)
                                                key(thisKey) {
                                                    StackedMedicationCard(
                                                        medication = med,
                                                        cardNumber = absoluteIdx + 1,
                                                        totalCards = medications.size,
                                                        depth = depth,
                                                        cardHeight = computedCardHeight,
                                                        stackDepthStep = stackDepthStep,
                                                        isRound2 = isRound2,
                                                        shouldSwipeOut = (depth == 0 && swipeTargetCardKey == thisKey),
                                                        onSwipedAway = { advanceCard(thisKey) }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Page indicator dots
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        medications.forEachIndexed { idx, _ ->
                                            val active = idx == safeIndex
                                            val done = idx < safeIndex
                                            val dotColor = when {
                                                active && isRound2 -> semantic.success
                                                active -> colors.primary
                                                done -> semantic.success.copy(alpha = 0.45f)
                                                else -> colors.outlineVariant
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .height(10.dp)
                                                    .width(if (active) 30.dp else 10.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Giant M3 Pill Primary Action Button (advances strictly ONE card per tap!)
                                    Button(
                                        onClick = {
                                            if (swipeTargetCardKey == null && activeCardKey != null) {
                                                swipeTargetCardKey = activeCardKey
                                            }
                                        },
                                        enabled = swipeTargetCardKey == null,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 60.dp),
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isRound2) semantic.success else colors.primary,
                                            contentColor = if (isRound2) semantic.onSuccess else colors.onPrimary
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isRound2) Icons.Rounded.Check else Icons.Rounded.SwipeRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = if (isRound2) {
                                                if (safeIndex == medications.lastIndex) {
                                                    "Confirm & Finish"
                                                } else {
                                                    "Yes, Correct • Next"
                                                }
                                            } else {
                                                if (safeIndex == medications.lastIndex) {
                                                    "Got Last Pill"
                                                } else {
                                                    "Got Pill • Next"
                                                }
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (safeIndex > 0 || isRound2) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            if (safeIndex > 0) {
                                                FilledTonalButton(
                                                    onClick = {
                                                        swipeTargetCardKey = null
                                                        currentIndex = (safeIndex - 1).coerceAtLeast(0)
                                                    },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 52.dp),
                                                    shape = CircleShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                    colors = ButtonDefaults.filledTonalButtonColors(
                                                        containerColor = colors.secondaryContainer,
                                                        contentColor = colors.onSecondaryContainer
                                                    )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Refresh,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Previous",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }

                                            if (isRound2) {
                                                FilledTonalButton(
                                                    onClick = { showWrongPillDialog = true },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 52.dp),
                                                    shape = CircleShape,
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                                    colors = ButtonDefaults.filledTonalButtonColors(
                                                        containerColor = colors.errorContainer,
                                                        contentColor = colors.onErrorContainer
                                                    )
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.WarningAmber,
                                                        contentDescription = null,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "Wrong Pill?",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (isTightViewport) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                    }
                                }
                            }
                        }

                        ShufflePhase.BETWEEN_ROUNDS -> {
                            BetweenRoundsPanel(
                                medications = medications,
                                period = period,
                                foodTiming = foodTiming,
                                onStartRound2 = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    swipeTargetCardKey = null
                                    currentIndex = 0
                                    phase = ShufflePhase.ROUND_2_CONFIRM
                                },
                                onRestartRound1 = {
                                    swipeTargetCardKey = null
                                    currentIndex = 0
                                    phase = ShufflePhase.ROUND_1_GATHER
                                }
                            )
                        }

                        ShufflePhase.COMPLETED -> {
                            CompletionCelebrationPanel(
                                medications = medications,
                                period = period,
                                foodTiming = foodTiming,
                                completedTimeText = completedTimeText,
                                onBackHome = onBack
                            )
                        }
                    }
                }
            }
        }
    }

    if (showWrongPillDialog) {
        val currentMed = medications.getOrNull(currentIndex)
        AlertDialog(
            onDismissRequest = { showWrongPillDialog = false },
            containerColor = colors.surfaceContainerLowest,
            shape = RoundedCornerShape(32.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.errorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = colors.error,
                        modifier = Modifier.size(36.dp)
                    )
                }
            },
            title = {
                Text(
                    text = "Pause & Double-Check",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Do NOT take this pill if you are unsure.",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.error,
                        fontWeight = FontWeight.Bold
                    )
                    if (currentMed != null) {
                        Text(
                            text = "Expected medicine:\n${currentMed.name} — ${currentMed.formattedDosage}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface
                        )
                    }
                    Text(
                        text = "Check the bottle label carefully, or call a family member or pharmacist before taking it.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWrongPillDialog = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                    shape = CircleShape
                ) {
                    Text("Resume Checking", style = MaterialTheme.typography.titleMedium)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showWrongPillDialog = false
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp),
                    shape = CircleShape
                ) {
                    Text("Stop & Go Back Home", style = MaterialTheme.typography.titleMedium)
                }
            }
        )
    }
}

@Composable
private fun RoundStepperBanner(phase: ShufflePhase) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    val round1Done = phase != ShufflePhase.ROUND_1_GATHER
    val round2Active = phase == ShufflePhase.ROUND_2_CONFIRM || phase == ShufflePhase.COMPLETED
    val round2Done = phase == ShufflePhase.COMPLETED

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StepPill(
            modifier = Modifier.weight(1f),
            stepNumber = "1",
            label = "Gather",
            active = phase == ShufflePhase.ROUND_1_GATHER,
            done = round1Done,
            activeContainer = colors.primaryContainer,
            activeContent = colors.onPrimaryContainer,
            activeBadge = colors.primary,
            activeBadgeText = colors.onPrimary
        )
        StepPill(
            modifier = Modifier.weight(1f),
            stepNumber = "2",
            label = "Confirm",
            active = round2Active && !round2Done,
            done = round2Done,
            activeContainer = semantic.successContainer,
            activeContent = semantic.onSuccessContainer,
            activeBadge = semantic.success,
            activeBadgeText = semantic.onSuccess
        )
    }
}

@Composable
private fun StepPill(
    modifier: Modifier,
    stepNumber: String,
    label: String,
    active: Boolean,
    done: Boolean,
    activeContainer: Color,
    activeContent: Color,
    activeBadge: Color,
    activeBadgeText: Color
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    val bgColor = when {
        done -> semantic.successContainer
        active -> activeContainer
        else -> colors.surfaceContainerLow
    }
    val borderColor = when {
        done -> semantic.success.copy(alpha = 0.55f)
        active -> activeBadge
        else -> colors.outlineVariant
    }
    val textColor = when {
        done -> semantic.onSuccessContainer
        active -> activeContent
        else -> colors.onSurfaceVariant
    }

    Surface(
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(if (active) 2.dp else 1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            done -> semantic.success
                            active -> activeBadge
                            else -> colors.surfaceContainerHighest
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (done) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = semantic.onSuccess,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = stepNumber,
                        color = if (active) activeBadgeText else colors.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = textColor,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StackedMedicationCard(
    medication: Medication,
    cardNumber: Int,
    totalCards: Int,
    depth: Int,
    cardHeight: Dp,
    stackDepthStep: Dp,
    isRound2: Boolean,
    shouldSwipeOut: Boolean,
    onSwipedAway: () -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val isTopCard = depth == 0
    val isCompact = cardHeight < 330.dp
    val dragOffsetX = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }
    var dismissed by remember { mutableStateOf(false) }

    val targetScale = when (depth) {
        0 -> 1.00f
        1 -> 0.93f
        2 -> 0.86f
        else -> 0.79f
    }
    val targetOffsetY = -stackDepthStep * depth.coerceAtMost(3)
    val targetRotation = when (depth) {
        0 -> 0f
        1 -> -1.6f
        2 -> 2.2f
        else -> -2.4f
    }
    val targetDepthTint = when (depth) {
        0 -> 0.0f
        1 -> 0.12f
        2 -> 0.24f
        else -> 0.36f
    }

    val stackSpring = spring<Float>(
        dampingRatio = 0.68f,
        stiffness = Spring.StiffnessMediumLow
    )
    val animatedScale by animateFloatAsState(targetScale, animationSpec = stackSpring, label = "cardScale")
    val animatedOffsetY by animateDpAsState(
        targetOffsetY,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow),
        label = "cardOffsetY"
    )
    val animatedRotation by animateFloatAsState(targetRotation, animationSpec = stackSpring, label = "cardRot")
    val animatedDepthTint by animateFloatAsState(targetDepthTint, animationSpec = tween(240), label = "cardTint")

    val style: CardGradientStyle = remember(medication.colorIndex, cardNumber, isRound2) {
        if (isRound2) {
            Round2CardStyles[(medication.colorIndex + cardNumber) % Round2CardStyles.size]
        } else {
            FigmaCardStyles[(medication.colorIndex + cardNumber - 1) % FigmaCardStyles.size]
        }
    }

    val swipeThresholdPx = with(density) { 100.dp.toPx() }
    val flyOutPx = with(density) { 460.dp.toPx() }

    fun animateFlyOut(direction: Float = 1f) {
        if (dismissed) return
        dismissed = true
        scope.launch {
            launch {
                dragOffsetX.animateTo(
                    targetValue = direction * flyOutPx,
                    animationSpec = tween(durationMillis = 260)
                )
            }
            launch {
                dragOffsetY.animateTo(
                    targetValue = 40f,
                    animationSpec = tween(durationMillis = 260)
                )
            }
        }.invokeOnCompletion {
            onSwipedAway()
        }
    }

    LaunchedEffect(shouldSwipeOut) {
        if (isTopCard && shouldSwipeOut) {
            animateFlyOut(1f)
        }
    }

    val dragFraction = (abs(dragOffsetX.value) / swipeThresholdPx).coerceIn(0f, 1f)
    val liveScale = if (isTopCard) animatedScale + (0.03f * dragFraction) else animatedScale
    val liveRotation = if (isTopCard) animatedRotation + (dragOffsetX.value / 28f).coerceIn(-18f, 18f) else animatedRotation
    val liveAlpha = if (dismissed) (1f - (abs(dragOffsetX.value) / flyOutPx)).coerceIn(0f, 1f) else 1f

    val cardModifier = Modifier
        .fillMaxWidth()
        .height(cardHeight)
        .graphicsLayer {
            translationX = if (isTopCard) dragOffsetX.value else 0f
            translationY = animatedOffsetY.toPx() + if (isTopCard) dragOffsetY.value else 0f
            scaleX = liveScale
            scaleY = liveScale
            rotationZ = liveRotation
            alpha = liveAlpha
        }
        .then(
            if (isTopCard) {
                Modifier.pointerInput(medication.id, isRound2) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(dragOffsetX.value) >= swipeThresholdPx) {
                                val dir = if (dragOffsetX.value >= 0f) 1f else -1f
                                animateFlyOut(dir)
                            } else {
                                scope.launch {
                                    launch { dragOffsetX.animateTo(0f, spring(0.7f, Spring.StiffnessMedium)) }
                                    launch { dragOffsetY.animateTo(0f, spring(0.7f, Spring.StiffnessMedium)) }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                launch { dragOffsetX.animateTo(0f, spring(0.7f, Spring.StiffnessMedium)) }
                                launch { dragOffsetY.animateTo(0f, spring(0.7f, Spring.StiffnessMedium)) }
                            }
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                dragOffsetX.snapTo(dragOffsetX.value + dragAmount)
                                dragOffsetY.snapTo(-abs(dragOffsetX.value) * 0.04f)
                            }
                        }
                    )
                }
            } else {
                Modifier
            }
        )

    Box(
        modifier = cardModifier
            .shadow(
                elevation = if (isTopCard) 12.dp else 4.dp,
                shape = RoundedCornerShape(30.dp),
                ambientColor = style.endColor,
                spotColor = style.endColor
            )
            .clip(RoundedCornerShape(30.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(style.startColor, style.endColor),
                    start = Offset(0f, 0f),
                    end = Offset(900f, 1100f)
                )
            )
            .border(
                width = 1.5.dp,
                color = Color(0x52FFFFFF),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringCenter = Offset(size.width * 0.72f, size.height * 0.62f)
            drawCircle(
                color = style.ringColor,
                radius = size.minDimension * 0.30f,
                center = ringCenter,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = style.ringColor,
                radius = size.minDimension * 0.45f,
                center = ringCenter,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cardHeight * 0.45f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x52FFFFFF), Color.Transparent)
                    )
                )
        )

        val cardPadding = if (isCompact) 16.dp else 22.dp
        val indexFontSize = if (isCompact) 44.sp else 62.sp
        val nameFontSize = if (isCompact) 26.sp else 34.sp
        val doseFontSize = if (isCompact) 19.sp else 23.sp
        val noteFontSize = if (isCompact) 16.sp else 19.sp
        val actionButtonSize = if (isCompact) 54.dp else 62.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(cardPadding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Row: Card index + Dosage & Food Timing badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = cardNumber.toString().padStart(2, '0'),
                        fontSize = indexFontSize,
                        lineHeight = indexFontSize,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2.5).sp,
                        color = style.contentColor,
                        maxLines = 1
                    )
                    Text(
                        text = "of $totalCards",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = style.secondaryContentColor,
                        maxLines = 1
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(style.chipBackground)
                            .border(2.dp, style.chipBorder, CircleShape)
                            .padding(horizontal = if (isCompact) 14.dp else 18.dp, vertical = if (isCompact) 6.dp else 9.dp)
                    ) {
                        Text(
                            text = medication.formattedDosage,
                            fontSize = doseFontSize,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.contentColor,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(style.chipBackground)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = medication.foodTiming.displayName.uppercase(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            color = style.contentColor,
                            maxLines = 1
                        )
                    }
                }
            }

            // Round 2 Safety Callout (compact-safe!)
            if (isRound2) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0x26072112),
                    border = BorderStroke(1.5.dp, Color(0x55072112))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = if (isCompact) 8.dp else 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = style.contentColor,
                            modifier = Modifier.size(if (isCompact) 22.dp else 26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ROUND 2: Verify ${medication.formattedDosage} pill",
                            style = if (isCompact) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = style.contentColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom Row: Medication Name, Note + Circular Arrow/Check Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 10.dp)
                ) {
                    Text(
                        text = medication.name,
                        fontSize = nameFontSize,
                        lineHeight = (nameFontSize.value + 4f).sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.6).sp,
                        color = style.contentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = medication.note.ifBlank {
                            if (isRound2) "Confirm dose & swallow with water" else "Take ${medication.formattedDosage} • ${medication.foodTiming.displayName}"
                        },
                        fontSize = noteFontSize,
                        lineHeight = (noteFontSize.value + 5f).sp,
                        fontWeight = FontWeight.Medium,
                        color = style.secondaryContentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(actionButtonSize)
                        .clip(CircleShape)
                        .background(style.chipBackground)
                        .border(2.dp, style.chipBorder, CircleShape)
                        .clickable(enabled = isTopCard && !dismissed) { animateFlyOut(1f) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRound2) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = if (isRound2) "Confirm medication" else "Next medication",
                        tint = style.contentColor,
                        modifier = Modifier.size(if (isCompact) 26.dp else 30.dp)
                    )
                }
            }
        }

        if (isTopCard && dragFraction > 0.15f) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color(0xE614121C).copy(alpha = 0.88f * dragFraction))
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Text(
                    text = if (isRound2) "✓ CONFIRMED" else "NEXT PILL →",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (animatedDepthTint > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = animatedDepthTint))
            )
        }
    }
}

@Composable
private fun BetweenRoundsPanel(
    medications: List<Medication>,
    period: MedicationPeriod,
    foodTiming: FoodTiming,
    onStartRound2: () -> Unit,
    onRestartRound1: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(semantic.warningContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = semantic.warning,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Round 1 Complete!",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Now let's double-check all ${medications.size} medication(s) for ${period.displayName} (${foodTiming.displayName}) one by one before you swallow.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLowest,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "PILLS TO DOUBLE-CHECK",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        letterSpacing = 1.4.sp
                    )
                    medications.forEachIndexed { idx, med ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}. ${med.name}",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryContainer
                            ) {
                                Text(
                                    text = med.formattedDosage,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onStartRound2,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = semantic.success,
                    contentColor = semantic.onSuccess
                )
            ) {
                Text(
                    text = "Start Round 2 Confirm",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(10.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp)
                )
            }

            FilledTonalButton(
                onClick = onRestartRound1,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                shape = CircleShape
            ) {
                Text(
                    text = "Review Round 1 Again",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CompletionCelebrationPanel(
    medications: List<Medication>,
    period: MedicationPeriod,
    foodTiming: FoodTiming,
    completedTimeText: String,
    onBackHome: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = PillBoxTheme.semantic

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(semantic.successContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "All medications taken",
                    tint = semantic.success,
                    modifier = Modifier.size(58.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "All Done!",
                style = MaterialTheme.typography.displayMedium,
                color = semantic.success
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${period.displayName} • ${foodTiming.displayName}",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Confirmed at $completedTimeText",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = semantic.successContainer
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = semantic.success,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Reminders for this medication sequence are paused for today.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = semantic.onSuccessContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLowest,
                shadowElevation = 2.dp,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CONFIRMED MEDICATIONS",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.success,
                        letterSpacing = 1.4.sp
                    )
                    medications.forEach { med ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = semantic.success,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = med.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface
                                )
                            }
                            Text(
                                text = med.formattedDosage,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurfaceVariant,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBackHome,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Text(
                text = "Back to Home Screen",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
