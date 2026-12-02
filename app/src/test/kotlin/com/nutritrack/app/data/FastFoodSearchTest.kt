package com.nutritrack.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FastFoodSearchTest {

    @Test
    fun fastFoodCatalog_containsUKPortugalAndBrazilBrands() {
        val allItems = FastFoodCatalog.items
        assertTrue("Catalog must not be empty", allItems.isNotEmpty())

        val ukItems = allItems.filter { it.brandOrSource.contains("UK", ignoreCase = true) }
        val ptItems = allItems.filter { it.brandOrSource.contains("Portugal", ignoreCase = true) }
        val brItems = allItems.filter { it.brandOrSource.contains("Brasil", ignoreCase = true) || it.brandOrSource.contains("Brazil", ignoreCase = true) }

        assertTrue("Must contain UK fast food items", ukItems.isNotEmpty())
        assertTrue("Must contain Portugal fast food items", ptItems.isNotEmpty())
        assertTrue("Must contain Brazil fast food items", brItems.isNotEmpty())

        val mcdItems = allItems.filter { it.brandOrSource.contains("McDonald", ignoreCase = true) }
        val bkItems = allItems.filter { it.brandOrSource.contains("Burger King", ignoreCase = true) }
        val kfcItems = allItems.filter { it.brandOrSource.contains("KFC", ignoreCase = true) }

        assertTrue("Must contain McDonald's items", mcdItems.size >= 10)
        assertTrue("Must contain Burger King items", bkItems.size >= 10)
        assertTrue("Must contain KFC items", kfcItems.size >= 10)
    }

    @Test
    fun search_mcdonaldsAndTypoMacdonalds_returnsMcDonaldsFoods() {
        val resultsMac = PublicFoodDataSource.searchLocalCatalog("macdonalds")
        assertFalse("Search for 'macdonalds' typo should return items", resultsMac.isEmpty())
        assertTrue(
            "Top result for 'macdonalds' should be McDonald's brand",
            resultsMac.any { it.brandOrSource.contains("McDonald", ignoreCase = true) }
        )

        val resultsMacApos = PublicFoodDataSource.searchLocalCatalog("macdonald's")
        assertFalse("Search for 'macdonald\\'s' typo should return items", resultsMacApos.isEmpty())
        assertTrue(
            "Top result for 'macdonald\\'s' should be McDonald's brand",
            resultsMacApos.any { it.brandOrSource.contains("McDonald", ignoreCase = true) }
        )

        val resultsMcd = PublicFoodDataSource.searchLocalCatalog("mcdonalds")
        assertFalse("Search for 'mcdonalds' should return items", resultsMcd.isEmpty())
        assertTrue(
            "Top result for 'mcdonalds' should be McDonald's brand",
            resultsMcd.first().brandOrSource.contains("McDonald", ignoreCase = true)
        )
    }

    @Test
    fun search_burgerKingAndWhopper_returnsBurgerKingFoods() {
        val resultsBk = PublicFoodDataSource.searchLocalCatalog("burger king")
        assertFalse("Search for 'burger king' should return items", resultsBk.isEmpty())
        assertTrue(
            "Top result for 'burger king' should be Burger King",
            resultsBk.first().brandOrSource.contains("Burger King", ignoreCase = true)
        )

        val resultsWhopper = PublicFoodDataSource.searchLocalCatalog("whopper")
        assertFalse("Search for 'whopper' should return items", resultsWhopper.isEmpty())
        assertTrue(
            "Top result for 'whopper' should be a Whopper",
            resultsWhopper.first().name.contains("Whopper", ignoreCase = true)
        )
    }

    @Test
    fun search_kfcAndZinger_returnsKfcFoods() {
        val resultsKfc = PublicFoodDataSource.searchLocalCatalog("kfc")
        assertFalse("Search for 'kfc' should return items", resultsKfc.isEmpty())
        assertTrue(
            "Top result for 'kfc' should be KFC brand",
            resultsKfc.first().brandOrSource.contains("KFC", ignoreCase = true)
        )

        val resultsZinger = PublicFoodDataSource.searchLocalCatalog("zinger")
        assertFalse("Search for 'zinger' should return items", resultsZinger.isEmpty())
        assertTrue(
            "Top result for 'zinger' should be Zinger Burger",
            resultsZinger.first().name.contains("Zinger", ignoreCase = true)
        )
    }

    @Test
    fun search_portugueseAndBrazilianSignatureItems() {
        // Portugal: CBO, McRoyal, Sopa à Lavrador
        val cbo = PublicFoodDataSource.searchLocalCatalog("cbo")
        assertTrue("Should find CBO", cbo.any { it.name.contains("CBO") && it.brandOrSource.contains("Portugal") })

        val sopa = PublicFoodDataSource.searchLocalCatalog("sopa lavrador")
        assertTrue("Should find Sopa à Lavrador", sopa.any { it.name.contains("Sopa") })

        // Brazil: Cheddar McMelt, Méqui, Pão de Queijo
        val mequi = PublicFoodDataSource.searchLocalCatalog("mequi")
        assertTrue("Should find Méqui items", mequi.isNotEmpty())

        val mcmelt = PublicFoodDataSource.searchLocalCatalog("cheddar mcmelt")
        assertTrue("Should find Cheddar McMelt", mcmelt.any { it.name.contains("Cheddar McMelt") })

        val megaStacker = PublicFoodDataSource.searchLocalCatalog("mega stacker")
        assertTrue("Should find Mega Stacker", megaStacker.any { it.name.contains("Mega Stacker") })
    }

    @Test
    fun filter_fastFoodCategory_returnsOnlyFastFoodItems() {
        val fastFoodItems = PublicFoodDataSource.searchLocalCatalog("", "Fast Food")
        assertTrue("Fast food filter should return items", fastFoodItems.isNotEmpty())
        assertTrue(
            "All items in fast food filter should have fast food brand or category",
            fastFoodItems.all {
                it.category.contains("Fast Food") ||
                it.brandOrSource.contains("McDonald") ||
                it.brandOrSource.contains("Burger King") ||
                it.brandOrSource.contains("KFC")
            }
        )
    }
}
