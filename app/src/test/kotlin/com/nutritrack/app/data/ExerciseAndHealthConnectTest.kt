package com.nutritrack.app.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseAndHealthConnectTest {

    @Test
    fun exerciseType_calculatesCaloriesAccuratelyBasedOnMetsAndWeight() {
        // Running has defaultMet = 9.8
        // For a 70 kg person running 30 minutes at moderate intensity (1.0x):
        // 9.8 * 70 * (30/60) = 343 kcal
        val runningKcal = ExerciseType.RUNNING.calculateCalories(durationMinutes = 30, weightKg = 70.0)
        assertEquals(343, runningKcal)

        // For vigorous intensity (1.25x):
        // 9.8 * 1.25 * 70 * 0.5 = 428.75 -> 429 kcal
        val vigorousRunningKcal = ExerciseType.RUNNING.calculateCalories(
            durationMinutes = 30,
            weightKg = 70.0,
            intensityMultiplier = ExerciseIntensity.VIGOROUS.multiplier
        )
        assertEquals(429, vigorousRunningKcal)

        // Walking (3.8 METs) for 45 mins at 80 kg:
        // 3.8 * 80 * (45/60) = 228 kcal
        val walkingKcal = ExerciseType.WALKING.calculateCalories(durationMinutes = 45, weightKg = 80.0)
        assertEquals(228, walkingKcal)

        // Weightlifting (5.0 METs) for 60 mins at 75 kg:
        // 5.0 * 75 * 1.0 = 375 kcal
        val liftingKcal = ExerciseType.WEIGHTLIFTING.calculateCalories(durationMinutes = 60, weightKg = 75.0)
        assertEquals(375, liftingKcal)
    }

    @Test
    fun repository_logAndRemoveExercise() = runTest {
        val repo = NutriTrackRepository()
        val initialCount = repo.exerciseLogs.value.size

        val logged = repo.logExercise(
            title = "Morning Trail Run",
            exerciseType = ExerciseType.RUNNING,
            durationMinutes = 35,
            intensity = ExerciseIntensity.VIGOROUS,
            notes = "Felt great, cool weather"
        )

        val updatedLogs = repo.exerciseLogs.value
        assertEquals(initialCount + 1, updatedLogs.size)
        val found = updatedLogs.first { it.id == logged.id }
        assertEquals("Morning Trail Run", found.title)
        assertEquals(ExerciseType.RUNNING, found.exerciseType)
        assertEquals(35, found.durationMinutes)
        assertEquals(ExerciseIntensity.VIGOROUS, found.intensity)
        assertTrue(found.caloriesBurned > 0)
        assertEquals("Manual", found.source)

        // Remove
        repo.removeExerciseLog(logged.id)
        assertEquals(initialCount, repo.exerciseLogs.value.size)
    }

    @Test
    fun calorieBalance_toggleEatBackExerciseCalories() = runTest {
        val repo = NutriTrackRepository()
        assertFalse(repo.goals.value.eatBackExerciseCalories)

        // Base target: e.g. 1808 kcal
        val baseTarget = repo.goals.value.dailyCalorieTarget
        assertEquals(baseTarget, repo.goals.value.netCalorieAllowance(burnedKcal = 400))

        // Toggle on: eat back burned calories
        repo.toggleEatBackExerciseCalories()
        assertTrue(repo.goals.value.eatBackExerciseCalories)
        assertTrue(repo.userProfile.value.eatBackExerciseCalories)
        assertEquals(baseTarget + 400, repo.goals.value.netCalorieAllowance(burnedKcal = 400))

        // Toggle off: strict deficit
        repo.toggleEatBackExerciseCalories()
        assertFalse(repo.goals.value.eatBackExerciseCalories)
        assertEquals(baseTarget, repo.goals.value.netCalorieAllowance(burnedKcal = 400))
    }

    @Test
    fun bodyMeasurementsAndBodyFat_recordedAndStored() = runTest {
        val repo = NutriTrackRepository()

        repo.recordNewWeight(
            weightKg = 68.5,
            source = "Smart Scale",
            note = "Morning weigh-in",
            bodyFatPercentage = 18.2,
            measurements = BodyMeasurements(
                waistCm = 78.0,
                chestCm = 96.0,
                hipsCm = 94.0,
                armsCm = 32.5
            )
        )

        val profile = repo.userProfile.value
        assertEquals(68.5, profile.currentWeightKg, 0.01)
        assertEquals(18.2, profile.bodyFatPercentage ?: 0.0, 0.01)
        assertNotNull(profile.measurements)
        assertEquals(78.0, profile.measurements?.waistCm ?: 0.0, 0.01)
        assertEquals(96.0, profile.measurements?.chestCm ?: 0.0, 0.01)
        assertEquals(94.0, profile.measurements?.hipsCm ?: 0.0, 0.01)
        assertEquals(32.5, profile.measurements?.armsCm ?: 0.0, 0.01)

        val latestLog = profile.weightHistory.first()
        assertEquals(68.5, latestLog.weightKg, 0.01)
        assertEquals(18.2, latestLog.bodyFatPercentage ?: 0.0, 0.01)
        assertEquals(78.0, latestLog.measurements?.waistCm ?: 0.0, 0.01)
    }

    @Test
    fun backupPayload_serializesAndRestoresExerciseLogsAndMeasurements() = runTest {
        val repo = NutriTrackRepository()
        repo.logExercise(
            title = "HIIT Circuit",
            exerciseType = ExerciseType.HIIT,
            durationMinutes = 25,
            caloriesBurned = 210
        )
        repo.recordNewWeight(
            weightKg = 72.0,
            bodyFatPercentage = 19.5,
            measurements = BodyMeasurements(waistCm = 81.0)
        )

        val json = repo.exportBackupJson()
        assertTrue(json.contains("HIIT Circuit"))
        assertTrue(json.contains("19.5"))
        assertTrue(json.contains("81.0"))

        val restoredRepo = NutriTrackRepository()
        val success = restoredRepo.restoreFromBackupJson(json)
        assertTrue(success)
        assertTrue(restoredRepo.exerciseLogs.value.any { it.title == "HIIT Circuit" && it.caloriesBurned == 210 })
        assertEquals(19.5, restoredRepo.userProfile.value.bodyFatPercentage ?: 0.0, 0.01)
        assertEquals(81.0, restoredRepo.userProfile.value.measurements?.waistCm ?: 0.0, 0.01)
    }
}
