package com.albuferax.ui.calculator

import androidx.lifecycle.viewModelScope
import com.albuferax.data.local.prefs.IUserPreferencesManager
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.UserPrefs
import com.albuferax.domain.strategy.CalculationStrategy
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var fakePrefsManager: FakeUserPreferencesManager
    private val strategy: CalculationStrategy = PositionSizingStrategy()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakePrefsManager = FakeUserPreferencesManager()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val fakeRepository = FakeCalcRepository()

    private fun createViewModel() = CalculatorViewModel(strategy, fakePrefsManager, fakeRepository)

    // Test 1 — Happy path
    @Test
    fun `happy path calculates correct position size`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        val state = vm.uiState.first()
        val result = state.result
        assertTrue(result is CalculationResult.Success)
        val success = result as CalculationResult.Success
        assertEquals(50.0, success.shares, 0.001)
        assertEquals(100.0, success.riskAmount, 0.001)
        assertEquals(2600.0, success.positionValue, 0.001)
        assertNull(state.stopError)
    }

    // Test 2 — Stop == Kurs → Error
    @Test
    fun `stop equal to kurs produces error`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("50.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertTrue(state.result is CalculationResult.Error)
        assertNotNull(state.stopError)
        assertTrue(state.stopError!!.isNotEmpty())
    }

    // Test 3 — Stop > Kurs → Error
    @Test
    fun `stop above kurs produces error`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("50.0")
        vm.onStopChanged("55.0")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertTrue(state.result is CalculationResult.Error)
        assertNotNull(state.stopError)
    }

    // Test 4 — German comma decimal
    @Test
    fun `german comma decimal parsed correctly`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("52,5")
        vm.onStopChanged("50,0")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertTrue("Expected Success but was ${state.result}", state.result is CalculationResult.Success)
    }

    // Test 5 — Incomplete inputs
    @Test
    fun `incomplete inputs yield null result and no stopError`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 0.0, riskPercent = 0.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("")
        vm.onStopChanged("")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertNull(state.result)
        assertNull(state.stopError)
    }

    // Test 6 — DataStore pre-fill on init
    @Test
    fun `datastore prefs are pre-filled into uiState on init`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 5000.0, riskPercent = 2.0))
        val vm = createViewModel()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("5000", state.depotGroesse)
        assertEquals("2", state.depotRisiko)
        assertEquals("", state.kurs)
        assertEquals("", state.stop)
    }

    // Test 7 — DataStore write-back
    @Test
    fun `changing depotGroesse and depotRisiko writes back to datastore`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 1000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onDepotGroesseChanged("20000")
        advanceUntilIdle()
        assertEquals(20000.0, fakePrefsManager.savedPrefs!!.depotSize, 0.001)

        vm.onDepotRisikoChanged("3")
        advanceUntilIdle()
        assertEquals(3.0, fakePrefsManager.savedPrefs!!.riskPercent, 0.001)
    }
}

// ---------------------------------------------------------------------------
// Fake implementations
// ---------------------------------------------------------------------------

class FakeUserPreferencesManager : IUserPreferencesManager {
    private val _prefsFlow = MutableStateFlow(UserPrefs())
    override val prefsFlow: Flow<UserPrefs> = _prefsFlow

    var savedPrefs: UserPrefs? = null

    fun setPrefs(prefs: UserPrefs) {
        _prefsFlow.value = prefs
    }

    override suspend fun save(userPrefs: UserPrefs) {
        savedPrefs = userPrefs
        _prefsFlow.value = userPrefs
    }
}
