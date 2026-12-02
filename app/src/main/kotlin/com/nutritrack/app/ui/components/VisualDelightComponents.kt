package com.nutritrack.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.LoggedMealItem
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.NaturalLanguageMealParser
import com.nutritrack.app.data.NutritionGoals
import com.nutritrack.app.data.NutritionReportExporter
import com.nutritrack.app.data.WeightLogEntry
import com.nutritrack.app.ui.theme.LocalNutriColors
import com.nutritrack.app.ui.theme.LocalUseMetricUnits
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryContainerOrange
import com.nutritrack.app.ui.theme.TabularNumeralStyle
import com.nutritrack.app.ui.theme.TertiaryContainerBlue
import com.nutritrack.app.ui.theme.UnitFormatter
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

/**
 * Odometer-style rolling animated integer display with tabular numerals.
 */
@Composable
fun AnimatedCounterText(
    count: Int,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 22.sp,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    color: Color = MaterialTheme.colorScheme.onSurface,
    suffix: String = ""
) {
    val formatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    AnimatedContent(
        targetState = count,
        transitionSpec = {
            if (targetState >= initialState) {
                (slideInVertically(tween(260)) { -it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutVertically(tween(220)) { it / 2 } + fadeOut(tween(180)))
            } else {
                (slideInVertically(tween(260)) { it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutVertically(tween(220)) { -it / 2 } + fadeOut(tween(180)))
            }
        },
        label = "odometer_counter",
        modifier = modifier
    ) { target ->
        Text(
            text = "${formatter.format(target)}$suffix",
            style = TabularNumeralStyle.merge(
                TextStyle(
                    fontSize = fontSize,
                    fontWeight = fontWeight,
                    color = color
                )
            ),
            maxLines = 1
        )
    }
}

/**
 * Lightweight celebratory confetti particle burst overlay when hitting daily goals.
 */
@Composable
fun CelebrationConfettiOverlay(
    visible: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!visible) return

    val particles = remember {
        val colors = listOf(
            Color(0xFF00C896),
            Color(0xFFFEA619),
            Color(0xFF38BDF8),
            Color(0xFFFF6B5B),
            Color(0xFFA78BFA),
            Color(0xFFFDE047)
        )
        List(44) { idx ->
            val rnd = Random(idx * 31 + 7)
            ConfettiParticle(
                startX = rnd.nextFloat(),
                velocityX = (rnd.nextFloat() - 0.5f) * 0.45f,
                velocityY = 0.45f + rnd.nextFloat() * 0.65f,
                size = 6f + rnd.nextFloat() * 8f,
                color = colors[idx % colors.size],
                phase = rnd.nextFloat() * 6.28f
            )
        }
    }

    var progress by remember { mutableStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "confetti_progress"
    )

    LaunchedEffect(Unit) {
        progress = 1f
        delay(1600)
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val alpha = (1f - animatedProgress * 0.85f).coerceIn(0f, 1f)
        particles.forEach { p ->
            val x = (p.startX + p.velocityX * animatedProgress) * size.width +
                sin(animatedProgress * 10f + p.phase) * 14f
            val y = (animatedProgress * p.velocityY) * size.height * 0.75f
            drawCircle(
                color = p.color.copy(alpha = alpha),
                radius = p.size * (1f - animatedProgress * 0.3f),
                center = Offset(x, y)
            )
        }
    }
}

private data class ConfettiParticle(
    val startX: Float,
    val velocityX: Float,
    val velocityY: Float,
    val size: Float,
    val color: Color,
    val phase: Float
)

/**
 * Smooth shimmer skeleton loader for Search results while remote databases respond.
 */
@Composable
fun FoodCardShimmer(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val offset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val shimmerColors = listOf(
        MaterialTheme.colorScheme.surfaceContainerLow,
        MaterialTheme.colorScheme.surfaceContainerHigh,
        MaterialTheme.colorScheme.surfaceContainerLow
    )
    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(offset, 0f),
        end = Offset(offset + 300f, 120f)
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(brush)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(brush)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(11.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(brush)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(3) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(16.dp)
                                .clip(CircleShape)
                                .background(brush)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive Water Wave Hydration Card with animated dual sine-wave liquid fill & haptic quick-add buttons.
 */
@Composable
fun WaterWaveHydrationCard(
    waterMl: Int,
    targetMl: Int,
    onAddWater: (Int) -> Unit,
    onGoalReached: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val nutriColors = LocalNutriColors.current
    val useMetric = LocalUseMetricUnits.current
    val haptic = LocalHapticFeedback.current

    val targetSafe = targetMl.coerceAtLeast(500)
    val fraction = (waterMl.toFloat() / targetSafe).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = fraction,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "water_fill"
    )

    val waveTransition = rememberInfiniteTransition(label = "water_wave")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    val reachedGoal = waterMl >= targetSafe

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Hydration: ${UnitFormatter.formatFluid(waterMl, useMetric)} of ${UnitFormatter.formatFluid(targetSafe, useMetric)}"
            },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Animated dual sine-wave water background
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                if (animatedFill > 0.01f) {
                    val waterTop = size.height * (1f - animatedFill * 0.88f)
                    val amplitude = 7.dp.toPx()

                    val backPath = Path().apply {
                        moveTo(0f, size.height)
                        var x = 0f
                        while (x <= size.width) {
                            val y = waterTop + sin((x / size.width) * 2f * PI + wavePhase + 1.4f).toFloat() * amplitude
                            lineTo(x, y)
                            x += 12f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(backPath, color = nutriColors.waterWaveLight.copy(alpha = 0.14f))

                    val frontPath = Path().apply {
                        moveTo(0f, size.height)
                        var x = 0f
                        while (x <= size.width) {
                            val y = waterTop + sin((x / size.width) * 2.2f * PI - wavePhase).toFloat() * amplitude
                            lineTo(x, y)
                            x += 12f
                        }
                        lineTo(size.width, size.height)
                        close()
                    }
                    drawPath(frontPath, color = nutriColors.waterAccent.copy(alpha = 0.16f))
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = nutriColors.waterCardBg
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = null,
                                    tint = nutriColors.waterAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Hydration",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (reachedGoal) {
                                    Surface(
                                        shape = CircleShape,
                                        color = nutriColors.waterCardBg
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                tint = nutriColors.waterAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "Goal Met!",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = nutriColors.waterAccent
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = "${UnitFormatter.formatFluid(waterMl, useMetric)} / ${UnitFormatter.formatFluid(targetSafe, useMetric)} • ${(fraction * 100).roundToInt()}%",
                                style = TabularNumeralStyle.merge(
                                    TextStyle(
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                )
                            )
                        }
                    }

                    AnimatedCounterText(
                        count = if (useMetric) waterMl else (waterMl * 0.033814).roundToInt(),
                        suffix = if (useMetric) " ml" else " oz",
                        fontSize = 17.sp,
                        color = nutriColors.waterAccent
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val quickAmounts = listOf(250 to "+250ml", 500 to "+500ml", -250 to "-250ml")
                    quickAmounts.forEach { (deltaMl, metricLabel) ->
                        val label = if (useMetric) metricLabel else {
                            val oz = (deltaMl * 0.033814).roundToInt()
                            if (oz > 0) "+${oz} fl oz" else "${oz} fl oz"
                        }
                        val isPositive = deltaMl > 0
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = isPositive || waterMl > 0) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val wasBelow = waterMl < targetSafe
                                    onAddWater(deltaMl)
                                    if (wasBelow && waterMl + deltaMl >= targetSafe) {
                                        onGoalReached()
                                    }
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isPositive) nutriColors.waterCardBg else MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPositive) nutriColors.waterAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Visual Intermittent Fasting Timer Card with circular arc, live countdown, and metabolic stage badge.
 */
@Composable
fun IntermittentFastingCard(
    fastingStartEpochMs: Long?,
    targetHours: Int,
    onStartFast: (Int) -> Unit,
    onEndFast: () -> Unit,
    onChangeTargetHours: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val nutriColors = LocalNutriColors.current
    val haptic = LocalHapticFeedback.current
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(fastingStartEpochMs) {
        while (fastingStartEpochMs != null) {
            nowMs = System.currentTimeMillis()
            delay(30_000L)
        }
    }

    val isFasting = fastingStartEpochMs != null
    val elapsedMs = if (fastingStartEpochMs != null) (nowMs - fastingStartEpochMs).coerceAtLeast(0L) else 0L
    val targetMs = targetHours.coerceAtLeast(12) * 3_600_000L
    val progress = (elapsedMs.toFloat() / targetMs.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "fasting_arc"
    )

    val elapsedHours = (elapsedMs / 3_600_000L).toInt()
    val elapsedMins = ((elapsedMs % 3_600_000L) / 60_000L).toInt()
    val stageLabel = when {
        !isFasting -> "Ready to Fast"
        elapsedHours < 4 -> "Digesting"
        elapsedHours < 12 -> "Blood Sugar Stabilizing"
        elapsedHours < 16 -> "Fat Burning"
        else -> "Deep Autophagy / Ketosis"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(modifier = Modifier.size(62.dp), contentAlignment = Alignment.Center) {
                    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 6.dp.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = trackColor,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        if (animatedProgress > 0f) {
                            drawArc(
                                color = nutriColors.fastingAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = nutriColors.fastingAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Fasting Timer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(shape = CircleShape, color = nutriColors.fastingCardBg) {
                            Text(
                                text = "${targetHours}:${24 - targetHours.coerceAtMost(23)}",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = nutriColors.fastingAccent
                            )
                        }
                    }
                    Text(
                        text = if (isFasting) "${elapsedHours}h ${elapsedMins}m elapsed • $stageLabel" else "Tap Start to track your fasting window",
                        style = TabularNumeralStyle.merge(
                            TextStyle(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    )
                }

                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (isFasting) onEndFast() else onStartFast(targetHours)
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFasting) MaterialTheme.colorScheme.error else nutriColors.fastingAccent
                    )
                ) {
                    Icon(
                        imageVector = if (isFasting) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isFasting) "End" else "Start", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (!isFasting) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(14 to "14:10", 16 to "16:8", 18 to "18:6", 20 to "20:4").forEach { (hrs, label) ->
                        FilterChip(
                            selected = targetHours == hrs,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onChangeTargetHours(hrs)
                            },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }
    }
}

/**
 * Adaptive TDEE Coach Card: estimates real-world daily expenditure from recent calorie intake + weight trend.
 */
@Composable
fun AdaptiveTdeeCoachCard(
    allLoggedMeals: List<LoggedMealItem>,
    weightHistory: List<WeightLogEntry>,
    goals: NutritionGoals,
    modifier: Modifier = Modifier
) {
    val today = remember { LocalDate.now() }
    val last14Days = remember(today) { (0..13).map { today.minusDays(it.toLong()).toString() }.toSet() }
    val recentMeals = remember(allLoggedMeals, last14Days) { allLoggedMeals.filter { it.dateIso in last14Days } }
    val loggedDaysCount = remember(recentMeals) { recentMeals.map { it.dateIso }.distinct().size }
    val avgIntake = remember(recentMeals, loggedDaysCount) {
        if (loggedDaysCount > 0) recentMeals.sumOf { it.totalCalories } / loggedDaysCount else 0
    }

    val sortedWeights = remember(weightHistory) { weightHistory.sortedBy { it.dateIso } }
    val estimatedTdee = remember(avgIntake, sortedWeights, loggedDaysCount, goals) {
        if (loggedDaysCount >= 3 && sortedWeights.size >= 2) {
            val oldest = sortedWeights.first()
            val newest = sortedWeights.last()
            val deltaKg = newest.weightKg - oldest.weightKg
            val days = java.time.temporal.ChronoUnit.DAYS.between(
                runCatching { LocalDate.parse(oldest.dateIso) }.getOrDefault(today.minusDays(7)),
                runCatching { LocalDate.parse(newest.dateIso) }.getOrDefault(today)
            ).coerceAtLeast(1L)
            val dailySurplus = ((deltaKg * 7700.0) / days.toDouble()).roundToInt()
            (avgIntake - dailySurplus).coerceIn(1200, 4500)
        } else {
            goals.baseCalorieRequirement
        }
    }

    val deltaFromFormula = estimatedTdee - goals.baseCalorieRequirement
    val insight = when {
        loggedDaysCount < 3 || sortedWeights.size < 2 ->
            "Log meals for 3+ days & 2+ weigh-ins to unlock adaptive TDEE calibration (currently using Mifflin-St Jeor estimate: ${goals.baseCalorieRequirement} kcal/day)."
        deltaFromFormula > 80 ->
            "Your real-world expenditure is ~+$deltaFromFormula kcal/day higher than formula estimates. You have extra room to fuel recovery!"
        deltaFromFormula < -80 ->
            "Your observed expenditure is ~${-deltaFromFormula} kcal/day lower than formula estimates. Consider a gentle calorie trim or extra daily steps."
        else ->
            "Your estimated TDEE ($estimatedTdee kcal/day) aligns closely with your formula baseline. Stay consistent!"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Adaptive TDEE Coach",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "$estimatedTdee kcal/day",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Text(
                text = insight,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Shareable Weekly Recap & CSV Export Card.
 */
@Composable
fun WeeklyRecapShareCard(
    allLoggedMeals: List<LoggedMealItem>,
    waterByDateMl: Map<String, Int>,
    weightHistory: List<WeightLogEntry>,
    goals: NutritionGoals,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val today = remember { LocalDate.now() }
    val dates = remember(today) { (0..6).map { today.minusDays(it.toLong()).toString() }.toSet() }
    val weekMeals = remember(allLoggedMeals, dates) { allLoggedMeals.filter { it.dateIso in dates } }
    val activeDays = remember(weekMeals) { weekMeals.map { it.dateIso }.distinct().size }
    val avgKcal = if (activeDays > 0) weekMeals.sumOf { it.totalCalories } / activeDays else 0
    val avgProtein = if (activeDays > 0) (weekMeals.sumOf { it.totalProteinGrams } / activeDays).roundToInt() else 0

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-Day Recap & Reports",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$activeDays/7 active days",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Avg Calories", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$avgKcal kcal", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Avg Protein", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${avgProtein}g", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val recap = NutritionReportExporter.buildWeeklyRecapText(allLoggedMeals, waterByDateMl, goals)
                        NutritionReportExporter.shareTextReport(context, "NutriTrack Weekly Recap", recap)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share Recap", fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        val csv = NutritionReportExporter.buildCsvReport(allLoggedMeals, waterByDateMl, weightHistory, 30)
                        NutritionReportExporter.shareTextReport(context, "NutriTrack 30-Day CSV Report", csv)
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Export CSV", fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * Interactive Smooth Cubic Bézier Weight & Moving-Average Trend Chart with drag-to-scrub tooltip.
 */
@Composable
fun SmoothBezierWeightChart(
    history: List<WeightLogEntry>,
    targetWeightKg: Double,
    modifier: Modifier = Modifier
) {
    val useMetric = LocalUseMetricUnits.current
    val sorted = remember(history) { history.sortedBy { it.dateIso }.takeLast(30) }
    if (sorted.size < 2) return

    var selectedIndex by remember(sorted) { mutableIntStateOf(sorted.lastIndex) }
    val primary = MaterialTheme.colorScheme.primary
    val secondary = SecondaryContainerOrange
    val surfaceVariant = MaterialTheme.colorScheme.outlineVariant

    val minW = remember(sorted, targetWeightKg) {
        (minOf(sorted.minOf { it.weightKg }, targetWeightKg) - 1.5).coerceAtLeast(20.0)
    }
    val maxW = remember(sorted, targetWeightKg) {
        maxOf(sorted.maxOf { it.weightKg }, targetWeightKg) + 1.5
    }
    val range = (maxW - minW).coerceAtLeast(1.0)

    // 7-point rolling moving average
    val trendWeights = remember(sorted) {
        sorted.indices.map { i ->
            val window = sorted.subList((i - 6).coerceAtLeast(0), i + 1)
            window.map { it.weightKg }.average()
        }
    }

    val selectedEntry = sorted.getOrNull(selectedIndex.coerceIn(0, sorted.lastIndex))

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (selectedEntry != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = selectedEntry.dateIso,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = UnitFormatter.formatWeight(selectedEntry.weightKg, useMetric),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Text(
                        text = "Goal: ${UnitFormatter.formatWeight(targetWeightKg, useMetric)}",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(155.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f))
                .pointerInput(sorted) {
                    detectTapGestures { offset ->
                        val idx = ((offset.x / size.width.coerceAtLeast(1)) * (sorted.lastIndex))
                            .roundToInt()
                            .coerceIn(0, sorted.lastIndex)
                        selectedIndex = idx
                    }
                }
                .pointerInput(sorted) {
                    detectHorizontalDragGestures { change, _ ->
                        val idx = ((change.position.x / size.width.coerceAtLeast(1)) * (sorted.lastIndex))
                            .roundToInt()
                            .coerceIn(0, sorted.lastIndex)
                        selectedIndex = idx
                    }
                }
        ) {
            val padX = 16.dp.toPx()
            val padY = 18.dp.toPx()
            val chartW = (size.width - padX * 2).coerceAtLeast(1f)
            val chartH = (size.height - padY * 2).coerceAtLeast(1f)

            fun xFor(index: Int): Float =
                padX + (index.toFloat() / sorted.lastIndex.coerceAtLeast(1)) * chartW

            fun yFor(weight: Double): Float =
                padY + ((maxW - weight) / range).toFloat() * chartH

            // Target weight dashed line
            val goalY = yFor(targetWeightKg)
            drawLine(
                color = secondary.copy(alpha = 0.65f),
                start = Offset(padX, goalY),
                end = Offset(size.width - padX, goalY),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            )

            // Smooth cubic Bézier trend path
            val points = trendWeights.mapIndexed { idx, w -> Offset(xFor(idx), yFor(w)) }
            val linePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    val midX = (prev.x + curr.x) / 2f
                    cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                }
            }

            // Soft gradient fill under curve
            val fillPath = Path().apply {
                addPath(linePath)
                lineTo(points.last().x, size.height - padY)
                lineTo(points.first().x, size.height - padY)
                close()
            }
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.24f), Color.Transparent),
                    startY = padY,
                    endY = size.height - padY
                )
            )

            drawPath(
                path = linePath,
                color = primary,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )

            // Raw weigh-in dots
            sorted.forEachIndexed { idx, entry ->
                val cx = xFor(idx)
                val cy = yFor(entry.weightKg)
                val isSelected = idx == selectedIndex
                if (isSelected) {
                    drawLine(
                        color = surfaceVariant,
                        start = Offset(cx, padY),
                        end = Offset(cx, size.height - padY),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawCircle(color = primary.copy(alpha = 0.25f), radius = 10.dp.toPx(), center = Offset(cx, cy))
                }
                drawCircle(
                    color = if (isSelected) primary else primary.copy(alpha = 0.6f),
                    radius = if (isSelected) 5.dp.toPx() else 3.dp.toPx(),
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

/**
 * Natural Language Quick-Log Dialog: type e.g. "2 eggs and 150g chicken breast, 1 banana"
 * and log all matched foods to a meal slot in one tap.
 */
@Composable
fun NaturalLanguageQuickLogDialog(
    catalog: List<FoodItem>,
    initialSlot: MealSlot = MealSlot.LUNCH,
    onDismiss: () -> Unit,
    onLogParsedItems: (List<Pair<FoodItem, Double>>, MealSlot) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    var selectedSlot by remember { mutableStateOf(initialSlot) }
    val haptic = LocalHapticFeedback.current

    val parsed = remember(inputText, catalog) {
        NaturalLanguageMealParser.parse(inputText, catalog)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text("Smart Quick-Log", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Describe your meal naturally (e.g., \"2 eggs and 150g chicken breast, 1 banana\"):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("150g salmon and 100g avocado") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName.take(5), fontSize = 10.sp) }
                        )
                    }
                }
                AnimatedVisibility(visible = parsed.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Matched ${parsed.size} item${if (parsed.size > 1) "s" else ""}:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        parsed.take(5).forEach { entry ->
                            val kcal = (entry.food.calories * entry.portions).roundToInt()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${entry.food.name} (${entry.portions}x)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "$kcal kcal",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLogParsedItems(parsed.map { it.food to it.portions }, selectedSlot)
                    onDismiss()
                },
                enabled = parsed.isNotEmpty()
            ) {
                Text("Log All (${parsed.sumOf { (it.food.calories * it.portions).roundToInt() }} kcal)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Dialog allowing users to configure which cards appear on the Diary Overview screen,
 * with quick presets (Minimal / Balanced / Show All) and individual toggles.
 */
@Composable
fun CustomizeOverviewCardsDialog(
    config: com.nutritrack.app.data.OverviewCardsConfig,
    onUpdateConfig: (com.nutritrack.app.data.OverviewCardsConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val items = listOf(
        Triple("Calories & Macro Rings", "Daily remaining kcal, P/C/F rings & ratio donut", config.showCalorieMacroRings) to
            { v: Boolean -> onUpdateConfig(config.copy(showCalorieMacroRings = v)) },
        Triple("Hydration (Water Wave)", "Interactive liquid fill card & quick +250ml/+500ml", config.showHydration) to
            { v: Boolean -> onUpdateConfig(config.copy(showHydration = v)) },
        Triple("Key Micronutrients", "Fiber, sodium, potassium, vitamins & minerals", config.showMicronutrients) to
            { v: Boolean -> onUpdateConfig(config.copy(showMicronutrients = v)) },
        Triple("Weekly Calorie Bank", "7-day rolling calorie deficit/surplus balance", config.showWeeklyCalorieBank) to
            { v: Boolean -> onUpdateConfig(config.copy(showWeeklyCalorieBank = v)) },
        Triple("Intermittent Fasting Timer", "16:8 / 18:6 fasting arc & metabolic stage", config.showFastingTimer) to
            { v: Boolean -> onUpdateConfig(config.copy(showFastingTimer = v)) },
        Triple("Adaptive TDEE Coach", "14-day expenditure estimate from intake & weight", config.showAdaptiveTdeeCoach) to
            { v: Boolean -> onUpdateConfig(config.copy(showAdaptiveTdeeCoach = v)) },
        Triple("7-Day Recap & CSV Reports", "Weekly summary stats & share/export tools", config.showWeeklyRecap) to
            { v: Boolean -> onUpdateConfig(config.copy(showWeeklyRecap = v)) },
        Triple("Active Exercise & Workouts", "Logged workouts & Health Connect calories burned", config.showActiveExercise) to
            { v: Boolean -> onUpdateConfig(config.copy(showActiveExercise = v)) }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Customize Overview", fontWeight = FontWeight.Bold)
                Text(
                    text = "${config.visibleCount} of 8 cards visible",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = config.visibleCount <= 2,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateConfig(
                                com.nutritrack.app.data.OverviewCardsConfig(
                                    showCalorieMacroRings = true,
                                    showHydration = true,
                                    showMicronutrients = false,
                                    showWeeklyCalorieBank = false,
                                    showFastingTimer = false,
                                    showAdaptiveTdeeCoach = false,
                                    showWeeklyRecap = false,
                                    showActiveExercise = false
                                )
                            )
                        },
                        label = { Text("Minimal", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = config.visibleCount in 3..5,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateConfig(
                                com.nutritrack.app.data.OverviewCardsConfig(
                                    showCalorieMacroRings = true,
                                    showHydration = true,
                                    showMicronutrients = true,
                                    showWeeklyCalorieBank = true,
                                    showFastingTimer = false,
                                    showAdaptiveTdeeCoach = false,
                                    showWeeklyRecap = false,
                                    showActiveExercise = false
                                )
                            )
                        },
                        label = { Text("Balanced", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = config.visibleCount == 8,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateConfig(com.nutritrack.app.data.OverviewCardsConfig())
                        },
                        label = { Text("All", fontSize = 11.sp) }
                    )
                }

                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(items.size) { index ->
                        val (meta, onToggle) = items[index]
                        val (title, subtitle, checked) = meta
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggle(!checked)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = subtitle,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                androidx.compose.material3.Switch(
                                    checked = checked,
                                    onCheckedChange = { newVal ->
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onToggle(newVal)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}
