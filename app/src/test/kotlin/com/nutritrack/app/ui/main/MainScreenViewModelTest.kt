package com.nutritrack.app.ui.main

import com.nutritrack.app.data.DataRepository
import com.nutritrack.app.data.MealSlot
import com.nutritrack.app.data.NutriTrackRepository
import com.nutritrack.app.data.PublicFoodDataSource
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MainScreenViewModelTest {
    @Test
    fun uiState_initiallyLoading() = runTest {
        val viewModel = MainScreenViewModel(FakeMyModelRepository())
        assertEquals(viewModel.uiState.first(), MainScreenUiState.Loading)
    }

    @Test
    fun repository_recordsMacrosAndMicrosAndRepeatsMeals() = runTest {
        val repo = NutriTrackRepository()
        val initialCount = repo.loggedMeals.value.size
        val salmon = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_175167" }

        repo.logFood(food = salmon, mealSlot = MealSlot.DINNER, portions = 1.5)
        val updatedMeals = repo.loggedMeals.value
        assertEquals(initialCount + 1, updatedMeals.size)

        val loggedDinner = updatedMeals.last()
        assertEquals(312, loggedDinner.totalCalories) // 208 * 1.5
        assertEquals(33.0, loggedDinner.totalProteinGrams, 0.01)
        assertTrue(loggedDinner.totalMicros.vitaminDMcg > 20.0)

        // Repeat at will
        repo.repeatLoggedMeal(loggedDinner)
        assertEquals(initialCount + 2, repo.loggedMeals.value.size)

        // Log by grams (e.g. 75g of 150g salmon fillet = 0.5 portions = 104 kcal)
        repo.logFoodByGrams(food = salmon, mealSlot = MealSlot.DINNER, grams = 75.0)
        val loggedByGrams = repo.loggedMeals.value.last()
        assertEquals(0.5, loggedByGrams.portions, 0.01)
        assertEquals(75.0, loggedByGrams.totalWeightGrams, 0.01)
        assertEquals(104, loggedByGrams.totalCalories)

        // Edit logged quantity to 300g (2.0 portions = 416 kcal)
        repo.updateLoggedMealQuantity(logId = loggedByGrams.id, portions = 2.0)
        val updatedEntry = repo.loggedMeals.value.last()
        assertEquals(300.0, updatedEntry.totalWeightGrams, 0.01)
        assertEquals(416, updatedEntry.totalCalories)
    }

    @Test
    fun repository_portionsRecipesAndImportsToShoppingList() = runTest {
        val repo = NutriTrackRepository()
        val chicken = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_171077" }
        val recipe = repo.addRecipe(
            name = "Test Chicken Prep",
            description = "High protein meal prep",
            totalServings = 2,
            prepTimeMinutes = 15,
            ingredients = listOf(
                com.nutritrack.app.data.RecipeIngredient("ing_1", chicken, 300.0, "2 breasts")
            )
        )
        val initialMealsCount = repo.loggedMeals.value.size
        val initialShopCount = repo.shoppingList.value.size

        // Portion out 0.5 serving of a recipe batch
        repo.logRecipePortion(recipe = recipe, portions = 0.5, mealSlot = MealSlot.DINNER)
        assertEquals(initialMealsCount + 1, repo.loggedMeals.value.size)

        // Add recipe ingredients to shopping list
        repo.addRecipeIngredientsToShoppingList(recipe)
        assertEquals(initialShopCount + recipe.ingredients.size, repo.shoppingList.value.size)
    }

    @Test
    fun publicCatalog_supportsTextAndBarcodeSearch() = runTest {
        val textHits = PublicFoodDataSource.searchLocalCatalog("Avocado")
        assertTrue(textHits.isNotEmpty())
        assertEquals("Haas Avocado", textHits.first().name)

        val barcodeHits = PublicFoodDataSource.searchLocalCatalog("7394376616228")
        assertTrue(barcodeHits.isNotEmpty())
        assertEquals("Oat Milk Barista Edition", barcodeHits.first().name)
    }

    @Test
    fun googleDriveBackup_serializesAndRestoresFullState() = runTest {
        val repo = NutriTrackRepository()
        val salmon = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_175167" }
        val addedFav = repo.toggleFavoriteFood(salmon)
        assertTrue(addedFav)
        assertTrue(repo.isFavoriteFood(salmon.id))

        repo.addWater(500)
        repo.addShoppingItem("Organic Kale", "2 bunches", "Produce")
        val exportedJson = repo.exportBackupJson()
        assertNotNull(exportedJson)
        assertTrue(exportedJson.contains("Organic Kale"))

        val freshRepo = NutriTrackRepository()
        val restored = freshRepo.restoreFromBackupJson(exportedJson)
        assertTrue(restored)
        assertTrue(freshRepo.shoppingList.value.any { it.name == "Organic Kale" })
        assertTrue(freshRepo.isFavoriteFood(salmon.id))
    }

    @Test
    fun repository_recordsAndDeletesPastWeightLogs() = runTest {
        val repo = NutriTrackRepository()
        repo.recordNewWeight(75.0, source = "Scale A", note = "First weigh-in")
        val initialHistory = repo.userProfile.value.weightHistory
        assertTrue(initialHistory.isNotEmpty())
        val firstEntry = initialHistory.first()
        assertEquals(75.0, firstEntry.weightKg)

        // Add a second weigh-in entry manually
        val manualEntry = com.nutritrack.app.data.WeightLogEntry(
            id = "w_past_123",
            dateIso = "2026-11-01",
            weightKg = 73.5,
            source = "Scale B",
            note = "Old check-in"
        )
        repo.updateUserProfile(
            repo.userProfile.value.copy(
                weightHistory = listOf(firstEntry, manualEntry)
            )
        )
        assertEquals(2, repo.userProfile.value.weightHistory.size)

        // Delete the past entry
        val deleted = repo.deleteWeightLog("w_past_123")
        assertTrue(deleted)
        assertEquals(1, repo.userProfile.value.weightHistory.size)
        assertTrue(repo.userProfile.value.weightHistory.none { it.id == "w_past_123" })
        assertEquals(75.0, repo.userProfile.value.currentWeightKg)

        // Now delete the remaining entry
        val deletedLast = repo.deleteWeightLog(firstEntry.id)
        assertTrue(deletedLast)
        assertEquals(0, repo.userProfile.value.weightHistory.size)
    }

    @Test
    fun repository_createsFavoriteWithoutLoggingToDiary() = runTest {
        val repo = NutriTrackRepository()
        val initialMealsCount = repo.loggedMeals.value.size
        val customFav = com.nutritrack.app.data.FoodItem(
            id = "custom_fav_999",
            name = "Morning Matcha Protein Shake",
            brandOrSource = "Homemade",
            category = "Beverage",
            calories = 180,
            proteinGrams = 24.0,
            carbsGrams = 8.0,
            fatGrams = 3.5,
            servingDescription = "1 large shaker (400ml)",
            servingWeightGrams = 400.0
        )

        // Create favorite without logging
        repo.createAndAddFavorite(customFav)

        // Confirm it was added to favorites and custom foods
        assertTrue(repo.isFavoriteFood(customFav.id))
        assertTrue(repo.favoriteFoods.value.any { it.id == customFav.id })
        assertTrue(repo.customFoods.value.any { it.id == customFav.id })

        // Assert strictly that no meal was logged in the diary
        assertEquals(initialMealsCount, repo.loggedMeals.value.size)
    }

    @Test
    fun repository_containsDefaultRecipesAndFavorites() = runTest {
        val repo = NutriTrackRepository()
        
        // Verify default recipes
        val recipes = repo.recipes.value
        assertTrue(recipes.size >= 2)
        val riceLentils = recipes.firstOrNull { it.name == "Rice Quinoa Lentils" }
        assertNotNull(riceLentils)
        assertEquals(1, riceLentils?.totalServings)
        assertEquals(127, riceLentils?.batchCalories)

        val morningYoghurt = recipes.firstOrNull { it.name == "Morning yoghurt" }
        assertNotNull(morningYoghurt)
        assertEquals(1, morningYoghurt?.totalServings)
        assertEquals(535, morningYoghurt?.batchCalories)

        // Verify default favorites
        val favs = repo.favoriteFoods.value
        assertTrue("Favorites should contain imported defaults", favs.size >= 50)
        assertTrue(favs.any { it.name == "Ajinomoto Pork Gyoza" })
        assertTrue(favs.any { it.name == "Iogurte Grego Ligeiro (Mimosa)" })
        assertTrue(favs.any { it.barcode == "5601009957668" })

        // Verify catalog search finds items by text and barcode
        val gyozaSearch = com.nutritrack.app.data.PublicFoodDataSource.searchLocalCatalog("Ajinomoto Pork Gyoza")
        assertTrue(gyozaSearch.isNotEmpty())

        val barcodeSearch = com.nutritrack.app.data.PublicFoodDataSource.searchLocalCatalog("5601009957668")
        assertTrue(barcodeSearch.isNotEmpty())
        assertEquals("Pizza Presunto Serrano (Pingo Doce)", barcodeSearch.first().name)
    }
}

private class FakeMyModelRepository : DataRepository {
    override val data: Flow<List<String>> = flow { emit(listOf("Sample")) }
}
