package com.albuferax.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.albuferax.domain.model.CalculationResult
import com.albuferax.ui.history.HistoryBottomSheet
import com.albuferax.ui.history.HistoryViewModel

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

            // Field 3: Depotgröße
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

            // Field 4: Depotrisiko
            OutlinedTextField(
                value = uiState.depotRisiko,
                onValueChange = { viewModel.onDepotRisikoChanged(it) },
                label = { Text("Depotrisiko") },
                suffix = { Text("%") },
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
