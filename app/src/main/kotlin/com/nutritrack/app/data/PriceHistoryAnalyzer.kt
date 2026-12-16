package com.nutritrack.app.data

import java.text.Normalizer
import java.util.Locale
import kotlin.math.roundToInt

enum class PriceHistorySort {
    RECENT,
    PRICE_CHANGE,
    MOST_BOUGHT,
    ALPHABETICAL
}

data class PricePoint(
    val dateIso: String,
    val store: String,
    val receiptDescription: String,
    val quantity: Double,
    val unit: String,
    val unitPrice: Double,
    val netTotal: Double,
    val discount: Double,
    val currency: String,
    val receiptId: String
)

data class StorePriceStats(
    val store: String,
    val latestPrice: Double,
    val minPrice: Double,
    val avgPrice: Double,
    val purchaseCount: Int
)

data class ItemPriceHistory(
    val key: String,
    val displayName: String,
    val category: String,
    val currency: String,
    val primaryUnit: String,
    val entries: List<PricePoint>,
    val latestPrice: Double,
    val previousPrice: Double?,
    val percentChange: Double?,
    val minPrice: Double,
    val maxPrice: Double,
    val avgPrice: Double,
    val cheapestStore: String?,
    val storeBreakdown: List<StorePriceStats>,
    val searchTokens: String
) {
    val latestDateIso: String get() = entries.firstOrNull()?.dateIso.orEmpty()
    val purchaseCount: Int get() = entries.size
}

object PriceHistoryAnalyzer {

    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val NON_ALNUM_REGEX = Regex("[^a-z0-9]+")

    fun normalizeKey(text: String): String {
        val decomposed = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        val stripped = DIACRITICS_REGEX.replace(decomposed, "")
        return NON_ALNUM_REGEX.replace(stripped.lowercase(Locale.US), " ").trim()
    }

    /**
     * Groups all line items across receipts into per-product, per-currency price histories.
     */
    fun buildHistories(
        receipts: List<GroceryReceipt>,
        currencyFilter: String = "ALL",
        query: String = "",
        sort: PriceHistorySort = PriceHistorySort.RECENT
    ): List<ItemPriceHistory> {
        val grouped = linkedMapOf<String, MutableList<Pair<PricePoint, Pair<String, String>>>>()

        receipts.forEach { receipt ->
            val cur = receipt.currency.trim().uppercase(Locale.US).ifBlank { "BRL" }
            if (currencyFilter != "ALL" && !cur.equals(currencyFilter, ignoreCase = true)) {
                return@forEach
            }
            val storeLabel = receipt.shortStore.ifBlank { receipt.store }.trim().ifBlank { "Unknown Store" }
            receipt.items.forEach { item ->
                val cleanName = item.itemName.trim().ifBlank { item.receiptDescription.trim() }
                if (cleanName.isBlank()) return@forEach

                val effectiveUnitPrice = when {
                    item.unitPrice > 0.0 -> item.unitPrice
                    item.quantity > 0.0 && item.netTotal > 0.0 -> item.netTotal / item.quantity
                    item.quantity > 0.0 && item.grossTotal > 0.0 -> item.grossTotal / item.quantity
                    else -> 0.0
                }
                if (effectiveUnitPrice <= 0.0) return@forEach

                val normalizedName = normalizeKey(cleanName)
                if (normalizedName.isBlank()) return@forEach

                val groupKey = "$normalizedName|$cur"
                val point = PricePoint(
                    dateIso = receipt.dateIso.trim(),
                    store = storeLabel,
                    receiptDescription = item.receiptDescription.trim(),
                    quantity = item.quantity,
                    unit = item.unit.trim().ifBlank { "un" },
                    unitPrice = round2(effectiveUnitPrice),
                    netTotal = round2(item.netTotal),
                    discount = round2(item.discount),
                    currency = cur,
                    receiptId = receipt.id
                )
                grouped.getOrPut(groupKey) { mutableListOf() }
                    .add(point to (cleanName to item.category.trim().ifBlank { "Pantry & Condiments" }))
            }
        }

        val normalizedQuery = normalizeKey(query)
        val histories = grouped.mapNotNull { (groupKey, rawPairs) ->
            if (rawPairs.isEmpty()) return@mapNotNull null
            // Sort newest first by ISO date (YYYY-MM-DD sorts lexicographically)
            val sortedPairs = rawPairs.sortedByDescending { it.first.dateIso }
            val entries = sortedPairs.map { it.first }
            val displayName = sortedPairs.first().second.first
            val category = sortedPairs.first().second.second
            val currency = entries.first().currency
            val primaryUnit = entries.groupingBy { it.unit }.eachCount().maxByOrNull { it.value }?.key ?: "un"

            val latest = entries.first().unitPrice
            val previous = entries.getOrNull(1)?.unitPrice
            val pctChange = if (previous != null && previous > 0.0) {
                round1(((latest - previous) / previous) * 100.0)
            } else {
                null
            }

            val prices = entries.map { it.unitPrice }
            val minPrice = prices.min()
            val maxPrice = prices.max()
            val avgPrice = round2(prices.average())

            val storeBreakdown = entries
                .groupBy { it.store }
                .map { (storeName, storeEntries) ->
                    val storePrices = storeEntries.map { it.unitPrice }
                    StorePriceStats(
                        store = storeName,
                        latestPrice = storeEntries.first().unitPrice,
                        minPrice = storePrices.min(),
                        avgPrice = round2(storePrices.average()),
                        purchaseCount = storeEntries.size
                    )
                }
                .sortedBy { it.avgPrice }

            val cheapestStore = if (storeBreakdown.size >= 2) storeBreakdown.first().store else null

            val searchTokens = buildString {
                append(normalizeKey(displayName))
                append(' ')
                append(normalizeKey(category))
                entries.forEach { pt ->
                    append(' ')
                    append(normalizeKey(pt.receiptDescription))
                    append(' ')
                    append(normalizeKey(pt.store))
                }
            }

            ItemPriceHistory(
                key = groupKey,
                displayName = displayName,
                category = category,
                currency = currency,
                primaryUnit = primaryUnit,
                entries = entries,
                latestPrice = latest,
                previousPrice = previous,
                percentChange = pctChange,
                minPrice = minPrice,
                maxPrice = maxPrice,
                avgPrice = avgPrice,
                cheapestStore = cheapestStore,
                storeBreakdown = storeBreakdown,
                searchTokens = searchTokens
            )
        }.filter { item ->
            normalizedQuery.isBlank() || normalizedQuery.split(" ").all { token ->
                token.isBlank() || item.searchTokens.contains(token)
            }
        }

        return when (sort) {
            PriceHistorySort.RECENT -> histories.sortedWith(
                compareByDescending<ItemPriceHistory> { it.latestDateIso }
                    .thenByDescending { it.purchaseCount }
                    .thenBy { it.displayName.lowercase(Locale.US) }
            )
            PriceHistorySort.PRICE_CHANGE -> histories.sortedWith(
                compareByDescending<ItemPriceHistory> { it.percentChange != null }
                    .thenByDescending { kotlin.math.abs(it.percentChange ?: 0.0) }
                    .thenByDescending { it.latestDateIso }
            )
            PriceHistorySort.MOST_BOUGHT -> histories.sortedWith(
                compareByDescending<ItemPriceHistory> { it.purchaseCount }
                    .thenByDescending { it.latestDateIso }
            )
            PriceHistorySort.ALPHABETICAL -> histories.sortedBy { it.displayName.lowercase(Locale.US) }
        }
    }

    private fun round1(v: Double): Double = (v * 10.0).roundToInt() / 10.0
    private fun round2(v: Double): Double = (v * 100.0).roundToInt() / 100.0
}
