package com.example.drugdose

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import androidx.appcompat.app.AlertDialog

class MainActivity : AppCompatActivity() {

    private var selectedDrug: String? = null


    private val drugs = arrayOf(
        "Ivermectina",
        "Farmaco B",
        "Farmaco C",
        "Farmaco D"
    )

    // Indicazioni cliniche associate ai farmaci
    private val indications = mapOf(
        "Ivermectina" to arrayOf(
            "Scabbia"
        ),
        "Farmaco B" to arrayOf(
            "Indicazione B1",
            "Indicazione B2"
        ),
        "Farmaco C" to arrayOf(
            "Indicazione C1"
        ),
        "Farmaco D" to arrayOf(
            "Indicazione D1",
            "Indicazione D2"
        )
    )

    private var selectedIndication: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }

        // Pulsante selezione farmaco
        val btnSelectDrug = findViewById<Button>(R.id.btnSelezionaFarmaco)

        btnSelectDrug.setOnClickListener {
            showDrugSelection()
        }
    }

    private fun showDrugSelection() {

        AlertDialog.Builder(this)
            .setTitle("Seleziona farmaco")
            .setSingleChoiceItems(drugs, -1) { dialog, which ->

                selectedDrug = drugs[which]

                selectedIndication = null

                findViewById<Button>(R.id.btnIndicazione).text =
                    "Indicazione clinica"

                findViewById<Button>(R.id.btnSelezionaFarmaco).text =
                    selectedDrug

                dialog.dismiss()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun showIndicationSelection() {

        if (selectedDrug == null) {
            AlertDialog.Builder(this)
                .setTitle("Attenzione")
                .setMessage("Seleziona prima un farmaco.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val availableIndications = indications[selectedDrug]

        if (availableIndications.isNullOrEmpty()) {
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Seleziona indicazione clinica")
            .setItems(availableIndications) { dialog, which ->

                selectedIndication = availableIndications[which]

                findViewById<Button>(R.id.btnIndicazione).text =
                    selectedIndication

                dialog.dismiss()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }
}