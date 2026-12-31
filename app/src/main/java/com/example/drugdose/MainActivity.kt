package com.example.drugdose

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale

import com.example.drugdose.DrugRepository
import com.example.drugdose.CalcolatoreDose

class MainActivity : AppCompatActivity() {

    private var farmacoSelezionato: String? = null

    private var indicazioneSelezionata: String? = null


    private var pesoPaziente: Double? = null
    private var altezzaPaziente: Double? = null
    private var etaPaziente: Int? = null

    private var selectedFormula: String? = null



    private lateinit var drugRepository: DrugRepository
    private var doseRules: List<DoseRule> = emptyList()


    private val doseCalculator = CalcolatoreDose()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        drugRepository = DrugRepository(this)

        try {
            doseRules = drugRepository.loadDoseRules()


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

        val btnInformazioni = findViewById<TextView>(R.id.btnInformazioni)

        btnInformazioni.setOnClickListener {
            val intent = android.content.Intent(this, InformazioniActivity::class.java)
            startActivity(intent)
        }


    }

    private fun selezionaFarmaco() {

        val availableDrugs = doseRules
            .map { it.drugName }
            .distinct()
            .sorted()
            .toMutableList()

        if (availableDrugs.isEmpty()) {
            showMessage(
                "Attenzione",
                "Nessun farmaco disponibile."
            )
            return
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 20, 40, 0)
        }

        val searchInput = android.widget.EditText(this).apply {
            hint = "Cerca un farmaco..."
            textSize = 16f
        }

        val listView = android.widget.ListView(this).apply {
            dividerHeight = 1
            isVerticalScrollBarEnabled = true
        }

        val adapter = object : android.widget.ArrayAdapter<String>(
            this,
            R.layout.item_farmaco,
            R.id.txtDrugItem,
            availableDrugs
        ) {}

        listView.adapter = adapter

        container.addView(
            searchInput,
            android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        container.addView(
            listView,
            android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                500
            )
        )

        val dialog = AlertDialog.Builder(this)
            .setTitle("Seleziona farmaco")
            .setView(container)
            .setNegativeButton("Annulla", null)
            .create()

        searchInput.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {}

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    adapter.filter.filter(s)
                }

                override fun afterTextChanged(
                    s: android.text.Editable?
                ) {}
            }
        )

        listView.setOnItemClickListener { _, _, position, _ ->

            farmacoSelezionato = adapter.getItem(position)

            indicazioneSelezionata = null
            selectedFormula = null

            findViewById<Button>(R.id.btnSelezionaFarmaco).text =
                farmacoSelezionato

            findViewById<Button>(R.id.btnIndicazione).text =
                "Indicazione clinica"

            findViewById<Button>(R.id.btnFormula).text =
                "Formula e vincoli"

            dialog.dismiss()
        }

        dialog.show()
    }
    private fun selezionaIndicazione() {

        if (farmacoSelezionato == null) {
            showMessage(
                "Attenzione",
                "Seleziona prima un farmaco."
            )
            return
        }

        val availableIndications = doseRules
            .filter { it.drugName == farmacoSelezionato }
            .map { it.indication }
            .distinct()
            .sorted()
            .toMutableList()

        if (availableIndications.isEmpty()) {
            showMessage(
                "Attenzione",
                "Nessuna indicazione disponibile."
            )
            return
        }

        val listView = android.widget.ListView(this).apply {
            dividerHeight = 0
            isVerticalScrollBarEnabled = true
        }

        val adapter = object : android.widget.ArrayAdapter<String>(
            this,
            R.layout.item_farmaco,
            R.id.txtDrugItem,
            availableIndications
        ) {}

        listView.adapter = adapter

        val dialog = AlertDialog.Builder(this)
            .setTitle("Seleziona indicazione clinica")
            .setView(listView)
            .setNegativeButton("Annulla", null)
            .create()

        listView.setOnItemClickListener { _, _, position, _ ->

            indicazioneSelezionata = adapter.getItem(position)

            findViewById<Button>(R.id.btnIndicazione).text =
                indicazioneSelezionata

            selectedFormula = null

            findViewById<Button>(R.id.btnFormula).text =
                "Formula e vincoli"

            dialog.dismiss()
        }

        dialog.show()
    }




    private fun mostraDatiPaziente() {

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 20, 48, 10)
        }

        val description = android.widget.TextView(this).apply {
            text = "Inserisci i dati del paziente necessari per il calcolo."
            textSize = 14f
            setTextColor(android.graphics.Color.rgb(100, 100, 100))
            setPadding(0, 0, 0, 24)
        }

        fun createInput(hintText: String, value: String, integerOnly: Boolean = false): android.widget.EditText {
            return android.widget.EditText(this).apply {
                hint = hintText
                textSize = 16f
                inputType = if (integerOnly) {
                    android.text.InputType.TYPE_CLASS_NUMBER
                } else {
                    android.text.InputType.TYPE_CLASS_NUMBER or
                            android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                }
                setText(value)
                setPadding(20, 12, 20, 12)
                backgroundTintList = android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.rgb(56, 142, 80)
                )
            }
        }

        val weightInput = createInput(
            "Peso in kg",
            pesoPaziente?.toString() ?: ""
        )

        val heightInput = createInput(
            "Altezza in cm",
            altezzaPaziente?.toString() ?: ""
        )

        val ageInput = createInput(
            "Età in anni",
            etaPaziente?.toString() ?: "",
            true
        )

        val btnAzzera = android.widget.Button(this).apply {
            text = "Azzera dati"
            setTextColor(android.graphics.Color.rgb(36, 92, 53))
            backgroundTintList = android.content.res.ColorStateList.valueOf(
                android.graphics.Color.rgb(232, 245, 233)
            )
        }

        container.addView(description)
        container.addView(weightInput)
        container.addView(heightInput)
        container.addView(ageInput)

        val space = android.view.View(this).apply {
            layoutParams = android.widget.LinearLayout.LayoutParams(
                1,
                16
            )
        }

        container.addView(space)
        container.addView(btnAzzera)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Dati del paziente")
            .setView(container)
            .setPositiveButton("Salva", null)
            .setNegativeButton("Annulla", null)
            .create()

        btnAzzera.setOnClickListener {
            weightInput.text.clear()
            heightInput.text.clear()
            ageInput.text.clear()

            pesoPaziente = null
            altezzaPaziente = null
            etaPaziente = null

            findViewById<Button>(R.id.btnDatipaziente).text =
                "Dati paziente"

            weightInput.error = null
            heightInput.error = null
            ageInput.error = null
        }

        dialog.setOnShowListener {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val weightText = weightInput.text.toString().trim()
                    val heightText = heightInput.text.toString().trim()
                    val ageText = ageInput.text.toString().trim()

                    val weight = if (weightText.isEmpty()) null else
                        weightText.replace(',', '.').toDoubleOrNull()

                    val height = if (heightText.isEmpty()) null else
                        heightText.replace(',', '.').toDoubleOrNull()

                    val age = if (ageText.isEmpty()) null else
                        ageText.toIntOrNull()

                    when {
                        weightText.isNotEmpty() && (weight == null || weight <= 0) ->
                            weightInput.error = "Inserisci un peso valido"

                        heightText.isNotEmpty() && (height == null || height <= 0) ->
                            heightInput.error = "Inserisci un'altezza valida"

                        ageText.isNotEmpty() && (age == null || age < 0) ->
                            ageInput.error = "Inserisci un'età valida"

                        else -> {
                            pesoPaziente = weight
                            altezzaPaziente = height
                            etaPaziente = age

                            findViewById<Button>(R.id.btnDatipaziente).text =
                                if (weight != null) "Peso: ${weight} kg"
                                else "Dati paziente"

                            dialog.dismiss()
                        }
                    }
                }
        }

        dialog.show()
    }


    private fun showFormulaDialog() {

        if (farmacoSelezionato == null || indicazioneSelezionata == null) {
            showMessage(
                "Attenzione",
                "Seleziona prima un farmaco e un'indicazione clinica."
            )
            return
        }

        val rule = doseRules.firstOrNull {
            it.drugName == farmacoSelezionato &&
                    it.indication == indicazioneSelezionata
        }

        if (rule == null) {
            showMessage(
                "Errore",
                "Regola di dosaggio non trovata."
            )
            return
        }

        selectedFormula = when (rule.doseType) {
            DoseType.PER_KG -> "Dose per peso"
            DoseType.PER_M2 -> "Dose per superficie corporea"
            DoseType.FIXED -> "Dose fissa"
            DoseType.WEIGHT_RANGE -> "Dose per fasce di peso"
        }

        val container = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 20, 48, 20)
        }

        fun addSection(title: String, content: String) {

            val titleView = android.widget.TextView(this).apply {
                text = title
                textSize = 16f
                setTextColor(android.graphics.Color.rgb(36, 92, 53))
                setTypeface(null, android.graphics.Typeface.BOLD)
            }

            val contentView = android.widget.TextView(this).apply {
                text = content
                textSize = 14f
                setTextColor(android.graphics.Color.rgb(80, 80, 80))
                setPadding(0, 8, 0, 18)
            }

            container.addView(titleView)
            container.addView(contentView)
        }

        addSection(
            "Farmaco e indicazione",
            "${rule.drugName}\n${rule.indication}"
        )

        addSection(
            "Formula di calcolo",
            selectedFormula ?: "Non specificata"
        )

        addSection(
            "Informazioni sul dosaggio",
            "Dose: ${rule.doseValue ?: "Non configurata"} ${rule.unit}\n" +
                    "Unità del risultato: ${rule.resultUnit}\n" +
                    "Dose minima: ${rule.minDose ?: "Non specificata"}\n" +
                    "Dose massima: ${rule.maxDose ?: "Non specificata"}"
        )

        addSection(
            "Limiti del paziente",
            "Peso minimo: ${rule.minWeight?.let { "$it kg" } ?: "Non specificato"}\n" +
                    "Età minima: ${rule.minAge?.let { "$it anni" } ?: "Non specificata"}\n" +
                    "Età massima: ${rule.maxAge?.let { "$it anni" } ?: "Non specificata"}"
        )

        addSection(
            "Frequenza e durata",
            "Frequenza: ${rule.frequency ?: "Non specificata"}\n" +
                    "Durata: ${rule.duration ?: "Non specificata"}"
        )

        addSection(
            "Avvertenze",
            rule.warnings.joinToString("\n") { "• $it" }
                .ifBlank { "Nessuna avvertenza configurata." }
        )

        addSection(
            "Fonte scientifica",
            buildString {
                append(rule.source.document)
                append("\nTipo: ${rule.source.type}")

                rule.source.sections?.let {
                    append("\nSezioni: $it")
                }
            }
        )

        val linkView = TextView(this).apply {
            text = if (rule.source.url != null) {
                "Apri documento"
            } else {
                "Collegamento non disponibile"
            }

            textSize = 14f
            setPadding(0, 0, 0, 24)

            if (rule.source.url != null) {
                val spannable = android.text.SpannableString("Apri documento")

                spannable.setSpan(
                    android.text.style.URLSpan(rule.source.url),
                    0,
                    spannable.length,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                text = spannable
                movementMethod = android.text.method.LinkMovementMethod.getInstance()
                setLinkTextColor(android.graphics.Color.rgb(46, 125, 50))
            } else {
                setTextColor(android.graphics.Color.GRAY)
            }
        }

        container.addView(linkView)

        val scrollView = android.widget.ScrollView(this).apply {
            addView(container)
            isFillViewport = true
        }

        AlertDialog.Builder(this)
            .setTitle("Formula e vincoli")
            .setView(scrollView)
            .setPositiveButton("Chiudi", null)
            .show()
    }


    private fun calculateDose() {

        if (farmacoSelezionato == null || indicazioneSelezionata == null) {
            showMessage(
                "Attenzione",
                "Seleziona un farmaco e un'indicazione clinica."
            )
            return
        }

        // Verifica dei dati richiesti dalla formula
        when (doseRules.firstOrNull {
            it.drugName == farmacoSelezionato &&
                    it.indication == indicazioneSelezionata
        }?.doseType) {

            DoseType.PER_KG -> {
                if (pesoPaziente == null) {
                    showMessage("Attenzione", "Inserisci il peso del paziente.")
                    return
                }
            }

            DoseType.PER_M2 -> {
                if (pesoPaziente == null || altezzaPaziente == null) {
                    showMessage(
                        "Attenzione",
                        "Inserisci peso e altezza del paziente."
                    )
                    return
                }
            }

            DoseType.WEIGHT_RANGE -> {
                if (pesoPaziente == null) {
                    showMessage("Attenzione", "Inserisci il peso del paziente.")
                    return
                }
            }

            DoseType.FIXED -> {
                // Non servono peso e altezza per una dose fissa.
            }

            null -> {
                showMessage("Errore", "Regola di dosaggio non trovata.")
                return
            }
        }

        val rule = doseRules.firstOrNull {
            it.drugName == farmacoSelezionato &&
                    it.indication == indicazioneSelezionata
        }

        if (rule == null) {
            showMessage(
                "Errore",
                "Non è stata trovata una regola di dosaggio."
            )
            return
        }

        // Controllo del peso minimo
        if (rule.minWeight != null) {
            if (pesoPaziente == null) {
                showMessage(
                    "Attenzione",
                    "Questa regola richiede l'inserimento del peso del paziente."
                )
                return
            }

            if (pesoPaziente!! < rule.minWeight) {
                showMessage(
                    "Peso non valido",
                    "Il peso inserito è inferiore al minimo previsto dalla regola (${rule.minWeight} kg)."
                )
                return
            }
        }

// Controllo dei limiti di età
        if (rule.minAge != null || rule.maxAge != null) {

            if (etaPaziente == null) {
                showMessage(
                    "Attenzione",
                    "Inserisci l'età del paziente per questa regola."
                )
                return
            }

            if (rule.minAge != null && etaPaziente!! < rule.minAge) {
                showMessage(
                    "Età non valida",
                    "L'età minima prevista per questa regola è ${rule.minAge} anni."
                )
                return
            }

            if (rule.maxAge != null && etaPaziente!! > rule.maxAge) {
                showMessage(
                    "Età non valida",
                    "L'età massima prevista per questa regola è ${rule.maxAge} anni."
                )
                return
            }
        }

        if (rule.doseType != DoseType.WEIGHT_RANGE &&
            rule.doseValue == null
        ) {
            showMessage(
                "Dosaggio non disponibile",
                "Per ${rule.drugName} nell'indicazione ${rule.indication} " +
                        "non è ancora stato configurato un dosaggio numerico. " +
                        "Consulta la fonte ufficiale prima di utilizzare questa regola."
            )
            return
        }

        val result = doseCalculator.calculate(
            rule = rule,
            weight = pesoPaziente ?: 0.0,
            height = altezzaPaziente ?: 0.0
        )

        when (result) {

            is DoseCalculationResult.Success -> {
                // Il calcolo è riuscito.
            }

            DoseCalculationResult.InvalidPatientData -> {
                val messaggio = when (rule.doseType) {
                    DoseType.PER_KG ->
                        "Inserisci un peso valido e maggiore di zero."

                    DoseType.PER_M2 ->
                        "Inserisci peso e altezza validi e maggiori di zero."

                    DoseType.WEIGHT_RANGE ->
                        "Inserisci un peso valido e maggiore di zero."

                    DoseType.FIXED ->
                        "I dati inseriti non sono validi."
                }

                showMessage(
                    "Dati del paziente non validi",
                    messaggio
                )
                return
            }

            DoseCalculationResult.WeightOutOfRange -> {
                val intervalliDisponibili = rule.weightRanges.joinToString("\n") {
                    "• Da ${it.minWeight} kg a ${it.maxWeight} kg"
                }

                showMessage(
                    "Peso fuori intervallo",
                    "Il peso inserito non rientra nelle fasce previste.\n\n" +
                            "Intervalli disponibili:\n$intervalliDisponibili"
                )
                return
            }

            DoseCalculationResult.MissingDoseValue -> {
                showMessage(
                    "Dosaggio non disponibile",
                    "Non è stato definito un valore di dose per questa indicazione."
                )
                return
            }

            DoseCalculationResult.UnsupportedFormula -> {
                showMessage(
                    "Formula non supportata",
                    "Questa formula non è ancora implementata."
                )
                return
            }
        }

        val doseResult = (result as DoseCalculationResult.Success).dose


        // Determina quale valore confrontare con i limiti
        val valueToCheck: Double? = when (rule.doseType) {

            DoseType.PER_KG,
            DoseType.PER_M2 -> {
                when (rule.doseLimitsUnit) {
                    rule.unit -> rule.doseValue
                    rule.resultUnit -> doseResult
                    else -> null
                }
            }

            DoseType.FIXED,
            DoseType.WEIGHT_RANGE -> {
                if (rule.doseLimitsUnit == rule.resultUnit ||
                    rule.doseLimitsUnit == rule.unit
                ) {
                    doseResult
                } else {
                    null
                }
            }
        }

        // Verifica che le unità siano compatibili
        if (valueToCheck == null &&
            (rule.minDose != null || rule.maxDose != null)
        ) {
            showMessage(
                "Errore nelle unità di misura",
                "Non è possibile confrontare la dose con i limiti configurati. " +
                        "Controlla doseLimitsUnit nel JSON."
            )
            return
        }

        // Controllo del limite minimo
        if (valueToCheck != null &&
            rule.minDose != null &&
            valueToCheck < rule.minDose
        ) {
            showMessage(
                "Attenzione",
                "Il valore calcolato è inferiore al limite minimo configurato."
            )
            return
        }

        // Controllo del limite massimo
        if (valueToCheck != null &&
            rule.maxDose != null &&
            valueToCheck > rule.maxDose
        ) {
            showMessage(
                "Attenzione",
                "Il valore calcolato supera il limite massimo configurato."
            )
            return
        }



// Prepara le avvertenze
        val warningsText = if (rule.warnings.isNotEmpty()) {
            rule.warnings.joinToString("\n") { "• $it" }
        } else {
            "Nessuna avvertenza configurata."
        }

// Carica il layout XML del risultato
        val resultView = layoutInflater.inflate(
            R.layout.dialog_result,
            null
        )

// Collega i dati ai rispettivi TextView
        resultView.findViewById<TextView>(R.id.txtDrugName).text =
            rule.drugName

        resultView.findViewById<TextView>(R.id.txtIndication).text =
            rule.indication

        val numberFormat = NumberFormat.getNumberInstance(Locale.ITALY).apply {
            maximumFractionDigits = 6
            minimumFractionDigits = 0
        }

        val formattedDose = numberFormat.format(doseResult)

        resultView.findViewById<TextView>(R.id.txtDoseResult).text =
            "$formattedDose ${rule.resultUnit}"

        resultView.findViewById<TextView>(R.id.txtFrequency).text =
            "Frequenza: ${rule.frequency ?: "Non specificata"}"

        resultView.findViewById<TextView>(R.id.txtDuration).text =
            "Durata: ${rule.duration ?: "Non specificata"}"

        resultView.findViewById<TextView>(R.id.txtWarnings).text =
            warningsText

        resultView.findViewById<TextView>(R.id.txtSource).text =
            buildString {
                append(rule.source.document)
                append("\nTipo: ${rule.source.type}")

                rule.source.sections?.let {
                    append("\nSezioni: $it")
                }
            }

// Mostra la schermata del risultato
        AlertDialog.Builder(this)
            .setView(resultView)
            .setPositiveButton("Chiudi", null)
            .show()

    }

    private fun showMessage(title: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}