package com.nutritrack.app.data

import android.content.Context
import com.nutritrack.app.health.HealthConnectManager
import com.nutritrack.app.reminders.MealReminderScheduler
import com.nutritrack.app.sync.DriveSyncResult
import com.nutritrack.app.sync.GoogleDriveSyncManager
import com.nutritrack.app.widget.NutriTrackWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class HealthConnectSyncResult(
    val success: Boolean,
    val weightSyncedKg: Double? = null,
    val bodyFatSynced: Double? = null,
    val activeCaloriesBurned: Double? = null,
    val exerciseSessionsSynced: Int = 0,
    val message: String = ""
)

interface DataRepository {
    val data: Flow<List<String>>
}

class DefaultDataRepository : DataRepository {
    override val data: Flow<List<String>> = flow { emit(listOf("NutriTrack")) }
}

class NutriTrackRepository(private val appContext: Context? = null) {

    private val repoScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private var persistDiskJob: Job? = null
    private var remoteDriveSyncJob: Job? = null

    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    val selectedDate: StateFlow<LocalDate> = _selectedDate.asStateFlow()

    fun formatDateLabel(date: LocalDate): String {
        val today = LocalDate.now()
        return when (date) {
            today -> "Today, " + date.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
            today.minusDays(1) -> "Yesterday, " + date.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
            today.plusDays(1) -> "Tomorrow, " + date.format(DateTimeFormatter.ofPattern("MMM d", Locale.US))
            else -> {
                if (date.year == today.year) {
                    date.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US))
                } else {
                    date.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US))
                }
            }
        }
    }

    val availableDates: List<Pair<String, String>>
        get() {
            val curr = _selectedDate.value
            return listOf(
                curr.minusDays(1).toString() to formatDateLabel(curr.minusDays(1)),
                curr.toString() to formatDateLabel(curr),
                curr.plusDays(1).toString() to formatDateLabel(curr.plusDays(1))
            )
        }

    private val _selectedDateIndex = MutableStateFlow(1)
    val selectedDateIndex: StateFlow<Int> = _selectedDateIndex.asStateFlow()

    val currentDateIso: String
        get() = _selectedDate.value.toString()

    val currentDateLabel: String
        get() = formatDateLabel(_selectedDate.value)

    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
    }

    fun previousDay() {
        _selectedDate.update { it.minusDays(1) }
    }

    fun nextDay() {
        _selectedDate.update { it.plusDays(1) }
    }

    private val _goals = MutableStateFlow(NutritionGoals())
    val goals: StateFlow<NutritionGoals> = _goals.asStateFlow()

    private val _syncSettings = MutableStateFlow(SyncSettings())
    val syncSettings: StateFlow<SyncSettings> = _syncSettings.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private val _loggedMeals = MutableStateFlow<List<LoggedMealItem>>(emptyList())
    val loggedMeals: StateFlow<List<LoggedMealItem>> = _loggedMeals.asStateFlow()

    private val _waterByDateMl = MutableStateFlow<Map<String, Int>>(emptyMap())
    val waterByDateMl: StateFlow<Map<String, Int>> = _waterByDateMl.asStateFlow()

    private val _recipes = MutableStateFlow<List<Recipe>>(defaultInitialRecipes())
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    private val _shoppingList = MutableStateFlow<List<ShoppingItem>>(emptyList())
    val shoppingList: StateFlow<List<ShoppingItem>> = _shoppingList.asStateFlow()

    private val _customFoods = MutableStateFlow<List<FoodItem>>(defaultInitialFavoriteFoods())
    val customFoods: StateFlow<List<FoodItem>> = _customFoods.asStateFlow()

    private val _favoriteFoods = MutableStateFlow<List<FoodItem>>(defaultInitialFavoriteFoods())
    val favoriteFoods: StateFlow<List<FoodItem>> = _favoriteFoods.asStateFlow()

    private val _exerciseLogs = MutableStateFlow<List<ExerciseLogEntry>>(emptyList())
    val exerciseLogs: StateFlow<List<ExerciseLogEntry>> = _exerciseLogs.asStateFlow()

    private val _receipts = MutableStateFlow<List<GroceryReceipt>>(emptyList())
    val receipts: StateFlow<List<GroceryReceipt>> = _receipts.asStateFlow()

    init {
        loadFromLocalDisk()
    }

    fun addReceipt(receipt: GroceryReceipt) {
        _receipts.update { list ->
            (listOf(receipt) + list.filterNot { it.id == receipt.id })
                .sortedByDescending { ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MIN_VALUE }
        }
        persistToLocalDisk()
    }

    fun markReceiptSynced(receiptId: String, driveFileUrl: String = "") {
        _receipts.update { list ->
            list.map {
                if (it.id == receiptId) {
                    it.copy(
                        syncedToSheet = true,
                        driveFileUrl = driveFileUrl.ifBlank { it.driveFileUrl }
                    )
                } else it
            }
        }
        persistToLocalDisk()
    }

    fun deleteReceipt(receiptId: String) {
        _receipts.update { list -> list.filterNot { it.id == receiptId } }
        persistToLocalDisk()
    }

    /**
     * Merges historical receipts imported from Google Sheets without duplicating existing receipts.
     * Returns the count of newly added receipts.
     */
    fun mergeImportedReceipts(imported: List<GroceryReceipt>): Int {
        if (imported.isEmpty()) return 0
        var addedCount = 0
        _receipts.update { existing ->
            fun signature(r: GroceryReceipt): String {
                val normStore = PriceHistoryAnalyzer.normalizeKey(r.shortStore.ifBlank { r.store })
                val cents = kotlin.math.round(r.netPaid * 100.0).toLong()
                return "${r.dateIso.trim()}|$normStore|${r.currency.uppercase()}|$cents|${r.items.size}"
            }
            val existingSigs = existing.map { signature(it) }.toMutableSet()
            val toAdd = mutableListOf<GroceryReceipt>()
            imported.forEach { rcpt ->
                val sig = signature(rcpt)
                if (existingSigs.add(sig)) {
                    toAdd.add(rcpt)
                }
            }
            addedCount = toAdd.size
            if (toAdd.isEmpty()) existing
            else (existing + toAdd).sortedByDescending { ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MIN_VALUE }
        }
        if (addedCount > 0) {
            persistToLocalDisk()
        }
        return addedCount
    }

    fun isFavoriteFood(foodId: String): Boolean =
        _favoriteFoods.value.any { it.id == foodId }

    fun toggleFavoriteFood(food: FoodItem): Boolean {
        val alreadyFav = _favoriteFoods.value.any { it.id == food.id }
        if (alreadyFav) {
            _favoriteFoods.update { list -> list.filterNot { it.id == food.id } }
        } else {
            _favoriteFoods.update { list -> listOf(food) + list }
        }
        persistToLocalDisk()
        return !alreadyFav
    }

    fun addCustomFood(food: FoodItem) {
        _customFoods.update { list ->
            listOf(food) + list.filterNot { it.id == food.id }
        }
        persistToLocalDisk()
    }

    fun createAndAddFavorite(food: FoodItem) {
        addCustomFood(food)
        _favoriteFoods.update { list ->
            listOf(food) + list.filterNot { it.id == food.id }
        }
        persistToLocalDisk()
    }

    fun saveOrUpdateFavorite(food: FoodItem) {
        addCustomFood(food)
        _favoriteFoods.update { list ->
            listOf(food) + list.filterNot { it.id == food.id }
        }
        persistToLocalDisk()
    }

    fun updateFavoriteFood(updatedFood: FoodItem) {
        _favoriteFoods.update { list ->
            list.map { if (it.id == updatedFood.id) updatedFood else it }
        }
        _customFoods.update { list ->
            list.map { if (it.id == updatedFood.id) updatedFood else it }
        }
        persistToLocalDisk()
    }

    fun deleteCustomFood(foodId: String) {
        _customFoods.update { list -> list.filterNot { it.id == foodId } }
        persistToLocalDisk()
    }

    fun saveOrUpdateOfflineFood(food: FoodItem) {
        _customFoods.update { list ->
            if (list.any { it.id == food.id }) {
                list.map { if (it.id == food.id) food else it }
            } else {
                listOf(food) + list
            }
        }
        _favoriteFoods.update { list ->
            list.map { if (it.id == food.id) food else it }
        }
        _loggedMeals.update { list ->
            list.map {
                if (it.foodItem.id == food.id) {
                    it.copy(
                        foodItem = food,
                        subtitle = formatQuantitySubtitle(food, it.portions)
                    )
                } else {
                    it
                }
            }
        }
        persistToLocalDisk()
    }

    fun logFood(
        food: FoodItem,
        mealSlot: MealSlot,
        portions: Double = 1.0,
        badgeLabel: String = if (food.brandOrSource.contains("USDA", true)) "USDA Verified" else "Open Food Facts",
        subtitle: String = formatQuantitySubtitle(food, portions),
        recipeId: String? = null,
        targetDateIso: String = currentDateIso
    ) {
        val safePortions = portions.coerceAtLeast(0.01)
        val currentTime = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val entry = LoggedMealItem(
            id = "log_${System.currentTimeMillis()}_${(100..999).random()}",
            dateIso = targetDateIso,
            mealSlot = mealSlot,
            foodItem = food,
            portions = safePortions,
            timestampLabel = currentTime,
            badgeLabel = badgeLabel,
            subtitle = subtitle,
            recipeId = recipeId
        )
        _loggedMeals.update { it + entry }
        if (recipeId != null) {
            _recipes.update { list ->
                list.map { r -> if (r.id == recipeId) r.copy(timesLogged = r.timesLogged + 1) else r }
            }
        }
        persistToLocalDisk()

        if (appContext != null && _syncSettings.value.writeNutritionToHealthConnect) {
            repoScope.launch {
                try {
                    val cal = (food.calories * safePortions).roundToInt()
                    val p = food.proteinGrams * safePortions
                    val c = food.carbsGrams * safePortions
                    val f = food.fatGrams * safePortions
                    val hcId = HealthConnectManager.writeNutrition(
                        context = appContext,
                        name = food.name,
                        calories = cal,
                        proteinGrams = p,
                        carbsGrams = c,
                        fatGrams = f
                    )
                    if (hcId != null) {
                        _loggedMeals.update { list ->
                            list.map { m -> if (m.id == entry.id) m.copy(healthConnectId = hcId) else m }
                        }
                        persistToLocalDisk()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    fun logFoodByGrams(
        food: FoodItem,
        mealSlot: MealSlot,
        grams: Double,
        recipeId: String? = null
    ) {
        val baseGrams = food.servingWeightGrams.coerceAtLeast(1.0)
        val portions = (grams.coerceAtLeast(1.0)) / baseGrams
        logFood(
            food = food,
            mealSlot = mealSlot,
            portions = portions,
            subtitle = formatQuantitySubtitle(food, portions),
            recipeId = recipeId
        )
    }

    fun quickAddCaloriesAndMacros(
        name: String,
        mealSlot: MealSlot,
        calories: Int,
        proteinGrams: Double = 0.0,
        carbsGrams: Double = 0.0,
        fatGrams: Double = 0.0,
        dateIso: String = currentDateIso
    ) {
        val cleanName = name.trim().ifEmpty { "Quick Add" }
        val cleanCalories = calories.coerceAtLeast(0)
        val cleanProtein = proteinGrams.coerceAtLeast(0.0)
        val cleanCarbs = carbsGrams.coerceAtLeast(0.0)
        val cleanFat = fatGrams.coerceAtLeast(0.0)

        val food = FoodItem(
            id = "quick_${System.currentTimeMillis()}_${(100..999).random()}",
            name = cleanName,
            brandOrSource = "Quick Log",
            servingDescription = "1 entry",
            servingWeightGrams = 100.0,
            calories = cleanCalories,
            proteinGrams = cleanProtein,
            carbsGrams = cleanCarbs,
            fatGrams = cleanFat,
            isVerified = false,
            category = "Quick Add"
        )

        val currentTime = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val entry = LoggedMealItem(
            id = "log_${System.currentTimeMillis()}_${(100..999).random()}",
            dateIso = dateIso,
            mealSlot = mealSlot,
            foodItem = food,
            portions = 1.0,
            timestampLabel = currentTime,
            badgeLabel = "Quick Add",
            subtitle = "Manual Calories & Macros"
        )

        _loggedMeals.update { it + entry }
        persistToLocalDisk()

        if (appContext != null && _syncSettings.value.writeNutritionToHealthConnect) {
            repoScope.launch {
                try {
                    val hcId = HealthConnectManager.writeNutrition(
                        context = appContext,
                        name = cleanName,
                        calories = cleanCalories,
                        proteinGrams = cleanProtein,
                        carbsGrams = cleanCarbs,
                        fatGrams = cleanFat
                    )
                    if (hcId != null) {
                        _loggedMeals.update { list ->
                            list.map { m -> if (m.id == entry.id) m.copy(healthConnectId = hcId) else m }
                        }
                        persistToLocalDisk()
                    }
                } catch (_: Exception) {}
            }
        }
    }

    fun copyMealsToCurrentDate(
        itemsWithPortions: List<Pair<LoggedMealItem, Double>>,
        targetSlot: MealSlot? = null,
        targetDateIso: String = currentDateIso
    ) {
        if (itemsWithPortions.isEmpty()) return
        val currentTime = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val newLogs = itemsWithPortions.map { (sourceItem, newPortions) ->
            val safePortions = newPortions.coerceAtLeast(0.01)
            LoggedMealItem(
                id = "log_${System.currentTimeMillis()}_${(1000..9999).random()}",
                dateIso = targetDateIso,
                mealSlot = targetSlot ?: sourceItem.mealSlot,
                foodItem = sourceItem.foodItem,
                portions = safePortions,
                timestampLabel = currentTime,
                badgeLabel = sourceItem.badgeLabel,
                subtitle = formatQuantitySubtitle(sourceItem.foodItem, safePortions),
                recipeId = sourceItem.recipeId
            )
        }
        _loggedMeals.update { it + newLogs }
        persistToLocalDisk()
    }

    fun updateLoggedMealQuantity(
        logId: String,
        portions: Double,
        newMealSlot: MealSlot? = null
    ) {
        val safePortions = portions.coerceAtLeast(0.01)
        _loggedMeals.update { list ->
            list.map { item ->
                if (item.id == logId) {
                    item.copy(
                        portions = safePortions,
                        mealSlot = newMealSlot ?: item.mealSlot,
                        subtitle = formatQuantitySubtitle(item.foodItem, safePortions)
                    )
                } else {
                    item
                }
            }
        }
        persistToLocalDisk()
    }

    fun updateFoodImage(foodId: String, newImageUrl: String) {
        val trimmed = newImageUrl.trim()
        _customFoods.update { list ->
            val existing = list.firstOrNull { it.id == foodId }
            if (existing != null) {
                list.map { if (it.id == foodId) it.copy(imageUrl = trimmed) else it }
            } else {
                val catalogFood = PublicFoodDataSource.verifiedCatalog.firstOrNull { it.id == foodId }
                if (catalogFood != null) {
                    list + catalogFood.copy(imageUrl = trimmed)
                } else {
                    list
                }
            }
        }
        _favoriteFoods.update { list ->
            list.map { if (it.id == foodId) it.copy(imageUrl = trimmed) else it }
        }
        _loggedMeals.update { list ->
            list.map {
                if (it.foodItem.id == foodId) {
                    it.copy(foodItem = it.foodItem.copy(imageUrl = trimmed))
                } else {
                    it
                }
            }
        }
        persistToLocalDisk()
    }

    private fun formatQuantitySubtitle(food: FoodItem, portions: Double): String {
        val totalGrams = (food.servingWeightGrams * portions).roundToInt()
        val roundedPortions = (portions * 100).roundToInt() / 100.0
        return "${totalGrams}g • ${roundedPortions}x (${food.servingDescription})"
    }

    fun removeLoggedMeal(logId: String) {
        val meal = _loggedMeals.value.find { it.id == logId }
        _loggedMeals.update { list -> list.filterNot { it.id == logId } }
        persistToLocalDisk()

        val hcId = meal?.healthConnectId
        val context = appContext
        if (context != null && hcId != null && _syncSettings.value.writeNutritionToHealthConnect) {
            repoScope.launch {
                try {
                    HealthConnectManager.deleteNutritionRecord(context, hcId)
                } catch (_: Exception) {}
            }
        }
    }

    fun repeatLoggedMeal(item: LoggedMealItem, targetSlot: MealSlot = item.mealSlot) {
        logFood(
            food = item.foodItem,
            mealSlot = targetSlot,
            portions = item.portions,
            badgeLabel = item.badgeLabel,
            subtitle = item.subtitle,
            recipeId = item.recipeId
        )
    }

    fun logMealToToday(
        item: LoggedMealItem,
        portions: Double = item.portions,
        targetSlot: MealSlot = item.mealSlot
    ) {
        logFood(
            food = item.foodItem,
            mealSlot = targetSlot,
            portions = portions,
            badgeLabel = item.badgeLabel,
            subtitle = formatQuantitySubtitle(item.foodItem, portions),
            recipeId = item.recipeId,
            targetDateIso = LocalDate.now().toString()
        )
    }

    fun logRecipePortion(
        recipe: Recipe,
        portions: Double,
        mealSlot: MealSlot
    ) {
        val recipeFood = recipe.toFoodItem()
        val grams = (recipeFood.servingWeightGrams * portions).roundToInt()
        val portionText = if (portions == 1.0) "1 portion (${grams}g)" else "${portions} portions (${grams}g)"
        logFood(
            food = recipeFood,
            mealSlot = mealSlot,
            portions = portions,
            badgeLabel = "Meal Prep",
            subtitle = "${recipe.description} • $portionText",
            recipeId = recipe.id
        )
    }

    fun addWater(amountMl: Int = 250) {
        val date = currentDateIso
        _waterByDateMl.update { map ->
            val current = map[date] ?: 0
            map + (date to (current + amountMl).coerceAtLeast(0))
        }
        persistToLocalDisk()

        if (appContext != null && _syncSettings.value.writeNutritionToHealthConnect) {
            repoScope.launch {
                try {
                    HealthConnectManager.writeHydration(appContext, amountMl)
                } catch (_: Exception) {}
            }
        }
    }

    fun addRecipe(
        name: String,
        description: String,
        totalServings: Int,
        prepTimeMinutes: Int,
        ingredients: List<RecipeIngredient>,
        tags: List<String> = listOf("Meal Prep", "Custom Batch"),
        cookedWeightGrams: Double? = null
    ): Recipe {
        val newRecipe = Recipe(
            id = "rec_${System.currentTimeMillis()}",
            name = name.trim().ifEmpty { "Custom Meal Prep" },
            description = description.trim().ifEmpty { "Homemade balanced recipe" },
            totalServings = totalServings.coerceAtLeast(1),
            prepTimeMinutes = prepTimeMinutes.coerceAtLeast(5),
            ingredients = ingredients,
            tags = tags,
            timesLogged = 0,
            cookedWeightGrams = cookedWeightGrams
        )
        _recipes.update { listOf(newRecipe) + it }
        persistToLocalDisk()
        return newRecipe
    }

    fun duplicateRecipe(recipeId: String, customName: String? = null): Recipe? {
        val existing = _recipes.value.find { it.id == recipeId } ?: return null
        val forkedName = customName?.trim()?.ifEmpty { null } ?: "${existing.name} (Fork)"
        val duplicated = existing.copy(
            id = "rec_${System.currentTimeMillis()}_${(100..999).random()}",
            name = forkedName,
            description = "Forked from ${existing.name}. ${existing.description}".trim(),
            timesLogged = 0,
            tags = (existing.tags + "Forked").distinct()
        )
        _recipes.update { listOf(duplicated) + it }
        persistToLocalDisk()
        return duplicated
    }

    fun updateRecipe(updatedRecipe: Recipe) {
        _recipes.update { list ->
            list.map { if (it.id == updatedRecipe.id) updatedRecipe else it }
        }
        persistToLocalDisk()
    }

    fun deleteRecipe(recipeId: String) {
        _recipes.update { list -> list.filterNot { it.id == recipeId } }
        persistToLocalDisk()
    }

    fun addRecipeIngredientsToShoppingList(recipe: Recipe, batchMultiplier: Double = 1.0) {
        val gramRegex = Regex("""^(\d+(?:\.\d+)?)\s*g$""", RegexOption.IGNORE_CASE)
        _shoppingList.update { existing ->
            val mutable = existing.toMutableList()
            val toPrepend = mutableListOf<ShoppingItem>()

            recipe.ingredients.forEach { ing ->
                val scaledGrams = (ing.amountGrams * batchMultiplier).roundToInt()
                val existingIdx = mutable.indexOfFirst {
                    !it.isChecked && it.name.equals(ing.foodItem.name, ignoreCase = true)
                }
                if (existingIdx >= 0) {
                    val prev = mutable[existingIdx]
                    val prevGrams = gramRegex.find(prev.quantityLabel.trim())?.groupValues?.get(1)?.toDoubleOrNull()
                    if (prevGrams != null) {
                        val mergedGrams = (prevGrams + scaledGrams).roundToInt()
                        mutable[existingIdx] = prev.copy(quantityLabel = "${mergedGrams}g")
                    } else {
                        toPrepend.add(
                            ShoppingItem(
                                id = "shop_${System.currentTimeMillis()}_${ing.id}_${(10..99).random()}",
                                name = ing.foodItem.name,
                                quantityLabel = "${scaledGrams}g",
                                category = ing.foodItem.category,
                                isChecked = false,
                                fromRecipeName = recipe.name
                            )
                        )
                    }
                } else {
                    toPrepend.add(
                        ShoppingItem(
                            id = "shop_${System.currentTimeMillis()}_${ing.id}_${(10..99).random()}",
                            name = ing.foodItem.name,
                            quantityLabel = "${scaledGrams}g",
                            category = ing.foodItem.category,
                            isChecked = false,
                            fromRecipeName = recipe.name
                        )
                    )
                }
            }
            toPrepend + mutable
        }
        persistToLocalDisk()
    }

    fun restoreLoggedMeal(item: LoggedMealItem) {
        _loggedMeals.update { list ->
            if (list.any { it.id == item.id }) list else list + item
        }
        persistToLocalDisk()
    }

    fun startFast(targetHours: Int = _syncSettings.value.fastingTargetHours) {
        _syncSettings.update {
            it.copy(
                fastingEnabled = true,
                fastingStartEpochMs = System.currentTimeMillis(),
                fastingTargetHours = targetHours.coerceIn(12, 36)
            )
        }
        persistToLocalDisk()
    }

    fun endFast() {
        _syncSettings.update { it.copy(fastingStartEpochMs = null) }
        persistToLocalDisk()
    }

    fun setFastingTargetHours(hours: Int) {
        _syncSettings.update { it.copy(fastingTargetHours = hours.coerceIn(12, 36)) }
        persistToLocalDisk()
    }

    fun completeOnboarding() {
        _syncSettings.update { it.copy(onboardingCompleted = true) }
        persistToLocalDisk()
    }

    fun addShoppingItem(name: String, quantityLabel: String = "", category: String = "Groceries") {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val item = ShoppingItem(
            id = "shop_${System.currentTimeMillis()}",
            name = cleanName,
            quantityLabel = quantityLabel.trim(),
            category = category,
            isChecked = false
        )
        _shoppingList.update { listOf(item) + it }
        persistToLocalDisk()
    }

    fun toggleShoppingItem(itemId: String) {
        _shoppingList.update { list ->
            list.map { if (it.id == itemId) it.copy(isChecked = !it.isChecked) else it }
        }
        persistToLocalDisk()
    }

    fun updateShoppingItem(itemId: String, name: String, quantityLabel: String = "", category: String? = null) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val cleanQty = quantityLabel.trim()
        _shoppingList.update { list ->
            list.map {
                if (it.id == itemId) {
                    it.copy(
                        name = cleanName,
                        quantityLabel = cleanQty,
                        category = category ?: it.category
                    )
                } else it
            }
        }
        persistToLocalDisk()
    }

    fun removeShoppingItem(itemId: String) {
        _shoppingList.update { list -> list.filterNot { it.id == itemId } }
        persistToLocalDisk()
    }

    fun clearCheckedShoppingItems() {
        _shoppingList.update { list -> list.filterNot { it.isChecked } }
        persistToLocalDisk()
    }

    fun updateGoals(updated: NutritionGoals) {
        _goals.value = updated
        _syncSettings.update { it.copy(latestWeightKg = updated.currentWeightKg) }
        persistToLocalDisk()
    }

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
        _syncSettings.update {
            it.copy(
                userName = profile.name,
                userEmail = profile.email,
                latestWeightKg = profile.currentWeightKg
            )
        }
        val updatedGoals = _goals.value.copy(
            heightCm = profile.heightCm,
            ageYears = profile.ageYears,
            currentWeightKg = profile.currentWeightKg,
            targetWeightKg = profile.targetWeightKg,
            goalPeriodWeeks = profile.goalPeriodWeeks,
            activityMultiplier = profile.activityMultiplier,
            isFemale = profile.isFemale,
            dailyCalorieTarget = profile.dynamicTargetCalories
        )
        _goals.value = updatedGoals
        persistToLocalDisk()
    }

    fun recordNewWeight(
        weightKg: Double,
        source: String = "Manual Entry",
        note: String = "",
        bodyFatPercentage: Double? = null,
        measurements: BodyMeasurements? = null
    ): Int {
        val safeWeight = ((weightKg.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0)
        val timeStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val entry = WeightLogEntry(
            id = "w_${System.currentTimeMillis()}",
            dateIso = currentDateIso,
            weightKg = safeWeight,
            source = source,
            note = note.ifEmpty { "Recorded at $timeStr" },
            bodyFatPercentage = bodyFatPercentage ?: _userProfile.value.bodyFatPercentage,
            measurements = measurements ?: _userProfile.value.measurements
        )
        _userProfile.update { current ->
            current.copy(
                currentWeightKg = safeWeight,
                bodyFatPercentage = bodyFatPercentage ?: current.bodyFatPercentage,
                measurements = measurements ?: current.measurements,
                weightHistory = listOf(entry) + current.weightHistory.filterNot { it.dateIso == currentDateIso }
            )
        }
        _syncSettings.update {
            it.copy(
                latestWeightKg = safeWeight,
                lastSyncTimestamp = "$source ($timeStr)"
            )
        }
        val recalculated = _goals.value.withRecalculatedCalories(safeWeight)
        _goals.value = recalculated
        persistToLocalDisk()

        if (appContext != null && source != "Health Connect") {
            repoScope.launch {
                try {
                    HealthConnectManager.writeWeight(appContext, safeWeight)
                    if (bodyFatPercentage != null && _syncSettings.value.writeBodyFatToHealthConnect) {
                        HealthConnectManager.writeBodyFat(appContext, bodyFatPercentage)
                    }
                } catch (_: Exception) {}
            }
        }

        return recalculated.dailyCalorieTarget
    }

    fun recordBodyFatFromHealthConnect(bodyFat: Double) {
        val safeFat = ((bodyFat.coerceIn(3.0, 60.0) * 10).roundToInt() / 10.0)
        _userProfile.update { current ->
            current.copy(
                bodyFatPercentage = safeFat,
                weightHistory = current.weightHistory.mapIndexed { idx, entry ->
                    if (idx == 0) entry.copy(bodyFatPercentage = safeFat) else entry
                }
            )
        }
        persistToLocalDisk()
    }

    fun updateBodyMeasurements(
        waistCm: Double? = null,
        chestCm: Double? = null,
        hipsCm: Double? = null,
        armsCm: Double? = null,
        thighsCm: Double? = null,
        bodyFatPercent: Double? = null
    ) {
        val currentMeas = _userProfile.value.measurements ?: BodyMeasurements()
        val newMeas = currentMeas.copy(
            waistCm = waistCm ?: currentMeas.waistCm,
            chestCm = chestCm ?: currentMeas.chestCm,
            hipsCm = hipsCm ?: currentMeas.hipsCm,
            armsCm = armsCm ?: currentMeas.armsCm,
            thighsCm = thighsCm ?: currentMeas.thighsCm
        )
        val newFat = bodyFatPercent ?: _userProfile.value.bodyFatPercentage
        _userProfile.update { current ->
            current.copy(
                bodyFatPercentage = newFat,
                measurements = newMeas,
                weightHistory = current.weightHistory.mapIndexed { idx, entry ->
                    if (idx == 0) entry.copy(bodyFatPercentage = newFat, measurements = newMeas) else entry
                }
            )
        }
        persistToLocalDisk()

        if (appContext != null && bodyFatPercent != null && _syncSettings.value.writeBodyFatToHealthConnect) {
            repoScope.launch {
                try {
                    HealthConnectManager.writeBodyFat(appContext, bodyFatPercent)
                } catch (_: Exception) {}
            }
        }
    }

    fun logExercise(
        title: String,
        exerciseType: ExerciseType,
        durationMinutes: Int,
        caloriesBurned: Int? = null,
        intensity: ExerciseIntensity = ExerciseIntensity.MODERATE,
        dateIso: String = currentDateIso,
        notes: String = ""
    ): ExerciseLogEntry {
        val userWeight = _goals.value.currentWeightKg
        val calculatedBurn = caloriesBurned ?: exerciseType.calculateCalories(durationMinutes, userWeight, intensity.multiplier)
        val timeStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        val entry = ExerciseLogEntry(
            id = "ex_${System.currentTimeMillis()}_${(100..999).random()}",
            dateIso = dateIso,
            title = title.trim().ifEmpty { "${exerciseType.displayName} Session" },
            exerciseType = exerciseType,
            durationMinutes = durationMinutes.coerceAtLeast(1),
            caloriesBurned = calculatedBurn.coerceAtLeast(0),
            intensity = intensity,
            timestampLabel = timeStr,
            source = "Manual",
            notes = notes.trim()
        )
        _exerciseLogs.update { listOf(entry) + it }
        persistToLocalDisk()

        if (appContext != null && _syncSettings.value.writeExerciseToHealthConnect) {
            repoScope.launch {
                try {
                    HealthConnectManager.writeExerciseSession(appContext, entry)
                } catch (_: Exception) {}
            }
        }
        return entry
    }

    fun removeExerciseLog(logId: String) {
        _exerciseLogs.update { list -> list.filterNot { it.id == logId } }
        persistToLocalDisk()
    }

    fun toggleEatBackExerciseCalories() {
        val updated = !_goals.value.eatBackExerciseCalories
        _goals.update { it.copy(eatBackExerciseCalories = updated) }
        _userProfile.update { it.copy(eatBackExerciseCalories = updated) }
        persistToLocalDisk()
    }

    fun setEatBackExerciseCalories(enabled: Boolean) {
        _goals.update { it.copy(eatBackExerciseCalories = enabled) }
        _userProfile.update { it.copy(eatBackExerciseCalories = enabled) }
        persistToLocalDisk()
    }

    fun mergeHealthConnectExerciseLogs(remoteWorkouts: List<ExerciseLogEntry>) {
        if (remoteWorkouts.isEmpty()) return
        _exerciseLogs.update { local ->
            val localHcIds = local.mapNotNull { it.healthConnectId }.toSet()
            val newOnes = remoteWorkouts.filter { it.healthConnectId != null && it.healthConnectId !in localHcIds }
            newOnes + local
        }
        persistToLocalDisk()
    }

    fun deleteWeightLog(logId: String): Boolean {
        val currentHistory = _userProfile.value.weightHistory
        if (currentHistory.none { it.id == logId || it.dateIso == logId }) return false

        val updatedProfile = _userProfile.value.withoutWeightLog(logId)
        _userProfile.value = updatedProfile
        _syncSettings.update {
            it.copy(latestWeightKg = updatedProfile.currentWeightKg)
        }
        val recalculated = _goals.value.withRecalculatedCalories(updatedProfile.currentWeightKg)
        _goals.value = recalculated
        persistToLocalDisk()
        return true
    }

    suspend fun checkHealthConnectAvailability(): Boolean {
        val ctx = appContext ?: return false
        return HealthConnectManager.isAvailable(ctx)
    }

    suspend fun checkHealthConnectPermissions(): Boolean {
        val ctx = appContext ?: return false
        return HealthConnectManager.hasAllPermissions(ctx)
    }

    suspend fun syncHealthConnect(): HealthConnectSyncResult {
        val context = appContext ?: return HealthConnectSyncResult(false, message = "Application context unavailable")
        if (!HealthConnectManager.isAvailable(context)) {
            _syncSettings.update { it.copy(healthConnectAuthorized = false) }
            persistToLocalDisk()
            return HealthConnectSyncResult(false, message = "Health Connect is not available on this device")
        }
        val granted = HealthConnectManager.getGrantedPermissions(context)
        if (granted.isEmpty()) {
            _syncSettings.update { it.copy(healthConnectAuthorized = false) }
            persistToLocalDisk()
            return HealthConnectSyncResult(false, message = "Health Connect permissions have not been granted yet. Tap Authorize in Settings.")
        }

        var weightSynced: Double? = null
        if (_syncSettings.value.readWeightFromHealthConnect) {
            val hcWeight = HealthConnectManager.readLatestWeight(context)
            if (hcWeight != null) {
                weightSynced = hcWeight
                recordWeightFromHealthConnect(hcWeight)
            }
        }

        var bodyFatSynced: Double? = null
        if (_syncSettings.value.readBodyFatFromHealthConnect) {
            val hcBodyFat = HealthConnectManager.readLatestBodyFat(context)
            if (hcBodyFat != null) {
                bodyFatSynced = hcBodyFat
                recordBodyFatFromHealthConnect(hcBodyFat)
            }
        }

        var energyBurned: Double? = null
        if (_syncSettings.value.readActiveEnergyFromHealthConnect) {
            try {
                val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                val now = Instant.now()
                val burned = HealthConnectManager.readActiveEnergyBurned(context, startOfDay, now)
                if (burned != null) {
                    energyBurned = burned
                    _syncSettings.update { it.copy(activeEnergyBurnedKcal = burned.toInt()) }
                }
            } catch (_: Exception) {}
        }

        var workoutsSyncedCount = 0
        if (_syncSettings.value.readExerciseFromHealthConnect) {
            try {
                val startOfDay = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                val endOfDay = LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()
                val hcWorkouts = HealthConnectManager.readExerciseSessions(context, startOfDay, endOfDay)
                if (hcWorkouts.isNotEmpty()) {
                    workoutsSyncedCount = hcWorkouts.size
                    mergeHealthConnectExerciseLogs(hcWorkouts)
                }
            } catch (_: Exception) {}
        }

        val timeStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        _syncSettings.update {
            it.copy(
                healthConnectAuthorized = true,
                lastSyncTimestamp = "Health Connect ($timeStr)"
            )
        }
        _userProfile.update { it.copy(healthConnectSyncEnabled = true) }
        persistToLocalDisk()

        val msg = buildString {
            append("Synced with Health Connect.")
            if (weightSynced != null) append(" Weight: $weightSynced kg.")
            if (bodyFatSynced != null) append(" Body Fat: ${bodyFatSynced}%.")
            if (energyBurned != null) append(" Active energy: ${energyBurned.toInt()} kcal.")
            if (workoutsSyncedCount > 0) append(" Workouts: $workoutsSyncedCount.")
            if (weightSynced == null && energyBurned == null && workoutsSyncedCount == 0 && bodyFatSynced == null) {
                append(" Connected and verified.")
            }
        }
        return HealthConnectSyncResult(
            success = true,
            weightSyncedKg = weightSynced,
            bodyFatSynced = bodyFatSynced,
            activeCaloriesBurned = energyBurned,
            exerciseSessionsSynced = workoutsSyncedCount,
            message = msg
        )
    }

    suspend fun hasReadNutritionPermission(): Boolean {
        val context = appContext ?: return false
        return HealthConnectManager.hasReadNutritionPermission(context)
    }

    suspend fun readHealthConnectNutritionRecords(
        startTime: Instant,
        endTime: Instant
    ): List<com.nutritrack.app.health.HealthConnectNutritionItem> {
        val context = appContext ?: return emptyList()
        return HealthConnectManager.readNutritionRecords(context, startTime, endTime)
    }

    suspend fun updateHealthConnectNutritionRecord(
        existingItem: com.nutritrack.app.health.HealthConnectNutritionItem,
        name: String,
        calories: Int,
        proteinGrams: Double,
        carbsGrams: Double,
        fatGrams: Double
    ): Boolean {
        val context = appContext ?: return false
        return HealthConnectManager.updateNutritionRecord(
            context = context,
            existingRecord = existingItem.record,
            name = name,
            calories = calories,
            proteinGrams = proteinGrams,
            carbsGrams = carbsGrams,
            fatGrams = fatGrams
        )
    }

    suspend fun deleteHealthConnectNutritionRecord(recordId: String): Boolean {
        val context = appContext ?: return false
        return HealthConnectManager.deleteNutritionRecord(context, recordId)
    }

    suspend fun clearHealthConnectNutritionForTimeRange(startTime: Instant, endTime: Instant): Boolean {
        val context = appContext ?: return false
        return HealthConnectManager.deleteNutritionRecordsForTimeRange(context, startTime, endTime)
    }

    fun updateBiometricsAndWeightGoal(
        heightCm: Double = _goals.value.heightCm,
        ageYears: Int = _goals.value.ageYears,
        currentWeightKg: Double = _goals.value.currentWeightKg,
        targetWeightKg: Double = _goals.value.targetWeightKg,
        goalPeriodWeeks: Int = _goals.value.goalPeriodWeeks,
        activityMultiplier: Double = _goals.value.activityMultiplier,
        isFemale: Boolean = _goals.value.isFemale
    ): NutritionGoals {
        val safeWeight = ((currentWeightKg.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0)
        val updated = _goals.value.copy(
            heightCm = heightCm.coerceIn(100.0, 250.0),
            ageYears = ageYears.coerceIn(12, 110),
            currentWeightKg = safeWeight,
            targetWeightKg = ((targetWeightKg.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0),
            goalPeriodWeeks = goalPeriodWeeks.coerceIn(1, 104),
            activityMultiplier = activityMultiplier,
            isFemale = isFemale
        ).withRecalculatedCalories(safeWeight)
        _goals.value = updated
        _syncSettings.update { it.copy(latestWeightKg = safeWeight) }
        _userProfile.update {
            it.copy(
                heightCm = heightCm,
                ageYears = ageYears,
                currentWeightKg = safeWeight,
                targetWeightKg = targetWeightKg,
                goalPeriodWeeks = goalPeriodWeeks,
                activityMultiplier = activityMultiplier,
                isFemale = isFemale
            )
        }
        persistToLocalDisk()
        return updated
    }

    fun recordWeightFromHealthConnect(newWeightKg: Double): Int {
        return recordNewWeight(newWeightKg, source = "Health Connect", note = "Health Connect background sync")
    }

    val usdaStatus = PublicFoodDataSource.usdaStatus

    suspend fun testUsdaConnection(apiKey: String? = null): UsdaStatus {
        return PublicFoodDataSource.testUsdaConnection(apiKey)
    }

    fun updateUsdaApiKey(key: String) {
        val trimmed = key.trim()
        _syncSettings.update { it.copy(customUsdaApiKey = trimmed) }
        PublicFoodDataSource.customApiKey = trimmed.ifBlank { null }
        persistToLocalDisk()
    }

    fun updateSyncSettings(transform: (SyncSettings) -> SyncSettings) {
        val previous = _syncSettings.value
        val previousWeight = previous.latestWeightKg
        val updatedSettings = transform(previous)
        _syncSettings.value = updatedSettings
        PublicFoodDataSource.customApiKey = updatedSettings.customUsdaApiKey.ifBlank { null }
        GeminiLabelVisionService.apiKey = updatedSettings.customGeminiApiKey.ifBlank { null }
        if (updatedSettings.latestWeightKg != previousWeight) {
            _goals.update { it.withRecalculatedCalories(updatedSettings.latestWeightKg) }
            _userProfile.update { it.copy(currentWeightKg = updatedSettings.latestWeightKg) }
        }
        _userProfile.update {
            it.copy(
                name = updatedSettings.userName,
                email = updatedSettings.userEmail
            )
        }
        if (appContext != null && updatedSettings.dailyRemindersEnabled != previous.dailyRemindersEnabled) {
            if (updatedSettings.dailyRemindersEnabled) {
                MealReminderScheduler.scheduleDailyReminders(appContext)
            } else {
                MealReminderScheduler.cancelDailyReminders(appContext)
            }
        }
        persistToLocalDisk()
    }

    fun clearOfflineSearchCache(): Int {
        val clearedMb = 142
        _customFoods.value = emptyList()
        persistToLocalDisk()
        return clearedMb
    }

    fun exportBackupJson(includeSecrets: Boolean = true): String {
        val nowIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        val safeSyncSettings = if (includeSecrets) {
            _syncSettings.value
        } else {
            _syncSettings.value.copy(customUsdaApiKey = "", customGeminiApiKey = "")
        }
        val payload = NutriTrackBackupPayload(
            version = "3.0.0",
            exportedAtIso = nowIso,
            goals = _goals.value,
            syncSettings = safeSyncSettings,
            userProfile = _userProfile.value,
            loggedMeals = _loggedMeals.value,
            waterIntakeByDateMl = _waterByDateMl.value,
            recipes = _recipes.value,
            shoppingList = _shoppingList.value,
            customFoods = _customFoods.value,
            favoriteFoods = _favoriteFoods.value,
            exerciseLogs = _exerciseLogs.value,
            receipts = _receipts.value
        )
        return json.encodeToString(payload)
    }

    fun restoreFromBackupJson(rawJson: String): Boolean {
        return try {
            val payload = json.decodeFromString<NutriTrackBackupPayload>(rawJson)
            _goals.value = payload.goals

            // Seamless migration from v2.x backups (NutriCore -> NutriTrack, darkMode -> themeMode, existing users -> skip onboarding)
            val hasExistingHistory = payload.loggedMeals.isNotEmpty() ||
                payload.userProfile.weightHistory.isNotEmpty() ||
                payload.userProfile.name.isNotBlank() ||
                payload.userProfile.email.isNotBlank()
            val migratedThemeMode = if (payload.syncSettings.themeMode == "SYSTEM" && payload.syncSettings.darkModeEnabled) {
                "DARK"
            } else {
                payload.syncSettings.themeMode
            }
            val migratedBackupPath = payload.syncSettings.driveBackupPath.replace("NutriCore", "NutriTrack")
            val migratedWebhook = if (payload.syncSettings.receiptWebhookVersion < 2) {
                ReceiptScannerAndSheetsService.DEFAULT_WEBHOOK_URL
            } else {
                payload.syncSettings.receiptSheetsWebhookUrl
            }

            _syncSettings.value = payload.syncSettings.copy(
                driveBackupPath = migratedBackupPath,
                themeMode = migratedThemeMode,
                onboardingCompleted = payload.syncSettings.onboardingCompleted || hasExistingHistory,
                lastSyncTimestamp = "Restored just now",
                receiptSheetsWebhookUrl = migratedWebhook,
                receiptWebhookVersion = 2
            )
            PublicFoodDataSource.customApiKey = payload.syncSettings.customUsdaApiKey.ifBlank { null }
            GeminiLabelVisionService.apiKey = payload.syncSettings.customGeminiApiKey.ifBlank { null }
            _userProfile.value = payload.userProfile
            _loggedMeals.value = payload.loggedMeals
            _waterByDateMl.value = payload.waterIntakeByDateMl
            _recipes.value = payload.recipes
            _shoppingList.value = payload.shoppingList
            _customFoods.value = payload.customFoods
            if (payload.favoriteFoods.isNotEmpty()) {
                _favoriteFoods.value = payload.favoriteFoods
            }
            if (payload.exerciseLogs.isNotEmpty()) {
                _exerciseLogs.value = payload.exerciseLogs
            }
            if (payload.receipts.isNotEmpty()) {
                _receipts.value = payload.receipts
                    .filterNot { rcpt ->
                        rcpt.id.startsWith("sheet_rcpt_") &&
                            ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(rcpt.dateIso) == null
                    }
                    .sortedByDescending {
                        ReceiptScannerAndSheetsService.parseReceiptDateEpochDay(it.dateIso) ?: Long.MIN_VALUE
                    }
            }
            persistToLocalDisk()
            true
        } catch (_: Exception) {
            false
        }
    }

    fun performGoogleDriveBackupNow(): File? {
        val timeStr = SimpleDateFormat("h:mm a", Locale.US).format(Date())
        _syncSettings.update {
            it.copy(
                googleDriveConnected = true,
                lastSyncTimestamp = "Backed up today at $timeStr"
            )
        }
        val payloadJson = exportBackupJson()
        val file = appContext?.let { ctx ->
            val driveDir = File(ctx.filesDir, "google_drive_appdata").apply { mkdirs() }
            val dateStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            try {
                File(driveDir, "backup_$dateStamp.json").writeText(payloadJson)
            } catch (_: Exception) {}
            File(driveDir, "backup_latest.json").apply {
                writeText(payloadJson)
            }
        }
        val ctx = appContext
        val email = _syncSettings.value.googleDriveEmail
        if (ctx != null && email.isNotBlank()) {
            repoScope.launch {
                try {
                    GoogleDriveSyncManager.uploadBackup(ctx, email, payloadJson)
                } catch (_: Exception) {}
            }
        }
        persistToLocalDisk()
        return file
    }

    suspend fun performGoogleDriveRemoteBackup(): DriveSyncResult = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext DriveSyncResult.Error("Application context unavailable")
        val payloadJson = exportBackupJson()
        val email = _syncSettings.value.googleDriveEmail

        val result = GoogleDriveSyncManager.uploadBackup(ctx, email, payloadJson)
        if (result is DriveSyncResult.Success) {
            _syncSettings.update {
                it.copy(
                    googleDriveConnected = true,
                    lastSyncTimestamp = result.timestampLabel
                )
            }
        }
        result
    }

    suspend fun restoreFromGoogleDriveRemote(): Pair<Boolean, DriveSyncResult> = withContext(Dispatchers.IO) {
        val ctx = appContext ?: return@withContext Pair(false, DriveSyncResult.Error("Application context unavailable"))
        val email = _syncSettings.value.googleDriveEmail

        val (downloadedJson, result) = GoogleDriveSyncManager.downloadLatestBackup(ctx, email)
        if (downloadedJson != null) {
            val restored = restoreFromBackupJson(downloadedJson)
            Pair(restored, result)
        } else {
            Pair(false, result)
        }
    }

    fun restoreFromGoogleDriveBackup(): Boolean {
        val ctx = appContext ?: return false
        val backupFile = File(File(ctx.filesDir, "google_drive_appdata"), "backup_latest.json")
        if (!backupFile.exists()) return false
        return restoreFromBackupJson(backupFile.readText())
    }

    fun updateGoogleDriveAccount(email: String) {
        _syncSettings.update {
            it.copy(
                googleDriveEmail = email.trim(),
                googleDriveConnected = email.isNotBlank()
            )
        }
        persistToLocalDisk()
    }

    fun connectGoogleAccount(name: String, email: String, photoUrl: String?) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()
        val initials = if (cleanName.isNotBlank()) {
            cleanName.split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .map { it.first().uppercaseChar() }
                .joinToString("")
        } else if (cleanEmail.isNotBlank()) {
            cleanEmail.take(1).uppercase()
        } else {
            "U"
        }

        val updatedProfile = _userProfile.value.copy(
            name = if (cleanName.isNotBlank()) cleanName else _userProfile.value.name,
            email = cleanEmail,
            avatarUrl = photoUrl ?: _userProfile.value.avatarUrl,
            avatarInitials = initials
        )
        updateUserProfile(updatedProfile)
        updateGoogleDriveAccount(cleanEmail)
    }

    fun disconnectGoogleAccount() {
        val current = _userProfile.value
        val updatedProfile = current.copy(
            email = "",
            avatarUrl = null,
            avatarInitials = if (current.name.isNotBlank()) {
                current.name.split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString("")
            } else ""
        )
        updateUserProfile(updatedProfile)
        _syncSettings.update {
            it.copy(
                googleDriveEmail = "",
                googleDriveConnected = false
            )
        }
        persistToLocalDisk()
    }

    fun toggleGoogleDrive(connected: Boolean) {
        _syncSettings.update {
            it.copy(googleDriveConnected = connected)
        }
        if (connected) {
            performGoogleDriveBackupNow()
        } else {
            persistToLocalDisk()
        }
    }

    fun getGoogleDriveBackupSizeBytes(): Long {
        val ctx = appContext ?: return 0L
        val backupFile = File(File(ctx.filesDir, "google_drive_appdata"), "backup_latest.json")
        return if (backupFile.exists()) backupFile.length() else 0L
    }

    private val _restoredFromPreviousInstall = MutableStateFlow(false)
    val restoredFromPreviousInstall: StateFlow<Boolean> = _restoredFromPreviousInstall.asStateFlow()

    fun clearRestoredFromPreviousInstallBanner() {
        _restoredFromPreviousInstall.value = false
    }

    fun hasPublicBackup(): Boolean {
        val ctx = appContext ?: return false
        return PersistentBackupManager.hasPublicBackup(ctx)
    }

    fun restorePublicBackup(): Boolean {
        val ctx = appContext ?: return false
        val backup = PersistentBackupManager.tryFindPublicBackup(ctx) ?: return false
        val ok = restoreFromBackupJson(backup)
        if (ok) {
            persistToLocalDisk()
            _restoredFromPreviousInstall.value = true
        }
        return ok
    }

    fun backupToPublicDownloadsNow(): Boolean {
        val ctx = appContext ?: return false
        val payload = exportBackupJson(includeSecrets = false)
        return PersistentBackupManager.savePublicBackup(ctx, payload)
    }

    private fun writeFileAtomically(target: File, content: String) {
        val tempFile = File(target.parentFile, "${target.name}.tmp")
        tempFile.writeText(content)
        if (!tempFile.renameTo(target)) {
            target.writeText(content)
            tempFile.delete()
        }
    }

    private fun persistToLocalDisk() {
        val ctx = appContext ?: return

        persistDiskJob?.cancel()
        persistDiskJob = repoScope.launch(Dispatchers.IO) {
            delay(250)
            try {
                val payload = exportBackupJson(includeSecrets = true)
                val file = File(ctx.filesDir, "nutritrack_state.json")
                writeFileAtomically(file, payload)

                if (_syncSettings.value.googleDriveConnected) {
                    val driveDir = File(ctx.filesDir, "google_drive_appdata").apply { mkdirs() }
                    writeFileAtomically(File(driveDir, "backup_latest.json"), payload)
                }

                // Refresh Home Screen Glance widgets with latest calories, macros, and hydration
                NutriTrackWidgetUpdater.updateAllWidgets(ctx)
            } catch (_: Exception) {
            }
        }

        if (_syncSettings.value.googleDriveConnected) {
            val email = _syncSettings.value.googleDriveEmail
            if (email.isNotBlank()) {
                remoteDriveSyncJob?.cancel()
                remoteDriveSyncJob = repoScope.launch(Dispatchers.IO) {
                    delay(6000)
                    try {
                        val payload = exportBackupJson(includeSecrets = true)
                        GoogleDriveSyncManager.uploadBackup(ctx, email, payload)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    private fun loadFromLocalDisk() {
        val ctx = appContext ?: return
        try {
            val file = File(ctx.filesDir, "nutritrack_state.json")
            val raw = if (file.exists() && file.length() > 0) {
                file.readText()
            } else {
                // If internal state is missing (e.g. fresh installation or app was reinstalled),
                // search for public persistent backup in Downloads/NutriTrack!
                val publicBackup = PersistentBackupManager.tryFindPublicBackup(ctx)
                if (publicBackup != null) {
                    file.writeText(publicBackup)
                    _restoredFromPreviousInstall.value = true
                    publicBackup
                } else null
            }

            if (raw != null) {
                restoreFromBackupJson(raw)

                // Ensure default recipes are present in the list
                val currentRecipeNames = _recipes.value.map { it.name.trim().lowercase() }.toSet()
                val missingRecipes = defaultInitialRecipes().filter { it.name.trim().lowercase() !in currentRecipeNames }
                if (missingRecipes.isNotEmpty()) {
                    _recipes.update { it + missingRecipes }
                }

                // Ensure default favorites are present in the list and normalized with complete micronutrients
                val defaultFavs = defaultInitialFavoriteFoods() + defaultInitialRecipes().flatMap { it.ingredients.map { ing -> ing.foodItem } }
                val defaultFavMap = defaultFavs.associateBy { it.id }
                val defaultFavByName = defaultFavs.associateBy { it.name.trim().lowercase() }
                val defaultFavByBarcode = defaultFavs.filter { !it.barcode.isNullOrBlank() }.associateBy { it.barcode!! }
                val defaultFavByBaseName = defaultFavs.associateBy {
                    it.name.replace(Regex("""\s*\([^)]*\)"""), "").trim().lowercase()
                }

                val findMatchedFood: (FoodItem) -> FoodItem? = { item ->
                    defaultFavMap[item.id]
                        ?: defaultFavByName[item.name.trim().lowercase()]
                        ?: (if (!item.barcode.isNullOrBlank()) defaultFavByBarcode[item.barcode] else null)
                        ?: defaultFavByBaseName[item.name.replace(Regex("""\s*\([^)]*\)"""), "").trim().lowercase()]
                }

                val enrichFood: (FoodItem) -> FoodItem = { item ->
                    val matched = findMatchedFood(item)
                    if (matched != null) {
                        val hasItemMicros = item.micros.potassiumMg > 0.0 || item.micros.calciumMg > 0.0 ||
                                item.micros.ironMg > 0.0 || item.micros.magnesiumMg > 0.0 ||
                                item.micros.zincMg > 0.0 || item.micros.vitaminCMg > 0.0 ||
                                item.micros.vitaminDMcg > 0.0 || item.micros.vitaminB12Mcg > 0.0
                        val targetMicros = if (!hasItemMicros) {
                            val scaledMatched = if (matched.servingWeightGrams > 0.0 && item.servingWeightGrams > 0.0 &&
                                kotlin.math.abs(matched.servingWeightGrams - item.servingWeightGrams) > 0.5) {
                                matched.micros.scale(item.servingWeightGrams / matched.servingWeightGrams)
                            } else {
                                matched.micros
                            }
                            if (scaledMatched.fiberGrams == 0.0 && item.micros.fiberGrams > 0.0) {
                                scaledMatched.copy(fiberGrams = item.micros.fiberGrams)
                            } else {
                                scaledMatched
                            }
                        } else {
                            item.micros
                        }
                        (item.copy(
                            barcode = item.barcode ?: matched.barcode,
                            brandOrSource = if (item.brandOrSource.isBlank()) matched.brandOrSource else item.brandOrSource,
                            category = if (item.category.isBlank() || item.category == "General") matched.category else item.category,
                            nutriScore = item.nutriScore ?: matched.nutriScore,
                            imageUrl = item.imageUrl ?: matched.imageUrl,
                            micros = targetMicros
                        )).withNormalizedPortion()
                    } else {
                        item.withNormalizedPortion()
                    }
                }

                _favoriteFoods.update { list ->
                    list.map { enrichFood(it) }
                }
                _customFoods.update { list ->
                    list.map { enrichFood(it) }
                }

                _recipes.update { recipeList ->
                    recipeList.map { recipe ->
                        val updatedIngredients = recipe.ingredients.map { ing ->
                            ing.copy(foodItem = enrichFood(ing.foodItem))
                        }
                        recipe.copy(ingredients = updatedIngredients)
                    }
                }

                _loggedMeals.update { list ->
                    list.map { meal ->
                        val food = meal.foodItem
                        val enriched = if (food.id.startsWith("recipe_")) {
                            val recipeId = food.id.removePrefix("recipe_")
                            val matchedRecipe = _recipes.value.firstOrNull {
                                it.id == recipeId || it.name.trim().lowercase() == food.name.trim().lowercase()
                            }
                            matchedRecipe?.toFoodItem() ?: enrichFood(food)
                        } else {
                            enrichFood(food)
                        }
                        meal.copy(
                            foodItem = enriched,
                            subtitle = formatQuantitySubtitle(enriched, meal.portions)
                        )
                    }
                }

                val currentFavNames = _favoriteFoods.value.map { it.name.trim().lowercase() }.toSet()
                val missingFavs = defaultInitialFavoriteFoods().filter { it.name.trim().lowercase() !in currentFavNames }
                if (missingFavs.isNotEmpty()) {
                    _favoriteFoods.update { it + missingFavs }
                    _customFoods.update { (it + missingFavs).distinctBy { item -> item.id } }
                }
                persistToLocalDisk()
            } else {
                _recipes.value = defaultInitialRecipes()
                _favoriteFoods.value = defaultInitialFavoriteFoods()
                _customFoods.value = defaultInitialFavoriteFoods()
                persistToLocalDisk()
            }
        } catch (_: Exception) {
        }
    }

    companion object {
        fun defaultInitialFavoriteFoods(): List<FoodItem> = DefaultEntries.defaultFavoriteFoods

        fun defaultInitialMeals(): List<LoggedMealItem> = emptyList()

        fun defaultInitialRecipes(): List<Recipe> = DefaultEntries.defaultRecipes

        fun defaultInitialShoppingList(): List<ShoppingItem> = emptyList()
    }
}
