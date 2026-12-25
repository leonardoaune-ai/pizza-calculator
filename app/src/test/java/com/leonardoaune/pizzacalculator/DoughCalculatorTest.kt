package com.leonardoaune.pizzacalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class DoughCalculatorTest {
    @Test
    fun `multiple pizza sizes determine total dough and flour`() {
        val result = DoughCalculator.calculate(
            input(
                balls = listOf(
                    DoughBallInput("Small", 250.0, 1),
                    DoughBallInput("Medium", 300.0, 2)
                ),
                hydration = 65.0,
                salt = 2.5,
                sugar = 1.0,
                oil = 2.0,
                yeast = 0.2
            )
        )

        assertEquals(3, result.pizzaCount)
        assertEquals(850.0, result.totalDoughGrams, 0.0001)
        assertEquals(850.0 / 1.707, result.flourGrams, 0.0001)
        assertEquals(result.flourGrams * 0.65, result.waterGrams, 0.0001)
        assertEquals(result.flourGrams * 0.025, result.saltGrams, 0.0001)
        assertEquals(result.flourGrams * 0.01, result.sugarGrams, 0.0001)
        assertEquals(result.flourGrams * 0.02, result.oilGrams, 0.0001)
        assertNull(result.preferment)
        assertStageWeightsAddUp(result)
    }

    @Test
    fun `poolish splits flour water and yeast into two stages`() {
        val result = DoughCalculator.calculate(
            input(
                method = DoughMethod.POOLISH,
                hydration = 70.0,
                yeast = 0.1,
                prefermentHours = 12.0,
                bulkHours = 2.0,
                proofHours = 2.5
            )
        )

        val preferment = requireNotNull(result.preferment)
        assertEquals(result.flourGrams * 0.3, preferment.flourGrams, 0.0001)
        assertEquals(preferment.flourGrams, preferment.waterGrams, 0.0001)
        assertEquals(result.yeastGrams * 0.3, preferment.yeastGrams, 0.0001)
        assertEquals(result.flourGrams * 0.7, result.finalFlourGrams, 0.0001)
        assertEquals(16.5, result.fermentation.totalHours, 0.0001)
        assertStageWeightsAddUp(result)
    }

    @Test
    fun `biga uses fifty percent flour at sixty percent hydration`() {
        val result = DoughCalculator.calculate(
            input(
                method = DoughMethod.BIGA,
                prefermentHours = 16.0
            )
        )

        val preferment = requireNotNull(result.preferment)
        assertEquals(result.flourGrams * 0.5, preferment.flourGrams, 0.0001)
        assertEquals(preferment.flourGrams * 0.6, preferment.waterGrams, 0.0001)
        assertEquals(20.0, result.fermentation.totalHours, 0.0001)
        assertStageWeightsAddUp(result)
    }

    @Test
    fun `sourdough starter contributes flour and water without commercial yeast`() {
        val result = DoughCalculator.calculate(
            input(
                method = DoughMethod.SOURDOUGH,
                hydration = 75.0,
                starter = 20.0,
                bulkHours = 4.0,
                proofHours = 3.0
            )
        )

        val preferment = requireNotNull(result.preferment)
        assertEquals(result.flourGrams * 0.2, result.starterGrams, 0.0001)
        assertEquals(result.starterGrams / 2.0, preferment.flourGrams, 0.0001)
        assertEquals(result.starterGrams / 2.0, preferment.waterGrams, 0.0001)
        assertEquals(0.0, result.yeastGrams, 0.0001)
        assertEquals(result.flourGrams - preferment.flourGrams, result.finalFlourGrams, 0.0001)
        assertEquals(result.waterGrams - preferment.waterGrams, result.finalWaterGrams, 0.0001)
        assertEquals(7.0, result.fermentation.totalHours, 0.0001)
        assertStageWeightsAddUp(result)
    }

    @Test
    fun `optional ingredients can be excluded`() {
        val result = DoughCalculator.calculate(
            input(salt = 0.0, sugar = 0.0, oil = 0.0)
        )

        assertEquals(0.0, result.saltGrams, 0.0001)
        assertEquals(0.0, result.sugarGrams, 0.0001)
        assertEquals(0.0, result.oilGrams, 0.0001)
        assertStageWeightsAddUp(result)
    }

    @Test
    fun `rejects an order with no pizzas`() {
        assertThrows(IllegalArgumentException::class.java) {
            DoughCalculator.calculate(
                input(balls = listOf(DoughBallInput("Medium", 300.0, 0)))
            )
        }
    }

    @Test
    fun `rejects hydration that cannot supply the preferment`() {
        assertThrows(IllegalArgumentException::class.java) {
            DoughCalculator.calculate(
                input(method = DoughMethod.POOLISH, hydration = 20.0)
            )
        }
    }

    @Test
    fun `rejects negative fermentation times`() {
        assertThrows(IllegalArgumentException::class.java) {
            DoughCalculator.calculate(input(bulkHours = -1.0))
        }
    }

    private fun assertStageWeightsAddUp(result: DoughResult) {
        val stageTotal = result.finalFlourGrams +
            result.finalWaterGrams +
            result.finalYeastGrams +
            result.saltGrams +
            result.sugarGrams +
            result.oilGrams +
            (result.preferment?.totalGrams ?: 0.0)
        assertEquals(result.totalDoughGrams, stageTotal, 0.0001)
    }

    private fun input(
        balls: List<DoughBallInput> = listOf(DoughBallInput("Medium", 300.0, 1)),
        method: DoughMethod = DoughMethod.YEAST,
        hydration: Double = 65.0,
        salt: Double = 2.5,
        sugar: Double = 0.0,
        oil: Double = 0.0,
        yeast: Double = 0.2,
        starter: Double = 20.0,
        prefermentHours: Double = 0.0,
        bulkHours: Double = 2.0,
        proofHours: Double = 2.0
    ) = CalculatorInput(
        balls = balls,
        method = method,
        hydrationPercent = hydration,
        saltPercent = salt,
        sugarPercent = sugar,
        oilPercent = oil,
        yeastPercent = yeast,
        starterPercent = starter,
        prefermentHours = prefermentHours,
        bulkHours = bulkHours,
        proofHours = proofHours
    )
}
