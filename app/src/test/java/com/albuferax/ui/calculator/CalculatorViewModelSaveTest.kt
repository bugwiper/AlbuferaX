package com.albuferax.ui.calculator

import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.remote.IQuoteRepository
import com.albuferax.data.repository.ICalculationRepository
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.SearchResult
import com.albuferax.domain.model.UserPrefs
import com.albuferax.domain.strategy.PositionSizingStrategy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelSaveTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakePrefsManager: FakeUserPreferencesManager
    private lateinit var fakeRepository: FakeCalcRepository
    private lateinit var fakeQuoteRepository: FakeCalcQuoteRepository
    private val strategy = PositionSizingStrategy()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakePrefsManager = FakeUserPreferencesManager()
        fakeRepository = FakeCalcRepository()
        fakeQuoteRepository = FakeCalcQuoteRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createVmWithSuccess(): CalculatorViewModel {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        return CalculatorViewModel(strategy, fakePrefsManager, fakeRepository, fakeQuoteRepository)
    }

    // Test 1: saveCurrentCalculation calls repository with correct args
    @Test
    fun `saveCurrentCalculation calls repository with correct name and input`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        vm.saveCurrentCalculation("AAPL")
        advanceUntilIdle()

        val saved = fakeRepository.lastSaved
        assertEquals("AAPL", saved?.name)
        assertEquals(52.0, saved?.input?.currentPrice ?: 0.0, 0.001)
        assertEquals(50.0, saved?.input?.stopPrice ?: 0.0, 0.001)
        assertEquals(10000.0, saved?.input?.depotSize ?: 0.0, 0.001)
        assertEquals(1.0, saved?.input?.riskPercent ?: 0.0, 0.001)
    }

    // Test 2: After save completes, showSaveInput=false and savedSnackbar=true
    @Test
    fun `after saveCurrentCalculation showSaveInput is false and savedSnackbar is true`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        vm.saveCurrentCalculation("Test")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertFalse(state.showSaveInput)
        assertTrue(state.savedSnackbar)
    }

    // Test 3: onSaveNameChanged updates saveNameInput
    @Test
    fun `onSaveNameChanged updates saveNameInput in uiState`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()

        vm.onSaveNameChanged("ABC")
        val state = vm.uiState.first()
        assertEquals("ABC", state.saveNameInput)
    }

    // Test 4a: onSpeichernClicked sets showSaveInput=true when result is Success
    @Test
    fun `onSpeichernClicked sets showSaveInput true when result is Success`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        vm.onSpeichernClicked()
        val state = vm.uiState.first()
        assertTrue(state.showSaveInput)
    }

    // Test 4b: onSpeichernClicked does nothing when result is null
    @Test
    fun `onSpeichernClicked does nothing when result is null`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 0.0, riskPercent = 0.0))
        val vm = CalculatorViewModel(strategy, fakePrefsManager, fakeRepository, fakeQuoteRepository)
        advanceUntilIdle()
        // No kurs/stop set → result is null

        vm.onSpeichernClicked()
        val state = vm.uiState.first()
        assertFalse(state.showSaveInput)
    }

    // Test 4c: onSpeichernClicked does nothing when result is Error
    @Test
    fun `onSpeichernClicked does nothing when result is Error`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("50.0")
        vm.onStopChanged("50.0") // stop == kurs → Error
        advanceUntilIdle()

        vm.onSpeichernClicked()
        val state = vm.uiState.first()
        assertFalse(state.showSaveInput)
    }

    // Test 5: onSnackbarShown sets savedSnackbar=false
    @Test
    fun `onSnackbarShown sets savedSnackbar to false`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()
        vm.saveCurrentCalculation("Test")
        advanceUntilIdle()
        assertTrue(vm.uiState.first().savedSnackbar)

        vm.onSnackbarShown()
        assertFalse(vm.uiState.first().savedSnackbar)
    }

    // Test 6 (DEPOT-05): save persists the active profile id
    @Test
    fun `saveCurrentCalculation passes active profile id to repository`() = runTest {
        val vm = createVmWithSuccess()
        advanceUntilIdle()
        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        vm.onDepotProfileSelected(DepotProfile.KONSERVATIV)
        advanceUntilIdle()

        vm.saveCurrentCalculation("X")
        advanceUntilIdle()

        assertEquals("KONSERVATIV", fakeRepository.lastSaved?.depotProfile)
    }
}

// ---------------------------------------------------------------------------
// Fake ICalculationRepository for tests
// ---------------------------------------------------------------------------

data class SavedCall(
    val name: String,
    val input: CalculationInput,
    val result: CalculationResult.Success,
    val symbol: String? = null,
    val depotProfile: String? = null
)

class FakeCalcRepository : ICalculationRepository {
    private val _savedFlow = MutableStateFlow<List<SavedCalculationEntity>>(emptyList())
    var lastSaved: SavedCall? = null
    var deletedId: Long? = null
    var updatedEntity: SavedCalculationEntity? = null
    private val store = mutableMapOf<Long, SavedCalculationEntity>()

    override fun getAllSaved(): Flow<List<SavedCalculationEntity>> = _savedFlow

    override suspend fun saveCalculation(
        name: String,
        input: CalculationInput,
        result: CalculationResult.Success,
        symbol: String?,
        depotProfile: String?
    ): Long {
        lastSaved = SavedCall(name, input, result, symbol, depotProfile)
        return 1L
    }

    override suspend fun deleteById(id: Long) {
        deletedId = id
    }

    override suspend fun getById(id: Long): SavedCalculationEntity? = store[id]

    override suspend fun update(entity: SavedCalculationEntity) {
        updatedEntity = entity
        store[entity.id] = entity
        _savedFlow.value = store.values.toList()
    }

    fun putEntity(entity: SavedCalculationEntity) {
        store[entity.id] = entity
        _savedFlow.value = store.values.toList()
    }
}
