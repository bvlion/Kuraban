package net.ambitious.android.kuraban.core.domain.usecase

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import net.ambitious.android.kuraban.core.domain.model.Item
import net.ambitious.android.kuraban.core.domain.repository.FakeItemRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class SetItemStockUseCaseTest {
    private val first = Item(id = "1", name = "牛乳", purchasePlace = "スーパー", isInStock = true)
    private val second = Item(id = "2", name = "電池", purchasePlace = "ホームセンター", isInStock = false)

    private val repository = FakeItemRepository(listOf(first, second))
    private val setItemStock = SetItemStockUseCase(repository)

    @Test
    fun marksOnlyTheTargetItemOutOfStock() = runTest {
        setItemStock(first.id, isInStock = false)

        assertEquals(
            listOf(first.copy(isInStock = false), second),
            repository.observeItems().first(),
        )
    }

    @Test
    fun marksOnlyTheTargetItemInStock() = runTest {
        setItemStock(second.id, isInStock = true)

        assertEquals(
            listOf(first, second.copy(isInStock = true)),
            repository.observeItems().first(),
        )
    }
}
