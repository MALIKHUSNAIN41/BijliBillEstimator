package com.example.bijlibillestimator

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private lateinit var predictor: BillMlPredictor

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        predictor = BillMlPredictor()

        // Optional XML IDs (agar activity_main.xml mein hon to automatic connect ho jayenge)
        val unitsInput = findOptionalView<EditText>("etUnits")
            ?: findOptionalView<EditText>("etMeterUnits")
        val loadFactorInput = findOptionalView<EditText>("etLoadFactor")
        val actualBillInput = findOptionalView<EditText>("etActualBill")
        val resultText = findOptionalView<TextView>("tvEstimatedBill")
            ?: findOptionalView<TextView>("tvResult")
        val estimateButton = findOptionalView<MaterialButton>("btnEstimateMeter")
            ?: findOptionalView<MaterialButton>("btnEstimate")
        val saveSampleButton = findOptionalView<MaterialButton>("btnSaveSample")
        val developerCredit = findOptionalView<TextView>("tvDeveloperCredit")

        developerCredit?.setOnClickListener {
            Toast.makeText(
                this,
                "Bijli Bill Estimator • Developed by Husnain Malik",
                Toast.LENGTH_SHORT
            ).show()
        }

        estimateButton?.setOnClickListener {
            val units = unitsInput?.text?.toString()?.trim()?.toDoubleOrNull()
            if (units == null || units <= 0.0) {
                Toast.makeText(this, "Valid units enter karein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val loadFactor = loadFactorInput?.text?.toString()?.trim()?.toDoubleOrNull()
                ?.coerceIn(0.8, 2.5)
                ?: 1.15

            val savedSamples = loadSavedSamples()
            val predictedBill = estimateBillWithMl(
                units = units,
                loadFactor = loadFactor,
                pastBills = savedSamples
            )

            val formatted = "Estimated Bill (ML): Rs. ${predictedBill.roundToInt()}"
            resultText?.text = formatted
            Toast.makeText(this, formatted, Toast.LENGTH_LONG).show()
        }

        saveSampleButton?.setOnClickListener {
            val units = unitsInput?.text?.toString()?.trim()?.toDoubleOrNull()
            val actualBill = actualBillInput?.text?.toString()?.trim()?.toDoubleOrNull()
            val loadFactor = loadFactorInput?.text?.toString()?.trim()?.toDoubleOrNull()
                ?.coerceIn(0.8, 2.5)
                ?: 1.15

            if (units == null || units <= 0.0 || actualBill == null || actualBill <= 0.0) {
                Toast.makeText(this, "Units aur actual bill dono enter karein", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            saveBillSample(BillSample(units = units, loadFactor = loadFactor, actualBill = actualBill))
            Toast.makeText(this, "Bill sample ML training ke liye save ho gaya", Toast.LENGTH_SHORT).show()
        }
    }

    private fun estimateBillWithMl(
        units: Double,
        loadFactor: Double = 1.15,
        pastBills: List<BillSample> = emptyList()
    ): Double {
        val trainingData = listOf(
            BillSample(100.0, 1.0, 3400.0),
            BillSample(200.0, 1.15, 7600.0),
            BillSample(350.0, 1.3, 14800.0),
            BillSample(500.0, 1.4, 23500.0)
        ) + pastBills

        predictor.train(trainingData)
        return predictor.predictBill(units, loadFactor)
    }

    private fun saveBillSample(sample: BillSample) {
        val prefs = getSharedPreferences("ml_bill_samples", MODE_PRIVATE)
        val existing = prefs.getStringSet("samples", emptySet())?.toMutableSet() ?: mutableSetOf()
        existing.add("${sample.units},${sample.loadFactor},${sample.actualBill}")
        prefs.edit().putStringSet("samples", existing).apply()
    }

    private fun loadSavedSamples(): List<BillSample> {
        val prefs = getSharedPreferences("ml_bill_samples", MODE_PRIVATE)
        val rawSet = prefs.getStringSet("samples", emptySet()).orEmpty()
        return rawSet.mapNotNull { entry ->
            val parts = entry.split(",")
            if (parts.size != 3) return@mapNotNull null
            val units = parts[0].toDoubleOrNull() ?: return@mapNotNull null
            val load = parts[1].toDoubleOrNull() ?: return@mapNotNull null
            val bill = parts[2].toDoubleOrNull() ?: return@mapNotNull null
            BillSample(units, load, bill)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T : View> findOptionalView(resName: String): T? {
        val resId = resources.getIdentifier(resName, "id", packageName)
        return if (resId != 0) findViewById<T>(resId) else null
    }
}