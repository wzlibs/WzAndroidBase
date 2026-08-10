package com.wz.base.feature.contentlist

import com.wz.base.core.ads.AdServeGate
import com.wz.base.core.data.local.datastore.ContentUnlockStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ContentListViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(
        store: ContentUnlockStore = FakeContentUnlockStore(),
        adsEnabled: Boolean = true,
        gate: AdServeGate = AdServeGate { adsEnabled },
    ): ContentListViewModel = ContentListViewModel(store, gate)

    @Test
    fun `exposes a scrollable sample list with stable ids and titles`() {
        val vm = createViewModel()
        dispatcher.scheduler.runCurrent()
        val items =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }

        assertTrue(items.size >= 10)
        assertEquals(items.size, items.map(ContentListItem::id).toSet().size)
        assertTrue(items.all { it.id.isNotBlank() && it.title.isNotBlank() })
    }

    @Test
    fun `inserts native ad rows at a regular interval without removing content items`() {
        val vm = createViewModel()
        dispatcher.scheduler.runCurrent()
        val rows = vm.rows.value
        val items = rows.filterIsInstance<ContentListRow.Item>().map { it.content }
        val adPositions =
            rows.mapIndexedNotNull { index, row ->
                index.takeIf { row == ContentListRow.NativeAd }
            }

        assertEquals(12, items.size)
        assertEquals(items.size, items.map(ContentListItem::id).toSet().size)
        assertTrue(adPositions.isNotEmpty())
        assertTrue(adPositions.first() > 0)
        assertEquals(1, adPositions.zipWithNext { first, second -> second - first }.toSet().size)
        assertTrue(adPositions.zipWithNext { first, second -> second - first }.all { it > 1 })
    }

    @Test
    fun `locks a subset of sample items by default when ads are enabled and store is empty`() {
        val vm = createViewModel(adsEnabled = true)
        dispatcher.scheduler.runCurrent()
        val items =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }

        assertTrue(items.any { it.isLocked })
        assertTrue(items.any { !it.isLocked })
    }

    @Test
    fun `items in unlock store are displayed unlocked`() {
        val vm = createViewModel(store = FakeContentUnlockStore(initialUnlocked = setOf("item_03")))
        dispatcher.scheduler.runCurrent()
        val items =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }

        assertFalse(items.first { it.id == "item_03" }.isLocked)
        assertTrue(items.first { it.id == "item_06" }.isLocked)
    }

    @Test
    fun `ads disabled displays every item unlocked regardless of store`() {
        val vm = createViewModel(adsEnabled = false)
        dispatcher.scheduler.runCurrent()
        val items =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }

        assertTrue(items.all { !it.isLocked })
    }

    @Test
    fun `rows rebuild when the gate changes while the screen is alive`() {
        val gate = MutableAdServeGate(true)
        val vm = createViewModel(gate = gate)
        dispatcher.scheduler.runCurrent()

        val initiallyLocked = vm.rows.value.filterIsInstance<ContentListRow.Item>().any { it.content.isLocked }
        assertTrue(initiallyLocked)

        gate.setEnabled(false)
        dispatcher.scheduler.runCurrent()

        val afterDisable =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }
        assertTrue(afterDisable.all { !it.isLocked })

        gate.setEnabled(true)
        dispatcher.scheduler.runCurrent()

        val afterReenable =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .map { it.content }
        assertTrue(afterReenable.any { it.isLocked })
    }

    @Test
    fun `unlock records the id in the store and refreshes rows`() {
        val store = FakeContentUnlockStore()
        val vm = createViewModel(store = store)
        dispatcher.scheduler.runCurrent()
        val lockedItem03 =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .first { it.content.id == "item_03" }
                .content
        assertTrue(lockedItem03.isLocked)

        vm.unlock("item_03")
        dispatcher.scheduler.runCurrent()

        assertEquals(listOf("item_03"), store.unlockCalls)
        val unlockedItem03 =
            vm.rows.value
                .filterIsInstance<ContentListRow.Item>()
                .first { it.content.id == "item_03" }
                .content
        assertFalse(unlockedItem03.isLocked)
    }

    @Test
    fun `lock display logic is pure`() {
        val locked = ContentListItem(id = "item_03", title = "Sample content 3", isLocked = true)
        val unlocked = ContentListItem(id = "item_01", title = "Sample content 1", isLocked = false)

        assertTrue(ContentListViewModel.isLockedForDisplay(locked, bypass = false, unlockedIds = emptySet()))
        assertFalse(ContentListViewModel.isLockedForDisplay(locked, bypass = false, unlockedIds = setOf("item_03")))
        assertFalse(ContentListViewModel.isLockedForDisplay(locked, bypass = true, unlockedIds = emptySet()))
        assertFalse(ContentListViewModel.isLockedForDisplay(unlocked, bypass = false, unlockedIds = emptySet()))
    }

    private class FakeContentUnlockStore(
        initialUnlocked: Set<String> = emptySet(),
    ) : ContentUnlockStore {
        val stored = initialUnlocked.toMutableSet()
        val unlockCalls = mutableListOf<String>()

        override suspend fun read(): Set<String> = stored.toSet()

        override suspend fun unlock(itemId: String) {
            unlockCalls += itemId
            stored += itemId
        }
    }

    private class MutableAdServeGate(
        initialEnabled: Boolean,
    ) : AdServeGate {
        private val enabled = MutableStateFlow(initialEnabled)

        override fun isAdsEnabled(): Boolean = enabled.value

        override fun observeAdsEnabled(): Flow<Boolean> = enabled

        fun setEnabled(value: Boolean) {
            enabled.value = value
        }
    }
}
