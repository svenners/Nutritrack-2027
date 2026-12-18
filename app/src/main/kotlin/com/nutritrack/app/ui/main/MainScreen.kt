package com.nutritrack.app.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation3.runtime.NavKey
import com.nutritrack.app.MainActivity
import com.nutritrack.app.NutriTrackApplication
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.NutriTrackRepository
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.ui.components.NaturalLanguageQuickLogDialog
import com.nutritrack.app.ui.components.RemoteFoodImage
import com.nutritrack.app.ui.screens.DiaryScreen
import com.nutritrack.app.ui.screens.FavoritesScreen
import com.nutritrack.app.ui.screens.MealsTimelineScreen
import com.nutritrack.app.ui.screens.OnboardingScreen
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
    SEARCH("Search", Icons.Default.QrCodeScanner),
    RECIPES("Recipes", Icons.Default.RestaurantMenu),
    SHOPPING("Shopping", Icons.Default.ShoppingCart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onItemClick: (NavKey) -> Unit = {},
    repository: NutriTrackRepository? = null,
    initialAction: String? = null,
    onActionConsumed: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val repo = remember(repository) {
        repository
            ?: (context.applicationContext as? NutriTrackApplication)?.repository
            ?: NutriTrackRepository(context.applicationContext)
    }

    val selectedDate by repo.selectedDate.collectAsState()
    val loggedMeals by repo.loggedMeals.collectAsState()
    val waterByDateMl by repo.waterByDateMl.collectAsState()
    val recipes by repo.recipes.collectAsState()
    val shoppingList by repo.shoppingList.collectAsState()
    val goals by repo.goals.collectAsState()
    val syncSettings by repo.syncSettings.collectAsState()
    val favoriteFoods by repo.favoriteFoods.collectAsState()
    val customFoods by repo.customFoods.collectAsState()
    val userProfile by repo.userProfile.collectAsState()
    val exerciseLogs by repo.exerciseLogs.collectAsState()
    val receipts by repo.receipts.collectAsState()

    var currentTab by rememberSaveable { mutableStateOf(NutriTrackTab.DIARY) }
    var diarySubView by rememberSaveable { mutableIntStateOf(0) } // 0 = Overview, 1 = Meals Timeline
    var searchSubView by rememberSaveable { mutableIntStateOf(0) } // 0 = Search & Scan, 1 = Favourites
    var shoppingSubView by rememberSaveable { mutableIntStateOf(0) } // 0 = Shopping List, 1 = Receipts & Spending
    var launchScannerInSearch by rememberSaveable { mutableStateOf(false) }
    var launchReceiptScanner by rememberSaveable { mutableStateOf(false) }
    var targetMealSlotInSearch by rememberSaveable { mutableStateOf<MealSlot?>(null) }
    var showUserProfileScreen by rememberSaveable { mutableStateOf(false) }
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }
    var showSmartQuickLogDialog by rememberSaveable { mutableStateOf(false) }

    // Handle Android launcher app shortcuts & deep links
    LaunchedEffect(initialAction) {
        when (initialAction) {
            MainActivity.ACTION_SCAN_BARCODE -> {
                launchScannerInSearch = true
                searchSubView = 0
                currentTab = NutriTrackTab.SEARCH
                onActionConsumed()
            }
            MainActivity.ACTION_ADD_WATER -> {
                repo.addWater(250)
                currentTab = NutriTrackTab.DIARY
                diarySubView = 0
                onActionConsumed()
            }
            MainActivity.ACTION_QUICK_LOG -> {
                showSmartQuickLogDialog = true
                onActionConsumed()
            }
            MainActivity.ACTION_SCAN_RECEIPT -> {
                showUserProfileScreen = false
                showSettingsScreen = false
                shoppingSubView = 1
                currentTab = NutriTrackTab.SHOPPING
                launchReceiptScanner = true
                onActionConsumed()
            }
        }
    }

    val currentDateIso = selectedDate.toString()
    val currentDateLabel = repo.formatDateLabel(selectedDate)
    val mealsForDay = remember(loggedMeals, currentDateIso) { loggedMeals.filter { it.dateIso == currentDateIso } }
    val exerciseLogsForDay = remember(exerciseLogs, currentDateIso) { exerciseLogs.filter { it.dateIso == currentDateIso } }
    val waterForDayMl = waterByDateMl[currentDateIso] ?: 0
    val uncheckedShoppingCount = remember(shoppingList) { shoppingList.count { !it.isChecked } }

    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (syncSettings.themeMode) {
        "LIGHT" -> false
        "DARK", "AMOLED" -> true
        else -> syncSettings.darkModeEnabled || systemDark
    }
    val isAmoled = syncSettings.themeMode == "AMOLED"

    val hasExistingUserData = loggedMeals.isNotEmpty() ||
        userProfile.weightHistory.isNotEmpty() ||
        userProfile.name.isNotBlank() ||
        userProfile.email.isNotBlank()
    val shouldShowOnboarding = !syncSettings.onboardingCompleted && !hasExistingUserData

    BackHandler(enabled = showUserProfileScreen) { showUserProfileScreen = false }
    BackHandler(enabled = showSettingsScreen) { showSettingsScreen = false }

    NutriTrackTheme(
        darkTheme = isDarkTheme,
        amoledMode = isAmoled,
        dynamicColor = syncSettings.dynamicColorEnabled,
        useMetricUnits = syncSettings.useMetricUnits
    ) {
        if (shouldShowOnboarding) {
            OnboardingScreen(
                initialGoals = goals,
                onComplete = { name, goalType, isFemale, age, height, weight, targetWeight, activityMult, pPct, cPct, fPct ->
                    if (name.isNotBlank()) {
                        repo.updateUserProfile(
                            userProfile.copy(
                                name = name,
                                goalType = goalType,
                                isFemale = isFemale,
                                ageYears = age,
                                heightCm = height,
                                currentWeightKg = weight,
                                targetWeightKg = targetWeight,
                                activityMultiplier = activityMult
                            )
                        )
                    }
                    val updatedGoals = repo.updateBiometricsAndWeightGoal(
                        heightCm = height,
                        ageYears = age,
                        currentWeightKg = weight,
                        targetWeightKg = targetWeight,
                        activityMultiplier = activityMult,
                        isFemale = isFemale
                    )
                    repo.updateGoals(
                        updatedGoals.copy(
                            proteinRatioPercent = pPct,
                            carbsRatioPercent = cPct,
                            fatRatioPercent = fPct
                        )
                    )
                    repo.completeOnboarding()
                },
                onSkip = { repo.completeOnboarding() }
            )
        } else if (showUserProfileScreen) {
            UserProfileScreen(
                userProfile = userProfile,
                onUpdateProfile = { repo.updateUserProfile(it) },
                onRecordWeight = { weight, source -> repo.recordNewWeight(weight, source) },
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
                onExportJsonString = { repo.exportBackupJson(includeSecrets = false) },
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
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ) {
                            Spacer(modifier = Modifier.padding(top = 12.dp))
                            NutriTrackTab.entries.forEach { tab ->
                                val isSelected = currentTab == tab
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (tab != NutriTrackTab.SEARCH) {
                                            launchScannerInSearch = false
                                            targetMealSlotInSearch = null
                                        }
                                        currentTab = tab
                                    },
                                    icon = {
                                        TabBadgeIcon(tab, uncheckedShoppingCount)
                                    },
                                    label = { Text(tab.title, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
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
                                                    contentDescription = "NutriTrack Logo",
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "NutriTrack",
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
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showSmartQuickLogDialog = true
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "Smart Quick-Log",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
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
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                                )
                            )
                        },
                        bottomBar = {
                            if (!useNavigationRail) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    tonalElevation = 3.dp
                                ) {
                                    NutriTrackTab.entries.forEach { tab ->
                                        val isSelected = currentTab == tab
                                        NavigationBarItem(
                                            selected = isSelected,
                                            onClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                if (tab != NutriTrackTab.SEARCH) {
                                                    launchScannerInSearch = false
                                                    targetMealSlotInSearch = null
                                                }
                                                currentTab = tab
                                            },
                                            icon = { TabBadgeIcon(tab, uncheckedShoppingCount) },
                                            label = {
                                                Text(
                                                    text = tab.title,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        )
                                    }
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

                            Crossfade(
                                targetState = currentTab,
                                animationSpec = tween(220),
                                label = "main_tab_crossfade",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) { tab ->
                                when (tab) {
                                    NutriTrackTab.DIARY -> {
                                        val diaryPagerState = rememberPagerState(
                                            initialPage = diarySubView.coerceIn(0, 1),
                                            pageCount = { 2 }
                                        )
                                        val pagerScope = rememberCoroutineScope()

                                        // Sync swipe gestures -> diarySubView state
                                        LaunchedEffect(diaryPagerState.currentPage) {
                                            if (diarySubView != diaryPagerState.currentPage) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                diarySubView = diaryPagerState.currentPage
                                            }
                                        }
                                        // Sync programmatic diarySubView updates -> pager scroll
                                        LaunchedEffect(diarySubView) {
                                            val target = diarySubView.coerceIn(0, 1)
                                            if (diaryPagerState.currentPage != target && !diaryPagerState.isScrollInProgress) {
                                                diaryPagerState.animateScrollToPage(target)
                                            }
                                        }

                                        Column(modifier = Modifier.fillMaxSize()) {
                                            SegmentedSubTabSwitcher(
                                                options = listOf("Overview", "Meals Timeline"),
                                                selectedIndex = diaryPagerState.currentPage,
                                                onSelect = { target ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    diarySubView = target
                                                    pagerScope.launch {
                                                        diaryPagerState.animateScrollToPage(target)
                                                    }
                                                }
                                            )
                                            HorizontalPager(
                                                state = diaryPagerState,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            ) { page ->
                                                if (page == 0) {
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
                                                            searchSubView = 0
                                                            currentTab = NutriTrackTab.SEARCH
                                                        },
                                                        onNavigateToTimeline = {
                                                            diarySubView = 1
                                                            pagerScope.launch { diaryPagerState.animateScrollToPage(1) }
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
                                                        onSyncHealthConnect = repo::syncHealthConnect,
                                                        waterMl = waterForDayMl,
                                                        waterByDateMl = waterByDateMl,
                                                        onAddWater = repo::addWater,
                                                        fastingStartEpochMs = syncSettings.fastingStartEpochMs,
                                                        fastingTargetHours = syncSettings.fastingTargetHours,
                                                        onStartFast = repo::startFast,
                                                        onEndFast = repo::endFast,
                                                        onChangeFastingHours = repo::setFastingTargetHours,
                                                        weightHistory = userProfile.weightHistory,
                                                        onRestoreMeal = repo::restoreLoggedMeal,
                                                        overviewCards = syncSettings.overviewCards,
                                                        onUpdateOverviewCards = { cfg ->
                                                            repo.updateSyncSettings { it.copy(overviewCards = cfg) }
                                                        }
                                                    )
                                                } else {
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
                                                            searchSubView = 0
                                                            currentTab = NutriTrackTab.SEARCH
                                                        },
                                                        onUpdateFoodPhoto = { foodId, newUrl ->
                                                            repo.updateFoodImage(foodId, newUrl)
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    NutriTrackTab.SEARCH -> {
                                        val searchPagerState = rememberPagerState(
                                            initialPage = searchSubView.coerceIn(0, 1),
                                            pageCount = { 2 }
                                        )
                                        val searchPagerScope = rememberCoroutineScope()

                                        LaunchedEffect(searchPagerState.currentPage) {
                                            if (searchSubView != searchPagerState.currentPage) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                searchSubView = searchPagerState.currentPage
                                            }
                                        }
                                        LaunchedEffect(searchSubView) {
                                            val target = searchSubView.coerceIn(0, 1)
                                            if (searchPagerState.currentPage != target && !searchPagerState.isScrollInProgress) {
                                                searchPagerState.animateScrollToPage(target)
                                            }
                                        }

                                        Column(modifier = Modifier.fillMaxSize()) {
                                            SegmentedSubTabSwitcher(
                                                options = listOf("Search & Scan", "Favourites (${favoriteFoods.size})"),
                                                selectedIndex = searchPagerState.currentPage,
                                                onSelect = { target ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    searchSubView = target
                                                    searchPagerScope.launch {
                                                        searchPagerState.animateScrollToPage(target)
                                                    }
                                                }
                                            )
                                            HorizontalPager(
                                                state = searchPagerState,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            ) { page ->
                                                if (page == 0) {
                                                    val recentFoods = remember(loggedMeals) {
                                                        val twoWeeksAgoIso = java.time.LocalDate.now().minusDays(14).toString()
                                                        loggedMeals
                                                            .filter { it.dateIso >= twoWeeksAgoIso }
                                                            .withIndex()
                                                            .sortedWith(
                                                                compareByDescending<IndexedValue<com.nutritrack.app.data.LoggedMealItem>> { it.value.dateIso }
                                                                    .thenByDescending {
                                                                        it.value.id.removePrefix("log_").substringBefore("_").toLongOrNull() ?: 0L
                                                                    }
                                                                    .thenByDescending { it.index }
                                                            )
                                                            .map { it.value.foodItem }
                                                            .distinctBy { it.id }
                                                    }
                                                    SearchAndScannerScreen(
                                                        initialScannerMode = launchScannerInSearch,
                                                        initialSlot = targetMealSlotInSearch,
                                                        recentFoods = recentFoods,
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
                                                } else {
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
                                                            searchSubView = 0
                                                            searchPagerScope.launch {
                                                                searchPagerState.animateScrollToPage(0)
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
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
                                            onUpdateRecipe = { updated -> repo.updateRecipe(updated) },
                                            onDeleteRecipe = { id -> repo.deleteRecipe(id) },
                                            onDuplicateRecipe = { id, customName -> repo.duplicateRecipe(id, customName) }
                                        )
                                    }

                                    NutriTrackTab.SHOPPING -> {
                                        val shoppingPagerState = rememberPagerState(
                                            initialPage = shoppingSubView.coerceIn(0, 1),
                                            pageCount = { 2 }
                                        )
                                        val shoppingPagerScope = rememberCoroutineScope()

                                        LaunchedEffect(shoppingPagerState.currentPage) {
                                            if (shoppingSubView != shoppingPagerState.currentPage) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                shoppingSubView = shoppingPagerState.currentPage
                                            }
                                        }
                                        LaunchedEffect(shoppingSubView) {
                                            val target = shoppingSubView.coerceIn(0, 1)
                                            if (shoppingPagerState.currentPage != target && !shoppingPagerState.isScrollInProgress) {
                                                shoppingPagerState.animateScrollToPage(target)
                                            }
                                        }

                                        Column(modifier = Modifier.fillMaxSize()) {
                                            SegmentedSubTabSwitcher(
                                                options = listOf("Shopping List", "Receipts (${receipts.size})"),
                                                selectedIndex = shoppingPagerState.currentPage,
                                                onSelect = { target ->
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    shoppingSubView = target
                                                    shoppingPagerScope.launch {
                                                        shoppingPagerState.animateScrollToPage(target)
                                                    }
                                                }
                                            )
                                            HorizontalPager(
                                                state = shoppingPagerState,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxWidth()
                                            ) { page ->
                                                if (page == 0) {
                                                    ShoppingScreen(
                                                        items = shoppingList,
                                                        recipes = recipes,
                                                        onAddItem = { name, qty, cat -> repo.addShoppingItem(name, qty, cat) },
                                                        onUpdateItem = { id, name, qty, cat -> repo.updateShoppingItem(id, name, qty, cat) },
                                                        onToggleItem = { id -> repo.toggleShoppingItem(id) },
                                                        onRemoveItem = { id -> repo.removeShoppingItem(id) },
                                                        onClearChecked = repo::clearCheckedShoppingItems,
                                                        onImportRecipeIngredients = { recipe ->
                                                            repo.addRecipeIngredientsToShoppingList(recipe)
                                                        }
                                                    )
                                                } else {
                                                    com.nutritrack.app.ui.screens.ReceiptTrackingScreen(
                                                        receipts = receipts,
                                                        spreadsheetId = syncSettings.receiptSpreadsheetId,
                                                        webhookUrl = syncSettings.receiptSheetsWebhookUrl,
                                                        driveFolderId = syncSettings.receiptDriveFolderId,
                                                        autoLaunchReceiptScan = launchReceiptScanner,
                                                        onAutoLaunchReceiptScanConsumed = { launchReceiptScanner = false },
                                                        onAddReceipt = { receipt -> repo.addReceipt(receipt) },
                                                        onMarkReceiptSynced = { id, driveUrl -> repo.markReceiptSynced(id, driveUrl) },
                                                        onDeleteReceipt = { id -> repo.deleteReceipt(id) },
                                                        onMergeImportedReceipts = { imported -> repo.mergeImportedReceipts(imported) },
                                                        onUpdateSheetConfig = { newSheetId, newWebhook, newDriveFolderId ->
                                                            repo.updateSyncSettings {
                                                                it.copy(
                                                                    receiptSpreadsheetId = newSheetId,
                                                                    receiptSheetsWebhookUrl = newWebhook,
                                                                    receiptDriveFolderId = newDriveFolderId,
                                                                    receiptWebhookVersion = 2
                                                                )
                                                            }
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
                }
            }

            if (showSmartQuickLogDialog) {
                val combinedCatalog = remember(favoriteFoods, customFoods) {
                    (favoriteFoods + customFoods + PublicFoodDataSource.verifiedCatalog).distinctBy { it.id }
                }
                NaturalLanguageQuickLogDialog(
                    catalog = combinedCatalog,
                    onDismiss = { showSmartQuickLogDialog = false },
                    onLogParsedItems = { items, slot ->
                        items.forEach { (food, portions) ->
                            repo.logFood(food = food, mealSlot = slot, portions = portions)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TabBadgeIcon(tab: NutriTrackTab, uncheckedShoppingCount: Int) {
    if (tab == NutriTrackTab.SHOPPING && uncheckedShoppingCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text("$uncheckedShoppingCount") }
            }
        ) {
            Icon(imageVector = tab.icon, contentDescription = tab.title)
        }
    } else {
        Icon(imageVector = tab.icon, contentDescription = tab.title)
    }
}

@Composable
private fun SegmentedSubTabSwitcher(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            options.forEachIndexed { idx, label ->
                val isSelected = idx == selectedIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelect(idx) },
                    shape = RoundedCornerShape(9.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else androidx.compose.ui.graphics.Color.Transparent,
                    shadowElevation = if (isSelected) 1.dp else 0.dp
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
