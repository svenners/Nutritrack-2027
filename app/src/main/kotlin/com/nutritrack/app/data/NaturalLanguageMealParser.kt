package com.nutritrack.app.data

import kotlin.math.roundToInt

data class ParsedMealEntry(
    val food: FoodItem,
    val portions: Double,
    val matchedPhrase: String
)

/**
 * Lightweight on-device Natural Language Meal Parser.
 * Parses phrases like "2 eggs and 150g chicken breast, 1 banana" into catalog FoodItems + portions.
 */
object NaturalLanguageMealParser {

    private val splitRegex = Regex("""(?:\s*,\s*|\s+\band\b\s+|\s*\+\s*|\n+)""", RegexOption.IGNORE_CASE)
    private val gramRegex = Regex("""^(\d+(?:\.\d+)?)\s*(g|grams?|ml|oz|fl\s*oz)\s+(?:of\s+)?(.+)$""", RegexOption.IGNORE_CASE)
    private val countRegex = Regex("""^(\d+(?:\.\d+)?|half|a|an)\s+(.+)$""", RegexOption.IGNORE_CASE)

    fun parse(
        input: String,
        catalog: List<FoodItem>
    ): List<ParsedMealEntry> {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return emptyList()

        val clauses = splitRegex.split(trimmed).map { it.trim() }.filter { it.isNotBlank() }
        val results = mutableListOf<ParsedMealEntry>()

        for (clause in clauses) {
            val gramMatch = gramRegex.find(clause)
            if (gramMatch != null) {
                val rawQty = gramMatch.groupValues[1].toDoubleOrNull() ?: 100.0
                val unit = gramMatch.groupValues[2].lowercase().replace(" ", "")
                val foodQuery = gramMatch.groupValues[3].trim()
                val grams = when (unit) {
                    "oz" -> rawQty * 28.3495
                    "floz" -> rawQty * 29.5735
                    else -> rawQty
                }
                val match = findBestFoodMatch(foodQuery, catalog)
                if (match != null) {
                    val baseGrams = match.servingWeightGrams.coerceAtLeast(1.0)
                    val portions = ((grams / baseGrams) * 100.0).roundToInt() / 100.0
                    results.add(ParsedMealEntry(match, portions.coerceAtLeast(0.05), clause))
                }
                continue
            }

            val countMatch = countRegex.find(clause)
            if (countMatch != null) {
                val countToken = countMatch.groupValues[1].lowercase()
                val qty = when (countToken) {
                    "a", "an" -> 1.0
                    "half" -> 0.5
                    else -> countToken.toDoubleOrNull() ?: 1.0
                }
                val foodQuery = countMatch.groupValues[2].trim()
                val match = findBestFoodMatch(foodQuery, catalog)
                if (match != null) {
                    results.add(ParsedMealEntry(match, qty.coerceAtLeast(0.1), clause))
                }
                continue
            }

            val match = findBestFoodMatch(clause, catalog)
            if (match != null) {
                results.add(ParsedMealEntry(match, 1.0, clause))
            }
        }
        return results
    }

    private fun findBestFoodMatch(query: String, catalog: List<FoodItem>): FoodItem? {
        val q = query.lowercase().trim()
        if (q.length < 2) return null
        val singular = if (q.endsWith("s") && q.length > 3) q.dropLast(1) else q
        val tokens = q.split(Regex("\\s+")).filter { it.length >= 2 }

        var bestItem: FoodItem? = null
        var bestScore = 0

        for (item in catalog) {
            val name = item.name.lowercase()
            var score = 0
            if (name == q || name == singular) score += 100
            else if (name.startsWith(q) || name.startsWith(singular)) score += 70
            else if (name.contains(q) || name.contains(singular)) score += 50

            if (tokens.isNotEmpty()) {
                val matchedTokens = tokens.count { tok ->
                    val singTok = if (tok.endsWith("s") && tok.length > 3) tok.dropLast(1) else tok
                    name.contains(tok) || name.contains(singTok)
                }
                if (matchedTokens == tokens.size) score += 35
                else score += matchedTokens * 10
            }

            if (score > bestScore) {
                bestScore = score
                bestItem = item
            }
        }
        return if (bestScore >= 20) bestItem else null
    }
}
