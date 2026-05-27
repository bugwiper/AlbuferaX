package com.albuferax.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.repository.ICalculationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: ICalculationRepository
) : ViewModel() {

    private val calculationId: Long = checkNotNull(savedStateHandle["calculationId"])

    private val _detail = MutableStateFlow<SavedCalculationEntity?>(null)
    val detail: StateFlow<SavedCalculationEntity?> = _detail.asStateFlow()

    private val _navBackEvent = MutableSharedFlow<Unit>(replay = 0)
    val navBackEvent: SharedFlow<Unit> = _navBackEvent.asSharedFlow()

    private val _clipboardEvent = MutableSharedFlow<String>(replay = 0)
    val clipboardEvent: SharedFlow<String> = _clipboardEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            _detail.value = repository.getById(calculationId)
        }
    }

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
