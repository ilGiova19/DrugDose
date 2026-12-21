package com.example.drugdose

import kotlin.math.sqrt
import com.example.drugdose.DoseRule
import com.example.drugdose.DoseType

class CalcolatoreDose {
    // Calcolo della superficie corporea (BSA)
    fun calculateBSA(
        weight: Double,
        height: Double
    ): Double {

        return sqrt((weight * height) / 3600.0)
    }

    // Calcolo teorico basato sul peso
    fun calculatePerKg(
        dosePerKg: Double,
        weight: Double
    ): Double {

        return dosePerKg * weight
    }

    // Calcolo teorico basato sulla superficie corporea
    fun calculatePerM2(
        dosePerM2: Double,
        bsa: Double
    ): Double {

        return dosePerM2 * bsa
    }

    // Calcolo della dose fissa
    fun calculateFixed(
        fixedDose: Double
    ): Double {

        return fixedDose
    }

    // Individuazione della fascia di peso
    fun calculateWeightRange(
        weight: Double,
        ranges: List<WeightRange>
    ): Double? {

        val selectedRange = ranges.firstOrNull {
            weight >= it.minWeight && weight < it.maxWeight
        }

        return selectedRange?.dose
    }


    fun calculate(
        rule: DoseRule,
        weight: Double,
        height: Double
    ): Double? {

        val doseValue = rule.doseValue ?: return null

        return when (rule.doseType) {

            DoseType.PER_KG -> {
                calculatePerKg(doseValue, weight)
            }

            DoseType.PER_M2 -> {
                val bsa = calculateBSA(weight, height)
                calculatePerM2(doseValue, bsa)
            }

            DoseType.FIXED -> {
                calculateFixed(doseValue)
            }

            DoseType.WEIGHT_RANGE -> {
                null
            }
        }
    }
}

// Rappresenta una fascia di peso
data class WeightRange(
    val minWeight: Double,
    val maxWeight: Double,
    val dose: Double
)

