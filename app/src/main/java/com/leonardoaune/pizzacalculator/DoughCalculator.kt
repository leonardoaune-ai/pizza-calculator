package com.leonardoaune.pizzacalculator

enum class DoughMethod(
    val displayName: String,
    val description: String,
    val defaultHydrationPercent: Double,
    val defaultYeastPercent: Double,
    val defaultStarterPercent: Double,
    val defaultPrefermentHours: Double,
    val defaultBulkHours: Double,
    val defaultProofHours: Double
) {
    YEAST(
        "Yeast",
        "A straight dough with commercial yeast and no preferment.",
        65.0,
        0.2,
        20.0,
        0.0,
        2.0,
        2.0
    ),
    SOURDOUGH(
        "Sourdough",
        "A naturally leavened dough using active starter at 100% hydration.",
        75.0,
        0.2,
        20.0,
        0.0,
        4.0,
        3.0
    ),
    BIGA(
        "Biga",
        "A stiff preferment with 50% of the flour at 60% hydration.",
        65.0,
        0.2,
        20.0,
        16.0,
        2.0,
        2.0
    ),
    POOLISH(
        "Poolish",
        "A loose preferment with 30% of the flour at 100% hydration.",
        70.0,
        0.1,
        20.0,
        12.0,
        2.0,
        2.0
    )
}

data class DoughBallInput(
    val name: String,
    val gramsPerPizza: Double,
    val count: Int
)

data class CalculatorInput(
    val balls: List<DoughBallInput>,
    val method: DoughMethod,
    val hydrationPercent: Double,
    val saltPercent: Double,
    val sugarPercent: Double,
    val oilPercent: Double,
    val yeastPercent: Double,
    val starterPercent: Double,
    val prefermentHours: Double,
    val bulkHours: Double,
    val proofHours: Double
)

data class PrefermentResult(
    val name: String,
    val flourGrams: Double,
    val waterGrams: Double,
    val yeastGrams: Double
) {
    val totalGrams: Double
        get() = flourGrams + waterGrams + yeastGrams
}

data class FermentationResult(
    val prefermentHours: Double,
    val bulkHours: Double,
    val proofHours: Double
) {
    val totalHours: Double
        get() = prefermentHours + bulkHours + proofHours
}

data class DoughResult(
    val pizzaCount: Int,
    val totalDoughGrams: Double,
    val flourGrams: Double,
    val waterGrams: Double,
    val saltGrams: Double,
    val sugarGrams: Double,
    val oilGrams: Double,
    val yeastGrams: Double,
    val starterGrams: Double,
    val finalFlourGrams: Double,
    val finalWaterGrams: Double,
    val finalYeastGrams: Double,
    val preferment: PrefermentResult?,
    val fermentation: FermentationResult
)

object DoughCalculator {
    fun calculate(input: CalculatorInput): DoughResult {
        require(input.balls.isNotEmpty()) { "Add at least one pizza size." }
        input.balls.forEach { ball ->
            require(ball.gramsPerPizza.isFinite() && ball.gramsPerPizza > 0.0) {
                "Each pizza size must weigh more than 0 g."
            }
            require(ball.count >= 0) { "Pizza quantities cannot be negative." }
        }

        val pizzaCount = input.balls.sumOf { it.count }
        require(pizzaCount > 0) { "Set at least one pizza quantity above 0." }

        val totalDoughGrams = input.balls.sumOf { it.gramsPerPizza * it.count }
        require(input.hydrationPercent.isFinite() && input.hydrationPercent > 0.0 && input.hydrationPercent <= 150.0) {
            "Hydration must be between 0 and 150%."
        }
        requireNonNegative(input.saltPercent, "Salt")
        requireNonNegative(input.sugarPercent, "Sugar")
        requireNonNegative(input.oilPercent, "Oil")
        requireNonNegative(input.yeastPercent, "Yeast")
        requireNonNegative(input.starterPercent, "Starter")
        requireNonNegative(input.prefermentHours, "Preferment time")
        requireNonNegative(input.bulkHours, "Bulk fermentation time")
        requireNonNegative(input.proofHours, "Proofing time")

        if (input.method == DoughMethod.SOURDOUGH) {
            require(input.starterPercent > 0.0) { "Sourdough requires a starter percentage above 0%." }
        } else {
            require(input.yeastPercent > 0.0) { "This method requires a yeast percentage above 0%." }
        }

        val hydrationRatio = input.hydrationPercent / 100.0
        val saltRatio = input.saltPercent / 100.0
        val sugarRatio = input.sugarPercent / 100.0
        val oilRatio = input.oilPercent / 100.0
        val yeastRatio = if (input.method == DoughMethod.SOURDOUGH) 0.0 else input.yeastPercent / 100.0
        val totalFlourGrams = totalDoughGrams / (1.0 + hydrationRatio + saltRatio + sugarRatio + oilRatio + yeastRatio)
        val totalWaterGrams = totalFlourGrams * hydrationRatio
        val saltGrams = totalFlourGrams * saltRatio
        val sugarGrams = totalFlourGrams * sugarRatio
        val oilGrams = totalFlourGrams * oilRatio
        val yeastGrams = totalFlourGrams * yeastRatio

        var preferment: PrefermentResult? = null
        var finalFlourGrams = totalFlourGrams
        var finalWaterGrams = totalWaterGrams
        var finalYeastGrams = yeastGrams
        var starterGrams = 0.0

        when (input.method) {
            DoughMethod.YEAST -> Unit

            DoughMethod.SOURDOUGH -> {
                starterGrams = totalFlourGrams * input.starterPercent / 100.0
                val starterFlourGrams = starterGrams / 2.0
                val starterWaterGrams = starterGrams / 2.0
                require(starterFlourGrams <= totalFlourGrams && starterWaterGrams <= totalWaterGrams + 0.000001) {
                    "The starter amount is too high for this flour and hydration."
                }
                preferment = PrefermentResult(
                    name = "Sourdough starter",
                    flourGrams = starterFlourGrams,
                    waterGrams = starterWaterGrams,
                    yeastGrams = 0.0
                )
                finalFlourGrams = totalFlourGrams - starterFlourGrams
                finalWaterGrams = (totalWaterGrams - starterWaterGrams).coerceAtLeast(0.0)
                finalYeastGrams = 0.0
            }

            DoughMethod.BIGA, DoughMethod.POOLISH -> {
                val prefermentFlourRatio = if (input.method == DoughMethod.BIGA) 0.5 else 0.3
                val prefermentHydrationRatio = if (input.method == DoughMethod.BIGA) 0.6 else 1.0
                val prefermentFlourGrams = totalFlourGrams * prefermentFlourRatio
                val prefermentWaterGrams = prefermentFlourGrams * prefermentHydrationRatio
                require(prefermentWaterGrams <= totalWaterGrams + 0.000001) {
                    "Hydration is too low for this preferment. Increase hydration or choose another method."
                }
                val prefermentYeastGrams = yeastGrams * prefermentFlourRatio
                preferment = PrefermentResult(
                    name = input.method.displayName,
                    flourGrams = prefermentFlourGrams,
                    waterGrams = prefermentWaterGrams,
                    yeastGrams = prefermentYeastGrams
                )
                finalFlourGrams = totalFlourGrams - prefermentFlourGrams
                finalWaterGrams = (totalWaterGrams - prefermentWaterGrams).coerceAtLeast(0.0)
                finalYeastGrams = yeastGrams - prefermentYeastGrams
            }
        }

        return DoughResult(
            pizzaCount = pizzaCount,
            totalDoughGrams = totalDoughGrams,
            flourGrams = totalFlourGrams,
            waterGrams = totalWaterGrams,
            saltGrams = saltGrams,
            sugarGrams = sugarGrams,
            oilGrams = oilGrams,
            yeastGrams = yeastGrams,
            starterGrams = starterGrams,
            finalFlourGrams = finalFlourGrams,
            finalWaterGrams = finalWaterGrams,
            finalYeastGrams = finalYeastGrams,
            preferment = preferment,
            fermentation = FermentationResult(
                prefermentHours = input.prefermentHours,
                bulkHours = input.bulkHours,
                proofHours = input.proofHours
            )
        )
    }

    private fun requireNonNegative(value: Double, name: String) {
        require(value.isFinite() && value >= 0.0) { "$name cannot be negative." }
    }
}
