package com.example.drugdose

enum class DoseType {
    PER_KG,
    PER_M2,
    FIXED,
    WEIGHT_RANGE
}

data class DoseRule(
    val drugName: String,
    val indication: String,
    val doseType: DoseType,
    val doseValue: Double? = null,
    val unit: String,
    val resultUnit: String,
    val minDose: Double? = null,
    val maxDose: Double? = null,
    val doseLimitsUnit: String,
    val weightRanges: List<WeightRange> = emptyList(),
    val minWeight: Double? = null,
    val minAge: Int? = null,
    val maxAge: Int? = null,
    val frequency: String? = null,
    val duration: String? = null,
    val warnings: List<String> = emptyList(),
    val source: DrugSource
)

data class DrugSource(
    val document: String,
    val type: String,
    val sections: String?,
    val url: String?
)