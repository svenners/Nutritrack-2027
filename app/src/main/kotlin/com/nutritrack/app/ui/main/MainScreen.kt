package com.nutritrack.app.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.NutriTrackRepository
import com.nutritrack.app.ui.components.RemoteFoodImage
import com.nutritrack.app.ui.screens.DiaryScreen
import com.nutritrack.app.ui.screens.FavoritesScreen
import com.nutritrack.app.ui.screens.MealsTimelineScreen
import com.nutritrack.app.ui.screens.RecipesScreen
import com.nutritrack.app.ui.screens.SearchAndScannerScreen
import com.nutritrack.app.ui.screens.SettingsAndSyncScreen
import com.nutritrack.app.ui.screens.ShoppingScreen
import com.nutritrack.app.ui.screens.UserProfileScreen
import com.nutritrack.app.ui.theme.NutriTrackTheme
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.PrimaryFixedMint

enum class NutriTrackTab(
    val title: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    DIARY("Diary", Icons.Default.CalendarToday),
    TIMELINE("Timeline", Icons.Default.Restaurant),
    FAVORITES("Favourites", Icons.Default.Star),
    SEARCH("Search", Icons.Default.QrCodeScanner),
    RECIPES("Recipes", Icons.Default.RestaurantMenu),
    SHOPPING("Shopping", Icons.Default.ShoppingCart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit = {},
    repository: NutriTrackRepository? = null
) {
    val context = LocalContext.current
    val repo = remember(repository) { repository ?: NutriTrackRepository(context.applicationContext) }

    val selectedDate by repo.selectedDate.collectAsState()
    val loggedMeals by repo.loggedMeals.collectAsState()
    val recipes by repo.recipes.collectAsState()
    val shoppingList by repo.shoppingList.collectAsState()
    val goals by repo.goals.collectAsState()
    val syncSettings by repo.syncSettings.collectAsState()
    val favoriteFoods by repo.favoriteFoods.collectAsState()
    val customFoods by repo.customFoods.collectAsState()
    val userProfile by repo.userProfile.collectAsState()
    val exerciseLogs by repo.exerciseLogs.collectAsState()

    var currentTab by rememberSaveable { mutableStateOf(NutriTrackTab.DIARY) }
    var launchScannerInSearch by rememberSaveable { mutableStateOf(false) }
    var targetMealSlotInSearch by rememberSaveable { mutableStateOf<MealSlot?>(null) }
    var showUserProfileScreen by rememberSaveable { mutableStateOf(false) }
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }

    val currentDateIso = selectedDate.toString()
    val currentDateLabel = repo.formatDateLabel(selectedDate)
    val mealsForDay = loggedMeals.filter { it.dateIso == currentDateIso }
    val exerciseLogsForDay = exerciseLogs.filter { it.dateIso == currentDateIso }
    val uncheckedShoppingCount = shoppingList.count { !it.isChecked }

    BackHandler(enabled = showUserProfileScreen) {
        showUserProfileScreen = false
    }
    BackHandler(enabled = showSettingsScreen) {
        showSettingsScreen = false
    }

    NutriTrackTheme(darkTheme = syncSettings.darkModeEnabled) {
        if (showUserProfileScreen) {
            UserProfileScreen(
                userProfile = userProfile,
                onUpdateProfile = { repo.updateUserProfile(it) },
                onRecordWeight = { weight, source ->
                    repo.recordNewWeight(weight, source)
                },
                onRecordWeightAndMeasurements = { weight, source, bodyFat, measurements ->
                    repo.recordNewWeight(
                        weightKg = weight,
                        source = source,
                        bodyFatPercentage = bodyFat,
                        measurements = measurements
                    )
                },
                onDeleteWeightLog = repo::deleteWeightLog,
                onSyncHealthConnect = repo::syncHealthConnect,
                onConnectGoogle = repo::connectGoogleAccount,
                onDisconnectGoogle = repo::disconnectGoogleAccount,
                onBack = { showUserProfileScreen = false }
            )
        } else if (showSettingsScreen) {
            SettingsAndSyncScreen(
                goals = goals,
                syncSettings = syncSettings,
                userProfile = userProfile,
                customFoods = customFoods,
                favoriteFoods = favoriteFoods,
                onOpenUserProfile = {
                    showSettingsScreen = false
                    showUserProfileScreen = true
                },
                onConnectGoogle = repo::connectGoogleAccount,
                onDisconnectGoogle = repo::disconnectGoogleAccount,
                onUpdateGoals = repo::updateGoals,
                onUpdateSyncSettings = repo::updateSyncSettings,
                onRecordHealthConnectWeight = repo::recordWeightFromHealthConnect,
                onSyncHealthConnect = repo::syncHealthConnect,
                onBackupNow = { repo.performGoogleDriveBackupNow() },
                onRemoteDriveBackup = repo::performGoogleDriveRemoteBackup,
                onRestoreBackup = repo::restoreFromGoogleDriveBackup,
                onRemoteDriveRestore = repo::restoreFromGoogleDriveRemote,
                onExportJsonString = repo::exportBackupJson,
                onImportJsonString = repo::restoreFromBackupJson,
                onClearOfflineCache = repo::clearOfflineSearchCache,
                onDeleteWeightLog = repo::deleteWeightLog,
                onSaveOfflineFood = repo::saveOrUpdateOfflineFood,
                onDeleteOfflineFood = repo::deleteCustomFood,
                onToggleFavorite = repo::toggleFavoriteFood,
                onSaveFavoriteFood = repo::saveOrUpdateFavorite,
                onLogFoodToToday = { food, slot, portions ->
                    repo.logFood(
                        food = food,
                        mealSlot = slot,
                        portions = portions,
                        targetDateIso = java.time.LocalDate.now().toString()
                    )
                },
                onAddToShopping = { food ->
                    repo.addShoppingItem(
                        name = food.name,
                        quantityLabel = food.servingDescription,
                        category = food.category
                    )
                },
                onBack = { showSettingsScreen = false }
            )
        } else {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(32.dp),
                                    shape = RoundedCornerShape(9.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Eco,
                                            contentDescription = "NutriCore Logo",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "NutriCore",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "•",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                                Text(
                                    text = currentTab.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showSettingsScreen = true },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Surface(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { showUserProfileScreen = true },
                                shape = CircleShape,
                                color = PrimaryFixedMint
                            ) {
                                if (!userProfile.avatarUrl.isNullOrBlank()) {
                                    RemoteFoodImage(
                                        url = userProfile.avatarUrl,
                                        fallbackText = userProfile.safeInitials.ifBlank { "ME" },
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else if (userProfile.safeInitials.isNotBlank()) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = userProfile.safeInitials,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = OnPrimaryFixedDark
                                        )
                                    }
                                } else {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Profile",
                                            tint = OnPrimaryFixedDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                        )
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        tonalElevation = 4.dp
                    ) {
                        NutriTrackTab.entries.forEach { tab ->
                            val isSelected = currentTab == tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    if (tab != NutriTrackTab.SEARCH) {
                                        launchScannerInSearch = false
                                        targetMealSlotInSearch = null
                                    }
                                    currentTab = tab
                                },
                                icon = {
                                    if (tab == NutriTrackTab.SHOPPING && uncheckedShoppingCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text("$uncheckedShoppingCount")
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.title
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.title
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.title,
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(innerPadding)
                ) {
                    val restoredFromPreviousInstall by repo.restoredFromPreviousInstall.collectAsState()
                    AnimatedVisibility(
                        visible = restoredFromPreviousInstall,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Data Restored Successfully!",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Restored ${loggedMeals.size} logged meals & ${recipes.size} recipes from your previous installation.",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                                IconButton(onClick = { repo.clearRestoredFromPreviousInstallBanner() }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Dismiss",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        when (currentTab) {
                        NutriTrackTab.DIARY -> {
                            DiaryScreen(
                                dateLabel = currentDateLabel,
                                selectedDate = selectedDate,
                                mealsForDay = mealsForDay,
                                allLoggedMeals = loggedMeals,
                                goals = goals,
                                favoriteFoods = favoriteFoods,
                                recipes = recipes,
                                customFoods = customFoods,
                                onToggleFavorite = { food -> repo.toggleFavoriteFood(food) },
                                onPrevDay = repo::previousDay,
                                onNextDay = repo::nextDay,
                                onSelectDate = repo::selectDate,
                                onQuickAddFood = { food, slot, portions ->
                                    repo.logFood(food = food, mealSlot = slot, portions = portions)
                                },
                                onLogRecipePortion = { recipe, portions, slot ->
                                    repo.logRecipePortion(recipe, portions, slot)
                                },
                                onQuickAddCaloriesMacros = { name, slot, cal, p, c, f ->
                                    repo.quickAddCaloriesAndMacros(name, slot, cal, p, c, f)
                                },
                                onCopyMeals = { items, slot ->
                                    repo.copyMealsToCurrentDate(items, slot)
                                },
                                onUpdateMealQuantity = { logId, newPortions, newSlot ->
                                    repo.updateLoggedMealQuantity(
                                        logId = logId,
                                        portions = newPortions,
                                        newMealSlot = newSlot
                                    )
                                },
                                onRepeatMeal = { meal -> repo.repeatLoggedMeal(meal) },
                                onDeleteMeal = { id -> repo.removeLoggedMeal(id) },
                                onOpenSearch = { scannerMode, slot ->
                                    launchScannerInSearch = scannerMode
                                    targetMealSlotInSearch = slot
                                    currentTab = NutriTrackTab.SEARCH
                                },
                                onNavigateToTimeline = {
                                    currentTab = NutriTrackTab.TIMELINE
                                },
                                onUpdateFoodPhoto = { foodId, newUrl ->
                                    repo.updateFoodImage(foodId, newUrl)
                                },
                                exerciseLogsForDay = exerciseLogsForDay,
                                allExerciseLogs = exerciseLogs,
                                onLogWorkout = { title, type, duration, cal, intensity, notes ->
                                    repo.logExercise(
                                        title = title,
                                        exerciseType = type,
                                        durationMinutes = duration,
                                        caloriesBurned = cal,
                                        intensity = intensity,
                                        dateIso = currentDateIso,
                                        notes = notes
                                    )
                                },
                                onDeleteWorkout = repo::removeExerciseLog,
                                onToggleEatBackCalories = repo::toggleEatBackExerciseCalories,
                                onSyncHealthConnect = repo::syncHealthConnect
                            )
                        }

                        NutriTrackTab.TIMELINE -> {
                            MealsTimelineScreen(
                                dateLabel = currentDateLabel,
                                selectedDate = selectedDate,
                                mealsForDay = mealsForDay,
                                allLoggedMeals = loggedMeals,
                                goals = goals,
                                favoriteFoods = favoriteFoods,
                                recipes = recipes,
                                customFoods = customFoods,
                                onToggleFavorite = { food -> repo.toggleFavoriteFood(food) },
                                onPrevDay = repo::previousDay,
                                onNextDay = repo::nextDay,
                                onSelectDate = repo::selectDate,
                                onQuickAddFood = { food, slot, portions ->
                                    repo.logFood(food = food, mealSlot = slot, portions = portions)
                                },
                                onLogRecipePortion = { recipe, portions, slot ->
                                    repo.logRecipePortion(recipe, portions, slot)
                                },
                                onQuickAddCaloriesMacros = { name, slot, cal, p, c, f ->
                                    repo.quickAddCaloriesAndMacros(name, slot, cal, p, c, f)
                                },
                                onCopyMeals = { items, slot ->
                                    repo.copyMealsToCurrentDate(items, slot)
                                },
                                onUpdateMealQuantity = { logId, newPortions, newSlot ->
                                    repo.updateLoggedMealQuantity(
                                        logId = logId,
                                        portions = newPortions,
                                        newMealSlot = newSlot
                                    )
                                },
                                onRepeatMeal = { meal -> repo.repeatLoggedMeal(meal) },
                                onLogToToday = { meal, portions, slot ->
                                    repo.logMealToToday(item = meal, portions = portions, targetSlot = slot)
                                },
                                onDeleteMeal = { id -> repo.removeLoggedMeal(id) },
                                onOpenSearch = { scannerMode, slot ->
                                    launchScannerInSearch = scannerMode
                                    targetMealSlotInSearch = slot
                                    currentTab = NutriTrackTab.SEARCH
                                },
                                onUpdateFoodPhoto = { foodId, newUrl ->
                                    repo.updateFoodImage(foodId, newUrl)
                                }
                            )
                        }

                        NutriTrackTab.FAVORITES -> {
                            FavoritesScreen(
                                favoriteFoods = favoriteFoods,
                                onToggleFavorite = { food -> repo.toggleFavoriteFood(food) },
                                onCreateFavorite = { food -> repo.createAndAddFavorite(food) },
                                onEditFavorite = { food -> repo.updateFavoriteFood(food) },
                                onLogFood = { food, slot, portions ->
                                    repo.logFood(food = food, mealSlot = slot, portions = portions)
                                },
                                onAddFoodToShoppingList = { food ->
                                    repo.addShoppingItem(
                                        name = food.name,
                                        quantityLabel = food.servingDescription,
                                        category = food.category
                                    )
                                },
                                onUpdateFoodPhoto = { foodId, newUrl ->
                                    repo.updateFoodImage(foodId, newUrl)
                                },
                                onNavigateToSearch = {
                                    targetMealSlotInSearch = null
                                    currentTab = NutriTrackTab.SEARCH
                                }
                            )
                        }

                        NutriTrackTab.SEARCH -> {
                            SearchAndScannerScreen(
                                initialScannerMode = launchScannerInSearch,
                                initialSlot = targetMealSlotInSearch,
                                favoriteFoods = favoriteFoods,
                                customFoods = customFoods,
                                recipes = recipes,
                                onCreateCustomFood = { repo.addCustomFood(it) },
                                onDeleteCustomFood = { repo.deleteCustomFood(it) },
                                onToggleFavorite = { food -> repo.toggleFavoriteFood(food) },
                                onSaveFavorite = { food -> repo.saveOrUpdateFavorite(food) },
                                onLogFood = { food, slot, portions ->
                                    repo.logFood(food = food, mealSlot = slot, portions = portions)
                                },
                                onLogRecipePortion = { recipe, portions, slot ->
                                    repo.logRecipePortion(recipe, portions, slot)
                                },
                                onAddFoodToShoppingList = { food ->
                                    repo.addShoppingItem(
                                        name = food.name,
                                        quantityLabel = food.servingDescription,
                                        category = food.category
                                    )
                                },
                                onUpdateFoodPhoto = { foodId, newUrl ->
                                    repo.updateFoodImage(foodId, newUrl)
                                }
                            )
                        }

                        NutriTrackTab.RECIPES -> {
                            RecipesScreen(
                                recipes = recipes,
                                favoriteFoods = favoriteFoods,
                                onPortionAndLogRecipe = { recipe, portions, slot ->
                                    repo.logRecipePortion(recipe, portions, slot)
                                },
                                onAddRecipeToShoppingList = { recipe ->
                                    repo.addRecipeIngredientsToShoppingList(recipe)
                                },
                                onCreateRecipe = { name, desc, servings, prepMins, ingredients, cookedWeight ->
                                    repo.addRecipe(
                                        name = name,
                                        description = desc,
                                        totalServings = servings,
                                        prepTimeMinutes = prepMins,
                                        ingredients = ingredients,
                                        cookedWeightGrams = cookedWeight
                                    )
                                },
                                onUpdateRecipe = { updated ->
                                    repo.updateRecipe(updated)
                                },
                                onDeleteRecipe = { id -> repo.deleteRecipe(id) },
                                onDuplicateRecipe = { id, customName ->
                                    repo.duplicateRecipe(id, customName)
                                }
                            )
                        }

                        NutriTrackTab.SHOPPING -> {
                            ShoppingScreen(
                                items = shoppingList,
                                recipes = recipes,
                                onAddItem = { name, qty, cat ->
                                    repo.addShoppingItem(name, qty, cat)
                                },
                                onUpdateItem = { id, name, qty, cat ->
                                    repo.updateShoppingItem(id, name, qty, cat)
                                },
                                onToggleItem = { id -> repo.toggleShoppingItem(id) },
                                onRemoveItem = { id -> repo.removeShoppingItem(id) },
                                onClearChecked = repo::clearCheckedShoppingItems,
                                onImportRecipeIngredients = { recipe ->
                                    repo.addRecipeIngredientsToShoppingList(recipe)
                                }
                            )
                        }


                    }
                }
            }
        }
    }
}
}

// Overload preserved for MainScreenTest compatibility
@Composable
fun MainScreen(items: List<String>) {
    Row(modifier = Modifier.fillMaxWidth()) {
        items.forEach {
            Text(text = "Hello $it!")
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}
