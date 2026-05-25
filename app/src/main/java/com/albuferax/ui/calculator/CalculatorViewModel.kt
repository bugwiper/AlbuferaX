package com.albuferax.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.prefs.IUserPreferencesManager
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.UserPrefs
import com.albuferax.domain.strategy.CalculationStrategy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private fun Double.toPlainString() = toBigDecimal().stripTrailingZeros().toPlainString()

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val strategy: CalculationStrategy,
    private val prefsManager: IUserPreferencesManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsManager.prefsFlow.first().let { prefs ->
                _uiState.update {
                    it.copy(
                        depotGroesse = prefs.depotSize.toPlainString(),
                        depotRisiko = prefs.riskPercent.toPlainString()
                    )
                }
                recalculate()
            }
        }
    }

    fun onKursChanged(value: String) {
        _uiState.update { it.copy(kurs = value) }
        recalculate()
    }

    fun onStopChanged(value: String) {
        _uiState.update { it.copy(stop = value) }
        recalculate()
    }

    fun onDepotGroesseChanged(value: String) {
        _uiState.update { it.copy(depotGroesse = value) }
        recalculate()
        persistPrefs()
    }

    fun onDepotRisikoChanged(value: String) {
        _uiState.update { it.copy(depotRisiko = value) }
        recalculate()
        persistPrefs()
    }

    private fun String.parseLocaleDouble(): Double? =
        this.trim().replace(',', '.').toDoubleOrNull()

    private fun recalculate() {
        val state = _uiState.value
        val kurs = state.kurs.parseLocaleDouble()
        val stop = state.stop.parseLocaleDouble()
        val depot = state.depotGroesse.parseLocaleDouble()
        val risiko = state.depotRisiko.parseLocaleDouble()

        if (kurs == null || stop == null || depot == null || risiko == null) {
            _uiState.update { it.copy(result = null, stopError = null) }
            return
        }

        val input = CalculationInput(kurs, stop, depot, risiko)
        val calcResult = strategy.calculate(input)

        val stopErr = if (calcResult is CalculationResult.Error) calcResult.message else null
        _uiState.update { it.copy(result = calcResult, stopError = stopErr) }
    }

    private fun persistPrefs() {
        val state = _uiState.value
        val depot = state.depotGroesse.parseLocaleDouble() ?: return
        val risiko = state.depotRisiko.parseLocaleDouble() ?: return
        viewModelScope.launch {
            prefsManager.save(UserPrefs(depotSize = depot, riskPercent = risiko))
        }
    }
}
