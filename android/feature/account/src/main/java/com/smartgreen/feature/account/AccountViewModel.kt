package com.smartgreen.feature.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartgreen.core.data.CartRepository
import com.smartgreen.core.data.OrderRepository
import com.smartgreen.core.data.UserRepository
import com.smartgreen.core.data.reorder
import com.smartgreen.core.model.CartSource
import com.smartgreen.core.model.Order
import com.smartgreen.core.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class AccountUiState(
    val profile: UserProfile? = null,
    val orders: List<Order> = emptyList(),
    val orderTab: CartSource = CartSource.Food,
    val membershipExpanded: Boolean = false,
) {
    val visibleOrders: List<Order> get() = orders.filter { it.source == orderTab }
}

class AccountViewModel(
    userRepository: UserRepository,
    orderRepository: OrderRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {
    private val ui = MutableStateFlow(AccountUiState())

    val uiState: StateFlow<AccountUiState> = combine(
        ui, userRepository.profile, orderRepository.orders,
    ) { ui, profile, orders ->
        ui.copy(profile = profile, orders = orders)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())

    fun selectOrderTab(source: CartSource) = ui.update { it.copy(orderTab = source) }
    fun toggleMembership() = ui.update { it.copy(membershipExpanded = !it.membershipExpanded) }
    fun reorder(order: Order) = cartRepository.reorder(order)
}
