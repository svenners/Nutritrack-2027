package com.nutritrack.app.ui.theme

import androidx.compose.runtime.compositionLocalOf
import kotlin.math.roundToInt

val LocalUseMetricUnits = compositionLocalOf { true }

object UnitFormatter {
    private const val KG_TO_LB = 2.20462262
    private const val G_TO_OZ = 0.03527396
    private const val ML_TO_FL_OZ = 0.03381402
    private const val CM_TO_IN = 0.39370079

    fun formatWeight(weightKg: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${((weightKg * 10.0).roundToInt() / 10.0)} kg"
        } else {
            val lbs = ((weightKg * KG_TO_LB * 10.0).roundToInt() / 10.0)
            "$lbs lb"
        }
    }

    fun formatWeightDelta(deltaKg: Double, useMetric: Boolean): String {
        val value = if (useMetric) deltaKg else deltaKg * KG_TO_LB
        val rounded = (value * 10.0).roundToInt() / 10.0
        val sign = if (rounded > 0) "+" else ""
        val unit = if (useMetric) "kg" else "lb"
        return "$sign$rounded $unit"
    }

    fun formatHeight(heightCm: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${heightCm.roundToInt()} cm"
        } else {
            val totalInches = (heightCm * CM_TO_IN).roundToInt()
            val feet = totalInches / 12
            val inches = totalInches % 12
            "${feet}'${inches}\""
        }
    }

    fun formatFoodMass(grams: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${grams.roundToInt()}g"
        } else {
            val oz = ((grams * G_TO_OZ * 10.0).roundToInt() / 10.0)
            "${oz} oz"
        }
    }

    fun formatFluid(ml: Int, useMetric: Boolean): String {
        return if (useMetric) {
            if (ml >= 1000) {
                val liters = ((ml / 1000.0) * 100.0).roundToInt() / 100.0
                "${liters}L"
            } else {
                "${ml}ml"
            }
        } else {
            val flOz = (ml * ML_TO_FL_OZ).roundToInt()
            "$flOz fl oz"
        }
    }

    fun formatMeasurement(cm: Double, useMetric: Boolean): String {
        return if (useMetric) {
            "${((cm * 10.0).roundToInt() / 10.0)} cm"
        } else {
            val inches = ((cm * CM_TO_IN * 10.0).roundToInt() / 10.0)
            "$inches in"
        }
    }
}
