package com.albuferax.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.repository.ICalculationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: ICalculationRepository
) : ViewModel() {
    val savedCalculations: StateFlow<List<SavedCalculationEntity>> =
        repository.getAllSaved()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
