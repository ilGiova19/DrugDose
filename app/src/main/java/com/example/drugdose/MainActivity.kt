package com.example.drugdose

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import androidx.appcompat.app.AlertDialog

import com.example.drugdose.DrugRepository

class MainActivity : AppCompatActivity() {

    private var farmacoSelezionato: String? = null


    private val farmaci = arrayOf(
        "Ivermectina",
        "Farmaco B",
        "Farmaco C",
        "Farmaco D"
    )

    // Indicazioni cliniche associate ai farmaci
    private val indicazioni = mapOf(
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

    private var indicazioneSelezionata: String? = null


    private var pesoPaziente: Double? = null
    private var altezzaPaziente: Double? = null
    private var etaPaziente: Int? = null

    private var selectedFormula: String? = null

    private val formulas = mapOf(
        "Ivermectina" to
                "Dose per peso (µg/kg)",

        "Farmaco B" to
                "Dose per superficie corporea (mg/m²)",

        "Farmaco C" to
                "Dose fissa",

        "Farmaco D" to
                "Dose per fasce di peso"
    )

    private lateinit var drugRepository: DrugRepository
    private var doseRules: List<DoseRule> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        drugRepository = DrugRepository(this)

        try {
            doseRules = drugRepository.loadDoseRules()

            showMessage(
                "Caricamento completato",
                "Regole caricate: ${doseRules.size}\n\n" +
                        doseRules.joinToString("\n") {
                            "${it.drugName} - ${it.indication}"
                        }
            )

        } catch (e: Exception) {
            showMessage(
                "Errore",
                "Impossibile caricare il JSON:\n${e.message}"
            )
        }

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
        val btnSelezionaFarmaco = findViewById<Button>(R.id.btnSelezionaFarmaco)


        btnSelezionaFarmaco.setOnClickListener {
            selezionaFarmaco()
        }
        
        val btnIndicazione = findViewById<Button>(R.id.btnIndicazione)

        btnIndicazione.setOnClickListener {
            selezionaIndicazione()
        }

        val btnDatiPaziente = findViewById<Button>(R.id.btnDatipaziente)

        btnDatiPaziente.setOnClickListener {
            mostraDatiPaziente()
        }

        val btnFormula = findViewById<Button>(R.id.btnFormula)

        btnFormula.setOnClickListener {
            showFormulaDialog()
        }

        val btnCalcola = findViewById<Button>(R.id.btnCalcola)

        btnCalcola.setOnClickListener {
            calculateDose()
        }


    }

    private fun selezionaFarmaco() {

        AlertDialog.Builder(this)
            .setTitle("Seleziona farmaco")
            .setSingleChoiceItems(farmaci, -1) { dialog, which ->

                farmacoSelezionato = farmaci[which]

                indicazioneSelezionata = null

                findViewById<Button>(R.id.btnIndicazione).text =
                    "Indicazione clinica"

                findViewById<Button>(R.id.btnSelezionaFarmaco).text =
                    farmacoSelezionato

                dialog.dismiss()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }

    private fun selezionaIndicazione() {

        if (farmacoSelezionato == null) {
            AlertDialog.Builder(this)
                .setTitle("Attenzione")
                .setMessage("Seleziona prima un farmaco.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val availableIndications = indicazioni[farmacoSelezionato]

        if (availableIndications.isNullOrEmpty()) {
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Seleziona indicazione clinica")
            .setItems(availableIndications) { dialog, which ->

                indicazioneSelezionata = availableIndications[which]

                findViewById<Button>(R.id.btnIndicazione).text =
                    indicazioneSelezionata

                dialog.dismiss()
            }
            .setNegativeButton("Annulla", null)
            .show()
    }



    private fun mostraDatiPaziente() {

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(50, 20, 50, 0)
        }

        val weightInput = android.widget.EditText(this).apply {
            hint = "Peso in kg"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(pesoPaziente?.toString() ?: "")
        }

        val heightInput = android.widget.EditText(this).apply {
            hint = "Altezza in cm"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(altezzaPaziente?.toString() ?: "")
        }

        val ageInput = android.widget.EditText(this).apply {
            hint = "Età in anni"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(etaPaziente?.toString() ?: "")
        }

        container.addView(weightInput)
        container.addView(heightInput)
        container.addView(ageInput)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Dati del paziente")
            .setView(container)
            .setPositiveButton("Salva", null)
            .setNegativeButton("Annulla", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val weight = weightInput.text.toString()
                        .replace(',', '.').toDoubleOrNull()

                    val height = heightInput.text.toString()
                        .replace(',', '.').toDoubleOrNull()

                    val age = ageInput.text.toString()
                        .toIntOrNull()

                    when {
                        weight == null || weight <= 0 -> {
                            weightInput.error = "Inserisci un peso valido"
                        }

                        height == null || height <= 0 -> {
                            heightInput.error = "Inserisci un'altezza valida"
                        }

                        age == null || age < 0 -> {
                            ageInput.error = "Inserisci un'età valida"
                        }

                        else -> {
                            pesoPaziente = weight
                            altezzaPaziente = height
                            etaPaziente = age

                            findViewById<Button>(R.id.btnDatipaziente).text =
                                "Peso: ${weight} kg"

                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }


    private fun showFormulaDialog() {

        if (farmacoSelezionato == null || indicazioneSelezionata == null) {
            AlertDialog.Builder(this)
                .setTitle("Attenzione")
                .setMessage(
                    "Seleziona prima un farmaco e un'indicazione clinica."
                )
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val formula = formulas[farmacoSelezionato] ?: "Formula non disponibile"

        selectedFormula = formula

        val message = """
        Farmaco: $farmacoSelezionato

        Indicazione: $indicazioneSelezionata

        Formula:
        $formula

        Vincoli:
        - Inserire valori validi.
        - Utilizzare le unità di misura corrette.
        - Verificare i limiti previsti dalla regola terapeutica.
    """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Formula e vincoli")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }


    private fun calculateDose() {

        when {
            farmacoSelezionato == null -> {
                showMessage(
                    "Attenzione",
                    "Seleziona prima un farmaco."
                )
            }

            indicazioneSelezionata == null -> {
                showMessage(
                    "Attenzione",
                    "Seleziona prima un'indicazione clinica."
                )
            }

            pesoPaziente == null ||
                    altezzaPaziente == null ||
                    etaPaziente == null -> {
                showMessage(
                    "Attenzione",
                    "Inserisci prima tutti i dati del paziente."
                )
            }

            else -> {
                showMessage(
                    "Calcolo non disponibile",
                    "Il farmaco selezionato è $farmacoSelezionato.\n\n" +
                            "La regola numerica di dosaggio non è ancora configurata. " +
                            "Sarà necessario caricare una regola verificata prima " +
                            "di poter calcolare la dose."
                )
            }
        }
    }

    private fun showMessage(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}