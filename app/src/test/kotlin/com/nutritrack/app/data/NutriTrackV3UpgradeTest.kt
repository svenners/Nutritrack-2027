package com.nutritrack.app.data

import com.nutritrack.app.ui.theme.UnitFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutriTrackV3UpgradeTest {

    @Test
    fun legacyV2Backup_migratesSeamlesslyWithoutDataLoss() {
        val legacyJson = """
            {
              "version": "2.10.4-rc",
              "exportedAtIso": "2026-11-15T10:00:00Z",
              "goals": { "dailyCalorieTarget": 2150 },
              "syncSettings": {
                "driveBackupPath": "Google Drive / AppData / NutriCore / backup_latest.json",
                "darkModeEnabled": true,
                "customUsdaApiKey": "SECRET_TEST_KEY"
              },
              "userProfile": { "name": "Alex" },
              "loggedMeals": [
                {
                  "id": "log_legacy_1",
                  "dateIso": "2026-11-15",
                  "mealSlot": "BREAKFAST",
                  "foodItem": {
                    "id": "usda_171705",
                    "name": "Haas Avocado",
                    "brandOrSource": "USDA",
                    "calories": 160,
                    "proteinGrams": 2.0,
                    "carbsGrams": 8.5,
                    "fatGrams": 14.7
                  },
                  "portions": 1.0
                }
              ],
              "waterIntakeByDateMl": { "2026-11-15": 1750 },
              "recipes": [],
              "shoppingList": []
            }
        """.trimIndent()

        val repo = NutriTrackRepository()
        val ok = repo.restoreFromBackupJson(legacyJson)
        assertTrue(ok)
        assertEquals(2150, repo.goals.value.dailyCalorieTarget)
        assertEquals(1, repo.loggedMeals.value.size)
        assertEquals(1750, repo.waterByDateMl.value["2026-11-15"])
        assertEquals("DARK", repo.syncSettings.value.themeMode)
        assertTrue(repo.syncSettings.value.driveBackupPath.contains("NutriTrack"))
        assertFalse(repo.syncSettings.value.driveBackupPath.contains("NutriCore"))
        assertTrue(repo.syncSettings.value.onboardingCompleted)

        // Ensure public export strips API key secret
        val publicJson = repo.exportBackupJson(includeSecrets = false)
        assertFalse(publicJson.contains("SECRET_TEST_KEY"))
    }

    @Test
    fun shoppingList_aggregatesDuplicateRecipeIngredients() {
        val repo = NutriTrackRepository()
        val salmon = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_175167" }
        val recipe = repo.addRecipe(
            name = "Salmon Bowl",
            description = "Simple bowl",
            totalServings = 2,
            prepTimeMinutes = 15,
            ingredients = listOf(RecipeIngredient("ing_s1", salmon, 200.0))
        )

        repo.addRecipeIngredientsToShoppingList(recipe)
        assertEquals(1, repo.shoppingList.value.size)
        assertEquals("200g", repo.shoppingList.value.first().quantityLabel)

        // Importing again aggregates 200g + 200g -> 400g instead of duplicating!
        repo.addRecipeIngredientsToShoppingList(recipe)
        assertEquals(1, repo.shoppingList.value.size)
        assertEquals("400g", repo.shoppingList.value.first().quantityLabel)
    }

    @Test
    fun naturalLanguageMealParser_parsesMultiItemMeal() {
        val parsed = NaturalLanguageMealParser.parse(
            "150g salmon and 100g avocado",
            PublicFoodDataSource.verifiedCatalog
        )
        assertEquals(2, parsed.size)
        assertTrue(parsed.any { it.food.name.contains("Salmon", ignoreCase = true) })
        assertTrue(parsed.any { it.food.name.contains("Avocado", ignoreCase = true) })
    }

    @Test
    fun unitFormatter_formatsMetricAndImperialAccurately() {
        assertEquals("70.0 kg", UnitFormatter.formatWeight(70.0, useMetric = true))
        assertEquals("154.3 lb", UnitFormatter.formatWeight(70.0, useMetric = false))
        assertEquals("180 cm", UnitFormatter.formatHeight(180.0, useMetric = true))
        assertEquals("5'11\"", UnitFormatter.formatHeight(180.0, useMetric = false))
        assertEquals("250ml", UnitFormatter.formatFluid(250, useMetric = true))
        assertEquals("8 fl oz", UnitFormatter.formatFluid(250, useMetric = false))
    }

    @Test
    fun fastingTimer_andUndoMealRestore_workCorrectly() {
        val repo = NutriTrackRepository()
        assertNull(repo.syncSettings.value.fastingStartEpochMs)

        repo.startFast(18)
        assertNotNull(repo.syncSettings.value.fastingStartEpochMs)
        assertEquals(18, repo.syncSettings.value.fastingTargetHours)

        repo.endFast()
        assertNull(repo.syncSettings.value.fastingStartEpochMs)

        val salmon = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_175167" }
        repo.logFood(salmon, MealSlot.DINNER, 1.0)
        val logged = repo.loggedMeals.value.last()
        repo.removeLoggedMeal(logged.id)
        assertTrue(repo.loggedMeals.value.none { it.id == logged.id })

        repo.restoreLoggedMeal(logged)
        assertTrue(repo.loggedMeals.value.any { it.id == logged.id })
    }

    @Test
    fun overviewCardsConfig_persistsThroughBackupAndRestore() {
        val repo = NutriTrackRepository()
        assertEquals(8, repo.syncSettings.value.overviewCards.visibleCount)

        val minimal = OverviewCardsConfig(
            showCalorieMacroRings = true,
            showHydration = true,
            showMicronutrients = false,
            showWeeklyCalorieBank = false,
            showFastingTimer = false,
            showAdaptiveTdeeCoach = false,
            showWeeklyRecap = false,
            showActiveExercise = false
        )
        repo.updateSyncSettings { it.copy(overviewCards = minimal) }
        assertEquals(2, repo.syncSettings.value.overviewCards.visibleCount)

        val backup = repo.exportBackupJson()
        val fresh = NutriTrackRepository()
        assertTrue(fresh.restoreFromBackupJson(backup))
        assertEquals(2, fresh.syncSettings.value.overviewCards.visibleCount)
        assertTrue(fresh.syncSettings.value.overviewCards.showCalorieMacroRings)
        assertTrue(fresh.syncSettings.value.overviewCards.showHydration)
        assertFalse(fresh.syncSettings.value.overviewCards.showFastingTimer)
    }
}
