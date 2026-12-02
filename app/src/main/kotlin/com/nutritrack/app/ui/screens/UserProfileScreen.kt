package com.nutritrack.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nutritrack.app.data.BodyMeasurements
import com.nutritrack.app.data.NutritionGoals
import com.nutritrack.app.data.UserProfile
import com.nutritrack.app.data.WeightLogEntry
import com.nutritrack.app.ui.components.GoogleSignInCard
import com.nutritrack.app.ui.components.RemoteFoodImage
import com.nutritrack.app.ui.theme.CarbsPillBg
import com.nutritrack.app.ui.theme.CarbsPillText
import com.nutritrack.app.ui.theme.FatPillBg
import com.nutritrack.app.ui.theme.FatPillText
import com.nutritrack.app.ui.theme.OnPrimaryFixedDark
import com.nutritrack.app.ui.theme.PrimaryFixedMint
import com.nutritrack.app.ui.theme.ProteinPillBg
import com.nutritrack.app.ui.theme.ProteinPillText
import com.nutritrack.app.ui.theme.SecondaryAmber
import com.nutritrack.app.ui.theme.SecondaryFixedPeach
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.health.connect.client.PermissionController
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import com.nutritrack.app.health.HealthConnectManager
import com.nutritrack.app.data.HealthConnectSyncResult
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    userProfile: UserProfile,
    onUpdateProfile: (UserProfile) -> Unit,
    onRecordWeight: (Double, String) -> Unit,
    onRecordWeightAndMeasurements: ((Double, String, Double?, BodyMeasurements?) -> Unit)? = null,
    onDeleteWeightLog: (String) -> Unit = {},
    onSyncHealthConnect: (suspend () -> HealthConnectSyncResult)? = null,
    onConnectGoogle: (name: String, email: String, photoUrl: String?) -> Unit = { _, _, _ -> },
    onDisconnectGoogle: () -> Unit = {},
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showRecordWeightDialog by remember { mutableStateOf(false) }
    var showSyncSuccessToast by remember { mutableStateOf<String?>(null) }
    var showAvatarUrlDialog by remember { mutableStateOf(false) }

    val healthConnectLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { grantedPermissions: Set<String> ->
        if (grantedPermissions.isNotEmpty()) {
            showSyncSuccessToast = "Health Connect authorized! (${grantedPermissions.size} permissions granted)"
            if (onSyncHealthConnect != null) {
                coroutineScope.launch {
                    val res = onSyncHealthConnect()
                    showSyncSuccessToast = res.message
                }
            }
        } else {
            showSyncSuccessToast = "Health Connect permissions were not granted"
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar
            TopAppBar(
                title = {
                    Text(
                        text = "User Profile & Health",
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Profile Header Card
                item {
                    ProfileIdentityCard(
                        profile = userProfile,
                        onEditClick = { showEditProfileDialog = true },
                        onChangeAvatarClick = { showAvatarUrlDialog = true }
                    )
                }

                // 2. Google Account Sign-In / Linked Account Card
                item {
                    GoogleSignInCard(
                        currentEmail = userProfile.email,
                        currentDisplayName = userProfile.name,
                        avatarUrl = userProfile.avatarUrl,
                        onConnectGoogle = onConnectGoogle,
                        onDisconnectGoogle = onDisconnectGoogle,
                        onStatusMessage = { showSyncSuccessToast = it }
                    )
                }

                // 3. Health Connect Status Banner
                item {
                    HealthConnectSyncBanner(
                        isAuthorized = userProfile.healthConnectSyncEnabled,
                        latestWeightKg = userProfile.currentWeightKg,
                        onRequestPermissions = {
                            if (HealthConnectManager.isAvailable(context)) {
                                healthConnectLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                            } else {
                                showSyncSuccessToast = "Health Connect not available on this device"
                            }
                        },
                        onSyncWeightNow = {
                            if (!userProfile.healthConnectSyncEnabled) {
                                if (HealthConnectManager.isAvailable(context)) {
                                    healthConnectLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                                } else {
                                    showSyncSuccessToast = "Health Connect not available"
                                }
                            } else if (onSyncHealthConnect != null) {
                                coroutineScope.launch {
                                    val res = onSyncHealthConnect()
                                    showSyncSuccessToast = res.message
                                }
                            } else {
                                val simulatedHealthConnectWeight = userProfile.currentWeightKg
                                onRecordWeight(simulatedHealthConnectWeight, "Health Connect")
                                showSyncSuccessToast = "Synced ${simulatedHealthConnectWeight} kg from Health Connect! Daily target recalculated."
                            }
                        }
                    )
                }

                // 3. Biometrics & Energy Expenditure (BMI, BMR, TDEE, Dynamic Target)
                item {
                    BiometricsAndMetabolismCard(
                        profile = userProfile,
                        onRecordWeightClick = { showRecordWeightDialog = true }
                    )
                }

                // 3b. Body Composition & Measurements Card
                item {
                    BodyCompositionAndMeasurementsCard(
                        profile = userProfile,
                        onLogMeasurementsClick = { showRecordWeightDialog = true }
                    )
                }

                // 3c. Calorie Balance Strategy Card
                item {
                    CalorieBalanceStrategyCard(
                        eatBackBurnedCalories = userProfile.eatBackExerciseCalories,
                        onToggleEatBack = {
                            val updated = !userProfile.eatBackExerciseCalories
                            onUpdateProfile(userProfile.copy(eatBackExerciseCalories = updated))
                        }
                    )
                }

                // 4. Weight Goal & Daily Calorie Adjustment
                item {
                    WeightGoalAndPaceCard(
                        profile = userProfile,
                        onEditGoalClick = { showEditProfileDialog = true }
                    )
                }

                // 5. Activity & Dietary Preferences
                item {
                    LifestyleAndPreferencesCard(
                        profile = userProfile,
                        onEditClick = { showEditProfileDialog = true }
                    )
                }

                // 6. Weight History Log
                item {
                    WeightHistorySection(
                        history = userProfile.weightHistory,
                        onAddWeight = { showRecordWeightDialog = true },
                        onDeleteWeight = { logId ->
                            onDeleteWeightLog(logId)
                            showSyncSuccessToast = "Weight entry deleted. Calorie targets recalibrated."
                        }
                    )
                }
            }
        }

        // Edit Profile Dialog
        if (showEditProfileDialog) {
            EditUserProfileDialog(
                currentProfile = userProfile,
                onDismiss = { showEditProfileDialog = false },
                onSave = { updated ->
                    onUpdateProfile(updated)
                    showEditProfileDialog = false
                    showSyncSuccessToast = "Profile and dynamic calorie targets updated!"
                }
            )
        }

        // Record New Weight Dialog
        if (showRecordWeightDialog) {
            RecordWeightDialog(
                currentWeightKg = userProfile.currentWeightKg,
                currentBodyFat = userProfile.bodyFatPercentage,
                currentMeasurements = userProfile.measurements,
                onDismiss = { showRecordWeightDialog = false },
                onConfirm = { newWeight, source, newBodyFat, newMeasurements ->
                    if (onRecordWeightAndMeasurements != null) {
                        onRecordWeightAndMeasurements(newWeight, source, newBodyFat, newMeasurements)
                    } else {
                        onRecordWeight(newWeight, source)
                    }
                    showRecordWeightDialog = false
                    showSyncSuccessToast = "Weight $newWeight kg recorded! Dynamic calorie target adjusted."
                }
            )
        }

        // Change Avatar URL Dialog
        if (showAvatarUrlDialog) {
            ChangeAvatarDialog(
                currentUrl = userProfile.avatarUrl ?: "",
                onDismiss = { showAvatarUrlDialog = false },
                onSaveUrl = { newUrl ->
                    onUpdateProfile(userProfile.copy(avatarUrl = newUrl.ifBlank { null }))
                    showAvatarUrlDialog = false
                    showSyncSuccessToast = "Avatar photo updated!"
                }
            )
        }

        // Toast Feedback Banner
        showSyncSuccessToast?.let { msg ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.inverseSurface,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PrimaryFixedMint,
                            modifier = Modifier.size(20.dp)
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
}

@Composable
private fun ProfileIdentityCard(
    profile: UserProfile,
    onEditClick: () -> Unit,
    onChangeAvatarClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar with Edit Button Overlay
            Box(contentAlignment = Alignment.BottomEnd) {
                if (!profile.avatarUrl.isNullOrBlank()) {
                    RemoteFoodImage(
                        url = profile.avatarUrl,
                        fallbackText = profile.safeInitials.ifBlank { "ME" },
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(88.dp),
                        shape = CircleShape,
                        color = PrimaryFixedMint
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (profile.safeInitials.isNotBlank()) {
                                Text(
                                    text = profile.safeInitials,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnPrimaryFixedDark
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = OnPrimaryFixedDark,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }
                    }
                }

                // Camera/Edit photo button overlay with 44dp touch target
                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onChangeAvatarClick),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    shadowElevation = 3.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Change Avatar",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Name and Verified Status
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = profile.name.ifBlank { "Your Profile" },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (profile.name.isNotBlank()) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified Member",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Text(
                    text = profile.email.ifBlank { "Tap Edit Profile to customize goals & biometrics" },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (profile.bio.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = profile.bio,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Membership badge & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = profile.memberSince,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                OutlinedButton(
                    onClick = onEditClick,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Edit Profile", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun HealthConnectSyncBanner(
    isAuthorized: Boolean,
    latestWeightKg: Double,
    onRequestPermissions: () -> Unit,
    onSyncWeightNow: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = (if (isAuthorized) PrimaryFixedMint else MaterialTheme.colorScheme.surfaceContainerHighest).copy(alpha = 0.25f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.HealthAndSafety,
                            contentDescription = null,
                            tint = if (isAuthorized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isAuthorized) "Health Connect Active" else "Health Connect",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isAuthorized) PrimaryFixedMint else MaterialTheme.colorScheme.outline)
                        )
                    }
                    Text(
                        text = if (isAuthorized) {
                            "Weight sync: ${latestWeightKg} kg • Target recalibrated"
                        } else {
                            "Sync smart scale weight & burn metrics"
                        },
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (isAuthorized) {
                IconButton(
                    onClick = onSyncWeightNow,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sync from Health Connect",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequestPermissions,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Connect", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun BiometricsAndMetabolismCard(
    profile: UserProfile,
    onRecordWeightClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Biometrics & Metabolism",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onRecordWeightClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Log Weight", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Personal attributes line
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AttributeChip(label = "${profile.heightCm.roundToInt()} cm Height", icon = Icons.Default.Straighten)
                AttributeChip(label = "${profile.ageYears} yrs Age", icon = Icons.Default.Person)
                AttributeChip(label = if (profile.isFemale) "Female" else "Male", icon = Icons.Default.Favorite)
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 2x2 Metric Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Current Weight",
                    value = "${profile.currentWeightKg} kg",
                    subtext = "BMI ${profile.bmi} (${profile.bmiCategory})",
                    accentColor = when (profile.bmiCategory) {
                        "Healthy Weight" -> PrimaryFixedMint
                        "Overweight" -> SecondaryAmber
                        else -> SecondaryFixedPeach
                    }
                )

                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Basal Rate (BMR)",
                    value = "${profile.bmrCalories} kcal",
                    subtext = "Mifflin-St Jeor base",
                    accentColor = MaterialTheme.colorScheme.secondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Maintenance (TDEE)",
                    value = "${profile.maintenanceCalories} kcal",
                    subtext = "${profile.activityMultiplier}x activity factor",
                    accentColor = MaterialTheme.colorScheme.tertiary
                )

                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Daily Target",
                    value = "${profile.dynamicTargetCalories} kcal",
                    subtext = "${if (profile.dailyGoalCalorieAdjustment < 0) "" else "+"}${profile.dailyGoalCalorieAdjustment} kcal goal delta",
                    accentColor = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun AttributeChip(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun MetricBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    subtext: String,
    accentColor: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtext,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeightGoalAndPaceCard(
    profile: UserProfile,
    onEditGoalClick: () -> Unit
) {
    val deltaKg = profile.targetWeightKg - profile.currentWeightKg
    val isLoss = deltaKg < 0

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Default.TrackChanges,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Weight Goal & Strategy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onEditGoalClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Goal",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = profile.goalType,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Target: ${profile.targetWeightKg} kg over ${profile.goalPeriodWeeks} weeks",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = if (isLoss) PrimaryFixedMint.copy(alpha = 0.2f) else SecondaryFixedPeach.copy(alpha = 0.2f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isLoss) Icons.Default.TrendingDown else Icons.Default.DirectionsRun,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${profile.weeklyPaceKg} kg/wk",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Calculation explanation pill
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Formula: ${profile.maintenanceCalories} kcal TDEE ${if (profile.dailyGoalCalorieAdjustment < 0) "-" else "+"} ${abs(profile.dailyGoalCalorieAdjustment)} kcal adjustment = ${profile.dynamicTargetCalories} kcal/day target.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LifestyleAndPreferencesCard(
    profile: UserProfile,
    onEditClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        imageVector = Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Lifestyle & Diet Preferences",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Lifestyle",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Activity Level Info
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Activity Level",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = profile.activityLevelLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Dietary Preferences Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dietary Preferences",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.dietaryPreferences.isEmpty()) {
                        Text(text = "No dietary preferences set", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    } else {
                        profile.dietaryPreferences.forEach { pref ->
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = pref,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Allergies
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Allergies & Sensitivities",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.allergens.isEmpty()) {
                        Text(text = "No allergens listed", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                    } else {
                        profile.allergens.forEach { allergen ->
                            Surface(
                                shape = CircleShape,
                                color = SecondaryFixedPeach.copy(alpha = 0.25f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFC00000),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = allergen,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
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

@Composable
private fun WeightHistorySection(
    history: List<WeightLogEntry>,
    onAddWeight: () -> Unit,
    onDeleteWeight: (String) -> Unit = {}
) {
    var entryToDelete by remember { mutableStateOf<WeightLogEntry?>(null) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Weight Check-in History",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                TextButton(
                    onClick = onAddWeight,
                    modifier = Modifier.height(44.dp)
                ) {
                    Text("+ Add Entry", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (history.isEmpty()) {
                Text(
                    text = "No weigh-ins logged yet. Connect Health Connect or record your weight manually above.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            } else {
                val useMetric = com.nutritrack.app.ui.theme.LocalUseMetricUnits.current
                val targetW = history.lastOrNull()?.weightKg ?: 70.0
                com.nutritrack.app.ui.components.SmoothBezierWeightChart(
                    history = history,
                    targetWeightKg = targetW
                )

                history.forEachIndexed { index, entry ->
                    val prevEntry = history.getOrNull(index + 1)
                    val diff = prevEntry?.let { entry.weightKg - it.weightKg }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.dateIso,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${entry.source} • ${entry.note}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                diff?.let { d ->
                                    Text(
                                        text = com.nutritrack.app.ui.theme.UnitFormatter.formatWeightDelta(d, useMetric),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (d <= 0) MaterialTheme.colorScheme.primary else SecondaryAmber
                                    )
                                }

                                Text(
                                    text = com.nutritrack.app.ui.theme.UnitFormatter.formatWeight(entry.weightKg, useMetric),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                IconButton(
                                    onClick = { entryToDelete = entry },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete weight log for ${entry.dateIso}",
                                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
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

    if (entryToDelete != null) {
        val target = entryToDelete!!
        AlertDialog(
            onDismissRequest = { entryToDelete = null },
            icon = {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text("Delete Weight Log?", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "Are you sure you want to delete the weigh-in of ${target.weightKg} kg recorded on ${target.dateIso}? Remaining logs will recalibrate your dynamic targets.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteWeight(target.id)
                        entryToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { entryToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun EditUserProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var email by remember { mutableStateOf(currentProfile.email) }
    var bio by remember { mutableStateOf(currentProfile.bio) }
    var ageText by remember { mutableStateOf(currentProfile.ageYears.toString()) }
    var heightText by remember { mutableStateOf(currentProfile.heightCm.roundToInt().toString()) }
    var weightText by remember { mutableStateOf(currentProfile.currentWeightKg.toString()) }
    var targetWeightText by remember { mutableStateOf(currentProfile.targetWeightKg.toString()) }
    var weeksText by remember { mutableStateOf(currentProfile.goalPeriodWeeks.toString()) }
    var isFemale by remember { mutableStateOf(currentProfile.isFemale) }
    var activityLevelIndex by remember {
        mutableIntStateOf(
            when (currentProfile.activityMultiplier) {
                1.2 -> 0
                1.375 -> 1
                1.55 -> 2
                1.725 -> 3
                1.9 -> 4
                else -> 2
            }
        )
    }

    val activityOptions = listOf(
        Pair(1.2, "Sedentary (desk job, little exercise)"),
        Pair(1.375, "Lightly Active (1-3 days/week)"),
        Pair(1.55, "Moderately Active (3-5 days/week)"),
        Pair(1.725, "Very Active (6-7 days/week)"),
        Pair(1.9, "Extra Active (athlete / physical job)")
    )

    val currentWeightVal = weightText.toDoubleOrNull() ?: currentProfile.currentWeightKg
    val targetWeightVal = targetWeightText.toDoubleOrNull() ?: currentProfile.targetWeightKg
    val heightVal = heightText.toDoubleOrNull() ?: currentProfile.heightCm
    val ageVal = ageText.toIntOrNull() ?: currentProfile.ageYears
    val weeksVal = weeksText.toIntOrNull() ?: currentProfile.goalPeriodWeeks
    val activeMultiplier = activityOptions[activityLevelIndex].first

    // Live preview calculations
    val previewBmr = NutritionGoals.calculateBmr(currentWeightVal, heightVal, ageVal, isFemale)
    val previewTdee = (previewBmr * activeMultiplier).roundToInt()
    val previewDays = (weeksVal.coerceAtLeast(1) * 7).toDouble()
    val previewAdj = (((targetWeightVal - currentWeightVal) * 7700.0) / previewDays).roundToInt()
    val previewTargetCalories = (previewTdee + previewAdj).coerceIn(1000, 5000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit User Profile",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Name & Email
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it },
                        label = { Text("Bio / Fitness Tagline") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Biological Sex
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Biological Sex (for BMR equation)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = isFemale,
                                onClick = { isFemale = true },
                                label = { Text("Female") },
                                leadingIcon = if (isFemale) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(14.dp)) } } else null
                            )
                            FilterChip(
                                selected = !isFemale,
                                onClick = { isFemale = false },
                                label = { Text("Male") },
                                leadingIcon = if (!isFemale) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(14.dp)) } } else null
                            )
                        }
                    }
                }

                // Age & Height
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { ageText = it },
                            label = { Text("Age (yrs)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it },
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Weights & Timeline
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = targetWeightText,
                            onValueChange = { targetWeightText = it },
                            label = { Text("Target (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = weeksText,
                        onValueChange = { weeksText = it },
                        label = { Text("Target Period (weeks)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Activity Level
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Daily Activity Level", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        activityOptions.forEachIndexed { index, (mult, label) ->
                            FilterChip(
                                selected = activityLevelIndex == index,
                                onClick = { activityLevelIndex = index },
                                label = { Text(label, fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Live dynamic recalculation preview
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Live Metabolic Recalculation:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "BMR: $previewBmr kcal • TDEE: $previewTdee kcal",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "New Daily Target: $previewTargetCalories kcal/day",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalProfile = currentProfile.copy(
                        name = name.trim().ifEmpty { currentProfile.name },
                        email = email.trim().ifEmpty { currentProfile.email },
                        bio = bio.trim(),
                        ageYears = ageVal.coerceIn(12, 110),
                        isFemale = isFemale,
                        heightCm = heightVal.coerceIn(100.0, 250.0),
                        currentWeightKg = ((currentWeightVal.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0),
                        targetWeightKg = ((targetWeightVal.coerceIn(30.0, 300.0) * 10).roundToInt() / 10.0),
                        goalPeriodWeeks = weeksVal.coerceIn(1, 104),
                        activityMultiplier = activeMultiplier,
                        activityLevelLabel = activityOptions[activityLevelIndex].second
                    )
                    onSave(finalProfile)
                },
                shape = CircleShape
            ) {
                Text("Save Profile", fontWeight = FontWeight.Bold)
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
private fun RecordWeightDialog(
    currentWeightKg: Double,
    currentBodyFat: Double? = null,
    currentMeasurements: BodyMeasurements? = null,
    onDismiss: () -> Unit,
    onConfirm: (Double, String, Double?, BodyMeasurements?) -> Unit
) {
    var weightInput by remember { mutableStateOf(currentWeightKg.toString()) }
    var bodyFatInput by remember { mutableStateOf(currentBodyFat?.toString() ?: "") }
    var waistInput by remember { mutableStateOf(currentMeasurements?.waistCm?.toString() ?: "") }
    var chestInput by remember { mutableStateOf(currentMeasurements?.chestCm?.toString() ?: "") }
    var hipsInput by remember { mutableStateOf(currentMeasurements?.hipsCm?.toString() ?: "") }
    var armsInput by remember { mutableStateOf(currentMeasurements?.armsCm?.toString() ?: "") }
    var showMoreMeasurements by remember { mutableStateOf(false) }
    var source by remember { mutableStateOf("Manual Entry") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Record Weight & Composition", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "Logging weight and body fat automatically recalibrates your BMR and syncs with Health Connect.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = weightInput,
                            onValueChange = { weightInput = it },
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bodyFatInput,
                            onValueChange = { bodyFatInput = it },
                            label = { Text("Body Fat (%)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showMoreMeasurements = !showMoreMeasurements },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (showMoreMeasurements) "Hide Circumferences" else "+ Add Circumferences (Waist, Chest, Hips)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(
                            imageVector = if (showMoreMeasurements) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (showMoreMeasurements) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = waistInput,
                                onValueChange = { waistInput = it },
                                label = { Text("Waist (cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = hipsInput,
                                onValueChange = { hipsInput = it },
                                label = { Text("Hips (cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = chestInput,
                                onValueChange = { chestInput = it },
                                label = { Text("Chest (cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = armsInput,
                                onValueChange = { armsInput = it },
                                label = { Text("Arms (cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = source == "Manual Entry",
                            onClick = { source = "Manual Entry" },
                            label = { Text("Smart Scale / Manual") }
                        )
                        FilterChip(
                            selected = source == "Health Connect",
                            onClick = { source = "Health Connect" },
                            label = { Text("Health Connect") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedWeight = weightInput.toDoubleOrNull() ?: currentWeightKg
                    val parsedBodyFat = bodyFatInput.toDoubleOrNull()
                    val newMeasurements = BodyMeasurements(
                        waistCm = waistInput.toDoubleOrNull(),
                        chestCm = chestInput.toDoubleOrNull(),
                        hipsCm = hipsInput.toDoubleOrNull(),
                        armsCm = armsInput.toDoubleOrNull()
                    )
                    onConfirm(parsedWeight, source, parsedBodyFat, newMeasurements)
                },
                shape = CircleShape
            ) {
                Text("Save & Recalculate")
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
private fun BodyCompositionAndMeasurementsCard(
    profile: UserProfile,
    onLogMeasurementsClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        imageVector = Icons.Default.Straighten,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Body Composition & Measurements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = onLogMeasurementsClick,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Log", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Body Fat & BMI
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Body Fat %",
                    value = profile.bodyFatPercentage?.let { "$it%" } ?: "Not logged",
                    subtext = if (profile.healthConnectSyncEnabled) "Health Connect 2-way sync" else "Smart Scale / Calipers",
                    accentColor = if (profile.bodyFatPercentage != null) PrimaryFixedMint else MaterialTheme.colorScheme.outline
                )

                MetricBox(
                    modifier = Modifier.weight(1f),
                    label = "Body Mass Index",
                    value = "${profile.bmi}",
                    subtext = profile.bmiCategory,
                    accentColor = when (profile.bmiCategory) {
                        "Healthy Weight" -> PrimaryFixedMint
                        "Overweight" -> SecondaryAmber
                        else -> SecondaryFixedPeach
                    }
                )
            }

            // Circumferences row
            val m = profile.measurements
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Waist", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(m?.waistCm?.let { "${it.roundToInt()} cm" } ?: "--", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Chest", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(m?.chestCm?.let { "${it.roundToInt()} cm" } ?: "--", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Hips", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(m?.hipsCm?.let { "${it.roundToInt()} cm" } ?: "--", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Arms", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(m?.armsCm?.let { "${it.roundToInt()} cm" } ?: "--", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CalorieBalanceStrategyCard(
    eatBackBurnedCalories: Boolean,
    onToggleEatBack: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        imageVector = Icons.Default.DirectionsRun,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Exercise & Calorie Balance Strategy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleEatBack() }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (eatBackBurnedCalories) "Eat Back Burned Calories" else "Strict Fat Loss Deficit",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (eatBackBurnedCalories) {
                                "Burned calories from workouts are added to your daily calorie target, keeping your base deficit constant while fueling recovery."
                            } else {
                                "Daily dietary target remains fixed; burned exercise calories create a direct bonus deficit to accelerate fat loss."
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = if (eatBackBurnedCalories) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = if (eatBackBurnedCalories) "ON" else "OFF",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (eatBackBurnedCalories) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangeAvatarDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit
) {
    var urlText by remember { mutableStateOf(currentUrl) }

    val presetAvatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=300&q=80",
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=300&q=80"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Update Profile Photo", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Enter a photo image URL or pick one of the sample avatars:",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("Photo URL") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    presetAvatars.forEach { preset ->
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { urlText = preset },
                            shape = CircleShape,
                            border = if (urlText == preset) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            RemoteFoodImage(
                                url = preset,
                                fallbackText = "AV",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveUrl(urlText.trim()) },
                shape = CircleShape
            ) {
                Text("Save Photo")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
