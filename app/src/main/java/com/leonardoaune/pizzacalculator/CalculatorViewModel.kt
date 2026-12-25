package com.leonardoaune.pizzacalculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class DoughBallUiState(
    val id: Int,
    val name: String,
    val gramsPerPizza: String,
    val count: String
) {
    val displayName: String
        get() = name.ifBlank { "Unnamed size" }
}

data class CalculatorUiState(
    val balls: List<DoughBallUiState> = listOf(
        DoughBallUiState(1, "Small", "250", "0"),
        DoughBallUiState(2, "Medium", "300", "2"),
        DoughBallUiState(3, "Large", "350", "0")
    ),
    val method: DoughMethod = DoughMethod.YEAST,
    val hydrationPercent: String = "65",
    val saltEnabled: Boolean = true,
    val saltPercent: String = "2.5",
    val sugarEnabled: Boolean = false,
    val sugarPercent: String = "1",
    val oilEnabled: Boolean = false,
    val oilPercent: String = "2",
    val yeastPercent: String = "0.2",
    val starterPercent: String = "20",
    val prefermentHours: String = "0",
    val bulkHours: String = "2",
    val proofHours: String = "2"
) {
    fun toCalculatorInput(): CalculatorInput = CalculatorInput(
        balls = balls.map { ball ->
            DoughBallInput(
                name = ball.displayName,
                gramsPerPizza = ball.gramsPerPizza.toDoubleValue("weight for ${ball.displayName}"),
                count = ball.count.toIntValue("quantity for ${ball.displayName}")
            )
        },
        method = method,
        hydrationPercent = hydrationPercent.toDoubleValue("hydration percentage"),
        saltPercent = if (saltEnabled) saltPercent.toDoubleValue("salt percentage") else 0.0,
        sugarPercent = if (sugarEnabled) sugarPercent.toDoubleValue("sugar percentage") else 0.0,
        oilPercent = if (oilEnabled) oilPercent.toDoubleValue("oil percentage") else 0.0,
        yeastPercent = if (method == DoughMethod.SOURDOUGH) {
            0.0
        } else {
            yeastPercent.toDoubleValue("yeast percentage")
        },
        starterPercent = if (method == DoughMethod.SOURDOUGH) {
            starterPercent.toDoubleValue("starter percentage")
        } else {
            0.0
        },
        prefermentHours = if (method == DoughMethod.BIGA || method == DoughMethod.POOLISH) {
            prefermentHours.toDoubleValue("preferment time")
        } else {
            0.0
        },
        bulkHours = bulkHours.toDoubleValue("bulk fermentation time"),
        proofHours = proofHours.toDoubleValue("proofing time")
    )
}

sealed interface CalculationUiState {
    data class Success(val result: DoughResult) : CalculationUiState
    data class Error(val message: String) : CalculationUiState
}

class CalculatorViewModel : ViewModel() {
    var uiState by mutableStateOf(CalculatorUiState())
        private set

    val calculation: CalculationUiState
        get() = try {
            CalculationUiState.Success(DoughCalculator.calculate(uiState.toCalculatorInput()))
        } catch (error: IllegalArgumentException) {
            CalculationUiState.Error(error.message ?: "Check the entered values.")
        }

    fun update(transform: (CalculatorUiState) -> CalculatorUiState) {
        uiState = transform(uiState)
    }

    fun selectMethod(method: DoughMethod) {
        update { current ->
            current.copy(
                method = method,
                hydrationPercent = method.defaultHydrationPercent.toEditableString(),
                yeastPercent = method.defaultYeastPercent.toEditableString(),
                starterPercent = method.defaultStarterPercent.toEditableString(),
                prefermentHours = method.defaultPrefermentHours.toEditableString(),
                bulkHours = method.defaultBulkHours.toEditableString(),
                proofHours = method.defaultProofHours.toEditableString()
            )
        }
    }

    fun addBall() {
        update { current ->
            val nextId = (current.balls.maxOfOrNull { it.id } ?: 0) + 1
            current.copy(
                balls = current.balls + DoughBallUiState(nextId, "New size", "300", "1")
            )
        }
    }

    fun removeBall(id: Int) {
        update { current ->
            if (current.balls.size <= 1) {
                current
            } else {
                current.copy(balls = current.balls.filterNot { it.id == id })
            }
        }
    }

    fun reset() {
        uiState = CalculatorUiState()
    }
}

private fun String.toDoubleValue(label: String): Double {
    val value = replace(',', '.').toDoubleOrNull()
    require(value != null) { "Enter a valid $label." }
    return value
}

private fun String.toIntValue(label: String): Int {
    val value = toIntOrNull()
    require(value != null) { "Enter a valid $label." }
    return value
}

private fun Double.toEditableString(): String =
    if (this % 1.0 == 0.0) toInt().toString() else toString()
