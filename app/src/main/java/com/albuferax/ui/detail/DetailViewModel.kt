package com.albuferax.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.remote.IQuoteRepository
import com.albuferax.data.repository.ICalculationRepository
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.PriceStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class DetailUiState(
    val name: String = "",
    val kurs: String = "",
    val stop: String = "",
    val depotSize: String = "",
    val riskPercent: String = "",
    val shares: Double? = null,
    val riskAmount: Double? = null,
    val positionValue: Double? = null,
    val linkedSymbol: String? = null,
    val priceStatus: PriceStatus = PriceStatus.Manuell,
    val priceTimestamp: Long? = null,
    val isLoadingPrice: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    /**
     * Read-only label of the profile this calculation was saved with (DEPOT-05).
     * Derived once in [DetailViewModel.init] from the stored profile id; NULL/legacy
     * ids degrade to "Freie Eingabe" (D-06). Never re-computed on edit — it reflects
     * the save-time profile, not the currently-edited risk value.
     */
    val depotProfileLabel: String = "Freie Eingabe"
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ICalculationRepository,
    private val quoteRepository: IQuoteRepository
) : ViewModel() {

    internal var nowMs: () -> Long = System::currentTimeMillis

    /** Test seam: dispatcher for the off-main price fetch (mirrors [nowMs]). */
    internal var ioDispatcher: CoroutineDispatcher = Dispatchers.IO

    private val calculationId: Long = checkNotNull(savedStateHandle["calculationId"])

    private val _detail = MutableStateFlow<SavedCalculationEntity?>(null)
    val detail: StateFlow<SavedCalculationEntity?> = _detail.asStateFlow()

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    private val _navBackEvent = MutableSharedFlow<Unit>(replay = 0)
    val navBackEvent: SharedFlow<Unit> = _navBackEvent.asSharedFlow()

    private val _clipboardEvent = MutableSharedFlow<String>(replay = 0)
    val clipboardEvent: SharedFlow<String> = _clipboardEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            val entity = repository.getById(calculationId)
            _detail.value = entity
            if (entity != null) {
                val priceStatus: PriceStatus = when {
                    entity.symbol != null && entity.priceTimestamp != null -> {
                        val age = nowMs() - entity.priceTimestamp
                        if (age > 15 * 60 * 1000L) PriceStatus.Veraltet(entity.priceTimestamp)
                        else PriceStatus.Synchronisiert(entity.priceTimestamp)
                    }
                    else -> PriceStatus.Manuell
                }
                _uiState.value = DetailUiState(
                    name = entity.name,
                    kurs = entity.currentPrice.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ','),
                    stop = entity.stopPrice.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ','),
                    depotSize = entity.depotSize.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ','),
                    riskPercent = entity.riskPercent.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ','),
                    shares = entity.shares,
                    riskAmount = entity.riskAmount,
                    positionValue = entity.positionValue,
                    linkedSymbol = entity.symbol,
                    priceStatus = priceStatus,
                    priceTimestamp = entity.priceTimestamp,
                    depotProfileLabel = DepotProfile.fromId(entity.depotProfile).label
                )
            }
        }
    }

    // --- Edit mutators ---

    fun onNameChanged(v: String) {
        _uiState.update { it.copy(name = v, error = null) }
    }

    fun onKursChanged(v: String) {
        _uiState.update { current ->
            val clearsSymbol = current.linkedSymbol != null
            val updated = current.copy(
                kurs = v,
                linkedSymbol = if (clearsSymbol) null else current.linkedSymbol,
                priceStatus = if (clearsSymbol) PriceStatus.Manuell else current.priceStatus,
                error = null
            )
            recalc(updated)
        }
    }

    fun onStopChanged(v: String) {
        _uiState.update { recalc(it.copy(stop = v, error = null)) }
    }

    fun onDepotSizeChanged(v: String) {
        _uiState.update { recalc(it.copy(depotSize = v, error = null)) }
    }

    fun onRiskPercentChanged(v: String) {
        _uiState.update { recalc(it.copy(riskPercent = v, error = null)) }
    }

    private fun recalc(state: DetailUiState): DetailUiState {
        val kurs = state.kurs.replace(',', '.').toDoubleOrNull()
        val stop = state.stop.replace(',', '.').toDoubleOrNull()
        val depot = state.depotSize.replace(',', '.').toDoubleOrNull()
        val risk = state.riskPercent.replace(',', '.').toDoubleOrNull()
        return if (kurs != null && stop != null && depot != null && risk != null && kurs > stop) {
            val shares = depot * risk / 100.0 / (kurs - stop)
            val riskAmount = shares * (kurs - stop)
            val positionValue = shares * kurs
            state.copy(shares = shares, riskAmount = riskAmount, positionValue = positionValue)
        } else {
            state.copy(shares = null, riskAmount = null, positionValue = null)
        }
    }

    // --- Save ---

    fun saveEdits() {
        val current = _uiState.value
        val kurs = current.kurs.replace(',', '.').toDoubleOrNull()
        val stop = current.stop.replace(',', '.').toDoubleOrNull()
        val depot = current.depotSize.replace(',', '.').toDoubleOrNull()
        val risk = current.riskPercent.replace(',', '.').toDoubleOrNull()

        if (kurs == null || stop == null || depot == null || risk == null) {
            _uiState.update { it.copy(error = "Ungültige Eingaben – bitte alle Felder prüfen.") }
            return
        }
        if (stop >= kurs) {
            _uiState.update { it.copy(error = "Stop muss kleiner als Kurs sein.") }
            return
        }

        val existingEntity = _detail.value ?: return
        val shares = depot * risk / 100.0 / (kurs - stop)
        val riskAmount = shares * (kurs - stop)
        val positionValue = shares * kurs

        val updatedEntity = existingEntity.copy(
            name = current.name,
            currentPrice = kurs,
            stopPrice = stop,
            depotSize = depot,
            riskPercent = risk,
            shares = shares,
            riskAmount = riskAmount,
            positionValue = positionValue,
            symbol = current.linkedSymbol,
            priceTimestamp = current.priceTimestamp
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            repository.update(updatedEntity)
            _detail.value = updatedEntity
            _uiState.update { it.copy(isSaving = false) }
            _navBackEvent.emit(Unit)
        }
    }

    // --- Price refresh ---

    fun refreshPrice() {
        val symbol = _uiState.value.linkedSymbol ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingPrice = true, error = null) }
            try {
                val price = withContext(ioDispatcher) { quoteRepository.fetchPrice(symbol) }
                if (price != null) {
                    val ts = nowMs()
                    _uiState.update { current ->
                        recalc(
                            current.copy(
                                kurs = price.toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ','),
                                priceTimestamp = ts,
                                priceStatus = PriceStatus.Synchronisiert(ts),
                                isLoadingPrice = false
                            )
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            priceStatus = PriceStatus.Manuell,
                            isLoadingPrice = false,
                            error = "Kurs konnte nicht geladen werden."
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        priceStatus = PriceStatus.Manuell,
                        isLoadingPrice = false,
                        error = "Fehler beim Laden des Kurses."
                    )
                }
            }
        }
    }

    // --- Existing actions ---

    fun deleteEntry() {
        viewModelScope.launch {
            repository.deleteById(calculationId)
            _navBackEvent.emit(Unit)
        }
    }

    fun onCopyToClipboard() {
        val entity = _detail.value ?: return
        viewModelScope.launch {
            _clipboardEvent.emit(buildShareText(entity))
        }
    }

    fun buildShareText(entity: SavedCalculationEntity? = _detail.value): String {
        val e = entity ?: return ""
        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.GERMANY)
        val dateStr = dateFormat.format(Date(e.savedAt))
        return """
AlbuferaX – Positionsgröße

Name: ${e.name}
Datum: $dateStr

Kurs:         ${e.currentPrice} €
Stop:         ${e.stopPrice} €
Depotgröße:   ${e.depotSize} €
Depotrisiko:  ${e.riskPercent} %

Anzahl Anteile:  ${"%.0f".format(e.shares)}
Risikobetrag:    ${"%.2f".format(e.riskAmount)} €
Positionswert:   ${"%.2f".format(e.positionValue)} €
        """.trimIndent()
    }
}
