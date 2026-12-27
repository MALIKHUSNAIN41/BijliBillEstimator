package com.example.bijlibillestimator

import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {

    private val wFans = 2.25
    private val wLights = 0.45
    private val wFridge = 4.50
    private val wHeavy = 45.00
    private val intercept = -38.00

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val sbFans = findViewById<SeekBar>(R.id.sbFans)
        val sbLights = findViewById<SeekBar>(R.id.sbLights)
        val sbFridge = findViewById<SeekBar>(R.id.sbFridge)
        val sbHeavy = findViewById<SeekBar>(R.id.sbHeavy)

        val tvFansLabel = findViewById<TextView>(R.id.tvFansLabel)
        val tvLightsLabel = findViewById<TextView>(R.id.tvLightsLabel)
        val tvFridgeLabel = findViewById<TextView>(R.id.tvFridgeLabel)
        val tvHeavyLabel = findViewById<TextView>(R.id.tvHeavyLabel)

        val etOldReading = findViewById<TextInputEditText>(R.id.etOldReading)
        val etNewReading = findViewById<TextInputEditText>(R.id.etNewReading)
        val btnMeterEstimate = findViewById<MaterialButton>(R.id.btnMeterEstimate)

        val btnCalculate = findViewById<MaterialButton>(R.id.btnCalculate)
        val tvStatusBadge = findViewById<TextView>(R.id.tvStatusBadge)
        val tvBillAmount = findViewById<TextView>(R.id.tvBillAmount)
        val tvUnitsSummary = findViewById<TextView>(R.id.tvUnitsSummary)
        val tvMeterLimit = findViewById<TextView>(R.id.tvMeterLimit)
        val pbLoadMeter = findViewById<ProgressBar>(R.id.pbLoadMeter)
        val tvLoadBreakdown = findViewById<TextView>(R.id.tvLoadBreakdown)
        val tvSmartTip = findViewById<TextView>(R.id.tvSmartTip)
        val tvDeveloperCredit = findViewById<TextView>(R.id.tvDeveloperCredit)

        val numFormat = NumberFormat.getNumberInstance(Locale.US)

        fun calculateAjkBill(units: Int): Pair<Int, String> {
            return when {
                units <= 100 -> ((units * 3.0).roundToInt()) to "Rs. 3/unit slab"
                units <= 300 -> (((100 * 3.0) + ((units - 100) * 5.0)).roundToInt()) to "Rs. 5/unit slab"
                else -> (((100 * 3.0) + (200 * 5.0) + ((units - 300) * 6.0)).roundToInt()) to "Rs. 6/unit slab"
            }
        }

        fun renderBillSummary(
            units: Int,
            sourceLabel: String,
            fanPct: Int,
            lightFridgePct: Int,
            heavyPct: Int
        ) {
            val (bill, rateLabel) = calculateAjkBill(units)

            tvBillAmount.text = "Rs. ${numFormat.format(bill)}"
            tvUnitsSummary.text = "$units kWh  •  $rateLabel  •  $sourceLabel"
            tvMeterLimit.text = "$units / 700 Units"
            pbLoadMeter.progress = min(700, units)

            when {
                units <= 150 -> {
                    tvStatusBadge.text = "SAFE USAGE"
                    tvStatusBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#064E3B"))
                    tvStatusBadge.setTextColor(Color.parseColor("#6EE7B7"))
                    pbLoadMeter.progressTintList = ColorStateList.valueOf(Color.parseColor("#22C55E"))
                }
                units <= 300 -> {
                    tvStatusBadge.text = "MODERATE"
                    tvStatusBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#0F2942"))
                    tvStatusBadge.setTextColor(Color.parseColor("#00E5FF"))
                    pbLoadMeter.progressTintList = ColorStateList.valueOf(Color.parseColor("#00E5FF"))
                }
                else -> {
                    tvStatusBadge.text = "HIGH ALERT"
                    tvStatusBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#451A03"))
                    tvStatusBadge.setTextColor(Color.parseColor("#FFB300"))
                    pbLoadMeter.progressTintList = ColorStateList.valueOf(Color.parseColor("#FFB300"))
                }
            }

            tvLoadBreakdown.text = "Fans: $fanPct%  |  Lights: $lightFridgePct%  |  Heavy: $heavyPct%"
            tvSmartTip.text = when {
                units > 300 -> "Smart Tip: 300+ slab shuru ho chuka hai; heavy appliances kam chalayein."
                units > 200 -> "Smart Tip: Peak hours mein extra fans aur lights off rakhein."
                else -> "Smart Tip: Aapka consumption balanced aur budget-friendly hai."
            }
            btnCalculate.text = "ESTIMATE BILL"
        }

        fun syncLabels() {
            tvFansLabel.text = "${sbFans.progress} hrs/day"
            tvLightsLabel.text = "${sbLights.progress} hrs/day"
            tvFridgeLabel.text = "${sbFridge.progress} hrs/day"
            tvHeavyLabel.text = "${sbHeavy.progress} hrs/day"
        }

        fun runPrediction() {
            val fans = sbFans.progress.toDouble()
            val lights = sbLights.progress.toDouble()
            val fridge = sbFridge.progress.toDouble()
            val heavy = sbHeavy.progress.toDouble()

            val rawUnits = (wFans * fans) + (wLights * lights) + (wFridge * fridge) + (wHeavy * heavy) + intercept
            val units = max(0, rawUnits.roundToInt())

            val totalWeight = max(
                1.0,
                (fans * wFans) + (lights * wLights) + (fridge * wFridge) + (heavy * wHeavy)
            )
            val fanPct = (((fans * wFans) / totalWeight) * 100).roundToInt()
            val lightFridgePct = ((((lights * wLights) + (fridge * wFridge)) / totalWeight) * 100).roundToInt()
            val heavyPct = (((heavy * wHeavy) / totalWeight) * 100).roundToInt()

            renderBillSummary(units, "Load Model", fanPct, lightFridgePct, heavyPct)
        }

        fun runMeterPrediction() {
            val oldText = etOldReading.text?.toString()?.trim().orEmpty()
            val newText = etNewReading.text?.toString()?.trim().orEmpty()

            val oldReading = oldText.toIntOrNull()
            val newReading = newText.toIntOrNull()

            if (oldReading == null || newReading == null) {
                Toast.makeText(this, "Old aur New dono meter reading darj karein", Toast.LENGTH_SHORT).show()
                return
            }

            if (newReading < oldReading) {
                Toast.makeText(this, "New reading Old reading se kam nahi ho sakti", Toast.LENGTH_SHORT).show()
                return
            }

            val units = newReading - oldReading
            renderBillSummary(units, "Meter ($oldReading->$newReading)", 0, 0, 100)
        }

        val listener = object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                syncLabels()
                if (fromUser) {
                    btnCalculate.text = "ESTIMATE BILL *"
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        }

        sbFans.setOnSeekBarChangeListener(listener)
        sbLights.setOnSeekBarChangeListener(listener)
        sbFridge.setOnSeekBarChangeListener(listener)
        sbHeavy.setOnSeekBarChangeListener(listener)

        syncLabels()
        runPrediction()

        btnCalculate.setOnClickListener { runPrediction() }
        btnMeterEstimate.setOnClickListener { runMeterPrediction() }

        tvDeveloperCredit.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("About Bijli Bill Estimator")
                .setMessage(
                    "Developed by: HUSNAIN MALIK\n" +
                            "Modes: Load Estimator + Meter Reading (New - Old)\n" +
                            "AJK Domestic Slabs: 1-100 Rs. 3, 101-300 Rs. 5, 300+ Rs. 6\n" +
                            "Note: Energy charges estimate hain; taxes aur adjustments alag ho sakte hain."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }
}