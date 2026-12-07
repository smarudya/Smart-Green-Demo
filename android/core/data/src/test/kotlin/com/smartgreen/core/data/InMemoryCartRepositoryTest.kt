package com.smartgreen.core.data

import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.CartSource
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryCartRepositoryTest {
    private val line = CartLine("m1", "Peas", "250 g", 29, 1, CartSource.Mart, "")

    @Test
    fun addTwiceIncrementsQuantity() {
        val repo = InMemoryCartRepository()
        repo.add(line)
        repo.add(line)
        assertEquals(2, repo.cart.value.quantityOf("m1"))
        assertEquals(58, repo.cart.value.lines.single().total)
    }

    @Test
    fun decrementToZeroRemovesLine() {
        val repo = InMemoryCartRepository()
        repo.add(line)
        repo.decrement("m1")
        assertTrue(repo.cart.value.isEmpty)
    }

    @Test
    fun placingOrderPrependsToHistory() {
        val cart = InMemoryCartRepository().apply { add(line) }.cart.value
        val orders = InMemoryOrderRepository()
        val before = orders.orders.value.size
        val order = orders.place(cart)
        assertEquals(before + 1, orders.orders.value.size)
        assertEquals(order, orders.orders.value.first())
        assertEquals(CartSource.Mart, order.source)
    }

    @Test
    fun orderIdsAreUnique() {
        val cart = InMemoryCartRepository().apply { add(line) }.cart.value
        val orders = InMemoryOrderRepository()
        repeat(3) { orders.place(cart) }
        val ids = orders.orders.value.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }
}
