
package com.example.drugdose

import kotlin.math.sqrt

sealed class DoseCalculationResult {

    data class Success(
        val dose: Double
    ) : DoseCalculationResult()

    data object InvalidPatientData : DoseCalculationResult()

    data object WeightOutOfRange : DoseCalculationResult()

    data object MissingDoseValue : DoseCalculationResult()

    data object UnsupportedFormula : DoseCalculationResult()
}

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
    ): DoseCalculationResult {

        val doseValue = rule.doseValue

        return when (rule.doseType) {

            DoseType.PER_KG -> {
                if (weight <= 0) {
                    DoseCalculationResult.InvalidPatientData
                } else if (doseValue == null) {
                    DoseCalculationResult.MissingDoseValue
                } else {
                    DoseCalculationResult.Success(
                        calculatePerKg(doseValue, weight)!!
                    )
                }
            }

            DoseType.PER_M2 -> {
                if (weight <= 0 || height <= 0) {
                    DoseCalculationResult.InvalidPatientData
                } else if (doseValue == null) {
                    DoseCalculationResult.MissingDoseValue
                } else {
                    val bsa = calculateBSA(weight, height)!!

                    DoseCalculationResult.Success(
                        calculatePerM2(doseValue, bsa)!!
                    )
                }
            }

            DoseType.FIXED -> {
                if (doseValue == null) {
                    DoseCalculationResult.MissingDoseValue
                } else {
                    DoseCalculationResult.Success(
                        calculateFixed(doseValue)
                    )
                }
            }

            DoseType.WEIGHT_RANGE -> {
                if (weight <= 0) {
                    DoseCalculationResult.InvalidPatientData
                } else {
                    val dose = calculateWeightRange(
                        weight,
                        rule.weightRanges
                    )

                    if (dose == null) {
                        DoseCalculationResult.WeightOutOfRange
                    } else {
                        DoseCalculationResult.Success(dose)
                    }
                }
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
