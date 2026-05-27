package com.albuferax.ui.calculator

import com.albuferax.domain.model.CalculationResult

data class CalculatorUiState(
    val kurs: String = "",
    val stop: String = "",
    val depotGroesse: String = "",
    val depotRisiko: String = "",
    val result: CalculationResult? = null,   // null = incomplete inputs, show greyed card
    val stopError: String? = null,           // non-null = show inline error under Stop field
    val showSaveInput: Boolean = false,
    val saveNameInput: String = "",
    val savedSnackbar: Boolean = false
)
