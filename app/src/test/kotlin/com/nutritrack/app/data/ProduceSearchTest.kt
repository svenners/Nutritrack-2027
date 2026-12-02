package com.nutritrack.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProduceSearchTest {

    @Test
    fun search_onionsPlural_returnsRawOnionFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("onions")
        assertFalse("Results should not be empty for 'onions'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'onions' should be fresh raw onion, got: ${topItem.name}",
            topItem.name.contains("onion", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_onionSingular_returnsRawOnionFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("onion")
        assertFalse("Results should not be empty for 'onion'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'onion' should be fresh raw onion, got: ${topItem.name}",
            topItem.name.contains("onion", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_mushroomsPlural_returnsFreshMushroomsFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("mushrooms")
        assertFalse("Results should not be empty for 'mushrooms'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'mushrooms' should be raw mushrooms, got: ${topItem.name}",
            topItem.name.contains("mushroom", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_mushroomSingular_returnsFreshMushroomsFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("mushroom")
        assertFalse("Results should not be empty for 'mushroom'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'mushroom' should be raw mushrooms, got: ${topItem.name}",
            topItem.name.contains("mushroom", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_potatoes_returnsFreshPotatoFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("potatoes")
        assertFalse("Results should not be empty for 'potatoes'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'potatoes' should be raw potato, got: ${topItem.name}",
            topItem.name.contains("potato", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_tomatoes_returnsFreshTomatoFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("tomatoes")
        assertFalse("Results should not be empty for 'tomatoes'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'tomatoes' should be fresh tomato, got: ${topItem.name}",
            topItem.name.contains("tomato", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_garlic_returnsFreshGarlicFirst() {
        val results = PublicFoodDataSource.searchLocalCatalog("garlic")
        assertFalse("Results should not be empty for 'garlic'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'garlic' should be fresh garlic, got: ${topItem.name}",
            topItem.name.contains("garlic", ignoreCase = true) && topItem.category == "Produce"
        )
    }

    @Test
    fun search_synonymCebola_returnsOnion() {
        val results = PublicFoodDataSource.searchLocalCatalog("cebola")
        assertFalse("Results should not be empty for 'cebola'", results.isEmpty())
        val topItem = results.first()
        assertTrue(
            "Top item for 'cebola' should resolve to onion produce, got: ${topItem.name}",
            topItem.name.contains("onion", ignoreCase = true)
        )
    }

    @Test
    fun ranking_prefersProduceOverPackagedFoodWithSameWord() {
        val fakeCrispyOnions = FoodItem(
            id = "off_test_crispy_onions",
            name = "French's Crispy Fried Onions Salad Topper",
            brandOrSource = "Open Food Facts • French's",
            category = "Open Food Facts",
            calories = 580,
            proteinGrams = 6.0,
            carbsGrams = 42.0,
            fatGrams = 44.0,
            servingDescription = "30g"
        )
        val rawYellowOnion = ProduceCatalog.items.first { it.name.contains("Yellow Onion") }

        val ranked = PublicFoodDataSource.rankFoods(listOf(fakeCrispyOnions, rawYellowOnion), "onions")
        assertEquals(
            "Raw onion must rank higher than commercial fried onions",
            rawYellowOnion.id,
            ranked.first().id
        )
    }

    @Test
    fun filterCategory_produce_returnsOnlyProduce() {
        val produceItems = PublicFoodDataSource.searchLocalCatalog("", "Produce")
        assertTrue(produceItems.isNotEmpty())
        assertTrue(produceItems.all { it.category == "Produce" || it.brandOrSource.contains("Produce") })
    }
}
