package com.albuferax.ui.detail

import androidx.lifecycle.SavedStateHandle
import com.albuferax.data.local.db.SavedCalculationEntity
import com.albuferax.data.remote.IQuoteRepository
import com.albuferax.domain.model.SearchResult
import com.albuferax.data.repository.ICalculationRepository
import com.albuferax.domain.model.CalculationInput
import com.albuferax.domain.model.CalculationResult
import com.albuferax.domain.model.PriceStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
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
class DetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var fakeRepository: FakeDetailRepository
    private lateinit var fakeQuoteRepository: FakeQuoteRepository

    private val testEntity = SavedCalculationEntity(
        id = 1L,
        name = "AAPL Test",
        currentPrice = 52.0,
        stopPrice = 50.0,
        depotSize = 10000.0,
        riskPercent = 1.0,
        shares = 50.0,
        riskAmount = 100.0,
        positionValue = 2600.0,
        savedAt = 1748300000000L, // fixed timestamp for predictable date test
        symbol = null,
        priceTimestamp = null
    )

    private val testEntityWithSymbol = testEntity.copy(symbol = "AAPL")

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        fakeRepository = FakeDetailRepository()
        fakeQuoteRepository = FakeQuoteRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(id: Long = 1L): DetailViewModel {
        val handle = SavedStateHandle(mapOf("calculationId" to id))
        return DetailViewModel(handle, fakeRepository, fakeQuoteRepository)
    }

    // ---------------------------------------------------------------------------
    // EXISTING tests (1–4) — must keep passing
    // ---------------------------------------------------------------------------

    // Test 1: VM initialized with id=1 calls getById(1) and exposes entity in detail StateFlow
    @Test
    fun `init loads entity by id into detail StateFlow`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val detail = vm.detail.first()
        assertNotNull(detail)
        assertEquals(1L, detail?.id)
        assertEquals("AAPL Test", detail?.name)
    }

    // Test 2: deleteEntry() calls deleteById and emits on navBackEvent
    @Test
    fun `deleteEntry calls deleteById and emits on navBackEvent`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        var navBackReceived = false
        val job = launch {
            vm.navBackEvent.collect { navBackReceived = true }
        }

        vm.deleteEntry()
        advanceUntilIdle()

        assertEquals(1L, fakeRepository.deletedId)
        assertTrue(navBackReceived)
        job.cancel()
    }

    // Test 3: buildShareText returns string with all required fields
    @Test
    fun `buildShareText returns formatted string with all entity fields`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val text = vm.buildShareText(testEntity)

        assertTrue("should contain name", text.contains("AAPL Test"))
        assertTrue("should contain currentPrice", text.contains("52.0"))
        assertTrue("should contain stopPrice", text.contains("50.0"))
        assertTrue("should contain depotSize", text.contains("10000.0"))
        assertTrue("should contain riskPercent", text.contains("1.0"))
        assertTrue("should contain shares", text.contains("50"))
        assertTrue("should contain riskAmount", text.contains("100"))
        assertTrue("should contain positionValue", text.contains("2600"))
    }

    // Test 4: onCopyToClipboard emits share text on clipboardEvent
    @Test
    fun `onCopyToClipboard emits share text on clipboardEvent`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        var clipboardText: String? = null
        val job = launch {
            vm.clipboardEvent.collect { clipboardText = it }
        }

        vm.onCopyToClipboard()
        advanceUntilIdle()

        assertNotNull(clipboardText)
        assertTrue("clipboard text should contain name", clipboardText!!.contains("AAPL Test"))
        job.cancel()
    }

    // ---------------------------------------------------------------------------
    // NEW tests — edit + save + refresh
    // ---------------------------------------------------------------------------

    // Test 5: uiState is initialised from entity after load
    @Test
    fun `uiState is initialised from loaded entity`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("AAPL Test", state.name)
        // init formats via stripTrailingZeros() (German comma), so whole numbers
        // render without a ".0" suffix: 52.0 -> "52", 1.0 -> "1".
        assertEquals("52", state.kurs)
        assertEquals("50", state.stop)
        assertEquals("10000", state.depotSize)
        assertEquals("1", state.riskPercent)
    }

    // Test 6: onKursChanged triggers live recalculation
    @Test
    fun `onKursChanged updates kurs and recalculates shares`() = runTest {
        // depotSize=10000, riskPercent=1, stop=50 → shares = 10000*0.01/(kurs-50)
        // kurs=60 → shares = 100/10 = 10
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        // First set stop to 50 (already is) and depotSize/riskPercent as loaded
        vm.onKursChanged("60")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("60", state.kurs)
        assertNotNull("shares should be recalculated", state.shares)
        assertEquals(10.0, state.shares!!, 0.001)
    }

    // Test 7: onKursChanged with linkedSymbol clears linkedSymbol and sets priceStatus Manuell
    @Test
    fun `onKursChanged clears linkedSymbol and sets Manuell when symbol was linked`() = runTest {
        fakeRepository.putEntity(testEntityWithSymbol)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        vm.onKursChanged("55")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertNull("linkedSymbol should be cleared", state.linkedSymbol)
        assertTrue("priceStatus should be Manuell", state.priceStatus is PriceStatus.Manuell)
    }

    // Test 8: saveEdits with valid inputs calls repository.update
    @Test
    fun `saveEdits with valid inputs calls repository update and emits navBack`() = runTest {
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        var navBackReceived = false
        val job = launch {
            vm.navBackEvent.collect { navBackReceived = true }
        }

        vm.saveEdits()
        advanceUntilIdle()

        assertNotNull("update should have been called", fakeRepository.updatedEntity)
        assertTrue(navBackReceived)
        job.cancel()
    }

    // Test 9: saveEdits with invalid inputs (stop >= kurs) does NOT call update and sets error
    @Test
    fun `saveEdits with stop greater than kurs sets error and does not call update`() = runTest {
        // Entity: kurs=52, stop=50 → valid. Change kurs to 49 so stop(50) >= kurs(49)
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        vm.onKursChanged("49")
        advanceUntilIdle()

        vm.saveEdits()
        advanceUntilIdle()

        assertNull("update should NOT have been called", fakeRepository.updatedEntity)
        val state = vm.uiState.first()
        assertNotNull("error should be set", state.error)
    }

    // Test 10: refreshPrice calls quoteRepository.fetchPrice and updates kurs + priceStatus
    @Test
    fun `refreshPrice calls fetchPrice and updates kurs and priceStatus to Synchronisiert`() = runTest {
        fakeQuoteRepository.priceToReturn = 55.0
        fakeRepository.putEntity(testEntityWithSymbol)
        val vm = createViewModel(1L)
        vm.ioDispatcher = testDispatcher // keep the off-main fetch on the test scheduler
        advanceUntilIdle()

        vm.refreshPrice()
        advanceUntilIdle()

        assertEquals("AAPL", fakeQuoteRepository.lastFetchedSymbol)
        val state = vm.uiState.first()
        // refreshPrice formats via stripTrailingZeros() (German comma): 55.0 -> "55".
        assertEquals("55", state.kurs)
        assertTrue("priceStatus should be Synchronisiert", state.priceStatus is PriceStatus.Synchronisiert)
    }

    // Test 11: refreshPrice with null result sets priceStatus to Manuell and sets error
    @Test
    fun `refreshPrice with null result sets priceStatus Manuell and sets error`() = runTest {
        fakeQuoteRepository.priceToReturn = null
        fakeRepository.putEntity(testEntityWithSymbol)
        val vm = createViewModel(1L)
        vm.ioDispatcher = testDispatcher // keep the off-main fetch on the test scheduler
        advanceUntilIdle()

        vm.refreshPrice()
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertTrue("priceStatus should be Manuell", state.priceStatus is PriceStatus.Manuell)
        assertNotNull("error should be set", state.error)
    }

    // ---------------------------------------------------------------------------
    // NEW tests (Plan 06-04, DEPOT-05) — read-only depotProfileLabel derivation
    // ---------------------------------------------------------------------------

    // Test 12: stored profile id maps to its label (D-05)
    @Test
    fun `init maps stored KONSERVATIV profile to its label`() = runTest {
        fakeRepository.putEntity(testEntity.copy(depotProfile = "KONSERVATIV"))
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("Konservatives Depot (2,0 %)", state.depotProfileLabel)
    }

    // Test 13: FREIE_EINGABE stored profile maps to "Freie Eingabe"
    @Test
    fun `init maps stored FREIE_EINGABE profile to Freie Eingabe label`() = runTest {
        fakeRepository.putEntity(testEntity.copy(depotProfile = "FREIE_EINGABE"))
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("Freie Eingabe", state.depotProfileLabel)
    }

    // Test 14 (D-06): NULL stored profile (pre-migration row) maps to "Freie Eingabe"
    @Test
    fun `init maps NULL stored profile to Freie Eingabe label`() = runTest {
        // testEntity has depotProfile = null (default)
        fakeRepository.putEntity(testEntity)
        val vm = createViewModel(1L)
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals("Freie Eingabe", state.depotProfileLabel)
    }

    // Test 15 (no re-classification): editing the risk field does NOT change the label
    @Test
    fun `onRiskPercentChanged does not re-classify the depotProfileLabel`() = runTest {
        fakeRepository.putEntity(testEntity.copy(depotProfile = "KONSERVATIV"))
        val vm = createViewModel(1L)
        advanceUntilIdle()

        vm.onRiskPercentChanged("0,5")
        advanceUntilIdle()

        val state = vm.uiState.first()
        assertEquals(
            "label reflects save-time profile, not the edited risk value",
            "Konservatives Depot (2,0 %)",
            state.depotProfileLabel
        )
    }
}

// ---------------------------------------------------------------------------
// Fake ICalculationRepository for detail tests
// ---------------------------------------------------------------------------

class FakeDetailRepository : ICalculationRepository {
    private val store = mutableMapOf<Long, SavedCalculationEntity>()
    private val _flow = MutableStateFlow<List<SavedCalculationEntity>>(emptyList())
    var deletedId: Long? = null
    var updatedEntity: SavedCalculationEntity? = null

    fun putEntity(entity: SavedCalculationEntity) {
        store[entity.id] = entity
        _flow.value = store.values.toList()
    }

    override fun getAllSaved(): Flow<List<SavedCalculationEntity>> = _flow

    override suspend fun saveCalculation(
        name: String,
        input: CalculationInput,
        result: CalculationResult.Success,
        symbol: String?,
        depotProfile: String?
    ): Long = 0L

    override suspend fun update(entity: SavedCalculationEntity) {
        updatedEntity = entity
        store[entity.id] = entity
        _flow.value = store.values.toList()
    }

    override suspend fun deleteById(id: Long) {
        deletedId = id
    }

    override suspend fun getById(id: Long): SavedCalculationEntity? = store[id]
}

// ---------------------------------------------------------------------------
// Fake IQuoteRepository for detail tests
// ---------------------------------------------------------------------------

class FakeQuoteRepository : IQuoteRepository {
    var priceToReturn: Double? = null
    var lastFetchedSymbol: String? = null

    override suspend fun searchSymbol(query: String): List<SearchResult> = emptyList()

    override suspend fun fetchPrice(symbol: String): Double? {
        lastFetchedSymbol = symbol
        return priceToReturn
    }
}
