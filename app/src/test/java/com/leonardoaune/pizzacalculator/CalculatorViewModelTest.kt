package com.leonardoaune.pizzacalculator

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculatorViewModelTest {
    @Test
    fun `default state calculates two medium pizzas`() {
        val viewModel = CalculatorViewModel()

        val calculation = viewModel.calculation as CalculationUiState.Success

        assertEquals(2, calculation.result.pizzaCount)
        assertEquals(600.0, calculation.result.totalDoughGrams, 0.0001)
    }

    @Test
    fun `method selection loads fermentation presets`() {
        val viewModel = CalculatorViewModel()

        viewModel.selectMethod(DoughMethod.POOLISH)

        assertEquals(DoughMethod.POOLISH, viewModel.uiState.method)
        assertEquals("70", viewModel.uiState.hydrationPercent)
        assertEquals("12", viewModel.uiState.prefermentHours)
        assertEquals("2", viewModel.uiState.bulkHours)
        assertEquals("2", viewModel.uiState.proofHours)
    }

    @Test
    fun `disabled ingredients ignore their previous text`() {
        val viewModel = CalculatorViewModel()
        viewModel.update {
            it.copy(
                saltEnabled = false,
                saltPercent = "invalid",
                sugarEnabled = false,
                sugarPercent = "invalid",
                oilEnabled = false,
                oilPercent = "invalid"
            )
        }

        val input = viewModel.uiState.toCalculatorInput()

        assertEquals(0.0, input.saltPercent, 0.0001)
        assertEquals(0.0, input.sugarPercent, 0.0001)
        assertEquals(0.0, input.oilPercent, 0.0001)
    }

    @Test
    fun `decimal commas are accepted`() {
        val viewModel = CalculatorViewModel()
        viewModel.update { it.copy(hydrationPercent = "65,5") }

        assertEquals(65.5, viewModel.uiState.toCalculatorInput().hydrationPercent, 0.0001)
    }

    @Test
    fun `invalid numbers produce a visible error`() {
        val viewModel = CalculatorViewModel()
        viewModel.update { it.copy(hydrationPercent = "") }

        assertTrue(viewModel.calculation is CalculationUiState.Error)
    }

    @Test
    fun `pizza sizes can be added and removed`() {
        val viewModel = CalculatorViewModel()
        val initialSize = viewModel.uiState.balls.size

        viewModel.addBall()
        val added = viewModel.uiState.balls.last()
        assertEquals(initialSize + 1, viewModel.uiState.balls.size)

        viewModel.removeBall(added.id)
        assertEquals(initialSize, viewModel.uiState.balls.size)
    }
}
