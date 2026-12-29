
package com.example.drugdose

import kotlin.math.sqrt

class CalcolatoreDose {

    // Calcolo della superficie corporea (BSA)
    fun calculateBSA(
        weight: Double,
        height: Double
    ): Double? {

        if (weight <= 0 || height <= 0) {
            return null
        }

        return sqrt((weight * height) / 3600.0)
    }

    // Calcolo teorico basato sul peso
    fun calculatePerKg(
        dosePerKg: Double,
        weight: Double
    ): Double? {

        if (weight <= 0) {
            return null
        }

        return dosePerKg * weight
    }

    // Calcolo teorico basato sulla superficie corporea
    fun calculatePerM2(
        dosePerM2: Double,
        bsa: Double
    ): Double? {

        if (bsa <= 0) {
            return null
        }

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
        if (weight <= 0) return null

        val selectedRange = ranges.firstOrNull {
            weight >= it.minWeight && weight < it.maxWeight
        }

        return selectedRange?.dose
    }

    // Metodo principale di calcolo
    fun calculate(
        rule: DoseRule,
        weight: Double,
        height: Double
    ): Double? {

        val doseValue = rule.doseValue

        return when (rule.doseType) {

            DoseType.PER_KG -> {
                calculatePerKg(
                    doseValue ?: return null,
                    weight
                )
            }

            DoseType.PER_M2 -> {

                val bsa = calculateBSA(weight, height)
                    ?: return null

                calculatePerM2(
                    doseValue ?: return null,
                    bsa
                )
            }

            DoseType.FIXED -> {
                calculateFixed(
                    doseValue ?: return null
                )
            }

            DoseType.WEIGHT_RANGE -> calculateWeightRange(
                weight = weight,
                ranges = rule.weightRanges
            )
        }
    }
}

// Rappresenta una fascia di peso
data class WeightRange(
    val minWeight: Double,
    val maxWeight: Double,
    val dose: Double
)
