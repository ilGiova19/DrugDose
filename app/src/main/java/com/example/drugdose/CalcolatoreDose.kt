package com.example.drugdose

import kotlin.math.sqrt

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
}

// Rappresenta una fascia di peso
data class WeightRange(
    val minWeight: Double,
    val maxWeight: Double,
    val dose: Double
)

