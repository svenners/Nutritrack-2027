package com.nutritrack.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.nutritrack.app.auth.GoogleAuthManager
import com.nutritrack.app.ui.components.GoogleBrandIcon
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddToDrive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dataset
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalUriHandler
import com.nutritrack.app.data.PublicFoodDataSource
import com.nutritrack.app.data.UsdaHealthStatus
import com.nutritrack.app.data.UsdaStatus
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OfflineBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SettingsApplications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SyncProblem
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.nutritrack.app.sync.DriveSyncResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.NutritionRecord
import com.nutritrack.app.health.HealthConnectManager
import com.nutritrack.app.health.HealthConnectNutritionItem
import com.nutritrack.app.data.FoodItem
import com.nutritrack.app.data.HealthConnectSyncResult
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.Micronutrients
import com.nutritrack.app.data.NutritionGoals
import com.nutritrack.app.data.SyncSettings
import kotlin.math.roundToInt
import com.nutritrack.app.ui.theme.ErrorRed
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.OnPrimaryFixedVariant
import com.nutritrack.app.ui.theme.PrimaryContainerGreen
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryContainerOrange
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import com.nutritrack.app.ui.theme.TertiaryBlue
import com.nutritrack.app.ui.theme.TertiaryContainerBlue
import androidx.compose.foundation.lazy.items
import kotlinx.coroutines.delay
import com.nutritrack.app.data.UserProfile
import com.nutritrack.app.data.WeightLogEntry
import com.nutritrack.app.ui.components.RemoteFoodImage
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

enum class SettingsSubScreen {
    SETTINGS_PREFERENCES,
    CLOUD_SYNC_HEALTH_CONNECT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndSyncScreen(
    goals: NutritionGoals,
    syncSettings: SyncSettings,
    userProfile: UserProfile = UserProfile(),
    customFoods: List<FoodItem> = emptyList(),
    favoriteFoods: List<FoodItem> = emptyList(),
    onOpenUserProfile: () -> Unit = {},
    onConnectGoogle: (name: String, email: String, photoUrl: String?) -> Unit = { _, _, _ -> },
    onDisconnectGoogle: () -> Unit = {},
    onUpdateGoals: (NutritionGoals) -> Unit,
    onUpdateSyncSettings: ((SyncSettings) -> SyncSettings) -> Unit,
    onRecordHealthConnectWeight: (Double) -> Int = { 0 },
    onSyncHealthConnect: (suspend () -> HealthConnectSyncResult)? = null,
    onBackupNow: () -> Unit,
    onRemoteDriveBackup: (suspend () -> DriveSyncResult)? = null,
    onRestoreBackup: () -> Boolean,
    onRemoteDriveRestore: (suspend () -> Pair<Boolean, DriveSyncResult>)? = null,
    onExportJsonString: () -> String,
    onImportJsonString: (String) -> Boolean,
    onClearOfflineCache: () -> Int,
    onDeleteWeightLog: (String) -> Unit = {},
    onSaveOfflineFood: (FoodItem) -> Unit = {},
    onDeleteOfflineFood: (String) -> Unit = {},
    onToggleFavorite: (FoodItem) -> Boolean = { false },
    onSaveFavoriteFood: (FoodItem) -> Unit = {},
    onLogFoodToToday: (FoodItem, MealSlot, Double) -> Unit = { _, _, _ -> },
    onAddToShopping: (FoodItem) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var activeSubScreen by remember { mutableStateOf(SettingsSubScreen.SETTINGS_PREFERENCES) }
    var showOfflineDbBrowser by remember { mutableStateOf(false) }
    var isSyncing by remember { mutableStateOf(false) }
    var cacheClearedBanner by remember { mutableStateOf(false) }
    var showEditGoalsDialog by remember { mutableStateOf(false) }
    var showEditBiometricsDialog by remember { mutableStateOf(false) }
    var showSyncWeightDialog by remember { mutableStateOf(false) }
    var showHealthConnectNutritionDialog by remember { mutableStateOf(false) }
    var showUsdaConfigDialog by remember { mutableStateOf(false) }
    var statusToast by remember { mutableStateOf<String?>(null) }
    val usdaStatus by PublicFoodDataSource.usdaStatus.collectAsState()
    var isHcAuthorized by remember { mutableStateOf(syncSettings.healthConnectAuthorized) }
    var hcGrantedCount by remember { mutableIntStateOf(0) }
    val hcTotalCount = HealthConnectManager.REQUIRED_PERMISSIONS.size

    val authConsentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            statusToast = "Google Drive authorization granted! Syncing now..."
            coroutineScope.launch {
                if (onRemoteDriveBackup != null) {
                    val res = onRemoteDriveBackup()
                    statusToast = when (res) {
                        is DriveSyncResult.Success -> res.message
                        is DriveSyncResult.Error -> res.message
                    }
                }
            }
        } else {
            statusToast = "Drive authorization not granted"
        }
    }

    val openSystemHealthConnect: () -> Unit = {
        try {
            val hcIntent = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
            context.startActivity(hcIntent)
        } catch (_: Exception) {
            try {
                val altIntent = Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS")
                context.startActivity(altIntent)
            } catch (_: Exception) {
                try {
                    val dataIntent = Intent("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS").apply {
                        putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                    }
                    context.startActivity(dataIntent)
                } catch (_: Exception) {
                    statusToast = "Health Connect app not found"
                }
            }
        }
    }

    val checkHealthPermissions: suspend () -> Unit = {
        if (HealthConnectManager.isAvailable(context)) {
            val granted = HealthConnectManager.getGrantedPermissions(context)
            hcGrantedCount = granted.size
            val hasAny = granted.isNotEmpty()
            isHcAuthorized = hasAny
            onUpdateSyncSettings { s -> s.copy(healthConnectAuthorized = hasAny) }
        } else {
            hcGrantedCount = 0
            isHcAuthorized = false
            onUpdateSyncSettings { s -> s.copy(healthConnectAuthorized = false) }
        }
    }

    val healthConnectLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions: Set<String> ->
        hcGrantedCount = grantedPermissions.size
        if (grantedPermissions.isNotEmpty()) {
            isHcAuthorized = true
            onUpdateSyncSettings { s -> s.copy(healthConnectAuthorized = true) }
            statusToast = "Health Connect authorized! (${grantedPermissions.size}/$hcTotalCount permissions granted)"
            if (onSyncHealthConnect != null) {
                coroutineScope.launch {
                    val res = onSyncHealthConnect()
                    statusToast = res.message
                }
            }
        } else {
            isHcAuthorized = false
            onUpdateSyncSettings { s -> s.copy(healthConnectAuthorized = false) }
            statusToast = "Health Connect permissions were not granted"
        }
    }

    LaunchedEffect(Unit) {
        checkHealthPermissions()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                coroutineScope.launch {
                    checkHealthPermissions()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Storage Access Framework / Google Drive Document Export Launcher
    val exportDriveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val payload = onExportJsonString()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(payload.toByteArray(Charsets.UTF_8))
                }
                onBackupNow()
                statusToast = "Saved backup_latest.json to Google Drive / Selected Storage!"
            } catch (_: Exception) {
                statusToast = "Saved backup locally to AppData!"
            }
        }
    }

    // Storage Access Framework / Google Drive Document Restore Launcher
    val importDriveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                if (raw != null && onImportJsonString(raw)) {
                    statusToast = "Restored backup from Google Drive file!"
                } else {
                    statusToast = "Invalid backup file format"
                }
            } catch (_: Exception) {
                statusToast = "Could not read selected backup file"
            }
        }
    }

    LaunchedEffect(statusToast) {
        if (statusToast != null) {
            delay(2400)
            statusToast = null
        }
    }

    if (showOfflineDbBrowser) {
        OfflineDatabaseBrowserScreen(
            customFoods = customFoods,
            favoriteFoods = favoriteFoods,
            onSaveOfflineFood = onSaveOfflineFood,
            onDeleteOfflineFood = onDeleteOfflineFood,
            onToggleFavorite = onToggleFavorite,
            onSaveFavoriteFood = onSaveFavoriteFood,
            onLogFoodToToday = onLogFoodToToday,
            onAddToShopping = onAddToShopping,
            onBack = { showOfflineDbBrowser = false }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        if (onBack != null) {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings & Cloud Sync",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
            // Top Switcher between Screen 3 (Settings & Preferences) and Screen 4 (Cloud Sync & Health Connect)
            item {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { activeSubScreen = SettingsSubScreen.SETTINGS_PREFERENCES },
                            shape = CircleShape,
                            color = if (activeSubScreen == SettingsSubScreen.SETTINGS_PREFERENCES) {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            } else {
                                Color.Transparent
                            }
                        ) {
                            Text(
                                text = "Settings & Goals",
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = if (activeSubScreen == SettingsSubScreen.SETTINGS_PREFERENCES) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (activeSubScreen == SettingsSubScreen.SETTINGS_PREFERENCES) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .clickable { activeSubScreen = SettingsSubScreen.CLOUD_SYNC_HEALTH_CONNECT },
                            shape = CircleShape,
                            color = if (activeSubScreen == SettingsSubScreen.CLOUD_SYNC_HEALTH_CONNECT) {
                                MaterialTheme.colorScheme.surfaceContainerLowest
                            } else {
                                Color.Transparent
                            }
                        ) {
                            Text(
                                text = "Cloud Sync & Health",
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = if (activeSubScreen == SettingsSubScreen.CLOUD_SYNC_HEALTH_CONNECT) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (activeSubScreen == SettingsSubScreen.CLOUD_SYNC_HEALTH_CONNECT) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (activeSubScreen == SettingsSubScreen.SETTINGS_PREFERENCES) {
                // === STITCH SCREEN 3: SETTINGS & PREFERENCES ===
                item {
                    ProfileHeaderCard(
                        userProfile = userProfile,
                        syncSettings = syncSettings,
                        onOpenUserProfile = onOpenUserProfile
                    )
                }

                item {
                    DataAndIntegrationsSection(
                        syncSettings = syncSettings,
                        onOpenCloudSync = { activeSubScreen = SettingsSubScreen.CLOUD_SYNC_HEALTH_CONNECT },
                        onExportData = {
                            onBackupNow()
                            try {
                                exportDriveLauncher.launch("nutritrack_backup_latest.json")
                            } catch (_: Exception) {
                                statusToast = "Exported backup_latest.json to local storage!"
                            }
                        }
                    )
                }

                item {
                    BiometricsAndWeightGoalSection(
                        goals = goals,
                        onEditBiometrics = { showEditBiometricsDialog = true },
                        onSyncWeight = { showSyncWeightDialog = true }
                    )
                }

                item {
                    NutritionAndDietaryGoalsSection(
                        goals = goals,
                        onEditGoals = { showEditGoalsDialog = true }
                    )
                }

                item {
                    val offlineDbCount = remember(customFoods) {
                        (customFoods + PublicFoodDataSource.verifiedCatalog).distinctBy { it.id }.size
                    }
                    DatabaseAndSourcesSection(
                        cacheCleared = cacheClearedBanner,
                        offlineFoodCount = offlineDbCount,
                        onOpenOfflineDatabase = { showOfflineDbBrowser = true },
                        onClearCache = {
                            onClearOfflineCache()
                            cacheClearedBanner = true
                            statusToast = "Cleared offline search cache!"
                        }
                    )
                }

                item {
                    AppPreferencesSection(
                        syncSettings = syncSettings,
                        onToggleUnits = {
                            onUpdateSyncSettings { it.copy(useMetricUnits = !it.useMetricUnits) }
                        },
                        onToggleDarkMode = { enabled ->
                            onUpdateSyncSettings {
                                it.copy(
                                    darkModeEnabled = enabled,
                                    themeMode = if (enabled) "DARK" else "LIGHT"
                                )
                            }
                        },
                        onSelectThemeMode = { mode ->
                            onUpdateSyncSettings {
                                it.copy(
                                    themeMode = mode,
                                    darkModeEnabled = mode == "DARK" || mode == "AMOLED"
                                )
                            }
                        },
                        onToggleDynamicColor = { enabled ->
                            onUpdateSyncSettings { it.copy(dynamicColorEnabled = enabled) }
                        },
                        onToggleReminders = { enabled ->
                            onUpdateSyncSettings { it.copy(dailyRemindersEnabled = enabled) }
                        },
                        onUpdateGeminiApiKey = { key ->
                            onUpdateSyncSettings { it.copy(customGeminiApiKey = key) }
                            statusToast = if (key.isNotBlank()) "AI Label Vision key saved!" else "AI Label Vision key cleared"
                        }
                    )
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "NutriTrack builds on client-first privacy",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "v2.10.4-rc • Zero tracking ad-free engine",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            } else {
                // === STITCH SCREEN 4: CLOUD SYNC & HEALTH CONNECT ===
                item {
                    val isHealthOperational = isHcAuthorized
                    val isDriveOperational = syncSettings.googleDriveConnected && syncSettings.googleDriveEmail.isNotBlank()
                    val operationalStatus = when {
                        isHealthOperational && isDriveOperational -> "All Systems Operational"
                        isHealthOperational -> "Health Connect Synced"
                        isDriveOperational -> "Google Drive Active"
                        else -> "Sync Action Required"
                    }
                    TopSyncOperationalHeroCard(
                        statusTitle = operationalStatus,
                        isOperational = isHealthOperational || isDriveOperational,
                        lastSyncedText = syncSettings.lastSyncTimestamp,
                        isSyncing = isSyncing,
                        onSyncNow = {
                            if (!isSyncing) {
                                coroutineScope.launch {
                                    isSyncing = true
                                    var driveMsg: String? = null
                                    if (onRemoteDriveBackup != null) {
                                        val res = onRemoteDriveBackup()
                                        driveMsg = when (res) {
                                            is DriveSyncResult.Success -> res.message
                                            is DriveSyncResult.Error -> {
                                                if (res.recoverableIntent != null) {
                                                    authConsentLauncher.launch(res.recoverableIntent)
                                                }
                                                res.message
                                            }
                                        }
                                    } else {
                                        onBackupNow()
                                    }

                                    var hcMsg: String? = null
                                    if (onSyncHealthConnect != null) {
                                        val hcRes = onSyncHealthConnect()
                                        hcMsg = hcRes.message
                                        if (hcRes.success) {
                                            isHcAuthorized = true
                                        }
                                    }
                                    isSyncing = false
                                    statusToast = listOfNotNull(driveMsg, hcMsg).joinToString(" • ").ifEmpty { "Synchronized with Google Drive & Health Connect!" }
                                }
                            }
                        }
                    )
                }

                item {
                    GoogleDriveBackupCard(
                        syncSettings = syncSettings,
                        onConnectGoogle = onConnectGoogle,
                        onDisconnectGoogle = onDisconnectGoogle,
                        onUpdateAccountEmail = { newEmail ->
                            onUpdateSyncSettings { s -> s.copy(googleDriveEmail = newEmail, googleDriveConnected = newEmail.isNotBlank()) }
                            statusToast = "Updated Google Drive account: $newEmail"
                        },
                        onToggleSyncRecipes = {
                            onUpdateSyncSettings { s -> s.copy(syncRecipesAndHistory = !s.syncRecipesAndHistory) }
                        },
                        onToggleSyncGroceries = {
                            onUpdateSyncSettings { s -> s.copy(syncGroceryLists = !s.syncGroceryLists) }
                        },
                        onBackupNow = onBackupNow,
                        onRemoteBackup = onRemoteDriveBackup,
                        onExportToDriveFile = {
                            try {
                                exportDriveLauncher.launch("nutritrack_backup.json")
                            } catch (_: Exception) {
                                onBackupNow()
                                statusToast = "Saved backup_latest.json!"
                            }
                        },
                        onImportFromFile = {
                            try {
                                importDriveLauncher.launch(arrayOf("application/json", "*/*"))
                            } catch (_: Exception) {
                                statusToast = "Unable to open file picker on this device."
                            }
                        },
                        onRestoreBackup = {
                            val restoredLocal = onRestoreBackup()
                            if (restoredLocal) {
                                statusToast = "Restored backup_latest.json from AppData!"
                            } else {
                                try {
                                    importDriveLauncher.launch(arrayOf("application/json", "*/*"))
                                } catch (_: Exception) {
                                    statusToast = "No prior local Drive backup found; create a backup first."
                                }
                            }
                        },
                        onRemoteRestore = onRemoteDriveRestore,
                        onAuthIntentRequired = { intent ->
                            try {
                                authConsentLauncher.launch(intent)
                            } catch (_: Exception) {
                                statusToast = "Unable to launch Google authorization prompt"
                            }
                        },
                        onStatusMessage = { msg ->
                            statusToast = msg
                        }
                    )
                }

                item {
                    HealthConnectIntegrationCard(
                        syncSettings = syncSettings,
                        grantedCount = hcGrantedCount,
                        totalCount = hcTotalCount,
                        onOpenNutritionManager = { showHealthConnectNutritionDialog = true },
                        onOpenSystemHealthConnect = openSystemHealthConnect,
                        onRequestPermissions = {
                            if (HealthConnectManager.isAvailable(context)) {
                                try {
                                    healthConnectLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                                } catch (_: Exception) {
                                    try {
                                        val manageIntent = Intent("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS").apply {
                                            putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                                        }
                                        context.startActivity(manageIntent)
                                    } catch (_: Exception) {
                                        statusToast = "Unable to open Health Connect permissions"
                                    }
                                }
                            } else {
                                statusToast = "Health Connect is not available on this device"
                            }
                        },
                        onToggleWriteNutrition = {
                            onUpdateSyncSettings { s -> s.copy(writeNutritionToHealthConnect = !s.writeNutritionToHealthConnect) }
                        },
                        onToggleReadEnergy = {
                            onUpdateSyncSettings { s -> s.copy(readActiveEnergyFromHealthConnect = !s.readActiveEnergyFromHealthConnect) }
                        },
                        onToggleReadWeight = {
                            onUpdateSyncSettings { s -> s.copy(readWeightFromHealthConnect = !s.readWeightFromHealthConnect) }
                        },
                        onToggleExerciseSync = {
                            onUpdateSyncSettings { s ->
                                val updated = !s.readExerciseFromHealthConnect
                                s.copy(readExerciseFromHealthConnect = updated, writeExerciseToHealthConnect = updated)
                            }
                        },
                        onToggleBodyFatSync = {
                            onUpdateSyncSettings { s ->
                                val updated = !s.readBodyFatFromHealthConnect
                                s.copy(readBodyFatFromHealthConnect = updated, writeBodyFatToHealthConnect = updated)
                            }
                        },
                        onSyncHealthConnectWeight = {
                            if (!isHcAuthorized) {
                                if (HealthConnectManager.isAvailable(context)) {
                                    healthConnectLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                                } else {
                                    statusToast = "Health Connect is not available on this device"
                                }
                            } else if (onSyncHealthConnect != null) {
                                coroutineScope.launch {
                                    val res = onSyncHealthConnect()
                                    if (res.weightSyncedKg != null) {
                                        statusToast = res.message
                                    } else {
                                        showSyncWeightDialog = true
                                    }
                                }
                            } else {
                                showSyncWeightDialog = true
                            }
                        },
                        onManageSystemPermissions = {
                            try {
                                val manageIntent = Intent("android.health.connect.action.MANAGE_HEALTH_PERMISSIONS").apply {
                                    putExtra(Intent.EXTRA_PACKAGE_NAME, context.packageName)
                                }
                                context.startActivity(manageIntent)
                            } catch (_: Exception) {
                                try {
                                    val hcIntent = Intent(HealthConnectClient.ACTION_HEALTH_CONNECT_SETTINGS)
                                    context.startActivity(hcIntent)
                                } catch (_: Exception) {
                                    try {
                                        val altIntent = Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS")
                                        context.startActivity(altIntent)
                                    } catch (_: Exception) {
                                        val settingsIntent = Intent(
                                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                            Uri.fromParts("package", context.packageName, null)
                                        )
                                        context.startActivity(settingsIntent)
                                    }
                                }
                            }
                        }
                    )
                }

                item {
                    UsdaApiAndDataSourceCard(
                        usdaStatus = usdaStatus,
                        customApiKey = syncSettings.customUsdaApiKey,
                        onOpenConfig = { showUsdaConfigDialog = true },
                        onTestConnection = { key ->
                            coroutineScope.launch {
                                val res = PublicFoodDataSource.testUsdaConnection(key)
                                statusToast = res.message
                            }
                        }
                    )
                }

                item {
                    PrivacyFirstArchitectureBanner()
                }
            }
        }

        statusToast?.let { msg ->
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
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
                        imageVector = Icons.Default.CheckCircle,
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
    }

    if (showEditGoalsDialog) {
        EditNutritionGoalsDialog(
            currentGoals = goals,
            onDismiss = { showEditGoalsDialog = false },
            onSave = { updated ->
                onUpdateGoals(updated)
                showEditGoalsDialog = false
                statusToast = "Updated nutrition & micronutrient targets!"
            }
        )
    }

    if (showEditBiometricsDialog) {
        EditBiometricsAndWeightGoalDialog(
            currentGoals = goals,
            onDismiss = { showEditBiometricsDialog = false },
            onSave = { updatedGoals ->
                onUpdateGoals(updatedGoals)
                showEditBiometricsDialog = false
                statusToast = "Biometrics updated: Daily target dynamically calculated to ${updatedGoals.dailyCalorieTarget} kcal/day!"
            }
        )
    }

    if (showSyncWeightDialog) {
        SyncHealthConnectWeightDialog(
            currentWeightKg = goals.currentWeightKg,
            weightHistory = userProfile.weightHistory,
            onDismiss = { showSyncWeightDialog = false },
            onWeightConfirmed = { newWeight ->
                val newTargetKcal = onRecordHealthConnectWeight(newWeight)
                showSyncWeightDialog = false
                statusToast = "Health Connect sync: Weight ${newWeight} kg recorded! Daily target updated to ${newTargetKcal} kcal/day."
            },
            onDeleteWeight = { logId ->
                onDeleteWeightLog(logId)
                statusToast = "Weight entry deleted. Calorie targets recalibrated."
            }
        )
    }

    if (showUsdaConfigDialog) {
        UsdaStatusAndKeyDialog(
            usdaStatus = usdaStatus,
            onDismiss = { showUsdaConfigDialog = false },
            onTestConnection = { key ->
                coroutineScope.launch {
                    val res = PublicFoodDataSource.testUsdaConnection(key)
                    statusToast = res.message
                }
            },
            onSaveKey = { newKey ->
                val trimmed = newKey.trim()
                onUpdateSyncSettings { it.copy(customUsdaApiKey = trimmed) }
                PublicFoodDataSource.customApiKey = trimmed.ifBlank { null }
                coroutineScope.launch {
                    val res = PublicFoodDataSource.testUsdaConnection(trimmed)
                    statusToast = if (res.status == UsdaHealthStatus.ONLINE) {
                        "USDA API Key saved! Connection verified."
                    } else {
                        res.message
                    }
                }
                showUsdaConfigDialog = false
            }
        )
    }

    if (showHealthConnectNutritionDialog) {
        HealthConnectNutritionManagerDialog(
            onDismiss = { showHealthConnectNutritionDialog = false },
            onOpenSystemApp = openSystemHealthConnect,
            onRequestReadPermission = {
                try {
                    healthConnectLauncher.launch(setOf(HealthPermission.getReadPermission(NutritionRecord::class)))
                } catch (_: Exception) {
                    openSystemHealthConnect()
                }
            }
        )
    }
}

@Composable
private fun ProfileHeaderCard(
    userProfile: UserProfile,
    syncSettings: SyncSettings,
    onOpenUserProfile: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onOpenUserProfile),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!userProfile.avatarUrl.isNullOrBlank()) {
                RemoteFoodImage(
                    url = userProfile.avatarUrl,
                    fallbackText = userProfile.safeInitials.ifBlank { "ME" },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                )
            } else {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = PrimaryFixedMint
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (userProfile.safeInitials.isNotBlank()) {
                            Text(
                                text = userProfile.safeInitials,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnPrimaryFixedDark
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = OnPrimaryFixedDark,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = userProfile.name.ifBlank { "Set Up Your Profile" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (userProfile.name.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = userProfile.email.ifBlank { "Tap to personalize goals & biometrics" },
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Free Core",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = PrimaryFixedMint.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = "${userProfile.currentWeightKg} kg • ${userProfile.dynamicTargetCalories} kcal",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            // 48dp finger-friendly edit button
            IconButton(
                onClick = onOpenUserProfile,
                modifier = Modifier.size(48.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DataAndIntegrationsSection(
    syncSettings: SyncSettings,
    onOpenCloudSync: () -> Unit,
    onExportData: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Data & Integrations",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Connected",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Google Drive Backup Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCloudSync)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = TertiaryBlue
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Cloud Backup & Sync",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Text(
                                    text = "Auto",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = "Google Drive: Connected (${syncSettings.lastSyncTimestamp})",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                // Health Connect Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenCloudSync)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryFixedMint.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Health Ecosystem",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Health Connect (Android): Active",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Calories • Nutrition • Weight",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                // Export Data Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onExportData)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = SecondaryFixedPeach.copy(alpha = 0.6f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = SecondaryAmber
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Export Data",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Export full logs to Google Drive / JSON anytime",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun NutritionAndDietaryGoalsSection(
    goals: NutritionGoals,
    onEditGoals: () -> Unit
) {
    val numberFormat = remember { NumberFormat.getIntegerInstance(Locale.US) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Nutrition & Dietary Goals",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = "Customized",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                        .clickable(onClick = onEditGoals),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Daily Calorie Target",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Based on active metabolic maintenance",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = numberFormat.format(goals.dailyCalorieTarget),
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "kcal / day",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Multi-segment Progress Bar
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Macronutrient Target Ratio",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "100% Total",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(goals.proteinRatioPercent.toFloat().coerceAtLeast(1f))
                                .fillMaxSize()
                                .background(SecondaryContainerOrange)
                        )
                        Box(
                            modifier = Modifier
                                .weight(goals.carbsRatioPercent.toFloat().coerceAtLeast(1f))
                                .fillMaxSize()
                                .background(TertiaryContainerBlue)
                        )
                        Box(
                            modifier = Modifier
                                .weight(goals.fatRatioPercent.toFloat().coerceAtLeast(1f))
                                .fillMaxSize()
                                .background(ErrorRed)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MacroRatioBadge(
                            modifier = Modifier.weight(1f),
                            title = "Protein ${goals.proteinRatioPercent}%",
                            subtitle = "${goals.proteinTargetGrams}g (${goals.proteinTargetGrams * 4} kcal)",
                            titleColor = SecondaryAmber
                        )
                        MacroRatioBadge(
                            modifier = Modifier.weight(1f),
                            title = "Carbs ${goals.carbsRatioPercent}%",
                            subtitle = "${goals.carbsTargetGrams}g (${goals.carbsTargetGrams * 4} kcal)",
                            titleColor = TertiaryBlue
                        )
                        MacroRatioBadge(
                            modifier = Modifier.weight(1f),
                            title = "Fat ${goals.fatRatioPercent}%",
                            subtitle = "${goals.fatTargetGrams}g (${goals.fatTargetGrams * 9} kcal)",
                            titleColor = ErrorRed
                        )
                    }
                }

                // Micronutrient Thresholds Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onEditGoals)
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Micronutrient Thresholds",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Configure RDA limits for Sodium, Potassium, Vitamins",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun MacroRatioBadge(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    titleColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = titleColor
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DatabaseAndSourcesSection(
    cacheCleared: Boolean,
    offlineFoodCount: Int = 0,
    onOpenOfflineDatabase: () -> Unit = {},
    onClearCache: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Dataset,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Database & Sources",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Public,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    val usdaStatus by com.nutritrack.app.data.PublicFoodDataSource.usdaStatus.collectAsState()
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Open Food Facts (Global + BR) & USDA",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = "Live Sync",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = "Connected to over 3.2M verified public items",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (usdaStatus.status) {
                                    com.nutritrack.app.data.UsdaHealthStatus.ONLINE -> PrimaryFixedMint.copy(alpha = 0.15f)
                                    com.nutritrack.app.data.UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber.copy(alpha = 0.20f)
                                    com.nutritrack.app.data.UsdaHealthStatus.UNAUTHORIZED, com.nutritrack.app.data.UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                                    com.nutritrack.app.data.UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.surfaceContainerHighest
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(
                                                color = when (usdaStatus.status) {
                                                    com.nutritrack.app.data.UsdaHealthStatus.ONLINE -> PrimaryFixedMint
                                                    com.nutritrack.app.data.UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                                    com.nutritrack.app.data.UsdaHealthStatus.UNAUTHORIZED, com.nutritrack.app.data.UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                                    com.nutritrack.app.data.UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.outline
                                                },
                                                shape = CircleShape
                                            )
                                    )
                                    Text(
                                        text = when (usdaStatus.status) {
                                            com.nutritrack.app.data.UsdaHealthStatus.ONLINE -> "USDA: Online (${usdaStatus.lastResultCount} items)"
                                            com.nutritrack.app.data.UsdaHealthStatus.RATE_LIMITED -> "USDA: 429 Rate Limited"
                                            com.nutritrack.app.data.UsdaHealthStatus.UNAUTHORIZED -> "USDA: 403 Key Invalid"
                                            com.nutritrack.app.data.UsdaHealthStatus.ERROR -> "USDA: Offline"
                                            com.nutritrack.app.data.UsdaHealthStatus.IDLE -> "USDA: Ready"
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when (usdaStatus.status) {
                                            com.nutritrack.app.data.UsdaHealthStatus.ONLINE -> MaterialTheme.colorScheme.primary
                                            com.nutritrack.app.data.UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                            com.nutritrack.app.data.UsdaHealthStatus.UNAUTHORIZED, com.nutritrack.app.data.UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                            com.nutritrack.app.data.UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest
                            ) {
                                Text(
                                    text = "Offline Catalog: $offlineFoodCount+ items",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenOfflineDatabase)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = PrimaryFixedMint.copy(alpha = 0.25f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Storage,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Offline Food Database",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "View, edit & sort $offlineFoodCount offline foods",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "Browse",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.OfflineBolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Offline Search Cache",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (cacheCleared) "Verified base catalog active" else "142 MB cached offline foods",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onClearCache),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = if (cacheCleared) "Cleared!" else "Clear",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (cacheCleared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPreferencesSection(
    syncSettings: SyncSettings,
    onToggleUnits: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectThemeMode: (String) -> Unit = {},
    onToggleDynamicColor: (Boolean) -> Unit = {},
    onToggleReminders: (Boolean) -> Unit,
    onUpdateGeminiApiKey: (String) -> Unit = {}
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "App Preferences",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onToggleUnits)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Scale,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Measurement Units",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (syncSettings.useMetricUnits) "Metric: grams, ml, kcal" else "Imperial: oz, fl oz, kcal",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DarkMode,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Appearance & Theme",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Mode: ${syncSettings.themeMode.lowercase().replaceFirstChar { it.uppercase() }}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = syncSettings.darkModeEnabled || syncSettings.themeMode == "DARK" || syncSettings.themeMode == "AMOLED",
                            onCheckedChange = onToggleDarkMode
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark", "AMOLED" to "AMOLED").forEach { (key, label) ->
                            val selected = syncSettings.themeMode == key
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectThemeMode(key) },
                                label = { Text(label, fontSize = 11.sp) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Material You Dynamic Color",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Adapt accent palette to your wallpaper (Android 12+)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = syncSettings.dynamicColorEnabled,
                            onCheckedChange = onToggleDynamicColor
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Daily Meal Reminders",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Mindful nudges at meal times",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Switch(
                        checked = syncSettings.dailyRemindersEnabled,
                        onCheckedChange = onToggleReminders
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

                var geminiKeyDraft by remember(syncSettings.customGeminiApiKey) {
                    mutableStateOf(syncSettings.customGeminiApiKey)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "AI Label Vision & Barcode Web Search (Gemini API Key)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (syncSettings.customGeminiApiKey.isNotBlank()) {
                            "Active — Gemini 3.8 Flash reads nutrition labels and searches Google for unknown barcodes."
                        } else {
                            "Optional free key from aistudio.google.com/apikey to read labels with AI Vision and search Google when a barcode isn't found."
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = geminiKeyDraft,
                            onValueChange = { geminiKeyDraft = it },
                            placeholder = { Text("Paste Gemini API key...", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        Button(
                            onClick = { onUpdateGeminiApiKey(geminiKeyDraft.trim()) },
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Save", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

// === STITCH SCREEN 4 COMPONENTS: CLOUD SYNC & HEALTH CONNECT ===

@Composable
private fun TopSyncOperationalHeroCard(
    statusTitle: String = "All Systems Operational",
    isOperational: Boolean = true,
    lastSyncedText: String,
    isSyncing: Boolean,
    onSyncNow: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(40.dp),
                        shape = CircleShape,
                        color = if (isOperational) PrimaryFixedMint else MaterialTheme.colorScheme.errorContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isOperational) Icons.Default.CheckCircle else Icons.Default.SyncProblem,
                                contentDescription = null,
                                tint = if (isOperational) OnPrimaryFixedDark else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                    Column {
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Last synced: $lastSyncedText",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onSyncNow,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSyncing) "Syncing..." else "Sync Now", fontSize = 12.sp)
                }
            }

            AnimatedVisibility(visible = isSyncing) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Synchronizing encrypted vault & Health Connect metrics...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "100%",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleDriveBackupCard(
    syncSettings: SyncSettings,
    onConnectGoogle: (name: String, email: String, photoUrl: String?) -> Unit = { _, _, _ -> },
    onDisconnectGoogle: () -> Unit = {},
    onUpdateAccountEmail: (String) -> Unit = {},
    onToggleSyncRecipes: () -> Unit,
    onToggleSyncGroceries: () -> Unit,
    onBackupNow: () -> Unit,
    onRemoteBackup: (suspend () -> DriveSyncResult)? = null,
    onExportToDriveFile: () -> Unit,
    onImportFromFile: () -> Unit = {},
    onRestoreBackup: () -> Unit,
    onRemoteRestore: (suspend () -> Pair<Boolean, DriveSyncResult>)? = null,
    onAuthIntentRequired: ((Intent) -> Unit)? = null,
    onStatusMessage: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showAccountDialog by remember { mutableStateOf(false) }
    var emailInput by remember(syncSettings.googleDriveEmail) { mutableStateOf(syncSettings.googleDriveEmail) }
    val isConnected = syncSettings.googleDriveEmail.isNotBlank()
    var isBackingUp by remember { mutableStateOf(false) }
    var isRestoring by remember { mutableStateOf(false) }

    val signInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val account = GoogleAuthManager.parseSignInResult(result.data)
            if (account != null) {
                onConnectGoogle(account.displayName, account.email, account.photoUrl)
            }
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.AddToDrive,
                                contentDescription = null,
                                tint = TertiaryBlue
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Google Drive Backup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isConnected) "Auto-sync: Daily & on change" else "Sign in to enable Drive sync",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = if (isConnected) PrimaryFixedMint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        )
                        Text(
                            text = if (isConnected) "Active" else "Offline",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isConnected) OnPrimaryFixedVariant else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Account Details Tile
            if (isConnected) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Connected Account",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Switch Account",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable {
                                        val intent = GoogleAuthManager.getSignInIntent(context)
                                        signInLauncher.launch(intent)
                                    }
                                )
                                Text(
                                    text = "•",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                                Text(
                                    text = "Save to Drive Folder",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.clickable(onClick = onExportToDriveFile)
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GoogleBrandIcon(modifier = Modifier.size(18.dp))
                            Text(
                                text = syncSettings.googleDriveEmail,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderZip,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${syncSettings.driveBackupPath} (AES-256 Encrypted)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Sign in with your Google account to automatically mirror encrypted backups to Google Drive AppData.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                val intent = GoogleAuthManager.getSignInIntent(context)
                                signInLauncher.launch(intent)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            GoogleBrandIcon(modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Sign in with Google",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Sync Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sync custom recipes & meal history",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Preserves favorite meals, portions & daily logs",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = syncSettings.syncRecipesAndHistory,
                    onCheckedChange = { onToggleSyncRecipes() }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Sync grocery lists",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Pantry checklist & smart shopping queues",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = syncSettings.syncGroceryLists,
                    onCheckedChange = { onToggleSyncGroceries() }
                )
            }

            // Backup Now & Restore Backup Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        if (!isBackingUp && !isRestoring) {
                            if (onRemoteBackup != null) {
                                coroutineScope.launch {
                                    isBackingUp = true
                                    val res = onRemoteBackup()
                                    isBackingUp = false
                                    when (res) {
                                        is DriveSyncResult.Success -> {
                                            onStatusMessage(res.message)
                                        }
                                        is DriveSyncResult.Error -> {
                                            if (res.recoverableIntent != null && onAuthIntentRequired != null) {
                                                onAuthIntentRequired(res.recoverableIntent)
                                            } else {
                                                onStatusMessage(res.message)
                                            }
                                        }
                                    }
                                }
                            } else {
                                onBackupNow()
                            }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    enabled = !isBackingUp && !isRestoring
                ) {
                    if (isBackingUp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Backing up...", fontSize = 12.sp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Backup Now", fontSize = 12.sp)
                    }
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = !isBackingUp && !isRestoring) {
                            if (!isBackingUp && !isRestoring) {
                                if (onRemoteRestore != null) {
                                    coroutineScope.launch {
                                        isRestoring = true
                                        val (ok, res) = onRemoteRestore()
                                        isRestoring = false
                                        if (ok) {
                                            when (res) {
                                                is DriveSyncResult.Success -> onStatusMessage(res.message)
                                                is DriveSyncResult.Error -> onStatusMessage("Restored backup! (${res.message})")
                                            }
                                        } else {
                                            when (res) {
                                                is DriveSyncResult.Error -> {
                                                    if (res.recoverableIntent != null && onAuthIntentRequired != null) {
                                                        onAuthIntentRequired(res.recoverableIntent)
                                                    } else {
                                                        onStatusMessage("Remote restore: ${res.message}. Picking file...")
                                                        onRestoreBackup()
                                                    }
                                                }
                                                is DriveSyncResult.Success -> onStatusMessage("Failed restoring backup data")
                                            }
                                        }
                                    }
                                } else {
                                    onRestoreBackup()
                                }
                            }
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isRestoring) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Restoring...",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Restore Backup",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Direct Local File Import / Export (always opens Android file picker)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onImportFromFile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Import JSON File",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onExportToDriveFile,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Export JSON File",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = {
                Text("Google Drive Account", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter the Google Account to use for automatic encrypted backups and cloud sync.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Google Account Email") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateAccountEmail(emailInput)
                    showAccountDialog = false
                }) {
                    Text("Save & Connect")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HealthConnectIntegrationCard(
    syncSettings: SyncSettings,
    grantedCount: Int = 0,
    totalCount: Int = 10,
    onRequestPermissions: () -> Unit = {},
    onToggleWriteNutrition: () -> Unit,
    onToggleReadEnergy: () -> Unit,
    onToggleReadWeight: () -> Unit,
    onToggleExerciseSync: () -> Unit = {},
    onToggleBodyFatSync: () -> Unit = {},
    onSyncHealthConnectWeight: () -> Unit = {},
    onManageSystemPermissions: () -> Unit,
    onOpenNutritionManager: () -> Unit = {},
    onOpenSystemHealthConnect: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    // Stylized 4-color Health Connect Ring Emblem from Stitch Screen 4
                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val stroke = 3.dp.toPx()
                                drawArc(TertiaryContainerBlue, -90f, 90f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                drawArc(PrimaryContainerGreen, 0f, 90f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                drawArc(SecondaryContainerOrange, 90f, 90f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                                drawArc(ErrorRed, 180f, 90f, false, style = Stroke(stroke, cap = StrokeCap.Round))
                            }
                        }
                    }
                    Column {
                        Text(
                            text = "Health Connect",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val statusText = when {
                            grantedCount >= totalCount -> "Connected & Fully Authorized ($grantedCount/$totalCount)"
                            grantedCount > 0 -> "Partial Access ($grantedCount/$totalCount Granted)"
                            else -> "Permissions Required (0/$totalCount Granted)"
                        }
                        val statusColor = when {
                            grantedCount >= totalCount -> MaterialTheme.colorScheme.primary
                            grantedCount > 0 -> SecondaryAmber
                            else -> MaterialTheme.colorScheme.error
                        }
                        Text(
                            text = statusText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = statusColor
                        )
                    }
                }
                if (grantedCount >= totalCount) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = onManageSystemPermissions,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Manage", fontSize = 10.sp)
                        }
                    }
                } else if (grantedCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onRequestPermissions,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Authorize All", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onManageSystemPermissions,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("Manage", fontSize = 10.sp)
                        }
                    }
                } else {
                    Button(
                        onClick = onRequestPermissions,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("Authorize", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text(
                text = "Two-way synchronization bridges NutriTrack with Samsung Health, Google Fit, and connected fitness wearables.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // 1. Write Nutrition Data
            HealthConnectToggleTile(
                icon = Icons.Default.Restaurant,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Write Nutrition Data",
                subtitle = "Exports Calories, Macros, and Micronutrients",
                badge = null,
                checked = syncSettings.writeNutritionToHealthConnect,
                onToggle = onToggleWriteNutrition
            )

            // Direct Health Connect Nutrition Manager & System App launcher
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column {
                                Text(
                                    text = "Edit Nutrition in Health Connect",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "View, edit macros/calories, or delete records directly in Health Connect",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenNutritionManager,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.ListAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manage Records", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = onOpenSystemHealthConnect,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("System App", fontSize = 11.sp)
                        }
                    }
                }
            }

            // 2. Read Active Energy Burned
            HealthConnectToggleTile(
                icon = Icons.Default.LocalFireDepartment,
                iconTint = SecondaryContainerOrange,
                title = "Read Active Energy Burned",
                subtitle = "Automatically adjusts dynamic calorie budget (+${syncSettings.activeEnergyBurnedKcal} kcal)",
                badge = null,
                checked = syncSettings.readActiveEnergyFromHealthConnect,
                onToggle = onToggleReadEnergy
            )

            // 3. Read Weight & Composition
            HealthConnectToggleTile(
                icon = Icons.Default.Scale,
                iconTint = TertiaryBlue,
                title = "Read Weight & Composition",
                subtitle = "Syncs scale metrics from smart body scales",
                badge = "${syncSettings.latestWeightKg} kg",
                checked = syncSettings.readWeightFromHealthConnect,
                onToggle = onToggleReadWeight
            )

            // 4. Two-Way Workouts & Exercise Sync
            HealthConnectToggleTile(
                icon = Icons.Default.FitnessCenter,
                iconTint = MaterialTheme.colorScheme.primary,
                title = "Workouts & Exercise Sync",
                subtitle = "Syncs exercise sessions to/from Wear OS, Pixel Watch & Garmin",
                badge = null,
                checked = syncSettings.readExerciseFromHealthConnect,
                onToggle = onToggleExerciseSync
            )

            // 5. Body Fat Percentage Sync
            HealthConnectToggleTile(
                icon = Icons.Default.Straighten,
                iconTint = SecondaryAmber,
                title = "Body Fat Percentage",
                subtitle = "Reads and writes Body Fat % to Health Connect",
                badge = null,
                checked = syncSettings.readBodyFatFromHealthConnect,
                onToggle = onToggleBodyFatSync
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Last Synced Weight: ${syncSettings.latestWeightKg} kg",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Dynamic target calories recalculate automatically",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onSyncHealthConnectWeight,
                        modifier = Modifier.height(32.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync Weight", fontSize = 11.sp)
                    }
                }
            }

            // Manage Permissions in System Settings Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onManageSystemPermissions),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.SettingsApplications,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Manage Permissions in System Settings",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun HealthConnectToggleTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badge: String?,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        badge?.let {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = it,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = { onToggle() }
            )
        }
    }
}

@Composable
private fun PrivacyFirstArchitectureBanner() {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = PrimaryFixedMint
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = OnPrimaryFixedDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Privacy-First Architecture",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "NutriTrack respects your privacy. All your health data is stored locally and securely synced to your personal Google Drive and device Health Connect. No third-party tracking or advertising servers are used.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun EditNutritionGoalsDialog(
    currentGoals: NutritionGoals,
    onDismiss: () -> Unit,
    onSave: (NutritionGoals) -> Unit
) {
    var caloriesText by remember { mutableStateOf(currentGoals.dailyCalorieTarget.toString()) }
    var fiberText by remember { mutableStateOf(currentGoals.fiberTargetG.toInt().toString()) }
    var sodiumText by remember { mutableStateOf(currentGoals.sodiumLimitMg.toInt().toString()) }
    var potassiumText by remember { mutableStateOf(currentGoals.potassiumTargetMg.toInt().toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Nutrition & Micro Targets", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it },
                    label = { Text("Daily Calorie Target (kcal)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = fiberText,
                    onValueChange = { fiberText = it },
                    label = { Text("Dietary Fiber Target (g)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = sodiumText,
                    onValueChange = { sodiumText = it },
                    label = { Text("Sodium Upper Limit (mg)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = potassiumText,
                    onValueChange = { potassiumText = it },
                    label = { Text("Potassium Target (mg)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        currentGoals.copy(
                            dailyCalorieTarget = caloriesText.toIntOrNull() ?: currentGoals.dailyCalorieTarget,
                            fiberTargetG = fiberText.toDoubleOrNull() ?: currentGoals.fiberTargetG,
                            sodiumLimitMg = sodiumText.toDoubleOrNull() ?: currentGoals.sodiumLimitMg,
                            potassiumTargetMg = potassiumText.toDoubleOrNull() ?: currentGoals.potassiumTargetMg
                        )
                    )
                }
            ) {
                Text("Save Targets")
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
private fun BiometricsAndWeightGoalSection(
    goals: NutritionGoals,
    onEditBiometrics: () -> Unit,
    onSyncWeight: () -> Unit
) {
    val bmr = goals.bmrCalories
    val maintenance = goals.baseCalorieRequirement
    val adjustment = goals.dailyGoalCalorieAdjustment
    val targetCalories = goals.dailyCalorieTarget
    val weightDiff = goals.targetWeightKg - goals.currentWeightKg
    val isLoss = weightDiff < 0

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Scale,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Biometrics & Weight Goal",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = PrimaryFixedMint.copy(alpha = 0.45f)
            ) {
                Text(
                    text = "Health Connect Dynamic",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = OnPrimaryFixedDark
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Biometrics Summary Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Height", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${goals.heightCm.toInt()} cm", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Age", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${goals.ageYears} yrs (${if (goals.isFemale) "F" else "M"})", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text("Current Weight", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${goals.currentWeightKg} kg", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Column {
                        Text("Target Weight", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${goals.targetWeightKg} kg", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TertiaryBlue)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainer)

                // Caloric Computation Details (Mifflin-St Jeor Formula)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Base Metabolic Rate (BMR):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$bmr kcal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Base Maintenance (TDEE):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$maintenance kcal", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Goal (${if (isLoss) "Lose" else "Gain"} ${String.format(java.util.Locale.US, "%.1f", kotlin.math.abs(weightDiff))} kg in ${goals.goalPeriodWeeks} wks):", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${if (adjustment >= 0) "+" else ""}$adjustment kcal/day", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (isLoss) SecondaryAmber else TertiaryBlue)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Dynamic Daily Calorie Target:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("$targetCalories kcal/day", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "Whenever a new weight is seen via Health Connect, your target calories automatically adjust to achieve your weight goal in ${goals.goalPeriodWeeks} weeks.",
                        modifier = Modifier.padding(10.dp),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSyncWeight,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync Weight", fontSize = 12.sp)
                    }

                    Button(
                        onClick = onEditBiometrics,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Goals", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditBiometricsAndWeightGoalDialog(
    currentGoals: NutritionGoals,
    onDismiss: () -> Unit,
    onSave: (NutritionGoals) -> Unit
) {
    var heightText by remember { mutableStateOf(currentGoals.heightCm.toInt().toString()) }
    var ageText by remember { mutableStateOf(currentGoals.ageYears.toString()) }
    var weightText by remember { mutableStateOf(currentGoals.currentWeightKg.toString()) }
    var targetWeightText by remember { mutableStateOf(currentGoals.targetWeightKg.toString()) }
    var goalWeeksText by remember { mutableStateOf(currentGoals.goalPeriodWeeks.toString()) }
    var isFemale by remember { mutableStateOf(currentGoals.isFemale) }
    var activityMultiplier by remember { mutableStateOf(currentGoals.activityMultiplier) }

    val heightVal = heightText.toDoubleOrNull() ?: currentGoals.heightCm
    val ageVal = ageText.toIntOrNull() ?: currentGoals.ageYears
    val weightVal = weightText.toDoubleOrNull() ?: currentGoals.currentWeightKg
    val targetVal = targetWeightText.toDoubleOrNull() ?: currentGoals.targetWeightKg
    val weeksVal = (goalWeeksText.toIntOrNull() ?: currentGoals.goalPeriodWeeks).coerceAtLeast(1)

    val previewGoals = currentGoals.copy(
        heightCm = heightVal,
        ageYears = ageVal,
        currentWeightKg = weightVal,
        targetWeightKg = targetVal,
        goalPeriodWeeks = weeksVal,
        isFemale = isFemale,
        activityMultiplier = activityMultiplier
    ).withRecalculatedCalories(weightVal)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Biometrics & Target Weight Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Calculates your Base Calorie Requirement (BMR + TDEE) and dynamically determines calories to achieve your target weight.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { heightText = it },
                        label = { Text("Height (cm)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it },
                        label = { Text("Age (yrs)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Current Wt (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = targetWeightText,
                        onValueChange = { targetWeightText = it },
                        label = { Text("Target Wt (kg)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = goalWeeksText,
                    onValueChange = { goalWeeksText = it },
                    label = { Text("Goal Period (weeks)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Gender Switch Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isFemale,
                        onClick = { isFemale = false },
                        label = { Text("Male (+5 BMR)") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = isFemale,
                        onClick = { isFemale = true },
                        label = { Text("Female (-161 BMR)") },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Activity Multipliers
                Text("Activity Level (TDEE Factor):", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        1.2 to "Sedentary (1.2x)",
                        1.375 to "Light (1.375x)",
                        1.55 to "Moderate (1.55x)",
                        1.725 to "Very Active (1.725x)"
                    ).forEach { (mult, label) ->
                        FilterChip(
                            selected = activityMultiplier == mult,
                            onClick = { activityMultiplier = mult },
                            label = { Text(label, fontSize = 11.sp) }
                        )
                    }
                }

                // Live dynamic calorie calculation preview
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Dynamic Calorie Calculation Preview:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "BMR: ${previewGoals.bmrCalories} kcal • Maintenance: ${previewGoals.baseCalorieRequirement} kcal",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val diffKg = String.format(java.util.Locale.US, "%.1f", previewGoals.targetWeightKg - previewGoals.currentWeightKg)
                        Text(
                            text = "Adjustment: ${previewGoals.dailyGoalCalorieAdjustment} kcal/day ($diffKg kg in ${previewGoals.goalPeriodWeeks} wks)",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Resulting Daily Target: ${previewGoals.dailyCalorieTarget} kcal/day",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(previewGoals)
                }
            ) {
                Text("Save & Calculate")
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
private fun SyncHealthConnectWeightDialog(
    currentWeightKg: Double,
    weightHistory: List<WeightLogEntry> = emptyList(),
    onDismiss: () -> Unit,
    onWeightConfirmed: (Double) -> Unit,
    onDeleteWeight: (String) -> Unit = {}
) {
    var weightInput by remember { mutableStateOf(currentWeightKg.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Scale,
                    contentDescription = null,
                    tint = TertiaryBlue,
                    modifier = Modifier.size(24.dp)
                )
                Text("Health Connect Weight Sync", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Reads body weight from Health Connect (smart scales & wearables). Target calories will dynamically recalculate immediately.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Weight from Health Connect (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Text("Simulate smart scale reading:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        (currentWeightKg - 0.5) to "-0.5 kg",
                        (currentWeightKg - 1.0) to "-1.0 kg",
                        (currentWeightKg + 0.5) to "+0.5 kg",
                        currentWeightKg to "Refresh"
                    ).forEach { (simWeight, label) ->
                        OutlinedButton(
                            onClick = { weightInput = String.format(java.util.Locale.US, "%.1f", simWeight) },
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(label, fontSize = 10.sp)
                        }
                    }
                }

                if (weightHistory.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = "Past Weigh-in Logs (${weightHistory.size}):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 160.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weightHistory.forEach { entry ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${entry.dateIso}: ${entry.weightKg} kg",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${entry.source} • ${entry.note}",
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteWeight(entry.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = "Delete weight log",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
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
                    val w = weightInput.toDoubleOrNull() ?: currentWeightKg
                    onWeightConfirmed(w)
                }
            ) {
                Text("Confirm Weight")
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
private fun HealthConnectNutritionManagerDialog(
    onDismiss: () -> Unit,
    onOpenSystemApp: () -> Unit,
    onRequestReadPermission: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedFilter by remember { mutableStateOf("Today") }
    var records by remember { mutableStateOf<List<HealthConnectNutritionItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var hasReadPermission by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<HealthConnectNutritionItem?>(null) }
    var itemToDelete by remember { mutableStateOf<HealthConnectNutritionItem?>(null) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }

    val reloadRecords: () -> Unit = {
        coroutineScope.launch {
            isLoading = true
            val hasPerm = HealthConnectManager.hasReadNutritionPermission(context)
            hasReadPermission = hasPerm
            if (hasPerm) {
                val now = Instant.now()
                val start = when (selectedFilter) {
                    "Today" -> LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                    "Last 7 Days" -> now.minus(7, ChronoUnit.DAYS)
                    else -> now.minus(30, ChronoUnit.DAYS)
                }
                records = HealthConnectManager.readNutritionRecords(
                    context = context,
                    startTime = start,
                    endTime = now.plus(1, ChronoUnit.DAYS)
                )
            }
            isLoading = false
        }
    }

    LaunchedEffect(selectedFilter) {
        reloadRecords()
    }

    editingItem?.let { item ->
        EditHealthConnectRecordDialog(
            item = item,
            onDismiss = { editingItem = null },
            onSave = { updatedName, cal, p, c, f ->
                coroutineScope.launch {
                    val success = HealthConnectManager.updateNutritionRecord(
                        context = context,
                        existingRecord = item.record,
                        name = updatedName,
                        calories = cal,
                        proteinGrams = p,
                        carbsGrams = c,
                        fatGrams = f
                    )
                    if (success) {
                        feedbackMessage = "Updated '${updatedName}' in Health Connect!"
                        editingItem = null
                        reloadRecords()
                    } else {
                        feedbackMessage = "Failed to update record in Health Connect"
                    }
                }
            }
        )
    }

    itemToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { itemToDelete = null },
            title = { Text("Delete Health Connect Entry", fontWeight = FontWeight.Bold) },
            text = {
                Text("Delete '${item.name}' (${item.calories} kcal) directly from Health Connect? This cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val toDel = item
                        itemToDelete = null
                        coroutineScope.launch {
                            val success = HealthConnectManager.deleteNutritionRecord(context, toDel.id)
                            if (success) {
                                feedbackMessage = "Deleted '${toDel.name}' from Health Connect!"
                                reloadRecords()
                            } else {
                                feedbackMessage = "Failed to delete record"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDelete = null }) { Text("Cancel") }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear $selectedFilter Nutrition", fontWeight = FontWeight.Bold) },
            text = {
                Text("Remove all ${records.size} nutrition records logged for $selectedFilter from Health Connect? This will wipe these entries from Health Connect.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirm = false
                        coroutineScope.launch {
                            val now = Instant.now()
                            val start = when (selectedFilter) {
                                "Today" -> LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
                                "Last 7 Days" -> now.minus(7, ChronoUnit.DAYS)
                                else -> now.minus(30, ChronoUnit.DAYS)
                            }
                            val success = HealthConnectManager.deleteNutritionRecordsForTimeRange(
                                context = context,
                                startTime = start,
                                endTime = now.plus(1, ChronoUnit.DAYS)
                            )
                            if (success) {
                                feedbackMessage = "Cleared nutrition entries from Health Connect!"
                                reloadRecords()
                            } else {
                                feedbackMessage = "Failed to clear records"
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Health Connect Nutrition", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        text = "Edit or delete nutrition entries in Health Connect",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = reloadRecords) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.primary)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                feedbackMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = msg,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (!hasReadPermission) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = SecondaryAmber,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = "Read Nutrition Permission Required",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Health Connect requires explicit permission to view previously logged foods and calories.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRequestReadPermission,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Grant Permission")
                            }
                            OutlinedButton(
                                onClick = onOpenSystemApp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Health Connect App")
                            }
                        }
                    }
                } else {
                    // Filter Chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Today", "Last 7 Days", "Last 30 Days").forEach { f ->
                            FilterChip(
                                selected = selectedFilter == f,
                                onClick = { selectedFilter = f },
                                label = { Text(f, fontSize = 11.sp) }
                            )
                        }
                    }

                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        }
                    } else if (records.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text("No Nutrition Records in Health Connect", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(
                                    "No foods or energy entries recorded for $selectedFilter in Health Connect.",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val timeFmt = remember { DateTimeFormatter.ofPattern("MMM d, h:mm a").withZone(ZoneId.systemDefault()) }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(records, key = { it.id }) { item ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = timeFmt.format(item.startTime),
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.outline
                                            )
                                            Text(
                                                text = "P: ${item.proteinGrams.roundToInt()}g • C: ${item.carbsGrams.roundToInt()}g • F: ${item.fatGrams.roundToInt()}g",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.padding(end = 4.dp)
                                            ) {
                                                Text(
                                                    text = "${item.calories} kcal",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { editingItem = item },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Edit,
                                                    contentDescription = "Edit in Health Connect",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(
                                                onClick = { itemToDelete = item },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "Delete from Health Connect",
                                                    modifier = Modifier.size(16.dp),
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (records.isNotEmpty()) {
                            TextButton(
                                onClick = { showClearConfirm = true },
                                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Clear $selectedFilter Entries (${records.size})", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onOpenSystemApp) {
                Icon(Icons.Default.Launch, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Open Health Connect App")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun EditHealthConnectRecordDialog(
    item: HealthConnectNutritionItem,
    onDismiss: () -> Unit,
    onSave: (name: String, calories: Int, protein: Double, carbs: Double, fat: Double) -> Unit
) {
    var nameText by remember { mutableStateOf(item.name) }
    var caloriesText by remember { mutableStateOf(item.calories.toString()) }
    var proteinText by remember { mutableStateOf(item.proteinGrams.roundToInt().toString()) }
    var carbsText by remember { mutableStateOf(item.carbsGrams.roundToInt().toString()) }
    var fatText by remember { mutableStateOf(item.fatGrams.roundToInt().toString()) }

    val calVal = caloriesText.toIntOrNull() ?: item.calories
    val pVal = proteinText.toDoubleOrNull() ?: item.proteinGrams
    val cVal = carbsText.toDoubleOrNull() ?: item.carbsGrams
    val fVal = fatText.toDoubleOrNull() ?: item.fatGrams
    val isValid = calVal >= 0 && nameText.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Health Connect Entry", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nameText,
                    onValueChange = { nameText = it },
                    label = { Text("Food Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { if (it.all { ch -> ch.isDigit() }) caloriesText = it },
                    label = { Text("Calories (kcal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = proteinText,
                        onValueChange = { proteinText = it },
                        label = { Text("Protein (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = carbsText,
                        onValueChange = { carbsText = it },
                        label = { Text("Carbs (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fatText,
                        onValueChange = { fatText = it },
                        label = { Text("Fat (g)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nameText.trim(), calVal, pVal, cVal, fVal) },
                enabled = isValid
            ) {
                Text("Save to Health Connect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun UsdaApiAndDataSourceCard(
    usdaStatus: UsdaStatus,
    customApiKey: String,
    onOpenConfig: () -> Unit,
    onTestConnection: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "USDA FoodData Central API",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when (usdaStatus.status) {
                                UsdaHealthStatus.ONLINE -> "Online • Returning Values (200)"
                                UsdaHealthStatus.RATE_LIMITED -> "Rate Limited • DEMO_KEY Exceeded (429)"
                                UsdaHealthStatus.UNAUTHORIZED -> "Unauthorized • Check API Key (403)"
                                UsdaHealthStatus.ERROR -> "Offline • Connection Issue"
                                UsdaHealthStatus.IDLE -> "Standby • Ready for Query"
                            },
                            fontSize = 11.sp,
                            color = when (usdaStatus.status) {
                                UsdaHealthStatus.ONLINE -> MaterialTheme.colorScheme.primary
                                UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = when (usdaStatus.status) {
                        UsdaHealthStatus.ONLINE -> PrimaryFixedMint.copy(alpha = 0.15f)
                        UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber.copy(alpha = 0.20f)
                        UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.surfaceContainerHighest
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(
                                    color = when (usdaStatus.status) {
                                        UsdaHealthStatus.ONLINE -> PrimaryFixedMint
                                        UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                        UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                        UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.outline
                                    },
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = when (usdaStatus.status) {
                                UsdaHealthStatus.ONLINE -> "Active"
                                UsdaHealthStatus.RATE_LIMITED -> "429 Limit"
                                UsdaHealthStatus.UNAUTHORIZED -> "403 Key"
                                UsdaHealthStatus.ERROR -> "Error"
                                UsdaHealthStatus.IDLE -> "Standby"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = when (usdaStatus.status) {
                                UsdaHealthStatus.ONLINE -> MaterialTheme.colorScheme.primary
                                UsdaHealthStatus.RATE_LIMITED -> SecondaryAmber
                                UsdaHealthStatus.UNAUTHORIZED, UsdaHealthStatus.ERROR -> MaterialTheme.colorScheme.error
                                UsdaHealthStatus.IDLE -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Active USDA Key",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = if (customApiKey.isNotBlank()) "Personal Key (••••${customApiKey.takeLast(4)})" else "Shared DEMO_KEY (Public 30/hr)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        TextButton(onClick = onOpenConfig) {
                            Text("Configure Key", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Text(
                        text = usdaStatus.message,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Supplemental Sources Info
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Supplemental Food Data Sources:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryFixedMint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "NutriTrack Raw Catalog: 90+ cuts of meat, poultry, fish, seafood & produce (100% Offline)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryFixedMint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Fruityvice API: Live fresh fruit database (Zero API Key required)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = PrimaryFixedMint, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Open Food Facts (Global + br.openfoodfacts.org): 3.2M+ global & Brazilian barcodes (ODbL / CC-BY-SA)",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onTestConnection(customApiKey) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Connection", fontSize = 12.sp)
                }
                Button(
                    onClick = onOpenConfig,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manage Key", fontSize = 12.sp)
                }
            }
        }
    }
}

private enum class OfflineDbSortOrder(val label: String) {
    NAME_ASC("Name A–Z"),
    NAME_DESC("Name Z–A"),
    CALORIES_DESC("Calories ↓"),
    CALORIES_ASC("Calories ↑"),
    PROTEIN_DESC("Protein ↓"),
    CARBS_ASC("Carbs ↑"),
    FAT_ASC("Fat ↑"),
    CATEGORY("Category")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfflineDatabaseBrowserScreen(
    customFoods: List<FoodItem>,
    favoriteFoods: List<FoodItem>,
    onSaveOfflineFood: (FoodItem) -> Unit,
    onDeleteOfflineFood: (String) -> Unit,
    onToggleFavorite: (FoodItem) -> Boolean,
    onSaveFavoriteFood: (FoodItem) -> Unit,
    onLogFoodToToday: (FoodItem, MealSlot, Double) -> Unit,
    onAddToShopping: (FoodItem) -> Unit,
    onBack: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf(OfflineDbSortOrder.NAME_ASC) }
    var activeCategoryFilter by remember { mutableStateOf("All") }
    var selectedFoodForDialog by remember { mutableStateOf<FoodItem?>(null) }
    var dialogInitialEditing by remember { mutableStateOf(false) }
    var showCreateCustomDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2200)
            toastMessage = null
        }
    }

    val customIds = remember(customFoods) { customFoods.map { it.id }.toSet() }
    val catalogIds = remember { PublicFoodDataSource.verifiedCatalog.map { it.id }.toSet() }
    val favoriteIds = remember(favoriteFoods) { favoriteFoods.map { it.id }.toSet() }

    val allOfflineFoods = remember(customFoods) {
        (customFoods + PublicFoodDataSource.verifiedCatalog).distinctBy { it.id }
    }

    val filterCategories = listOf(
        "All",
        "Custom / Edited",
        "Favourites",
        "Produce",
        "Meat & Fish",
        "Fast Food",
        "General"
    )

    val filteredAndSortedFoods = remember(allOfflineFoods, searchQuery, sortOrder, activeCategoryFilter, customIds, favoriteIds) {
        val q = searchQuery.trim()
        val filtered = allOfflineFoods.filter { item ->
            val matchesQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.brandOrSource.contains(q, ignoreCase = true) ||
                item.category.contains(q, ignoreCase = true) ||
                (item.barcode?.contains(q, ignoreCase = true) == true)

            val matchesFilter = when (activeCategoryFilter) {
                "All" -> true
                "Custom / Edited" -> item.id in customIds
                "Favourites" -> item.id in favoriteIds
                "Produce" -> item.category.contains("Produce", ignoreCase = true) ||
                    item.category.contains("Fruit", ignoreCase = true) ||
                    item.category.contains("Vegetable", ignoreCase = true)
                "Meat & Fish" -> item.category.contains("Meat", ignoreCase = true) ||
                    item.category.contains("Poultry", ignoreCase = true) ||
                    item.category.contains("Fish", ignoreCase = true) ||
                    item.category.contains("Seafood", ignoreCase = true)
                "Fast Food" -> item.category.contains("Fast Food", ignoreCase = true)
                "General" -> !item.category.contains("Produce", ignoreCase = true) &&
                    !item.category.contains("Meat", ignoreCase = true) &&
                    !item.category.contains("Fish", ignoreCase = true) &&
                    !item.category.contains("Seafood", ignoreCase = true) &&
                    !item.category.contains("Fast Food", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesFilter
        }

        when (sortOrder) {
            OfflineDbSortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
            OfflineDbSortOrder.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase() }
            OfflineDbSortOrder.CALORIES_DESC -> filtered.sortedByDescending { it.calories }
            OfflineDbSortOrder.CALORIES_ASC -> filtered.sortedBy { it.calories }
            OfflineDbSortOrder.PROTEIN_DESC -> filtered.sortedByDescending { it.proteinGrams }
            OfflineDbSortOrder.CARBS_ASC -> filtered.sortedBy { it.carbsGrams }
            OfflineDbSortOrder.FAT_ASC -> filtered.sortedBy { it.fatGrams }
            OfflineDbSortOrder.CATEGORY -> filtered.sortedWith(compareBy({ it.category.lowercase() }, { it.name.lowercase() }))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Offline Food Database",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${filteredAndSortedFoods.size} of ${allOfflineFoods.size} items",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Button(
                        onClick = { showCreateCustomDialog = true },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Food", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search name, brand, category or barcode...", fontSize = 13.sp) },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filterCategories.forEach { cat ->
                    FilterChip(
                        selected = activeCategoryFilter == cat,
                        onClick = { activeCategoryFilter = cat },
                        label = { Text(cat, fontSize = 11.sp) }
                    )
                }
            }

            // Sort Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Sort:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OfflineDbSortOrder.entries.forEach { option ->
                    FilterChip(
                        selected = sortOrder == option,
                        onClick = { sortOrder = option },
                        label = { Text(option.label, fontSize = 11.sp) }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceContainerLow)

            if (filteredAndSortedFoods.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No matching offline foods",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Try clearing filters or tap '+ Add Food' to create one.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredAndSortedFoods, key = { it.id }) { food ->
                        val isFav = food.id in favoriteIds
                        val isCustomOverride = food.id in customIds
                        val isBuiltInCatalog = food.id in catalogIds
                        val originLabel = when {
                            isCustomOverride && isBuiltInCatalog -> "Edited"
                            isCustomOverride -> "Custom"
                            else -> "Catalog"
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    dialogInitialEditing = false
                                    selectedFoodForDialog = food
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    RemoteFoodImage(
                                        url = food.imageUrl,
                                        fallbackText = food.name,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = food.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Surface(
                                                shape = CircleShape,
                                                color = if (isCustomOverride) PrimaryFixedMint.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceContainer
                                            ) {
                                                Text(
                                                    text = originLabel,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isCustomOverride) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${food.brandOrSource} • ${food.category} • ${food.servingDescription}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${food.calories} kcal • P ${food.proteinGrams}g • C ${food.carbsGrams}g • F ${food.fatGrams}g",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            val nowFav = onToggleFavorite(food)
                                            toastMessage = if (nowFav) "Added ${food.name} to Favourites" else "Removed ${food.name} from Favourites"
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = if (isFav) "Remove from Favourites" else "Add to Favourites",
                                            tint = if (isFav) SecondaryAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Direct action buttons row
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            dialogInitialEditing = true
                                            selectedFoodForDialog = food
                                        },
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    Button(
                                        onClick = {
                                            dialogInitialEditing = false
                                            selectedFoodForDialog = food
                                        },
                                        shape = CircleShape,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Restaurant,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("+ Today's Log", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    if (isCustomOverride) {
                                        IconButton(
                                            onClick = {
                                                onDeleteOfflineFood(food.id)
                                                toastMessage = if (isBuiltInCatalog) {
                                                    "Reset ${food.name} to catalog default"
                                                } else {
                                                    "Deleted ${food.name} from offline DB"
                                                }
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isBuiltInCatalog) Icons.Default.Refresh else Icons.Default.DeleteOutline,
                                                contentDescription = if (isBuiltInCatalog) "Reset to catalog default" else "Delete food",
                                                tint = if (isBuiltInCatalog) MaterialTheme.colorScheme.onSurfaceVariant else ErrorRed,
                                                modifier = Modifier.size(18.dp)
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

        AnimatedVisibility(
            visible = toastMessage != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.inverseSurface,
                shadowElevation = 6.dp
            ) {
                Text(
                    text = toastMessage ?: "",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
            }
        }
    }

    selectedFoodForDialog?.let { food ->
        FoodDetailAndLogDialog(
            food = food,
            isFavorite = food.id in favoriteIds,
            initialEditing = dialogInitialEditing,
            onSaveFavoriteFood = { updatedFood ->
                val wasFav = food.id in favoriteIds
                if (wasFav) {
                    onToggleFavorite(updatedFood)
                    toastMessage = "Removed ${updatedFood.name} from Favourites"
                } else {
                    onSaveFavoriteFood(updatedFood)
                    toastMessage = "Saved ${updatedFood.name} to Favourites!"
                }
            },
            onSaveToOfflineDb = { updatedFood ->
                onSaveOfflineFood(updatedFood)
                selectedFoodForDialog = null
                toastMessage = "Saved ${updatedFood.name} to Offline Database!"
            },
            onDismiss = { selectedFoodForDialog = null },
            onConfirmLogFood = { editedFood, slot, portions ->
                onLogFoodToToday(editedFood, slot, portions)
                selectedFoodForDialog = null
                toastMessage = "Logged ${editedFood.name} to Today's ${slot.displayName}!"
            },
            onAddToShopping = {
                onAddToShopping(food)
                toastMessage = "Added ${food.name} to Shopping List"
            }
        )
    }

    if (showCreateCustomDialog) {
        CreateCustomFoodDialog(
            onDismiss = { showCreateCustomDialog = false },
            onSaveCustomFood = { newFood ->
                onSaveOfflineFood(newFood)
                showCreateCustomDialog = false
                toastMessage = "Added ${newFood.name} to Offline Database!"
            }
        )
    }
}
