package com.nutritrack.app.health

import android.content.Context
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.BodyFatRecord
import androidx.health.connect.client.records.ExerciseSessionRecord
import androidx.health.connect.client.records.HydrationRecord
import androidx.health.connect.client.records.NutritionRecord
import androidx.health.connect.client.records.WeightRecord
import androidx.health.connect.client.records.metadata.Metadata
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.health.connect.client.units.Energy
import androidx.health.connect.client.units.Mass
import androidx.health.connect.client.units.Percentage
import androidx.health.connect.client.units.Volume
import com.nutritrack.app.data.ExerciseLogEntry
import com.nutritrack.app.data.ExerciseType
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.roundToInt

data class HealthConnectNutritionItem(
    val id: String,
    val name: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val fiberGrams: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val startTime: Instant,
    val endTime: Instant,
    val record: NutritionRecord
)

object HealthConnectManager {

    val REQUIRED_PERMISSIONS: Set<String> = setOf(
        HealthPermission.getReadPermission(WeightRecord::class),
        HealthPermission.getWritePermission(WeightRecord::class),
        HealthPermission.getReadPermission(NutritionRecord::class),
        HealthPermission.getWritePermission(NutritionRecord::class),
        HealthPermission.getWritePermission(HydrationRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getWritePermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ExerciseSessionRecord::class),
        HealthPermission.getWritePermission(ExerciseSessionRecord::class),
        HealthPermission.getReadPermission(BodyFatRecord::class),
        HealthPermission.getWritePermission(BodyFatRecord::class)
    )

    fun isAvailable(context: Context): Boolean {
        return try {
            HealthConnectClient.getSdkStatus(context) == HealthConnectClient.SDK_AVAILABLE
        } catch (_: Exception) {
            false
        }
    }

    fun getClient(context: Context): HealthConnectClient? {
        if (!isAvailable(context)) return null
        return try {
            HealthConnectClient.getOrCreate(context)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun hasAllPermissions(context: Context): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(REQUIRED_PERMISSIONS)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun getGrantedPermissions(context: Context): Set<String> {
        val client = getClient(context) ?: return emptySet()
        return try {
            client.permissionController.getGrantedPermissions()
        } catch (_: Exception) {
            emptySet()
        }
    }

    suspend fun readLatestWeight(context: Context): Double? {
        val client = getClient(context) ?: return null
        return try {
            val now = Instant.now()
            val thirtyDaysAgo = now.minus(60, ChronoUnit.DAYS)
            val request = ReadRecordsRequest(
                recordType = WeightRecord::class,
                timeRangeFilter = TimeRangeFilter.between(thirtyDaysAgo, now),
                ascendingOrder = false,
                pageSize = 1
            )
            val response = client.readRecords(request)
            response.records.firstOrNull()?.weight?.inKilograms
        } catch (_: Exception) {
            null
        }
    }

    suspend fun writeWeight(context: Context, weightKg: Double, time: Instant = Instant.now()): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(time)
            val record = WeightRecord(
                weight = Mass.kilograms(weightKg),
                time = time,
                zoneOffset = zoneOffset,
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun readLatestBodyFat(context: Context): Double? {
        val client = getClient(context) ?: return null
        return try {
            val now = Instant.now()
            val sixtyDaysAgo = now.minus(60, ChronoUnit.DAYS)
            val request = ReadRecordsRequest(
                recordType = BodyFatRecord::class,
                timeRangeFilter = TimeRangeFilter.between(sixtyDaysAgo, now),
                ascendingOrder = false,
                pageSize = 1
            )
            val response = client.readRecords(request)
            response.records.firstOrNull()?.percentage?.value
        } catch (_: Exception) {
            null
        }
    }

    suspend fun writeBodyFat(context: Context, bodyFatPercent: Double, time: Instant = Instant.now()): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(time)
            val record = BodyFatRecord(
                percentage = Percentage(bodyFatPercent.coerceIn(3.0, 60.0)),
                time = time,
                zoneOffset = zoneOffset,
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun writeNutrition(
        context: Context,
        name: String,
        calories: Int,
        proteinGrams: Double,
        carbsGrams: Double,
        fatGrams: Double,
        fiberGrams: Double = 0.0,
        sodiumMg: Double = 0.0,
        potassiumMg: Double = 0.0,
        time: Instant = Instant.now()
    ): String? {
        val client = getClient(context) ?: return null
        return try {
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(time)
            val record = NutritionRecord(
                name = name,
                energy = Energy.kilocalories(calories.toDouble().coerceAtLeast(0.0)),
                protein = Mass.grams(proteinGrams.coerceAtLeast(0.0)),
                totalCarbohydrate = Mass.grams(carbsGrams.coerceAtLeast(0.0)),
                totalFat = Mass.grams(fatGrams.coerceAtLeast(0.0)),
                dietaryFiber = if (fiberGrams > 0) Mass.grams(fiberGrams) else null,
                sodium = if (sodiumMg > 0) Mass.milligrams(sodiumMg) else null,
                potassium = if (potassiumMg > 0) Mass.milligrams(potassiumMg) else null,
                startTime = time,
                endTime = time.plusSeconds(60),
                startZoneOffset = zoneOffset,
                endZoneOffset = zoneOffset,
                metadata = Metadata.manualEntry()
            )
            val res = client.insertRecords(listOf(record))
            res.recordIdsList.firstOrNull()
        } catch (_: Exception) {
            null
        }
    }

    suspend fun hasReadNutritionPermission(context: Context): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.contains(HealthPermission.getReadPermission(NutritionRecord::class))
        } catch (_: Exception) {
            false
        }
    }

    suspend fun readNutritionRecords(
        context: Context,
        startTime: Instant,
        endTime: Instant
    ): List<HealthConnectNutritionItem> {
        val client = getClient(context) ?: return emptyList()
        return try {
            val request = ReadRecordsRequest(
                recordType = NutritionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                ascendingOrder = false
            )
            val response = client.readRecords(request)
            response.records.map { r ->
                val cal = (r.energy?.inKilocalories ?: 0.0).roundToInt()
                val pro = r.protein?.inGrams ?: 0.0
                val carb = r.totalCarbohydrate?.inGrams ?: 0.0
                val fat = r.totalFat?.inGrams ?: 0.0
                val fiber = r.dietaryFiber?.inGrams ?: 0.0
                val sodium = r.sodium?.inMilligrams ?: 0.0
                val potassium = r.potassium?.inMilligrams ?: 0.0
                HealthConnectNutritionItem(
                    id = r.metadata.id,
                    name = r.name ?: "Logged Food",
                    calories = cal,
                    proteinGrams = pro,
                    carbsGrams = carb,
                    fatGrams = fat,
                    fiberGrams = fiber,
                    sodiumMg = sodium,
                    potassiumMg = potassium,
                    startTime = r.startTime,
                    endTime = r.endTime,
                    record = r
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun updateNutritionRecord(
        context: Context,
        existingRecord: NutritionRecord,
        name: String,
        calories: Int,
        proteinGrams: Double,
        carbsGrams: Double,
        fatGrams: Double,
        fiberGrams: Double = existingRecord.dietaryFiber?.inGrams ?: 0.0,
        sodiumMg: Double = existingRecord.sodium?.inMilligrams ?: 0.0,
        potassiumMg: Double = existingRecord.potassium?.inMilligrams ?: 0.0
    ): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val updated = NutritionRecord(
                name = name,
                energy = Energy.kilocalories(calories.toDouble().coerceAtLeast(0.0)),
                protein = Mass.grams(proteinGrams.coerceAtLeast(0.0)),
                totalCarbohydrate = Mass.grams(carbsGrams.coerceAtLeast(0.0)),
                totalFat = Mass.grams(fatGrams.coerceAtLeast(0.0)),
                dietaryFiber = if (fiberGrams > 0) Mass.grams(fiberGrams) else null,
                sodium = if (sodiumMg > 0) Mass.milligrams(sodiumMg) else null,
                potassium = if (potassiumMg > 0) Mass.milligrams(potassiumMg) else null,
                startTime = existingRecord.startTime,
                endTime = existingRecord.endTime,
                startZoneOffset = existingRecord.startZoneOffset,
                endZoneOffset = existingRecord.endZoneOffset,
                metadata = existingRecord.metadata
            )
            client.updateRecords(listOf(updated))
            true
        } catch (_: Exception) {
            // Fallback: delete old and insert new
            try {
                deleteNutritionRecord(context, existingRecord.metadata.id)
                writeNutrition(
                    context = context,
                    name = name,
                    calories = calories,
                    proteinGrams = proteinGrams,
                    carbsGrams = carbsGrams,
                    fatGrams = fatGrams,
                    fiberGrams = fiberGrams,
                    sodiumMg = sodiumMg,
                    potassiumMg = potassiumMg,
                    time = existingRecord.startTime
                ) != null
            } catch (_: Exception) {
                false
            }
        }
    }

    suspend fun deleteNutritionRecord(context: Context, recordId: String): Boolean {
        val client = getClient(context) ?: return false
        return try {
            client.deleteRecords(
                recordType = NutritionRecord::class,
                recordIdsList = listOf(recordId),
                clientRecordIdsList = emptyList()
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteNutritionRecordsForTimeRange(
        context: Context,
        startTime: Instant,
        endTime: Instant
    ): Boolean {
        val client = getClient(context) ?: return false
        return try {
            client.deleteRecords(
                recordType = NutritionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun writeHydration(
        context: Context,
        milliliters: Int,
        time: Instant = Instant.now()
    ): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(time)
            val volumeLiters = milliliters / 1000.0
            val record = HydrationRecord(
                volume = Volume.liters(volumeLiters.coerceAtLeast(0.0)),
                startTime = time,
                endTime = time.plusSeconds(60),
                startZoneOffset = zoneOffset,
                endZoneOffset = zoneOffset,
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf(record))
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun readActiveEnergyBurned(
        context: Context,
        startTime: Instant,
        endTime: Instant
    ): Double? {
        val client = getClient(context) ?: return null
        return try {
            val request = ReadRecordsRequest(
                recordType = ActiveCaloriesBurnedRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )
            val response = client.readRecords(request)
            if (response.records.isEmpty()) return null
            response.records.sumOf { it.energy.inKilocalories }
        } catch (_: Exception) {
            null
        }
    }

    fun mapExerciseTypeToHealthConnect(type: ExerciseType): Int {
        return when (type) {
            ExerciseType.RUNNING -> ExerciseSessionRecord.EXERCISE_TYPE_RUNNING
            ExerciseType.CYCLING -> ExerciseSessionRecord.EXERCISE_TYPE_BIKING
            ExerciseType.WEIGHTLIFTING -> ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING
            ExerciseType.WALKING -> ExerciseSessionRecord.EXERCISE_TYPE_WALKING
            ExerciseType.SWIMMING -> ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL
            ExerciseType.HIIT -> ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING
            ExerciseType.YOGA -> ExerciseSessionRecord.EXERCISE_TYPE_YOGA
            ExerciseType.CALISTHENICS -> ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS
            ExerciseType.ROWING -> ExerciseSessionRecord.EXERCISE_TYPE_ROWING_MACHINE
            ExerciseType.CUSTOM -> ExerciseSessionRecord.EXERCISE_TYPE_OTHER_WORKOUT
        }
    }

    fun mapHealthConnectToExerciseType(hcType: Int): ExerciseType {
        return when (hcType) {
            ExerciseSessionRecord.EXERCISE_TYPE_RUNNING -> ExerciseType.RUNNING
            ExerciseSessionRecord.EXERCISE_TYPE_BIKING -> ExerciseType.CYCLING
            ExerciseSessionRecord.EXERCISE_TYPE_STRENGTH_TRAINING -> ExerciseType.WEIGHTLIFTING
            ExerciseSessionRecord.EXERCISE_TYPE_WALKING -> ExerciseType.WALKING
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_POOL,
            ExerciseSessionRecord.EXERCISE_TYPE_SWIMMING_OPEN_WATER -> ExerciseType.SWIMMING
            ExerciseSessionRecord.EXERCISE_TYPE_HIGH_INTENSITY_INTERVAL_TRAINING -> ExerciseType.HIIT
            ExerciseSessionRecord.EXERCISE_TYPE_YOGA,
            ExerciseSessionRecord.EXERCISE_TYPE_PILATES -> ExerciseType.YOGA
            ExerciseSessionRecord.EXERCISE_TYPE_CALISTHENICS -> ExerciseType.CALISTHENICS
            ExerciseSessionRecord.EXERCISE_TYPE_ROWING_MACHINE -> ExerciseType.ROWING
            else -> ExerciseType.CUSTOM
        }
    }

    suspend fun readExerciseSessions(
        context: Context,
        startTime: Instant,
        endTime: Instant
    ): List<ExerciseLogEntry> {
        val client = getClient(context) ?: return emptyList()
        return try {
            val request = ReadRecordsRequest(
                recordType = ExerciseSessionRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime),
                ascendingOrder = false
            )
            val response = client.readRecords(request)
            val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.US).withZone(ZoneId.systemDefault())
            response.records.map { record ->
                val durationMinutes = ChronoUnit.MINUTES.between(record.startTime, record.endTime).toInt().coerceAtLeast(1)
                val type = mapHealthConnectToExerciseType(record.exerciseType)
                val calories = readActiveEnergyBurned(context, record.startTime, record.endTime)?.toInt()
                    ?: type.calculateCalories(durationMinutes, 70.0)
                ExerciseLogEntry(
                    id = record.metadata.id.ifEmpty { "hc_${record.startTime.epochSecond}" },
                    dateIso = record.startTime.atZone(ZoneId.systemDefault()).toLocalDate().toString(),
                    title = record.title?.takeIf { it.isNotBlank() } ?: type.displayName,
                    exerciseType = type,
                    durationMinutes = durationMinutes,
                    caloriesBurned = calories,
                    timestampLabel = timeFormatter.format(record.startTime),
                    source = "Health Connect",
                    healthConnectId = record.metadata.id,
                    notes = record.notes ?: ""
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun writeExerciseSession(
        context: Context,
        entry: ExerciseLogEntry,
        startTime: Instant = Instant.now().minus(entry.durationMinutes.toLong(), ChronoUnit.MINUTES),
        endTime: Instant = Instant.now()
    ): Boolean {
        val client = getClient(context) ?: return false
        return try {
            val zoneOffset = ZoneId.systemDefault().rules.getOffset(startTime)
            val endOffset = ZoneId.systemDefault().rules.getOffset(endTime)
            val sessionRecord = ExerciseSessionRecord(
                startTime = startTime,
                startZoneOffset = zoneOffset,
                endTime = endTime,
                endZoneOffset = endOffset,
                exerciseType = mapExerciseTypeToHealthConnect(entry.exerciseType),
                title = entry.title,
                notes = entry.notes.ifEmpty { null },
                metadata = Metadata.manualEntry()
            )
            val caloriesRecord = ActiveCaloriesBurnedRecord(
                startTime = startTime,
                startZoneOffset = zoneOffset,
                endTime = endTime,
                endZoneOffset = endOffset,
                energy = Energy.kilocalories(entry.caloriesBurned.toDouble().coerceAtLeast(0.0)),
                metadata = Metadata.manualEntry()
            )
            client.insertRecords(listOf<androidx.health.connect.client.records.Record>(sessionRecord, caloriesRecord))
            true
        } catch (_: Exception) {
            false
        }
    }
}
