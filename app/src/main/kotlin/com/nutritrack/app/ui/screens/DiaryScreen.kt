package com.nutritrack.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.nutritrack.app.data.WeightLogEntry
import com.nutritrack.app.ui.components.AdaptiveTdeeCoachCard
import com.nutritrack.app.ui.components.AnimatedCounterText
import com.nutritrack.app.ui.components.CelebrationConfettiOverlay
import androidx.compose.material.icons.filled.Tune
import com.nutritrack.app.ui.components.CustomizeOverviewCardsDialog
import com.nutritrack.app.ui.components.IntermittentFastingCard
import com.nutritrack.app.ui.components.WaterWaveHydrationCard
import com.nutritrack.app.ui.components.WeeklyRecapShareCard
import com.nutritrack.app.ui.theme.LocalNutriColors
import com.nutritrack.app.ui.theme.LocalUseMetricUnits
import com.nutritrack.app.ui.theme.UnitFormatter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import com.nutritrack.app.data.ExerciseIntensity
import com.nutritrack.app.data.ExerciseLogEntry
import com.nutritrack.app.data.ExerciseType
import com.nutritrack.app.data.HealthConnectSyncResult
import com.nutritrack.app.data.Recipe
import com.nutritrack.app.data.RecipeIngredient
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import com.nutritrack.app.ui.components.AddFoodPhotoDialog
import com.nutritrack.app.ui.components.RemoteFoodImage
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.convertCalValue
import com.nutritrack.app.data.convertMacroValue
import com.nutritrack.app.data.LoggedMealItem
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.Micronutrients
import com.nutritrack.app.data.NutritionGoals
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.OnSecondaryFixedDark
import com.nutritrack.app.ui.theme.OnTertiaryFixedVariant
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryContainerOrange
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import com.nutritrack.app.ui.theme.TertiaryBlue
import com.nutritrack.app.ui.theme.TertiaryContainerBlue
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DiaryScreen(
    dateLabel: String,
    selectedDate: LocalDate = LocalDate.now(),
    mealsForDay: List<LoggedMealItem>,
    allLoggedMeals: List<LoggedMealItem> = emptyList(),
    goals: NutritionGoals,
    favoriteFoods: List<FoodItem> = emptyList(),
    recipes: List<Recipe> = emptyList(),
    customFoods: List<FoodItem> = emptyList(),
    exerciseLogsForDay: List<ExerciseLogEntry> = emptyList(),
    allExerciseLogs: List<ExerciseLogEntry> = emptyList(),
    onToggleFavorite: (FoodItem) -> Unit = {},
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (LocalDate) -> Unit = {},
    onQuickAddFood: (FoodItem, MealSlot, Double) -> Unit,
    onLogRecipePortion: ((Recipe, Double, MealSlot) -> Unit)? = null,
    onQuickAddCaloriesMacros: (String, MealSlot, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    onCopyMeals: (List<Pair<LoggedMealItem, Double>>, MealSlot?) -> Unit = { _, _ -> },
    onUpdateMealQuantity: (String, Double, MealSlot) -> Unit = { _, _, _ -> },
    onRepeatMeal: (LoggedMealItem) -> Unit,
    onLogToToday: (LoggedMealItem) -> Unit = {},
    onDeleteMeal: (String) -> Unit,
    onOpenSearch: (Boolean, MealSlot?) -> Unit = { _, _ -> },
    onNavigateToTimeline: () -> Unit = {},
    onUpdateFoodPhoto: (String, String) -> Unit = { _, _ -> },
    onLogWorkout: (title: String, type: ExerciseType, durationMinutes: Int, caloriesBurned: Int?, intensity: ExerciseIntensity, notes: String) -> Unit = { _, _, _, _, _, _ -> },
    onDeleteWorkout: (String) -> Unit = {},
    onToggleEatBackCalories: () -> Unit = {},
    onSyncHealthConnect: (suspend () -> HealthConnectSyncResult)? = null,
    waterMl: Int = 0,
    waterByDateMl: Map<String, Int> = emptyMap(),
    onAddWater: (Int) -> Unit = {},
    fastingStartEpochMs: Long? = null,
    fastingTargetHours: Int = 16,
    onStartFast: (Int) -> Unit = {},
    onEndFast: () -> Unit = {},
    onChangeFastingHours: (Int) -> Unit = {},
    weightHistory: List<WeightLogEntry> = emptyList(),
    onRestoreMeal: (LoggedMealItem) -> Unit = {},
    overviewCards: com.nutritrack.app.data.OverviewCardsConfig = com.nutritrack.app.data.OverviewCardsConfig(),
    onUpdateOverviewCards: (com.nutritrack.app.data.OverviewCardsConfig) -> Unit = {}
) {
    var microsExpanded by remember { mutableStateOf(true) }
    var showCustomizeCardsDialog by remember { mutableStateOf(false) }
    var showQuickLogDialog by remember { mutableStateOf(false) }
    var quickLogSlot by remember { mutableStateOf<MealSlot?>(null) }
    var preselectedQuickFood by remember { mutableStateOf<FoodItem?>(null) }
    var editingLoggedMeal by remember { mutableStateOf<LoggedMealItem?>(null) }
    var photoEditFood by remember { mutableStateOf<FoodItem?>(null) }
    var inspectingNutrient by remember { mutableStateOf<NutrientType?>(null) }
    var showQuickAddCaloriesDialog by remember { mutableStateOf(false) }
    var quickAddCaloriesSlot by remember { mutableStateOf<MealSlot?>(null) }
    var copyingYesterdaySlot by remember { mutableStateOf<MealSlot?>(null) }
    var showCopyFullDayDialog by remember { mutableStateOf(false) }
    var showLogWorkoutDialog by remember { mutableStateOf(false) }
    var isSyncingHealthConnect by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var showConfetti by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            kotlinx.coroutines.delay(2200)
            toastMessage = null
        }
    }

    val yesterdayDate = selectedDate.minusDays(1)
    val yesterdayIso = yesterdayDate.toString()
    val yesterdayMeals = remember(allLoggedMeals, yesterdayIso) { allLoggedMeals.filter { it.dateIso == yesterdayIso } }
    val favoriteIds = remember(favoriteFoods) { favoriteFoods.map { it.id }.toSet() }

    val consumedCalories = mealsForDay.sumOf { it.totalCalories }
    val totalBurnedCalories = exerciseLogsForDay.sumOf { it.caloriesBurned }
    val effectiveTarget = if (goals.eatBackExerciseCalories) goals.dailyCalorieTarget + totalBurnedCalories else goals.dailyCalorieTarget
    val remainingCalories = effectiveTarget - consumedCalories
    val totalProtein = mealsForDay.sumOf { it.totalProteinGrams }
    val totalCarbs = mealsForDay.sumOf { it.totalCarbsGrams }
    val totalFat = mealsForDay.sumOf { it.totalFatGrams }
    val totalMicros = mealsForDay.fold(Micronutrients()) { acc, item -> acc + item.totalMicros }

    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val listState = rememberLazyListState()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Date Navigation & Streak Bar
            item {
                DateAndStreakHeader(
                    dateLabel = dateLabel,
                    selectedDate = selectedDate,
                    allLoggedMeals = if (allLoggedMeals.isNotEmpty()) allLoggedMeals else mealsForDay,
                    onPrevDay = onPrevDay,
                    onNextDay = onNextDay,
                    onSelectDate = onSelectDate
                )
            }

            // 1b. Customize Overview Cards Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Overview (${overviewCards.visibleCount}/8 cards)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showCustomizeCardsDialog = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Customize Overview Cards",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Customize Cards",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 2. Hero Calorie & Macronutrient Summary Card (includes Macronutrient Ratio Donut Chart)
            if (overviewCards.showCalorieMacroRings) {
                item {
                    HeroCalorieAndMacroCard(
                        consumedCalories = consumedCalories,
                        targetCalories = goals.dailyCalorieTarget,
                        burnedCalories = totalBurnedCalories,
                        eatBackBurned = goals.eatBackExerciseCalories,
                        remainingCalories = remainingCalories,
                        proteinG = totalProtein,
                        proteinTargetG = goals.proteinTargetGrams,
                        carbsG = totalCarbs,
                        carbsTargetG = goals.carbsTargetGrams,
                        fatG = totalFat,
                        fatTargetG = goals.fatTargetGrams,
                        numberFormat = numberFormat,
                        goals = goals,
                        onSelectNutrient = { inspectingNutrient = it },
                        onToggleEatBackBurned = onToggleEatBackCalories
                    )
                }
            }

            // 2a. Interactive Water Wave Hydration Card
            if (overviewCards.showHydration) {
                item {
                    WaterWaveHydrationCard(
                        waterMl = waterMl,
                        targetMl = goals.waterTargetMl,
                        onAddWater = onAddWater,
                        onGoalReached = {
                            showConfetti = true
                            toastMessage = "Hydration goal reached! Great job!"
                        }
                    )
                }
            }

            // 2b. Expandable Key Micronutrients Drawer
            if (overviewCards.showMicronutrients) {
                item {
                    MicronutrientsDrawerCard(
                        micros = totalMicros,
                        goals = goals,
                        expanded = microsExpanded,
                        onToggle = { microsExpanded = !microsExpanded },
                        onSelectNutrient = { inspectingNutrient = it }
                    )
                }
            }

            // 2c. Weekly Calorie Bank & Deficit/Surplus Balance
            if (overviewCards.showWeeklyCalorieBank) {
                item {
                    WeeklyCalorieBankCard(
                        selectedDate = selectedDate,
                        allLoggedMeals = if (allLoggedMeals.isNotEmpty()) allLoggedMeals else mealsForDay,
                        allExerciseLogs = if (allExerciseLogs.isNotEmpty()) allExerciseLogs else exerciseLogsForDay,
                        goals = goals,
                        onSelectDate = onSelectDate
                    )
                }
            }

            // 2c-ii. Intermittent Fasting Timer Card
            if (overviewCards.showFastingTimer) {
                item {
                    IntermittentFastingCard(
                        fastingStartEpochMs = fastingStartEpochMs,
                        targetHours = fastingTargetHours,
                        onStartFast = onStartFast,
                        onEndFast = onEndFast,
                        onChangeTargetHours = onChangeFastingHours
                    )
                }
            }

            // 2c-iii. Adaptive TDEE Coach & Weekly Shareable Recap
            if (overviewCards.showAdaptiveTdeeCoach) {
                item {
                    AdaptiveTdeeCoachCard(
                        allLoggedMeals = allLoggedMeals,
                        weightHistory = weightHistory,
                        goals = goals
                    )
                }
            }
            if (overviewCards.showWeeklyRecap) {
                item {
                    WeeklyRecapShareCard(
                        allLoggedMeals = allLoggedMeals,
                        waterByDateMl = waterByDateMl,
                        weightHistory = weightHistory,
                        goals = goals
                    )
                }
            }

            // 2d. Active Exercise & Health Connect Workouts Card
            if (overviewCards.showActiveExercise) {
                item {
                    ActiveExerciseCard(
                        exerciseLogs = exerciseLogsForDay,
                        eatBackCalories = goals.eatBackExerciseCalories,
                        isSyncing = isSyncingHealthConnect,
                        onLogWorkoutClick = { showLogWorkoutDialog = true },
                        onDeleteWorkout = onDeleteWorkout,
                        onToggleEatBack = onToggleEatBackCalories,
                        onSyncHealthConnect = {
                            if (onSyncHealthConnect != null) {
                                coroutineScope.launch {
                                    isSyncingHealthConnect = true
                                    try {
                                        val res = onSyncHealthConnect()
                                        toastMessage = res.message
                                    } catch (e: Exception) {
                                        toastMessage = "Sync failed: ${e.message}"
                                    } finally {
                                        isSyncingHealthConnect = false
                                    }
                                }
                            } else {
                                toastMessage = "Health Connect sync unavailable"
                            }
                        }
                    )
                }
            }

            // 2e. Quick Log & Copy Actions Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            quickAddCaloriesSlot = null
                            showQuickAddCaloriesDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("⚡ Quick-Add Kcal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    if (yesterdayMeals.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showCopyFullDayDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("📋 Copy Yesterday", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Floating Action Button (FAB) to Log Food
        ExtendedFloatingActionButton(
            onClick = {
                preselectedQuickFood = null
                quickLogSlot = null
                showQuickLogDialog = true
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            text = {
                Text(
                    text = "Log Food",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
        )

        toastMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 76.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = PrimaryFixedMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        CelebrationConfettiOverlay(
            visible = showConfetti,
            onFinished = { showConfetti = false }
        )
    }

    if (showCustomizeCardsDialog) {
        CustomizeOverviewCardsDialog(
            config = overviewCards,
            onUpdateConfig = onUpdateOverviewCards,
            onDismiss = { showCustomizeCardsDialog = false }
        )
    }

    if (showQuickLogDialog) {
        QuickLogSlotDialog(
            slot = quickLogSlot,
            favoriteFoods = favoriteFoods,
            recipes = recipes,
            customFoods = customFoods,
            preselectedFood = preselectedQuickFood,
            onToggleFavorite = onToggleFavorite,
            onDismiss = {
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
            },
            onLogSelected = { food, chosenSlot, portions ->
                onQuickAddFood(food, chosenSlot, portions)
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
            },
            onLogRecipePortion = { recipe, portions, chosenSlot ->
                if (onLogRecipePortion != null) {
                    onLogRecipePortion(recipe, portions, chosenSlot)
                } else {
                    onQuickAddFood(recipe.toFoodItem(), chosenSlot, portions)
                }
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                val roundedP = (portions * 100).roundToInt() / 100.0
                toastMessage = "Logged ${roundedP}x portion of ${recipe.name} to ${chosenSlot.displayName}!"
            },
            onOpenQuickCalories = { chosenSlot ->
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                quickAddCaloriesSlot = chosenSlot
                showQuickAddCaloriesDialog = true
            },
            onGoToFullSearch = { chosenSlot ->
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                onOpenSearch(false, chosenSlot)
            }
        )
    }

    if (showQuickAddCaloriesDialog) {
        QuickAddCaloriesMacrosDialog(
            initialSlot = quickAddCaloriesSlot,
            onDismiss = { showQuickAddCaloriesDialog = false },
            onConfirmQuickAdd = { name, slot, cal, p, c, f ->
                onQuickAddCaloriesMacros(name, slot, cal, p, c, f)
                showQuickAddCaloriesDialog = false
                toastMessage = "Quick-added $cal kcal to ${slot.displayName}!"
            }
        )
    }

    copyingYesterdaySlot?.let { slot ->
        val itemsFromYesterday = yesterdayMeals.filter { it.mealSlot == slot }
        CopyMealsConfirmationDialog(
            sourceDate = yesterdayDate,
            itemsToCopy = itemsFromYesterday,
            targetSlotDefault = slot,
            onDismiss = { copyingYesterdaySlot = null },
            onConfirmCopy = { selectedItems, targetSlot ->
                onCopyMeals(selectedItems, targetSlot)
                copyingYesterdaySlot = null
                toastMessage = "Copied ${selectedItems.size} items from yesterday's ${slot.displayName} to today!"
            }
        )
    }

    if (showCopyFullDayDialog) {
        CopyMealsConfirmationDialog(
            sourceDate = yesterdayDate,
            itemsToCopy = yesterdayMeals,
            targetSlotDefault = null,
            onDismiss = { showCopyFullDayDialog = false },
            onConfirmCopy = { selectedItems, targetSlot ->
                onCopyMeals(selectedItems, targetSlot)
                showCopyFullDayDialog = false
                toastMessage = "Copied ${selectedItems.size} items from yesterday to today!"
            }
        )
    }

    editingLoggedMeal?.let { mealToEdit ->
        val isFav = mealToEdit.foodItem.id in favoriteIds
        EditLoggedMealQuantityDialog(
            meal = mealToEdit,
            isFavorite = isFav,
            onToggleFavorite = { onToggleFavorite(mealToEdit.foodItem) },
            onEditPhoto = { photoEditFood = mealToEdit.foodItem },
            onDismiss = { editingLoggedMeal = null },
            onConfirmUpdate = { newPortions, newSlot ->
                onUpdateMealQuantity(mealToEdit.id, newPortions, newSlot)
                editingLoggedMeal = null
            }
        )
    }

    photoEditFood?.let { food ->
        AddFoodPhotoDialog(
            food = food,
            onDismiss = { photoEditFood = null },
            onSavePhotoUrl = { newUrl ->
                onUpdateFoodPhoto(food.id, newUrl)
                photoEditFood = null
            }
        )
    }

    inspectingNutrient?.let { nutrient ->
        NutrientBreakdownDetailDialog(
            initialNutrient = nutrient,
            meals = mealsForDay,
            goals = goals,
            recipes = recipes,
            dateLabel = dateLabel,
            onDismiss = { inspectingNutrient = null }
        )
    }

    if (showLogWorkoutDialog) {
        LogExerciseDialog(
            userWeightKg = goals.currentWeightKg,
            onDismiss = { showLogWorkoutDialog = false },
            onSave = { title, type, duration, cal, intensity, notes ->
                onLogWorkout(title, type, duration, cal, intensity, notes)
                showLogWorkoutDialog = false
                val burned = cal ?: type.calculateCalories(duration, goals.currentWeightKg, intensity.multiplier)
                toastMessage = "Logged ${type.displayName} (+$burned kcal burned)"
            }
        )
    }
}

@Composable
fun MealsTimelineScreen(
    dateLabel: String,
    selectedDate: LocalDate = LocalDate.now(),
    mealsForDay: List<LoggedMealItem>,
    allLoggedMeals: List<LoggedMealItem> = emptyList(),
    goals: NutritionGoals,
    favoriteFoods: List<FoodItem> = emptyList(),
    recipes: List<Recipe> = emptyList(),
    customFoods: List<FoodItem> = emptyList(),
    onToggleFavorite: (FoodItem) -> Unit = {},
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (LocalDate) -> Unit = {},
    onQuickAddFood: (FoodItem, MealSlot, Double) -> Unit,
    onLogRecipePortion: ((Recipe, Double, MealSlot) -> Unit)? = null,
    onQuickAddCaloriesMacros: (String, MealSlot, Int, Double, Double, Double) -> Unit = { _, _, _, _, _, _ -> },
    onCopyMeals: (List<Pair<LoggedMealItem, Double>>, MealSlot?) -> Unit = { _, _ -> },
    onUpdateMealQuantity: (String, Double, MealSlot) -> Unit = { _, _, _ -> },
    onRepeatMeal: (LoggedMealItem) -> Unit,
    onLogToToday: (LoggedMealItem, Double, MealSlot) -> Unit = { _, _, _ -> },
    onDeleteMeal: (String) -> Unit,
    onOpenSearch: (Boolean, MealSlot?) -> Unit = { _, _ -> },
    onUpdateFoodPhoto: (String, String) -> Unit = { _, _ -> }
) {
    var showQuickLogDialog by remember { mutableStateOf(false) }
    var quickLogSlot by remember { mutableStateOf<MealSlot?>(null) }
    var preselectedQuickFood by remember { mutableStateOf<FoodItem?>(null) }
    var editingLoggedMeal by remember { mutableStateOf<LoggedMealItem?>(null) }
    var loggingToTodayMeal by remember { mutableStateOf<LoggedMealItem?>(null) }
    var photoEditFood by remember { mutableStateOf<FoodItem?>(null) }
    var inspectingNutrient by remember { mutableStateOf<NutrientType?>(null) }
    var showQuickAddCaloriesDialog by remember { mutableStateOf(false) }
    var quickAddCaloriesSlot by remember { mutableStateOf<MealSlot?>(null) }
    var copyingYesterdaySlot by remember { mutableStateOf<MealSlot?>(null) }
    var showCopyFullDayDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var collapsedSlots by remember { mutableStateOf<Set<MealSlot>>(emptySet()) }
    val allCollapsed = remember(collapsedSlots) { MealSlot.entries.all { it in collapsedSlots } }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    val yesterdayDate = selectedDate.minusDays(1)
    val yesterdayIso = yesterdayDate.toString()
    val yesterdayMeals = remember(allLoggedMeals, yesterdayIso) { allLoggedMeals.filter { it.dateIso == yesterdayIso } }
    val favoriteIds = remember(favoriteFoods) { favoriteFoods.map { it.id }.toSet() }

    val consumedCalories = mealsForDay.sumOf { it.totalCalories }
    val targetCalories = goals.dailyCalorieTarget
    val remainingCalories = (targetCalories - consumedCalories).coerceAtLeast(0)
    val totalProtein = mealsForDay.sumOf { it.totalProteinGrams }
    val totalCarbs = mealsForDay.sumOf { it.totalCarbsGrams }
    val totalFat = mealsForDay.sumOf { it.totalFatGrams }

    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Date Navigation & Streak Bar
            item {
                DateAndStreakHeader(
                    dateLabel = dateLabel,
                    selectedDate = selectedDate,
                    allLoggedMeals = if (allLoggedMeals.isNotEmpty()) allLoggedMeals else mealsForDay,
                    onPrevDay = onPrevDay,
                    onNextDay = onNextDay,
                    onSelectDate = onSelectDate
                )
            }

            // 2. Meals Timeline Overview Card
            item {
                val loggedSlotsCount = MealSlot.entries.count { slot ->
                    mealsForDay.any { it.mealSlot == slot }
                }
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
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
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Restaurant,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "Meals Timeline",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "$loggedSlotsCount of 4 slots logged",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${numberFormat.format(consumedCalories)} / ${numberFormat.format(targetCalories)} kcal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // 4 Slots Summary Row (Breakfast, Lunch, Dinner, Snacks)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MealSlot.entries.forEach { slot ->
                                val slotMeals = mealsForDay.filter { it.mealSlot == slot }
                                val slotKcal = slotMeals.sumOf { it.totalCalories }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            collapsedSlots = collapsedSlots - slot
                                            coroutineScope.launch {
                                                val targetIndex = 5 + slot.ordinal
                                                listState.animateScrollToItem(targetIndex)
                                            }
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (slotMeals.isNotEmpty()) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = slot.displayName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (slotMeals.isNotEmpty()) "$slotKcal" else "—",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (slotMeals.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                        )
                                        Text(
                                            text = if (slotMeals.isNotEmpty()) "${slotMeals.size} item${if (slotMeals.size > 1) "s" else ""}" else "empty",
                                            fontSize = 9.sp,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Daily Intake Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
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
                                Surface(
                                    shape = CircleShape,
                                    color = PrimaryFixedMint,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Restaurant,
                                            contentDescription = null,
                                            tint = OnPrimaryFixedDark,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Daily Intake Summary",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = "${numberFormat.format(consumedCalories)} / ${numberFormat.format(targetCalories)} kcal",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val progress = if (targetCalories > 0) (consumedCalories.toFloat() / targetCalories.toFloat()).coerceIn(0f, 1f) else 0f
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Remaining: ${numberFormat.format(remainingCalories)} kcal",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "P: ${totalProtein.roundToInt()}/${goals.proteinTargetGrams}g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = SecondaryAmber
                                )
                                Text(
                                    text = "C: ${totalCarbs.roundToInt()}/${goals.carbsTargetGrams}g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TertiaryBlue
                                )
                                Text(
                                    text = "F: ${totalFat.roundToInt()}/${goals.fatTargetGrams}g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // 3. Quick Log & Copy Actions Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            quickAddCaloriesSlot = null
                            showQuickAddCaloriesDialog = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("⚡ Quick-Add Kcal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    if (yesterdayMeals.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { showCopyFullDayDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("📋 Copy Yesterday", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // 4. Meals Breakdown Section Header
            item {
                val loggedSlotsCount = MealSlot.entries.count { slot ->
                    mealsForDay.any { it.mealSlot == slot }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Meals Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "$loggedSlotsCount of 4 Logged",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    TextButton(
                        onClick = {
                            collapsedSlots = if (allCollapsed) emptySet() else MealSlot.entries.toSet()
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (allCollapsed) "Expand All" else "Collapse All",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 5. Meal Cards for Breakfast, Lunch, Dinner, Snacks
            MealSlot.entries.forEach { slot ->
                item(key = slot.name) {
                    val slotItems = mealsForDay.filter { it.mealSlot == slot }
                    val yesterdaySlotItems = yesterdayMeals.filter { it.mealSlot == slot }
                    MealSlotTimelineCard(
                        slot = slot,
                        items = slotItems,
                        yesterdayItems = yesterdaySlotItems,
                        favoriteIds = favoriteIds,
                        recommendedKcal = remainingCalories.coerceAtLeast(450),
                        isExpanded = slot !in collapsedSlots,
                        onToggleExpand = {
                            collapsedSlots = if (slot in collapsedSlots) collapsedSlots - slot else collapsedSlots + slot
                        },
                        onQuickAddClick = {
                            preselectedQuickFood = null
                            quickLogSlot = slot
                            showQuickLogDialog = true
                        },
                        onQuickCaloriesClick = {
                            quickAddCaloriesSlot = slot
                            showQuickAddCaloriesDialog = true
                        },
                        onCopyYesterdayClick = {
                            copyingYesterdaySlot = slot
                        },
                        onEditMeal = { meal -> editingLoggedMeal = meal },
                        onToggleFavoriteFood = onToggleFavorite,
                        onRepeatMeal = onRepeatMeal,
                        onLogToToday = { meal -> loggingToTodayMeal = meal },
                        onDeleteMeal = onDeleteMeal
                    )
                }
            }
        }

        // Floating Action Button (FAB) to Log Food
        ExtendedFloatingActionButton(
            onClick = {
                preselectedQuickFood = null
                quickLogSlot = null
                showQuickLogDialog = true
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            },
            text = {
                Text(
                    text = "Log Food",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 16.dp, end = 16.dp)
        )

        toastMessage?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 76.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = PrimaryFixedMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = msg,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }

    if (showQuickLogDialog) {
        QuickLogSlotDialog(
            slot = quickLogSlot,
            favoriteFoods = favoriteFoods,
            recipes = recipes,
            customFoods = customFoods,
            preselectedFood = preselectedQuickFood,
            onToggleFavorite = onToggleFavorite,
            onDismiss = {
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
            },
            onLogSelected = { food, chosenSlot, portions ->
                onQuickAddFood(food, chosenSlot, portions)
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
            },
            onLogRecipePortion = { recipe, portions, chosenSlot ->
                if (onLogRecipePortion != null) {
                    onLogRecipePortion(recipe, portions, chosenSlot)
                } else {
                    onQuickAddFood(recipe.toFoodItem(), chosenSlot, portions)
                }
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                val roundedP = (portions * 100).roundToInt() / 100.0
                toastMessage = "Logged ${roundedP}x portion of ${recipe.name} to ${chosenSlot.displayName}!"
            },
            onOpenQuickCalories = { chosenSlot ->
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                quickAddCaloriesSlot = chosenSlot
                showQuickAddCaloriesDialog = true
            },
            onGoToFullSearch = { chosenSlot ->
                showQuickLogDialog = false
                quickLogSlot = null
                preselectedQuickFood = null
                onOpenSearch(false, chosenSlot)
            }
        )
    }

    if (showQuickAddCaloriesDialog) {
        QuickAddCaloriesMacrosDialog(
            initialSlot = quickAddCaloriesSlot,
            onDismiss = { showQuickAddCaloriesDialog = false },
            onConfirmQuickAdd = { name, slot, cal, p, c, f ->
                onQuickAddCaloriesMacros(name, slot, cal, p, c, f)
                showQuickAddCaloriesDialog = false
                toastMessage = "Quick-added $cal kcal to ${slot.displayName}!"
            }
        )
    }

    copyingYesterdaySlot?.let { slot ->
        val itemsFromYesterday = yesterdayMeals.filter { it.mealSlot == slot }
        CopyMealsConfirmationDialog(
            sourceDate = yesterdayDate,
            itemsToCopy = itemsFromYesterday,
            targetSlotDefault = slot,
            onDismiss = { copyingYesterdaySlot = null },
            onConfirmCopy = { selectedItems, targetSlot ->
                onCopyMeals(selectedItems, targetSlot)
                copyingYesterdaySlot = null
                toastMessage = "Copied ${selectedItems.size} items to ${targetSlot?.displayName ?: slot.displayName}!"
            }
        )
    }

    if (showCopyFullDayDialog) {
        CopyMealsConfirmationDialog(
            sourceDate = yesterdayDate,
            itemsToCopy = yesterdayMeals,
            targetSlotDefault = null,
            onDismiss = { showCopyFullDayDialog = false },
            onConfirmCopy = { selectedItems, targetSlot ->
                onCopyMeals(selectedItems, targetSlot)
                showCopyFullDayDialog = false
                toastMessage = "Copied ${selectedItems.size} items from yesterday to today!"
            }
        )
    }

    editingLoggedMeal?.let { mealToEdit ->
        val isFav = mealToEdit.foodItem.id in favoriteIds
        EditLoggedMealQuantityDialog(
            meal = mealToEdit,
            isFavorite = isFav,
            onToggleFavorite = { onToggleFavorite(mealToEdit.foodItem) },
            onEditPhoto = { photoEditFood = mealToEdit.foodItem },
            onDismiss = { editingLoggedMeal = null },
            onConfirmUpdate = { newPortions, newSlot ->
                onUpdateMealQuantity(mealToEdit.id, newPortions, newSlot)
                editingLoggedMeal = null
            }
        )
    }

    loggingToTodayMeal?.let { mealToLog ->
        val isFav = mealToLog.foodItem.id in favoriteIds
        EditLoggedMealQuantityDialog(
            meal = mealToLog,
            dialogTitle = "Log to Today",
            confirmButtonText = "Log to Today",
            isFavorite = isFav,
            onToggleFavorite = { onToggleFavorite(mealToLog.foodItem) },
            onEditPhoto = { photoEditFood = mealToLog.foodItem },
            onDismiss = { loggingToTodayMeal = null },
            onConfirmUpdate = { newPortions, newSlot ->
                onLogToToday(mealToLog, newPortions, newSlot)
                toastMessage = "Logged ${mealToLog.foodItem.name} to Today (${newSlot.displayName})"
                loggingToTodayMeal = null
            }
        )
    }

    photoEditFood?.let { food ->
        AddFoodPhotoDialog(
            food = food,
            onDismiss = { photoEditFood = null },
            onSavePhotoUrl = { newUrl ->
                onUpdateFoodPhoto(food.id, newUrl)
                photoEditFood = null
            }
        )
    }

    inspectingNutrient?.let { nutrient ->
        NutrientBreakdownDetailDialog(
            initialNutrient = nutrient,
            meals = mealsForDay,
            goals = goals,
            recipes = recipes,
            dateLabel = dateLabel,
            onDismiss = { inspectingNutrient = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateAndStreakHeader(
    dateLabel: String,
    selectedDate: LocalDate,
    allLoggedMeals: List<LoggedMealItem>,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onSelectDate: (LocalDate) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }

    val distinctLoggedDates = remember(allLoggedMeals) {
        allLoggedMeals.map { it.dateIso }.toSet()
    }
    val today = remember { LocalDate.now() }
    val streakCount = remember(distinctLoggedDates, today) {
        var streak = 0
        var checkDate = if (distinctLoggedDates.contains(today.toString())) today else today.minusDays(1)
        while (distinctLoggedDates.contains(checkDate.toString())) {
            streak++
            checkDate = checkDate.minusDays(1)
        }
        streak
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate) {
            selectedDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneId.of("UTC")).toLocalDate()
                        onSelectDate(picked)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        onSelectDate(LocalDate.now())
                        showDatePicker = false
                    }) {
                        Text("Today")
                    }
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showStreakDialog) {
        AlertDialog(
            onDismissRequest = { showStreakDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = SecondaryAmber,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = if (streakCount > 0) "$streakCount Day Streak!" else "Start Your Streak!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (streakCount > 0) {
                        "You've logged your nutrition for $streakCount consecutive days. Keep logging every day to maintain your momentum and achieve your dietary goals!"
                    } else {
                        "Log at least one food or meal today to kickstart your daily nutrition streak!"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = { showStreakDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onPrevDay),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Previous day",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showDatePicker = true },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Calendar Picker",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = dateLabel,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onNextDay),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Next day",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Streak Badge
            Surface(
                shape = CircleShape,
                color = SecondaryFixedPeach,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { showStreakDialog = true }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = SecondaryAmber,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "$streakCount Day Streak",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSecondaryFixedDark
                    )
                }
            }
        }

        // One-tap "Go to Today" button whenever viewing a past or future date
        AnimatedVisibility(visible = selectedDate != today) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectDate(LocalDate.now()) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Go to Today",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        // 7-day week bar starting from Sunday
        val startOfWeek = remember(selectedDate) {
            val dayOfWeekVal = selectedDate.dayOfWeek.value % 7 // Sunday = 0
            selectedDate.minusDays(dayOfWeekVal.toLong())
        }
        val weekDays = remember(startOfWeek, distinctLoggedDates, selectedDate) {
            (0..6).map { offset ->
                val date = startOfWeek.plusDays(offset.toLong())
                val letter = when (date.dayOfWeek) {
                    DayOfWeek.SUNDAY -> "S"
                    DayOfWeek.MONDAY -> "M"
                    DayOfWeek.TUESDAY -> "T"
                    DayOfWeek.WEDNESDAY -> "W"
                    DayOfWeek.THURSDAY -> "T"
                    DayOfWeek.FRIDAY -> "F"
                    DayOfWeek.SATURDAY -> "S"
                }
                val isSelected = date == selectedDate
                val hasMeals = distinctLoggedDates.contains(date.toString())
                val dayOfMonth = date.dayOfMonth
                object {
                    val date = date
                    val letter = letter
                    val isSelected = isSelected
                    val hasMeals = hasMeals
                    val dayNum = dayOfMonth
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekDays.forEach { item ->
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectDate(item.date) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = if (item.isSelected) {
                        androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    } else null
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = item.letter,
                            fontSize = 11.sp,
                            fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (item.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${item.dayNum}",
                            fontSize = 10.sp,
                            fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (item.isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        if (item.hasMeals) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(7.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCalorieAndMacroCard(
    consumedCalories: Int,
    targetCalories: Int,
    burnedCalories: Int = 0,
    eatBackBurned: Boolean = false,
    remainingCalories: Int,
    proteinG: Double,
    proteinTargetG: Int,
    carbsG: Double,
    carbsTargetG: Int,
    fatG: Double,
    fatTargetG: Int,
    numberFormat: NumberFormat,
    goals: NutritionGoals,
    onSelectNutrient: (NutrientType) -> Unit = {},
    onToggleEatBackBurned: () -> Unit = {}
) {
    val effectiveTarget = if (eatBackBurned) targetCalories + burnedCalories else targetCalories
    val rawCalFraction = consumedCalories.toFloat() / effectiveTarget.coerceAtLeast(1)
    val calFraction = rawCalFraction.coerceIn(0f, 1f)
    val overflowFraction = (rawCalFraction - 1f).coerceIn(0f, 1f)
    val proFraction = (proteinG.toFloat() / proteinTargetG.coerceAtLeast(1)).coerceIn(0f, 1f)
    val carbFraction = (carbsG.toFloat() / carbsTargetG.coerceAtLeast(1)).coerceIn(0f, 1f)
    val fatFraction = (fatG.toFloat() / fatTargetG.coerceAtLeast(1)).coerceIn(0f, 1f)

    val animCal by animateFloatAsState(
        targetValue = calFraction,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
        label = "ring_cal"
    )
    val animOverflow by animateFloatAsState(
        targetValue = overflowFraction,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
        label = "ring_overflow"
    )
    val animPro by animateFloatAsState(
        targetValue = proFraction,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow),
        label = "ring_pro"
    )
    val animCarb by animateFloatAsState(
        targetValue = carbFraction,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "ring_carb"
    )

    val nutriColors = LocalNutriColors.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val trackHigh = MaterialTheme.colorScheme.surfaceContainerHigh
    val trackMid = MaterialTheme.colorScheme.surfaceContainer
    val trackLow = MaterialTheme.colorScheme.surfaceContainerLow
    val isOverBudget = remainingCalories < 0

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelectNutrient(NutrientType.CALORIES) }
                    .semantics {
                        contentDescription = "$consumedCalories of $effectiveTarget calories consumed, ${(calFraction * 100).roundToInt()} percent"
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Triple Multi-Ring Dial (Calories, Protein, Carbs) with Spring Physics & Sweep Gradient
                Box(
                    modifier = Modifier
                        .size(148.dp)
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeOuter = 8.dp.toPx()
                        val strokeMid = 5.5.dp.toPx()
                        val strokeInner = 4.2.dp.toPx()
                        val ringGap = 2.5.dp.toPx()

                        // Outer ring (Calories)
                        val insetOuter = strokeOuter / 2f
                        val outerDiameter = size.width - strokeOuter
                        val outerSize = androidx.compose.ui.geometry.Size(outerDiameter, outerDiameter)
                        val outerTopLeft = androidx.compose.ui.geometry.Offset(insetOuter, insetOuter)

                        drawArc(
                            color = trackHigh,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = outerTopLeft,
                            size = outerSize,
                            style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                        )
                        if (animCal > 0f) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        nutriColors.calorieRingStart,
                                        nutriColors.calorieRingEnd,
                                        nutriColors.calorieRingStart
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animCal,
                                useCenter = false,
                                topLeft = outerTopLeft,
                                size = outerSize,
                                style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                            )
                        }
                        if (animOverflow > 0f) {
                            drawArc(
                                color = nutriColors.overflowAccent,
                                startAngle = -90f,
                                sweepAngle = 360f * animOverflow,
                                useCenter = false,
                                topLeft = outerTopLeft,
                                size = outerSize,
                                style = Stroke(width = strokeOuter, cap = StrokeCap.Round)
                            )
                        }

                        // Middle ring (Protein)
                        val insetMid = strokeOuter + ringGap + (strokeMid / 2f)
                        val midDiameter = size.width - insetMid * 2f
                        val midSize = androidx.compose.ui.geometry.Size(midDiameter, midDiameter)
                        val midTopLeft = androidx.compose.ui.geometry.Offset(insetMid, insetMid)

                        drawArc(
                            color = trackMid,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = midTopLeft,
                            size = midSize,
                            style = Stroke(width = strokeMid, cap = StrokeCap.Round)
                        )
                        if (animPro > 0f) {
                            drawArc(
                                color = SecondaryContainerOrange,
                                startAngle = -90f,
                                sweepAngle = 360f * animPro,
                                useCenter = false,
                                topLeft = midTopLeft,
                                size = midSize,
                                style = Stroke(width = strokeMid, cap = StrokeCap.Round)
                            )
                        }

                        // Inner ring (Carbs)
                        val insetInner = strokeOuter + ringGap + strokeMid + ringGap + (strokeInner / 2f)
                        val innerDiameter = size.width - insetInner * 2f
                        val innerSize = androidx.compose.ui.geometry.Size(innerDiameter, innerDiameter)
                        val innerTopLeft = androidx.compose.ui.geometry.Offset(insetInner, insetInner)

                        drawArc(
                            color = trackLow,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = innerTopLeft,
                            size = innerSize,
                            style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                        )
                        if (animCarb > 0f) {
                            drawArc(
                                color = TertiaryContainerBlue,
                                startAngle = -90f,
                                sweepAngle = 360f * animCarb,
                                useCenter = false,
                                topLeft = innerTopLeft,
                                size = innerSize,
                                style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = if (isOverBudget) "Over by" else "Remaining",
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOverBudget) nutriColors.overflowAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val displayVal = kotlin.math.abs(remainingCalories)
                        AnimatedCounterText(
                            count = displayVal,
                            fontSize = if (displayVal >= 10000) 18.sp else if (displayVal >= 1000) 21.sp else 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isOverBudget) nutriColors.overflowAccent else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "kcal",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Quick Summary Metrics
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Consumed",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${numberFormat.format(consumedCalories)} kcal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animCal },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = if (isOverBudget) nutriColors.overflowAccent else primaryColor,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily Target",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${numberFormat.format(effectiveTarget)} kcal",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (burnedCalories > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Burned",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (eatBackBurned) PrimaryFixedMint.copy(alpha = 0.5f) else SecondaryFixedPeach.copy(alpha = 0.5f),
                                modifier = Modifier.clickable { onToggleEatBackBurned() }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (eatBackBurned) MaterialTheme.colorScheme.primary else SecondaryAmber,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (eatBackBurned) "+$burnedCalories kcal (Added)" else "+$burnedCalories kcal (Bonus)",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (eatBackBurned) MaterialTheme.colorScheme.primary else SecondaryAmber
                                    )
                                }
                            }
                        }
                    }
                    val statusText = when {
                        remainingCalories >= 200 -> "On track for deficit"
                        remainingCalories >= 0 -> "Near daily target"
                        else -> "Over calorie target"
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (remainingCalories >= 0) Icons.Default.Eco else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (remainingCalories >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Macronutrient Header with Breakdown Hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Macronutrients",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Analytics,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Tap to view food sources",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Segmented Macronutrient Bars (Protein, Carbs, Fat)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MacroMiniCard(
                    modifier = Modifier.weight(1f),
                    label = "Protein",
                    currentGrams = proteinG.roundToInt(),
                    targetGrams = proteinTargetG,
                    fraction = proFraction,
                    accentColor = SecondaryContainerOrange,
                    labelColor = SecondaryAmber,
                    onClick = { onSelectNutrient(NutrientType.PROTEIN) }
                )
                MacroMiniCard(
                    modifier = Modifier.weight(1f),
                    label = "Carbs",
                    currentGrams = carbsG.roundToInt(),
                    targetGrams = carbsTargetG,
                    fraction = carbFraction,
                    accentColor = TertiaryContainerBlue,
                    labelColor = TertiaryBlue,
                    onClick = { onSelectNutrient(NutrientType.CARBS) }
                )
                MacroMiniCard(
                    modifier = Modifier.weight(1f),
                    label = "Fat",
                    currentGrams = fatG.roundToInt(),
                    targetGrams = fatTargetG,
                    fraction = fatFraction,
                    accentColor = SecondaryAmber,
                    labelColor = SecondaryAmber,
                    onClick = { onSelectNutrient(NutrientType.FAT) }
                )
            }
        }
    }
}

@Composable
private fun MacronutrientRatioDonutSection(
    proteinG: Double,
    carbsG: Double,
    fatG: Double,
    goals: NutritionGoals
) {
    val kcalPro = proteinG * 4.0
    val kcalCarbs = carbsG * 4.0
    val kcalFat = fatG * 9.0
    val totalMacroKcal = (kcalPro + kcalCarbs + kcalFat).coerceAtLeast(1.0)

    val proPercent = ((kcalPro / totalMacroKcal) * 100.0).roundToInt()
    val carbsPercent = ((kcalCarbs / totalMacroKcal) * 100.0).roundToInt()
    val fatPercent = (100 - proPercent - carbsPercent).coerceAtLeast(0)

    val hasData = (proteinG + carbsG + fatG) > 0.0
    val trackLow = MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Donut Chart
            Box(
                modifier = Modifier.size(92.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeW = 12.dp.toPx()
                    val inset = strokeW / 2f
                    val arcSize = androidx.compose.ui.geometry.Size(size.width - strokeW, size.height - strokeW)
                    val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)

                    if (!hasData) {
                        drawArc(
                            color = trackLow,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW)
                        )
                    } else {
                        val sweepPro = 360f * (kcalPro / totalMacroKcal).toFloat()
                        val sweepCarbs = 360f * (kcalCarbs / totalMacroKcal).toFloat()
                        val sweepFat = 360f * (kcalFat / totalMacroKcal).toFloat()

                        // Protein arc
                        drawArc(
                            color = SecondaryContainerOrange,
                            startAngle = -90f,
                            sweepAngle = sweepPro,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW)
                        )
                        // Carbs arc
                        drawArc(
                            color = TertiaryContainerBlue,
                            startAngle = -90f + sweepPro,
                            sweepAngle = sweepCarbs,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW)
                        )
                        // Fat arc
                        drawArc(
                            color = SecondaryAmber,
                            startAngle = -90f + sweepPro + sweepCarbs,
                            sweepAngle = sweepFat,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeW)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "RATIO",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(proteinG + carbsG + fatG).roundToInt()}g",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "macros",
                        fontSize = 8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Legend & Goal Comparison
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Macronutrient Ratio Donut Chart",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Protein row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SecondaryContainerOrange)
                        )
                        Text("Protein", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = "${proteinG.roundToInt()}g • $proPercent% (Goal: ${goals.proteinRatioPercent}%)",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Carbs row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(TertiaryContainerBlue)
                        )
                        Text("Carbs", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = "${carbsG.roundToInt()}g • $carbsPercent% (Goal: ${goals.carbsRatioPercent}%)",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Fat row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SecondaryAmber)
                        )
                        Text("Fat", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                    Text(
                        text = "${fatG.roundToInt()}g • $fatPercent% (Goal: ${goals.fatRatioPercent}%)",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroMiniCard(
    modifier: Modifier = Modifier,
    label: String,
    currentGrams: Int,
    targetGrams: Int,
    fraction: Float,
    accentColor: Color,
    labelColor: Color,
    onClick: () -> Unit = {}
) {
    val pct = (fraction * 100).roundToInt()
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor
                )
                Text(
                    text = "$pct%",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "${currentGrams}g",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "/ ${targetGrams}g",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MicronutrientsDrawerCard(
    micros: Micronutrients,
    goals: NutritionGoals,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelectNutrient: (NutrientType) -> Unit = {}
) {
    val optimalCount = listOf(
        micros.fiberGrams >= goals.fiberTargetG * 0.7,
        micros.sodiumMg <= goals.sodiumLimitMg,
        micros.potassiumMg >= goals.potassiumTargetMg * 0.75,
        micros.vitaminCMg >= goals.vitaminCTargetMg * 0.7,
        micros.vitaminDMcg >= goals.vitaminDTargetMcg * 0.7,
        micros.calciumMg >= goals.calciumTargetMg * 0.7,
        micros.ironMg >= goals.ironTargetMg * 0.7
    ).count { it }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Key Micronutrients",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = CircleShape,
                        color = PrimaryFixedMint
                    ) {
                        Text(
                            text = "$optimalCount Optimal",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OnPrimaryFixedDark
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectNutrient(NutrientType.FIBER) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Food Sources",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "Toggle Micronutrients",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MicroBarRow(
                        name = "Dietary Fiber",
                        badgeText = if (micros.fiberGrams >= goals.fiberTargetG * 0.7) "Optimal" else "Building",
                        isOptimal = micros.fiberGrams >= goals.fiberTargetG * 0.7,
                        valueText = "${micros.fiberGrams.roundToInt()}g / ${goals.fiberTargetG.roundToInt()}g",
                        fraction = (micros.fiberGrams / goals.fiberTargetG).toFloat().coerceIn(0f, 1f),
                        onClick = { onSelectNutrient(NutrientType.FIBER) }
                    )
                    MicroBarRow(
                        name = "Sodium",
                        badgeText = if (micros.sodiumMg <= goals.sodiumLimitMg) "Optimal" else "High",
                        isOptimal = micros.sodiumMg <= goals.sodiumLimitMg,
                        valueText = "${micros.sodiumMg.roundToInt()}mg / ${goals.sodiumLimitMg.roundToInt()}mg",
                        fraction = (micros.sodiumMg / goals.sodiumLimitMg).toFloat().coerceIn(0f, 1f),
                        onClick = { onSelectNutrient(NutrientType.SODIUM) }
                    )
                    MicroBarRow(
                        name = "Potassium",
                        badgeText = if (micros.potassiumMg >= goals.potassiumTargetMg * 0.75) "Optimal" else "Low",
                        isOptimal = micros.potassiumMg >= goals.potassiumTargetMg * 0.75,
                        valueText = "${micros.potassiumMg.roundToInt()}mg / ${goals.potassiumTargetMg.roundToInt()}mg",
                        fraction = (micros.potassiumMg / goals.potassiumTargetMg).toFloat().coerceIn(0f, 1f),
                        onClick = { onSelectNutrient(NutrientType.POTASSIUM) }
                    )

                    // Vitamin C & Vitamin D Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MicroSplitTile(
                            modifier = Modifier.weight(1f),
                            name = "Vitamin C",
                            currentText = "${micros.vitaminCMg.roundToInt()}mg / ${goals.vitaminCTargetMg.roundToInt()}mg",
                            pct = ((micros.vitaminCMg / goals.vitaminCTargetMg) * 100).roundToInt(),
                            isOptimal = micros.vitaminCMg >= goals.vitaminCTargetMg * 0.7,
                            onClick = { onSelectNutrient(NutrientType.VITAMIN_C) }
                        )
                        MicroSplitTile(
                            modifier = Modifier.weight(1f),
                            name = "Vitamin D",
                            currentText = "${micros.vitaminDMcg.roundToInt()}mcg / ${goals.vitaminDTargetMcg.roundToInt()}mcg",
                            pct = ((micros.vitaminDMcg / goals.vitaminDTargetMcg) * 100).roundToInt(),
                            isOptimal = micros.vitaminDMcg >= goals.vitaminDTargetMcg * 0.7,
                            onClick = { onSelectNutrient(NutrientType.VITAMIN_D) }
                        )
                    }

                    // Calcium & Iron Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MicroSplitTile(
                            modifier = Modifier.weight(1f),
                            name = "Calcium",
                            currentText = "${micros.calciumMg.roundToInt()}mg / ${goals.calciumTargetMg.roundToInt()}mg",
                            pct = ((micros.calciumMg / goals.calciumTargetMg) * 100).roundToInt(),
                            isOptimal = micros.calciumMg >= goals.calciumTargetMg * 0.7,
                            onClick = { onSelectNutrient(NutrientType.CALCIUM) }
                        )
                        MicroSplitTile(
                            modifier = Modifier.weight(1f),
                            name = "Iron",
                            currentText = "${(micros.ironMg * 10).roundToInt() / 10.0}mg / ${goals.ironTargetMg.roundToInt()}mg",
                            pct = ((micros.ironMg / goals.ironTargetMg) * 100).roundToInt(),
                            isOptimal = micros.ironMg >= goals.ironTargetMg * 0.7,
                            onClick = { onSelectNutrient(NutrientType.IRON) }
                        )
                    }

                    // Footer with link to all nutrients
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tap nutrient for food sources",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onSelectNutrient(NutrientType.FIBER) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "All Micronutrients",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    softWrap = false,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    modifier = Modifier.size(13.dp),
                                    tint = MaterialTheme.colorScheme.primary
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
private fun MicroBarRow(
    name: String,
    badgeText: String,
    isOptimal: Boolean,
    valueText: String,
    fraction: Float,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = if (isOptimal) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else SecondaryFixedPeach
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isOptimal) MaterialTheme.colorScheme.primary else OnSecondaryFixedDark
                    )
                }
            }
            Text(
                text = valueText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = if (isOptimal) MaterialTheme.colorScheme.primary else SecondaryAmber,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

@Composable
private fun MicroSplitTile(
    modifier: Modifier = Modifier,
    name: String,
    currentText: String,
    pct: Int,
    isOptimal: Boolean,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = name,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$pct%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isOptimal) MaterialTheme.colorScheme.primary else SecondaryAmber
                )
            }
            Text(
                text = currentText,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { (pct / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape),
                color = if (isOptimal) MaterialTheme.colorScheme.primary else SecondaryContainerOrange,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }
    }
}

@Composable
private fun MealSlotTimelineCard(
    slot: MealSlot,
    items: List<LoggedMealItem>,
    yesterdayItems: List<LoggedMealItem> = emptyList(),
    favoriteIds: Set<String> = emptySet(),
    recommendedKcal: Int,
    isExpanded: Boolean = true,
    onToggleExpand: () -> Unit = {},
    onQuickAddClick: () -> Unit,
    onQuickCaloriesClick: () -> Unit = {},
    onCopyYesterdayClick: () -> Unit = {},
    onEditMeal: (LoggedMealItem) -> Unit,
    onToggleFavoriteFood: (FoodItem) -> Unit = {},
    onRepeatMeal: (LoggedMealItem) -> Unit = {},
    onLogToToday: (LoggedMealItem) -> Unit = {},
    onDeleteMeal: (String) -> Unit
) {
    val slotIcon = when (slot) {
        MealSlot.BREAKFAST -> Icons.Default.WbTwilight
        MealSlot.LUNCH -> Icons.Default.WbSunny
        MealSlot.DINNER -> Icons.Default.DarkMode
        MealSlot.SNACKS -> Icons.Default.Cookie
    }
    val slotCalories = items.sumOf { it.totalCalories }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onToggleExpand),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = when (slot) {
                            MealSlot.LUNCH -> PrimaryFixedMint.copy(alpha = 0.5f)
                            MealSlot.DINNER -> MaterialTheme.colorScheme.surfaceContainer
                            else -> SecondaryFixedPeach.copy(alpha = 0.6f)
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = slotIcon,
                                contentDescription = null,
                                tint = when (slot) {
                                    MealSlot.LUNCH -> MaterialTheme.colorScheme.primary
                                    MealSlot.DINNER -> MaterialTheme.colorScheme.onSurfaceVariant
                                    else -> SecondaryAmber
                                },
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = slot.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (items.isNotEmpty()) {
                                val p = items.sumOf { it.totalProteinGrams }.roundToInt()
                                val c = items.sumOf { it.totalCarbsGrams }.roundToInt()
                                val f = items.sumOf { it.totalFatGrams }.roundToInt()
                                if (!isExpanded) {
                                    "$slotCalories kcal • P:${p}g C:${c}g F:${f}g • ${items.size} item${if (items.size > 1) "s" else ""}"
                                } else {
                                    "${items.first().timestampLabel} • $slotCalories kcal • ${items.size} item${if (items.size > 1) "s" else ""}"
                                }
                            } else {
                                "Recommended ~ $recommendedKcal kcal"
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (items.isEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Text(
                                text = "Pending",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        if (yesterdayItems.isNotEmpty()) {
                            Surface(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onCopyYesterdayClick),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy yesterday's ${slot.displayName}",
                                        modifier = Modifier.size(15.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onQuickCaloriesClick),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Quick kcal for ${slot.displayName}",
                                    modifier = Modifier.size(15.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onQuickAddClick),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Quick add to ${slot.displayName}",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Chevron Expand/Collapse Toggle Button
                    IconButton(
                        onClick = onToggleExpand,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse ${slot.displayName}" else "Expand ${slot.displayName}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (items.isEmpty()) {
                // Stitch Empty State Slot Card ("Log Dinner +")
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onQuickAddClick),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.65f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = PrimaryFixedMint
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = "Log ${slot.displayName} +",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "What are you nourishing yourself with?",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onQuickCaloriesClick),
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        modifier = Modifier.size(13.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text("⚡ Quick Kcal", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                }
                            }

                            if (yesterdayItems.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(onClick = onCopyYesterdayClick),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Text("📋 Copy Yesterday (${yesterdayItems.size})", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                items.forEach { meal ->
                    val isFav = meal.foodItem.id in favoriteIds
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onEditMeal(meal) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
                        tonalElevation = 1.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Top Row: Food Photo, Name, Macros, and Calories
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RemoteFoodImage(
                                    url = meal.foodItem.imageUrl,
                                    fallbackText = meal.foodItem.name,
                                    modifier = Modifier.size(54.dp),
                                    shape = RoundedCornerShape(12.dp)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = meal.foodItem.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${meal.totalCalories} kcal",
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Text(
                                        text = "${meal.totalWeightGrams.roundToInt()}g • ${(meal.portions * 100).roundToInt() / 100.0}x (${meal.foodItem.servingDescription})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        modifier = Modifier.padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = if (meal.badgeLabel == "Meal Prep") {
                                                SecondaryFixedPeach.copy(alpha = 0.7f)
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainer
                                            }
                                        ) {
                                            Text(
                                                text = meal.badgeLabel,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (meal.badgeLabel == "Meal Prep") {
                                                    SecondaryAmber
                                                } else {
                                                    OnTertiaryFixedVariant
                                                }
                                            )
                                        }
                                        Text(
                                            text = "P: ${meal.totalProteinGrams.roundToInt()}g • C: ${meal.totalCarbsGrams.roundToInt()}g • F: ${meal.totalFatGrams.roundToInt()}g",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            // Bottom Action Strip: Accessible Large Finger-Friendly Touch Targets (44dp - 48dp)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Log to Today Action Button (Touching card body opens Edit Portion)
                                Surface(
                                    modifier = Modifier
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onLogToToday(meal) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Today,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Log to Today",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Toggle Favourite Action (44dp x 44dp)
                                    Surface(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onToggleFavoriteFood(meal.foodItem) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isFav) SecondaryFixedPeach.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = if (isFav) "Remove favourite" else "Add favourite",
                                                tint = if (isFav) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    // Delete Action (44dp x 44dp)
                                    Surface(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onDeleteMeal(meal.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteOutline,
                                                contentDescription = "Delete ${meal.foodItem.name}",
                                                tint = MaterialTheme.colorScheme.outline,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
}
}

@Composable
private fun QuickLogSlotDialog(
    slot: MealSlot? = null,
    favoriteFoods: List<FoodItem> = emptyList(),
    recipes: List<Recipe> = emptyList(),
    customFoods: List<FoodItem> = emptyList(),
    preselectedFood: FoodItem? = null,
    onToggleFavorite: (FoodItem) -> Unit = {},
    onDismiss: () -> Unit,
    onLogSelected: (FoodItem, MealSlot, Double) -> Unit,
    onLogRecipePortion: ((Recipe, Double, MealSlot) -> Unit)? = null,
    onOpenQuickCalories: (MealSlot?) -> Unit = {},
    onGoToFullSearch: (MealSlot?) -> Unit
) {
    var targetSlot by remember(slot) { mutableStateOf<MealSlot?>(slot) }
    var searchQuery by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var toastMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(1800)
            toastMessage = null
        }
    }

    // Online search state — only searched when search button is pressed
    var onlineResults by remember { mutableStateOf<List<FoodItem>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }
    var hasSearchedOnline by remember { mutableStateOf(false) }
    var onlineSearchError by remember { mutableStateOf<String?>(null) }
    var lastSearchedQuery by remember { mutableStateOf("") }

    val q = searchQuery.trim()

    // DEFAULT TYPING SEARCH: Searches through Favourites immediately with zero network delay
    val matchingFavourites = remember(favoriteFoods, q) {
        if (q.isEmpty()) {
            favoriteFoods
        } else {
            favoriteFoods.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true) ||
                    (it.barcode?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    val matchingRecipes = remember(recipes, q) {
        if (q.isEmpty()) {
            recipes
        } else {
            recipes.filter { it.name.contains(q, ignoreCase = true) }
        }
    }

    val matchingCustom = remember(customFoods, q) {
        if (q.isEmpty()) {
            customFoods
        } else {
            customFoods.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.brandOrSource.contains(q, ignoreCase = true) ||
                    (it.barcode?.contains(q, ignoreCase = true) == true)
            }
        }
    }

    val localCatalogMatches = remember(q) {
        if (q.isEmpty()) {
            PublicFoodDataSource.verifiedCatalog.take(12)
        } else {
            PublicFoodDataSource.searchLocalCatalog(q)
        }
    }

    // Active Category Filter: Defaults to favourites
    var activeCategory by remember(favoriteFoods, recipes) {
        mutableStateOf(
            if (favoriteFoods.isNotEmpty()) "favorites"
            else if (recipes.isNotEmpty()) "recipes"
            else "catalog"
        )
    }

    // Currently selected item to log — starts null so user sees the search screen first!
    var selectedFood by remember(preselectedFood) {
        mutableStateOf<FoodItem?>(preselectedFood)
    }
    var portions by remember { mutableDoubleStateOf(1.0) }
    val favoriteIds = remember(favoriteFoods) { favoriteFoods.map { it.id }.toSet() }

    var isEditingFoodNutrition by remember(selectedFood) { mutableStateOf(false) }
    var editServingDescription by remember(selectedFood) {
        mutableStateOf(selectedFood?.servingDescription ?: "1 serving")
    }
    var editServingWeightGrams by remember(selectedFood) {
        mutableStateOf(
            selectedFood?.let {
                if (it.servingWeightGrams % 1.0 == 0.0) it.servingWeightGrams.toInt().toString()
                else it.servingWeightGrams.toString()
            } ?: "100"
        )
    }
    var editNutritionBasis by remember(selectedFood) {
        mutableStateOf(selectedFood?.nutritionBasis ?: (if (selectedFood?.servingWeightGrams == 100.0) "per_100g" else "per_serving"))
    }
    var editCaloriesText by remember(selectedFood) {
        mutableStateOf(if ((selectedFood?.effectiveBaseCalories ?: 0) > 0) selectedFood?.effectiveBaseCalories?.toString() ?: "" else (selectedFood?.calories?.toString() ?: ""))
    }
    var editProteinText by remember(selectedFood) {
        val p = selectedFood?.effectiveBaseProtein ?: (selectedFood?.proteinGrams ?: 0.0)
        mutableStateOf(if (p > 0.0) (if (p % 1.0 == 0.0) p.toInt().toString() else p.toString()) else "")
    }
    var editCarbsText by remember(selectedFood) {
        val c = selectedFood?.effectiveBaseCarbs ?: (selectedFood?.carbsGrams ?: 0.0)
        mutableStateOf(if (c > 0.0) (if (c % 1.0 == 0.0) c.toInt().toString() else c.toString()) else "")
    }
    var editFatText by remember(selectedFood) {
        val f = selectedFood?.effectiveBaseFat ?: (selectedFood?.fatGrams ?: 0.0)
        mutableStateOf(if (f > 0.0) (if (f % 1.0 == 0.0) f.toInt().toString() else f.toString()) else "")
    }
    val qm = selectedFood?.baseMicros ?: selectedFood?.micros
    var editFiberText by remember(selectedFood) { mutableStateOf(if ((qm?.fiberGrams ?: 0.0) > 0.0) qm?.fiberGrams?.toString() ?: "" else "") }
    var editSodiumText by remember(selectedFood) { mutableStateOf(if ((qm?.sodiumMg ?: 0.0) > 0.0) qm?.sodiumMg?.toString() ?: "" else "") }
    var editPotassiumText by remember(selectedFood) { mutableStateOf(if ((qm?.potassiumMg ?: 0.0) > 0.0) qm?.potassiumMg?.toString() ?: "" else "") }
    var editCalciumText by remember(selectedFood) { mutableStateOf(if ((qm?.calciumMg ?: 0.0) > 0.0) qm?.calciumMg?.toString() ?: "" else "") }
    var editIronText by remember(selectedFood) { mutableStateOf(if ((qm?.ironMg ?: 0.0) > 0.0) qm?.ironMg?.toString() ?: "" else "") }
    var showMicrosInQuickLog by remember { mutableStateOf(false) }

    val effectiveSelectedFood = remember(
        selectedFood, isEditingFoodNutrition, editServingDescription, editServingWeightGrams,
        editNutritionBasis, editCaloriesText, editProteinText, editCarbsText, editFatText,
        editFiberText, editSodiumText, editPotassiumText, editCalciumText, editIronText
    ) {
        selectedFood?.let { food ->
            if (!isEditingFoodNutrition) food
            else {
                val effW = editServingWeightGrams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: food.servingWeightGrams
                val effD = editServingDescription.trim().ifEmpty { food.servingDescription }
                val scaleRatio = if (editNutritionBasis == "per_100g") effW / 100.0 else 1.0
                val rawCal = editCaloriesText.toIntOrNull() ?: food.effectiveBaseCalories
                val rawP = editProteinText.toDoubleOrNull() ?: food.effectiveBaseProtein
                val rawC = editCarbsText.toDoubleOrNull() ?: food.effectiveBaseCarbs
                val rawF = editFatText.toDoubleOrNull() ?: food.effectiveBaseFat
                food.copy(
                    servingDescription = effD,
                    servingWeightGrams = effW,
                    macroReferenceWeightGrams = if (editNutritionBasis == "per_100g") 100.0 else effW,
                    nutritionBasis = editNutritionBasis,
                    baseCalories = rawCal,
                    baseProteinGrams = rawP,
                    baseCarbsGrams = rawC,
                    baseFatGrams = rawF,
                    calories = (rawCal * scaleRatio).roundToInt(),
                    proteinGrams = ((rawP * scaleRatio) * 10).roundToInt() / 10.0,
                    carbsGrams = ((rawC * scaleRatio) * 10).roundToInt() / 10.0,
                    fatGrams = ((rawF * scaleRatio) * 10).roundToInt() / 10.0,
                    micros = food.micros.copy(
                        fiberGrams = (((editFiberText.toDoubleOrNull() ?: food.micros.fiberGrams)) * scaleRatio * 10).roundToInt() / 10.0,
                        sodiumMg = (((editSodiumText.toDoubleOrNull() ?: food.micros.sodiumMg)) * scaleRatio).roundToInt().toDouble(),
                        potassiumMg = (((editPotassiumText.toDoubleOrNull() ?: food.micros.potassiumMg)) * scaleRatio).roundToInt().toDouble(),
                        calciumMg = (((editCalciumText.toDoubleOrNull() ?: food.micros.calciumMg)) * scaleRatio).roundToInt().toDouble(),
                        ironMg = (((editIronText.toDoubleOrNull() ?: food.micros.ironMg)) * scaleRatio * 10).roundToInt() / 10.0
                    )
                )
            }
        }
    }

    // Recipe portioning state
    var selectedRecipe by remember { mutableStateOf<Recipe?>(null) }
    var recipePortionMode by remember { mutableStateOf("portions") } // "portions" or "cooked_weight"
    var recipePortions by remember { mutableDoubleStateOf(1.0) }
    var recipeCookedGramsText by remember(selectedRecipe) {
        mutableStateOf(
            selectedRecipe?.let { rec ->
                rec.cookedWeightGrams?.let { ((it / rec.totalServings).roundToInt()).toString() } ?: ""
            } ?: ""
        )
    }

    // ONLINE SEARCH: ONLY executed when the search button is pressed or ImeAction.Search is triggered
    val performOnlineSearch: () -> Unit = {
        if (q.length >= 2 && !isSearchingOnline) {
            keyboardController?.hide()
            lastSearchedQuery = q
            coroutineScope.launch {
                isSearchingOnline = true
                hasSearchedOnline = true
                onlineSearchError = null
                try {
                    val remote = PublicFoodDataSource.searchPublicDatabases(q)
                    onlineResults = remote
                    activeCategory = "online"
                    selectedFood = null
                    selectedRecipe = null
                } catch (e: Exception) {
                    onlineSearchError = "Network error: ${e.message}"
                } finally {
                    isSearchingOnline = false
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Title and Close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (targetSlot != null) "Log to ${targetSlot!!.displayName}" else "Log Food",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (targetSlot == null) {
                            Text(
                                text = "Meal Slot: * (Mandatory — Choose meal)",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(20.dp))
                    }
                }

                // Mandatory Meal Slot Selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { s ->
                        FilterChip(
                            selected = targetSlot == s,
                            onClick = { targetSlot = s },
                            label = { Text(s.displayName, fontSize = 11.sp, fontWeight = if (targetSlot == s) FontWeight.Bold else FontWeight.Normal) }
                        )
                    }
                }

                // Mini Search Bar: Default searches Favourites while typing, searches Online only when button pressed
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        if (hasSearchedOnline && it.trim() != lastSearchedQuery) {
                            onlineResults = emptyList()
                            hasSearchedOnline = false
                        }
                        // Default back to favorites tab if user is typing
                        if (activeCategory == "online" && !hasSearchedOnline) {
                            activeCategory = if (favoriteFoods.isNotEmpty()) "favorites" else "catalog"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search favourites (tap 🔍 for online)...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(end = 6.dp)
                        ) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchQuery = ""
                                        onlineResults = emptyList()
                                        hasSearchedOnline = false
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Explicit Search Online Button
                            Surface(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(
                                        enabled = q.length >= 2 && !isSearchingOnline,
                                        onClick = performOnlineSearch
                                    ),
                                shape = CircleShape,
                                color = if (q.length >= 2) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSearchingOnline) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search Online Databases",
                                            tint = if (q.length >= 2) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Online",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (q.length >= 2) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { performOnlineSearch() }),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Callout banner when typing prompts user they can search online by pressing the button
                if (q.length >= 2 && !hasSearchedOnline && !isSearchingOnline) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = performOnlineSearch),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Tap 🔍 Online to search USDA databases for \"$q\"",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }

                // Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = activeCategory == "favorites",
                        onClick = {
                            activeCategory = "favorites"
                            selectedRecipe = null
                            if (matchingFavourites.isNotEmpty()) {
                                selectedFood = matchingFavourites.first()
                            }
                        },
                        label = { Text("★ Favourites (${matchingFavourites.size})", fontSize = 11.sp) }
                    )

                    FilterChip(
                        selected = activeCategory == "recipes",
                        onClick = {
                            activeCategory = "recipes"
                            selectedFood = null
                            if (selectedRecipe == null && matchingRecipes.isNotEmpty()) {
                                selectedRecipe = matchingRecipes.first()
                            }
                        },
                        label = { Text("🍲 Recipes (${matchingRecipes.size})", fontSize = 11.sp) }
                    )

                    if (hasSearchedOnline || onlineResults.isNotEmpty() || isSearchingOnline) {
                        FilterChip(
                            selected = activeCategory == "online",
                            onClick = {
                                activeCategory = "online"
                                selectedRecipe = null
                                if (onlineResults.isNotEmpty()) {
                                    selectedFood = onlineResults.first()
                                }
                            },
                            label = {
                                Text(
                                    if (isSearchingOnline) "🌐 Searching..." else "🌐 Online (${onlineResults.size})",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        )
                    }

                    if (matchingCustom.isNotEmpty()) {
                        FilterChip(
                            selected = activeCategory == "custom",
                            onClick = {
                                activeCategory = "custom"
                                selectedRecipe = null
                                selectedFood = matchingCustom.first()
                            },
                            label = { Text("Custom (${matchingCustom.size})", fontSize = 11.sp) }
                        )
                    }

                    FilterChip(
                        selected = activeCategory == "catalog",
                        onClick = {
                            activeCategory = "catalog"
                            selectedRecipe = null
                            if (localCatalogMatches.isNotEmpty()) {
                                selectedFood = localCatalogMatches.first()
                            }
                        },
                        label = { Text("Verified (${localCatalogMatches.size})", fontSize = 11.sp) }
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Immediate toast feedback for favorite toggling
                toastMessage?.let { msg ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = msg,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Online Search Loading or Error banner
                if (isSearchingOnline) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Searching USDA & online databases for \"$lastSearchedQuery\"...",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                onlineSearchError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                // Category 1: Recipes
                if (activeCategory == "recipes") {
                    if (matchingRecipes.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (q.isEmpty()) "No recipes saved yet" else "No recipes matching '$q'",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Create recipes in the Recipes tab to batch portion and log them here.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else if (selectedRecipe == null) {
                        // Show full list of recipes when none selected
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 340.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(matchingRecipes, key = { it.id }) { rec ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            selectedRecipe = rec
                                            selectedFood = null
                                            recipePortions = 1.0
                                            recipeCookedGramsText = rec.cookedWeightGrams?.let {
                                                ((it / rec.totalServings).roundToInt()).toString()
                                            } ?: ""
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.name,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val yieldInfo = if (rec.cookedWeightGrams != null) {
                                                "${rec.cookedWeightGrams.roundToInt()}g cooked (${rec.totalServings} portions)"
                                            } else {
                                                "${rec.batchWeightGrams.roundToInt()}g raw (${rec.totalServings} portions)"
                                            }
                                            Text(
                                                text = "$yieldInfo • P:${rec.proteinPerServing.roundToInt()}g C:${rec.carbsPerServing.roundToInt()}g F:${rec.fatPerServing.roundToInt()}g",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "${rec.caloriesPerServing} kcal",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = "per portion",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Recipe is selected: Show recipe header with Change button and portion controls
                        val rec = selectedRecipe!!
                        val recFood = remember(rec) { rec.toFoodItem() }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Selected Recipe:", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    Text(text = rec.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                TextButton(
                                    onClick = { selectedRecipe = null },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Change", fontSize = 11.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = recipePortionMode == "portions",
                                onClick = { recipePortionMode = "portions" },
                                label = { Text("By Servings (1/${rec.totalServings})", fontSize = 11.sp) }
                            )
                            FilterChip(
                                selected = recipePortionMode == "cooked_weight",
                                onClick = {
                                    recipePortionMode = "cooked_weight"
                                    if (recipeCookedGramsText.isBlank()) {
                                        val defGrams = (rec.effectiveWeightGrams / rec.totalServings).roundToInt()
                                        recipeCookedGramsText = defGrams.toString()
                                        recipePortions = (defGrams.toDouble() / rec.effectiveWeightGrams) * rec.totalServings
                                    }
                                },
                                label = { Text("⚖️ Cooked Weight", fontSize = 11.sp) }
                            )
                        }

                        if (recipePortionMode == "portions") {
                            QuantityInputEditor(
                                baseServingGrams = recFood.servingWeightGrams,
                                servingDescription = recFood.servingDescription,
                                portions = recipePortions,
                                onPortionsChange = { recipePortions = it }
                            )
                        } else {
                            OutlinedTextField(
                                value = recipeCookedGramsText,
                                onValueChange = { input ->
                                    val filtered = input.filter { it.isDigit() || it == '.' }
                                    recipeCookedGramsText = filtered
                                    val g = filtered.toDoubleOrNull() ?: 0.0
                                    val batchTotal = rec.effectiveWeightGrams.coerceAtLeast(1.0)
                                    recipePortions = (g / batchTotal) * rec.totalServings
                                },
                                label = { Text("Plate Weight (grams)", fontSize = 11.sp) },
                                suffix = { Text("g", fontSize = 11.sp) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                    }
                } else {
                    // Category 2: Food Items (Favourites, Online, Custom, Verified)
                    val displayFoods = when (activeCategory) {
                        "favorites" -> matchingFavourites
                        "online" -> onlineResults
                        "custom" -> matchingCustom
                        else -> localCatalogMatches
                    }

                    if (displayFoods.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = when (activeCategory) {
                                        "favorites" -> if (q.isEmpty()) "No favourites saved yet" else "No favourite matching '$q'"
                                        "online" -> if (!hasSearchedOnline) "Press 'Online' above to query USDA" else "No online foods found for '$q'"
                                        "custom" -> "No custom foods found"
                                        else -> "No catalog matches"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                if (activeCategory == "favorites" && q.isNotEmpty() && !hasSearchedOnline) {
                                    Button(
                                        onClick = performOnlineSearch,
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Search online databases for \"$q\"", fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    } else if (selectedFood == null) {
                        // Full Search Results View (Default before selecting a food!)
                        Text(
                            text = "${displayFoods.size} items • Tap any item to set portion & log",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 340.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(displayFoods, key = { it.id }) { item ->
                                val isFav = item.id in favoriteIds
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selectedFood = item
                                            selectedRecipe = null
                                            portions = 1.0
                                        },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        // Food Photo / Fallback Box
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        ) {
                                            RemoteFoodImage(
                                                url = item.imageUrl,
                                                fallbackText = item.name.take(2).uppercase(),
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (isFav) {
                                                    Text(text = "★", color = SecondaryAmber, fontSize = 12.sp)
                                                }
                                                Text(
                                                    text = item.name,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "${item.brandOrSource} • ${item.servingDescription}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = "${item.calories} kcal",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                                                Text(text = "P ${item.proteinGrams.roundToInt()}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                                                Text(text = "C ${item.carbsGrams.roundToInt()}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(text = "•", fontSize = 10.sp, color = MaterialTheme.colorScheme.outlineVariant)
                                                Text(text = "F ${item.fatGrams.roundToInt()}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    onToggleFavorite(item)
                                                    toastMessage = if (isFav) "Removed ${item.name} from Favourites" else "Saved ${item.name} to Favourites!"
                                                },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                    contentDescription = "Toggle Favourite",
                                                    tint = if (isFav) SecondaryAmber else MaterialTheme.colorScheme.outline,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "Log",
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Food IS Selected: Show selected card header with Change button & Portion Editor
                        val food = selectedFood!!
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    ) {
                                        RemoteFoodImage(
                                            url = food.imageUrl,
                                            fallbackText = food.name.take(2).uppercase(),
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Selected for ${targetSlot?.displayName ?: "Meal"}:",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = food.name,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                TextButton(
                                    onClick = { selectedFood = null },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text("Change Food", fontSize = 11.sp)
                                }
                            }
                        }

                        val effectiveFood = effectiveSelectedFood ?: food

                        // Quantity / Portion editor for the selected food
                        QuantityInputEditor(
                            baseServingGrams = effectiveFood.servingWeightGrams,
                            servingDescription = effectiveFood.servingDescription,
                            portions = portions,
                            onPortionsChange = { portions = it }
                        )

                        // Quick Nutrition summary & editing
                        val totalGrams = (effectiveFood.servingWeightGrams * portions).roundToInt()
                        val scaledKcal = (effectiveFood.calories * portions).roundToInt()
                        val scaledPro = (effectiveFood.proteinGrams * portions).roundToInt()
                        val scaledCarbs = (effectiveFood.carbsGrams * portions).roundToInt()
                        val scaledFat = (effectiveFood.fatGrams * portions).roundToInt()

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${totalGrams}g total (${portions}x serving)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isEditingFoodNutrition) "Done Editing" else "Edit Nutrition",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { isEditingFoodNutrition = !isEditingFoodNutrition }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("$scaledKcal kcal", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text("P: ${scaledPro}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("C: ${scaledCarbs}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("F: ${scaledFat}g", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                if (isEditingFoodNutrition) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = editServingDescription,
                                            onValueChange = { editServingDescription = it },
                                            label = { Text("Serving Size", fontSize = 10.sp) },
                                            placeholder = { Text("1 scoop, 1 plate", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1.2f),
                                            singleLine = true
                                        )
                                        OutlinedTextField(
                                            value = editServingWeightGrams,
                                            onValueChange = { editServingWeightGrams = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                            label = { Text("Weight (g)", fontSize = 10.sp) },
                                            modifier = Modifier.weight(0.8f),
                                            singleLine = true,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                        )
                                    }

                                    val effWQuick = editServingWeightGrams.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 100.0
                                    val is100gQuick = editNutritionBasis == "per_100g"

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FilterChip(
                                            selected = is100gQuick,
                                            onClick = {
                                                if (!is100gQuick && effWQuick != 100.0) {
                                                    val factor = 100.0 / effWQuick
                                                    editCaloriesText = convertCalValue(editCaloriesText, factor)
                                                    editProteinText = convertMacroValue(editProteinText, factor)
                                                    editCarbsText = convertMacroValue(editCarbsText, factor)
                                                    editFatText = convertMacroValue(editFatText, factor)
                                                    editFiberText = convertMacroValue(editFiberText, factor)
                                                    editSodiumText = convertMacroValue(editSodiumText, factor)
                                                    editPotassiumText = convertMacroValue(editPotassiumText, factor)
                                                    editCalciumText = convertMacroValue(editCalciumText, factor)
                                                    editIronText = convertMacroValue(editIronText, factor)
                                                }
                                                editNutritionBasis = "per_100g"
                                            },
                                            label = { Text("Per 100g", fontSize = 10.sp, fontWeight = if (is100gQuick) FontWeight.Bold else FontWeight.Normal) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        FilterChip(
                                            selected = !is100gQuick,
                                            onClick = {
                                                if (is100gQuick && effWQuick != 100.0) {
                                                    val factor = effWQuick / 100.0
                                                    editCaloriesText = convertCalValue(editCaloriesText, factor)
                                                    editProteinText = convertMacroValue(editProteinText, factor)
                                                    editCarbsText = convertMacroValue(editCarbsText, factor)
                                                    editFatText = convertMacroValue(editFatText, factor)
                                                    editFiberText = convertMacroValue(editFiberText, factor)
                                                    editSodiumText = convertMacroValue(editSodiumText, factor)
                                                    editPotassiumText = convertMacroValue(editPotassiumText, factor)
                                                    editCalciumText = convertMacroValue(editCalciumText, factor)
                                                    editIronText = convertMacroValue(editIronText, factor)
                                                }
                                                editNutritionBasis = "per_serving"
                                            },
                                            label = { Text("Per Serving (${effWQuick.roundToInt()}g)", fontSize = 10.sp, fontWeight = if (!is100gQuick) FontWeight.Bold else FontWeight.Normal) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    val quickBasisLabel = if (is100gQuick) "per 100g" else "per serving (${effWQuick.roundToInt()}g)"
                                    Text(
                                        text = "Macros below entered $quickBasisLabel",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = editCaloriesText,
                                            onValueChange = { editCaloriesText = it },
                                            label = { Text("Kcal", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                        )
                                        OutlinedTextField(
                                            value = editProteinText,
                                            onValueChange = { editProteinText = it },
                                            label = { Text("Pro (g)", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                        )
                                        OutlinedTextField(
                                            value = editCarbsText,
                                            onValueChange = { editCarbsText = it },
                                            label = { Text("Carb (g)", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                        )
                                        OutlinedTextField(
                                            value = editFatText,
                                            onValueChange = { editFatText = it },
                                            label = { Text("Fat (g)", fontSize = 10.sp) },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (showMicrosInQuickLog) "Hide Micronutrients ▲" else "Edit Micronutrients (Fiber, Na, K...) ▼",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { showMicrosInQuickLog = !showMicrosInQuickLog }
                                                .padding(vertical = 4.dp)
                                        )
                                    }

                                    if (showMicrosInQuickLog) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = editFiberText,
                                                onValueChange = { editFiberText = it },
                                                label = { Text("Fiber (g)", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                            )
                                            OutlinedTextField(
                                                value = editSodiumText,
                                                onValueChange = { editSodiumText = it },
                                                label = { Text("Na (mg)", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                            )
                                            OutlinedTextField(
                                                value = editPotassiumText,
                                                onValueChange = { editPotassiumText = it },
                                                label = { Text("K (mg)", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = editCalciumText,
                                                onValueChange = { editCalciumText = it },
                                                label = { Text("Ca (mg)", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                            )
                                            OutlinedTextField(
                                                value = editIronText,
                                                onValueChange = { editIronText = it },
                                                label = { Text("Fe (mg)", fontSize = 10.sp) },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            val validSlot = targetSlot
            if (activeCategory == "recipes" && selectedRecipe != null) {
                val rec = selectedRecipe!!
                val scaledKcal = (rec.caloriesPerServing * recipePortions).roundToInt()
                val roundedPortions = (recipePortions * 100).roundToInt() / 100.0
                Button(
                    onClick = {
                        if (validSlot != null) {
                            onLogRecipePortion?.invoke(rec, recipePortions, validSlot)
                        }
                    },
                    enabled = validSlot != null,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(if (validSlot != null) "Log ${roundedPortions}x ($scaledKcal kcal) to ${validSlot.displayName}" else "Select Meal Slot *")
                }
            } else if (selectedFood != null) {
                val food = effectiveSelectedFood ?: selectedFood!!
                val isFav = food.id in favoriteIds
                val grams = (food.servingWeightGrams * portions).roundToInt()
                val kcal = (food.calories * portions).roundToInt()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            onToggleFavorite(food)
                            toastMessage = if (isFav) "Removed ${food.name} from Favourites" else "Saved ${food.name} to Favourites!"
                        },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = null,
                            tint = if (isFav) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isFav) "Saved ★" else "+ Favourite",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFav) SecondaryAmber else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Button(
                        onClick = {
                            if (validSlot != null) {
                                onLogSelected(food, validSlot, portions)
                            }
                        },
                        enabled = validSlot != null,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (validSlot != null) "Log to ${validSlot.displayName} (${grams}g)" else "Select Meal Slot *",
                            fontSize = 11.sp
                        )
                    }
                }
            } else {
                Button(
                    onClick = {},
                    enabled = false,
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                ) {
                    Text(if (validSlot == null) "Choose Meal Slot & Food" else "Tap a food above to log")
                }
            }
        },
        dismissButton = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onOpenQuickCalories(targetSlot) }) {
                    Text("⚡ Quick Kcal", color = MaterialTheme.colorScheme.primary)
                }
                TextButton(onClick = { onGoToFullSearch(targetSlot) }) {
                    Text("Full Search")
                }
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
            }
        }
    )
}

@Composable
private fun EditLoggedMealQuantityDialog(
    meal: LoggedMealItem,
    dialogTitle: String = "Edit Logged Quantity",
    confirmButtonText: String? = null,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onEditPhoto: () -> Unit = {},
    onDismiss: () -> Unit,
    onConfirmUpdate: (Double, MealSlot) -> Unit
) {
    var portions by remember(meal) { mutableDoubleStateOf(meal.portions) }
    var selectedSlot by remember(meal) { mutableStateOf(meal.mealSlot) }
    val food = meal.foodItem
    val totalGrams = (food.servingWeightGrams * portions).roundToInt()
    val scaledKcal = (food.calories * portions).roundToInt()
    val scaledPro = (food.proteinGrams * portions).roundToInt()
    val scaledCarbs = (food.carbsGrams * portions).roundToInt()
    val scaledFat = (food.fatGrams * portions).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(dialogTitle, fontWeight = FontWeight.Bold)
                    Text(
                        text = food.name,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = "Toggle Favourite",
                        tint = if (isFavorite) SecondaryAmber else MaterialTheme.colorScheme.outline
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Food Photo & Google Photo Search Launcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RemoteFoodImage(
                        url = food.imageUrl,
                        fallbackText = food.name,
                        modifier = Modifier
                            .size(52.dp)
                            .clickable(onClick = onEditPhoto),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (food.imageUrl != null) "Photo saved with item" else "No image attached",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        OutlinedButton(
                            onClick = onEditPhoto,
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Search / Add Google Photo",
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                QuantityInputEditor(
                    baseServingGrams = food.servingWeightGrams,
                    servingDescription = food.servingDescription,
                    portions = portions,
                    onPortionsChange = { portions = it }
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "Updated Nutrition ($totalGrams g):",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$scaledKcal kcal • P: ${scaledPro}g • C: ${scaledCarbs}g • F: ${scaledFat}g",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text("Meal Slot:", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = selectedSlot == slot,
                            onClick = { selectedSlot = slot },
                            label = { Text(slot.displayName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmUpdate(portions, selectedSlot) }) {
                Text(confirmButtonText?.let { "$it (${totalGrams}g • $scaledKcal kcal)" } ?: "Save (${totalGrams}g • $scaledKcal kcal)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

enum class NutrientCategory { MACRO, MICRO }

enum class NutrientType(
    val displayName: String,
    val unit: String,
    val category: NutrientCategory,
    val isLimit: Boolean = false
) {
    CALORIES("Calories", "kcal", NutrientCategory.MACRO),
    PROTEIN("Protein", "g", NutrientCategory.MACRO),
    CARBS("Carbohydrates", "g", NutrientCategory.MACRO),
    FAT("Fat", "g", NutrientCategory.MACRO),
    FIBER("Dietary Fiber", "g", NutrientCategory.MICRO),
    SODIUM("Sodium", "mg", NutrientCategory.MICRO, isLimit = true),
    POTASSIUM("Potassium", "mg", NutrientCategory.MICRO),
    VITAMIN_C("Vitamin C", "mg", NutrientCategory.MICRO),
    VITAMIN_D("Vitamin D", "mcg", NutrientCategory.MICRO),
    CALCIUM("Calcium", "mg", NutrientCategory.MICRO),
    IRON("Iron", "mg", NutrientCategory.MICRO),
    MAGNESIUM("Magnesium", "mg", NutrientCategory.MICRO),
    ZINC("Zinc", "mg", NutrientCategory.MICRO),
    VITAMIN_B12("Vitamin B12", "mcg", NutrientCategory.MICRO)
}

data class FoodNutrientContribution(
    val loggedMeal: LoggedMealItem,
    val amount: Double,
    val percentageOfTotal: Double
)

private fun getNutrientContributions(
    nutrient: NutrientType,
    meals: List<LoggedMealItem>
): List<FoodNutrientContribution> {
    val itemsWithAmount = meals.map { meal ->
        val amount = when (nutrient) {
            NutrientType.CALORIES -> meal.totalCalories.toDouble()
            NutrientType.PROTEIN -> meal.totalProteinGrams
            NutrientType.CARBS -> meal.totalCarbsGrams
            NutrientType.FAT -> meal.totalFatGrams
            NutrientType.FIBER -> meal.totalMicros.fiberGrams
            NutrientType.SODIUM -> meal.totalMicros.sodiumMg
            NutrientType.POTASSIUM -> meal.totalMicros.potassiumMg
            NutrientType.VITAMIN_C -> meal.totalMicros.vitaminCMg
            NutrientType.VITAMIN_D -> meal.totalMicros.vitaminDMcg
            NutrientType.CALCIUM -> meal.totalMicros.calciumMg
            NutrientType.IRON -> meal.totalMicros.ironMg
            NutrientType.MAGNESIUM -> meal.totalMicros.magnesiumMg
            NutrientType.ZINC -> meal.totalMicros.zincMg
            NutrientType.VITAMIN_B12 -> meal.totalMicros.vitaminB12Mcg
        }
        meal to amount
    }.filter { it.second > 0.001 }

    val total = itemsWithAmount.sumOf { it.second }
    return itemsWithAmount.sortedByDescending { it.second }.map { (meal, amount) ->
        val pct = if (total > 0.0) (amount / total) * 100.0 else 0.0
        FoodNutrientContribution(meal, amount, pct)
    }
}

private fun getNutrientTarget(nutrient: NutrientType, goals: NutritionGoals): Double {
    return when (nutrient) {
        NutrientType.CALORIES -> goals.dailyCalorieTarget.toDouble()
        NutrientType.PROTEIN -> goals.proteinTargetGrams.toDouble()
        NutrientType.CARBS -> goals.carbsTargetGrams.toDouble()
        NutrientType.FAT -> goals.fatTargetGrams.toDouble()
        NutrientType.FIBER -> goals.fiberTargetG
        NutrientType.SODIUM -> goals.sodiumLimitMg
        NutrientType.POTASSIUM -> goals.potassiumTargetMg
        NutrientType.VITAMIN_C -> goals.vitaminCTargetMg
        NutrientType.VITAMIN_D -> goals.vitaminDTargetMcg
        NutrientType.CALCIUM -> goals.calciumTargetMg
        NutrientType.IRON -> goals.ironTargetMg
        NutrientType.MAGNESIUM -> goals.magnesiumTargetMg
        NutrientType.ZINC -> goals.zincTargetMg
        NutrientType.VITAMIN_B12 -> goals.vitaminB12TargetMcg
    }
}

private data class RecipeIngredientContribution(
    val name: String,
    val amount: Double,
    val pctOfRecipe: Double,
    val portionGrams: Double
)

private fun getIngredientNutrientAmount(ingredient: RecipeIngredient, nutrient: NutrientType): Double {
    return when (nutrient) {
        NutrientType.CALORIES -> ingredient.calories.toDouble()
        NutrientType.PROTEIN -> ingredient.proteinGrams
        NutrientType.CARBS -> ingredient.carbsGrams
        NutrientType.FAT -> ingredient.fatGrams
        NutrientType.FIBER -> ingredient.micros.fiberGrams
        NutrientType.SODIUM -> ingredient.micros.sodiumMg
        NutrientType.POTASSIUM -> ingredient.micros.potassiumMg
        NutrientType.VITAMIN_C -> ingredient.micros.vitaminCMg
        NutrientType.VITAMIN_D -> ingredient.micros.vitaminDMcg
        NutrientType.CALCIUM -> ingredient.micros.calciumMg
        NutrientType.IRON -> ingredient.micros.ironMg
        NutrientType.MAGNESIUM -> ingredient.micros.magnesiumMg
        NutrientType.ZINC -> ingredient.micros.zincMg
        NutrientType.VITAMIN_B12 -> ingredient.micros.vitaminB12Mcg
    }
}

@Composable
fun NutrientBreakdownDetailDialog(
    initialNutrient: NutrientType,
    meals: List<LoggedMealItem>,
    goals: NutritionGoals,
    recipes: List<Recipe> = emptyList(),
    dateLabel: String,
    onDismiss: () -> Unit
) {
    var selectedNutrient by remember { mutableStateOf(initialNutrient) }

    val target = getNutrientTarget(selectedNutrient, goals)
    val contributions = remember(selectedNutrient, meals) {
        getNutrientContributions(selectedNutrient, meals)
    }
    val totalAmount = remember(contributions) {
        contributions.sumOf { it.amount }
    }
    val fraction = if (target > 0) (totalAmount / target).toFloat().coerceIn(0f, 1.5f) else 0f
    val pctOfGoal = if (target > 0) ((totalAmount / target) * 100).roundToInt() else 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (selectedNutrient.category == NutrientCategory.MACRO) Icons.Default.Analytics else Icons.Default.Science,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "${selectedNutrient.displayName} Sources",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Contributing foods for $dateLabel",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Nutrient Category Selector Strip (Macros & Micros)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NutrientType.entries.forEach { n ->
                        val isSelected = n == selectedNutrient
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedNutrient = n },
                            label = {
                                Text(
                                    text = n.displayName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        )
                    }
                }

                // Daily Intake Summary Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Intake",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val statusLabel = when {
                                selectedNutrient.isLimit -> {
                                    if (totalAmount <= target) "Within Limit" else "Exceeds Limit"
                                }
                                pctOfGoal >= 100 -> "Goal Reached"
                                pctOfGoal >= 70 -> "Optimal"
                                else -> "Building"
                            }
                            val statusColor = when {
                                selectedNutrient.isLimit && totalAmount > target -> MaterialTheme.colorScheme.error
                                pctOfGoal >= 70 -> MaterialTheme.colorScheme.primary
                                else -> SecondaryAmber
                            }
                            Surface(
                                shape = CircleShape,
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = statusLabel,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            val formattedTotal = if (totalAmount >= 10.0) totalAmount.roundToInt().toString() else String.format(Locale.US, "%.1f", totalAmount)
                            val formattedTarget = if (target >= 10.0) target.roundToInt().toString() else String.format(Locale.US, "%.1f", target)
                            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = formattedTotal,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${selectedNutrient.unit} / $formattedTarget ${selectedNutrient.unit}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 2.dp)
                                )
                            }
                            Text(
                                text = "$pctOfGoal%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { fraction.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = if (selectedNutrient.isLimit && totalAmount > target) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }

                // Contributing Foods List Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Contributing Foods (${contributions.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Share of total",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Contributing Foods List
                if (contributions.isEmpty()) {
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "No ${selectedNutrient.displayName} Logged",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "None of the foods logged for this date provide ${selectedNutrient.displayName.lowercase()}. Log your meals to track where your nutrients come from.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(contributions, key = { it.loggedMeal.id }) { item ->
                            val meal = item.loggedMeal
                            val formattedAmount = if (item.amount >= 10.0) item.amount.roundToInt().toString() else String.format(Locale.US, "%.1f", item.amount)
                            val pct = item.percentageOfTotal.roundToInt()

                            val recipe = remember(meal, recipes) {
                                recipes.find {
                                    it.id == meal.recipeId ||
                                        "recipe_${it.id}" == meal.foodItem.id ||
                                        it.id == meal.foodItem.id ||
                                        it.name.equals(meal.foodItem.name, ignoreCase = true)
                                }
                            }

                            val ingredientContributions = remember(recipe, selectedNutrient, meal.portions, item.amount) {
                                if (recipe != null) {
                                    val safeServings = recipe.totalServings.coerceAtLeast(1)
                                    val portionFraction = meal.portions / safeServings
                                    recipe.ingredients.map { ing ->
                                        val ingAmount = getIngredientNutrientAmount(ing, selectedNutrient) * portionFraction
                                        val ingPortionGrams = ing.amountGrams * portionFraction
                                        val ingPct = if (item.amount > 0.0) (ingAmount / item.amount) * 100.0 else 0.0
                                        RecipeIngredientContribution(
                                            name = ing.foodItem.name,
                                            amount = ingAmount,
                                            pctOfRecipe = ingPct,
                                            portionGrams = ingPortionGrams
                                        )
                                    }.filter { it.amount > 0.001 }
                                     .sortedByDescending { it.amount }
                                } else {
                                    emptyList()
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = meal.foodItem.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (recipe != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = MaterialTheme.colorScheme.tertiaryContainer
                                                    ) {
                                                        Text(
                                                            text = "🍲 Recipe",
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                                ) {
                                                    Text(
                                                        text = meal.mealSlot.displayName,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                Text(
                                                    text = "${meal.portions}x (${(meal.foodItem.servingWeightGrams * meal.portions).roundToInt()}g)",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "$formattedAmount ${selectedNutrient.unit}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "$pct% of total",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    LinearProgressIndicator(
                                        progress = { (item.percentageOfTotal / 100.0).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(CircleShape),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                    )

                                    if (recipe != null && ingredientContributions.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "Responsible Ingredients:",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "${ingredientContributions.size} of ${recipe.ingredients.size} in recipe",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.outline
                                                    )
                                                }
                                                ingredientContributions.forEachIndexed { index, ing ->
                                                    val ingFormatted = if (ing.amount >= 10.0) ing.amount.roundToInt().toString() else String.format(Locale.US, "%.1f", ing.amount)
                                                    val ingPct = ing.pctOfRecipe.roundToInt()
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.weight(1f, fill = false),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = "${index + 1}. ${ing.name}",
                                                                fontSize = 11.sp,
                                                                fontWeight = if (index == 0) FontWeight.SemiBold else FontWeight.Normal,
                                                                color = MaterialTheme.colorScheme.onSurface,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "(${ing.portionGrams.roundToInt()}g)",
                                                                fontSize = 10.sp,
                                                                color = MaterialTheme.colorScheme.outline
                                                            )
                                                        }
                                                        Text(
                                                            text = "$ingFormatted ${selectedNutrient.unit} ($ingPct%)",
                                                            fontSize = 11.sp,
                                                            fontWeight = if (index == 0) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (index == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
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

@Composable
private fun WeeklyCalorieBankCard(
    selectedDate: LocalDate,
    allLoggedMeals: List<LoggedMealItem>,
    allExerciseLogs: List<ExerciseLogEntry> = emptyList(),
    goals: NutritionGoals,
    onSelectDate: (LocalDate) -> Unit = {}
) {
    val monday = remember(selectedDate) { selectedDate.with(DayOfWeek.MONDAY) }
    val weekDays = remember(monday) { (0..6).map { monday.plusDays(it.toLong()) } }
    val dayFormat = remember { DateTimeFormatter.ofPattern("EEE", Locale.US) }

    // Calories per day in current week
    val dailyCalories = remember(allLoggedMeals, weekDays) {
        weekDays.map { day ->
            val iso = day.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val kcal = allLoggedMeals.filter { it.dateIso == iso }.sumOf { it.totalCalories }
            day to kcal
        }
    }

    val weeklyBurned = remember(allExerciseLogs, weekDays) {
        weekDays.sumOf { day ->
            val iso = day.format(DateTimeFormatter.ISO_LOCAL_DATE)
            allExerciseLogs.filter { it.dateIso == iso }.sumOf { it.caloriesBurned }
        }
    }

    val elapsedDays = weekDays.filter { !it.isAfter(selectedDate) }
    val consumedToDate = elapsedDays.sumOf { d ->
        val iso = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
        allLoggedMeals.filter { it.dateIso == iso }.sumOf { it.totalCalories }
    }
    val burnedToDate = elapsedDays.sumOf { d ->
        val iso = d.format(DateTimeFormatter.ISO_LOCAL_DATE)
        allExerciseLogs.filter { it.dateIso == iso }.sumOf { it.caloriesBurned }
    }
    val targetToDate = if (goals.eatBackExerciseCalories) {
        elapsedDays.size * goals.dailyCalorieTarget + burnedToDate
    } else {
        elapsedDays.size * goals.dailyCalorieTarget
    }
    val bankBalance = targetToDate - consumedToDate // positive = banked deficit, negative = surplus

    val weeklyTarget = 7 * goals.dailyCalorieTarget
    val weeklyTotalConsumed = dailyCalories.sumOf { it.second }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Title & Bank Balance Badge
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
                        color = PrimaryFixedMint.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Weekly Calorie Bank",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Mon ${monday.monthValue}/${monday.dayOfMonth} - Sun ${monday.plusDays(6).monthValue}/${monday.plusDays(6).dayOfMonth}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (bankBalance >= 0) PrimaryFixedMint else SecondaryFixedPeach
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = if (bankBalance >= 0) MaterialTheme.colorScheme.primary else SecondaryAmber
                        )
                        Text(
                            text = if (bankBalance >= 0) "+$bankBalance kcal" else "$bankBalance kcal",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (bankBalance >= 0) MaterialTheme.colorScheme.primary else SecondaryAmber
                        )
                    }
                }
            }

            // 7-Day Mini Bar Chart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                dailyCalories.forEach { (day, kcal) ->
                    val isToday = day == selectedDate
                    val isFuture = day.isAfter(selectedDate)
                    val targetKcal = goals.dailyCalorieTarget.coerceAtLeast(1)
                    val fillRatio = (kcal.toFloat() / targetKcal.toFloat()).coerceIn(0f, 1.25f)
                    val barHeightDp = (54 * (fillRatio / 1.25f)).coerceIn(4f, 54f).dp

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectDate(day) }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Kcal label above bar
                        Text(
                            text = if (isFuture) "-" else if (kcal >= 1000) "${(kcal / 100.0).roundToInt() / 10.0}k" else "$kcal",
                            fontSize = 9.sp,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Bar background track with fill
                        Box(
                            modifier = Modifier
                                .width(18.dp)
                                .height(54.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(barHeightDp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        when {
                                            isFuture -> MaterialTheme.colorScheme.surfaceContainer
                                            kcal > targetKcal -> SecondaryContainerOrange
                                            isToday -> MaterialTheme.colorScheme.primary
                                            else -> PrimaryFixedMint
                                        }
                                    )
                            )
                        }

                        // Day name label
                        Text(
                            text = day.format(dayFormat).take(1),
                            fontSize = 11.sp,
                            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Medium,
                            color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bottom Summary & Pace Strip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Weekly Consumed",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$weeklyTotalConsumed / $weeklyTarget kcal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Balance Status",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (bankBalance >= 0) "Under Budget (Deficit)" else "Over Budget (Surplus)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (bankBalance >= 0) MaterialTheme.colorScheme.primary else SecondaryAmber
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAddCaloriesMacrosDialog(
    initialSlot: MealSlot? = null,
    onDismiss: () -> Unit,
    onConfirmQuickAdd: (name: String, slot: MealSlot, calories: Int, protein: Double, carbs: Double, fat: Double) -> Unit
) {
    var targetSlot by remember(initialSlot) { mutableStateOf<MealSlot?>(initialSlot) }
    var description by remember { mutableStateOf("") }
    var caloriesText by remember { mutableStateOf("") }
    var proteinText by remember { mutableStateOf("") }
    var carbsText by remember { mutableStateOf("") }
    var fatText by remember { mutableStateOf("") }

    val pVal = proteinText.toDoubleOrNull() ?: 0.0
    val cVal = carbsText.toDoubleOrNull() ?: 0.0
    val fVal = fatText.toDoubleOrNull() ?: 0.0
    val calculatedMacroKcal = (pVal * 4.0 + cVal * 4.0 + fVal * 9.0).roundToInt()

    val enteredCalories = caloriesText.toIntOrNull() ?: 0
    val finalCalories = if (enteredCalories > 0) enteredCalories else calculatedMacroKcal
    val isValid = finalCalories > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "⚡ Quick-Add Calories & Macros",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Log energy directly without picking a food item",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Slot Selector Chips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Meal Slot", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    if (targetSlot == null) {
                        Text(
                            text = "* Mandatory (Choose meal)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MealSlot.entries.forEach { slot ->
                        FilterChip(
                            selected = targetSlot == slot,
                            onClick = { targetSlot = slot },
                            label = { Text(slot.displayName, fontSize = 11.sp) }
                        )
                    }
                }

                // Description Input
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Item Name / Note (Optional)") },
                    placeholder = { Text("e.g., Office Lunch, Protein Snack") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Calories Input
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) caloriesText = input
                    },
                    label = { Text("Calories (kcal) *") },
                    placeholder = { Text(if (calculatedMacroKcal > 0) "$calculatedMacroKcal" else "e.g., 350") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Quick Increment Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(50, 100, 200, 500).forEach { inc ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val cur = caloriesText.toIntOrNull() ?: 0
                                    caloriesText = (cur + inc).toString()
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = "+$inc",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Optional Macros
                Text("Optional Macronutrients (g)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it },
                        label = { Text("Fat (g)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (calculatedMacroKcal > 0 && caloriesText.isBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { caloriesText = calculatedMacroKcal.toString() },
                        shape = RoundedCornerShape(8.dp),
                        color = PrimaryFixedMint.copy(alpha = 0.5f)
                    ) {
                        Text(
                            text = "💡 Calculated from macros: $calculatedMacroKcal kcal (Tap to apply)",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            val validSlot = targetSlot
            Button(
                onClick = {
                    if (validSlot != null) {
                        val finalName = description.trim().ifEmpty { "Quick-Add (${validSlot.displayName})" }
                        onConfirmQuickAdd(
                            finalName,
                            validSlot,
                            finalCalories,
                            pVal,
                            cVal,
                            fVal
                        )
                    }
                },
                enabled = isValid && validSlot != null
            ) {
                Text(
                    if (validSlot != null) "Add $finalCalories kcal to ${validSlot.displayName}"
                    else if (isValid) "Select Meal Slot"
                    else "Enter Calories"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun CopyMealsConfirmationDialog(
    sourceDate: LocalDate,
    itemsToCopy: List<LoggedMealItem>,
    targetSlotDefault: MealSlot?,
    onDismiss: () -> Unit,
    onConfirmCopy: (selectedItems: List<Pair<LoggedMealItem, Double>>, targetSlot: MealSlot?) -> Unit
) {
    var targetSlot by remember { mutableStateOf(targetSlotDefault) }
    // Map item id to (selected: Boolean, portions: Double)
    var selections by remember(itemsToCopy) {
        mutableStateOf(itemsToCopy.associate { it.id to (true to it.portions) })
    }

    val selectedCount = selections.values.count { it.first }
    val totalCalories = itemsToCopy.filter { selections[it.id]?.first == true }.sumOf { item ->
        val portions = selections[item.id]?.second ?: item.portions
        (item.foodItem.calories * portions).roundToInt()
    }
    val totalProtein = itemsToCopy.filter { selections[it.id]?.first == true }.sumOf { item ->
        val portions = selections[item.id]?.second ?: item.portions
        item.foodItem.proteinGrams * portions
    }
    val totalCarbs = itemsToCopy.filter { selections[it.id]?.first == true }.sumOf { item ->
        val portions = selections[item.id]?.second ?: item.portions
        item.foodItem.carbsGrams * portions
    }
    val totalFat = itemsToCopy.filter { selections[it.id]?.first == true }.sumOf { item ->
        val portions = selections[item.id]?.second ?: item.portions
        item.foodItem.fatGrams * portions
    }

    val dateFormatted = remember(sourceDate) {
        sourceDate.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "📋 Copy Meals from Yesterday",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$dateFormatted • Review and adjust portions before copying",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Target slot selector if copying a single slot
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Target Meal Slot:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Text(
                            text = targetSlot?.displayName ?: "Keep Original Slots",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Items List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(itemsToCopy, key = { it.id }) { item ->
                        val (isSelected, portions) = selections[item.id] ?: (true to item.portions)
                        val itemKcal = (item.foodItem.calories * portions).roundToInt()
                        val itemWeight = (item.foodItem.servingWeightGrams * portions).roundToInt()

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLow else MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = if (isSelected) 1.dp else 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selections = selections.toMutableMap().apply {
                                            put(item.id, checked to portions)
                                        }
                                    }
                                )

                                RemoteFoodImage(
                                    url = item.foodItem.imageUrl,
                                    fallbackText = item.foodItem.name,
                                    modifier = Modifier.size(40.dp),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.foodItem.name,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.mealSlot.displayName} • $itemKcal kcal (${itemWeight}g)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    // Portion stepper
                                    Row(
                                        modifier = Modifier.padding(top = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    val newP = (portions - 0.25).coerceAtLeast(0.25)
                                                    selections = selections.toMutableMap().apply {
                                                        put(item.id, isSelected to newP)
                                                    }
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Remove,
                                                    contentDescription = "Decrease portion",
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = "${(portions * 100).roundToInt() / 100.0}x",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Surface(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    val newP = (portions + 0.25).coerceAtMost(10.0)
                                                    selections = selections.toMutableMap().apply {
                                                        put(item.id, isSelected to newP)
                                                    }
                                                },
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = "Increase portion",
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Summary bar
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Selected: $selectedCount items",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$totalCalories kcal",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = "Macros: P: ${totalProtein.roundToInt()}g • C: ${totalCarbs.roundToInt()}g • F: ${totalFat.roundToInt()}g",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalSelected = itemsToCopy.filter { selections[it.id]?.first == true }.map { item ->
                        val portions = selections[item.id]?.second ?: item.portions
                        item to portions
                    }
                    onConfirmCopy(finalSelected, targetSlot)
                },
                enabled = selectedCount > 0
            ) {
                Text("Copy $selectedCount to Today ($totalCalories kcal)")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ActiveExerciseCard(
    exerciseLogs: List<ExerciseLogEntry>,
    eatBackCalories: Boolean,
    isSyncing: Boolean,
    onLogWorkoutClick: () -> Unit,
    onDeleteWorkout: (String) -> Unit,
    onToggleEatBack: () -> Unit,
    onSyncHealthConnect: () -> Unit
) {
    val totalBurned = exerciseLogs.sumOf { it.caloriesBurned }
    val totalDuration = exerciseLogs.sumOf { it.durationMinutes }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Title, Total Burned & Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryFixedMint.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.DirectionsRun,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Active Burn",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (exerciseLogs.isEmpty()) {
                                    "Track activity or sync"
                                } else {
                                    "$totalDuration mins • ${exerciseLogs.size} session${if (exerciseLogs.size > 1) "s" else ""}"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (exerciseLogs.any { it.source == "Health Connect" }) {
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = TertiaryContainerBlue.copy(alpha = 0.3f)
                                ) {
                                    Text(
                                        text = "Health Connect",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TertiaryBlue,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (totalBurned > 0) PrimaryFixedMint else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = if (totalBurned > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "+$totalBurned kcal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (totalBurned > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            softWrap = false
                        )
                    }
                }
            }

            // Strategy Toggle Strip (Dynamic allowance vs Strict fat-loss deficit)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleEatBack() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(28.dp),
                            shape = CircleShape,
                            color = if (eatBackCalories) PrimaryFixedMint.copy(alpha = 0.5f) else SecondaryFixedPeach.copy(alpha = 0.5f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (eatBackCalories) Icons.Default.FitnessCenter else Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (eatBackCalories) MaterialTheme.colorScheme.primary else SecondaryAmber
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = if (eatBackCalories) "Strategy: Eat Back Burned Calories" else "Strategy: Strict Fat Loss Deficit",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (eatBackCalories) {
                                    "+$totalBurned kcal added to daily target to fuel activity"
                                } else {
                                    "Target remains strict • +$totalBurned kcal bonus deficit"
                                },
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (eatBackCalories) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = if (eatBackCalories) "ON" else "OFF",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (eatBackCalories) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            softWrap = false
                        )
                    }
                }
            }

            // Workout Items List
            if (exerciseLogs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    exerciseLogs.forEach { entry ->
                        val durationStr = if (entry.durationMinutes > 0) "${entry.durationMinutes} min" else "< 1 min"
                        val intensityText = entry.intensity.label.replace(" (Standard)", "")
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = entry.exerciseType.iconEmoji,
                                                fontSize = 20.sp
                                            )
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = entry.title,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (entry.source.isNotBlank()) {
                                                Surface(
                                                    shape = RoundedCornerShape(4.dp),
                                                    color = if (entry.source == "Health Connect") TertiaryContainerBlue.copy(alpha = 0.35f) else PrimaryFixedMint.copy(alpha = 0.5f)
                                                ) {
                                                    Text(
                                                        text = entry.source,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (entry.source == "Health Connect") TertiaryBlue else MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.5.dp),
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "$durationStr • $intensityText • ${entry.timestampLabel}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = PrimaryFixedMint.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = "+${entry.caloriesBurned} kcal",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                            softWrap = false
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteWorkout(entry.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete Workout",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "No workouts logged today. Log manual exercise or sync with Health Connect.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Bottom action buttons: + Log Workout & Sync Health Connect
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onLogWorkoutClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Log Workout", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onSyncHealthConnect,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    enabled = !isSyncing
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sync Health Connect", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun LogExerciseDialog(
    userWeightKg: Double,
    onDismiss: () -> Unit,
    onSave: (title: String, type: ExerciseType, durationMinutes: Int, caloriesBurned: Int?, intensity: ExerciseIntensity, notes: String) -> Unit
) {
    var selectedType by remember { mutableStateOf(ExerciseType.RUNNING) }
    var durationMinutes by remember { mutableIntStateOf(30) }
    var selectedIntensity by remember { mutableStateOf(ExerciseIntensity.MODERATE) }
    var customTitle by remember { mutableStateOf("") }
    var customCaloriesText by remember { mutableStateOf("") }
    var useCustomCalories by remember { mutableStateOf(false) }
    var notesText by remember { mutableStateOf("") }

    val autoCalculatedKcal = remember(selectedType, durationMinutes, selectedIntensity, userWeightKg) {
        selectedType.calculateCalories(durationMinutes, userWeightKg, selectedIntensity.multiplier)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = selectedType.iconEmoji,
                    fontSize = 22.sp
                )
                Text(
                    text = "Log Workout / Exercise",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Exercise Type Picker
                item {
                    Text(
                        text = "Exercise Type",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExerciseType.entries.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = {
                                    selectedType = type
                                    if (customTitle.isBlank() || ExerciseType.entries.any { customTitle.startsWith(it.displayName) }) {
                                        customTitle = "${type.displayName} Session"
                                    }
                                },
                                label = { Text("${type.iconEmoji} ${type.displayName}", fontSize = 12.sp) }
                            )
                        }
                    }
                }

                // Workout Title
                item {
                    OutlinedTextField(
                        value = if (customTitle.isEmpty()) "${selectedType.displayName} Session" else customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text("Workout Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Duration Picker & Quick Chips
                item {
                    Text(
                        text = "Duration: $durationMinutes minutes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(15, 30, 45, 60, 90).forEach { mins ->
                            FilterChip(
                                selected = durationMinutes == mins,
                                onClick = { durationMinutes = mins },
                                label = { Text("${mins}m", fontSize = 11.5.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Intensity Picker
                item {
                    Text(
                        text = "Intensity Level",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExerciseIntensity.entries.forEach { intensity ->
                            FilterChip(
                                selected = selectedIntensity == intensity,
                                onClick = { selectedIntensity = intensity },
                                label = { Text(intensity.label, fontSize = 11.sp) }
                            )
                        }
                    }
                }

                // Estimated Energy Burn Display & Custom Override
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Estimated Energy Burn:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "$autoCalculatedKcal kcal",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "Based on ${selectedType.defaultMet} METs • ${userWeightKg.roundToInt()} kg body weight • ${durationMinutes} min @ ${selectedIntensity.label}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { useCustomCalories = !useCustomCalories }
                            ) {
                                Checkbox(
                                    checked = useCustomCalories,
                                    onCheckedChange = { useCustomCalories = it }
                                )
                                Text(
                                    text = "Override with custom calories (from tracker)",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (useCustomCalories) {
                                OutlinedTextField(
                                    value = customCaloriesText,
                                    onValueChange = { customCaloriesText = it },
                                    label = { Text("Burned Calories (kcal)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Notes
                item {
                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        label = { Text("Notes (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalTitle = customTitle.ifBlank { "${selectedType.displayName} Session" }
                    val finalKcal = if (useCustomCalories) {
                        customCaloriesText.toIntOrNull() ?: autoCalculatedKcal
                    } else {
                        autoCalculatedKcal
                    }
                    onSave(finalTitle, selectedType, durationMinutes, finalKcal, selectedIntensity, notesText)
                },
                shape = CircleShape
            ) {
                Text("Save & Sync Workout", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
