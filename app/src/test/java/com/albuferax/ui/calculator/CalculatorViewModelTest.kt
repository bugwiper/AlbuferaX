package com.albuferax.ui.calculator

import com.albuferax.data.local.prefs.IUserPreferencesManager
import com.albuferax.data.remote.IQuoteRepository
import com.albuferax.domain.model.DepotProfile
import com.albuferax.domain.model.SearchResult
import com.albuferax.domain.model.UserPrefs
import com.albuferax.domain.strategy.CalculationStrategy
import com.albuferax.domain.strategy.PositionSizingStrategy
import com.albuferax.domain.model.CalculationResult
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
    private val fakeQuoteRepository = FakeCalcQuoteRepository()

    private fun createViewModel() =
        CalculatorViewModel(strategy, fakePrefsManager, fakeRepository, fakeQuoteRepository)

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
    // With profiles (Phase 6, DEPOT-04), the stored risk only flows through verbatim
    // when the last-used profile is Freie Eingabe (unlocked). A locked preset would
    // instead drive depotRisiko from the preset percent; that path is covered by the
    // restore tests below.
    @Test
    fun `datastore prefs are pre-filled into uiState on init`() = runTest {
        fakePrefsManager.setPrefs(
            UserPrefs(depotSize = 5000.0, riskPercent = 2.0, depotProfile = DepotProfile.FREIE_EINGABE)
        )
        val vm = createViewModel()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("5000", state.depotGroesse)
        assertEquals("2", state.depotRisiko)
        assertFalse("Freie Eingabe leaves the risk field editable", state.isRisikoLocked)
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

    // -----------------------------------------------------------------------
    // Depot profile tests (Plan 06-03)
    // -----------------------------------------------------------------------

    // First-launch default (D-03): empty store → SPEKULATIV, locked, risk "1"
    @Test
    fun `first launch defaults to Spekulativ locked with risk 1`() = runTest {
        // No setPrefs call → fake holds UserPrefs() whose depotProfile == DEFAULT (SPEKULATIV)
        val vm = createViewModel()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(DepotProfile.SPEKULATIV, state.depotProfile)
        assertTrue(state.isRisikoLocked)
        assertEquals("1", state.depotRisiko)
    }

    // Select preset (DEPOT-02): KONSERVATIV sets risk 2, locks, recalculates with 2,0 %
    @Test
    fun `selecting Konservativ sets risk 2 locks and recalculates`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        vm.onDepotProfileSelected(DepotProfile.KONSERVATIV)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(DepotProfile.KONSERVATIV, state.depotProfile)
        assertTrue(state.isRisikoLocked)
        assertEquals("2", state.depotRisiko)
        // 10000 * 2% = 200 risk; per share risk = 52-50 = 2 → 100 shares
        val result = state.result
        assertTrue("Expected Success but was $result", result is CalculationResult.Success)
        assertEquals(100.0, (result as CalculationResult.Success).shares, 0.001)
    }

    // Select HOHES_RISIKO: risk "0,5" (German comma, WR-02), locked
    @Test
    fun `selecting Hohes Risiko sets risk 0_5 and locks`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onDepotProfileSelected(DepotProfile.HOHES_RISIKO)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(DepotProfile.HOHES_RISIKO, state.depotProfile)
        assertTrue(state.isRisikoLocked)
        assertEquals("0,5", state.depotRisiko)
    }

    // Freie Eingabe (DEPOT-03): risk "0", unlocked, subsequent edit accepted
    @Test
    fun `selecting Freie Eingabe sets risk 0 unlocks and accepts custom value`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onKursChanged("52.0")
        vm.onStopChanged("50.0")
        advanceUntilIdle()

        vm.onDepotProfileSelected(DepotProfile.FREIE_EINGABE)
        advanceUntilIdle()

        var state = vm.uiState.first()
        assertEquals(DepotProfile.FREIE_EINGABE, state.depotProfile)
        assertFalse(state.isRisikoLocked)
        assertEquals("0", state.depotRisiko)

        vm.onDepotRisikoChanged("3")
        advanceUntilIdle()
        state = vm.uiState.first()
        assertEquals("3", state.depotRisiko)
        // 10000 * 3% = 300 risk; per share 2 → 150 shares
        val result = state.result
        assertTrue("Expected Success but was $result", result is CalculationResult.Success)
        assertEquals(150.0, (result as CalculationResult.Success).shares, 0.001)
    }

    // Persist on select (DEPOT-04): selecting KONSERVATIV writes that profile to DataStore
    @Test
    fun `selecting a profile persists it to datastore`() = runTest {
        fakePrefsManager.setPrefs(UserPrefs(depotSize = 10000.0, riskPercent = 1.0))
        val vm = createViewModel()
        advanceUntilIdle()

        vm.onDepotProfileSelected(DepotProfile.KONSERVATIV)
        advanceUntilIdle()

        assertEquals(DepotProfile.KONSERVATIV, fakePrefsManager.savedPrefs!!.depotProfile)
    }

    // Restore locked preset (DEPOT-04): stored HOHES_RISIKO → profile + lock + risk "0,5"
    @Test
    fun `restore locked preset reconstructs profile lock and risk`() = runTest {
        fakePrefsManager.setPrefs(
            UserPrefs(depotSize = 10000.0, riskPercent = 1.0, depotProfile = DepotProfile.HOHES_RISIKO)
        )
        val vm = createViewModel()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(DepotProfile.HOHES_RISIKO, state.depotProfile)
        assertTrue(state.isRisikoLocked)
        assertEquals("0,5", state.depotRisiko)
    }

    // Restore Freie Eingabe keeps stored risk (DEPOT-04): unlocked, risk from stored riskPercent
    @Test
    fun `restore Freie Eingabe keeps stored risk and stays unlocked`() = runTest {
        fakePrefsManager.setPrefs(
            UserPrefs(depotSize = 10000.0, riskPercent = 3.0, depotProfile = DepotProfile.FREIE_EINGABE)
        )
        val vm = createViewModel()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(DepotProfile.FREIE_EINGABE, state.depotProfile)
        assertFalse(state.isRisikoLocked)
        assertEquals("3", state.depotRisiko)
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

// Minimal IQuoteRepository fake for calculator tests (no network behavior needed).
class FakeCalcQuoteRepository : IQuoteRepository {
    override suspend fun searchSymbol(query: String): List<SearchResult> = emptyList()
    override suspend fun fetchPrice(symbol: String): Double? = null
}
