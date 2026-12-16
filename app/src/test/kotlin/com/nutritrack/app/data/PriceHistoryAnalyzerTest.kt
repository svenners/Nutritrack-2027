package com.nutritrack.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PriceHistoryAnalyzerTest {

    private fun sampleReceipts(): List<GroceryReceipt> = listOf(
        GroceryReceipt(
            id = "r1",
            dateIso = "2026-11-10",
            store = "Supermercado Zona Sul (Loja 12)",
            shortStore = "Zona Sul - Leme",
            currency = "BRL",
            grossSubtotal = 50.0,
            discounts = 0.0,
            netPaid = 50.0,
            items = listOf(
                ReceiptLineItem(
                    id = "i1",
                    receiptDescription = "CARNE MOIDA PATINHO",
                    itemName = "Ground Beef",
                    category = "Meat & Poultry",
                    quantity = 1.0,
                    unit = "kg",
                    unitPrice = 40.0,
                    grossTotal = 40.0,
                    discount = 0.0,
                    netTotal = 40.0
                ),
                ReceiptLineItem(
                    id = "i2",
                    receiptDescription = "CAFE PILAO",
                    itemName = "Café Pilão",
                    category = "Coffee & Breakfast",
                    quantity = 1.0,
                    unit = "un",
                    unitPrice = 10.0,
                    grossTotal = 10.0,
                    discount = 0.0,
                    netTotal = 10.0
                )
            )
        ),
        GroceryReceipt(
            id = "r2",
            dateIso = "2026-12-05",
            store = "Pão de Açúcar",
            shortStore = "Pão de Açúcar",
            currency = "BRL",
            grossSubtotal = 44.0,
            discounts = 0.0,
            netPaid = 44.0,
            items = listOf(
                ReceiptLineItem(
                    id = "i3",
                    receiptDescription = "PATINHO MOIDO",
                    itemName = "ground beef ",
                    category = "Meat & Poultry",
                    quantity = 1.0,
                    unit = "kg",
                    unitPrice = 44.0,
                    grossTotal = 44.0,
                    discount = 0.0,
                    netTotal = 44.0
                )
            )
        ),
        GroceryReceipt(
            id = "r3",
            dateIso = "2026-12-10",
            store = "Continente",
            shortStore = "Continente - Porto",
            currency = "EUR",
            grossSubtotal = 9.5,
            discounts = 0.0,
            netPaid = 9.5,
            items = listOf(
                ReceiptLineItem(
                    id = "i4",
                    receiptDescription = "CARNE PICADA",
                    itemName = "Ground Beef",
                    category = "Meat & Poultry",
                    quantity = 1.0,
                    unit = "kg",
                    unitPrice = 9.5,
                    grossTotal = 9.5,
                    discount = 0.0,
                    netTotal = 9.5
                )
            )
        )
    )

    @Test
    fun groupsByNormalizedItemAndCurrencySeparately() {
        val histories = PriceHistoryAnalyzer.buildHistories(sampleReceipts())
        assertEquals(3, histories.size)

        val beefBrl = histories.first { it.key == "ground beef|BRL" }
        assertEquals(2, beefBrl.purchaseCount)
        assertEquals(44.0, beefBrl.latestPrice, 0.001)
        assertEquals(40.0, beefBrl.previousPrice ?: 0.0, 0.001)
        assertEquals(10.0, beefBrl.percentChange ?: 0.0, 0.001)
        assertEquals(40.0, beefBrl.minPrice, 0.001)
        assertEquals(44.0, beefBrl.maxPrice, 0.001)
        assertEquals(42.0, beefBrl.avgPrice, 0.001)
        assertEquals("Zona Sul - Leme", beefBrl.cheapestStore)

        val beefEur = histories.first { it.key == "ground beef|EUR" }
        assertEquals(1, beefEur.purchaseCount)
        assertNull(beefEur.percentChange)
        assertNull(beefEur.cheapestStore)
    }

    @Test
    fun accentInsensitiveSearchMatchesNameStoreAndReceiptDescription() {
        val byAccent = PriceHistoryAnalyzer.buildHistories(sampleReceipts(), query = "cafe pilao")
        assertEquals(1, byAccent.size)
        assertEquals("Café Pilão", byAccent.first().displayName)

        val byStore = PriceHistoryAnalyzer.buildHistories(sampleReceipts(), query = "continente")
        assertEquals(1, byStore.size)
        assertEquals("EUR", byStore.first().currency)

        val byRawDesc = PriceHistoryAnalyzer.buildHistories(sampleReceipts(), query = "patinho")
        assertEquals(1, byRawDesc.size)
        assertEquals("BRL", byRawDesc.first().currency)
    }

    @Test
    fun sortsByPriceChangeAndMostBought() {
        val byChange = PriceHistoryAnalyzer.buildHistories(sampleReceipts(), sort = PriceHistorySort.PRICE_CHANGE)
        assertEquals("ground beef|BRL", byChange.first().key)

        val byCount = PriceHistoryAnalyzer.buildHistories(sampleReceipts(), sort = PriceHistorySort.MOST_BOUGHT)
        assertEquals("ground beef|BRL", byCount.first().key)
        assertTrue(byCount.first().purchaseCount >= byCount.last().purchaseCount)
    }
}
