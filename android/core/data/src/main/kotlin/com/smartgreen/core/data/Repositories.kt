package com.smartgreen.core.data

import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.Category
import com.smartgreen.core.model.Dish
import com.smartgreen.core.model.FilterChip
import com.smartgreen.core.model.Kitchen
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.Product
import com.smartgreen.core.model.PromoTile
import com.smartgreen.core.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

/**
 * Contracts the feature modules depend on. Replace the in-memory implementations
 * with network/Room-backed ones without touching any UI code.
 */
interface CatalogRepository {
    suspend fun kitchens(): List<Kitchen>
    suspend fun kitchen(id: String): Kitchen?
    suspend fun dishesFor(kitchenId: String): List<Dish>
    suspend fun valueStoreDishes(): List<Dish>
    suspend fun promoTiles(): List<PromoTile>
    suspend fun foodFilters(): List<FilterChip>
    suspend fun mindCategories(): List<Category>
    suspend fun martProducts(): List<Product>
    suspend fun martCategories(): List<Category>
    suspend fun martSearchHints(): List<String>
    suspend fun foodSearchHints(): List<String>
}

interface CartRepository {
    val cart: StateFlow<Cart>
    fun add(line: CartLine)
    fun decrement(itemId: String)
    fun clear()
}

interface OrderRepository {
    val orders: StateFlow<List<Order>>
    fun place(cart: Cart): Order
}

interface UserRepository {
    val profile: StateFlow<UserProfile>
}
