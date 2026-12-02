package com.nutritrack.app.data

import android.content.Context
import android.content.Intent
import java.time.LocalDate
import kotlin.math.roundToInt

/**
 * Generates clean CSV and human-readable nutrition/weight summary reports
 * suitable for sharing with a dietitian, doctor, or personal spreadsheet.
 */
object NutritionReportExporter {

    fun buildCsvReport(
        loggedMeals: List<LoggedMealItem>,
        waterByDateMl: Map<String, Int>,
        weightHistory: List<WeightLogEntry>,
        days: Int = 30
    ): String {
        val cutoff = LocalDate.now().minusDays(days.toLong()).toString()
        val sb = StringBuilder()
        sb.appendLine("Date,MealSlot,Food,Brand,Portions,WeightGrams,Calories,ProteinG,CarbsG,FatG,FiberG,SodiumMg")
        loggedMeals
            .filter { it.dateIso >= cutoff }
            .sortedWith(compareBy({ it.dateIso }, { it.mealSlot.ordinal }))
            .forEach { meal ->
                val safeName = meal.foodItem.name.replace("\"", "\"\"")
                val safeBrand = meal.foodItem.brandOrSource.replace("\"", "\"\"")
                sb.appendLine(
                    "${meal.dateIso},${meal.mealSlot.displayName},\"$safeName\",\"$safeBrand\"," +
                        "${meal.portions},${meal.totalWeightGrams.roundToInt()},${meal.totalCalories}," +
                        "${(meal.totalProteinGrams * 10).roundToInt() / 10.0}," +
                        "${(meal.totalCarbsGrams * 10).roundToInt() / 10.0}," +
                        "${(meal.totalFatGrams * 10).roundToInt() / 10.0}," +
                        "${(meal.totalMicros.fiberGrams * 10).roundToInt() / 10.0}," +
                        "${meal.totalMicros.sodiumMg.roundToInt()}"
                )
            }
        sb.appendLine()
        sb.appendLine("Date,WaterMl")
        waterByDateMl.entries
            .filter { it.key >= cutoff }
            .sortedBy { it.key }
            .forEach { (date, ml) -> sb.appendLine("$date,$ml") }

        if (weightHistory.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("Date,WeightKg,BodyFatPct,Source")
            weightHistory
                .filter { it.dateIso >= cutoff }
                .sortedBy { it.dateIso }
                .forEach { w ->
                    sb.appendLine("${w.dateIso},${w.weightKg},${w.bodyFatPercentage ?: ""},\"${w.source}\"")
                }
        }
        return sb.toString()
    }

    fun buildWeeklyRecapText(
        loggedMeals: List<LoggedMealItem>,
        waterByDateMl: Map<String, Int>,
        goals: NutritionGoals
    ): String {
        val today = LocalDate.now()
        val dates = (0..6).map { today.minusDays(it.toLong()).toString() }.toSet()
        val weekMeals = loggedMeals.filter { it.dateIso in dates }
        val activeDays = weekMeals.map { it.dateIso }.distinct().size.coerceAtLeast(1)
        val avgCalories = weekMeals.sumOf { it.totalCalories } / activeDays
        val avgProtein = (weekMeals.sumOf { it.totalProteinGrams } / activeDays).roundToInt()
        val avgWater = dates.sumOf { waterByDateMl[it] ?: 0 } / 7

        return buildString {
            appendLine("NutriTrack — 7-Day Nutrition Recap")
            appendLine("Active Logging Days: $activeDays / 7")
            appendLine("Avg Daily Calories: $avgCalories kcal (Target: ${goals.dailyCalorieTarget} kcal)")
            appendLine("Avg Daily Protein: ${avgProtein}g (Target: ${goals.proteinTargetGrams}g)")
            appendLine("Avg Daily Hydration: ${avgWater}ml (Target: ${goals.waterTargetMl}ml)")
            appendLine("Tracked with NutriTrack")
        }
    }

    fun shareTextReport(context: Context, title: String, content: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, content)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }
}
