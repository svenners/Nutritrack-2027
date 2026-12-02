package com.nutritrack.app.data

import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Test
import kotlin.math.roundToInt

class RecipePortionLoggingTest {

    @Test
    fun recipe_toFoodItem_createsValidFoodItem() {
        val chicken = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_171077" }
        val rice = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_168878" }

        val recipe = Recipe(
            id = "test_chicken_rice",
            name = "Chicken & Rice Bowl",
            description = "High protein meal prep",
            totalServings = 4,
            prepTimeMinutes = 25,
            ingredients = listOf(
                RecipeIngredient(id = "1", foodItem = chicken, amountGrams = 400.0),
                RecipeIngredient(id = "2", foodItem = rice, amountGrams = 200.0)
            ),
            cookedWeightGrams = 500.0
        )

        val foodItem = recipe.toFoodItem()
        assertEquals("recipe_test_chicken_rice", foodItem.id)
        assertEquals("Chicken & Rice Bowl", foodItem.name)
        assertEquals("Recipes", foodItem.category)
        assertTrue(foodItem.isVerified)
        assertEquals(125.0, foodItem.servingWeightGrams, 0.01) // 500g cooked / 4 servings = 125g
        assertEquals(recipe.caloriesPerServing, foodItem.calories)
        assertEquals(recipe.proteinPerServing, foodItem.proteinGrams, 0.01)
    }

    @Test
    fun logRecipePortion_recordsPortionAndUpdatesTimesLogged() = runTest {
        val repo = NutriTrackRepository()
        val recipe = repo.recipes.value.first()
        val initialLogsCount = repo.loggedMeals.value.size
        val initialTimesLogged = recipe.timesLogged

        // Log 1.5 portions to Lunch
        repo.logRecipePortion(recipe = recipe, portions = 1.5, mealSlot = MealSlot.LUNCH)

        val updatedLogs = repo.loggedMeals.value
        assertEquals(initialLogsCount + 1, updatedLogs.size)

        val lastLog = updatedLogs.last()
        assertEquals(MealSlot.LUNCH, lastLog.mealSlot)
        assertEquals(recipe.id, lastLog.recipeId)
        assertEquals(1.5, lastLog.portions, 0.01)

        val expectedKcal = (recipe.caloriesPerServing * 1.5).roundToInt()
        assertEquals(expectedKcal, lastLog.totalCalories)

        // Recipe timesLogged should increment
        val updatedRecipe = repo.recipes.value.first { it.id == recipe.id }
        assertEquals(initialTimesLogged + 1, updatedRecipe.timesLogged)
    }

    @Test
    fun logRecipePortion_fractionalAndCookedWeightScaling() = runTest {
        val repo = NutriTrackRepository()
        val recipe = repo.recipes.value.first()

        // Plate portion weighed at cooked grams
        val cookedPortionGrams = 200.0
        val calculatedPortions = recipe.calculatePortionFromCookedGrams(cookedPortionGrams)

        repo.logRecipePortion(recipe = recipe, portions = calculatedPortions, mealSlot = MealSlot.DINNER)
        val dinnerLog = repo.loggedMeals.value.last()

        assertEquals(MealSlot.DINNER, dinnerLog.mealSlot)
        assertEquals(calculatedPortions, dinnerLog.portions, 0.001)
        assertTrue(dinnerLog.totalCalories > 0)
        assertTrue(dinnerLog.totalProteinGrams > 0.0)
    }

    @Test
    fun recipeIngredients_identifyNutrientContributors() {
        val chicken = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_171077" }
        val rice = PublicFoodDataSource.verifiedCatalog.first { it.id == "usda_168878" }

        val recipe = Recipe(
            id = "test_bowl",
            name = "Chicken & Rice",
            description = "High protein bowl",
            totalServings = 2,
            ingredients = listOf(
                RecipeIngredient(id = "1", foodItem = chicken, amountGrams = 200.0), // high protein (~62g)
                RecipeIngredient(id = "2", foodItem = rice, amountGrams = 200.0)    // high carbs (~56g)
            )
        )

        val portionFraction = 1.0 / recipe.totalServings // 1 serving
        val chickenProteinInPortion = (recipe.ingredients[0].proteinGrams * portionFraction)
        val riceProteinInPortion = (recipe.ingredients[1].proteinGrams * portionFraction)

        // Chicken should be the primarily responsible ingredient for protein
        assertTrue(chickenProteinInPortion > riceProteinInPortion)
        assertTrue(chickenProteinInPortion > 25.0)

        // Rice should be primarily responsible for carbs
        val chickenCarbsInPortion = (recipe.ingredients[0].carbsGrams * portionFraction)
        val riceCarbsInPortion = (recipe.ingredients[1].carbsGrams * portionFraction)
        assertTrue(riceCarbsInPortion > chickenCarbsInPortion)
        assertTrue(riceCarbsInPortion > 20.0)
    }
}
