package com.albuferax.ui.calculator

import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.PriceStatus
import com.albuferax.domain.model.SearchResult

data class CalculatorUiState(
    val kurs: String = "",
    val stop: String = "",
    val depotGroesse: String = "",
    val depotRisiko: String = "",
    val depotProfile: DepotProfile = DepotProfile.DEFAULT,
    val isRisikoLocked: Boolean = true,
    val result: CalculationResult? = null,   // null = incomplete inputs, show greyed card
    val stopError: String? = null,           // non-null = show inline error under Stop field
    val showSaveInput: Boolean = false,
    val saveNameInput: String = "",
    val savedSnackbar: Boolean = false,
    val linkedSymbol: String? = null,
    val priceStatus: PriceStatus = PriceStatus.Manuell,
    val searchQuery: String = "",
    val searchResults: List<SearchResult> = emptyList(),
    val isSearching: Boolean = false,
    val isLoadingPrice: Boolean = false,
)
