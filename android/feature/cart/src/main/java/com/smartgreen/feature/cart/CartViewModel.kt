package com.smartgreen.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.OrderRepository
import com.smartgreen.core.data.UserRepository
import com.smartgreen.core.model.BillSummary
import com.smartgreen.core.model.Cart
import com.smartgreen.core.model.CartLine
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.PricingPolicy
import com.smartgreen.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class CartUiState(
    val cart: Cart = Cart(),
    val bill: BillSummary = PricingPolicy.summarize(Cart()),
    val profile: UserProfile? = null,
    val placedOrder: Order? = null,
)

class CartViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository,
    userRepository: UserRepository,
) : ViewModel() {
    private val placedOrder = MutableStateFlow<Order?>(null)

    val uiState: StateFlow<CartUiState> = combine(
        cartRepository.cart, userRepository.profile, placedOrder,
    ) { cart, profile, placed ->
        CartUiState(cart, PricingPolicy.summarize(cart), profile, placed)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CartUiState())

    fun increment(line: CartLine) = cartRepository.add(line)
    fun decrement(line: CartLine) = cartRepository.decrement(line.itemId)

    fun placeOrder() {
        val cart = cartRepository.cart.value
        if (cart.isEmpty) return
        placedOrder.value = orderRepository.place(cart)
        cartRepository.clear()
    }

    fun acknowledgeOrder() {
        placedOrder.value = null
    }
}
