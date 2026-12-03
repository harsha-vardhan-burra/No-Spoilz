package com.nospoilz.watchlist

import app.cash.turbine.test
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.model.Sensitivity
import com.nospoilz.model.WatchItem
import com.nospoilz.model.WatchItemState
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * Verifies WatchlistViewModel state emissions (via Turbine), tab/sensitivity
 * filtering, and CRUD flows against a clean in-memory FakeWatchlistRepository.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class WatchlistViewModelTest : FunSpec({

    val dispatcher = StandardTestDispatcher()

    beforeSpec {
        Dispatchers.setMain(dispatcher)
    }

    afterSpec {
        Dispatchers.resetMain()
    }

    fun makeViewModel(seed: List<WatchItem> = emptyList()): Pair<WatchlistViewModel, FakeWatchlistRepository> {
        val repo = FakeWatchlistRepository(seed)
        return WatchlistViewModel(repo) to repo
    }

    fun item(id: Long, name: String, state: WatchItemState = WatchItemState.Protecting, sensitivity: Sensitivity = Sensitivity.Balanced) =
        WatchItem(id = id, name = name, state = state, sensitivity = sensitivity)

    test("initial uiState is loading then emits repository items") {
        runTest(dispatcher) {
            val (vm, _) = makeViewModel(
                seed = listOf(item(1, "Dune"), item(2, "Tenet", state = WatchItemState.Seen))
            )

            vm.uiState.test {
                awaitItem().isLoading shouldBe true
                val loaded = awaitItem()
                loaded.isLoading shouldBe false
                loaded.items shouldHaveSize 2
                loaded.selectedTab shouldBe WatchlistTab.All
                loaded.selectedSensitivity.shouldBeNull()
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("addItem inserts through repository and reactive state reflects it") {
        runTest(dispatcher) {
            val (vm, repo) = makeViewModel()

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // empty list

                vm.addItem(name = "Interstellar")
                testScheduler.advanceUntilIdle()

                val updated = awaitItem()
                updated.items.map { it.name } shouldContainExactlyInAnyOrder listOf("Interstellar")
                repo.count() shouldBe 1

                cancelAndIgnoreRemainingEvents()
            }

            // Saved event is surfaced for navigation.
            vm.events.value shouldBe WatchlistEvent.ItemSaved(1L)
        }
    }

    test("tab filter: Protecting tab hides Seen items without changing repository data") {
        runTest(dispatcher) {
            val (vm, repo) = makeViewModel(
                seed = listOf(
                    item(1, "Protect Me"),
                    item(2, "Already Seen", state = WatchItemState.Seen)
                )
            )

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // both items, All tab

                vm.selectTab(WatchlistTab.Protecting)
                testScheduler.advanceUntilIdle()

                val filtered = awaitItem()
                filtered.selectedTab shouldBe WatchlistTab.Protecting
                filtered.visibleItems.map { it.name } shouldBe listOf("Protect Me")
                // Underlying items are untouched.
                filtered.items shouldHaveSize 2

                // Switch to Seen tab
                vm.selectTab(WatchlistTab.Seen)
                testScheduler.advanceUntilIdle()
                val seenTab = awaitItem()
                seenTab.visibleItems.map { it.name } shouldBe listOf("Already Seen")

                repo.count() shouldBe 2
                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("sensitivity filter narrows list; clearing restores it") {
        runTest(dispatcher) {
            val (vm, _) = makeViewModel(
                seed = listOf(
                    item(1, "LightItem", sensitivity = Sensitivity.Light),
                    item(2, "StrictItem", sensitivity = Sensitivity.Strict),
                    item(3, "BalancedItem", sensitivity = Sensitivity.Balanced)
                )
            )

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // 3 items

                vm.selectSensitivity(Sensitivity.Strict)
                testScheduler.advanceUntilIdle()
                awaitItem().visibleItems.map { it.name } shouldBe listOf("StrictItem")

                vm.selectSensitivity(null)
                testScheduler.advanceUntilIdle()
                awaitItem().visibleItems shouldHaveSize 3

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("markSeen transitions state and Seen tab reacts") {
        runTest(dispatcher) {
            val (vm, _) = makeViewModel(seed = listOf(item(1, "Fresh")))

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // item, Protecting

                vm.selectTab(WatchlistTab.Seen)
                testScheduler.advanceUntilIdle()
                awaitItem() // Seen tab, empty

                vm.markSeen(1)
                testScheduler.advanceUntilIdle()
                val after = awaitItem()
                after.visibleItems.map { it.name } shouldBe listOf("Fresh")
                after.items.first().state shouldBe WatchItemState.Seen

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("restore transitions back to Protecting") {
        runTest(dispatcher) {
            val (vm, _) = makeViewModel(
                seed = listOf(item(1, "Watched", state = WatchItemState.Seen))
            )

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // item, Seen

                vm.restore(1)
                testScheduler.advanceUntilIdle()
                val after = awaitItem()
                after.items.first().state shouldBe WatchItemState.Protecting

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("deleteItem removes the item reactively") {
        runTest(dispatcher) {
            val (vm, _) = makeViewModel(seed = listOf(item(1, "Gone"), item(2, "Stays")))

            vm.uiState.test {
                awaitItem() // loading
                awaitItem() // 2 items

                vm.deleteItem(1)
                testScheduler.advanceUntilIdle()

                val after = awaitItem()
                after.items.map { it.name } shouldBe listOf("Stays")

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("updateItem persists edits reactively") {
        runTest(dispatcher) {
            val (vm, repo) = makeViewModel(seed = listOf(item(1, "Before")))

            vm.uiState.test {
                awaitItem() // loading
                val initial = awaitItem()

                vm.updateItem(initial.items.first().withUpdatedName("After"))
                testScheduler.advanceUntilIdle()

                val after = awaitItem()
                after.items.map { it.name } shouldBe listOf("After")
                repo.getById(1)?.name shouldBe "After"

                cancelAndIgnoreRemainingEvents()
            }
        }
    }

    test("repository load error surfaces as Error event and empty list, not a crash") {
        runTest(dispatcher) {
            val failingRepo = object : WatchlistRepository by FakeWatchlistRepository() {
                override fun getAll(): Flow<List<WatchItem>> = flow {
                    throw RuntimeException("db locked")
                }
            }
            val vm = WatchlistViewModel(failingRepo)

            // Error path: the stream recovers to an empty list and raises an event.
            vm.uiState.test {
                awaitItem() // initial loading
                val recovered = awaitItem()
                recovered.isLoading shouldBe false
                recovered.items shouldHaveSize 0
                cancelAndIgnoreRemainingEvents()
            }

            vm.events.value shouldBe WatchlistEvent.Error("Failed to load watchlist: db locked")
        }
    }

    test("action error (failed insert) surfaces as Error event") {
        runTest(dispatcher) {
            val failingRepo = object : WatchlistRepository by FakeWatchlistRepository() {
                override suspend fun insert(item: WatchItem): Long {
                    throw RuntimeException("disk full")
                }
            }
            val vm = WatchlistViewModel(failingRepo)
            testScheduler.advanceUntilIdle()

            vm.addItem(name = "Won't Save")
            testScheduler.advanceUntilIdle()

            vm.events.value shouldBe WatchlistEvent.Error("Failed to add title: disk full")

            vm.consumeEvent()
            vm.events.value.shouldBeNull()
        }
    }
})
