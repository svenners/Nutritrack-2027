package com.nutritrack.app.data

import android.graphics.Rect
import com.google.mlkit.vision.text.Text
import java.text.Normalizer
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ParsedNutritionLabel(
    val suggestedName: String,
    val servingWeightGrams: Double,
    val servingDescription: String,
    val calories: Int,
    val proteinGrams: Double,
    val carbsGrams: Double,
    val fatGrams: Double,
    val saturatedFatGrams: Double = 0.0,
    val sugarsGrams: Double = 0.0,
    val fiberGrams: Double = 0.0,
    val sodiumMg: Double = 0.0,
    val potassiumMg: Double = 0.0,
    val calciumMg: Double = 0.0,
    val ironMg: Double = 0.0,
    val rawExtractedLines: List<String> = emptyList(),
    val valuesArePer100g: Boolean = false
) {
    private fun r1(v: Double): Double = (v.coerceAtLeast(0.0) * 10.0).roundToInt() / 10.0

    fun toFoodItem(sourceName: String = "Scanned Label OCR"): FoodItem {
        val safeServing = servingWeightGrams.coerceAtLeast(5.0)
        val safeCal = calories.coerceIn(0, 5000)
        val safePro = r1(proteinGrams.coerceIn(0.0, 100.0))
        val safeCarb = r1(carbsGrams.coerceIn(0.0, 100.0))
        val safeFat = r1(fatGrams.coerceIn(0.0, 100.0))
        val safeMicros = Micronutrients(
            fiberGrams = r1(fiberGrams),
            sodiumMg = r1(sodiumMg),
            potassiumMg = r1(potassiumMg),
            calciumMg = r1(calciumMg),
            ironMg = r1(ironMg)
        )

        val ratio = if (valuesArePer100g) safeServing / 100.0 else 1.0
        val servingCal = (safeCal * ratio).roundToInt()
        val servingPro = r1(safePro * ratio)
        val servingCarb = r1(safeCarb * ratio)
        val servingFat = r1(safeFat * ratio)
        val servingMicros = Micronutrients(
            fiberGrams = r1(safeMicros.fiberGrams * ratio),
            sodiumMg = r1(safeMicros.sodiumMg * ratio),
            potassiumMg = r1(safeMicros.potassiumMg * ratio),
            calciumMg = r1(safeMicros.calciumMg * ratio),
            ironMg = r1(safeMicros.ironMg * ratio)
        )

        return FoodItem(
            id = "ocr_" + UUID.randomUUID().toString().take(8),
            name = suggestedName.ifBlank { "Scanned Food Item" },
            brandOrSource = sourceName,
            servingWeightGrams = safeServing,
            servingDescription = servingDescription.ifBlank { "${safeServing.roundToInt()}g per serving" },
            calories = servingCal,
            proteinGrams = servingPro,
            carbsGrams = servingCarb,
            fatGrams = servingFat,
            micros = servingMicros,
            isVerified = false,
            nutriScore = calculateNutriScore(safeCal, safeFat, safeMicros.fiberGrams, safeMicros.sodiumMg),
            nutritionBasis = if (valuesArePer100g) "per_100g" else "per_serving",
            baseCalories = safeCal,
            baseProteinGrams = safePro,
            baseCarbsGrams = safeCarb,
            baseFatGrams = safeFat,
            baseMicros = safeMicros
        )
    }

    private fun calculateNutriScore(kcal: Int, fat: Double, fiber: Double, sod: Double): String {
        var score = 0
        if (kcal > 300) score += 2
        if (fat > 10.0) score += 2
        if (sod > 400.0) score += 2
        if (fiber > 4.0) score -= 3
        return when {
            score <= 0 -> "A"
            score <= 2 -> "B"
            score <= 4 -> "C"
            score <= 6 -> "D"
            else -> "E"
        }
    }
}

object NutritionLabelOcrParser {

    internal data class SpatialLine(
        val text: String,
        val left: Int,
        val top: Int,
        val right: Int,
        val bottom: Int,
        val angleDeg: Float = 0f
    ) {
        constructor(text: String, bbox: Rect, angleDeg: Float = 0f) : this(
            text = text,
            left = bbox.left,
            top = bbox.top,
            right = bbox.right,
            bottom = bbox.bottom,
            angleDeg = angleDeg
        )

        val height: Int = max(1, bottom - top)
        val centerX: Double = (left + right) / 2.0
        val centerY: Double = (top + bottom) / 2.0
    }

    private data class DeskewedLine(
        val text: String,
        val x: Double,
        val y: Double,
        val height: Double,
        val left: Double,
        val right: Double
    )

    private class SpatialRow(val initialLine: DeskewedLine) {
        val lines = mutableListOf(initialLine)
        var minY: Double = initialLine.y - initialLine.height / 2.0
        var maxY: Double = initialLine.y + initialLine.height / 2.0
        val averageCenterY: Double
            get() = lines.map { it.y }.average()
        val averageHeight: Double
            get() = lines.map { it.height }.average()

        fun matches(line: DeskewedLine): Boolean {
            val lineTop = line.y - line.height / 2.0
            val lineBottom = line.y + line.height / 2.0
            val vOverlap = min(maxY, lineBottom) - max(minY, lineTop)
            val minHeight = min(averageHeight, line.height)
            if (minHeight > 0 && vOverlap / minHeight > 0.30) return true

            val rowHasWrapMarker = lines.any {
                val t = it.text.trim().lowercase(Locale.US)
                t.endsWith(">") || t.endsWith("de") || t.endsWith("of")
            }
            val isSubLabelContinuation = rowHasWrapMarker && (
                line.text.contains("saturad", ignoreCase = true) ||
                    line.text.contains("acucar", ignoreCase = true) ||
                    line.text.contains("açúcar", ignoreCase = true) ||
                    line.text.contains("carbono", ignoreCase = true) ||
                    line.text.contains("dont", ignoreCase = true) ||
                    line.text.contains("of which", ignoreCase = true)
                )

            if (isSubLabelContinuation && lineTop <= maxY + 25.0 && lineBottom >= minY - 25.0) {
                return true
            }

            return abs(line.y - averageCenterY) <= max(averageHeight, line.height) * 0.52
        }

        fun add(line: DeskewedLine) {
            lines.add(line)
            minY = min(minY, line.y - line.height / 2.0)
            maxY = max(maxY, line.y + line.height / 2.0)
        }

        fun toRowText(): String {
            return lines.sortedBy { it.x }.joinToString(" ") { it.text }
        }
    }

    /**
     * Reconstructs 2D ML Kit lines into horizontal table rows with:
     * 1. Dominant-angle detection & perpendicular sidebar filtering (drops 90° side text).
     * 2. Coordinate deskewing by -theta so tilted/angled photos become perfectly horizontal.
     * 3. Optional %VD column exclusion when a %VD header is detected.
     */
    internal fun reconstructSpatialRows(spatialLines: List<SpatialLine>): List<String> {
        if (spatialLines.isEmpty()) return emptyList()

        // 1. Estimate table tilt angle from nutrition keyword lines (or all horizontal-ish lines)
        val nutritionLines = spatialLines.filter { sl ->
            val n = normalize(sl.text)
            n.contains("energetico") || n.contains("energia") || n.contains("carboidrato") ||
                n.contains("proteina") || n.contains("gordura") || n.contains("sodio") ||
                n.contains("calories") || n.contains("protein") || n.contains("lipido") ||
                n.contains("nutricional") || n.contains("nutrition")
        }
        val angleSource = if (nutritionLines.isNotEmpty()) nutritionLines else spatialLines
        val sortedAngles = angleSource.map { it.angleDeg }.sorted()
        val dominantAngleDeg = sortedAngles[sortedAngles.size / 2]

        // Filter out perpendicular sidebar text (e.g. 90° vertical cooking/storage instructions)
        val alignedLines = spatialLines.filter { sl ->
            val diff = abs(sl.angleDeg - dominantAngleDeg)
            val wrappedDiff = min(diff, abs(360f - diff))
            wrappedDiff <= 35f
        }.ifEmpty { spatialLines }

        // 2. Deskew every line's (centerX, centerY) by -dominantAngleDeg
        val rad = Math.toRadians(-dominantAngleDeg.toDouble())
        val cosA = kotlin.math.cos(rad)
        val sinA = kotlin.math.sin(rad)

        val deskewed = alignedLines.map { sl ->
            val rx = sl.centerX * cosA - sl.centerY * sinA
            val ry = sl.centerX * sinA + sl.centerY * cosA
            val halfW = (sl.right - sl.left) / 2.0
            DeskewedLine(
                text = sl.text,
                x = rx,
                y = ry,
                height = sl.height.toDouble(),
                left = rx - halfW,
                right = rx + halfW
            )
        }

        // 3. Detect if there is a %VD / %DV column on the far right and exclude its pure-number cells
        val vdHeader = deskewed.firstOrNull { dl ->
            val n = normalize(dl.text)
            n.contains("%vd") || n.contains("% vd") || n.contains("%dv") || n == "vd*" || n == "%vd*"
        }
        val filteredDeskewed = if (vdHeader != null) {
            val vdMinX = vdHeader.left - 18.0
            deskewed.filterNot { dl ->
                dl.y > vdHeader.y && dl.x >= vdMinX && Regex("""^\d+(?:[.,]\d+)?%?$""").matches(dl.text.trim())
            }
        } else {
            deskewed
        }

        // 4. Sort vertically top-to-bottom by deskewed Y and cluster into horizontal rows
        val sortedByY = filteredDeskewed.sortedBy { it.y }
        val rows = mutableListOf<SpatialRow>()
        for (dLine in sortedByY) {
            val matchingRow = rows.minByOrNull { abs(it.averageCenterY - dLine.y) }?.takeIf { it.matches(dLine) }
            if (matchingRow != null) {
                matchingRow.add(dLine)
            } else {
                rows.add(SpatialRow(dLine))
            }
        }

        return rows.sortedBy { it.averageCenterY }.map { it.toRowText() }
    }

    /**
     * Parse directly from ML Kit Text with tilt-corrected 2D spatial row clustering.
     * Accurately reconstructs tilted/curved multi-column nutrition tables into unified horizontal rows.
     */
    fun parseVisionText(visionText: Text): ParsedNutritionLabel {
        val spatialLines = mutableListOf<SpatialLine>()
        for (block in visionText.textBlocks) {
            for (line in block.lines) {
                val txt = line.text.trim()
                val bbox = line.boundingBox ?: block.boundingBox ?: Rect(0, 0, 100, 20)
                if (txt.isNotBlank()) {
                    // Compute precise tilt angle from cornerPoints if available, else ML Kit line.angle
                    val corners = line.cornerPoints
                    val angleDeg = if (corners != null && corners.size >= 2) {
                        val dx = (corners[1].x - corners[0].x).toDouble()
                        val dy = (corners[1].y - corners[0].y).toDouble()
                        if (dx != 0.0 || dy != 0.0) Math.toDegrees(kotlin.math.atan2(dy, dx)).toFloat() else line.angle
                    } else {
                        line.angle
                    }
                    spatialLines.add(SpatialLine(txt, bbox, angleDeg))
                }
            }
        }

        if (spatialLines.isEmpty()) {
            return parse(visionText.text)
        }

        // Reconstruct tilt-corrected unified text lines
        val reconstructedLines = reconstructSpatialRows(spatialLines)
        val reconstructedText = reconstructedLines.joinToString("\n")

        // Parse reconstructed spatial text
        val parsedReconstructed = parse(reconstructedText)
        val parsedRaw = parse(visionText.text)

        // Return intelligent merge of reconstructed table and raw text parsing
        return ParsedNutritionLabel(
            suggestedName = when {
                parsedReconstructed.suggestedName.isNotBlank() &&
                    parsedReconstructed.suggestedName != "Nutrition Facts Product" &&
                    !parsedReconstructed.suggestedName.contains("quilocalori", ignoreCase = true) &&
                    !parsedReconstructed.suggestedName.contains("grama", ignoreCase = true) -> parsedReconstructed.suggestedName
                parsedRaw.suggestedName.isNotBlank() &&
                    parsedRaw.suggestedName != "Nutrition Facts Product" &&
                    !parsedRaw.suggestedName.contains("quilocalori", ignoreCase = true) &&
                    !parsedRaw.suggestedName.contains("grama", ignoreCase = true) -> parsedRaw.suggestedName
                parsedReconstructed.suggestedName.isNotBlank() -> parsedReconstructed.suggestedName
                else -> parsedRaw.suggestedName
            },
            servingWeightGrams = if (parsedReconstructed.servingWeightGrams != 100.0) parsedReconstructed.servingWeightGrams else parsedRaw.servingWeightGrams,
            servingDescription = parsedReconstructed.servingDescription.ifBlank { parsedRaw.servingDescription },
            calories = if (parsedReconstructed.calories > 0) parsedReconstructed.calories else parsedRaw.calories,
            proteinGrams = if (parsedReconstructed.proteinGrams > 0.0) parsedReconstructed.proteinGrams else parsedRaw.proteinGrams,
            carbsGrams = if (parsedReconstructed.carbsGrams > 0.0) parsedReconstructed.carbsGrams else parsedRaw.carbsGrams,
            fatGrams = if (parsedReconstructed.fatGrams > 0.0) parsedReconstructed.fatGrams else parsedRaw.fatGrams,
            saturatedFatGrams = if (parsedReconstructed.saturatedFatGrams > 0.0) parsedReconstructed.saturatedFatGrams else parsedRaw.saturatedFatGrams,
            sugarsGrams = if (parsedReconstructed.sugarsGrams > 0.0) parsedReconstructed.sugarsGrams else parsedRaw.sugarsGrams,
            fiberGrams = if (parsedReconstructed.fiberGrams > 0.0) parsedReconstructed.fiberGrams else parsedRaw.fiberGrams,
            sodiumMg = if (parsedReconstructed.sodiumMg > 0.0) parsedReconstructed.sodiumMg else parsedRaw.sodiumMg,
            potassiumMg = if (parsedReconstructed.potassiumMg > 0.0) parsedReconstructed.potassiumMg else parsedRaw.potassiumMg,
            calciumMg = if (parsedReconstructed.calciumMg > 0.0) parsedReconstructed.calciumMg else parsedRaw.calciumMg,
            ironMg = if (parsedReconstructed.ironMg > 0.0) parsedReconstructed.ironMg else parsedRaw.ironMg,
            rawExtractedLines = (reconstructedLines + visionText.text.lines()).distinct().filter { it.isNotBlank() },
            valuesArePer100g = parsedReconstructed.valuesArePer100g || parsedRaw.valuesArePer100g
        )
    }

    /**
     * Parses raw text representation of nutritional labels with full international support
     * (English, Portuguese, Spanish, French, German, Italian, decimal commas, salt-to-sodium conversion).
     */
    fun parse(rawText: String): ParsedNutritionLabel {
        // Reconstruct split-column tabular OCR dumps (e.g., left nutrient column + right 100g values column)
        val alignedText = zipColumnarTableIfDetected(rawText)
        // Sanitize out GS1/EDI unit codes like (E14), (GRM), (KJO), (MGM) before parsing
        val sanitizedRawText = sanitizeInput(alignedText)
        val lines = sanitizedRawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        val normalizedLines = lines.map { normalize(it) }
        val fullText = normalize(sanitizedRawText)

        var calories = 0
        var protein = 0.0
        var carbs = 0.0
        var fat = 0.0
        var saturatedFat = 0.0
        var sugars = 0.0
        var fiber = 0.0
        var sodium = 0.0
        var potassium = 0.0
        var calcium = 0.0
        var iron = 0.0
        var servingWeightGrams = 100.0
        var servingDesc = "100g"
        var candidateName = ""

        var hasFat = false
        var hasCarbs = false
        var hasProtein = false
        var hasSodium = false
        var hasExplicitSodium = false
        var hasFiber = false

        // Extract Product Candidate Name from top lines (filtering out app UI junk & table headers)
        for (line in lines.take(8)) {
            val norm = normalize(line)
            if (isValidProductName(norm)) {
                candidateName = line.replace(Regex("""^[\s*•\-X]+"""), "").trim()
                break
            }
        }

        // 1. Serving Size & Grams (e.g. "Serving size 2 Tbsp (32g)", "Porção: 100 g", "por 100g", "per 100 g", "dose 30g")
        val servingGramsMatch = Regex("""(?:serving[ \t]*size|portion|porcao|tamanho[ \t]*da[ \t]*porcao|por[ \t]+|per[ \t]+|dose)[ \t]*[:=]?[ \t]*[^\n]{0,30}?(\d+(?:[.,]\d+)?)[ \t]*g\b""", RegexOption.IGNORE_CASE).find(fullText)
            ?: Regex("""\((\d+(?:[.,]\d+)?)[ \t]*g\)""", RegexOption.IGNORE_CASE).find(fullText)
            ?: Regex("""\b(\d+(?:[.,]\d+)?)[ \t]*g\b""", RegexOption.IGNORE_CASE).find(fullText)
        servingGramsMatch?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let {
            if (it in 5.0..2500.0) {
                servingWeightGrams = it
                servingDesc = "${it.roundToInt()}g"
            }
        }

        // 2. Line-by-line / Row-by-row Extraction
        for (i in normalizedLines.indices) {
            val line = normalizedLines[i]
            val nextLine = normalizedLines.getOrNull(i + 1) ?: ""
            val next2Line = normalizedLines.getOrNull(i + 2) ?: ""
            val combinedWindow = "$line $nextLine $next2Line"

            // A. Calories / Energy (supports "Valor energético (kcal) 125 6", "Energy 1850 kJ / 440 kcal", "Calories 190")
            if (calories == 0 && (line.contains("energetico") || line.contains("energia") || line.contains("energy") || line.contains("energie") || line.contains("brennwert") || line.contains("calorie") || line.contains("kcal") || line.contains("quilocalori"))) {
                // Check dual-unit line e.g. "Energy 1850 kJ / 440 kcal" FIRST so we pick kcal, not kJ!
                val dualMatch = Regex("""(?:valor[ \t]*energetico|energetico|energy|energie|energia|brennwert)[ \t]*.*?/[ \t]*(\d+(?:[.,]\d+)?)[ \t]*kcal""", RegexOption.IGNORE_CASE).find(line)
                    ?: Regex("""(?:valor[ \t]*energetico|energetico|energy|energie|energia|brennwert)[ \t]*.*?/[ \t]*(\d+(?:[.,]\d+)?)[ \t]*kcal""", RegexOption.IGNORE_CASE).find(combinedWindow)
                if (dualMatch != null) {
                    parseDouble(dualMatch.groupValues[1])?.let { calories = it.roundToInt() }
                } else {
                    val kcalMatch = Regex("""(?:valor[ \t]*energetico|energetico|energia|energy|energie|brennwert|calorias?|calories?|kcal|quilocalori[ao]s?)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)""", RegexOption.IGNORE_CASE).find(line)
                        ?: Regex("""(\d+(?:[.,]\d+)?)[ \t]*(?:kcal|quilocalori[ao]s?|calorias?|calories?)""", RegexOption.IGNORE_CASE).find(line)
                        ?: Regex("""(?:valor[ \t]*energetico|energetico|energia|energy|energie)[ \t]*.*?(\d+(?:[.,]\d+)?)[ \t]*(?:kcal|quilocalori)""", RegexOption.IGNORE_CASE).find(combinedWindow)

                    kcalMatch?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let {
                        val num = it.roundToInt()
                        if (num > 0) calories = num
                    }

                    // If number is on next line alone (e.g. "Valor energético (kcal)\n125")
                    if (calories == 0 && !hasConflictingMacroKeyword(nextLine, listOf("energia", "energetico", "energy", "kcal"))) {
                        Regex("""^(\d+(?:[.,]\d+)?)\b""").find(nextLine)?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let {
                            val num = it.roundToInt()
                            if (num > 0) calories = num
                        }
                    }

                    // If only kJ was found (e.g. "1140 kJ" without kcal), convert: kcal = kJ / 4.184
                    if (calories == 0) {
                        val kjMatch = Regex("""(\d+(?:[.,]\d+)?)[ \t]*kj\b""", RegexOption.IGNORE_CASE).find(line)
                        kjMatch?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let {
                            calories = (it / 4.184).roundToInt()
                        }
                    }
                }
            }

            // B. Lipids / Fat (Distinct from Saturated Fat & Trans Fat)
            val isSaturatedLine = line.contains("saturad") || line.contains("saturate") || line.contains("sature") || line.contains("gesattigte") ||
                (line.contains(">") && (line.contains("lipido") || line.contains("fat") || line.contains("gordura") || line.contains("grasas")))
            val isTransLine = line.contains("trans")
            if (isSaturatedLine) {
                if (saturatedFat == 0.0) {
                    val c1 = Regex("""(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(extractNumberAfterKeyword(line, listOf("saturadas", "saturados", "saturad", "saturate", "sature", "gesattigte", "lipidos >", "lipido >", "fat >", "gordura >", ">")))
                        ?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    val c2 = if (!hasConflictingMacroKeyword(nextLine, listOf("saturad", "saturate", "sature", "gesattigte"))) {
                        Regex("""(\d+(?:[.,]\d+)?)""").find(nextLine)?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    } else null
                    val c3 = if (!hasConflictingMacroKeyword(next2Line, listOf("saturad", "saturate", "sature", "gesattigte"))) {
                        Regex("""(\d+(?:[.,]\d+)?)""").find(next2Line)?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    } else null
                    val validSat = listOfNotNull(c1, c2, c3).firstOrNull { it <= 100.0 && (!hasFat || fat == 0.0 || it <= fat) }
                    if (validSat != null) saturatedFat = validSat
                }
            } else if (!isTransLine && !hasFat && isFatLine(line)) {
                val fatNum = extractNumberFromLineOrNext(line, nextLine, listOf("gorduras totais", "gordura total", "total fat", "lipidos", "lipides", "fat", "gorduras", "gordura", "grasas totales", "grasas", "grasa", "matieres grasses", "fett", "grassi"))
                if (fatNum != null && fatNum <= 100.0) {
                    fat = fatNum
                    hasFat = true
                }
            }

            // C. Carbohydrates (Distinct from Sugars)
            val sugarKeywords = listOf("acucar", "azucar", "sugar", "sucre", "zucker", "zuccher", "hidratos", "carbono")
            val isSugarLine = line.contains("acucar") || line.contains("azucar") || line.contains("sugar") || line.contains("sucre") || line.contains("zucker") || line.contains("zuccher") ||
                (line.contains(">") && (line.contains("carbono") || line.contains("hidrato") || line.contains("carbs") || line.contains("carbohydrate")))
            if (isSugarLine) {
                if (sugars == 0.0 && !line.contains("adicionado") && !line.contains("added")) {
                    val c1 = Regex("""(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(extractNumberAfterKeyword(line, listOf("acucares totais", "acucares", "acucar", "azucar", "sugar", "sucre", "zucker", "zuccher", "carbono >", "hidratos >", ">")))
                        ?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    val c2 = if (!hasConflictingMacroKeyword(nextLine, sugarKeywords)) {
                        Regex("""(\d+(?:[.,]\d+)?)""").find(nextLine)?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    } else null
                    val c3 = if (!hasConflictingMacroKeyword(next2Line, sugarKeywords)) {
                        Regex("""(\d+(?:[.,]\d+)?)""").find(next2Line)?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
                    } else null
                    val validSug = listOfNotNull(c1, c2, c3).firstOrNull { it <= 100.0 && (!hasCarbs || carbs == 0.0 || it <= carbs) }
                    if (validSug != null) sugars = validSug
                }
            } else if (!hasCarbs && isCarbsLine(line, nextLine)) {
                val carbNum = extractNumberFromLineOrNext(line, nextLine, listOf("hidratos de carbono", "hidratos", "carbono", "total carbohydrate", "carbohydrate", "carbohydrates", "carbs", "carboidratos", "carbohidratos", "glucides", "kohlenhydrate", "carboidrati"))
                if (carbNum != null && carbNum <= 100.0) {
                    carbs = carbNum
                    hasCarbs = true
                }
            }

            // D. Protein
            if (!hasProtein && isProteinLine(line)) {
                val proNum = extractNumberFromLineOrNext(line, nextLine, listOf("proteinas", "proteina", "protein", "proteins", "proteines", "proteine", "eiweiss", "eiweiß"))
                if (proNum != null && proNum <= 100.0) {
                    protein = proNum
                    hasProtein = true
                }
            }

            // E. Salt / Sodium
            if (!hasSodium) {
                if (line.contains("sodio") || line.contains("sodium") || line.contains("natrium")) {
                    val hasMgHint = line.contains("(mg)") || line.contains(" mg")
                    val sodMatch = Regex("""(?:sodio|sodium|natrium)(?:[ \t]*\((mg|g)\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(mg|g)?""", RegexOption.IGNORE_CASE).find(line)
                        ?: Regex("""(?:sodio|sodium|natrium)(?:[ \t]*\((mg|g)\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)""", RegexOption.IGNORE_CASE).find(combinedWindow)
                    sodMatch?.let { match ->
                        val num = parseDouble(match.groupValues.getOrNull(2)) ?: 0.0
                        val parenUnit = match.groupValues.getOrNull(1)?.lowercase(Locale.US)?.ifBlank { null }
                        val suffixUnit = match.groupValues.getOrNull(3)?.lowercase(Locale.US)?.ifBlank { null }
                        val unit = parenUnit ?: suffixUnit ?: if (hasMgHint) "mg" else if (num < 10.0) "g" else "mg"
                        sodium = if (unit == "g") num * 1000.0 else num
                        hasSodium = true
                        hasExplicitSodium = true
                    }
                } else if (line.contains("sal ") || line.endsWith("sal") || line.startsWith("sal") || line.contains("salt") || line.contains("sel ") || line.endsWith("sel") || line.contains("salz") || line.contains("sale")) {
                    val saltGrams = extractNumberFromLineOrNext(line, nextLine, listOf("sal", "salt", "sel", "salz", "sale"))
                    if (saltGrams != null && saltGrams != saturatedFat && saltGrams != fat) {
                        // 1g salt ≈ 400mg sodium (393.4mg)
                        sodium = saltGrams * 393.4
                        hasSodium = true
                        if (line.any { it.isDigit() }) hasExplicitSodium = true
                    }
                }
            }

            // F. Fiber
            if (!hasFiber && (line.contains("fibra") || line.contains("fiber") || line.contains("fibre") || line.contains("ballaststoff"))) {
                val fibNum = extractNumberFromLineOrNext(line, nextLine, listOf("fibras alimentares", "fibra alimentar", "dietary fiber", "fibra", "fibras", "fiber", "fibers", "fibre", "fibres", "ballaststoffe"))
                if (fibNum != null) {
                    fiber = fibNum
                    hasFiber = true
                }
            }

            // G. Micronutrients: Potassium, Calcium, Iron
            if (potassium == 0.0 && (line.contains("potassio") || line.contains("potassium") || line.contains("kalium"))) {
                extractNumberFromLineOrNext(line, nextLine, listOf("potassio", "potassium", "kalium"))?.let { potassium = it }
            }
            if (calcium == 0.0 && (line.contains("calcio") || line.contains("calcium"))) {
                extractNumberFromLineOrNext(line, nextLine, listOf("calcio", "calcium"))?.let { calcium = it }
            }
            if (iron == 0.0 && (line.contains("ferro") || line.contains("iron") || line.contains("fer ") || line.endsWith("fer") || line.contains("eisen"))) {
                extractNumberFromLineOrNext(line, nextLine, listOf("ferro", "iron", "fer", "eisen"))?.let { iron = it }
            }
        }

        // Global fallback regexes across entire fullText if any macro was not captured
        if (calories == 0) {
            val globalCal = Regex("""(?:valor[ \t]*energetico|valore[ \t]*energetico|energetico|energia|energy|energie|brennwert)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(?:kcal|quilocalori)?""", RegexOption.IGNORE_CASE).find(fullText)
                ?: Regex("""(\d+(?:[.,]\d+)?)[ \t]*(?:kcal|quilocalori)""", RegexOption.IGNORE_CASE).find(fullText)
                ?: Regex("""(?:calories?|calorias?|kcal)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)""", RegexOption.IGNORE_CASE).find(fullText)
            globalCal?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { calories = it.roundToInt() }
        }

        // Extract standalone numbers from lines
        val standaloneNumbers = lines.mapNotNull { line ->
            val m = Regex("""^(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|kcal|quilocalori)?$""", RegexOption.IGNORE_CASE).find(line)
            m?.groupValues?.getOrNull(1)?.let { parseDouble(it) }
        }

        // If calories is still 0 or an absurdly low number (e.g. 1) while macros exist, look for true calories
        val atwaterEstimate = ((protein * 4.0) + (carbs * 4.0) + (fat * 9.0)).roundToInt()
        if (calories <= 5 && standaloneNumbers.isNotEmpty()) {
            val bestCandidate = standaloneNumbers.firstOrNull { it >= 20.0 && (atwaterEstimate == 0 || abs(it - atwaterEstimate) < atwaterEstimate * 0.4) }
                ?: standaloneNumbers.firstOrNull { it >= 20.0 }
            if (bestCandidate != null) {
                calories = bestCandidate.roundToInt()
            }
        }

        // Column-sequence fallback ONLY for truly missing values (never overwrite explicit Sódio/Sodium or already-parsed macros!)
        if (calories == 0 || !hasFat || !hasCarbs || !hasProtein || !hasExplicitSodium) {
            val candidateFloats = standaloneNumbers.filter { it != calories.toDouble() }.toMutableList()
            // In retail tables, salt is at the very end of the numbers column and is small (typically <= 5g)
            if (!hasExplicitSodium && candidateFloats.isNotEmpty() && candidateFloats.last() <= 5.0) {
                val saltCandidate = candidateFloats.removeAt(candidateFloats.lastIndex)
                sodium = saltCandidate * 393.4
                hasSodium = true
            }
            if (!hasFat && candidateFloats.isNotEmpty()) {
                fat = candidateFloats.removeAt(0)
                hasFat = true
            }
            if (saturatedFat == 0.0 && candidateFloats.isNotEmpty()) {
                saturatedFat = candidateFloats.removeAt(0)
            }
        }

        if (!hasFat) {
            val globalFat = Regex("""(?:total[ \t]*fat|fat|lipidos?|lipides?|gorduras?[ \t]*totais|gorduras?|grasas?[ \t]*totales|grasas?)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(fullText)
            globalFat?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { fat = it }
        }

        if (!hasCarbs) {
            val globalCarbs = Regex("""(?:total[ \t]*carbohydrate|carbohydrates?|carbs?|hidratos?[ \t]*de[ \t]*carbono|carboidratos?|carbohidratos?|glucides?|kohlenhydrate)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(fullText)
            globalCarbs?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { carbs = it }
        }

        if (!hasProtein) {
            val globalPro = Regex("""(?:protein|proteins?|prote[ií]nas?|prot[eé]ines?|proteine|eiwei[sß])(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(fullText)
            globalPro?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { protein = it }
        }

        if (!hasSodium) {
            val globalSal = Regex("""\b(?:sal|salt|sel|salz|sale)(?:[ \t]*\([^)]*\))?[ \t]*[:=-]?[ \t]*(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|g\b)?""", RegexOption.IGNORE_CASE).find(fullText)
            globalSal?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { sodium = it * 393.4 }
        }

        // Atwater estimation fallback if calories missing but macros exist
        if (calories == 0 && (protein > 0.0 || carbs > 0.0 || fat > 0.0)) {
            calories = ((protein * 4.0) + (carbs * 4.0) + (fat * 9.0)).roundToInt()
        }

        val hasPer100gHeader = Regex("""\b100\s*g\b|\bpor\s+100\s*g\b|\bper\s+100\s*g\b""", RegexOption.IGNORE_CASE).containsMatchIn(fullText)

        return ParsedNutritionLabel(
            suggestedName = candidateName.ifBlank { "Nutrition Facts Product" },
            servingWeightGrams = servingWeightGrams,
            servingDescription = servingDesc,
            calories = calories,
            proteinGrams = protein,
            carbsGrams = carbs,
            fatGrams = fat,
            saturatedFatGrams = saturatedFat,
            sugarsGrams = sugars,
            fiberGrams = fiber,
            sodiumMg = (sodium * 10.0).roundToInt() / 10.0,
            potassiumMg = potassium,
            calciumMg = calcium,
            ironMg = iron,
            rawExtractedLines = lines,
            valuesArePer100g = hasPer100gHeader || servingWeightGrams == 100.0
        )
    }

    /**
     * Detects split-column ML Kit OCR output where a vertical block of nutrient label lines
     * (without numbers) is followed by a vertical block of numeric value lines (optionally starting
     * with a "100 g" column header), and zips them 1-to-1 into "label value" rows.
     */
    private fun zipColumnarTableIfDetected(rawText: String): String {
        val rawLines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (rawLines.size < 8) return rawText

        val nutrientLabelIndices = mutableListOf<Int>()
        for (i in rawLines.indices) {
            val norm = normalize(rawLines[i])
            val hasDigit = norm.any { it.isDigit() }
            val isNutrientRow = !hasDigit && (
                norm.contains("energetico") || norm.contains("energia") || norm.contains("carboidrato") ||
                    norm.contains("acucar") || norm.contains("proteina") || norm.contains("gordura") ||
                    norm.contains("fibra") || norm.contains("sodio") || norm.contains("sodium")
                )
            if (isNutrientRow) {
                nutrientLabelIndices.add(i)
            }
        }

        // Need at least 5 consecutive/clustered label-only rows to confirm columnar OCR dump
        if (nutrientLabelIndices.size < 5) return rawText
        val lastLabelIdx = nutrientLabelIndices.last()

        // Collect standalone numeric lines appearing after the label block (skipping "100 g" / "%VD" headers)
        val numericValues = mutableListOf<String>()
        val numOnlyRegex = Regex("""^\d+(?:[.,]\d+)?$""")
        val headerRegex = Regex("""^(?:100\s*g|%\s*vd\*?|por\s*100\s*g)$""", RegexOption.IGNORE_CASE)

        for (i in (lastLabelIdx + 1) until rawLines.size) {
            val line = rawLines[i]
            if (headerRegex.matches(line)) continue
            if (numOnlyRegex.matches(line)) {
                numericValues.add(line)
                if (numericValues.size == nutrientLabelIndices.size) break
            } else if (numericValues.isNotEmpty()) {
                break
            }
        }

        if (numericValues.size != nutrientLabelIndices.size) return rawText

        val zipped = StringBuilder()
        // Preserve non-label header lines (e.g. serving size "Porção: 100 g")
        val labelIdxSet = nutrientLabelIndices.toSet()
        for (i in 0 until lastLabelIdx) {
            if (i !in labelIdxSet) zipped.appendLine(rawLines[i])
        }
        for (k in nutrientLabelIndices.indices) {
            zipped.appendLine("${rawLines[nutrientLabelIndices[k]]} ${numericValues[k]}")
        }
        return zipped.toString()
    }

    private fun sanitizeInput(text: String): String {
        // Strip EDI/GS1 unit codes like (E14), (GRM), (KJO), (MGM) while keeping (mg)/(g)/(kcal) unit cues intact
        return text.replace(Regex("""\((?:E\d{2}|GRM|KJO|MGM|KGM|LTR|MLT)\)""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""\bE\d{2}\b""", RegexOption.IGNORE_CASE), " ")
    }

    private fun normalize(str: String): String {
        val n = Normalizer.normalize(str, Normalizer.Form.NFD)
        return n.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase(Locale.US)
    }

    private fun parseDouble(str: String?): Double? {
        if (str.isNullOrBlank()) return null
        return str.replace(',', '.').trim().toDoubleOrNull()
    }

    private fun isFatLine(line: String): Boolean {
        if (line.contains("saturad") || line.contains("saturate") || line.contains("sature") || line.contains("trans") || line.contains(">")) return false
        return line.contains("lipido") || line.contains("lipide") || line.contains("fat") || line.contains("gordura") || line.contains("grasa") || line.contains("fett") || line.contains("grassi")
    }

    private fun isCarbsLine(line: String, nextLine: String): Boolean {
        if (line.contains("acucar") || line.contains("azucar") || line.contains("sugar") || line.contains("sucre") || line.contains("zucker") || line.contains(">")) return false
        return line.contains("hidratos") || line.contains("carbono") || line.contains("carbohydrate") || line.contains("carboidrato") || line.contains("carbohidrato") || line.contains("glucide") || line.contains("kohlenhydrat") || line.contains("carboidrati")
    }

    private fun isProteinLine(line: String): Boolean {
        return line.contains("proteina") || line.contains("protein") || line.contains("proteine") || line.contains("eiweiss") || line.contains("eiweiß")
    }

    private fun extractNumberAfterKeyword(line: String, keywords: List<String>): String {
        for (kw in keywords) {
            val idx = line.indexOf(kw)
            if (idx != -1) {
                return line.substring(idx + kw.length)
                    .replace(Regex("""^\s*\([^)]*\)"""), "")
            }
        }
        return line
    }

    private fun extractNumberFromLineOrNext(line: String, nextLine: String, keywords: List<String>): Double? {
        val afterKw = extractNumberAfterKeyword(line, keywords)
        val matchInLine = Regex("""(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|mg|kcal)?\b""", RegexOption.IGNORE_CASE).find(afterKw)
            ?: Regex("""(\d+(?:[.,]\d+)?)""").find(afterKw)
        matchInLine?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { return it }

        val matchNext = Regex("""^(\d+(?:[.,]\d+)?)[ \t]*(?:g|gramas?|mg|kcal)?\b""", RegexOption.IGNORE_CASE).find(nextLine)
        matchNext?.groupValues?.getOrNull(1)?.let { parseDouble(it) }?.let { return it }

        return null
    }

    private fun isValidProductName(norm: String): Boolean {
        if (norm.length !in 3..45) return false
        if (Regex("""^\d+(?:[.,]\d+)?\s*(?:g|ml|mg|kcal|kj)\b.*""").matches(norm)) return false
        val blacklisted = listOf(
            "nutrition", "facts", "declaracao", "informacao", "ormacao", "informacion", "nutricional", "tabela",
            "comprar", "brinquedos", "procura", "carrinho", "adicionar", "pesquisar",
            "legal", "energia", "energetico", "lipido", "hidratos", "carboidrato", "acucar", "azucar", "sugar", "proteina", "sal", "sodio", "sodium", "fibra", "fiber", "gordura",
            "porcao", "porcoes", "embalagem", "parte comestivel", "dose", "serving", "amount",
            "valor", "diario", "referencia", "percentual", "%vd", "12:", "11:",
            "quilocalori", "quilojoule", "grama", "miligrama", "grm", "kjo",
            "conservacao", "sem uso de", "hormonio", "legislacao", "preparo", "refrigerado", "manuseado",
            "peso liquido", "peso liq", "net weight", "net wt", "ingredientes", "ingredients"
        )
        for (bad in blacklisted) {
            if (norm.contains(bad)) return false
        }
        return true
    }

    private fun hasConflictingMacroKeyword(text: String, allowedKeywords: List<String>): Boolean {
        val norm = normalize(text)
        val allMacroKeywords = listOf("hidratos", "carbono", "carboidrato", "carbohydrate", "carb", "proteina", "protein", "gordura", "sal", "salt", "sel", "sodio", "sodium", "fibra", "energia", "energetico", "energy", "calorie", "kcal")
        for (kw in allMacroKeywords) {
            if (norm.contains(kw) && allowedKeywords.none { it.contains(kw) }) return true
        }
        return false
    }
}
