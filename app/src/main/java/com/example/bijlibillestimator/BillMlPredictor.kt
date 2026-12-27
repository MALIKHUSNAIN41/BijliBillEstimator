package com.example.bijlibillestimator

import kotlin.math.max

data class BillSample(
    val units: Double,
    val loadFactor: Double,
    val actualBill: Double
)

class BillMlPredictor(
    private var weightUnits: Double = 32.0,
    private var weightLoad: Double = 1800.0,
    private var bias: Double = 1200.0
) {
    fun train(samples: List<BillSample>, epochs: Int = 600, learningRate: Double = 0.05) {
        if (samples.isEmpty()) return

        val maxUnits = max(1.0, samples.maxOf { it.units })
        val maxLoad = max(1.0, samples.maxOf { it.loadFactor })
        val maxBill = max(1.0, samples.maxOf { it.actualBill })

        var w1 = weightUnits * (maxUnits / maxBill)
        var w2 = weightLoad * (maxLoad / maxBill)
        var b = bias / maxBill

        repeat(epochs) {
            var dw1 = 0.0
            var dw2 = 0.0
            var db = 0.0

            for (s in samples) {
                val x1 = s.units / maxUnits
                val x2 = s.loadFactor / maxLoad
                val y = s.actualBill / maxBill

                val error = (w1 * x1 + w2 * x2 + b) - y
                dw1 += error * x1
                dw2 += error * x2
                db += error
            }

            val n = samples.size.toDouble()
            w1 -= learningRate * (dw1 / n)
            w2 -= learningRate * (dw2 / n)
            b -= learningRate * (db / n)
        }

        weightUnits = w1 * (maxBill / maxUnits)
        weightLoad = w2 * (maxBill / maxLoad)
        bias = b * maxBill
    }

    fun predictBill(units: Double, loadFactor: Double = 1.0): Double {
        return max(0.0, weightUnits * units + weightLoad * loadFactor + bias)
    }
}