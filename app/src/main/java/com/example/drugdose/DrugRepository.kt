
package com.example.drugdose

import android.content.Context
import com.example.drugdose.R
import com.example.drugdose.DoseRule
import com.example.drugdose.DoseType
import com.example.drugdose.WeightRange
import org.json.JSONObject

class DrugRepository(private val context: Context) {

    fun loadDoseRules(): List<DoseRule> {

        val jsonString = context.resources
            .openRawResource(R.raw.drugs)
            .bufferedReader()
            .use { it.readText() }

        val jsonObject = JSONObject(jsonString)
        val drugsArray = jsonObject.getJSONArray("drugs")

        val rules = mutableListOf<DoseRule>()

        for (i in 0 until drugsArray.length()) {

            val drug = drugsArray.getJSONObject(i)
            val drugName = drug.getString("name")
            val indications = drug.getJSONArray("indications")

            for (j in 0 until indications.length()) {

                val indication = indications.getJSONObject(j)

                // Lettura degli avvisi
                val warnings = mutableListOf<String>()
                val warningsArray = indication.getJSONArray("warnings")

                for (k in 0 until warningsArray.length()) {
                    warnings.add(warningsArray.getString(k))
                }

                // Lettura delle fasce di peso
                val weightRanges = mutableListOf<WeightRange>()
                val weightRangesArray = indication.getJSONArray("weightRanges")

                for (k in 0 until weightRangesArray.length()) {

                    val range = weightRangesArray.getJSONObject(k)

                    val weightRange = WeightRange(
                        minWeight = range.getDouble("minWeight"),
                        maxWeight = range.getDouble("maxWeight"),
                        dose = range.getDouble("dose")
                    )

                    weightRanges.add(weightRange)
                }

                // Creazione della regola

                val sourceJson = indication.getJSONObject("source")

                val source = DrugSource(
                    document = sourceJson.getString("document"),
                    type = sourceJson.getString("type"),
                    sections = if (sourceJson.isNull("sections")) null
                    else sourceJson.getString("sections"),
                    url = if (sourceJson.isNull("url")) null
                    else sourceJson.getString("url")
                )


                val rule = DoseRule(
                    drugName = drugName,
                    indication = indication.getString("name"),
                    doseType = DoseType.valueOf(
                        indication.getString("doseType")
                    ),
                    doseValue = if (indication.isNull("doseValue")) {
                        null
                    } else {
                        indication.getDouble("doseValue")
                    },
                    unit = indication.getString("unit"),
                    resultUnit = indication.getString("resultUnit"),
                    minDose = if (indication.isNull("minDose")) {
                        null
                    } else {
                        indication.getDouble("minDose")
                    },
                    maxDose = if (indication.isNull("maxDose")) {
                        null
                    } else {
                        indication.getDouble("maxDose")
                    },
                    doseLimitsUnit = indication.getString("doseLimitsUnit"),
                    weightRanges = weightRanges,
                    minWeight = if (indication.isNull("minWeight")) {
                        null
                    } else {
                        indication.getDouble("minWeight")
                    },
                    minAge = if (indication.isNull("minAge")) {
                        null
                    } else {
                        indication.getInt("minAge")
                    },
                    maxAge = if (indication.isNull("maxAge")) {
                        null
                    } else {
                        indication.getInt("maxAge")
                    },
                    frequency = if (indication.isNull("frequency")) {
                        null
                    } else {
                        indication.getString("frequency")
                    },
                    duration = if (indication.isNull("duration")) {
                        null
                    } else {
                        indication.getString("duration")
                    },
                    warnings = warnings,
                    source = source
                )

                rules.add(rule)
            }
        }

        return rules
    }
}
