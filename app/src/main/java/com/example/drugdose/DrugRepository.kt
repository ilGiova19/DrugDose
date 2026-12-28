
package com.example.drugdose

import android.content.Context
import com.example.drugdose.R
import com.example.drugdose.DoseRule
import com.example.drugdose.DoseType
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

                val warnings = mutableListOf<String>()
                val warningsArray = indication.getJSONArray("warnings")

                for (k in 0 until warningsArray.length()) {
                    warnings.add(warningsArray.getString(k))
                }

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
                    minDose = if (indication.isNull("minDose")) null
                    else indication.getDouble("minDose"),
                    maxDose = if (indication.isNull("maxDose")) null
                    else indication.getDouble("maxDose"),
                    minWeight = if (indication.isNull("minWeight")) null
                    else indication.getDouble("minWeight"),
                    minAge = if (indication.isNull("minAge")) null
                    else indication.getInt("minAge"),
                    maxAge = if (indication.isNull("maxAge")) null
                    else indication.getInt("maxAge"),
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
                    source = indication.getString("source")
                )

                rules.add(rule)
            }
        }

        return rules
    }
}
