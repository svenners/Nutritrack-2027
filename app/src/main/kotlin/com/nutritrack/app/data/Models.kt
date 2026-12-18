package com.nutritrack.app.data

import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
data class Micronutrients(
    val fiberGrams: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val vitaminCMg: Double = 0.0,
    val vitaminDMcg: Double = 0.0,
    val calciumMg: Double = 0.0,
    val ironMg: Double = 0.0,
    val magnesiumMg: Double = 0.0,
    val zincMg: Double = 0.0,
    val vitaminB12Mcg: Double = 0.0
) {
    fun scale(factor: Double): Micronutrients = Micronutrients(
        fiberGrams = fiberGrams * factor,
        sodiumMg = sodiumMg * factor,
        potassiumMg = potassiumMg * factor,
        vitaminCMg = vitaminCMg * factor,
        vitaminDMcg = vitaminDMcg * factor,
        calciumMg = calciumMg * factor,
        ironMg = ironMg * factor,
        magnesiumMg = magnesiumMg * factor,
        zincMg = zincMg * factor,
        vitaminB12Mcg = vitaminB12Mcg * factor
    )

    operator fun plus(other: Micronutrients): Micronutrients = Micronutrients(
        fiberGrams = fiberGrams + other.fiberGrams,
        sodiumMg = sodiumMg + other.sodiumMg,
        potassiumMg = potassiumMg + other.potassiumMg,
        vitaminCMg = vitaminCMg + other.vitaminCMg,
        vitaminDMcg = vitaminDMcg + other.vitaminDMcg,
        calciumMg = calciumMg + other.calciumMg,
        ironMg = ironMg + other.ironMg,
        magnesiumMg = magnesiumMg + other.magnesiumMg,
        zincMg = zincMg + other.zincMg,
        vitaminB12Mcg = vitaminB12Mcg + other.vitaminB12Mcg
    )
}

@Serializable
data class FoodItem(
    val id: String,
    val name: String,
    val brandOrSource: String,
    val barcode: String? = null,
    val servingDescription: String = "100g",
    val servingWeightGrams: Double = 100.0,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val micros: Micronutrients = Micronutrients(),
    val nutriScore: String? = null,
    val isVerified: Boolean = true,
    val category: String = "General",
    val imageUrl: String? = null,
    val macroReferenceWeightGrams: Double = 100.0,
    val nutritionBasis: String = "per_100g",
    val baseCalories: Int? = null,
    val baseProteinGrams: Double? = null,
    val baseCarbsGrams: Double? = null,
    val baseFatGrams: Double? = null,
    val baseMicros: Micronutrients? = null
) {
    val effectiveBaseCalories: Int
        get() = baseCalories ?: if (nutritionBasis == "per_100g") caloriesPer100g else calories

    val effectiveBaseProtein: Double
        get() = baseProteinGrams ?: if (nutritionBasis == "per_100g") proteinPer100g else proteinGrams

    val effectiveBaseCarbs: Double
        get() = baseCarbsGrams ?: if (nutritionBasis == "per_100g") carbsPer100g else carbsGrams

    val effectiveBaseFat: Double
        get() = baseFatGrams ?: if (nutritionBasis == "per_100g") fatPer100g else fatGrams

    val caloriesPer100g: Int
        get() = if (servingWeightGrams > 0.0) ((calories / servingWeightGrams) * 100.0).roundToInt() else calories

    val proteinPer100g: Double
        get() = if (servingWeightGrams > 0.0) ((proteinGrams / servingWeightGrams) * 100.0 * 10).roundToInt() / 10.0 else proteinGrams

    val carbsPer100g: Double
        get() = if (servingWeightGrams > 0.0) ((carbsGrams / servingWeightGrams) * 100.0 * 10).roundToInt() / 10.0 else carbsGrams

    val fatPer100g: Double
        get() = if (servingWeightGrams > 0.0) ((fatGrams / servingWeightGrams) * 100.0 * 10).roundToInt() / 10.0 else fatGrams
}

fun convertMacroValue(valueStr: String, factor: Double): String {
    val v = valueStr.toDoubleOrNull() ?: return ""
    if (v == 0.0) return ""
    val converted = v * factor
    return if (converted % 1.0 == 0.0) converted.toInt().toString() else ((converted * 10).roundToInt() / 10.0).toString()
}

fun convertCalValue(calStr: String, factor: Double): String {
    val v = calStr.toDoubleOrNull() ?: return ""
    if (v == 0.0) return ""
    return (v * factor).roundToInt().toString()
}

/**
 * Robust parser to extract true portion weight in grams from serving descriptions like:
 * "Per 40 g (Serving: 40g)", "Per 100g (Serving: 8g)", "1 portion (83 g)", "250 ml", etc.
 */
fun parseServingWeightGrams(servingDesc: String?, servingQuantity: Double? = null): Double {
    if (servingQuantity != null && servingQuantity > 0.0) return servingQuantity
    if (servingDesc.isNullOrBlank()) return 100.0
    val s = servingDesc.trim()

    // 1. Parenthesized grams: e.g. '(Serving: 8g)', '(16g)', '(83 g)', '(11.4 g)', '(30g)', '(250 g)', '(110g)'
    Regex("""\((?:Serving:\s*)?([0-9.]+)\s*(?:g|ml)\b\)""", RegexOption.IGNORE_CASE).find(s)?.let { m ->
        m.groupValues[1].toDoubleOrNull()?.let { if (it > 0.0) return it }
    }

    // 2. 'Serving: <num> g' or 'Serving: <num>ml'
    Regex("""Serving:\s*([0-9.]+)\s*(?:g|ml)\b""", RegexOption.IGNORE_CASE).find(s)?.let { m ->
        m.groupValues[1].toDoubleOrNull()?.let { if (it > 0.0) return it }
    }

    // 3. 'Serving: <num>' where <num> > 2.0 and not followed by item words
    Regex("""Serving:\s*([0-9.]+)\s*(?:\)|$|,)""", RegexOption.IGNORE_CASE).find(s)?.let { m ->
        m.groupValues[1].toDoubleOrNull()?.let { if (it > 2.0) return it }
    }

    // 4. 'Per <num>g' or 'Per <num> g' (e.g. 'Per 30 g (Serving: 1)', 'Per 255g (Serving: 1 burger)', 'Per 13.4 g')
    Regex("""Per\s*~?\s*([0-9.]+)\s*(?:g|ml)\b""", RegexOption.IGNORE_CASE).find(s)?.let { m ->
        m.groupValues[1].toDoubleOrNull()?.let { if (it > 0.0) return it }
    }

    // 5. Any standalone '<num>g' or '<num>ml' or '<num> grams'
    Regex("""\b([0-9.]+)\s*(?:g|ml|grams)\b""", RegexOption.IGNORE_CASE).find(s)?.let { m ->
        m.groupValues[1].toDoubleOrNull()?.let { if (it > 0.0) return it }
    }

    return 100.0
}

/**
 * Ensures the FoodItem's servingWeightGrams matches its true portion weight.
 * If macros and calories were stored per 100g for a small portion item (e.g. 8g cracker),
 * scales them accurately to the single portion.
 */
fun FoodItem.withNormalizedPortion(): FoodItem {
    val portionGrams = parseServingWeightGrams(servingDescription, servingWeightGrams.takeIf { it != 100.0 })
    val sumMacros = proteinGrams + carbsGrams + fatGrams
    if (portionGrams < 95.0 && sumMacros > (portionGrams * 1.05)) {
        val ratio = portionGrams / 100.0
        return this.copy(
            servingWeightGrams = portionGrams,
            calories = (calories * ratio).roundToInt(),
            proteinGrams = (proteinGrams * ratio * 10.0).roundToInt() / 10.0,
            carbsGrams = (carbsGrams * ratio * 10.0).roundToInt() / 10.0,
            fatGrams = (fatGrams * ratio * 10.0).roundToInt() / 10.0,
            micros = micros.scale(ratio)
        )
    } else if (servingWeightGrams == 100.0 && portionGrams != 100.0) {
        return this.copy(servingWeightGrams = portionGrams)
    }
    return this
}

@Serializable
enum class MealSlot(val displayName: String, val defaultTime: String) {
    BREAKFAST("Breakfast", "8:30 AM"),
    LUNCH("Lunch", "1:15 PM"),
    DINNER("Dinner", "7:00 PM"),
    SNACKS("Snacks", "4:45 PM")
}

@Serializable
data class LoggedMealItem(
    val id: String,
    val dateIso: String,
    val mealSlot: MealSlot,
    val foodItem: FoodItem,
    val portions: Double = 1.0,
    val timestampLabel: String = mealSlot.defaultTime,
    val badgeLabel: String = "USDA Verified",
    val subtitle: String = "",
    val recipeId: String? = null,
    val healthConnectId: String? = null
) {
    val totalCalories: Int
        get() = (foodItem.calories * portions).roundToInt()

    val totalWeightGrams: Double
        get() = foodItem.servingWeightGrams * portions

    val totalProteinGrams: Double
        get() = foodItem.proteinGrams * portions

    val totalCarbsGrams: Double
        get() = foodItem.carbsGrams * portions

    val totalFatGrams: Double
        get() = foodItem.fatGrams * portions

    val totalMicros: Micronutrients
        get() = foodItem.micros.scale(portions)
}

@Serializable
data class RecipeIngredient(
    val id: String,
    val foodItem: FoodItem,
    val amountGrams: Double,
    val notes: String = ""
) {
    private val ratio: Double
        get() = if (foodItem.servingWeightGrams > 0) amountGrams / foodItem.servingWeightGrams else 1.0

    val calories: Int
        get() = (foodItem.calories * ratio).roundToInt()

    val proteinGrams: Double
        get() = foodItem.proteinGrams * ratio

    val carbsGrams: Double
        get() = foodItem.carbsGrams * ratio

    val fatGrams: Double
        get() = foodItem.fatGrams * ratio

    val micros: Micronutrients
        get() = foodItem.micros.scale(ratio)
}

@Serializable
data class Recipe(
    val id: String,
    val name: String,
    val description: String,
    val totalServings: Int = 4,
    val prepTimeMinutes: Int = 20,
    val ingredients: List<RecipeIngredient>,
    val tags: List<String> = listOf("Meal Prep"),
    val timesLogged: Int = 1,
    val cookedWeightGrams: Double? = null
) {
    private val safeServings: Int
        get() = totalServings.coerceAtLeast(1)

    val batchCalories: Int
        get() = ingredients.sumOf { it.calories }

    val batchWeightGrams: Double
        get() = ingredients.sumOf { it.amountGrams }

    val rawWeightGrams: Double
        get() = batchWeightGrams

    val effectiveWeightGrams: Double
        get() = cookedWeightGrams ?: batchWeightGrams

    val yieldPercentage: Int
        get() = if (batchWeightGrams > 0 && cookedWeightGrams != null) {
            ((cookedWeightGrams / batchWeightGrams) * 100).roundToInt()
        } else {
            100
        }

    val caloriesPerServing: Int
        get() = (batchCalories.toDouble() / safeServings).roundToInt()

    val proteinPerServing: Double
        get() = ingredients.sumOf { it.proteinGrams } / safeServings

    val carbsPerServing: Double
        get() = ingredients.sumOf { it.carbsGrams } / safeServings

    val fatPerServing: Double
        get() = ingredients.sumOf { it.fatGrams } / safeServings

    val microsPerServing: Micronutrients
        get() = ingredients
            .fold(Micronutrients()) { acc, ing -> acc + ing.micros }
            .scale(1.0 / safeServings)

    /**
     * Nutrition per 100g based on effective cooked or raw weight
     */
    val caloriesPer100gCooked: Int
        get() = if (effectiveWeightGrams > 0) ((batchCalories / effectiveWeightGrams) * 100.0).roundToInt() else 0

    val proteinPer100gCooked: Double
        get() = if (effectiveWeightGrams > 0) (ingredients.sumOf { it.proteinGrams } / effectiveWeightGrams) * 100.0 else 0.0

    val carbsPer100gCooked: Double
        get() = if (effectiveWeightGrams > 0) (ingredients.sumOf { it.carbsGrams } / effectiveWeightGrams) * 100.0 else 0.0

    val fatPer100gCooked: Double
        get() = if (effectiveWeightGrams > 0) (ingredients.sumOf { it.fatGrams } / effectiveWeightGrams) * 100.0 else 0.0

    fun calculatePortionFromCookedGrams(cookedGrams: Double): Double {
        val total = effectiveWeightGrams.coerceAtLeast(1.0)
        return (cookedGrams / total) * safeServings
    }

    fun toFoodItem(): FoodItem {
        val servingGrams = (effectiveWeightGrams / safeServings).roundToInt().coerceAtLeast(1)
        val weightDesc = if (cookedWeightGrams != null) "cooked" else "batch"
        return FoodItem(
            id = "recipe_$id",
            name = name,
            brandOrSource = "Custom Recipe • 1/${safeServings} $weightDesc",
            servingDescription = "1 portion (${servingGrams}g)",
            servingWeightGrams = servingGrams.toDouble(),
            calories = caloriesPerServing,
            proteinGrams = proteinPerServing,
            carbsGrams = carbsPerServing,
            fatGrams = fatPerServing,
            micros = microsPerServing,
            isVerified = true,
            category = "Recipes"
        )
    }
}

@Serializable
enum class ExerciseType(
    val displayName: String,
    val iconEmoji: String,
    val defaultMet: Double
) {
    RUNNING("Running", "🏃", 9.8),
    CYCLING("Cycling", "🚴", 7.5),
    WEIGHTLIFTING("Weightlifting", "🏋️", 5.0),
    WALKING("Walking", "🚶", 3.8),
    SWIMMING("Swimming", "🏊", 7.0),
    HIIT("HIIT / Circuit", "⚡", 8.0),
    YOGA("Yoga / Pilates", "🧘", 3.0),
    CALISTHENICS("Calisthenics", "🤸", 5.5),
    ROWING("Rowing", "🚣", 7.0),
    CUSTOM("Custom Workout", "💪", 6.0);

    fun calculateCalories(durationMinutes: Int, weightKg: Double, intensityMultiplier: Double = 1.0): Int {
        val hours = durationMinutes.coerceAtLeast(1) / 60.0
        val safeWeight = weightKg.coerceIn(30.0, 300.0)
        return (defaultMet * intensityMultiplier * safeWeight * hours).roundToInt().coerceAtLeast(1)
    }
}

@Serializable
enum class ExerciseIntensity(val label: String, val multiplier: Double) {
    LIGHT("Light (Gentle)", 0.8),
    MODERATE("Moderate (Standard)", 1.0),
    VIGOROUS("Vigorous (High)", 1.25),
    MAXIMAL("Maximal (All-out)", 1.5)
}

@Serializable
data class ExerciseLogEntry(
    val id: String,
    val dateIso: String,
    val title: String,
    val exerciseType: ExerciseType,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val intensity: ExerciseIntensity = ExerciseIntensity.MODERATE,
    val timestampLabel: String = "12:00 PM",
    val source: String = "Manual",
    val healthConnectId: String? = null,
    val notes: String = ""
)

@Serializable
data class BodyMeasurements(
    val waistCm: Double? = null,
    val chestCm: Double? = null,
    val hipsCm: Double? = null,
    val armsCm: Double? = null,
    val thighsCm: Double? = null
)

@Serializable
data class ShoppingItem(
    val id: String,
    val name: String,
    val quantityLabel: String,
    val category: String = "Pantry & Produce",
    val isChecked: Boolean = false,
    val fromRecipeName: String? = null
)

@Serializable
data class NutritionGoals(
    val heightCm: Double = 168.0,
    val ageYears: Int = 29,
    val currentWeightKg: Double = 62.4,
    val targetWeightKg: Double = 59.0,
    val goalPeriodWeeks: Int = 12,
    val activityMultiplier: Double = 1.55,
    val isFemale: Boolean = true,
    val dailyCalorieTarget: Int = 1808,
    val proteinRatioPercent: Int = 30,
    val carbsRatioPercent: Int = 45,
    val fatRatioPercent: Int = 25,
    val waterTargetMl: Int = 2500,
    val fiberTargetG: Double = 30.0,
    val sodiumLimitMg: Double = 2300.0,
    val potassiumTargetMg: Double = 3400.0,
    val vitaminCTargetMg: Double = 90.0,
    val vitaminDTargetMcg: Double = 20.0,
    val calciumTargetMg: Double = 1000.0,
    val ironTargetMg: Double = 16.0,
    val magnesiumTargetMg: Double = 400.0,
    val zincTargetMg: Double = 11.0,
    val vitaminB12TargetMcg: Double = 2.4,
    val eatBackExerciseCalories: Boolean = false
) {
    val bmrCalories: Int
        get() = calculateBmr(currentWeightKg, heightCm, ageYears, isFemale)

    val baseCalorieRequirement: Int
        get() = (bmrCalories * activityMultiplier).roundToInt()

    val dailyGoalCalorieAdjustment: Int
        get() {
            val totalDays = (goalPeriodWeeks.coerceAtLeast(1) * 7).toDouble()
            val weightDeltaKg = targetWeightKg - currentWeightKg
            return ((weightDeltaKg * 7700.0) / totalDays).roundToInt()
        }

    fun calculateDynamicCalorieTarget(weightKg: Double = currentWeightKg): Int {
        val bmr = calculateBmr(weightKg, heightCm, ageYears, isFemale)
        val baseMaintenance = (bmr * activityMultiplier).roundToInt()
        val totalDays = (goalPeriodWeeks.coerceAtLeast(1) * 7).toDouble()
        val weightDeltaKg = targetWeightKg - weightKg
        val dailyDelta = ((weightDeltaKg * 7700.0) / totalDays).roundToInt()
        return (baseMaintenance + dailyDelta).coerceIn(1000, 5000)
    }

    fun netCalorieAllowance(burnedKcal: Int): Int {
        return if (eatBackExerciseCalories) dailyCalorieTarget + burnedKcal.coerceAtLeast(0) else dailyCalorieTarget
    }

    fun withRecalculatedCalories(newWeightKg: Double = currentWeightKg): NutritionGoals {
        val safeWeight = newWeightKg.coerceIn(30.0, 300.0)
        return copy(
            currentWeightKg = safeWeight,
            dailyCalorieTarget = calculateDynamicCalorieTarget(safeWeight)
        )
    }

    val proteinTargetGrams: Int
        get() = ((dailyCalorieTarget * (proteinRatioPercent / 100.0)) / 4.0).roundToInt()

    val carbsTargetGrams: Int
        get() = ((dailyCalorieTarget * (carbsRatioPercent / 100.0)) / 4.0).roundToInt()

    val fatTargetGrams: Int
        get() = ((dailyCalorieTarget * (fatRatioPercent / 100.0)) / 9.0).roundToInt()

    companion object {
        fun calculateBmr(
            weightKg: Double,
            heightCm: Double,
            ageYears: Int,
            isFemale: Boolean
        ): Int {
            val sexOffset = if (isFemale) -161.0 else 5.0
            return (10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears + sexOffset)
                .roundToInt()
                .coerceAtLeast(800)
        }
    }
}

@Serializable
data class SyncSettings(
    val userName: String = "",
    val userEmail: String = "",
    val googleDriveConnected: Boolean = true,
    val googleDriveEmail: String = "",
    val driveBackupPath: String = "Google Drive / AppData / NutriTrack / backup_latest.json",
    val syncRecipesAndHistory: Boolean = true,
    val syncGroceryLists: Boolean = true,
    val lastSyncTimestamp: String = "Not synced yet",
    val healthConnectAuthorized: Boolean = false,
    val writeNutritionToHealthConnect: Boolean = true,
    val readActiveEnergyFromHealthConnect: Boolean = true,
    val readWeightFromHealthConnect: Boolean = true,
    val readExerciseFromHealthConnect: Boolean = true,
    val writeExerciseToHealthConnect: Boolean = true,
    val readBodyFatFromHealthConnect: Boolean = true,
    val writeBodyFatToHealthConnect: Boolean = true,
    val activeEnergyBurnedKcal: Int = 0,
    val latestWeightKg: Double = 70.0,
    val useMetricUnits: Boolean = true,
    val darkModeEnabled: Boolean = false,
    val themeMode: String = "SYSTEM",
    val dynamicColorEnabled: Boolean = false,
    val dailyRemindersEnabled: Boolean = true,
    val customUsdaApiKey: String = "",
    val customGeminiApiKey: String = "",
    val onboardingCompleted: Boolean = false,
    val fastingEnabled: Boolean = false,
    val fastingStartEpochMs: Long? = null,
    val fastingTargetHours: Int = 16,
    val streakFreezesRemaining: Int = 2,
    val overviewCards: OverviewCardsConfig = OverviewCardsConfig(),
    val receiptSpreadsheetId: String = "1EeCXvFh7q-bvi3csbC6hz7K8Srzb45CbEfc4zU7BFxI",
    val receiptSheetsWebhookUrl: String = "https://script.google.com/macros/s/AKfycbxHfAkGpLIzfcJ3cUTNWiMXFDK5CDBYzQAp6JvxcpNxzrlEHUKdDVCC5V14KKpnXCP34A/exec",
    val receiptDriveFolderId: String = "1iQ0v7wpZUk0BHpo9VE-j-MIvbrsNIvdz",
    val receiptWebhookVersion: Int = 0
)

@Serializable
data class OverviewCardsConfig(
    val showCalorieMacroRings: Boolean = true,
    val showHydration: Boolean = true,
    val showMicronutrients: Boolean = true,
    val showWeeklyCalorieBank: Boolean = true,
    val showFastingTimer: Boolean = true,
    val showAdaptiveTdeeCoach: Boolean = true,
    val showWeeklyRecap: Boolean = true,
    val showActiveExercise: Boolean = true
) {
    val visibleCount: Int
        get() = listOf(
            showCalorieMacroRings,
            showHydration,
            showMicronutrients,
            showWeeklyCalorieBank,
            showFastingTimer,
            showAdaptiveTdeeCoach,
            showWeeklyRecap,
            showActiveExercise
        ).count { it }
}

@Serializable
data class WeightLogEntry(
    val id: String,
    val dateIso: String,
    val weightKg: Double,
    val source: String = "Health Connect",
    val note: String = "",
    val bodyFatPercentage: Double? = null,
    val measurements: BodyMeasurements? = null
)

@Serializable
data class UserProfile(
    val id: String = "user_default",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val avatarInitials: String = "",
    val bio: String = "",
    val ageYears: Int = 30,
    val isFemale: Boolean = true,
    val heightCm: Double = 170.0,
    val currentWeightKg: Double = 70.0,
    val targetWeightKg: Double = 70.0,
    val goalPeriodWeeks: Int = 12,
    val activityMultiplier: Double = 1.375,
    val activityLevelLabel: String = "Moderately Active (3-5 days/week)",
    val goalType: String = "Maintain Weight",
    val dietaryPreferences: List<String> = emptyList(),
    val allergens: List<String> = emptyList(),
    val healthConnectSyncEnabled: Boolean = false,
    val memberSince: String = "November 2026",
    val weightHistory: List<WeightLogEntry> = emptyList(),
    val bodyFatPercentage: Double? = null,
    val measurements: BodyMeasurements? = null,
    val eatBackExerciseCalories: Boolean = false
) {
    val safeInitials: String
        get() = if (avatarInitials.isNotBlank()) {
            avatarInitials
        } else if (name.isNotBlank()) {
            name.split(" ").filter { it.isNotBlank() }.map { it.first().uppercase() }.take(2).joinToString("")
        } else {
            ""
        }
    val bmi: Double
        get() {
            val hMeters = heightCm / 100.0
            if (hMeters <= 0.0) return 22.0
            return ((currentWeightKg / (hMeters * hMeters)) * 10.0).roundToInt() / 10.0
        }

    val bmiCategory: String
        get() = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Healthy Weight"
            bmi < 30.0 -> "Overweight"
            else -> "Obesity"
        }

    val bmrCalories: Int
        get() = NutritionGoals.calculateBmr(currentWeightKg, heightCm, ageYears, isFemale)

    val maintenanceCalories: Int
        get() = (bmrCalories * activityMultiplier).roundToInt()

    val dailyGoalCalorieAdjustment: Int
        get() {
            val totalDays = (goalPeriodWeeks.coerceAtLeast(1) * 7).toDouble()
            val weightDeltaKg = targetWeightKg - currentWeightKg
            return ((weightDeltaKg * 7700.0) / totalDays).roundToInt()
        }

    val dynamicTargetCalories: Int
        get() = (maintenanceCalories + dailyGoalCalorieAdjustment).coerceIn(1000, 5000)

    val weeklyPaceKg: Double
        get() {
            val delta = targetWeightKg - currentWeightKg
            val weeks = goalPeriodWeeks.coerceAtLeast(1)
            return ((delta / weeks.toDouble()) * 100.0).roundToInt() / 100.0
        }

    fun withNewWeight(
        newWeightKg: Double,
        source: String = "Health Connect",
        dateIso: String,
        bodyFat: Double? = null,
        measurements: BodyMeasurements? = null
    ): UserProfile {
        val safeWeight = ((newWeightKg.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0)
        val newEntry = WeightLogEntry(
            id = "w_${System.currentTimeMillis()}",
            dateIso = dateIso,
            weightKg = safeWeight,
            source = source,
            note = if (source.contains("Health Connect", true)) "Automatic Health Connect sync" else "Manual logged weight",
            bodyFatPercentage = bodyFat ?: bodyFatPercentage,
            measurements = measurements ?: this.measurements
        )
        return copy(
            currentWeightKg = safeWeight,
            bodyFatPercentage = bodyFat ?: bodyFatPercentage,
            measurements = measurements ?: this.measurements,
            weightHistory = listOf(newEntry) + weightHistory.filterNot { it.dateIso == dateIso }
        )
    }

    fun withoutWeightLog(logId: String): UserProfile {
        val remaining = weightHistory.filterNot { it.id == logId || it.dateIso == logId }
        val newWeight = if (remaining.isNotEmpty()) remaining.first().weightKg else currentWeightKg
        val latestBodyFat = remaining.firstOrNull { it.bodyFatPercentage != null }?.bodyFatPercentage ?: bodyFatPercentage
        val latestMeasurements = remaining.firstOrNull { it.measurements != null }?.measurements ?: measurements
        return copy(
            currentWeightKg = newWeight,
            bodyFatPercentage = latestBodyFat,
            measurements = latestMeasurements,
            weightHistory = remaining
        )
    }
}

fun defaultWeightHistory(): List<WeightLogEntry> = emptyList()

@Serializable
data class ReceiptLineItem(
    val id: String,
    val receiptDescription: String,
    val itemName: String,
    val category: String = "Pantry & Condiments",
    val quantity: Double = 1.0,
    val unit: String = "un",
    val unitPrice: Double = 0.0,
    val grossTotal: Double = 0.0,
    val discount: Double = 0.0,
    val netTotal: Double = 0.0
)

@Serializable
data class GroceryReceipt(
    val id: String,
    val dateIso: String,
    val store: String,
    val shortStore: String = store,
    val location: String = "",
    val currency: String = "BRL",
    val grossSubtotal: Double = 0.0,
    val discounts: Double = 0.0,
    val netPaid: Double = 0.0,
    val paymentMethod: String = "Card",
    val notes: String = "",
    val items: List<ReceiptLineItem> = emptyList(),
    val syncedToSheet: Boolean = false,
    val localImagePath: String = "",
    val driveFileUrl: String = ""
)

@Serializable
data class NutriTrackBackupPayload(
    val version: String = "2.10.4-rc",
    val exportedAtIso: String,
    val goals: NutritionGoals,
    val syncSettings: SyncSettings,
    val userProfile: UserProfile = UserProfile(),
    val loggedMeals: List<LoggedMealItem>,
    val waterIntakeByDateMl: Map<String, Int>,
    val recipes: List<Recipe>,
    val shoppingList: List<ShoppingItem>,
    val customFoods: List<FoodItem> = emptyList(),
    val favoriteFoods: List<FoodItem> = emptyList(),
    val exerciseLogs: List<ExerciseLogEntry> = emptyList(),
    val receipts: List<GroceryReceipt> = emptyList()
)
