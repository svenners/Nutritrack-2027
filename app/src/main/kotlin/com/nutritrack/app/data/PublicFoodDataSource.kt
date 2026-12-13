package com.nutritrack.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.Normalizer
import kotlin.math.roundToInt

enum class UsdaHealthStatus {
    ONLINE,        // 200 OK, returning results
    RATE_LIMITED,  // 429 Too Many Requests (Demo key limit reached or custom key limit reached)
    UNAUTHORIZED,  // 403 Forbidden (Invalid custom key)
    ERROR,         // Network / Timeout / 500 error
    IDLE           // Waiting for first query
}

data class UsdaStatus(
    val status: UsdaHealthStatus = UsdaHealthStatus.IDLE,
    val httpCode: Int = 0,
    val lastCheckedTimestamp: Long = 0L,
    val lastResultCount: Int = 0,
    val message: String = "Standby (queries active on search)",
    val activeKeyIsCustom: Boolean = false
)

/**
 * Connects to publicly available, free nutrition databases:
 * 1. Open Food Facts API (https://world.openfoodfacts.org & https://br.openfoodfacts.org) for barcode & text search (CC-BY-SA / ODbL).
 * 2. USDA FoodData Central Public API (Public Domain CC0).
 * 3. Built-in verified offline catalog of USDA, Open Food Facts, and Brazilian / Zona Sul items for instant/offline lookup.
 */
object PublicFoodDataSource {

    private val _usdaStatus = MutableStateFlow(UsdaStatus())
    val usdaStatus: StateFlow<UsdaStatus> = _usdaStatus.asStateFlow()

    @Volatile
    var customApiKey: String? = null

    val verifiedCatalog: List<FoodItem> by lazy {
        BrazilFoodsCatalog.items + ProduceCatalog.items + RawFoodsCatalog.items + FastFoodCatalog.items + listOf(
        FoodItem(
            id = "usda_171705",
            name = "Haas Avocado",
            brandOrSource = "USDA FoodData • #171705",
            barcode = "0033383702018",
            servingDescription = "100g",
            servingWeightGrams = 100.0,
            calories = 160,
            proteinGrams = 2.0,
            carbsGrams = 8.5,
            fatGrams = 14.7,
            micros = Micronutrients(
                fiberGrams = 6.7,
                sodiumMg = 7.0,
                potassiumMg = 485.0,
                vitaminCMg = 10.0,
                vitaminDMcg = 0.0,
                calciumMg = 12.0,
                ironMg = 0.6,
                magnesiumMg = 29.0,
                zincMg = 0.6
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Produce",
            imageUrl = "https://images.unsplash.com/photo-1523049673857-eb18f1d7b578?w=200&q=80"
        ),
        FoodItem(
            id = "off_7394376616228",
            name = "Oat Milk Barista Edition",
            brandOrSource = "Open Food Facts • Oatly",
            barcode = "7394376616228",
            servingDescription = "240ml",
            servingWeightGrams = 240.0,
            calories = 130,
            proteinGrams = 3.0,
            carbsGrams = 16.0,
            fatGrams = 5.0,
            micros = Micronutrients(
                fiberGrams = 2.0,
                sodiumMg = 100.0,
                potassiumMg = 390.0,
                vitaminCMg = 0.0,
                vitaminDMcg = 3.6,
                calciumMg = 350.0,
                ironMg = 0.4,
                vitaminB12Mcg = 1.2
            ),
            nutriScore = "B",
            isVerified = true,
            category = "Dairy & Plant Milk",
            imageUrl = "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=200&q=80"
        ),
        FoodItem(
            id = "usda_175167",
            name = "Grilled Salmon Fillet",
            brandOrSource = "USDA FoodData • #175167",
            barcode = "0020145000003",
            servingDescription = "150g fillet",
            servingWeightGrams = 150.0,
            calories = 208,
            proteinGrams = 22.0,
            carbsGrams = 0.0,
            fatGrams = 12.0,
            micros = Micronutrients(
                fiberGrams = 0.0,
                sodiumMg = 90.0,
                potassiumMg = 620.0,
                vitaminCMg = 0.0,
                vitaminDMcg = 14.2,
                calciumMg = 18.0,
                ironMg = 0.8,
                magnesiumMg = 45.0,
                vitaminB12Mcg = 4.2
            ),
            nutriScore = "A",
            isVerified = true,
            category = "High Protein",
            imageUrl = "https://images.unsplash.com/photo-1519708227418-c8fd9a32b7a2?w=200&q=80"
        ),
        FoodItem(
            id = "off_0855120003001",
            name = "Organic Rolled Oats",
            brandOrSource = "Open Food Facts • Purely Elizabeth",
            barcode = "0855120003001",
            servingDescription = "1 Serving (45g)",
            servingWeightGrams = 45.0,
            calories = 170,
            proteinGrams = 5.0,
            carbsGrams = 27.0,
            fatGrams = 3.0,
            micros = Micronutrients(
                fiberGrams = 5.0,
                sodiumMg = 0.0,
                potassiumMg = 190.0,
                vitaminCMg = 0.0,
                vitaminDMcg = 0.0,
                calciumMg = 200.0,
                ironMg = 1.8,
                magnesiumMg = 65.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Breakfast",
            imageUrl = "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=200&q=80"
        ),
        FoodItem(
            id = "usda_170894",
            name = "Greek Yogurt Bowl",
            brandOrSource = "USDA Verified • Nonfat Plain + Berries & Chia",
            barcode = "0052159001124",
            servingDescription = "1 bowl (250g)",
            servingWeightGrams = 250.0,
            calories = 480,
            proteinGrams = 34.0,
            carbsGrams = 42.0,
            fatGrams = 11.0,
            micros = Micronutrients(
                fiberGrams = 9.0,
                sodiumMg = 320.0,
                potassiumMg = 540.0,
                vitaminCMg = 38.0,
                vitaminDMcg = 4.5,
                calciumMg = 420.0,
                ironMg = 3.2,
                magnesiumMg = 85.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Breakfast"
        ),
        FoodItem(
            id = "usda_171477",
            name = "Quinoa Chicken Salad",
            brandOrSource = "USDA Verified • Avocado & Pumpkin Seeds",
            barcode = "0041383090127",
            servingDescription = "1 bowl (380g)",
            servingWeightGrams = 380.0,
            calories = 620,
            proteinGrams = 52.0,
            carbsGrams = 48.0,
            fatGrams = 22.0,
            micros = Micronutrients(
                fiberGrams = 14.0,
                sodiumMg = 980.0,
                potassiumMg = 1180.0,
                vitaminCMg = 64.0,
                vitaminDMcg = 4.5,
                calciumMg = 320.0,
                ironMg = 8.4,
                magnesiumMg = 160.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "High Protein"
        ),
        FoodItem(
            id = "usda_170567",
            name = "Raw California Almonds",
            brandOrSource = "USDA FoodData • #170567",
            barcode = "0041570054161",
            servingDescription = "30g (approx 23 nuts)",
            servingWeightGrams = 30.0,
            calories = 180,
            proteinGrams = 6.0,
            carbsGrams = 6.0,
            fatGrams = 15.0,
            micros = Micronutrients(
                fiberGrams = 5.0,
                sodiumMg = 150.0,
                potassiumMg = 380.0,
                vitaminCMg = 2.0,
                vitaminDMcg = 0.0,
                calciumMg = 180.0,
                ironMg = 2.6,
                magnesiumMg = 80.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Nuts & Seeds"
        ),
        FoodItem(
            id = "usda_171077",
            name = "Grilled Chicken Breast",
            brandOrSource = "USDA FoodData • #171077",
            barcode = "0021130123452",
            servingDescription = "150g cooked",
            servingWeightGrams = 150.0,
            calories = 248,
            proteinGrams = 46.5,
            carbsGrams = 0.0,
            fatGrams = 5.4,
            micros = Micronutrients(
                fiberGrams = 0.0,
                sodiumMg = 110.0,
                potassiumMg = 385.0,
                vitaminCMg = 0.0,
                vitaminDMcg = 0.3,
                calciumMg = 22.0,
                ironMg = 1.5,
                magnesiumMg = 44.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "High Protein"
        ),
        FoodItem(
            id = "usda_168878",
            name = "Cooked Tricolor Quinoa",
            brandOrSource = "USDA FoodData • #168878",
            barcode = "0039978003409",
            servingDescription = "185g (1 cup)",
            servingWeightGrams = 185.0,
            calories = 222,
            proteinGrams = 8.1,
            carbsGrams = 39.4,
            fatGrams = 3.6,
            micros = Micronutrients(
                fiberGrams = 5.2,
                sodiumMg = 13.0,
                potassiumMg = 318.0,
                vitaminCMg = 0.0,
                vitaminDMcg = 0.0,
                calciumMg = 31.0,
                ironMg = 2.8,
                magnesiumMg = 118.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Grains"
        ),
        FoodItem(
            id = "usda_168462",
            name = "Organic Baby Spinach",
            brandOrSource = "USDA FoodData • #168462",
            barcode = "0032601020309",
            servingDescription = "100g fresh",
            servingWeightGrams = 100.0,
            calories = 23,
            proteinGrams = 2.9,
            carbsGrams = 3.6,
            fatGrams = 0.4,
            micros = Micronutrients(
                fiberGrams = 2.2,
                sodiumMg = 79.0,
                potassiumMg = 558.0,
                vitaminCMg = 28.1,
                vitaminDMcg = 0.0,
                calciumMg = 99.0,
                ironMg = 2.7,
                magnesiumMg = 79.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Produce"
        ),
        FoodItem(
            id = "usda_173944",
            name = "Fresh Blueberries",
            brandOrSource = "USDA FoodData • #173944",
            barcode = "0033383222011",
            servingDescription = "100g",
            servingWeightGrams = 100.0,
            calories = 57,
            proteinGrams = 0.7,
            carbsGrams = 14.5,
            fatGrams = 0.3,
            micros = Micronutrients(
                fiberGrams = 2.4,
                sodiumMg = 1.0,
                potassiumMg = 77.0,
                vitaminCMg = 9.7,
                vitaminDMcg = 0.0,
                calciumMg = 6.0,
                ironMg = 0.3
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Breakfast"
        ),
        FoodItem(
            id = "usda_170554",
            name = "Organic Chia Seeds",
            brandOrSource = "USDA FoodData • #170554",
            barcode = "0852969001029",
            servingDescription = "28g (2 tbsp)",
            servingWeightGrams = 28.0,
            calories = 138,
            proteinGrams = 4.7,
            carbsGrams = 12.0,
            fatGrams = 8.7,
            micros = Micronutrients(
                fiberGrams = 9.8,
                sodiumMg = 5.0,
                potassiumMg = 115.0,
                vitaminCMg = 0.5,
                vitaminDMcg = 0.0,
                calciumMg = 179.0,
                ironMg = 2.2,
                magnesiumMg = 95.0
            ),
            nutriScore = "A",
            isVerified = true,
            category = "Breakfast"
        )
    ) + DefaultEntries.defaultFavoriteFoods }

    /**
     * Normalizes a search query into stemmed tokens and synonyms to handle plurals
     * (e.g. "onions" -> "onion", "mushrooms" -> "mushroom", "potatoes" -> "potato")
     * as well as common culinary and multilingual terms (e.g. "cebola" -> "onion").
     */
    fun normalizeFoodSearchTokens(query: String): List<String> {
        val clean = query.trim().lowercase()
        if (clean.isEmpty()) return emptyList()
        val tokens = mutableSetOf(clean)
        val cleanNoQuotes = clean.replace("'", "").replace("’", "")
        tokens.add(cleanNoQuotes)

        for (token in clean.split(Regex("[\\s,]+"))) {
            if (token.length < 3) continue
            tokens.add(token)
            val stripped = token.replace("'", "").replace("’", "")
            tokens.add(stripped)
            when {
                stripped.endsWith("ies") && stripped.length > 4 -> {
                    tokens.add(stripped.dropLast(3) + "y") // berries -> berry
                }
                stripped.endsWith("es") && (stripped.endsWith("shes") || stripped.endsWith("ches") || stripped.endsWith("xes") || stripped.endsWith("zes") || stripped.endsWith("toes") || stripped.endsWith("soes")) -> {
                    tokens.add(stripped.dropLast(2)) // tomatoes -> tomato, potatoes -> potato
                }
                stripped.endsWith("s") && !stripped.endsWith("ss") -> {
                    tokens.add(stripped.dropLast(1)) // onions -> onion, mushrooms -> mushroom, carrots -> carrot
                }
            }
        }

        // Common produce culinary & multilingual synonyms
        if (tokens.any { it in setOf("onion", "onions", "cebola", "cebolas") }) {
            tokens.addAll(listOf("onion", "onions", "yellow onion", "cebola"))
        }
        if (tokens.any { it in setOf("mushroom", "mushrooms", "cogumelo", "cogumelos", "champignon") }) {
            tokens.addAll(listOf("mushroom", "mushrooms", "button mushroom", "cogumelo", "cogumelos"))
        }
        if (tokens.any { it in setOf("potato", "potatoes", "batata", "batatas") }) {
            tokens.addAll(listOf("potato", "potatoes", "batata"))
        }
        if (tokens.any { it in setOf("tomato", "tomatoes", "tomate", "tomates") }) {
            tokens.addAll(listOf("tomato", "tomatoes", "tomate"))
        }
        if (tokens.any { it in setOf("garlic", "alho") }) {
            tokens.addAll(listOf("garlic", "alho"))
        }
        if (tokens.any { it in setOf("scallion", "scallions", "spring onion", "spring onions") }) {
            tokens.addAll(listOf("green onion", "scallion", "scallions", "spring onion"))
        }
        if (tokens.any { it in setOf("carrot", "carrots", "cenoura", "cenouras") }) {
            tokens.addAll(listOf("carrot", "carrots", "cenoura"))
        }
        if (tokens.any { it in setOf("cucumber", "cucumbers", "pepino", "pepinos") }) {
            tokens.addAll(listOf("cucumber", "cucumbers", "pepino"))
        }
        if (tokens.any { it in setOf("pepper", "peppers", "bell pepper", "bell peppers", "pimento", "pimentao") }) {
            tokens.addAll(listOf("pepper", "peppers", "bell pepper", "pimento"))
        }
        if (tokens.any { it in setOf("apple", "apples", "maca", "macas") }) {
            tokens.addAll(listOf("apple", "apples", "maca"))
        }
        if (tokens.any { it in setOf("banana", "bananas") }) {
            tokens.addAll(listOf("banana", "bananas"))
        }

        // Meat, poultry, fish & seafood synonyms
        if (tokens.any { it in setOf("meat", "beef", "steak", "ground beef", "mince", "ribeye", "sirloin") }) {
            tokens.addAll(listOf("beef", "steak", "meat", "ribeye", "sirloin", "ground beef"))
        }
        if (tokens.any { it in setOf("chicken", "poultry", "frango", "breast", "thigh") }) {
            tokens.addAll(listOf("chicken", "breast", "thigh", "wings", "drumstick", "frango"))
        }
        if (tokens.any { it in setOf("turkey", "peru") }) {
            tokens.addAll(listOf("turkey", "turkey breast", "ground turkey"))
        }
        if (tokens.any { it in setOf("pork", "porco", "bacon", "chop") }) {
            tokens.addAll(listOf("pork", "pork chops", "pork tenderloin", "bacon"))
        }
        if (tokens.any { it in setOf("fish", "seafood", "peixe", "salmon", "salmao", "tuna", "cod", "tilapia") }) {
            tokens.addAll(listOf("fish", "salmon", "tuna", "cod", "halibut", "tilapia", "trout", "mackerel", "peixe"))
        }
        if (tokens.any { it in setOf("shrimp", "prawn", "prawns", "camarao", "scallop", "scallops", "crab", "lobster") }) {
            tokens.addAll(listOf("shrimp", "prawn", "scallop", "crab", "lobster", "calamari", "camarao"))
        }

        // Fast Food brands & iconic chain items (UK, Portugal, Brazil)
        val hasMcd = tokens.any {
            val s = it.replace("'", "").replace("’", "")
            s in setOf("mcdonalds", "macdonalds", "mcdonald", "macdonald", "mcdo", "mequi", "méqui")
        }
        if (hasMcd) {
            tokens.addAll(listOf("mcdonald's", "mcdonalds", "macdonald's", "macdonalds", "mcdonald", "mequi", "méqui"))
        }

        val hasBk = tokens.any {
            val s = it.replace("'", "").replace("’", "")
            s in setOf("burger king", "burgerking", "bk", "whopper")
        }
        if (hasBk) {
            tokens.addAll(listOf("burger king", "bk", "whopper"))
        }

        val hasKfc = tokens.any {
            val s = it.replace("'", "").replace("’", "")
            s in setOf("kfc", "kentucky", "kentucky fried chicken")
        }
        if (hasKfc) {
            tokens.addAll(listOf("kfc", "kentucky fried chicken"))
        }

        if (tokens.any { it in setOf("whopper") }) {
            tokens.addAll(listOf("whopper", "burger king"))
        }
        if (tokens.any { it in setOf("big mac", "bigmac") }) {
            tokens.addAll(listOf("big mac", "mcdonald's"))
        }
        if (tokens.any { it in setOf("cbo") }) {
            tokens.addAll(listOf("cbo", "mcdonald's"))
        }
        if (tokens.any { it in setOf("zinger") }) {
            tokens.addAll(listOf("zinger", "kfc"))
        }
        if (tokens.any { it in setOf("boxmaster") }) {
            tokens.addAll(listOf("boxmaster", "kfc"))
        }
        if (tokens.any { it in setOf("mcnuggets", "mcnugget") }) {
            tokens.addAll(listOf("mcnuggets", "mcdonald's"))
        }
        if (tokens.any { it in setOf("stacker") }) {
            tokens.addAll(listOf("stacker", "burger king"))
        }

        return tokens.toList()
    }

    /**
     * Scores a food item against query tokens to prioritize simple whole foods, fresh produce,
     * or dedicated brand matches over unrelated commercial products.
     */
    fun scoreFoodItem(item: FoodItem, rawQuery: String, tokens: List<String>): Double {
        val lowerName = item.name.lowercase()
        val lowerBrand = item.brandOrSource.lowercase()
        val clean = rawQuery.trim().lowercase()
        var score = 0.0

        val isProduce = item.category.equals("Produce", ignoreCase = true) ||
            item.brandOrSource.contains("Whole Produce", ignoreCase = true)
        val isFastFood = item.category.contains("Fast Food", ignoreCase = true) ||
            item.brandOrSource.contains("McDonald", ignoreCase = true) ||
            item.brandOrSource.contains("Burger King", ignoreCase = true) ||
            item.brandOrSource.contains("KFC", ignoreCase = true)

        // Exact full name match
        if (lowerName == clean) {
            score += 2500.0
        }

        for (t in tokens) {
            if (t.isEmpty()) continue
            when {
                lowerName == t -> score += 2000.0
                lowerName.startsWith(t) -> score += 1200.0
                Regex("\\b${Regex.escape(t)}\\b").containsMatchIn(lowerName) -> score += 850.0
                lowerName.contains(t) -> score += 350.0
            }
            if (lowerBrand.contains(t)) {
                score += 500.0
            }
        }

        // Fast food query boost
        val isFastFoodQuery = tokens.any {
            it in setOf(
                "mcdonald's", "mcdonalds", "macdonalds", "mequi", "méqui", "mcdo",
                "burger king", "bk", "whopper", "big mac", "kfc", "kentucky fried chicken",
                "fast food", "fastfood", "mcplant", "mcnuggets", "cbo", "boxmaster", "zinger",
                "stacker", "cheddar mcmelt"
            )
        }
        if (isFastFoodQuery && isFastFood) {
            score += 900.0
        }

        // Produce boost
        if (isProduce) {
            score += 650.0
        }

        // Simplicity bonus: prefer clean names over lengthy commercial descriptions
        val words = lowerName.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.size <= 4) {
            score += (5 - words.size) * 40.0
        } else {
            score -= (words.size - 4) * 25.0
        }

        // Generic staple produce terms: strongly penalize packaged commercial products
        val stapleKeywords = setOf(
            "onion", "mushroom", "tomato", "potato", "garlic", "carrot", "pepper",
            "broccoli", "cucumber", "banana", "apple", "spinach", "shallot", "scallion",
            "lettuce", "cabbage", "celery", "zucchini", "cauliflower", "lemon", "lime"
        )
        val isGenericStapleSearch = tokens.any { it in stapleKeywords }
        if (isGenericStapleSearch) {
            if (isProduce) {
                score += 550.0
            } else if (item.brandOrSource.contains("Open Food Facts", ignoreCase = true) || item.category == "Open Food Facts") {
                // Penalize branded packaged items (e.g. canned soups, chips, fried crispy toppings)
                score -= 450.0
            }
        }

        return score
    }

    /**
     * Ranks a collection of FoodItems for a given search query.
     */
    fun rankFoods(items: List<FoodItem>, query: String): List<FoodItem> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return items
        val tokens = normalizeFoodSearchTokens(trimmed)
        return items.sortedByDescending { scoreFoodItem(it, trimmed, tokens) }
    }

    private fun stripDiacritics(input: String): String {
        val normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
        return normalized.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase()
    }

    fun searchLocalCatalog(query: String, filterCategory: String = "All"): List<FoodItem> {
        val trimmed = query.trim().lowercase()
        val strippedQuery = stripDiacritics(trimmed)
        val tokens = normalizeFoodSearchTokens(strippedQuery)
        val filtered = verifiedCatalog.filter { item ->
            val nameNorm = stripDiacritics(item.name)
            val brandNorm = stripDiacritics(item.brandOrSource)
            val catNorm = stripDiacritics(item.category)
            val matchesQuery = strippedQuery.isEmpty() ||
                tokens.any { token ->
                    nameNorm.contains(token) ||
                    brandNorm.contains(token) ||
                    catNorm.contains(token) ||
                    (item.barcode != null && item.barcode.contains(token))
                }

            val matchesFilter = when {
                filterCategory.contains("Brazil", ignoreCase = true) || filterCategory.contains("Zona Sul", ignoreCase = true) ->
                    item.category.contains("Brazil", ignoreCase = true) ||
                    item.category.contains("Zona Sul", ignoreCase = true) ||
                    item.brandOrSource.contains("Zona Sul", ignoreCase = true) ||
                    item.brandOrSource.contains("TACO", ignoreCase = true) ||
                    item.brandOrSource.contains("TBCA", ignoreCase = true) ||
                    item.brandOrSource.contains("Brazil", ignoreCase = true) ||
                    (item.barcode?.startsWith("789") == true) ||
                    (item.barcode?.startsWith("790") == true)
                filterCategory.contains("Fast Food", ignoreCase = true) ->
                    item.category.contains("Fast Food", ignoreCase = true) ||
                    item.brandOrSource.contains("McDonald", ignoreCase = true) ||
                    item.brandOrSource.contains("Burger King", ignoreCase = true) ||
                    item.brandOrSource.contains("KFC", ignoreCase = true)
                filterCategory.contains("Meat", ignoreCase = true) || filterCategory.contains("Fish", ignoreCase = true) ->
                    item.category.contains("Meat", ignoreCase = true) ||
                    item.category.contains("Fish", ignoreCase = true) ||
                    item.category.contains("Seafood", ignoreCase = true) ||
                    item.name.contains("Steak", ignoreCase = true) ||
                    item.name.contains("Salmon", ignoreCase = true) ||
                    item.name.contains("Chicken", ignoreCase = true)
                filterCategory.contains("Raw", ignoreCase = true) || filterCategory.contains("Whole", ignoreCase = true) ->
                    item.name.contains("(Raw", ignoreCase = true) ||
                    item.category.equals("Produce", ignoreCase = true) ||
                    item.category.contains("Meat", ignoreCase = true) ||
                    item.category.contains("Fish", ignoreCase = true) ||
                    item.brandOrSource.contains("Produce", ignoreCase = true)
                filterCategory.startsWith("Produce", ignoreCase = true) ->
                    item.category.equals("Produce", ignoreCase = true) || item.brandOrSource.contains("Produce", ignoreCase = true)
                filterCategory.equals("Breakfast", ignoreCase = true) ->
                    item.category.equals("Breakfast", ignoreCase = true)
                filterCategory.contains(">20g", ignoreCase = true) ->
                    item.proteinGrams >= 20.0
                filterCategory.contains("USDA", ignoreCase = true) ->
                    item.brandOrSource.contains("USDA", ignoreCase = true)
                else -> true
            }
            matchesQuery && matchesFilter
        }

        if (trimmed.isEmpty()) return filtered
        return rankFoods(filtered, trimmed)
    }

    /**
     * Queries both the local verified catalog and the live Open Food Facts (Brazil + World) +
     * USDA FoodData Central free APIs so the user always gets rich macro & micronutrient results.
     */
    suspend fun searchPublicDatabases(
        query: String,
        filterCategory: String = "All"
    ): List<FoodItem> = withContext(Dispatchers.IO) {
        val localMatches = searchLocalCatalog(query, filterCategory)
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            return@withContext localMatches.ifEmpty { verifiedCatalog }
        }

        // If the query looks like a numeric barcode (8-14 digits), look up by barcode
        if (trimmed.all { it.isDigit() } && trimmed.length in 8..14) {
            val barcodeHit = lookupByBarcode(trimmed)
            if (barcodeHit != null) {
                return@withContext (listOf(barcodeHit) + localMatches).distinctBy { it.id }
            }
        }

        val remoteResults = mutableListOf<FoodItem>()
        val isBrazilFilter = filterCategory.contains("Brazil", ignoreCase = true) ||
            filterCategory.contains("Zona Sul", ignoreCase = true)

        // 1. Fetch Open Food Facts Brazil for Brazilian & Zona Sul packaged products
        try {
            remoteResults.addAll(fetchOpenFoodFactsSearch(trimmed, host = "br.openfoodfacts.org", pageSize = 8))
        } catch (_: Exception) {
            // Gracefully fall back if offline / rate limited
        }

        if (!isBrazilFilter) {
            // 2. Fetch USDA Foundation / SR Legacy for standard whole foods and fresh produce
            try {
                remoteResults.addAll(fetchUsdaSearch(trimmed))
            } catch (_: Exception) {
                // Gracefully fall back if offline / rate limited
            }
            // 3. Fetch Fruityvice for fresh fruits
            try {
                remoteResults.addAll(fetchFruityviceSearch(trimmed))
            } catch (_: Exception) {
                // Gracefully fall back if offline
            }
            // 4. Fetch Open Food Facts World for international branded/packaged products
            try {
                remoteResults.addAll(fetchOpenFoodFactsSearch(trimmed, host = "world.openfoodfacts.org", pageSize = 6))
            } catch (_: Exception) {
                // Gracefully fall back if offline
            }
        }

        val combined = (localMatches + remoteResults).distinctBy { it.id }
        val ranked = rankFoods(combined, trimmed)
        ranked.ifEmpty { localMatches }
    }

    /**
     * Looks up a barcode via the local verified catalog first, then queries Open Food Facts API v2.
     * For Brazilian GS1 barcodes (789 / 790), prioritizes br.openfoodfacts.org before falling back
     * to world.openfoodfacts.org.
     */
    suspend fun lookupByBarcode(barcode: String): FoodItem? = withContext(Dispatchers.IO) {
        val cleanCode = barcode.trim()
        verifiedCatalog.firstOrNull { it.barcode == cleanCode }?.let { return@withContext it }

        val hosts = if (cleanCode.startsWith("789") || cleanCode.startsWith("790")) {
            listOf("br.openfoodfacts.org", "world.openfoodfacts.org")
        } else {
            listOf("world.openfoodfacts.org", "br.openfoodfacts.org")
        }

        for (host in hosts) {
            try {
                val url = URL("https://$host/api/v2/product/$cleanCode.json")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4500
                    readTimeout = 4500
                    setRequestProperty("User-Agent", "NutriTrackMealPlanner/3.0 (Android; OpenSource)")
                }
                if (conn.responseCode == 200) {
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    val root = JSONObject(body)
                    if (root.optInt("status", 0) == 1) {
                        val product = root.optJSONObject("product")
                        if (product != null) {
                            parseOpenFoodFactsProduct(product, cleanCode, isBrazil = host.startsWith("br."))?.let { return@withContext it }
                        }
                    }
                }
            } catch (_: Exception) {
                // Try next host or fall through if offline
            }
        }

        null
    }

    private fun fetchOpenFoodFactsSearch(
        query: String,
        host: String = "world.openfoodfacts.org",
        pageSize: Int = 6
    ): List<FoodItem> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = URL(
            "https://$host/cgi/search.pl?search_terms=$encoded&search_simple=1&action=process&json=1&page_size=$pageSize"
        )
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 4000
            readTimeout = 4000
            setRequestProperty("User-Agent", "NutriTrackMealPlanner/3.0 (Android; OpenSource)")
        }
        if (conn.responseCode != 200) return emptyList()
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        val root = JSONObject(body)
        val products = root.optJSONArray("products") ?: return emptyList()
        val isBrazil = host.startsWith("br.")
        val list = mutableListOf<FoodItem>()
        for (i in 0 until products.length()) {
            val prod = products.optJSONObject(i) ?: continue
            val code = prod.optString("code", "off_$i")
            parseOpenFoodFactsProduct(prod, code, isBrazil = isBrazil)?.let { list.add(it) }
        }
        return list
    }

    private fun parseOpenFoodFactsProduct(
        prod: JSONObject,
        fallbackCode: String,
        isBrazil: Boolean = false
    ): FoodItem? {
        val name = prod.optString("product_name").takeIf { it.isNotBlank() }
            ?: prod.optString("product_name_pt").takeIf { it.isNotBlank() }
            ?: prod.optString("generic_name_pt").takeIf { it.isNotBlank() }
            ?: prod.optString("generic_name").takeIf { it.isNotBlank() }
            ?: return null
        val sourcePrefix = if (isBrazil) "Open Food Facts BR" else "Open Food Facts"
        val brand = prod.optString("brands").takeIf { it.isNotBlank() } ?: sourcePrefix
        val nutriments = prod.optJSONObject("nutriments") ?: JSONObject()

        val rawKcal = nutriments.optDouble("energy-kcal_100g", 0.0)
        val rawKj = nutriments.optDouble("energy_100g", 0.0)
        val kcal = when {
            rawKcal > 0.0 -> rawKcal.roundToInt()
            rawKj > 0.0 -> (rawKj / 4.184).roundToInt()
            else -> 0
        }
        val protein = nutriments.optDouble("proteins_100g", 0.0)
        val carbs = nutriments.optDouble("carbohydrates_100g", 0.0)
        val fat = nutriments.optDouble("fat_100g", 0.0)

        // Open Food Facts stores minerals/vitamins in g per 100g; convert to mg/mcg
        val fiber = nutriments.optDouble("fiber_100g", 0.0)
        val rawSodiumG = nutriments.optDouble("sodium_100g", 0.0)
        val rawSaltG = nutriments.optDouble("salt_100g", 0.0)
        val sodiumMg = if (rawSodiumG > 0.0) rawSodiumG * 1000.0 else rawSaltG * 393.4
        val potassiumMg = nutriments.optDouble("potassium_100g", 0.0) * 1000.0
        val vitCMg = nutriments.optDouble("vitamin-c_100g", 0.0) * 1000.0
        val vitDMcg = nutriments.optDouble("vitamin-d_100g", 0.0) * 1_000_000.0
        val calciumMg = nutriments.optDouble("calcium_100g", 0.0) * 1000.0
        val ironMg = nutriments.optDouble("iron_100g", 0.0) * 1000.0

        val grade = prod.optString("nutriscore_grade").uppercase().takeIf { it in listOf("A", "B", "C", "D", "E") }
        val servingSize = prod.optString("serving_size").takeIf { it.isNotBlank() } ?: "100g"
        val servingQty = prod.optDouble("serving_quantity", 0.0)
        val portionGrams = parseServingWeightGrams(servingSize, if (servingQty > 0.0) servingQty else null)

        val kcalServing = nutriments.optDouble("energy-kcal_serving", 0.0)
        val proteinServing = nutriments.optDouble("proteins_serving", 0.0)
        val carbsServing = nutriments.optDouble("carbohydrates_serving", 0.0)
        val fatServing = nutriments.optDouble("fat_serving", 0.0)

        val ratio = if (portionGrams != 100.0) portionGrams / 100.0 else 1.0

        val finalKcal = if (kcalServing > 0.0) kcalServing.roundToInt() else (kcal * ratio).roundToInt()
        val finalProtein = if (proteinServing > 0.0) proteinServing else (protein * ratio)
        val finalCarbs = if (carbsServing > 0.0) carbsServing else (carbs * ratio)
        val finalFat = if (fatServing > 0.0) fatServing else (fat * ratio)

        val imgUrl = prod.optString("image_front_url").takeIf { it.isNotBlank() }
            ?: prod.optString("image_url").takeIf { it.isNotBlank() }
            ?: prod.optString("image_small_url").takeIf { it.isNotBlank() }

        return FoodItem(
            id = "off_$fallbackCode",
            name = name,
            brandOrSource = "$sourcePrefix • $brand",
            barcode = fallbackCode,
            servingDescription = servingSize,
            servingWeightGrams = portionGrams,
            calories = finalKcal,
            proteinGrams = (finalProtein * 10).roundToInt() / 10.0,
            carbsGrams = (finalCarbs * 10).roundToInt() / 10.0,
            fatGrams = (finalFat * 10).roundToInt() / 10.0,
            micros = Micronutrients(
                fiberGrams = (fiber * ratio * 10).roundToInt() / 10.0,
                sodiumMg = (sodiumMg * ratio).roundToInt().toDouble(),
                potassiumMg = (potassiumMg * ratio).roundToInt().toDouble(),
                vitaminCMg = (vitCMg * ratio * 10).roundToInt() / 10.0,
                vitaminDMcg = (vitDMcg * ratio * 10).roundToInt() / 10.0,
                calciumMg = (calciumMg * ratio).roundToInt().toDouble(),
                ironMg = (ironMg * ratio * 10).roundToInt() / 10.0
            ),
            nutriScore = grade,
            isVerified = true,
            category = if (isBrazil) "Brazil / Zona Sul" else "Open Food Facts",
            imageUrl = imgUrl
        )
    }

    private fun fetchFruityviceSearch(query: String): List<FoodItem> {
        val clean = query.trim().lowercase()
        if (clean.length < 3) return emptyList()
        val firstWord = clean.split(" ").firstOrNull() ?: clean
        return try {
            val url = URL("https://www.fruityvice.com/api/fruit/$firstWord")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 3000
                readTimeout = 3000
                setRequestProperty("User-Agent", "NutriTrackMealPlanner/2.10 (Android; OpenSource)")
            }
            if (conn.responseCode != 200) return emptyList()
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(text)
            val name = root.optString("name")
            if (name.isBlank()) return emptyList()
            val nut = root.optJSONObject("nutritions") ?: return emptyList()
            val cal = nut.optDouble("calories", 0.0).roundToInt()
            val fat = nut.optDouble("fat", 0.0)
            val carbs = nut.optDouble("carbohydrates", 0.0)
            val protein = nut.optDouble("protein", 0.0)
            val sugar = nut.optDouble("sugar", 0.0)
            val id = root.optInt("id", 100)
            listOf(
                FoodItem(
                    id = "fruityvice_$id",
                    name = "$name (Fresh Fruit)",
                    brandOrSource = "Fruityvice API • Whole Fruit",
                    barcode = null,
                    servingDescription = "100g",
                    servingWeightGrams = 100.0,
                    calories = cal,
                    proteinGrams = (protein * 10).roundToInt() / 10.0,
                    carbsGrams = (carbs * 10).roundToInt() / 10.0,
                    fatGrams = (fat * 10).roundToInt() / 10.0,
                    micros = Micronutrients(),
                    nutriScore = "A",
                    isVerified = true,
                    category = "Produce"
                )
            )
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun testUsdaConnection(apiKeyToTest: String? = null): UsdaStatus = withContext(Dispatchers.IO) {
        val key = apiKeyToTest?.trim()?.ifBlank { null } ?: customApiKey?.trim()?.ifBlank { null } ?: "DEMO_KEY"
        val isCustom = key != "DEMO_KEY"
        try {
            val url = URL("https://api.nal.usda.gov/fdc/v1/foods/search?api_key=$key&query=apple&pageSize=1")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "NutriTrackMealPlanner/2.10 (Android; OpenSource)")
            }
            val code = conn.responseCode
            val status = when (code) {
                200 -> UsdaStatus(
                    status = UsdaHealthStatus.ONLINE,
                    httpCode = 200,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 1,
                    message = if (isCustom) "USDA API Online • Custom Key Active (1,000 req/hr)" else "USDA API Online • Demo Key Active (30 req/hr)",
                    activeKeyIsCustom = isCustom
                )
                429 -> UsdaStatus(
                    status = UsdaHealthStatus.RATE_LIMITED,
                    httpCode = 429,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = if (isCustom) "USDA Key Rate Limited (429)" else "USDA DEMO_KEY Exhausted (429) • Add free key in Settings",
                    activeKeyIsCustom = isCustom
                )
                403 -> UsdaStatus(
                    status = UsdaHealthStatus.UNAUTHORIZED,
                    httpCode = 403,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = "Invalid USDA API key (403). Check personal key.",
                    activeKeyIsCustom = isCustom
                )
                else -> UsdaStatus(
                    status = UsdaHealthStatus.ERROR,
                    httpCode = code,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = "USDA HTTP $code",
                    activeKeyIsCustom = isCustom
                )
            }
            _usdaStatus.value = status
            status
        } catch (e: Exception) {
            val status = UsdaStatus(
                status = UsdaHealthStatus.ERROR,
                httpCode = 0,
                lastCheckedTimestamp = System.currentTimeMillis(),
                lastResultCount = 0,
                message = "USDA Connection Error: ${e.localizedMessage ?: "Timeout"}",
                activeKeyIsCustom = isCustom
            )
            _usdaStatus.value = status
            status
        }
    }

    private fun fetchUsdaSearch(query: String): List<FoodItem> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val apiKey = customApiKey?.trim()?.ifBlank { null } ?: "DEMO_KEY"
        val isCustom = apiKey != "DEMO_KEY"
        try {
            val url = URL("https://api.nal.usda.gov/fdc/v1/foods/search?api_key=$apiKey&query=$encoded&dataType=Foundation,SR%20Legacy,Survey%20(FNDDS)&pageSize=8")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("User-Agent", "NutriTrackMealPlanner/2.10 (Android; OpenSource)")
            }
            val code = conn.responseCode
            if (code == 429) {
                _usdaStatus.value = UsdaStatus(
                    status = UsdaHealthStatus.RATE_LIMITED,
                    httpCode = 429,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = if (isCustom) "USDA key rate limited (429)" else "USDA DEMO_KEY exhausted (429) • Tap to add personal key",
                    activeKeyIsCustom = isCustom
                )
                return emptyList()
            }
            if (code == 403) {
                _usdaStatus.value = UsdaStatus(
                    status = UsdaHealthStatus.UNAUTHORIZED,
                    httpCode = 403,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = "Invalid USDA API key (403)",
                    activeKeyIsCustom = isCustom
                )
                return emptyList()
            }
            if (code != 200) {
                _usdaStatus.value = UsdaStatus(
                    status = UsdaHealthStatus.ERROR,
                    httpCode = code,
                    lastCheckedTimestamp = System.currentTimeMillis(),
                    lastResultCount = 0,
                    message = "USDA HTTP $code",
                    activeKeyIsCustom = isCustom
                )
                return emptyList()
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val foods = root.optJSONArray("foods") ?: return emptyList()
            val results = mutableListOf<FoodItem>()

            for (i in 0 until foods.length()) {
                val food = foods.optJSONObject(i) ?: continue
                val fdcId = food.optInt("fdcId", i)
                val desc = food.optString("description").takeIf { it.isNotBlank() } ?: continue
                val nutrients = food.optJSONArray("foodNutrients")

                var kcal = 0
                var protein = 0.0
                var carbs = 0.0
                var fat = 0.0
                var fiber = 0.0
                var sodium = 0.0
                var potassium = 0.0
                var vitC = 0.0
                var vitD = 0.0
                var calcium = 0.0
                var iron = 0.0

                if (nutrients != null) {
                    for (n in 0 until nutrients.length()) {
                        val nut = nutrients.optJSONObject(n) ?: continue
                        val name = nut.optString("nutrientName").lowercase()
                        val value = nut.optDouble("value", 0.0)
                        when {
                            name.contains("energy") && nut.optString("unitName").equals("KCAL", true) -> kcal = value.roundToInt()
                            name.startsWith("protein") -> protein = value
                            name.contains("carbohydrate") -> carbs = value
                            name.contains("total lipid") -> fat = value
                            name.contains("fiber") -> fiber = value
                            name.contains("sodium") -> sodium = value
                            name.contains("potassium") -> potassium = value
                            name.contains("vitamin c") -> vitC = value
                            name.contains("vitamin d") -> vitD = value
                            name.contains("calcium") -> calcium = value
                            name.contains("iron") -> iron = value
                        }
                    }
                }

                val servingSizeGrams = food.optDouble("servingSize", 0.0)
                val householdDesc = food.optString("householdServingFullText").takeIf { it.isNotBlank() }
                val portionGrams = if (servingSizeGrams > 0.0) servingSizeGrams else parseServingWeightGrams(householdDesc)
                val ratio = if (portionGrams != 100.0) portionGrams / 100.0 else 1.0

                val isProduceLike = desc.contains("raw", ignoreCase = true) ||
                    desc.contains("fresh", ignoreCase = true) ||
                    desc.contains("onion", ignoreCase = true) ||
                    desc.contains("mushroom", ignoreCase = true) ||
                    desc.contains("tomato", ignoreCase = true) ||
                    desc.contains("vegetable", ignoreCase = true) ||
                    desc.contains("fruit", ignoreCase = true) ||
                    desc.contains("pepper", ignoreCase = true) ||
                    desc.contains("potato", ignoreCase = true)
                val isMeatLike = desc.contains("beef", ignoreCase = true) ||
                    desc.contains("chicken", ignoreCase = true) ||
                    desc.contains("pork", ignoreCase = true) ||
                    desc.contains("turkey", ignoreCase = true) ||
                    desc.contains("lamb", ignoreCase = true)
                val isFishLike = desc.contains("salmon", ignoreCase = true) ||
                    desc.contains("tuna", ignoreCase = true) ||
                    desc.contains("fish", ignoreCase = true) ||
                    desc.contains("shrimp", ignoreCase = true)
                val assignedCategory = when {
                    isMeatLike -> "Meat & Poultry"
                    isFishLike -> "Fish & Seafood"
                    isProduceLike -> "Produce"
                    else -> "USDA Certified"
                }

                results.add(
                    FoodItem(
                        id = "usda_$fdcId",
                        name = desc.lowercase().replaceFirstChar { it.uppercase() },
                        brandOrSource = "USDA FoodData • Foundation",
                        barcode = food.optString("gtinUpc").takeIf { it.isNotBlank() },
                        servingDescription = householdDesc ?: "${portionGrams.roundToInt()}g",
                        servingWeightGrams = portionGrams,
                        calories = (kcal * ratio).roundToInt(),
                        proteinGrams = (protein * ratio * 10).roundToInt() / 10.0,
                        carbsGrams = (carbs * ratio * 10).roundToInt() / 10.0,
                        fatGrams = (fat * ratio * 10).roundToInt() / 10.0,
                        micros = Micronutrients(
                            fiberGrams = (fiber * ratio * 10).roundToInt() / 10.0,
                            sodiumMg = (sodium * ratio).roundToInt().toDouble(),
                            potassiumMg = (potassium * ratio).roundToInt().toDouble(),
                            vitaminCMg = (vitC * ratio * 10).roundToInt() / 10.0,
                            vitaminDMcg = (vitD * ratio * 10).roundToInt() / 10.0,
                            calciumMg = (calcium * ratio).roundToInt().toDouble(),
                            ironMg = (iron * ratio * 10).roundToInt() / 10.0
                        ),
                        isVerified = true,
                        category = assignedCategory
                    )
                )
            }
            _usdaStatus.value = UsdaStatus(
                status = UsdaHealthStatus.ONLINE,
                httpCode = 200,
                lastCheckedTimestamp = System.currentTimeMillis(),
                lastResultCount = results.size,
                message = "USDA FoodData: Online (${results.size} items returned)",
                activeKeyIsCustom = isCustom
            )
            return results
        } catch (e: Exception) {
            _usdaStatus.value = UsdaStatus(
                status = UsdaHealthStatus.ERROR,
                httpCode = 0,
                lastCheckedTimestamp = System.currentTimeMillis(),
                lastResultCount = 0,
                message = "USDA Network error: ${e.message?.take(25) ?: "timeout"}",
                activeKeyIsCustom = isCustom
            )
            return emptyList()
        }
    }
}
