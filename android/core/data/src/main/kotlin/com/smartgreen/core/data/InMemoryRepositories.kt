package com.smartgreen.core.data

import com.smartgreen.core.data.seed.SeedData
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.CartSource
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.OrderLine
import com.smartgreen.core.model.OrderStatus
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryCatalogRepository : CatalogRepository {
    override suspend fun kitchens() = SeedData.kitchens
    override suspend fun kitchen(id: String) = SeedData.kitchens.firstOrNull { it.id == id }
    override suspend fun dishesFor(kitchenId: String) = SeedData.dishes.filter { it.kitchenId == kitchenId }
    override suspend fun valueStoreDishes() = SeedData.dishes.filter { it.price <= 99 }
    override suspend fun promoTiles() = SeedData.promoTiles
    override suspend fun foodFilters() = SeedData.foodFilters
    override suspend fun mindCategories() = SeedData.mindCategories
    override suspend fun martProducts() = SeedData.products
    override suspend fun martCategories() = SeedData.martCategories
    override suspend fun martSearchHints() = listOf("Organic Curd", "Paneer", "Sprouts", "Coriander")
    override suspend fun foodSearchHints() = listOf("Sweets", "Poha", "Thali", "Salad bowl")
}

class InMemoryCartRepository : CartRepository {
    private val state = MutableStateFlow(Cart())
    override val cart: StateFlow<Cart> = state.asStateFlow()

    override fun add(line: CartLine) = state.update { cart ->
        val existing = cart.lines.firstOrNull { it.itemId == line.itemId }
        val lines = if (existing == null) {
            cart.lines + line.copy(quantity = 1)
        } else {
            cart.lines.map { if (it.itemId == line.itemId) it.copy(quantity = it.quantity + 1) else it }
        }
        cart.copy(lines = lines)
    }

    override fun decrement(itemId: String) = state.update { cart ->
        cart.copy(
            lines = cart.lines.mapNotNull {
                when {
                    it.itemId != itemId -> it
                    it.quantity > 1 -> it.copy(quantity = it.quantity - 1)
                    else -> null
                }
            },
        )
    }

    override fun clear() {
        state.value = Cart()
    }
}

class InMemoryOrderRepository : OrderRepository {
    private val state = MutableStateFlow(SeedData.pastOrders)
    override val orders: StateFlow<List<Order>> = state.asStateFlow()
    private var nextOrderNumber = 200_001

    override fun place(cart: Cart): Order {
        val source = if (cart.lines.all { it.source == CartSource.Mart }) CartSource.Mart else CartSource.Food
        val order = Order(
            id = "SG${nextOrderNumber++}",
            source = source,
            storeName = if (source == CartSource.Mart) "Smart Green Farm Mart" else "Smart Green Kitchens",
            storeArea = "Deccan Gymkhana",
            imageUrl = cart.lines.first().imageUrl,
            lines = cart.lines.map { OrderLine(it.itemId, it.name, it.quantity, it.unitPrice) },
            total = PricingPolicy.summarize(cart).grandTotal,
            placedAtLabel = "Just now",
            status = OrderStatus.Placed,
        )
        state.update { listOf(order) + it }
        return order
    }
}

class InMemoryUserRepository : UserRepository {
    override val profile: StateFlow<UserProfile> = MutableStateFlow(SeedData.profile)
}
