package com.albuferax.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.PriceStatus
import com.albuferax.ui.history.HistoryBottomSheet
import com.albuferax.ui.history.HistoryViewModel

private fun formatPriceTimestamp(timestamp: Long): String {
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = timestamp }
    val todayCal = java.util.Calendar.getInstance()
    return if (cal.get(java.util.Calendar.DAY_OF_YEAR) == todayCal.get(java.util.Calendar.DAY_OF_YEAR) &&
               cal.get(java.util.Calendar.YEAR) == todayCal.get(java.util.Calendar.YEAR)) {
        java.text.SimpleDateFormat("HH:mm", java.util.Locale.GERMANY).format(timestamp)
    } else {
        java.text.SimpleDateFormat("dd.MM. HH:mm", java.util.Locale.GERMANY).format(timestamp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onNavigateToDetail: (Long) -> Unit = {},
    viewModel: CalculatorViewModel = hiltViewModel(),
    historyViewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showHistory by remember { mutableStateOf(false) }

    // Show snackbar when savedSnackbar becomes true
    LaunchedEffect(uiState.savedSnackbar) {
        if (uiState.savedSnackbar) {
            snackbarHostState.showSnackbar("Gespeichert ✓")
            viewModel.onSnackbarShown()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("AlbuferaX") })
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Search field
            Box {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    label = { Text("Wertpapier suchen") },
                    placeholder = { Text("z.B. Apple oder AAPL") },
                    trailingIcon = {
                        if (uiState.linkedSymbol != null) {
                            IconButton(onClick = { viewModel.onClearSymbol() }) {
                                Icon(Icons.Default.Clear, contentDescription = "Symbol entfernen")
                            }
                        }
                    },
                    readOnly = uiState.linkedSymbol != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = uiState.searchResults.isNotEmpty() && uiState.linkedSymbol == null,
                    onDismissRequest = { viewModel.onSearchQueryChanged("") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    uiState.searchResults.forEach { result ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        "${result.symbol}  ${result.exchange}",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(result.name, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        result.type,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                            },
                            onClick = { viewModel.onSymbolSelected(result) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Field 1: Kurs
            OutlinedTextField(
                value = uiState.kurs,
                onValueChange = { viewModel.onKursChanged(it) },
                label = { Text("Kurs") },
                suffix = { Text("€") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Price status badge + refresh button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                val status = uiState.priceStatus
                val badgeLabel: String
                val badgeColor: Color
                val badgeIcon: androidx.compose.ui.graphics.vector.ImageVector?
                when (status) {
                    is PriceStatus.Manuell -> {
                        badgeLabel = "Manuell"
                        badgeColor = MaterialTheme.colorScheme.surfaceVariant
                        badgeIcon = null
                    }
                    is PriceStatus.Synchronisiert -> {
                        badgeLabel = "Synchronisiert · ${formatPriceTimestamp(status.timestamp)}"
                        badgeColor = Color(0xFF1B5E20).copy(alpha = 0.12f)
                        badgeIcon = Icons.Default.CheckCircle
                    }
                    is PriceStatus.Veraltet -> {
                        badgeLabel = "Veraltet · ${formatPriceTimestamp(status.timestamp)}"
                        badgeColor = Color(0xFFF57F17).copy(alpha = 0.12f)
                        badgeIcon = Icons.Default.Warning
                    }
                }
                SuggestionChip(
                    onClick = {},
                    label = { Text(badgeLabel, style = MaterialTheme.typography.labelSmall) },
                    icon = badgeIcon?.let { icon -> { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) } },
                    colors = SuggestionChipDefaults.suggestionChipColors(containerColor = badgeColor),
                    modifier = Modifier.weight(1f)
                )
                AnimatedVisibility(visible = uiState.linkedSymbol != null) {
                    if (uiState.isLoadingPrice) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp).padding(start = 8.dp))
                    } else {
                        IconButton(onClick = { viewModel.onRefreshClicked() }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Kurs aktualisieren")
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Field 2: Stop (with error)
            OutlinedTextField(
                value = uiState.stop,
                onValueChange = { viewModel.onStopChanged(it) },
                label = { Text("Stop") },
                suffix = { Text("€") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                isError = uiState.stopError != null,
                supportingText = if (uiState.stopError != null) {
                    { Text(uiState.stopError!!) }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Field 3: Depot profile dropdown (DEPOT-01) — between Stop and Depotgröße
            var depotMenuExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = depotMenuExpanded,
                onExpandedChange = { depotMenuExpanded = it }
            ) {
                OutlinedTextField(
                    value = uiState.depotProfile.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Depot") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = depotMenuExpanded)
                    },
                    singleLine = true,
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = depotMenuExpanded,
                    onDismissRequest = { depotMenuExpanded = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DepotProfile.entries.forEach { profile ->
                        DropdownMenuItem(
                            text = { Text(profile.label) },
                            onClick = {
                                viewModel.onDepotProfileSelected(profile)
                                depotMenuExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Field 4: Depotgröße
            OutlinedTextField(
                value = uiState.depotGroesse,
                onValueChange = { viewModel.onDepotGroesseChanged(it) },
                label = { Text("Depotgröße") },
                suffix = { Text("€") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            // Field 5: Depotrisiko (greyed/disabled when a preset locks it, D-04)
            OutlinedTextField(
                value = uiState.depotRisiko,
                onValueChange = { viewModel.onDepotRisikoChanged(it) },
                label = { Text("Depotrisiko") },
                suffix = { Text("%") },
                enabled = !uiState.isRisikoLocked,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Result card
            val isResultValid = uiState.result is CalculationResult.Success
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isResultValid)
                        MaterialTheme.colorScheme.secondaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (uiState.result is CalculationResult.Success) {
                        val r = uiState.result as CalculationResult.Success
                        ResultRow(label = "Anzahl Anteile", value = "%.0f".format(r.shares))
                        ResultRow(label = "Risikobetrag",   value = "%.2f €".format(r.riskAmount))
                        ResultRow(label = "Positionswert",  value = "%.2f €".format(r.positionValue))
                    } else {
                        Text("—", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f))
                    }
                }
            }

            // Action buttons — shown only when result is Success
            AnimatedVisibility(visible = isResultValid) {
                Column {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.onSpeichernClicked() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Speichern")
                        }
                        OutlinedButton(
                            onClick = { showHistory = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Verlauf")
                        }
                    }
                }
            }

            // Inline save name input
            AnimatedVisibility(visible = uiState.showSaveInput) {
                Column {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = uiState.saveNameInput,
                        onValueChange = { viewModel.onSaveNameChanged(it) },
                        label = { Text("Name") },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.saveCurrentCalculation(uiState.saveNameInput) }
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    // History bottom sheet
    if (showHistory) {
        HistoryBottomSheet(
            onDismiss = { showHistory = false },
            onNavigateToDetail = onNavigateToDetail,
            historyViewModel = historyViewModel
        )
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
    }
}
