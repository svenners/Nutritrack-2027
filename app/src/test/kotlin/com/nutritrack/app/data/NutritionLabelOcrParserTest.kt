package com.nutritrack.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NutritionLabelOcrParserTest {

    @Test
    fun parse_continentePortugalAppScreenshotText() {
        // Exact raw OCR text dump from the user's Continente Portugal app screenshot
        val rawContinenteOcr = """
            12:11 9 NO•
            X Comprar
            os os Brinquedos 11h:47m:53s
            O que procura?
            energia
            lipidos
            lipidos >
            saturados
            carbono
            hidratos de 50,6
            carbono >
            açúcares
            273,0
            hidratos de 2,0
            3,0
            sal
            2,4
            Informação Legal
            proteínas 9,3
            1,0
            (E14)
            Quilocaloria
            (GRM)
            Grama
            Adicionar ao Carrinho
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(rawContinenteOcr)
        assertEquals(273, parsed.calories)
        assertEquals(3.0, parsed.fatGrams, 0.01)
        assertEquals(2.4, parsed.saturatedFatGrams, 0.01)
        assertEquals(50.6, parsed.carbsGrams, 0.01)
        assertEquals(2.0, parsed.sugarsGrams, 0.01)
        assertEquals(9.3, parsed.proteinGrams, 0.01)
        // Sal 1.0g * 393.4 ≈ 393.4mg sodium
        assertEquals(393.4, parsed.sodiumMg, 1.0)

        val food = parsed.toFoodItem("Continente Online")
        assertEquals(273, food.calories)
        assertEquals(9.3, food.proteinGrams, 0.01)
        assertEquals(50.6, food.carbsGrams, 0.01)
        assertEquals(3.0, food.fatGrams, 0.01)
    }

    @Test
    fun parse_reconstructedRowFormatPortuguese() {
        val reconstructed = """
            energia 273,0 (E14) Quilocaloria
            lípidos 3,0 (GRM) Grama
            lípidos > saturados 2,4 (GRM) Grama
            hidratos de carbono 50,6 (GRM) Grama
            hidratos de carbono > açúcares 2,0 (GRM) Grama
            proteínas 9,3 (GRM) Grama
            sal 1,0 (GRM) Grama
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(reconstructed)
        assertEquals(273, parsed.calories)
        assertEquals(3.0, parsed.fatGrams, 0.01)
        assertEquals(2.4, parsed.saturatedFatGrams, 0.01)
        assertEquals(50.6, parsed.carbsGrams, 0.01)
        assertEquals(2.0, parsed.sugarsGrams, 0.01)
        assertEquals(9.3, parsed.proteinGrams, 0.01)
        assertEquals(393.4, parsed.sodiumMg, 1.0)
    }

    @Test
    fun parse_standardUsNutritionFacts() {
        val sampleLabel = """
            Organic Peanut Butter
            Nutrition Facts
            Serving size 2 Tbsp (32g)
            Calories 190
            Total Fat 16g
            Saturated Fat 2.5g
            Sodium 140mg
            Total Carbohydrate 7g
            Dietary Fiber 3g
            Total Sugars 2g
            Protein 8g
            Calcium 20mg
            Iron 1mg
            Potassium 210mg
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(sampleLabel)
        assertEquals("Organic Peanut Butter", parsed.suggestedName)
        assertEquals(190, parsed.calories)
        assertEquals(32.0, parsed.servingWeightGrams, 0.01)
        assertEquals(16.0, parsed.fatGrams, 0.01)
        assertEquals(2.5, parsed.saturatedFatGrams, 0.01)
        assertEquals(7.0, parsed.carbsGrams, 0.01)
        assertEquals(2.0, parsed.sugarsGrams, 0.01)
        assertEquals(8.0, parsed.proteinGrams, 0.01)
        assertEquals(3.0, parsed.fiberGrams, 0.01)
        assertEquals(140.0, parsed.sodiumMg, 0.01)
        assertEquals(210.0, parsed.potassiumMg, 0.01)

        val food = parsed.toFoodItem()
        assertEquals(190, food.calories)
        assertEquals(8.0, food.proteinGrams, 0.01)
    }

    @Test
    fun parse_europeanFormatEnergyAndSalt() {
        val sampleEuropeanLabel = """
            Whole Grain Crackers
            Energy 1850 kJ / 440 kcal
            Fat 14g
            Carbohydrates 65g
            Fiber 8g
            Protein 10g
            Sodium 0.45g
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(sampleEuropeanLabel)
        assertEquals(440, parsed.calories)
        assertEquals(14.0, parsed.fatGrams, 0.01)
        assertEquals(65.0, parsed.carbsGrams, 0.01)
        assertEquals(10.0, parsed.proteinGrams, 0.01)
        assertEquals(8.0, parsed.fiberGrams, 0.01)
        assertEquals(450.0, parsed.sodiumMg, 0.01)
    }

    @Test
    fun parse_brazilianAnvisaLabelRowFormat() {
        val label = """
            INFORMAÇÃO NUTRICIONAL
            Porções por embalagem: 8
            Porção: 100 g de parte comestível (1/2 unidade)
            100 g %VD*
            Valor energético (kcal) 125 6
            Carboidratos (g) 0 0
            Açúcares totais (g) 0
            Açúcares adicionados (g) 0 0
            Proteínas (g) 19 38
            Gorduras totais (g) 5,7 9
            Gorduras saturadas (g) 1,8 9
            Gorduras trans (g) 0 0
            Fibras alimentares (g) 0 0
            Sódio (mg) 97 5
            *Percentual de valores diários fornecidos pela porção.
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(label)
        assertEquals(100.0, parsed.servingWeightGrams, 0.01)
        assertEquals(125, parsed.calories)
        assertEquals(0.0, parsed.carbsGrams, 0.01)
        assertEquals(0.0, parsed.sugarsGrams, 0.01)
        assertEquals(19.0, parsed.proteinGrams, 0.01)
        assertEquals(5.7, parsed.fatGrams, 0.01)
        assertEquals(1.8, parsed.saturatedFatGrams, 0.01)
        assertEquals(0.0, parsed.fiberGrams, 0.01)
        assertEquals(97.0, parsed.sodiumMg, 0.01)
    }

    @Test
    fun parse_brazilianAnvisaLabelSplitColumnarOcrDump() {
        // Simulates ML Kit reading the left label column and middle 100g column as separate blocks
        val columnarOcr = """
            INFORMAÇÃO NUTRICIONAL
            Porções por embalagem: 8
            Porção: 100 g de parte comestível (1/2 unidade)
            Valor energético (kcal)
            Carboidratos (g)
            Açúcares totais (g)
            Açúcares adicionados (g)
            Proteínas (g)
            Gorduras totais (g)
            Gorduras saturadas (g)
            Gorduras trans (g)
            Fibras alimentares (g)
            Sódio (mg)
            100 g
            125
            0
            0
            0
            19
            5,7
            1,8
            0
            0
            97
            %VD*
            6
            0
            0
            38
            9
            9
            0
            0
            5
        """.trimIndent()

        val parsed = NutritionLabelOcrParser.parse(columnarOcr)
        assertEquals(100.0, parsed.servingWeightGrams, 0.01)
        assertEquals(125, parsed.calories)
        assertEquals(0.0, parsed.carbsGrams, 0.01)
        assertEquals(19.0, parsed.proteinGrams, 0.01)
        assertEquals(5.7, parsed.fatGrams, 0.01)
        assertEquals(1.8, parsed.saturatedFatGrams, 0.01)
        assertEquals(0.0, parsed.fiberGrams, 0.01)
        assertEquals(97.0, parsed.sodiumMg, 0.01)
    }

    @Test
    fun parse_tilted2dBrazilianLabelWithVerticalSidebar() {
        // Simulate exact -4° tilted table (sloping UP to the right) where right-side cells
        // sit ~25px higher in raw Y than their left-side labels, plus a -90° vertical sidebar!
        val tiltDeg = -4.0f
        val rad = Math.toRadians(tiltDeg.toDouble())
        val cosA = kotlin.math.cos(rad)
        val sinA = kotlin.math.sin(rad)

        fun tiltedLine(text: String, flatX: Int, flatY: Int, w: Int = 180, h: Int = 20, angle: Float = tiltDeg): NutritionLabelOcrParser.SpatialLine {
            val rx = (flatX * cosA - flatY * sinA).toInt()
            val ry = (flatX * sinA + flatY * cosA).toInt()
            return NutritionLabelOcrParser.SpatialLine(
                text = text,
                left = rx - w / 2,
                top = ry - h / 2,
                right = rx + w / 2,
                bottom = ry + h / 2,
                angleDeg = angle
            )
        }

        val rows = listOf(
            Triple("Valor energético (kcal)", "125", "6"),
            Triple("Carboidratos (g)", "0", "0"),
            Triple("Açúcares totais (g)", "0", ""),
            Triple("Açúcares adicionados (g)", "0", "0"),
            Triple("Proteínas (g)", "19", "38"),
            Triple("Gorduras totais (g)", "5,7", "9"),
            Triple("Gorduras saturadas (g)", "1,8", "9"),
            Triple("Gorduras trans (g)", "0", "0"),
            Triple("Fibras alimentares (g)", "0", "0"),
            Triple("Sódio (mg)", "97", "5")
        )

        val spatialLines = mutableListOf<NutritionLabelOcrParser.SpatialLine>()
        spatialLines.add(tiltedLine("N/ORMAÇÃO NUTRICIONAL", 240, 60, 260, 24))
        spatialLines.add(tiltedLine("Porções por embalagem: 8", 240, 88, 240, 18))
        spatialLines.add(tiltedLine("Porção: 100 g de parte comestível (1/2 unidade)", 260, 112, 300, 18))
        spatialLines.add(tiltedLine("100 g", 440, 140, 60, 18))
        spatialLines.add(tiltedLine("%VD*", 515, 140, 50, 18))

        rows.forEachIndexed { idx, (label, val100, vd) ->
            val y = 170 + idx * 28
            spatialLines.add(tiltedLine(label, 220, y, 220, 20))
            spatialLines.add(tiltedLine(val100, 440, y, 50, 20))
            if (vd.isNotEmpty()) {
                spatialLines.add(tiltedLine(vd, 515, y, 40, 20))
            }
        }

        // Add perpendicular -90° vertical sidebar text on the right
        spatialLines.add(tiltedLine("INFORMAÇÃO DE PREPARO, USO E CONSERVAÇÃO", 580, 260, 20, 260, angle = -90f))

        val reconstructed = NutritionLabelOcrParser.reconstructSpatialRows(spatialLines)
        val parsed = NutritionLabelOcrParser.parse(reconstructed.joinToString("\n"))

        assertEquals("Nutrition Facts Product", parsed.suggestedName)
        assertEquals(100.0, parsed.servingWeightGrams, 0.01)
        assertEquals(125, parsed.calories)
        assertEquals(19.0, parsed.proteinGrams, 0.01)
        assertEquals(0.0, parsed.carbsGrams, 0.01)
        assertEquals(5.7, parsed.fatGrams, 0.01)
        assertEquals(1.8, parsed.saturatedFatGrams, 0.01)
        assertEquals(0.0, parsed.fiberGrams, 0.01)
        assertEquals(97.0, parsed.sodiumMg, 0.01)
    }
}
