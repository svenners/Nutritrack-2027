package com.nutritrack.app.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.NutritionGoals

@Composable
fun OnboardingScreen(
    initialGoals: NutritionGoals,
    onComplete: (
        name: String,
        goalType: String,
        isFemale: Boolean,
        ageYears: Int,
        heightCm: Double,
        currentWeightKg: Double,
        targetWeightKg: Double,
        activityMultiplier: Double,
        proteinPct: Int,
        carbsPct: Int,
        fatPct: Int
    ) -> Unit,
    onSkip: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var goalType by remember { mutableStateOf("Lose Weight") }
    var isFemale by remember { mutableStateOf(initialGoals.isFemale) }
    var ageText by remember { mutableStateOf(initialGoals.ageYears.toString()) }
    var heightText by remember { mutableStateOf(initialGoals.heightCm.toInt().toString()) }
    var weightText by remember { mutableStateOf(initialGoals.currentWeightKg.toString()) }
    var targetWeightText by remember { mutableStateOf(initialGoals.targetWeightKg.toString()) }
    var activityMultiplier by remember { mutableDoubleStateOf(initialGoals.activityMultiplier) }
    var macroPreset by remember { mutableStateOf("Balanced") }

    val (pPct, cPct, fPct) = when (macroPreset) {
        "High Protein" -> Triple(35, 40, 25)
        "Low Carb" -> Triple(35, 25, 40)
        "Athletic" -> Triple(30, 50, 20)
        else -> Triple(30, 45, 25)
    }

    val previewGoals = remember(ageText, heightText, weightText, targetWeightText, activityMultiplier, isFemale, pPct, cPct, fPct) {
        val w = weightText.toDoubleOrNull() ?: initialGoals.currentWeightKg
        val tw = targetWeightText.toDoubleOrNull() ?: w
        val h = heightText.toDoubleOrNull() ?: initialGoals.heightCm
        val a = ageText.toIntOrNull() ?: initialGoals.ageYears
        NutritionGoals(
            heightCm = h.coerceIn(100.0, 250.0),
            ageYears = a.coerceIn(12, 110),
            currentWeightKg = w.coerceIn(30.0, 300.0),
            targetWeightKg = tw.coerceIn(30.0, 300.0),
            activityMultiplier = activityMultiplier,
            isFemale = isFemale,
            proteinRatioPercent = pPct,
            carbsRatioPercent = cPct,
            fatRatioPercent = fPct
        ).withRecalculatedCalories(w.coerceIn(30.0, 300.0))
    }

    val progress by animateFloatAsState(
        targetValue = (step + 1) / 4f,
        animationSpec = spring(dampingRatio = 0.8f),
        label = "onboarding_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header + progress bar
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text("NutriTrack", style = MaterialTheme.typography.titleLarge)
                }
                TextButton(onClick = onSkip) {
                    Text("Skip")
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
            )
        }

        // Animated step content
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInHorizontally { it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 2 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 2 } + fadeIn()) togetherWith (slideOutHorizontally { it / 2 } + fadeOut())
                }
            },
            label = "onboarding_step",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (currentStep) {
                    0 -> {
                        Text("Welcome to NutriTrack", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Let's personalize your daily calorie, macro, and hydration targets in under 30 seconds.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Your first name (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Text("Primary Goal", style = MaterialTheme.typography.titleSmall)
                        listOf("Lose Weight", "Maintain Weight", "Build Muscle").forEach { option ->
                            val selected = goalType == option
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        goalType = option
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = option,
                                    modifier = Modifier.padding(16.dp),
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    1 -> {
                        Text("Your Biometrics", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Used strictly on-device to calculate your BMR & daily targets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isFemale, onClick = { isFemale = true }, label = { Text("Female") })
                            FilterChip(selected = !isFemale, onClick = { isFemale = false }, label = { Text("Male") })
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = ageText,
                                onValueChange = { ageText = it },
                                label = { Text("Age") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { heightText = it },
                                label = { Text("Height (cm)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { weightText = it },
                                label = { Text("Current (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            OutlinedTextField(
                                value = targetWeightText,
                                onValueChange = { targetWeightText = it },
                                label = { Text("Target (kg)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    2 -> {
                        Text("Weekly Activity Level", style = MaterialTheme.typography.headlineMedium)
                        val levels = listOf(
                            1.2 to "Sedentary (desk job, light walking)",
                            1.375 to "Lightly Active (1–3 workouts/week)",
                            1.55 to "Moderately Active (3–5 workouts/week)",
                            1.725 to "Very Active (6–7 intense sessions/week)"
                        )
                        levels.forEach { (mult, label) ->
                            val selected = kotlin.math.abs(activityMultiplier - mult) < 0.05
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activityMultiplier = mult
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(14.dp),
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    else -> {
                        Text("Your Personalized Plan", style = MaterialTheme.typography.headlineMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Balanced", "High Protein", "Low Carb", "Athletic").forEach { preset ->
                                FilterChip(
                                    selected = macroPreset == preset,
                                    onClick = { macroPreset = preset },
                                    label = { Text(preset, fontSize = 11.sp) }
                                )
                            }
                        }
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Daily Calorie Target",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = "${previewGoals.dailyCalorieTarget} kcal",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Protein ${previewGoals.proteinTargetGrams}g ($pPct%) • Carbs ${previewGoals.carbsTargetGrams}g ($cPct%) • Fat ${previewGoals.fatTargetGrams}g ($fPct%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step-- },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Back")
                }
            }
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (step < 3) {
                        step++
                    } else {
                        onComplete(
                            name.trim(),
                            goalType,
                            isFemale,
                            previewGoals.ageYears,
                            previewGoals.heightCm,
                            previewGoals.currentWeightKg,
                            previewGoals.targetWeightKg,
                            activityMultiplier,
                            pPct,
                            cPct,
                            fPct
                        )
                    }
                },
                modifier = Modifier.weight(1.4f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (step < 3) "Continue" else "Start Tracking")
            }
        }
    }
}
