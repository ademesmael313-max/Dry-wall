package com.ceilingcraft.app.ui.screens.calculator

import androidx.lifecycle.ViewModel
import com.ceilingcraft.app.domain.calculator.MaterialCalculator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class CalculatorUiState(
    val lengthInput: String = "4.5",
    val widthInput: String = "3.6",
    val wastePercent: Int = 10,
    val showFormulas: Boolean = false,
    val estimate: MaterialCalculator.MaterialEstimate? = MaterialCalculator.calculate(4.5, 3.6, 10)
)

@HiltViewModel
class CalculatorViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onLengthChange(value: String) {
        _uiState.update { state ->
            val sanitized = value.filter { it.isDigit() || it == '.' }
            state.copy(
                lengthInput = sanitized,
                estimate = recalculate(sanitized, state.widthInput, state.wastePercent)
            )
        }
    }

    fun onWidthChange(value: String) {
        _uiState.update { state ->
            val sanitized = value.filter { it.isDigit() || it == '.' }
            state.copy(
                widthInput = sanitized,
                estimate = recalculate(state.lengthInput, sanitized, state.wastePercent)
            )
        }
    }

    fun onWasteChange(percent: Int) {
        _uiState.update { state ->
            state.copy(
                wastePercent = percent,
                estimate = recalculate(state.lengthInput, state.widthInput, percent)
            )
        }
    }

    fun toggleFormulas() {
        _uiState.update { it.copy(showFormulas = !it.showFormulas) }
    }

    private fun recalculate(
        lengthText: String,
        widthText: String,
        wastePercent: Int
    ): MaterialCalculator.MaterialEstimate? {
        val length = lengthText.toDoubleOrNull() ?: return null
        val width = widthText.toDoubleOrNull() ?: return null
        return MaterialCalculator.calculate(length, width, wastePercent)
    }
}
