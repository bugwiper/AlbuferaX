package com.albuferax.ui.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.prefs.IUserPreferencesManager
import com.albuferax.data.remote.IQuoteRepository
import com.albuferax.data.repository.ICalculationRepository
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.PriceStatus
import com.albuferax.domain.model.SearchResult
import com.albuferax.domain.model.UserPrefs
import com.albuferax.domain.strategy.CalculationStrategy
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// German-locale display: strip trailing zeros and use a comma decimal separator (WR-02),
// matching the rest of the app and the comma-aware input parsing.
private fun Double.toPlainString() =
    toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')

@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val strategy: CalculationStrategy,
    private val prefsManager: IUserPreferencesManager,
    private val repository: ICalculationRepository,
    private val quoteRepository: IQuoteRepository
) : ViewModel() {

    internal var nowMs: () -> Long = { System.currentTimeMillis() }
    private var searchJob: Job? = null

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefsManager.prefsFlow.first().let { prefs ->
                val profile = prefs.depotProfile
                _uiState.update {
                    it.copy(
                        depotGroesse = prefs.depotSize.toPlainString(),
                        // Locked preset shows the preset percent; Freie Eingabe shows the stored risk.
                        depotRisiko = if (profile.isLocked) {
                            profile.riskPercent.toPlainString()
                        } else {
                            prefs.riskPercent.toPlainString()
                        },
                        depotProfile = profile,
                        isRisikoLocked = profile.isLocked
                    )
                }
                recalculate()
            }
        }
    }

    fun onKursChanged(value: String) {
        _uiState.update { state ->
            if (state.linkedSymbol != null) {
                state.copy(kurs = value, linkedSymbol = null, priceStatus = PriceStatus.Manuell)
            } else {
                state.copy(kurs = value)
            }
        }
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

    /**
     * Selecting a depot profile (DEPOT-02/03): a preset overwrites + locks the Depotrisiko field
     * with its percent; Freie Eingabe sets it to 0,0 and unlocks it. Always recalculates and
     * persists the active profile so it survives a relaunch (DEPOT-04).
     */
    fun onDepotProfileSelected(profile: DepotProfile) {
        _uiState.update {
            it.copy(
                depotProfile = profile,
                isRisikoLocked = profile.isLocked,
                // All branches use the profile's own percent: presets carry their value,
                // FREIE_EINGABE carries 0.0 → "0" (DEPOT-03).
                depotRisiko = profile.riskPercent.toPlainString()
            )
        }
        recalculate()
        persistPrefs()
    }

    fun onSpeichernClicked() {
        if (_uiState.value.result is CalculationResult.Success) {
            _uiState.update { it.copy(showSaveInput = true) }
        }
    }

    fun onSaveNameChanged(name: String) {
        _uiState.update { it.copy(saveNameInput = name) }
    }

    fun saveCurrentCalculation(name: String) {
        val result = _uiState.value.result as? CalculationResult.Success ?: return
        val input = buildCurrentInput() ?: return
        viewModelScope.launch {
            repository.saveCalculation(
                name,
                input,
                result,
                symbol = _uiState.value.linkedSymbol,
                depotProfile = _uiState.value.depotProfile.id
            )
            _uiState.update {
                it.copy(showSaveInput = false, saveNameInput = "", savedSnackbar = true)
            }
        }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(savedSnackbar = false) }
    }

    fun onSearchQueryChanged(query: String) {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = query) }
        if (query.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList(), isSearching = false) }
            return
        }
        _uiState.update { it.copy(isSearching = true) }
        searchJob = viewModelScope.launch(Dispatchers.IO) {
            kotlinx.coroutines.delay(300)
            val results = try { quoteRepository.searchSymbol(query) } catch (_: Exception) { emptyList() }
            _uiState.update { it.copy(searchResults = results, isSearching = false) }
        }
    }

    fun onSymbolSelected(result: SearchResult) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoadingPrice = true) }
            val price = try { quoteRepository.fetchPrice(result.symbol) } catch (_: Exception) { null }
            if (price != null) {
                _uiState.update { state ->
                    state.copy(
                        kurs = price.toString(),
                        linkedSymbol = result.symbol,
                        priceStatus = PriceStatus.Synchronisiert(nowMs()),
                        searchQuery = "${result.symbol} \u2013 ${result.name}",
                        searchResults = emptyList(),
                        isLoadingPrice = false
                    )
                }
                recalculate()
            } else {
                _uiState.update { it.copy(isLoadingPrice = false) }
            }
        }
    }

    fun onClearSymbol() {
        _uiState.update {
            it.copy(
                linkedSymbol = null,
                priceStatus = PriceStatus.Manuell,
                searchQuery = "",
                searchResults = emptyList()
            )
        }
    }

    fun onRefreshClicked() {
        val symbol = _uiState.value.linkedSymbol ?: return
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoadingPrice = true) }
            val price = try { quoteRepository.fetchPrice(symbol) } catch (_: Exception) { null }
            if (price != null) {
                _uiState.update {
                    it.copy(
                        kurs = price.toString(),
                        priceStatus = PriceStatus.Synchronisiert(nowMs()),
                        isLoadingPrice = false
                    )
                }
                recalculate()
            } else {
                _uiState.update { it.copy(isLoadingPrice = false) }
            }
        }
    }

    private fun buildCurrentInput(): CalculationInput? {
        val state = _uiState.value
        val kurs = state.kurs.parseLocaleDouble() ?: return null
        val stop = state.stop.parseLocaleDouble() ?: return null
        val depot = state.depotGroesse.parseLocaleDouble() ?: return null
        val risiko = state.depotRisiko.parseLocaleDouble() ?: return null
        return CalculationInput(kurs, stop, depot, risiko)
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
            prefsManager.save(
                UserPrefs(
                    depotSize = depot,
                    riskPercent = risiko,
                    depotProfile = state.depotProfile
                )
            )
        }
    }
}
